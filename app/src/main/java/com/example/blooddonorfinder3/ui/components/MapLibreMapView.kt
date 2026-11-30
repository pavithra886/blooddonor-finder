package com.example.blooddonorfinder3.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.blooddonorfinder3.BuildConfig
import com.example.blooddonorfinder3.data.remote.dto.MatchedDonorDto
import com.example.blooddonorfinder3.model.Donor
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolygonOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import kotlin.math.cos
import kotlin.math.sin

private const val TAG = "MapLibreMapView"

enum class MapTileType {
    ESRI_SATELLITE,
    ESRI_HYBRID,
    CARTO_VOYAGER
}

object MapLibreStyles {
    // Official Esri ArcGIS World Imagery & Reference Endpoints
    const val ESRI_WORLD_IMAGERY_URL = "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
    const val ESRI_BOUNDARIES_PLACES_URL = "https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}"
    const val ESRI_TRANSPORTATION_URL = "https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Transportation/MapServer/tile/{z}/{y}/{x}"

    // Official Esri ArcGIS Basemap Styles API v2 (used when token is provided)
    const val ARCGIS_BASEMAP_V2_BASE = "https://basemapstyles-api.arcgis.com/arcgis/rest/services/styles/v2/styles"

    // Official Carto Voyager Vector & Raster Endpoints
    const val CARTO_VECTOR_STYLE_URL = "https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json"
    const val CARTO_RASTER_URL = "https://basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png"
    const val DEFAULT_CARTO_KEY = "cb1_5foc_1_7205b705f2539abbc0da030b"

    const val ESRI_ATTRIBUTION = "Sources: Esri, Maxar, Earthstar Geographics, and the GIS User Community."
    const val CARTO_ATTRIBUTION = "© CARTO, © OpenStreetMap contributors"

    fun getStyleBuilder(
        mapType: MapTileType,
        cartoApiKey: String = "",
        esriApiKey: String = ""
    ): Pair<Style.Builder, String> {
        val resolvedCartoKey = cartoApiKey.ifBlank { DEFAULT_CARTO_KEY }
        return when (mapType) {
            MapTileType.ESRI_SATELLITE -> {
                if (esriApiKey.isNotBlank()) {
                    val url = "$ARCGIS_BASEMAP_V2_BASE/arcgis/imagery?token=$esriApiKey"
                    Log.d(TAG, "Loading ArcGIS Basemap Styles v2 Imagery with token from: $url")
                    Pair(Style.Builder().fromUri(url), "ArcGIS v2 Imagery")
                } else {
                    Log.d(TAG, "Loading Esri World Imagery (Direct raster 256px)")
                    Pair(Style.Builder().fromJson(getDirectEsriWorldImageryJson(withLabels = false)), "Esri World Imagery Satellite")
                }
            }
            MapTileType.ESRI_HYBRID -> {
                if (esriApiKey.isNotBlank()) {
                    val url = "$ARCGIS_BASEMAP_V2_BASE/arcgis/imagery/labels?token=$esriApiKey"
                    Log.d(TAG, "Loading ArcGIS Basemap Styles v2 Hybrid with token from: $url")
                    Pair(Style.Builder().fromUri(url), "ArcGIS v2 Hybrid")
                } else {
                    Log.d(TAG, "Loading Esri World Imagery Hybrid (Direct raster 256px + Places & Roads Labels)")
                    Pair(Style.Builder().fromJson(getDirectEsriWorldImageryJson(withLabels = true)), "Esri Satellite + Hybrid Labels")
                }
            }
            MapTileType.CARTO_VOYAGER -> {
                Log.d(TAG, "Loading Carto Voyager Street raster basemap with API key")
                Pair(Style.Builder().fromJson(getCartoStyle(resolvedCartoKey)), "Carto Street Basemap")
            }
        }
    }

