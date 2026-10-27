package com.example.blooddonorfinder3.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blooddonorfinder3.ui.screens.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun AppNavGraph(
    viewModel: AppViewModel,
    navController: NavHostController = rememberNavController()
) {
    val userName by viewModel.userName.collectAsState()
    val userPhone by viewModel.userPhone.collectAsState()
    val userBloodGroup by viewModel.userBloodGroup.collectAsState()
    val userArea by viewModel.userArea.collectAsState()
    val activeRequest by viewModel.activeRequest.collectAsState()
    val isDonorAvailable by viewModel.isDonorAvailable.collectAsState()
    val donors = viewModel.donorsList
    val topDonor = donors.first()

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH
    ) {
        // 01 Splash
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onNavigateNext = { navController.navigate(ScreenRoutes.ONBOARDING_1) }
            )
        }

        // 02 Onboarding 1
        composable(ScreenRoutes.ONBOARDING_1) {
            Onboarding1Screen(
                onNext = { navController.navigate(ScreenRoutes.ONBOARDING_2) },
                onSkip = { navController.navigate(ScreenRoutes.LOGIN) }
            )
        }

        // 03 Onboarding 2
        composable(ScreenRoutes.ONBOARDING_2) {
            Onboarding2Screen(
                onNext = { navController.navigate(ScreenRoutes.ONBOARDING_3) },
                onSkip = { navController.navigate(ScreenRoutes.LOGIN) }
            )
        }

        // 04 Onboarding 3
        composable(ScreenRoutes.ONBOARDING_3) {
            Onboarding3Screen(
                onGetStarted = { navController.navigate(ScreenRoutes.LOGIN) },
                onSkip = { navController.navigate(ScreenRoutes.LOGIN) }
            )
        }

        // 05 Login
        composable(ScreenRoutes.LOGIN) {
            LoginScreen(
                onSendOtp = { navController.navigate(ScreenRoutes.OTP) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 06 OTP
        composable(ScreenRoutes.OTP) {
            OtpVerificationScreen(
                phone = userPhone,
                onVerifyClick = { navController.navigate(ScreenRoutes.REGISTER) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 07 Register
        composable(ScreenRoutes.REGISTER) {
            RegisterScreen(
                onRegisterComplete = { navController.navigate(ScreenRoutes.PERMISSIONS) },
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
            HomeScreen(
                userName = userName,
                userArea = userArea,
                donor = topDonor,
                activeRequest = activeRequest,
                onSearchClick = { navController.navigate(ScreenRoutes.QUICK_SEARCH) },
                onEmergencyRequestClick = { navController.navigate(ScreenRoutes.EMERGENCY_FORM) },
                onDonorClick = { navController.navigate(ScreenRoutes.DONOR_PROFILE) },
                onTrackRequestClick = { navController.navigate(ScreenRoutes.ACTIVE_REQUESTS) },
                onNotificationsClick = { navController.navigate(ScreenRoutes.NOTIFICATIONS) },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 10 Quick Search
        composable(ScreenRoutes.QUICK_SEARCH) {
            QuickSearchScreen(
                initialGroup = userBloodGroup,
                initialRadius = 5f,
                initialIncludeCompatible = true,
                onFindDonorsClick = { _, _, _ -> navController.navigate(ScreenRoutes.SEARCH_RESULTS) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 11 Search Results
        composable(ScreenRoutes.SEARCH_RESULTS) {
            SearchResultsScreen(
                donors = donors,
                onDonorClick = { navController.navigate(ScreenRoutes.DONOR_PROFILE) },
                onMapViewClick = { navController.navigate(ScreenRoutes.DONOR_MAP_VIEW) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 12 Emergency Form
        composable(ScreenRoutes.EMERGENCY_FORM) {
            EmergencyFormScreen(
                onFindCompatibleClick = { navController.navigate(ScreenRoutes.AI_SUGGESTION) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 13 AI Suggestion
        composable(ScreenRoutes.AI_SUGGESTION) {
            AiSuggestionScreen(
                topDonor = topDonor,
                donors = donors,
                onScoreBreakdownClick = { navController.navigate(ScreenRoutes.SCORE_BREAKDOWN) },
                onNotifyNearbyClick = { navController.navigate(ScreenRoutes.GEOFENCE_SETUP) },
                onDonorClick = { navController.navigate(ScreenRoutes.DONOR_PROFILE) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 14 Score Breakdown
        composable(ScreenRoutes.SCORE_BREAKDOWN) {
            ScoreBreakdownScreen(
                donor = topDonor,
                onGotItClick = { navController.navigate(ScreenRoutes.COMPATIBILITY_CHART) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 15 Compatibility Chart
        composable(ScreenRoutes.COMPATIBILITY_CHART) {
            CompatibilityChartScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // 16 Contact Donor Sheet
        composable(ScreenRoutes.CONTACT_DONOR_SHEET) {
            ContactDonorSheetScreen(
                donor = topDonor,
                onCallClick = { navController.navigate(ScreenRoutes.REQUEST_CONFIRMATION) },
                onMessageClick = { navController.navigate(ScreenRoutes.REQUEST_CONFIRMATION) },
                onSendRequestClick = { navController.navigate(ScreenRoutes.REQUEST_CONFIRMATION) },
                onBackClick = { navController.popBackStack() }
            )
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
                donorName = topDonor.name,
                donorBloodGroup = topDonor.bloodGroup,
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
                request = activeRequest,
                onCreateRequestClick = { navController.navigate(ScreenRoutes.EMERGENCY_FORM) },
                onRequestDetailsClick = { navController.navigate(ScreenRoutes.REQUEST_TIMELINE) },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 23 Request Timeline
        composable(ScreenRoutes.REQUEST_TIMELINE) {
            RequestTimelineScreen(
                request = activeRequest,
                onViewAcceptedDonorClick = { navController.navigate(ScreenRoutes.DONOR_ACCEPTED) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 24 Donor Accepted
        composable(ScreenRoutes.DONOR_ACCEPTED) {
            DonorAcceptedScreen(
                donor = topDonor,
                onCallDonorClick = { navController.navigate(ScreenRoutes.CONTACT_DONOR_SHEET) },
                onOpenTimelineClick = { navController.navigate(ScreenRoutes.REQUEST_TIMELINE) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 25 Donor Map View
        composable(ScreenRoutes.DONOR_MAP_VIEW) {
            DonorMapViewScreen(
                donor = topDonor,
                onViewProfileClick = { navController.navigate(ScreenRoutes.DONOR_PROFILE) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 26 Donor Profile
        composable(ScreenRoutes.DONOR_PROFILE) {
            DonorProfileScreen(
                donor = topDonor,
                onContactDonorClick = { navController.navigate(ScreenRoutes.CONTACT_DONOR_SHEET) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 27 Donor Dashboard
        composable(ScreenRoutes.DONOR_DASHBOARD) {
            DonorDashboardScreen(
                donorName = topDonor.name,
                donorBloodGroup = topDonor.bloodGroup,
                isAvailable = isDonorAvailable,
                onToggleAvailable = { viewModel.toggleDonorAvailable(it) },
                acceptedRequest = activeRequest,
                onManageAlertsClick = { navController.navigate(ScreenRoutes.DONOR_ALERT_SETTINGS) },
                onCheckEligibilityClick = { navController.navigate(ScreenRoutes.ELIGIBILITY_CHECKER) },
                onRequestDetailsClick = { navController.navigate(ScreenRoutes.DONOR_ACCEPTED) },
                onSettingsClick = { navController.navigate(ScreenRoutes.SETTINGS_HELP) },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 28 Eligibility Checker
        composable(ScreenRoutes.ELIGIBILITY_CHECKER) {
            EligibilityCheckerScreen(
                onReviewClick = { navController.navigate(ScreenRoutes.BLOOD_BANKS_HOSPITALS) },
                onEditAnswersClick = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 29 Donation History
        composable(ScreenRoutes.DONATION_HISTORY) {
            DonationHistoryScreen(
                history = viewModel.donationHistory,
                onAddRecordClick = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 30 Notifications
        composable(ScreenRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                notifications = viewModel.notificationsList,
                onSettingsClick = { navController.navigate(ScreenRoutes.SETTINGS_HELP) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 31 Blood Banks & Hospitals
        composable(ScreenRoutes.BLOOD_BANKS_HOSPITALS) {
            BloodBanksHospitalsScreen(
                hospitals = viewModel.hospitalList,
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }

        // 32 Settings & Help
        composable(ScreenRoutes.SETTINGS_HELP) {
            SettingsHelpScreen(
                userName = userName,
                userPhone = userPhone,
                userBloodGroup = userBloodGroup,
                onLogoutClick = { navController.navigate(ScreenRoutes.LOGIN) },
                onBackClick = { navController.popBackStack() },
                onNavigateBottom = { route -> navController.navigate(route) }
            )
        }
    }
}
