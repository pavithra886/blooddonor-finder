package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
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
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun LoginScreen(
    onSendOtp: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var phoneText by remember { mutableStateOf("98765 43210") }

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                AppScreenHeader(
                    screenNumberPrefix = "05",
                    title = "Welcome back",
                    onBackClick = onBackClick
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Enter your mobile number",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "We'll send you a 6-digit verification code to log in or register.",
                    fontSize = 15.sp,
                    color = NeutralMedium
                )

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = phoneText,
                    onValueChange = { phoneText = it },
                    label = { Text("Mobile number") },
                    prefix = { Text("+91  ", fontWeight = FontWeight.Bold, color = NeutralDark) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Send OTP",
                    onClick = { onSendOtp(phoneText) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "By continuing, you agree to our Terms of Service & Privacy Policy.",
                    fontSize = 12.sp,
                    color = NeutralMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun OtpVerificationScreen(
    phone: String,
    onVerifyClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var otpValues by remember { mutableStateOf(listOf("4", "8", "2", "6", "1", "7")) }

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                AppScreenHeader(
                    screenNumberPrefix = "06",
                    title = "Verify your number",
                    onBackClick = onBackClick
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Shield Icon
                Surface(
                    shape = CircleShape,
                    color = BloodRedLight,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "One step to a safer\ncommunity.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Enter the 6-digit code sent to\n+91 98765 43210.",
                    fontSize = 15.sp,
                    color = NeutralMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Change mobile number",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary,
                    modifier = Modifier.clickable { onBackClick() }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 6 Code Boxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    otpValues.forEachIndexed { index, value ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceCard,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (index == 5) BloodRedPrimary else BorderLight
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = value,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Resend code in 00:24",
                    fontSize = 13.sp,
                    color = NeutralMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Verify & continue",
                    onClick = onVerifyClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                InfoBanner(
                    text = "Never share your verification code. Our team will never ask for it."
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Having trouble? Contact support",
                    fontSize = 13.sp,
                    color = NeutralMedium
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onRegisterComplete: () -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("Meera Nair") }
    var age by remember { mutableStateOf("29") }
    var selectedGender by remember { mutableStateOf("Female") }
    var selectedBloodGroup by remember { mutableStateOf("B+") }
    var area by remember { mutableStateOf("Indiranagar, Bengaluru") }
    var selectedRole by remember { mutableStateOf("Recipient") } // "Donor" or "Recipient"

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppScreenHeader(
                screenNumberPrefix = "07",
                title = "Create your profile",
                onBackClick = onBackClick
            )

            Text(
                text = "A few details help us connect you safely.",
                fontSize = 15.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Full Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full name") },
                trailingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Age and Gender Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = selectedGender,
                    onValueChange = { selectedGender = it },
                    label = { Text("Gender") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Blood group",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            BloodGroupGrid(
                selectedGroup = selectedBloodGroup,
                onGroupSelected = { selectedBloodGroup = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Your area
            OutlinedTextField(
                value = area,
                onValueChange = { area = it },
                label = { Text("Your area") },
                trailingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "I'm here as a",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Segmented Role Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    val isDonor = selectedRole == "Donor"
                    Surface(
                        onClick = { selectedRole = "Donor" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDonor) Color.White else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Donor",
                                fontWeight = FontWeight.Bold,
                                color = if (isDonor) BloodRedPrimary else NeutralMedium
                            )
                        }
                    }

                    val isRecipient = selectedRole == "Recipient"
                    Surface(
                        onClick = { selectedRole = "Recipient" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isRecipient) Color.White else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Recipient",
                                fontWeight = FontWeight.Bold,
                                color = if (isRecipient) BloodRedPrimary else NeutralMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "You can switch roles anytime. Blood group will be verified by the hospital before donation.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Create profile",
                onClick = onRegisterComplete
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
