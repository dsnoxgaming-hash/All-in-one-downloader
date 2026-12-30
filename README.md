# All-in-One Downloader

Android starter app for direct media-file downloads and Chrome share-to-app link handoff.

## Current implementation
- Kotlin + Jetpack Compose Android app
- Accepts a URL pasted into the app or shared from Chrome using Android Sharesheet
- Downloads direct HTTP(S) media/file URLs with Android DownloadManager
- Shows a completion notification through Android DownloadManager
- Automated debug APK build using GitHub Actions

## Current limitations
- A shared webpage URL is not itself a media file. Site-specific extraction is not implemented yet.
- yt-dlp is currently only represented by an engine-routing scaffold; its runtime is not integrated.
- No FFmpeg processing, format selection, or merged-stream support yet.

## Build
Push to `main` or manually run the **Build Android APK** workflow in the Actions tab. Download the `all-in-one-downloader-debug` artifact from a successful run.

## Responsible use
Use only for content you own or have permission to download. The app does not bypass DRM, paywalls, login restrictions, or other access controls. Follow the source site's terms.
