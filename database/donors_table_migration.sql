-- Incremental migration: Create dedicated donors table linked to users(id)
-- Safe to run multiple times; does not delete or overwrite existing users.

CREATE TABLE IF NOT EXISTS `donors` (
    `donor_id` INT(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT(11) NOT NULL UNIQUE,
    `full_name` VARCHAR(120) NOT NULL,
    `phone_number` VARCHAR(25) NULL,
    `email` VARCHAR(120) NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `age` INT(11) NULL,
    `gender` ENUM('Male','Female','Other') NOT NULL DEFAULT 'Other',
    `city` VARCHAR(100) NULL,
    `area` VARCHAR(150) NULL,
    `latitude` DECIMAL(10,7) NULL,
    `longitude` DECIMAL(10,7) NULL,
    `availability_status` ENUM('available','unavailable') NOT NULL DEFAULT 'available',
    `last_donation_date` DATE NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_donors_user` FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_donors_bg_avail` (`blood_group`, `availability_status`),
    INDEX `idx_donors_loc` (`latitude`, `longitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Backfill existing real opted-in donors from users without duplicating records
INSERT INTO `donors` (
    `user_id`, `full_name`, `phone_number`, `email`, `blood_group`,
    `age`, `gender`, `city`, `area`, `latitude`, `longitude`,
    `availability_status`, `last_donation_date`
)
SELECT
    u.`id`,
    u.`full_name`,
    u.`phone`,
    u.`email`,
    u.`blood_group`,
    u.`age`,
    COALESCE(u.`gender`, 'Other'),
    TRIM(SUBSTRING_INDEX(COALESCE(u.`area_name`, 'Chennai, Tamil Nadu'), ',', -1)),
    TRIM(SUBSTRING_INDEX(COALESCE(u.`area_name`, 'Chennai, Tamil Nadu'), ',', 1)),
    u.`lat`,
    u.`lng`,
    IF(u.`is_available` = 1, 'available', 'unavailable'),
    u.`last_donation_date`
FROM `users` u
WHERE u.`current_role` = 'Donor'
  AND COALESCE(u.`is_demo`, 0) = 0
ON DUPLICATE KEY UPDATE
    `full_name` = VALUES(`full_name`),
    `phone_number` = VALUES(`phone_number`),
    `email` = VALUES(`email`),
    `blood_group` = VALUES(`blood_group`),
    `age` = VALUES(`age`),
    `gender` = VALUES(`gender`),
    `city` = VALUES(`city`),
    `area` = VALUES(`area`),
    `latitude` = VALUES(`latitude`),
    `longitude` = VALUES(`longitude`),
    `availability_status` = VALUES(`availability_status`),
    `last_donation_date` = VALUES(`last_donation_date`);