    fun getDirectEsriWorldImageryJson(withLabels: Boolean = false): String {
        return if (withLabels) {
            """
            {
              "version": 8,
              "name": "EsriWorldImageryHybrid",
              "sources": {
                "esri-satellite": {
                  "type": "raster",
                  "tiles": ["$ESRI_WORLD_IMAGERY_URL"],
                  "tileSize": 256,
                  "attribution": "$ESRI_ATTRIBUTION"
                },
                "esri-boundaries": {
                  "type": "raster",
                  "tiles": ["$ESRI_BOUNDARIES_PLACES_URL"],
                  "tileSize": 256
                },
                "esri-transportation": {
                  "type": "raster",
                  "tiles": ["$ESRI_TRANSPORTATION_URL"],
                  "tileSize": 256
                }
              },
              "layers": [
                {
                  "id": "esri-imagery-layer",
                  "type": "raster",
                  "source": "esri-satellite",
                  "minzoom": 0,
                  "maxzoom": 19
                },
                {
                  "id": "esri-transportation-layer",
                  "type": "raster",
                  "source": "esri-transportation",
                  "minzoom": 0,
                  "maxzoom": 19
                },
                {
                  "id": "esri-boundaries-layer",
                  "type": "raster",
                  "source": "esri-boundaries",
                  "minzoom": 0,
                  "maxzoom": 19
                }
              ]
            }
            """.trimIndent()
        } else {
            """
            {
              "version": 8,
              "name": "EsriWorldImagerySatellite",
              "sources": {
                "esri-satellite": {
                  "type": "raster",
                  "tiles": ["$ESRI_WORLD_IMAGERY_URL"],
                  "tileSize": 256,
                  "attribution": "$ESRI_ATTRIBUTION"
                }
              },
              "layers": [
                {
                  "id": "esri-imagery-layer",
                  "type": "raster",
                  "source": "esri-satellite",
                  "minzoom": 0,
                  "maxzoom": 19
                }
              ]
            }
            """.trimIndent()
        }
    }

    fun getCartoStyle(key: String = ""): String {
        val query = if (key.isNotBlank()) "?key=$key" else ""
        return """
        {
          "version": 8,
          "name": "CartoVoyager",
          "sources": {
            "carto-raster": {
              "type": "raster",
              "tiles": [
                "https://basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png$query",
                "https://a.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png$query",
                "https://b.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png$query",
                "https://c.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png$query",
                "https://d.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png$query"
              ],
              "tileSize": 256,
              "attribution": "$CARTO_ATTRIBUTION"
            }
          },
          "layers": [
            {
              "id": "carto-layer",
              "type": "raster",
              "source": "carto-raster",
              "minzoom": 0,
              "maxzoom": 20
            }
          ]
        }
        """.trimIndent()
    }
}

