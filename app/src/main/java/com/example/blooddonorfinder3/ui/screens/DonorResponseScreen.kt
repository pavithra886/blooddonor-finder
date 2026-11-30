package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun DonorResponseScreen(
    request: BloodRequest?,
    donorName: String = "",
    onICanDonateClick: () -> Unit,
    onNotAvailableClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppScreenHeader(
                title = if (donorName.isNotBlank() && !donorName.equals("Donor", ignoreCase = true)) "Can you help, $donorName?" else "Can you help donate blood?",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BloodRedLight
            ) {
                Text(
                    text = "NEW  •  INSIDE YOUR 3 KM AREA",
                    color = BloodRedPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Request Details Card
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
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = "${request?.bloodGroup ?: ""}  •  ${request?.units ?: ""} units",
                                color = androidx.compose.ui.graphics.Color.White,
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
                                text = "Pending",
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = request?.hospitalName ?: "",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Meera Nair  •  1.2 km away  •  Today, 9:30",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Urgent  •  needed by 2:00 PM",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary
                        )

                        TextButton(onClick = onDetailsClick) {
                            Text(
                                text = "Details →",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Map graphic
            MapPlaceholder(modifier = Modifier.height(180.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Compatibility Note Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BloodRedLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Your B+ group is compatible",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1.2 km from your area  •  last donation 15 Jun 2026. The hospital will confirm eligibility.",
                        fontSize = 13.sp,
                        color = BloodRedDark,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "Accept only if you can reach the hospital today. Your phone number will be shared with Meera."
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "I can donate",
                icon = Icons.Outlined.Favorite,
                onClick = onICanDonateClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlinedButton(
                text = "Not available",
                onClick = onNotAvailableClick,
                textColor = NeutralMedium
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
