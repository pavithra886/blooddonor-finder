-- Migration: Persistent User-Specific AI Blood Guide Chat History
USE `blood_donor_finder`;

CREATE TABLE IF NOT EXISTS `ai_conversations` (
    `id` VARCHAR(64) PRIMARY KEY,
    `user_id` INT NOT NULL,
    `title` VARCHAR(200) NOT NULL DEFAULT 'New Blood Guide Chat',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_ai_conv_user` (`user_id`, `updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ai_messages` (
    `id` VARCHAR(64) PRIMARY KEY,
    `conversation_id` VARCHAR(64) NOT NULL,
    `role` ENUM('user', 'model') NOT NULL,
    `content` TEXT NOT NULL,
    `disclaimer` TEXT NULL,
    `is_emergency` TINYINT(1) NOT NULL DEFAULT 0,
    `sources_json` JSON NULL,
    `followups_json` JSON NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`conversation_id`) REFERENCES `ai_conversations`(`id`) ON DELETE CASCADE,
    INDEX `idx_ai_msg_conv` (`conversation_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

