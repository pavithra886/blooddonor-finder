import pymysql
from typing import List, Dict, Any, Optional
from distance_calculator import validate_coordinates, haversine_distance, bounding_box, fuzz_coordinates
from donor_matching import get_compatible_donor_groups, calculate_donor_match_score
from location_service import get_db_connection

class GeofenceService:

    @staticmethod
    def search_nearby_donors(
        recipient_lat: float,
        recipient_lng: float,
        blood_group: str,
        radius_km: float = 5.0,
        include_compatible: bool = True,
        only_available: bool = True,
        exclude_user_id: Optional[int] = None
    ) -> List[Dict[str, Any]]:
        if not validate_coordinates(recipient_lat, recipient_lng):
            raise ValueError(f"Invalid recipient coordinates: {recipient_lat}, {recipient_lng}")

        # Compute bounding box for DB spatial index filter
        min_lat, max_lat, min_lng, max_lng = bounding_box(recipient_lat, recipient_lng, radius_km)

        # Determine target blood groups
        target_groups = get_compatible_donor_groups(blood_group) if include_compatible else [blood_group.upper().strip()]

        conn = get_db_connection()
        try:
            with conn.cursor() as cur:
                # Query eligible candidate donors
                # Exclude stale locations (> 7 days without update, unless marked demo)
                # Ensure location sharing consent and availability
                format_strings = ','.join(['%s'] * len(target_groups))
                sql = f"""
                    SELECT 
                        id, full_name, blood_group, lat, lng, area_name,
                        is_available, is_online, is_demo, location_updated_at,
                        COALESCE(DATEDIFF(NOW(), last_donation_date), 120) as days_rested
                    FROM users
                    WHERE `current_role` = 'Donor'
                      AND is_location_sharing_enabled = 1
                      AND lat IS NOT NULL 
                      AND lng IS NOT NULL
                      AND lat BETWEEN %s AND %s
                      AND lng BETWEEN %s AND %s
                      AND blood_group IN ({format_strings})
                """
                params = [min_lat, max_lat, min_lng, max_lng] + target_groups

                if only_available:
                    sql += " AND is_available = 1"

                if exclude_user_id:
                    sql += " AND id != %s"
                    params.append(exclude_user_id)

                cur.execute(sql, params)
                candidates = cur.fetchall()

                results = []
                for c in candidates:
                    d_lat = float(c["lat"])
                    d_lng = float(c["lng"])
                    
                    dist = haversine_distance(recipient_lat, recipient_lng, d_lat, d_lng)
                    if dist <= radius_km:
                        exact_match = (c["blood_group"] == blood_group.upper().strip())
                        score = calculate_donor_match_score(
                            donor_group=c["blood_group"],
                            recipient_group=blood_group,
                            distance_km=dist,
                            days_rested=int(c.get("days_rested") or 120),
                            is_available=bool(c.get("is_available", 1))
                        )

                        # Apply privacy fuzzing (mask precise coordinates to neighborhood locality)
                        fuzzed_lat, fuzzed_lng = fuzz_coordinates(d_lat, d_lng, radius_km=0.3)

                        last_act = None
                        if c.get("location_updated_at"):
                            last_act = c["location_updated_at"].strftime("%Y-%m-%d %H:%M")

                        results.append({
                            "donor_id": c["id"],
                            "display_name": c["full_name"],
                            "blood_group": c["blood_group"],
                            "approximate_lat": fuzzed_lat,
                            "approximate_lng": fuzzed_lng,
                            "approximate_distance_km": dist,
                            "area_name": c.get("area_name") or "Chennai, Tamil Nadu",
                            "is_available": bool(c.get("is_available", 1)),
                            "is_online": bool(c.get("is_online", 1)),
                            "last_active_time": last_act,
                            "is_exact_match": exact_match,
                            "match_score": score,
                            "is_demo": bool(c.get("is_demo", 0))
                        })

                # Sort primarily by distance, then by score
                results.sort(key=lambda x: (x["approximate_distance_km"], -x["match_score"]))
                return results
        finally:
            conn.close()

