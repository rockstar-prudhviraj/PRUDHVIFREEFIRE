package com.prudhviraj.prudhvidionstrike.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.GameSettings
import com.prudhviraj.prudhvidionstrike.model.GraphicsQuality
import com.prudhviraj.prudhvidionstrike.model.HudControlPosition
import com.prudhviraj.prudhvidionstrike.model.PendingSyncRecord
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import com.prudhviraj.prudhvidionstrike.model.WeaponPreset
import org.json.JSONArray
import org.json.JSONObject

class LocalPersistenceStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfile(): PlayerProfile {
        return try {
            val raw = prefs.getString(KEY_PROFILE_JSON, null) ?: return PlayerProfile()
            val storedDigest = prefs.getString(KEY_PROFILE_DIGEST, null)
            val json = JSONObject(raw)
            val profile = decodeProfile(json)
            val actualDigest = GameRulesEngine.computeProfileDigest(profile)
            val integrityPassed = storedDigest == null || storedDigest == actualDigest
            if (integrityPassed) {
                profile.copy(
                    integrityOk = true,
                    lastIntegrityMessage = "Local integrity check passed"
                )
            } else {
                profile.copy(
                    integrityOk = false,
                    lastIntegrityMessage = "Integrity warning: local profile modified externally"
                )
            }
        } catch (_: Throwable) {
            // Zero-crash guarantee: recover safely to defaults if storage is corrupted.
            PlayerProfile(
                integrityOk = false,
                lastIntegrityMessage = "Recovered safely from unreadable local cache"
            )
        }
    }

    fun saveProfile(profile: PlayerProfile) {
        try {
            val json = encodeProfile(profile).toString()
            val digest = GameRulesEngine.computeProfileDigest(profile)
            prefs.edit {
                putInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
                putString(KEY_PROFILE_JSON, json)
                putString(KEY_PROFILE_DIGEST, digest)
            }
        } catch (_: Throwable) {
            // Never crash on disk-full or restricted storage conditions.
        }
    }

    fun resetProfile(): PlayerProfile {
        return try {
            prefs.edit { clear() }
            val fresh = PlayerProfile()
            saveProfile(fresh)
            fresh
        } catch (_: Throwable) {
            PlayerProfile()
        }
    }

    private fun encodeProfile(p: PlayerProfile): JSONObject = JSONObject().apply {
        put("callsign", p.callsign)
        put("level", p.level)
        put("xp", p.xp)
        put("totalDions", p.totalDions)
        put("goldCoins", p.goldCoins)
        put("verifiedDiamonds", p.verifiedDiamonds)
        put("provisionalDiamonds", p.provisionalDiamonds)
        put("honorScore", p.honorScore)
        put("matchesPlayed", p.matchesPlayed)
        put("totalKills", p.totalKills)
        put("totalKnocks", p.totalKnocks)
        put("booyahs", p.booyahs)
        put("selectedMode", p.selectedMode.name)
        put("activeSeason", p.activeSeason.name)
        put("equippedOutfitId", p.equippedOutfitId)
        put("equippedWeaponId", p.equippedWeaponId)
        put("equippedSkillId", p.equippedSkillId)
        put("equippedPetId", p.equippedPetId)
        put("ownedItemIds", JSONArray(p.ownedItemIds.toList()))
        put("weaponLevels", JSONObject().apply {
            p.weaponLevels.forEach { (k, v) -> put(k, v) }
        })
        put("supplyCrates", p.supplyCrates)
        put("luckRoyaleVouchers", p.luckRoyaleVouchers)
        put("luckRoyalePity", p.luckRoyalePity)
        put("seasonPassOwned", p.seasonPassOwned)
        put("claimedFreePassTiers", JSONArray(p.claimedFreePassTiers.toList()))
        put("claimedPremiumPassTiers", JSONArray(p.claimedPremiumPassTiers.toList()))
        put("activePresetIndex", p.activePresetIndex)
        put("presets", JSONArray().apply {
            p.presets.forEach { preset ->
                put(JSONObject().apply {
                    put("index", preset.index)
                    put("name", preset.name)
                    put("outfitId", preset.outfitId)
                    put("weaponId", preset.weaponId)
                    put("skillId", preset.skillId)
                    put("petId", preset.petId)
                })
            }
        })
        put("missionProgress", JSONObject().apply {
            p.missionProgress.forEach { (k, v) -> put(k, v) }
        })
        put("claimedMissionIds", JSONArray(p.claimedMissionIds.toList()))
        put("syncStatus", p.syncStatus.name)
        put("lastSyncMs", p.lastSyncMs)
        put("pendingSyncRecords", JSONArray().apply {
            p.pendingSyncRecords.forEach { rec ->
                put(JSONObject().apply {
                    put("eventId", rec.eventId)
                    put("matchId", rec.matchId)
                    put("timestampMs", rec.timestampMs)
                    put("kills", rec.kills)
                    put("knocks", rec.knocks)
                    put("dions", rec.dions)
                    put("goldDelta", rec.goldDelta)
                    put("provisionalDiamondsDelta", rec.provisionalDiamondsDelta)
                    put("checksum", rec.checksum)
                })
            }
        })
        put("processedEventIds", JSONArray(p.processedEventIds.toList()))
        put("settings", encodeSettings(p.settings))
    }

    private fun decodeProfile(j: JSONObject): PlayerProfile {
        val defaults = PlayerProfile()
        val owned = j.optJSONArray("ownedItemIds")?.toStringSet() ?: defaults.ownedItemIds
        val weaponLevels = j.optJSONObject("weaponLevels")?.toIntMap() ?: defaults.weaponLevels
        val missions = j.optJSONObject("missionProgress")?.toIntMap() ?: emptyMap()
        val claimedMissions = j.optJSONArray("claimedMissionIds")?.toStringSet() ?: emptySet()
        val freeTiers = j.optJSONArray("claimedFreePassTiers")?.toIntSet() ?: emptySet()
        val premTiers = j.optJSONArray("claimedPremiumPassTiers")?.toIntSet() ?: emptySet()
        val processedIds = j.optJSONArray("processedEventIds")?.toStringSet() ?: emptySet()

        val presetsArr = j.optJSONArray("presets")
        val presets = if (presetsArr != null && presetsArr.length() > 0) {
            buildList {
                for (i in 0 until presetsArr.length()) {
                    val o = presetsArr.optJSONObject(i) ?: continue
                    add(
                        WeaponPreset(
                            index = o.optInt("index", i),
                            name = o.optString("name", "Preset ${i + 1}"),
                            outfitId = o.optString("outfitId", defaults.equippedOutfitId),
                            weaponId = o.optString("weaponId", defaults.equippedWeaponId),
                            skillId = o.optString("skillId", defaults.equippedSkillId),
                            petId = o.optString("petId", defaults.equippedPetId)
                        )
                    )
                }
            }.ifEmpty { defaults.presets }
        } else {
            defaults.presets
        }

        val pendingArr = j.optJSONArray("pendingSyncRecords")
        val pending = if (pendingArr != null) {
            buildList {
                for (i in 0 until pendingArr.length()) {
                    val o = pendingArr.optJSONObject(i) ?: continue
                    add(
                        PendingSyncRecord(
                            eventId = o.optString("eventId"),
                            matchId = o.optString("matchId"),
                            timestampMs = o.optLong("timestampMs", 0L),
                            kills = o.optInt("kills", 0),
                            knocks = o.optInt("knocks", 0),
                            dions = o.optInt("dions", 0),
                            goldDelta = o.optInt("goldDelta", 0),
                            provisionalDiamondsDelta = o.optInt("provisionalDiamondsDelta", 0),
                            checksum = o.optString("checksum")
                        )
                    )
                }
            }
        } else {
            emptyList()
        }

        val settings = j.optJSONObject("settings")?.let { decodeSettings(it) } ?: GameSettings()

        return PlayerProfile(
            callsign = j.optString("callsign", defaults.callsign).ifBlank { defaults.callsign },
            level = j.optInt("level", 1).coerceIn(1, 100),
            xp = j.optInt("xp", 0).coerceAtLeast(0),
            totalDions = j.optInt("totalDions", 0).coerceAtLeast(0),
            goldCoins = j.optInt("goldCoins", defaults.goldCoins).coerceAtLeast(0),
            verifiedDiamonds = j.optInt("verifiedDiamonds", defaults.verifiedDiamonds).coerceAtLeast(0),
            provisionalDiamonds = j.optInt("provisionalDiamonds", 0)
                .coerceIn(0, GameRulesEngine.PROVISIONAL_DIAMOND_CAP),
            honorScore = j.optInt("honorScore", 100)
                .coerceIn(GameRulesEngine.HONOR_MIN, GameRulesEngine.HONOR_MAX),
            matchesPlayed = j.optInt("matchesPlayed", 0).coerceAtLeast(0),
            totalKills = j.optInt("totalKills", 0).coerceAtLeast(0),
            totalKnocks = j.optInt("totalKnocks", 0).coerceAtLeast(0),
            booyahs = j.optInt("booyahs", 0).coerceAtLeast(0),
            selectedMode = safeEnum(j.optString("selectedMode"), GameMode.BATTLE_ROYALE_SOLO),
            activeSeason = safeEnum(j.optString("activeSeason"), SeasonThemeId.IGNITE_CORE),
            equippedOutfitId = j.optString("equippedOutfitId", defaults.equippedOutfitId),
            equippedWeaponId = j.optString("equippedWeaponId", defaults.equippedWeaponId),
            equippedSkillId = j.optString("equippedSkillId", defaults.equippedSkillId),
            equippedPetId = j.optString("equippedPetId", defaults.equippedPetId),
            ownedItemIds = owned.ifEmpty { defaults.ownedItemIds },
            weaponLevels = weaponLevels.ifEmpty { defaults.weaponLevels },
            supplyCrates = j.optInt("supplyCrates", defaults.supplyCrates).coerceAtLeast(0),
            luckRoyaleVouchers = j.optInt("luckRoyaleVouchers", defaults.luckRoyaleVouchers).coerceAtLeast(0),
            luckRoyalePity = j.optInt("luckRoyalePity", 0)
                .coerceIn(0, GameRulesEngine.LUCK_ROYALE_HARD_PITY - 1),
            seasonPassOwned = j.optBoolean("seasonPassOwned", false),
            claimedFreePassTiers = freeTiers,
            claimedPremiumPassTiers = premTiers,
            activePresetIndex = j.optInt("activePresetIndex", 0).coerceIn(0, (presets.size - 1).coerceAtLeast(0)),
            presets = presets,
            missionProgress = missions,
            claimedMissionIds = claimedMissions,
            syncStatus = safeEnum(j.optString("syncStatus"), SyncStatus.SYNCED),
            lastSyncMs = j.optLong("lastSyncMs", 0L),
            pendingSyncRecords = pending,
            processedEventIds = processedIds,
            settings = settings
        )
    }

    private fun encodeSettings(s: GameSettings): JSONObject = JSONObject().apply {
        put("graphicsQuality", s.graphicsQuality.name)
        put("targetFps", s.targetFps)
        put("offlineSimulationMode", s.offlineSimulationMode)
        put("autoSyncOnMatchEnd", s.autoSyncOnMatchEnd)
        put("sensitivityGeneral", s.sensitivityGeneral.toDouble())
        put("sensitivityRedDot", s.sensitivityRedDot.toDouble())
        put("sensitivityScope2x", s.sensitivityScope2x.toDouble())
        put("sensitivityScope4x", s.sensitivityScope4x.toDouble())
        put("aimAssistEnabled", s.aimAssistEnabled)
        put("autoPickupEnabled", s.autoPickupEnabled)
        put("leftFireButtonEnabled", s.leftFireButtonEnabled)
        put("musicEnabled", s.musicEnabled)
        put("musicVolume", s.musicVolume.toDouble())
        put("sfxEnabled", s.sfxEnabled)
        put("sfxVolume", s.sfxVolume.toDouble())
        put("hapticsEnabled", s.hapticsEnabled)
        put("showDamageNumbers", s.showDamageNumbers)
        put("compactKillFeed", s.compactKillFeed)
        put("rotateMinimap", s.rotateMinimap)
        put("showTutorialOnStartup", s.showTutorialOnStartup)
        put("showControlLabels", s.showControlLabels)
        put("customHud", JSONArray().apply {
            s.customHud.forEach { pos ->
                put(JSONObject().apply {
                    put("id", pos.id)
                    put("label", pos.label)
                    put("x", pos.xFraction.toDouble())
                    put("y", pos.yFraction.toDouble())
                    put("scale", pos.scale.toDouble())
                })
            }
        })
    }

    private fun decodeSettings(j: JSONObject): GameSettings {
        val defaults = GameSettings.defaultHudLayout()
        val hudArr = j.optJSONArray("customHud")
        val hud = if (hudArr != null && hudArr.length() > 0) {
            buildList {
                for (i in 0 until hudArr.length()) {
                    val o = hudArr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    add(
                        HudControlPosition(
                            id = id,
                            label = o.optString("label", id.uppercase()),
                            xFraction = o.optDouble("x", 0.5).toFloat().coerceIn(0.08f, 0.92f),
                            yFraction = o.optDouble("y", 0.5).toFloat().coerceIn(0.12f, 0.92f),
                            scale = o.optDouble("scale", 1.0).toFloat().coerceIn(0.75f, 1.4f)
                        )
                    )
                }
            }.ifEmpty { defaults }
        } else {
            defaults
        }

        val fps = j.optInt("targetFps", 60)
        return GameSettings(
            graphicsQuality = safeEnum(j.optString("graphicsQuality"), GraphicsQuality.ULTRA),
            targetFps = if (fps in listOf(30, 60, 90, 120)) fps else 60,
            offlineSimulationMode = j.optBoolean("offlineSimulationMode", true),
            autoSyncOnMatchEnd = j.optBoolean("autoSyncOnMatchEnd", true),
            sensitivityGeneral = j.optDouble("sensitivityGeneral", 0.72).toFloat().coerceIn(0.1f, 1f),
            sensitivityRedDot = j.optDouble("sensitivityRedDot", 0.65).toFloat().coerceIn(0.1f, 1f),
            sensitivityScope2x = j.optDouble("sensitivityScope2x", 0.55).toFloat().coerceIn(0.1f, 1f),
            sensitivityScope4x = j.optDouble("sensitivityScope4x", 0.45).toFloat().coerceIn(0.1f, 1f),
            aimAssistEnabled = j.optBoolean("aimAssistEnabled", true),
            autoPickupEnabled = j.optBoolean("autoPickupEnabled", true),
            leftFireButtonEnabled = j.optBoolean("leftFireButtonEnabled", false),
            musicEnabled = j.optBoolean("musicEnabled", true),
            musicVolume = j.optDouble("musicVolume", 0.45).toFloat().coerceIn(0f, 1f),
            sfxEnabled = j.optBoolean("sfxEnabled", true),
            sfxVolume = j.optDouble("sfxVolume", 0.75).toFloat().coerceIn(0f, 1f),
            hapticsEnabled = j.optBoolean("hapticsEnabled", true),
            showDamageNumbers = j.optBoolean("showDamageNumbers", true),
            compactKillFeed = j.optBoolean("compactKillFeed", false),
            rotateMinimap = j.optBoolean("rotateMinimap", false),
            showTutorialOnStartup = j.optBoolean("showTutorialOnStartup", true),
            showControlLabels = j.optBoolean("showControlLabels", true),
            customHud = hud
        )
    }

    private fun JSONArray.toStringSet(): Set<String> = buildSet {
        for (i in 0 until length()) {
            val s = optString(i)
            if (s.isNotBlank()) add(s)
        }
    }

    private fun JSONArray.toIntSet(): Set<Int> = buildSet {
        for (i in 0 until length()) {
            add(optInt(i))
        }
    }

    private fun JSONObject.toIntMap(): Map<String, Int> = buildMap {
        val it = keys()
        while (it.hasNext()) {
            val k = it.next()
            put(k, optInt(k, 0))
        }
    }

    private inline fun <reified T : Enum<T>> safeEnum(name: String, fallback: T): T {
        return try {
            enumValueOf<T>(name)
        } catch (_: Throwable) {
            fallback
        }
    }

    companion object {
        private const val PREFS_NAME = "prudhvi_dion_strike_local_store"
        private const val KEY_SCHEMA_VERSION = "schema_version"
        private const val KEY_PROFILE_JSON = "profile_json"
        private const val KEY_PROFILE_DIGEST = "profile_digest"
        private const val SCHEMA_VERSION = 1
    }
}
