package com.example.blooddonorfinder3.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.model.RequestStatus
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorDashboardScreen(
    donorName: String,
    donorPhone: String = "",
    donorBloodGroup: String = "O+",
    donorArea: String = "Chennai, Tamil Nadu",
    donorAge: Int = 0,
    donorGender: String = "",
    isAvailable: Boolean,
    onToggleAvailable: (Boolean) -> Unit,
    acceptedRequest: BloodRequest?,
    emergencyRequests: List<BloodRequest> = emptyList(),
    normalRequests: List<BloodRequest> = emptyList(),
    onAcceptRequest: (BloodRequest) -> Unit = {},
    onRejectRequest: (BloodRequest) -> Unit = {},
    onDonorReached: (BloodRequest) -> Unit = {},
    onDonorComplete: (BloodRequest) -> Unit = {},
    feedbackStats: com.example.blooddonorfinder3.data.remote.dto.DonorFeedbackStatsDto? = null,
    onAiBloodGuideClick: () -> Unit = {},
    onSwitchRoleClick: () -> Unit = {},
    onManageAlertsClick: () -> Unit,
    onCheckEligibilityClick: () -> Unit,
    onRequestDetailsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSaveProfile: ((name: String, phone: String, bloodGroup: String, area: String, age: Int?, gender: String?) -> Unit)? = null,
    onLocationPermissionGranted: () -> Unit = {},
    onNavigateBottom: (String) -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    var hasLocationPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPerm = granted
        if (granted) {
            onLocationPermissionGranted()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPerm) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            onLocationPermissionGranted()
        }
    }

    val isGeofenceLive = isAvailable && hasLocationPerm
    val displayArea = if (donorArea.isNotBlank() && !donorArea.contains("Bengaluru", ignoreCase = true)) donorArea else "Chennai, Tamil Nadu"
    val geofenceStatusText = when {
        !hasLocationPerm -> "Location permission required to monitor nearby Chennai emergency requests"
        !isAvailable -> "Availability is paused: Turn on to receive matching requests"
        else -> "Active: Monitoring requests in $displayArea within your alert radius"
    }

    if (showEditDialog) {
        var editName by remember(donorName) { mutableStateOf(donorName) }
        var editPhone by remember(donorPhone) { mutableStateOf(donorPhone) }
        var editBloodGroup by remember(donorBloodGroup) { mutableStateOf(donorBloodGroup.ifBlank { "O+" }) }
        var editArea by remember(displayArea) { mutableStateOf(displayArea) }
        var editAge by remember(donorAge) { mutableStateOf(if (donorAge > 0) donorAge.toString() else "") }
        var editGender by remember(donorGender) { mutableStateOf(donorGender.ifBlank { "Other" }) }
        var ageError by remember { mutableStateOf<String?>(null) }
        var isGroupDropdownExpanded by remember { mutableStateOf(false) }
        var isGenderDropdownExpanded by remember { mutableStateOf(false) }
        val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        val genders = listOf("Male", "Female", "Other")

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    text = "Edit Donor Profile Details",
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
                        onValueChange = { editPhone = it },
                        label = { Text("Mobile Phone Number") },
                        placeholder = { Text("+91 90437 38837") },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = BloodRedPrimary) },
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
                        label = { Text("City Area / Locality") },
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
                            label = { Text("Age (18-65)") },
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
                        val parsedAge = editAge.trim().toIntOrNull()
                        if (editAge.isNotBlank() && (parsedAge == null || parsedAge < 18 || parsedAge > 65)) {
                            ageError = "Donor age must be between 18 and 65."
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
                currentRoute = "donor_dashboard",
                userRole = "Donor",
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
                title = "Donor Dashboard",
                showLogo = true,
                horizontalPadding = 0.dp,
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = onSwitchRoleClick,
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFF1F2),
                            border = BorderStroke(1.dp, Color(0xFFFECDD3))
                        ) {
                            Text(
                                text = "Switch to Recipient",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary,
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

            // Donor Profile Header Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Top: Avatar + Name + Donor Tag + Blood Group + Edit Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(BloodRedLight)
                        ) {
                            Text(
                                text = if (donorName.isNotBlank()) donorName.take(2).uppercase() else "BD",
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary,
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = donorName.ifBlank { "Blood Donor" },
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
                                    color = BloodRedLight
                                ) {
                                    Text(
                                        text = "DONOR",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BloodRedPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${if (donorAge > 0) "$donorAge yrs" else "Age: Not provided"} • ${donorGender.ifBlank { "Not provided" }}",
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
                                text = donorBloodGroup.ifBlank { "O+" },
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

                    // Edit Details Layout: Single neat horizontal row with Phone, Location & Status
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
                                    text = if (donorPhone.isNotBlank()) donorPhone else "No phone",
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

            // ================= AVAILABILITY STATUS TOGGLE =================
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isAvailable) Color(0xFFF0FDF4) else Color(0xFFFFFBEB),
                border = BorderStroke(1.5.dp, if (isAvailable) GreenSuccess else OrangeWarning),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isAvailable) GreenSuccess else OrangeWarning,
                                    modifier = Modifier.size(10.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAvailable) "Available to Donate Blood" else "Currently Unavailable",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAvailable) "Recipients can find you for urgent requests" else "Turn on availability to become discoverable",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }

                        Switch(
                            checked = isAvailable,
                            onCheckedChange = onToggleAvailable,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = GreenSuccess,
                                uncheckedTrackColor = BorderLight
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = if (isAvailable) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = geofenceStatusText,
                            fontSize = 11.sp,
                            color = NeutralMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onManageAlertsClick,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Alert Settings →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BloodRedPrimary)
                        }
                    }
                }
            }

            // ================= ACTIVE ACCEPTED REQUEST (ARRIVAL & COMPLETION) =================
            if (acceptedRequest != null && acceptedRequest.status == RequestStatus.ACCEPTED) {
                val st = acceptedRequest.rawStatus.uppercase()
                val canArrive = st in listOf("ACCEPTED", "DONOR_SELECTED", "TRAVELLING", "REACHED_HOSPITAL")
                val canComplete = st in listOf("DONOR_REACHED", "SCREENING")
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.5.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Accepted Request #${acceptedRequest.id}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEFF6FF)
                            ) {
                                Text(
                                    text = when (st) {
                                        "DONOR_REACHED" -> "Donor Reached"
                                        "AWAITING_RECIPIENT_CONFIRMATION" -> "Awaiting Recipient Confirmation"
                                        else -> "Accepted"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2563EB),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "${acceptedRequest.hospitalName} • Recipient: ${acceptedRequest.recipientName}",
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )
                        if (canArrive) {
                            Button(
                                onClick = { onDonorReached(acceptedRequest) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Text("Reached Destination", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        } else if (canComplete) {
                            Button(
                                onClick = { onDonorComplete(acceptedRequest) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Text("Blood Donated / Complete Donation", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // ================= RECIPIENT FEEDBACK SUMMARY =================
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recipient Feedback",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    if (feedbackStats == null || feedbackStats.totalFeedbackCount == 0) {
                        Text(
                            text = "No feedback yet",
                            fontSize = 13.sp,
                            color = NeutralMedium
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = GreenSuccessLight) {
                                Text(
                                    text = "Positive: ${feedbackStats.positivePercentage}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = BloodRedLight) {
                                Text(
                                    text = "Negative: ${feedbackStats.negativePercentage}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFEF3C7)) {
                                Text(
                                    text = "${feedbackStats.averageRating}★ (${feedbackStats.totalClassifiedCount})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ================= NEARBY EMERGENCY REQUESTS =================
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Emergency,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Nearby Emergency Requests",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BloodRedLight
                    ) {
                        Text(
                            text = "${emergencyRequests.size} Live",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (emergencyRequests.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No active emergency requests in your radius right now.",
                                fontSize = 13.sp,
                                color = NeutralMedium
                            )
                            Text(
                                text = "You will be alerted immediately when a patient needs $donorBloodGroup blood nearby.",
                                fontSize = 12.sp,
                                color = NeutralLight,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        emergencyRequests.forEach { req ->
                            RequestActionCard(
                                request = req,
                                isEmergency = true,
                                onAccept = { onAcceptRequest(req) },
                                onReject = { onRejectRequest(req) },
                                onCallRecipient = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${req.contactPhone}"))
                                    context.startActivity(intent)
                                },
                                onWhatsAppRecipient = {
                                    val clean = req.contactPhone.replace("+", "").replace(" ", "").replace("-", "")
                                    val msg = "Hello, I am a registered $donorBloodGroup blood donor nearby in Chennai regarding request #${req.id} near ${req.hospitalAddress ?: req.hospitalName}. I am available to donate."
                                    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$clean?text=${Uri.encode(msg)}"))
                                    context.startActivity(waIntent)
                                }
                            )
                        }
                    }
                }
            }

            // ================= NORMAL / SCHEDULED BLOOD REQUESTS =================
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Normal / Scheduled Blood Requests",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BloodRedLight
                    ) {
                        Text(
                            text = "${normalRequests.size} Scheduled",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (normalRequests.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No scheduled non-emergency requests currently pending.",
                                fontSize = 13.sp,
                                color = NeutralMedium
                            )
                            Text(
                                text = "Planned surgeries and scheduled requirements will appear here.",
                                fontSize = 12.sp,
                                color = NeutralLight,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        normalRequests.forEach { req ->
                            RequestActionCard(
                                request = req,
                                isEmergency = false,
                                onAccept = { onAcceptRequest(req) },
                                onReject = { onRejectRequest(req) },
                                onCallRecipient = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${req.contactPhone}"))
                                    context.startActivity(intent)
                                },
                                onWhatsAppRecipient = {
                                    val clean = req.contactPhone.replace("+", "").replace(" ", "").replace("-", "")
                                    val msg = "Hello, I am a $donorBloodGroup blood donor responding to scheduled request #${req.id} near ${req.hospitalAddress ?: req.hospitalName}."
                                    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$clean?text=${Uri.encode(msg)}"))
                                    context.startActivity(waIntent)
                                }
                            )
                        }
                    }
                }
            }

            // ================= DONATION ELIGIBILITY & HISTORY =================
            Surface(
                onClick = onCheckEligibilityClick,
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Check Donation Eligibility",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Text(
                            text = "Standard health & interval safety checklist",
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )
                    }
                    Text(text = "→", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BloodRedPrimary)
                }
            }

            // AI Blood Guide Assistant Card
            Surface(
                onClick = onAiBloodGuideClick,
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF5F5),
                border = BorderStroke(1.5.dp, BloodRedLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BloodRedPrimary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Blood Guide",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BloodRedLight
                            ) {
                                Text(
                                    text = "AI Assistant",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ask about recovery times, iron intake, diet & donation rules",
                            fontSize = 12.sp,
                            color = NeutralDark,
                            lineHeight = 16.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ArrowForwardIos,
                        contentDescription = "Open AI Guide",
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RequestActionCard(
    request: BloodRequest,
    isEmergency: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onCallRecipient: () -> Unit,
    onWhatsAppRecipient: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, if (isEmergency) Color(0xFFFECDD3) else BorderLight),
        shadowElevation = 1.dp,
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
                        color = BloodRedPrimary
                    ) {
                        Text(
                            text = "${request.bloodGroup} • ${request.units} Unit${if (request.units > 1) "s" else ""}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BloodRedLight
                    ) {
                        Text(
                            text = if (isEmergency) "EMERGENCY" else "SCHEDULED",
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "#${request.id}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralMedium,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = request.hospitalAddress ?: request.hospitalName,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Text(
                text = "Patient: ${request.patientName ?: request.recipientName} • Needed by ${request.neededByTime}",
                fontSize = 12.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons: 2 clean rows (Accept/Decline and Call/Chat) to avoid text wrapping
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAccept,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Accept", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = NeutralMedium, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Decline", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NeutralMedium, maxLines = 1, softWrap = false)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCallRecipient,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = onWhatsAppRecipient,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("💬 Chat", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
