package com.dsnox.allinonedownloader

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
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

class MainActivity : ComponentActivity() {
    private var sharedUrl by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedUrl = readSharedUrl(intent)
        setContent { MaterialTheme { DownloaderHome(sharedUrl) } }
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
}

@Composable
private fun DownloaderHome(sharedUrl: String) {
    val context = LocalContext.current
    var url by remember(sharedUrl) { mutableStateOf(sharedUrl) }
    var message by remember(sharedUrl) {
        mutableStateOf(if (sharedUrl.isBlank()) "Paste a direct media-file URL, or share a page from Chrome." else "Link received from Chrome. Check whether it is a direct media file.")
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("All-in-One Downloader", style = MaterialTheme.typography.headlineSmall)
        Text("Video • Audio • Download Manager", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Media URL") }, placeholder = { Text("https://…/video.mp4") }, singleLine = true)
        Button(onClick = {
            message = enqueueDirectDownload(context, url)
        }, modifier = Modifier.fillMaxWidth()) { Text("Download direct file") }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Download status", style = MaterialTheme.typography.titleMedium)
                Text(message)
            }
        }
        Text("Chrome: open a page or direct media link → Share → All-in-One Downloader. This app currently downloads direct file URLs only; a shared webpage needs a compatible site extractor before it can be downloaded.", style = MaterialTheme.typography.bodySmall)
        Text("Use only for media you own or have permission to download. DRM, paywalls, and login/access restrictions are not bypassed.", style = MaterialTheme.typography.bodySmall)
    }
}

private fun enqueueDirectDownload(context: Context, rawUrl: String): String {
    val value = rawUrl.trim()
    if (!Patterns.WEB_URL.matcher(value).matches()) return "Enter a valid HTTP or HTTPS URL."
    val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return "That URL could not be read."
    if (uri.scheme != "https" && uri.scheme != "http") return "Only HTTP and HTTPS links are supported."
    val path = uri.lastPathSegment.orEmpty()
    val extension = path.substringAfterLast('.', "").lowercase()
    val supported = setOf("mp4", "m4v", "mov", "webm", "mp3", "m4a", "aac", "wav", "ogg", "flac", "pdf")
    if (extension !in supported) return "This looks like a webpage, not a direct media file. A site-specific extractor is not connected yet."
    return try {
        val safeName = path.substringAfterLast('/').substringBefore('?')
            .replace(Regex("[^A-Za-z0-9._-]"), "_").take(120).ifBlank { "download.$extension" }
        val request = DownloadManager.Request(uri)
            .setTitle(safeName)
            .setDescription("All-in-One Downloader")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, safeName)
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val id = manager.enqueue(request)
        "Download queued successfully. Android Download Manager ID: $id"
    } catch (e: Exception) {
        "Could not start download: ${e.localizedMessage ?: "unknown error"}"
    }
}
