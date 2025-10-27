package com.example.patrolmanager_v8

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(navController: NavController, dataStore: UserDataStore) {
    val scope = rememberCoroutineScope()

    var company by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var worker by remember { mutableStateOf("") }
    var pointCount by remember { mutableStateOf("0") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("설정", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("회사명") })
        OutlinedTextField(value = branch, onValueChange = { branch = it }, label = { Text("지점명") })
        OutlinedTextField(value = worker, onValueChange = { worker = it }, label = { Text("근무자명") })
        OutlinedTextField(value = pointCount, onValueChange = { pointCount = it }, label = { Text("포인트 수") })

        Button(
            onClick = {
                scope.launch {
                    dataStore.saveCompany(company)
                    dataStore.saveBranch(branch)
                    dataStore.saveWorker(worker)
                    dataStore.savePointCount(pointCount.toIntOrNull() ?: 0)
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("저장")
        }
    }
}
