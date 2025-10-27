package com.example.patrolmanager_v8

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    navController: NavController,
    dataStore: UserDataStore
) {
    val context = LocalContext.current
    var company by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var worker by remember { mutableStateOf("") }
    var pointCount by remember { mutableStateOf("") }

    // 기존 값 로드 (있으면 채워둠)
    LaunchedEffect(Unit) {
        company = dataStore.getCompany()
        branch = dataStore.getBranch()
        worker = dataStore.getWorker()
        val n = dataStore.getPointCount()
        pointCount = if (n > 0) n.toString() else ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("최초 설정", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = company, onValueChange = { company = it },
            label = { Text("회사명") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = branch, onValueChange = { branch = it },
            label = { Text("지점명") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = worker, onValueChange = { worker = it },
            label = { Text("근무자명") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = pointCount, onValueChange = { pointCount = it.filter { ch -> ch.isDigit() } },
            label = { Text("총 순찰 포인트 개수") },
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    dataStore.saveCompany(company.trim())
                    dataStore.saveBranch(branch.trim())
                    dataStore.saveWorker(worker.trim())
                    dataStore.savePointCount(pointCount.toIntOrNull() ?: 0)
                }
                navController.navigate("patrol") {
                    popUpTo("settings") { inclusive = true }
                }
            },
            enabled = company.isNotBlank() && branch.isNotBlank() &&
                    worker.isNotBlank() && (pointCount.toIntOrNull() ?: 0) > 0,
            modifier = Modifier.fillMaxWidth()
        ) { Text("저장 후 시작") }
    }
}
