package com.example.blooddonorfinder3.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EmailLoginRequest(
    val email: String,
    val password: String
)

data class EmailRegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val password: String,
    @SerializedName("current_role") val currentRole: String = "Recipient"
)

// 1. Auth DTOs
data class SendOtpResponseData(
    val phone: String,
    @SerializedName("masked_phone") val maskedPhone: String? = null,
    @SerializedName("expires_in") val expiresIn: Int = 300,
    val cooldown: Int = 30,
    @SerializedName("sms_sent") val smsSent: Boolean = false,
    @SerializedName("dev_otp") val devOtp: String? = null
)

data class VerifyRequest(
    val phone: String? = null,
    val code: String? = null,
    val otp: String? = null,
    @SerializedName("firebase_token") val firebaseToken: String? = null
)

data class AuthResponseData(
    val user: UserProfileDto,
    val token: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("expires_at") val expiresAt: String,
    @SerializedName("is_new_user") val isNewUser: Boolean = true
)

data class UserProfileDto(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val email: String? = null,
    val phone: String? = null,
    @SerializedName("blood_group") val bloodGroup: String = "O+",
    val age: Int = 0,
    val gender: String = "Other",
    @SerializedName("area_name") val areaName: String = "Chennai, Tamil Nadu",
    @SerializedName("current_role") val currentRole: String = "Recipient",
    @SerializedName("is_available") val isAvailableRaw: Any? = true,
    @SerializedName("last_donation_date") val lastDonationDate: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null
) {
    val isAvailable: Boolean
        get() = when (isAvailableRaw) {
            is Boolean -> isAvailableRaw
            is Number -> isAvailableRaw.toInt() != 0
            is String -> isAvailableRaw.toBoolean() || isAvailableRaw == "1"
            else -> true
        }
}

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String? = null,
    val phone: String? = null,
    @SerializedName("blood_group") val bloodGroup: String? = null,
    val age: Int? = null,
    @SerializedName("date_of_birth") val dateOfBirth: String? = null,
    val gender: String? = null,
    @SerializedName("area_name") val areaName: String? = null,
    @SerializedName("current_role") val currentRole: String? = null
)

data class RegisterProfileRequest(
    @SerializedName("full_name") val fullName: String,
    val phone: String? = null,
    val age: Int = 0,
    val gender: String = "Other",
    @SerializedName("blood_group") val bloodGroup: String = "O+",
    @SerializedName("area_name") val areaName: String = "Chennai, Tamil Nadu",
    @SerializedName("current_role") val currentRole: String = "Recipient",
    @SerializedName("last_donation_date") val lastDonationDate: String? = null
)

// 2. Home Feed DTO
data class HomeFeedData(
    val userName: String,
    val userArea: String,
    val userBloodGroup: String,
    val topDonor: DonorDto? = null,
    val activeRequest: BloodRequestDto? = null
)

// 3. Donor DTO
data class DonorDto(
    val id: String,
    val name: String,
    val initials: String,
    val age: Int,
    val location: String,
    val distanceKm: Double,
    val bloodGroup: String,
    val score: Int,
    val lastDonation: String,
    val phone: String,
    val bio: String,
    val isAvailable: Boolean = true,
    val daysRested: Int = 120,
    val lat: Double? = null,
    val lng: Double? = null,
    val isExactMatch: Boolean = true,
    val matchType: String = "Exact Match",
    val hasDistance: Boolean = true,
    val area: String = "",
    val city: String = "",
    @SerializedName("availability_status") val availabilityStatus: String = "available",
    val locationUpdatedAt: String? = null,
    val canContact: Boolean? = null,
    val accuracy: Double? = null,
    val isLocationStale: Boolean = false,
    val isLive: Boolean = false
)

data class DonorSearchResponse(
    val count: Int,
    val donors: List<DonorDto>
)

data class DonorAlertSettingsDto(
    val userId: Int? = null,
    val nearbyRequestsAlert: Boolean = true,
    val urgentAlerts: Boolean = true,
    val soundVibration: Boolean = true,
    val alertRadiusKm: Float = 3f,
    val geofenceEnabled: Boolean = true
)

