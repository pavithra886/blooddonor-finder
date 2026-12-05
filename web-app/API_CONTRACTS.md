# Blood Donor Finder — Verified API Contracts & Session Security

**Base URL (`VITE_API_BASE_URL`):** `http://localhost/blooddonorfinder3/backend/public`  
**Response Envelope (`backend/core/Response.php`):**
```json
{
  "success": true,
  "message": "Human-readable status",
  "data": {}
}
```
**Authentication (`backend/core/AuthMiddleware.php`):**
- Header: `Authorization: Bearer <token>` (64-hex token stored in MySQL `api_tokens`, 30-day expiry).
- CORS headers (`backend/public/index.php` & `Response.php`): `Access-Control-Allow-Origin: *`, `Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS`, `Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With, Accept`.

---

## 1. Verified Endpoints

### Health & Public Reference
| Method | Path | Auth | Notes |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Public | API health & version check (`version`, `status`, `db`) |
| `GET` | `/blood-banks` | Public/Optional | List facilities (`lat`, `lng`, `q`, `category`) |
| `GET` | `/areas` | Public | Area search |
| `GET` | `/compatibility/{group}` | Public | Blood compatibility matrix for group (`O+`, `A-`, etc.) |

### Authentication (`AuthController.php`)
| Method | Path | Auth | Request Body | Response `data` |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/auth/email-login` | Public | `{ email, password }` | `AuthResponseData` (`user`, `token`, `refresh_token`, `expires_at`, `is_new_user`) |
| `POST` | `/auth/email-register` | Public | `{ full_name, email, password, current_role }` | `AuthResponseData` |
| `POST` | `/auth/send-otp` | Public | `{ phone }` (normalized to E.164) | `SendOtpResponseData` (`phone`, `masked_phone`, `expires_in`, `cooldown`, `sms_sent`) |
| `POST` | `/auth/verify-otp` | Public | `{ phone, code, otp }` | `AuthResponseData` |
| `POST` | `/auth/logout` | Bearer | `{}` | `null` |
| `POST` | `/auth/refresh` | Bearer/Token | Uncertain — not called by Android `ApiService.kt` | Needs inspection before use |

### User Profile & Role (`UserController.php`)
| Method | Path | Auth | Request Body / Query | Response `data` |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/me` | Bearer | — | `UserProfileDto` |
| `PUT` | `/me` | Bearer | `UpdateProfileRequest` (`full_name`, `phone`, `blood_group`, `age`, `date_of_birth`, `gender`, `area_name`, `current_role`) | `UserProfileDto` |
| `POST` | `/me/register-profile` | Bearer | `RegisterProfileRequest` | `UserProfileDto` |
| `POST` | `/me/role` | Bearer | `{ current_role }` | `UserProfileDto` |
| `PUT` | `/me/availability` | Bearer | `{ is_available }` | Status |
| `PUT` | `/me/location` | Bearer | `{ lat, lng, accuracy, timestamp }` | Status |
| `PUT` | `/me/permissions` | Bearer | `Record<string, string>` | Status |
| `GET` | `/me/eligibility` | Bearer | — | `EligibilityProfileDto` |
| `POST` | `/me/eligibility-check` | Bearer | `EligibilityCheckRequestDto` | `EligibilityProfileDto` |
| `GET` | `/me/donations` | Bearer | — | `DonationListResponse` *(Note: returned 500 in earlier Apache logs; verify before UI integration)* |
| `POST` | `/me/donations` | Bearer | Donation payload | `DonationRecordDto` |
| `GET` | `/home` | Optional | — | `HomeFeedData` *(Note: returned 500 in earlier Apache logs; verify before UI integration)* |

