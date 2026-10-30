# Comprehensive UI Analysis Report

**Project Name**: Blood Donor Finder (`blooddonorfinder3`)  
**Package Name**: `com.example.blooddonorfinder3`  
**Platform**: Android  
**Language**: Kotlin (v2.2.10)  
**UI Toolkit**: Jetpack Compose with Material 3 (Compose BOM 2026.02.01)  
**Min SDK**: 24 (Android 7.0) | **Target SDK**: 37 | **Compile SDK**: 37  
**Build Tool**: Gradle with Kotlin DSL (`build.gradle.kts`, `libs.versions.toml`)  
**View System**: Declarative Jetpack Compose (No XML ViewBinding, DataBinding, or `findViewById`).

---

## 1. Screen-by-Screen Inventory & Data Flow

| Screen Route | Composable Function & File | Purpose | Data Displayed / Collected | Current Dummy Data Source | User Actions |
|---|---|---|---|---|---|
| `splash` | `SplashScreen` (`SplashScreen.kt`) | App branding and entry splash | Animated blood drop icon, app tagline | Hardcoded text | Auto-transition / tap to start |
| `onboarding1` | `Onboarding1Screen` (`OnboardingScreens.kt`) | Introduce fast donor matching | Badge, Title, Subtitle, Step dots | Hardcoded strings | "Next", "Skip" |
| `onboarding2` | `Onboarding2Screen` (`OnboardingScreens.kt`) | Explain geofencing & radius alerts | Badge, Title, Subtitle, Step dots | Hardcoded strings | "Next", "Skip" |
| `onboarding3` | `Onboarding3Screen` (`OnboardingScreens.kt`) | Highlight community trust & verified blood centers | Badge, Title, Subtitle, Step dots | Hardcoded strings | "Get Started", "Skip" |
| `login` | `LoginScreen` (`AuthScreens.kt`) | Mobile number input for OTP authentication | Country code (+91), Mobile number input field | Default dummy `98765 43210` in local state | Type mobile, "Send OTP", Back |
| `otp` | `OtpVerificationScreen` (`AuthScreens.kt`) | 6-digit verification code entry | 6 OTP input boxes, timer countdown (`00:24`), recipient phone | Default list `["4","8","2","6","1","7"]` in local state | Enter OTP digits, Resend code, "Verify & continue", "Change mobile number" |
| `register` | `RegisterScreen` (`AuthScreens.kt`) | New user profile setup | Full name, age, gender, blood group selector, area text, role toggle (Donor / Recipient) | Defaults (`Meera Nair`, `29`, `Female`, `B+`, `Indiranagar`) | Enter profile fields, toggle role, "Create profile" |
| `permissions` | `PermissionsScreen` (`PermissionsScreen.kt`) | Runtime permissions prompt | Location & Notification permission explanation cards | Static copy | "Enable & Continue", "Not now" |
| `home` | `HomeScreen` (`HomeScreen.kt`) | Main recipient/donor home hub | Greeting with `userName`, current area, search bar, blood group grid (`A+` to `O-`), "Emergency blood request" CTA, "Nearby donors" preview card, "Your active request" status card | `AppViewModel.kt:12-25` (`userName`, `userArea`), `AppViewModel.kt:45-91` (`donorsList`), `AppViewModel.kt:94-109` (`activeRequest`) | Tap search, select blood group, tap Emergency Request, view donor profile, track request, open notifications, bottom navigation |
| `quick_search` | `QuickSearchScreen` (`QuickSearchScreen.kt`) | Search filters for finding compatible donors | Selected blood group chip, radius slider (1–20 km), "Include compatible blood types" switch | `AppViewModel.kt:35-43` | Select group, slide radius, toggle compatible, "Find donors" button |
| `search_results` | `SearchResultsScreen` (`SearchResultsScreen.kt`) | List of matching donors found | Filter summary chips, Tab switcher ("Best match" / "Nearest"), list of donor cards (initials, name, age, distance, score, blood group, last donation, availability badge) | `AppViewModel.kt:45-91` (`donorsList`) | Switch sort tab, tap donor card to open profile, tap Map View icon, back |
| `emergency_form` | `EmergencyFormScreen` (`EmergencyFormScreen.kt`) | Create emergency blood broadcast | Recipient blood group grid, units required input, needed-by time picker/field, hospital name, contact phone, urgency level tabs (Routine, Urgent, Critical) | Hardcoded initial state (`2 units`, `Today, 2 PM`, `Manipal Hospital`, `+91 98765 43210`) | Fill form, select urgency, "Find compatible donors" button |
| `ai_suggestion` | `AiSuggestionScreen` (`AiSuggestionScreen.kt`) | AI algorithmic donor matching suggestion | Top match donor card with 98% score, explanation badge ("Optimal match based on distance, responsiveness, and rest period"), secondary donor candidates | `AppViewModel.kt:45-91` (`donorsList`) | "View score breakdown", "Notify 8 nearby donors", tap candidate donor |
| `score_breakdown` | `ScoreBreakdownScreen` (`ScoreBreakdownScreen.kt`) | Detail of compatibility score components | Compatibility (40/40), Proximity (28/30), Recency/Rest (18/20), Reliability (12/10) | Hardcoded in screen composable | "Got it", "View compatibility chart" |
| `compatibility_chart` | `CompatibilityChartScreen` (`CompatibilityChartScreen.kt`) | Reference matrix of donor-recipient compatibility | Interactive blood group donor/recipient compatibility grid | Hardcoded chart matrix | Select blood group, review can-give / can-receive matrix |
| `contact_donor_sheet` | `ContactDonorSheetScreen` (`ContactDonorSheetScreen.kt`) | Direct action modal to connect with donor | Donor name, distance, phone, response time, action buttons | `AppViewModel.kt:46-60` (`topDonor`) | "Call donor", "Send message", "Send emergency request" |
| `geofence_setup` | `GeofenceSetupScreen` (`GeofenceSetupScreen.kt`) | Broadcast alert radius config | Map preview, alert radius slider (1–10 km), estimated recipient donors count (`8 donors in range`) | Hardcoded local state | Adjust radius, "Send community alert" |
| `request_confirmation` | `RequestConfirmationScreen` (`RequestConfirmationScreen.kt`) | Success state for dispatched blood request | Request ID badge (`#BL1042`), blood group, units, hospital, timeline estimate | `AppViewModel.kt:94-109` (`activeRequest`) | "Track request status", "Return to Home" |
| `donor_alert_settings` | `DonorAlertSettingsScreen` (`DonorAlertSettingsScreen.kt`) | Preferences for donor notifications | Nearby request alert toggle, critical alert toggle, sound/vibration toggle, alert radius slider | `AppViewModel.kt:46-60` (`topDonor`) | Toggle switches, adjust slider, "Save preferences" |
| `lockscreen_notification` | `LockscreenNotificationScreen` (`LockscreenNotificationScreen.kt`) | Simulated Android lock screen notification | Emergency push notification card with urgent actions | Hardcoded strings | "I can donate", "View details", Dismiss |
| `donor_response` | `DonorResponseScreen` (`DonorResponseScreen.kt`) | Donor response screen when receiving request | Request details, distance, hospital, urgency banner, units | `AppViewModel.kt:94-109` (`activeRequest`) | "I can donate" (accepts request), "Not available", "View timeline" |
| `active_requests` | `ActiveRequestsScreen` (`ActiveRequestsScreen.kt`) | List and track all requests | Status filter tabs ("Pending · 1", "Accepted · 1", "Fulfilled · 3"), card with timeline progress bar, hospital, contact | `AppViewModel.kt:94-109` (`activeRequest`) | Filter tabs, tap card to open details, tap "+" to create new request |
| `request_timeline` | `RequestTimelineScreen` (`RequestTimelineScreen.kt`) | Step-by-step progress tracker | Timeline steps (Created -> Broadcasted -> Accepted -> En Route -> Completed) | `AppViewModel.kt:94-109` | "View accepted donor", "Cancel request" |
| `donor_accepted` | `DonorAcceptedScreen` (`DonorAcceptedScreen.kt`) | Confirmation when donor accepts | Accepted donor card, ETA (`18 mins away`), live phone coordinate | `AppViewModel.kt:46-60` (`topDonor`) | "Call donor", "Directions to hospital", "Open timeline" |
| `donor_map_view` | `DonorMapViewScreen` (`DonorMapViewScreen.kt`) | Map pins of nearby donors | Visual map canvas with hospital pin and donor pins | `AppViewModel.kt:45-91` | Tap pins, view summary banner, open profile |
| `donor_profile` | `DonorProfileScreen` (`DonorProfileScreen.kt`) | Full public profile of a donor | Initials avatar, name, age, location, blood group tag, score badge, distance, last donation date, days rested, donor bio, recent donations | `AppViewModel.kt:46-60` (`donor` parameter) | "Call donor", "Share profile", Back |
| `donor_dashboard` | `DonorDashboardScreen` (`DonorDashboardScreen.kt`) | Dedicated dashboard for registered donors | Availability toggle ("Available now"), accepted request card, "Donation readiness score", Quick actions (Manage alerts, Eligibility checker, Log donation) | `AppViewModel.kt:28-33`, `AppViewModel.kt:46-60`, `AppViewModel.kt:94-109` | Toggle availability switch, tap actions, open Settings |
| `eligibility_checker` | `EligibilityCheckerScreen` (`EligibilityCheckerScreen.kt`) | Medical checklist for blood donation eligibility | Health questionnaire (weight > 45kg, age 18-65, no tattoos in 6 months, hemoglobin level) | Hardcoded questions & result card | Answer yes/no, view eligibility status, "Find donation center" |
| `donation_history` | `DonationHistoryScreen` (`DonationHistoryScreen.kt`) | Past completed blood donations | Total donations counter (`3`), impact summary banner, list of donation cards (date, hospital/blood bank, units, donation type) | `AppViewModel.kt:112-116` (`donationHistory`) | "+" button to log donation, tap history item |
| `notifications` | `NotificationsScreen` (`NotificationsScreen.kt`) | Notification inbox | Unread badge, "Mark all read" CTA, list of notification items grouped by date (title, message, time, icon, unread indicator) | `AppViewModel.kt:119-152` (`notificationsList`) | "Mark all read", tap notification, open settings |
| `blood_banks_hospitals` | `BloodBanksHospitalsScreen` (`BloodBanksHospitalsScreen.kt`) | Directory of blood banks & hospitals | Search/location bar, map placeholder, list of facility cards (name, distance, type, hours, phone call button) | `AppViewModel.kt:155-177` (`hospitalList`) | Tap phone call, view directions, search |
| `settings_help` | `SettingsHelpScreen` (`SettingsHelpScreen.kt`) | Account settings and support | User profile summary card (name, phone, blood group), preferences rows, Help & FAQ, Terms, "Log out" button | `AppViewModel.kt:12-25` (`userName`, `userPhone`, `userBloodGroup`) | Edit profile, toggle preferences, FAQs, "Log out" |

