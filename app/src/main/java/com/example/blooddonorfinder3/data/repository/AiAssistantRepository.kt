package com.example.blooddonorfinder3.data.repository

import com.example.blooddonorfinder3.data.remote.ApiService
import com.example.blooddonorfinder3.data.remote.dto.AiChatHistoryItem
import com.example.blooddonorfinder3.data.remote.dto.AiChatMessagePayload
import com.example.blooddonorfinder3.data.remote.dto.AiChatResponseDto
import com.example.blooddonorfinder3.data.remote.dto.AiConversationDetailDto
import com.example.blooddonorfinder3.data.remote.dto.AiConversationSummaryDto
import com.example.blooddonorfinder3.data.remote.dto.AiRegeneratePayload
import com.example.blooddonorfinder3.model.AiChatMessage
import com.example.blooddonorfinder3.model.AiSender
import com.example.blooddonorfinder3.utils.Resource
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AiAssistantRepository(private val api: ApiService) {

    suspend fun askBloodGuide(
        question: String,
        recentHistory: List<AiChatMessage> = emptyList(),
        conversationId: String? = null
    ): Resource<AiChatResponseDto> = withContext(Dispatchers.IO) {
        try {
            val historyPayload = recentHistory.takeLast(6).map { msg ->
                AiChatHistoryItem(
                    role = if (msg.sender == AiSender.USER) "user" else "model",
                    content = msg.text
                )
            }
            val payload = AiChatMessagePayload(
                message = question,
                history = historyPayload,
                conversationId = conversationId
            )
            val response = api.askAiBloodGuide(payload)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error(parseHttpError(response, body?.message))
            }
        } catch (e: Exception) {
            Resource.Error(parseNetworkException(e))
        }
    }

    suspend fun getConversations(): Resource<List<AiConversationSummaryDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAiConversations()
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Resource.Success(body.data ?: emptyList())
            } else {
                Resource.Error(parseHttpError(response, body?.message))
            }
        } catch (e: Exception) {
            Resource.Error(parseNetworkException(e))
        }
    }

    suspend fun getConversationDetails(conversationId: String): Resource<AiConversationDetailDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAiConversation(conversationId)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error(parseHttpError(response, body?.message))
            }
        } catch (e: Exception) {
            Resource.Error(parseNetworkException(e))
        }
    }

    suspend fun deleteConversation(conversationId: String): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.deleteAiConversation(conversationId)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Resource.Success(Unit)
            } else {
                Resource.Error(parseHttpError(response, body?.message))
            }
        } catch (e: Exception) {
            Resource.Error(parseNetworkException(e))
        }
    }

    suspend fun clearConversation(conversationId: String): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.clearAiConversation(conversationId)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Resource.Success(Unit)
            } else {
                Resource.Error(parseHttpError(response, body?.message))
            }
        } catch (e: Exception) {
            Resource.Error(parseNetworkException(e))
        }
    }

    suspend fun regenerateResponse(conversationId: String): Resource<AiChatResponseDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.regenerateAiResponse(AiRegeneratePayload(conversationId = conversationId))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(body.data)
            } else {
                Resource.Error(parseHttpError(response, body?.message))
            }
        } catch (e: Exception) {
            Resource.Error(parseNetworkException(e))
        }
    }

    private fun <T> parseHttpError(response: Response<T>, bodyMessage: String?): String {
        val rawError = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val serverMsg = extractServerMessage(rawError) ?: bodyMessage

        return when (response.code()) {
            400 -> serverMsg ?: "Invalid request. Please check your message and try again."
            401 -> "Session expired or unauthorized. Please log in again."
            403 -> serverMsg ?: "You do not have permission to access this conversation."
            404 -> serverMsg ?: "Conversation not found."
            502 -> serverMsg ?: "AI service is currently unavailable. Please ensure the AI service is running."
            503 -> serverMsg ?: "AI service configuration error. Please try again later."
            else -> serverMsg ?: "Server error (${response.code()}). Please try again."
        }
    }

    private fun extractServerMessage(rawError: String?): String? {
        if (rawError.isNullOrBlank()) return null
        return try {
            val json = JSONObject(rawError)
            val msg = json.optString("message", "").trim()
            msg.ifEmpty {
                val detail = json.optString("detail", "").trim()
                detail.ifEmpty { null }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseNetworkException(e: Exception): String {
        return when (e) {
            is SocketTimeoutException -> "The AI service took too long to respond. Please try again."
            is UnknownHostException -> "No internet connection or unreachable server. Please check your network."
            is ConnectException -> "Unable to connect to the backend server. Please ensure the server is running."
            is JsonSyntaxException, is JsonParseException -> "Received an invalid response from the server."
            is IOException -> "Network error. Please check your connection and try again."
            else -> e.localizedMessage ?: "An unexpected error occurred. Please try again."
        }
    }
}
