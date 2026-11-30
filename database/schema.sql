-- Blood Donor Finder Database Schema
-- Database Name: blood_donor_finder
-- Charset: utf8mb4, Engine: InnoDB

CREATE DATABASE IF NOT EXISTS `blood_donor_finder` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `blood_donor_finder`;

-- Disable foreign key checks during table creation
SET FOREIGN_KEY_CHECKS = 0;

-- 1. Areas (Autocomplete and Geo anchors)
DROP TABLE IF EXISTS `areas`;
CREATE TABLE `areas` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(150) NOT NULL,
    `city` VARCHAR(100) NOT NULL DEFAULT 'Bengaluru',
    `state` VARCHAR(100) NOT NULL DEFAULT 'Karnataka',
    `pincode` VARCHAR(20) NOT NULL,
    `lat` DECIMAL(10, 7) NOT NULL,
    `lng` DECIMAL(10, 7) NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_areas_name` (`name`),
    INDEX `idx_areas_coords` (`lat`, `lng`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Blood Compatibility Matrix (All 8 blood groups)
DROP TABLE IF EXISTS `blood_compatibility`;
CREATE TABLE `blood_compatibility` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `recipient_group` VARCHAR(5) NOT NULL,
    `donor_group` VARCHAR(5) NOT NULL,
    `is_compatible` TINYINT(1) NOT NULL DEFAULT 1,
    `compatibility_score` INT NOT NULL DEFAULT 100, -- 100 = exact match, 70-80 = compatible
    `notes` VARCHAR(255) NULL,
    UNIQUE KEY `uk_compat` (`recipient_group`, `donor_group`),
    INDEX `idx_compat_recipient` (`recipient_group`),
    INDEX `idx_compat_donor` (`donor_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Users Table
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `firebase_uid` VARCHAR(128) NULL UNIQUE,
    `full_name` VARCHAR(120) NOT NULL,
    `email` VARCHAR(120) NULL UNIQUE,
    `phone` VARCHAR(25) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NULL,
    `blood_group` VARCHAR(5) NOT NULL DEFAULT 'O+',
    `age` INT NULL DEFAULT NULL,
    `date_of_birth` DATE NULL,
    `weight_kg` DECIMAL(5, 2) NULL,
    `gender` ENUM('Male', 'Female', 'Other') NOT NULL DEFAULT 'Other',
    `area_id` INT NULL,
    `area_name` VARCHAR(150) NOT NULL DEFAULT 'Indiranagar, Bengaluru',
    `current_role` ENUM('Donor', 'Recipient') NOT NULL DEFAULT 'Recipient',
    `is_available` TINYINT(1) NOT NULL DEFAULT 1,
    `lat` DECIMAL(10, 7) NULL,
    `lng` DECIMAL(10, 7) NULL,
    `location_accuracy` FLOAT NULL,
    `location_updated_at` DATETIME NULL,
    `last_donation_date` DATE NULL,
    `feeling_well_today` TINYINT(1) NULL,
    `recent_illness` TINYINT(1) NULL,
    `recent_medication` TINYINT(1) NULL,
    `medication_details` VARCHAR(255) NULL,
    `tattoo_in_last_6_months` TINYINT(1) NULL,
    `recent_surgery` TINYINT(1) NULL,
    `is_pregnant` TINYINT(1) NULL,
    `chronic_illness` TINYINT(1) NULL,
    `eligibility_assessed_at` DATETIME NULL,
    `eligibility_status` ENUM('NOT_ASSESSED', 'ASSESSMENT_COMPLETED', 'NEEDS_MEDICAL_REVIEW') NOT NULL DEFAULT 'NOT_ASSESSED',
    `fcm_token` VARCHAR(255) NULL,
    `notification_permission` ENUM('granted', 'denied', 'prompt') DEFAULT 'prompt',
    `location_permission` ENUM('granted', 'denied', 'prompt') DEFAULT 'prompt',
    `background_location_permission` ENUM('granted', 'denied', 'prompt') DEFAULT 'prompt',
    `avatar_url` VARCHAR(255) NULL,
    `show_phone` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`area_id`) REFERENCES `areas`(`id`) ON DELETE SET NULL,
    INDEX `idx_users_blood_group` (`blood_group`),
    INDEX `idx_users_role` (`current_role`),
    INDEX `idx_users_coords` (`lat`, `lng`),
    INDEX `idx_users_availability` (`is_available`),
    INDEX `idx_users_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. API Tokens (Bearer auth & refresh tokens)
DROP TABLE IF EXISTS `api_tokens`;
CREATE TABLE `api_tokens` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `token` VARCHAR(128) NOT NULL UNIQUE,
    `refresh_token` VARCHAR(128) NOT NULL UNIQUE,
    `expires_at` DATETIME NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_tokens_token` (`token`),
    INDEX `idx_tokens_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. OTP & Auth Attempts (Rate Limiting)
DROP TABLE IF EXISTS `otp_attempts`;
CREATE TABLE `otp_attempts` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `identifier` VARCHAR(120) NOT NULL, -- phone or IP or email
    `attempt_type` VARCHAR(40) NOT NULL, -- 'login', 'register', 'verify', 'password_reset'
    `attempts_count` INT NOT NULL DEFAULT 1,
    `last_attempt_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `blocked_until` DATETIME NULL,
    INDEX `idx_otp_identifier` (`identifier`, `attempt_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Donor Settings (Alerts & radius)
DROP TABLE IF EXISTS `donor_settings`;
CREATE TABLE `donor_settings` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL UNIQUE,
    `nearby_requests_alert` TINYINT(1) NOT NULL DEFAULT 1,
    `urgent_alerts` TINYINT(1) NOT NULL DEFAULT 1,
    `sound_vibration` TINYINT(1) NOT NULL DEFAULT 1,
    `alert_radius_km` FLOAT NOT NULL DEFAULT 5.0,
    `geofence_enabled` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Blood Banks & Hospitals
DROP TABLE IF EXISTS `blood_banks`;
CREATE TABLE `blood_banks` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(150) NOT NULL,
    `facility_type` ENUM('Blood Bank', 'Hospital blood centre', 'Hospital') NOT NULL DEFAULT 'Hospital',
    `address` VARCHAR(255) NOT NULL,
    `city` VARCHAR(100) NOT NULL DEFAULT 'Bengaluru',
    `lat` DECIMAL(10, 7) NOT NULL,
    `lng` DECIMAL(10, 7) NOT NULL,
    `phone` VARCHAR(25) NOT NULL,
    `open_hours` VARCHAR(80) NOT NULL DEFAULT 'Open 24 hours',
    `available_units` JSON NULL, -- e.g. {"A+": 12, "B+": 8, "O+": 20, "AB+": 5}
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_blood_banks_coords` (`lat`, `lng`),
    INDEX `idx_blood_banks_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Blood Requests
DROP TABLE IF EXISTS `blood_requests`;
CREATE TABLE `blood_requests` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `request_code` VARCHAR(20) NOT NULL UNIQUE,
    `recipient_id` INT NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `units_needed` INT NOT NULL DEFAULT 1,
    `units_fulfilled` INT NOT NULL DEFAULT 0,
    `hospital_id` INT NULL,
    `hospital_name` VARCHAR(150) NOT NULL,
    `hospital_address` VARCHAR(255) NULL,
    `lat` DECIMAL(10, 7) NOT NULL,
    `lng` DECIMAL(10, 7) NOT NULL,
    `needed_by` VARCHAR(100) NOT NULL DEFAULT 'Today, 2:00 PM',
    `urgency` ENUM('ROUTINE', 'URGENT', 'CRITICAL') NOT NULL DEFAULT 'URGENT',
    `status` ENUM('PENDING', 'ACCEPTED', 'FULFILLED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    `alert_radius_km` FLOAT NOT NULL DEFAULT 3.0,
    `contact_phone` VARCHAR(25) NOT NULL,
    `contact_name` VARCHAR(100) NULL,
    `note` TEXT NULL,
    `accepted_donor_id` INT NULL,
    `accepted_at` DATETIME NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`recipient_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`hospital_id`) REFERENCES `blood_banks`(`id`) ON DELETE SET NULL,
    FOREIGN KEY (`accepted_donor_id`) REFERENCES `users`(`id`) ON DELETE SET NULL,
    INDEX `idx_requests_blood_group` (`blood_group`),
    INDEX `idx_requests_status` (`status`),
    INDEX `idx_requests_urgency` (`urgency`),
    INDEX `idx_requests_coords` (`lat`, `lng`),
    INDEX `idx_requests_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Request Donor Matches (Scored & Ranked)
DROP TABLE IF EXISTS `request_donor_matches`;
CREATE TABLE `request_donor_matches` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `request_id` INT NOT NULL,
    `donor_id` INT NOT NULL,
    `score` INT NOT NULL DEFAULT 0, -- 0 to 100
    `blood_score` INT NOT NULL DEFAULT 0, -- max 40 or 50
    `distance_score` INT NOT NULL DEFAULT 0, -- max 30 or 40
    `rest_score` INT NOT NULL DEFAULT 0, -- max 10 or 20
    `reliability_score` INT NOT NULL DEFAULT 0,
    `distance_km` FLOAT NOT NULL DEFAULT 0.0,
    `reason` VARCHAR(255) NULL,
    `notified` TINYINT(1) NOT NULL DEFAULT 0,
    `notified_at` DATETIME NULL,
    `status` ENUM('PENDING', 'ACCEPTED', 'DECLINED', 'EXPIRED') NOT NULL DEFAULT 'PENDING',
    `response_time_seconds` INT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`request_id`) REFERENCES `blood_requests`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`donor_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_req_donor` (`request_id`, `donor_id`),
    INDEX `idx_matches_score` (`score`),
    INDEX `idx_matches_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Request Timeline (Audit trail & tracker)
