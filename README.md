# Stubs Android Phone App

Native Kotlin + Jetpack Compose port of the Stubs iOS app (`ios-app/`), styled with **Smoked Obsidian** Android-native surfaces (`#141414` at 94% alpha, 1dp top-lit specular rim, soft drop shadow, `#E4121F` Lightsaber accents, and `#111111` `ModalBottomSheet` drawers).

## Architecture
- **Stack**: AGP `8.5.2`, Kotlin `2.0.20`, Compose BOM `2024.09.00`, `compileSdk = 35`, `minSdk = 26`, JVM 17 (aligned with `tv-app/`).
- **Playback**: Media3 ExoPlayer `1.5.0` + `media3-datasource-okhttp` + Jellyfin FFmpeg software audio decoder (`org.jellyfin.media3:media3-ffmpeg-decoder:1.5.0+1`) for AC3/E-AC3/DTS and native raw MPEG-TS + HLS playback (no local `LiveTSBridge` proxy needed).
- **Design System**: Bundled `Archivo Black`, `Barlow`, `Barlow Condensed`, `Barlow Semi Condensed` fonts in `res/font/`, `grain_dark.png`, `splash_sound.mp3`, and all 9 onboarding hero photos in `res/drawable-nodpi/`.
- **Debug vs Release**: Debug builds launch with rich local `DemoHooks` data (`src/debug/assets/demo_art/` + Apple/Mux HLS test streams) so every screen, briefing, standings table, and video player works immediately offline/without a Worker token. Release builds compile with a no-op `DemoHooks`.

## Quick Start
1. Open `android-app/` in Android Studio Ladybug+ (JDK 17).
2. Let Gradle sync, then run the `app` configuration (`debug` variant) on an emulator or phone.
3. Tap the Settings gear on Home/Schedule/Leagues to paste your live Stubs Worker playlist URL (`https://<worker>/<path>/mygames.m3u`) or launch the onboarding wizard.


## Joining and installing (friends)
- **Invite**: the first step asks for the invite code (or the whole `https://<worker>/join?code=...` link, which also opens the app). It calls the Worker's `/join/start` and `/join/save`, then waits for the calendar (`/me/<id>/<sig>/status`). No login or key is ever sent from the app; watch sources are added on the private settings page (Settings > "Add a watch source").
- **Already joined**: "I already have a Stubs link" on the first screen takes the app link (`.../app/#t=...`) or playlist link.
- **Install**: the signed APK is built by `Android CI` on main and published as the latest GitHub Release (`stubs.apk`, `version.json`). The Worker serves the install page at `/phone` and redirects `/phone/stubs.apk` there. Needs 4 repo secrets: `STUBS_KEYSTORE_BASE64`, `STUBS_KEYSTORE_PASSWORD`, `STUBS_KEY_ALIAS`, `STUBS_KEY_PASSWORD`. Without them, main builds skip the release.
- The app checks `/phone/version.json` at start and shows "Update available" in Settings.
