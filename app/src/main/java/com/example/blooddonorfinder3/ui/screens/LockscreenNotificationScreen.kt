package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun LockscreenNotificationScreen(
    onICanDonateClick: () -> Unit,
    onViewRequestClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onBackClick() },
        color = Color(0xFF384347) // Dark lockscreen ambient color
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(16.dp))

                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "20 · NEARBY DONOR ALERT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f),
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "09:41",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White
                )

                Text(
                    text = "Thursday, 15 October",
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Lock Screen Notification Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = BloodRedPrimary,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.WaterDrop,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = "Local Blood Donor Finder",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                            }

                            Text(
                                text = "now",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "B+ blood needed nearby",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "2 units · Manipal Hospital, HAL Road\n\n1.2 km away · within your 3 km alert area\nUrgent: needed today by 2:00 PM\n\nYour B+ group is compatible. Can you help?",
                            fontSize = 13.sp,
                            color = NeutralMedium,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            TextButton(onClick = onICanDonateClick) {
                                Text(
                                    text = "I can donate",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary
                                )
                            }

                            TextButton(onClick = onViewRequestClick) {
                                Text(
                                    text = "View request",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Lock Screen Footer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Unlock to respond · Details shown by your preference",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Icon(
                    imageVector = Icons.Outlined.Fingerprint,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Touch sensor to unlock",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
