package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ==========================================
// Gemini API Response/Request Data Classes (Moshi Compatible)
// ==========================================

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

// ==========================================
// Retrofit API Service
// ==========================================

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// ==========================================
// Retrofit Client Singleton
// ==========================================

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

// ==========================================
// API Helper Wrapper
// ==========================================

object GeminiClient {
    suspend fun generateIntervention(tone: String, challengeType: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // API key not set or placeholder; return standard offline fallback challenge
            return getOfflineChallenge(challengeType, tone)
        }

        val prompt = when (challengeType.lowercase()) {
            "breathing" -> "Generate a unique 30-second breathing exercise designed to lower anxiety and break screen trance. Tone: $tone."
            "stretch" -> "Generate a quick, physical micro-stretching routine (2-3 physical steps) with instructions that can be done at a desk. Tone: $tone."
            "hydration" -> "Generate an engaging, creative hydration micro-challenge with a scientific or motivational fact about drinking water and focus. Tone: $tone."
            "gratitude" -> "Generate a thoughtful, deeply reflective 1-minute gratitude prompt or self-reflection question. Tone: $tone."
            "focus" -> "Generate a grounding focus-reset exercise (focusing on sight, touch, or light breath) to transition from doomscrolling back to productive work. Tone: $tone."
            else -> "Generate a quick 30-second focus-centering mindfulness break. Tone: $tone."
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            systemInstruction = Content(
                parts = listOf(
                    Part(
                        text = "You are an expert digital wellness coach. Create highly engaging, short wellness micro-challenges (maximum 2-3 lines of text) that are comforting and easy to complete immediately. Avoid any introductory or closing text. Simply output the challenge instruction directly."
                    )
                )
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                ?: getOfflineChallenge(challengeType, tone)
        } catch (e: Exception) {
            getOfflineChallenge(challengeType, tone)
        }
    }

    fun getOfflineChallenge(type: String, tone: String): String {
        val challenges = when (type.lowercase()) {
            "breathing" -> when (tone.lowercase()) {
                "strict" -> "Stop scrolling immediately. Close your eyes. Take 4 slow breaths: inhale for 4 seconds, hold for 4, exhale for 4. Reclaim your time now."
                "energetic" -> "Let's reset! Fill your lungs to full capacity with a quick double-inhale, then release with a loud sigh. Feel that energy surge!"
                else -> "Gently rest your hands. Take a slow, soft breath in, feeling your chest rise... and slowly let it go. You are back in control."
            }
            "stretch" -> when (tone.lowercase()) {
                "strict" -> "Lock your phone screen. Roll your shoulders back 5 times, stretch your arms above your head, and stand up. Refuse to sit scroll-locked."
                "energetic" -> "Shake it out! Raise your hands to the sky, open your chest, and take a big side-stretch. Jump-start your body!"
                else -> "Gently roll your head in a soft circle. Clasp your hands behind your back, pulling slightly downward to release neck tension."
            }
            "hydration" -> when (tone.lowercase()) {
                "strict" -> "Doomscrolling dehydrates your focus. Drink a full glass of water right now. Your brain needs it to operate at full focus."
                "energetic" -> "Hydration checkpoint! Go grab a crisp glass of water. Wake up your brain cells and feel the instant refresh!"
                else -> "Treat yourself to a quiet sip of water. Feel the cool liquid grounding you in the present moment."
            }
            "gratitude" -> when (tone.lowercase()) {
                "strict" -> "Write down one thing you achieved today, however small, instead of comparing yourself to curated feeds on social media."
                "energetic" -> "Think of one person you're super glad to have in your life! Send them a quick mental thank you, or text them standard!"
                else -> "Reflect on one small comfort you experienced today—a warm cup, a soft seat, or a quiet breath. Feel appreciation for it."
            }
            "focus" -> when (tone.lowercase()) {
                "strict" -> "Acknowledge the scrolling loop has triggered. Turn your screen to grayscale or lock it. Write down exactly what you should be doing right now."
                "energetic" -> "Switch gears! Clap your hands twice, stand up, and look at the furthest object you can see for 10 seconds. Now attack your real goals!"
                else -> "Find 3 blue objects around you. Touch one of them. Take a deep breath to ground yourself in space before putting down your phone."
            }
            else -> "Take 10 seconds to rest your eyes on something far away. Reconnect with the physical room."
        }
        return challenges
    }
}
