# Prudhvi Dion Strike

> **Offline-first tactical action game** built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

[![Latest Release](https://img.shields.io/github/v/release/rockstar-prudhviraj/Prudhvi-Dion-Strike?label=release&color=ff6d00)](https://github.com/rockstar-prudhviraj/Prudhvi-Dion-Strike/releases/latest)
[![Daily Health Check](https://github.com/rockstar-prudhviraj/Prudhvi-Dion-Strike/actions/workflows/daily-check.yml/badge.svg)](https://github.com/rockstar-prudhviraj/Prudhvi-Dion-Strike/actions/workflows/daily-check.yml)

---

## Highlights (`v1.4` — Full Live Walkthrough & UI/Accessibility Polish)
- **Luck Royale Landscape Redesign & Final Rebrand (`StoreLuckRoyaleScreen`):**
  - Replaced the last leftover `"PFF"` text in the Luck Royale spin wheel center with **`"DS"`** (**Dion Strike**).
  - Converted Luck Royale to a single-screen side-by-side landscape layout (`wheel` left, title + pity counter + `VOUCHER` & `DIAMOND` spin buttons right) so every control fits immediately with zero scrolling.
- **Accessibility & Touch-Target Fixes (`CommonHudComponents`, `TutorialOverlay`, `SettingsScreen`):**
  - Added `contentDescription = "Back"` to the shared `SubScreenHeader` back button (clearing `NAF` flags across Loadout, Store, Royale, Rules, Settings, Modes, and LAN Lobby).
  - Upgraded Tutorial Guide footer checkboxes and Settings toggle switches to proper merged `Modifier.toggleable` controls with accessible labels (`Show on every startup`, `Show all control names`, `Show Tutorial on Every Startup`, `Show All Control Names`).
  - Improved Tutorial Guide item card vertical breathing room.
- **Duplicate Text Fix (`GameModels`):**
  - Removed the repeated `"10 Kill / 5 Knock"` text in the `Local Hotspot / LAN` mode banner.

### Included from `v1.3` (Zero-Crash Hardening & Lint Cleanup)
- **Off-Main-Thread LAN Transport (`LocalLanMultiplayerEngine`):** Bounded daemon executor (`ArrayBlockingQueue(8)`, `DiscardOldestPolicy`), `sessionGen` rapid-restart race fix, `NaN`/`Infinity` packet rejection, range clamping, and guaranteed socket cleanup.
- **Audio & Anti-Crash Shield Hardening (`SafeAudioFeedback`, `AntiCrashGuard`):** Bounded SFX executor, `musicGeneration` lifecycle guards, and `synchronized(fileLock)` health summary reads.
- **Combat & Arena Guards (`LocalTwoPlayerDuelScreen`, `MatchArenaScreen`):** Fixed 2P Duel center hazard negative-HP soft-lock (`0 Dions` self-hazard), added paused/ended guards, clamped ally bots & Gloo Walls inside arena bounds, and capped active entities.
- **Lint Warnings Reduced `13 → 3` (`0` Errors):** Cleared all 10 `ModifierParameter` warnings.

### Included from `v1.2`
- **Brand-New Identity & Custom Vector Logo:** Custom armored **Shield + Dion Diamond + Strike Bolt** adaptive launcher icon (`res/drawable/ic_launcher_*.xml`).
- **Always Opens in Landscape (`sensorLandscape`)** with 4-tab **Startup Tutorial Guide** (`1. LOBBY`, `2. CONTROLS`, `3. SCORING`, `4. GEAR`) and visible control names (`GUIDE`, `MUSIC`, `SETUP`, `MOVE`, `FIRE`, `SAFE MAP`, `MED`, `GLOO`, `SCOPE`, `GRN`, `STAND`, `JUMP`, `RLD`).
- **Core Dion Scoring Rules:** `+10 Dions` per elimination · `+5 Dions` per knock · `0 Dions` self-knock/hazards.
- **4 Seasonal Themes:** Ignite Core · Diwali Blaze · Winter Frost · Cyber Neon.

---

## Privacy & Security
- `android:usesCleartextTraffic="false"` — zero HTTP traffic.
- Normal permissions only (`INTERNET`, `ACCESS_NETWORK_STATE`) for optional private-IP local Wi-Fi/Hotspot LAN play.
- Zero social hubs, friend lists, guilds, voice/text chat, or account linking.
- Explicit backup rules (`backup_rules.xml`, `data_extraction_rules.xml`) back up only local player progress (`prudhvi_dion_strike_local_store.xml`); diagnostic logs stay device-only.

---

## Project Details
| Property | Value |
| --- | --- |
| App Name | **Prudhvi Dion Strike** |
| Application ID | `com.prudhviraj.prudhvidionstrike` |
| Version | `1.4` (`versionCode = 5`) |
| Min / Target / Compile SDK | `24` / `37` / `37` |
| Orientation | `sensorLandscape` |

---

## Release `v1.4` Artifacts & Checksums
- **Signed Release APK (`app-release.apk`, `1,500,058` bytes):**
  `7C9EF74D75AC10A32BC821BB4C465F2577D25157613B60D8BDB19D993387A543`
- **Signed Release AAB (`app-release.aab`, `3,814,271` bytes):**
  `778A79F8D7279A26005C2FE21CCF5E571E1AD091F0D610FA68F36A2A212C3340`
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
  1. **Zero-secret GitHub Email (active automatically):** Every day (PASS or FAIL), the workflow posts a fresh report comment pinging `@rockstar-prudhviraj` on the **`Daily Bug & Crash Report — Prudhvi Dion Strike`** Issue (adding the `bug` label on failure). Enable email alerts in **GitHub → Settings → Notifications**.
  2. **Optional Direct Gmail/SMTP Email:** Add repository secrets `SMTP_EMAIL`, `SMTP_APP_PASSWORD` (and optional `REPORT_TO_EMAIL`) in **Settings → Secrets and variables → Actions** to also receive a direct formatted email every morning.

> **Note:** GitHub Actions cannot automatically push `.github/workflows/*.yml` with a token that lacks the `workflow` scope. Once pushed with `gh auth refresh -h github.com -s workflow && git push origin main`, it runs automatically every morning.

---

## Roadmap
- **`v1.4` Status:** Polished, hardened offline release (`sensorLandscape`, startup tutorial guide, named controls, 0 lint errors, 0 app crashes).
- **Planned Next Update:** Multiplayer with **bots and another player** together in the same match — tracked in [Issue #1](https://github.com/rockstar-prudhviraj/Prudhvi-Dion-Strike/issues/1).
