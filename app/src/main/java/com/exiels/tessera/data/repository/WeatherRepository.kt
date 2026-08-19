package com.exiels.tessera.data.repository

import com.exiels.tessera.data.model.Weather
import com.exiels.tessera.network.WeatherApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApiService
) {

    suspend fun getCurrentWeather(): Weather {
        return try {
            val response = api.getCurrentWeather(city = "Lagos")
            Weather(
                temperature = "${response.main.temp.toInt()}°",
                condition = response.weather.firstOrNull()?.main ?: "Sunny",
                city = response.name,
                humidity = response.main.humidity
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Weather(
                temperature = "72°",
                condition = "Dry",
                city = "Lagos",
                humidity = 45
            )
        }
    }
}
