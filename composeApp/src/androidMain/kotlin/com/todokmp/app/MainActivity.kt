package com.todokmp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.todokmp.app.data.local.TodoDatabaseFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val databaseFactory = TodoDatabaseFactory(applicationContext)
        setContent {
            App(databaseFactory = databaseFactory)
        }
    }
}
