package com.exiels.tessera.logic

import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.data.model.Weather
import javax.inject.Inject

class PlaceholderFashionBrain @Inject constructor() : FashionBrain {
    
    override suspend fun chooseOutfit(
        candidates: List<OutfitSuggestion>,
        weather: Weather,
        mood: String,
        occasion: String
    ): FashionBrainDecision {
        // Pick the highest-scored candidate
        val bestOutfit = candidates.maxByOrNull { it.score } 
            ?: throw IllegalArgumentException("Candidate list cannot be empty")

        val topItem = bestOutfit.garments.find { it.category.equals("Top", ignoreCase = true) }?.name ?: "this piece"
        
        val reasoning = "Based on your $mood mood and the $occasion occasion, I've selected an outfit centered around $topItem. It's a perfect match for the ${weather.temperature} and ${weather.condition} weather in ${weather.city} today."

        return FashionBrainDecision(
            outfit = bestOutfit,
            reasoning = reasoning,
            theme = mood
        )
    }
}
