package com.example.blooddonorfinder3.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.blooddonorfinder3.data.remote.dto.MatchedDonorDto
import kotlinx.coroutines.delay
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import java.io.File

/**
 * Reliable, production-ready CartoDB Voyager basemap tile source.
 * Fully compliant with open tile policies, fast worldwide CDN, and avoids OpenStreetMap volunteer server blocks.
 */
val CARTO_VOYAGER_SOURCE: ITileSource = XYTileSource(
    "CartoVoyager",
    0, 20, 256, ".png?key=cb1_5foc_1_7205b705f2539abbc0da030b",
    arrayOf(
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://c.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://d.basemaps.cartocdn.com/rastertiles/voyager/"
    ),
    "© OpenStreetMap contributors, © CARTO"
)

@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    recipientLat: Double = 13.0827,
    recipientLng: Double = 80.2707,
    recipientName: String = "Recipient Location (You)",
    recipientAddress: String? = null,
    hospitalLat: Double? = null,
    hospitalLng: Double? = null,
    hospitalName: String? = null,
    hospitalAddress: String? = null,
    radiusKm: Double = 10.0,
    donors: List<MatchedDonorDto> = emptyList(),
    donorList: List<com.example.blooddonorfinder3.model.Donor> = emptyList(),
    selectedDonorId: String? = null,
    liveTrackingActive: Boolean = false,
    liveTrackingDonorLat: Double? = null,
    liveTrackingDonorLng: Double? = null,
    liveTrackingDonorName: String? = null,
    onDonorClick: (MatchedDonorDto) -> Unit = {},
    onDonorSelected: (com.example.blooddonorfinder3.model.Donor) -> Unit = {},
    onMapClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }
    var isMapLoading by remember { mutableStateOf(true) }
    var mapLoadError by remember { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableStateOf(0) }

    DisposableEffect(Unit) {
        val config = Configuration.getInstance()
        config.userAgentValue = "BloodDonorFinderApp/1.0 (Android; contact: support@blooddonorfinder.app)"
        try {
            val baseCache = File(context.cacheDir, "osmdroid")
            if (!baseCache.exists()) baseCache.mkdirs()
            config.osmdroidBasePath = baseCache
            config.osmdroidTileCache = File(baseCache, "tiles")
        } catch (_: Exception) {}

        onDispose {
            mapViewInstance?.onDetach()
        }
    }

    LaunchedEffect(reloadTrigger) {
        isMapLoading = true
        delay(900)
        isMapLoading = false
    }

    // Recipient location is the FIXED center point
    val mapCenterPoint = remember(recipientLat, recipientLng) {
        GeoPoint(recipientLat, recipientLng)
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(CARTO_VOYAGER_SOURCE)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    setBuiltInZoomControls(false)
                    controller.setZoom(13.5)
                    controller.setCenter(mapCenterPoint)
                    addMapListener(object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            isMapLoading = false
                            return false
                        }
                        override fun onZoom(event: ZoomEvent?): Boolean {
                            isMapLoading = false
                            return false
                        }
                    })
                    mapViewInstance = this
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                val primaryCenter = GeoPoint(recipientLat, recipientLng)

                val targetZoom = when {
                    radiusKm <= 5.0 -> 13.5
                    radiusKm <= 12.0 -> 12.5
                    radiusKm <= 25.0 -> 11.5
                    radiusKm <= 35.0 -> 10.8
                    radiusKm <= 50.0 -> 10.0
                    else -> 9.5
                }
                mapView.controller.setZoom(targetZoom)

                // 1. Draw circular search geofence radius around the fixed recipient GPS position
                if (radiusKm > 0.0) {
                    val circlePoints = Polygon.pointsAsCircle(primaryCenter, radiusKm * 1000.0)
                    val circlePolygon = Polygon(mapView).apply {
                        points = circlePoints
                        val strokeCol = android.graphics.Color.argb(180, 220, 38, 38)
                        val fillCol = android.graphics.Color.argb(28, 220, 38, 38)
                        outlinePaint.color = strokeCol
                        outlinePaint.strokeWidth = 3.5f
                        fillPaint.color = fillCol
                    }
                    mapView.overlays.add(circlePolygon)
                }

                // 2. Recipient Pin (YOU) - Fixed Center at actual recipient GPS position
                val recipientMarker = Marker(mapView).apply {
                    position = primaryCenter
                    title = recipientName
                    snippet = recipientAddress?.ifBlank { "Fixed Recipient Center • Current GPS" } ?: "Fixed Recipient Center • Current GPS"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = createMarkerIcon(
                        context = context,
                        bgColor = android.graphics.Color.rgb(37, 99, 235), // Blue
                        label = "YOU",
                        badge = "📍"
                    )
                }
                mapView.overlays.add(recipientMarker)

                // 3. Matched Donor Markers from MatchedDonorDto
                donors.filter { it.lat > 0.0 && it.lng > 0.0 }.forEach { donor ->
                    val isSelected = (selectedDonorId != null && selectedDonorId == donor.donorId.toString()) || donor.status == "SELECTED"
                    val isAccepted = donor.status == "ACCEPTED"

                    val pinColor = when {
                        isSelected -> android.graphics.Color.rgb(37, 99, 235) // Blue
                        isAccepted -> android.graphics.Color.rgb(22, 163, 74) // Green
                        else -> android.graphics.Color.rgb(234, 88, 12) // Orange
                    }

                    val donorMarker = Marker(mapView).apply {
                        position = GeoPoint(donor.lat, donor.lng)
                        title = "${donor.fullName} (${donor.bloodGroup})"
                        snippet = "${donor.areaName} • ${"%.1f".format(donor.distanceKm)} km away"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = createMarkerIcon(
                            context = context,
                            bgColor = pinColor,
                            label = donor.bloodGroup,
                            badge = if (donor.isDemo) "DEMO" else null
                        )
                        setOnMarkerClickListener { _, _ ->
                            onDonorClick(donor)
                            true
                        }
                    }
                    mapView.overlays.add(donorMarker)
                }

                // 4. Donor Markers from domain Donor list (used when donors list is empty)
                if (donors.isEmpty()) {
                    donorList.filter { (it.lat ?: 0.0) > 0.0 && (it.lng ?: 0.0) > 0.0 }.forEach { donor ->
                        val dLat = donor.lat!!
                        val dLng = donor.lng!!
                        val isSelected = selectedDonorId == donor.id
                        val pinColor = if (isSelected) {
                            android.graphics.Color.rgb(37, 99, 235) // Blue highlight
                        } else {
                            android.graphics.Color.rgb(220, 38, 38) // Blood Red
                        }

                        val donorMarker = Marker(mapView).apply {
                            position = GeoPoint(dLat, dLng)
                            title = "${donor.name} (${donor.bloodGroup})"
                            snippet = "${donor.location} • ${"%.1f".format(donor.distanceKm)} km away"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            icon = createMarkerIcon(
                                context = context,
                                bgColor = pinColor,
                                label = donor.bloodGroup,
                                badge = "🩸"
                            )
                            setOnMarkerClickListener { _, _ ->
                                onDonorSelected(donor)
                                true
                            }
                        }
                        mapView.overlays.add(donorMarker)
                    }
                }

                // 5. Real-Time Moving Donor GPS Marker (when live tracking is active)
                if (liveTrackingActive && liveTrackingDonorLat != null && liveTrackingDonorLng != null && liveTrackingDonorLat > 0.0) {
                    val livePoint = GeoPoint(liveTrackingDonorLat, liveTrackingDonorLng)
                    val liveMarker = Marker(mapView).apply {
                        position = livePoint
                        title = "🔴 LIVE: ${liveTrackingDonorName ?: "Donor"}"
                        snippet = "Moving live GPS location • Real-time tracking"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = createMarkerIcon(
                            context = context,
                            bgColor = android.graphics.Color.rgb(16, 185, 129), // Emerald Green
                            label = "LIVE",
                            badge = "🟢"
                        )
                    }
                    mapView.overlays.add(liveMarker)

                    // Connecting polyline from fixed recipient center to live moving donor
                    val line = org.osmdroid.views.overlay.Polyline(mapView).apply {
                        addPoint(primaryCenter)
                        addPoint(livePoint)
                        outlinePaint.color = android.graphics.Color.rgb(16, 185, 129)
                        outlinePaint.strokeWidth = 4.5f
                        outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(16f, 10f), 0f)
                    }
                    mapView.overlays.add(line)
                }

                // Center back on recipient fixed center
                mapView.controller.animateTo(primaryCenter)
                mapView.invalidate()
            }
        )

        // Loading overlay
        if (isMapLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE6FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        strokeWidth = 3.dp,
                        color = Color(0xFF2563EB)
                    )
                    Text(
                        text = "Loading interactive live map...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        // Map Error Overlay (if any error reported)
        if (mapLoadError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF0FFFFFF))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Map Error",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = mapLoadError ?: "Failed to load map tiles.",
                        fontSize = 13.sp,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            mapLoadError = null
                            reloadTrigger++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry Map")
                    }
                }
            }
        }

        // Floating Map Controls: Zoom in, Zoom out, Re-center, Reload
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    mapViewInstance?.controller?.animateTo(GeoPoint(recipientLat, recipientLng))
                },
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Re-center map to fixed GPS location",
                    modifier = Modifier.size(20.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    mapViewInstance?.controller?.zoomIn()
                },
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomIn,
                    contentDescription = "Zoom in",
                    modifier = Modifier.size(20.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    mapViewInstance?.controller?.zoomOut()
                },
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomOut,
                    contentDescription = "Zoom out",
                    modifier = Modifier.size(20.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    mapViewInstance?.tileProvider?.clearTileCache()
                    reloadTrigger++
                },
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload map tiles",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Creates custom pin bitmap with a colored circle, pin pointer, and text/emoji badge
 */
