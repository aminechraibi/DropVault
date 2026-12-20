# DropVault — Local-First Android Inbox & Wi-Fi File Share

**DropVault** is an offline-first Android inbox and drop zone for saving text snippets, links, images, audio, video, PDFs, and files locally — with an optional PIN-protected Wi-Fi browser interface for quick cross-device access on your local network.

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?logo=jetpackcompose&logoColor=white)
![Privacy](https://img.shields.io/badge/Privacy-Offline--First%20%7C%20No%20Cloud-2E7D32)

---

## Features

- **System Share Integration**: Share text, links, images, audio, video, PDFs, and documents directly into DropVault from any Android app.
- **Process Text Quick Action**: Highlight text in another app and tap **Save to Inbox** to capture it instantly with a floating undo popup.
- **Local Wi-Fi Web Server**: Start the embedded **NanoHTTPD** HTTP server protected by a 6-digit PIN to browse, search, view, and download inbox items from any desktop, laptop, or tablet browser on the same Wi-Fi network.
- **Folders, Filters & Search**: Organize items into custom folders, star favorites, archive items, and filter by type (Text, Links, Images, Audio, Video, PDFs, Files).
- **SHA-256 Duplicate Prevention**: Optionally skip exact duplicate physical files using SHA-256 checksums.
- **Storage Analytics & Media Viewers**: Built-in storage usage breakdown, cache cleaner, image viewer, **Media3 ExoPlayer** audio/video players, and external file launcher.
- **Settings, Themes & Local Backup**:
  - **Appearance**: Light (default), Dark, and System themes, plus Android 12+ Dynamic Color toggle.
  - **JSON Backup & Restore**: Export and validate-import notes, links, folders, tags, item metadata, and safe settings via Android's Storage Access Framework (server PIN and credentials are always excluded).
  - **Clear All Data**: One-tap confirmed reset of all local files, database entries, cache, and access PIN.
  - **In-App Support**: Direct link to support development without requiring extra background services.

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/inbox.jpg" width="30%" alt="DropVault Inbox screen showing search bar, category filter chips, and saved items" />
  <img src="docs/screenshots/folders.jpg" width="30%" alt="DropVault Folders screen showing All Items, Favorites, Archive, and custom collections" />
  <img src="docs/screenshots/webaccess.jpg" width="30%" alt="DropVault Web Access screen showing local Wi-Fi server toggle, URL, PIN, and storage breakdown" />
</p>

---

## Download & Installation

- **Minimum Android version**: Android 7.0 (API 24)
- **Current version**: `1.1.0` (`versionCode 3`)
- **APK filename pattern**: `dropvault-v1.1.0-release.apk`
- **Releases page**: Visit the **Releases** tab of this GitHub repository (replace `<owner>/<repo>` with your repository slug after publishing) to download the signed APK and matching `.sha256` checksum file.

### Install Steps

1. Download `dropvault-v1.1.0-release.apk` and `dropvault-v1.1.0-release.apk.sha256`.
2. Verify the SHA-256 checksum before installing (see commands below).
3. Tap the APK on your Android device and allow **Install from Unknown Sources** if prompted.

### Verify SHA-256 Checksum

**Linux:**
```bash
sha256sum -c dropvault-v1.1.0-release.apk.sha256
```

**macOS:**
```bash
shasum -a 256 -c dropvault-v1.1.0-release.apk.sha256
```

**Windows (PowerShell):**
```powershell
Get-FileHash .\dropvault-v1.1.0-release.apk -Algorithm SHA256
Get-Content .\dropvault-v1.1.0-release.apk.sha256
```
Compare the printed hash values to ensure they match exactly.

---

## Local Wi-Fi Web Access Guide

1. Connect your Android device and computer/tablet to the same Wi-Fi network.
2. Open **DropVault** and switch to the **Web Access** tab.
3. Enable the server toggle.
4. Open the displayed URL (e.g., `http://192.168.1.100:8080`) in a browser and enter the 6-digit PIN.

---

## Privacy & Security

- **Local-First Storage**: All items, folders, tags, and imported files stay on your device (Room database and internal app storage).
- **Network Usage**: DropVault has no cloud backend, analytics, ads, or remote sync. `INTERNET` and `ACCESS_WIFI_STATE` / `ACCESS_NETWORK_STATE` are used exclusively by the optional, user-started LAN web server.
- **Permissions**:
  - `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`: Local Wi-Fi HTTP server and IP address display.
  - `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`, `CHANGE_NETWORK_STATE`: Keeps the user-started local Wi-Fi sharing server running cleanly on Android 14+.
  - `POST_NOTIFICATIONS`: Shows the persistent server status notification with a Stop button.
  - `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`): Legacy compatibility; modern Android versions use zero-permission Storage Access Framework pickers.
- **No Embedded API Keys**: Unused cloud/Firebase plugins and dummy configuration files are disabled/removed; no developer API keys are bundled in the app.
- **Credential-Safe Backups**: Auto Backup rules and JSON backup exports explicitly exclude the DataStore preferences file / server PIN.

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3 (edge-to-edge)
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`), Repository pattern
- **Persistence**: Room (SQLite + Coroutines/Flow), Jetpack DataStore Preferences
- **Local HTTP Server**: NanoHTTPD (`org.nanohttpd:nanohttpd:2.3.1`)
- **Media & Images**: AndroidX Media3 ExoPlayer, Coil Compose
- **Build & Testing**: Gradle Kotlin DSL, Version Catalog, R8 + Resource Shrinking, JUnit, Robolectric, Roborazzi

---

## Build & Test Locally

**Requirements**: JDK 21 (or 17), Android SDK (API 36), Gradle Wrapper (included).

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Run Android Lint
./gradlew :app:lintDebug
```

---

## Automated Releases (CI/CD)

The repository includes `.github/workflows/release.yml`:
- Runs debug build, unit/Robolectric tests, and lint on pushes/PRs to `main`/`master`.
- Automatically compares `versionName`/`versionCode` in `app/build.gradle.kts` against the latest published release.
- When both `versionName` and `versionCode` are increased, automatically builds, verifies (`apksigner`, `aapt2`, credential scan, `.sha256`), tags `v<versionName>`, and publishes a signed GitHub Release using these four repository secrets:
  - `ANDROID_KEYSTORE_BASE64`
  - `ANDROID_KEYSTORE_PASSWORD`
  - `ANDROID_KEY_ALIAS`
  - `ANDROID_KEY_PASSWORD`

---

## License

No license file is currently included in this repository. Add a `LICENSE` file before distributing under specific terms.

### Suggested GitHub Topics

`android`, `kotlin`, `jetpack-compose`, `material3`, `offline-first`, `local-network`, `wifi-file-sharing`, `nanohttpd`, `room-database`, `datastore`, `privacy-first`, `productivity`, `notes-app`, `android-app`

---

## Support

Found this useful? A coffee goes a long way ☕

<a href='https://ko-fi.com/P5P21ZQGK2' target='_blank'><img height='72' style='border:0px;height:72px;' src='https://storage.ko-fi.com/cdn/kofi6.png?v=6' border='0' alt='Buy Me a Coffee at ko-fi.com' /></a>
