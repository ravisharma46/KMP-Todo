package com.todokmp.app.data.local

import androidx.room.Room
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual class TodoDatabaseFactory {
    actual fun create(): TodoDatabase {
        val dbFilePath = documentDirectory() + "/todo.db"
        val builder = Room.databaseBuilder<TodoDatabase>(
            name = dbFilePath
        )
        return buildTodoDatabase(builder)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun documentDirectory(): String {
        val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null
        )
        return requireNotNull(documentDirectory?.path)
    }
}
