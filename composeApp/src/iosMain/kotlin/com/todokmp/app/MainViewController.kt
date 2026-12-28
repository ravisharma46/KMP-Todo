package com.todokmp.app

import androidx.compose.ui.window.ComposeUIViewController
import com.todokmp.app.data.local.TodoDatabaseFactory

fun MainViewController() = ComposeUIViewController {
    App(databaseFactory = TodoDatabaseFactory())
}
