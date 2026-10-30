-- Blood Donor Finder Seed Data
-- Mirrors initial hardcoded UI mockups for seamless first run

USE `blooddonor_db`;

-- Passwords hashed using standard PHP password_hash('password123', PASSWORD_BCRYPT)
-- Hash: $2y$10$wE9mHlWzB6v7r2g71Z38te37d.2yX/gJ48eBqj6E4B1e4FmX1CfaW

-- 1. Insert Users
INSERT INTO `users` (`id`, `full_name`, `phone`, `password_hash`, `email`, `blood_group`, `age`, `gender`, `area`, `current_role`) VALUES
(1, 'Meera Nair', '+91 98765 43210', '$2y$10$wE9mHlWzB6v7r2g71Z38te37d.2yX/gJ48eBqj6E4B1e4FmX1CfaW', 'meera.nair@example.com', 'B+', 29, 'Female', 'Indiranagar, Bengaluru', 'Recipient'),
(2, 'Aarav Sharma', '+91 98450 12345', '$2y$10$wE9mHlWzB6v7r2g71Z38te37d.2yX/gJ48eBqj6E4B1e4FmX1CfaW', 'aarav.sharma@example.com', 'B+', 28, 'Male', 'Indiranagar, Bengaluru', 'Donor'),
(3, 'Priya Rao', '+91 98111 22233', '$2y$10$wE9mHlWzB6v7r2g71Z38te37d.2yX/gJ48eBqj6E4B1e4FmX1CfaW', 'priya.rao@example.com', 'B-', 25, 'Female', 'Indiranagar, Bengaluru', 'Donor'),
(4, 'Imran Khan', '+91 97777 88899', '$2y$10$wE9mHlWzB6v7r2g71Z38te37d.2yX/gJ48eBqj6E4B1e4FmX1CfaW', 'imran.khan@example.com', 'O+', 32, 'Male', 'Indiranagar, Bengaluru', 'Donor')
ON DUPLICATE KEY UPDATE `full_name` = VALUES(`full_name`);

-- 2. Insert Active API Tokens (Valid for 1 year for rapid testing)
INSERT INTO `api_tokens` (`user_id`, `token`, `expires_at`) VALUES
(1, 'demo_token_meera_nair_recipient_xyz9876543210', DATE_ADD(NOW(), INTERVAL 365 DAY)),
(2, 'demo_token_aarav_sharma_donor_abc1234567890', DATE_ADD(NOW(), INTERVAL 365 DAY))
ON DUPLICATE KEY UPDATE `token` = VALUES(`token`);

-- 3. Seed Valid OTP Codes
INSERT INTO `otp_codes` (`phone`, `code`, `expires_at`, `is_used`) VALUES
('+91 98765 43210', '482617', DATE_ADD(NOW(), INTERVAL 30 DAY), 0),
('98765 43210', '482617', DATE_ADD(NOW(), INTERVAL 30 DAY), 0),
('+91 98765 43210', '123456', DATE_ADD(NOW(), INTERVAL 30 DAY), 0),
('9876543210', '123456', DATE_ADD(NOW(), INTERVAL 30 DAY), 0);

-- 4. Insert Donor Profiles
INSERT INTO `donor_profiles` (`user_id`, `initials`, `is_available`, `geofence_active`, `alert_radius_km`, `distance_km`, `latitude`, `longitude`, `score`, `last_donation`, `days_rested`, `bio`) VALUES
(2, 'AS', 1, 1, 5.0, 1.2, 12.9784, 77.6408, 98, '15 Jun 2026', 122, 'Happy to help my neighbourhood. Available this morning — please call to coordinate.'),
(3, 'PR', 1, 1, 5.0, 1.8, 12.9812, 77.6425, 94, '15 Jun 2026', 122, 'Regular donor ready to support nearby emergencies.'),
(4, 'IK', 1, 1, 5.0, 2.6, 12.9750, 77.6350, 88, '10 May 2026', 150, 'Universal donor available upon request.')
ON DUPLICATE KEY UPDATE `score` = VALUES(`score`);

