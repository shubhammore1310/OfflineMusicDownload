# MusicDownloader — OpenCode Build Guide

> **Purpose:** This README is the implementation brief for the OpenCode coding agent. Work through the milestones in order, build and test after each milestone, and keep this document updated when a decision or command changes.

## 0. Project objective

Build a lightweight, native Android application that helps a non-technical user save audio they are authorized to download.

The target user may be an older adult who is not comfortable with Termux, command-line tools, file managers, or technical settings. The primary experience should be:

1. Open the app.
2. Paste or share an audio link.
3. Tap one large, clearly labelled action.
4. See clear progress and completion feedback.
5. Find the saved audio in the phone's Music library and play it.

### Product decisions

| Item | Decision |
|---|---|
| IDE / development environment | Android Studio on Linux |
| App language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM with repository/use-case separation |
| Minimum Android version | API 26 (Android 8.0) |
| Distribution targets | Direct APK and Google Play AAB |
| Default output preference | MP3, 320 kbps when a genuine conversion is needed and supported |
| Processing | On-device; no backend in v1 |
| Initial downloader scope | Direct audio URLs and other sources where downloading is explicitly authorized |
| Python / Termux | Do not include either in the Android app |
| ML model | Not required |

**Important quality rule:** 320 kbps is an output setting, not proof of source quality. Never upsample or label lower-quality audio as genuine 320 kbps. Preserve the original audio when it is already suitable and conversion is unnecessary.

## 1. Safety, rights, and distribution constraints

- Only implement downloading for audio the user owns, has permission to download, or that the source explicitly makes available for download.
- Do not implement YouTube stream ripping, private/undocumented endpoint access, signature deciphering, DRM circumvention, cookie/session theft, or any technique intended to bypass a platform's download restrictions.
- Do not claim that arbitrary YouTube URLs can be downloaded.
- Before adding any source-specific integration, document the source's official API, its terms, the required user permissions, and whether local downloads are allowed.
- Design source integrations behind an interface so they can be added or removed independently.
- Google Play distribution must be reviewed against current Play policies before release. If a feature is not eligible for Play distribution, do not disguise or hide it; discuss a compliant product scope instead.
- Do not hard-code tokens, API keys, passwords, cookies, or private credentials. Do not ask the user to paste secrets into source files.
- Respect user privacy. No analytics, ads, accounts, or network telemetry in v1 unless explicitly approved.

## 2. Agent working rules

The OpenCode agent should:

1. Inspect the existing repository before changing anything.
2. Preserve useful existing files and user changes. Do not overwrite work blindly.
3. If the repository is empty, create the Android project structure described below.
4. Check the installed Android Studio/Gradle/JDK/SDK environment and use mutually compatible stable versions. Do **not** blindly pin versions from an old prompt or tutorial.
5. Prefer Android Studio's supported project template and official AndroidX libraries.
6. Make small, reviewable changes. Build and test after each milestone.
7. Never report a build or test as successful unless the command actually completed successfully.
8. If a dependency or API is uncertain, check its official documentation/release notes and explain the choice.
9. Keep code idiomatic Kotlin, null-safe, lifecycle-aware, and accessible.
10. Do not add unused dependencies or implement future features prematurely.
11. Update this README with actual versions, commands, implemented functionality, known issues, and next steps.
12. At the end, report changed files, commands executed, build/test results, APK/AAB paths if generated, and any remaining blockers.

## 3. Initial repository inspection

Before coding, run and report:

```bash
pwd
ls -la
find . -maxdepth 3 -type f | sort | head -250
java -version
./gradlew --version 2>/dev/null || gradle --version
```

If Android SDK tools are available:

```bash
echo "$ANDROID_HOME"
echo "$ANDROID_SDK_ROOT"
adb version
sdkmanager --list_installed 2>/dev/null | head -100
```

Check whether this is already an Android project. If it is, retain its existing package/application ID and compatible build setup unless there is a clear reason to change them. If not, use:

