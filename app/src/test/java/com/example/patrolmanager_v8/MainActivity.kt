package com.example.patrolmanager_v8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.patrolmanager_v8.ui.theme.PatrolManager_v8Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dataStore = UserDataStore(applicationContext)

        setContent {
            PatrolManager_v8Theme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val nav = rememberNavController()

                    // 라우터: 최초 실행 시 설정화면, 아니면 순찰화면
                    LaunchedEffect(Unit) {
                        if (dataStore.isInitialized()) {
                            nav.navigate("patrol") {
                                popUpTo(0) { inclusive = true }
                            }
                        } else {
                            nav.navigate("settings") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }

                    NavHost(navController = nav, startDestination = "router") {
                        composable("router") {
                            // 빈 화면(라우팅 전용)
                        }
                        composable("settings") {
                            SettingsScreen(navController = nav, dataStore = dataStore)
                        }
                        composable("patrol") {
                            PatrolScreen(navController = nav, dataStore = dataStore)
                        }
                        composable("log") {
                            LogViewScreen(navController = nav)
                        }
                    }
                }
            }
        }
    }
}
