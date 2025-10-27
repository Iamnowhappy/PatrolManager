package com.example.patrolmanager_v8

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatrolScreen(navController: NavController, dataStore: UserDataStore) {
    val context = LocalContext.current

    // ---------- TTS ----------
    val tts = remember {
        TextToSpeech(context, null).apply {
            language = Locale.KOREAN
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // ---------- 상태 ----------
    var company by rememberSaveable { mutableStateOf("") }
    var branch by rememberSaveable { mutableStateOf("") }
    var worker by rememberSaveable { mutableStateOf("") }
    var pointCount by rememberSaveable { mutableStateOf(0) }
    var completed by rememberSaveable { mutableStateOf(mapOf<Int, String>()) }

    var introSpoken by rememberSaveable { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var exportedUri by remember { mutableStateOf<Uri?>(null) }

    // ---------- 설정 로드 ----------
    LaunchedEffect(Unit) {
        company = dataStore.getCompany()
        branch = dataStore.getBranch()
        worker = dataStore.getWorker()
        pointCount = dataStore.getPointCount()
    }

    // ---------- 포인트 시작 전 1회 안내 ----------
    LaunchedEffect(pointCount) {
        if (pointCount > 0 && !introSpoken) {
            tts.speak("근무자 성명 포인트를 찍으세요.", TextToSpeech.QUEUE_ADD, null, "intro")
            introSpoken = true
        }
    }

    // ---------- UI ----------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 상단 타이틀
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("순찰 관리 시스템", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = { navController.navigate("settings") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E57C2)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.height(36.dp)
            ) {
                Text("⚙ 설정", color = Color.White)
            }
        }

        Divider(Modifier.padding(vertical = 8.dp))
        Text("회사: $company | 지점: $branch | 근무자: $worker", fontSize = 14.sp)
        Text("완료: ${completed.size} / $pointCount", fontSize = 14.sp, color = Color.Gray)
        Spacer(Modifier.height(16.dp))

        // ---------- 포인트 버튼 ----------
        repeat(pointCount) { index ->
            val num = index + 1
            val time = completed[num]
            val isDone = time != null

            Button(
                onClick = {
                    if (!isDone) {
                        val now = Date()
                        val display = displayTime(now)
                        val speech = speechTime(now)
                        completed = completed + (num to display)

                        tts.speak("$num 번 포인트 완료, 시간은 $speech 입니다.", TextToSpeech.QUEUE_FLUSH, null, "done_$num")
                        appendLog(context, "[${stamp()}] $company / $branch / $worker → ${num}번 포인트 완료 ($display)")
                    } else {
                        completed = completed - num
                        tts.speak("$num 번 포인트 완료를 취소했습니다.", TextToSpeech.QUEUE_FLUSH, null, "undo_$num")
                        appendLog(context, "[${stamp()}] $company / $branch / $worker → ${num}번 포인트 완료 취소")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone) Color(0xFFB2FF59) else Color(0xFF7E57C2)
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    if (isDone) "✅ 순찰 포인트 $num 완료 (${time})" else "순찰 포인트 $num",
                    color = if (isDone) Color.Black else Color.White
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ---------- 하단 버튼 ----------
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { navController.navigate("log") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("📜 로그 보기", color = Color.White)
            }

            Button(
                onClick = {
                    val uri = exportLog(context)
                    exportedUri = uri
                    if (uri != null) {
                        tts.speak("순찰 로그가 저장되었습니다. 공유하시겠습니까?", TextToSpeech.QUEUE_FLUSH, null, "ask_share")
                        showDialog = true
                    } else {
                        tts.speak("로그 파일이 없습니다. 앱을 종료합니다.", TextToSpeech.QUEUE_FLUSH, null, "no_log")
                        (context as? Activity)?.finishAffinity()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373))
            ) {
                Text("🔚 종료", color = Color.White)
            }
        }

        // ---------- Compose 다이얼로그 ----------
        if (showDialog) {
            showShareDialog(
                onConfirm = {
                    exportedUri?.let { shareTxt(context, it) }
                    tts.speak("로그를 공유합니다.", TextToSpeech.QUEUE_FLUSH, null, "share")
                    showDialog = false
                },
                onCancel = {
                    tts.speak("감사합니다. 수고하셨습니다.", TextToSpeech.QUEUE_FLUSH, null, "bye")
                    showDialog = false
                    (context as? Activity)?.finishAffinity()
                }
            )
        }
    }
}

/* ------------------------------ 유틸 ------------------------------ */

// ✅ Compose AlertDialog
@Composable
private fun showShareDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("로그 공유") },
        text = { Text("로그 파일을 공유하시겠습니까?") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("예") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("아니오") }
        }
    )
}

// 로그 저장
private fun appendLog(context: Context, line: String) {
    val logFile = File(context.filesDir, "patrol_log.txt")
    logFile.appendText(line + "\n")
}

// 로그 내보내기 (순찰로그_yyMMddHHmm.txt)
private fun exportLog(context: Context): Uri? {
    val logFile = File(context.filesDir, "patrol_log.txt")
    if (!logFile.exists()) return null

    val timeStamp = SimpleDateFormat("yyMMddHHmm", Locale.getDefault()).format(Date())
    val exportFile = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "순찰로그_$timeStamp.txt"
    )

    return try {
        logFile.copyTo(exportFile, overwrite = true)
        FileProvider.getUriForFile(context, "${context.packageName}.provider", exportFile)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// TXT 공유
private fun shareTxt(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "순찰 로그 내보내기")
        putExtra(Intent.EXTRA_TEXT, "순찰 로그 파일을 공유합니다.")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "TXT 내보내기"))
}

// 시간 관련
private fun displayTime(date: Date = Date()): String =
    SimpleDateFormat("HH시 mm분 ss초", Locale.KOREAN).format(date)

private fun speechTime(date: Date = Date()): String {
    val cal = Calendar.getInstance().apply { time = date }
    var hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)
    val ampm = cal.get(Calendar.AM_PM)
    if (hour == 0) hour = 12
    val ampmText = if (ampm == Calendar.AM) "오전" else "오후"
    return "$ampmText ${hour}시, ${minute}분, ${second}초"
}

private fun stamp(): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