@Composable
fun MapLibreMapView(
    modifier: Modifier = Modifier,
    recipientLat: Double = 13.0827,
    recipientLng: Double = 80.2707,
    recipientName: String = "Recipient Location (You)",
    recipientAddress: String? = null,
    radiusKm: Double = 10.0,
    donors: List<MatchedDonorDto> = emptyList(),
    donorList: List<Donor> = emptyList(),
    selectedDonorId: String? = null,
    liveTrackingActive: Boolean = false,
    liveTrackingDonorLat: Double? = null,
    liveTrackingDonorLng: Double? = null,
    liveTrackingDonorName: String? = null,
    onDonorClick: (MatchedDonorDto) -> Unit = {},
    onDonorSelected: (Donor) -> Unit = {}
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        try {
            MapLibre.getInstance(context)
        } catch (e: Exception) {
            Log.e(TAG, "MapLibre.getInstance error: ${e.message}")
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedMapType by remember { mutableStateOf(MapTileType.ESRI_SATELLITE) }
    var mapLibreMapInstance by remember { mutableStateOf<MapLibreMap?>(null) }
    var isMapLoading by remember { mutableStateOf(true) }
    var mapLoadError by remember { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableStateOf(0) }

    val primaryCenter = remember(recipientLat, recipientLng) {
        LatLng(recipientLat, recipientLng)
    }

    val esriApiKey = BuildConfig.ESRI_API_KEY
    val cartoApiKey = BuildConfig.CARTO_API_KEY.ifBlank { BuildConfig.MAP_API_KEY }

    // MapView instance remembered across recompositions
    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
            onStart()
            onResume()
        }
    }

    // Forward Android lifecycle events to MapLibre MapView
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                mapView.onPause()
                mapView.onStop()
                mapView.onDestroy()
            } catch (_: Exception) {}
        }
    }

    // Style loader: only triggers when mapType, apiKey, or reloadTrigger changes
    LaunchedEffect(mapLibreMapInstance, selectedMapType, cartoApiKey, esriApiKey, reloadTrigger) {
        val map = mapLibreMapInstance ?: return@LaunchedEffect
        isMapLoading = true
        mapLoadError = null
        try {
            val (styleBuilder, _) = MapLibreStyles.getStyleBuilder(
                mapType = selectedMapType,
                cartoApiKey = cartoApiKey,
                esriApiKey = esriApiKey
            )
            map.setStyle(styleBuilder) {
                isMapLoading = false
                mapLoadError = null
                updateMapOverlays(
                    context = context,
                    map = map,
                    center = primaryCenter,
                    radiusKm = radiusKm,
                    recipientName = recipientName,
                    recipientAddress = recipientAddress,
                    donors = donors,
                    donorList = donorList,
                    selectedDonorId = selectedDonorId,
                    liveTrackingActive = liveTrackingActive,
                    liveTrackingDonorLat = liveTrackingDonorLat,
                    liveTrackingDonorLng = liveTrackingDonorLng,
                    liveTrackingDonorName = liveTrackingDonorName,
                    onDonorClick = onDonorClick,
                    onDonorSelected = onDonorSelected
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error applying map style: ${e.message}", e)
            isMapLoading = false
            mapLoadError = "Could not load map tiles. Please check your internet connection."
        }
    }

    // Overlay updater: updates markers and geofence circle without resetting the map style
    LaunchedEffect(
        primaryCenter,
        radiusKm,
        donors,
        donorList,
        selectedDonorId,
        liveTrackingActive,
        liveTrackingDonorLat,
        liveTrackingDonorLng,
        mapLibreMapInstance,
        isMapLoading
    ) {
        val map = mapLibreMapInstance ?: return@LaunchedEffect
        if (!isMapLoading && map.style != null) {
            updateMapOverlays(
                context = context,
                map = map,
                center = primaryCenter,
                radiusKm = radiusKm,
                recipientName = recipientName,
                recipientAddress = recipientAddress,
                donors = donors,
                donorList = donorList,
                selectedDonorId = selectedDonorId,
                liveTrackingActive = liveTrackingActive,
                liveTrackingDonorLat = liveTrackingDonorLat,
                liveTrackingDonorLng = liveTrackingDonorLng,
                liveTrackingDonorName = liveTrackingDonorName,
                onDonorClick = onDonorClick,
                onDonorSelected = onDonorSelected
            )
        }
    }

    val (_, currentProviderLabel) = remember(selectedMapType, cartoApiKey, esriApiKey) {
        MapLibreStyles.getStyleBuilder(
            mapType = selectedMapType,
            cartoApiKey = cartoApiKey,
            esriApiKey = esriApiKey
        )
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                mapView.apply {
                    getMapAsync { map ->
                        mapLibreMapInstance = map
                    }
                }
            }
        )

        // Loading Overlay
        if (isMapLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE61E293B)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(34.dp),
                        strokeWidth = 3.dp,
                        color = Color.White
                    )
                    Text(
                        text = "Loading $currentProviderLabel...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }

        // Error & Retry Overlay (handles network disconnects)
        if (mapLoadError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF00F172A))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Map Error",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = mapLoadError ?: "Failed to load satellite imagery.",
                        fontSize = 13.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            mapLoadError = null
                            isMapLoading = true
                            reloadTrigger++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry Connection")
                    }
                }
            }
        }

        // Step 3: Satellite, Hybrid, and Street Map Type Selector
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xCC0F172A),
            shadowElevation = 6.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40FFFFFF)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // 1. Satellite View (Default)
                val isEsriSat = selectedMapType == MapTileType.ESRI_SATELLITE
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isEsriSat) Color(0xFF16A34A) else Color.Transparent,
                    modifier = Modifier.clickable { selectedMapType = MapTileType.ESRI_SATELLITE }
                ) {
                    Text(
                        text = "Satellite",
                        fontSize = 11.sp,
                        fontWeight = if (isEsriSat) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                // 2. Hybrid View (Satellite + Labels & Roads)
                val isEsriHybrid = selectedMapType == MapTileType.ESRI_HYBRID
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isEsriHybrid) Color(0xFFD97706) else Color.Transparent,
                    modifier = Modifier.clickable { selectedMapType = MapTileType.ESRI_HYBRID }
                ) {
                    Text(
                        text = "Hybrid",
                        fontSize = 11.sp,
                        fontWeight = if (isEsriHybrid) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                // 3. Street View (Carto)
                val isCarto = selectedMapType == MapTileType.CARTO_VOYAGER
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCarto) Color(0xFF2563EB) else Color.Transparent,
                    modifier = Modifier.clickable { selectedMapType = MapTileType.CARTO_VOYAGER }
                ) {
                    Text(
                        text = "Street",
                        fontSize = 11.sp,
                        fontWeight = if (isCarto) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Esri Attribution Banner (Bottom Left)
        Surface(
            shape = RoundedCornerShape(topEnd = 6.dp),
            color = Color(0xCC000000),
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = if (selectedMapType == MapTileType.CARTO_VOYAGER) MapLibreStyles.CARTO_ATTRIBUTION else MapLibreStyles.ESRI_ATTRIBUTION,
                fontSize = 8.5.sp,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                maxLines = 1
            )
        }

        // Floating Map Controls: Zoom in, Zoom out, Current location (Bottom Right)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    mapLibreMapInstance?.animateCamera(
                        CameraUpdateFactory.newLatLng(primaryCenter)
                    )
                },
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                containerColor = Color.White,
                contentColor = Color(0xFF2563EB)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Current location - Re-center on recipient",
                    modifier = Modifier.size(18.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    mapLibreMapInstance?.animateCamera(CameraUpdateFactory.zoomIn())
                },
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                containerColor = Color.White,
                contentColor = Color(0xFF1E293B)
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomIn,
                    contentDescription = "Zoom In",
                    modifier = Modifier.size(18.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    mapLibreMapInstance?.animateCamera(CameraUpdateFactory.zoomOut())
                },
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                containerColor = Color.White,
                contentColor = Color(0xFF1E293B)
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomOut,
                    contentDescription = "Zoom Out",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Updates markers, circular geofence radius polygon, and camera on the MapLibreMap instance
 */
