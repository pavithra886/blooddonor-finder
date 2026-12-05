# Staging Deployment Plan & Hosting Requirements

## 1. Staging Architecture
```
[React Web App (HTTPS)] ──▶ [PHP REST API (Apache/Nginx + HTTPS)] ──▶ [MySQL Staging DB]
[Android Release/Staging] ──┘                │
                                             ▼ (Private 127.0.0.1:8000)
                                  [FastAPI AI Microservice]
                                  (ML + FAISS RAG + Gemini)
```

## 2. Hosting Options (No Provider Assumed)
- **Option A (Single Linux VPS — e.g. Ubuntu 22.04/24.04):**
  - Nginx/Apache with Let's Encrypt TLS (`certbot`) serving `web-app/dist/` and `backend/public/`, MySQL 8 / MariaDB (`blood_donor_finder_staging`), and `systemd` running `uvicorn main:app --host 127.0.0.1 --port 8000`.
- **Option B (Split Hosting):**
  - **Web (`web-app/dist/`):** Vercel / Netlify / Cloudflare Pages (SPA rewrite via `web-app/vercel.json`, HTTPS automatic).
  - **Backend + DB + FastAPI:** Linux VPS / Cloud VM with PHP 8.2+, MySQL, and Python 3.11+ (`ai_service` bound to `127.0.0.1:8000`).

## 3. Minimum Server / Hosting Requirements
- **PHP Backend:** PHP 8.2+ (`pdo_mysql`, `curl`, `json`, `mbstring`, `openssl`), Apache `mod_rewrite` or Nginx PHP-FPM.
- **Database:** MySQL 8.0+ or MariaDB 10.6+ (separate `blood_donor_finder_staging` database).
- **FastAPI AI Service:** Python 3.10–3.13, ~2 GB RAM recommended (PyTorch CPU + `all-MiniLM-L6-v2` + FAISS + `donor_acceptance_model.joblib`).
- **TLS / HTTPS:** Required for browser `navigator.geolocation`, secure Bearer token transport, and Android release `cleartextTrafficPermitted="false"`.

## 4. Missing Details Required Before External Staging Deployment
1. Staging Web URL / Domain (for `CORS_ALLOWED_ORIGIN` in `backend/.env`).
2. Staging API URL / Domain (for `VITE_API_BASE_URL` in `web-app/.env` and Android `BACKEND_SERVER_IP`).
3. Staging MySQL host, database name (`blood_donor_finder_staging`), and least-privilege user/password.
4. Explicit approval + keystore details if you want to generate a signed Android release `.aab` / `.apk`.
