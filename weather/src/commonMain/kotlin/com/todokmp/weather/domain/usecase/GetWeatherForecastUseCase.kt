package com.todokmp.weather.domain.usecase

import com.todokmp.weather.domain.model.WeatherForecast
import com.todokmp.weather.domain.repository.WeatherRepository

class GetWeatherForecastUseCase(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(
        latitude: Double = 52.52,
        longitude: Double = 13.41
    ): Result<WeatherForecast> = repository.getForecast(latitude = latitude, longitude = longitude)
}
