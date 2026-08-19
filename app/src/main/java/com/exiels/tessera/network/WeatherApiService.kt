package com.exiels.tessera.network

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") city: String = "Lagos",
        @Query("appid") apiKey: String = "YOUR_API_KEY",
        @Query("units") units: String = "metric"
    ): WeatherResponse
}
