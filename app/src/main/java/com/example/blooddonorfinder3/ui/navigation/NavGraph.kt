package com.example.blooddonorfinder3.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blooddonorfinder3.model.*
import com.example.blooddonorfinder3.ui.screens.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun AppNavGraph(
    viewModel: AppViewModel,
    navController: NavHostController = rememberNavController(),
    initialNavRoute: String? = null,
    initialFocusDonorId: Int = 0
) {
    LaunchedEffect(initialNavRoute, initialFocusDonorId) {
        if (initialNavRoute == "donor_map_view" && viewModel.authRepo.isLoggedIn()) {
            if (initialFocusDonorId > 0) {
                viewModel.setSelectedDonorId(initialFocusDonorId)
            }
            navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) {
                launchSingleTop = true
            }
        }
    }
    val userName by viewModel.userName.collectAsState()
    val userPhone by viewModel.userPhone.collectAsState()
    val userBloodGroup by viewModel.userBloodGroup.collectAsState()
    val userArea by viewModel.userArea.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val activeRequest by viewModel.activeRequest.collectAsState()
    val isDonorAvailable by viewModel.isDonorAvailable.collectAsState()
    val isDemoMode by viewModel.isDemoMode.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val searchBloodGroup by viewModel.searchBloodGroup.collectAsState()
    val searchRadiusKm by viewModel.searchRadiusKm.collectAsState()
    val searchSort by viewModel.searchSort.collectAsState()
    val donorSearchError by viewModel.donorSearchError.collectAsState()
    val locationError by viewModel.locationError.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val donors by viewModel.donorsFlow.collectAsState()
    val selectedProfileDonor by viewModel.selectedProfileDonor.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearStatusMessage()
        }
    }

    var selectedRoleChoice by remember { mutableStateOf("Recipient") }

    // No hardcoded fallback donor — real data only
    val topDonor: Donor? = donors.firstOrNull()
    val activeProfileDonor: Donor? = selectedProfileDonor ?: topDonor

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH
    ) {
        // 01 Splash
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onNavigateNext = {
                    if (viewModel.authRepo.isLoggedIn()) {
                        navController.navigate(ScreenRoutes.HOME) {
                            popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                        }
                    } else {
                        navController.navigate(ScreenRoutes.ROLE_SELECTION) {
                            popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                        }
                    }
                }
            )
        }

        // 01b Welcome Role Selection
        composable(ScreenRoutes.ROLE_SELECTION) {
            val isAuth = viewModel.authRepo.isLoggedIn()
            val currentRole = userRole
            RoleSelectionScreen(
                isLoggedIn = isAuth,
                currentRole = currentRole,
                onSelectRole = { role ->
                    selectedRoleChoice = role
                    if (isAuth) {
                        viewModel.switchRole(role, onSuccess = {
                            navController.navigate(ScreenRoutes.HOME) {
                                popUpTo(ScreenRoutes.ROLE_SELECTION) { inclusive = true }
                            }
                        })
                    } else {
                        navController.navigate(ScreenRoutes.LOGIN)
                    }
                },
                onLoginClick = {
                    navController.navigate(ScreenRoutes.LOGIN)
                }
            )
        }

        // 02 Onboarding 1
        composable(ScreenRoutes.ONBOARDING_1) {
            Onboarding1Screen(
                onNext = { navController.navigate(ScreenRoutes.ONBOARDING_2) },
                onSkip = { navController.navigate(ScreenRoutes.ROLE_SELECTION) }
            )
        }

        // 03 Onboarding 2
        composable(ScreenRoutes.ONBOARDING_2) {
            Onboarding2Screen(
                onNext = { navController.navigate(ScreenRoutes.ONBOARDING_3) },
                onSkip = { navController.navigate(ScreenRoutes.ROLE_SELECTION) }
            )
        }

        // 04 Onboarding 3
        composable(ScreenRoutes.ONBOARDING_3) {
            Onboarding3Screen(
                onGetStarted = { navController.navigate(ScreenRoutes.ROLE_SELECTION) },
                onSkip = { navController.navigate(ScreenRoutes.ROLE_SELECTION) }
            )
        }

        // 05 Login (Name, Email ID, Password)
        composable(ScreenRoutes.LOGIN) {
            var authError by remember { mutableStateOf<String?>(null) }
            val serverIp by viewModel.serverIp.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()

            LoginScreen(
                errorMessage = authError,
                serverIp = serverIp,
                isLoading = isLoading,
                initialRole = selectedRoleChoice,
                onUpdateServerIp = { viewModel.updateServerIp(it) },
                onLogin = { email, password ->
                    authError = null
                    viewModel.loginWithEmail(
                        email = email,
                        pass = password,
                        onSuccess = {
                            authError = null
                            navController.navigate(ScreenRoutes.HOME) {
                                popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                            }
                        },
                        onError = { err ->
                            authError = err
                        }
                    )
                },
                onRegister = { name, email, password, role ->
                    authError = null
                    viewModel.registerWithEmail(
                        name = name,
                        email = email,
                        pass = password,
                        role = role,
                        onSuccess = {
                            authError = null
                            navController.navigate(ScreenRoutes.HOME) {
                                popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                            }
                        },
                        onError = { err ->
                            authError = err
                        }
                    )
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 06 OTP (Redirects to LOGIN if invoked)
        composable(ScreenRoutes.OTP) {
            LaunchedEffect(Unit) {
                navController.navigate(ScreenRoutes.LOGIN) {
                    popUpTo(ScreenRoutes.OTP) { inclusive = true }
                }
            }
        }

        // 07 Register
        composable(ScreenRoutes.REGISTER) {
            RegisterScreen(
                onRegisterComplete = { name, phone, age, gender, group, area, role ->
                    viewModel.createProfile(
                        name = name,
                        phone = phone,
                        age = age,
                        gender = gender,
                        group = group,
                        area = area,
                        role = role,
                        onSuccess = { navController.navigate(ScreenRoutes.PERMISSIONS) }
                    )
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 08 Permissions
        composable(ScreenRoutes.PERMISSIONS) {
            PermissionsScreen(
                onContinue = { navController.navigate(ScreenRoutes.HOME) },
                onNotNow = { navController.navigate(ScreenRoutes.HOME) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 09 Home
        composable(ScreenRoutes.HOME) {
            val homeCtx = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(Unit) {
                if (com.example.blooddonorfinder3.location.LocationHelper.hasLocationPermission(homeCtx)) {
                    viewModel.fetchDeviceLocation(homeCtx)
                }
            }
            HomeScreen(
                userName = userName,
                userArea = userArea,
                userRole = userRole,
                donor = topDonor,
                activeRequest = activeRequest,
                onSearchClick = { navController.navigate(ScreenRoutes.QUICK_SEARCH) },
                onEmergencyRequestClick = { navController.navigate(ScreenRoutes.EMERGENCY_FORM) },
                onFindHospitalsClick = { navController.navigate(ScreenRoutes.QUICK_SEARCH) },
                onHistoryClick = {
                    if (userRole.equals("Donor", ignoreCase = true)) {
                        navController.navigate(ScreenRoutes.DONATION_HISTORY)
                    } else {
                        navController.navigate(ScreenRoutes.ACTIVE_REQUESTS)
                    }
                },
                onAiBloodGuideClick = { navController.navigate(ScreenRoutes.AI_BLOOD_GUIDE) },
                onDashboardClick = {
                    if (userRole.equals("Donor", ignoreCase = true)) {
                        navController.navigate(ScreenRoutes.DONOR_DASHBOARD)
                    } else {
                        navController.navigate(ScreenRoutes.RECIPIENT_DASHBOARD)
                    }
                },
                onDonorClick = { selectedDonor ->
                    viewModel.selectDonorForProfile(selectedDonor)
                    navController.navigate(ScreenRoutes.DONOR_PROFILE)
                },
                onTrackRequestClick = { navController.navigate(ScreenRoutes.ACTIVE_REQUESTS) },
                onNotificationsClick = { navController.navigate(ScreenRoutes.NOTIFICATIONS) },
                onSettingsClick = {
                    navController.navigate(ScreenRoutes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 10 Quick Search
        composable(ScreenRoutes.QUICK_SEARCH) {
            QuickSearchScreen(
                initialGroup = userBloodGroup,
                initialRadius = 10f,
                initialIncludeCompatible = true,
                onFindDonorsClick = { grp, rad, compat ->
                    viewModel.loadDonors(bloodGroup = grp, radiusKm = rad, includeCompatible = compat)
                    navController.navigate(ScreenRoutes.SEARCH_RESULTS)
                },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 11 Search Results
        composable(ScreenRoutes.SEARCH_RESULTS) {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            SearchResultsScreen(
                donors = donors,
                bloodGroup = searchBloodGroup,
                radiusKm = searchRadiusKm,
                isLoading = isLoading,
                errorMessage = donorSearchError,
                locationError = locationError,
                selectedSort = searchSort,
                onSortChange = { newSort ->
                    viewModel.loadDonors(sort = newSort)
                },
                onRetry = {
                    viewModel.loadDonors()
                },
                onRefreshLocation = {
                    viewModel.fetchDeviceLocation(ctx)
                },
                onDonorClick = { selectedDonor ->
                    viewModel.selectDonorForProfile(selectedDonor)
                    navController.navigate(ScreenRoutes.DONOR_PROFILE)
                },
                onMapViewClick = {
                    viewModel.focusDonorOnMap(null)
                    navController.navigate(ScreenRoutes.DONOR_MAP_VIEW)
                },
                onDonorMapClick = { selectedDonor ->
                    viewModel.focusDonorOnMap(selectedDonor)
                    navController.navigate(ScreenRoutes.DONOR_MAP_VIEW)
                },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 12 Emergency Form
        composable(ScreenRoutes.EMERGENCY_FORM) {
            EmergencyFormScreen(
                viewModel = viewModel,
                initialIsEmergency = true,
                onFindCompatibleClick = { navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 12b Normal Blood Request Form
        composable(ScreenRoutes.NORMAL_FORM) {
            EmergencyFormScreen(
                viewModel = viewModel,
                initialIsEmergency = false,
                onFindCompatibleClick = { navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 13 AI Suggestion
        composable(ScreenRoutes.AI_SUGGESTION) {
            AiSuggestionScreen(
                topDonor = topDonor,
                donors = donors,
                onScoreBreakdownClick = {
                    if (topDonor != null) navController.navigate(ScreenRoutes.SCORE_BREAKDOWN)
                },
                onNotifyNearbyClick = { navController.navigate(ScreenRoutes.GEOFENCE_SETUP) },
                onDonorClick = { selectedDonor ->
                    viewModel.selectDonorForProfile(selectedDonor)
                    navController.navigate(ScreenRoutes.DONOR_PROFILE)
                },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 13b AI Blood Guide (Interactive Medical Assistant)
        composable(ScreenRoutes.AI_BLOOD_GUIDE) {
            AiBloodGuideScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 14 Score Breakdown
        composable(ScreenRoutes.SCORE_BREAKDOWN) {
            if (activeProfileDonor != null) {
                ScoreBreakdownScreen(
                    donor = activeProfileDonor,
                    onGotItClick = { navController.navigate(ScreenRoutes.COMPATIBILITY_CHART) },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                navController.popBackStack()
            }
        }

        // 15 Compatibility Chart
        composable(ScreenRoutes.COMPATIBILITY_CHART) {
            CompatibilityChartScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // 16 Contact Donor Sheet
        composable(ScreenRoutes.CONTACT_DONOR_SHEET) {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            if (activeProfileDonor != null) {
                ContactDonorSheetScreen(
                    donor = activeProfileDonor,
                    onCallClick = {
                        com.example.blooddonorfinder3.utils.DonorContactUtils.openDialer(ctx, activeProfileDonor.phone)
                    },
                    onMessageClick = {
                        com.example.blooddonorfinder3.utils.DonorContactUtils.openWhatsApp(ctx, activeProfileDonor.phone)
                    },
                    onSendRequestClick = { navController.navigate(ScreenRoutes.REQUEST_CONFIRMATION) },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                navController.popBackStack()
            }
        }

        // 17 Geofence Setup
        composable(ScreenRoutes.GEOFENCE_SETUP) {
            GeofenceSetupScreen(
                onNotifyClick = { navController.navigate(ScreenRoutes.REQUEST_CONFIRMATION) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 18 Request Confirmation
        composable(ScreenRoutes.REQUEST_CONFIRMATION) {
            RequestConfirmationScreen(
                request = activeRequest,
                onTrackRequestClick = { navController.navigate(ScreenRoutes.ACTIVE_REQUESTS) },
                onBackHomeClick = { navController.navigate(ScreenRoutes.HOME) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 19 Donor Alert Settings
        composable(ScreenRoutes.DONOR_ALERT_SETTINGS) {
            DonorAlertSettingsScreen(
                donorName = topDonor?.name ?: userName,
                donorBloodGroup = topDonor?.bloodGroup ?: userBloodGroup,
                onSavePreferencesClick = { navController.navigate(ScreenRoutes.DONOR_DASHBOARD) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 20 Lockscreen Notification
        composable(ScreenRoutes.LOCKSCREEN_NOTIFICATION) {
            LockscreenNotificationScreen(
                onICanDonateClick = { navController.navigate(ScreenRoutes.DONOR_RESPONSE) },
                onViewRequestClick = { navController.navigate(ScreenRoutes.DONOR_RESPONSE) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 21 Donor Response
        composable(ScreenRoutes.DONOR_RESPONSE) {
            DonorResponseScreen(
                request = activeRequest,
                donorName = userName,
                onICanDonateClick = {
                    viewModel.acceptRequest()
                    navController.navigate(ScreenRoutes.DONOR_ACCEPTED)
                },
                onNotAvailableClick = { navController.navigate(ScreenRoutes.HOME) },
                onDetailsClick = { navController.navigate(ScreenRoutes.REQUEST_TIMELINE) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 22 Active Requests
        composable(ScreenRoutes.ACTIVE_REQUESTS) {
            ActiveRequestsScreen(
                viewModel = viewModel,
                onCreateRequestClick = { navController.navigate(ScreenRoutes.EMERGENCY_FORM) },
                onRequestDetailsClick = { navController.navigate(ScreenRoutes.REQUEST_TIMELINE) },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 23 Request Timeline
        composable(ScreenRoutes.REQUEST_TIMELINE) {
            RequestTimelineScreen(
                request = activeRequest,
                viewModel = viewModel,
                onViewAcceptedDonorClick = { navController.navigate(ScreenRoutes.DONOR_ACCEPTED) },
                onNavigateToMap = { navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 24 Donor Accepted
        composable(ScreenRoutes.DONOR_ACCEPTED) {
            if (topDonor != null) {
                DonorAcceptedScreen(
                    donor = topDonor,
                    viewModel = viewModel,
                    onCallDonorClick = { navController.navigate(ScreenRoutes.CONTACT_DONOR_SHEET) },
                    onOpenTimelineClick = { navController.navigate(ScreenRoutes.REQUEST_TIMELINE) },
                    onBackClick = { navController.popBackStack() },
                    onNavigateBottom = { route -> navController.navigate(route) }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        // 25 Donor Map View
        composable(ScreenRoutes.DONOR_MAP_VIEW) {
            DonorMapViewScreen(
                donor = topDonor,
                viewModel = viewModel,
                onViewProfileClick = { navController.navigate(ScreenRoutes.DONOR_PROFILE) },
                onNavigateToTimeline = { navController.navigate(ScreenRoutes.REQUEST_TIMELINE) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 26 Donor Profile
        composable(ScreenRoutes.DONOR_PROFILE) {
            if (activeProfileDonor != null) {
                DonorProfileScreen(
                    donor = activeProfileDonor,
                    onContactDonorClick = { navController.navigate(ScreenRoutes.CONTACT_DONOR_SHEET) },
                    onBackClick = { navController.popBackStack() },
                    onNavigateBottom = { route -> navController.navigate(route) }
                )
            } else {
                navController.popBackStack()
            }
        }

        // 27 Donor Dashboard
        composable(ScreenRoutes.DONOR_DASHBOARD) {
            val isDonor = userRole.equals("Donor", ignoreCase = true)
            if (!isDonor) {
                LaunchedEffect(Unit) {
                    navController.navigate(ScreenRoutes.RECIPIENT_DASHBOARD) {
                        popUpTo(ScreenRoutes.DONOR_DASHBOARD) { inclusive = true }
                    }
                }
            } else {
                val emergencyReqs by viewModel.donorEmergencyRequests.collectAsState()
                val normalReqs by viewModel.donorNormalRequests.collectAsState()
                val userAge by viewModel.userAge.collectAsState()
                val userGender by viewModel.userGender.collectAsState()
                val myFeedbackStats by viewModel.myFeedbackStats.collectAsState()
                val ctx = androidx.compose.ui.platform.LocalContext.current

                LaunchedEffect(Unit) {
                    viewModel.refreshUserProfile()
                    viewModel.loadDonorDashboardRequests()
                    viewModel.fetchDeviceLocation(ctx)
                    viewModel.startDonorLocationSharing(ctx)
                }

                DonorDashboardScreen(
                    donorName = userName,
                    donorPhone = userPhone,
                    donorBloodGroup = userBloodGroup,
                    donorArea = userArea,
                    donorAge = userAge,
                    donorGender = userGender,
                    isAvailable = isDonorAvailable,
                    onLocationPermissionGranted = {
                        viewModel.fetchDeviceLocation(ctx)
                        viewModel.startDonorLocationSharing(ctx)
                    },
                    onToggleAvailable = { available ->
                        viewModel.toggleDonorAvailable(available)
                        if (available) viewModel.startDonorLocationSharing(ctx)
                    },
                    acceptedRequest = activeRequest,
                    emergencyRequests = emergencyReqs,
                    normalRequests = normalReqs,
                    onAcceptRequest = { req ->
                        viewModel.acceptRequest()
                        navController.navigate(ScreenRoutes.DONOR_ACCEPTED)
                    },
                    onRejectRequest = { req ->
                        // Rejected/dismissed
                    },
                    onDonorReached = { req ->
                        viewModel.donorReached(req.id)
                    },
                    onDonorComplete = { req ->
                        viewModel.donorComplete(req.id)
                    },
                    feedbackStats = myFeedbackStats,
                    onSwitchRoleClick = {
                        viewModel.switchRole("Recipient", onSuccess = {
                            navController.navigate(ScreenRoutes.RECIPIENT_DASHBOARD) {
                                popUpTo(ScreenRoutes.DONOR_DASHBOARD) { inclusive = true }
                            }
                        })
                    },
                    onManageAlertsClick = { navController.navigate(ScreenRoutes.DONOR_ALERT_SETTINGS) },
                    onCheckEligibilityClick = { navController.navigate(ScreenRoutes.ELIGIBILITY_CHECKER) },
                    onAiBloodGuideClick = { navController.navigate(ScreenRoutes.AI_BLOOD_GUIDE) },
                    onRequestDetailsClick = { navController.navigate(ScreenRoutes.DONOR_ACCEPTED) },
                    onSettingsClick = {
                        navController.navigate(ScreenRoutes.SETTINGS) {
                            launchSingleTop = true
                        }
                    },
                    onSaveProfile = { name, phone, bloodGroup, area, age, gender ->
                        viewModel.updateProfile(name, bloodGroup, area, phone, age, gender)
                    },
                    onNavigateBottom = { route -> navController.navigate(route) }
                )
            }
        }

        // 27b Recipient Dashboard
        composable(ScreenRoutes.RECIPIENT_DASHBOARD) {
            val isDonor = userRole.equals("Donor", ignoreCase = true)
            if (isDonor) {
                LaunchedEffect(Unit) {
                    navController.navigate(ScreenRoutes.DONOR_DASHBOARD) {
                        popUpTo(ScreenRoutes.RECIPIENT_DASHBOARD) { inclusive = true }
                    }
                }
            } else {
                val userAge by viewModel.userAge.collectAsState()
                val userGender by viewModel.userGender.collectAsState()

                LaunchedEffect(Unit) {
                    viewModel.refreshUserProfile()
                }

                RecipientDashboardScreen(
                    recipientName = userName,
                    recipientPhone = userPhone,
                    recipientBloodGroup = userBloodGroup,
                    recipientArea = userArea,
                    recipientAge = userAge,
                    recipientGender = userGender,
                    activeRequest = activeRequest,
                    onFindDonorsClick = { navController.navigate(ScreenRoutes.QUICK_SEARCH) },
                    onFindHospitalsClick = { navController.navigate(ScreenRoutes.QUICK_SEARCH) },
                    onCreateEmergencyClick = { navController.navigate(ScreenRoutes.EMERGENCY_FORM) },
                    onCreateNormalClick = { navController.navigate(ScreenRoutes.NORMAL_FORM) },
                    onAiBloodGuideClick = { navController.navigate(ScreenRoutes.AI_BLOOD_GUIDE) },
                    onSwitchRoleClick = {
                        viewModel.switchRole("Donor", onSuccess = {
                            navController.navigate(ScreenRoutes.DONOR_DASHBOARD) {
                                popUpTo(ScreenRoutes.RECIPIENT_DASHBOARD) { inclusive = true }
                            }
                        })
                    },
                    onTrackRequestClick = { navController.navigate(ScreenRoutes.ACTIVE_REQUESTS) },
                    onSettingsClick = {
                        navController.navigate(ScreenRoutes.SETTINGS) {
                            launchSingleTop = true
                        }
                    },
                    onSaveProfile = { name, phone, bloodGroup, area, age, gender ->
                        viewModel.updateProfile(name, bloodGroup, area, phone, age, gender)
                    },
                    onNavigateBottom = { route -> navController.navigate(route) }
                )
            }
        }

        // 28 Eligibility Checker
        composable(ScreenRoutes.ELIGIBILITY_CHECKER) {
            EligibilityCheckerScreen(
                viewModel = viewModel,
                onReviewClick = { navController.navigate(ScreenRoutes.DONOR_DASHBOARD) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 29 Donation History
        composable(ScreenRoutes.DONATION_HISTORY) {
            val donationStats by viewModel.donationStats.collectAsState()
            val myFeedbackStats by viewModel.myFeedbackStats.collectAsState()
            DonationHistoryScreen(
                history = viewModel.donationHistory,
                donationStats = donationStats,
                feedbackStats = myFeedbackStats,
                onAddRecordClick = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 30 Notifications
        composable(ScreenRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                notifications = viewModel.notificationsList,
                onSettingsClick = {
                    navController.navigate(ScreenRoutes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 31 Blood Banks & Hospitals (Redirected to Search Donors)
        composable(ScreenRoutes.BLOOD_BANKS_HOSPITALS) {
            SearchResultsScreen(
                donors = donors,
                bloodGroup = searchBloodGroup,
                radiusKm = searchRadiusKm,
                isLoading = isLoading,
                errorMessage = donorSearchError,
                locationError = locationError,
                selectedSort = searchSort,
                onSortChange = { newSort -> viewModel.loadDonors(sort = newSort) },
                onRetry = { viewModel.loadDonors() },
                onDonorClick = { donor ->
                    viewModel.selectDonorForProfile(donor)
                    navController.navigate(ScreenRoutes.DONOR_PROFILE)
                },
                onMapViewClick = { navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 31b Find Nearby Donors
        composable(ScreenRoutes.FIND_HOSPITALS) {
            SearchResultsScreen(
                donors = donors,
                bloodGroup = searchBloodGroup,
                radiusKm = searchRadiusKm,
                isLoading = isLoading,
                errorMessage = donorSearchError,
                locationError = locationError,
                selectedSort = searchSort,
                onSortChange = { newSort -> viewModel.loadDonors(sort = newSort) },
                onRetry = { viewModel.loadDonors() },
                onDonorClick = { donor ->
                    viewModel.selectDonorForProfile(donor)
                    navController.navigate(ScreenRoutes.DONOR_PROFILE)
                },
                onMapViewClick = { navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 32 Settings (Registered under both "settings" and "settings_help")
        val renderSettingsScreen = @Composable {
            val userAge by viewModel.userAge.collectAsState()
            val userGender by viewModel.userGender.collectAsState()

            LaunchedEffect(Unit) {
                viewModel.refreshUserProfile()
            }

            SettingsHelpScreen(
                userName = userName,
                userPhone = userPhone,
                userBloodGroup = userBloodGroup,
                userArea = userArea,
                userRole = userRole,
                userAge = userAge,
                userGender = userGender,
                isDemoMode = isDemoMode,
                onToggleDemoMode = { viewModel.toggleDemoMode(it) },
                notificationsEnabled = notificationsEnabled,
                onToggleNotifications = { viewModel.toggleNotifications(it) },
                onLogoutClick = {
                    viewModel.logout {
                        navController.navigate(ScreenRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(ScreenRoutes.HOME) {
                            popUpTo(ScreenRoutes.HOME) { inclusive = true }
                        }
                    }
                },
                onSwitchRole = { nextRole ->
                    viewModel.switchRole(nextRole, onSuccess = {
                        val target = if (nextRole.equals("Donor", ignoreCase = true)) {
                            ScreenRoutes.DONOR_DASHBOARD
                        } else {
                            ScreenRoutes.RECIPIENT_DASHBOARD
                        }
                        navController.navigate(target) {
                            popUpTo(ScreenRoutes.SETTINGS) { inclusive = true }
                        }
                    })
                },
                onSaveProfile = { name, phone, bloodGroup, area, age, gender ->
                    viewModel.updateProfile(name, bloodGroup, area, phone, age, gender)
                },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        composable(ScreenRoutes.SETTINGS) { renderSettingsScreen() }
        composable(ScreenRoutes.SETTINGS_HELP) { renderSettingsScreen() }
    }
}