DROP TABLE IF EXISTS `request_timeline`;
CREATE TABLE `request_timeline` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `request_id` INT NOT NULL,
    `stage` VARCHAR(50) NOT NULL, -- e.g. 'CREATED', 'BROADCASTED', 'ACCEPTED', 'EN_ROUTE', 'FULFILLED', 'CANCELLED'
    `title` VARCHAR(150) NOT NULL,
    `description` TEXT NULL,
    `actor_id` INT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`request_id`) REFERENCES `blood_requests`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`actor_id`) REFERENCES `users`(`id`) ON DELETE SET NULL,
    INDEX `idx_timeline_req` (`request_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Geofences Table (Server & Mobile synchronization)
DROP TABLE IF EXISTS `geofences`;
CREATE TABLE `geofences` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `owner_type` ENUM('donor_area', 'request_hospital') NOT NULL,
    `user_id` INT NULL,
    `request_id` INT NULL,
    `lat` DECIMAL(10, 7) NOT NULL,
    `lng` DECIMAL(10, 7) NOT NULL,
    `radius_m` FLOAT NOT NULL DEFAULT 3000.0,
    `is_active` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`request_id`) REFERENCES `blood_requests`(`id`) ON DELETE CASCADE,
    INDEX `idx_geofences_coords` (`lat`, `lng`),
    INDEX `idx_geofences_active` (`is_active`),
    INDEX `idx_geofences_owner` (`owner_type`, `is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. Donations (Completed & Verified records)
DROP TABLE IF EXISTS `donations`;
CREATE TABLE `donations` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `donation_code` VARCHAR(20) NOT NULL UNIQUE,
    `donor_id` INT NOT NULL,
    `request_id` INT NULL,
    `recipient_id` INT NULL,
    `blood_bank_id` INT NULL,
    `facility_name` VARCHAR(150) NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `units` INT NOT NULL DEFAULT 1,
    `donation_type` VARCHAR(50) NOT NULL DEFAULT 'Whole blood',
    `donation_date` DATE NOT NULL,
    `completion_status` ENUM('PENDING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'COMPLETED',
    `verification_status` ENUM('UNVERIFIED', 'DONOR_CONFIRMED', 'RECIPIENT_CONFIRMED', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'UNVERIFIED',
    `donor_confirmed_at` DATETIME NULL,
    `recipient_confirmed_at` DATETIME NULL,
    `verified_by` INT NULL,
    `verified_at` DATETIME NULL,
    `source_tag` VARCHAR(50) NOT NULL DEFAULT 'Verified Request',
    `verified` TINYINT(1) NOT NULL DEFAULT 0,
    `certificate_url` VARCHAR(255) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`donor_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`request_id`) REFERENCES `blood_requests`(`id`) ON DELETE SET NULL,
    FOREIGN KEY (`blood_bank_id`) REFERENCES `blood_banks`(`id`) ON DELETE SET NULL,
    UNIQUE KEY `uk_donation_request` (`request_id`),
    INDEX `idx_donations_donor` (`donor_id`, `donation_date`),
    INDEX `idx_donations_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12b. Donation Audit Trail
DROP TABLE IF EXISTS `donation_audit_logs`;
CREATE TABLE `donation_audit_logs` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `donation_id` INT NOT NULL,
    `request_id` INT NULL,
    `actor_id` INT NOT NULL,
    `action` VARCHAR(50) NOT NULL,
    `previous_status` VARCHAR(50) NULL,
    `new_status` VARCHAR(50) NOT NULL,
    `notes` VARCHAR(255) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_audit_donation` (`donation_id`),
    INDEX `idx_audit_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12c. AI Blood Guide Conversations & Messages (Per-User Persistent Chat History)
DROP TABLE IF EXISTS `ai_messages`;
DROP TABLE IF EXISTS `ai_conversations`;
CREATE TABLE `ai_conversations` (
    `id` VARCHAR(64) PRIMARY KEY,
    `user_id` INT NOT NULL,
    `title` VARCHAR(200) NOT NULL DEFAULT 'New Blood Guide Chat',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_ai_conv_user` (`user_id`, `updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ai_messages` (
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

-- 13. Notifications
DROP TABLE IF EXISTS `notifications`;
CREATE TABLE `notifications` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `notification_code` VARCHAR(20) NOT NULL UNIQUE,
    `user_id` INT NOT NULL,
    `title` VARCHAR(150) NOT NULL,
    `message` TEXT NOT NULL,
    `icon_type` VARCHAR(30) NOT NULL DEFAULT 'heart',
    `action_route` VARCHAR(100) NULL,
    `request_id` INT NULL,
    `is_read` TINYINT(1) NOT NULL DEFAULT 0,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`request_id`) REFERENCES `blood_requests`(`id`) ON DELETE SET NULL,
    INDEX `idx_notif_user_read` (`user_id`, `is_read`),
    INDEX `idx_notif_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. Location Logs (Periodic location updates from Android WorkManager)
DROP TABLE IF EXISTS `location_logs`;
CREATE TABLE `location_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `lat` DECIMAL(10, 7) NOT NULL,
    `lng` DECIMAL(10, 7) NOT NULL,
    `accuracy` FLOAT NULL,
    `recorded_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_loc_user_time` (`user_id`, `recorded_at`),
    INDEX `idx_loc_coords` (`lat`, `lng`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. Real-Time Donor Live Tracking Sessions
DROP TABLE IF EXISTS `donor_tracking_sessions`;
CREATE TABLE `donor_tracking_sessions` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `request_id` INT NULL,
    `recipient_id` INT NOT NULL,
    `donor_id` INT NOT NULL,
    `status` ENUM('REQUESTED', 'ACCEPTED', 'REJECTED', 'ACTIVE', 'STOPPED') DEFAULT 'REQUESTED',
    `donor_lat` DECIMAL(10, 7) NULL,
    `donor_lng` DECIMAL(10, 7) NULL,
    `donor_accuracy` FLOAT NULL,
    `distance_km` FLOAT NULL,
    `last_location_update` DATETIME NULL,
    `permission_granted_at` DATETIME NULL,
    `stopped_at` DATETIME NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`recipient_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`donor_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_tracking_status` (`status`),
    INDEX `idx_tracking_req` (`request_id`, `donor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
