package com.todokmp.weather.data.remote

import com.todokmp.weather.data.remote.dto.OpenMeteoResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

interface WeatherApiService {
    suspend fun fetchForecast(
        latitude: Double,
        longitude: Double
    ): OpenMeteoResponseDto
}

class KtorWeatherApiService(
    private val httpClient: HttpClient
) : WeatherApiService {

    override suspend fun fetchForecast(
        latitude: Double,
        longitude: Double
    ): OpenMeteoResponseDto {
        return httpClient.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current_weather", true)
            parameter("hourly", "temperature_2m,relativehumidity_2m,windspeed_10m")
        }.body()
    }
}
