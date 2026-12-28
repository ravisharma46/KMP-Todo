package com.todokmp.app.domain.repository

import com.todokmp.app.domain.model.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun observeTodos(): Flow<List<TodoItem>>
    suspend fun addTodo(title: String, description: String = "")
    suspend fun toggleTodo(id: Long, isCompleted: Boolean)
    suspend fun deleteTodo(id: Long)
    suspend fun deleteCompleted()
}
