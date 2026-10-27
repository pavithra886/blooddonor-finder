package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.HospitalFacility
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun BloodBanksHospitalsScreen(
    hospitals: List<HospitalFacility>,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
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
                screenNumberPrefix = "31",
                title = "Blood banks & hospitals",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Near your area",
                fontSize = 13.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = "Indiranagar, Bengaluru",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            MapPlaceholder(modifier = Modifier.height(180.dp))

            Spacer(modifier = Modifier.height(16.dp))

            hospitals.forEach { hospital ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hospital.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${hospital.distanceKm} km · ${hospital.type}",
                                fontSize = 13.sp,
                                color = NeutralMedium
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = hospital.openHours,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = GreenSuccess
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.Outlined.Phone,
                                    contentDescription = "Call",
                                    tint = BloodRedPrimary
                                )
                            }

                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = "Directions",
                                    tint = BloodRedPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "Call the facility to verify hours, blood stock and donation services before travelling."
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
