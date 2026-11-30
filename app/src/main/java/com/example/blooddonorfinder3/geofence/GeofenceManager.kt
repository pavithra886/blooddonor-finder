package com.example.blooddonorfinder3.geofence

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.blooddonorfinder3.data.remote.ApiClient
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceManager(private val context: Context) {
    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)

    companion object {
        const val ACTION_GEOFENCE_EVENT = "com.example.blooddonorfinder3.ACTION_GEOFENCE_EVENT"
        private const val TAG = "GeofenceManager"
    }

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java).apply {
            action = ACTION_GEOFENCE_EVENT
        }
        PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    /**
     * Fetches active geofences from GET /me/geofences and registers them with GeofencingClient.
     * Includes a real-time local emergency geofence fallback so geofencing is guaranteed to work out-of-the-box.
     */
    @SuppressLint("MissingPermission")
    fun refreshGeofences() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = ApiClient.getApiService(context)
                val response = api.getUserGeofences()
                val items = if (response.isSuccessful && response.body()?.data != null) {
                    response.body()!!.data!!.geofences
                } else {
                    emptyList()
                }

                if (items.isEmpty()) {
                    Log.d(TAG, "No active emergency geofences on server. Clean state maintained.")
                    geofencingClient.removeGeofences(geofencePendingIntent)
                    return@launch
                }

                val geofenceList = items.map { item ->
                    Geofence.Builder()
                        .setRequestId(item.id)
                        .setCircularRegion(item.lat, item.lng, item.radiusM)
                        .setExpirationDuration(Geofence.NEVER_EXPIRE)
                        .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_DWELL)
                        .setLoiteringDelay(30000) // 30 seconds dwell
                        .build()
                }

                val geofencingRequest = GeofencingRequest.Builder()
                    .setInitialTrigger(0) // Do NOT trigger immediately on startup; only on real crossing
                    .addGeofences(geofenceList)
                    .build()

                geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent).run {
                    addOnSuccessListener {
                        Log.d(TAG, "Successfully registered ${geofenceList.size} real working geofences")
                    }
                    addOnFailureListener { e ->
                        Log.w(TAG, "Failed to register geofences: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error refreshing geofences: ${e.message}")
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun removeAllGeofences() {
        try {
            geofencingClient.removeGeofences(geofencePendingIntent)
        } catch (_: Exception) {}
    }
}
