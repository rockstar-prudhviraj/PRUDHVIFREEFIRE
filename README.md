# Dion Strike

> **Offline-first tactical action game** built with **Kotlin**, **Jetpack Compose**, and **Material 3** *(formerly `PRUDHVIFREEFIRE`)*.

[![Latest Release](https://img.shields.io/github/v/release/rockstar-prudhviraj/PRUDHVIFREEFIRE?label=release&color=ff6d00)](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/releases/latest)
[![Daily Health Check](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/actions/workflows/daily-check.yml/badge.svg)](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/actions/workflows/daily-check.yml)

---

## Highlights (`v1.2`)
- **Brand-New Identity & Custom Vector Logo:** Renamed to **Dion Strike** with a custom armored **Shield + Dion Diamond + Strike Bolt** adaptive launcher icon (`res/drawable/ic_launcher_*.xml`).
- **Always Opens in Landscape (`sensorLandscape`):** Launches straight into full immersive landscape gaming mode and rotates cleanly between both landscape sides (`90°` / `270°`).
- **Startup Tutorial Guide & Named Controls (Optional Toggle):**
  - Displays a 4-tab landscape **Tutorial Guide** (`1. LOBBY`, `2. CONTROLS`, `3. SCORING`, `4. GEAR`) automatically on **every startup** by default, explaining every HUD element, icon, button, mode, and scoring rule.
  - Clear readable text names on **all controls** (`GUIDE`, `MUSIC`, `SETUP`, `OUTFIT`, `GUN`, `PET`, `MOVE`, `FIRE`, `L-FIRE`, `SAFE MAP`, `MED`, `GLOO`, `SCOPE`, `GRN`, `STANCE`, `JUMP`, `RLD`).
  - Toggle **Show on every startup** and **Show all control names** directly in the tutorial footer or inside **Settings → Basic**, and reopen anytime via the top **`GUIDE`** button.
- **Active Animated Lobby UI:**
  - Diagonal shimmer sweep + pulsing border on the **START** button
  - Animated hero stage with perspective neon floor grid, rotating dashed energy ring, spotlight sheen, pulsing `FESTIVAL LIVE` dot, and 24 glowing seasonal particles
  - Icon-tinted **Quick Lobby Tiles** (`LOADOUT`, `STORE`, `ROYALE`, `RULES`), glowing **Career Stat Cards**, and a **2-column Landscape Mode Selector**
  - Cleanly sized right-rail **Missions** (all 3 fit without clipping)
- **Core Dion Scoring Rules:** `+10 Dions` per elimination · `+5 Dions` per knock (original knocker keeps `+5` on teammate finish) · `0 Dions` self-knock/hazards.
- **4 Seasonal Themes:** Ignite Core · Diwali Blaze · Winter Frost · Cyber Neon.
- **Offline Multiplayer:** **2P Offline Duel** (adaptive side-by-side landscape / 180° stacked portrait) + private-IP-only **Local Hotspot / LAN Room**.
- **Anti-Crash Shield (`AntiCrashGuard`):** Guarded `UncaughtExceptionHandler`, background worker error isolation, and capped 64 KB thread-safe local rotating log (zero network upload).
- **Procedural Offline Audio:** Synthesized music and SFX via `AudioTrack`.

---

## Privacy & Security
- `android:usesCleartextTraffic="false"` — zero HTTP traffic.
- Normal permissions only (`INTERNET`, `ACCESS_NETWORK_STATE`) for optional private-IP local Wi-Fi/Hotspot LAN play.
- Zero social hubs, friend lists, guilds, voice/text chat, or account linking.
- Explicit backup rules (`backup_rules.xml`, `data_extraction_rules.xml`) back up only local player progress (`prudhvifreefire_local_store.xml`); diagnostic logs stay device-only.

---

## Project Details
| Property | Value |
| --- | --- |
| App Name | **Dion Strike** |
| Application ID | `com.prudhviraj.prudhvifreefire` |
| Version | `1.2` (`versionCode = 3`) |
| Min / Target / Compile SDK | `24` / `37` / `37` |
| Orientation | `sensorLandscape` |

---

## Release `v1.2` Artifacts & Checksums
- **Signed Release APK (`app-release.apk`, `1,500,062` bytes):**
  `C1BB8FE97614454C6F3F2D3F813452E50CB1F18A95514CF0A6AFF440605F9DA2`
- **Signed Release AAB (`app-release.aab`, `3,806,475` bytes):**
  `2D8ED85A30C3A144F3DA197326F2D83535822B69375E401F96A38DB1B60BD69C`
- **Signer Certificate SHA-256:**
  `61305411fcd2b009fd71d0c592e1afb53903ff0446e20e6e2b74ea8b78e4a847`

---

## Build & Local Verification
```bash
# Run unit tests & lint
./gradlew :app:testDebugUnitTest :app:lintDebug

# Run instrumented tests on a connected device/emulator
./gradlew :app:connectedDebugAndroidTest

# Build signed release APK & AAB (requires gitignored keystore.properties)
./gradlew :app:assembleRelease :app:bundleRelease
```

Signing template (`keystore.properties`, **never commit**):
```properties
storeFile=prudhvifreefire-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

---

## Daily Automated Bug & Crash Check (`8:00 AM – 9:00 AM IST`)
[`.github/workflows/daily-check.yml`](.github/workflows/daily-check.yml) runs automatically on **GitHub's cloud servers** every day at **`02:45 UTC` (`08:15 AM IST`)** (plus manual trigger from the **Actions** tab) — **even when your phone and PC are completely off**:
- Runs **unit & anti-crash tests** (`:app:testDebugUnitTest`), **Android Lint bug/security scan** (`:app:lintDebug`), and **Debug APK compile check** (`:app:assembleDebug`).
- Builds a clean daily PASS/FAIL summary (`daily_report.md`) and uploads HTML/XML report artifacts for 14 days.
- **Automatic Daily Email (2 options):**
  1. **Zero-secret GitHub Email (active automatically):** Every day (PASS or FAIL), the workflow posts a fresh report comment pinging `@rockstar-prudhviraj` on the **`Daily Bug & Crash Report — Dion Strike`** Issue (adding the `bug` label on failure). Enable email alerts in **GitHub → Settings → Notifications**.
  2. **Optional Direct Gmail/SMTP Email:** Add repository secrets `SMTP_EMAIL`, `SMTP_APP_PASSWORD` (and optional `REPORT_TO_EMAIL`) in **Settings → Secrets and variables → Actions** to also receive a direct formatted email every morning.

> **Note:** GitHub Actions cannot automatically push `.github/workflows/*.yml` with a token that lacks the `workflow` scope. Once pushed with `gh auth refresh -h github.com -s workflow && git push origin main`, it runs automatically every morning.

---

## Roadmap
- **`v1.2` Status:** Completely offline (`sensorLandscape`, custom Dion Strike logo & active UI).
- **Planned Next Update:** Multiplayer with **bots and another player** together in the same match — tracked in [Issue #1](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/issues/1).
