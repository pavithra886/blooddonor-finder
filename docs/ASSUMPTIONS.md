# Assumptions & Technical Decisions

**Project**: Blood Donor Finder (`BloodFinder` / `blooddonorfinder3`)  
**Package**: `com.example.blooddonorfinder3`  
**Target SDK**: 37 | **Min SDK**: 26 | **Language**: Kotlin 2.2 + PHP 8+  
**Architecture**: Strict MVVM (Repository pattern, StateFlow/LiveData, Coroutines, Retrofit2, Jetpack Compose UI)  

---

### 1. UI Framework & Codebase Alignment
- **Jetpack Compose**: Although the initial prompt prompt text referenced "Views/XML", the existing codebase is built using **declarative Jetpack Compose** with Material 3, Navigation Compose (`NavHost`), and Compose BOM. Rewriting all 32 pre-built Compose screens into legacy XML layouts would discard working screens and introduce regressions. Therefore, we maintain and enhance the existing Jetpack Compose architecture, strictly adhering to **clean MVVM separation** (Views observe `StateFlow`/`UiState`, zero business/network logic inside Composables, ViewModels handle presentation logic and coordinate with Repositories).
- **Package Name**: The project namespace configured in `app/build.gradle.kts` and throughout the source files is `com.example.blooddonorfinder3`. We retain this consistent package namespace across all layers.

---

### 2. Authentication & Verification (Screens 5, 6, 7)
- **Firebase Phone Auth**:
  - Screen 5 accepts an Indian phone number (+91 by default, validated for 10 digits) with country code selector.
  - "Send OTP" initiates real Firebase Phone Authentication (`PhoneAuthProvider.verifyPhoneNumber`) with an activity callbacks listener.
  - Screen 6 provides a 6-box auto-advancing, paste-enabled OTP input with SMS Retriever auto-fill support, a reactive 30-second resend countdown timer, and attempt limits.
  - Firebase console test phone numbers (e.g. `+91 9876543210` with code `123456`) are supported and documented for automated and offline testing.
- **Backend Token Exchange (`POST /auth/verify`)**:
  - Upon successful verification of the SMS code, Android retrieves the Firebase ID Token (`user.getIdToken(false)`) and sends it to the PHP endpoint `POST /auth/verify`.
  - The PHP backend verifies the token using `kreait/firebase-php` (with fallback to dev verification mode if Firebase Admin credentials JSON is pending configuration), provisions or locates the user record in MySQL, and issues a 64-character Bearer API token with an expiration timestamp.
  - Token is securely stored in `EncryptedSharedPreferences` / `TokenManager`.
  - Subsequent app launches perform auto-login by validating the stored token against `GET /me`. If the token is invalid or expired (HTTP 401), the app clears the session and routes to `ScreenRoutes.LOGIN`.
- **Email/Password Fallback**:
  - Screen 5 includes "Continue with email" allowing registration (`POST /auth/email-register`) and login (`POST /auth/email-login`) with password hashing via `password_hash(PASSWORD_BCRYPT)` and password recovery stubs.
