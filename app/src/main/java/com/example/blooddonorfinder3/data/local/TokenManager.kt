package com.example.blooddonorfinder3.data.local

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "blood_donor_auth_prefs"
        private const val KEY_TOKEN = "api_bearer_token"
        private const val KEY_REFRESH_TOKEN = "api_refresh_token"
        private const val KEY_USER_ID = "logged_user_id"
        private const val KEY_USER_NAME = "logged_user_name"
        private const val KEY_USER_PHONE = "logged_user_phone"
        private const val KEY_USER_ROLE = "logged_user_role"
        private const val KEY_USER_BLOOD_GROUP = "logged_user_blood_group"
        private const val KEY_USER_AREA = "logged_user_area"
        private const val KEY_USER_AGE = "logged_user_age"
        private const val KEY_USER_GENDER = "logged_user_gender"
        private const val KEY_DEMO_MODE = "setting_demo_mode"
        private const val KEY_NOTIF_ENABLED = "setting_notifications_enabled"
        private const val KEY_SERVER_IP = "setting_backend_server_ip"
        val DEFAULT_PC_IP = com.example.blooddonorfinder3.BuildConfig.DEFAULT_BACKEND_IP // Host PC IP on local network
        const val DEFAULT_EMULATOR_IP = "10.0.2.2"
    }

    fun saveSession(
        token: String,
        refreshToken: String? = null,
        userId: Int = 1,
        userName: String? = null,
        phone: String? = null,
        role: String? = null,
        bloodGroup: String? = null,
        area: String? = null
    ) {
        val editor = prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, userId)

        if (!userName.isNullOrBlank()) editor.putString(KEY_USER_NAME, userName)
        if (!phone.isNullOrBlank()) editor.putString(KEY_USER_PHONE, phone)
        if (!role.isNullOrBlank()) editor.putString(KEY_USER_ROLE, role)
        if (!bloodGroup.isNullOrBlank()) editor.putString(KEY_USER_BLOOD_GROUP, bloodGroup)
        if (!area.isNullOrBlank()) editor.putString(KEY_USER_AREA, area)

        editor.apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""

    fun getUserRole(): String = prefs.getString(KEY_USER_ROLE, "Recipient") ?: "Recipient"

    fun getUserBloodGroup(): String = prefs.getString(KEY_USER_BLOOD_GROUP, "O+") ?: "O+"

    fun getUserArea(): String = prefs.getString(KEY_USER_AREA, "Chennai, Tamil Nadu") ?: "Chennai, Tamil Nadu"

    fun getUserAge(): Int = prefs.getInt(KEY_USER_AGE, 0)

    fun getUserGender(): String = prefs.getString(KEY_USER_GENDER, "") ?: ""

    fun setUserRole(role: String) {
        updateProfile(role = role)
    }

    fun updateProfile(
        name: String? = null,
        phone: String? = null,
        role: String? = null,
        bloodGroup: String? = null,
        area: String? = null,
        age: Int? = null,
        gender: String? = null
    ) {
        val editor = prefs.edit()
        name?.let { editor.putString(KEY_USER_NAME, it) }
        phone?.let { editor.putString(KEY_USER_PHONE, it) }
        role?.let { editor.putString(KEY_USER_ROLE, it) }
        bloodGroup?.let { editor.putString(KEY_USER_BLOOD_GROUP, it) }
        area?.let { editor.putString(KEY_USER_AREA, it) }
        age?.takeIf { it > 0 }?.let { editor.putInt(KEY_USER_AGE, it) }
        gender?.takeIf { it.isNotBlank() }?.let { editor.putString(KEY_USER_GENDER, it) }
        editor.apply()
    }

    fun isDemoMode(): Boolean = prefs.getBoolean(KEY_DEMO_MODE, false)

    fun setDemoMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DEMO_MODE, enabled).apply()
    }

    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIF_ENABLED, true)

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIF_ENABLED, enabled).apply()
    }

    fun getServerIp(): String {
        val configuredDefault = com.example.blooddonorfinder3.BuildConfig.DEFAULT_BACKEND_IP
        val defaultIp = if (isEmulator()) DEFAULT_EMULATOR_IP else configuredDefault
        val stored = prefs.getString(KEY_SERVER_IP, null)
        // Automatically migrate any null, blank, or outdated 192.168.1.15 to the configured default
        if (stored.isNullOrBlank() || stored == "192.168.1.15") {
            setServerIp(defaultIp)
            return defaultIp
        }
        return stored
    }

    fun setServerIp(ip: String) {
        prefs.edit().putString(KEY_SERVER_IP, ip.trim()).apply()
    }

    fun isEmulator(): Boolean {
        return android.os.Build.FINGERPRINT.startsWith("generic") ||
                android.os.Build.FINGERPRINT.startsWith("unknown") ||
                android.os.Build.MODEL.contains("google_sdk") ||
                android.os.Build.MODEL.contains("Emulator") ||
                android.os.Build.MODEL.contains("Android SDK built for x86") ||
                android.os.Build.HARDWARE.contains("goldfish") ||
                android.os.Build.HARDWARE.contains("ranchu")
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
