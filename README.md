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
| `LOST_FOUND_DB_URL` | MySQL JDBC URL，数据库为 `lost_found` |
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

集成测试通过以下环境变量连接固定开发库；未配置时相关测试自动跳过。测试记录测试前最大主键，结束后仅删除本次新增数据：

```powershell
$env:LOST_FOUND_DB_URL = 'jdbc:mysql://<host>:3306/lost_found?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
$env:LOST_FOUND_DB_USER = '<user>'
$env:LOST_FOUND_DB_PASSWORD = '<password>'
mvn test
```

测试覆盖：

- BCrypt、参数校验、JSON 解析、六维规则评分和 AI 规则降级。
- OpenAI 兼容 HTTP 请求、鉴权头、响应解析、超时节点和重试。
- CSRF 校验、匿名认证跳转和管理员权限边界。
- 真实 MySQL 的注册登录、发布审核、图片读写、搜索、收藏、留言、举报、匹配、认领交接、AI 失败降级、密码重置、强制改密和统计。
- 使用嵌入式 Tomcat 9 执行 `/health`、`/api/csrf`、注册登录、AI 预览、401/403 和 CSRF 拒绝的真实 HTTP 验证。

## 7. 当前阶段交付状态

- 已完成：阶段 1 数据模型与迁移；阶段 2 后端接口、规则匹配、AI 接口封装与规则降级。
- 当前状态：后端接口测试与 WAR 打包通过，未进行远程部署。
- 下一阶段：经确认后进入前端页面，实现 `WEB-INF/jsp` 下的用户端与后台响应式页面；本轮不提前开发 JSP。
