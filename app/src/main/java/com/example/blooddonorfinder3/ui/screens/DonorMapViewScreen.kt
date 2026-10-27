package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun DonorMapViewScreen(
    donor: Donor,
    onViewProfileClick: () -> Unit,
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
                screenNumberPrefix = "25",
                title = "Donors near you",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = "Filter",
                            tint = BloodRedPrimary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedPrimary
                ) {
                    Text(
                        text = "B+ recipient",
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
                        text = "5 km · 8 donors",
                        color = BloodRedPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            MapPlaceholder(
                showRadiusCircle = true,
                modifier = Modifier.height(260.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Approximate donor areas, not live locations.",
                fontSize = 12.sp,
                color = NeutralMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            DonorCard(
                donor = donor,
                onViewProfile = onViewProfileClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = "View ${donor.name.split(" ").first()}'s profile",
                onClick = onViewProfileClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
