-- Migration & Chennai Seeding for Real-Time GPS & Geofencing Blood Donor Finder

USE blood_donor_finder;

-- 1. Update users table schema
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_demo TINYINT(1) DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS fcm_token VARCHAR(255) NULL;
ALTER TABLE users ADD INDEX IF NOT EXISTS idx_users_location (lat, lng);

-- 2. Expand blood_requests status enum
ALTER TABLE blood_requests MODIFY status ENUM(
    'PENDING',
    'MATCHED',
    'DONOR_SELECTED',
    'TRAVELLING',
    'REACHED_HOSPITAL',
    'SCREENING',
    'FULFILLED',
    'CANCELLED',
    'EXPIRED'
) DEFAULT 'PENDING';

ALTER TABLE blood_requests ADD COLUMN IF NOT EXISTS search_radius_km DECIMAL(5,2) DEFAULT 5.00;
ALTER TABLE blood_requests ADD COLUMN IF NOT EXISTS selected_donor_id INT UNSIGNED NULL;

-- 3. Expand request_donor_matches status enum and add transit tracking
ALTER TABLE request_donor_matches MODIFY status ENUM(
    'PENDING',
    'ACCEPTED',
    'DECLINED',
    'EXPIRED',
    'SELECTED'
) DEFAULT 'PENDING';

ALTER TABLE request_donor_matches ADD COLUMN IF NOT EXISTS transit_status ENUM(
    'ACCEPTED',
    'PREPARING',
    'TRAVELLING',
    'REACHED_HOSPITAL',
    'SCREENING',
    'COMPLETED'
) DEFAULT 'ACCEPTED';

-- 4. Seed Real Chennai Hospitals into blood_banks
DELETE FROM blood_banks WHERE city = 'Bengaluru' OR city = 'Chennai';

INSERT INTO blood_banks (name, facility_type, address, city, lat, lng, phone, open_hours) VALUES
('Saveetha Medical College Hospital & Blood Bank', 'Hospital & Blood Bank', 'Saveetha Nagar, Thandalam, Poonamallee Highway, Chennai, Tamil Nadu 602105', 'Chennai', 13.027000, 80.017500, '+914426811444', 'Open 24 hours'),
('Rajiv Gandhi Govt General Hospital Blood Bank', 'Hospital blood centre', 'EVR Periyar Salai, Park Town, Chennai, Tamil Nadu 600003', 'Chennai', 13.080500, 80.280100, '+914425305000', 'Open 24 hours'),
('Apollo Hospitals Blood Bank (Greams Road)', 'Hospital blood centre', '21 Greams Lane, Thousand Lights, Chennai, Tamil Nadu 600006', 'Chennai', 13.060100, 80.252000, '+914428290200', 'Open 24 hours'),
('MIOT International Blood Bank', 'Hospital blood centre', '4/112 Mount Poonamallee Rd, Manapakkam, Chennai, Tamil Nadu 600089', 'Chennai', 13.023200, 80.187300, '+914442002288', 'Open 24 hours'),
('Fortis Malar Hospital Blood Bank', 'Hospital blood centre', '52 1st Main Rd, Gandhi Nagar, Adyar, Chennai, Tamil Nadu 600020', 'Chennai', 13.006700, 80.257500, '+914442892222', 'Open 24 hours'),
('Stanley Medical College Hospital Blood Bank', 'Hospital blood centre', 'Old Jail Rd, George Town, Chennai, Tamil Nadu 600001', 'Chennai', 13.107500, 80.287200, '+914425281351', 'Open 24 hours'),
('Sri Ramachandra Medical Centre Blood Bank', 'Hospital blood centre', 'No 1 Ramachandra Nagar, Porur, Chennai, Tamil Nadu 600116', 'Chennai', 13.036800, 80.143200, '+914445928500', 'Open 24 hours'),
('Kavitha Blood Bank & Research Centre', 'Blood Bank', '15 Usman Road, T. Nagar, Chennai, Tamil Nadu 600017', 'Chennai', 13.041800, 80.233700, '+914424345566', 'Open 24 hours'),
('Dr. Kamakshi Memorial Hospital Blood Bank', 'Hospital', '1 Radial Road, Pallikaranai, Chennai, Tamil Nadu 600100', 'Chennai', 12.946300, 80.208500, '+914466300300', 'Open 24 hours');

-- 5. Seed Realistic Chennai DEMO Donors
DELETE FROM users WHERE is_demo = 1;

INSERT INTO users (full_name, email, password_hash, phone, blood_group, `current_role`, is_available, is_demo, area_name, lat, lng, last_donation_date, created_at, updated_at) VALUES
('Karthik Ramanathan', 'karthik.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123451', 'O+', 'Donor', 1, 1, 'T. Nagar, Chennai', 13.041800, 80.234100, '2026-05-10', NOW(), NOW()),
('Priya Sundarajan', 'priya.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123452', 'A+', 'Donor', 1, 1, 'Adyar, Chennai', 13.006700, 80.257000, '2026-06-15', NOW(), NOW()),
('Anand Venkatesh', 'anand.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123453', 'B+', 'Donor', 1, 1, 'Velachery, Chennai', 12.981500, 80.218000, '2026-04-20', NOW(), NOW()),
('Deepa Lakshmi', 'deepa.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123454', 'AB+', 'Donor', 1, 1, 'Anna Nagar, Chennai', 13.085000, 80.210100, '2026-07-01', NOW(), NOW()),
('Saravanan Murugan', 'saravanan.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123455', 'O-', 'Donor', 1, 1, 'Guindy, Chennai', 13.006700, 80.202100, '2026-03-12', NOW(), NOW()),
('Suresh Kumar', 'suresh.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123456', 'A-', 'Donor', 1, 1, 'Mylapore, Chennai', 13.033900, 80.267600, '2026-06-25', NOW(), NOW()),
('Lakshmi Narayanan', 'lakshmi.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123457', 'B-', 'Donor', 1, 1, 'Porur, Chennai', 13.038200, 80.156500, '2026-05-18', NOW(), NOW()),
('Ramesh Chandran', 'ramesh.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123458', 'AB-', 'Donor', 1, 1, 'Tambaram, Chennai', 12.924900, 80.100000, '2026-04-05', NOW(), NOW()),
('Divya Natarajan', 'divya.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123459', 'O+', 'Donor', 1, 1, 'Thousand Lights, Chennai', 13.058000, 80.251000, '2026-07-20', NOW(), NOW()),
('Vijay Sethupathy', 'vijay.demo@chennaidonor.in', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '+919840123460', 'B+', 'Donor', 1, 1, 'Nungambakkam, Chennai', 13.060000, 80.240000, '2026-06-01', NOW(), NOW());
