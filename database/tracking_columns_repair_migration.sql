-- Migration: Repair truncated column names in donor_tracking_sessions
-- Safe to run multiple times (uses INFORMATION_SCHEMA check via prepared statement)
-- Rollback:
--   ALTER TABLE `donor_tracking_sessions`
--     CHANGE COLUMN `request_id` `equest_id` INT(11) DEFAULT NULL,
--     CHANGE COLUMN `recipient_id` `ecipient_id` INT(11) NOT NULL;

USE `blood_donor_finder`;

SET @has_equest = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = 'blood_donor_finder'
      AND TABLE_NAME = 'donor_tracking_sessions'
      AND COLUMN_NAME = 'equest_id'
);
SET @sql_req = IF(@has_equest > 0,
    'ALTER TABLE `donor_tracking_sessions` CHANGE COLUMN `equest_id` `request_id` INT(11) DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt_req FROM @sql_req;
EXECUTE stmt_req;
DEALLOCATE PREPARE stmt_req;

SET @has_ecip = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = 'blood_donor_finder'
      AND TABLE_NAME = 'donor_tracking_sessions'
      AND COLUMN_NAME = 'ecipient_id'
);
SET @sql_rec = IF(@has_ecip > 0,
    'ALTER TABLE `donor_tracking_sessions` CHANGE COLUMN `ecipient_id` `recipient_id` INT(11) NOT NULL',
    'SELECT 1'
);
PREPARE stmt_rec FROM @sql_rec;
EXECUTE stmt_rec;
DEALLOCATE PREPARE stmt_rec;
