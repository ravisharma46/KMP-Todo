package com.todokmp.app.domain.usecase

import com.todokmp.app.domain.repository.TodoRepository

class DeleteTodoUseCase(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteTodo(id)
    }
}
