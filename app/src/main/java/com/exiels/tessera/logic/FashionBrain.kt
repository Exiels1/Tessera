package com.exiels.tessera.logic

import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.data.model.Weather

data class FashionBrainDecision(
    val outfit: OutfitSuggestion,
    val reasoning: String,
    val theme: String? = null
)

interface FashionBrain {
    suspend fun chooseOutfit(
        candidates: List<OutfitSuggestion>,
        weather: Weather,
        mood: String,
        occasion: String
    ): FashionBrainDecision
}
