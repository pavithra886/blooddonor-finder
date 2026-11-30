-- Safe incremental migration: Add date_of_birth to users and donors if missing,
-- and synchronize existing donor records from users without creating duplicates.

ALTER TABLE `users`
    ADD COLUMN IF NOT EXISTS `date_of_birth` DATE NULL AFTER `age`;

ALTER TABLE `donors`
    ADD COLUMN IF NOT EXISTS `date_of_birth` DATE NULL AFTER `age`;

-- Sync existing opted-in donors from users into donors without overwriting valid non-null values with NULL
INSERT INTO `donors` (
    `user_id`, `full_name`, `phone_number`, `email`, `blood_group`,
    `age`, `date_of_birth`, `gender`, `city`, `area`, `latitude`, `longitude`,
    `availability_status`, `last_donation_date`
)
SELECT
    u.`id`,
    u.`full_name`,
    u.`phone`,
    u.`email`,
    u.`blood_group`,
    CASE
        WHEN u.`date_of_birth` IS NOT NULL THEN TIMESTAMPDIFF(YEAR, u.`date_of_birth`, CURDATE())
        ELSE u.`age`
    END,
    u.`date_of_birth`,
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
    `phone_number` = COALESCE(NULLIF(VALUES(`phone_number`), ''), `donors`.`phone_number`),
    `email` = COALESCE(NULLIF(VALUES(`email`), ''), `donors`.`email`),
    `blood_group` = VALUES(`blood_group`),
    `age` = COALESCE(VALUES(`age`), `donors`.`age`),
    `date_of_birth` = COALESCE(VALUES(`date_of_birth`), `donors`.`date_of_birth`),
    `gender` = VALUES(`gender`),
    `city` = VALUES(`city`),
    `area` = VALUES(`area`),
    `latitude` = COALESCE(VALUES(`latitude`), `donors`.`latitude`),
    `longitude` = COALESCE(VALUES(`longitude`), `donors`.`longitude`),
    `availability_status` = VALUES(`availability_status`),
    `last_donation_date` = COALESCE(VALUES(`last_donation_date`), `donors`.`last_donation_date`);
