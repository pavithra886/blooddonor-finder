from typing import Optional, List, Dict, Any
from pydantic import BaseModel, Field

class LocationUpdateRequest(BaseModel):
    user_id: int = Field(..., description="Authenticated user ID")
    latitude: float = Field(..., ge=-90.0, le=90.0, description="Latitude")
    longitude: float = Field(..., ge=-180.0, le=180.0, description="Longitude")
    accuracy: Optional[float] = Field(default=None, description="Location accuracy in meters")
    is_available: Optional[bool] = Field(default=True, description="Donor availability toggle")

class LocationSharingToggleRequest(BaseModel):
    user_id: int
    enabled: bool

class LocationStatusResponse(BaseModel):
    user_id: int
    is_location_sharing_enabled: bool
    is_online: bool
    is_available: bool
    last_updated: Optional[str] = None
    latitude: Optional[float] = None
    longitude: Optional[float] = None
    area_name: Optional[str] = None

class NearbyDonorSearchRequest(BaseModel):
    recipient_lat: float = Field(..., ge=-90.0, le=90.0)
    recipient_lng: float = Field(..., ge=-180.0, le=180.0)
    blood_group: str = Field(..., example="O+")
    radius_km: float = Field(default=5.0, ge=1.0, le=100.0)
    include_compatible: bool = Field(default=True)
    only_available: bool = Field(default=True)
    exclude_user_id: Optional[int] = None

class NearbyDonorItem(BaseModel):
    donor_id: int
    display_name: str
    blood_group: str
    approximate_lat: float
    approximate_lng: float
    approximate_distance_km: float
    area_name: str
    is_available: bool
    is_online: bool
    last_active_time: Optional[str] = None
    is_exact_match: bool
    match_score: int
    is_demo: bool = False

class NearbyDonorsResponse(BaseModel):
    success: bool
    count: int
    radius_km: float
    recipient_location: Dict[str, float]
    donors: List[NearbyDonorItem]

class GeofenceCheckRequest(BaseModel):
    latitude: float
    longitude: float
    target_latitude: float
    target_longitude: float
    radius_km: float

class GeofenceCheckResponse(BaseModel):
    within_geofence: bool
    distance_km: float
    radius_km: float

class TrackingRequestPayload(BaseModel):
    recipient_id: int
    donor_id: int
    request_id: Optional[int] = None

class TrackingRespondPayload(BaseModel):
    action: str = Field(..., example="accept")  # "accept" or "reject"
    donor_id: int

class TrackingLocationUpdatePayload(BaseModel):
    donor_id: int
    latitude: float = Field(..., ge=-90.0, le=90.0)
    longitude: float = Field(..., ge=-180.0, le=180.0)
    accuracy: Optional[float] = 10.0

class TrackingSessionResponse(BaseModel):
    session_id: int
    request_id: Optional[int] = None
    status: str
    is_live_tracking_active: bool
    donor_id: int
    donor_name: Optional[str] = None
    donor_phone: Optional[str] = None
    donor_blood_group: Optional[str] = None
    donor_area: Optional[str] = None
    donor_lat: Optional[float] = None
    donor_lng: Optional[float] = None
    donor_accuracy: Optional[float] = None
    distance_km: Optional[float] = None
    recipient_lat: float
    recipient_lng: float
    recipient_location_name: Optional[str] = None
    last_location_update: Optional[str] = None
    permission_granted_at: Optional[str] = None