private fun updateMapOverlays(
    context: Context,
    map: MapLibreMap,
    center: LatLng,
    radiusKm: Double,
    recipientName: String,
    recipientAddress: String?,
    donors: List<MatchedDonorDto>,
    donorList: List<Donor>,
    selectedDonorId: String?,
    liveTrackingActive: Boolean,
    liveTrackingDonorLat: Double?,
    liveTrackingDonorLng: Double?,
    liveTrackingDonorName: String?,
    onDonorClick: (MatchedDonorDto) -> Unit,
    onDonorSelected: (Donor) -> Unit
) {
    map.clear()
    val hasValidCenter = (center.latitude != 0.0 || center.longitude != 0.0)

    // 1. Draw circular search geofence polygon around fixed recipient center
    if (hasValidCenter && radiusKm > 0.0) {
        val circlePoints = generateCirclePoints(center.latitude, center.longitude, radiusKm)
        val polygonOptions = PolygonOptions()
            .addAll(circlePoints)
            .fillColor(android.graphics.Color.argb(32, 220, 38, 38))
            .strokeColor(android.graphics.Color.argb(220, 220, 38, 38))
        map.addPolygon(polygonOptions)
    }

    val iconFactory = IconFactory.getInstance(context)
    val matchedMarkerMap = HashMap<Long, MatchedDonorDto>()
    val domainMarkerMap = HashMap<Long, Donor>()

    // 2. Fixed Recipient Marker (Blue Pin at actual recipient GPS position)
    if (hasValidCenter) {
        val recipientBitmap = createPinBitmap(
            bgColor = android.graphics.Color.rgb(37, 99, 235),
            label = "YOU",
            badge = "📍"
        )
        val recipientIcon = iconFactory.fromBitmap(recipientBitmap)
        map.addMarker(
            MarkerOptions()
                .position(center)
                .title(recipientName)
                .snippet(recipientAddress ?: "Your Current GPS Location")
                .icon(recipientIcon)
        )
    }

    // 3. Genuine Matched Donor Markers from backend
    val validMatched = donors.filter { it.lat != 0.0 || it.lng != 0.0 }
    val nearestMatchedId = validMatched.minByOrNull { it.distanceKm }?.donorId

    validMatched.forEach { donor ->
        val isSelected = (selectedDonorId != null && selectedDonorId == donor.donorId.toString()) || donor.status == "SELECTED"
        val isNearest = (donor.donorId == nearestMatchedId)
        val isAccepted = donor.status == "ACCEPTED"
        val pinColor = when {
            isSelected -> android.graphics.Color.rgb(37, 99, 235) // Blue for selected
            isNearest -> android.graphics.Color.rgb(16, 185, 129) // Emerald green for nearest compatible donor
            isAccepted -> android.graphics.Color.rgb(22, 163, 74) // Green for accepted
            else -> android.graphics.Color.rgb(234, 88, 12) // Orange for other compatible donors
        }

        val badgeText = when {
            donor.isDemo -> "DEMO"
            isNearest -> "★"
            else -> null
        }
        val distLabel = com.example.blooddonorfinder3.location.LocationHelper.formatDistance(donor.distanceKm)
        val nearestTag = if (isNearest) "★ Nearest • " else ""

        val pinBmp = createPinBitmap(
            bgColor = pinColor,
            label = donor.bloodGroup,
            badge = badgeText
        )
        val marker = map.addMarker(
            MarkerOptions()
                .position(LatLng(donor.lat, donor.lng))
                .title("${donor.fullName} (${donor.bloodGroup})")
                .snippet("${nearestTag}${donor.areaName} • $distLabel away")
                .icon(iconFactory.fromBitmap(pinBmp))
        )
        matchedMarkerMap[marker.id] = donor
    }

    // 4. Domain Donor Markers (if MatchedDonorDto list is empty)
    val validDomain = if (donors.isEmpty()) {
        donorList.filter { (it.lat ?: 0.0) != 0.0 || (it.lng ?: 0.0) != 0.0 }
    } else {
        emptyList()
    }
    val nearestDomainId = validDomain.filter { it.hasDistance }.minByOrNull { it.distanceKm }?.id
        ?: validDomain.firstOrNull()?.id

    validDomain.forEach { d ->
        val dLat = d.lat!!
        val dLng = d.lng!!
        val isSelected = selectedDonorId == d.id
        val isNearest = (d.id == nearestDomainId)
        val pinColor = when {
            isSelected -> android.graphics.Color.rgb(37, 99, 235)
            isNearest -> android.graphics.Color.rgb(16, 185, 129) // Emerald green for nearest donor
            else -> android.graphics.Color.rgb(220, 38, 38)
        }

        val distLabel = if (d.hasDistance) {
            "${com.example.blooddonorfinder3.location.LocationHelper.formatDistance(d.distanceKm)} away"
        } else {
            "Distance unavailable"
        }
        val availText = if (d.isAvailable) "Available" else "Unavailable"
        val nearestTag = if (isNearest) "★ Nearest • " else ""

        val pinBmp = createPinBitmap(
            bgColor = pinColor,
            label = d.bloodGroup,
            badge = if (isNearest) "★" else "🩸"
        )
        val marker = map.addMarker(
            MarkerOptions()
                .position(LatLng(dLat, dLng))
                .title("${d.name} (${d.bloodGroup})")
                .snippet("${nearestTag}$availText • $distLabel")
                .icon(iconFactory.fromBitmap(pinBmp))
        )
        domainMarkerMap[marker.id] = d
    }

    map.setOnMarkerClickListener { marker ->
        matchedMarkerMap[marker.id]?.let { onDonorClick(it) }
        domainMarkerMap[marker.id]?.let { onDonorSelected(it) }
        false
    }

    // 5. Consented Live Moving Donor GPS Marker
    if (liveTrackingActive && liveTrackingDonorLat != null && liveTrackingDonorLng != null && liveTrackingDonorLat > 0.0) {
        val livePinBmp = createPinBitmap(
            bgColor = android.graphics.Color.rgb(16, 185, 129),
            label = "LIVE",
            badge = "🟢"
        )
        map.addMarker(
            MarkerOptions()
                .position(LatLng(liveTrackingDonorLat, liveTrackingDonorLng))
                .title("🔴 LIVE: ${liveTrackingDonorName ?: "Donor"}")
                .snippet("Live consented GPS tracking")
                .icon(iconFactory.fromBitmap(livePinBmp))
        )
    }

    // Camera framing: focus specific donor if selected, else fit recipient + all matching donors without over-zooming
    val donorPoints: List<LatLng> = if (validMatched.isNotEmpty()) {
        validMatched.map { LatLng(it.lat, it.lng) }
    } else {
        validDomain.map { LatLng(it.lat!!, it.lng!!) }
    }
    val selectedMatch = selectedDonorId?.let { selId ->
        validMatched.find { it.donorId.toString() == selId }
    }
    val selectedDomain = selectedDonorId?.let { selId ->
        validDomain.find { it.id == selId }
    }

    if (selectedMatch != null) {
        val cameraPosition = CameraPosition.Builder()
            .target(LatLng(selectedMatch.lat, selectedMatch.lng))
            .zoom(14.5)
            .build()
        map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    } else if (selectedDomain != null) {
        val cameraPosition = CameraPosition.Builder()
            .target(LatLng(selectedDomain.lat!!, selectedDomain.lng!!))
            .zoom(14.5)
            .build()
        map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    } else if (hasValidCenter && donorPoints.isNotEmpty()) {
        val boundsBuilder = LatLngBounds.Builder().include(center)
        donorPoints.forEach { pt -> boundsBuilder.include(pt) }
        val bounds = boundsBuilder.build()
        val span = kotlin.math.max(bounds.latitudeSpan, bounds.longitudeSpan)
        if (span < 0.002) {
            val cameraPosition = CameraPosition.Builder()
                .target(bounds.center)
                .zoom(14.5)
                .build()
            map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
        } else {
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 110))
        }
    } else {
        val targetZoom = when {
            radiusKm <= 5.0 -> 13.5
            radiusKm <= 12.0 -> 12.5
            radiusKm <= 25.0 -> 11.5
            radiusKm <= 35.0 -> 10.8
            radiusKm <= 50.0 -> 10.0
            else -> 9.5
        }
        val cameraPosition = CameraPosition.Builder()
            .target(center)
            .zoom(targetZoom)
            .build()
        map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    }
}

