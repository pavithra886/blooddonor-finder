package com.example.blooddonorfinder3.geofence

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.blooddonorfinder3.MainActivity
import com.example.blooddonorfinder3.R
import com.example.blooddonorfinder3.data.remote.ApiClient
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "GeofenceReceiver"
        private const val CHANNEL_ID = "blood_donor_geofence_channel"
        private val lastNotifiedMap = mutableMapOf<String, Long>()
        private const val DEBOUNCE_MS = 30 * 60 * 1000L // 30 minutes minimum between repeated notifications for same geofence

        /**
         * Pushes notification ONLY when a recipient explicitly submits an emergency request.
         */
        fun pushEmergencyRequestNotification(
            context: Context,
            bloodGroup: String,
            hospitalName: String,
            requestId: String
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Emergency Blood Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "High priority geofence alerts for nearby blood emergencies"
                    enableVibration(true)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val notifyIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("navigate_to", "active_requests")
                putExtra("request_id", requestId)
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                2002,
                notifyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("🚨 Emergency Blood Request Broadcasted")
                .setContentText("$bloodGroup needed at $hospitalName. Finding matching donors nearby.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(3002, notification)
        }

        /**
         * Pushes a deduplicated local notification when a compatible donor is detected nearby.
         * Tapping opens the full-screen Emergency Map focused on that donor.
         */
        fun pushNearbyDonorNotification(
            context: Context,
            title: String,
            message: String,
            donorId: Int
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val nearbyChannelId = "blood_donor_nearby_channel"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    nearbyChannelId,
                    "Nearby Donor Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when compatible blood donors are within your selected radius"
                    enableVibration(true)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val notifyIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("navigate_to", "donor_map_view")
                putExtra("donor_id", donorId)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                4000 + donorId,
                notifyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, nearbyChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(4000 + donorId, notification)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return

        if (geofencingEvent.hasError()) {
            Log.e(TAG, "Geofencing error code: ${geofencingEvent.errorCode}")
            return
        }

        val transitionType = geofencingEvent.geofenceTransition
        val isEnter = transitionType == Geofence.GEOFENCE_TRANSITION_ENTER
        val isDwell = transitionType == Geofence.GEOFENCE_TRANSITION_DWELL

        if (isEnter || isDwell) {
            val triggeringGeofences = geofencingEvent.triggeringGeofences ?: emptyList()
            for (geofence in triggeringGeofences) {
                val geofenceId = geofence.requestId
                val transitionName = if (isEnter) "ENTER" else "DWELL"

                // Debounce to prevent repeated spam notifications
                val now = System.currentTimeMillis()
                val lastTime = lastNotifiedMap[geofenceId] ?: 0L
                if (now - lastTime < DEBOUNCE_MS) {
                    Log.d(TAG, "Suppressing repeated notification for $geofenceId (debounced for 30 min)")
                    continue
                }
                lastNotifiedMap[geofenceId] = now

                Log.d(TAG, "Triggered $transitionName on Geofence: $geofenceId")

                // Report transition to backend API
                reportEventToBackend(context, geofenceId, transitionName)

                // Show urgent notification that deep-links to Screen 21
                showNotification(context, geofenceId, transitionName)
            }
        }
    }

    private fun reportEventToBackend(context: Context, geofenceId: String, transition: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = ApiClient.getApiService(context)
                val payload = mapOf(
                    "geofence_id" to geofenceId,
                    "transition" to transition
                )
                api.reportGeofenceEvent(payload)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to report geofence event to backend: ${e.message}")
            }
        }
    }

    private fun showNotification(context: Context, geofenceId: String, transition: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Emergency Blood Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High priority geofence alerts for nearby blood emergencies"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Deep link to MainActivity -> Screen 21 (Donor Response)
        val notifyIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "donor_response")
            putExtra("geofence_id", geofenceId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            2001,
            notifyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🚨 Emergency Blood Request in Your Area")
            .setContentText("You are near an active blood request hospital. Tap to review request.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(3001, notification)
    }
}

