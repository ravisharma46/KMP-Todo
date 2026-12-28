package com.todokmp.app.domain.usecase

import com.todokmp.app.domain.model.TodoItem
import com.todokmp.app.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow

class ObserveTodosUseCase(
    private val repository: TodoRepository
) {
    operator fun invoke(): Flow<List<TodoItem>> = repository.observeTodos()
}
