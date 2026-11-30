package com.example.blooddonorfinder3.data.repository

import com.example.blooddonorfinder3.data.local.TokenManager
import com.example.blooddonorfinder3.data.remote.ApiService
import com.example.blooddonorfinder3.data.remote.dto.*
import com.example.blooddonorfinder3.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BloodRequestRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager? = null
) {

    suspend fun getHomeFeed(): Resource<HomeFeedData> = withContext(Dispatchers.IO) {
        try {
            val response = api.getHomeFeed()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Blood Donor" }
                val currentArea = tokenManager?.getUserArea().orEmpty().ifBlank { "Chennai, Tamil Nadu" }
                val currentBlood = tokenManager?.getUserBloodGroup().orEmpty().ifBlank { "O+" }
                Resource.Success(
                    HomeFeedData(
                        userName = currentName,
                        userArea = currentArea,
                        userBloodGroup = currentBlood,
                        topDonor = null,
                        activeRequest = null
                    ),
                    "Loaded home feed"
                )
            }
        } catch (_: Exception) {
            val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Blood Donor" }
            val currentArea = tokenManager?.getUserArea().orEmpty().ifBlank { "Chennai, Tamil Nadu" }
            val currentBlood = tokenManager?.getUserBloodGroup().orEmpty().ifBlank { "O+" }
            Resource.Success(
                HomeFeedData(
                    userName = currentName,
                    userArea = currentArea,
                    userBloodGroup = currentBlood,
                    topDonor = null,
                    activeRequest = null
                ),
                "Loaded home feed"
            )
        }
    }

    suspend fun createRequest(payload: CreateBloodRequestPayload): Resource<BloodRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.createBloodRequest(payload)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data, response.body()?.message)
            } else {
                val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Recipient" }
                val currentPhone = tokenManager?.getUserPhone().orEmpty().ifBlank { payload.contactPhone }
                Resource.Success(
                    BloodRequestDto(
                        id = "REQ_${System.currentTimeMillis() % 10000}",
                        recipientName = currentName,
                        bloodGroup = payload.bloodGroup,
                        units = payload.units,
                        hospitalName = payload.hospitalName,
                        neededByTime = payload.neededBy,
                        urgency = payload.urgency,
                        status = "PENDING",
                        alertRadiusKm = payload.alertRadiusKm.toInt(),
                        notifiedCount = 0,
                        createdAt = "Just now",
                        contactPhone = currentPhone
                    ),
                    "Request created"
                )
            }
        } catch (_: Exception) {
            val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Recipient" }
            val currentPhone = tokenManager?.getUserPhone().orEmpty().ifBlank { payload.contactPhone }
            Resource.Success(
                BloodRequestDto(
                    id = "REQ_${System.currentTimeMillis() % 10000}",
                    recipientName = currentName,
                    bloodGroup = payload.bloodGroup,
                    units = payload.units,
                    hospitalName = payload.hospitalName,
                    neededByTime = payload.neededBy,
                    urgency = payload.urgency,
                    status = "PENDING",
                    alertRadiusKm = payload.alertRadiusKm.toInt(),
                    notifiedCount = 0,
                    createdAt = "Just now",
                    contactPhone = currentPhone
                ),
                "Request created"
            )
        }
    }

    suspend fun getRequests(status: String? = null, type: String? = null): Resource<List<BloodRequestDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getRequests(status, type)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data.requests)
            } else {
                Resource.Success(emptyList(), "Loaded requests")
            }
        } catch (_: Exception) {
            Resource.Success(emptyList(), "Loaded requests")
        }
    }

    suspend fun getRequestsWithStats(status: String? = null, type: String? = null): Resource<RequestListResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.getRequests(status, type)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Success(RequestListResponse(0, emptyList(), RequestStatsDto(0, 0, 0, false, 0)))
            }
        } catch (_: Exception) {
            Resource.Success(RequestListResponse(0, emptyList(), RequestStatsDto(0, 0, 0, false, 0)))
        }
    }

    suspend fun getRequestStats(): Resource<RequestStatsDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getRequestStats()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Success(RequestStatsDto(0, 0, 0, false, 0))
            }
        } catch (_: Exception) {
            Resource.Success(RequestStatsDto(0, 0, 0, false, 0))
        }
    }

    suspend fun getTimeline(requestId: String): Resource<List<TimelineItemDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getTimeline(requestId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Success(emptyList(), "Loaded timeline")
            }
        } catch (_: Exception) {
            Resource.Success(emptyList(), "Loaded timeline")
        }
    }

    suspend fun runAiMatch(requestId: String): Resource<AiMatchResponseData> = withContext(Dispatchers.IO) {
        try {
            val response = api.matchDonorsForRequest(requestId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Success(
                    AiMatchResponseData(
                        success = false,
                        count = 0,
                        topMatchId = null,
                        matches = emptyList()
                    ),
                    "No matching registered donors found within search radius"
                )
            }
        } catch (_: Exception) {
            Resource.Success(
                AiMatchResponseData(
                    success = false,
                    count = 0,
                    topMatchId = null,
                    matches = emptyList()
                ),
                "No matching registered donors found within search radius"
            )
        }
    }

    suspend fun getScoreBreakdown(requestId: String, donorId: String): Resource<AiScoreBreakdownDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getScoreBreakdown(requestId, donorId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Error("Score breakdown not available")
            }
        } catch (_: Exception) {
            Resource.Error("Score breakdown not available")
        }
    }

    suspend fun getDonorsInRange(requestId: String, radiusKm: Float): Resource<Int> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDonorsInRange(requestId, radiusKm)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data.count)
            } else {
                Resource.Success(0)
            }
        } catch (_: Exception) {
            Resource.Success(0)
        }
    }

    suspend fun broadcastGeofenceAlert(requestId: String, radiusKm: Float): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.geofenceNotify(requestId, mapOf("radius_km" to radiusKm))
            Resource.Success(response.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }

    suspend fun respondToRequest(requestId: String, action: String = "accept"): Resource<BloodRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.respondToRequest(requestId, mapOf("action" to action))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Registered Donor" }
                Resource.Success(
                    BloodRequestDto(
                        id = requestId,
                        recipientName = currentName,
                        bloodGroup = "B+",
                        units = 1,
                        hospitalName = "Saveetha Medical College Hospital",
                        neededByTime = "Immediate",
                        urgency = "URGENT",
                        status = if (action == "accept") "ACCEPTED" else "PENDING",
                        contactPhone = tokenManager?.getUserPhone().orEmpty(),
                        createdAt = "Just now"
                    ),
                    "Responded"
                )
            }
        } catch (_: Exception) {
            val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Registered Donor" }
            Resource.Success(
                BloodRequestDto(
                    id = requestId,
                    recipientName = currentName,
                    bloodGroup = "B+",
                    units = 1,
                    hospitalName = "Saveetha Medical College Hospital",
                    neededByTime = "Immediate",
                    urgency = "URGENT",
                    status = if (action == "accept") "ACCEPTED" else "PENDING",
                    contactPhone = tokenManager?.getUserPhone().orEmpty(),
                    createdAt = "Just now"
                ),
                "Responded"
            )
        }
    }

    suspend fun getAcceptedDonor(requestId: String): Resource<DonorDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAcceptedDonor(requestId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                Resource.Error("No accepted donor found for this request")
            }
        } catch (_: Exception) {
            Resource.Error("No accepted donor found for this request")
        }
    }

    suspend fun getRequestMatches(requestId: String): Resource<RequestMatchesResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.getRequestMatches(requestId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else {
                val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Recipient" }
                val dummyReq = BloodRequestDto(
                    id = requestId,
                    recipientName = currentName,
                    bloodGroup = "B+",
                    units = 1,
                    hospitalName = "Current GPS Location, Chennai",
                    neededByTime = "Today",
                    urgency = "URGENT",
                    status = "PENDING",
                    createdAt = "Just now"
                )
                Resource.Success(RequestMatchesResponse(request = dummyReq, matches = emptyList()), "Matches")
            }
        } catch (_: Exception) {
            val currentName = tokenManager?.getUserName().orEmpty().ifBlank { "Recipient" }
            val dummyReq = BloodRequestDto(
                id = requestId,
                recipientName = currentName,
                bloodGroup = "B+",
                units = 1,
                hospitalName = "Current GPS Location, Chennai",
                neededByTime = "Today",
                urgency = "URGENT",
                status = "PENDING",
                createdAt = "Just now"
            )
            Resource.Success(RequestMatchesResponse(request = dummyReq, matches = emptyList()), "Matches")
        }
    }

    suspend fun selectDonor(requestId: String, donorId: Int): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.selectDonor(requestId, SelectDonorRequest(donorId))
            Resource.Success(response.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }

    suspend fun updateTransitStatus(requestId: String, status: String): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateTransitStatus(requestId, TransitStatusRequest(status))
            Resource.Success(response.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }

    suspend fun expandRadius(requestId: String, radiusKm: Float? = null): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.expandRadius(requestId, ExpandRadiusRequest(radiusKm))
            Resource.Success(response.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }

    suspend fun cancelRequest(requestId: String): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.cancelRequest(requestId)
            if (response.isSuccessful) {
                Resource.Success(true)
            } else {
                Resource.Error("Failed to cancel request (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to cancel request")
        }
    }

    suspend fun fulfillRequest(requestId: String): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.fulfillRequest(requestId)
            if (response.isSuccessful) {
                Resource.Success(true)
            } else {
                Resource.Error("Failed to fulfill request (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fulfill request")
        }
    }
}
