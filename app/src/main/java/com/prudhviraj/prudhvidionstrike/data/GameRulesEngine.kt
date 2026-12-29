package com.prudhviraj.prudhvidionstrike.data

import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.ItemRarity
import com.prudhviraj.prudhvidionstrike.model.LuckRoyalePrize
import com.prudhviraj.prudhvidionstrike.model.MatchResult
import com.prudhviraj.prudhvidionstrike.model.MissionKind
import com.prudhviraj.prudhvidionstrike.model.PendingSyncRecord
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import kotlin.math.abs

data class EliminationCredit(
    val knockerDions: Int,
    val finisherDions: Int,
    val reason: String
)

data class ProvisionalDiamondResult(
    val newProvisional: Int,
    val credited: Int,
    val capHit: Boolean
)

data class LevelProgressResult(
    val newLevel: Int,
    val newXp: Int,
    val leveledUp: Boolean
)

data class SyncReconciliationResult(
    val profile: PlayerProfile,
    val syncedRecordCount: Int,
    val skippedDuplicateCount: Int,
    val rejectedTamperedCount: Int,
    val verifiedDiamondsPromoted: Int
)

data class LuckRoyaleOutcome(
    val prize: LuckRoyalePrize,
    val nextPity: Int,
    val convertedToGold: Int,
    val usedVoucher: Boolean
)

object GameRulesEngine {
    const val DIONS_PER_KILL: Int = 10
    const val DIONS_PER_KNOCK: Int = 5
    const val DIONS_SELF_OR_HAZARD: Int = 0
    const val PROVISIONAL_DIAMOND_CAP: Int = 500
    const val LUCK_ROYALE_HARD_PITY: Int = 10
    const val LUCK_ROYALE_DIAMOND_COST: Int = 35
    const val SEASON_PASS_DIAMOND_COST: Int = 180
    const val HONOR_MIN: Int = 0
    const val HONOR_MAX: Int = 100
    const val HONOR_EARLY_EXIT_PENALTY: Int = 8
    const val HONOR_CLEAN_MATCH_GAIN: Int = 2
    const val MIN_HONOR_FOR_RANKED_MODES: Int = 70
    const val DUPLICATE_SKIN_GOLD_COMPENSATION: Int = 180

    fun calculateDions(kills: Int, knocks: Int, selfOrHazardCount: Int = 0): Int {
        val safeKills = kills.coerceAtLeast(0)
        val safeKnocks = knocks.coerceAtLeast(0)
        val safeSelf = selfOrHazardCount.coerceAtLeast(0)
        return (safeKills * DIONS_PER_KILL) +
            (safeKnocks * DIONS_PER_KNOCK) +
            (safeSelf * DIONS_SELF_OR_HAZARD)
    }

    /**
     * Exact rule from outline:
     * - Full Elimination (Kill): +10 Dions per confirmed kill.
     * - Knockdown: +5 Dions per knockdown; original knocker keeps +5 Dions if a teammate/finisher completes the elimination.
     * - Self-Knock / Hazards: 0 Dions and no bonus triggers.
     */
    fun evaluateKnockdown(actorId: String, targetId: String, isHazard: Boolean): Int {
        if (isHazard || actorId == targetId || actorId.isBlank()) {
            return DIONS_SELF_OR_HAZARD
        }
        return DIONS_PER_KNOCK
    }

    fun evaluateElimination(
        originalKnockerId: String?,
        finisherId: String,
        targetId: String,
        isHazard: Boolean
    ): EliminationCredit {
        if (isHazard || finisherId == targetId || finisherId.isBlank()) {
            return EliminationCredit(
                knockerDions = DIONS_SELF_OR_HAZARD,
                finisherDions = DIONS_SELF_OR_HAZARD,
                reason = "Self-Knock / Hazard (0 Dions)"
            )
        }
        return if (originalKnockerId != null && originalKnockerId != finisherId) {
            EliminationCredit(
                knockerDions = DIONS_PER_KNOCK,
                finisherDions = DIONS_PER_KILL,
                reason = "Teammate finished (+5 kept by knocker, +10 kill)"
            )
        } else {
            EliminationCredit(
                knockerDions = if (originalKnockerId == finisherId) DIONS_PER_KNOCK else 0,
                finisherDions = DIONS_PER_KILL,
                reason = "Confirmed elimination (+10 Dions)"
            )
        }
    }

    fun addProvisionalDiamonds(
        currentProvisional: Int,
        grant: Int,
        cap: Int = PROVISIONAL_DIAMOND_CAP
    ): ProvisionalDiamondResult {
        val safeCurrent = currentProvisional.coerceIn(0, cap)
        val safeGrant = grant.coerceAtLeast(0)
        val availableSpace = (cap - safeCurrent).coerceAtLeast(0)
        val credited = safeGrant.coerceAtMost(availableSpace)
        return ProvisionalDiamondResult(
            newProvisional = safeCurrent + credited,
            credited = credited,
            capHit = safeGrant > availableSpace
        )
    }

