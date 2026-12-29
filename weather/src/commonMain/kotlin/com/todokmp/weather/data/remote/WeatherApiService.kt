package com.todokmp.weather.data.remote

import com.todokmp.weather.data.remote.dto.OpenMeteoResponseDto
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query

interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun fetchForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("hourly") hourly: String = "temperature_2m,relativehumidity_2m,windspeed_10m"
    ): OpenMeteoResponseDto
}
