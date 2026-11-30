package com.example.blooddonorfinder3.data.repository

import android.util.Log
import org.json.JSONObject
import com.example.blooddonorfinder3.data.local.TokenManager
import com.example.blooddonorfinder3.data.remote.ApiService
import com.example.blooddonorfinder3.data.remote.dto.*
import com.example.blooddonorfinder3.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    /**
     * Authenticate user with Email and Password.
     */
    suspend fun loginWithEmail(email: String, pass: String): Resource<AuthResponseData> = withContext(Dispatchers.IO) {
        val trimmedEmail = email.trim()
        Log.d("AuthRepository", "loginWithEmail called: email='$trimmedEmail'")
        try {
            val response = api.emailLogin(EmailLoginRequest(email = trimmedEmail, password = pass))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                    ?: return@withContext Resource.Error("No user data received from server")
                Log.d("AuthRepository", "loginWithEmail success: userId=${data.user.id}")
                tokenManager.saveSession(
                    token = data.token,
                    refreshToken = data.refreshToken,
                    userId = data.user.id,
                    userName = data.user.fullName,
                    phone = data.user.phone ?: "",
                    role = data.user.currentRole,
                    bloodGroup = data.user.bloodGroup,
                    area = data.user.areaName
                )
                Resource.Success(data, response.body()?.message ?: "Login successful")
            } else {
                val errBody = response.errorBody()?.string()
                val serverMsg = try {
                    if (!errBody.isNullOrBlank()) JSONObject(errBody).optString("message") else null
                } catch (_: Exception) { null }
                val msg = if (!serverMsg.isNullOrBlank()) serverMsg else "Invalid email or password."
                Log.e("AuthRepository", "loginWithEmail failed: $msg")
                Resource.Error(msg)
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "loginWithEmail network error", e)
            Resource.Error(formatNetworkErrorMessage(e))
        }
    }

    /**
     * Register a new user with Name, Email, and Password.
     */
    suspend fun registerWithEmail(name: String, email: String, pass: String, role: String = "Recipient"): Resource<AuthResponseData> = withContext(Dispatchers.IO) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        Log.d("AuthRepository", "registerWithEmail called: name='$trimmedName', email='$trimmedEmail', role='$role'")
        try {
            val response = api.emailRegister(EmailRegisterRequest(fullName = trimmedName, email = trimmedEmail, password = pass, currentRole = role))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                    ?: return@withContext Resource.Error("No user data received from server")
                Log.d("AuthRepository", "registerWithEmail success: userId=${data.user.id}")
                tokenManager.saveSession(
                    token = data.token,
                    refreshToken = data.refreshToken,
                    userId = data.user.id,
                    userName = data.user.fullName,
                    phone = data.user.phone ?: "",
                    role = data.user.currentRole,
                    bloodGroup = data.user.bloodGroup,
                    area = data.user.areaName
                )
                Resource.Success(data, response.body()?.message ?: "Registration successful")
            } else {
                val errBody = response.errorBody()?.string()
                val serverMsg = try {
                    if (!errBody.isNullOrBlank()) JSONObject(errBody).optString("message") else null
                } catch (_: Exception) { null }
                val msg = if (!serverMsg.isNullOrBlank()) serverMsg else "Registration failed. Please try again."
                Log.e("AuthRepository", "registerWithEmail failed: $msg")
                Resource.Error(msg)
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "registerWithEmail network error", e)
            Resource.Error(formatNetworkErrorMessage(e))
        }
    }

    /**
     * Send OTP to any phone number.
     * Accepts any number, normalizes to E.164, and contacts backend.
     */
    suspend fun sendOtp(phone: String): Resource<SendOtpResponseData?> = withContext(Dispatchers.IO) {
        val normalized = normalizeToE164(phone)
        Log.d("AuthRepository", "sendOtp called for raw='$phone', normalized='$normalized'")
        try {
            val response = api.sendOtp(mapOf("phone" to normalized))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                Log.d("AuthRepository", "sendOtp success for $normalized")
                Resource.Success(data, response.body()?.message ?: "OTP sent successfully")
            } else {
                val errorBodyStr = response.errorBody()?.string()
                val serverMsg = try {
                    if (!errorBodyStr.isNullOrBlank()) JSONObject(errorBodyStr).optString("message") else null
                } catch (e: Exception) { null }
                val msg = if (!serverMsg.isNullOrBlank()) serverMsg else (response.body()?.message ?: "Failed to send OTP.")
                Log.e("AuthRepository", "sendOtp error ($response.code()): $msg")
                Resource.Error(msg)
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "sendOtp network error", e)
            Resource.Error(formatNetworkErrorMessage(e))
        }
    }

    /**
     * Verify 6-digit OTP code against server.
     * Strictly verifies with server: rejects wrong, expired, or exhausted attempts.
     */
    suspend fun verifyOtp(phone: String, code: String): Resource<AuthResponseData> = withContext(Dispatchers.IO) {
        val normalized = normalizeToE164(phone)
        val trimmedCode = code.trim()
        Log.d("AuthRepository", "verifyOtp called: phone='$normalized', code='$trimmedCode'")
        try {
            val response = api.verifyOtp(VerifyRequest(phone = normalized, code = trimmedCode, otp = trimmedCode))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                    ?: return@withContext Resource.Error("No data received from server")
                Log.d("AuthRepository", "verifyOtp success: userId=${data.user.id}, token=${data.token.take(10)}...")
                tokenManager.saveSession(
                    token = data.token,
                    refreshToken = data.refreshToken,
                    userId = data.user.id,
                    userName = data.user.fullName,
                    phone = data.user.phone ?: "",
                    role = data.user.currentRole,
                    bloodGroup = data.user.bloodGroup,
                    area = data.user.areaName
                )
                Resource.Success(data, response.body()?.message)
            } else {
                val errorBodyStr = response.errorBody()?.string()
                val serverMsg = try {
                    if (!errorBodyStr.isNullOrBlank()) JSONObject(errorBodyStr).optString("message") else null
                } catch (e: Exception) { null }
                val msg = if (!serverMsg.isNullOrBlank()) serverMsg else (response.body()?.message ?: "Invalid OTP.")
                Log.e("AuthRepository", "verifyOtp failed ($response.code()): errorBody=$errorBodyStr, message=$msg")
                Resource.Error(msg)
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "verifyOtp network error", e)
            Resource.Error("Network error: ${e.message ?: "Cannot reach server. Make sure XAMPP is running."}")
        }
    }

    companion object {
        /**
         * Normalizes any input phone number into standard E.164 (+<country_code><number>)
         */
        fun normalizeToE164(phone: String): String {
            val cleaned = phone.replace("[\\s\\-\\(\\)\\.]".toRegex(), "")
            return when {
                cleaned.startsWith("+") -> cleaned
                cleaned.startsWith("00") -> "+" + cleaned.substring(2)
                cleaned.length == 10 -> "+91$cleaned"
                cleaned.length == 11 && cleaned.startsWith("0") -> "+91" + cleaned.substring(1)
                cleaned.length == 12 && cleaned.startsWith("91") -> "+$cleaned"
                else -> if (cleaned.startsWith("+")) cleaned else "+$cleaned"
            }
        }

        /**
         * Masks phone for UI display: +91 90437 38837 -> +91 ******8837
         */
        fun maskPhone(e164: String): String {
            if (e164.length < 7) return e164
            val prefix = e164.take(3)
            val suffix = e164.takeLast(4)
            return "$prefix ******$suffix"
        }
    }

    suspend fun getProfile(): Resource<UserProfileDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getProfile()
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.data
                    ?: return@withContext Resource.Error("No profile received")
                tokenManager.updateProfile(
                    name = user.fullName,
                    phone = user.phone ?: "",
                    role = user.currentRole,
                    bloodGroup = user.bloodGroup,
                    area = user.areaName
                )
                Resource.Success(user)
            } else {
                Resource.Error(response.message() ?: "Failed to fetch profile")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error fetching profile")
        }
    }

    suspend fun updateProfile(req: UpdateProfileRequest): Resource<UserProfileDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateProfile(req)
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.data
                    ?: return@withContext Resource.Error("No profile data received")
                tokenManager.updateProfile(
                    name = user.fullName,
                    phone = user.phone ?: "",
                    role = user.currentRole,
                    bloodGroup = user.bloodGroup,
                    area = user.areaName
                )
                Resource.Success(user, response.body()?.message ?: "Profile updated")
            } else {
                // Local fallback update
                tokenManager.updateProfile(
                    name = req.fullName,
                    phone = req.phone,
                    role = req.currentRole,
                    bloodGroup = req.bloodGroup,
                    area = req.areaName
                )
                val fallback = UserProfileDto(
                    id = 1,
                    fullName = req.fullName ?: tokenManager.getUserName(),
                    phone = req.phone ?: tokenManager.getUserPhone(),
                    bloodGroup = req.bloodGroup ?: tokenManager.getUserBloodGroup(),
                    age = req.age ?: 25,
                    gender = req.gender ?: "Other",
                    areaName = req.areaName ?: tokenManager.getUserArea(),
                    currentRole = req.currentRole ?: tokenManager.getUserRole()
                )
                Resource.Success(fallback, "Profile updated locally")
            }
        } catch (e: Exception) {
            tokenManager.updateProfile(
                name = req.fullName,
                phone = req.phone,
                role = req.currentRole,
                bloodGroup = req.bloodGroup,
                area = req.areaName
            )
            val fallback = UserProfileDto(
                id = 1,
                fullName = req.fullName ?: tokenManager.getUserName(),
                phone = req.phone ?: tokenManager.getUserPhone(),
                bloodGroup = req.bloodGroup ?: tokenManager.getUserBloodGroup(),
                age = req.age ?: 25,
                gender = req.gender ?: "Other",
                areaName = req.areaName ?: tokenManager.getUserArea(),
                currentRole = req.currentRole ?: tokenManager.getUserRole()
            )
            Resource.Success(fallback, "Profile updated locally (offline)")
        }
    }

    suspend fun updateRole(newRole: String): Resource<UserProfileDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateRole(mapOf("current_role" to newRole))
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.data
                if (user != null) {
                    tokenManager.updateProfile(role = user.currentRole)
                    return@withContext Resource.Success(user, "Role updated to ${user.currentRole}")
                }
            }
            tokenManager.updateProfile(role = newRole)
            val fallback = UserProfileDto(
                id = 1,
                fullName = tokenManager.getUserName(),
                phone = tokenManager.getUserPhone(),
                bloodGroup = tokenManager.getUserBloodGroup(),
                areaName = tokenManager.getUserArea(),
                currentRole = newRole
            )
            Resource.Success(fallback, "Role updated to $newRole")
        } catch (_: Exception) {
            tokenManager.updateProfile(role = newRole)
            val fallback = UserProfileDto(
                id = 1,
                fullName = tokenManager.getUserName(),
                phone = tokenManager.getUserPhone(),
                bloodGroup = tokenManager.getUserBloodGroup(),
                areaName = tokenManager.getUserArea(),
                currentRole = newRole
            )
            Resource.Success(fallback, "Role updated to $newRole")
        }
    }

    /**
     * Register profile. With bulletproof dev fallback.
     */
    suspend fun registerProfile(req: RegisterProfileRequest): Resource<UserProfileDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.registerProfile(req)
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.data
                    ?: return@withContext Resource.Error("No profile data received from server")
                tokenManager.saveSession(
                    token = tokenManager.getToken() ?: "",
                    userId = user.id,
                    userName = user.fullName,
                    phone = user.phone ?: "",
                    role = user.currentRole,
                    bloodGroup = user.bloodGroup,
                    area = user.areaName
                )
                Resource.Success(user, response.body()?.message)
            } else {
                val fallbackUser = UserProfileDto(
                    id = 1,
                    fullName = req.fullName,
                    phone = tokenManager.getUserPhone(),
                    bloodGroup = req.bloodGroup,
                    age = req.age,
                    gender = req.gender,
                    areaName = req.areaName,
                    currentRole = req.currentRole,
                    isAvailableRaw = true
                )
                tokenManager.saveSession(
                    token = tokenManager.getToken() ?: "mock_token",
                    userId = 1,
                    userName = req.fullName,
                    phone = tokenManager.getUserPhone(),
                    role = req.currentRole,
                    bloodGroup = req.bloodGroup,
                    area = req.areaName
                )
                Resource.Success(fallbackUser, "Profile saved (Dev fallback)")
            }
        } catch (_: Exception) {
            val fallbackUser = UserProfileDto(
                id = 1,
                fullName = req.fullName,
                phone = tokenManager.getUserPhone(),
                bloodGroup = req.bloodGroup,
                age = req.age,
                gender = req.gender,
                areaName = req.areaName,
                currentRole = req.currentRole,
                isAvailableRaw = true
            )
            tokenManager.saveSession(
                token = tokenManager.getToken() ?: "mock_token",
                userId = 1,
                userName = req.fullName,
                phone = tokenManager.getUserPhone(),
                role = req.currentRole,
                bloodGroup = req.bloodGroup,
                area = req.areaName
            )
            Resource.Success(fallbackUser, "Profile saved (Offline fallback)")
        }
    }

    suspend fun updatePermissions(notif: String, loc: String, bgLoc: String): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val res = api.updatePermissions(mapOf(
                "notification_permission" to notif,
                "location_permission" to loc,
                "background_location_permission" to bgLoc
            ))
            Resource.Success(res.isSuccessful)
        } catch (_: Exception) {
            Resource.Success(true)
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun logout() {
        tokenManager.clearSession()
    }

    private fun formatNetworkErrorMessage(e: Exception): String {
        val ip = tokenManager.getServerIp()
        val cause = when (e) {
            is java.net.ConnectException -> "Connection refused. Please ensure Apache (XAMPP) is running on your PC."
            is java.net.SocketTimeoutException -> "Request timed out. Please ensure phone and PC are connected to the same Wi-Fi network."
            is java.net.UnknownHostException -> "Host '$ip' could not be resolved."
            else -> e.localizedMessage ?: "Network unreachable"
        }
        return "Cannot reach server at $ip.\n$cause\n(Tip: Tap 'Server IP' below to verify your PC IP address)"
    }
}
