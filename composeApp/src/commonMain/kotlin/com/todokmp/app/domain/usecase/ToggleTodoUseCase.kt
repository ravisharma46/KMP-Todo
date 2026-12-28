package com.todokmp.app.domain.usecase

import com.todokmp.app.domain.repository.TodoRepository

class ToggleTodoUseCase(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(id: Long, isCompleted: Boolean) {
        repository.toggleTodo(id = id, isCompleted = isCompleted)
    }
}
