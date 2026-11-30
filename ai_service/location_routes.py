from fastapi import APIRouter, HTTPException, Query, status
from typing import Optional
from location_schemas import (
    LocationUpdateRequest,
    LocationSharingToggleRequest,
    LocationStatusResponse,
    NearbyDonorsResponse,
    NearbyDonorItem,
    GeofenceCheckRequest,
    GeofenceCheckResponse,
    TrackingRequestPayload,
    TrackingRespondPayload,
    TrackingSessionResponse
)
from location_service import LocationService
from geofence_service import GeofenceService
from distance_calculator import haversine_distance

router = APIRouter(prefix="/location", tags=["Geospatial & Location"])

@router.post("/update", status_code=status.HTTP_200_OK)
def update_location(payload: LocationUpdateRequest):
    """Updates authenticated donor GPS location."""
    try:
        success = LocationService.update_donor_location(
            user_id=payload.user_id,
            latitude=payload.latitude,
            longitude=payload.longitude,
            accuracy=payload.accuracy,
            is_available=payload.is_available if payload.is_available is not None else True
        )
        if not success:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="Could not update location. Ensure user exists and location sharing is enabled."
            )
        return {"success": True, "message": "Location updated successfully"}
    except ValueError as ve:
        raise HTTPException(status_code=status.HTTP_422_UNPROCESSABLE_ENTITY, detail=str(ve))
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=str(e))

@router.post("/sharing", status_code=status.HTTP_200_OK)
def toggle_location_sharing(payload: LocationSharingToggleRequest):
    """Enables or disables explicit donor location sharing."""
    try:
        LocationService.set_location_sharing(payload.user_id, payload.enabled)
        return {
            "success": True,
            "message": f"Location sharing {'enabled' if payload.enabled else 'disabled'}"
        }
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=str(e))

@router.post("/stop", status_code=status.HTTP_200_OK)
def stop_location_sharing(user_id: int):
    """Immediately stops location tracking when donor logs out or pauses."""
    try:
        LocationService.stop_sharing_on_logout(user_id)
        return {"success": True, "message": "Location sharing stopped for session"}
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=str(e))

@router.get("/status", response_model=LocationStatusResponse)
def get_location_status(user_id: int):
    """Retrieves current donor location sharing status."""
    st = LocationService.get_location_status(user_id)
    if not st:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="User not found")
    return st

@router.get("/donors/nearby", response_model=NearbyDonorsResponse)
def get_nearby_donors(
    lat: float = Query(..., ge=-90.0, le=90.0),
    lng: float = Query(..., ge=-180.0, le=180.0),
    blood_group: str = Query(..., example="O+"),
    radius_km: float = Query(default=5.0, ge=1.0, le=100.0),
    include_compatible: bool = Query(default=True),
    only_available: bool = Query(default=True),
    exclude_user_id: Optional[int] = Query(default=None)
):
    """
    Finds compatible nearby donors within radius_km.
    Returns approximate privacy-preserved locations.
    """
    try:
        donors = GeofenceService.search_nearby_donors(
            recipient_lat=lat,
            recipient_lng=lng,
            blood_group=blood_group,
            radius_km=radius_km,
            include_compatible=include_compatible,
            only_available=only_available,
            exclude_user_id=exclude_user_id
        )
        return {
            "success": True,
            "count": len(donors),
            "radius_km": radius_km,
            "recipient_location": {"lat": lat, "lng": lng},
            "donors": donors
        }
    except ValueError as ve:
        raise HTTPException(status_code=status.HTTP_422_UNPROCESSABLE_ENTITY, detail=str(ve))
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=str(e))

@router.post("/geofence/check", response_model=GeofenceCheckResponse)
def check_geofence(payload: GeofenceCheckRequest):
    """Determines whether a coordinate is within a specified radius of a target location."""
    dist = haversine_distance(payload.latitude, payload.longitude, payload.target_latitude, payload.target_longitude)
    return {
        "within_geofence": dist <= payload.radius_km,
        "distance_km": dist,
        "radius_km": payload.radius_km
    }

@router.post("/tracking/request", status_code=status.HTTP_200_OK)
def request_tracking(payload: TrackingRequestPayload):
    """Recipient sends a tracking request to donor."""
    res = LocationService.request_tracking(payload.recipient_id, payload.donor_id, payload.request_id)
    return {"success": True, "data": res}

@router.post("/tracking/{session_id}/respond", status_code=status.HTTP_200_OK)
def respond_tracking(session_id: int, payload: TrackingRespondPayload):
    """Donor accepts or declines tracking request."""
    accept = (payload.action.lower() == "accept")
    res = LocationService.respond_tracking(session_id, payload.donor_id, accept)
    return {"success": True, "data": res}

@router.get("/tracking/{session_id}", response_model=TrackingSessionResponse)
def get_tracking_session(session_id: int):
    """Reads live tracking session with privacy-aware coordinates."""
    s = LocationService.get_tracking_session(session_id)
    if not s:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Tracking session not found")
    return s

@router.post("/tracking/{session_id}/stop", status_code=status.HTTP_200_OK)
def stop_tracking(session_id: int):
    """Stops tracking session."""
    LocationService.stop_tracking(session_id)
    return {"success": True, "message": "Tracking stopped"}


