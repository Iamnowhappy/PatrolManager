package com.example.patrolmanager_v8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dataStore = UserDataStore(applicationContext)

        setContent {
            val navController = rememberNavController()
            Surface(color = MaterialTheme.colorScheme.background) {
                NavHost(navController = navController, startDestination = "patrol") {
                    composable("settings") {
                        SettingsScreen(navController = navController, dataStore = dataStore)
                    }
                    composable("patrol") {
                        PatrolScreen(navController = navController, dataStore = dataStore)
                    }
                    composable("log") {
                        LogViewScreen(navController = navController)
                    }
                }
            }
        }
    }
}
