package com.example.blooddonorfinder3.location

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.work.*
import com.example.blooddonorfinder3.data.local.TokenManager
import com.example.blooddonorfinder3.data.remote.ApiClient
import com.example.blooddonorfinder3.data.remote.dto.LocationPayload
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Tasks
import java.util.concurrent.TimeUnit

class LocationUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val TAG = "LocationUpdateWorker"
        private const val WORK_NAME = "periodic_location_sync"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<LocationUpdateWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val tokenManager = TokenManager(applicationContext)
        if (!tokenManager.isLoggedIn()) {
            return Result.success()
        }

        return try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(applicationContext)
            val location = Tasks.await(fusedClient.lastLocation)

            if (location != null) {
                val api = ApiClient.getApiService(applicationContext)
                val payload = LocationPayload(
                    lat = location.latitude,
                    lng = location.longitude,
                    accuracy = location.accuracy
                )
                val response = api.updateLocation(payload)
                if (response.isSuccessful) {
                    Log.d(TAG, "Location heartbeat posted: ${location.latitude}, ${location.longitude}")
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Location sync worker error: ${e.message}")
            Result.retry()
        }
    }
}

