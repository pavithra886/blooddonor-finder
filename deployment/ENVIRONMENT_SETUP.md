# Environment Setup Guide (Local, Testing, Production)

Never commit `.env` files or `local.properties` to Git. All templates below use placeholders only.

---

## 1. PHP Backend (`backend/.env`, template: `backend/.env.example`)
| Variable | Local Development | Production |
| :--- | :--- | :--- |
| `DB_HOST` | `127.0.0.1` | `<prod-db-host>` |
| `DB_PORT` | `3306` | `3306` |
| `DB_NAME` | `blood_donor_finder` | `blood_donor_finder` |
| `DB_USER` | `root` | `<dedicated-least-privilege-db-user>` |
| `DB_PASS` | *(empty for local XAMPP)* | `<strong-db-password>` |
| `APP_ENV` | `development` | `production` |
| `APP_DEBUG` | `true` | `false` |
| `CORS_ALLOWED_ORIGIN` | `*` | `https://<your-web-domain>` |
| `AI_SERVICE_URL` | `http://127.0.0.1:8000` | `http://127.0.0.1:8000` |
| `SMS_DEV_MODE` | `true` or `false` | `false` |
| `FAST2SMS_API_KEY` | `<your_key>` | `<your_prod_key>` |

---

## 2. FastAPI AI Service (`ai_service/.env`, template: `ai_service/.env.example`)
| Variable | Value |
| :--- | :--- |
| `GEMINI_API_KEY` | `<your_gemini_api_key>` |
| `GEMINI_MODEL` | `gemini-flash-lite-latest` |
| `EMBEDDING_MODEL` | `all-MiniLM-L6-v2` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASS` | Matches `backend/.env` |

---

## 3. React Web App (`web-app/.env`, template: `web-app/.env.example`)
| Variable | Local Development | Production |
| :--- | :--- | :--- |
| `VITE_API_BASE_URL` | `http://localhost/blooddonorfinder3/backend/public` | `https://<your-api-domain>/backend/public` |

> **Security:** Never place `GEMINI_API_KEY`, `DB_PASS`, or `FAST2SMS_API_KEY` in `web-app/.env` (`VITE_*` variables are bundled into client JavaScript).

---

## 4. Android App (`local.properties` / Gradle properties)
- `BACKEND_SERVER_IP` or `backendServerIp`: LAN IP in local dev, production host in release.
- `MAP_API_KEY` / `ESRI_API_KEY` / `CARTO_API_KEY`: Configured in `local.properties` (gitignored).
