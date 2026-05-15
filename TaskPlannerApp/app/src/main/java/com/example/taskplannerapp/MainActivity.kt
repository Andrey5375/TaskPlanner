package com.example.taskplannerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.taskplannerapp.di.AppModule
import com.example.taskplannerapp.navigation.AppNavigation
import com.example.taskplannerapp.ui.theme.TaskPlannerAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppModule.init(this)
        enableEdgeToEdge()
        setContent {
            TaskPlannerAppTheme {
                AppNavigation(context = this)
            }
        }
    }
}