    fun computeRecordChecksum(
        eventId: String,
        matchId: String,
        timestampMs: Long,
        kills: Int,
        knocks: Int,
        dions: Int,
        goldDelta: Int,
        provisionalDiamondsDelta: Int
    ): String {
        val payload = "$eventId|$matchId|$timestampMs|$kills|$knocks|$dions|$goldDelta|$provisionalDiamondsDelta|PDS_V1"
        var hash = -0x340d631b7bdddcdbL
        for (ch in payload) {
            hash = hash xor ch.code.toLong()
            hash *= 0x100000001b3L
        }
        return abs(hash).toString(16)
    }

    fun isRecordValid(record: PendingSyncRecord): Boolean {
        val expectedDions = calculateDions(record.kills, record.knocks)
        if (record.dions != expectedDions) return false
        if (record.kills < 0 || record.knocks < 0 || record.goldDelta < 0 || record.provisionalDiamondsDelta < 0) {
            return false
        }
        if (record.provisionalDiamondsDelta > PROVISIONAL_DIAMOND_CAP) return false
        val expectedChecksum = computeRecordChecksum(
            eventId = record.eventId,
            matchId = record.matchId,
            timestampMs = record.timestampMs,
            kills = record.kills,
            knocks = record.knocks,
            dions = record.dions,
            goldDelta = record.goldDelta,
            provisionalDiamondsDelta = record.provisionalDiamondsDelta
        )
        return record.checksum == expectedChecksum
    }

    fun reconcileSyncQueue(profile: PlayerProfile, nowMs: Long): SyncReconciliationResult {
        val seenIds = profile.processedEventIds.toMutableSet()
        var syncedCount = 0
        var duplicateCount = 0
        var rejectedCount = 0
        var diamondsToPromote = 0

        for (record in profile.pendingSyncRecords) {
            if (!seenIds.add(record.eventId)) {
                duplicateCount++
                continue
            }
            if (!isRecordValid(record)) {
                rejectedCount++
                continue
            }
            syncedCount++
            diamondsToPromote += record.provisionalDiamondsDelta
        }

        val promoted = diamondsToPromote.coerceAtMost(profile.provisionalDiamonds)
        val remainingProvisional = (profile.provisionalDiamonds - promoted).coerceAtLeast(0)
        val nextVerified = profile.verifiedDiamonds + promoted

        // Retain bounded processed ID history (last 200) to prevent unbounded memory growth.
        val trimmedProcessed = if (seenIds.size > 200) {
            seenIds.toList().takeLast(200).toSet()
        } else {
            seenIds
        }

        val nextProfile = profile.copy(
            verifiedDiamonds = nextVerified,
            provisionalDiamonds = remainingProvisional,
            pendingSyncRecords = emptyList(),
            processedEventIds = trimmedProcessed,
            syncStatus = SyncStatus.SYNCED,
            lastSyncMs = nowMs,
            integrityOk = rejectedCount == 0,
            lastIntegrityMessage = if (rejectedCount == 0) {
                if (syncedCount > 0) "Verified $syncedCount record(s) · Zero tampering"
                else "All local rewards already verified"
            } else {
                "Rejected $rejectedCount invalid record(s) during sync"
            }
        )

        return SyncReconciliationResult(
            profile = nextProfile,
            syncedRecordCount = syncedCount,
            skippedDuplicateCount = duplicateCount,
            rejectedTamperedCount = rejectedCount,
            verifiedDiamondsPromoted = promoted
        )
    }

    fun applyHonorChange(
        currentHonor: Int,
        mode: GameMode,
        earlyExit: Boolean
    ): Pair<Int, Int> {
        val safeCurrent = currentHonor.coerceIn(HONOR_MIN, HONOR_MAX)
        if (mode.isTraining) {
            return safeCurrent to 0
        }
        val delta = if (earlyExit) -HONOR_EARLY_EXIT_PENALTY else HONOR_CLEAN_MATCH_GAIN
        val updated = (safeCurrent + delta).coerceIn(HONOR_MIN, HONOR_MAX)
        return updated to (updated - safeCurrent)
    }

    fun isModeEligible(mode: GameMode, honorScore: Int): Boolean {
        if (!mode.requiresHighHonor) return true
        return honorScore >= MIN_HONOR_FOR_RANKED_MODES
    }

