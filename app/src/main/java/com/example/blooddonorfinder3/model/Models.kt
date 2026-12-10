package com.example.blooddonorfinder3.model

data class Donor(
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
    val availabilityStatus: String = "available",
    val locationUpdatedAt: String? = null,
    val canContact: Boolean = true,
    val accuracy: Double? = null,
    val isLocationStale: Boolean = false,
    val isLive: Boolean = false
)

enum class UrgencyLevel {
    ROUTINE, URGENT, CRITICAL
}

enum class RequestStatus {
    PENDING, ACCEPTED, FULFILLED, CANCELLED
}

data class BloodRequest(
    val id: String,
    val recipientName: String,
    val bloodGroup: String,
    val units: Int,
    val hospitalName: String,
    val neededByTime: String,
    val urgency: UrgencyLevel,
    val status: RequestStatus,
    val alertRadiusKm: Int,
    val notifiedCount: Int,
    val createdAt: String,
    val contactPhone: String = "+91 98765 43210",
    val requestType: String = "EMERGENCY",
    val patientName: String? = null,
    val hospitalAddress: String? = null,
    val lat: Double = 13.0805,
    val lng: Double = 80.2801,
    val rawStatus: String = "PENDING",
    val acceptedDonorId: Int? = null,
    val acceptedDonorName: String? = null,
    val donorArrivedAt: String? = null,
    val donationCompletedAt: String? = null,
    val donationId: Int? = null,
    val donationCode: String? = null,
    val hasFeedback: Boolean = false,
    val feedbackRating: Int? = null,
    val feedbackSentiment: String? = null,
    val feedbackComment: String? = null
)

data class DonationRecord(
    val id: String,
    val date: String,
    val facilityName: String,
    val type: String = "Whole blood",
    val units: Int = 1,
    val sourceTag: String = "Self-reported"
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val isRead: Boolean = false,
    val iconType: String = "heart" // "heart", "radar", "document", "shield"
)

data class HospitalFacility(
    val id: String,
    val name: String,
    val distanceKm: Double,
    val type: String,
    val openHours: String,
    val phone: String = "+91 44 2530 5000",
    val address: String = "Chennai, Tamil Nadu",
    val lat: Double = 13.0805,
    val lng: Double = 80.2801,
    val category: String = "General"
)

enum class AiSender {
    USER,
    ASSISTANT
}

data class AiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: AiSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isEmergencyAlert: Boolean = false,
    val disclaimer: String? = null,
    val suggestedFollowups: List<String> = emptyList(),
    val sources: List<String> = emptyList()
)

data class AiConversationSession(
    val id: String,
    val title: String,
    val lastMessage: String,
    val timestamp: Long = System.currentTimeMillis(),
    val messages: List<AiChatMessage> = emptyList()
)
