package com.example.api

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

object GeminiAdvisor {
    private const val TAG = "GeminiAdvisor"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Queries the Gemini API to get professional styling tips for a given jewelry item.
     */
    suspend fun getStylingAdvice(
        jewelName: String,
        category: String,
        description: String,
        customerMessage: String = ""
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is missing. Using local expert advisor.")
            return@withContext getLocalStylingAdvice(jewelName, category)
        }

        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val systemPrompt = "You are an elite royal virtual shopper & jewelry brand stylist representing 'Prem Jewellers'. " +
                "You provide luxurious, helpful, and concise style pairings, outfit recommendations (necklines, colors, occasions) " +
                "for specific ornaments. Be polite, premium, and limit advice to 3 small bullet points or 100 words."

        val promptText = "Jewel Name: $jewelName\n" +
                "Category: $category\n" +
                "Details: $description\n" +
                "Customer Preference/Occasion: ${customerMessage.ifEmpty() { "A festive wedding or celebratory occasion." }}\n" +
                "Provide personalized try-on and styling recommendation."

        val requestJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", promptText) })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", systemPrompt) })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("maxOutputTokens", 250)
            })
        }

        try {
            val request = Request.Builder()
                .url(endpoint)
                .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Gemini call failed with code: ${response.code}")
                    return@withContext getLocalStylingAdvice(jewelName, category)
                }

                val bodyString = response.body?.string() ?: return@withContext getLocalStylingAdvice(jewelName, category)
                val jsonResponse = JSONObject(bodyString)
                val text = jsonResponse
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                return@withContext text.trim()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini styling API call", e)
            return@withContext getLocalStylingAdvice(jewelName, category)
        }
    }

    private fun getLocalStylingAdvice(jewelName: String, category: String): String {
        return when (category.lowercase()) {
            "necklace" -> """
                ✨ • Pair with a deep sweetheart, Sabrina, or off-shoulder neckline to let the collar structure stand out.
                🎨 • Complements ivory, champagne, and royal emerald silks perfectly.
                🏆 • Perfect for grand wedding functions, royal family gatherings, and high-jewelry events.
            """.trimIndent()
            "earring" -> """
                ✨ • Style with a sleek updo or a half-up hairstyle to showcase the reflective Polki / diamond facets.
                🎨 • Looks majestic contrasted against maroon, wine-red, or royal blue coordinates.
                🏆 • Excellent choice for cocktail dinners, sangeet functions, and evening galas.
            """.trimIndent()
            "tiara" -> """
                ✨ • We recommend styling this royal tiara positioned symmetrically with softly curled loose strands framing the jawline.
                🎨 • Matches pristine white laces, pastel lehengas, or diamond-paved coordinates.
                🏆 • Designed exclusively for royal occasions, receptions, and monumental stage entrances.
            """.trimIndent()
            "bracelet" -> """
                ✨ • Let this single statement piece rest elegantly on your wrist. Avoid sleeve cuffs that cover its detailed gold carvings.
                🎨 • Perfect alignment with gold-bordered lehengas or raw silk sarees in mustard yellow or ivory.
                🏆 • Ideal for festive pujas, close family celebrations, and formal cocktail events.
            """.trimIndent()
            "ring" -> """
                ✨ • Best worn on the index or ring finger of your dominant hand to draw focus during conversational gestures.
                🎨 • Harmonizes with soft rose-gold or metallic thread champagne embroideries.
                🏆 • Ideal for celebratory engagements, anniversary dinners, and lifestyle previews.
            """.trimIndent()
            else -> """
                ✨ • Designed as a focal statement ornament; contrast with muted background silks.
                🎨 • Complement with luxurious fabrics such as raw Banarasi or modern luxury satins.
                🏆 • Suitable for private viewings and wedding styling selections.
            """.trimIndent()
        }
    }
}
