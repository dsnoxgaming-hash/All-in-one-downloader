package com.dsnox.allinonedownloader.engine

import android.content.Context
import java.io.File
import dev.ffmpegkit_maintained.ytdlp.DownloadProgressCallback
import dev.ffmpegkit_maintained.ytdlp.YtDlp
import dev.ffmpegkit_maintained.ytdlp.YtDlpException
import dev.ffmpegkit_maintained.ytdlp.YtDlpRequest

/**
 * Owns yt-dlp initialization and extraction downloads.
 * Call download() from a background thread.
 */
object DownloadEngine {
    @Volatile
    private var initialized = false

    @Synchronized
    fun initialize(context: Context) {
        if (initialized) return
        try {
            YtDlp.init(context.applicationContext)
            initialized = true
        } catch (error: YtDlpException) {
            throw IllegalStateException(
                error.localizedMessage ?: "yt-dlp initialization failed",
                error
            )
        }
    }

    fun isReady(): Boolean = initialized

    fun download(
        pageUrl: String,
        outputDirectory: File,
        onProgress: (String) -> Unit
    ): String {
        check(initialized) { "yt-dlp engine is not initialized." }
        require(pageUrl.startsWith("https://") || pageUrl.startsWith("http://")) {
            "Only HTTP and HTTPS URLs are supported."
        }
        require(outputDirectory.exists() || outputDirectory.mkdirs()) {
            "Could not create the download directory."
        }

        val request = YtDlpRequest(pageUrl)
        request.addOption("--no-playlist")
        request.addOption("--retries", "5")
        request.addOption("--fragment-retries", "5")
        request.addOption("--socket-timeout", "30")
        // Select a single-file format where possible. Separate streams may require FFmpeg.
        request.addOption("-f", "best[ext=mp4]/best")
        request.setOutputTemplate(File(outputDirectory, "%(title)s.%(ext)s").absolutePath)

        val callback = DownloadProgressCallback { progress, etaSeconds, line ->
            onProgress(
                "Downloading… ${progress.toInt()}% • ETA ${etaSeconds}s\n" +
                    line.take(180)
            )
        }

        val response = YtDlp.executeAsync(request, callback).get()
        return if (response.isSuccess) {
            "Download finished. Check Downloads/All-in-One Downloader."
        } else {
            "Download failed. yt-dlp exit code: ${response.exitCode}"
        }
    }
}
