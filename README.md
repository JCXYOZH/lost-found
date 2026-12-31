# 拾光——校园失物招领与智能匹配平台

本项目采用原生 JSP、Servlet、JavaBean、JDBC、MVC、Session/Cookie 和 EL/JSTL 实现，运行环境固定为 JDK 8、Tomcat 9、MySQL 8，应用上下文为 `/lost-found`。

> 当前进度：业务基线（数据模型与迁移、后端接口、前端页面、联调与回归）及 **UI 视觉重构阶段 1–6** 均已完成实现、远程部署与自测，文档已同步。当前远程环境为界面验收挂载测试库 `lost_found_test`（原库 `lost_found` 未动），本地全量 `mvn package` 测试 **33/33 通过（0 跳过）**。

## 1. 已确认的设计基线

- 失物与拾物统一存储在 `item` 表，通过 `item_type` 区分。
- 用户端采用 JSP 服务端渲染、表单提交与重定向，AI 预览、收藏等异步功能使用 JSON/AJAX。
- 状态流转：`pending → published/rejected`；管理员确认匹配后关联双方变为 `matched`；认领通过后变为 `claimed`；管理员确认交接后变为 `completed`；未完成前可关闭为 `closed`。
- 用户只能修改 `pending` 或 `rejected` 的物品，修改后重新进入待审核。
- AI 分类、关键词和匹配结果需要管理员采纳；完整性、留言风险、认领风险和推荐属于辅助信息，状态使用 `informational`。
- 认领证明采用文字说明。
- 联系方式对游客和非发布者脱敏。
- 地点使用受控字典 `campus_location`，用户可追加具体位置描述。
- 安全密钥、数据库密码和 SSH 密码不得写入 README、SQL、代码或版本库。

## 2. 数据模型

业务设计默认数据库为 `lost_found`（生产建库脚本固定 `lost_found`），字符集为 `utf8mb4`，排序规则为 `utf8mb4_0900_ai_ci`，存储引擎统一为 InnoDB，时间统一按东八区处理。本轮 UI 重构验收期间使用远程 `/etc/lost-found/lost-found.env` 的 `LOST_FOUND_DB_URL` 临时指向结构一致的专用测试库 `lost_found_test`（上传目录 `/data/lost-found/test-uploads`），原库 `lost_found` 保持未动。

### 2.1 数据表

| 表名 | 用途 |
|---|---|
| `schema_migration` | 迁移版本、说明、校验和与执行时间 |
| `sys_user` | 普通用户与管理员账号、状态、一次性改密标记 |
| `category` | 物品分类及启用状态 |
| `campus_location` | 校园地点字典 |
| `item` | 统一失物/拾物信息、审核状态和逻辑删除 |
| `item_image` | 物品图片元数据，每条物品最多 3 张、单张最多 2MB |
| `claim` | 认领申请、文字证明、风险和审核结果 |
| `comment` | 物品留言、敏感词提示和逻辑删除 |
| `favorite` | 用户收藏关系 |
| `notice` | 平台公告 |
| `report` | 对物品或留言的举报 |
| `match_record` | 失物与拾物匹配候选、来源、分数和确认状态 |
| `ai_suggestion` | AI 正式建议与辅助信息的审计记录 |
| `ai_call_log` | AI 调用耗时、结果、错误摘要和降级标记 |
| `operation_log` | 登录、发布、审核、认领、AI 确认等操作审计 |
| `user_browse_history` | 浏览历史，为个性化推荐提供数据 |

### 2.2 核心关系

```mermaid
erDiagram
    sys_user ||--o{ item : publishes
    category ||--o{ item : classifies
    campus_location ||--o{ item : locates
    item ||--o{ item_image : has
    item ||--o{ claim : receives
    sys_user ||--o{ claim : submits
    item ||--o{ comment : receives
    sys_user ||--o{ comment : writes
    sys_user ||--o{ favorite : owns
    item ||--o{ favorite : is_favorited
    sys_user ||--o{ user_browse_history : views
    item ||--o{ user_browse_history : is_viewed
    item ||--o{ match_record : lost_side
    item ||--o{ match_record : found_side
    sys_user ||--o{ notice : publishes
    sys_user ||--o{ report : files
    item ||--o{ report : item_target
    comment ||--o{ report : comment_target
    sys_user ||--o{ ai_suggestion : reviews
    sys_user ||--o{ ai_call_log : triggers
    sys_user ||--o{ operation_log : performs
```

### 2.3 关键约束

- `sys_user.username`、非空邮箱和非空手机号唯一；角色仅允许 `user/admin`。
- `item.item_type` 仅允许 `LOST/FOUND`。
- `item.status` 仅允许 `pending/published/matched/claimed/completed/closed/rejected`。
- `item_image.sort_no` 为 `0–2`，`file_size` 为 `1–2097152` 字节。
- 同一用户对同一物品只能存在一个 `pending/approved` 认领；被拒绝或取消后允许重新申请，历史记录保留。
- 同一用户对同一物品只能收藏一次、只能保留一条浏览历史。
- 同一失物与拾物组合只能有一条匹配记录，分数范围为 `0–100`，且两端不能是同一物品。
- 举报必须且只能指向一个物品或一条留言；同一用户不能重复举报同一目标。
- `match_record.source` 仅允许 `rule/ai/manual`；状态为 `pending/confirmed/rejected/superseded`。
- AI 建议状态为 `pending/adopted/rejected/informational`，正式建议与辅助建议使用不同状态。
- 业务表使用逻辑删除或状态关闭；外键默认采用 `RESTRICT`，防止误删仍有业务关联的历史数据。

### 2.4 字段字典

