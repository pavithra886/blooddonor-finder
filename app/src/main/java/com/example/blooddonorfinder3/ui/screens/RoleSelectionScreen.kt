package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun RoleSelectionScreen(
    isLoggedIn: Boolean = false,
    currentRole: String = "Recipient",
    onSelectRole: (role: String) -> Unit,
    onLoginClick: () -> Unit = {}
) {
    var selectedRole by remember(currentRole) {
        mutableStateOf(if (currentRole.equals("Donor", ignoreCase = true)) "Donor" else "Recipient")
    }

    Scaffold(
        containerColor = SurfaceBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // App Brand Icon
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BloodRedPrimary,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Welcome to Blood Donor Finder",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BloodRedPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "How would you like to use\nBlood Donor Finder?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                textAlign = TextAlign.Center,
                lineHeight = 32.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Please choose how you want to use the app. Your choice determines your dashboard and available features.",
                fontSize = 14.sp,
                color = NeutralMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Option 1: Donor Card
            val isDonor = selectedRole.equals("Donor", ignoreCase = true)
            Surface(
                onClick = { selectedRole = "Donor" },
                shape = RoundedCornerShape(20.dp),
                color = if (isDonor) Color(0xFFFFF5F5) else SurfaceCard,
                border = BorderStroke(
                    width = if (isDonor) 2.dp else 1.dp,
                    color = if (isDonor) BloodRedPrimary else BorderLight
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDonor) BloodRedPrimary else BloodRedLight,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.WaterDrop,
                                        contentDescription = null,
                                        tint = if (isDonor) Color.White else BloodRedPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Blood Donor",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                Text(
                                    text = "I want to donate & save lives",
                                    fontSize = 13.sp,
                                    color = NeutralMedium
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isDonor) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isDonor) BloodRedPrimary else NeutralLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Register as a volunteer blood donor. Receive urgent geofence alerts within your radius, share live availability, and track incoming blood requests.",
                        fontSize = 13.sp,
                        color = NeutralMedium,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Feature highlights
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoleFeatureItem("Live GPS location sharing & availability toggle", isDonor)
                        RoleFeatureItem("Real-time emergency radius notifications", isDonor)
                        RoleFeatureItem("Incoming emergency & normal blood requests", isDonor)
                        RoleFeatureItem("Direct contact with recipients & request acceptance", isDonor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Option 2: Recipient Card
            val isRecipient = selectedRole.equals("Recipient", ignoreCase = true)
            Surface(
                onClick = { selectedRole = "Recipient" },
                shape = RoundedCornerShape(20.dp),
                color = if (isRecipient) Color(0xFFF0F7FF) else SurfaceCard,
                border = BorderStroke(
                    width = if (isRecipient) 2.dp else 1.dp,
                    color = if (isRecipient) Color(0xFF2563EB) else BorderLight
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isRecipient) Color(0xFF2563EB) else Color(0xFFDBEAFE),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = if (isRecipient) Color.White else Color(0xFF2563EB),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Blood Recipient (I Need Blood)",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                Text(
                                    text = "I need to find blood donors",
                                    fontSize = 13.sp,
                                    color = NeutralMedium
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isRecipient) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isRecipient) Color(0xFF2563EB) else NeutralLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Quickly locate available compatible blood donors in Chennai, create instant emergency or normal blood requests, and search nearby verified blood banks.",
                        fontSize = 13.sp,
                        color = NeutralMedium,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Feature highlights
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoleFeatureItem("Search compatible donors centered around hospital", isRecipient)
                        RoleFeatureItem("Create Emergency Requests & Normal Blood Requests", isRecipient)
                        RoleFeatureItem("Find nearby Chennai hospitals & blood banks with autocomplete", isRecipient)
                        RoleFeatureItem("Direct donor contact via Phone Call & WhatsApp", isRecipient)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Primary Continue Button
            Button(
                onClick = { onSelectRole(selectedRole) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedRole == "Donor") BloodRedPrimary else Color(0xFF2563EB)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (isLoggedIn) {
                        if (selectedRole == "Donor") "Continue to Donor Dashboard" else "Continue to Recipient Dashboard"
                    } else {
                        if (selectedRole == "Donor") "Continue as Blood Donor" else "Continue as Blood Recipient"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isLoggedIn) {
                // Sign in link if already have an account
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Already have an account? ",
                        fontSize = 14.sp,
                        color = NeutralMedium
                    )
                    Text(
                        text = "Sign in",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        modifier = Modifier.clickable { onLoginClick() }
                    )
                }
            } else {
                Text(
                    text = "You can change your role anytime from Profile Settings.",
                    fontSize = 12.sp,
                    color = NeutralMedium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RoleFeatureItem(text: String, isSelected: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Outlined.Check,
            contentDescription = null,
            tint = if (isSelected) GreenSuccess else NeutralLight,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (isSelected) NeutralDark else NeutralMedium
        )
    }
}
