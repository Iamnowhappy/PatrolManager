package com.example.patrolmanager_v8

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.stickyHeader
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PatrolScreen(
    navController: NavController,
    dataStore: UserDataStore
) {
    val context = LocalContext.current

    // TTS
    val tts = remember {
        TextToSpeech(context, null)
    }.apply {
        language = Locale.KOREAN
    }

    DisposableEffect(Unit) { onDispose { tts.stop(); tts.shutdown() } }

    // 설정값
    var company by rememberSaveable { mutableStateOf("") }
    var branch by rememberSaveable { mutableStateOf("") }
    var worker by rememberSaveable { mutableStateOf("") }
    var pointCount by rememberSaveable { mutableStateOf(0) }

    // 완료 시간 저장: 포인트번호 -> "HH:mm:ss"
    var completed by rememberSaveable { mutableStateOf<Map<Int, String>>(emptyMap()) }

    // 취소 확인 다이얼로그용 상태
    var pendingUndoIndex by remember { mutableStateOf<Int?>(null) }

    // 설정 로드
    LaunchedEffect(Unit) {
        company = dataStore.getCompany()
        branch = dataStore.getBranch()
        worker = dataStore.getWorker()
        pointCount = dataStore.getPointCount()
        if (company.isBlank() || branch.isBlank() || worker.isBlank() || pointCount <= 0) {
            navController.navigate("settings") { popUpTo("patrol") { inclusive = true } }
        }
    }

    // 3분마다 현황 안내
    LaunchedEffect(completed, pointCount) {
        while (true) {
            kotlinx.coroutines.delay(3 * 60 * 1000L)
            if (pointCount > 0) {
                val msg = "현재 완료된 순찰 포인트는 ${completed.size}개, 미완료는 ${pointCount - completed.size}개 입니다."
                tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "periodic")
            }
        }
    }

    val points = remember(pointCount) { (1..pointCount).toList() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        stickyHeader {
            Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text("순찰 관리 시스템", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("회사: $company  |  지점: $branch  |  근무자: $worker")
                Spacer(Modifier.height(6.dp))
                Text("완료: ${completed.size} / $pointCount")
                HorizontalDivider(Modifier.padding(top = 12.dp))
            }
        }

        items(points) { i ->
            val time = completed[i]
            val isDone = time != null
            Button(
                onClick = {
                    if (!isDone) {
                        val now = nowTime()
                        completed = completed + (i to now)
                        tts.speak("${i}번 포인트 완료", TextToSpeech.QUEUE_FLUSH, null, "done_$i")
                        appendLog(context, "${stamp()}  ${i}번 포인트 완료 ($now)")
                    } else {
                        pendingUndoIndex = i
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text(
                    text = if (isDone) "✅ 순찰 포인트 $i 완료 ($time)" else "순찰 포인트 $i",
                    color = if (isDone) Color.Black else Color.White
                )
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { navController.navigate("log") }, modifier = Modifier.weight(1f)) { Text("로그 보기") }
                Button(onClick = { tts.speak("순찰을 종료합니다.", TextToSpeech.QUEUE_FLUSH, null, "exit") },
                    modifier = Modifier.weight(1f)) { Text("종료") }
            }
        }
    }

    // 완료 취소 다이얼로그
    pendingUndoIndex?.let { idx ->
        AlertDialog(
            onDismissRequest = { pendingUndoIndex = null },
            title = { Text("완료 취소") },
            text = { Text("${idx}번 포인트 완료를 취소하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = {
                    completed = completed - idx
                    appendLog(context, "${stamp()}  ${idx}번 포인트 완료 취소")
                    pendingUndoIndex = null
                }) { Text("예") }
            },
            dismissButton = { TextButton(onClick = { pendingUndoIndex = null }) { Text("아니오") } }
        )
    }
}

/* --- 유틸 --- */
private fun appendLog(context: android.content.Context, line: String) {
    File(context.filesDir, "patrol_log.txt").appendText(line + "\n")
}
private fun nowTime(): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
private fun stamp(): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
