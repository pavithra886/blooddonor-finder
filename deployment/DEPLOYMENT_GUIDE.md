# Blood Donor Finder — Master Deployment Guide

## Architecture Overview
The Blood Donor Finder platform consists of five integrated components:
1. **MySQL Database (`blood_donor_finder`)** — Shared relational store for users, donors, requests, tracking sessions, donations, and AI conversations.
2. **PHP REST API (`backend/public/`)** — Apache/PHP 8.2+ API serving both Android and React web clients.
3. **FastAPI AI Microservice (`ai_service/main.py`)** — Local/private Python service (`127.0.0.1:8000`) providing donor ML scoring (`donor_acceptance_model.joblib`), demand prediction, and Gemini + FAISS RAG AI Blood Guide.
4. **React Web Application (`web-app/`)** — Vite + TypeScript + Tailwind + MapLibre GL SPA communicating with the PHP REST API via `VITE_API_BASE_URL`.
5. **Android Application (`app/`)** — Native Kotlin + Jetpack Compose app communicating with the PHP REST API via Retrofit.

## Recommended Deployment Order
1. **Database:** Back up MySQL (`DATABASE_BACKUP_RESTORE.md`), verify schema and migrations (`schema.sql`, `eligibility_donations_migration.sql`, `tracking_columns_repair_migration.sql`).
2. **FastAPI AI Service:** Configure `ai_service/.env` and start Uvicorn on `127.0.0.1:8000` (`FASTAPI_DEPLOYMENT_GUIDE.md`).
3. **PHP Backend:** Configure `backend/.env` (`APP_ENV=production`, `CORS_ALLOWED_ORIGIN`), deploy to Apache/Nginx (`BACKEND_DEPLOYMENT_GUIDE.md`), and verify `/`.
4. **React Web App:** Configure `web-app/.env` (`VITE_API_BASE_URL`), run `npm run build`, and deploy `web-app/dist/` (`WEB_DEPLOYMENT_GUIDE.md`).
5. **Android App:** Configure release `BACKEND_SERVER_IP` / HTTPS base URL and release keystore in `local.properties` (`ANDROID_RELEASE_GUIDE.md`), then build signed AAB/APK.
6. **Final Verification:** Complete `PRODUCTION_SECURITY_CHECKLIST.md` before opening public traffic.
