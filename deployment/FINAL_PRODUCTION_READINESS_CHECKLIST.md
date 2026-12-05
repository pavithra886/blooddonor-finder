# Final Production Readiness Checklist (Step 21)

**Project:** Blood Donor Finder (`blooddonorfinder3`)  
**Status:** **Local Engineering & Security Verification Complete | Public Production Release Pending Infrastructure, Signing & Explicit Owner Approval**

---

## Production Go-Live Checklist

| Area | Requirement | Current Status |
|---|---|---|
| **Web Domain & Hosting** | HTTPS production domain + `vercel.json` SPA rewrite + security headers | `vercel.json` Ready / Domain **Pending** |
| **API Domain & PHP Hosting** | HTTPS PHP 8.2+ host with `APP_ENV=production`, `APP_DEBUG=false`, `display_errors=0` | Code Ready / Host **Pending** |
| **Production MySQL** | Dedicated least-privilege MySQL user, schema + Step 10 migrations applied | Migrations Ready / Prod DB **Pending** |
| **FastAPI AI Hosting** | Private `127.0.0.1:8000` / internal VPC with `donor_acceptance_model.joblib` & FAISS index | Code & Models Ready / Host **Pending** |
| **HTTPS & CORS** | Valid TLS certs + `CORS_ALLOWED_ORIGIN` & `CORS_ALLOWED_ORIGINS` locked to prod origins | Config Ready / Prod Origins **Pending** |
| **Environment Variables** | Prod `DB_*`, `GEMINI_API_KEY`, `FAST2SMS_API_KEY`, `VITE_API_BASE_URL` | Templates Ready / Secrets **Pending** |
| **Database Backups & Restore** | Pre-migration backup exists (`database/backups/blood_donor_finder_pre_step10.sql`); schedule automated prod backups & test restore | Local Backup Verified / Prod Schedule **Pending** |
| **Monitoring & Error Logging** | Server-side PHP/Apache/FastAPI log rotation & uptime alerts on `/health` | Runbook Ready / Prod Setup **Pending** |
| **Android Signing** | Release `.jks` keystore + `keystore.properties` + `bundleRelease` AAB verification | **Blocked** (needs owner approval & keystore) |
| **Google Play Console** | App listing, Privacy Policy URL, Data Safety form (location, phone, email, health/blood group), target API compliance | **Pending** owner submission |
