package com.exiels.tessera.data.remote

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.exiels.tessera.BuildConfig
import com.exiels.tessera.data.model.ClothingAnalysisResult
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject

class GroqVisionAnalyzer @Inject constructor(
    private val apiService: GroqApiService,
    private val gson: Gson,
    @ApplicationContext private val context: Context
) : VisionAnalyzer {

    override suspend fun analyzeGarment(imageUri: Uri): Result<ClothingAnalysisResult> = withContext(Dispatchers.IO) {
        try {
            val base64Image = encodeImageToBase64(imageUri)
                ?: return@withContext Result.failure(Exception("Failed to encode image"))

            val prompt = """
                Analyze the clothing garment in this image.
                Return a structured JSON object with the following fields:
                - category: (Top, Bottom, Dress, Outerwear, Shoes, Accessory, Other)
                - subcategory: (e.g. Hoodie, T-Shirt, Denim Jeans, Sneaker, etc.)
                - dominantColor: (The primary color name)
                - pattern: (Solid, Striped, Plaid, Graphic, Floral, Checkered, Textured, Other)
                - material: (Cotton, Denim, Wool, Leather, etc.)
                - styleVibe: (Drippy, Serious, Attractive, Normal)
                - seasonSuitability: (Summer, Winter, Spring, Autumn, All)
                - formality: (Casual, Smart Casual, Formal, Athletic)
                - confidence: (Float between 0.0 and 1.0)
                
                Ensure the response is valid JSON.
            """.trimIndent()

            val request = GroqRequest(
                model = "qwen/qwen3.6-27b",
                messages = listOf(
                    GroqMessage(
                        role = "user",
                        content = listOf(
                            GroqContent(type = "text", text = prompt),
                            GroqContent(
                                type = "image_url",
                                imageUrl = GroqImageUrl(url = "data:image/jpeg;base64,$base64Image")
                            )
                        )
                    )
                ),
                responseFormat = GroqResponseFormat()
            )

            // API Key should be provided via BuildConfig or a safe mechanism
            // For now we use BuildConfig.GROQ_API_KEY which the user should set in local.properties
            val apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}"
            
            val response = apiService.getChatCompletion(apiKey, request)
            val content = response.choices.firstOrNull()?.message?.content
                ?: return@withContext Result.failure(Exception("Empty response from AI"))

            val result = gson.fromJson(content, ClothingAnalysisResult::class.java)
            Result.success(result)
        } catch (e: Exception) {
            Log.e("GroqVisionAnalyzer", "Analysis failed", e)
            Result.failure(e)
        }
    }

    private fun encodeImageToBase64(imageUri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            if (bytes != null) {
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
