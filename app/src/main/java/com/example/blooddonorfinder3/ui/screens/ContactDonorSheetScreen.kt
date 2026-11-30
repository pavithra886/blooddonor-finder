package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun ContactDonorSheetScreen(
    donor: Donor,
    onCallClick: () -> Unit,
    onMessageClick: () -> Unit,
    onSendRequestClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                AppScreenHeader(
                    title = "Contact donor",
                    onBackClick = onBackClick
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Sheet Card overlay style
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceCard,
                    tonalElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Connect with ${donor.name.split(" ").first()}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Mini Donor Summary Banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(BloodRedLight)
                                ) {
                                    Text(
                                        text = donor.initials,
                                        fontWeight = FontWeight.Bold,
                                        color = BloodRedPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = donor.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = NeutralDark
                                    )
                                    Text(
                                        text = "${donor.bloodGroup}  •  ${if (donor.hasDistance) com.example.blooddonorfinder3.location.LocationHelper.formatDistance(donor.distanceKm) else "Distance unavailable"}  •  ${if (donor.isAvailable) "available now" else "unavailable"}",
                                        fontSize = 12.sp,
                                        color = NeutralMedium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (donor.canContact && donor.phone.isNotBlank()) {
                                "${donor.name.split(" ").first()} has opted to share contact details for blood donation coordination."
                            } else {
                                "This donor's phone number is not provided or hidden."
                            },
                            fontSize = 14.sp,
                            color = NeutralMedium,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Action 1: Call
                        PrimaryButton(
                            text = if (donor.canContact && donor.phone.isNotBlank()) "Call ${donor.phone}" else "Phone Not Provided",
                            icon = Icons.Outlined.Phone,
                            onClick = onCallClick
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action 2: Message
                        SecondaryOutlinedButton(
                            text = "Message ${donor.name.split(" ").first()}",
                            icon = Icons.Outlined.Chat,
                            onClick = onMessageClick,
                            textColor = BloodRedPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action 3: Send donation request
                        SecondaryOutlinedButton(
                            text = "Send donation request",
                            icon = Icons.Outlined.Send,
                            onClick = onSendRequestClick,
                            textColor = BloodRedPrimary
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Respect donor privacy. Never send money or sensitive medical records.",
                            fontSize = 12.sp,
                            color = NeutralMedium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
