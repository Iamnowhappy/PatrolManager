package com.example.patrolmanager_v8

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.io.File

@Composable
fun LogViewScreen(navController: NavController) {
    val context = LocalContext.current
    var logText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val logFile = File(context.filesDir, "patrol_log.txt")
        logText = if (logFile.exists()) logFile.readText() else "로그 파일이 없습니다."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("순찰 로그", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(logText)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("뒤로가기")
        }
    }
}
