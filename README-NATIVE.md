# Mudassar Security Pro — Native Android foundation

This is a separate Kotlin + Jetpack Compose Android project. The home dashboard uses OpenGL ES 2.0 to render a rotating 3D-style shield. It is a UI foundation, not a finished security scanner.

## Build
Requires JDK 17 and Android SDK 35:
`gradle assembleDebug`

The GitHub Actions workflow `.github/workflows/native-android.yml` builds a debug APK on pushes to `native-android`.

Security note: the displayed 98% score is currently a visual placeholder. The app does not perform malware scanning or deep-scan other apps. Link analysis and device checks must be implemented and tested before making security claims.
