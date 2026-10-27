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
    val daysRested: Int = 120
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
    val contactPhone: String = "+91 98765 43210"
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
    val phone: String = "+91 80252 88383"
)
