package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.data.remote.dto.EligibilityCheckRequestDto
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun EligibilityCheckerScreen(
    viewModel: AppViewModel,
    onReviewClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val eligibility by viewModel.eligibilityState.collectAsState()
    val isLoading by viewModel.isEligibilityLoading.collectAsState()
    var showSelfCheckDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadEligibility()
    }

    if (showSelfCheckDialog) {
        var ageInput by remember(eligibility) { mutableStateOf(eligibility?.age?.toString() ?: "") }
        var dobInput by remember(eligibility) { mutableStateOf(eligibility?.dateOfBirth ?: "") }
        var weightInput by remember(eligibility) {
            mutableStateOf(
                eligibility?.weightKg?.let {
                    if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                } ?: ""
            )
        }
        var feelingWell by remember(eligibility) { mutableStateOf(eligibility?.feelingWellToday ?: true) }
        var recentIllness by remember(eligibility) { mutableStateOf(eligibility?.recentIllness ?: false) }
        var recentMedication by remember(eligibility) { mutableStateOf(eligibility?.recentMedication ?: false) }
        var medicationDetails by remember(eligibility) { mutableStateOf(eligibility?.medicationDetails ?: "") }
        var tattooRecent by remember(eligibility) { mutableStateOf(eligibility?.tattooInLast6Months ?: false) }
        var recentSurgery by remember(eligibility) { mutableStateOf(eligibility?.recentSurgery ?: false) }
        var chronicIllness by remember(eligibility) { mutableStateOf(eligibility?.chronicIllness ?: false) }
        var formError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showSelfCheckDialog = false },
            title = {
                Text(
                    text = "Preliminary Self-Assessment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NeutralDark
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "This is a preliminary self-assessment only. Qualified medical personnel will determine final eligibility.",
                        fontSize = 12.sp,
                        color = NeutralMedium,
                        lineHeight = 16.sp
                    )

                    OutlinedTextField(
                        value = dobInput,
                        onValueChange = { dobInput = it },
                        label = { Text("Date of Birth (YYYY-MM-DD, optional)") },
                        placeholder = { Text("e.g. 1998-05-14") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageInput,
                            onValueChange = { ageInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Age (years)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Verified last donation (read-only)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Verified Last Donation", fontSize = 11.sp, color = NeutralMedium)
                            Text(
                                text = eligibility?.lastDonationDate?.let {
                                    "$it (${eligibility?.daysSinceLastDonation ?: 0} days ago)"
                                } ?: "No completed donations recorded yet.",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NeutralDark
                            )
                        }
                    }

                    ScreeningToggleRow(
                        label = "Feeling well today (no fever or cold)?",
                        checked = feelingWell,
                        onCheckedChange = { feelingWell = it }
                    )
                    ScreeningToggleRow(
                        label = "Recent illness or infection?",
                        checked = recentIllness,
                        onCheckedChange = { recentIllness = it }
                    )
                    ScreeningToggleRow(
                        label = "Recent treatment or medication?",
                        checked = recentMedication,
                        onCheckedChange = { recentMedication = it }
                    )
                    if (recentMedication) {
                        OutlinedTextField(
                            value = medicationDetails,
                            onValueChange = { medicationDetails = it },
                            label = { Text("Medication / Treatment Details") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    ScreeningToggleRow(
                        label = "Tattoo or piercing in last 6 months?",
                        checked = tattooRecent,
                        onCheckedChange = { tattooRecent = it }
                    )
                    ScreeningToggleRow(
                        label = "Major surgery in last 6 months?",
                        checked = recentSurgery,
                        onCheckedChange = { recentSurgery = it }
                    )
                    ScreeningToggleRow(
                        label = "Chronic medical condition?",
                        checked = chronicIllness,
                        onCheckedChange = { chronicIllness = it }
                    )

                    if (formError != null) {
                        Text(
                            text = formError!!,
                            fontSize = 12.sp,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedAge = ageInput.trim().toIntOrNull()
                        val parsedWeight = weightInput.trim().toDoubleOrNull()
                        if (dobInput.isBlank() && parsedAge == null) {
                            formError = "Please enter your age or date of birth."
                            return@Button
                        }
                        if (parsedWeight == null || parsedWeight <= 0.0) {
                            formError = "Please enter your weight in kg."
                            return@Button
                        }
                        formError = null
                        viewModel.submitEligibilityCheck(
                            payload = EligibilityCheckRequestDto(
                                dateOfBirth = dobInput.trim().ifBlank { null },
                                age = parsedAge,
                                weightKg = parsedWeight,
                                feelingWellToday = feelingWell,
                                recentIllness = recentIllness,
                                recentMedication = recentMedication,
                                medicationDetails = medicationDetails.trim().ifBlank { null },
                                tattooInLast6Months = tattooRecent,
                                recentSurgery = recentSurgery,
                                chronicIllness = chronicIllness
                            ),
                            onSuccess = { showSelfCheckDialog = false },
                            onError = { err -> formError = err }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Assessment", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSelfCheckDialog = false }) {
                    Text("Cancel", color = NeutralMedium)
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "donor_dashboard",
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
                title = "Eligibility checker",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BloodRedLight
            ) {
                Text(
                    text = "QUICK SELF-CHECK",
                    color = BloodRedPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Let's check the basics.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Preliminary self-assessment only. Final eligibility must be determined by qualified medical personnel.",
                fontSize = 15.sp,
                color = NeutralMedium,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading && eligibility == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BloodRedPrimary)
                }
            }

            // Real Data Checklist Values
            val ageText = eligibility?.age?.let { "$it years" } ?: "Not provided"
            val weightText = eligibility?.weightKg?.let {
                val formatted = if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                "$formatted kg"
            } ?: "Not provided"
            val lastDonationText = eligibility?.lastDonationDate?.let { date ->
                val days = eligibility?.daysSinceLastDonation
                if (days != null) "$date  •  $days days ago" else date
            } ?: "No completed donations recorded yet."
            val feelingWellText = when (eligibility?.feelingWellToday) {
                true -> if (eligibility?.recentIllness == true) "Yes  •  recent illness reported" else "Yes  •  no fever or illness"
                false -> "No  •  not feeling well today"
                null -> "Not answered"
            }
            val medicationText = when (eligibility?.recentMedication) {
                false -> "None reported"
                true -> {
                    val details = eligibility?.medicationDetails?.takeIf { it.isNotBlank() }
                    if (details != null) "Yes  •  $details" else "Yes  •  reported"
                }
                null -> "Not answered"
            }

            // Checklist Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    EligibilityCheckRow(
                        title = "Age",
                        answer = ageText,
                        isProvided = eligibility?.age != null
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(
                        title = "Weight",
                        answer = weightText,
                        isProvided = eligibility?.weightKg != null
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(
                        title = "Last donation",
                        answer = lastDonationText,
                        isProvided = eligibility?.lastDonationDate != null
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(
                        title = "Feeling well today?",
                        answer = feelingWellText,
                        isProvided = eligibility?.feelingWellToday != null
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(
                        title = "Recent treatment or medication?",
                        answer = medicationText,
                        isProvided = eligibility?.recentMedication != null
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Honest Assessment Status Banner
            val status = eligibility?.assessmentStatus ?: "INCOMPLETE"
            val bannerMessage = eligibility?.assessmentMessage ?: "Please complete your health information."
            val (bannerBg, bannerTint, bannerIcon) = when (status) {
                "COMPLETED" -> Triple(GreenSuccessLight, GreenSuccess, Icons.Outlined.CheckCircle)
                "NEEDS_REVIEW" -> Triple(Color(0xFFFFFBEB), Color(0xFFD97706), Icons.Outlined.WarningAmber)
                else -> Triple(Color(0xFFF1F5F9), NeutralDark, Icons.Outlined.Info)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bannerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = bannerIcon,
                        contentDescription = null,
                        tint = bannerTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = bannerMessage,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = bannerTint,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = eligibility?.disclaimer
                    ?: "If pregnant, recently unwell, taking medicines or unsure about any answer, contact qualified medical personnel before travelling.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Review with the blood bank",
                onClick = onReviewClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlinedButton(
                text = if (status == "INCOMPLETE") "Complete / Update health info" else "Edit my answers",
                onClick = { showSelfCheckDialog = true },
                textColor = BloodRedPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ScreeningToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = NeutralDark,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BloodRedPrimary
            )
        )
    }
}

@Composable
fun EligibilityCheckRow(
    title: String,
    answer: String,
    isProvided: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (isProvided) Icons.Outlined.CheckCircle else Icons.Outlined.Info,
            contentDescription = null,
            tint = if (isProvided) GreenSuccess else NeutralMedium,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                color = NeutralMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = answer,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isProvided) NeutralDark else NeutralMedium
            )
        }
    }
}
