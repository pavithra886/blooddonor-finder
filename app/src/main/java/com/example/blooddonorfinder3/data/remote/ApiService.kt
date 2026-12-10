package com.example.blooddonorfinder3.data.remote

import com.example.blooddonorfinder3.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // 1. Auth Endpoints
    @POST("auth/email-login")
    suspend fun emailLogin(@Body request: EmailLoginRequest): Response<ApiResponse<AuthResponseData>>

    @POST("auth/email-register")
    suspend fun emailRegister(@Body request: EmailRegisterRequest): Response<ApiResponse<AuthResponseData>>

    @POST("auth/send-otp")
    suspend fun sendOtp(@Body request: Map<String, String>): Response<ApiResponse<SendOtpResponseData>>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyRequest): Response<ApiResponse<AuthResponseData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    // 2. Profile & Settings
    @GET("me")
    suspend fun getProfile(): Response<ApiResponse<UserProfileDto>>

    @PUT("me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserProfileDto>>

    @POST("me/register-profile")
    suspend fun registerProfile(@Body request: RegisterProfileRequest): Response<ApiResponse<UserProfileDto>>

    @PUT("me/permissions")
    suspend fun updatePermissions(@Body permissions: Map<String, String>): Response<ApiResponse<Any>>

    @PUT("me/fcm-token")
    suspend fun updateFcmToken(@Body payload: Map<String, String>): Response<ApiResponse<Any>>

    @PUT("me/location")
    suspend fun updateLocation(@Body payload: LocationPayload): Response<ApiResponse<Any>>

    @PUT("me/availability")
    suspend fun updateAvailability(@Body payload: Map<String, Boolean>): Response<ApiResponse<Any>>

    @POST("me/role")
    suspend fun updateRole(@Body payload: Map<String, String>): Response<ApiResponse<UserProfileDto>>

    @GET("me/alert-settings")
    suspend fun getAlertSettings(): Response<ApiResponse<DonorAlertSettingsDto>>

    @PUT("me/alert-settings")
    suspend fun updateAlertSettings(@Body settings: DonorAlertSettingsDto): Response<ApiResponse<DonorAlertSettingsDto>>

    // 3. Home Feed
    @GET("home")
    suspend fun getHomeFeed(): Response<ApiResponse<HomeFeedData>>

    // 4. Donor Search & Profile
    @GET("donors/search")
    suspend fun searchDonors(
        @Query("blood_group") bloodGroup: String,
        @Query("radius_km") radiusKm: Float,
        @Query("include_compatible") includeCompatible: Boolean,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("sort") sort: String = "nearest"
    ): Response<ApiResponse<DonorSearchResponse>>

    @GET("donors/{id}")
    suspend fun getDonorProfile(@Path("id") id: String): Response<ApiResponse<DonorDto>>

    // 5. Blood Requests
    @POST("requests")
    suspend fun createBloodRequest(@Body payload: CreateBloodRequestPayload): Response<ApiResponse<BloodRequestDto>>

    @GET("requests")
    suspend fun getRequests(
        @Query("status") status: String? = null,
        @Query("type") type: String? = null
    ): Response<ApiResponse<RequestListResponse>>

    @GET("requests/stats")
    suspend fun getRequestStats(): Response<ApiResponse<RequestStatsDto>>

    @GET("requests/{id}")
    suspend fun getRequestById(@Path("id") id: String): Response<ApiResponse<BloodRequestDto>>

    @POST("requests/{id}/match")
    suspend fun matchDonorsForRequest(@Path("id") id: String): Response<ApiResponse<AiMatchResponseData>>

    @GET("requests/{id}/matches/{donorId}/breakdown")
    suspend fun getScoreBreakdown(
        @Path("id") requestId: String,
        @Path("donorId") donorId: String
    ): Response<ApiResponse<AiScoreBreakdownDto>>

    @POST("requests/{id}/geofence-notify")
    suspend fun geofenceNotify(
        @Path("id") requestId: String,
        @Body payload: Map<String, Float>
    ): Response<ApiResponse<Any>>

    @GET("requests/{id}/donors-in-range")
    suspend fun getDonorsInRange(
        @Path("id") requestId: String,
        @Query("radius_km") radiusKm: Float
    ): Response<ApiResponse<DonorsInRangeResponse>>

    @GET("requests/{id}/matches")
    suspend fun getRequestMatches(@Path("id") requestId: String): Response<ApiResponse<RequestMatchesResponse>>

    @POST("requests/{id}/select-donor")
    suspend fun selectDonor(
        @Path("id") requestId: String,
        @Body payload: SelectDonorRequest
    ): Response<ApiResponse<Any>>

    @POST("requests/{id}/transit-status")
    suspend fun updateTransitStatus(
        @Path("id") requestId: String,
        @Body payload: TransitStatusRequest
    ): Response<ApiResponse<Any>>

    @POST("requests/{id}/expand-radius")
    suspend fun expandRadius(
        @Path("id") requestId: String,
        @Body payload: ExpandRadiusRequest
    ): Response<ApiResponse<Any>>

    @POST("requests/{id}/respond")
    suspend fun respondToRequest(
        @Path("id") requestId: String,
        @Body payload: Map<String, String>
    ): Response<ApiResponse<BloodRequestDto>>

    @POST("requests/{id}/cancel")
    suspend fun cancelRequest(@Path("id") requestId: String): Response<ApiResponse<Any>>

    @POST("requests/{id}/fulfill")
    suspend fun fulfillRequest(@Path("id") requestId: String): Response<ApiResponse<Any>>

    @POST("requests/{id}/donor-reached")
    suspend fun donorReached(@Path("id") requestId: String): Response<ApiResponse<BloodRequestDto>>

    @POST("requests/{id}/donor-complete")
    suspend fun donorComplete(@Path("id") requestId: String): Response<ApiResponse<BloodRequestDto>>

    @POST("requests/{id}/recipient-confirm")
    suspend fun recipientConfirm(
        @Path("id") requestId: String,
        @Body payload: RecipientConfirmRequest
    ): Response<ApiResponse<Map<String, Any>>>

    @POST("donations/{id}/feedback")
    suspend fun submitFeedback(
        @Path("id") donationRef: String,
        @Body payload: SubmitFeedbackRequest
    ): Response<ApiResponse<SubmitFeedbackResponseData>>

    @GET("me/feedback")
    suspend fun getMyFeedback(): Response<ApiResponse<DonorFeedbackStatsDto>>

    @GET("donors/{id}/feedback")
    suspend fun getDonorFeedback(@Path("id") donorId: String): Response<ApiResponse<DonorFeedbackStatsDto>>

    @GET("requests/{id}/timeline")
    suspend fun getTimeline(@Path("id") requestId: String): Response<ApiResponse<List<TimelineItemDto>>>

    @GET("requests/{id}/accepted-donor")
    suspend fun getAcceptedDonor(@Path("id") requestId: String): Response<ApiResponse<DonorDto>>

    // Dedicated Emergency Endpoints
    @POST("emergency/create")
    suspend fun createEmergency(@Body payload: Map<String, Any>): Response<ApiResponse<Any>>

    @GET("emergency/active")
    suspend fun getActiveEmergencies(): Response<ApiResponse<Any>>

    @GET("emergency/{id}/tracking")
    suspend fun getEmergencyTracking(@Path("id") id: String): Response<ApiResponse<Any>>

    @POST("location/sharing")
    suspend fun toggleLocationSharing(@Body payload: Map<String, Boolean>): Response<ApiResponse<Any>>

    @GET("location/status")
    suspend fun getLocationStatus(): Response<ApiResponse<Any>>

    @POST("location/stop")
    suspend fun stopLocationSharing(): Response<ApiResponse<Any>>

    // 6. Geofences
    @GET("me/geofences")
    suspend fun getUserGeofences(): Response<ApiResponse<GeofenceListResponse>>

    @POST("me/geofence-event")
    suspend fun reportGeofenceEvent(@Body payload: Map<String, Any>): Response<ApiResponse<Any>>

    // 7. Facilities, Donations, Notifications
    @GET("blood-banks")
    suspend fun getFacilities(
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("q") query: String? = null,
        @Query("category") category: String? = null
    ): Response<ApiResponse<FacilityListResponse>>

    @GET("me/donations")
    suspend fun getDonations(): Response<ApiResponse<DonationListResponse>>

    @POST("me/donations")
    suspend fun createDonation(@Body payload: Map<String, Any>): Response<ApiResponse<DonationRecordDto>>

    @GET("me/eligibility")
    suspend fun getEligibility(): Response<ApiResponse<EligibilityProfileDto>>

    @POST("me/eligibility-check")
    suspend fun checkEligibility(@Body payload: EligibilityCheckRequestDto): Response<ApiResponse<EligibilityProfileDto>>

    @GET("notifications")
    suspend fun getNotifications(): Response<ApiResponse<NotificationListResponse>>

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<ApiResponse<Any>>

    @POST("notifications/nearby-check")
    suspend fun checkNearbyDonorNotifications(@Body payload: NearbyCheckRequest): Response<ApiResponse<NearbyCheckResponse>>

    // 8. AI Blood Assistant
    @POST("ai/chat")
    suspend fun askAiBloodGuide(@Body payload: AiChatMessagePayload): Response<ApiResponse<AiChatResponseDto>>

    @GET("ai/conversations")
    suspend fun getAiConversations(): Response<ApiResponse<List<AiConversationSummaryDto>>>

    @GET("ai/conversations/{id}")
    suspend fun getAiConversation(@Path("id") conversationId: String): Response<ApiResponse<AiConversationDetailDto>>

    @DELETE("ai/conversations/{id}")
    suspend fun deleteAiConversation(@Path("id") conversationId: String): Response<ApiResponse<Any>>

    @POST("ai/conversations/{id}/clear")
    suspend fun clearAiConversation(@Path("id") conversationId: String): Response<ApiResponse<Any>>

    @POST("ai/regenerate")
    suspend fun regenerateAiResponse(@Body payload: AiRegeneratePayload): Response<ApiResponse<AiChatResponseDto>>

    // 9. Real-Time GPS Donor Live Tracking
    @POST("tracking/request")
    suspend fun requestTracking(@Body payload: TrackingRequestPayload): Response<ApiResponse<TrackingSessionDto>>

    @POST("tracking/{id}/respond")
    suspend fun respondTracking(
        @Path("id") sessionId: Int,
        @Body payload: TrackingRespondPayload
    ): Response<ApiResponse<TrackingSessionDto>>

    @POST("tracking/donor-location")
    suspend fun updateTrackingDonorLocation(@Body payload: TrackingDonorLocationPayload): Response<ApiResponse<Any>>

    @GET("tracking/{id}")
    suspend fun getTrackingSession(@Path("id") sessionId: Int): Response<ApiResponse<TrackingSessionDto>>

    @GET("tracking/active")
    suspend fun getActiveTrackingSession(
        @Query("request_id") requestId: String? = null,
        @Query("donor_id") donorId: Int? = null
    ): Response<ApiResponse<TrackingSessionDto>>

    @POST("tracking/{id}/stop")
    suspend fun stopTracking(@Path("id") sessionId: Int): Response<ApiResponse<Any>>

    @GET("tracking/request/{id}")
    suspend fun getRequestLiveTracking(@Path("id") requestId: String): Response<ApiResponse<Map<String, Any?>>>

    @POST("tracking/live-update")
    suspend fun updateRequestLiveInfo(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<Map<String, Any?>>>
}

