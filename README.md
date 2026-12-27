# PRUDHVIFREEFIRE

An offline-first Android action game built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

## Features
- **Core Dion Rules:** `+10 Dions` per elimination, `+5 Dions` per knock (original knocker keeps `+5` on teammate finish), `0 Dions` for self-knock/hazards.
- **Dual Currency & Progression:** Gold Coins + Diamonds (provisional offline cap `500` with deduplicated checksum sync queue), Loadout/Armory, Supply Crates, Store & Luck Royale, Season Pass, and Training Grounds.
- **4 Seasonal Themes:** Ignite Core, Diwali Blaze, Winter Frost, and Cyber Neon.
- **Offline Multiplayer:**
  - **2P Offline Duel** (adaptive side-by-side layout in landscape, stacked 180°-rotated layout in portrait)
  - **Local Hotspot / LAN Room** (strictly restricted to private LAN IP addresses)
- **Adaptive Layout & Auto-Rotate:** Natively follows Android's built-in Auto-Rotate setting across all 4 orientations with a 3-column Landscape Lobby (`>= 600dp` width) and responsive Portrait layout.
- **Built-in Anti-Crash Shield:** `AntiCrashGuard` installs a guarded `UncaughtExceptionHandler`, isolates background worker errors, and writes a capped 64 KB local rotating log (zero network uploads).
- **Procedural Offline Audio:** Synthesized music and SFX using `AudioTrack`—no external asset downloads required.

## Privacy & Offline Scope
- Zero social hubs, friend lists, guilds, voice/text chat, or account linking.
- `android:usesCleartextTraffic="false"` — no HTTP calls.
- Only normal permissions (`INTERNET` and `ACCESS_NETWORK_STATE`) for optional private-IP local Wi-Fi/Hotspot LAN play.
- Backup rules (`backup_rules.xml`, `data_extraction_rules.xml`) back up only local player progress (`prudhvifreefire_local_store.xml`); diagnostic logs remain device-only.

## Project Info
- **Application ID:** `com.prudhviraj.prudhvifreefire`
- **Min SDK:** 24 (Android 7.0) · **Target/Compile SDK:** 37
- **Version:** `1.0` (`versionCode = 1`)

## Build & Signing
1. Build debug or run tests:
   ```bash
   ./gradlew :app:testDebugUnitTest :app:lintDebug
   ./gradlew :app:connectedDebugAndroidTest
   ```
2. Release signing is configured automatically via `keystore.properties` in the project root (gitignored—never commit your keystore or passwords):
   ```properties
   storeFile=prudhvifreefire-release.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=YOUR_KEY_ALIAS
   keyPassword=YOUR_KEY_PASSWORD
   ```
3. Build signed release artifacts:
   ```bash
   ./gradlew :app:assembleRelease :app:bundleRelease
   ```

## Release v1.0 Checksums
- **Signed Release APK (`app-release.apk`, 1,465,381 bytes):**
  `1E49D52CA933818DF57098F71D86762E7AA6D7CCD396A4E18F0B22A351F1F72A`
- **Signer Certificate SHA-256:**
  `61305411fcd2b009fd71d0c592e1afb53903ff0446e20e6e2b74ea8b78e4a847`

## Roadmap (Next Update)
- **`v1.0` Status:** Completely offline (solo vs AI bots, local 2P Offline Duel, and private-IP-only Local Hotspot / LAN Room).
- **Planned:** Multiplayer with **bots and another player** together in the same match — tracked in [Issue #1](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/issues/1).