    fun addXpAndLevelUp(level: Int, xp: Int, xpGain: Int): LevelProgressResult {
        var curLevel = level.coerceAtLeast(1)
        var curXp = xp.coerceAtLeast(0) + xpGain.coerceAtLeast(0)
        var leveled = false
        while (true) {
            val needed = 200 + (curLevel - 1) * 75
            if (curXp >= needed && curLevel < 100) {
                curXp -= needed
                curLevel++
                leveled = true
            } else {
                break
            }
        }
        return LevelProgressResult(curLevel, curXp, leveled)
    }

    fun computeMatchRewards(
        profile: PlayerProfile,
        matchId: String,
        mode: GameMode,
        durationSec: Int,
        placement: Int,
        totalParticipants: Int,
        kills: Int,
        knocks: Int,
        teammateFinishesOnMyKnocks: Int,
        selfOrHazards: Int,
        earlyExit: Boolean,
        nowMs: Long
    ): Pair<PlayerProfile, MatchResult> {
        val safeKills = kills.coerceAtLeast(0)
        val safeKnocks = knocks.coerceAtLeast(0)
        val safeSelf = selfOrHazards.coerceAtLeast(0)
        val safeDuration = durationSec.coerceAtLeast(1)
        val safePlacement = placement.coerceIn(1, totalParticipants.coerceAtLeast(1))

        val dionsEarned = calculateDions(safeKills, safeKnocks, safeSelf)

        val winBonusGold = if (safePlacement == 1 && !earlyExit && !mode.isTraining) 90 else 0
        val goldEarned = if (earlyExit && !mode.isTraining) {
            (safeKills * 8 + safeKnocks * 4).coerceAtLeast(0)
        } else {
            mode.baseGoldReward + safeKills * 22 + safeKnocks * 10 + winBonusGold
        }

        val rawDiamondGrant = if (earlyExit || mode.isTraining) {
            0
        } else {
            mode.baseDiamondGrant + (if (safePlacement == 1) 12 else 0) + (safeKills / 3) * 4
        }

        val provResult = addProvisionalDiamonds(
            currentProvisional = profile.provisionalDiamonds,
            grant = rawDiamondGrant
        )

        val xpEarned = if (earlyExit && !mode.isTraining) {
            15
        } else {
            45 + dionsEarned * 2 + (if (safePlacement == 1) 40 else 0)
        }

        val levelRes = addXpAndLevelUp(profile.level, profile.xp, xpEarned)
        val (newHonor, honorDelta) = applyHonorChange(profile.honorScore, mode, earlyExit)

        val updatedMissions = profile.missionProgress.toMutableMap()
        if (!mode.isTraining && !earlyExit) {
            GameCatalog.localMissions.forEach { mission ->
                val inc = when (mission.kind) {
                    MissionKind.MATCHES_PLAYED -> 1
                    MissionKind.KILLS -> safeKills
                    MissionKind.KNOCKS -> safeKnocks
                    MissionKind.DIONS_EARNED -> dionsEarned
                }
                val prev = updatedMissions[mission.id] ?: 0
                updatedMissions[mission.id] = (prev + inc).coerceAtMost(mission.target * 2)
            }
        }

        val eventId = "evt_${matchId}_$nowMs"
        val record = PendingSyncRecord(
            eventId = eventId,
            matchId = matchId,
            timestampMs = nowMs,
            kills = safeKills,
            knocks = safeKnocks,
            dions = dionsEarned,
            goldDelta = goldEarned,
            provisionalDiamondsDelta = provResult.credited,
            checksum = computeRecordChecksum(
                eventId = eventId,
                matchId = matchId,
                timestampMs = nowMs,
                kills = safeKills,
                knocks = safeKnocks,
                dions = dionsEarned,
                goldDelta = goldEarned,
                provisionalDiamondsDelta = provResult.credited
            )
        )

        val nextSyncStatus = if (profile.settings.offlineSimulationMode) {
            SyncStatus.OFFLINE
        } else {
            SyncStatus.PENDING
        }

        var nextProfile = profile.copy(
            level = levelRes.newLevel,
            xp = levelRes.newXp,
            totalDions = profile.totalDions + dionsEarned,
            goldCoins = profile.goldCoins + goldEarned,
            provisionalDiamonds = provResult.newProvisional,
            honorScore = newHonor,
            matchesPlayed = profile.matchesPlayed + 1,
            totalKills = profile.totalKills + safeKills,
            totalKnocks = profile.totalKnocks + safeKnocks,
            booyahs = profile.booyahs + (if (safePlacement == 1 && !earlyExit && !mode.isTraining) 1 else 0),
            missionProgress = updatedMissions,
            pendingSyncRecords = (profile.pendingSyncRecords + record).takeLast(50),
            syncStatus = nextSyncStatus
        )

        if (!profile.settings.offlineSimulationMode && profile.settings.autoSyncOnMatchEnd) {
            nextProfile = reconcileSyncQueue(nextProfile, nowMs).profile
        }

        val result = MatchResult(
            matchId = matchId,
            mode = mode,
            durationSec = safeDuration,
            placement = safePlacement,
            totalParticipants = totalParticipants.coerceAtLeast(1),
            kills = safeKills,
            knocks = safeKnocks,
            teammateFinishesOnMyKnocks = teammateFinishesOnMyKnocks.coerceAtLeast(0),
            selfOrHazards = safeSelf,
            dionsEarned = dionsEarned,
            goldEarned = goldEarned,
            provisionalDiamondsRequested = rawDiamondGrant,
            provisionalDiamondsCredited = provResult.credited,
            diamondCapHit = provResult.capHit,
            xpEarned = xpEarned,
            honorDelta = honorDelta,
            earlyExit = earlyExit,
            syncState = nextProfile.syncStatus
        )
        return nextProfile to result
    }

