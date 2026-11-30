-- Phase 2: Database Migration for Smart Geofencing & Dedicated Emergency Blood Request System

USE blood_donor_finder;

-- 1. Extend users table for location sharing controls & status
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_location_sharing_enabled TINYINT(1) DEFAULT 1;
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_online TINYINT(1) DEFAULT 1;
ALTER TABLE users ADD COLUMN IF NOT EXISTS emergency_notifications_enabled TINYINT(1) DEFAULT 1;

-- 2. Create dedicated emergency_requests table
CREATE TABLE IF NOT EXISTS emergency_requests (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    emergency_code VARCHAR(20) NOT NULL UNIQUE,
    requester_id INT NOT NULL,
    patient_name VARCHAR(120) NOT NULL,
    patient_age INT NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    units_required INT NOT NULL DEFAULT 1,
    hospital_name VARCHAR(200) NOT NULL,
    hospital_address VARCHAR(255) NOT NULL,
    hospital_latitude DECIMAL(10, 7) NOT NULL,
    hospital_longitude DECIMAL(10, 7) NOT NULL,
    contact_name VARCHAR(120) NOT NULL,
    contact_phone VARCHAR(25) NOT NULL,
    urgency ENUM('ROUTINE', 'URGENT', 'CRITICAL') NOT NULL DEFAULT 'URGENT',
    required_datetime VARCHAR(100) NOT NULL,
    additional_notes TEXT NULL,
    search_radius_km DECIMAL(5, 2) DEFAULT 5.00,
    request_status ENUM(
        'CREATED',
        'SEARCHING',
        'DONORS_NOTIFIED',
        'DONOR_ACCEPTED',
        'CONTACTED',
        'DONATION_IN_PROGRESS',
        'FULFILLED',
        'CANCELLED',
        'EXPIRED'
    ) NOT NULL DEFAULT 'CREATED',
    accepted_donor_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    closed_at DATETIME NULL,
    INDEX idx_emergency_status (request_status),
    INDEX idx_emergency_blood_group (blood_group),
    INDEX idx_emergency_hospital_coords (hospital_latitude, hospital_longitude),
    FOREIGN KEY (requester_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Create dedicated emergency_donor_responses table
CREATE TABLE IF NOT EXISTS emergency_donor_responses (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    emergency_request_id INT UNSIGNED NOT NULL,
    donor_id INT NOT NULL,
    distance_km DECIMAL(6, 2) NOT NULL,
    notification_status ENUM('SENT', 'DELIVERED', 'FAILED') DEFAULT 'SENT',
    response_status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'EXPIRED') DEFAULT 'PENDING',
    notified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at DATETIME NULL,
    eligibility_status VARCHAR(50) DEFAULT 'ELIGIBLE',
    UNIQUE KEY uk_emergency_donor (emergency_request_id, donor_id),
    INDEX idx_response_status (response_status),
    FOREIGN KEY (emergency_request_id) REFERENCES emergency_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (donor_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Audit Log for sensitive emergency actions
CREATE TABLE IF NOT EXISTS emergency_audit_logs (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    emergency_request_id INT UNSIGNED NOT NULL,
    actor_id INT NOT NULL,
    action VARCHAR(80) NOT NULL,
    details TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emergency_request_id) REFERENCES emergency_requests(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

