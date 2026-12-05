# PHP REST API Deployment Guide (`backend/`)

## 1. Requirements
- PHP 8.2+ with `pdo_mysql`, `curl`, `json`, `mbstring`, `openssl`
- Apache 2.4 (`mod_rewrite` enabled) or Nginx + PHP-FPM
- DocumentRoot / Alias pointing to `backend/public/`

## 2. Production `.env` Settings (`backend/.env`)
```ini
APP_ENV=production
APP_DEBUG=false
CORS_ALLOWED_ORIGIN=https://<your-web-domain>
AI_SERVICE_URL=http://127.0.0.1:8000
AI_SERVICE_ENABLED=true
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=blood_donor_finder
DB_USER=<db_user>
DB_PASS=<strong_password>
SMS_DEV_MODE=false
```
- When `APP_ENV=production`, `backend/public/index.php` sets `display_errors = 0`, `log_errors = 1`, and `backend/config/database.php` logs PDO exceptions server-side without returning raw SQL errors to clients.

## 3. Local XAMPP Sync Reminder
- On this workstation, Apache serves from `C:\xampp\htdocs\blooddonorfinder3\backend\`. Always sync `backend\` into `C:\xampp\htdocs\blooddonorfinder3\backend\` (excluding `.env`):
  ```powershell
  robocopy "backend" "C:\xampp\htdocs\blooddonorfinder3\backend" /E /XF .env /XD vendor
  ```

## 4. Health Verification
```powershell
Invoke-WebRequest -Uri "http://localhost/blooddonorfinder3/backend/public/" -UseBasicParsing
```
Expected: HTTP `200` with `{"success":true,"message":"Blood Donor Finder API v1.0",...}`.