// 4. Blood Request DTOs
data class BloodRequestDto(
    val id: String,
    val numericId: Int? = null,
    val recipientName: String,
    val bloodGroup: String,
    val units: Int,
    val hospitalName: String,
    val hospitalAddress: String? = null,
    val lat: Double = 13.0805,
    val lng: Double = 80.2801,
    val neededByTime: String,
    val urgency: String,
    val status: String,
    val alertRadiusKm: Int = 5,
    val notifiedCount: Int = 0,
    val createdAt: String,
    val contactPhone: String = "",
    val selectedDonorId: Int? = null,
    val acceptedDonorId: Int? = null,
    val recipientId: Int? = null,
    val acceptedDonorName: String? = null,
    val acceptedDonorPhone: String? = null,
    val donorArrivedAt: String? = null,
    val donationCompletedAt: String? = null,
    val recipientConfirmedAt: String? = null,
    val disputedAt: String? = null,
    val disputeReason: String? = null,
    val donationId: Int? = null,
    val donationCode: String? = null,
    val hasFeedback: Boolean = false,
    val feedbackRating: Int? = null,
    val feedbackSentiment: String? = null,
    val feedbackComment: String? = null,
    @SerializedName("request_type") val requestType: String? = "EMERGENCY",
    @SerializedName("patient_name") val patientName: String? = null
)

data class CreateBloodRequestPayload(
    @SerializedName("blood_group") val bloodGroup: String,
    val units: Int,
    @SerializedName("hospital_name") val hospitalName: String,
    @SerializedName("hospital_address") val hospitalAddress: String? = null,
    @SerializedName("hospital_id") val hospitalId: Int? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerializedName("needed_by") val neededBy: String,
    val urgency: String,
    @SerializedName("contact_phone") val contactPhone: String,
    @SerializedName("alert_radius_km") val alertRadiusKm: Float = 5f,
    @SerializedName("request_type") val requestType: String = "EMERGENCY",
    @SerializedName("patient_name") val patientName: String? = null
)

data class MatchedDonorDto(
    val donorId: Int,
    val fullName: String,
    val bloodGroup: String,
    val phone: String,
    val areaName: String,
    val lat: Double,
    val lng: Double,
    val distanceKm: Double,
    val score: Int,
    val status: String,
    val transitStatus: String = "ACCEPTED",
    val isDemo: Boolean = false,
    val reason: String = ""
)

data class RequestMatchesResponse(
    val request: BloodRequestDto,
    val matches: List<MatchedDonorDto>
)

data class SelectDonorRequest(
    @SerializedName("donor_id") val donorId: Int
)

data class TransitStatusRequest(
    val status: String
)

data class ExpandRadiusRequest(
    @SerializedName("radius_km") val radiusKm: Float? = null
)

data class RequestStatsDto(
    val pending: Int = 0,
    val accepted: Int = 0,
    val fulfilled: Int = 0,
    @SerializedName("has_donor_activity") val hasDonorActivity: Boolean = false,
    @SerializedName("registered_donors_count") val registeredDonorsCount: Int = 0
)

data class RequestListResponse(
    val count: Int,
    val requests: List<BloodRequestDto>,
    val stats: RequestStatsDto? = null
)

data class DonorsInRangeResponse(
    val radiusKm: Float,
    val count: Int
)

data class TimelineItemDto(
    val id: Int,
    @SerializedName("request_id") val requestId: Int,
    val stage: String,
    val title: String,
    val description: String? = null,
    @SerializedName("actor_name") val actorName: String? = null,
    @SerializedName("created_at") val createdAt: String
)

// 5. Geofence DTO
data class GeofenceItemDto(
    val id: String,
    val type: String,
    val title: String,
    val lat: Double,
    val lng: Double,
    @SerializedName("radius_m") val radiusM: Float,
    @SerializedName("request_id") val requestId: Int? = null
)

data class GeofenceListResponse(
    val count: Int,
    val geofences: List<GeofenceItemDto>
)

// 6. AI Matching DTOs
data class AiScoreBreakdownDto(
    @SerializedName("blood_group_score") val bloodGroupScore: Int,
    @SerializedName("distance_score") val distanceScore: Int,
    @SerializedName("rest_period_score") val restPeriodScore: Int,
    @SerializedName("reliability_bonus") val reliabilityBonus: Int,
    @SerializedName("total_score") val totalScore: Int,
    @SerializedName("acceptance_probability") val acceptanceProbability: Float,
    val reason: String
)

data class AiMatchResponseData(
    val success: Boolean,
    val count: Int,
    @SerializedName("top_match_id") val topMatchId: String? = null,
    val matches: List<AiScoredDonorDto>
)

