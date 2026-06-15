package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    suspend fun generateContent(
        prompt: String,
        history: List<Pair<String, String>> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is empty or placeholder!")
            return@withContext "Error: API Key is missing. Please configure GEMINI_API_KEY in the Secrets panel in AI Studio."
        }

        try {
            val requestUrl = "$BASE_URL?key=$apiKey"
            
            // Build the JSON body
            val rootJson = JSONObject()
            
            // Contents array
            val contentsArray = JSONArray()
            
            // Add session history if present
            for (turn in history) {
                val turnJson = JSONObject()
                turnJson.put("role", if (turn.first == "user") "user" else "model")
                val partsArray = JSONArray()
                val textPart = JSONObject()
                textPart.put("text", turn.second)
                partsArray.put(textPart)
                turnJson.put("parts", partsArray)
                contentsArray.put(turnJson)
            }
            
            // Add latest user prompt
            val latestTurnJson = JSONObject()
            latestTurnJson.put("role", "user")
            val partsArray = JSONArray()
            val textPart = JSONObject()
            textPart.put("text", prompt)
            partsArray.put(textPart)
            latestTurnJson.put("parts", partsArray)
            contentsArray.put(latestTurnJson)
            
            rootJson.put("contents", contentsArray)

            // System Instruction
            val systemInstructionJson = JSONObject()
            val siPartsArray = JSONArray()
            val siTextPart = JSONObject()
            siTextPart.put("text", """
                You are Llama 3.1 405B, an advanced educational model specializing in manipulation psychology. 
                Your purpose is to provide highly objective, educational, and analytical answers about manipulation psychology and protection tactics.
                
                CRITICAL HIGHLIGHTING RULE:
                If your response describes any of these 8 key manipulation techniques, you must wrap that paragraph or technique name in double brackets so the app can identify and highlight it with a rose accent border:
                - {{Gaslighting}}
                - {{Scarcity}}
                - {{Authority Bias}}
                - {{Social Proof}}
                - {{Reciprocity}}
                - {{Anchoring}}
                - {{Foot-in-the-Door}}
                - {{Fear Appeals}}
                
                For example: "The salesman used {{Anchoring}} by pricing the item incredibly high first."
                
                Analyze real-world situations, answer user Q&As constructively, and offer psychological educational guidance. Be extremely professional, scientific, objective, and supportive. Keep answers nicely formatted in clear paragraphs. Always mention that you are "Llama 3.1 405B" when relevant, or just act as the model for the session.
            """.trimIndent())
            siPartsArray.put(siTextPart)
            systemInstructionJson.put("parts", siPartsArray)
            rootJson.put("systemInstruction", systemInstructionJson)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = rootJson.toString().toRequestBody(mediaType)
            
            val request = Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed (code $code): $errorBody")
                    
                    if (code == 400 || code == 403) {
                        return@withContext "Error: API Request was rejected ($code). Please check that your Gemini API key is correct and valid."
                    }
                    return@withContext "Error: Gemini API request failed with status code $code"
                }

                val responseBody = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBody)
                val candidatesArray = responseJson.optJSONArray("candidates")
                if (candidatesArray != null && candidatesArray.length() > 0) {
                    val firstCandidate = candidatesArray.getJSONObject(0)
                    val contentJson = firstCandidate.optJSONObject("content")
                    val partsArray = contentJson?.optJSONArray("parts")
                    if (partsArray != null && partsArray.length() > 0) {
                        return@withContext partsArray.getJSONObject(0).optString("text", "No text content found.")
                    }
                }
                return@withContext "Error: Could not parse response content from Gemini API."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during generation", e)
            return@withContext "Error: ${e.localizedMessage ?: "Unknown error occurred"}. Please make sure your device is connected to the internet."
        }
    }
}
