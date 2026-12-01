package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.BuildConfig
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.MainScope
import java.util.Locale

@Composable
fun LoginScreen(
    errorMessage: String? = null,
    serverIp: String = "172.23.176.207",
    isLoading: Boolean = false,
    initialRole: String = "Recipient",
    onUpdateServerIp: (String) -> Unit = {},
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(initialRole) }
    var nameText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var passwordText by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppScreenHeader(
                title = if (isSignUp) "Create Account" else "Welcome Back",
                onBackClick = onBackClick
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                com.example.blooddonorfinder3.ui.components.AppLogoImage(size = 56.dp, cornerRadius = 14.dp)
                Column {
                    Text(
                        text = "Blood Donor Finder",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Text(
                        text = "Find. Connect. Save Lives.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BloodRedPrimary
                    )
                }
            }

            // Tab Switcher: Sign In vs Sign Up
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF1F3F5),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        onClick = {
                            isSignUp = false
                            nameError = null
                            emailError = null
                            passwordError = null
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isSignUp) BloodRedPrimary else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Sign In",
                            color = if (!isSignUp) Color.White else NeutralMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            isSignUp = true
                            nameError = null
                            emailError = null
                            passwordError = null
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSignUp) BloodRedPrimary else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Sign Up",
                            color = if (isSignUp) Color.White else NeutralMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Text(
                text = if (isSignUp) "Register to save lives" else "Sign in to your account",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Text(
                text = if (isSignUp)
                    "Enter your name, email and password to create an account."
                else
                    "Enter your email ID and password to access Local Blood Donor Finder.",
                fontSize = 14.sp,
                color = NeutralMedium
            )

            // Role selection for registration
            if (isSignUp) {
                Text(
                    text = "I want to register as:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralDark
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isDonor = selectedRole.equals("Donor", ignoreCase = true)
                    Surface(
                        onClick = { selectedRole = "Donor" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDonor) BloodRedPrimary else Color(0xFFF1F3F5),
                        border = if (isDonor) null else BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "🩸 Donor",
                            color = if (isDonor) Color.White else NeutralDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    val isRecipient = selectedRole.equals("Recipient", ignoreCase = true)
                    Surface(
                        onClick = { selectedRole = "Recipient" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isRecipient) Color(0xFF2563EB) else Color(0xFFF1F3F5),
                        border = if (isRecipient) null else BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "🏥 Recipient",
                            color = if (isRecipient) Color.White else NeutralDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            // Name Field (Sign Up mode only)
            if (isSignUp) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        nameError = null
                    },
                    label = { Text("Full Name") },
                    placeholder = { Text("e.g. John Doe") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = BloodRedPrimary
                        )
                    },
                    singleLine = true,
                    isError = nameError != null,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (nameError != null) {
                    Text(
                        text = nameError!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // Email ID Field
            OutlinedTextField(
                value = emailText,
                onValueChange = {
                    emailText = it
                    emailError = null
                },
                label = { Text("Email ID") },
                placeholder = { Text("name@example.com") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = BloodRedPrimary
                    )
                },
                singleLine = true,
                isError = emailError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BloodRedPrimary,
                    unfocusedBorderColor = BorderLight
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (emailError != null) {
                Text(
                    text = emailError!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Password Field
            OutlinedTextField(
                value = passwordText,
                onValueChange = {
                    passwordText = it
                    passwordError = null
                },
                label = { Text("Password") },
                placeholder = { Text("Enter password") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = BloodRedPrimary
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = passwordError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BloodRedPrimary,
                    unfocusedBorderColor = BorderLight
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (passwordError != null) {
                Text(
                    text = passwordError!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            PrimaryButton(
                text = if (isLoading) {
                    if (isSignUp) "Creating account..." else "Signing in..."
                } else {
                    if (isSignUp) "Create Account" else "Sign In"
                },
                isLoading = isLoading,
                onClick = {
                    if (isLoading) return@PrimaryButton

                    val trimmedEmail = emailText.trim()
                    val trimmedPass = passwordText.trim()
                    val trimmedName = nameText.trim()

                    var hasError = false
                    if (isSignUp && trimmedName.isBlank()) {
                        nameError = "Please enter your name."
                        hasError = true
                    }
                    if (trimmedEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                        emailError = "Please enter a valid email address."
                        hasError = true
                    }
                    if (trimmedPass.length < 6) {
                        passwordError = "Password must be at least 6 characters."
                        hasError = true
                    }

                    if (!hasError) {
                        if (isSignUp) {
                            onRegister(trimmedName, trimmedEmail, trimmedPass, selectedRole)
                        } else {
                            onLogin(trimmedEmail, trimmedPass)
                        }
                    }
                }
            )

            // Switcher link
            Text(
                text = if (isSignUp)
                    "Already have an account? Sign In"
                else
                    "Don't have an account? Sign Up",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BloodRedPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        isSignUp = !isSignUp
                        nameError = null
                        emailError = null
                        passwordError = null
                    }
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun OtpVerificationScreen(
    phone: String,
    errorMessage: String? = null,
    isLoading: Boolean = false,
    onClearError: () -> Unit = {},
    onVerifyClick: (String) -> Unit,
    onResendOtp: () -> Unit,
    onBackClick: () -> Unit
) {
    var otpText by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }
    var secondsRemaining by remember { mutableStateOf(30) }
    var canResend by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = phone) {
        secondsRemaining = 30
        canResend = false
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining--
        }
        canResend = true
    }

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AppScreenHeader(
                title = "Verify your number",
                onBackClick = onBackClick
            )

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

            Text(
                text = "One step to a safer\ncommunity.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                lineHeight = 34.sp
            )

            val maskedPhone = com.example.blooddonorfinder3.data.repository.AuthRepository.maskPhone(phone)

            Text(
                text = "Enter the 6-digit code sent to\n$maskedPhone.",
                fontSize = 15.sp,
                color = NeutralMedium
            )

            Text(
                text = "Change mobile number",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BloodRedPrimary,
                modifier = Modifier.clickable { onBackClick() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive OTP Input Field (Manual entry / SMS auto-fill)
            OutlinedTextField(
                value = otpText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(6)
                    otpText = filtered
                    otpError = null
                    onClearError()
                },
                label = { Text("Enter 6-digit OTP") },
                placeholder = { Text("------") },
                singleLine = true,
                isError = otpError != null || !errorMessage.isNullOrBlank(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BloodRedPrimary,
                    unfocusedBorderColor = BorderLight
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (otpError != null) {
                Text(
                    text = otpError!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Interactive Resend Code Timer
            if (canResend) {
                Text(
                    text = "Didn't receive code? Resend code",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            secondsRemaining = 30
                            canResend = false
                            otpError = null
                            onClearError()
                            onResendOtp()
                            MainScope().launch {
                                while (secondsRemaining > 0) {
                                    delay(1000L)
                                    secondsRemaining--
                                }
                                canResend = true
                            }
                        },
                    textAlign = TextAlign.Center
                )
            } else {
                val formattedTime = String.format(Locale.getDefault(), "00:%02d", secondsRemaining)
                Text(
                    text = "Resend code in $formattedTime",
                    fontSize = 13.sp,
                    color = NeutralMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = if (isLoading) "Verifying code..." else "Verify & continue",
                isLoading = isLoading,
                enabled = !isLoading && otpText.trim().length == 6,
                onClick = {
                    val trimmed = otpText.trim()
                    if (trimmed.length != 6) {
                        otpError = "Please enter the complete 6-digit OTP."
                    } else {
                        otpError = null
                        onClearError()
                        onVerifyClick(trimmed)
                    }
                }
            )

            InfoBanner(
                text = "Never share your verification code. Our team will never ask for it."
            )

            Text(
                text = "Having trouble? Contact support",
                fontSize = 13.sp,
                color = NeutralMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RegisterScreen(
    onRegisterComplete: (String, String, Int, String, String, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("25") }
    var selectedGender by remember { mutableStateOf("Female") }
    var selectedBloodGroup by remember { mutableStateOf("B+") }
    var area by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Recipient") } // "Donor" or "Recipient"

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            AppScreenHeader(
                title = "Create your profile",
                onBackClick = onBackClick
            )

            Text(
                text = "A few details help us connect you safely.",
                fontSize = 15.sp,
                color = NeutralMedium
            )

            // Full Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full name") },
                placeholder = { Text("Enter your full name") },
                trailingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Phone Number
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone number") },
                placeholder = { Text("+91 98765 43210") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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

            Text(
                text = "Blood group",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            BloodGroupGrid(
                selectedGroup = selectedBloodGroup,
                onGroupSelected = { selectedBloodGroup = it }
            )

            // Your area
            OutlinedTextField(
                value = area,
                onValueChange = { area = it },
                label = { Text("Your area / City") },
                placeholder = { Text("e.g. Chennai, Tamil Nadu") },
                trailingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "I'm here as a",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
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

            Text(
                text = "You can switch roles anytime. Blood group will be verified by the hospital before donation.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = "Create profile",
                onClick = {
                    val ageInt = age.toIntOrNull() ?: 25
                    val finalName = if (name.isBlank()) "Donor" else name.trim()
                    val finalArea = if (area.isBlank()) "Chennai, Tamil Nadu" else area.trim()
                    onRegisterComplete(finalName, phone.trim(), ageInt, selectedGender, selectedBloodGroup, finalArea, selectedRole)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==================== COMPOSE PREVIEWS ====================

@Preview(name = "Login Screen Preview", showBackground = true)
@Composable
fun LoginScreenPreview() {
    Blooddonorfinder3Theme {
        LoginScreen(
            serverIp = "172.23.176.207",
            onLogin = { _, _ -> },
            onRegister = { _, _, _, _ -> },
            onBackClick = {}
        )
    }
}

@Preview(name = "OTP Verification Screen Preview", showBackground = true)
@Composable
fun OtpVerificationScreenPreview() {
    Blooddonorfinder3Theme {
        OtpVerificationScreen(phone = "+919876543210", onVerifyClick = {}, onResendOtp = {}, onBackClick = {})
    }
}

@Preview(name = "Register Screen Preview", showBackground = true)
@Composable
fun RegisterScreenPreview() {
    Blooddonorfinder3Theme {
        RegisterScreen(onRegisterComplete = { _, _, _, _, _, _, _ -> }, onBackClick = {})
    }
}
