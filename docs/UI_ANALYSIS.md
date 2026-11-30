# UI Analysis & Architecture Audit: Blood Donor Finder (BloodFinder)

**Project Name**: Blood Donor Finder (`blooddonorfinder3`)  
**Package Name**: `com.example.blooddonorfinder3`  
**Platform**: Android (Target SDK 37, Min SDK 24 / 26)  
**Language**: Kotlin (v2.2.10)  
**UI Toolkit**: Jetpack Compose with Material 3 (Compose BOM 2026.02.01)  
**Navigation**: Jetpack Navigation Compose (`NavHost`, `ScreenRoutes`)  
**Architecture Pattern**: MVVM (Transitioning from static prototype to full-stack reactive MVVM)  

---

## 1. Screen-by-Screen Inventory, Elements, Dummy Sources, User Actions & Entities

The project implements 32 distinct screens (including introductory onboarding). Below is the comprehensive audit of every screen:

| Screen # | Route & Screen Name | Composable & File | UI Elements Present | Where Dummy Data Comes From | User Actions / Triggers | Associated Entities |
|---|---|---|---|---|---|---|
| **01** | `splash`<br>Splash | `SplashScreen`<br>`SplashScreen.kt` | Animated pulse blood drop icon, app title, subtitle tag | Hardcoded string literals in composable | 1.5s delay timer / tap to transition to onboarding | `AppConfig` |
| **02** | `onboarding1`<br>Onboarding 1 | `Onboarding1Screen`<br>`OnboardingScreens.kt` | Step badge "01", illustration card, headline, description, 3-dot step indicators, "Next", "Skip" | Hardcoded strings in composable | Tap "Next" -> Screen 3; Tap "Skip" -> Screen 5 (Login) | `OnboardingStep` |
| **03** | `onboarding2`<br>Onboarding 2 | `Onboarding2Screen`<br>`OnboardingScreens.kt` | Step badge "02", radar/geofence icon, headline, description, step indicators, "Next", "Skip" | Hardcoded strings in composable | Tap "Next" -> Screen 4; Tap "Skip" -> Screen 5 (Login) | `OnboardingStep` |
| **04** | `onboarding3`<br>Onboarding 3 | `Onboarding3Screen`<br>`OnboardingScreens.kt` | Step badge "03", trust shield icon, headline, description, step indicators, "Get Started", "Skip" | Hardcoded strings in composable | Tap "Get Started" / "Skip" -> Screen 5 (Login) | `OnboardingStep` |
| **05** | `login`<br>Login | `LoginScreen`<br>`AuthScreens.kt` | Screen header "05", title, subtitle, mobile number `OutlinedTextField` with static `+91` prefix, "Send OTP" button, terms disclaimer | Hardcoded local state `phoneText = "98765 43210"` | Edit phone number, tap "Send OTP" -> Screen 6; Back button | `User`, `AuthToken` |
| **06** | `otp`<br>OTP Verification | `OtpVerificationScreen`<br>`AuthScreens.kt` | Screen header "06", Shield badge, 6 OTP digit boxes, timer text "Resend code in 00:24", "Change mobile number" link, "Verify & continue" button, security banner | Hardcoded local state `otpValues = ["4","8","2","6","1","7"]`, hardcoded phone string | Tap "Change mobile number" -> Back; Tap "Verify & continue" -> Screen 7 | `User`, `OtpCode`, `AuthToken` |
| **07** | `register`<br>Register Profile | `RegisterScreen`<br>`AuthScreens.kt` | Screen header "07", Name input, Age input, Gender input, Blood group 8-chip selector grid, Area input, Role segmented switch (Donor/Recipient), "Create profile" button | Hardcoded local state: Name "Meera Nair", Age "29", Gender "Female", Blood group "B+", Area "Indiranagar, Bengaluru", Role "Recipient" | Edit fields, select blood group, switch role, tap "Create profile" -> Screen 8 | `User`, `DonorProfile`, `Area` |
| **08** | `permissions`<br>Permissions | `PermissionsScreen`<br>`PermissionsScreen.kt` | Screen header "08", 3 permission cards (Location, Background location, Notifications) with action buttons, "Continue with permissions", "Not now" button | Static layout copy; action buttons have empty lambdas `{}` | Tap action buttons (currently inert), tap "Continue" -> Screen 9; tap "Not now" -> Screen 9 | `UserPermissionState`, `DonorSettings` |
| **09** | `home`<br>Home Hub | `HomeScreen`<br>`HomeScreen.kt` | Header "09" with notifications bell, greeting with user name & area dropdown, search bar fake input, 8-button blood group grid, emergency request CTA banner, nearby top donor card, active request banner, bottom navigation bar | `AppViewModel`: `userName` ("Meera Nair"), `userArea` ("Indiranagar, Bengaluru"), `donorsList.first()` ("Aarav Sharma"), `activeRequest` (#BL1042) | Tap notifications, tap search bar, select blood group, tap Emergency Request -> Screen 12, tap Donor card -> Screen 26, tap Track Request -> Screen 22, bottom navigation | `User`, `Donor`, `BloodRequest`, `Notification` |
| **10** | `quick_search`<br>Quick Search | `QuickSearchScreen`<br>`QuickSearchScreen.kt` | Screen header "10", blood group chip grid, alert radius slider (1–20 km), "Include compatible blood types" switch, "Find donors" button, bottom bar | `AppViewModel`: `userBloodGroup` ("B+"), initial radius 5km | Select blood group, adjust slider, toggle compatible switch, tap "Find donors" -> Screen 11 | `DonorSearchFilter`, `BloodCompatibility` |
| **11** | `search_results`<br>Search Results | `SearchResultsScreen`<br>`SearchResultsScreen.kt` | Screen header "11", filter summary pills, tab switch ("Best match" / "Nearest"), list of donor cards (initials, name, distance, score, blood group, last donation, availability badge), map view icon button, bottom bar | `AppViewModel`: `donorsList` (3 mock donors: Aarav Sharma, Priya Rao, Imran Khan) | Switch tabs, tap donor card -> Screen 26 (Donor Profile), tap map icon -> Screen 25 (Donor Map View), back | `Donor`, `BloodCompatibility` |
| **12** | `emergency_form`<br>Emergency Request Form | `EmergencyFormScreen`<br>`EmergencyFormScreen.kt` | Screen header "12", request sub-badge, blood group selector grid, Units input, Needed by input, Hospital input, Contact phone input, Urgency tabs (Routine, Urgent, Critical), "Find compatible donors" button, bottom bar | Hardcoded initial state: units "2 units", needed by "Today, 2 PM", hospital "Manipal Hospital, HAL Road", contact "+91 98765 43210", urgency Urgent | Select blood group, edit units/time/hospital/phone, select urgency tab, tap "Find compatible donors" -> Screen 13 | `BloodRequest`, `HospitalFacility` |
| **13** | `ai_suggestion`<br>AI Suggestion Results | `AiSuggestionScreen`<br>`AiSuggestionScreen.kt` | Screen header "13", request badge, top donor match card with 98% circular score, explanation badge, secondary match candidate cards, "View score breakdown" link, "Notify nearby donors" CTA, bottom bar | `AppViewModel`: `donorsList`, top donor "Aarav Sharma" (score 98, distance 1.2 km, rested 122 days) | Tap hero card or "View score breakdown" -> Screen 14, tap "Notify nearby donors" -> Screen 17, tap candidate donor -> Screen 26 | `Donor`, `BloodRequest`, `MatchScoreBreakdown` |
| **14** | `score_breakdown`<br>Score Breakdown Sheet | `ScoreBreakdownScreen`<br>`ScoreBreakdownScreen.kt` | Screen header "14", request badge, donor circular score (98/100), 4 score progress components (Blood group 50/50, Distance 38/40, Rest period 10/10, Reliability bonus), "View compatibility chart" link, "Got it" button | Hardcoded progress values and donor mock in composable | Tap "View compatibility chart" -> Screen 15, tap "Got it" -> Screen 15; back | `MatchScoreBreakdown`, `Donor` |
| **15** | `compatibility_chart`<br>Compatibility Chart | `CompatibilityChartScreen`<br>`CompatibilityChartScreen.kt` | Screen header "15", blood group selector tabs (A+, A-, B+, B-, AB+, AB-, O+, O-), "Can give blood to" chips, "Can receive blood from" chips, clinical notes card | Hardcoded static compatibility matrix in composable | Select blood group tab to review giving/receiving compatibility rules | `BloodCompatibility` |
| **16** | `contact_donor_sheet`<br>Contact Donor Sheet | `ContactDonorSheetScreen`<br>`ContactDonorSheetScreen.kt` | Screen header "16", donor summary card, "Call donor" primary button, "Send SMS" outlined button, "Send emergency request" button | `AppViewModel`: `topDonor` ("Aarav Sharma", "+91 98450 12345") | Tap "Call donor", tap "Send SMS", tap "Send emergency request" -> Screen 18 | `Donor`, `BloodRequest` |
| **17** | `geofence_setup`<br>Geofence Setup | `GeofenceSetupScreen`<br>`GeofenceSetupScreen.kt` | Screen header "17", request tag, simulated map placeholder with radius circle, hospital title, radius slider (1–10 km), estimated recipient donors badge ("8 donors in range"), "Notify nearby donors" CTA | Hardcoded map canvas, hardcoded hospital name, slider local state `radiusValue = 3f`, hardcoded "8 donors" | Adjust slider, tap "Notify nearby donors" -> Screen 18 | `GeofenceConfig`, `BloodRequest`, `HospitalFacility` |
| **18** | `request_confirmation`<br>Request Confirmation | `RequestConfirmationScreen`<br>`RequestConfirmationScreen.kt` | Screen header "18", green check badge, request ID code "#BL1042", blood group, units, hospital, timeline estimate card ("8 donors alerted"), "Track request status" button, "Return to Home" button | `AppViewModel`: `activeRequest` (#BL1042) | Tap "Track request status" -> Screen 22, tap "Return to Home" -> Screen 9 | `BloodRequest`, `RequestTimeline` |
| **19** | `donor_alert_settings`<br>Donor Alert Settings | `DonorAlertSettingsScreen`<br>`DonorAlertSettingsScreen.kt` | Screen header "19", donor name & blood group banner, "Nearby requests" toggle, "Urgent alerts" toggle, "Sound & vibration" toggle, alert radius slider (1–20 km), "Save preferences" CTA | Hardcoded local switch states; `AppViewModel.topDonor.name` | Toggle switches, adjust slider, tap "Save preferences" -> Screen 27 | `DonorSettings`, `User` |
| **20** | `lockscreen_notification`<br>Geofence Lockscreen Notification | `LockscreenNotificationScreen`<br>`LockscreenNotificationScreen.kt` | Screen header "20", lockscreen clock ("09:41"), Android simulated push notification card with urgent badge, hospital & distance, "I can donate" button, "View details" button, Dismiss | Hardcoded static strings in composable | Tap "I can donate" -> Screen 21, tap "View details" -> Screen 21, tap Dismiss -> Back | `PushNotificationPayload`, `BloodRequest` |
| **21** | `donor_response`<br>Donor Response | `DonorResponseScreen`<br>`DonorResponseScreen.kt` | Screen header "21", emergency request summary card (#BL1042, 2 units B+, Manipal Hospital), distance and urgency banners, "I can donate" CTA, "Not available" secondary button, "View timeline" link | `AppViewModel`: `activeRequest` | Tap "I can donate" -> triggers `acceptRequest()` and navigates to Screen 24; tap "Not available" -> Screen 9; tap "View timeline" -> Screen 23 | `BloodRequest`, `RequestResponse` |
| **22** | `active_requests`<br>Active Requests List | `ActiveRequestsScreen`<br>`ActiveRequestsScreen.kt` | Screen header "22", status filter tabs ("Pending · 1", "Accepted · 1", "Fulfilled · 3"), active request card with step progress bar, hospital, contact, FAB "+" create request, bottom bar | `AppViewModel`: `activeRequest` | Filter tabs, tap request card -> Screen 23, tap "+" FAB -> Screen 12 | `BloodRequest`, `RequestTimeline` |
| **23** | `request_timeline`<br>Request Timeline Detail | `RequestTimelineScreen`<br>`RequestTimelineScreen.kt` | Screen header "23", request code, 5-step vertical timeline (Created -> Broadcasted -> Accepted -> En Route -> Completed), "View accepted donor" CTA, "Cancel request" button | `AppViewModel`: `activeRequest` | Tap "View accepted donor" -> Screen 24, tap "Cancel request" | `BloodRequest`, `RequestTimeline` |
| **24** | `donor_accepted`<br>Donor Accepted Detail | `DonorAcceptedScreen`<br>`DonorAcceptedScreen.kt` | Screen header "24", green success header, accepted donor card (Aarav Sharma, B+), ETA badge ("18 mins away"), "Call donor" button, "Directions to hospital" button, "Open timeline" button | `AppViewModel`: `topDonor` | Tap "Call donor" -> Screen 16, tap "Directions", tap "Open timeline" -> Screen 23 | `Donor`, `BloodRequest`, `HospitalFacility` |
| **25** | `donor_map_view`<br>Donor Map View | `DonorMapViewScreen`<br>`DonorMapViewScreen.kt` | Screen header "25", recipient group badge ("B+ recipient"), radius info pill ("5 km · 8 donors"), custom Canvas map placeholder with hospital pin and donor dots, bottom donor preview card | `AppViewModel`: `topDonor` ("Aarav Sharma"), hardcoded Canvas drawings | Tap donor card -> Screen 26 (Donor Profile), tap Filter icon, bottom bar | `Donor`, `HospitalFacility`, `GeoLocation` |
| **26** | `donor_profile`<br>Donor Profile | `DonorProfileScreen`<br>`DonorProfileScreen.kt` | Screen header "26", donor initials avatar, name, age, location, blood group tag, score badge (98/100), distance, last donation date, days rested, donor bio, recent donations list, "Call donor" button, "Share profile" button | `AppViewModel`: `topDonor` ("Aarav Sharma", 28, Indiranagar, 1.2 km, 122 days rested) | Tap "Call donor" -> Screen 16, tap "Share profile", back | `Donor`, `DonationRecord`, `User` |
| **27** | `donor_dashboard`<br>Donor Dashboard | `DonorDashboardScreen`<br>`DonorDashboardScreen.kt` | Screen header "27", donor initials "AS", "Hello, Aarav", availability toggle switch ("Available now"), geofence status card ("Active geofence · Indiranagar"), active accepted request banner, quick action tiles (Manage alerts, Eligibility checker, Log donation), bottom bar | `AppViewModel`: `userName` ("Aarav Sharma"), `isDonorAvailable`, `activeRequest` | Toggle availability switch, tap "Manage alerts" -> Screen 19, tap "Eligibility checker" -> Screen 28, tap Request banner -> Screen 24, tap Settings icon -> Screen 32 | `DonorProfile`, `BloodRequest`, `DonorSettings` |
| **28** | `eligibility_checker`<br>Eligibility Checker | `EligibilityCheckerScreen`<br>`EligibilityCheckerScreen.kt` | Screen header "28", eligibility result card ("Eligible to donate"), 4 checklist items (Age 18-65, Weight > 45kg, Last donation > 90 days, Health questionnaire), "Find donation center" CTA, "Edit answers" button | Hardcoded questions and static passed states in composable | Tap "Find donation center" -> Screen 31, tap "Edit answers" | `DonorEligibilityRule`, `DonationRecord` |
| **29** | `donation_history`<br>Donation History | `DonationHistoryScreen`<br>`DonationHistoryScreen.kt` | Screen header "29", total donations counter card ("3 donations", "9 lives saved"), list of donation history cards (Date, facility name, units, blood group, whole blood badge), FAB "+" to log donation | `AppViewModel`: `donationHistory` (3 static entries at Manipal Hospital and Rotary TTK) | Tap FAB "+" to log donation, tap donation item | `DonationRecord`, `HospitalFacility` |
| **30** | `notifications`<br>Notifications Inbox | `NotificationsScreen`<br>`NotificationsScreen.kt` | Screen header "30", unread count badge ("2 unread"), "Mark all read" button, grouped list of notification cards (icon, title, message, time ago, unread dot indicator) | `AppViewModel`: `notificationsList` (4 static items: donor accepted, community notified, request created, verified) | Tap "Mark all read", tap notification card -> navigates to relevant screen, tap settings icon -> Screen 32 | `NotificationItem`, `BloodRequest` |
| **31** | `blood_banks_hospitals`<br>Blood Banks & Hospitals | `BloodBanksHospitalsScreen`<br>`BloodBanksHospitalsScreen.kt` | Screen header "31", search/filter bar, map preview placeholder, list of facility cards (facility name, distance, facility type, open hours, phone call button, directions button) | `AppViewModel`: `hospitalList` (Manipal Hospital HAL Road, Rotary TTK Blood Bank, Chinmaya Mission Hospital) | Tap phone icon to dial, tap directions icon, search facilities | `HospitalFacility`, `GeoLocation` |
| **32** | `settings_help`<br>Settings, Help & Logout | `SettingsHelpScreen`<br>`SettingsHelpScreen.kt` | Screen header "32", user profile summary card (Initials avatar, Name, Phone, Blood group badge), preferences rows (Notifications, Geofence alerts, Dark mode), FAQ list, Terms of service, "Log out" button | `AppViewModel`: `userName` ("Meera Nair"), `userPhone` ("+91 98765 43210"), `userBloodGroup` ("B+") | Edit profile, toggle preferences, expand FAQs, tap "Log out" -> Screen 5 (Login) | `User`, `DonorSettings`, `AuthToken` |

---

## 2. In-Depth Root Cause Analysis: Screens 5, 6, 7, and 8

### Screen 05: Login (`LoginScreen`)
- **Symptoms & Broken Behavior**:
  1. Phone input field is pre-filled with the mock string `"98765 43210"`.
  2. The country code is a static non-interactive text label `+91 ` rather than a functional picker.
  3. No validation is performed on phone input: empty, alphabetic, or malformed inputs of length $\neq 10$ are accepted without inline error feedback.
  4. Pressing "Send OTP" immediately navigates to `ScreenRoutes.OTP` via `onSendOtp` without dispatching an actual Firebase Phone Auth request or contacting any SMS backend.
  5. The "Continue with email" flow (email + password, registration, forgot password) required by the specification is entirely absent from the Composable UI.
  6. The submit button lacks loading/busy states, allowing duplicate triggers.
- **Root Cause**:
  - `LoginScreen.kt` was written as a visual mockup with local `remember { mutableStateOf("98765 43210") }`. No ViewModel, repository, or Firebase Phone Auth callback was ever integrated.

### Screen 06: OTP Verification (`OtpVerificationScreen`)
- **Symptoms & Broken Behavior**:
  1. The 6-digit verification code is hardcoded to `listOf("4", "8", "2", "6", "1", "7")` and displayed in non-editable UI containers (`Surface` with `Text`). The user cannot type, clear, or paste digits.
  2. There is no auto-advance, backspace handling, clipboard paste listener, or Android SMS Retriever / Firebase Phone Auth auto-verification integration.
  3. The resend timer `"Resend code in 00:24"` is a static string with no active countdown loop or functional "Resend OTP" action.
  4. There is no maximum attempts counter or lockout handling.
  5. Incorrect or expired verification codes produce zero error states or feedback.
  6. Tapping "Verify & continue" unconditionally calls `onVerifyClick`, which navigates to `ScreenRoutes.REGISTER` without verifying the token against Firebase or sending an ID token to the PHP backend (`POST /auth/verify`) to obtain an API Bearer token.
  7. No session token is saved in `EncryptedSharedPreferences` or `DataStore`; auto-login on app restart does not exist.
- **Root Cause**:
  - `OtpVerificationScreen.kt` renders a static visual representation of 6 boxes using hardcoded characters. It lacks an `InputConnection`, `FocusRequester`, countdown timer coroutine, Firebase `PhoneAuthCredential` handler, and backend token exchange service.

### Screen 07: Profile Registration (`RegisterScreen`)
- **Symptoms & Broken Behavior**:
  1. All form inputs are pre-populated with demo data: Name `"Meera Nair"`, Age `"29"`, Gender `"Female"`, Blood Group `"B+"`, Area `"Indiranagar, Bengaluru"`, Role `"Recipient"`.
  2. Input validation is non-existent: age is not constrained to the legal 18–65 blood donation range, name length is unchecked, and no inline field errors are shown.
  3. Gender is an open text field instead of a dropdown or option selector.
  4. Area is a free-form string rather than an autocomplete selector tied to the database `areas` table.
  5. The "Last donation date" field required for users who choose the "Donor" role is completely missing.
  6. Submitting the form calls `onRegisterComplete`, which navigates to `ScreenRoutes.PERMISSIONS` without making a network request, writing to MySQL, or updating the session profile.
- **Root Cause**:
  - `RegisterScreen.kt` maintains static local state variables initialized with designer mock data. It has no connection to `AuthRepository`, `UserRepository`, or the PHP REST endpoints.

### Screen 08: Permissions (`PermissionsScreen`)
- **Symptoms & Broken Behavior**:
  1. The permission cards for Location, Background Location, and Notifications have empty action lambdas (`onActionClick = {}`). Clicking them does nothing.
  2. Card states are static and do not reflect the live permission status of the device (Granted, Denied, or Permanently Denied).
  3. The app does not request Android runtime permissions in the mandated sequence:
     - Notification (`POST_NOTIFICATIONS`, API 33+)
     - Foreground Location (`ACCESS_FINE_LOCATION` + `ACCESS_COARSE_LOCATION`)
     - Background Location (`ACCESS_BACKGROUND_LOCATION`) requested separately on Android 11+ with a rationale dialog directing the user to system settings.
  4. "Continue with permissions" and "Not now" both unconditionally navigate to `ScreenRoutes.HOME`.
  5. The app fails to handle disabled location services (`SettingsClient` resolution), battery optimization exemption hints, or runtime permission revocation on app resume.
  6. `AndroidManifest.xml` lacks the required `foregroundServiceType="location"` declaration for background geofence monitoring.
- **Root Cause**:
  - `PermissionsScreen.kt` is purely cosmetic. No `ActivityResultLauncher`, `ContextCompat.checkSelfPermission`, or permission state observers are attached to the UI.

---

## 3. Inferred Database Entities and Relationships

```mermaid
erDiagram
    USERS ||--o{ API_TOKENS : "issues"
    USERS ||--o{ DONOR_PROFILES : "has one"
    USERS ||--o{ BLOOD_REQUESTS : "creates (as recipient)"
    USERS ||--o{ REQUEST_DONOR_MATCHES : "matches as donor"
    USERS ||--o{ DONATIONS : "records"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ DONOR_SETTINGS : "has one"
    AREAS ||--o{ USERS : "resides in"
    BLOOD_REQUESTS ||--o{ REQUEST_DONOR_MATCHES : "receives"
    BLOOD_REQUESTS ||--o{ REQUEST_TIMELINE : "logs events"
    BLOOD_BANKS ||--o{ BLOOD_REQUESTS : "associated with"

    USERS {
        int id PK
        string firebase_uid UK
        string name
        string phone UK
        string email UK
        int age
        string gender
        string blood_group
        enum role
        int area_id FK
        decimal lat
        decimal lng
        boolean is_available
        date last_donation_date
        float alert_radius_km
        boolean alert_only_compatible
        boolean show_phone
        string fcm_token
        datetime created_at
        datetime updated_at
    }

    API_TOKENS {
        int id PK
        int user_id FK
        string token UK
        datetime expires_at
        datetime created_at
    }

    AREAS {
        int id PK
        string name
        string city
        decimal lat
        decimal lng
    }

    BLOOD_REQUESTS {
        int id PK
        int requester_id FK
        string blood_group
        int units
        string hospital_name
        decimal hospital_lat
        decimal hospital_lng
        enum urgency
        enum status
        int current_radius_km
        datetime created_at
    }

    REQUEST_DONOR_MATCHES {
        int id PK
        int request_id FK
        int donor_id FK
        int score
        enum status
        datetime notified_at
        datetime responded_at
    }

    REQUEST_TIMELINE {
        int id PK
        int request_id FK
        string event_title
        string event_description
        datetime event_time
    }

    DONATIONS {
        int id PK
        int user_id FK
        date donation_date
        string facility_name
        string donation_type
        int units
        datetime created_at
    }

    BLOOD_BANKS {
        int id PK
        string name
        string facility_type
        string phone
        string open_hours
        decimal lat
        decimal lng
        string address
    }

    BLOOD_COMPATIBILITY {
        int id PK
        string recipient_group
        string donor_group
        boolean is_compatible
    }
```
