package com.example.lab3

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lab3.ui.theme.Lab3Theme

const val APP_NAME = "PocketSpend"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(APP_NAME, "onCreate (savedInstanceState is ${if (savedInstanceState == null) "null" else "not null"})")
        enableEdgeToEdge()
        setContent {
            Lab3Theme {
                DashboardScreen(sampleExpenses)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(APP_NAME, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(APP_NAME, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(APP_NAME, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(APP_NAME, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(APP_NAME, "onDestroy")
    }
}
