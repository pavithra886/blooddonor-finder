package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CellTower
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
fun GeofenceSetupScreen(
    onNotifyClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    var radiusValue by remember { mutableFloatStateOf(3f) }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "active_requests",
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
                screenNumberPrefix = "17",
                title = "Notify nearby donors",
                onBackClick = onBackClick
            )

            Text(
                text = "#BL1042 · B+ · 2 units · Urgent",
                fontSize = 13.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Map Graphic
            MapPlaceholder(
                showRadiusCircle = true,
                modifier = Modifier.height(220.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Manipal Hospital, HAL Road",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alert radius",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Text(
                    text = "${radiusValue.toInt()} km",
                    fontSize = 16.sp,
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

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Compatible, available donors",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedPrimary
                ) {
                    Text(
                        text = "8 nearby",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "Alerts go to opted-in donors within this hospital area. Your live location is not shared."
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Notify nearby donors",
                icon = Icons.Outlined.CellTower,
                onClick = onNotifyClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