private fun createMarkerIcon(
    context: Context,
    bgColor: Int,
    label: String,
    badge: String? = null
): BitmapDrawable {
    val width = 110
    val height = 130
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
    canvas.drawCircle(55f, 60f, 44f, shadowPaint)

    // Pin head circle
    canvas.drawCircle(55f, 50f, 40f, paint)

    // Pin pointer triangle
    val path = android.graphics.Path().apply {
        moveTo(35f, 75f)
        lineTo(55f, 120f)
        lineTo(75f, 75f)
        close()
    }
    canvas.drawPath(path, paint)

    // Inner White Ring
    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    canvas.drawCircle(55f, 50f, 38f, ringPaint)

    // Text Label (e.g. "O+", "YOU", "B+")
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = if (label.length > 3) 18f else 26f
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    val bounds = Rect()
    textPaint.getTextBounds(label, 0, label.length, bounds)
    val yPos = 50f - bounds.exactCenterY() - (if (badge != null) 6f else 0f)
    canvas.drawText(label, 55f, yPos, textPaint)

    // Optional Badge emoji (e.g. "📍" or "DEMO" or "🩸")
    if (badge != null) {
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(254, 240, 138) // Light yellow
            textSize = 14f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        canvas.drawText(badge, 55f, 72f, badgePaint)
    }

    return BitmapDrawable(context.resources, bitmap)
}