#### `schema_migration`（迁移记录）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `version` | `varchar(32)` | 否 | — | PRI |
| `description` | `varchar(255)` | 否 | — | — |
| `checksum` | `char(64)` | 是 | — | — |
| `applied_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |

#### `sys_user`（系统用户）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `username` | `varchar(50)` | 否 | — | UNI |
| `password_hash` | `varchar(100)` | 否 | — | — |
| `nickname` | `varchar(50)` | 否 | — | — |
| `email` | `varchar(120)` | 是 | — | UNI |
| `phone` | `varchar(30)` | 是 | — | UNI |
| `avatar_path` | `varchar(255)` | 是 | — | — |
| `role` | `varchar(16)` | 否 | user | — |
| `status` | `varchar(16)` | 否 | normal | MUL |
| `must_change_password` | `tinyint(1)` | 否 | 0 | — |
| `last_login_time` | `datetime(3)` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `category`（物品分类）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `name` | `varchar(80)` | 否 | — | UNI |
| `description` | `varchar(255)` | 是 | — | — |
| `status` | `varchar(16)` | 否 | active | MUL |
| `sort_no` | `int unsigned` | 否 | 0 | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `campus_location`（校园地点）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `name` | `varchar(100)` | 否 | — | UNI |
| `description` | `varchar(255)` | 是 | — | — |
| `status` | `varchar(16)` | 否 | active | MUL |
| `sort_no` | `int unsigned` | 否 | 0 | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `item`（统一物品）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `user_id` | `bigint unsigned` | 否 | — | MUL |
| `category_id` | `bigint unsigned` | 否 | — | MUL |
| `location_id` | `bigint unsigned` | 否 | — | MUL |
| `location_detail` | `varchar(120)` | 是 | — | — |
| `item_type` | `varchar(8)` | 否 | — | — |
| `title` | `varchar(120)` | 否 | — | — |
| `description` | `text` | 否 | — | — |
| `keywords` | `json` | 是 | — | — |
| `event_time` | `datetime(3)` | 否 | — | — |
| `color` | `varchar(50)` | 是 | — | — |
| `brand` | `varchar(80)` | 是 | — | — |
| `contact_info` | `varchar(200)` | 否 | — | — |
| `status` | `varchar(16)` | 否 | pending | MUL |
| `review_reason` | `varchar(500)` | 是 | — | — |
| `missing_fields` | `json` | 是 | — | — |
| `reviewed_by` | `bigint unsigned` | 是 | — | MUL |
| `reviewed_at` | `datetime(3)` | 是 | — | — |
| `deleted` | `tinyint(1)` | 否 | 0 | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `item_image`（物品图片）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `item_id` | `bigint unsigned` | 否 | — | MUL |
| `relative_path` | `varchar(255)` | 否 | — | — |
| `original_name` | `varchar(255)` | 否 | — | — |
| `mime_type` | `varchar(80)` | 否 | — | — |
| `file_size` | `int unsigned` | 否 | — | — |
| `sort_no` | `tinyint unsigned` | 否 | 0 | — |
| `deleted` | `tinyint(1)` | 否 | 0 | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |

#### `claim`（认领申请）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `item_id` | `bigint unsigned` | 否 | — | MUL |
| `claimant_id` | `bigint unsigned` | 否 | — | MUL |
| `claim_reason` | `varchar(1000)` | 否 | — | — |
| `proof_text` | `varchar(2000)` | 否 | — | — |
| `risk_level` | `varchar(8)` | 是 | — | — |
| `risk_reason` | `varchar(1000)` | 是 | — | — |
| `status` | `varchar(16)` | 否 | pending | MUL |
| `review_reason` | `varchar(500)` | 是 | — | — |
| `reviewed_by` | `bigint unsigned` | 是 | — | MUL |
| `reviewed_at` | `datetime(3)` | 是 | — | — |
| `active_marker` | `tinyint` | 是 | — | STORED GENERATED |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `comment`（物品留言）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `item_id` | `bigint unsigned` | 否 | — | MUL |
| `user_id` | `bigint unsigned` | 否 | — | MUL |
| `content` | `varchar(1000)` | 否 | — | — |
| `sensitive_words` | `json` | 是 | — | — |
| `status` | `varchar(16)` | 否 | visible | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `favorite`（收藏）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `user_id` | `bigint unsigned` | 否 | — | MUL |
| `item_id` | `bigint unsigned` | 否 | — | MUL |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |

#### `notice`（公告）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `title` | `varchar(120)` | 否 | — | — |
| `content` | `text` | 否 | — | — |
| `status` | `varchar(16)` | 否 | draft | MUL |
| `publisher_id` | `bigint unsigned` | 否 | — | MUL |
| `published_at` | `datetime(3)` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `report`（举报）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `reporter_id` | `bigint unsigned` | 否 | — | MUL |
| `item_id` | `bigint unsigned` | 是 | — | MUL |
| `comment_id` | `bigint unsigned` | 是 | — | MUL |
| `reason` | `varchar(120)` | 否 | — | — |
| `description` | `varchar(1000)` | 是 | — | — |
| `status` | `varchar(16)` | 否 | pending | MUL |
| `process_result` | `varchar(500)` | 是 | — | — |
| `processed_by` | `bigint unsigned` | 是 | — | MUL |
| `processed_at` | `datetime(3)` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |

#### `match_record`（匹配记录）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `lost_item_id` | `bigint unsigned` | 否 | — | MUL |
| `found_item_id` | `bigint unsigned` | 否 | — | MUL |
| `match_score` | `decimal(5,2)` | 否 | — | — |
| `match_reason` | `varchar(2000)` | 是 | — | — |
| `source` | `varchar(16)` | 否 | — | — |
| `status` | `varchar(16)` | 否 | pending | MUL |
| `confirmed_by` | `bigint unsigned` | 是 | — | MUL |
| `confirmed_at` | `datetime(3)` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `ai_suggestion`（AI 建议）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `scenario` | `varchar(40)` | 否 | — | — |
| `target_type` | `varchar(16)` | 否 | — | MUL |
| `target_id` | `bigint unsigned` | 否 | — | — |
| `category_suggestions` | `json` | 是 | — | — |
| `keywords` | `json` | 是 | — | — |
| `match_score` | `decimal(5,2)` | 是 | — | — |
| `match_reason` | `varchar(2000)` | 是 | — | — |
| `risk_level` | `varchar(8)` | 是 | — | — |
| `risk_reason` | `varchar(1000)` | 是 | — | — |
| `missing_fields` | `json` | 是 | — | — |
| `sensitive_words` | `json` | 是 | — | — |
| `recommendations` | `json` | 是 | — | — |
| `status` | `varchar(16)` | 否 | pending | MUL |
| `model_name` | `varchar(120)` | 否 | — | — |
| `degraded` | `tinyint(1)` | 否 | 0 | — |
| `reviewer_id` | `bigint unsigned` | 是 | — | MUL |
| `review_reason` | `varchar(500)` | 是 | — | — |
| `reviewed_at` | `datetime(3)` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `updated_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(3) |

#### `ai_call_log`（AI 调用日志）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `user_id` | `bigint unsigned` | 是 | — | MUL |
| `scenario` | `varchar(40)` | 否 | — | — |
| `model_name` | `varchar(120)` | 否 | — | — |
| `duration_ms` | `int unsigned` | 否 | — | — |
| `status` | `varchar(16)` | 否 | — | — |
| `degraded` | `tinyint(1)` | 否 | 0 | — |
| `error_message` | `varchar(1000)` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | MUL, DEFAULT_GENERATED |

#### `operation_log`（操作日志）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `user_id` | `bigint unsigned` | 是 | — | MUL |
| `operation_type` | `varchar(50)` | 否 | — | MUL |
| `target_type` | `varchar(40)` | 是 | — | — |
| `target_id` | `bigint unsigned` | 是 | — | — |
| `request_uri` | `varchar(255)` | 是 | — | — |
| `ip_address` | `varchar(45)` | 是 | — | — |
| `result` | `varchar(16)` | 否 | — | — |
| `detail` | `json` | 是 | — | — |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | MUL, DEFAULT_GENERATED |

#### `user_browse_history`（浏览历史）

