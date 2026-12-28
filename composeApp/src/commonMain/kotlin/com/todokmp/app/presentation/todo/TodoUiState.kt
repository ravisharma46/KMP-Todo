package com.todokmp.app.presentation.todo

import com.todokmp.app.domain.model.TodoItem

data class TodoUiState(
    val todos: List<TodoItem> = emptyList(),
    val isAddDialogOpen: Boolean = false,
    val newTitle: String = "",
    val newDescription: String = "",
    val showTitleError: Boolean = false
) {
    val activeCount: Int get() = todos.count { !it.isCompleted }
    val completedCount: Int get() = todos.count { it.isCompleted }
}
