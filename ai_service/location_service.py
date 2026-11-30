import os
import pymysql
from typing import Optional, Dict, Any, List
from datetime import datetime, timedelta
from distance_calculator import validate_coordinates, fuzz_coordinates, haversine_distance, bounding_box
from donor_matching import get_compatible_donor_groups, calculate_donor_match_score

DB_HOST = os.getenv("DB_HOST", "127.0.0.1")
DB_USER = os.getenv("DB_USER", "root")
DB_PASS = os.getenv("DB_PASSWORD", "")
DB_NAME = os.getenv("DB_NAME", "blood_donor_finder")
DB_PORT = int(os.getenv("DB_PORT", "3306"))

def get_db_connection():
    return pymysql.connect(
        host=DB_HOST,
        user=DB_USER,
        password=DB_PASS,
        database=DB_NAME,
        port=DB_PORT,
        cursorclass=pymysql.cursors.DictCursor,
        autocommit=True
    )

class LocationService:

    @staticmethod
    def update_donor_location(
        user_id: int,
        latitude: float,
        longitude: float,
        accuracy: Optional[float] = None,
        is_available: bool = True
    ) -> bool:
        if not validate_coordinates(latitude, longitude) or (latitude == 0.0 and longitude == 0.0):
            raise ValueError(f"Invalid GPS coordinates: {latitude}, {longitude}")
        if accuracy is not None and accuracy > 5000.0:
            raise ValueError(f"GPS accuracy too low ({accuracy} m)")

        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                # Check user exists and location sharing consent
                cur.execute("SELECT id, is_location_sharing_enabled, `current_role` FROM users WHERE id = %s", (user_id,))
                user = cur.fetchone()
                if not user:
                    return False

                if not user.get("is_location_sharing_enabled", 1):
                    # Donor explicitly paused or disabled location sharing
                    return False

                # Update location & set online
                sql = """
                    UPDATE users SET 
                        lat = %s,
                        lng = %s,
                        location_accuracy = %s,
                        location_updated_at = NOW(),
                        is_available = %s,
                        is_online = 1
                    WHERE id = %s
                """
                cur.execute(sql, (latitude, longitude, accuracy, int(is_available), user_id))
                cur.execute(
                    "INSERT INTO location_logs (user_id, lat, lng, accuracy, recorded_at) VALUES (%s, %s, %s, %s, NOW())",
                    (user_id, latitude, longitude, accuracy),
                )
                if user.get("current_role") == "Donor":
                    cur.execute(
                        "UPDATE donors SET latitude = %s, longitude = %s, availability_status = %s WHERE user_id = %s",
                        (latitude, longitude, "available" if is_available else "unavailable", user_id),
                    )
                return True
        finally:
            conn.close()

    @staticmethod
    def set_location_sharing(user_id: int, enabled: bool) -> bool:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                cur.execute(
                    "UPDATE users SET is_location_sharing_enabled = %s WHERE id = %s",
                    (int(enabled), user_id)
                )
                return cur.rowcount > 0 or True
        finally:
            conn.close()

    @staticmethod
    def stop_sharing_on_logout(user_id: int) -> bool:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                cur.execute("UPDATE users SET is_online = 0 WHERE id = %s", (user_id,))
                return True
        finally:
            conn.close()

    @staticmethod
    def get_location_status(user_id: int) -> Optional[Dict[str, Any]]:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                cur.execute("""
                    SELECT id, full_name, is_location_sharing_enabled, is_online, 
                           is_available, location_updated_at, lat, lng, area_name
                    FROM users WHERE id = %s
                """, (user_id,))
                user = cur.fetchone()
                if not user:
                    return None

                return {
                    "user_id": user["id"],
                    "is_location_sharing_enabled": bool(user.get("is_location_sharing_enabled", 1)),
                    "is_online": bool(user.get("is_online", 1)),
                    "is_available": bool(user.get("is_available", 1)),
                    "last_updated": user["location_updated_at"].strftime("%Y-%m-%d %H:%M:%S") if user.get("location_updated_at") else None,
                    "latitude": float(user["lat"]) if user.get("lat") else None,
                    "longitude": float(user["lng"]) if user.get("lng") else None,
                    "area_name": user.get("area_name")
                }
        finally:
            conn.close()

    @staticmethod
    def request_tracking(recipient_id: int, donor_id: int, request_id: Optional[int] = None) -> Dict[str, Any]:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                # Check for existing active or requested session
                cur.execute("""
                    SELECT id, status FROM donor_tracking_sessions
                    WHERE recipient_id = %s AND donor_id = %s AND status IN ('REQUESTED', 'ACCEPTED', 'ACTIVE')
                    ORDER BY id DESC LIMIT 1
                """, (recipient_id, donor_id))
                existing = cur.fetchone()
                if existing:
                    session_id = existing["id"]
                    status = existing["status"]
                else:
                    cur.execute("""
                        INSERT INTO donor_tracking_sessions (request_id, recipient_id, donor_id, status, created_at, updated_at)
                        VALUES (%s, %s, %s, 'REQUESTED', NOW(), NOW())
                    """, (request_id, recipient_id, donor_id))
                    session_id = cur.lastrowid
                    status = "REQUESTED"

                    # In-app notification for donor
                    cur.execute("""
                        INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                        VALUES (%s, %s, '📍 Live GPS Tracking Request', 'Recipient requested live tracking for blood donation. Tap to accept or decline.', 'map', %s, %s, 0, NOW())
                    """, (f"track_{session_id}", donor_id, f"/tracking/{session_id}", request_id))

                cur.execute("SELECT full_name, blood_group FROM users WHERE id = %s", (donor_id,))
                d = cur.fetchone() or {}

                return {
                    "session_id": session_id,
                    "status": status,
                    "is_live_tracking_active": (status == "ACTIVE"),
                    "donor_id": donor_id,
                    "donor_name": d.get("full_name"),
                    "donor_blood_group": d.get("blood_group")
                }
        finally:
            conn.close()

    @staticmethod
    def respond_tracking(session_id: int, donor_id: int, accept: bool) -> Dict[str, Any]:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                cur.execute("SELECT * FROM donor_tracking_sessions WHERE id = %s", (session_id,))
                s = cur.fetchone()
                if not s:
                    raise ValueError("Tracking session not found")

                if accept:
                    # Get donor coords
                    cur.execute("SELECT lat, lng, location_accuracy FROM users WHERE id = %s", (donor_id,))
                    d_row = cur.fetchone() or {}
                    dlat = float(d_row["lat"]) if d_row.get("lat") else 13.0827
                    dlng = float(d_row["lng"]) if d_row.get("lng") else 80.2707
                    acc = float(d_row["location_accuracy"]) if d_row.get("location_accuracy") else 10.0

                    # Get recipient coords
                    rec_lat = 13.0827
                    rec_lng = 80.2707
                    if s.get("request_id"):
                        cur.execute("SELECT lat, lng FROM blood_requests WHERE id = %s", (s["request_id"],))
                        r_row = cur.fetchone()
                        if r_row and r_row.get("lat"):
                            rec_lat = float(r_row["lat"])
                            rec_lng = float(r_row["lng"])

                    dist = haversine_distance(rec_lat, rec_lng, dlat, dlng)

                    cur.execute("""
                        UPDATE donor_tracking_sessions
                        SET status = 'ACTIVE', donor_lat = %s, donor_lng = %s, donor_accuracy = %s,
                            distance_km = %s, permission_granted_at = NOW(), last_location_update = NOW(), updated_at = NOW()
                        WHERE id = %s
                    """, (dlat, dlng, acc, dist, session_id))

                    # Notify recipient
                    cur.execute("""
                        INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                        VALUES (%s, %s, '✅ Live Tracking Accepted', 'Donor accepted live location sharing.', 'check', %s, %s, 0, NOW())
                    """, (f"acc_{session_id}", s["recipient_id"], f"/tracking/{session_id}", s.get("request_id")))

                    return {
                        "session_id": session_id,
                        "status": "ACTIVE",
                        "donor_lat": dlat,
                        "donor_lng": dlng,
                        "distance_km": round(dist, 2)
                    }
                else:
                    cur.execute("UPDATE donor_tracking_sessions SET status = 'REJECTED', updated_at = NOW() WHERE id = %s", (session_id,))
                    return {"session_id": session_id, "status": "REJECTED"}
        finally:
            conn.close()

    @staticmethod
    def get_tracking_session(session_id: int) -> Optional[Dict[str, Any]]:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                cur.execute("""
                    SELECT s.*, 
                           d.full_name as donor_name, d.phone as donor_phone, d.blood_group as donor_blood_group,
                           d.area_name as donor_area, d.is_available as donor_available,
                           COALESCE(r.lat, u.lat, 13.0827) as recipient_lat,
                           COALESCE(r.lng, u.lng, 80.2707) as recipient_lng,
                           COALESCE(r.hospital_name, 'Current GPS Location') as location_name
                    FROM donor_tracking_sessions s
                    INNER JOIN users d ON d.id = s.donor_id
                    LEFT JOIN blood_requests r ON r.id = s.request_id
                    LEFT JOIN users u ON u.id = s.recipient_id
                    WHERE s.id = %s
                """, (session_id,))
                s = cur.fetchone()
                if not s:
                    return None

                is_active = (s["status"] == "ACTIVE")
                return {
                    "session_id": s["id"],
                    "request_id": s.get("request_id"),
                    "status": s["status"],
                    "is_live_tracking_active": is_active,
                    "donor_id": s["donor_id"],
                    "donor_name": s.get("donor_name"),
                    "donor_phone": s.get("donor_phone"),
                    "donor_blood_group": s.get("donor_blood_group"),
                    "donor_area": s.get("donor_area") or "Chennai",
                    "donor_lat": float(s["donor_lat"]) if is_active and s.get("donor_lat") else None,
                    "donor_lng": float(s["donor_lng"]) if is_active and s.get("donor_lng") else None,
                    "donor_accuracy": float(s["donor_accuracy"]) if is_active and s.get("donor_accuracy") else None,
                    "distance_km": round(float(s["distance_km"]), 2) if is_active and s.get("distance_km") else None,
                    "recipient_lat": float(s["recipient_lat"]),
                    "recipient_lng": float(s["recipient_lng"]),
                    "recipient_location_name": s.get("location_name"),
                    "last_location_update": s["last_location_update"].strftime("%Y-%m-%d %H:%M:%S") if s.get("last_location_update") else None,
                    "permission_granted_at": s["permission_granted_at"].strftime("%Y-%m-%d %H:%M:%S") if s.get("permission_granted_at") else None
                }
        finally:
            conn.close()

    @staticmethod
    def stop_tracking(session_id: int) -> bool:
        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                cur.execute("UPDATE donor_tracking_sessions SET status = 'STOPPED', stopped_at = NOW(), updated_at = NOW() WHERE id = %s", (session_id,))
                return True
        finally:
            conn.close()


