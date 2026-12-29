package com.todokmp.app

import com.todokmp.app.data.local.TodoDatabaseFactory
import com.todokmp.app.di.appModule
import com.todokmp.app.presentation.todo.TodoUiState
import com.todokmp.app.presentation.todo.TodoViewModel
import com.todokmp.weather.di.weatherModule
import com.todokmp.weather.presentation.WeatherUiState
import com.todokmp.weather.presentation.WeatherViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.startKoin

fun interface FlowCancellable {
    fun cancel()
}

object KoinHelper : KoinComponent {
    private var isInitialized = false

    fun initKoin() {
        if (isInitialized) return
        startKoin {
            modules(
                appModule(TodoDatabaseFactory()),
                weatherModule
            )
        }
        isInitialized = true
    }

    fun getTodoViewModel(): TodoViewModel = get()

    fun getWeatherViewModel(): WeatherViewModel = get()

    fun observeTodoState(
        viewModel: TodoViewModel,
        onChange: (TodoUiState) -> Unit
    ): FlowCancellable = viewModel.uiState.observeOnMain(onChange)

    fun observeWeatherState(
        viewModel: WeatherViewModel,
        onChange: (WeatherUiState) -> Unit
    ): FlowCancellable = viewModel.uiState.observeOnMain(onChange)
}

private fun <T> StateFlow<T>.observeOnMain(onChange: (T) -> Unit): FlowCancellable {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val job = scope.launch {
        collect { value -> onChange(value) }
    }
    return FlowCancellable {
        job.cancel()
        scope.cancel()
    }
}
