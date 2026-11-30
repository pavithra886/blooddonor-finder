package com.example.blooddonorfinder3.data.remote.dto

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

