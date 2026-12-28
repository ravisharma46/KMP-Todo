package com.todokmp.app.domain.model

data class TodoItem(
    val id: Long,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = 0L
)
