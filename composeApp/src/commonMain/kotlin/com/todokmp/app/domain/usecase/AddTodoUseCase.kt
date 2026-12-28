package com.todokmp.app.domain.usecase

import com.todokmp.app.domain.repository.TodoRepository

sealed interface AddTodoResult {
    data object Success : AddTodoResult
    data object EmptyTitle : AddTodoResult
}

class AddTodoUseCase(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(title: String, description: String = ""): AddTodoResult {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return AddTodoResult.EmptyTitle
        }
        repository.addTodo(
            title = trimmedTitle,
            description = description.trim()
        )
        return AddTodoResult.Success
    }
}
