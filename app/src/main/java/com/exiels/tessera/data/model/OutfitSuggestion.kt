package com.exiels.tessera.data.model

data class OutfitSuggestion(
    val id: String,
    val garments: List<Clothes>,
    val prompt: String,
    val imageUrl: String,
    val score: Int
)
