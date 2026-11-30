# Blood Donor Finder - REST API Documentation

Base URL (Localhost): `http://localhost/blooddonorfinder3/backend/public`  
Base URL (Android Emulator): `http://10.0.2.2/blooddonorfinder3/backend/public`

All responses follow the standardized JSON envelope:
```json
{
  "success": true,
  "message": "Operation status description",
  "data": { ... }
}
```

---

## 1. Authentication (Screens 05 - 07)

### `POST /auth/verify`
Exchanges phone number and verification OTP code (or Firebase ID token) for a Bearer API Token.
- **Headers**: `Content-Type: application/json`
- **Request Body (Phone OTP)**:
```json
{
  "phone": "+91 98765 43210",
  "code": "482617"
}
```
- **Response (200 OK)**:
```json
{
  "success": true,
  "message": "Authentication successful",
  "data": {
    "user": {
      "id": 1,
      "full_name": "Meera Nair",
      "phone": "+91 98765 43210",
      "blood_group": "B+",
      "current_role": "Recipient"
    },
    "token": "a1b2c3d4...",
    "refresh_token": "e5f6g7h8...",
    "expires_at": "2026-12-02 12:00:00"
  }
}
```

### `POST /auth/email-login`
Email + password login.
- **Request Body**:
```json
{
  "email": "meera@example.com",
  "password": "password123"
}
```

### `POST /auth/logout`
Revokes active Bearer token.
- **Headers**: `Authorization: Bearer <token>`

---

## 2. Profile & Account (Screens 07, 08, 32)

### `GET /me`
Returns authenticated user profile.
- **Headers**: `Authorization: Bearer <token>`

### `POST /me/register-profile`
Completes initial profile registration (Screen 07).
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "full_name": "Meera Nair",
  "age": 29,
  "gender": "Female",
  "blood_group": "B+",
  "area_name": "Indiranagar, Bengaluru",
  "current_role": "Recipient"
}
```

### `PUT /me/permissions`
Records runtime permission statuses (Screen 08).
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "notification_permission": "granted",
  "location_permission": "granted",
  "background_location_permission": "granted"
}
```

### `PUT /me/location`
Throttled location heartbeat from Android WorkManager.
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "lat": 12.9784,
  "lng": 77.6408,
  "accuracy": 15.2
}
```

---

## 3. Home Feed (Screen 09)

### `GET /home`
Aggregated home feed data: greeting, user area, top nearby donor preview, active request card.
- **Headers**: `Authorization: Bearer <token>` (Optional)
- **Response (200 OK)**:
```json
{
  "success": true,
  "message": "Home feed data",
  "data": {
    "userName": "Meera Nair",
    "userArea": "Indiranagar, Bengaluru",
    "userBloodGroup": "B+",
    "topDonor": {
      "id": "d2",
      "name": "Aarav Sharma",
      "initials": "AS",
      "age": 28,
      "location": "Indiranagar",
      "distanceKm": 1.2,
      "bloodGroup": "B+",
      "score": 98,
      "lastDonation": "15 Jun 2026",
      "phone": "+91 98450 12345"
    },
    "activeRequest": {
      "id": "BL1042",
      "bloodGroup": "B+",
      "units": 2,
      "hospitalName": "Manipal Hospital, HAL Road",
      "neededByTime": "Today, 2:00 PM",
      "urgency": "URGENT",
      "status": "PENDING"
    }
  }
}
```

---

## 4. Donor Search & Matching (Screens 10, 11, 13, 14, 25, 26)

### `GET /donors/search`
Filters donors by blood group, radius, compatibility, and sorting.
- **Query Params**:
  - `blood_group`: e.g. `B+`
  - `radius_km`: e.g. `5`
  - `include_compatible`: `true` | `false`
  - `sort`: `best` | `nearest`

### `POST /requests/{id}/match`
Triggers AI donor scoring via Python FastAPI service or fallback rules.
- **Response**: List of candidate donors ranked by score 0-100, acceptance probability, and match reasoning.

### `GET /requests/{id}/matches/{donorId}/breakdown`
Returns exact score component points (Screen 14):
- Blood Compatibility (40 pts)
- Proximity Distance (30 pts)
- Rest Period (20 pts)
- Reliability Bonus (10 pts)

### `GET /donors/{id}/contact`
Returns contact details respecting the donor's `show_phone` preference.

---

## 5. Geofencing & Alerts (Screens 17, 18, 19, 27)

### `POST /requests/{id}/geofence-notify`
Broadcasts geofence alerts to verified donors within the radius.
- **Request Body**:
```json
{
  "radius_km": 3.0
}
```

### `GET /requests/{id}/donors-in-range?radius_km=3.0`
Returns live count of donors inside the radius for the slider in Screen 17.

### `GET /me/geofences`
Returns array of geofences the Android phone should register (home alert zone + nearby emergency hospitals).

### `POST /me/geofence-event`
Posted by Android `GeofenceBroadcastReceiver` upon ENTER or DWELL transition.

---

## 6. Requests Lifecycle (Screens 20 - 24)

### `POST /requests/{id}/respond`
Donor accepts or declines an emergency request.
- **Request Body**:
```json
{
  "action": "accept"
}
```

### `GET /requests/{id}/timeline`
Returns audit timeline (Created -> Broadcasted -> Accepted -> En Route -> Fulfilled).

### `GET /requests/{id}/accepted-donor`
Returns accepted donor info with distance, ETA, and phone number for immediate contact.

---

## 7. Facilities, Donations & Notifications (Screens 28 - 31)

### `GET /blood-banks?lat=12.9784&lng=77.6408&q=`
Lists nearby verified blood banks and hospitals with distance and phone contact.

### `GET /me/donations` & `POST /me/donations`
Fetches and logs blood donation history records.

### `GET /notifications` & `POST /notifications/read-all`
Notification inbox and read state management.

