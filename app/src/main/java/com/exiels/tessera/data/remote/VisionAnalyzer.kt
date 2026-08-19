package com.exiels.tessera.data.remote

import android.net.Uri
import com.exiels.tessera.data.model.ClothingAnalysisResult

interface VisionAnalyzer {
    suspend fun analyzeGarment(imageUri: Uri): Result<ClothingAnalysisResult>
}
