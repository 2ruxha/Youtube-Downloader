import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "YouTube Downloader",
        state = rememberWindowState(width = 680.dp, height = 520.dp)
    ) {
        MaterialTheme(colorScheme = darkColorScheme()) {
            DownloaderApp()
        }
    }
}

@Composable
fun DownloaderApp() {
    var url by remember { mutableStateOf("") }
    var audioOnly by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var statusText by remember { mutableStateOf("대기 중") }
    val logs = remember { mutableStateListOf<String>() }

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.size - 1)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "YouTube Downloader",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("유튜브 URL 입력") },
                placeholder = { Text("https://www.youtube.com/watch?v=...") },
                singleLine = true,
                enabled = !isDownloading,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = audioOnly,
                        onCheckedChange = { audioOnly = it },
                        enabled = !isDownloading
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("MP3 오디오만 추출", fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        if (url.isBlank()) return@Button
                        isDownloading = true
                        progress = 0f
                        statusText = "다운로드 준비 중..."
                        logs.clear()

                        coroutineScope.launch {
                            runYtDlp(
                                url = url.trim(),
                                audioOnly = audioOnly,
                                onProgress = { pct ->
                                    progress = pct / 100f
                                    statusText = "다운로드 중... ${"%.1f".format(pct)}%"
                                },
                                onLog = { line -> logs.add(line) }
                            )
                            isDownloading = false
                            statusText = if (progress >= 1f) "다운로드 완료" else "작업 종료"
                        }
                    },
                    enabled = !isDownloading && url.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isDownloading) "다운로드 중..." else "다운로드")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = statusText,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF141414), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(logs) { log ->
                        Text(
                            text = log,
                            color = Color(0xFFCCCCCC),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

private fun resolveYtDlpPath(): String {
    val isWindows = System.getProperty("os.name").lowercase().contains("win")
    val binaryName = if (isWindows) "yt-dlp.exe" else "yt-dlp"

    // 패키징된 앱에서 실행될 때 내장된 바이너리 탐색
    val resourcesDir = System.getProperty("compose.application.resources.dir")
    if (resourcesDir != null) {
        val bundledBinary = File(resourcesDir, binaryName)
        if (bundledBinary.exists()) {
            if (!isWindows && !bundledBinary.canExecute()) {
                bundledBinary.setExecutable(true)
            }
            return bundledBinary.absolutePath
        }
    }

    // 로컬 개발 환경(IDE 실행)일 때는 시스템 PATH의 yt-dlp 사용
    return "yt-dlp"
}

private suspend fun runYtDlp(
    url: String,
    audioOnly: Boolean,
    onProgress: (Float) -> Unit,
    onLog: (String) -> Unit
) = withContext(Dispatchers.IO) {
    val outputDir = File(System.getProperty("user.home"), "Downloads/YouTubeDownloader")
    if (!outputDir.exists()) outputDir.mkdirs()

    val command = mutableListOf(
        resolveYtDlpPath(),
        "--newline",
        "-o", "${outputDir.absolutePath}/%(title)s.%(ext)s"
    )

    if (audioOnly) {
        command.addAll(listOf("-x", "--audio-format", "mp3"))
    } else {
        command.addAll(listOf("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"))
    }
    command.add(url)

    val progressRegex = Regex("""\[download\]\s+(\d+(?:\.\d+)?)%""")

    try {
        val process = ProcessBuilder(command)
            .redirectErrorStream(true)
            .start()

        BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val currentLine = line!!
                val match = progressRegex.find(currentLine)

                withContext(Dispatchers.Main) {
                    if (match != null) {
                        val pct = match.groupValues[1].toFloatOrNull()
                        if (pct != null) onProgress(pct)
                    }
                    onLog(currentLine)
                }
            }
        }

        val exitCode = process.waitFor()
        withContext(Dispatchers.Main) {
            if (exitCode == 0) {
                onProgress(100f)
                onLog("\n[완료] 저장 경로: ${outputDir.absolutePath}")
            } else {
                onLog("\n[실패] 종료 코드: $exitCode")
            }
        }
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            onLog("[오류] yt-dlp 실행 실패: ${e.message}")
        }
    }
}
