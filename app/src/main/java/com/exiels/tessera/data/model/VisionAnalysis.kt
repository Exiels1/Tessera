package com.exiels.tessera.data.model

import android.net.Uri

data class ClothingAnalysisResult(
    val category: String,
    val subcategory: String,
    val dominantColor: String,
    val pattern: String,
    val material: String,
    val styleVibe: String,
    val seasonSuitability: String,
    val formality: String,
    val confidence: Float,
    val isolationUri: Uri? = null
)
