package com.todokmp.app.data.mapper

import com.todokmp.app.data.local.TodoEntity
import com.todokmp.app.domain.model.TodoItem

fun TodoEntity.toDomain(): TodoItem = TodoItem(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt
)
