import math
from typing import Tuple

EARTH_RADIUS_KM = 6371.0

def validate_coordinates(lat: float, lng: float) -> bool:
    """Validates that latitude and longitude are within standard geographical boundaries."""
    return -90.0 <= lat <= 90.0 and -180.0 <= lng <= 180.0

def haversine_distance(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
    """
    Calculates great-circle distance between two points on Earth using Haversine formula.
    Returns distance in kilometers.
    Formula:
        a = sin²(Δlat/2) + cos(lat1) * cos(lat2) * sin²(Δlon/2)
        c = 2 * atan2(√a, √(1-a))
        d = R * c
    """
    if not (validate_coordinates(lat1, lon1) and validate_coordinates(lat2, lon2)):
        raise ValueError(f"Invalid geographical coordinates: ({lat1},{lon1}) or ({lat2},{lon2})")

    phi1 = math.radians(lat1)
    phi2 = math.radians(lat2)
    delta_phi = math.radians(lat2 - lat1)
    delta_lambda = math.radians(lon2 - lon1)

    a = (math.sin(delta_phi / 2.0) ** 2 +
         math.cos(phi1) * math.cos(phi2) * (math.sin(delta_lambda / 2.0) ** 2))
    
    # Protect against float precision inaccuracy beyond 1.0
    a = min(1.0, max(0.0, a))
    c = 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))
    
    return round(EARTH_RADIUS_KM * c, 2)

def bounding_box(lat: float, lon: float, radius_km: float) -> Tuple[float, float, float, float]:
    """
    Calculates min/max lat/lng bounding box for database index pre-filtering.
    Returns (min_lat, max_lat, min_lng, max_lng).
    """
    lat_delta = radius_km / 111.0
    # Guard near poles
    cos_lat = math.cos(math.radians(lat))
    lon_delta = radius_km / (111.0 * max(0.01, cos_lat))

    return (
        round(lat - lat_delta, 6),
        round(lat + lat_delta, 6),
        round(lon - lon_delta, 6),
        round(lon + lon_delta, 6)
    )

def fuzz_coordinates(lat: float, lon: float, radius_km: float = 0.5) -> Tuple[float, float]:
    """
    Applies privacy-preserving coordinate fuzzing to mask precise residential location
    to approximate locality boundaries.
    """
    # Deterministic or slight offset based on lat/lng hash
    offset_lat = ((hash(f"{lat:.4f}") % 100) - 50) / 100.0 * (radius_km / 111.0)
    cos_lat = max(0.01, math.cos(math.radians(lat)))
    offset_lon = ((hash(f"{lon:.4f}") % 100) - 50) / 100.0 * (radius_km / (111.0 * cos_lat))
    return (round(lat + offset_lat, 4), round(lon + offset_lon, 4))