| 字段 | 类型 | 可空 | 默认值 | 键/附加属性 |
|---|---|---|---|---|
| `id` | `bigint unsigned` | 否 | — | PRI, auto_increment |
| `user_id` | `bigint unsigned` | 否 | — | MUL |
| `item_id` | `bigint unsigned` | 否 | — | MUL |
| `view_count` | `int unsigned` | 否 | 1 | — |
| `last_viewed_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |
| `created_at` | `datetime(3)` | 否 | CURRENT_TIMESTAMP(3) | DEFAULT_GENERATED |

## 3. 初始数据

- 物品分类 9 项：证件卡类、电子设备、书籍资料、钥匙、钱包箱包、雨伞水杯、衣物饰品、运动器材、其他。
- 校园地点 10 项：教学楼、图书馆、食堂、宿舍区、运动场与体育馆、实验楼、行政楼、校园道路与广场、校门口、其他。
- 分类和地点可在后台继续维护。
- 公告：首次启动时若 `notice` 表为空且管理员 `admin` 存在，自动创建一条已发布的欢迎公告；后续启动检测到已有公告后不会重复创建。管理员可在 `/admin/notices` 发布、编辑、上下线或删除公告，公开页面为 `/notice/list` 与 `/notice/detail?id={id}`。
- 初始管理员不在 SQL 中预置明文密码。后端阶段将通过受控初始化命令生成随机一次性密码，保存 BCrypt 哈希，并将 `must_change_password` 设为 `1`；首次登录后强制修改。

## 4. 数据库迁移

脚本位于 `db/`：

1. `db/bootstrap/000_create_database.sql`：创建唯一固定数据库 `lost_found`。
2. `db/migrations/V001__initial_schema.sql`：创建全部业务表、约束和索引。
3. `db/migrations/V002__seed_reference_data.sql`：写入初始分类和地点。
4. `db/migrations/V003__record_baseline_migrations.sql`：登记 V001–V003 基线版本。
5. `db/rollback/U001__drop_all_platform_objects.sql`：仅在获授权的隔离测试库中按外键逆序删除平台表。

迁移原则：

- 已应用的版本文件不得修改，新变更使用递增版本号。
- `schema_migration` 记录版本号、说明与应用时间；`checksum` 列预留给迁移文件 SHA-256，当前基线值为 `NULL`。
- 日常迁移测试优先使用事务回滚和测试前缀数据，默认不创建第二个数据库。

当前远程 `lost_found` 数据库已执行 V001–V003，并通过结构、外键、唯一约束、CHECK 约束、种子数据和回滚测试。

### 4.1 全新数据库初始化（不保留现有数据时）

应用启动时只校验数据库连接并执行管理员、欢迎公告等初始化，**不会自动建表或执行迁移**（`AppContext.verifyDatabase()` 仅校验 `Connection.isValid`）。因此更换新数据库时必须先执行现有 SQL 脚本，再启动 Tomcat：

1. 执行 `db/bootstrap/000_create_database.sql` 创建目标库（默认 `lost_found`；如更换库名需同步修改 `LOST_FOUND_DB_URL`）。
2. 按顺序执行 `db/migrations/V001__initial_schema.sql`、`V002__seed_reference_data.sql`、`V003__record_baseline_migrations.sql`。V001 创建全部 16 张表、约束和索引；V002 写入 9 个初始分类与 10 个校园地点；V003 登记 V001–V003 基线版本。
3. 配置 `LOST_FOUND_DB_URL`、`LOST_FOUND_DB_USER`、`LOST_FOUND_DB_PASSWORD`，并将 `LOST_FOUND_UPLOAD_DIR` 指向新的空上传目录，然后启动 Tomcat。首次启动会自动创建管理员（随机一次性密码只写入 Tomcat 日志，首次登录必须改密）和欢迎公告。

也可以现在用 `mysqldump --no-data --routines --triggers` 导出当前库的表结构作为快照，但 `--no-data` 不包含 V002 的分类/地点种子数据和 V003 的迁移记录；仅需要空库结构时，直接使用仓库内 `db/` 脚本最完整、可重复，不依赖现库导出的 SQL。

## 5. 后端接口

### 5.1 工程结构

- `src/main/java/com/lzh/common`：常量、统一响应、分页、日期、校验、密码、JSON 与事务管理。
- `src/main/java/com/lzh/config`：环境配置、Tomcat JDBC 连接池与应用上下文。
- `src/main/java/com/lzh/model`、`dto`、`vo`：JavaBean、请求对象与视图对象。
- `src/main/java/com/lzh/dao`：全部基于 `PreparedStatement` 的 JDBC 数据访问。
- `src/main/java/com/lzh/service`：用户、物品、留言、认领、审核、匹配、AI、统计和日志业务。
- `src/main/java/com/lzh/ai`：OpenAI 兼容客户端、上下文脱敏、Prompt、JSON 解析与规则降级。
- `src/main/java/com/lzh/filter`：UTF-8、安全响应头、XSS 输入检查、CSRF、认证、管理员权限和异常日志。
- `src/main/java/com/lzh/servlet`：用户端、后台与 AI 请求分发。
- `src/main/webapp/WEB-INF/web.xml`：Filter、Servlet、上传限制和 Session 配置。

### 5.2 运行配置

所有敏感配置通过环境变量注入，不得写入代码或版本库：

| 环境变量 | 说明 |
|---|---|
| `LOST_FOUND_DB_URL` | MySQL JDBC URL（生产设计默认 `lost_found`；当前远程验收环境指向 `lost_found_test`） |
| `LOST_FOUND_DB_USER` | 应用数据库账号 |
| `LOST_FOUND_DB_PASSWORD` | 应用数据库密码 |
| `LOST_FOUND_DB_POOL_SIZE` | 连接池大小，默认 20 |
| `LOST_FOUND_UPLOAD_DIR` | 非 Web 根目录的图片上传目录 |
| `LOST_FOUND_AI_BASE_URL` | OpenAI 兼容接口基地址，以 `/v1` 结尾 |
| `LOST_FOUND_AI_API_KEY` | AI API Key |
| `LOST_FOUND_AI_MODEL` | 模型名称 |
| `LOST_FOUND_AI_TIMEOUT_SECONDS` | 单次超时，默认 5 秒 |
| `LOST_FOUND_AI_RETRY_COUNT` | 失败重试次数，默认 1 |
| `LOST_FOUND_AI_DISABLE_THINKING` | 是否关闭 Qwen 思考模式，默认 `true`；关闭后直接返回 JSON 内容 |
| `LOST_FOUND_ADMIN_USERNAME` | 首次启动自动创建的管理员用户名，默认 `admin` |

首次启动且数据库中不存在管理员时，应用生成 18 位随机密码，以 BCrypt 哈希写入并设置 `must_change_password=1`。明文临时密码仅在启动日志显示一次；管理员首次登录必须修改密码。

### 5.3 已实现接口

用户端：

- `/user/login`、`/user/register`、`/user/logout`
- `/user/profile`、`/user/profile/update`、`/user/password/update`
- `/personal/posts`、`/personal/favorites`、`/personal/comments`、`/personal/claims`
- `/item/list`、`/item/search`、`/item/detail`、`/item/publish`、`/item/delete`、`/item/favorite`、`/item/close`
- `/comment/add`、`/comment/delete`、`/comment/my`
- `/claim/submit`、`/claim/my`、`/claim/cancel`
- `/report/submit`、`/notice/list`、`/notice/detail`、`/media/*`

后台接口：

- `/admin/login`、`/admin/home`、`/admin/users`
- `/admin/review`、`/admin/review/item`、`/admin/items`、`/admin/item/complete`
- `/admin/categories`、`/admin/category/save`、`/admin/category/status`
- `/admin/locations`、`/admin/location/save`、`/admin/location/status`
- `/admin/notices`、`/admin/notice/save`、`/admin/notice/status`、`/admin/notice/delete`
- `/admin/comments`、`/admin/comment/delete`
- `/admin/reports`、`/admin/report/process`
- `/admin/claims`、`/admin/claim/review`
- `/admin/matches`、`/admin/match/generate`、`/admin/match/confirm`、`/admin/match/reject`
- `/admin/ai-suggestions`、`/admin/ai/suggestion/review`、`/admin/ai-logs`
- `/admin/operation-logs`、`/admin/statistics?range=7|30`

AI 异步接口：

- `/ai/preview`：发布前分类、关键词和完整性预览。
- `/ai/analyze-item`：管理员生成物品分类正式建议。
- `/ai/match`：规则候选前筛后由模型排序和解释。
- `/ai/claim-risk`：认领冒领风险辅助评估。
- `/ai/comment-risk`：留言内容辅助检测。
- `/ai/recommendations`：根据浏览与收藏生成推荐。
- `/api/csrf`：获取当前会话 CSRF Token。

普通表单提交采用请求转发/重定向；设置 `X-Requested-With: XMLHttpRequest` 后，同一业务接口返回统一 JSON。所有修改请求必须通过参数 `_csrf` 或请求头 `X-CSRF-Token` 提交令牌。

### 5.4 事务与安全边界

- 发布、审核、认领处理、匹配确认和 AI 正式建议采纳均在 Service 层开启 JDBC 事务。
- 认领规则：同一用户对同一物品只允许保留一条 `pending/approved` 申请，重复提交返回 HTTP 409 `CLAIM_EXISTS`（提示“你已有一条正在处理或已通过的认领申请”），不再误报 500 `DATABASE_ERROR`；申请被拒绝或取消后可重新提交。不同用户可同时提交申请，管理员通过其中一条后，其余待处理申请自动置为 `rejected`。数据库唯一键 `uk_claim_active_item_user` 作为并发提交的最终兜底。
- `TransactionManager` 包装 `SQLException` 时保留原始 cause 链，业务层可识别唯一键冲突并转换为明确的业务错误。
- Servlet 不直接访问数据库，DAO 不决定业务权限；JSP 阶段不得编写 SQL。
- AI 调用不进入核心写事务；失败自动生成规则结果或 `rule-fallback` 建议，并写入 `ai_call_log`。
- 分类、关键词和匹配建议状态为 `pending`，管理员采纳后才修改正式字段或匹配记录；其他辅助信息状态为 `informational`。
- 密码使用 BCrypt；Session 登录后重建 ID；Session 仅保存用户 ID、用户名、角色与 CSRF 等必要状态。
- 图片按日期目录保存，UUID 重命名，校验扩展名、MIME、文件头、解码结果、尺寸、数量和大小；读取通过受控 `/media/{imageId}` 流式返回。
- 上传目录必须位于 Web 根目录之外并禁止执行权限。

## 6. 构建与测试

环境要求：JDK 8、Maven 3.6、MySQL 8。

```powershell
mvn test
mvn package
```

生成文件：`target/lost-found.war`，部署上下文为 `/lost-found`。

集成测试通过以下环境变量连接固定开发库；未配置时数据库、HTTP 与 JSP 集成测试自动跳过。测试会记录各业务表测试前最大主键，结束后仅删除本次新增数据：

```powershell
$env:LOST_FOUND_DB_URL = 'jdbc:mysql://<host>:3306/lost_found?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
$env:LOST_FOUND_DB_USER = '<user>'
$env:LOST_FOUND_DB_PASSWORD = '<password>'
mvn test
```

真实 AI 连通性测试另由 `LOST_FOUND_REAL_AI_URL`、`LOST_FOUND_REAL_AI_KEY`、`LOST_FOUND_REAL_AI_MODEL` 控制，未设置时自动跳过。

当前测试基线（13 个测试套件）：

- `mvn package`：**33 项测试，0 失败、0 错误、0 跳过**。本轮真实模型服务（模型服务 OpenAI 兼容接口，`enable_thinking=false`）运行时，`RealAiIntegrationTest` 实时 AI 连通性用例完整执行并通过；未配置对应环境变量时数据库/HTTP/真实 AI 用例按规则自动跳过。
- 覆盖 BCrypt 与参数校验、JSON 解析、六维规则评分、AI 规则降级、OpenAI 兼容 HTTP 调用的鉴权/解析/超时/重试、CSRF 与权限过滤。
- 覆盖真实 MySQL 的注册登录、发布审核、图片读写、搜索、收藏、留言、举报、匹配、认领交接、AI 降级、密码重置、强制改密和统计。
- 回归覆盖超过 `Long` 缓存区间（>127）的 ID：物品所有者查看待审核物品、完整联系方式、不写自身浏览历史、游客 404，以及 AI 推荐排序对高 ID 物品的匹配（`AiServiceRerankTest`）。
- AI 发布预览回归：分类建议映射到数据库启用的真实分类（`电子产品` → `电子设备` id=2）、关键词过滤掉与标题/品牌/颜色/分类/地点重复的项、缺失字段按结构化字段准确返回；规则降级的特征词保持简短，不输出整句或重叠字片段。
- 编辑页与认领回归：服务端按 `itemId` 校验所有者与可编辑状态（`pending/rejected`，非所有者 403），完整回显标题、详细描述、联系方式、颜色、品牌、具体位置、时间和分类地点；重复认领返回 409 `CLAIM_EXISTS`，取消后可重新申请，首个申请通过后其余待处理申请自动 `rejected`。
- 公告回归：覆盖发布、公开列表与详情、编辑、下线后公开详情 404、重新发布与删除，以及首次启动自动创建的欢迎公告。
- 使用嵌入式 Tomcat 9 验证 `/health`、`/api/csrf`、注册登录、AI 预览、401/403、CSRF 拒绝及 JSP 编译渲染。
- `UiDesignContractTest`（10 项）：本地图标符号与 `<ui:icon>` 属性、CSP/CSRF/单 `<main>`/div 闭合、必填星号、`/media/{id}` 鉴权封面与 `editImages`、个人导航与 `<ui:status>`、后台工作台与阶段 4/5 结构契约、静态资源 `?v=` 版本参数与 SVG 兜底、分步按钮在 `<form>` 外、`main#mainContent` 与对比度令牌。
- UI 重构各阶段均通过远端 Edge（Playwright）复测；阶段 6 最终全站巡检覆盖 **117 项“页面 × 视口”组合（1440/1024/768/390/360）0 失败**、33 个路由文本对比度 0 问题、键盘 skip-link 与 Tab 焦点可见、移动端后台侧栏折叠、`prefers-reduced-motion` 生效、运行时与源码级表单契约通过；交互增强专项 **26/26 通过**。

## 7. 前端页面

前端页面位于 `src/main/webapp/WEB-INF/jsp`，共 **32 个 JSP 和 3 个公共片段（JSPF）**；所有 JSP 均禁止直接访问。自定义 JSP 标签位于 `WEB-INF/tags/`（4 个 `.tag` 文件，不是 JSPF）。

### 7.1 页面与组件组成

- 用户端：首页、登录注册、个人中心、我的发布/收藏/留言/认领、资料与密码、物品列表/搜索/发布/详情、公告列表/详情。
- 管理端：管理员登录（独立双栏页）、工作台、用户、审核、物品、分类、地点、公告、留言、举报、认领、匹配、AI 建议、AI 日志、操作日志、统计图表。
- 公共片段（3 个 JSPF）：`header.jspf`（文档头、内联 SVG sprite、skip-link、前台顶栏或后台顶栏+左侧分组侧栏）、`footer.jspf`（贴底页脚、一次性密码弹层 `#secretBox`、脚本引入）、`pagination.jspf`（分页组件）。
- 自定义标签（`WEB-INF/tags/`）：`icon.tag`（本地 SVG 图标 `<ui:icon>`）、`status.tag`（中文状态徽标 `<ui:status>`）、`item-card.tag`（物品卡片 `<ui:item-card>`，真实封面与无图插画、收藏状态）、`personal-nav.tag`（个人中心共享子导航 `<ui:personal-nav>`）。
- 静态资源：`static/css/app.css`、`static/js/app.js`（基础 AJAX/CSRF/Toast/AI 预览/图片预检/日期占位，原有提交逻辑未改动）、`static/js/form-enhance.js`（表单交互增强）、`static/js/statistics.js`（图表视觉配置与数据加载）、`static/icons/sprite.svg`（本地 SVG `<symbol>` 图标库）、`static/illustrations/`（SVG 插画）。
- 所有自有 CSS/JS 引用均带版本查询参数（`?v=...`），避免 SFTP 原地部署时浏览器启发式缓存到旧版或半写入文件。

### 7.2 视觉设计与响应式布局

- 主题：青墨（`#174C4F` / `#123B3F`）+ 暖琥珀（`#E6A43C`）+ 暖纸背景（`#F5F6F1`），圆角卡片、柔和阴影与胶囊状态徽标。Bootstrap 5.3.3 和 ECharts 5.5.1 通过 WebJar 随 WAR 打包，不依赖外部 CDN。
- 前台：浅色顶栏（品牌“拾”标与导航链接、右侧用户入口）；首页深青 Hero 卡片配 SVG 插画、悬浮搜索卡与快捷词、服务闭环卡片；列表与收藏卡片优先展示真实封面缩略图，无图显示按 `itemType` 区分的 SVG 插画。
- 后台：`header.jspf` 优先读取 `javax.servlet.forward.request_uri`（回退 `requestURI`）计算 `navigationPath` 与 `isAdminPage`。后台页为**顶栏 + 左侧 `.admin-sidebar` 分组侧栏**：常用管理项在上，下方“更多管理”展开运营与系统子项（保留“更多管理 → 子菜单”点击路径）；≤991px 折叠为汉堡按钮控制 `#adminSidebarMenu`，≤389px 精简顶栏文字防溢出。移除工作台重复的“处理待审核”按钮但保留 `/admin/review` 入口。
- 页脚贴底：`body` 采用 `min-height: 100vh`（支持 `100dvh`）纵向 flex，`main` 为唯一主内容区；全部 32 个页面的 `<main>` 均带 `id="mainContent" tabindex="-1"`，公共页 `.skip-link` 键盘聚焦后回车直接跳转主区域。`.app-footer` 位于正常文档流末尾，长页面不遮挡。
- 时间输入：保留原生 `datetime-local` 与日历按钮，空值未聚焦时用标准 `color: transparent`（不用 `-webkit-datetime-edit`）隐藏原生占位并叠加自定义占位，聚焦或已有值时恢复。
- 网格窄屏自动降列；表格置于 `.table-responsive` 内滚动，文档级无横向溢出；label 与控件 `id` 关联完整，必填字段带 `.req` 星号。

### 7.3 图标、图片与状态组件

- **本地 SVG 图标**：`sprite.svg` 含 50 个 24×24 线性 `<symbol>` 图标，通过 `<%@ include file="/static/icons/sprite.svg" %>` 静态内联进页面；根节点带内联 `style="display:none" width="0" height="0"`，不依赖外部 CSS 隐藏。`<ui:icon>` 输出带 `width="20" height="20" viewBox="0 0 24 24"` 的 `<svg class="app-icon"><use href="#icon-..."/></svg>`，有尺寸兜底且允许 CSS 覆盖，并规避 `AuthFilter` 拦截直接 GET `.svg` 的限制。
- **真实封面与原图**：`item-card.tag` 用 `${ctx}/media/${item.coverImage}` 经 `MediaServlet` 鉴权加载封面（`loading="lazy"`），`ItemDao`/`FavoriteDao` 封面子查询返回图片记录 ID `im.id` 而不拼磁盘路径；详情页 `itemCarousel` 展示多图轮播；编辑页 `ItemServlet` 在 `editable` 校验后只读查询 `editImages` 并在 `publish.jsp` 展示已有原图（未选新图保留原图）。联系方式脱敏与所有权规则不变。
- **中文状态徽标**：`<ui:status kind="..." value="..."/>` 统一映射——`item`（待审核/已发布/已匹配/认领中/已完成/已驳回/已关闭）、`claim`（待处理/已通过/已拒绝/已取消）、`report`（待处理/已处理/已驳回）、`notice`（草稿/已发布/已下线）、`ai`（待确认/已采纳/已驳回/辅助信息）、`match`、`common`（正常/已禁用/成功/失败；用户、字典与日志状态必须显式传 `kind="common"`）。详情收藏按钮保留动态文字符号 `${detail.favorited ? '★ 已收藏' : '☆ 收藏'}`。
- **统计图表**：6 个图表容器 ID、`#statisticsRoot[data-range]` 与 `dataset.loaded` 保持不变；7/30 天切换按钮位于“发布趋势”卡片标题栏内，只改变趋势横轴点数，其余图保持累计口径；饼图标签映射为中文（失物/拾物与物品状态中文名），配色与圆角随主题。

### 7.4 表单与交互行为

- 基础提交协议不变：普通表单 URL 编码、发布表单 `multipart/form-data`、统一 CSRF；异步表单继续使用 `data-ajax="true"`、`data-confirm`（原生确认框）、`data-reload`、`data-success-redirect`、`data-reveal-password` 钩子。32 个 JSP 源码级 `<form>` 的 action/method/enctype/data-* 钩子及控件 name/type/required/maxlength/form 属性与重构前基线 **0 差异**。
- `form-enhance.js` 在 `app.js` 之后作为独立外部脚本加载（不修改 `app.js`）：
  - **中文行内校验**：捕获阶段拦截 `submit`，按后端规则校验用户名、密码长度与字母数字组合、两次密码一致、昵称、邮箱、手机号、举报确认结果必填等；不合法时不发请求，标 `.is-invalid` 红框与 `.invalid-feedback` 红字并聚焦，修正后实时消除。JS 设置 `noValidate` 避免隐藏面板原生校验报错；无 JS 时注册页回退完整单页表单。
  - **分步注册**：第 1 步账号/昵称/密码（2×2 网格、4 段密码强度进度条与规则勾选、安全提示卡）→ 第 2 步选填邮箱/手机号（隐私保护说明与账号摘要）；隐藏步骤不 `disabled` 输入框，“上一步/下一步”按钮位于 `<form>` 外。确认密码有实时一致性提示且与报错红字互斥。
  - **密码强度条**：注册页与修改密码页（自动注入非表单控件节点）均有实时强度进度条与安全指引。
  - **提交加载态**：监听 `app.js` 的 submit 按钮 `disabled` 变化，自动显示 spinner、场景文案（`登录中…/注册中…/保存中…/处理中…`）与 `aria-busy`，结束后还原。
  - **服务端错误持久化与定位**：监听失败 Toast 插入，将错误文案转为字段旁持久红字或表单顶部 `.form-error-summary` 红条（toast 消失后仍保留）；分步表单中属于第 1 步的错误字段会自动切回第 1 步聚焦。配合 `UserService.hasConstraintCause` 1 行修复（继续遍历 `ServiceException` 包装的 cause 链），邮箱/手机号唯一键冲突恢复为设计原意的 409 `CONTACT_EXISTS` 并在输入框红字提示，不再返回 500 通用文案。
- **可访问性与缓存防护**：`:focus-visible` 高对比深青焦点环（深色侧栏用琥珀色），`.btn-outline-warning/info/success` 文字调深使非渐变背景对比度 ≥4.5:1，`prefers-reduced-motion: reduce` 下动画/过渡近乎 0 时长。sprite 内联隐藏与图标 `width/height` 兜底保证 CSS 异常时也不爆版；`?v=` 参数彻底隔离旧的残缺 CSS 缓存。

### 7.5 页面测试

- `FrontendPageCompilationTest`：嵌入式 Tomcat 9 编译渲染全部 JSP 并验证静态资源 200、无 `JasperException`；覆盖编辑链接 `/lost-found/item/publish?itemId=...` 无重复上下文、所有者查看待审核不掩码且不写浏览历史、游客 404、后台审核入口保留且无重复“处理待审核”按钮、时间占位 CSS 规则。
- `UiDesignContractTest`（10 项）：覆盖上述图标/CSP/CSRF/单 `main`/星号/封面/状态标签/后台契约/外部表单关联/资源版本参数/分步结构/skip-link 与对比度令牌的源码契约。
- 阶段 6 远端复测（IDEA 部署后 Edge 无头浏览器）：**117 项“页面 × 视口”组合**（多角色含编辑页、详情页、统计页，宽度 1440/1024/768/390/360）全部通过（HTTP 200、唯一 `main#mainContent`、无横向溢出、页脚在主体下方、label 与星号有效、无重复 ID、0 JS/控制台错误、0 外部请求）；33 个路由文本对比度 0 问题；键盘首个 Tab 显示 skip-link 且回车聚焦 `mainContent`、Tab 焦点环可见；移动端后台侧栏折叠正常；减少动效生效；运行时表单签名比对通过。交互增强专项 **26/26 通过**（真实 409 邮箱/手机号字段红框持久化、延迟响应下加载 spinner 捕获、真实注册/登录/改密落库）。

## 8. IDEA 远程 Tomcat 配置与运行

### 8.1 共享运行配置

共享运行配置保存在 `.run/Remote-Tomcat-lost-found.run.xml`，名称为 `Remote Tomcat - lost-found`，类型为 Remote Tomcat。

| 项目 | 配置值 |
|---|---|
| 远程服务器 | `10.236.29.121` |
| Tomcat 安装目录 | `/usr/local/tomcat90` |
| JDK | `/usr/local/java/jdk1.8.0_202` |
| HTTP 端口 | `8080` |
| JMX 端口 | `1099` |
| RMI 回连主机 | `10.236.29.121` |
| SFTP 主机/端口 | `10.236.29.121:22` |
| SFTP 根目录（Path from root 基准） | `/usr/local/tomcat90` |
| 暂存 Path from root | `lost-found-staging` |
| 暂存绝对路径（Mapped as） | `/usr/local/tomcat90/lost-found-staging` |
| Context XML Path from root | `conf/Catalina/localhost` |
| AI 超时（服务器环境覆盖） | `15` 秒 |
| 部署 Artifact | `lost-found:war exploded` |
| 部署上下文 | `/lost-found` |
| 访问 URL | `http://10.236.29.121:8080/lost-found` |

配置要点：

- IDEA 中需先存在名为 `Tomcat 9.0.98` 的本地应用服务器定义，用于提供 Servlet/JSP API；远程实际运行环境仍是 CentOS 7.9 上的 Tomcat 9。
- IDEA 的 SFTP 根目录必须设为 Tomcat 基础目录 `/usr/local/tomcat90`；暂存 Artifact 放到 `lost-found-staging`，避免上传到 `webapps` 后与 IDEA 的 JMX 创建上下文发生自动部署竞争。
- Context 描述符必须放在 `conf/Catalina/localhost`，由 IDEA 生成 `lost-found.xml`，其中 `docBase` 指向 `/usr/local/tomcat90/lost-found-staging/lost-found`。
- 远程 Tomcat 的 `<Host>` 设置 `autoDeploy="false"`，保留默认的 `deployOnStartup`：运行期由 IDEA 通过 JMX 部署，重启时由 `conf/Catalina/localhost/lost-found.xml` 自动加载应用。
- `setenv.sh` 将 `-Djava.rmi.server.hostname` 设为远程可达地址 `10.236.29.121`，不能使用 `0.0.0.0`。
- 运行环境变量保存在服务器本地 `/etc/lost-found/lost-found.env`（权限 `600`），由 `/usr/local/tomcat90/bin/setenv.sh` 读取；该文件包含凭据，不进入 Git。
- SSH 密码、数据库密码和 AI API Key 不得写入 `.run`、`.idea`、README 或版本库。

### 8.2 运行测试步骤

1. 在 IDEA 中打开 `Run/Debug Configurations`，选择 `Remote Tomcat - lost-found`。
2. 确认 App Server 为 `Tomcat 9.0.98`，JMX 端口为 `1099`，URL 为 http://10.236.29.121:8080/lost-found 。
3. 确认 Deployment 为 `lost-found:war exploded`，Application context 为 `/lost-found`；Remote staging 类型为 `sftp`，Path from root 为 `lost-found-staging`，Mapped as 为 `/usr/local/tomcat90/lost-found-staging`。
4. 在 IDEA 中执行 Run，确认控制台出现“已连接到服务器”“工件已成功部署”。
5. 访问 http://10.236.29.121:8080/lost-found/health 预期 HTTP 200 且 JSON 中 `data.status` 为 `UP`。
6. 验证 `/home`、`/user/login`、`/admin/login`、静态资源和 `/api/csrf` 均返回 200；测试结束后清理临时用户与业务测试数据。
7. 首次启动会生成随机一次性管理员密码，仅记录在服务器 Tomcat 日志中；首次登录后必须立即改密。

### 8.3 远程运行测试结果

> 本节至 8.5 为早期业务基线（UI 重构前）的发布与回归历史记录，保留备查；当前测试基线与部署环境以第 6 节、8.6 和第 9 节为准。

- IDEA Remote Tomcat 构建、SFTP 上传和 JMX 部署成功：上传 168 个文件（约 23MB），控制台显示工件已成功部署，远程 Context 为 `/lost-found`。
- `/health` 返回 HTTP 200，`data.status=UP`；`/home`、`/user/login`、`/admin/login`、CSS/JS 静态资源与 `/api/csrf` 均返回 HTTP 200。
- 使用临时用户验证远程注册、登录成功，测试后已清理临时用户、AI 调用与操作日志；初始管理员 `admin` 已创建且 `must_change_password=1`，明文一次性密码仅在服务器 Tomcat 日志中。
- Tomcat 启动与本次部署日志未发现 `SEVERE`、`Exception` 或 `ERROR`。
- 本地模型服务 `/v1/models` 与 `/chat/completions` 可从 Tomcat 服务器访问，直接调用 `/chat/completions` 返回 HTTP 200，实测约 8.2 秒；远程环境变量 `LOST_FOUND_AI_TIMEOUT_SECONDS` 已调整为 `15` 秒。
- 调整后复测 `/ai/preview`：HTTP 200、`success=true`、`degraded=false`、耗时约 8.15 秒，返回 5 个关键词和完整 `rawJson`；`ai_call_log` 记录为 `success`、`degraded=0`。临时用户与测试数据已清理。
- IDEA 报错修复后重新部署成功：上传 168 个文件，控制台显示工件已成功部署；`/home` 返回 HTTP 200，页面恰含一个 `<main>`，无 `JasperException`。
- 远程端到端联调 66/66 项通过：覆盖 `/health`、全部公开页面与静态资源、注册登录、用户中心全部页面、multipart 发布、管理员审核、收藏/留言/举报/认领及处理、全部管理端页面（含 AI 建议、AI 日志、操作日志、统计），以及匿名访问 401、缺失 CSRF 403、普通用户访问后台 403、待审核物品不公开等边界；真实 AI `/ai/preview` 返回 `success=true`、`degraded=false`。
- Edge 浏览器回归 144/144 项通过（1440×900、768×1024、390×844 三种视口），覆盖公开页面、用户与管理员登录、发布页 AI 辅助检查、统计页 6 个 ECharts 图表，无横向溢出、无控制台错误与页面异常。
- 远程测试产生的临时用户、物品、认领、评论、收藏、举报、匹配、AI 建议与日志等数据已全部清理，`REMAINING_ROWS=0`。
- `Long` 引用比较修复后通过 IDEA 重新构建并部署：编译 0 错误、0 警告，上传 160 个文件，控制台显示工件已成功部署；远程回归 22/22 通过：测试用户 ID 155（>127）查看自己发布的待审核物品返回 200、联系方式不掩码、游客访问返回 404、本人查看不写入浏览历史、“我的发布”编辑链接无重复上下文路径；测试数据清理后 `REMAINING_ROWS=0`。
- 页脚、时间输入与 AI 发布预览修复后通过 IDEA 重新构建并部署：远程 CSS/JS 已更新（`100dvh`、自定义时间占位、AI 预览 URL 编码提交），`/health` 返回 `UP`；浏览器回归 33/33 通过，真实 AI 预览返回 `degraded=false`、`categorySuggestion=电子设备`、`categoryId=2`、`missingFields=[]` 与去重关键词；发布/查看流程正常，测试数据清理后 `REMAINING_ROWS=0`。
- 编辑回显、重复认领与公告管理修复后通过 IDEA 重新构建并部署：`/health` 返回 `UP`，`/notice/list` 展示首次启动自动创建的欢迎公告；远程 Edge 无头浏览器回归 59/59 通过，覆盖编辑页完整回显（详细描述、联系方式、颜色、品牌、具体位置、时间、分类、地点）、所有者/非所有者详情权限与联系方式脱敏、首次认领成功，重复认领 409 `CLAIM_EXISTS` 及界面友好提示，管理后台公告入口与公告发布/编辑/下线/重发/删除全流程；测试数据清理 17 行后再次清理为 0，`REMAINING_ROWS=0`。
- 后台导航与时间样式清理后同步到远程 `lost-found-staging/lost-found` 部署目录（仅 JSP/CSS 变更，无需重启 Tomcat）：远程 Edge 增量回归 22/22 通过，`app.css` 已移除 `-webkit-datetime-edit`，空值/聚焦/有值/清空四种状态占位与文字颜色切换正确；后台工作台不再显示重复的“处理待审核”按钮，顶部导航切换为后台菜单并恢复“更多管理”下拉，“物品审核”入口保留在后台导航与工作台卡片中，用户管理等后台页面正常渲染；测试临时用户与日志清理 3 行后再次清理为 0，`REMAINING_ROWS=0`。

### 8.4 生产发布验证结果（早期业务基线历史记录）

- 发布一致性：远程 `lost-found-staging/lost-found/WEB-INF/classes` 下 107 个 class 与本地构建逐一 SHA-256 一致；`WEB-INF/jsp`、`static`、`WEB-INF/web.xml` 共 39 个文件与本地源码逐一 SHA-256 一致，无缺漏或差异。
- 本地构建与测试：`mvn test` 12 个测试套件、22 项测试，0 失败、0 错误，1 项实时 AI 用例按环境变量预期跳过；`mvn package` 生成 `target/lost-found.war`。
- 生产 Edge 无头浏览器回归 74/74 通过：公开页面（首页、列表、搜索、公告、登录注册、静态资源、单 `<main>`）、生产 CSS 时间占位、注册登录、发布与编辑完整回显、所有者/非所有者详情权限与联系方式脱敏、管理员审核发布、首次认领与重复认领 409 `CLAIM_EXISTS`、管理员通过认领、公告发布/编辑/下线/重发/删除、全部 15 个后台页面与 6 个 ECharts 图表、匿名访问受保护页面重定向；无页面异常与意外控制台错误（仅预期 404/409 网络响应）。
- 生产真实 AI 验证：`/ai/preview` 返回 HTTP 200、`success=true`、`degraded=false`，建议分类 `电子设备`（id=2），关键词 `20000mAh、蓝色姓名贴、三格电量指示灯、浅划痕`，`missingFields=[]`。
- 数据清理：临时用户、物品、认领、公告、AI 调用与操作日志等测试数据已按基线清理（清理 22 行，复查 0 行）；生产演示数据表计数前后完全一致，未改动现有数据。

### 8.5 IDEA 与构建环境修复记录

- **IDEA 系统目录损坏**：原系统目录下 `.port` 锁文件无法删除（Windows `Error 1920`）。已将 IDEA 2025.2 系统目录迁移至 `E:\JetBrains\IntelliJIdea2025.2`，并在 `idea.vmoptions` 中显式设置 `-Didea.system.path` 与 `-Didea.log.path`。冷启动与正常退出验证通过，启动失败提示消失，退出后 `.port` 可自动清理。
- **Maven 自定义仓库冷启动（IDEA-377511）**：IDEA 启动早期会回退读取 `%USERPROFILE%\.m2\repository`，导致 JSTL 标签短暂无法解析。已将 Maven 的 `settings.xml` 复制到 `%USERPROFILE%\.m2\settings.xml`，并将 `%USERPROFILE%\.m2\repository` 建立为指向 `D:\Tools\Maven\maven36\mvnRepo` 的目录 Junction，使 IDEA 与命令行 Maven 使用同一本地仓库。
- **JSP 编译报错**：修复 `header.jspf` 中未定义的 `isAdminPage` 以及公共片段嵌套 `<main>` 的问题，31 个页面各自保留唯一 `<main>`；清理 `FrontendPreviewServer` 的无用 import 与冗余初始化，并添加 SQL 检查抑制注解。IDEA 中页面及其公共片段均无红色错误。
- 上述修复后重新执行 `mvn test`、`mvn package` 并通过 IDEA 重新部署，不再出现 JSP 编译或 JSTL 解析错误。

### 8.6 本轮 UI 重构部署与测试库隔离记录

- **部署方式**：使用本机 IntelliJ IDEA `Remote Tomcat - lost-found`（SFTP 到 `/usr/local/tomcat90/lost-found-staging/lost-found`，停止并重新运行）部署；每次部署后核对远端目标 JSP/JSPF/标签/JS/CSS/受影响 class 的 SHA-256 与本地构建一致，并确认 `/health` 连续返回 `UP`。
- **数据库隔离**：远程 `/etc/lost-found/lost-found.env`（权限 `600`）中 `LOST_FOUND_DB_URL` 指向同机 MySQL 8 的专用测试库 `lost_found_test`，`LOST_FOUND_UPLOAD_DIR=/data/lost-found/test-uploads`。原库 `lost_found` 未做结构或数据改动（复核物品总数仍为 15）。
- **模型配置**：远端 `LOST_FOUND_AI_BASE_URL=http://47.120.68.25:65535/v1` （远程模型服务 OpenAI 兼容接口），`LOST_FOUND_AI_MODEL=local-model`，超时 15 秒、重试 1 次、关闭思考模式；API Key 仅存于服务器受保护环境文件，不写入文档、代码或 Git。
- **缓存防护记录**：曾因 SFTP 原地覆盖上传时打开页面导致浏览器缓存了半写入 `app.css`（顶栏配色混杂、内联 sprite 与图标巨大）。已通过全部自有 CSS/JS 加 `?v=` 版本参数、sprite 根节点内联 `display:none`、`<ui:icon>` 内联宽高兜底修复，并用“拦截裸 `app.css` 返回 12KB 残缺 CSS + 24h 强缓存”模拟验证：浏览器对旧裸 URL 请求 0 次，全部页面渲染正常。

## 9. 当前阶段交付状态

- 已完成：阶段 1 数据模型与迁移；阶段 2 后端接口与 AI 集成；阶段 3 前端页面、静态资源与浏览器自测；阶段 4 联调与回归。
- 本阶段修复：IDEA 系统目录与 Maven 自定义仓库冷启动问题；JSP 公共布局中 `isAdminPage` 未定义、嵌套 `<main>` 及标签闭合问题；`my-posts.jsp` 编辑链接的字面路径 IDEA 报错与上下文路径重复拼接；ID > 127 时 `Long` 引用比较导致的所有者权限、浏览历史与 AI 推荐重排缺陷；页脚未贴底、`datetime-local` 默认占位不友好、发布页描述引导不足及 AI 辅助检查提交格式错误/分类不匹配；`FrontendPreviewServer` 的编译告警；编辑页详细描述/联系方式等字段不回显；重复认领因异常 cause 丢失误报 500 `DATABASE_ERROR`；公告表初始为空且后台首页缺少公告管理入口。
- 本轮修复：编辑页改为按 `itemId` 服务端加载并完整回显全部字段（非所有者 403、不可编辑状态 409，未选新图保留旧图）；`TransactionManager` 保留 `SQLException` cause，`ClaimService` 提交前检查活动认领并返回 409 `CLAIM_EXISTS`，数据库唯一键继续兜底；首次启动自动创建欢迎公告，管理后台工作台增加“公告管理”入口，并补齐公告发布/编辑/下线/重发/删除生命周期测试。
- 最新界面与样式清理：后台工作台移除与导航、“物品审核”卡片重复的“处理待审核”按钮；修复 `header.jspf` 在 Servlet 转发后因 `requestURI` 变化导致 `isAdminPage` 恒为 false 的问题（优先读取 `javax.servlet.forward.request_uri`，恢复后台导航与“更多管理”下拉）；`app.css` 用标准 `color: transparent` 替代 IDEA 无法识别的 `::-webkit-datetime-edit` 隐藏空值时间占位，Edge 截图验证空值/有值状态均正常且日历图标保留；`FrontendPageCompilationTest` 增加对应回归断言。
- 最新本地自测：12 个测试套件、22 项测试、0 失败、0 错误；实时 AI 连通性用例按环境变量跳过 1 项，并已在本地模型服务启动后单独验证通过；`mvn package` 生成 `target/lost-found.war`。
- 远程验证：IDEA 远程部署成功（编译 0 错误）；`/health` 返回 `UP`；端到端接口联调 66/66 通过；高 ID 修复后远程回归 22/22 通过；页面与 AI 预览浏览器回归 33/33 通过；Edge 三视口历史回归 144/144 通过；真实 AI 预览为非降级结果；本轮修复后远程 Edge 浏览器回归 59/59 通过（编辑回显、重复认领 409、公告全生命周期）；后台导航与时间样式清理后远程增量回归 22/22 通过（后台导航、去重入口、时间占位 CSS）。
- 生产发布验证：远程部署与本地构建一致（107 个 class、39 个 Web 文件哈希一致）；生产 Edge 浏览器回归 74/74 通过，真实 AI 预览为非降级结果；测试数据清理 22 行、复查 0 行，演示数据计数前后完全一致。
- 数据清理：远程测试数据已全部清理，`REMAINING_ROWS=0`。
- 当前状态：业务基线阶段 1–4 及 **UI 视觉重构阶段 1–6**（含表单交互增强、缓存版本参数、对比度与 skip-link 收口）均已实现并完成远端部署自测；相关文档已同步至最新结构。远程访问地址 `http://10.236.29.121:8080/lost-found` 当前连接测试库 `lost_found_test`，原库 `lost_found` 未改动（物品数仍为 15）。
- UI 重构最终本地自测：13 个测试套件 **33 项测试全部通过（0 失败、0 错误、0 跳过）**，`mvn package` 生成 `target/lost-found.war`；远端部署文件 SHA-256 与本地一致，`/health` 返回 `UP`。
