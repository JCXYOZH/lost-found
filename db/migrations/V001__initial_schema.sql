SET NAMES utf8mb4;
SET time_zone = '+08:00';

CREATE TABLE IF NOT EXISTS `schema_migration` (
  `version` VARCHAR(32) NOT NULL COMMENT '迁移版本号',
  `description` VARCHAR(255) NOT NULL COMMENT '迁移说明',
  `checksum` CHAR(64) NULL COMMENT '迁移文件 SHA-256',
  `applied_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '执行时间',
  PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据库迁移记录';

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password_hash` VARCHAR(100) NOT NULL,
  `nickname` VARCHAR(50) NOT NULL,
  `email` VARCHAR(120) NULL,
  `phone` VARCHAR(30) NULL,
  `avatar_path` VARCHAR(255) NULL,
  `role` VARCHAR(16) NOT NULL DEFAULT 'user',
  `status` VARCHAR(16) NOT NULL DEFAULT 'normal',
  `must_change_password` TINYINT(1) NOT NULL DEFAULT 0,
  `last_login_time` DATETIME(3) NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  UNIQUE KEY `uk_sys_user_email` (`email`),
  UNIQUE KEY `uk_sys_user_phone` (`phone`),
  KEY `idx_sys_user_status_role` (`status`, `role`),
  CONSTRAINT `chk_sys_user_role` CHECK (`role` IN ('user', 'admin')),
  CONSTRAINT `chk_sys_user_status` CHECK (`status` IN ('normal', 'disabled')),
  CONSTRAINT `chk_sys_user_must_change` CHECK (`must_change_password` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户';

CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(80) NOT NULL,
  `description` VARCHAR(255) NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `sort_no` INT UNSIGNED NOT NULL DEFAULT 0,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_name` (`name`),
  KEY `idx_category_status_sort` (`status`, `sort_no`),
  CONSTRAINT `chk_category_status` CHECK (`status` IN ('active', 'disabled'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物品分类';

CREATE TABLE IF NOT EXISTS `campus_location` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(255) NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `sort_no` INT UNSIGNED NOT NULL DEFAULT 0,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_campus_location_name` (`name`),
  KEY `idx_campus_location_status_sort` (`status`, `sort_no`),
  CONSTRAINT `chk_campus_location_status` CHECK (`status` IN ('active', 'disabled'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='校园地点字典';

CREATE TABLE IF NOT EXISTS `item` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `category_id` BIGINT UNSIGNED NOT NULL,
  `location_id` BIGINT UNSIGNED NOT NULL,
  `location_detail` VARCHAR(120) NULL,
  `item_type` VARCHAR(8) NOT NULL,
  `title` VARCHAR(120) NOT NULL,
  `description` TEXT NOT NULL,
  `keywords` JSON NULL,
  `event_time` DATETIME(3) NOT NULL COMMENT '失物为丢失时间，拾物为拾取时间',
  `color` VARCHAR(50) NULL,
  `brand` VARCHAR(80) NULL,
  `contact_info` VARCHAR(200) NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending',
  `review_reason` VARCHAR(500) NULL,
  `missing_fields` JSON NULL,
  `reviewed_by` BIGINT UNSIGNED NULL,
  `reviewed_at` DATETIME(3) NULL,
  `deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_item_browse` (`status`, `deleted`, `item_type`, `created_at`),
  KEY `idx_item_event` (`status`, `deleted`, `event_time`),
  KEY `idx_item_category` (`category_id`, `status`, `deleted`),
  KEY `idx_item_location` (`location_id`, `status`, `deleted`),
  KEY `idx_item_user` (`user_id`, `created_at`),
  KEY `fk_item_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_item_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_item_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_item_location` FOREIGN KEY (`location_id`) REFERENCES `campus_location` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_item_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_item_type` CHECK (`item_type` IN ('LOST', 'FOUND')),
  CONSTRAINT `chk_item_status` CHECK (`status` IN ('pending', 'published', 'matched', 'claimed', 'completed', 'closed', 'rejected')),
  CONSTRAINT `chk_item_deleted` CHECK (`deleted` IN (0, 1)),
  CONSTRAINT `chk_item_title_not_blank` CHECK (CHAR_LENGTH(TRIM(`title`)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统一的失物与拾物信息';

CREATE TABLE IF NOT EXISTS `item_image` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `item_id` BIGINT UNSIGNED NOT NULL,
  `relative_path` VARCHAR(255) NOT NULL,
  `original_name` VARCHAR(255) NOT NULL,
  `mime_type` VARCHAR(80) NOT NULL,
  `file_size` INT UNSIGNED NOT NULL,
  `sort_no` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  `deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_item_image_item` (`item_id`, `deleted`, `sort_no`),
  CONSTRAINT `fk_item_image_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_item_image_size` CHECK (`file_size` BETWEEN 1 AND 2097152),
  CONSTRAINT `chk_item_image_sort` CHECK (`sort_no` BETWEEN 0 AND 2),
  CONSTRAINT `chk_item_image_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物品图片';

CREATE TABLE IF NOT EXISTS `claim` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `item_id` BIGINT UNSIGNED NOT NULL,
  `claimant_id` BIGINT UNSIGNED NOT NULL,
  `claim_reason` VARCHAR(1000) NOT NULL,
  `proof_text` VARCHAR(2000) NOT NULL,
  `risk_level` VARCHAR(8) NULL,
  `risk_reason` VARCHAR(1000) NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending',
  `review_reason` VARCHAR(500) NULL,
  `reviewed_by` BIGINT UNSIGNED NULL,
  `reviewed_at` DATETIME(3) NULL,
  `active_marker` TINYINT GENERATED ALWAYS AS (CASE WHEN `status` IN ('pending', 'approved') THEN 1 ELSE NULL END) STORED,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_claim_active_item_user` (`item_id`, `claimant_id`, `active_marker`),
  KEY `idx_claim_status` (`status`, `created_at`),
  KEY `idx_claim_claimant` (`claimant_id`, `created_at`),
  KEY `idx_claim_item_status` (`item_id`, `status`, `created_at`),
  KEY `fk_claim_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_claim_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_claim_claimant` FOREIGN KEY (`claimant_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_claim_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_claim_status` CHECK (`status` IN ('pending', 'approved', 'rejected', 'canceled')),
  CONSTRAINT `chk_claim_risk` CHECK (`risk_level` IS NULL OR `risk_level` IN ('low', 'medium', 'high'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='认领申请';

CREATE TABLE IF NOT EXISTS `comment` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `item_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `content` VARCHAR(1000) NOT NULL,
  `sensitive_words` JSON NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'visible',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_comment_item_status` (`item_id`, `status`, `created_at`),
  KEY `idx_comment_user` (`user_id`, `created_at`),
  CONSTRAINT `fk_comment_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_comment_status` CHECK (`status` IN ('visible', 'deleted')),
  CONSTRAINT `chk_comment_content_not_blank` CHECK (CHAR_LENGTH(TRIM(`content`)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物品留言';

CREATE TABLE IF NOT EXISTS `favorite` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `item_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite_user_item` (`user_id`, `item_id`),
  KEY `idx_favorite_item` (`item_id`, `created_at`),
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_favorite_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏记录';

CREATE TABLE IF NOT EXISTS `notice` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(120) NOT NULL,
  `content` TEXT NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'draft',
  `publisher_id` BIGINT UNSIGNED NOT NULL,
  `published_at` DATETIME(3) NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_notice_status_published` (`status`, `published_at`),
  KEY `idx_notice_publisher` (`publisher_id`),
  CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_notice_status` CHECK (`status` IN ('draft', 'published', 'offline'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='平台公告';

CREATE TABLE IF NOT EXISTS `report` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `reporter_id` BIGINT UNSIGNED NOT NULL,
  `item_id` BIGINT UNSIGNED NULL,
  `comment_id` BIGINT UNSIGNED NULL,
  `reason` VARCHAR(120) NOT NULL,
  `description` VARCHAR(1000) NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending',
  `process_result` VARCHAR(500) NULL,
  `processed_by` BIGINT UNSIGNED NULL,
  `processed_at` DATETIME(3) NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_report_reporter_item` (`reporter_id`, `item_id`),
  UNIQUE KEY `uk_report_reporter_comment` (`reporter_id`, `comment_id`),
  KEY `idx_report_status` (`status`, `created_at`),
  KEY `fk_report_comment` (`comment_id`),
  KEY `fk_report_processor` (`processed_by`),
  CONSTRAINT `fk_report_reporter` FOREIGN KEY (`reporter_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_comment` FOREIGN KEY (`comment_id`) REFERENCES `comment` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_processor` FOREIGN KEY (`processed_by`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_report_status` CHECK (`status` IN ('pending', 'processed', 'rejected')),
  CONSTRAINT `chk_report_one_target` CHECK (((`item_id` IS NOT NULL) + (`comment_id` IS NOT NULL)) = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='内容举报';

CREATE TABLE IF NOT EXISTS `match_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `lost_item_id` BIGINT UNSIGNED NOT NULL,
  `found_item_id` BIGINT UNSIGNED NOT NULL,
  `match_score` DECIMAL(5,2) NOT NULL,
  `match_reason` VARCHAR(2000) NULL,
  `source` VARCHAR(16) NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending',
  `confirmed_by` BIGINT UNSIGNED NULL,
  `confirmed_at` DATETIME(3) NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_match_lost_found` (`lost_item_id`, `found_item_id`),
  KEY `idx_match_status_score` (`status`, `match_score`),
  KEY `fk_match_found_item` (`found_item_id`),
  KEY `fk_match_confirmer` (`confirmed_by`),
  CONSTRAINT `fk_match_lost_item` FOREIGN KEY (`lost_item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_match_found_item` FOREIGN KEY (`found_item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_match_confirmer` FOREIGN KEY (`confirmed_by`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_match_score` CHECK (`match_score` BETWEEN 0 AND 100),
  CONSTRAINT `chk_match_source` CHECK (`source` IN ('rule', 'ai', 'manual')),
  CONSTRAINT `chk_match_status` CHECK (`status` IN ('pending', 'confirmed', 'rejected', 'superseded')),
  CONSTRAINT `chk_match_distinct_items` CHECK (`lost_item_id` <> `found_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='失物拾物匹配记录';

CREATE TABLE IF NOT EXISTS `ai_suggestion` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `scenario` VARCHAR(40) NOT NULL,
  `target_type` VARCHAR(16) NOT NULL,
  `target_id` BIGINT UNSIGNED NOT NULL,
  `category_suggestions` JSON NULL,
  `keywords` JSON NULL,
  `match_score` DECIMAL(5,2) NULL,
  `match_reason` VARCHAR(2000) NULL,
  `risk_level` VARCHAR(8) NULL,
  `risk_reason` VARCHAR(1000) NULL,
  `missing_fields` JSON NULL,
  `sensitive_words` JSON NULL,
  `recommendations` JSON NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending',
  `model_name` VARCHAR(120) NOT NULL,
  `degraded` TINYINT(1) NOT NULL DEFAULT 0,
  `reviewer_id` BIGINT UNSIGNED NULL,
  `review_reason` VARCHAR(500) NULL,
  `reviewed_at` DATETIME(3) NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_ai_suggestion_target` (`target_type`, `target_id`, `scenario`),
  KEY `idx_ai_suggestion_status` (`status`, `created_at`),
  KEY `fk_ai_suggestion_reviewer` (`reviewer_id`),
  CONSTRAINT `fk_ai_suggestion_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_ai_suggestion_scenario` CHECK (`scenario` IN ('ITEM_CLASSIFICATION', 'ITEM_EXTRACTION', 'ITEM_COMPLETENESS', 'MATCH_RECOMMENDATION', 'COMMENT_RISK', 'CLAIM_RISK', 'RECOMMENDATION')),
  CONSTRAINT `chk_ai_suggestion_target_type` CHECK (`target_type` IN ('ITEM', 'CLAIM', 'COMMENT', 'MATCH', 'USER')),
  CONSTRAINT `chk_ai_suggestion_status` CHECK (`status` IN ('pending', 'adopted', 'rejected', 'informational')),
  CONSTRAINT `chk_ai_suggestion_degraded` CHECK (`degraded` IN (0, 1)),
  CONSTRAINT `chk_ai_suggestion_score` CHECK (`match_score` IS NULL OR `match_score` BETWEEN 0 AND 100),
  CONSTRAINT `chk_ai_suggestion_risk` CHECK (`risk_level` IS NULL OR `risk_level` IN ('low', 'medium', 'high'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI 建议及人工处理记录';

CREATE TABLE IF NOT EXISTS `ai_call_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NULL,
  `scenario` VARCHAR(40) NOT NULL,
  `model_name` VARCHAR(120) NOT NULL,
  `duration_ms` INT UNSIGNED NOT NULL,
  `status` VARCHAR(16) NOT NULL,
  `degraded` TINYINT(1) NOT NULL DEFAULT 0,
  `error_message` VARCHAR(1000) NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_ai_call_log_created` (`created_at`),
  KEY `idx_ai_call_log_user` (`user_id`, `created_at`),
  CONSTRAINT `fk_ai_call_log_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_ai_call_log_status` CHECK (`status` IN ('success', 'failure', 'fallback')),
  CONSTRAINT `chk_ai_call_log_degraded` CHECK (`degraded` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI 调用与降级日志';

CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NULL,
  `operation_type` VARCHAR(50) NOT NULL,
  `target_type` VARCHAR(40) NULL,
  `target_id` BIGINT UNSIGNED NULL,
  `request_uri` VARCHAR(255) NULL,
  `ip_address` VARCHAR(45) NULL,
  `result` VARCHAR(16) NOT NULL,
  `detail` JSON NULL,
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_operation_log_created` (`created_at`),
  KEY `idx_operation_log_user` (`user_id`, `created_at`),
  KEY `idx_operation_log_type` (`operation_type`, `created_at`),
  CONSTRAINT `fk_operation_log_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_operation_log_result` CHECK (`result` IN ('success', 'failure'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='关键业务操作日志';

CREATE TABLE IF NOT EXISTS `user_browse_history` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `item_id` BIGINT UNSIGNED NOT NULL,
  `view_count` INT UNSIGNED NOT NULL DEFAULT 1,
  `last_viewed_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_browse_history_user_item` (`user_id`, `item_id`),
  KEY `idx_browse_history_user_time` (`user_id`, `last_viewed_at`),
  KEY `idx_browse_history_item` (`item_id`, `last_viewed_at`),
  CONSTRAINT `fk_browse_history_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_browse_history_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_browse_history_view_count` CHECK (`view_count` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户浏览历史';
