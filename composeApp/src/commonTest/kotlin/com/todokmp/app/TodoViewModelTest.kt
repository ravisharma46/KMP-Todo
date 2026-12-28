package com.todokmp.app

import com.todokmp.app.domain.model.TodoItem
import com.todokmp.app.domain.repository.TodoRepository
import com.todokmp.app.domain.usecase.AddTodoUseCase
import com.todokmp.app.domain.usecase.DeleteCompletedTodosUseCase
import com.todokmp.app.domain.usecase.DeleteTodoUseCase
import com.todokmp.app.domain.usecase.ObserveTodosUseCase
import com.todokmp.app.domain.usecase.ToggleTodoUseCase
import com.todokmp.app.presentation.todo.TodoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repository: TodoRepository): TodoViewModel = TodoViewModel(
        observeTodos = ObserveTodosUseCase(repository),
        addTodo = AddTodoUseCase(repository),
        toggleTodo = ToggleTodoUseCase(repository),
        deleteTodo = DeleteTodoUseCase(repository),
        deleteCompletedTodos = DeleteCompletedTodosUseCase(repository)
    )

    @Test
    fun addAndDeleteTodoUpdatesState() = runTest {
        val repository = FakeTodoRepository()
        val viewModel = createViewModel(repository)

        viewModel.openAddDialog()
        viewModel.onTitleChange("Buy milk")
        viewModel.onDescriptionChange("2 liters")
        viewModel.submitNewTodo()
        advanceUntilIdle()

        val afterAdd = viewModel.uiState.first { it.todos.isNotEmpty() }
        assertEquals(1, afterAdd.todos.size)
        assertEquals("Buy milk", afterAdd.todos.first().title)
        assertEquals("2 liters", afterAdd.todos.first().description)
        assertFalse(afterAdd.isAddDialogOpen)

        val addedId = afterAdd.todos.first().id
        viewModel.deleteTodo(addedId)
        advanceUntilIdle()

        val afterDelete = viewModel.uiState.first { it.todos.isEmpty() }
        assertTrue(afterDelete.todos.isEmpty())
    }

    @Test
    fun emptyTitleShowsValidationError() = runTest {
        val repository = FakeTodoRepository()
        val viewModel = createViewModel(repository)

        viewModel.openAddDialog()
        viewModel.onTitleChange("   ")
        viewModel.submitNewTodo()
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.isAddDialogOpen }
        assertTrue(state.showTitleError)
        assertTrue(state.todos.isEmpty())
    }

    private class FakeTodoRepository : TodoRepository {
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
