package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun DonorAlertSettingsScreen(
    donorName: String,
    donorBloodGroup: String,
    onSavePreferencesClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    var nearbyRequestsAlert by remember { mutableStateOf(true) }
    var urgentAlerts by remember { mutableStateOf(true) }
    var soundVibration by remember { mutableStateOf(true) }
    var radiusValue by remember { mutableFloatStateOf(3f) }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "donor_dashboard",
                onNavigate = onNavigateBottom
            )
        },
        containerColor = SurfaceBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppScreenHeader(
                screenNumberPrefix = "19",
                title = "Donor alert settings",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${donorName.split(" ").first()}'s donor preferences",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedPrimary
                ) {
                    Text(
                        text = donorBloodGroup,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card with toggles
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Switch 1: Nearby blood requests
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Nearby blood requests",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "Receive alerts for compatible RBC requests",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                        Switch(
                            checked = nearbyRequestsAlert,
                            onCheckedChange = { nearbyRequestsAlert = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BloodRedPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Switch 2: Urgent alerts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Urgent alerts",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "Notify me even during quiet hours",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                        Switch(
                            checked = urgentAlerts,
                            onCheckedChange = { urgentAlerts = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BloodRedPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Switch 3: Sound & vibration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sound & vibration",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "Use my Android notification preferences",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                        Switch(
                            checked = soundVibration,
                            onCheckedChange = { soundVibration = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BloodRedPrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Alert area",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = "Indiranagar, Bengaluru",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alert radius",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Text(
                    text = "${radiusValue.toInt()} km",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary
                )
            }

            Slider(
                value = radiusValue,
                onValueChange = { radiusValue = it },
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(
                    thumbColor = BloodRedPrimary,
                    activeTrackColor = BloodRedPrimary,
                    inactiveTrackColor = BorderLight
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "1 km", fontSize = 12.sp, color = NeutralMedium)
                Text(text = "10 km", fontSize = 12.sp, color = NeutralMedium)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Geofence status banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GreenSuccessLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = GreenSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Geofence active. Location and background location are allowed. Notifications are enabled.",
                        fontSize = 13.sp,
                        color = GreenSuccess,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Quiet hours: 10:00 PM – 7:00 AM. Only urgent alerts bypass quiet hours if Android permits.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Save alert preferences",
                onClick = onSavePreferencesClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
