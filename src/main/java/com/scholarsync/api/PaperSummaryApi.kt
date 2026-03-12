package com.scholarsync.api

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * API client for fetching AI-generated paper summary from the backend.
 * Uses API base URL and optional API key (Bearer token) from preferences.
 */
data class SummaryResponse(
    val id: String,
    @SerializedName("paper_id") val paperId: String,
    val purpose: String,
    val methodology: String,
    @SerializedName("key_results") val keyResults: String,
    val limitations: String,
    val relevance: String,
    @SerializedName("generated_at") val generatedAt: String?,
    @SerializedName("model_version") val modelVersion: String?
)

interface PaperSummaryApi {
    fun fetchSummary(paperId: String, baseUrl: String, apiKey: String?, onResult: (Result<SummaryResponse>) -> Unit)
}

class PaperSummaryApiImpl : PaperSummaryApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    override fun fetchSummary(paperId: String, baseUrl: String, apiKey: String?, onResult: (Result<SummaryResponse>) -> Unit) {
        val url = baseUrl.trimEnd('/') + "/v1/papers/$paperId/summary"
        val requestBuilder = Request.Builder().url(url).get()
        apiKey?.takeIf { it.isNotBlank() }?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        val request = requestBuilder.build()
        Thread {
            try {
                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    val body = response.body?.string() ?: "Unknown error"
                    onResult(Result.failure(Exception("HTTP ${response.code}: $body")))
                    return@Thread
                }
                val json = response.body?.string() ?: ""
                val summary = com.google.gson.Gson().fromJson(json, SummaryResponse::class.java)
                onResult(Result.success(summary))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }.start()
    }
}
