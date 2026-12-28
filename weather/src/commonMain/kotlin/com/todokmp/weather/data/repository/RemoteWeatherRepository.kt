package com.todokmp.weather.data.repository

import com.todokmp.weather.data.mapper.toDomain
import com.todokmp.weather.data.remote.WeatherApiService
import com.todokmp.weather.domain.model.WeatherForecast
import com.todokmp.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.CancellationException

class RemoteWeatherRepository(
    private val apiService: WeatherApiService
) : WeatherRepository {

    override suspend fun getForecast(
        latitude: Double,
        longitude: Double
    ): Result<WeatherForecast> {
        return try {
            val response = apiService.fetchForecast(latitude = latitude, longitude = longitude)
            Result.success(response.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