### Donors & Search (`DonorController.php`)
| Method | Path | Auth | Query / Params | Response `data` |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/donors/search` | Bearer | `blood_group`, `radius_km`, `include_compatible`, `lat`, `lng`, `sort` (`best` \| `nearest`) | `{ count, blood_group, donors: DonorDto[] }` |
| `GET` | `/donors/pins` | Bearer | `lat`, `lng`, `radius` | Nearby pin array |
| `GET` | `/donors/{id}` | Bearer | Path `id` | `DonorDto` |
| `GET` | `/me/alert-settings` | Bearer | — | `DonorAlertSettingsDto` |
| `PUT` | `/me/alert-settings` | Bearer | `DonorAlertSettingsDto` | `DonorAlertSettingsDto` |

### Blood Requests & Matching (`RequestController.php`)
| Method | Path | Auth | Request / Query | Response `data` |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/requests` | Bearer | `CreateBloodRequestPayload` | `BloodRequestDto` |
| `GET` | `/requests` | Bearer | `status?`, `type?` | `{ count, requests: BloodRequestDto[], stats? }` |
| `GET` | `/requests/stats` | Bearer | — | `RequestStatsDto` |
| `GET` | `/requests/{id}` | Bearer | Path `id` | `BloodRequestDto` |
| `POST` | `/requests/{id}/match` | Bearer | — | `AiMatchResponseData` |
| `GET` | `/requests/{id}/matches` | Bearer | — | `{ request, matches: MatchedDonorDto[] }` |
| `GET` | `/requests/{id}/matches/{donorId}/breakdown` | Bearer | — | `AiScoreBreakdownDto` |
| `POST` | `/requests/{id}/select-donor` | Bearer | `{ donor_id }` | Status |
| `POST` | `/requests/{id}/respond` | Bearer | `{ action: "accept" \| "reject" }` | `BloodRequestDto` |
| `POST` | `/requests/{id}/cancel` | Bearer | — | Status |
| `POST` | `/requests/{id}/fulfill` | Bearer | — | Status |
| `GET` | `/requests/{id}/timeline` | Bearer | — | `TimelineItemDto[]` |
| `GET` | `/requests/{id}/accepted-donor` | Bearer | — | `DonorDto` |

### Live Tracking, Geofencing, Notifications & AI (`TrackingController`, `GeofenceController`, `NotificationController`, `AiController`)
- Tracking: `POST /tracking/request`, `POST /tracking/{id}/respond`, `POST /tracking/donor-location`, `GET /tracking/active`, `GET /tracking/{id}`, `POST /tracking/{id}/stop`
- Geofencing: `GET /me/geofences`, `POST /me/geofence-event`, `POST /requests/{id}/geofence-notify`
- Notifications: `GET /notifications`, `POST /notifications/read-all`, `POST /notifications/{id}/read`, `POST /notifications/nearby-check`
- AI Blood Guide (proxied to FastAPI `:8000`): `POST /ai/chat`, `GET /ai/conversations`, `GET /ai/conversations/{id}`, `DELETE /ai/conversations/{id}`, `POST /ai/conversations/{id}/clear`, `POST /ai/regenerate`

---

## 2. Uncertain / Unverified Contracts
- `POST /auth/refresh`, `PUT /me/settings`, `DELETE /me`, `GET /me/dashboard`, `GET /donors/{id}/contact`, and `POST /emergency/*`: present in `backend/public/index.php`, not all DTOs are strictly typed in Android `ApiService.kt` (`Map<String, Any>` or unused). Inspect controller responses before building UI for those endpoints.

---

## 3. Browser Session & Token Security Recommendation
- **Current Compatibility:** Because the existing PHP `AuthMiddleware` requires `Authorization: Bearer <token>` (shared with the Android app), the web foundation reads/clears the session token via `sessionStorage` / `localStorage` (`auth_token`) without logging it to console.
- **XSS Risk:** Storing Bearer tokens in `localStorage` or `sessionStorage` exposes them to JavaScript-based Cross-Site Scripting (XSS) attacks.
- **Recommended Production Upgrade (non-breaking to Android):** In a future backend update, `AuthController` can issue an `HttpOnly; Secure; SameSite=Lax` cookie for web clients alongside the existing JSON `token` for Android, and `AuthMiddleware` can accept either the `Authorization: Bearer` header (Android) or the `HttpOnly` cookie (Web), eliminating token exposure to browser JS.
