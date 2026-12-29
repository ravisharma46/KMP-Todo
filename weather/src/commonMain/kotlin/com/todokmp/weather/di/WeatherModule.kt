package com.todokmp.weather.di

import com.todokmp.weather.data.remote.WeatherApiService
import com.todokmp.weather.data.remote.createKtorfit
import com.todokmp.weather.data.remote.createWeatherApiService
import com.todokmp.weather.data.remote.createWeatherHttpClient
import com.todokmp.weather.data.repository.RemoteWeatherRepository
import com.todokmp.weather.domain.repository.WeatherRepository
import com.todokmp.weather.domain.usecase.GetWeatherForecastUseCase
import com.todokmp.weather.presentation.WeatherViewModel
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val weatherModule = module {
    single<HttpClient> { createWeatherHttpClient() }
    single<Ktorfit> { createKtorfit(get()) }
    single<WeatherApiService> { get<Ktorfit>().createWeatherApiService() }
    single<WeatherRepository> { RemoteWeatherRepository(get()) }
    factory { GetWeatherForecastUseCase(get()) }
    viewModel { WeatherViewModel(get()) }
}
