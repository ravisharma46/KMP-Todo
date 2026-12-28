package com.todokmp.app.presentation.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todokmp.app.domain.model.TodoItem
import com.todokmp.app.domain.usecase.AddTodoResult
import com.todokmp.app.domain.usecase.AddTodoUseCase
import com.todokmp.app.domain.usecase.DeleteCompletedTodosUseCase
import com.todokmp.app.domain.usecase.DeleteTodoUseCase
import com.todokmp.app.domain.usecase.ObserveTodosUseCase
import com.todokmp.app.domain.usecase.ToggleTodoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class DialogDraft(
    val isAddDialogOpen: Boolean = false,
    val newTitle: String = "",
    val newDescription: String = "",
    val showTitleError: Boolean = false
)

class TodoViewModel(
    observeTodos: ObserveTodosUseCase,
    private val addTodo: AddTodoUseCase,
    private val toggleTodo: ToggleTodoUseCase,
    private val deleteTodo: DeleteTodoUseCase,
    private val deleteCompletedTodos: DeleteCompletedTodosUseCase
) : ViewModel() {

    private val dialogDraft = MutableStateFlow(DialogDraft())

    val uiState: StateFlow<TodoUiState> = combine(
        observeTodos(),
        dialogDraft
    ) { todos, draft ->
        TodoUiState(
            todos = todos,
            isAddDialogOpen = draft.isAddDialogOpen,
            newTitle = draft.newTitle,
            newDescription = draft.newDescription,
            showTitleError = draft.showTitleError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoUiState()
    )

    fun openAddDialog() {
        dialogDraft.value = DialogDraft(isAddDialogOpen = true)
    }

    fun dismissAddDialog() {
        dialogDraft.value = DialogDraft(isAddDialogOpen = false)
    }

    fun onTitleChange(title: String) {
        dialogDraft.update {
            it.copy(
                newTitle = title,
                showTitleError = if (title.isNotBlank()) false else it.showTitleError
            )
        }
    }

    fun onDescriptionChange(description: String) {
        dialogDraft.update { it.copy(newDescription = description) }
    }

    fun submitNewTodo() {
        val current = dialogDraft.value
        viewModelScope.launch {
            when (addTodo(current.newTitle, current.newDescription)) {
                AddTodoResult.EmptyTitle -> {
                    dialogDraft.update { it.copy(showTitleError = true) }
                }
                AddTodoResult.Success -> {
                    dialogDraft.value = DialogDraft(isAddDialogOpen = false)
                }
            }
        }
    }

    fun toggleTodo(item: TodoItem) {
        viewModelScope.launch {
            toggleTodo(item.id, !item.isCompleted)
        }
    }

    fun deleteTodo(id: Long) {
        viewModelScope.launch {
            deleteTodo.invoke(id)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            deleteCompletedTodos()
        }
    }
}
