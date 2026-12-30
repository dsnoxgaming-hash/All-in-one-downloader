package com.dsnox.allinonedownloader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.util.Patterns

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { DownloaderHome() } }
    }
}

@Composable
private fun DownloaderHome() {
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Paste a supported media URL to get started.") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("All-in-One Downloader", style = MaterialTheme.typography.headlineSmall)
        Text("Video • Audio • Download Manager", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Media URL") }, placeholder = { Text("https://…") }, singleLine = true)
        Button(onClick = {
            message = if (url.isBlank() || !Patterns.WEB_URL.matcher(url).matches()) "Enter a valid URL first." else "URL saved for processing. Downloader engine integration is the next step."
        }, modifier = Modifier.fillMaxWidth()) { Text("Check URL") }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Download status", style = MaterialTheme.typography.titleMedium)
            Text(message)
        } }
        Text("Use only for media you have permission to download. DRM and access restrictions are not bypassed.", style = MaterialTheme.typography.bodySmall)
    }
}
