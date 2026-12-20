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
