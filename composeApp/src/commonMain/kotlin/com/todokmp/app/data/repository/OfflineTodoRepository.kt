package com.todokmp.app.data.repository

import com.todokmp.app.data.local.TodoDao
import com.todokmp.app.data.local.TodoEntity
import com.todokmp.app.data.mapper.toDomain
import com.todokmp.app.domain.model.TodoItem
import com.todokmp.app.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

class OfflineTodoRepository(
    private val todoDao: TodoDao,
    private val clock: Clock = Clock.System
) : TodoRepository {

    override fun observeTodos(): Flow<List<TodoItem>> {
        return todoDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addTodo(title: String, description: String) {
        todoDao.insert(
            TodoEntity(
                title = title,
                description = description,
                isCompleted = false,
                createdAt = clock.now().toEpochMilliseconds()
            )
        )
    }

    override suspend fun toggleTodo(id: Long, isCompleted: Boolean) {
        todoDao.updateCompleted(id = id, isCompleted = isCompleted)
    }

    override suspend fun deleteTodo(id: Long) {
        todoDao.deleteById(id)
    }

    override suspend fun deleteCompleted() {
        todoDao.deleteCompleted()
    }
}
