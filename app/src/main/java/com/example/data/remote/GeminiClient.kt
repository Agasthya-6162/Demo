package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

// Moshi data mapping for Gemini REST API
data class GeminiPart(
    val text: String
)

data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null
)

data class GeminiRequest(
    val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

// Response classes
data class GeminiResponsePart(
    val text: String?
)

data class GeminiResponseContent(
    val parts: List<GeminiResponsePart>?
)

data class GeminiResponseCandidate(
    val content: GeminiResponseContent?
)

data class GeminiResponse(
    val candidates: List<GeminiResponseCandidate>?
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val requestAdapter = moshi.adapter(GeminiRequest::class.java)
    private val responseAdapter = moshi.adapter(GeminiResponse::class.java)

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateResponse(prompt: String, chatHistory: List<GeminiContent> = emptyList()): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is missing. Please configure GEMINI_API_KEY inside the Secrets Panel of AI Studio"
        }

        // Build prompt + context
        val contentsList = mutableListOf<GeminiContent>()
        // Add past context if any
        contentsList.addAll(chatHistory)
        // Add current prompt
        contentsList.add(GeminiContent(parts = listOf(GeminiPart(text = prompt)), role = "user"))

        val systemInstruction = GeminiContent(
            parts = listOf(GeminiPart(text = "You are 'Campus Buddy', a friendly and intelligent AI chatbot for a College App. Your user is a college student, currently studying IT (Information Technology). You can help them with IT courses, coding concepts, study tips, SQL, and general college advice. Always keep your response concise, polite, encouraging, and formatted well with bullet points where appropriate."))
        )

        val geminiRequest = GeminiRequest(
            contents = contentsList,
            systemInstruction = systemInstruction
        )

        val jsonRequest = requestAdapter.toJson(geminiRequest)
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toRequestBody(mediaType)

        val url = "$BASE_URL?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string()
                if (!response.isSuccessful || bodyString == null) {
                    val errorCode = response.code
                    Log.e(TAG, "API call failed with code $errorCode. Response: $bodyString")
                    return@withContext "Error: Request failed with code $errorCode. Please verify your Gemini API key in the Secrets Panel."
                }

                val geminiResponse = responseAdapter.fromJson(bodyString)
                val responseText = geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                responseText ?: "I'm sorry, I couldn't formulate a response right now. Please try again."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating response", e)
            "Error: ${e.localizedMessage ?: "Unknown connection error occurred."}"
        }
    }
}