data class AiScoredDonorDto(
    @SerializedName("donor_id") val donorId: String,
    @SerializedName("donor_name") val donorName: String,
    @SerializedName("blood_group") val bloodGroup: String,
    @SerializedName("distance_km") val distanceKm: Double,
    @SerializedName("total_score") val totalScore: Int,
    @SerializedName("acceptance_probability") val acceptanceProbability: Float,
    val breakdown: AiScoreBreakdownDto,
    val reason: String
)

// 7. Facilities, Donations, Notifications DTOs
data class HospitalFacilityDto(
    val id: String,
    val name: String,
    val distanceKm: Double,
    val type: String,
    val openHours: String,
    val phone: String = "+91 44 2530 5000",
    val address: String? = null,
    val lat: Double = 13.0805,
    val lng: Double = 80.2801,
    val category: String = "General"
)

data class FacilityListResponse(
    val count: Int,
    val hospitals: List<HospitalFacilityDto>
)

data class DonationFeedbackSummaryDto(
    val rating: Int = 0,
    val sentiment: String = "NEUTRAL",
    val comment: String = ""
)

data class DonationRecordDto(
    val id: String,
    val numericId: Int? = null,
    val requestId: Int? = null,
    val requestCode: String? = null,
    val recipientName: String? = null,
    val date: String,
    val isoDate: String? = null,
    val facilityName: String,
    val type: String = "Whole blood",
    val units: Int = 1,
    val sourceTag: String = "Self-reported",
    val verified: Boolean = false,
    val verificationStatus: String? = null,
    val hasFeedback: Boolean = false,
    val feedback: DonationFeedbackSummaryDto? = null
)

data class DonationListResponse(
    val totalCount: Int,
    val totalDonations: Int = 0,
    val lastDonation: String? = null,
    val lastDonationIso: String? = null,
    val firstDonation: String? = null,
    val timeSinceLastDonation: String? = null,
    val donorStatus: String = "New Donor",
    val history: List<DonationRecordDto>
)

data class FeedbackItemDto(
    val id: Int,
    val donationCode: String? = null,
    val requestCode: String? = null,
    val recipientName: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val sentiment: String = "NEUTRAL",
    val donationDate: String? = null,
    val createdAt: String = ""
)

data class DonorFeedbackStatsDto(
    val donorId: Int = 0,
    val positiveCount: Int = 0,
    val negativeCount: Int = 0,
    val neutralCount: Int = 0,
    val totalClassifiedCount: Int = 0,
    val totalFeedbackCount: Int = 0,
    val positivePercentage: Double = 0.0,
    val negativePercentage: Double = 0.0,
    val averageRating: Double = 0.0,
    val recentComments: List<FeedbackItemDto> = emptyList()
)

data class RecipientConfirmRequest(
    val action: String,
    val reason: String? = null
)

data class SubmitFeedbackRequest(
    val rating: Int,
    val comment: String = ""
)

data class SubmitFeedbackResponseData(
    val ok: Boolean = true,
    val donorStats: DonorFeedbackStatsDto? = null
)

data class NotificationItemDto(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val isRead: Boolean = false,
    val iconType: String = "heart"
)

data class NotificationListResponse(
    val unreadCount: Int,
    val notifications: List<NotificationItemDto>
)

