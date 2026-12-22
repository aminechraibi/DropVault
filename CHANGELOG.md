# Changelog

All notable changes to DropVault will be documented in this file.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and this project adheres to [Semantic Versioning](https://semver.org/).

## [1.3.1] - 2026-12-22

### Added
- Copy notes, links, and **images** to the Android clipboard from item cards (overflow menu) and the Image Viewer toolbar (`FileProvider` content URI for pasting into apps like WhatsApp and Telegram).
- Enabled partial text selection and copying directly inside the Text/URL viewer dialog.

## [1.3.0] - 2026-12-22

### Added
- Browse and create folders directly inside the local web server, with live item counts and folder-scoped search, filtering, notes, links, and file uploads.
- Added a **Chat** view inside the web server (toggle between **Cards** and **Chat**) to exchange notes, links, images, audio, video, and files chronologically inside any folder or the main Inbox, complete with an inline composer, file attachment button, and move-to-folder action.
- Added `GET/POST /api/folders` and `POST /api/items/{id}/move` endpoints with the same PIN/session/CSRF protections as existing routes.

## [1.2.0] - 2026-12-22

### Added
- Share and bulk-share documents, media, notes, and links to external apps (such as WhatsApp, Telegram, and email) from item cards, multi-select mode, and audio/video players with proper `FileProvider` and `ClipData` permission handling.
- Lightweight, local-only diagnostic logging system (`AppLogger`) with a strict 500 KB cap, automatic oldest-entry eviction, recurring error deduplication with counters and first/last timestamps, uncaught crash capture, and automatic redaction of credentials, tokens, headers, cookies, and emails.
- Diagnostics section in Settings to view, copy, save (via Storage Access Framework), share, and clear diagnostic logs.
- Active folder, Favorites, and Archive indicators in the top app bar and an in-screen context banner with live item counts, plus Move to Folder (with inline folder creation) from item cards, multi-select mode, and all viewer dialogs.

### Changed
- Improved viewer dialogs with consistent action layouts, status bar padding on fullscreen media viewers, title truncation, and scrollable playback speed chips in the audio player.
- Updated automated GitHub Release workflow to pull release notes from the matching `CHANGELOG.md` entry when present.

### Fixed
- Hardened local web server authorization with constant-time PIN verification, same-origin checks for cookie-only mutations, removal of wildcard CORS headers on authenticated endpoints, and strict inbox directory path confinement for file downloads.
- Scoped search and type filters to the active folder, Favorites, or Archive view, and fixed editing URL items in the text viewer dialog.

## [1.1.0] - 2026-12-20

### Added
- Settings screen with Light (default), Dark, and System themes, Dynamic Color toggle, SAF JSON backup/restore (credentials excluded), Clear All Local Data confirmation, About section, and Support card.
- Manual Refresh and optional 5-second Auto-Refresh AJAX polling in the local web interface.
- Minimalist flat teal adaptive, monochrome, and legacy launcher icons with matching Light and Dark Material 3 themes.

### Fixed
- Fixed `{"error":"Unauthorized"}` errors when downloading or streaming files via the local web server by supporting `HttpOnly` cookie and `?token=` authentication alongside `X-Auth-Token`.
- Fixed Android 14+ foreground service `SecurityException` in `ServerService` by declaring `CHANGE_NETWORK_STATE` and splitting initial `startForeground` from subsequent PIN notification updates.
- Fixed GitHub Actions release check failing on unsupported `body` JSON field in `gh release list`.
