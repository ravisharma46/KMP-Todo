package com.todokmp.weather.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenMeteoResponseDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String = "GMT",
    @SerialName("current_weather")
    val currentWeather: CurrentWeatherDto? = null,
    val hourly: HourlyDto? = null
)

@Serializable
data class CurrentWeatherDto(
    val time: String,
    val temperature: Double,
    val windspeed: Double
)

@Serializable
data class HourlyDto(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m")
    val temperature2m: List<Double> = emptyList(),
    @SerialName("relativehumidity_2m")
    val relativeHumidity2m: List<Int> = emptyList(),
    @SerialName("windspeed_10m")
    val windSpeed10m: List<Double> = emptyList()
)
