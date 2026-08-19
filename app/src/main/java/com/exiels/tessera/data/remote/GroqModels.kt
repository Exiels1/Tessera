package com.exiels.tessera.data.remote

import com.google.gson.annotations.SerializedName

data class GroqRequest(
    val model: String,
    val messages: List<GroqMessage>,
    @SerializedName("response_format")
    val responseFormat: GroqResponseFormat? = null,
    val temperature: Float = 0.2f
)

data class GroqResponseFormat(
    val type: String = "json_object"
)

data class GroqMessage(
    val role: String,
    val content: Any // Can be String or List<GroqContent>
)

data class GroqContent(
    val type: String,
    val text: String? = null,
    @SerializedName("image_url")
    val imageUrl: GroqImageUrl? = null
)

data class GroqImageUrl(
    val url: String // "data:image/jpeg;base64,{base64_image}"
)

data class GroqResponse(
    val choices: List<GroqChoice>
)

data class GroqChoice(
    val message: GroqResponseMessage
)

data class GroqResponseMessage(
    val content: String
)
