-- Blood Donor Finder Database Schema
-- Compatible with MySQL 5.7+ / 8.0+ / MariaDB 10.3+

CREATE DATABASE IF NOT EXISTS `blooddonor_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `blooddonor_db`;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS `users` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `full_name` VARCHAR(100) NOT NULL,
    `phone` VARCHAR(25) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NULL,
    `email` VARCHAR(100) NULL UNIQUE,
    `blood_group` VARCHAR(5) NOT NULL,
    `age` INT NOT NULL DEFAULT 28,
    `gender` VARCHAR(20) NOT NULL DEFAULT 'Other',
    `area` VARCHAR(150) NOT NULL DEFAULT 'Indiranagar, Bengaluru',
    `current_role` ENUM('Donor', 'Recipient') NOT NULL DEFAULT 'Recipient',
    `avatar_url` VARCHAR(255) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_phone` (`phone`),
    INDEX `idx_blood_group` (`blood_group`),
    INDEX `idx_role` (`current_role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. API Tokens (Bearer Auth)
CREATE TABLE IF NOT EXISTS `api_tokens` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `token` VARCHAR(128) NOT NULL UNIQUE,
    `expires_at` DATETIME NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_token` (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. OTP Codes (For SMS verification simulation)
CREATE TABLE IF NOT EXISTS `otp_codes` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `phone` VARCHAR(25) NOT NULL,
    `code` VARCHAR(10) NOT NULL,
    `expires_at` DATETIME NOT NULL,
    `is_used` TINYINT(1) DEFAULT 0,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_phone_code` (`phone`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Donor Profiles
CREATE TABLE IF NOT EXISTS `donor_profiles` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL UNIQUE,
    `initials` VARCHAR(5) NOT NULL,
    `is_available` TINYINT(1) DEFAULT 1,
    `geofence_active` TINYINT(1) DEFAULT 1,
    `alert_radius_km` FLOAT DEFAULT 5.0,
    `distance_km` DOUBLE DEFAULT 1.2,
    `latitude` DECIMAL(10, 7) DEFAULT 12.9784,
    `longitude` DECIMAL(10, 7) DEFAULT 77.6408,
    `score` INT DEFAULT 95,
    `last_donation` VARCHAR(50) DEFAULT '15 Jun 2026',
    `days_rested` INT DEFAULT 120,
    `bio` TEXT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_available` (`is_available`),
    INDEX `idx_score` (`score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Hospital Facilities & Blood Banks
CREATE TABLE IF NOT EXISTS `hospital_facilities` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `facility_code` VARCHAR(20) NOT NULL UNIQUE,
    `name` VARCHAR(150) NOT NULL,
    `distance_km` DOUBLE DEFAULT 1.2,
    `facility_type` VARCHAR(80) NOT NULL,
    `open_hours` VARCHAR(80) NOT NULL,
    `phone` VARCHAR(25) NOT NULL,
    `latitude` DECIMAL(10, 7) DEFAULT 12.9716,
    `longitude` DECIMAL(10, 7) DEFAULT 77.6412,
    `address` VARCHAR(255) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Blood Requests
CREATE TABLE IF NOT EXISTS `blood_requests` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `request_code` VARCHAR(20) NOT NULL UNIQUE,
    `recipient_user_id` INT NOT NULL,
    `recipient_name` VARCHAR(100) NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `units` INT NOT NULL DEFAULT 1,
    `hospital_name` VARCHAR(150) NOT NULL,
    `needed_by_time` VARCHAR(100) NOT NULL,
    `urgency` ENUM('ROUTINE', 'URGENT', 'CRITICAL') NOT NULL DEFAULT 'URGENT',
    `status` ENUM('PENDING', 'ACCEPTED', 'FULFILLED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    `alert_radius_km` INT DEFAULT 3,
    `notified_count` INT DEFAULT 8,
    `contact_phone` VARCHAR(25) NOT NULL,
    `accepted_donor_id` INT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`recipient_user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`accepted_donor_id`) REFERENCES `users`(`id`) ON DELETE SET NULL,
    INDEX `idx_request_status` (`status`),
    INDEX `idx_req_blood_group` (`blood_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Donation History Records
CREATE TABLE IF NOT EXISTS `donation_records` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `record_code` VARCHAR(20) NOT NULL UNIQUE,
    `user_id` INT NOT NULL,
    `donation_date` VARCHAR(50) NOT NULL,
    `facility_name` VARCHAR(150) NOT NULL,
    `donation_type` VARCHAR(50) DEFAULT 'Whole blood',
    `units` INT DEFAULT 1,
    `source_tag` VARCHAR(50) DEFAULT 'Self-reported',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_user_donations` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Notifications
CREATE TABLE IF NOT EXISTS `notifications` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `notification_code` VARCHAR(20) NOT NULL UNIQUE,
    `user_id` INT NOT NULL,
    `title` VARCHAR(150) NOT NULL,
    `message` TEXT NOT NULL,
    `time_ago` VARCHAR(50) NOT NULL,
    `is_read` TINYINT(1) DEFAULT 0,
    `icon_type` VARCHAR(30) DEFAULT 'heart',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_user_notifications` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Donor Alert Settings
CREATE TABLE IF NOT EXISTS `donor_settings` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL UNIQUE,
    `nearby_requests_alert` TINYINT(1) DEFAULT 1,
    `urgent_alerts` TINYINT(1) DEFAULT 1,
    `sound_vibration` TINYINT(1) DEFAULT 1,
    `alert_radius_km` FLOAT DEFAULT 3.0,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

