package com.example.blooddonorfinder3.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipientDashboardScreen(
    recipientName: String,
    recipientPhone: String = "",
    recipientBloodGroup: String = "O+",
    recipientArea: String = "Chennai, Tamil Nadu",
    recipientAge: Int = 0,
    recipientGender: String = "",
    activeRequest: BloodRequest?,
    onFindDonorsClick: () -> Unit,
    onFindHospitalsClick: () -> Unit,
    onCreateEmergencyClick: () -> Unit,
    onCreateNormalClick: () -> Unit = {},
    onAiBloodGuideClick: () -> Unit = {},
    onSwitchRoleClick: () -> Unit = {},
    onTrackRequestClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSaveProfile: ((name: String, phone: String, bloodGroup: String, area: String, age: Int?, gender: String?) -> Unit)? = null,
    onNavigateBottom: (String) -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    val displayArea = if (recipientArea.isNotBlank() && !recipientArea.contains("Bengaluru", ignoreCase = true)) {
        recipientArea
    } else {
        "Chennai, Tamil Nadu"
    }

    if (showEditDialog) {
        var editName by remember(recipientName, showEditDialog) { mutableStateOf(recipientName) }
        var editPhone by remember(recipientPhone, showEditDialog) { mutableStateOf(recipientPhone) }
        var editBloodGroup by remember(recipientBloodGroup, showEditDialog) { mutableStateOf(recipientBloodGroup.ifBlank { "O+" }) }
        var editArea by remember(displayArea, showEditDialog) { mutableStateOf(displayArea) }
        var editAge by remember(recipientAge, showEditDialog) { mutableStateOf(if (recipientAge > 0) recipientAge.toString() else "") }
        var editGender by remember(recipientGender, showEditDialog) { mutableStateOf(recipientGender.ifBlank { "Other" }) }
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
                    text = "Edit Recipient Profile",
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
                        label = { Text("Emergency Contact Phone") },
                        placeholder = { Text("+91 90437 38837") },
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
                            label = { Text("Required Blood Group") },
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
                            bloodGroups.forEach { group ->
                                DropdownMenuItem(
                                    text = { Text(group, fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        editBloodGroup = group
                                        isGroupDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editArea,
                        onValueChange = { editArea = it },
                        label = { Text("Your Location Area in Chennai") },
                        placeholder = { Text("e.g. Poonamallee, Porur, Guindy") },
                        leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BloodRedPrimary) },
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
                        if (editAge.isNotBlank() && (parsedAge == null || parsedAge < 1 || parsedAge > 120)) {
                            ageError = "Age must be between 1 and 120."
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

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "recipient_dashboard",
                userRole = "Recipient",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            AppScreenHeader(
                title = "Recipient Portal",
                showLogo = true,
                horizontalPadding = 0.dp,
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = onSwitchRoleClick,
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Text(
                                text = "Switch to Donor",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2563EB),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = onSettingsClick, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )

            // Recipient Profile Summary Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Top: Avatar + Name + Role Tag + Blood Group + Edit Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDBEAFE))
                        ) {
                            Text(
                                text = if (recipientName.isNotBlank()) recipientName.take(2).uppercase() else "RC",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2563EB),
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recipientName.ifBlank { "Recipient" },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFEFF6FF)
                                ) {
                                    Text(
                                        text = "RECIPIENT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2563EB),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${if (recipientAge > 0) "$recipientAge yrs" else "Age: Not provided"} • ${recipientGender.ifBlank { "Not provided" }}",
                                    fontSize = 11.sp,
                                    color = NeutralMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = recipientBloodGroup.ifBlank { "O+" },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Edit Details Action button aligned in header
                        Surface(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Details",
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Edit",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Edit Details Layout: Single neat horizontal row with Phone & Hospital / Area
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Phone chip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Phone,
                                    contentDescription = null,
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (recipientPhone.isNotBlank()) recipientPhone else "No phone",
                                    fontSize = 11.sp,
                                    color = NeutralDark,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }

                        // Area chip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = displayArea,
                                    fontSize = 11.sp,
                                    color = NeutralDark,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // ================= DASHBOARD ACTIONS (FOUR EQUAL-SIZED CARDS) =================
            Text(
                text = "Dashboard Actions",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            // Row 1: Emergency Blood Request & Normal Blood Request
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Emergency Blood Request
                DashboardActionCard(
                    title = "Emergency Request",
                    subtitle = "Urgent geofence donor broadcast",
                    badge = "URGENT",
                    badgeColor = BloodRedPrimary,
                    icon = Icons.Filled.Emergency,
                    iconTint = BloodRedPrimary,
                    bgColor = Color(0xFFFFF1F2),
                    borderColor = BloodRedPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onCreateEmergencyClick
                )

                // Card 2: Normal Blood Request
                DashboardActionCard(
                    title = "Normal Request",
                    subtitle = "Planned surgery & treatments",
                    badge = "SCHEDULED",
                    badgeColor = Color(0xFF2563EB),
                    icon = Icons.Outlined.Schedule,
                    iconTint = Color(0xFF2563EB),
                    bgColor = Color(0xFFF0F7FF),
                    borderColor = Color(0xFF2563EB),
                    modifier = Modifier.weight(1f),
                    onClick = onCreateNormalClick
                )
            }

            // Row 2: Hospitals & Blood Banks & AI Blood Guide
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 3: Find Nearby Donors
                DashboardActionCard(
                    title = "Nearby Donors",
                    subtitle = "Available donors around you",
                    badge = "ACTIVE",
                    badgeColor = Color(0xFF0D9488),
                    icon = Icons.Outlined.Search,
                    iconTint = Color(0xFF0D9488),
                    bgColor = Color(0xFFF0FDFA),
                    borderColor = Color(0xFF0D9488),
                    modifier = Modifier.weight(1f),
                    onClick = onFindDonorsClick
                )

                // Card 4: AI Blood Guide Assistant
                DashboardActionCard(
                    title = "AI Blood Guide",
                    subtitle = "Ask any blood or health question",
                    badge = "AI SMART",
                    badgeColor = BloodRedPrimary,
                    icon = Icons.Filled.WaterDrop,
                    iconTint = BloodRedPrimary,
                    bgColor = Color(0xFFFFF5F5),
                    borderColor = BloodRedLight,
                    modifier = Modifier.weight(1f),
                    onClick = onAiBloodGuideClick
                )
            }

            // ================= ACTIVE REQUEST REAL-TIME STATUS TRACKER =================
            if (activeRequest != null) {
                Text(
                    text = "Active Blood Request Status",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Surface(
                    onClick = onTrackRequestClick,
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.5.dp, BloodRedPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (activeRequest.urgency.name == "CRITICAL" || activeRequest.urgency.name == "URGENT") BloodRedPrimary else Color(0xFF2563EB)
                                ) {
                                    Text(
                                        text = "${activeRequest.bloodGroup} • ${activeRequest.units} Unit${if (activeRequest.units > 1) "s" else ""}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = GreenSuccessLight
                                ) {
                                    Text(
                                        text = activeRequest.status.name,
                                        color = GreenSuccess,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Track Live →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = activeRequest.hospitalName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Text(
                            text = "Contact: ${activeRequest.contactPhone} • Needed: ${activeRequest.neededByTime}",
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${activeRequest.contactPhone}"))
                                    context.startActivity(intent)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val cleanPhone = activeRequest.contactPhone.replace("+", "").replace(" ", "").replace("-", "")
                                    val msg = "Update regarding blood request #${activeRequest.id} for ${activeRequest.bloodGroup} at ${activeRequest.hospitalName}."
                                    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone?text=${Uri.encode(msg)}"))
                                    context.startActivity(waIntent)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("💬 WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Quick Donor Search Shortcut
            Surface(
                onClick = onFindDonorsClick,
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Browse Compatible Donors Directly",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Text(
                            text = "Filter by blood group and radius across Chennai",
                            fontSize = 11.sp,
                            color = NeutralMedium
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = NeutralMedium,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DashboardActionCard(
    title: String,
    subtitle: String,
    badge: String,
    badgeColor: Color,
    icon: ImageVector,
    iconTint: Color,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.5f)),
        shadowElevation = 2.dp,
        modifier = modifier.height(140.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = NeutralMedium,
                    lineHeight = 14.sp,
                    maxLines = 2
                )
            }
        }
    }
}
