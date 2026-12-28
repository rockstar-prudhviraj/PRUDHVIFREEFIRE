# Dion Strike

> **Offline-first tactical action game** built with **Kotlin**, **Jetpack Compose**, and **Material 3** *(formerly `PRUDHVIFREEFIRE`)*.

[![Latest Release](https://img.shields.io/github/v/release/rockstar-prudhviraj/PRUDHVIFREEFIRE?label=release&color=ff6d00)](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/releases/latest)
[![Daily Health Check](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/actions/workflows/daily-check.yml/badge.svg)](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/actions/workflows/daily-check.yml)

---

## Highlights (`v1.3` — Zero-Crash Hardening & Lint Cleanup)
- **LAN Off-Main-Thread Transport & Race Elimination (`LocalLanMultiplayerEngine`):**
  - Dispatches all `sendState()` socket writes onto a bounded daemon executor (`ArrayBlockingQueue(8)`, `DiscardOldestPolicy`) to eliminate `NetworkOnMainThreadException` / UI stall risks during 60 FPS matches.
  - Added generation tokens (`sessionGen`) and off-main-thread previous-worker cleanup to eliminate rapid host/join restart races (verified by `StabilityAndHardeningTest`).
  - Rejects non-finite (`NaN` / `Infinity`) packet values, clamps ranges safely, and guarantees socket cleanup on disconnect/error.
- **Audio & Anti-Crash Shield Hardening (`SafeAudioFeedback`, `AntiCrashGuard`):**
  - Replaced unbounded SFX queue with bounded `ThreadPoolExecutor` (`DiscardOldestPolicy`) and added `musicGeneration` guards to prevent rapid start/stop race conditions.
  - Synchronized `AntiCrashGuard.getHealthSummary()` reads under `fileLock` to prevent races with rotating log writes.
- **Combat & Arena Bug Fixes (`LocalTwoPlayerDuelScreen`, `MatchArenaScreen`):**
  - Fixed center hazard negative-HP soft-lock in 2P Offline Duel (now knocks/finishes properly at `<= 0` HP with accurate winner and `0 Dions` self-hazard).
  - Added paused/ended guards across combat actions (`fire`, `gloo`, `grenade`, `heal`, `jump`), clamped ally bot & Gloo Wall positions inside arena bounds, and capped active bullets/walls/effects to prevent memory spikes.
- **Lint Warnings Reduced `13 → 3` (`0` Errors):**
  - Fixed all 10 `ModifierParameter` lint warnings across `GameIcons.kt` and `StoreLuckRoyaleScreen.kt` (remaining 3 warnings are 2 upstream dependency update notices + intentional `sensorLandscape`).
- **Expanded Verification Suite:**
  - `24 / 24` JVM unit tests passing (including new `StabilityAndHardeningTest.kt`).
  - `3 / 3` Android instrumented tests passing on API 37 emulator.
  - Live signed release APK QA passed with `0` crashes (`rotation="1"` landscape, `DION STRIKE · TUTORIAL GUIDE` confirmed on both 1st and 2nd cold launches).

### Included from `v1.2`
- **Brand-New Identity & Custom Vector Logo:** Custom armored **Shield + Dion Diamond + Strike Bolt** adaptive launcher icon (`res/drawable/ic_launcher_*.xml`).
- **Always Opens in Landscape (`sensorLandscape`):** Rotates cleanly between both landscape orientations (`90°` / `270°`).
- **Startup Tutorial Guide & Named Controls (Optional Toggle):** 4-tab **Tutorial Guide** (`1. LOBBY`, `2. CONTROLS`, `3. SCORING`, `4. GEAR`) shown on every startup by default with visible control names (`GUIDE`, `MUSIC`, `SETUP`, `OUTFIT`, `GUN`, `PET`, `MOVE`, `FIRE`, `L-FIRE`, `SAFE MAP`, `MED`, `GLOO`, `SCOPE`, `GRN`, `STAND`, `JUMP`, `RLD`).
- **Core Dion Scoring Rules:** `+10 Dions` per elimination · `+5 Dions` per knock · `0 Dions` self-knock/hazards.
- **4 Seasonal Themes:** Ignite Core · Diwali Blaze · Winter Frost · Cyber Neon.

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
| Version | `1.3` (`versionCode = 4`) |
| Min / Target / Compile SDK | `24` / `37` / `37` |
| Orientation | `sensorLandscape` |

---

## Release `v1.3` Artifacts & Checksums
- **Signed Release APK (`app-release.apk`, `1,516,451` bytes):**
  `F250D83F0561B84DC304339264495B2337FB25A3E6B3DA52530D7CEBE6905480`
- **Signed Release AAB (`app-release.aab`, `3,813,990` bytes):**
  `8888FA13E475BE7E30AEBA55D41C095BFFE04CF30D60A39EF9C0AB08DCD42D8A`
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
- **`v1.3` Status:** Hardened offline release (`sensorLandscape`, startup tutorial guide, named controls, 0 lint errors, 0 observed crashes).
- **Planned Next Update:** Multiplayer with **bots and another player** together in the same match — tracked in [Issue #1](https://github.com/rockstar-prudhviraj/PRUDHVIFREEFIRE/issues/1).
