package com.todokmp.weather.presentation

import com.todokmp.weather.domain.model.WeatherForecast

data class WeatherUiState(
    val isLoading: Boolean = false,
    val forecast: WeatherForecast? = null,
    val errorMessage: String? = null
)
