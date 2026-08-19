package com.exiels.tessera.domain

import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.Weather
import com.exiels.tessera.logic.FashionBrain
import com.exiels.tessera.logic.FashionBrainDecision
import com.exiels.tessera.logic.OutfitEngine
import javax.inject.Inject

class GetTodaysOutfitUseCase @Inject constructor(
    private val outfitEngine: OutfitEngine,
    private val fashionBrain: FashionBrain
) {
    suspend operator fun invoke(
        wardrobe: List<Clothes>,
        weather: Weather,
        mood: String,
        occasion: String
    ): FashionBrainDecision {
        val candidates = outfitEngine.suggestOutfits(
            wardrobe = wardrobe,
            weather = weather,
            mood = mood
        )
        
        return fashionBrain.chooseOutfit(
            candidates = candidates,
            weather = weather,
            mood = mood,
            occasion = occasion
        )
    }
}
