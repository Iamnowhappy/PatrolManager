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
fun LogViewScreen(
    navController: NavController
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf<String>("") }

    LaunchedEffect(Unit) {
        val f = File(context.filesDir, "patrol_log.txt")
        text = if (f.exists()) f.readText() else "로그가 없습니다."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("순찰 로그", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { navController.popBackStack() }, modifier = Modifier.weight(1f)) {
                Text("뒤로")
            }
            Button(
                onClick = {
                    val f = File(context.filesDir, "patrol_log.txt")
                    if (f.exists()) f.writeText("")
                    text = "로그가 없습니다."
                },
                modifier = Modifier.weight(1f)
            ) { Text("로그 비우기") }
        }
    }
}
