# All-in-One Downloader

Android downloader with Chrome share-to-app handoff, direct file downloads, and an embedded yt-dlp engine with FFmpeg support.

## Features
- Kotlin + Jetpack Compose Android app
- Accepts pasted URLs or links shared from Chrome
- Embedded yt-dlp engine for supported public video/audio pages
- FFmpeg integration for supported audio/video extraction and stream merging
- Direct HTTP(S) media/file downloads via Android DownloadManager
- Saves extracted downloads in `Downloads/All-in-One Downloader`
- Debug APK build via GitHub Actions

## Compatibility
- Android 7.0 (API 24) and newer
- Bundled native libraries for arm64-v8a, armeabi-v7a, x86_64 and x86

## Limitations and responsible use
Extractor support depends on the source site's current implementation and may change. This app does not bypass DRM, paywalls, login requirements, or other access controls. Use only content you own or are authorized to download, and follow the source site's terms.

## Build
Push to `main` or manually run the **Build Android APK** workflow in Actions. Download the `all-in-one-downloader-debug` artifact from a successful run.
