package com.todokmp.app.domain.usecase

import com.todokmp.app.domain.repository.TodoRepository

class DeleteCompletedTodosUseCase(
    private val repository: TodoRepository
) {
    suspend operator fun invoke() {
        repository.deleteCompleted()
    }
}
