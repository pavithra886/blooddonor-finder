# Blood Donor Finder - PHP REST API Backend

This is the production PHP 8+ REST API backend for the **Blood Donor Finder** mobile application. It implements clean token-based authentication (Bearer), rate-limited authentication, automated AI matching integration, Haversine geospatial radius filtering, and mobile geofencing synchronization.

---

## Requirements
- PHP 8.1 or higher
- PDO MySQL extension
- cURL extension (for Python AI & FCM integration)
- MySQL 5.7+ / 8.0+ or MariaDB 10.3+
- Apache with `mod_rewrite` enabled (or Nginx)

---

## Directory Structure
```
backend/
├── config/
│   └── database.php         # PDO connection with environment loading
├── core/
│   ├── Response.php         # Unified JSON response wrapper
│   ├── AuthMiddleware.php   # Bearer token validator
│   ├── Validator.php        # Input validation & sanitization
│   ├── Router.php           # Lightweight URL pattern router
│   ├── RateLimiter.php      # IP & phone rate limiting
│   └── Geo.php              # Haversine distance & bounding-box prefilter
├── models/                  # Database models
├── controllers/             # Feature controllers mapped to screens
├── services/
│   ├── GeofenceService.php  # Geofence finding, alerting & device sync
│   ├── MatchService.php     # AI ranking coordinator
│   ├── AiClient.php         # Client to Python FastAPI service with fallback
│   └── FcmService.php       # Firebase Cloud Messaging push dispatcher
├── cron/
│   └── escalate_radius.php  # Radius escalation cron (every 5 min)
├── public/
│   ├── index.php            # API Gateway entry point
│   └── .htaccess            # Apache rewrites to index.php
├── .env.example
├── composer.json
└── README.md
```

---

## Setup & Installation

### 1. Database Setup
1. Start MySQL (via XAMPP, WAMP, or standalone).
2. Execute the schema and seed scripts:
```bash
mysql -u root -p < ../database/schema.sql
mysql -u root -p < ../database/seed.sql
```

### 2. Configuration
Copy `.env.example` to `.env` and configure your credentials:
```bash
cp .env.example .env
```

### 3. Web Server Configuration
- **XAMPP / WAMP**:
  Place the project inside `htdocs`:
  Base URL: `http://localhost/blooddonorfinder3/backend/public/`
- **Android Emulator**:
  Access host computer via:
  `http://10.0.2.2/blooddonorfinder3/backend/public/`

---

## Authentication
Protected routes require the `Authorization` header:
```
Authorization: Bearer <your_api_token>
```
To obtain a token, call `POST /auth/verify` with your phone number and OTP code (`482617` or `123456`), or use `POST /auth/email-login`.

