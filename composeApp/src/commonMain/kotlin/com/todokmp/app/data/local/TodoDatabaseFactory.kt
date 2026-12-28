package com.todokmp.app.data.local

expect class TodoDatabaseFactory {
    fun create(): TodoDatabase
}
