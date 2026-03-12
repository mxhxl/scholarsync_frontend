package com.scholarsync.api

import com.google.gson.annotations.SerializedName
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Auth API: change password (persists to backend DB).
 * Uses API base URL and Bearer token from SessionManager.
 */
data class ChangePasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password") val newPassword: String
)

interface AuthApi {
    fun changePassword(
        baseUrl: String,
        bearerToken: String?,
        currentPassword: String,
        newPassword: String,
        onResult: (Result<Unit>) -> Unit
    )
}

class AuthApiImpl : AuthApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = com.google.gson.Gson()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    override fun changePassword(
        baseUrl: String,
        bearerToken: String?,
        currentPassword: String,
        newPassword: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val url = baseUrl.trimEnd('/') + "/v1/auth/change-password"
        val body = ChangePasswordRequest(
            currentPassword = currentPassword,
            newPassword = newPassword
        )
        val json = gson.toJson(body)
        val requestBuilder = Request.Builder()
            .url(url)
            .post(json.toRequestBody(jsonType))
        bearerToken?.takeIf { it.isNotBlank() }?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        val request = requestBuilder.build()
        Thread {
            try {
                val response = client.newCall(request).execute()
                when {
                    response.code == 204 -> onResult(Result.success(Unit))
                    else -> {
                        val errorBody = response.body?.string() ?: "Unknown error"
                        onResult(Result.failure(Exception("HTTP ${response.code}: $errorBody")))
                    }
                }
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }.start()
    }
}
