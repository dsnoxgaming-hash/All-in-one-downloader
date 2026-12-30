package com.dsnox.allinonedownloader

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.yausername.youtubedl_android.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class MainActivity : ComponentActivity() {
    private var sharedUrl by mutableStateOf("")
    private var engineReady by mutableStateOf(false)
    private var engineError by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedUrl = readSharedUrl(intent)
        try {
            YoutubeDL.getInstance().init(applicationContext)
            FFmpeg.getInstance().init(applicationContext)
            engineReady = true
        } catch (e: YoutubeDLException) {
            engineError = e.localizedMessage ?: "yt-dlp engine initialization failed"
        }
        setContent {
            MaterialTheme {
                DownloaderHome(sharedUrl, engineReady, engineError, ::startYtDlpDownload)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        sharedUrl = readSharedUrl(intent)
    }

    private fun readSharedUrl(intent: Intent?): String {
        if (intent?.action != Intent.ACTION_SEND) return ""
        return intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
            .lineSequence().firstOrNull { Patterns.WEB_URL.matcher(it).matches() }.orEmpty()
    }

    private fun startYtDlpDownload(url: String, report: (String) -> Unit) {
        if (!engineReady) {
            report("yt-dlp engine is not ready: $engineError")
            return
        }
        val parsed = runCatching { Uri.parse(url.trim()) }.getOrNull()
        if (parsed == null || (parsed.scheme != "https" && parsed.scheme != "http") || parsed.host.isNullOrBlank()) {
            report("Enter a valid public HTTP or HTTPS page URL.")
            return
        }
        report("Starting yt-dlp…")
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val folder = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "All-in-One Downloader"
                )
                if (!folder.exists() && !folder.mkdirs()) {
                    throw IllegalStateException("Could not create the Downloads folder.")
                }
                val request = YoutubeDLRequest(url.trim())
                request.addOption("--no-playlist")
                request.addOption("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best")
                request.addOption("--merge-output-format", "mp4")
                request.addOption("-o", File(folder, "%(title)s.%(ext)s").absolutePath)
                val mainHandler = Handler(Looper.getMainLooper())
                val processId = "download-" + UUID.randomUUID().toString()
                val callback = { progress: Float, etaInSeconds: Long, line: String ->
                    mainHandler.post {
                        report("Downloading… ${progress.toInt()}% • ETA ${etaInSeconds}s\n${line.take(180)}")
                    }
                    kotlin.Unit
                }
                val response = YoutubeDL.getInstance().execute(request, processId, callback)
                mainHandler.post {
                    report("Download finished. Check Downloads/All-in-One Downloader.\n${response.out.takeLast(500)}")
                }
            } catch (e: Exception) {
                Handler(Looper.getMainLooper()).post {
                    report("Download failed: ${e.localizedMessage ?: "unknown error"}")
                }
            }
        }
    }
}

@Composable
private fun DownloaderHome(
    sharedUrl: String,
    engineReady: Boolean,
    engineError: String,
    onExtractDownload: (String, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var url by remember(sharedUrl) { mutableStateOf(sharedUrl) }
    var message by remember(sharedUrl) {
        mutableStateOf(if (sharedUrl.isBlank()) "Paste a public page or direct media URL, or share one from Chrome." else "Link received from Chrome.")
    }
    var downloading by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("All-in-One Downloader", style = MaterialTheme.typography.headlineSmall)
        Text("yt-dlp • FFmpeg • Direct downloads", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Video / audio URL") },
            placeholder = { Text("Paste a supported webpage or direct file URL") },
            singleLine = true
        )
        Button(
            enabled = !downloading,
            onClick = {
                downloading = true
                val directMessage = enqueueDirectDownload(context, url)
                if (directMessage != null) {
                    message = directMessage
                    downloading = false
                } else {
                    onExtractDownload(url) { update ->
                        message = update
                        if (!update.startsWith("Starting yt-dlp") && !update.startsWith("Downloading…")) {
                            downloading = false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (downloading) "Working…" else "Download") }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Download status", style = MaterialTheme.typography.titleMedium)
                Text(message)
                Text(
                    if (engineReady) "yt-dlp engine: Ready" else "yt-dlp engine: Not ready — $engineError",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Text(
            "Chrome: open a supported public video page → Share → All-in-One Downloader. Downloads are saved in your Downloads folder.",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            "Use only for content you own or have permission to download. DRM, paywalls, and login/access restrictions are not bypassed; site terms still apply.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/** Returns a status message for direct files, or null when the URL needs yt-dlp extraction. */
private fun enqueueDirectDownload(context: Context, rawUrl: String): String? {
    val value = rawUrl.trim()
    if (!Patterns.WEB_URL.matcher(value).matches()) return "Enter a valid HTTP or HTTPS URL."
    val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return "That URL could not be read."
    if (uri.scheme != "https" && uri.scheme != "http") return "Only HTTP and HTTPS links are supported."
    val path = uri.lastPathSegment.orEmpty()
    val extension = path.substringAfterLast('.', "").lowercase()
    val supported = setOf("mp4", "m4v", "mov", "webm", "mp3", "m4a", "aac", "wav", "ogg", "flac", "pdf")
    if (extension !in supported) return null
    return try {
        val safeName = path.substringAfterLast('/').substringBefore('?')
            .replace(Regex("[^A-Za-z0-9._-]"), "_").take(120).ifBlank { "download.$extension" }
        val request = DownloadManager.Request(uri)
            .setTitle(safeName)
            .setDescription("All-in-One Downloader")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "All-in-One Downloader/$safeName")
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val id = manager.enqueue(request)
        "Direct download queued. Android Download Manager ID: $id"
    } catch (e: Exception) {
        "Could not start download: ${e.localizedMessage ?: "unknown error"}"
    }
}
