package com.todokmp.weather

import com.todokmp.weather.data.remote.WeatherApiService
import com.todokmp.weather.data.remote.dto.CurrentWeatherDto
import com.todokmp.weather.data.remote.dto.HourlyDto
import com.todokmp.weather.data.remote.dto.OpenMeteoResponseDto
import com.todokmp.weather.data.repository.RemoteWeatherRepository
import com.todokmp.weather.domain.usecase.GetWeatherForecastUseCase
import com.todokmp.weather.presentation.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherFeatureTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsForecastSuccessfullyIntoUiState() = runTest {
        val fakeApi = object : WeatherApiService {
            override suspend fun fetchForecast(
                latitude: Double,
                longitude: Double,
                currentWeather: Boolean,
                hourly: String
            ): OpenMeteoResponseDto {
                return OpenMeteoResponseDto(
                    latitude = latitude,
                    longitude = longitude,
                    timezone = "GMT",
                    currentWeather = CurrentWeatherDto(
                        time = "2026-12-28T13:15",
                        temperature = 9.2,
                        windspeed = 20.9
                    ),
                    hourly = HourlyDto(
                        time = listOf("2026-12-28T00:00", "2026-12-28T01:00"),
                        temperature2m = listOf(5.1, 4.8),
                        relativeHumidity2m = listOf(80, 82),
                        windSpeed10m = listOf(12.3, 11.0)
                    )
                )
            }
        }

        val repository = RemoteWeatherRepository(fakeApi)
        val viewModel = WeatherViewModel(GetWeatherForecastUseCase(repository))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNotNull(state.forecast)
        assertEquals(9.2, state.forecast?.currentWeather?.temperatureCelsius)
        assertEquals(2, state.forecast?.hourly?.size)
        assertEquals(80, state.forecast?.hourly?.first()?.humidityPercent)
    }

    @Test
    fun handlesApiFailureGracefully() = runTest {
        val failingApi = object : WeatherApiService {
            override suspend fun fetchForecast(
                latitude: Double,
                longitude: Double,
                currentWeather: Boolean,
                hourly: String
            ): OpenMeteoResponseDto {
                throw IllegalStateException("Network unavailable")
            }
        }

        val repository = RemoteWeatherRepository(failingApi)
        val viewModel = WeatherViewModel(GetWeatherForecastUseCase(repository))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.forecast)
        assertEquals("Network unavailable", state.errorMessage)
    }
}
