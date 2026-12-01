package com.example.blooddonorfinder3.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SwapHoriz

import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHelpScreen(
    userName: String,
    userPhone: String,
    userBloodGroup: String,
    userArea: String = "Chennai, Tamil Nadu",
    userRole: String = "Recipient",
    userAge: Int = 0,
    userGender: String = "",
    isDemoMode: Boolean = false,
    onToggleDemoMode: (Boolean) -> Unit = {},
    notificationsEnabled: Boolean = true,
    onToggleNotifications: (Boolean) -> Unit = {},
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit,
    onSwitchRole: ((String) -> Unit)? = null,
    onSaveProfile: ((name: String, phone: String, bloodGroup: String, area: String, age: Int?, gender: String?) -> Unit)? = null,
    onNavigateBottom: (String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        var editName by remember(userName, showEditDialog) { mutableStateOf(userName) }
        var editPhone by remember(userPhone, showEditDialog) { mutableStateOf(userPhone) }
        var editBloodGroup by remember(userBloodGroup, showEditDialog) { mutableStateOf(userBloodGroup.ifBlank { "O+" }) }
        var editArea by remember(userArea, showEditDialog) { mutableStateOf(userArea) }
        var editAge by remember(userAge, showEditDialog) { mutableStateOf(if (userAge > 0) userAge.toString() else "") }
        var editGender by remember(userGender, showEditDialog) { mutableStateOf(userGender.ifBlank { "Other" }) }
        var ageError by remember(showEditDialog) { mutableStateOf<String?>(null) }
        var phoneError by remember(showEditDialog) { mutableStateOf<String?>(null) }
        var isGroupDropdownExpanded by remember { mutableStateOf(false) }
        var isGenderDropdownExpanded by remember { mutableStateOf(false) }
        val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        val genders = listOf("Male", "Female", "Other")

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    text = "Edit Profile Details",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = BloodRedPrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = {
                            editPhone = it
                            phoneError = null
                        },
                        label = { Text("Mobile Phone Number") },
                        placeholder = { Text("+91 98401 23456") },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = BloodRedPrimary) },
                        isError = phoneError != null,
                        supportingText = phoneError?.let { err -> { Text(err, color = BloodRedPrimary) } },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = isGroupDropdownExpanded,
                        onExpandedChange = { isGroupDropdownExpanded = !isGroupDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editBloodGroup,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Blood Group") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isGroupDropdownExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = isGroupDropdownExpanded,
                            onDismissRequest = { isGroupDropdownExpanded = false }
                        ) {
                            bloodGroups.forEach { grp ->
                                DropdownMenuItem(
                                    text = { Text(text = grp, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        editBloodGroup = grp
                                        isGroupDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editArea,
                        onValueChange = { editArea = it },
                        label = { Text("Area / City") },
                        placeholder = { Text("e.g. T. Nagar, Chennai") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editAge,
                            onValueChange = {
                                editAge = it.filter { ch -> ch.isDigit() }.take(3)
                                ageError = null
                            },
                            label = { Text("Age") },
                            isError = ageError != null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        ExposedDropdownMenuBox(
                            expanded = isGenderDropdownExpanded,
                            onExpandedChange = { isGenderDropdownExpanded = !isGenderDropdownExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = editGender,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Gender") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isGenderDropdownExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = isGenderDropdownExpanded,
                                onDismissRequest = { isGenderDropdownExpanded = false }
                            ) {
                                genders.forEach { g ->
                                    DropdownMenuItem(
                                        text = { Text(g) },
                                        onClick = {
                                            editGender = g
                                            isGenderDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (ageError != null) {
                        Text(text = ageError!!, color = BloodRedPrimary, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val digits = editPhone.filter { it.isDigit() }
                        if (editPhone.isNotBlank() && digits.length < 10) {
                            phoneError = "Enter a valid mobile number (at least 10 digits)."
                            return@Button
                        }
                        val parsedAge = editAge.trim().toIntOrNull()
                        val minAge = if (userRole.equals("Donor", ignoreCase = true)) 18 else 1
                        val maxAge = if (userRole.equals("Donor", ignoreCase = true)) 65 else 120
                        if (editAge.isNotBlank() && (parsedAge == null || parsedAge < minAge || parsedAge > maxAge)) {
                            ageError = "Age must be between $minAge and $maxAge."
                            return@Button
                        }
                        onSaveProfile?.invoke(
                            editName.trim(),
                            editPhone.trim(),
                            editBloodGroup.trim(),
                            editArea.trim(),
                            parsedAge,
                            editGender
                        )
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = NeutralMedium)
                }
            }
        )
    }
    val context = LocalContext.current

    // Safely compute user initials without crash even if name is blank or has extra spaces
    val userInitials = remember(userName) {
        val clean = userName.trim()
        if (clean.isEmpty()) {
            "BD"
        } else {
            try {
                val words = clean.split("\\s+".toRegex()).filter { it.isNotBlank() }
                when {
                    words.size >= 2 && words[0].isNotEmpty() && words[1].isNotEmpty() -> 
                        "${words[0][0]}${words[1][0]}".uppercase()
                    words.isNotEmpty() && words[0].isNotEmpty() -> 
                        words[0].take(2).uppercase()
                    else -> "BD"
                }
            } catch (_: Exception) {
                "BD"
            }
        }
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = if (userRole.equals("Donor", ignoreCase = true)) "settings" else "home",
                userRole = userRole,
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
                title = "Settings",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // User Profile Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BloodRedLight)
                    ) {
                        Text(
                            text = userInitials,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (userName.isBlank()) "Blood Donor" else userName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (userPhone.isBlank()) "No phone number added" else userPhone,
                            fontSize = 13.sp,
                            color = if (userPhone.isBlank()) OrangeWarning else NeutralMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userArea.ifBlank { "Chennai, Tamil Nadu" },
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${if (userAge > 0) "Age: $userAge yrs" else "Age: Not provided"} • ${userGender.ifBlank { "Not provided" }}",
                            fontSize = 11.sp,
                            color = NeutralMedium
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = if (userBloodGroup.isBlank()) "O+" else userBloodGroup,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = { showEditDialog = true },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit",
                                modifier = Modifier.size(14.dp),
                                tint = BloodRedPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BloodRedPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Active Role Switcher Card
            val isDonor = userRole.equals("Donor", ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDonor) Color(0xFFFFF5F5) else Color(0xFFF0F7FF),
                border = BorderStroke(1.5.dp, if (isDonor) BloodRedPrimary else Color(0xFF2563EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current Active Role",
                                fontSize = 12.sp,
                                color = NeutralMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isDonor) "Blood Donor" else "Blood Recipient",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDonor) BloodRedPrimary else Color(0xFF2563EB)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDonor) BloodRedPrimary else Color(0xFF2563EB),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isDonor) Icons.Filled.WaterDrop else Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isDonor) {
                            "You are registered as a Donor. You receive emergency blood alerts within your radius and can accept donation requests."
                        } else {
                            "You are registered as a Recipient. You can create emergency or normal blood requests and discover compatible donors nearby."
                        },
                        fontSize = 12.sp,
                        color = NeutralMedium,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val nextRole = if (isDonor) "Recipient" else "Donor"
                            onSwitchRole?.invoke(nextRole)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDonor) Color(0xFF2563EB) else BloodRedPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDonor) "Switch to Blood Recipient (I Need Blood)" else "Switch to Blood Donor",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 1: App Preferences
            Text(
                text = "Preferences",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Demo Mode Switch
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Science,
                            contentDescription = "Demo Mode",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Demo Mode",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Include virtual donors & live movements for viva/testing",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                        Switch(
                            checked = isDemoMode,
                            onCheckedChange = onToggleDemoMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BloodRedPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Push Notifications Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Push Notifications",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Receive instant geofence & emergency alerts",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BloodRedPrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Permissions
            Text(
                text = "Permissions & System",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Open App Permission Settings Button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        try {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Could not open settings: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = "App Permissions",
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Open App Permission Settings",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Manage Location (Allow all the time) & Notifications",
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                        contentDescription = null,
                        tint = NeutralLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 3: About
            Text(
                text = "About",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppLogoImage(size = 48.dp, cornerRadius = 12.dp)
                        Column {
                            Text(
                                text = "Blood Donor Finder",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary
                            )
                            Text(
                                text = "Version 1.0.0 · Find. Connect. Save Lives.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = NeutralDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Real-time emergency blood donor matching network connecting patients with compatible donors within 10 km using OpenStreetMap & Haversine geofencing.",
                        fontSize = 12.sp,
                        color = NeutralMedium,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Emergency helpline: 112 / 108",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BloodRedPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Log Out Button
            SecondaryOutlinedButton(
                text = "Log out",
                icon = Icons.AutoMirrored.Outlined.Logout,
                onClick = onLogoutClick,
                textColor = BloodRedPrimary
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
