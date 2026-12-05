# React Web Application Deployment Guide (`web-app/`)

## 1. Prerequisites
- Node.js 20+ (verified with Node `v26.14.0`, npm `11.21.3`)
- `web-app/.env` configured with `VITE_API_BASE_URL` pointing to your HTTPS PHP API URL.

## 2. Build Production Bundle
```powershell
cd web-app
npm ci
npm run build
```
Output is generated in `web-app/dist/` with route-level code splitting (`React.lazy` + `Suspense`).

## 3. SPA Routing (Direct URL Refresh Support)
- **Vercel:** Included via [web-app/vercel.json](file:///c:/Users/SCAD%20LAB/AndroidStudioProjects/blooddonorfinder3/web-app/vercel.json) (`/(.*) -> /index.html`).
- **Nginx:**
  ```nginx
  location / {
      try_files $uri $uri/ /index.html;
  }
  ```
- **Apache:** Add `FallbackResource /index.html` or `mod_rewrite` to `/index.html` in the static host `.htaccess`.

## 4. Browser GPS & HTTPS Requirement
- Browsers require **HTTPS** (except `localhost`) for `navigator.geolocation` (used on `/find-donors`, MapLibre GPS, and `/emergency`). Serve both the web app and PHP API over HTTPS in production.
