package com.todokmp.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.todokmp.app.domain.model.TodoItem
import com.todokmp.app.domain.repository.TodoRepository
import com.todokmp.app.domain.usecase.AddTodoUseCase
import com.todokmp.app.domain.usecase.DeleteCompletedTodosUseCase
import com.todokmp.app.domain.usecase.DeleteTodoUseCase
import com.todokmp.app.domain.usecase.ObserveTodosUseCase
import com.todokmp.app.domain.usecase.ToggleTodoUseCase
import com.todokmp.app.presentation.todo.TodoScreen
import com.todokmp.app.presentation.todo.TodoViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TodoScreenAndroidUiTest {

    @Test
    fun addAndDeleteTodoTaskAndTriggerWeatherCta() = runComposeUiTest {
        val repository = InMemoryTodoRepository()
        val viewModel = TodoViewModel(
            observeTodos = ObserveTodosUseCase(repository),
            addTodo = AddTodoUseCase(repository),
            toggleTodo = ToggleTodoUseCase(repository),
            deleteTodo = DeleteTodoUseCase(repository),
            deleteCompletedTodos = DeleteCompletedTodosUseCase(repository)
        )
        var weatherClicked = false

        setContent {
            MaterialTheme {
                TodoScreen(
                    viewModel = viewModel,
                    onOpenWeather = { weatherClicked = true }
                )
            }
        }

        onNodeWithText("No tasks yet").assertIsDisplayed()

        onNodeWithContentDescription("Add todo task").performClick()
        onNodeWithText("Task title").performTextInput("Buy groceries")
        onNodeWithText("Add Task").performClick()

        onNodeWithText("Buy groceries").assertIsDisplayed()

        onNodeWithContentDescription("Delete task").performClick()
        onNodeWithText("No tasks yet").assertIsDisplayed()

        onNodeWithText("Weather").performClick()
        assertTrue(weatherClicked)
    }

    private class InMemoryTodoRepository : TodoRepository {
        private val items = MutableStateFlow<List<TodoItem>>(emptyList())
        private var nextId = 1L

        override fun observeTodos(): Flow<List<TodoItem>> = items

        override suspend fun addTodo(title: String, description: String) {
            val item = TodoItem(
                id = nextId++,
                title = title,
                description = description,
                isCompleted = false,
                createdAt = nextId
            )
            items.value = listOf(item) + items.value
        }

        override suspend fun toggleTodo(id: Long, isCompleted: Boolean) {
            items.value = items.value.map {
                if (it.id == id) it.copy(isCompleted = isCompleted) else it
            }
        }

        override suspend fun deleteTodo(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }

        override suspend fun deleteCompleted() {
            items.value = items.value.filterNot { it.isCompleted }
        }
    }
}
