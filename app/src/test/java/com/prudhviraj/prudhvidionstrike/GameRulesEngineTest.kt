package com.prudhviraj.prudhvidionstrike

import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.data.LocalLanMultiplayerEngine
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.ItemRarity
import com.prudhviraj.prudhvidionstrike.model.PendingSyncRecord
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesEngineTest {

    @Test
    fun dionsScoring_matchesExactOutlineFormula() {
        assertEquals(0, GameRulesEngine.calculateDions(0, 0, 0))
        assertEquals(10, GameRulesEngine.calculateDions(1, 0, 0))
        assertEquals(5, GameRulesEngine.calculateDions(0, 1, 0))
        assertEquals(0, GameRulesEngine.calculateDions(0, 0, 5))
        assertEquals(80, GameRulesEngine.calculateDions(kills = 6, knocks = 4, selfOrHazardCount = 3))
        // Negative inputs must clamp safely to 0
        assertEquals(0, GameRulesEngine.calculateDions(-5, -2, -1))
    }

    @Test
    fun knockdownAndTeammateFinish_originalKnockerKeepsFive() {
        assertEquals(5, GameRulesEngine.evaluateKnockdown("player", "enemy_1", isHazard = false))
        assertEquals(0, GameRulesEngine.evaluateKnockdown("player", "player", isHazard = false))
        assertEquals(0, GameRulesEngine.evaluateKnockdown("player", "enemy_1", isHazard = true))

        val tmCredit = GameRulesEngine.evaluateElimination(
            originalKnockerId = "player",
            finisherId = "ally_0",
            targetId = "enemy_1",
            isHazard = false
        )
        assertEquals(5, tmCredit.knockerDions)
        assertEquals(10, tmCredit.finisherDions)

        val selfCredit = GameRulesEngine.evaluateElimination(
            originalKnockerId = "player",
            finisherId = "player",
            targetId = "player",
            isHazard = false
        )
        assertEquals(0, selfCredit.knockerDions)
        assertEquals(0, selfCredit.finisherDions)

        val hazardCredit = GameRulesEngine.evaluateElimination(
            originalKnockerId = "player",
            finisherId = "player",
            targetId = "enemy_1",
            isHazard = true
        )
        assertEquals(0, hazardCredit.knockerDions)
        assertEquals(0, hazardCredit.finisherDions)
    }

    @Test
    fun provisionalDiamondCap_enforcesMaximumOf500() {
        val within = GameRulesEngine.addProvisionalDiamonds(currentProvisional = 100, grant = 50)
        assertEquals(150, within.newProvisional)
        assertEquals(50, within.credited)
        assertFalse(within.capHit)

        val capped = GameRulesEngine.addProvisionalDiamonds(currentProvisional = 480, grant = 50)
        assertEquals(500, capped.newProvisional)
        assertEquals(20, capped.credited)
        assertTrue(capped.capHit)

        val alreadyFull = GameRulesEngine.addProvisionalDiamonds(currentProvisional = 500, grant = 30)
        assertEquals(500, alreadyFull.newProvisional)
        assertEquals(0, alreadyFull.credited)
        assertTrue(alreadyFull.capHit)
    }

    @Test
    fun syncReconciliation_deduplicatesAndRejectsTamperedRecords() {
        val validChecksum = GameRulesEngine.computeRecordChecksum(
            eventId = "evt_1",
            matchId = "m_1",
            timestampMs = 1000L,
            kills = 2,
            knocks = 1,
            dions = 25,
            goldDelta = 150,
            provisionalDiamondsDelta = 20
        )
        val valid = PendingSyncRecord(
            eventId = "evt_1",
            matchId = "m_1",
            timestampMs = 1000L,
            kills = 2,
            knocks = 1,
            dions = 25,
            goldDelta = 150,
            provisionalDiamondsDelta = 20,
            checksum = validChecksum
        )
        val duplicate = valid.copy()
        val tampered = PendingSyncRecord(
            eventId = "evt_bad",
            matchId = "m_2",
            timestampMs = 2000L,
            kills = 1,
            knocks = 0,
            dions = 999, // tampered!
            goldDelta = 50,
            provisionalDiamondsDelta = 40,
            checksum = "deadbeef"
        )

        val profile = PlayerProfile(
            verifiedDiamonds = 100,
            provisionalDiamonds = 20,
            pendingSyncRecords = listOf(valid, duplicate, tampered),
            syncStatus = SyncStatus.PENDING
        )

        val res = GameRulesEngine.reconcileSyncQueue(profile, nowMs = 5000L)
        assertEquals(1, res.syncedRecordCount)
        assertEquals(1, res.skippedDuplicateCount)
        assertEquals(1, res.rejectedTamperedCount)
        assertEquals(20, res.verifiedDiamondsPromoted)
        assertEquals(120, res.profile.verifiedDiamonds)
        assertEquals(0, res.profile.provisionalDiamonds)
        assertEquals(SyncStatus.SYNCED, res.profile.syncStatus)
        assertFalse(res.profile.integrityOk)
        assertTrue(res.profile.pendingSyncRecords.isEmpty())
    }

    @Test
    fun honorScore_penalizesEarlyExitAndRestrictsBattleRoyale() {
        val (afterExit, deltaExit) = GameRulesEngine.applyHonorChange(74, GameMode.BATTLE_ROYALE_SOLO, earlyExit = true)
        assertEquals(66, afterExit)
        assertEquals(-8, deltaExit)
        assertFalse(GameRulesEngine.isModeEligible(GameMode.BATTLE_ROYALE_SOLO, afterExit))
        assertTrue(GameRulesEngine.isModeEligible(GameMode.CLASH_SQUAD, afterExit))
        assertTrue(GameRulesEngine.isModeEligible(GameMode.LOCAL_2P_DUEL, afterExit))

        val (trainingHonor, trainingDelta) = GameRulesEngine.applyHonorChange(66, GameMode.TRAINING_GROUNDS, earlyExit = true)
        assertEquals(66, trainingHonor)
        assertEquals(0, trainingDelta)

        val (afterClean, cleanDelta) = GameRulesEngine.applyHonorChange(99, GameMode.CLASH_SQUAD, earlyExit = false)
        assertEquals(100, afterClean)
        assertEquals(1, cleanDelta)
    }

    @Test
    fun luckRoyale_hardPityGuaranteesEpicOrFestival() {
        val profile = PlayerProfile(luckRoyaleVouchers = 1, luckRoyalePity = 9)
        val outcome = GameRulesEngine.rollLuckRoyale(profile, useVoucher = true, rollValue0To99 = 0)
        assertNotNull(outcome)
        assertTrue(
            outcome!!.prize.rarity == ItemRarity.FESTIVAL || outcome.prize.rarity == ItemRarity.EPIC
        )
        assertEquals(0, outcome.nextPity)

        val brokeProfile = PlayerProfile(luckRoyaleVouchers = 0, verifiedDiamonds = 10, provisionalDiamonds = 0)
        assertNull(GameRulesEngine.rollLuckRoyale(brokeProfile, useVoucher = true, rollValue0To99 = 10))
        assertNull(GameRulesEngine.rollLuckRoyale(brokeProfile, useVoucher = false, rollValue0To99 = 10))
    }

    @Test
    fun spendDiamonds_prefersVerifiedFirstAndPreventsNegative() {
        val res = GameRulesEngine.spendDiamonds(verifiedDiamonds = 30, provisionalDiamonds = 40, cost = 50)
        assertNotNull(res)
        assertEquals(0, res!!.first)
        assertEquals(20, res.second)

        assertNull(GameRulesEngine.spendDiamonds(verifiedDiamonds = 10, provisionalDiamonds = 10, cost = 25))
        assertNull(GameRulesEngine.spendDiamonds(verifiedDiamonds = 10, provisionalDiamonds = 10, cost = -5))
    }

    @Test
    fun computeMatchRewards_integratesScoringMissionsAndOfflineQueue() {
        val start = PlayerProfile(
            goldCoins = 100,
            verifiedDiamonds = 50,
            provisionalDiamonds = 0,
            honorScore = 96
        )
        val (updated, result) = GameRulesEngine.computeMatchRewards(
            profile = start,
            matchId = "m_test",
            mode = GameMode.BATTLE_ROYALE_SQUAD_BOT,
            durationSec = 120,
            placement = 1,
            totalParticipants = 20,
            kills = 4,
            knocks = 3,
            teammateFinishesOnMyKnocks = 1,
            selfOrHazards = 2,
            earlyExit = false,
            nowMs = 123456L
        )
        assertEquals(55, result.dionsEarned) // 4*10 + 3*5 + 2*0
        assertEquals(55, updated.totalDions)
        assertEquals(1, updated.booyahs)
        assertEquals(98, updated.honorScore)
        assertEquals(SyncStatus.OFFLINE, result.syncState)
        assertEquals(1, updated.pendingSyncRecords.size)
        assertTrue(updated.goldCoins > 100)
        assertTrue(updated.provisionalDiamonds > 0)
    }

    @Test
    fun lanIpGuard_allowsOnlyPrivateOfflineAddresses() {
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("192.168.43.1"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("192.168.1.12"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("10.0.0.5"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("172.16.0.9"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("127.0.0.1"))

        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("8.8.8.8"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("1.1.1.1"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("172.32.0.1"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("not-an-ip"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("999.168.1.1"))
    }
}
