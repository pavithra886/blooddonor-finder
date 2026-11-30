-- Migration: Real Donor Eligibility & Verified Donation History
USE `blood_donor_finder`;

-- 1. Extend users table for real DOB, weight, and medical screening answers
ALTER TABLE `users`
    MODIFY COLUMN `age` INT NULL DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS `date_of_birth` DATE NULL AFTER `age`,
    ADD COLUMN IF NOT EXISTS `weight_kg` DECIMAL(5, 2) NULL AFTER `date_of_birth`,
    ADD COLUMN IF NOT EXISTS `feeling_well_today` TINYINT(1) NULL AFTER `last_donation_date`,
    ADD COLUMN IF NOT EXISTS `recent_illness` TINYINT(1) NULL AFTER `feeling_well_today`,
    ADD COLUMN IF NOT EXISTS `recent_medication` TINYINT(1) NULL AFTER `recent_illness`,
    ADD COLUMN IF NOT EXISTS `medication_details` VARCHAR(255) NULL AFTER `recent_medication`,
    ADD COLUMN IF NOT EXISTS `tattoo_in_last_6_months` TINYINT(1) NULL AFTER `medication_details`,
    ADD COLUMN IF NOT EXISTS `recent_surgery` TINYINT(1) NULL AFTER `tattoo_in_last_6_months`,
    ADD COLUMN IF NOT EXISTS `is_pregnant` TINYINT(1) NULL AFTER `recent_surgery`,
    ADD COLUMN IF NOT EXISTS `chronic_illness` TINYINT(1) NULL AFTER `is_pregnant`,
    ADD COLUMN IF NOT EXISTS `eligibility_assessed_at` DATETIME NULL AFTER `chronic_illness`,
    ADD COLUMN IF NOT EXISTS `eligibility_status` ENUM('NOT_ASSESSED', 'ASSESSMENT_COMPLETED', 'NEEDS_MEDICAL_REVIEW') NOT NULL DEFAULT 'NOT_ASSESSED' AFTER `eligibility_assessed_at`;

-- 2. Extend donations table for completion & verification tracking + duplicate prevention
ALTER TABLE `donations`
    ADD COLUMN IF NOT EXISTS `recipient_id` INT NULL AFTER `request_id`,
    ADD COLUMN IF NOT EXISTS `completion_status` ENUM('PENDING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'COMPLETED' AFTER `donation_date`,
    ADD COLUMN IF NOT EXISTS `verification_status` ENUM('UNVERIFIED', 'DONOR_CONFIRMED', 'RECIPIENT_CONFIRMED', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'UNVERIFIED' AFTER `completion_status`,
    ADD COLUMN IF NOT EXISTS `donor_confirmed_at` DATETIME NULL AFTER `verification_status`,
    ADD COLUMN IF NOT EXISTS `recipient_confirmed_at` DATETIME NULL AFTER `donor_confirmed_at`,
    ADD COLUMN IF NOT EXISTS `verified_by` INT NULL AFTER `recipient_confirmed_at`,
    ADD COLUMN IF NOT EXISTS `verified_at` DATETIME NULL AFTER `verified_by`;

-- Prevent duplicate donation records for the same completed request
ALTER TABLE `donations`
    ADD UNIQUE KEY `uk_donation_request` (`request_id`);

-- 3. Audit trail for donation status & verification changes
CREATE TABLE IF NOT EXISTS `donation_audit_logs` (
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

