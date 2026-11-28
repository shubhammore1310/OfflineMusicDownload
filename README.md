# MusicDownloader (Offline Music Downloader)

Lightweight native Android app for saving authorized audio from direct links.

## Project Overview

- **Language:** Kotlin 2.0.0
- **UI:** Jetpack Compose + Material 3
- **Min SDK:** API 26 (Android 8.0)
- **Target SDK:** API 34
- **Architecture:** MVVM with use-case separation

## Current Build Status

- **Milestone 1:** Completed (Native app skeleton, Navigation, Home, My Music, Settings, and URL Validation).
- **Kotlin Compose Plugin:** `org.jetbrains.kotlin.plugin.compose` version `2.0.0` configured for Kotlin 2.0 compatibility.

## How to Build and Run Tests

```bash
# Run Unit Tests
./gradlew testDebugUnitTest

# Assemble Debug APK
./gradlew assembleDebug
```

Output APK path: `app/build/outputs/apk/debug/app-debug.apk`
