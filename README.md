# NOVA NOTCH

Android personal-use floating notch prototype (Android 8.0+, tested build target Android 13+).

## Build
Push this project to GitHub. GitHub Actions builds a debug APK on every push to `main`.
Open **Actions → Build NOVA NOTCH APK → latest successful run → Artifacts → NOVA-NOTCH-debug**.

## Install
Download and extract the artifact ZIP, then install `app-debug.apk` on your Android phone.
Android may ask you to allow installation from the browser/file manager.

## Permissions
- Display over other apps: required for the floating notch.
- Notification access: optional and only needed for notification content.
- Notifications: used for the app's foreground-service status on Android 13+.

## Current limitations
This is an early working foundation: animated neon border, floating time/battery pill, service start/stop, and optional notification listener storage. The UI switches are currently visual controls only. Music metadata/playback controls, headphone detection, persistent customization settings, and device-specific Xiaomi background/autostart handling are not implemented yet. Do not treat these as completed features.
