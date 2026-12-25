# AR Music — Native Android (Kotlin + Jetpack Compose)

A pure native Android app shell (zero WebView) with a dark glassmorphic UI and a ready-to-run **GitHub Actions APK build workflow**.

## No Streaming Platform Included
Per your request, no music streaming provider is wired in yet. All data/audio calls are abstracted behind:
`app/src/main/java/com/ar/music/data/source/MusicSource.kt`

A placeholder `StubMusicSource.kt` is included so the app builds cleanly right away.

## How to Build the APK on GitHub
1. Create a new GitHub repository and push the contents of this folder to `main`.
2. Open the **Actions** tab in GitHub.
3. The **Build Android APK** workflow will run automatically (or click **Run workflow**).
4. Once finished, download **AR-Music-debug-apk** from the run's **Artifacts** section and install the `.apk` on your Android device.
