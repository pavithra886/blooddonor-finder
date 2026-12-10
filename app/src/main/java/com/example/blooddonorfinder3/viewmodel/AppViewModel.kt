package com.example.blooddonorfinder3.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonorfinder3.data.local.TokenManager
import com.example.blooddonorfinder3.data.remote.ApiClient
import com.example.blooddonorfinder3.data.remote.dto.*
import com.example.blooddonorfinder3.data.repository.*
import com.example.blooddonorfinder3.geofence.GeofenceManager
import com.example.blooddonorfinder3.location.DeviceLocation
import com.example.blooddonorfinder3.location.LocationHelper
import com.example.blooddonorfinder3.location.LocationUpdateWorker
import com.example.blooddonorfinder3.model.*
import com.example.blooddonorfinder3.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val api = ApiClient.getApiService(application)
    private val tokenManager = TokenManager(application)
    private val geofenceManager = GeofenceManager(application)

    val authRepo = AuthRepository(api, tokenManager)
    val donorRepo = DonorRepository(api)
    val requestRepo = BloodRequestRepository(api)
    val facilityRepo = FacilityRepository(api)
    val notifRepo = NotificationRepository(api)
    val aiRepo = AiAssistantRepository(api)

    // User Profile State
    private val _userName = MutableStateFlow(tokenManager.getUserName())
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userPhone = MutableStateFlow(tokenManager.getUserPhone())
    val userPhone: StateFlow<String> = _userPhone.asStateFlow()

    fun setUserPhone(phone: String) {
        _userPhone.value = phone
    }

    private val _userBloodGroup = MutableStateFlow(tokenManager.getUserBloodGroup())
    val userBloodGroup: StateFlow<String> = _userBloodGroup.asStateFlow()

    private val _userArea = MutableStateFlow(tokenManager.getUserArea())
    val userArea: StateFlow<String> = _userArea.asStateFlow()

    fun setUserArea(area: String) {
        _userArea.value = area
    }

    private val _userRole = MutableStateFlow(tokenManager.getUserRole())
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _userAge = MutableStateFlow(tokenManager.getUserAge())
    val userAge: StateFlow<Int> = _userAge.asStateFlow()

    private val _userGender = MutableStateFlow(tokenManager.getUserGender())
    val userGender: StateFlow<String> = _userGender.asStateFlow()

    // Host Server IP configuration
    private val _serverIp = MutableStateFlow(tokenManager.getServerIp())
    val serverIp: StateFlow<String> = _serverIp.asStateFlow()

    fun updateServerIp(ip: String) {
        val clean = ip.trim()
        if (clean.isNotEmpty()) {
            tokenManager.setServerIp(clean)
            _serverIp.value = clean
            ApiClient.reset()
        }
    }

    // Settings State (Demo mode & Notifications)
    private val _isDemoMode = MutableStateFlow(tokenManager.isDemoMode())
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    fun toggleDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
        tokenManager.setDemoMode(enabled)
        loadDonors()
    }

    private val _notificationsEnabled = MutableStateFlow(tokenManager.isNotificationsEnabled())
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    fun toggleNotifications(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        tokenManager.setNotificationsEnabled(enabled)
    }

    // GPS / Device Location State (Recipient's Fixed GPS Center; 0.0 until genuine GPS fix)
    private val _deviceLat = MutableStateFlow(0.0)
    val deviceLat: StateFlow<Double> = _deviceLat.asStateFlow()

    private val _deviceLng = MutableStateFlow(0.0)
    val deviceLng: StateFlow<Double> = _deviceLng.asStateFlow()

    private val _deviceAddress = MutableStateFlow("")
    val deviceAddress: StateFlow<String> = _deviceAddress.asStateFlow()

    private val _deviceArea = MutableStateFlow("")
    val deviceArea: StateFlow<String> = _deviceArea.asStateFlow()

    private val _isLocationLoading = MutableStateFlow(false)
    val isLocationLoading: StateFlow<Boolean> = _isLocationLoading.asStateFlow()

    // Donor Profile State
    private val _isDonorAvailable = MutableStateFlow(true)
    val isDonorAvailable: StateFlow<Boolean> = _isDonorAvailable.asStateFlow()

    private val _geofenceActive = MutableStateFlow(true)
    val geofenceActive: StateFlow<Boolean> = _geofenceActive.asStateFlow()

    // Search filters: Default radius 10 km (in 10 km steps)
    private val _searchBloodGroup = MutableStateFlow("B+")
    val searchBloodGroup: StateFlow<String> = _searchBloodGroup.asStateFlow()

    private val _searchRadiusKm = MutableStateFlow(10f)
    val searchRadiusKm: StateFlow<Float> = _searchRadiusKm.asStateFlow()

    private val _includeCompatible = MutableStateFlow(true)
    val includeCompatible: StateFlow<Boolean> = _includeCompatible.asStateFlow()

    private val _searchSort = MutableStateFlow("best")
    val searchSort: StateFlow<String> = _searchSort.asStateFlow()

    private val _donorSearchError = MutableStateFlow<String?>(null)
    val donorSearchError: StateFlow<String?> = _donorSearchError.asStateFlow()

    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError.asStateFlow()

    private val _locationUpdatedAt = MutableStateFlow<Long?>(null)
    val locationUpdatedAt: StateFlow<Long?> = _locationUpdatedAt.asStateFlow()

    private val _deviceAccuracy = MutableStateFlow(0f)
    val deviceAccuracy: StateFlow<Float> = _deviceAccuracy.asStateFlow()

    private var donorLocationJob: Job? = null

    // Donors list
    private val _donorsList = MutableStateFlow<List<Donor>>(emptyList())
    val donorsFlow: StateFlow<List<Donor>> = _donorsList.asStateFlow()
    val donorsList: List<Donor> get() = _donorsList.value

    // Selected donor for Profile / Contact / Breakdown screens
    private val _selectedProfileDonor = MutableStateFlow<Donor?>(null)
    val selectedProfileDonor: StateFlow<Donor?> = _selectedProfileDonor.asStateFlow()

    fun selectDonorForProfile(donor: Donor?) {
        _selectedProfileDonor.value = donor
    }

    fun setSelectedDonorId(donorId: Int?) {
        _selectedDonorId.value = donorId
    }

    // Matched Donors for Active Request
    private val _matchedDonors = MutableStateFlow<List<MatchedDonorDto>>(emptyList())
    val matchedDonors: StateFlow<List<MatchedDonorDto>> = _matchedDonors.asStateFlow()

    private val _selectedDonorId = MutableStateFlow<Int?>(null)
    val selectedDonorId: StateFlow<Int?> = _selectedDonorId.asStateFlow()

    private val _selectedDonor = MutableStateFlow<MatchedDonorDto?>(null)
    val selectedDonor: StateFlow<MatchedDonorDto?> = _selectedDonor.asStateFlow()

    private val _activeRequestId = MutableStateFlow<String?>(null)
    val activeRequestId: StateFlow<String?> = _activeRequestId.asStateFlow()

    private val _activeRadiusKm = MutableStateFlow(10f)
    val activeRadiusKm: StateFlow<Float> = _activeRadiusKm.asStateFlow()

    // Real-Time GPS Donor Live Tracking State
    private val _trackingSession = MutableStateFlow<TrackingSessionDto?>(null)
    val trackingSession: StateFlow<TrackingSessionDto?> = _trackingSession.asStateFlow()

    private val _isTrackingActive = MutableStateFlow(false)
    val isTrackingActive: StateFlow<Boolean> = _isTrackingActive.asStateFlow()

    private var trackingPollJob: Job? = null

    // Active blood request
    private val _activeRequest = MutableStateFlow<BloodRequest?>(null)
    val activeRequest: StateFlow<BloodRequest?> = _activeRequest.asStateFlow()

    // Donor Dashboard Requests
    private val _donorEmergencyRequests = MutableStateFlow<List<BloodRequest>>(emptyList())
    val donorEmergencyRequests: StateFlow<List<BloodRequest>> = _donorEmergencyRequests.asStateFlow()

    private val _donorNormalRequests = MutableStateFlow<List<BloodRequest>>(emptyList())
    val donorNormalRequests: StateFlow<List<BloodRequest>> = _donorNormalRequests.asStateFlow()

    // Donation History
    private val _donationHistory = MutableStateFlow<List<DonationRecord>>(emptyList())
    val donationHistory: List<DonationRecord> get() = _donationHistory.value

    private val _donationStats = MutableStateFlow<DonationListResponse?>(null)
    val donationStats: StateFlow<DonationListResponse?> = _donationStats.asStateFlow()

    private val _myFeedbackStats = MutableStateFlow<DonorFeedbackStatsDto?>(null)
    val myFeedbackStats: StateFlow<DonorFeedbackStatsDto?> = _myFeedbackStats.asStateFlow()

    // Real Donor Eligibility State
    private val _eligibilityState = MutableStateFlow<EligibilityProfileDto?>(null)
    val eligibilityState: StateFlow<EligibilityProfileDto?> = _eligibilityState.asStateFlow()

    private val _isEligibilityLoading = MutableStateFlow(false)
    val isEligibilityLoading: StateFlow<Boolean> = _isEligibilityLoading.asStateFlow()

    // Notifications List
    private val _notificationsList = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notificationsList: List<NotificationItem> get() = _notificationsList.value

    // Hospital Facilities
    private val _hospitalList = MutableStateFlow<List<HospitalFacility>>(emptyList())
    val hospitalList: List<HospitalFacility> get() = _hospitalList.value

    // Loading & UI States
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    init {
        // Initial data sync
        loadHomeFeed()
        loadDonors()
        loadNotifications()
        loadDonationHistory()

        // Start background location sync worker if logged in
        if (tokenManager.isLoggedIn()) {
            refreshUserProfile()
            loadDonationAndFeedbackStats()
            LocationUpdateWorker.schedulePeriodic(application)
            geofenceManager.refreshGeofences()
        }
    }

    @Volatile
    private var isProfileUpdating = false

    private fun applyUserProfile(u: UserProfileDto) {
        if (u.fullName.isNotBlank()) _userName.value = u.fullName
        _userPhone.value = u.phone?.trim().orEmpty()
        if (u.bloodGroup.isNotBlank()) _userBloodGroup.value = u.bloodGroup.trim().uppercase()
        if (u.areaName.isNotBlank()) _userArea.value = u.areaName
        if (u.currentRole.isNotBlank()) _userRole.value = u.currentRole
        if (u.age > 0) _userAge.value = u.age
        if (u.gender.isNotBlank()) _userGender.value = u.gender
        _isDonorAvailable.value = u.isAvailable
        tokenManager.updateProfile(
            name = u.fullName.takeIf { it.isNotBlank() },
            phone = u.phone?.trim(),
            role = u.currentRole.takeIf { it.isNotBlank() },
            bloodGroup = u.bloodGroup.takeIf { it.isNotBlank() }?.trim()?.uppercase(),
            area = u.areaName.takeIf { it.isNotBlank() },
            age = u.age.takeIf { it > 0 },
            gender = u.gender.takeIf { it.isNotBlank() }
        )
    }

    /**
     * Fetches the authenticated user's exact profile from MySQL (/me) so age, gender,
     * phone, blood group, area, and availability are never stale.
     */
    fun refreshUserProfile() {
        if (!tokenManager.isLoggedIn() || isProfileUpdating) return
        viewModelScope.launch {
            try {
                val res = api.getProfile()
                val u = res.body()?.data
                if (!isProfileUpdating && res.isSuccessful && res.body()?.success == true && u != null) {
                    applyUserProfile(u)
                }
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Reads current device GPS coordinates and reverse geocodes the exact area.
     */
    fun fetchDeviceLocation(context: Context) {
        viewModelScope.launch {
            _isLocationLoading.value = true
            _locationError.value = null
            val loc: DeviceLocation = LocationHelper.getCurrentLocation(context)
            _isLocationLoading.value = false

            if (!loc.isFallback && (loc.latitude != 0.0 || loc.longitude != 0.0) && loc.accuracy <= 5000f) {
                _deviceLat.value = loc.latitude
                _deviceLng.value = loc.longitude
                _deviceAddress.value = loc.address
                _deviceArea.value = loc.areaName
                _deviceAccuracy.value = loc.accuracy
                _locationUpdatedAt.value = loc.timestampMillis
                _locationError.value = null

                android.util.Log.d(
                    "GPS_DEBUG",
                    "Recipient: lat=${loc.latitude}, lng=${loc.longitude}, accuracy=${loc.accuracy}m, ts=${loc.timestampMillis}"
                )

                if (tokenManager.isLoggedIn()) {
                    try {
                        api.updateLocation(
                            com.example.blooddonorfinder3.data.remote.dto.LocationPayload(
                                lat = loc.latitude,
                                lng = loc.longitude,
                                accuracy = loc.accuracy,
                                timestamp = loc.timestampMillis
                            )
                        )
                    } catch (_: Exception) {
                    }
                }

                // Refresh donor search with recipient's actual detected GPS location
                loadDonors(lat = loc.latitude, lng = loc.longitude)
                val reqId = _activeRequestId.value ?: _activeRequest.value?.id
                if (!reqId.isNullOrBlank()) {
                    loadRequestMatches(reqId)
                }
            } else {
                _locationError.value = if (!loc.isFallback && loc.accuracy > 5000f) {
                    "GPS accuracy is too low (${loc.accuracy.toInt()} m). Move to an open area and retry."
                } else {
                    loc.errorReason ?: "Unable to detect GPS location. Please enable Location services."
                }
            }
        }
    }

    /**
     * Periodically pushes real-time donor GPS coordinates while the donor is available and sharing.
     */
    fun startDonorLocationSharing(context: Context) {
        if (!_isDonorAvailable.value || !_userRole.value.equals("Donor", ignoreCase = true)) {
            stopDonorLocationSharing()
            return
        }
        if (donorLocationJob?.isActive == true) return
        val appCtx = context.applicationContext
        donorLocationJob = viewModelScope.launch {
            while (isActive && _isDonorAvailable.value && _userRole.value.equals("Donor", ignoreCase = true)) {
                val loc = LocationHelper.getCurrentLocation(appCtx)
                if (!loc.isFallback && (loc.latitude != 0.0 || loc.longitude != 0.0) && loc.accuracy <= 5000f) {
                    _deviceLat.value = loc.latitude
                    _deviceLng.value = loc.longitude
                    _deviceAccuracy.value = loc.accuracy
                    _locationUpdatedAt.value = loc.timestampMillis
                    if (tokenManager.isLoggedIn()) {
                        try {
                            api.updateLocation(
                                LocationPayload(
                                    lat = loc.latitude,
                                    lng = loc.longitude,
                                    accuracy = loc.accuracy,
                                    timestamp = loc.timestampMillis
                                )
                            )
                            donorRepo.updateTrackingDonorLocation(loc.latitude, loc.longitude, loc.accuracy)
                            android.util.Log.d(
                                "GPS_DEBUG",
                                "Donor Live Push: lat=${loc.latitude}, lng=${loc.longitude}, accuracy=${loc.accuracy}m, ts=${loc.timestampMillis}"
                            )
                        } catch (_: Exception) {
                        }
                    }
                }
                delay(20_000L)
            }
        }
    }

    fun stopDonorLocationSharing() {
        donorLocationJob?.cancel()
        donorLocationJob = null
    }

    fun loadHomeFeed() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = requestRepo.getHomeFeed()) {
                is Resource.Success -> {
                    res.data?.let { feed ->
                        // Only hydrate from home feed if user is logged in and local profile is empty;
                        // never overwrite user-edited profile details with generic /home fallbacks.
                        if (tokenManager.isLoggedIn()) {
                            if (_userName.value.isBlank() && feed.userName.isNotBlank() && feed.userName != "User") {
                                _userName.value = feed.userName
                            }
                            if (_userArea.value.isBlank() && feed.userArea.isNotBlank() && !feed.userArea.contains("Bengaluru", ignoreCase = true)) {
                                _userArea.value = feed.userArea
                            }
                        }

                        feed.activeRequest?.let { r ->
                            _activeRequest.value = BloodRequest(
                                id = r.id,
                                recipientName = r.recipientName,
                                bloodGroup = r.bloodGroup,
                                units = r.units,
                                hospitalName = r.hospitalName,
                                neededByTime = r.neededByTime,
                                urgency = when (r.urgency.uppercase()) {
                                    "CRITICAL" -> UrgencyLevel.CRITICAL
                                    "ROUTINE" -> UrgencyLevel.ROUTINE
                                    else -> UrgencyLevel.URGENT
                                },
                                status = when (r.status.uppercase()) {
                                    "ACCEPTED" -> RequestStatus.ACCEPTED
                                    "FULFILLED" -> RequestStatus.FULFILLED
                                    "CANCELLED" -> RequestStatus.CANCELLED
                                    else -> RequestStatus.PENDING
                                },
                                alertRadiusKm = r.alertRadiusKm,
                                notifiedCount = r.notifiedCount,
                                createdAt = r.createdAt,
                                contactPhone = r.contactPhone
                            )
                        }
                    }
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message
                }
                else -> {}
            }
            _isLoading.value = false
            loadRequestStats()
            loadUserRequests()
        }
    }

    fun loadDonorDashboardRequests() {
        viewModelScope.launch {
            when (val res = requestRepo.getRequests()) {
                is Resource.Success -> {
                    val list = (res.data ?: emptyList()).map { r ->
                        BloodRequest(
                            id = r.id,
                            recipientName = r.recipientName,
                            bloodGroup = r.bloodGroup,
                            units = r.units,
                            hospitalName = r.hospitalName,
                            hospitalAddress = r.hospitalAddress,
                            neededByTime = r.neededByTime,
                            urgency = when (r.urgency.uppercase()) {
                                "CRITICAL" -> UrgencyLevel.CRITICAL
                                "ROUTINE" -> UrgencyLevel.ROUTINE
                                else -> UrgencyLevel.URGENT
                            },
                            status = when (r.status.uppercase()) {
                                "ACCEPTED" -> RequestStatus.ACCEPTED
                                "FULFILLED" -> RequestStatus.FULFILLED
                                "CANCELLED" -> RequestStatus.CANCELLED
                                else -> RequestStatus.PENDING
                            },
                            alertRadiusKm = r.alertRadiusKm,
                            notifiedCount = r.notifiedCount,
                            createdAt = r.createdAt,
                            contactPhone = r.contactPhone
                        )
                    }
                    _donorEmergencyRequests.value = list.filter { it.urgency != UrgencyLevel.ROUTINE }
                    _donorNormalRequests.value = list.filter { it.urgency == UrgencyLevel.ROUTINE }
                }
                else -> {}
            }
        }
    }

    /**
     * Finds matching registered donors from the database within the selected radius.
     * Uses recipient's fixed GPS coordinates as the center point.
     */
    fun loadDonors(
        bloodGroup: String? = null,
        radiusKm: Float? = null,
        includeCompatible: Boolean? = null,
        hospitalLat: Double? = null,
        hospitalLng: Double? = null,
        lat: Double? = null,
        lng: Double? = null,
        sort: String? = null
    ) {
        if (bloodGroup != null) _searchBloodGroup.value = bloodGroup
        if (radiusKm != null) _searchRadiusKm.value = radiusKm
        if (includeCompatible != null) _includeCompatible.value = includeCompatible
        if (sort != null) _searchSort.value = sort

        val bg = _searchBloodGroup.value
        val rad = _searchRadiusKm.value
        val compat = _includeCompatible.value
        val activeSort = _searchSort.value
        val rawLat = lat ?: hospitalLat ?: _deviceLat.value
        val rawLng = lng ?: hospitalLng ?: _deviceLng.value
        val targetLat = if (rawLat != 0.0) rawLat else null
        val targetLng = if (rawLng != 0.0) rawLng else null

        _donorSearchError.value = null
        _donorsList.value = emptyList()
        _isLoading.value = true

        viewModelScope.launch {
            when (val res = donorRepo.searchDonors(
                bloodGroup = bg,
                radiusKm = rad,
                includeCompatible = compat,
                lat = targetLat,
                lng = targetLng,
                sort = activeSort
            )) {
                is Resource.Success -> {
                    val mapped = (res.data ?: emptyList()).map { d ->
                        val liveHasDist = (targetLat != null && targetLng != null && d.lat != null && d.lng != null && (d.lat != 0.0 || d.lng != 0.0))
                        val liveDistKm = if (liveHasDist) {
                            LocationHelper.calculateHaversineKm(targetLat!!, targetLng!!, d.lat!!, d.lng!!)
                        } else {
                            d.distanceKm
                        }
                        val distMeters = (liveDistKm * 1000.0).toInt()
                        android.util.Log.d(
                            "GPS_DEBUG",
                            "Recipient=(lat=$targetLat, lng=$targetLng, acc=${_deviceAccuracy.value}m, ts=${_locationUpdatedAt.value}) | " +
                                "Donor(id=${d.id}, lat=${d.lat}, lng=${d.lng}, acc=${d.accuracy}, ts=${d.locationUpdatedAt}, stale=${d.isLocationStale}) | " +
                                "Dist=${distMeters}m / ${"%.3f".format(liveDistKm)}km"
                        )
                        Donor(
                            id = d.id,
                            name = d.name,
                            initials = d.initials,
                            age = d.age,
                            location = d.location,
                            distanceKm = liveDistKm,
                            bloodGroup = d.bloodGroup,
                            score = d.score,
                            lastDonation = d.lastDonation,
                            phone = d.phone,
                            bio = d.bio,
                            isAvailable = d.isAvailable,
                            daysRested = d.daysRested,
                            lat = d.lat,
                            lng = d.lng,
                            isExactMatch = d.isExactMatch,
                            matchType = d.matchType,
                            hasDistance = liveHasDist || d.hasDistance,
                            area = d.area,
                            city = d.city,
                            availabilityStatus = d.availabilityStatus,
                            locationUpdatedAt = d.locationUpdatedAt,
                            canContact = d.canContact ?: d.phone.isNotBlank(),
                            accuracy = d.accuracy,
                            isLocationStale = d.isLocationStale,
                            isLive = d.isLive
                        )
                    }
                    _donorsList.value = if (activeSort == "nearest") {
                        mapped.sortedBy { if (it.hasDistance) it.distanceKm else Double.MAX_VALUE }
                    } else {
                        mapped
                    }

                    if (targetLat != null && targetLng != null && _notificationsEnabled.value && tokenManager.isLoggedIn()) {
                        try {
                            val nRes = api.checkNearbyDonorNotifications(
                                NearbyCheckRequest(
                                    lat = targetLat,
                                    lng = targetLng,
                                    bloodGroup = bg,
                                    radiusKm = rad
                                )
                            )
                            val newNotifs = nRes.body()?.data?.newNotifications ?: emptyList()
                            newNotifs.forEach { n ->
                                com.example.blooddonorfinder3.geofence.GeofenceBroadcastReceiver.pushNearbyDonorNotification(
                                    getApplication(),
                                    n.title,
                                    n.message,
                                    n.donorId
                                )
                            }
                            if (newNotifs.isNotEmpty()) {
                                loadNotifications()
                            }
                        } catch (_: Exception) {
                        }
                    }
                }
                is Resource.Error -> {
                    _donorsList.value = emptyList()
                    _donorSearchError.value = res.message ?: "Unable to fetch donors."
                    _statusMessage.value = res.message
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun loadFacilities(lat: Double? = null, lng: Double? = null, query: String? = null, category: String? = null) {
        viewModelScope.launch {
            val effLat = lat ?: _deviceLat.value
            val effLng = lng ?: _deviceLng.value
            when (val res = facilityRepo.getFacilities(lat = effLat, lng = effLng, query = query, category = category)) {
                is Resource.Success -> {
                    _hospitalList.value = (res.data ?: emptyList()).map { h ->
                        HospitalFacility(
                            id = h.id,
                            name = h.name,
                            distanceKm = h.distanceKm,
                            type = h.type,
                            openHours = h.openHours,
                            phone = h.phone,
                            address = h.address ?: "Chennai, Tamil Nadu",
                            lat = h.lat,
                            lng = h.lng,
                            category = h.category
                        )
                    }
                }
                else -> {}
            }
        }
    }

    /**
     * Loads matches for blood request with distance calculated from recipient's coordinates.
     */
    fun loadRequestMatches(requestId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = requestRepo.getRequestMatches(requestId)) {
                is Resource.Success -> {
                    res.data?.let { data ->
                        _matchedDonors.value = data.matches
                        _activeRadiusKm.value = data.request.alertRadiusKm.toFloat()
                        val sel = data.matches.find { it.status == "SELECTED" }
                        if (sel != null) {
                            _selectedDonorId.value = sel.donorId
                            _selectedDonor.value = sel
                        }
                    }
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message
                }
                else -> {}
            }
            _isLoading.value = false
            loadRequestStats()
            loadUserRequests()
        }
    }

    /**
     * Updates radius range selector in 10 km steps (10 km, 20 km, 30 km, 40 km, 50 km, etc.)
     * Recipient location remains the fixed center point.
     */
    fun setTrackingRadius(radiusKm: Float, centerLat: Double? = null, centerLng: Double? = null) {
        val safeRadius = if (radiusKm < 10f) 10f else radiusKm
        _activeRadiusKm.value = safeRadius
        _searchRadiusKm.value = safeRadius
        val reqId = _activeRequestId.value ?: _activeRequest.value?.id
        if (!reqId.isNullOrBlank()) {
            viewModelScope.launch {
                requestRepo.expandRadius(reqId, safeRadius)
                loadRequestMatches(reqId)
            }
        }
        val effLat = centerLat ?: _activeRequest.value?.lat?.takeIf { it > 0.0 } ?: _deviceLat.value
        val effLng = centerLng ?: _activeRequest.value?.lng?.takeIf { it > 0.0 } ?: _deviceLng.value
        val reqBg = _activeRequest.value?.bloodGroup ?: _searchBloodGroup.value
        loadDonors(bloodGroup = reqBg, radiusKm = safeRadius, lat = effLat, lng = effLng)
    }

    /**
     * Starts tracking session for the selected donor only.
     * Requests donor's explicit permission.
     */
    fun requestDonorTracking(
        donorId: Int,
        requestId: String? = null,
        onSuccess: (TrackingSessionDto) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val effReqId = requestId ?: _activeRequestId.value ?: _activeRequest.value?.id
            when (val res = donorRepo.requestTracking(donorId, effReqId)) {
                is Resource.Success -> {
                    res.data?.let { session ->
                        _trackingSession.value = session
                        _isTrackingActive.value = session.isLiveTrackingActive
                        startTrackingPolling(session.sessionId)
                        onSuccess(session)
                    }
                }
                is Resource.Error -> {
                    onError(res.message ?: "Failed to initiate tracking request")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    /**
     * Polls active tracking session every 3 seconds for live GPS updates from donor.
     */
    fun startTrackingPolling(sessionId: Int) {
        trackingPollJob?.cancel()
        trackingPollJob = viewModelScope.launch {
            while (isActive) {
                when (val res = donorRepo.getTrackingSession(sessionId)) {
                    is Resource.Success -> {
                        res.data?.let { updated ->
                            _trackingSession.value = updated
                            _isTrackingActive.value = updated.isLiveTrackingActive
                            if (updated.status == "STOPPED" || updated.status == "REJECTED") {
                                _isTrackingActive.value = false
                                return@launch
                            }
                        }
                    }
                    else -> {}
                }
                delay(3000)
            }
        }
    }

    /**
     * Explicitly stops live tracking session.
     */
    fun stopDonorTracking(
        sessionId: Int? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val targetId = sessionId ?: _trackingSession.value?.sessionId
            if (targetId != null) {
                donorRepo.stopTracking(targetId)
            }
            trackingPollJob?.cancel()
            trackingPollJob = null
            _isTrackingActive.value = false
            _trackingSession.value = _trackingSession.value?.copy(status = "STOPPED", isLiveTrackingActive = false)
            onSuccess()
        }
    }

    /**
     * Donor responds to incoming tracking request.
     */
    fun respondToTrackingRequest(
        sessionId: Int,
        accept: Boolean,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            when (val res = donorRepo.respondTracking(sessionId, accept)) {
                is Resource.Success -> {
                    res.data?.let { s ->
                        _trackingSession.value = s
                        _isTrackingActive.value = s.isLiveTrackingActive
                        if (accept && _deviceLat.value != 0.0 && _deviceLng.value != 0.0) {
                            donorRepo.updateTrackingDonorLocation(_deviceLat.value, _deviceLng.value, _deviceAccuracy.value)
                        }
                    }
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message ?: "Failed to respond to tracking request")
                }
                else -> {}
            }
        }
    }

    /**
     * Checks if there is an active tracking session.
     */
    fun checkActiveTrackingSession(requestId: String? = null, donorId: Int? = null) {
        viewModelScope.launch {
            val effReqId = requestId ?: _activeRequestId.value ?: _activeRequest.value?.id
            when (val res = donorRepo.getActiveTrackingSession(effReqId, donorId)) {
                is Resource.Success -> {
                    res.data?.let { session ->
                        _trackingSession.value = session
                        _isTrackingActive.value = session.isLiveTrackingActive
                        if (session.status == "ACTIVE" || session.status == "REQUESTED") {
                            startTrackingPolling(session.sessionId)
                        }
                    }
                }
                else -> {}
            }
        }
    }

    fun selectDonor(requestId: String, donorId: Int, onSuccess: () -> Unit, onError: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = requestRepo.selectDonor(requestId, donorId)) {
                is Resource.Success -> {
                    _selectedDonorId.value = donorId
                    _selectedDonor.value = _matchedDonors.value.find { it.donorId == donorId }
                    _activeRequest.value = _activeRequest.value?.copy(status = RequestStatus.ACCEPTED)
                    loadRequestMatches(requestId)
                    onSuccess()
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message
                    onError?.invoke(res.message ?: "Could not select donor")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun updateTransitProgress(requestId: String, status: String, onSuccess: () -> Unit = {}, onError: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = requestRepo.updateTransitStatus(requestId, status)) {
                is Resource.Success -> {
                    loadRequestMatches(requestId)
                    onSuccess()
                }
                is Resource.Error -> {
                    onError?.invoke(res.message ?: "Failed to update transit status")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun expandSearchRadius(requestId: String, onSuccess: (Float) -> Unit, onError: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            val cur = _activeRadiusKm.value
            val nextRadius = if (cur < 10f) 10f else cur + 10f
            when (val res = requestRepo.expandRadius(requestId, nextRadius)) {
                is Resource.Success -> {
                    _activeRadiusKm.value = nextRadius
                    loadRequestMatches(requestId)
                    onSuccess(nextRadius)
                }
                is Resource.Error -> {
                    onError?.invoke(res.message ?: "Failed to expand search radius")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun submitRequest(
        bloodGroup: String,
        units: Int,
        hospitalName: String,
        hospitalAddress: String,
        hospitalLat: Double,
        hospitalLng: Double,
        patientName: String,
        neededBy: String,
        isEmergency: Boolean,
        urgency: String,
        contactPhone: String,
        radiusKm: Float,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val payload = CreateBloodRequestPayload(
                bloodGroup = bloodGroup,
                units = units,
                hospitalName = hospitalName,
                hospitalAddress = hospitalAddress,
                lat = hospitalLat,
                lng = hospitalLng,
                patientName = patientName,
                neededBy = neededBy,
                requestType = if (isEmergency) "EMERGENCY" else "ROUTINE",
                urgency = urgency,
                contactPhone = contactPhone,
                alertRadiusKm = radiusKm
            )
            when (val res = requestRepo.createRequest(payload)) {
                is Resource.Success -> {
                    res.data?.let { r ->
                        _activeRequestId.value = r.id
                        _activeRequest.value = BloodRequest(
                            id = r.id,
                            recipientName = r.recipientName,
                            bloodGroup = r.bloodGroup,
                            units = r.units,
                            hospitalName = r.hospitalName,
                            hospitalAddress = r.hospitalAddress ?: hospitalAddress,
                            neededByTime = r.neededByTime,
                            urgency = if (urgency == "CRITICAL") UrgencyLevel.CRITICAL else if (urgency == "ROUTINE") UrgencyLevel.ROUTINE else UrgencyLevel.URGENT,
                            status = RequestStatus.PENDING,
                            alertRadiusKm = r.alertRadiusKm,
                            notifiedCount = r.notifiedCount,
                            createdAt = r.createdAt,
                            contactPhone = r.contactPhone,
                            lat = hospitalLat,
                            lng = hospitalLng
                        )
                        loadDonors(bloodGroup = bloodGroup, radiusKm = radiusKm, lat = hospitalLat, lng = hospitalLng)
                        loadRequestStats()
                        loadUserRequests()
                        onSuccess(r.id)
                    }
                }
                is Resource.Error -> {
                    onError(res.message ?: "Failed to create blood request")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun submitEmergencyRequest(
        bloodGroup: String,
        units: Int,
        hospitalName: String,
        neededBy: String,
        urgency: String,
        phone: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val payload = CreateBloodRequestPayload(
                bloodGroup = bloodGroup,
                units = units,
                hospitalName = hospitalName,
                hospitalAddress = _deviceAddress.value,
                lat = _deviceLat.value,
                lng = _deviceLng.value,
                neededBy = neededBy,
                urgency = urgency,
                contactPhone = phone,
                alertRadiusKm = _activeRadiusKm.value
            )
            when (val res = requestRepo.createRequest(payload)) {
                is Resource.Success -> {
                    res.data?.let { r ->
                        _activeRequestId.value = r.id
                        _activeRequest.value = BloodRequest(
                            id = r.id,
                            recipientName = r.recipientName,
                            bloodGroup = r.bloodGroup,
                            units = r.units,
                            hospitalName = r.hospitalName,
                            hospitalAddress = r.hospitalAddress ?: _deviceAddress.value,
                            neededByTime = r.neededByTime,
                            urgency = UrgencyLevel.URGENT,
                            status = RequestStatus.PENDING,
                            alertRadiusKm = r.alertRadiusKm,
                            notifiedCount = r.notifiedCount,
                            createdAt = r.createdAt,
                            contactPhone = r.contactPhone,
                            lat = _deviceLat.value,
                            lng = _deviceLng.value
                        )
                        loadRequestStats()
                        loadUserRequests()
                        onSuccess(r.id)
                    }
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message ?: "Failed to create emergency request"
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun loadNotifications() {
        viewModelScope.launch {
            when (val res = notifRepo.getNotifications()) {
                is Resource.Success -> {
                    _notificationsList.value = (res.data ?: emptyList()).map { n ->
                        NotificationItem(
                            id = n.id,
                            title = n.title,
                            message = n.message,
                            time = n.time,
                            isRead = n.isRead,
                            iconType = n.iconType
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun loadDonationHistory() {
        viewModelScope.launch {
            when (val res = facilityRepo.getDonationHistory()) {
                is Resource.Success -> {
                    _donationHistory.value = (res.data ?: emptyList()).map { d ->
                        DonationRecord(
                            id = d.id,
                            date = d.date,
                            facilityName = d.facilityName,
                            type = d.type,
                            units = d.units,
                            sourceTag = d.sourceTag
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun loadEligibility() {
        viewModelScope.launch {
            _isEligibilityLoading.value = true
            try {
                val response = api.getEligibility()
                if (response.isSuccessful && response.body()?.success == true) {
                    _eligibilityState.value = response.body()?.data
                }
            } catch (_: Exception) {
            } finally {
                _isEligibilityLoading.value = false
            }
        }
    }

    fun submitEligibilityCheck(
        payload: EligibilityCheckRequestDto,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isEligibilityLoading.value = true
            try {
                val response = api.checkEligibility(payload)
                if (response.isSuccessful && response.body()?.success == true) {
                    _eligibilityState.value = response.body()?.data
                    onSuccess()
                } else {
                    onError(response.body()?.message ?: "Failed to save self-assessment")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Network error while saving self-assessment")
            } finally {
                _isEligibilityLoading.value = false
            }
        }
    }

    fun switchRole(newRole: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _userRole.value = newRole
            tokenManager.setUserRole(newRole)
            if (!newRole.equals("Donor", ignoreCase = true)) {
                stopDonorLocationSharing()
            }
            authRepo.updateRole(newRole)
            onSuccess()
        }
    }

    fun loginWithEmail(name: String = "", email: String, pass: String, role: String = "Recipient", onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = authRepo.loginWithEmail(email, pass)) {
                is Resource.Success -> {
                    res.data?.user?.let { u -> applyUserProfile(u) }
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message ?: "Login failed")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun registerWithEmail(name: String, email: String, pass: String, role: String = "Recipient", onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = authRepo.registerWithEmail(name, email, pass, role)) {
                is Resource.Success -> {
                    res.data?.user?.let { u -> applyUserProfile(u) }
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message ?: "Registration failed")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun sendOtp(phone: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _userPhone.value = phone
            when (val res = authRepo.sendOtp(phone)) {
                is Resource.Success -> {
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message ?: "Failed to send OTP")
                }
                else -> {
                    onSuccess()
                }
            }
            _isLoading.value = false
        }
    }

    fun loginWithOtp(phone: String, code: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = authRepo.verifyOtp(phone, code)) {
                is Resource.Success -> {
                    res.data?.user?.let { u -> applyUserProfile(u) }
                    geofenceManager.refreshGeofences()
                    LocationUpdateWorker.schedulePeriodic(getApplication())
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message ?: "Invalid code")
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun createProfile(
        name: String,
        phone: String = "",
        age: Int,
        gender: String,
        group: String,
        area: String,
        role: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val cleanPhone = phone.trim().ifBlank { _userPhone.value.trim() }.ifBlank { null }
            val req = RegisterProfileRequest(
                fullName = name,
                phone = cleanPhone,
                age = age,
                gender = gender,
                bloodGroup = group,
                areaName = area,
                currentRole = role
            )
            when (val res = authRepo.registerProfile(req)) {
                is Resource.Success -> {
                    _userName.value = name
                    if (!cleanPhone.isNullOrBlank()) _userPhone.value = cleanPhone
                    _userBloodGroup.value = group
                    _userArea.value = area
                    _userRole.value = role
                    tokenManager.updateProfile(
                        name = name,
                        phone = cleanPhone,
                        role = role,
                        bloodGroup = group,
                        area = area
                    )
                    if (_deviceLat.value != 0.0 && _deviceLng.value != 0.0) {
                        try {
                            api.updateLocation(LocationPayload(_deviceLat.value, _deviceLng.value, null))
                        } catch (_: Exception) {
                        }
                    }
                    loadDonors()
                    onSuccess()
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message
                    onSuccess()
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun updateSearchGroup(group: String) {
        _searchBloodGroup.value = group
        loadDonors()
    }

    fun updateSearchRadius(radius: Float) {
        _searchRadiusKm.value = radius
        loadDonors()
    }

    fun updateIncludeCompatible(include: Boolean) {
        _includeCompatible.value = include
        loadDonors()
    }

    fun toggleDonorAvailable(available: Boolean) {
        _isDonorAvailable.value = available
        if (!available) {
            stopDonorLocationSharing()
        }
        viewModelScope.launch {
            donorRepo.setAvailability(available)
            if (available) {
                try {
                    api.toggleLocationSharing(mapOf("enabled" to true))
                } catch (_: Exception) {
                }
            }
        }
    }

    fun updateRole(role: String) {
        _userRole.value = role
        tokenManager.setUserRole(role)
        viewModelScope.launch {
            try {
                api.updateRole(mapOf("current_role" to role))
            } catch (_: Exception) {
            }
        }
    }

    fun updateProfile(
        name: String,
        group: String,
        area: String,
        phone: String,
        age: Int? = null,
        gender: String? = null,
        dateOfBirth: String? = null
    ) {
        viewModelScope.launch {
            isProfileUpdating = true
            try {
                val res = api.updateProfile(
                    UpdateProfileRequest(
                        fullName = name.trim().ifBlank { null },
                        phone = phone.trim().ifBlank { null },
                        bloodGroup = group.trim().ifBlank { null },
                        age = age?.takeIf { it > 0 },
                        dateOfBirth = dateOfBirth?.trim()?.ifBlank { null },
                        gender = gender?.trim()?.ifBlank { null },
                        areaName = area.trim().ifBlank { null },
                        currentRole = _userRole.value
                    )
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    res.body()?.data?.let { u -> applyUserProfile(u) }
                    _statusMessage.value = "Profile saved"
                    loadDonors()
                } else {
                    val errBody = res.errorBody()?.string()
                    val serverMsg = try {
                        if (!errBody.isNullOrBlank()) org.json.JSONObject(errBody).optString("message") else null
                    } catch (_: Exception) { null }
                    _statusMessage.value = serverMsg?.takeIf { it.isNotBlank() }
                        ?: res.body()?.message
                        ?: "Failed to save profile to server"
                }
            } catch (e: Exception) {
                _statusMessage.value = "Network error saving profile"
            } finally {
                isProfileUpdating = false
            }
        }
    }

    fun respondToRequest(requestId: String, action: String) {
        viewModelScope.launch {
            _statusMessage.value = null
            val res = requestRepo.respondToRequest(requestId, action)
            if (res is Error) {
                _statusMessage.value = res.message
            } else {
                _statusMessage.value = if (action == "accept") {
                    "Request accepted! Recipient notified."
                } else {
                    "Request declined."
                }
                loadRequestStats()
                loadUserRequests()
            }
        }
    }

    fun acceptRequest() {
        val cur = _activeRequest.value ?: return
        _activeRequest.value = cur.copy(status = RequestStatus.ACCEPTED)
        viewModelScope.launch {
            requestRepo.respondToRequest(cur.id, "accept")
            loadRequestStats()
            loadUserRequests()
        }
    }

    fun logout(onComplete: () -> Unit) {
        stopDonorLocationSharing()
        authRepo.logout()
        geofenceManager.removeAllGeofences()
        _userName.value = ""
        _userPhone.value = ""
        _userBloodGroup.value = "O+"
        _userArea.value = ""
        _userRole.value = "Recipient"
        _userAge.value = 0
        _userGender.value = ""
        _userRequests.value = emptyList()
        _activeRequest.value = null
        _donorsList.value = emptyList()
        _requestStats.value = RequestStatsDto(0, 0, 0, false, 0)
        onComplete()
    }

    // Real Database Request Statistics & Recipient Requests
    private val _requestStats = MutableStateFlow(RequestStatsDto(0, 0, 0, false, 0))
    val requestStats: StateFlow<RequestStatsDto> = _requestStats.asStateFlow()

    private val _userRequests = MutableStateFlow<List<BloodRequest>>(emptyList())
    val userRequests: StateFlow<List<BloodRequest>> = _userRequests.asStateFlow()

    private val _isUserRequestsLoading = MutableStateFlow(false)
    val isUserRequestsLoading: StateFlow<Boolean> = _isUserRequestsLoading.asStateFlow()

    private val _cancellingRequestId = MutableStateFlow<String?>(null)
    val cancellingRequestId: StateFlow<String?> = _cancellingRequestId.asStateFlow()

    fun loadRequestStats() {
        viewModelScope.launch {
            when (val res = requestRepo.getRequestStats()) {
                is Resource.Success -> {
                    _requestStats.value = res.data ?: RequestStatsDto(0, 0, 0, false, 0)
                }
                else -> {}
            }
        }
    }

    fun loadUserRequests(status: String? = null) {
        viewModelScope.launch {
            _isUserRequestsLoading.value = true
            when (val res = requestRepo.getRequestsWithStats(status = status)) {
                is Resource.Success -> {
                    val body = res.data
                    val list = (body?.requests ?: emptyList()).map { r ->
                        BloodRequest(
                            id = r.id,
                            recipientName = r.recipientName,
                            bloodGroup = r.bloodGroup,
                            units = r.units,
                            hospitalName = r.hospitalName,
                            hospitalAddress = r.hospitalAddress,
                            neededByTime = r.neededByTime,
                            urgency = when (r.urgency.uppercase()) {
                                "CRITICAL" -> UrgencyLevel.CRITICAL
                                "ROUTINE" -> UrgencyLevel.ROUTINE
                                else -> UrgencyLevel.URGENT
                            },
                            status = when (r.status.uppercase()) {
                                "ACCEPTED", "DONOR_SELECTED", "TRAVELLING", "REACHED_HOSPITAL", "DONOR_REACHED", "SCREENING", "AWAITING_RECIPIENT_CONFIRMATION" -> RequestStatus.ACCEPTED
                                "FULFILLED" -> RequestStatus.FULFILLED
                                "CANCELLED" -> RequestStatus.CANCELLED
                                else -> RequestStatus.PENDING
                            },
                            alertRadiusKm = r.alertRadiusKm,
                            notifiedCount = r.notifiedCount,
                            createdAt = r.createdAt,
                            contactPhone = r.contactPhone,
                            rawStatus = r.status.uppercase(),
                            acceptedDonorId = r.acceptedDonorId,
                            acceptedDonorName = r.acceptedDonorName,
                            donorArrivedAt = r.donorArrivedAt,
                            donationCompletedAt = r.donationCompletedAt,
                            donationId = r.donationId,
                            donationCode = r.donationCode,
                            hasFeedback = r.hasFeedback,
                            feedbackRating = r.feedbackRating,
                            feedbackSentiment = r.feedbackSentiment,
                            feedbackComment = r.feedbackComment
                        )
                    }
                    _userRequests.value = list
                    if (body?.stats != null) {
                        _requestStats.value = body.stats
                    }
                }
                else -> {}
            }
            _isUserRequestsLoading.value = false
        }
    }

    fun cancelRequest(requestId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _cancellingRequestId.value = requestId
            when (val res = requestRepo.cancelRequest(requestId)) {
                is Resource.Success -> {
                    _userRequests.value = _userRequests.value.map {
                        if (it.id == requestId) it.copy(status = RequestStatus.CANCELLED) else it
                    }
                    if (_activeRequest.value?.id == requestId) {
                        _activeRequest.value = null
                    }
                    _statusMessage.value = "Blood request cancelled."
                    loadRequestStats()
                    loadUserRequests()
                    onSuccess()
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message ?: "Unable to cancel blood request."
                }
                else -> {}
            }
            _cancellingRequestId.value = null
        }
    }

    fun fulfillRequest(requestId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            when (val res = requestRepo.fulfillRequest(requestId)) {
                is Resource.Success -> {
                    _userRequests.value = _userRequests.value.map {
                        if (it.id == requestId) it.copy(status = RequestStatus.FULFILLED) else it
                    }
                    if (_activeRequest.value?.id == requestId) {
                        _activeRequest.value = _activeRequest.value?.copy(status = RequestStatus.FULFILLED)
                    }
                    loadRequestStats()
                    loadUserRequests()
                    onSuccess()
                }
                is Resource.Error -> {
                    _statusMessage.value = res.message
                }
                else -> {}
            }
        }
    }

    fun loadDonationAndFeedbackStats() {
        viewModelScope.launch {
            try {
                val donResp = api.getDonations()
                if (donResp.isSuccessful && donResp.body()?.success == true) {
                    _donationStats.value = donResp.body()?.data
                }
            } catch (_: Exception) {}
            try {
                val fbResp = api.getMyFeedback()
                if (fbResp.isSuccessful && fbResp.body()?.success == true) {
                    _myFeedbackStats.value = fbResp.body()?.data
                }
            } catch (_: Exception) {}
        }
    }

    fun donorReached(requestId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val resp = api.donorReached(requestId)
                if (resp.isSuccessful && resp.body()?.success == true) {
                    _statusMessage.value = resp.body()?.message ?: "Arrival recorded. Recipient notified."
                    loadUserRequests()
                    loadRequestStats()
                    loadNotifications()
                    onSuccess()
                } else {
                    _statusMessage.value = "Unable to mark arrival."
                }
            } catch (e: Exception) {
                _statusMessage.value = e.message ?: "Network error"
            }
        }
    }

    fun donorComplete(requestId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val resp = api.donorComplete(requestId)
                if (resp.isSuccessful && resp.body()?.success == true) {
                    _statusMessage.value = resp.body()?.message ?: "Donation marked complete. Awaiting recipient confirmation."
                    loadUserRequests()
                    loadRequestStats()
                    loadNotifications()
                    onSuccess()
                } else {
                    _statusMessage.value = "Unable to complete donation."
                }
            } catch (e: Exception) {
                _statusMessage.value = e.message ?: "Network error"
            }
        }
    }

    fun recipientConfirmDonation(requestId: String, action: String, reason: String? = null, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val resp = api.recipientConfirm(requestId, RecipientConfirmRequest(action = action, reason = reason))
                if (resp.isSuccessful && resp.body()?.success == true) {
                    _statusMessage.value = resp.body()?.message ?: "Updated donation confirmation."
                    loadUserRequests()
                    loadRequestStats()
                    loadDonationHistory()
                    loadDonationAndFeedbackStats()
                    onSuccess()
                } else {
                    _statusMessage.value = "Unable to update confirmation."
                }
            } catch (e: Exception) {
                _statusMessage.value = e.message ?: "Network error"
            }
        }
    }

    fun submitDonationFeedback(donationRef: String, rating: Int, comment: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val resp = api.submitFeedback(donationRef, SubmitFeedbackRequest(rating = rating, comment = comment))
                if (resp.isSuccessful && resp.body()?.success == true) {
                    _statusMessage.value = resp.body()?.message ?: "Feedback submitted!"
                    loadUserRequests()
                    loadDonationAndFeedbackStats()
                    onSuccess()
                } else {
                    _statusMessage.value = "Unable to submit feedback."
                }
            } catch (e: Exception) {
                _statusMessage.value = e.message ?: "Network error"
            }
        }
    }

    // AI Blood Guide Assistant State
    private val welcomeAiMessage = AiChatMessage(
        sender = AiSender.ASSISTANT,
        text = "Hello! I am your AI Blood Guide assistant. Ask me anything about blood groups, donation eligibility, or transfusion safety.",
        disclaimer = "⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108."
    )

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(listOf(welcomeAiMessage))
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    private val _isAiHistoryLoading = MutableStateFlow(false)
    val isAiHistoryLoading: StateFlow<Boolean> = _isAiHistoryLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _aiSessions = MutableStateFlow<List<AiConversationSession>>(emptyList())
    val aiSessions: StateFlow<List<AiConversationSession>> = _aiSessions.asStateFlow()

    private val _aiConversationId = MutableStateFlow<String?>(null)
    val aiConversationId: StateFlow<String?> = _aiConversationId.asStateFlow()

    private var lastFailedQuestion: String? = null
    private var lastFailedActionWasRegenerate: Boolean = false

    fun focusDonorOnMap(donor: Donor?) {
        _selectedDonorId.value = donor?.id?.removePrefix("d")?.toIntOrNull()
    }

    fun clearAiError() {
        _aiError.value = null
    }

    fun startNewAiChat() {
        _aiConversationId.value = null
        _aiError.value = null
        lastFailedQuestion = null
        lastFailedActionWasRegenerate = false
        _aiMessages.value = listOf(welcomeAiMessage)
    }

    fun loadAiConversations() {
        if (_isAiHistoryLoading.value) return
        _isAiHistoryLoading.value = true
        viewModelScope.launch {
            val res = aiRepo.getConversations()
            _isAiHistoryLoading.value = false
            when (res) {
                is Resource.Success -> {
                    _aiSessions.value = (res.data ?: emptyList()).map { dto ->
                        AiConversationSession(
                            id = dto.id,
                            title = dto.title.ifBlank { "Blood Guide Chat" },
                            lastMessage = dto.lastMessage?.take(60) ?: "${dto.messageCount} messages",
                            timestamp = System.currentTimeMillis()
                        )
                    }
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Failed to load conversation history."
                }
                else -> {}
            }
        }
    }

    fun sendAiQuestion(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || _isAiTyping.value) return

        _aiError.value = null
        lastFailedActionWasRegenerate = false
        lastFailedQuestion = trimmed

        val userMsg = AiChatMessage(
            sender = AiSender.USER,
            text = trimmed
        )
        _aiMessages.value = _aiMessages.value + userMsg
        _isAiTyping.value = true

        viewModelScope.launch {
            val res = aiRepo.askBloodGuide(
                question = trimmed,
                recentHistory = _aiMessages.value,
                conversationId = _aiConversationId.value
            )
            _isAiTyping.value = false
            when (res) {
                is Resource.Success -> {
                    val dto = res.data
                    if (dto != null && dto.reply.isNotBlank()) {
                        if (!dto.conversationId.isNullOrBlank()) {
                            _aiConversationId.value = dto.conversationId
                        }
                        lastFailedQuestion = null
                        val assistantMsg = AiChatMessage(
                            sender = AiSender.ASSISTANT,
                            text = dto.reply,
                            disclaimer = dto.disclaimer,
                            isEmergencyAlert = dto.isEmergency,
                            suggestedFollowups = dto.suggestedFollowups,
                            sources = dto.sources
                        )
                        _aiMessages.value = _aiMessages.value + assistantMsg
                        loadAiConversations()
                    } else {
                        _aiError.value = "Received an empty response from the AI service."
                    }
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Unable to reach AI Blood Guide. Please try again."
                }
                else -> {}
            }
        }
    }

    fun retryLastAiAction() {
        if (_isAiTyping.value) return
        if (lastFailedActionWasRegenerate) {
            regenerateLastAiResponse()
            return
        }
        val questionToRetry = lastFailedQuestion
            ?: _aiMessages.value.lastOrNull { it.sender == AiSender.USER }?.text
            ?: return

        _aiError.value = null
        _isAiTyping.value = true
        viewModelScope.launch {
            val res = aiRepo.askBloodGuide(
                question = questionToRetry,
                recentHistory = _aiMessages.value,
                conversationId = _aiConversationId.value
            )
            _isAiTyping.value = false
            when (res) {
                is Resource.Success -> {
                    val dto = res.data
                    if (dto != null && dto.reply.isNotBlank()) {
                        if (!dto.conversationId.isNullOrBlank()) {
                            _aiConversationId.value = dto.conversationId
                        }
                        lastFailedQuestion = null
                        val assistantMsg = AiChatMessage(
                            sender = AiSender.ASSISTANT,
                            text = dto.reply,
                            disclaimer = dto.disclaimer,
                            isEmergencyAlert = dto.isEmergency,
                            suggestedFollowups = dto.suggestedFollowups,
                            sources = dto.sources
                        )
                        _aiMessages.value = _aiMessages.value + assistantMsg
                        loadAiConversations()
                    } else {
                        _aiError.value = "Received an empty response from the AI service."
                    }
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Retry failed. Please check your connection."
                }
                else -> {}
            }
        }
    }

    fun regenerateLastAiResponse() {
        if (_isAiTyping.value) return
        val convId = _aiConversationId.value
        if (convId.isNullOrBlank()) {
            _aiError.value = "No active conversation to regenerate."
            return
        }

        _aiError.value = null
        lastFailedActionWasRegenerate = true
        _isAiTyping.value = true

        viewModelScope.launch {
            val res = aiRepo.regenerateResponse(convId)
            _isAiTyping.value = false
            when (res) {
                is Resource.Success -> {
                    val dto = res.data
                    if (dto != null && dto.reply.isNotBlank()) {
                        lastFailedActionWasRegenerate = false
                        val current = _aiMessages.value
                        val trimmedList = if (current.lastOrNull()?.sender == AiSender.ASSISTANT) {
                            current.dropLast(1)
                        } else {
                            current
                        }
                        val assistantMsg = AiChatMessage(
                            sender = AiSender.ASSISTANT,
                            text = dto.reply,
                            disclaimer = dto.disclaimer,
                            isEmergencyAlert = dto.isEmergency,
                            suggestedFollowups = dto.suggestedFollowups,
                            sources = dto.sources
                        )
                        _aiMessages.value = trimmedList + assistantMsg
                        loadAiConversations()
                    } else {
                        _aiError.value = "Received an empty response while regenerating."
                    }
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Failed to regenerate response."
                }
                else -> {}
            }
        }
    }

    fun clearCurrentAiConversation() {
        if (_isAiTyping.value) return
        val convId = _aiConversationId.value
        if (convId.isNullOrBlank()) {
            _aiError.value = null
            _aiMessages.value = listOf(welcomeAiMessage)
            return
        }

        _aiError.value = null
        viewModelScope.launch {
            when (val res = aiRepo.clearConversation(convId)) {
                is Resource.Success -> {
                    lastFailedQuestion = null
                    lastFailedActionWasRegenerate = false
                    _aiMessages.value = listOf(welcomeAiMessage)
                    loadAiConversations()
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Failed to clear conversation."
                }
                else -> {}
            }
        }
    }

    fun loadAiSession(session: AiConversationSession) {
        _aiError.value = null
        lastFailedQuestion = null
        lastFailedActionWasRegenerate = false
        _aiConversationId.value = session.id
        _isAiTyping.value = true

        viewModelScope.launch {
            val res = aiRepo.getConversationDetails(session.id)
            _isAiTyping.value = false
            when (res) {
                is Resource.Success -> {
                    val detail = res.data
                    val loaded = detail?.messages?.map { m ->
                        AiChatMessage(
                            id = m.id,
                            sender = if (m.role == "user") AiSender.USER else AiSender.ASSISTANT,
                            text = m.content,
                            disclaimer = m.disclaimer?.takeIf { it.isNotBlank() },
                            isEmergencyAlert = m.isEmergency,
                            suggestedFollowups = m.suggestedFollowups,
                            sources = m.sources
                        )
                    }.orEmpty()
                    _aiMessages.value = if (loaded.isEmpty()) listOf(welcomeAiMessage) else loaded
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Failed to load conversation."
                }
                else -> {}
            }
        }
    }

    fun deleteAiSession(sessionId: String) {
        _aiError.value = null
        viewModelScope.launch {
            when (val res = aiRepo.deleteConversation(sessionId)) {
                is Resource.Success -> {
                    _aiSessions.value = _aiSessions.value.filter { it.id != sessionId }
                    if (_aiConversationId.value == sessionId) {
                        startNewAiChat()
                    }
                }
                is Resource.Error -> {
                    _aiError.value = res.message ?: "Failed to delete conversation."
                }
                else -> {}
            }
        }
    }
}