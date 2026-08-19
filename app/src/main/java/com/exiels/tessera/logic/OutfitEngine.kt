package com.exiels.tessera.logic

import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.data.model.Weather

class OutfitEngine {

    fun suggestOutfits(
        wardrobe: List<Clothes>,
        weather: Weather,
        mood: String
    ): List<OutfitSuggestion> {
        // Filter wardrobe based on season
        val seasonMatched = wardrobe.filter { clothes ->
            clothes.season.equals(getSeasonForWeather(weather), ignoreCase = true) || 
            clothes.season.equals("All", ignoreCase = true)
        }
        
        // Group by category
        val tops = seasonMatched.filter { it.category.equals("Top", ignoreCase = true) }
        val bottoms = seasonMatched.filter { it.category.equals("Bottom", ignoreCase = true) }
        val shoes = seasonMatched.filter { it.category.equals("Shoes", ignoreCase = true) }
        
        // Generate combinations
        val suggestions = mutableListOf<OutfitSuggestion>()
        
        // Use nested loops but limit iterations for performance
        // Prioritize items that match the mood style
        val sortedTops = tops.sortedByDescending { if (it.style.equals(mood, ignoreCase = true)) 1 else 0 }
        val sortedBottoms = bottoms.sortedByDescending { if (it.style.equals(mood, ignoreCase = true)) 1 else 0 }
        
        for (top in sortedTops.take(5)) {
            for (bottom in sortedBottoms.take(5)) {
                for (shoe in shoes.take(3)) {
                    val score = calculateScore(top, bottom, shoe, weather, mood)
                    suggestions.add(
                        OutfitSuggestion(
                            id = System.currentTimeMillis().toString() + top.id + bottom.id,
                            garments = listOf(top, bottom, shoe),
                            prompt = getPromptForMood(mood),
                            imageUrl = top.imageUri, // Simplified: use top's image as preview
                            score = score
                        )
                    )
                }
            }
        }
        
        return suggestions
            .sortedByDescending { it.score }
            .distinctBy { it.garments.map { g -> g.id }.sorted().joinToString(",") }
            .take(3)
    }

    private fun getSeasonForWeather(weather: Weather): String {
        val temp = weather.temperature.replace("°", "").toIntOrNull() ?: 20
        return when (temp) {
            in 22..40 -> "Summer"
            in 12..21 -> "Spring"
            in 5..11 -> "Autumn"
            else -> "Winter"
        }
    }

    private fun calculateScore(
        top: Clothes,
        bottom: Clothes,
        shoes: Clothes,
        weather: Weather,
        mood: String
    ): Int {
        var score = 60
        
        // Mood/Style Match (High priority)
        if (top.style.equals(mood, ignoreCase = true)) score += 15
        if (bottom.style.equals(mood, ignoreCase = true)) score += 10
        if (shoes.style.equals(mood, ignoreCase = true)) score += 5
        
        // Temperature matching
        val temp = weather.temperature.replace("°", "").toIntOrNull() ?: 20
        if (temp > 25 && (top.material.contains("Cotton", true) || top.material.contains("Linen", true))) score += 5
        if (temp < 15 && (top.material.contains("Wool", true) || top.material.contains("Polyester", true))) score += 5
        
        // Pairing bonus (same style between items)
        if (top.style.equals(bottom.style, ignoreCase = true)) score += 5
        
        return score.coerceIn(0, 100)
    }

    private fun getPromptForMood(mood: String): String {
        return when (mood.lowercase()) {
            "drippy" -> "This one's got range today."
            "attractive" -> "You're turning heads today."
            "serious" -> "Clean, structured, and ready."
            "normal" -> "Your vibe, your rules."
            else -> "Refined for your day."
        }
    }
}
