package com.example.blooddonorfinder3.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class DeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val address: String,
    val areaName: String,
    val isFallback: Boolean = false,
    val errorReason: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

object LocationHelper {

    const val DEFAULT_CHENNAI_LAT = 13.0827
    const val DEFAULT_CHENNAI_LNG = 80.2707
    const val DEFAULT_CHENNAI_AREA = "Location unavailable"
    private const val EARTH_RADIUS_KM = 6371.0

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGpsEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return try {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Exact Haversine great-circle distance in kilometres (R = 6371 km).
     */
    fun calculateHaversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val lat1Rad = Math.toRadians(lat1)
        val lon1Rad = Math.toRadians(lon1)
        val lat2Rad = Math.toRadians(lat2)
        val lon2Rad = Math.toRadians(lon2)

        val dLat = lat2Rad - lat1Rad
        val dLon = lon2Rad - lon1Rad

        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1Rad) * cos(lat2Rad) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }

    /**
     * Formats distance: metres when < 1 km, kilometres when >= 1 km.
     */
    fun formatDistance(distanceKm: Double): String {
        return if (distanceKm < 1.0) {
            val meters = (distanceKm * 1000.0).roundToInt().coerceAtLeast(1)
            "$meters m"
        } else {
            String.format(Locale.US, "%.1f km", distanceKm)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): DeviceLocation = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) {
            return@withContext DeviceLocation(
                latitude = 0.0,
                longitude = 0.0,
                accuracy = 0f,
                address = "",
                areaName = DEFAULT_CHENNAI_AREA,
                isFallback = true,
                errorReason = "Location permission is required to calculate accurate donor distances."
            )
        }

        if (!isGpsEnabled(context)) {
            return@withContext DeviceLocation(
                latitude = 0.0,
                longitude = 0.0,
                accuracy = 0f,
                address = "",
                areaName = DEFAULT_CHENNAI_AREA,
                isFallback = true,
                errorReason = "GPS is disabled. Please enable Location services to see accurate nearby distances."
            )
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()

        val location: Location? = try {
            suspendCancellableCoroutine { cont ->
                fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            cont.resume(loc)
                        } else {
                            fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                                cont.resume(lastLoc)
                            }.addOnFailureListener {
                                cont.resume(null)
                            }
                        }
                    }
                    .addOnFailureListener {
                        cont.resume(null)
                    }
            }
        } catch (_: Exception) {
            null
        }

        if (location != null && (location.latitude != 0.0 || location.longitude != 0.0)) {
            val geoInfo = reverseGeocode(context, location.latitude, location.longitude)
            DeviceLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = location.accuracy,
                address = geoInfo.first,
                areaName = geoInfo.second,
                isFallback = false,
                errorReason = null,
                timestampMillis = System.currentTimeMillis()
            )
        } else {
            DeviceLocation(
                latitude = 0.0,
                longitude = 0.0,
                accuracy = 0f,
                address = "",
                areaName = DEFAULT_CHENNAI_AREA,
                isFallback = true,
                errorReason = "Unable to acquire GPS fix. Move to an open area or tap Refresh Location."
            )
        }
    }

    suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): Pair<String, String> = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var addressLine = ""
                var area = ""
                val addresses = suspendCancellableCoroutine<List<Address>> { cont ->
                    geocoder.getFromLocation(lat, lng, 1) { addrs ->
                        cont.resume(addrs)
                    }
                }
                if (addresses.isNotEmpty()) {
                    val addr = addresses[0]
                    addressLine = addr.getAddressLine(0) ?: ""
                    area = addr.subLocality ?: addr.locality ?: addr.subAdminArea ?: DEFAULT_CHENNAI_AREA
                }
                Pair(addressLine.ifEmpty { "Lat: %.4f, Lng: %.4f".format(lat, lng) }, area.ifEmpty { DEFAULT_CHENNAI_AREA })
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val addressLine = addr.getAddressLine(0) ?: ""
                    val area = addr.subLocality ?: addr.locality ?: addr.subAdminArea ?: DEFAULT_CHENNAI_AREA
                    Pair(addressLine.ifEmpty { "Lat: %.4f, Lng: %.4f".format(lat, lng) }, area.ifEmpty { DEFAULT_CHENNAI_AREA })
                } else {
                    Pair("Lat: %.4f, Lng: %.4f".format(lat, lng), DEFAULT_CHENNAI_AREA)
                }
            }
        } catch (_: Exception) {
            Pair("Lat: %.4f, Lng: %.4f".format(lat, lng), DEFAULT_CHENNAI_AREA)
        }
    }
}
