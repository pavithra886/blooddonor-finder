package com.example.blooddonorfinder3.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Search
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
import com.example.blooddonorfinder3.model.HospitalFacility
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindHospitalsScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val context = LocalContext.current
    val deviceLat by viewModel.deviceLat.collectAsState()
    val deviceLng by viewModel.deviceLng.collectAsState()
    val deviceArea by viewModel.deviceArea.collectAsState()
    val isLocationLoading by viewModel.isLocationLoading.collectAsState()
    val userRole by viewModel.userRole.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Hospitals", "Blood banks", "Multi-speciality", "Government", "Private"
    var isMapView by remember { mutableStateOf(false) }
    var selectedFacility by remember { mutableStateOf<HospitalFacility?>(null) }

    val filters = listOf("All", "Hospitals", "Blood banks", "Multi-speciality", "Government", "Private")

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = fineGranted || coarseGranted
        if (hasLocationPermission) {
            viewModel.fetchDeviceLocation(context)
            viewModel.loadFacilities(
                lat = deviceLat,
                lng = deviceLng,
                query = searchQuery.ifBlank { null },
                category = if (selectedFilter == "All") null else selectedFilter
            )
        }
    }

    fun triggerSearch() {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            viewModel.fetchDeviceLocation(context)
        }
        viewModel.loadFacilities(
            lat = deviceLat,
            lng = deviceLng,
            query = searchQuery.ifBlank { null },
            category = if (selectedFilter == "All") null else selectedFilter
        )
    }

    LaunchedEffect(selectedFilter) {
        viewModel.loadFacilities(
            lat = deviceLat,
            lng = deviceLng,
            query = searchQuery.ifBlank { null },
            category = if (selectedFilter == "All") null else selectedFilter
        )
    }

    // Filter and sort facilities from nearest to farthest
    val facilities = remember(viewModel.hospitalList, selectedFilter, searchQuery) {
        val list = viewModel.hospitalList
        list.sortedBy { it.distanceKm }
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "find_hospitals",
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
        ) {
            // Header
            AppScreenHeader(
                title = "Nearby Hospitals & Blood Banks",
                onBackClick = onBackClick
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Prominent GPS Search Button
                Button(
                    onClick = { triggerSearch() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isLocationLoading) "DETECTING LOCATION..." else "SEARCH NEARBY HOSPITALS & BLOOD BANKS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // GPS Location Pill & Refresh indicator
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (hasLocationPermission) GreenSuccessLight else Color(0xFFF3F4F6),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (hasLocationPermission) GreenSuccess else NeutralMedium,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasLocationPermission) {
                                    "GPS Active: ${deviceArea.ifBlank { "Chennai" }} (%.4f, %.4f)".format(deviceLat, deviceLng)
                                } else {
                                    "Location: Manual / Approximate (Chennai)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (hasLocationPermission) GreenSuccess else NeutralDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BloodRedLight,
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            Text(
                                text = "${facilities.size} Found",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Manual Search Text Field (Area or Hospital name fallback)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.loadFacilities(
                            lat = deviceLat,
                            lng = deviceLng,
                            query = it.ifBlank { null },
                            category = if (selectedFilter == "All") null else selectedFilter
                        )
                    },
                    placeholder = { Text("Search by hospital name or area (e.g. Adyar, Apollo)", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Filter Chips Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        val isSelected = selectedFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilter = filter },
                            label = { Text(text = filter, fontSize = 12.sp) },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // View Toggle: List View vs Map View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Results sorted by distance",
                        fontSize = 12.sp,
                        color = NeutralMedium
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceVariant
                    ) {
                        Row(modifier = Modifier.padding(2.dp)) {
                            Surface(
                                onClick = { isMapView = false },
                                shape = RoundedCornerShape(8.dp),
                                color = if (!isMapView) Color.White else Color.Transparent,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.List,
                                        contentDescription = "List",
                                        tint = if (!isMapView) BloodRedPrimary else NeutralMedium,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "List",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!isMapView) BloodRedPrimary else NeutralMedium
                                    )
                                }
                            }

                            Surface(
                                onClick = { isMapView = true },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isMapView) Color.White else Color.Transparent,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = "Map",
                                        tint = if (isMapView) BloodRedPrimary else NeutralMedium,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Map",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMapView) BloodRedPrimary else NeutralMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Content Area: List View or Map View
            if (isMapView) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    OsmMapView(
                        modifier = Modifier.fillMaxSize(),
                        recipientLat = deviceLat,
                        recipientLng = deviceLng,
                        recipientName = "Your GPS Location",
                        recipientAddress = deviceArea.ifBlank { "Chennai, Tamil Nadu" },
                        hospitalLat = selectedFacility?.lat ?: facilities.firstOrNull()?.lat,
                        hospitalLng = selectedFacility?.lng ?: facilities.firstOrNull()?.lng,
                        hospitalName = selectedFacility?.name ?: facilities.firstOrNull()?.name,
                        hospitalAddress = selectedFacility?.address ?: facilities.firstOrNull()?.address,
                        radiusKm = 15.0
                    )

                    // Facility Bottom Card if selected
                    val focused = selectedFacility ?: facilities.firstOrNull()
                    if (focused != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderLight),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = focused.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = NeutralDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = BloodRedLight
                                    ) {
                                        Text(
                                            text = "${focused.distanceKm} km",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = BloodRedPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = focused.address,
                                    fontSize = 12.sp,
                                    color = NeutralMedium,
                                    maxLines = 2
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${focused.phone}"))
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Call", fontSize = 13.sp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val uri = Uri.parse("geo:${focused.lat},${focused.lng}?q=${Uri.encode(focused.name)}")
                                            val intent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(intent)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Directions", fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // List View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(facilities, key = { it.id }) { facility ->
                        FacilityItemCard(
                            facility = facility,
                            onCallClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${facility.phone}"))
                                context.startActivity(intent)
                            },
                            onDirectionsClick = {
                                val uri = Uri.parse("geo:${facility.lat},${facility.lng}?q=${Uri.encode(facility.name)}")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                context.startActivity(intent)
                            },
                            onCardClick = {
                                selectedFacility = facility
                                isMapView = true
                            }
                        )
                    }

                    if (facilities.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, BorderLight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocalHospital,
                                        contentDescription = null,
                                        tint = NeutralMedium,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No facilities found matching filter",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = NeutralDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Try clearing search keywords or switching filters to 'All'.",
                                        fontSize = 13.sp,
                                        color = NeutralMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FacilityItemCard(
    facility: HospitalFacility,
    onCallClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Facility Name & Distance Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = facility.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                facility.category.contains("Govt", ignoreCase = true) -> Color(0xFFFEF3C7)
                                facility.type.contains("Blood Bank", ignoreCase = true) -> BloodRedLight
                                else -> Color(0xFFEFF6FF)
                            }
                        ) {
                            Text(
                                text = facility.category.ifBlank { facility.type },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    facility.category.contains("Govt", ignoreCase = true) -> Color(0xFF92400E)
                                    facility.type.contains("Blood Bank", ignoreCase = true) -> BloodRedPrimary
                                    else -> Color(0xFF1D4ED8)
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = "• ${facility.openHours}",
                            fontSize = 12.sp,
                            color = NeutralMedium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BloodRedLight
                ) {
                    Text(
                        text = "${facility.distanceKm} km",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Address
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = NeutralMedium,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = facility.address,
                    fontSize = 13.sp,
                    color = NeutralMedium,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Phone number
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = NeutralMedium,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = facility.phone,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = NeutralDark
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: Call & Directions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Call", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = onDirectionsClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2563EB)),
                    border = BorderStroke(1.dp, Color(0xFF2563EB)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Directions,
                        contentDescription = null,
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Directions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
            }
        }
    }
}

