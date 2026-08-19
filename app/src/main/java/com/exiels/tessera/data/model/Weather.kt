package com.exiels.tessera.data.model

data class Weather(
    val temperature: String = "20°",
    val condition: String = "Sunny",
    val city: String = "Lagos",
    val humidity: Int = 0
)
