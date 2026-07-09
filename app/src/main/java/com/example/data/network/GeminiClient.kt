package com.example.data.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    suspend fun generateContent(
        prompt: String,
        systemInstruction: String? = null,
        responseJson: Boolean = false
    ): String? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is empty or placeholder!")
            return@withContext null
        }

        val url = "$BASE_URL?key=$apiKey"

        // Build the request JSON manually to avoid complex serialization boilerplate
        val escapedPrompt = escapeJsonString(prompt)
        val partsJson = """{"text": "$escapedPrompt"}"""

        val systemInstructionBlock = if (systemInstruction != null) {
            val escapedSystem = escapeJsonString(systemInstruction)
            """, "systemInstruction": {"parts": [{"text": "$escapedSystem"}]}"""
        } else {
            ""
        }

        val responseConfigBlock = if (responseJson) {
            """, "generationConfig": {"responseMimeType": "application/json"}"""
        } else {
            ""
        }

        val requestBodyJson = """
            {
                "contents": [
                    {
                        "parts": [
                            $partsJson
                        ]
                    }
                ]
                $systemInstructionBlock
                $responseConfigBlock
            }
        """.trimIndent()

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = requestBodyJson.toRequestBody(mediaType)

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string()
                    Log.e(TAG, "Unsuccessful response: ${response.code}, body: $errorBody")
                    return@withContext null
                }

                val bodyString = response.body?.string() ?: return@withContext null
                return@withContext parseResponse(bodyString)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call", e)
            return@withContext null
        }
    }

    private fun escapeJsonString(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseResponse(jsonString: String): String? {
        return try {
            val mapAdapter = moshi.adapter(Map::class.java)
            val root = mapAdapter.fromJson(jsonString) as? Map<String, Any>
            val candidates = root?.get("candidates") as? List<Map<String, Any>>
            val firstCandidate = candidates?.firstOrNull()
            val content = firstCandidate?.get("content") as? Map<String, Any>
            val parts = content?.get("parts") as? List<Map<String, Any>>
            val firstPart = parts?.firstOrNull()
            firstPart?.get("text") as? String
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse response JSON", e)
            null
        }
    }
}
