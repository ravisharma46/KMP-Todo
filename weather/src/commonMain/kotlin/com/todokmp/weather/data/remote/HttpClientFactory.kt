package com.todokmp.weather.data.remote

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createWeatherHttpClient(): HttpClient {
    return HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }
    }
}

fun createKtorfit(httpClient: HttpClient): Ktorfit {
    return Ktorfit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .httpClient(httpClient)
        .build()
}
