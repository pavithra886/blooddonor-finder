package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun SearchResultsScreen(
    donors: List<Donor>,
    bloodGroup: String = "O+",
    radiusKm: Float = 10f,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    locationError: String? = null,
    selectedSort: String = "best",
    onSortChange: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onRefreshLocation: () -> Unit = {},
    onDonorClick: (Donor) -> Unit,
    onMapViewClick: () -> Unit,
    onDonorMapClick: (Donor) -> Unit = { onMapViewClick() },
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val selectedTab = if (selectedSort == "nearest") 1 else 0

    LaunchedEffect(Unit) {
        onRefreshLocation()
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "quick_search",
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
                title = "Search results",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = onRetry, enabled = !isLoading) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh donors",
                            tint = BloodRedPrimary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedPrimary
                ) {
                    Text(
                        text = "$bloodGroup recipient",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedLight
                ) {
                    Text(
                        text = "Within ${radiusKm.toInt()} km",
                        color = BloodRedPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Tab Toggle (0: Best match, 1: Nearest) - Vertical stack
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = { if (!isLoading && selectedTab != 0) onSortChange("best") },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedTab == 0) Color.White else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Best match",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) BloodRedPrimary else NeutralMedium
                            )
                        }
                    }

                    Surface(
                        onClick = { if (!isLoading && selectedTab != 1) onSortChange("nearest") },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedTab == 1) Color.White else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Nearest",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) BloodRedPrimary else NeutralMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!locationError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = locationError,
                            fontSize = 12.sp,
                            color = Color(0xFF92400E),
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRefreshLocation) {
                            Text("Enable/Retry GPS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BloodRedPrimary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = BloodRedPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Searching registered available donors...",
                                fontSize = 13.sp,
                                color = NeutralMedium
                            )
                        }
                    }
                }

                !errorMessage.isNullOrBlank() -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = "Error",
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage,
                                fontSize = 14.sp,
                                color = BloodRedDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                donors.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No registered donors available for this blood group.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = NeutralMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(onClick = onRetry) {
                                Text("Refresh", color = BloodRedPrimary)
                            }
                        }
                    }
                }

                else -> {
                    val exactCount = donors.count { it.isExactMatch }
                    val compatCount = donors.size - exactCount
                    Text(
                        text = "${donors.size} available donors ($exactCount exact, $compatCount compatible)",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    donors.forEach { donor ->
                        DonorCard(
                            donor = donor,
                            onViewProfile = { onDonorClick(donor) },
                            onViewMap = { onDonorMapClick(donor) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    InfoBanner(
                        text = "Red blood cell compatibility ranking. A hospital must confirm crossmatch and donor eligibility."
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    SecondaryOutlinedButton(
                        text = "View donors on map",
                        icon = Icons.Outlined.Map,
                        onClick = onMapViewClick,
                        textColor = BloodRedPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
