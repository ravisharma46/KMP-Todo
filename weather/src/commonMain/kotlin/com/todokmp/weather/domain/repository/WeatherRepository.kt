package com.todokmp.weather.domain.repository

import com.todokmp.weather.domain.model.WeatherForecast

interface WeatherRepository {
    suspend fun getForecast(
        latitude: Double = 52.52,
        longitude: Double = 13.41
    ): Result<WeatherForecast>
}
