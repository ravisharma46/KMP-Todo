package com.todokmp.weather.domain.model

data class CurrentWeather(
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    val time: String
)

data class HourlyWeatherItem(
    val time: String,
    val temperatureCelsius: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double
)

data class WeatherForecast(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val currentWeather: CurrentWeather?,
    val hourly: List<HourlyWeatherItem>
)