---

## 2. Inferred Data Entities and Relationships

```mermaid
erDiagram
    USERS ||--o{ API_TOKENS : "has many"
    USERS ||--o{ DONOR_PROFILES : "has one"
    USERS ||--o{ BLOOD_REQUESTS : "creates (as recipient)"
    USERS ||--o{ REQUEST_RESPONSES : "responds to (as donor)"
    USERS ||--o{ DONATION_RECORDS : "logs"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ DONOR_SETTINGS : "has one"
    HOSPITAL_FACILITIES ||--o{ BLOOD_REQUESTS : "located at"
    BLOOD_REQUESTS ||--o{ REQUEST_RESPONSES : "receives"

    USERS {
        int id PK
        string full_name
        string phone
        string password_hash
        string email
        string blood_group
        int age
        string gender
        string area
        string current_role
        string avatar_url
        datetime created_at
        datetime updated_at
    }

    DONOR_PROFILES {
        int id PK
        int user_id FK
        boolean is_available
        double latitude
        double longitude
        int reliability_score
        date last_donation_date
        int days_rested
        string bio
        int alert_radius_km
    }

    BLOOD_REQUESTS {
        int id PK
        string request_code
        int recipient_user_id FK
        string blood_group
        int units_required
        int hospital_id FK
        string hospital_name
        string contact_phone
        datetime needed_by
        enum urgency_level
        enum status
        int alert_radius_km
        int notified_count
        datetime created_at
    }

    REQUEST_RESPONSES {
        int id PK
        int request_id FK
        int donor_user_id FK
        enum response_status
        int eta_minutes
        datetime responded_at
    }

    DONATION_RECORDS {
        int id PK
        int user_id FK
        date donation_date
        string facility_name
        int hospital_id FK
        string donation_type
        int units
        string certificate_url
        string source_tag
        datetime created_at
    }

    HOSPITAL_FACILITIES {
        int id PK
        string name
        string facility_type
        string address
        double latitude
        double longitude
        string open_hours
        string phone
    }

    NOTIFICATIONS {
        int id PK
        int user_id FK
        string title
        string message
        string icon_type
        string action_route
        boolean is_read
        datetime created_at
    }

    DONOR_SETTINGS {
        int id PK
        int user_id FK
        boolean nearby_requests_alert
        boolean urgent_alerts
        boolean sound_vibration
        float radius_km
    }

    API_TOKENS {
        int id PK
        int user_id FK
        string token_hash
        datetime expires_at
        datetime created_at
    }
```