/**
 * Generates polygon coordinates forming a circle for geofence visual indication
 */
private fun generateCirclePoints(centerLat: Double, centerLng: Double, radiusKm: Double, points: Int = 48): List<LatLng> {
    val list = ArrayList<LatLng>(points)
    val earthRadiusKm = 6371.0
    val latRad = Math.toRadians(centerLat)
    val lngRad = Math.toRadians(centerLng)
    val dByR = radiusKm / earthRadiusKm

    for (i in 0 until points) {
        val bearing = 2.0 * Math.PI * i / points
        val pLat = Math.asin(sin(latRad) * cos(dByR) + cos(latRad) * sin(dByR) * cos(bearing))
        val pLng = lngRad + Math.atan2(
            sin(bearing) * sin(dByR) * cos(latRad),
            cos(dByR) - sin(latRad) * sin(pLat)
        )
        list.add(LatLng(Math.toDegrees(pLat), Math.toDegrees(pLng)))
    }
    return list
}

/**
 * Creates custom pin bitmap for MapLibre Marker
 */
private fun createPinBitmap(
    bgColor: Int,
    label: String,
    badge: String? = null
): Bitmap {
    val width = 90
    val height = 110
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = bgColor
        style = Paint.Style.FILL
    }

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(50, 0, 0, 0)
        style = Paint.Style.FILL
    }

    // Shadow
    canvas.drawCircle(45f, 50f, 36f, shadowPaint)

    // Pin Head Circle
    canvas.drawCircle(45f, 42f, 34f, paint)

    // Pin Pointer Triangle
    val path = android.graphics.Path().apply {
        moveTo(28f, 65f)
        lineTo(45f, 102f)
        lineTo(62f, 65f)
        close()
    }
    canvas.drawPath(path, paint)

    // White Ring
    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    canvas.drawCircle(45f, 42f, 32f, ringPaint)

    // Text Label
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = if (label.length > 3) 15f else 22f
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    val bounds = Rect()
    textPaint.getTextBounds(label, 0, label.length, bounds)
    val yPos = 42f - bounds.exactCenterY() - (if (badge != null) 5f else 0f)
    canvas.drawText(label, 45f, yPos, textPaint)

    if (badge != null) {
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(254, 240, 138)
            textSize = 12f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        canvas.drawText(badge, 45f, 60f, badgePaint)
    }

    return bitmap
}
