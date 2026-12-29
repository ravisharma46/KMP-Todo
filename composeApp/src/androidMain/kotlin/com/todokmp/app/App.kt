package com.todokmp.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.todokmp.app.data.local.TodoDatabaseFactory
import com.todokmp.app.di.appModule
import com.todokmp.app.presentation.todo.TodoScreen
import com.todokmp.app.presentation.todo.TodoViewModel
import com.todokmp.weather.di.weatherModule
import com.todokmp.weather.presentation.WeatherRoute
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel

private enum class AppDestination {
    Todos,
    Weather
}

@Composable
fun App(databaseFactory: TodoDatabaseFactory) {
    KoinApplication(
        application = {
            modules(appModule(databaseFactory), weatherModule)
        }
    ) {
        val todoViewModel = koinViewModel<TodoViewModel>()

        var currentDestination by rememberSaveable { mutableStateOf(AppDestination.Todos) }

        MaterialTheme(
            colorScheme = lightColorScheme()
        ) {
            when (currentDestination) {
                AppDestination.Todos -> {
                    TodoScreen(
                        viewModel = todoViewModel,
                        onOpenWeather = { currentDestination = AppDestination.Weather }
                    )
                }

                AppDestination.Weather -> {
                    WeatherRoute(
                        onBack = { currentDestination = AppDestination.Todos }
                    )
                }
            }
        }
    }
}