data class LocationPayload(
    val lat: Double,
    val lng: Double,
    val accuracy: Float? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class NearbyCheckRequest(
    val lat: Double,
    val lng: Double,
    @SerializedName("blood_group") val bloodGroup: String,
    @SerializedName("radius_km") val radiusKm: Float = 10f
)

data class NearbyDonorNotificationDto(
    val id: String,
    @SerializedName("donor_id") val donorId: Int,
    @SerializedName("donor_name") val donorName: String,
    @SerializedName("blood_group") val bloodGroup: String,
    @SerializedName("distance_km") val distanceKm: Double,
    val tier: String,
    val title: String,
    val message: String,
    @SerializedName("action_route") val actionRoute: String? = null
)

data class NearbyCheckResponse(
    @SerializedName("nearby_count") val nearbyCount: Int = 0,
    @SerializedName("new_notifications") val newNotifications: List<NearbyDonorNotificationDto> = emptyList()
)

// AI Blood Guide Assistant DTOs
data class AiChatMessagePayload(
    val message: String,
    val history: List<AiChatHistoryItem> = emptyList(),
    @SerializedName("conversation_id") val conversationId: String? = null
)

data class AiChatHistoryItem(
    val role: String, // "user" or "model"
    val content: String
)

data class AiChatResponseDto(
    val reply: String,
    val disclaimer: String? = null,
    @SerializedName("is_emergency") val isEmergency: Boolean = false,
    @SerializedName("suggested_followups") val suggestedFollowups: List<String> = emptyList(),
    @SerializedName("conversation_id") val conversationId: String? = null,
    val sources: List<String> = emptyList()
)

data class AiRegeneratePayload(
    @SerializedName("conversation_id") val conversationId: String
)

data class AiConversationSummaryDto(
    val id: String,
    val title: String,
    @SerializedName("message_count") val messageCount: Int = 0,
    @SerializedName("last_message") val lastMessage: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class AiMessageDto(
    val id: String,
    val role: String,
    val content: String,
    val disclaimer: String? = null,
    @SerializedName("is_emergency") val isEmergency: Boolean = false,
    val sources: List<String> = emptyList(),
    @SerializedName("suggested_followups") val suggestedFollowups: List<String> = emptyList(),
    val timestamp: String? = null
)

data class AiConversationDetailDto(
    val id: String,
    @SerializedName("user_id") val userId: Int? = null,
    val title: String,
    val messages: List<AiMessageDto> = emptyList()
)

// 10. Real-Time GPS Donor Live Tracking DTOs
data class TrackingRequestPayload(
    @SerializedName("donor_id") val donorId: Int,
    @SerializedName("request_id") val requestId: String? = null
)

data class TrackingRespondPayload(
    val action: String // "accept" or "reject"
)

data class TrackingDonorLocationPayload(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = 10f
)

data class TrackingSessionDto(
    val sessionId: Int,
    val requestId: Int? = null,
    val status: String = "REQUESTED", // REQUESTED, ACCEPTED, ACTIVE, REJECTED, STOPPED
    val isLiveTrackingActive: Boolean = false,
    val donorId: Int,
    val donorName: String? = null,
    val donorPhone: String? = null,
    val donorBloodGroup: String? = null,
    val donorArea: String? = null,
    val donorAvailable: Boolean = true,
    val donorLat: Double? = null,
    val donorLng: Double? = null,
    val donorAccuracy: Float? = null,
    val distanceKm: Double? = null,
    val lastLocationUpdate: String? = null,
    val permissionGrantedAt: String? = null,
    val recipientLat: Double? = null,
    val recipientLng: Double? = null,
    val recipientLocationName: String? = null
)

// 11. Real Donor Eligibility & Medical Self-Assessment DTOs
data class EligibilityProfileDto(
    val age: Int? = null,
    val dateOfBirth: String? = null,
    val weightKg: Double? = null,
    val lastDonationDate: String? = null,
    val daysSinceLastDonation: Int? = null,
    val feelingWellToday: Boolean? = null,
    val recentIllness: Boolean? = null,
    val recentMedication: Boolean? = null,
    val medicationDetails: String? = null,
    val tattooInLast6Months: Boolean? = null,
    val recentSurgery: Boolean? = null,
    val isPregnant: Boolean? = null,
    val chronicIllness: Boolean? = null,
    val eligibilityAssessedAt: String? = null,
    val assessmentStatus: String = "INCOMPLETE", // INCOMPLETE, NEEDS_REVIEW, COMPLETED
    val assessmentMessage: String = "Please complete your health information.",
    val disclaimer: String? = null
)

data class EligibilityCheckRequestDto(
    @SerializedName("date_of_birth") val dateOfBirth: String? = null,
    val age: Int? = null,
    @SerializedName("weight_kg") val weightKg: Double? = null,
    @SerializedName("feeling_well_today") val feelingWellToday: Boolean? = null,
    @SerializedName("recent_illness") val recentIllness: Boolean? = null,
    @SerializedName("recent_medication") val recentMedication: Boolean? = null,
    @SerializedName("medication_details") val medicationDetails: String? = null,
    @SerializedName("tattoo_in_last_6_months") val tattooInLast6Months: Boolean? = null,
    @SerializedName("recent_surgery") val recentSurgery: Boolean? = null,
    @SerializedName("is_pregnant") val isPregnant: Boolean? = null,
    @SerializedName("chronic_illness") val chronicIllness: Boolean? = null
)