---

## 3. UI/UX Problems & Missing Pieces Identified

1. **Authentication & Session Management**:
   - The login screen and OTP screen are purely static visual components. Pressing "Send OTP" and "Verify & continue" simply pushes the next route without any backend verification or token generation.
   - No token or session storage: Restarting the app always defaults to `Splash -> Onboarding1 -> Login`.
   - "Logout" in `SettingsHelpScreen` simply executes `navController.navigate(LOGIN)` without clearing cached user credentials or revoking backend tokens.
2. **Missing State Handling (Loading, Error, Empty, Offline)**:
   - Zero `CircularProgressIndicator` or skeleton/shimmer loaders when loading donors, requests, or notifications.
   - No empty state screens (e.g. "No donors found in 5 km", "No active requests yet", "No notifications").
   - No network error state or "Retry" mechanism if API calls fail or offline.
3. **Form Validation Missing**:
   - `LoginScreen`: Allows submitting empty or malformed phone numbers without inline validation error.
   - `RegisterScreen`: Full name, age, and area fields lack validation (e.g., age must be positive number, minimum name length).
   - `EmergencyFormScreen`: No check for valid numeric units or non-empty hospital string.
4. **Hardcoded Strings**:
   - All screen titles, labels, badges, and placeholder values are currently hardcoded directly into Kotlin Composable files rather than referenced via `res/values/strings.xml`.
5. **No Pull-to-Refresh or Dynamic List Updates**:
   - `HomeScreen`, `SearchResultsScreen`, `ActiveRequestsScreen`, and `NotificationsScreen` do not support pull-to-refresh (`PullToRefreshBox` / `SwipeRefresh`).
6. **No Request Throttling / Double Submissions**:
   - Action buttons (e.g. "Create profile", "Emergency blood request", "Verify & continue") remain active and can be tapped repeatedly during async operations.
7. **Lack of Dynamic Feedback**:
   - No `SnackbarHostState` or Toast notifications when requests succeed (e.g. "Request created successfully", "Profile updated", "Preferences saved").

