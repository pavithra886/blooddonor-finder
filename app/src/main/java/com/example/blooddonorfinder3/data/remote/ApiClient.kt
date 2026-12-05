package com.example.blooddonorfinder3.data.remote

import android.content.Context
import com.example.blooddonorfinder3.BuildConfig
import com.example.blooddonorfinder3.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    /**
     * Resolves the complete backend API base URL from the server IP / host.
     * e.g., "172.23.176.207" -> "http://172.23.176.207/blooddonorfinder3/backend/public/"
     */
    fun buildBaseUrl(serverIp: String): String {
        val trimmed = serverIp.trim().trimEnd('/')
        if (trimmed.startsWith("https://")) {
            return "$trimmed/blooddonorfinder3/backend/public/"
        }
        val clean = trimmed.removePrefix("http://")
        return "http://$clean/blooddonorfinder3/backend/public/"
    }

    private var currentBaseUrl: String? = null
    private var apiService: ApiService? = null

    fun getApiService(context: Context): ApiService {
        val tokenManager = TokenManager(context.applicationContext)
        val serverIp = tokenManager.getServerIp()
        val targetBaseUrl = buildBaseUrl(serverIp)

        if (apiService == null || currentBaseUrl != targetBaseUrl) {
            currentBaseUrl = targetBaseUrl

            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(targetBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            apiService = retrofit.create(ApiService::class.java)
        }
        return apiService!!
    }

    fun reset() {
        apiService = null
        currentBaseUrl = null
    }
}
