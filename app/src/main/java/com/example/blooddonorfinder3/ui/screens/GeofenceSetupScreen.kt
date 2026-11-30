package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.data.remote.ApiClient
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OsmGeofenceMap(
    radiusKm: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFE8ECEF),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Simulated interactive OSM Grid & Geo Radius circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = (size.minDimension / 2.8f) * (radiusKm / 10f).coerceIn(0.2f, 1f)

                // Grid background lines
                val step = 40.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(
                        color = Color(0xFFD6DBDF),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color(0xFFD6DBDF),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += step
                }

                // Outer animated geofence zone
                drawCircle(
                    color = Color(0x22C62828),
                    radius = baseRadius,
                    center = center
                )
                drawCircle(
                    color = BloodRedPrimary,
                    radius = baseRadius,
                    center = center,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )
            }

            // Central Recipient Location Marker
            Surface(
                shape = CircleShape,
                color = BloodRedPrimary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = "Your Location",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Radius Badge in Top-Right
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCCFFFFFF)
                ) {
                    Text(
                        text = "Radius: ${String.format("%.1f", radiusKm)} km",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GeofenceSetupScreen(
    onNotifyClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var radiusValue by remember { mutableFloatStateOf(3f) }
    var donorsCount by remember { mutableIntStateOf(8) }
    var isNotifying by remember { mutableStateOf(false) }

    // Live sync donor count from API when slider moves
    LaunchedEffect(radiusValue) {
        coroutineScope.launch {
            try {
                val api = ApiClient.getApiService(context)
                val res = api.getDonorsInRange("BL1042", radiusValue)
                if (res.isSuccessful && res.body()?.data != null) {
                    donorsCount = res.body()!!.data!!.count
                }
            } catch (e: Exception) {
                // Keep local estimate
                donorsCount = maxOf(3, (radiusValue * 2.5).toInt())
            }
        }
    }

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
                title = "Notify nearby donors",
                onBackClick = onBackClick
            )

            Text(
                text = "#BL1042  •  B+  •  2 units  •  Urgent",
                fontSize = 13.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Dynamic OpenStreetMap / Geofence circle
            OsmGeofenceMap(
                radiusKm = radiusValue,
                modifier = Modifier.height(220.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your Current GPS Location",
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
                    text = "${String.format("%.1f", radiusValue)} km",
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
                        text = "$donorsCount nearby",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "Alerts go to opted-in donors within this radius of your current location."
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = if (isNotifying) "Broadcasting alerts..." else "Notify nearby donors",
                icon = Icons.Outlined.CellTower,
                enabled = !isNotifying,
                onClick = {
                    isNotifying = true
                    coroutineScope.launch {
                        try {
                            val api = ApiClient.getApiService(context)
                            api.geofenceNotify("BL1042", mapOf("radius_km" to radiusValue))
                        } catch (e: Exception) {
                            // Proceed
                        }
                        isNotifying = false
                        onNotifyClick()
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
