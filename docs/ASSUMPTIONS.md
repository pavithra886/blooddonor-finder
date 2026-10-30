# Assumptions & Architectural Decisions

This document outlines key engineering and design assumptions made while transitioning the **Blood Donor Finder** project from static Jetpack Compose UI prototypes to a full-stack, database-backed MVVM application.

---

### 1. Authentication & Security
- **Authentication Method**: The existing prototype shows a phone-number entry screen ("05 Login") followed by a 6-digit OTP screen ("06 Verify your number"). In standard production and development without a paid SMS gateway (Twilio / MSG91), the backend generates and validates a verification code (with a default dev code `123456` or the generated DB code) alongside standard password / token-based authentication.
- **Token Mechanism**: The PHP backend issues a secure Bearer API Token (64-character cryptographic hex token stored with an expiration timestamp in `api_tokens` table) upon successful login or OTP verification.
- **Session Storage**: The Android app stores the active token, user ID, role, and profile in `data/local/TokenManager.kt` using secure Android `SharedPreferences`.

---

### 2. User Roles & Entities
- **Roles**: A user can register/switch between two roles: `Donor` and `Recipient`.
- **Donor Profile**: When a user is in `Donor` mode, additional donor properties apply: `blood_group`, `is_available`, `last_donation_date`, `days_rested`, `donation_score`, `alert_radius_km`, and geofence coordinates (`latitude`, `longitude`).
- **Recipient Profile / Blood Requests**: A recipient creates emergency blood requests (`blood_requests`) specifying blood group, units needed, hospital/facility, urgency level (`ROUTINE`, `URGENT`, `CRITICAL`), required deadline time, and alert radius.
- **Donation History**: Logged donation records (`donation_records`) track verified or self-reported blood donations per user/donor.
- **Hospitals & Blood Banks**: Stored in `hospital_facilities` table with name, location coordinates, address, facility type, phone, and opening hours.
- **Notifications**: Stored in `notifications` table per user, tracking title, message, icon type, read status, and timestamp.

---

### 3. Network & Local Environment
- **Local Host URL**: For Android Studio emulator testing, `http://10.0.2.2/blooddonorfinder3/backend/api/` connects directly to the host machine's Apache / XAMPP / WAMP server. For physical devices on the same Wi-Fi, the host machine's LAN IP address is used.
- **Cleartext Traffic**: A `network_security_config.xml` is configured to allow HTTP traffic for local development (`10.0.2.2` and `localhost`), with explicit warnings to revert to HTTPS for production release.

---

### 4. UI Architecture & Jetpack Compose
- **Architecture**: Strict MVVM (Model-View-ViewModel).
  - **View**: Jetpack Compose Composables (only observe StateFlow / UI state, zero network calls).
  - **ViewModel**: `AppViewModel` (and specialized ViewModels where applicable) exposes unidirectional StateFlow (`UiState<T>`) representing `Idle`, `Loading`, `Success<T>`, and `Error`.
  - **Repository**: Repositories (`AuthRepository`, `DonorRepository`, `BloodRequestRepository`, `FacilityRepository`, `NotificationRepository`) handle network requests via Retrofit2 and coroutines, returning a structured `Resource<T>` wrapper.

