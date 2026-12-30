package com.dsnox.allinonedownloader

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
    var url by remember(sharedUrl) { mutableStateOf(sharedUrl) }
    var message by remember(sharedUrl) {
        mutableStateOf(if (sharedUrl.isBlank()) "Paste a supported media URL, or share a page from Chrome." else "Link received from another app. Check it before continuing.")
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("All-in-One Downloader", style = MaterialTheme.typography.headlineSmall)
        Text("Video • Audio • Download Manager", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Media URL") }, placeholder = { Text("https://…") }, singleLine = true)
        Button(onClick = {
            message = if (url.isBlank() || !Patterns.WEB_URL.matcher(url).matches()) {
                "Enter a valid URL first."
            } else {
                "Link received. Engine integration is required before a real download can start."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Check URL") }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Download status", style = MaterialTheme.typography.titleMedium)
                Text(message)
            }
        }
        Text("Chrome tip: open the page, tap Share, then choose All-in-One Downloader. This passes the page link to the app; it does not automatically capture Chrome's downloads.", style = MaterialTheme.typography.bodySmall)
        Text("Use only for media you have permission to download. DRM and access restrictions are not bypassed.", style = MaterialTheme.typography.bodySmall)
    }
}
