package com.prudhviraj.prudhvidionstrike

import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.data.LanRoomConfig
import com.prudhviraj.prudhvidionstrike.data.LanTeamMode
import com.prudhviraj.prudhvidionstrike.model.AppDestination
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.state.GameController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiplayerWithBotsTest {

    @Test
    fun multiplayerModesIncludeBothHumanAndBotCounts() {
        val mpBots = GameMode.MULTIPLAYER_WITH_BOTS
        assertTrue(mpBots.isLocalMultiplayer)
        assertTrue(mpBots.enemyBots >= 4)
        assertTrue(mpBots.allyBots >= 1)
        assertEquals("MULTIPLAYER", mpBots.category)

        val lanMode = GameMode.LAN_HOTSPOT_VERSUS
        assertTrue(lanMode.isLocalMultiplayer)
        assertTrue(lanMode.enemyBots >= 4)
        assertTrue(lanMode.allyBots >= 1)
        assertEquals("MULTIPLAYER", lanMode.category)
    }

    @Test
    fun multiplayerScoringPreservesDionRulesForKillsKnocksTeammateFinishAndHazards() {
        val profile = PlayerProfile(totalDions = 0, goldCoins = 0, verifiedDiamonds = 0, provisionalDiamonds = 0)
        val (updated, result) = GameRulesEngine.computeMatchRewards(
            profile = profile,
            matchId = "mp_bots_1",
            mode = GameMode.MULTIPLAYER_WITH_BOTS,
            durationSec = 95,
            placement = 1,
            totalParticipants = 10,
            kills = 3, // +30
            knocks = 2, // +10 (including teammate-finished knock kept at +5!)
            teammateFinishesOnMyKnocks = 1,
            selfOrHazards = 2, // 0
            earlyExit = false,
            nowMs = 1_000L
        )
        assertEquals(40, result.dionsEarned)
        assertEquals(40, updated.totalDions)
        assertEquals(1, result.teammateFinishesOnMyKnocks)
        assertEquals(2, result.selfOrHazards)
        assertEquals(10, result.totalParticipants)
        assertTrue(result.goldEarned > 0)
        assertTrue(result.provisionalDiamondsCredited > 0)
    }

    @Test
    fun gameControllerRoutesMultiplayerWithBotsAndLanBackfillCleanly() {
        val controller = GameController(persistenceStore = null)
        try {
            controller.startMatch(GameMode.MULTIPLAYER_WITH_BOTS)
            assertEquals(AppDestination.LOCAL_2P_MATCH, controller.uiState.value.destination)
            assertEquals(GameMode.MULTIPLAYER_WITH_BOTS, controller.uiState.value.profile.selectedMode)

            controller.completeMatch(
                mode = GameMode.MULTIPLAYER_WITH_BOTS,
                durationSec = 60,
                placement = 1,
                totalParticipants = 10,
                kills = 2,
                knocks = 1,
                teammateFinishesOnMyKnocks = 1,
                selfOrHazards = 0,
                earlyExit = false
            )
            assertEquals(AppDestination.POST_MATCH, controller.uiState.value.destination)
            assertNotNull(controller.uiState.value.lastMatchResult)
            assertEquals(25, controller.uiState.value.lastMatchResult!!.dionsEarned)
            assertEquals(GameMode.MULTIPLAYER_WITH_BOTS, controller.uiState.value.lastMatchResult!!.mode)

            // LAN lobby routing & bot backfill launch
            controller.startMatch(GameMode.LAN_HOTSPOT_VERSUS)
            assertEquals(AppDestination.LAN_LOBBY, controller.uiState.value.destination)
            assertFalse(controller.lanEngine.status.value.matchStarted)

            controller.lanEngine.updateRoomConfig(
                LanRoomConfig(enemyBotCount = 6, allyBotCount = 2, botBackfillEnabled = true, teamMode = LanTeamMode.COOP_WITH_BOTS)
            )
            controller.startLanMatch(withBotBackfillOnly = true)
            assertEquals(AppDestination.IN_MATCH, controller.uiState.value.destination)
            assertEquals(GameMode.LAN_HOTSPOT_VERSUS, controller.uiState.value.profile.selectedMode)
            assertFalse(controller.lanEngine.status.value.matchStarted)
        } finally {
            controller.release()
        }
    }

    @Test
    fun offlineModesRemainIntactAndEligible() {
        val offlineModes = listOf(
            GameMode.BATTLE_ROYALE_SOLO,
            GameMode.BATTLE_ROYALE_DUO_BOT,
            GameMode.BATTLE_ROYALE_SQUAD_BOT,
            GameMode.CLASH_SQUAD,
            GameMode.LONE_WOLF,
            GameMode.CUSTOM_CRAFTLAND,
            GameMode.TRAINING_GROUNDS,
            GameMode.LOCAL_2P_DUEL,
            GameMode.MULTIPLAYER_WITH_BOTS,
            GameMode.LAN_HOTSPOT_VERSUS
        )
        assertEquals(GameMode.entries.size, offlineModes.size)
        offlineModes.forEach { mode ->
            assertTrue("Expected $mode to be eligible at honor 100", GameRulesEngine.isModeEligible(mode, 100))
        }
    }
}
