package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.utils.GreetingUtils
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    userName: String,
    userArea: String,
    userRole: String = "Recipient",
    donor: Donor?,
    activeRequest: BloodRequest?,
    onSearchClick: () -> Unit,
    onEmergencyRequestClick: () -> Unit,
    onFindHospitalsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onAiBloodGuideClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onDonorClick: (Donor) -> Unit,
    onTrackRequestClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onNavigateBottom: (String) -> Unit
) {
    var selectedGroup by remember { mutableStateOf("B+") }

    // Dynamic greeting based on current local device time (05-11 morning, 12-16 afternoon, 17-20 evening, 21-04 night)
    var greetingText by remember(userName) { mutableStateOf(GreetingUtils.getGreeting(userName)) }

    // Automatically update greeting as time advances while screen is open
    LaunchedEffect(userName) {
        while (true) {
            greetingText = GreetingUtils.getGreeting(userName)
            delay(30000L)
        }
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "home",
                userRole = userRole,
                onNavigate = onNavigateBottom
            )
        },
        containerColor = SurfaceBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.statusBarsPadding())

            // Top Bar: Greeting on Left, Notification & Settings on Top Right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    AppLogoImage(size = 32.dp, cornerRadius = 8.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = greetingText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        maxLines = 1
                    )
                }

                // Top Right Corner: Notification & Settings Symbols
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Role indicator & Current Location on Right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (userRole.equals("Donor", ignoreCase = true)) "Blood Donor" else "Blood Recipient",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BloodRedPrimary
                )

                // Current Location on the Right
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Current Location",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (userArea.isNotBlank() && !userArea.contains("Bengaluru", ignoreCase = true)) userArea else "Chennai, TN",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NeutralDark,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                // Find Blood Donors Near You
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Find blood donors near you",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Select blood group or search nearby",
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )
                    }

                    Text(
                        text = "Search",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        modifier = Modifier.clickable { onSearchClick() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar Input
                Surface(
                    onClick = onSearchClick,
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = NeutralMedium,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Search donors by group or area",
                                fontSize = 14.sp,
                                color = NeutralMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Blood Group Grid
                BloodGroupGrid(
                    selectedGroup = selectedGroup,
                    onGroupSelected = {
                        selectedGroup = it
                        onSearchClick()
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Emergency Blood Request Button
                Button(
                    onClick = onEmergencyRequestClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BloodRedPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Emergency blood request",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Quick Access Option below Emergency Request with Symbols for: Hospitals, History, Notification
                Text(
                    text = "Quick Access",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Nearby Donors
                    QuickAccessCard(
                        icon = Icons.Outlined.Search,
                        title = "Donors",
                        subtitle = "Find nearby",
                        iconTint = BloodRedPrimary,
                        bgColor = BloodRedLight,
                        modifier = Modifier.weight(1f),
                        onClick = onSearchClick
                    )

                    // 2. History
                    QuickAccessCard(
                        icon = Icons.Outlined.History,
                        title = "History",
                        subtitle = "Donations",
                        iconTint = Color(0xFF2563EB),
                        bgColor = Color(0xFFEFF6FF),
                        modifier = Modifier.weight(1f),
                        onClick = onHistoryClick
                    )

                    // 3. Notification
                    QuickAccessCard(
                        icon = Icons.Outlined.Notifications,
                        title = "Notification",
                        subtitle = "Alerts",
                        iconTint = Color(0xFFD97706),
                        bgColor = Color(0xFFFFFBEB),
                        modifier = Modifier.weight(1f),
                        onClick = onNotificationsClick
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Section: Nearby Donors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nearby donors",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Text(
                        text = "View all",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        modifier = Modifier.clickable { onSearchClick() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (donor != null) {
                    DonorCard(
                        donor = donor,
                        onViewProfile = { onDonorClick(donor) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Section: Your Active Request (Real data only, empty state when none submitted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your active request",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    if (activeRequest != null) {
                        Text(
                            text = "Track",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            modifier = Modifier.clickable { onTrackRequestClick() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeRequest != null) {
                    // Active Request Card (Displayed ONLY when a real request exists)
                    Surface(
                        onClick = onTrackRequestClick,
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BloodRedPrimary
                                ) {
                                    Text(
                                        text = "${activeRequest.bloodGroup}  •  ${activeRequest.units} units",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BloodRedLight
                                ) {
                                    Text(
                                        text = activeRequest.status.name.lowercase().replaceFirstChar { it.uppercase() },
                                        color = BloodRedPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = activeRequest.hospitalName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${activeRequest.id}  •  ${activeRequest.createdAt}",
                                    fontSize = 13.sp,
                                    color = NeutralMedium
                                )

                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Empty state when user hasn't made any request yet
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No active blood requests",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NeutralDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "When you submit an emergency blood request, it will appear here so you can track nearby donors.",
                                fontSize = 12.sp,
                                color = NeutralMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderLight),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = bgColor,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = NeutralMedium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
