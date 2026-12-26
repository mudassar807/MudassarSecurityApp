# Mudassar Security Pro — Native Android migration

This branch is the Native Android (Kotlin) migration. The previous Kivy project remains intact on `main`.

## Build
Run the GitHub Actions workflow **Build Mudassar Security Pro Native Android** on branch `native-android-kotlin`. The debug APK is uploaded as an Actions artifact.

## Current native implementation
- Kotlin Android Activity, responsive two-column cyber dashboard, animated shield and telemetry wave.
- Eight home modules: Security Check, Link Checker, Security Dashboard, Device Info, Privacy & OTP, Screen Manager, App Permissions, About.
- Device readings are taken locally from Android APIs.
- Security checks are limited to settings the app can read. Link Checker uses offline keyword heuristics; it does not claim live URL reputation or antivirus scanning.
- Sensitive permissions (SMS, contacts, camera, microphone, location) are not requested in this starter build.

Package: `com.mudassar.security` • Version: `6.0.0`.
