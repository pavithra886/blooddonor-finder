package com.example.blooddonorfinder3.viewmodel

import androidx.lifecycle.ViewModel
import com.example.blooddonorfinder3.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    // User State
    private val _userName = MutableStateFlow("Meera Nair")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userPhone = MutableStateFlow("+91 98765 43210")
    val userPhone: StateFlow<String> = _userPhone.asStateFlow()

    private val _userBloodGroup = MutableStateFlow("B+")
    val userBloodGroup: StateFlow<String> = _userBloodGroup.asStateFlow()

    private val _userArea = MutableStateFlow("Indiranagar, Bengaluru")
    val userArea: StateFlow<String> = _userArea.asStateFlow()

    private val _userRole = MutableStateFlow("Recipient") // Donor or Recipient
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    // Donor Profile State for Aarav
    private val _isDonorAvailable = MutableStateFlow(true)
    val isDonorAvailable: StateFlow<Boolean> = _isDonorAvailable.asStateFlow()

    private val _geofenceActive = MutableStateFlow(true)
    val geofenceActive: StateFlow<Boolean> = _geofenceActive.asStateFlow()

    // Search filters
    private val _searchBloodGroup = MutableStateFlow("B+")
    val searchBloodGroup: StateFlow<String> = _searchBloodGroup.asStateFlow()

    private val _searchRadiusKm = MutableStateFlow(5f)
    val searchRadiusKm: StateFlow<Float> = _searchRadiusKm.asStateFlow()

    private val _includeCompatible = MutableStateFlow(true)
    val includeCompatible: StateFlow<Boolean> = _includeCompatible.asStateFlow()

    // Donors sample list
    val donorsList = listOf(
        Donor(
            id = "d1",
            name = "Aarav Sharma",
            initials = "AS",
            age = 28,
            location = "Indiranagar",
            distanceKm = 1.2,
            bloodGroup = "B+",
            score = 98,
            lastDonation = "15 Jun 2026",
            phone = "+91 98450 12345",
            bio = "Happy to help my neighbourhood. Available this morning — please call to coordinate.",
            isAvailable = true,
            daysRested = 122
        ),
        Donor(
            id = "d2",
            name = "Priya Rao",
            initials = "PR",
            age = 25,
            location = "Indiranagar",
            distanceKm = 1.8,
            bloodGroup = "B-",
            score = 94,
            lastDonation = "15 Jun 2026",
            phone = "+91 98111 22233",
            bio = "Regular donor ready to support nearby emergencies.",
            isAvailable = true,
            daysRested = 122
        ),
        Donor(
            id = "d3",
            name = "Imran Khan",
            initials = "IK",
            age = 32,
            location = "Indiranagar",
            distanceKm = 2.6,
            bloodGroup = "O+",
            score = 88,
            lastDonation = "10 May 2026",
            phone = "+91 97777 88899",
            bio = "Universal donor available upon request.",
            isAvailable = true,
            daysRested = 150
        )
    )

    // Active request sample
    private val _activeRequest = MutableStateFlow(
        BloodRequest(
            id = "BL1042",
            recipientName = "Meera Nair",
            bloodGroup = "B+",
            units = 2,
            hospitalName = "Manipal Hospital, HAL Road",
            neededByTime = "Today, 2:00 PM",
            urgency = UrgencyLevel.URGENT,
            status = RequestStatus.PENDING,
            alertRadiusKm = 3,
            notifiedCount = 8,
            createdAt = "Today, 9:30"
        )
    )
    val activeRequest: StateFlow<BloodRequest> = _activeRequest.asStateFlow()

    // Donation History
    val donationHistory = listOf(
        DonationRecord("rec1", "15 Jun 2026", "Manipal Hospital, HAL Road"),
        DonationRecord("rec2", "12 Feb 2026", "Rotary TTK Blood Bank"),
        DonationRecord("rec3", "10 Oct 2025", "Manipal Hospital, HAL Road")
    )

    // Notifications List
    val notificationsList = listOf(
        NotificationItem(
            "n1",
            "Aarav accepted your request",
            "B+ donor · 1.2 km away. Call to coordinate for #BL1042.",
            "9:37 AM",
            isRead = false,
            iconType = "heart"
        ),
        NotificationItem(
            "n2",
            "Your community is notified",
            "8 nearby donors received your B+ request at Manipal Hospital.",
            "9:31 AM",
            isRead = false,
            iconType = "radar"
        ),
        NotificationItem(
            "n3",
            "Request created",
            "2 units of B+ blood · needed today by 2:00 PM. Track #BL1042 anytime.",
            "9:30 AM",
            isRead = true,
            iconType = "document"
        ),
        NotificationItem(
            "n4",
            "You're ready to connect",
            "Your mobile number is verified. Keep your profile details up to date.",
            "Yesterday",
            isRead = true,
            iconType = "shield"
        )
    )

    // Hospital facilities list
    val hospitalList = listOf(
        HospitalFacility(
            "h1",
            "Manipal Hospital, HAL Road",
            1.2,
            "Hospital blood centre",
            "Open 24 hours"
        ),
        HospitalFacility(
            "h2",
            "Rotary TTK Blood Bank",
            3.4,
            "Blood bank",
            "Call for hours"
        ),
        HospitalFacility(
            "h3",
            "Chinmaya Mission Hospital",
            2.1,
            "Hospital",
            "Call for availability"
        )
    )

    fun updateSearchGroup(group: String) {
        _searchBloodGroup.value = group
    }

    fun updateSearchRadius(radius: Float) {
        _searchRadiusKm.value = radius
    }

    fun updateIncludeCompatible(include: Boolean) {
        _includeCompatible.value = include
    }

    fun toggleDonorAvailable(available: Boolean) {
        _isDonorAvailable.value = available
    }

    fun updateRole(role: String) {
        _userRole.value = role
    }

    fun updateProfile(name: String, group: String, area: String, phone: String) {
        _userName.value = name
        _userBloodGroup.value = group
        _userArea.value = area
        _userPhone.value = phone
    }

    fun acceptRequest() {
        _activeRequest.value = _activeRequest.value.copy(status = RequestStatus.ACCEPTED)
    }
}
