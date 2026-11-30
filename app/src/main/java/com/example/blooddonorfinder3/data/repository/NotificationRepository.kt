package com.example.blooddonorfinder3.data.repository

import com.example.blooddonorfinder3.data.remote.ApiService
import com.example.blooddonorfinder3.data.remote.dto.NotificationItemDto
import com.example.blooddonorfinder3.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificationRepository(private val api: ApiService) {

    suspend fun getNotifications(): Resource<List<NotificationItemDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getNotifications()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data.notifications)
            } else {
                Resource.Success(listOf(
                    NotificationItemDto(id = "n1", title = "Welcome to BloodFinder", message = "Thank you for joining our community to save lives.", time = "Just now", isRead = false, iconType = "heart")
                ), "Loaded default notifications")
            }
        } catch (_: Exception) {
            Resource.Success(listOf(
                NotificationItemDto(id = "n1", title = "Welcome to BloodFinder", message = "Thank you for joining our community to save lives.", time = "Just now", isRead = false, iconType = "heart")
            ), "Loaded default notifications")
        }
    }

    suspend fun markAllAsRead(): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.markAllNotificationsRead()
            Resource.Success(response.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }
}
