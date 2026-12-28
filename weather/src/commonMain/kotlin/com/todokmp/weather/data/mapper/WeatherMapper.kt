package com.todokmp.weather.data.mapper

import com.todokmp.weather.data.remote.dto.OpenMeteoResponseDto
import com.todokmp.weather.domain.model.CurrentWeather
import com.todokmp.weather.domain.model.HourlyWeatherItem
import com.todokmp.weather.domain.model.WeatherForecast

fun OpenMeteoResponseDto.toDomain(): WeatherForecast {
    val hourlyItems = hourly?.let { h ->
        val count = minOf(
            h.time.size,
            h.temperature2m.size,
            h.relativeHumidity2m.size,
            h.windSpeed10m.size
        )
        List(count) { index ->
            HourlyWeatherItem(
                time = h.time[index],
                temperatureCelsius = h.temperature2m[index],
                humidityPercent = h.relativeHumidity2m[index],
                windSpeedKmh = h.windSpeed10m[index]
            )
        }
    } ?: emptyList()

    return WeatherForecast(
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        currentWeather = currentWeather?.let {
            CurrentWeather(
                temperatureCelsius = it.temperature,
                windSpeedKmh = it.windspeed,
                time = it.time
            )
        },
        hourly = hourlyItems
    )
}
