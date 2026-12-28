package com.todokmp.app.data.local

import android.content.Context
import androidx.room.Room

actual class TodoDatabaseFactory(private val context: Context) {
    actual fun create(): TodoDatabase {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("todo.db")
        val builder = Room.databaseBuilder<TodoDatabase>(
            context = appContext,
            name = dbFile.absolutePath
        )
        return buildTodoDatabase(builder)
    }
}
