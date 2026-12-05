# Step 16 — Complete Security Audit Report

**Project:** Blood Donor Finder (`blooddonorfinder3`)  
**Scope:** PHP REST API (`backend/`), MySQL (`blood_donor_finder`), FastAPI AI Microservice (`ai_service/`), React Web App (`web-app/`), and Android App (`app/`).

---

## 1. Live Security Verification (`test_step16_security.php`)

| Security Check | Target / Attack Vector | Expected | Observed | Status |
|---|---|---|---|---|
| Unauthenticated Access | `GET /me`, `/requests`, `/tracking/active`, `/ai/conversations`, `/me/donations` | `401` | `401` on all 5 endpoints | Passed |
| Invalid Bearer Token | `GET /me` with `Authorization: Bearer invalid_token_xyz_123` | `401` | `401` | Passed |
| Cross-User Request Cancel | Donor (`sec_u2`) canceling Recipient (`sec_u1`) request | `403` | `403` | Passed |
| Cross-User AI Conversation Access/Delete | `sec_u2` accessing/deleting `sec_u1` conversation | `403` / `404` | `404` / `404` (user-scoped query) | Passed |
| Cross-User Tracking Stop | Unrelated `sec_u3` stopping `sec_u1`/`sec_u2` tracking session | `403` | `403` | Passed |
| SQL Injection Probe | `GET /donors/search?blood_group=' OR 1=1--` | Safe rejection, no SQL error | `422`, `sqlLeak=NO` | Passed |

---

## 2. Static & Configuration Security Audit

### 2.1 PHP Backend & MySQL
- **Prepared Statements:** Static scan of `backend/` confirmed all `->query(...)` calls (`escalate_radius.php`, `BloodRequest.php`, `DonationRecord.php`, `HospitalFacility.php`) are parameterless static SQL; all user-supplied parameters use PDO prepared statements.
- **Production Error Masking & Headers:** `backend/public/index.php` sets `display_errors=0` when `APP_ENV=production`; `database.php` hides raw PDO error messages in production; `Response.php` sets `X-Content-Type-Options: nosniff` and respects `CORS_ALLOWED_ORIGIN`.
- **Finding — Local MySQL Privilege Baseline:** `SELECT User, Host, plugin FROM mysql.user` on local XAMPP showed `root@localhost` / `root@127.0.0.1` / `root@::1` with empty password. **Action for Staging/Production:** Create a dedicated least-privilege MySQL user with a strong password (`GRANT SELECT, INSERT, UPDATE, DELETE` on `blood_donor_finder_staging` / `blood_donor_finder`).

### 2.2 FastAPI AI Microservice (`ai_service/main.py`)
- **Finding — Wildcard CORS (`allow_origins=["*"]`):** Acceptable only because FastAPI is bound locally (`127.0.0.1:8000`) and proxied through the PHP backend (`AiController`). **Action for Production:** Keep FastAPI unexposed to the public internet (localhost/private VPC only) or restrict `allow_origins` to the backend/internal origin.
- **Secrets:** `GEMINI_API_KEY` is loaded from environment/`.env` on the server and never sent to web or Android clients.

### 2.3 Web Application (`web-app/`)
- **Secret Hygiene:** Static scan of `web-app/src/` confirmed **zero** Gemini API keys, database credentials, or server secrets in frontend source.
- **Finding — `localStorage` Token Storage (`web-app/src/api/client.ts`):** Bearer tokens are stored in `localStorage` (`TOKEN_STORAGE_KEY`). While standard for decoupled SPAs, `localStorage` is readable by any injected script if an XSS vulnerability occurs. Mitigation: strict React JSX escaping (no `dangerouslySetInnerHTML`), CSP headers on the web host, and HTTPS-only transport in staging/production.

### 2.4 Android Application (`app/`)
- **HTTPS / Cleartext Policy:** `app/src/main/AndroidManifest.xml` retains `android:usesCleartextTraffic="true"` for local XAMPP LAN debugging, while `app/src/release/res/xml/network_security_config.xml` explicitly enforces `<base-config cleartextTrafficPermitted="false">` for release builds, and `ApiClient.kt` disables HTTP body logging (`HttpLoggingInterceptor.Level.NONE`) when `!BuildConfig.DEBUG`.
- **Finding — Localhost/LAN & Key Fallbacks in `app/build.gradle.kts` & `AuthScreens.kt`:** `app/build.gradle.kts` `defaultConfig` contains a development fallback (`172.23.176.207` and `MAP_API_KEY` fallback), and `AuthScreens.kt` has `serverIp: String = "172.23.176.207"`. **Action for Release:** Always supply production `API_BASE_URL` (HTTPS) and `MAP_API_KEY` via `local.properties` / CI environment secrets before building `assembleRelease` / `bundleRelease`, and remove/override dev fallback defaults in release CI checks.

---

## 3. Step 16 Conclusion

Authentication, Bearer token validation, cross-user authorization boundaries, prepared-statement SQL safety, and frontend secret isolation all passed active verification. Remaining hardening items apply strictly to staging/production environment provisioning and release build configuration.
