-- SheWell local database initialization schema.
-- Generated from entity classes by scripts/generate-db-init.js.
-- Review before applying to production.

CREATE DATABASE IF NOT EXISTS `she_well` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `she_well`;

CREATE TABLE IF NOT EXISTS `achievement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(255) DEFAULT NULL,
  `name` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `icon` VARCHAR(255) DEFAULT NULL,
  `category` VARCHAR(255) DEFAULT NULL,
  `condition_type` VARCHAR(255) DEFAULT NULL,
  `condition_value` VARCHAR(255) DEFAULT NULL,
  `reward_points` INT DEFAULT NULL,
  `display_order` INT DEFAULT NULL,
  `version` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_achievement_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(255) DEFAULT NULL,
  `type` VARCHAR(255) DEFAULT NULL,
  `cover_image` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `rules` TEXT DEFAULT NULL,
  `start_time` DATETIME DEFAULT NULL,
  `end_time` DATETIME DEFAULT NULL,
  `reward_points` INT DEFAULT NULL,
  `participant_count` INT DEFAULT NULL,
  `max_participants` INT DEFAULT NULL,
  `status` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_activity_status` (`status`),
  KEY `idx_activity_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `baby` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `name` VARCHAR(255) DEFAULT NULL,
  `birth_date` DATE DEFAULT NULL,
  `gender` VARCHAR(255) DEFAULT NULL,
  `birth_height` DECIMAL(12,2) DEFAULT NULL,
  `birth_weight` DECIMAL(12,2) DEFAULT NULL,
  `delivery_type` VARCHAR(255) DEFAULT NULL,
  `blood_type` VARCHAR(255) DEFAULT NULL,
  `birth_order` INT DEFAULT NULL,
  `is_primary` INT DEFAULT 0,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_baby_user_id` (`user_id`),
  KEY `idx_baby_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(255) DEFAULT NULL,
  `image_url` VARCHAR(255) DEFAULT NULL,
  `link_type` VARCHAR(255) DEFAULT NULL,
  `link_value` VARCHAR(255) DEFAULT NULL,
  `sort_order` INT DEFAULT NULL,
  `start_time` DATETIME DEFAULT NULL,
  `end_time` DATETIME DEFAULT NULL,
  `status` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_banner_status` (`status`),
  KEY `idx_banner_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `bbt_temp_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `measure_date` DATE DEFAULT NULL,
  `temperature` DECIMAL(12,2) DEFAULT NULL,
  `measurement_time` VARCHAR(255) DEFAULT NULL,
  `measurement_method` VARCHAR(255) DEFAULT NULL,
  `sleep_quality` INT DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_bbt_temp_record_user_id` (`user_id`),
  KEY `idx_bbt_temp_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `body_metrics_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `record_date` DATE DEFAULT NULL,
  `metric_type` VARCHAR(255) DEFAULT NULL,
  `metric_value` DECIMAL(12,2) DEFAULT NULL,
  `unit` VARCHAR(255) DEFAULT NULL,
  `source` VARCHAR(255) DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_body_metrics_record_user_id` (`user_id`),
  KEY `idx_body_metrics_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `checkin_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `habit_id` BIGINT DEFAULT NULL,
  `checkin_date` DATE DEFAULT NULL,
  `value` VARCHAR(255) DEFAULT NULL,
  `symptom` VARCHAR(255) DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `mood` VARCHAR(255) DEFAULT NULL,
  `emotion` VARCHAR(255) DEFAULT NULL,
  `sleep_quality` VARCHAR(255) DEFAULT NULL,
  `exercise_type` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_checkin_record_user_id` (`user_id`),
  KEY `idx_checkin_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `checkup_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `pregnancy_id` BIGINT DEFAULT NULL,
  `checkup_date` DATE DEFAULT NULL,
  `gestational_week` INT DEFAULT NULL,
  `hospital` VARCHAR(255) DEFAULT NULL,
  `doctor` VARCHAR(255) DEFAULT NULL,
  `diagnosis` VARCHAR(255) DEFAULT NULL,
  `attachments` TEXT DEFAULT NULL,
  `next_appointment` DATE DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_checkup_record_user_id` (`user_id`),
  KEY `idx_checkup_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `community_answer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `question_id` BIGINT DEFAULT NULL,
  `user_id` BIGINT DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `images` TEXT DEFAULT NULL,
  `like_count` INT DEFAULT NULL,
  `is_adopted` TINYINT(1) DEFAULT 0,
  `adopted_time` DATETIME DEFAULT NULL,
  `status` VARCHAR(255) DEFAULT NULL,
  `expert_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_community_answer_user_id` (`user_id`),
  KEY `idx_community_answer_status` (`status`),
  KEY `idx_community_answer_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `community_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT DEFAULT NULL,
  `user_id` BIGINT DEFAULT NULL,
  `parent_id` BIGINT DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `like_count` INT DEFAULT NULL,
  `reply_count` INT DEFAULT NULL,
  `status` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_community_comment_user_id` (`user_id`),
  KEY `idx_community_comment_status` (`status`),
  KEY `idx_community_comment_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `community_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `topic_id` BIGINT DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `images` TEXT DEFAULT NULL,
  `video_url` VARCHAR(255) DEFAULT NULL,
  `topic_ids` VARCHAR(255) DEFAULT NULL,
  `like_count` INT DEFAULT NULL,
  `comment_count` INT DEFAULT NULL,
  `collect_count` INT DEFAULT NULL,
  `share_count` INT DEFAULT NULL,
  `status` INT DEFAULT 0,
  `is_top` INT DEFAULT 0,
  `is_essence` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_community_post_user_id` (`user_id`),
  KEY `idx_community_post_status` (`status`),
  KEY `idx_community_post_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `community_question` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `images` TEXT DEFAULT NULL,
  `category` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(255) DEFAULT NULL,
  `is_anonymous` TINYINT(1) DEFAULT 0,
  `is_top` TINYINT(1) DEFAULT 0,
  `is_essence` TINYINT(1) DEFAULT 0,
  `view_count` INT DEFAULT NULL,
  `answer_count` INT DEFAULT NULL,
  `like_count` INT DEFAULT NULL,
  `collect_count` INT DEFAULT NULL,
  `accepted_answer_id` BIGINT DEFAULT NULL,
  `last_answer_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_community_question_user_id` (`user_id`),
  KEY `idx_community_question_status` (`status`),
  KEY `idx_community_question_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `community_topic` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `cover_image` VARCHAR(255) DEFAULT NULL,
  `post_count` INT DEFAULT NULL,
  `follow_count` INT DEFAULT NULL,
  `status` INT DEFAULT 0,
  `sort_order` INT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_community_topic_status` (`status`),
  KEY `idx_community_topic_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `discovery` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(255) DEFAULT NULL,
  `sub_title` VARCHAR(255) DEFAULT NULL,
  `cover_image` VARCHAR(255) DEFAULT NULL,
  `link_url` VARCHAR(255) DEFAULT NULL,
  `link_type` VARCHAR(255) DEFAULT NULL,
  `sort_order` INT DEFAULT NULL,
  `status` VARCHAR(255) DEFAULT NULL,
  `start_time` DATETIME DEFAULT NULL,
  `end_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_discovery_status` (`status`),
  KEY `idx_discovery_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `expert` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `real_name` VARCHAR(255) DEFAULT NULL,
  `specialty` VARCHAR(255) DEFAULT NULL,
  `hospital` VARCHAR(255) DEFAULT NULL,
  `department` VARCHAR(255) DEFAULT NULL,
  `professional_title` VARCHAR(255) DEFAULT NULL,
  `license_image` VARCHAR(255) DEFAULT NULL,
  `certification_status` VARCHAR(255) DEFAULT NULL,
  `intro` TEXT DEFAULT NULL,
  `avatar_url` VARCHAR(255) DEFAULT NULL,
  `answer_count` INT DEFAULT NULL,
  `follow_count` INT DEFAULT NULL,
  `rating` DECIMAL(12,2) DEFAULT NULL,
  `status` INT DEFAULT 0,
  `apply_time` DATETIME DEFAULT NULL,
  `certify_time` DATETIME DEFAULT NULL,
  `reject_reason` TEXT DEFAULT NULL,
  `reject_count` INT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_expert_user_id` (`user_id`),
  KEY `idx_expert_status` (`status`),
  KEY `idx_expert_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `expert_answer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `question_id` BIGINT DEFAULT NULL,
  `expert_id` BIGINT DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `images` TEXT DEFAULT NULL,
  `is_adopted` INT DEFAULT 0,
  `like_count` INT DEFAULT NULL,
  `status` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_expert_answer_status` (`status`),
  KEY `idx_expert_answer_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `expert_question` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `expert_id` BIGINT DEFAULT NULL,
  `category` VARCHAR(255) DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `images` TEXT DEFAULT NULL,
  `status` VARCHAR(255) DEFAULT NULL,
  `is_anonymous` INT DEFAULT 0,
  `view_count` INT DEFAULT NULL,
  `answer_count` INT DEFAULT NULL,
  `adopted_answer_id` BIGINT DEFAULT NULL,
  `reward_points` INT DEFAULT NULL,
  `expire_time` DATETIME DEFAULT NULL,
  `closed_at` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_expert_question_user_id` (`user_id`),
  KEY `idx_expert_question_status` (`status`),
  KEY `idx_expert_question_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `fertility_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `record_date` DATE DEFAULT NULL,
  `level` VARCHAR(255) DEFAULT NULL,
  `score` VARCHAR(255) DEFAULT NULL,
  `factors` VARCHAR(255) DEFAULT NULL,
  `suggestions` VARCHAR(255) DEFAULT NULL,
  `cycle_length` VARCHAR(255) DEFAULT NULL,
  `ovulation_status` VARCHAR(255) DEFAULT NULL,
  `conception_chance` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fertility_record_user_id` (`user_id`),
  KEY `idx_fertility_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `habit` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `name` VARCHAR(255) DEFAULT NULL,
  `icon` VARCHAR(255) DEFAULT NULL,
  `target_type` VARCHAR(255) DEFAULT NULL,
  `target_value` VARCHAR(255) DEFAULT NULL,
  `color` VARCHAR(255) DEFAULT NULL,
  `reminder_time` VARCHAR(255) DEFAULT NULL,
  `reminder_enabled` INT DEFAULT 0,
  `category` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_habit_user_id` (`user_id`),
  KEY `idx_habit_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `health_report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `report_type` VARCHAR(255) DEFAULT NULL,
  `period_start` DATE DEFAULT NULL,
  `period_end` DATE DEFAULT NULL,
  `avg_cycle_length` DECIMAL(12,2) DEFAULT NULL,
  `avg_period_length` DECIMAL(12,2) DEFAULT NULL,
  `regularity_score` DECIMAL(12,2) DEFAULT NULL,
  `symptom_summary` TEXT DEFAULT NULL,
  `advice` TEXT DEFAULT NULL,
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_health_report_user_id` (`user_id`),
  KEY `idx_health_report_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `intercourse_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `intercourse_date` DATE DEFAULT NULL,
  `conception_possible` INT DEFAULT NULL,
  `conception_source` INT DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_intercourse_record_user_id` (`user_id`),
  KEY `idx_intercourse_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `knowledge_article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category_id` BIGINT DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `summary` TEXT DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `cover_image` VARCHAR(255) DEFAULT NULL,
  `author` VARCHAR(255) DEFAULT NULL,
  `source` VARCHAR(255) DEFAULT NULL,
  `tags` VARCHAR(255) DEFAULT NULL,
  `read_count` INT DEFAULT NULL,
  `like_count` INT DEFAULT NULL,
  `collect_count` INT DEFAULT NULL,
  `status` INT DEFAULT 0,
  `publish_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_knowledge_article_status` (`status`),
  KEY `idx_knowledge_article_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `knowledge_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) DEFAULT NULL,
  `parent_id` BIGINT DEFAULT NULL,
  `sort_order` INT DEFAULT NULL,
  `icon` VARCHAR(255) DEFAULT NULL,
  `type` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_knowledge_category_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `type` VARCHAR(255) DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `data` VARCHAR(255) DEFAULT NULL,
  `is_read` INT DEFAULT 0,
  `read_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_notification_user_id` (`user_id`),
  KEY `idx_notification_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ovulation_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `record_date` DATE DEFAULT NULL,
  `ovulation_status` INT DEFAULT NULL,
  `ovulation_way` VARCHAR(255) DEFAULT NULL,
  `confidence` INT DEFAULT NULL,
  `temperature` DECIMAL(12,2) DEFAULT NULL,
  `lh_surge` INT DEFAULT NULL,
  `follicular_size` DECIMAL(12,2) DEFAULT NULL,
  `symptoms` VARCHAR(255) DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ovulation_record_user_id` (`user_id`),
  KEY `idx_ovulation_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `period_prediction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `predicted_start_date` DATE DEFAULT NULL,
  `predicted_end_date` DATE DEFAULT NULL,
  `predicted_next_date` DATE DEFAULT NULL,
  `fertile_start_date` DATE DEFAULT NULL,
  `fertile_end_date` DATE DEFAULT NULL,
  `ovulation_date` DATE DEFAULT NULL,
  `cycle_length` INT DEFAULT NULL,
  `period_length` INT DEFAULT NULL,
  `prediction_confidence` DECIMAL(12,2) DEFAULT NULL,
  `last_calculated` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_period_prediction_user_id` (`user_id`),
  KEY `idx_period_prediction_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `period_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `duration` INT DEFAULT 0,
  `flow_level` INT DEFAULT 0,
  `symptoms` VARCHAR(255) DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `is_physical_delete` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_period_record_user_id` (`user_id`),
  KEY `idx_period_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `period_stats` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `stat_month` VARCHAR(255) DEFAULT NULL,
  `actual_days` INT DEFAULT NULL,
  `predicted_days` INT DEFAULT NULL,
  `cycle_length` INT DEFAULT NULL,
  `period_length` INT DEFAULT NULL,
  `regularity_score` DECIMAL(12,2) DEFAULT NULL,
  `flow_distribution` TEXT DEFAULT NULL,
  `symptoms_summary` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_period_stats_user_id` (`user_id`),
  KEY `idx_period_stats_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `post_audit_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT DEFAULT NULL,
  `auditor_id` BIGINT DEFAULT NULL,
  `action` VARCHAR(255) DEFAULT NULL,
  `reason` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_audit_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `post_collect` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `target_type` VARCHAR(255) DEFAULT NULL,
  `target_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_collect_user_id` (`user_id`),
  KEY `idx_post_collect_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `post_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `target_type` VARCHAR(255) DEFAULT NULL,
  `target_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_like_user_id` (`user_id`),
  KEY `idx_post_like_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pregnancy_diary` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `pregnancy_id` BIGINT DEFAULT NULL,
  `record_date` DATE DEFAULT NULL,
  `weight` DECIMAL(12,2) DEFAULT NULL,
  `blood_pressure_systolic` INT DEFAULT NULL,
  `blood_pressure_diastolic` INT DEFAULT NULL,
  `blood_sugar` DECIMAL(12,2) DEFAULT NULL,
  `fetal_movement_count` INT DEFAULT NULL,
  `mood` VARCHAR(255) DEFAULT NULL,
  `symptoms` VARCHAR(255) DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_pregnancy_diary_user_id` (`user_id`),
  KEY `idx_pregnancy_diary_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pregnancy_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `last_period_start` DATE DEFAULT NULL,
  `due_date` DATE DEFAULT NULL,
  `conception_date` DATE DEFAULT NULL,
  `current_week` INT DEFAULT 0,
  `current_day` INT DEFAULT 0,
  `pregnancy_status` VARCHAR(255) DEFAULT NULL,
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `end_reason` VARCHAR(255) DEFAULT NULL,
  `baby_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_pregnancy_record_user_id` (`user_id`),
  KEY `idx_pregnancy_record_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `reminder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `type` VARCHAR(255) DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `content` TEXT DEFAULT NULL,
  `remind_time` VARCHAR(255) DEFAULT NULL,
  `remind_days` INT DEFAULT NULL,
  `enabled` TINYINT(1) DEFAULT 0,
  `cycle_phase` INT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_reminder_user_id` (`user_id`),
  KEY `idx_reminder_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `config_key` VARCHAR(255) DEFAULT NULL,
  `config_value` VARCHAR(255) DEFAULT NULL,
  `remark` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_system_config_create_time` (`create_time`),
  UNIQUE KEY `uk_system_config_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(255) DEFAULT NULL,
  `password` VARCHAR(255) DEFAULT NULL,
  `phone` VARCHAR(255) DEFAULT NULL,
  `avatar` VARCHAR(255) DEFAULT NULL,
  `status` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `nickname` VARCHAR(255) DEFAULT NULL,
  `current_mode` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_status` (`status`),
  KEY `idx_user_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_achievement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `achievement_id` BIGINT DEFAULT NULL,
  `status` INT DEFAULT 0,
  `progress_current` INT DEFAULT 0,
  `progress_target` INT DEFAULT 0,
  `earned_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_achievement_user_id` (`user_id`),
  KEY `idx_user_achievement_status` (`status`),
  KEY `idx_user_achievement_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_audit_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `action_type` VARCHAR(255) DEFAULT NULL,
  `target_type` VARCHAR(255) DEFAULT NULL,
  `target_id` BIGINT DEFAULT NULL,
  `ip` VARCHAR(255) DEFAULT NULL,
  `user_agent` VARCHAR(255) DEFAULT NULL,
  `detail` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_audit_log_user_id` (`user_id`),
  KEY `idx_user_audit_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_collect` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `target_type` VARCHAR(255) DEFAULT NULL,
  `target_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_collect_user_id` (`user_id`),
  KEY `idx_user_collect_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_follow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `target_user_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_follow_user_id` (`user_id`),
  KEY `idx_user_follow_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_mode` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `current_mode` VARCHAR(255) DEFAULT NULL,
  `cycle_length` INT DEFAULT NULL,
  `period_duration` INT DEFAULT NULL,
  `last_period_date` DATE DEFAULT NULL,
  `remind_time` VARCHAR(255) DEFAULT NULL,
  `notify_enabled` TINYINT(1) DEFAULT 0,
  `cycle_reminder_days` INT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_mode_user_id` (`user_id`),
  KEY `idx_user_mode_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_profile` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `nickname` VARCHAR(255) DEFAULT NULL,
  `birthday` DATE DEFAULT NULL,
  `height` DECIMAL(12,2) DEFAULT NULL,
  `weight` DECIMAL(12,2) DEFAULT NULL,
  `blood_type` VARCHAR(255) DEFAULT NULL,
  `menstrual_cycle` INT DEFAULT NULL,
  `period_duration` INT DEFAULT NULL,
  `last_period_date` DATE DEFAULT NULL,
  `avatar_url` VARCHAR(255) DEFAULT NULL,
  `intro` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_profile_user_id` (`user_id`),
  KEY `idx_user_profile_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_read_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `target_type` VARCHAR(255) DEFAULT NULL,
  `target_id` BIGINT DEFAULT NULL,
  `read_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_read_history_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_role_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `from_role` VARCHAR(255) DEFAULT NULL,
  `to_role` VARCHAR(255) DEFAULT NULL,
  `switch_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_role_history_user_id` (`user_id`),
  KEY `idx_user_role_history_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_settings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `reminder_enabled` INT DEFAULT 0,
  `reminder_time` VARCHAR(255) DEFAULT NULL,
  `period_reminder_days` INT DEFAULT NULL,
  `ovul_reminder` INT DEFAULT NULL,
  `push_enabled` INT DEFAULT NULL,
  `theme` VARCHAR(255) DEFAULT NULL,
  `language` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_settings_user_id` (`user_id`),
  KEY `idx_user_settings_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `admin_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(255) DEFAULT '管理员',
  `status` INT DEFAULT 1 COMMENT '1=启用 0=禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `post_report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `post_id` BIGINT DEFAULT NULL,
  `reason` VARCHAR(500) DEFAULT NULL,
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/resolved/dismissed',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_report_post_id` (`post_id`),
  KEY `idx_post_report_user_id` (`user_id`),
  KEY `idx_post_report_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sensitive_word` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `word` VARCHAR(100) NOT NULL,
  `status` INT DEFAULT 1 COMMENT '1=启用 0=禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sensitive_word` (`word`),
  KEY `idx_sensitive_word_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `activity_registration` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `activity_id` BIGINT DEFAULT NULL,
  `status` VARCHAR(20) DEFAULT 'registered',
  `register_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_registration` (`user_id`, `activity_id`),
  KEY `idx_activity_registration_activity_id` (`activity_id`),
  KEY `idx_activity_registration_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ai_chat_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `question` TEXT DEFAULT NULL,
  `answer` TEXT DEFAULT NULL,
  `context` TEXT DEFAULT NULL,
  `model` VARCHAR(50) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ai_chat_history_user_id` (`user_id`),
  KEY `idx_ai_chat_history_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