- Project name: `MusicDownloader`
- Suggested application ID: `com.example.musicdownloader` (replace with the owner's final namespace before publishing)
- Language: Kotlin
- UI: Jetpack Compose
- Minimum SDK: 26

## 4. Architecture

Keep the first version simple: one `app` module, with packages separated by responsibility. Avoid multi-module architecture until there is a concrete need.

Suggested source layout:

```text
app/src/main/
├── AndroidManifest.xml
├── java/<namespace>/
│   ├── MainActivity.kt
│   ├── MusicDownloaderApp.kt
│   ├── ui/
│   │   ├── navigation/
│   │   ├── screens/
│   │   │   ├── HomeScreen.kt
│   │   │   ├── DownloadScreen.kt
│   │   │   ├── LibraryScreen.kt
│   │   │   └── SettingsScreen.kt
│   │   ├── components/
│   │   └── theme/
│   ├── domain/
│   │   ├── model/
│   │   ├── repository/
│   │   └── usecase/
│   ├── data/
│   │   ├── source/
│   │   ├── network/
│   │   ├── download/
│   │   ├── audio/
│   │   └── storage/
│   ├── service/
│   └── viewmodel/
└── res/
```

### Layer responsibilities

- **UI:** Compose screens and reusable accessible components. No networking or file I/O in composables.
- **ViewModel:** Holds screen state and coordinates use cases. Use `StateFlow` and lifecycle-aware collection.
- **Domain:** Models, interfaces, and use cases independent of Android UI.
- **Data/source:** Source adapters that resolve only authorized downloadable media.
- **Data/download:** Native HTTP transfer implementation, progress, cancellation, temporary files.
- **Data/audio:** Optional audio inspection/conversion. Do not transcode unless required.
- **Data/storage:** Save and query audio using Android `MediaStore`.
- **Service/background:** Only add the appropriate Android background execution mechanism when the download milestone needs it.

Suggested domain models:

```kotlin
data class AudioMetadata(
    val title: String,
    val mimeType: String,
    val fileSizeBytes: Long?,
    val sourceName: String
)

sealed interface DownloadState {
    data object Idle : DownloadState
    data object Resolving : DownloadState
    data class Downloading(val bytesRead: Long, val totalBytes: Long?) : DownloadState
    data object Processing : DownloadState
    data class Completed(val mediaUri: String) : DownloadState
    data class Failed(val message: String, val canRetry: Boolean) : DownloadState
    data object Cancelled : DownloadState
}
```

Keep the resolved stream URL and any short-lived authorization headers inside the data layer. Do not log secrets or expose them to UI state.

## 5. Dependency strategy

Use only dependencies needed for the current milestone. Prefer the current stable versions compatible with the installed Android Gradle Plugin, Kotlin plugin, compile SDK, and JDK. Record the actual resolved versions in this README.

Expected libraries by milestone:

| Library / platform API | Add when needed | Purpose |
|---|---|---|
| Jetpack Compose + Material 3 | Milestone 1 | UI |
| Activity Compose | Milestone 1 | Compose activity |
| Lifecycle ViewModel + Runtime Compose | Milestone 1 | Lifecycle-aware state |
| Kotlin Coroutines / Flow | Milestone 1 or 2 | Async work and state |
| AndroidX Navigation Compose | When navigation grows beyond simple tabs | Navigation |
| OkHttp | Download milestone | Native HTTP requests |
| Android MediaStore | Storage milestone | Save audio into Music library |
| Android MediaMetadataRetriever | Library milestone | Read local audio metadata where suitable |
| Android Media3 ExoPlayer | Playback milestone | Play local downloaded audio |
| Room | Only if persistent app-specific history is needed | Local database |
| DataStore | Settings milestone | Persist preferences |
| Android NDK + a maintained MP3 encoder | Only if a real MP3 conversion requirement is confirmed | Native MP3 encoding |

Do not add Python, Chaquopy, FFmpeg, LAME, Room, Media3, or OkHttp to the initial UI-only milestone unless the implementation actually uses them. Evaluate MP3 encoding libraries, their licenses, ABI coverage, maintenance, and binary size before selecting one.

## 6. Milestone 1 — Native app skeleton and first Compose screen

### Requirements

Create a functioning app with:

- Home screen.
- My Music screen (empty state initially).
- Settings screen (read-only defaults initially).
- Bottom navigation or an equally clear navigation pattern.
- Large paste-link field.
- Large primary action button.
- Basic HTTP/HTTPS URL validation.
- Clear inline validation and error messages.
- Light and dark theme following system setting.
- Accessibility semantics and scalable text.
- No downloader implementation yet.

### Home screen UX

- App title: **Music Downloader**
- Heading: **Your music, made simple**
- Short instruction: **Paste a link to audio you are allowed to download.**
- Large multiline URL field.
- Primary action: **Check link** (do not call it Download until downloading works).
- Helper text explaining that the user can paste a link copied from another app.
- Clear success/error message after validation.

### My Music screen

- Empty state: **No songs yet**
- Explanation: **Songs you save will appear here.**
- Do not fabricate sample downloads.

### Settings screen

- Show the preferred audio format/quality as a setting or clearly marked planned default.
- Explain that 320 kbps cannot improve a lower-quality source.
- Do not add nonfunctional toggles.

### URL validation

- Trim whitespace.
- Accept only `http` and `https`.
- Require a valid host.
- Reject malformed input and empty input.
- Validation is not proof that a URL is downloadable. Display that distinction clearly.

### Manifest

- Add `INTERNET` permission only when network use is implemented or needed for the app.
- Do not request broad storage permissions for modern Android. Use `MediaStore` for shared Music storage.
- Do not request notification, foreground-service, or media permissions until the corresponding feature is implemented and justified.

### Tests for Milestone 1

Add unit tests for URL validation:

- Empty string → invalid/empty result.
- Whitespace-only string → invalid/empty result.
- Valid HTTPS URL → valid.
- Valid HTTP URL → valid.
- Missing scheme → invalid.
- Unsupported scheme such as `file:` → invalid.
- Missing host → invalid.
- Malformed URL → invalid.

Add at least one Compose UI test verifying that the home screen renders and that an invalid URL produces a visible validation message.

### Build gate

Run:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

If an emulator/device is available, install and launch the app. Report the exact build variant and device/API level tested.

**Milestone 1 acceptance criteria:**

- App compiles successfully.
- App launches on API 26 or newer.
- Home, My Music, and Settings navigation works.
- URL validation works.
- UI remains usable with large system font settings.
- No fake download success is shown.
- Tests pass.

## 7. Milestone 2 — Native direct-audio downloader

Do not begin this milestone until Milestone 1 passes.

Implement a downloader for **direct audio URLs that the user is authorized to download**. Do not add platform-specific stream extraction in this milestone.

Requirements:

- Use a maintained native HTTP client (for example, OkHttp).
- Perform network operations off the main thread.
- Stream response bytes to a temporary file; do not load the entire audio file into memory.
- Check HTTP status and content type.
- Handle unknown content length.
- Track byte progress and expose it as `StateFlow`.
- Support cancellation.
- Use safe filenames; remove path separators and invalid characters.
- Prevent path traversal.
- Avoid overwriting existing files without an explicit duplicate policy.
- Clean up partial temporary files after cancellation/failure unless they are intentionally retained for a documented resume feature.
- Apply reasonable connection/read timeouts.
- Do not follow unsafe redirects to unsupported schemes.
- Do not trust a URL's filename or extension without validating the response.
- Show actionable errors in plain language.

Tests should cover success, HTTP error, interrupted transfer, unknown content length, cancellation, duplicate filename, and invalid content type. Use a local mock HTTP server; do not rely on live websites for unit tests.

## 8. Milestone 3 — Save audio to Android Music

Use `MediaStore.Audio.Media` (or the appropriate MediaStore collection for the supported Android versions).

Requirements:

- Save under the shared Music collection, optionally in a `MusicDownloader` subfolder.
- Use `ContentResolver` and `IS_PENDING` where applicable.
- Publish the file only after a complete successful write.
- Store correct MIME type and display name.
- Do not request `MANAGE_EXTERNAL_STORAGE`.
- Do not request legacy broad storage permissions unnecessarily.
- Ensure the item appears in normal Android music apps.
- Handle insufficient storage and MediaStore failures gracefully.

Test on API 26 and a recent Android version if available.

## 9. Milestone 4 — Audio format and quality

Do not assume every source needs conversion.

- Inspect the downloaded media's actual container/codec.
- Preserve original audio when possible.
- If MP3 output is required, evaluate a maintained MP3 encoder with a compatible license and Android ABI support.
- Use NDK/JNI only if needed; keep native code isolated behind a Kotlin interface.
- 320 kbps CBR is the default preference only when encoding a source that can legitimately support it.
- Never upsample a low-bitrate source and represent it as higher fidelity.
- Explain that output bitrate does not create lost audio detail.
- Test output metadata and playback on Android devices.

## 10. Milestone 5 — Background work and notifications

Choose Android's background execution API based on the actual transfer requirements and current Android version:

- Use a user-initiated transfer/appropriate foreground-service approach for a user-started long-running download where current Android rules permit it.
- Use WorkManager for deferrable/retryable work, not as an automatic substitute for every long-running user transfer.
- Declare only the service types and permissions that are genuinely required.
- Show a persistent notification with progress and cancellation where required.
- Handle app process death, reboot, and duplicate work deliberately.
- Test notification permission behavior on Android 13+.
- Do not promise uninterrupted downloads if Android or the user stops the app/process.

## 11. Milestone 6 — Library and playback

- Query downloaded items from MediaStore.
- Show title, duration, and file size when metadata is available.
- Provide large Play/Pause controls.
- Use Android Media3 ExoPlayer if appropriate.
- Handle missing/deleted files.
- Keep the library screen fast and accessible.
- Do not duplicate media files unnecessarily.

## 12. Accessibility and elderly-user design requirements

These are product requirements, not optional polish:

- Large tap targets (aim for at least 48dp; primary actions can be larger).
- Body text comfortably readable; do not hard-code tiny text.
- High contrast in light and dark themes.
- Plain language; avoid terms like codec, bitrate, MIME, HTTP, and extraction in user-facing messages.
- Use icons with text labels, not icons alone for important actions.
- Provide TalkBack content descriptions and sensible focus order.
- Do not rely on color alone to communicate success/failure.
- Keep the main task to one obvious action.
- Avoid ads, popups, unnecessary onboarding, account creation, and complex settings in v1.
- Support large system font/display size.
- Confirm before destructive actions such as deleting a downloaded song.

## 13. Build, test, and release commands

Use the wrapper in the repository. Do not use a globally installed Gradle version unless the wrapper is missing and the reason is documented.

```bash
# Verify toolchain
./gradlew --version

# Compile debug
./gradlew assembleDebug

# Unit tests
./gradlew testDebugUnitTest

# Android instrumentation tests (requires emulator/device)
./gradlew connectedDebugAndroidTest

# Lint
./gradlew lint

# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease

# Play Store App Bundle
./gradlew bundleRelease
```

Expected outputs (subject to Gradle configuration):

```text
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release.apk
app/build/outputs/bundle/release/app-release.aab
```

For release builds, configure signing securely outside source control. Never commit keystores, passwords, signing properties, or Play service-account credentials.

## 14. Definition of done for each milestone

A milestone is complete only when:

- Its acceptance criteria are met.
- Code compiles.
- Relevant tests pass.
- No secrets or credentials are committed.
- No unused dependency has been introduced without reason.
- User-facing text is clear and accessible.
- README is updated with actual implementation status.
- The agent reports commands and real outcomes, including failures.

## 15. OpenCode execution request

**Start now with Milestone 1 only.**

Inspect the repository and environment, then implement the native Kotlin + Jetpack Compose skeleton. Do not implement media extraction, YouTube downloading, MP3 encoding, or background downloading yet.

At completion:

1. Run unit tests and debug build.
2. Fix all build and test failures that are within scope.
3. If Android SDK/toolchain is missing, report the exact missing component and the installation steps; do not claim success.
4. Update the project README with actual versions and commands.
5. Provide a concise summary of changed files, tests, build results, and the next milestone.
