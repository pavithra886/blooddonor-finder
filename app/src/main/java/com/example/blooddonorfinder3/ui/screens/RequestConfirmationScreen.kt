package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun RequestConfirmationScreen(
    request: BloodRequest?,
    onTrackRequestClick: () -> Unit,
    onBackHomeClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppScreenHeader(
                title = "Request sent",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Big Green Check Circle
            Surface(
                shape = CircleShape,
                color = GreenSuccessLight,
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = GreenSuccess,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Your community is\nnotified.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "8 nearby donors received your request?. We'll let you know when someone responds.",
                fontSize = 15.sp,
                color = NeutralMedium,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Request Summary Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Request #${request?.id ?: ""}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BloodRedLight
                        ) {
                            Text(
                                text = "Pending",
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${request?.bloodGroup ?: ""}  •  ${request?.units ?: ""} units",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Detected GPS Location",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = request?.hospitalAddress ?: request?.hospitalName ?: "Current GPS Location",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NeutralDark
                            )
                            if (request != null && request.lat > 0.0 && request.lng > 0.0) {
                                Text(
                                    text = "GPS Coordinates: %.4f, %.4f".format(request.lat, request.lng),
                                    fontSize = 12.sp,
                                    color = GreenSuccess,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Needed today by 2:00 PM  •  ${request?.alertRadiusKm ?: ""} km alert radius",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            InfoBanner(
                text = "Keep your phone nearby. If the need changes, update or close your request so donors stay informed."
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Track request",
                onClick = onTrackRequestClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlinedButton(
                text = "Back to Home",
                onClick = onBackHomeClick,
                textColor = BloodRedPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