- **Registration (Screen 7)**:
  - Form validation: Name $\ge 2$ characters, Age 18–65, Gender selection, Blood Group from defined list (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`), Area selection from the backend `areas` table, Role ("Donor" or "Recipient"), and "Last donation date" for donors.
  - No dummy data pre-filling; inputs come strictly from user interaction and persist via `POST /auth/register` or `PUT /me`.

---

### 3. Permissions Architecture (Screen 8)
- **Strict Android Runtime Order**:
  1. **Notifications**: Requests `POST_NOTIFICATIONS` (Android 13 / API 33+).
  2. **Foreground Location**: Requests `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` simultaneously.
  3. **Background Location**: Requests `ACCESS_BACKGROUND_LOCATION` in a separate step **only after** foreground location is granted (Android 11 / API 30+ mandate). Displays a prerequisite rationale dialog explaining geofence alerts before launching the system's "Allow all the time" settings intent.
- **Dynamic Live State**:
  - Each permission card on Screen 8 queries `ContextCompat.checkSelfPermission` on every resume event and displays its live status (`Granted`, `Not granted`, or `Permanently denied`).
- **Graceful Fallback**:
  - Selecting "Not now" allows the user to continue using the app with reduced functionality (manual area selection, local notifications disabled, geofence scanning paused) with a dismissible reminder banner on the Home screen.
- **System Settings & Services**:
  - Checks if device location hardware/GPS is enabled using Google Play Services `SettingsClient`.
  - Prompts battery optimization exemption hint (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) for reliable background geofence delivery.

---

### 4. Location, Geofencing & OSM Mapping (Screens 9–12, 17–21, 25–27)
- **FusedLocationProviderClient**:
  - Obtains periodic high-accuracy location fixes.
  - Syncs the donor's coordinates to the backend (`PUT /me/location`) throttled via WorkManager (every 15 minutes or significant displacement $> 500$m).
- **On-Device Geofencing**:
  - Uses Google Play Services `GeofencingClient` with a dedicated `GeofenceBroadcastReceiver`.
  - Monitored geofences include: (a) donor's alert radius around home area; (b) active emergency requests within radius (capped at nearest 100 geofences).
  - Handles device reboot via `BOOT_COMPLETED` receiver to restore active geofences.
- **OpenStreetMap Integration**:
  - Screen 17 (Geofence Setup), Screen 25 (Donor Map View), and Screen 31 (Blood Banks) integrate `osmdroid` within Compose via `AndroidView`.
  - Interactive map displays donor pins, hospital markers, and a dynamic radius circle overlay.
- **Server-Side Matching Engine**:
  - Calculates geographical distance using the Haversine formula in SQL.
  - Applies clinical blood compatibility matrix:
    - O- is universal RBC donor; AB+ is universal RBC recipient.
  - Computes composite matching score (0–100):
    - Blood Compatibility: 50 points
    - Proximity / Distance: Up to 40 points ($40 \times \max(0, 1 - \frac{\text{distance}}{\text{radius}})$)
    - Rest Period / Recency: 10 points (minimum 90 days required for whole blood donation)
  - Supports radius escalation (1 km $\to$ 3 km $\to$ 5 km $\to$ 10 km) for unaccepted requests.

---

### 5. Backend & Database (PHP 8 + MySQL)
- **PHP REST API Structure**:
  - Clean MVC/modular structure: `backend/config/`, `backend/core/`, `backend/models/`, `backend/controllers/`, `.htaccess`.
  - Environment variables loaded securely from `.env` (database credentials, JWT/Bearer secret, Firebase Admin SDK credentials path).
  - Rate limiting on `/auth` endpoints to thwart brute-force attempts.
  - Uniform JSON envelope:
    ```json
    {
      "success": true,
      "message": "Operation successful",
      "data": {}
    }
    ```
- **Database Schema**:
  - Tables: `users`, `api_tokens`, `areas`, `blood_requests`, `request_donor_matches`, `request_timeline`, `donations`, `notifications`, `blood_banks`, `blood_compatibility`.
  - Foreign key constraints with `ON DELETE CASCADE` or `ON DELETE SET NULL`.
  - Proper indexing on `(lat, lng)`, `blood_group`, `status`, `phone`, `email`.
- **FCM Push Notifications**:
  - Uses `kreait/firebase-php` to dispatch high-priority data and notification messages for:
    1. Emergency blood request within donor radius.
    2. Donor response accepted by recipient.
    3. Donor eligibility renewed after 90-day rest period.
  - Service account JSON maintained securely outside web root (`backend/config/firebase-service-account.json`).

---

### 6. Android MVVM Architecture & Clean Layering
- **Layering**:
  - `data/remote/`: Retrofit API interfaces, OkHttp client with `AuthInterceptor` and `HttpLoggingInterceptor`, DTO request/response models.
  - `data/local/`: `TokenManager`, `PreferencesManager`.
  - `data/repository/`: `AuthRepository`, `DonorRepository`, `BloodRequestRepository`, `LocationRepository`, `FacilityRepository`, returning `Resource<T>` (`Success`, `Error`, `Loading`).
  - `viewmodel/`: Specialized feature ViewModels (`AuthViewModel`, `HomeViewModel`, `EmergencyViewModel`, `DonorViewModel`, `SettingsViewModel`) managing unidirectional `StateFlow<UiState<T>>`.
  - `geofence/` & `location/`: `GeofenceManager`, `GeofenceBroadcastReceiver`, `LocationTrackingService`, `BootReceiver`.
  - `notification/`: `BloodFinderFirebaseMessagingService`, Notification channel manager.
  - `ui/`: Compose screens observing ViewModels; zero inline business logic.
- **Network Configuration**:
  - `network_security_config.xml` enables cleartext HTTP traffic for local development testing (`10.0.2.2` for emulator, local LAN IP for physical device), with prominent production warnings.
