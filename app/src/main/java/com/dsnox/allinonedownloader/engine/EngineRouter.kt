package com.dsnox.allinonedownloader.engine

/**
 * A routing contract for download providers. Provider implementations must respect
 * source permissions and must not bypass DRM, paywalls, or login/access controls.
 */
enum class EngineKind {
    DIRECT_FILE,
    YT_DLP
}

data class EngineDecision(
    val kind: EngineKind,
    val explanation: String
)

object EngineRouter {
    private val directFileExtensions = setOf("mp4", "m4v", "mov", "webm", "mp3", "m4a", "aac", "wav", "ogg")

    fun choose(url: String): EngineDecision {
        val cleanPath = runCatching { java.net.URI(url).path.orEmpty() }.getOrDefault("")
        val extension = cleanPath.substringAfterLast('.', "").lowercase()
        return if (extension in directFileExtensions) {
            EngineDecision(EngineKind.DIRECT_FILE, "Looks like a direct media-file URL.")
        } else {
            EngineDecision(EngineKind.YT_DLP, "Use the yt-dlp provider for supported public pages.")
        }
    }
}
