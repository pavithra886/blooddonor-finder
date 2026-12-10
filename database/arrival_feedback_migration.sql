-- Step 23: Donor Arrival, Donation Completion, Recipient Confirmation & Feedback Migration
-- Safe to run on existing database without deleting any existing records.

ALTER TABLE blood_requests
    MODIFY COLUMN status ENUM(
        'PENDING','ACCEPTED','MATCHED','DONOR_SELECTED',
        'TRAVELLING','REACHED_HOSPITAL','DONOR_REACHED',
        'SCREENING','AWAITING_RECIPIENT_CONFIRMATION',
        'FULFILLED','CANCELLED','EXPIRED'
    ) DEFAULT 'PENDING';

ALTER TABLE blood_requests
    ADD COLUMN IF NOT EXISTS donor_arrived_at DATETIME NULL AFTER accepted_at,
    ADD COLUMN IF NOT EXISTS donation_completed_at DATETIME NULL AFTER donor_arrived_at,
    ADD COLUMN IF NOT EXISTS recipient_confirmed_at DATETIME NULL AFTER donation_completed_at,
    ADD COLUMN IF NOT EXISTS disputed_at DATETIME NULL AFTER recipient_confirmed_at,
    ADD COLUMN IF NOT EXISTS dispute_reason VARCHAR(255) NULL AFTER disputed_at;

CREATE TABLE IF NOT EXISTS donor_feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donation_id INT NOT NULL,
    request_id INT NULL,
    donor_id INT NOT NULL,
    recipient_id INT NOT NULL,
    rating TINYINT NOT NULL,
    comment TEXT NULL,
    sentiment ENUM('POSITIVE','NEGATIVE','NEUTRAL') NOT NULL DEFAULT 'NEUTRAL',
    sentiment_confidence DECIMAL(4,3) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uniq_feedback_donation (donation_id),
    INDEX idx_feedback_donor (donor_id, sentiment, created_at),
    INDEX idx_feedback_recipient (recipient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
