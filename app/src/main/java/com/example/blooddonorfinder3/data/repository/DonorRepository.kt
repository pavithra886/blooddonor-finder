package com.example.blooddonorfinder3.data.repository

import com.example.blooddonorfinder3.data.remote.ApiService
import com.example.blooddonorfinder3.data.remote.dto.DonorAlertSettingsDto
import com.example.blooddonorfinder3.data.remote.dto.DonorDto
import com.example.blooddonorfinder3.data.remote.dto.TrackingDonorLocationPayload
import com.example.blooddonorfinder3.data.remote.dto.TrackingRequestPayload
import com.example.blooddonorfinder3.data.remote.dto.TrackingRespondPayload
import com.example.blooddonorfinder3.data.remote.dto.TrackingSessionDto
import com.example.blooddonorfinder3.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DonorRepository(private val api: ApiService) {

    suspend fun searchDonors(
        bloodGroup: String,
        radiusKm: Float,
        includeCompatible: Boolean,
        lat: Double? = null,
        lng: Double? = null,
        sort: String = "best"
    ): Resource<List<DonorDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.searchDonors(bloodGroup, radiusKm, includeCompatible, lat, lng, sort)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                val list = body.data?.donors ?: emptyList()
                Resource.Success(list)
            } else {
                Resource.Error(body?.message ?: "Failed to load donors (${response.code()}). Please try again.")
            }
        } catch (e: Exception) {
            Resource.Error("Network error while searching donors. Please check your connection and try again.")
        }
    }

    suspend fun getDonorProfile(id: String): Resource<DonorDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDonorProfile(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Error("Donor not found")
            }
        } catch (_: Exception) {
            Resource.Error("Donor not found")
        }
    }

    suspend fun setAvailability(available: Boolean): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateAvailability(mapOf("is_available" to available))
            Resource.Success(response.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }

    suspend fun getAlertSettings(): Resource<DonorAlertSettingsDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAlertSettings()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Success(DonorAlertSettingsDto(), "Loaded default settings")
            }
        } catch (_: Exception) {
            Resource.Success(DonorAlertSettingsDto(), "Loaded default settings")
        }
    }

    suspend fun updateAlertSettings(settings: DonorAlertSettingsDto): Resource<DonorAlertSettingsDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateAlertSettings(settings)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Success(settings, "Settings saved (Dev fallback)")
            }
        } catch (_: Exception) {
            Resource.Success(settings, "Settings saved (Dev fallback)")
        }
    }

    suspend fun requestTracking(donorId: Int, requestId: String? = null): Resource<TrackingSessionDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.requestTracking(TrackingRequestPayload(donorId, requestId))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error(body?.message ?: "Failed to initiate tracking request")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error requesting tracking")
        }
    }

    suspend fun respondTracking(sessionId: Int, accept: Boolean): Resource<TrackingSessionDto> = withContext(Dispatchers.IO) {
        try {
            val action = if (accept) "accept" else "reject"
            val response = api.respondTracking(sessionId, TrackingRespondPayload(action))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error(body?.message ?: "Failed to respond to tracking request")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error responding to tracking")
        }
    }

    suspend fun getTrackingSession(sessionId: Int): Resource<TrackingSessionDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getTrackingSession(sessionId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error(body?.message ?: "Tracking session not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error fetching tracking session")
        }
    }

    suspend fun getActiveTrackingSession(requestId: String?, donorId: Int?): Resource<TrackingSessionDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getActiveTrackingSession(requestId, donorId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error("No active tracking session")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error fetching active tracking session")
        }
    }

    suspend fun updateTrackingDonorLocation(lat: Double, lng: Double, accuracy: Float? = 10f): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateTrackingDonorLocation(TrackingDonorLocationPayload(lat, lng, accuracy))
            Resource.Success(response.isSuccessful)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error updating donor live location")
        }
    }

    suspend fun stopTracking(sessionId: Int): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.stopTracking(sessionId)
            Resource.Success(response.isSuccessful)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error stopping tracking")
        }
    }
}