-- 5. Insert Donor Settings
INSERT INTO `donor_settings` (`user_id`, `nearby_requests_alert`, `urgent_alerts`, `sound_vibration`, `alert_radius_km`) VALUES
(2, 1, 1, 1, 3.0),
(3, 1, 1, 1, 5.0),
(4, 1, 1, 1, 5.0)
ON DUPLICATE KEY UPDATE `nearby_requests_alert` = VALUES(`nearby_requests_alert`);

-- 6. Insert Hospital Facilities
INSERT INTO `hospital_facilities` (`id`, `facility_code`, `name`, `distance_km`, `facility_type`, `open_hours`, `phone`, `latitude`, `longitude`, `address`) VALUES
(1, 'h1', 'Manipal Hospital, HAL Road', 1.2, 'Hospital blood centre', 'Open 24 hours', '+91 80252 88383', 12.9582, 77.6485, '98, HAL Old Airport Rd, Kodihalli, Bengaluru'),
(2, 'h2', 'Rotary TTK Blood Bank', 3.4, 'Blood bank', 'Call for hours', '+91 80252 88383', 12.9719, 77.6412, 'New Thippasandra, Bengaluru'),
(3, 'h3', 'Chinmaya Mission Hospital', 2.1, 'Hospital', 'Call for availability', '+91 80252 88383', 12.9792, 77.6441, 'CMH Road, Indiranagar, Bengaluru')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 7. Insert Active Blood Request
INSERT INTO `blood_requests` (`id`, `request_code`, `recipient_user_id`, `recipient_name`, `blood_group`, `units`, `hospital_name`, `needed_by_time`, `urgency`, `status`, `alert_radius_km`, `notified_count`, `contact_phone`, `accepted_donor_id`, `created_at`) VALUES
(1, 'BL1042', 1, 'Meera Nair', 'B+', 2, 'Manipal Hospital, HAL Road', 'Today, 2:00 PM', 'URGENT', 'PENDING', 3, 8, '+91 98765 43210', NULL, NOW())
ON DUPLICATE KEY UPDATE `status` = VALUES(`status`);

-- 8. Insert Donation History Records
INSERT INTO `donation_records` (`id`, `record_code`, `user_id`, `donation_date`, `facility_name`, `donation_type`, `units`, `source_tag`) VALUES
(1, 'rec1', 2, '15 Jun 2026', 'Manipal Hospital, HAL Road', 'Whole blood', 1, 'Self-reported'),
(2, 'rec2', 2, '12 Feb 2026', 'Rotary TTK Blood Bank', 'Whole blood', 1, 'Verified'),
(3, 'rec3', 2, '10 Oct 2025', 'Manipal Hospital, HAL Road', 'Whole blood', 1, 'Self-reported'),
(4, 'rec4', 1, '15 Jun 2026', 'Manipal Hospital, HAL Road', 'Whole blood', 1, 'Self-reported'),
(5, 'rec5', 1, '12 Feb 2026', 'Rotary TTK Blood Bank', 'Whole blood', 1, 'Verified'),
(6, 'rec6', 1, '10 Oct 2025', 'Manipal Hospital, HAL Road', 'Whole blood', 1, 'Self-reported')
ON DUPLICATE KEY UPDATE `facility_name` = VALUES(`facility_name`);

-- 9. Insert Notifications
INSERT INTO `notifications` (`id`, `notification_code`, `user_id`, `title`, `message`, `time_ago`, `is_read`, `icon_type`) VALUES
(1, 'n1', 1, 'Aarav accepted your request', 'B+ donor · 1.2 km away. Call to coordinate for #BL1042.', '9:37 AM', 0, 'heart'),
(2, 'n2', 1, 'Your community is notified', '8 nearby donors received your B+ request at Manipal Hospital.', '9:31 AM', 0, 'radar'),
(3, 'n3', 1, 'Request created', '2 units of B+ blood · needed today by 2:00 PM. Track #BL1042 anytime.', '9:30 AM', 1, 'document'),
(4, 'n4', 1, 'You\'re ready to connect', 'Your mobile number is verified. Keep your profile details up to date.', 'Yesterday', 1, 'shield')
ON DUPLICATE KEY UPDATE `title` = VALUES(`title`);

