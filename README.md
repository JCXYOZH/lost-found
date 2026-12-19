# 拾光——校园失物招领与智能匹配平台

本项目采用原生 JSP、Servlet、JavaBean、JDBC、MVC、Session/Cookie 和 EL/JSTL 实现，运行环境固定为 JDK 8、Tomcat 9、MySQL 8，应用上下文为 `/lost-found`。

> 当前进度：阶段 1“数据模型与迁移”。尚未进入后端接口和前端页面开发。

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
- 项目说明统一维护在 README 中，不再单独编写中文项目文档。

## 2. 数据模型

数据库固定使用 `lost_found`，字符集为 `utf8mb4`，排序规则为 `utf8mb4_0900_ai_ci`，存储引擎统一为 InnoDB，时间统一按东八区处理。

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
- 每个迁移文件的 SHA-256 写入 `schema_migration.checksum`。
- 日常迁移测试优先使用事务回滚和测试前缀数据，默认不创建第二个数据库。

当前远程 `lost_found` 数据库已执行 V001–V003，并通过结构、外键、唯一约束、CHECK 约束、种子数据和回滚测试。

## 5. 当前阶段交付状态

- 已完成：统一数据模型、初始迁移、种子数据、字符集与时区约定、约束和索引。
- 待后续阶段：Java 实体与 DAO、事务服务、管理员一次性密码初始化、后端接口、JSP 页面、联调回归。