    fun weaponUpgradeCost(weaponId: String, currentLevel: Int): Int {
        val spec = GameCatalog.weaponById(weaponId)
        val safeLevel = currentLevel.coerceIn(1, 10)
        return spec.upgradeGoldBase + (safeLevel - 1) * 90
    }

    fun rollLuckRoyale(
        profile: PlayerProfile,
        useVoucher: Boolean,
        rollValue0To99: Int
    ): LuckRoyaleOutcome? {
        if (useVoucher && profile.luckRoyaleVouchers <= 0) return null
        if (!useVoucher && profile.totalDiamondsDisplay < LUCK_ROYALE_DIAMOND_COST) return null

        val nextPityCandidate = profile.luckRoyalePity + 1
        val isHardPity = nextPityCandidate >= LUCK_ROYALE_HARD_PITY
        val normalizedRoll = ((rollValue0To99 % 100) + 100) % 100

        val pool = GameCatalog.luckRoyalePool
        val prize = if (isHardPity) {
            val highTier = pool.filter {
                it.rarity == ItemRarity.FESTIVAL || it.rarity == ItemRarity.EPIC
            }
            highTier[normalizedRoll % highTier.size]
        } else {
            when {
                normalizedRoll < 32 -> pool[0] // 200 gold
                normalizedRoll < 56 -> pool[1] // 350 gold
                normalizedRoll < 74 -> pool[2] // 1 voucher
                normalizedRoll < 86 -> pool[3] // 25 diamonds
                normalizedRoll < 91 -> pool[4] // M1887
                normalizedRoll < 95 -> pool[5] // AK47 Diya
                normalizedRoll < 98 -> pool[6] // Glacier Phantom
                else -> pool[7] // Neon Ronin
            }
        }

        val isHighTier = prize.rarity == ItemRarity.FESTIVAL || prize.rarity == ItemRarity.EPIC
        val alreadyOwned = prize.unlockItemId != null && prize.unlockItemId in profile.ownedItemIds
        return LuckRoyaleOutcome(
            prize = prize,
            nextPity = if (isHighTier) 0 else nextPityCandidate,
            convertedToGold = if (alreadyOwned) DUPLICATE_SKIN_GOLD_COMPENSATION else 0,
            usedVoucher = useVoucher
        )
    }

    fun spendDiamonds(
        verifiedDiamonds: Int,
        provisionalDiamonds: Int,
        cost: Int
    ): Pair<Int, Int>? {
        if (cost < 0) return null
        val total = verifiedDiamonds.coerceAtLeast(0) + provisionalDiamonds.coerceAtLeast(0)
        if (total < cost) return null
        // Prefer spending verified diamonds first to keep provisional buffer clean.
        val fromVerified = cost.coerceAtMost(verifiedDiamonds.coerceAtLeast(0))
        val remainingCost = cost - fromVerified
        val fromProvisional = remainingCost.coerceAtMost(provisionalDiamonds.coerceAtLeast(0))
        return (verifiedDiamonds - fromVerified).coerceAtLeast(0) to
            (provisionalDiamonds - fromProvisional).coerceAtLeast(0)
    }

    fun computeProfileDigest(profile: PlayerProfile): String {
        val raw = "${profile.level}|${profile.totalDions}|${profile.goldCoins}|${profile.verifiedDiamonds}|${profile.provisionalDiamonds}|${profile.honorScore}|${profile.matchesPlayed}|PDS_PROFILE_V1"
        var hash = -0x340d631b7bdddcdbL
        for (ch in raw) {
            hash = hash xor ch.code.toLong()
            hash *= 0x100000001b3L
        }
        return abs(hash).toString(16)
    }
}
