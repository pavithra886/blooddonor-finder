# Production Security Checklist

## Secrets & Environment
- [ ] `backend/.env`, `ai_service/.env`, `web-app/.env`, and `local.properties` are excluded by `.gitignore`.
- [ ] `APP_ENV=production` and `APP_DEBUG=false` in `backend/.env` (disables PHP `display_errors` and raw PDO error messages).
- [ ] `GEMINI_API_KEY`, `DB_PASS`, and `FAST2SMS_API_KEY` exist only in server `.env` files (never in `web-app/` or Android APK).
- [ ] Rotate any `GEMINI_API_KEY` or `MAP_API_KEY` that was ever used in development before public launch.

## Transport & CORS
- [ ] Enforce **HTTPS** for PHP REST API, React web app, and Android `ApiClient` (`usesCleartextTraffic="false"` in release Android build).
- [ ] Set `CORS_ALLOWED_ORIGIN=https://<your-web-domain>` in `backend/.env` (replace wildcard `*`).
- [ ] Keep FastAPI (`127.0.0.1:8000`) firewalled / private behind Apache/PHP proxy.

## Authentication & Authorization
- [ ] All protected PHP routes call `AuthMiddleware::authenticate()` (Bearer token checked against `api_tokens` with expiry).
- [ ] Cross-user ownership checks verified on `requests/{id}/cancel`, `ai/conversations/{id}`, and `tracking/*`.
- [ ] **Future Web Hardening:** Consider migrating browser session storage from `localStorage` (`bdf_auth_token`) to `HttpOnly; Secure; SameSite=Lax` cookies issued by `AuthController` (while keeping `Authorization: Bearer` for Android).

## Database & Backups
- [ ] Dedicated MySQL user with privileges scoped to `blood_donor_finder` only (not `root` with empty password).
- [ ] Automated daily `mysqldump` backups configured and restore tested.
