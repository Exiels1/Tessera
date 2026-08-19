package com.exiels.tessera.data.remote

import android.util.Log
import com.exiels.tessera.BuildConfig
import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.data.model.Weather
import com.exiels.tessera.logic.FashionBrain
import com.exiels.tessera.logic.FashionBrainDecision
import com.exiels.tessera.logic.PlaceholderFashionBrain
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GroqFashionBrain @Inject constructor(
    private val apiService: GroqApiService,
    private val gson: Gson,
    private val fallbackBrain: PlaceholderFashionBrain
) : FashionBrain {

    private val modelName = "openai/gpt-oss-120b"

    override suspend fun chooseOutfit(
        candidates: List<OutfitSuggestion>,
        weather: Weather,
        mood: String,
        occasion: String
    ): FashionBrainDecision = withContext(Dispatchers.IO) {
        if (candidates.isEmpty()) {
            return@withContext fallbackBrain.chooseOutfit(candidates, weather, mood, occasion)
        }

        try {
            val prompt = buildPrompt(candidates, weather, mood, occasion)
            
            val request = GroqRequest(
                model = modelName,
                messages = listOf(
                    GroqMessage(role = "system", content = "You are a professional fashion stylist AI for Tessera."),
                    GroqMessage(role = "user", content = prompt)
                ),
                responseFormat = GroqResponseFormat()
            )

            val apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}"
            val response = apiService.getChatCompletion(apiKey, request)
            
            val content = response.choices.firstOrNull()?.message?.content
                ?: return@withContext fallback(candidates, weather, mood, occasion)

            val decision = gson.fromJson(content, LLMFashionDecision::class.java)
            
            // Validate the ID exists in candidates
            val selectedOutfit = candidates.find { it.id == decision.selectedOutfitId }
                ?: return@withContext fallback(candidates, weather, mood, occasion)

            FashionBrainDecision(
                outfit = selectedOutfit,
                reasoning = decision.reasoning,
                theme = decision.theme
            )
        } catch (e: Exception) {
            Log.e("GroqFashionBrain", "Failed to get real fashion brain decision", e)
            fallback(candidates, weather, mood, occasion)
        }
    }

    private fun buildPrompt(
        candidates: List<OutfitSuggestion>,
        weather: Weather,
        mood: String,
        occasion: String
    ): String {
        val candidatesJson = candidates.map { outfit ->
            mapOf(
                "id" to outfit.id,
                "score" to outfit.score,
                "garments" to outfit.garments.map { "${it.name} (${it.color}, ${it.material})" }
            )
        }

        return """
            Current Context:
            - Weather: ${weather.temperature}, ${weather.condition} in ${weather.city}
            - Mood: $mood
            - Occasion: $occasion

            Candidates Outfits:
            ${gson.toJson(candidatesJson)}

            Instructions:
            1. Select the BEST outfit from the candidates above.
            2. Provide a short, stylish reasoning for this choice (max 2 sentences).
            3. Suggest a design theme (one word).

            Return ONLY a valid JSON object with:
            {
              "selectedOutfitId": "string",
              "reasoning": "string",
              "theme": "string"
            }
        """.trimIndent()
    }

    private suspend fun fallback(
        candidates: List<OutfitSuggestion>,
        weather: Weather,
        mood: String,
        occasion: String
    ): FashionBrainDecision {
        return fallbackBrain.chooseOutfit(candidates, weather, mood, occasion)
    }

    private data class LLMFashionDecision(
        val selectedOutfitId: String,
        val reasoning: String,
        val theme: String
    )
}
