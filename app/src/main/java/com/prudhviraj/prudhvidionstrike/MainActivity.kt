package com.prudhviraj.prudhvidionstrike

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.prudhviraj.prudhvidionstrike.data.AntiCrashGuard
import com.prudhviraj.prudhvidionstrike.model.AppDestination
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.MatchResult
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import com.prudhviraj.prudhvidionstrike.state.GameController
import com.prudhviraj.prudhvidionstrike.ui.components.BannerToastOverlay
import com.prudhviraj.prudhvidionstrike.ui.components.TutorialOverlay
import com.prudhviraj.prudhvidionstrike.ui.screens.LanLobbyScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.LoadoutArmoryScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.LobbyScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.LocalTwoPlayerDuelScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.MatchArenaScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.ModeSelectorScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.PostMatchSummaryScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.RulesAndFairPlayScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.SettingsScreen
import com.prudhviraj.prudhvidionstrike.ui.screens.StoreLuckRoyaleScreen
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette
import com.prudhviraj.prudhvidionstrike.ui.theme.PrudhviDionStrikeTheme

class MainActivity : ComponentActivity() {
    private var controller: GameController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AntiCrashGuard.install(applicationContext)
        enableEdgeToEdge()
        configureImmersiveLandscape()

        controller = AntiCrashGuard.safeRun("MainActivity.onCreate", null) {
            GameController(applicationContext)
        }

        setContent {
            val activeController = controller
            if (activeController != null) {
                PrudhviDionStrikeApp(controller = activeController)
            } else {
                SafeRecoveryScreen(onRetry = {
                    AntiCrashGuard.safeLaunch("MainActivity.retry") {
                        recreate()
                    }
                })
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            configureImmersiveLandscape()
        }
    }

    private fun configureImmersiveLandscape() {
        AntiCrashGuard.safeLaunch("configureImmersiveLandscape") {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        AntiCrashGuard.safeLaunch("MainActivity.onDestroy") {
            controller?.release()
        }
    }
}

@Composable
private fun SafeRecoveryScreen(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0F16))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "PRUDHVI DION STRIKE",
            color = Color(0xFFFF8F00),
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Anti-Crash Shield recovered a startup issue safely.",
            color = Color.White,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("RELAUNCH SAFELY", fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun PrudhviDionStrikeApp(controller: GameController) {
    val state by controller.uiState.collectAsState()
    val profile = state.profile
    val lifecycleOwner = LocalLifecycleOwner.current
    var storeInitialTab by remember { mutableIntStateOf(0) }

    // Sync offline procedural music loop with active season, mode, and settings
    LaunchedEffect(
        profile.settings.musicEnabled,
        profile.settings.musicVolume,
        profile.activeSeason,
        state.destination
    ) {
        AntiCrashGuard.safeLaunch("syncMusic") {
            controller.syncMusic()
        }
    }

    // Pause background music cleanly when app moves to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            AntiCrashGuard.safeLaunch("lifecycle_$event") {
                when (event) {
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> controller.audio.stopMusicLoop()
                    Lifecycle.Event.ON_RESUME -> controller.syncMusic()
                    else -> Unit
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(
        enabled = state.showStartupTutorial || (
            state.destination != AppDestination.LOBBY &&
                state.destination != AppDestination.IN_MATCH &&
                state.destination != AppDestination.LOCAL_2P_MATCH
            )
    ) {
        if (state.showStartupTutorial) {
            controller.dismissTutorial()
        } else {
            controller.navigateBack()
        }
    }

    PrudhviDionStrikeTheme(season = profile.activeSeason) {
        val palette = LocalSeasonPalette.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.bgDeep)
                .safeDrawingPadding()
        ) {
            when (state.destination) {
                AppDestination.LOBBY -> LobbyScreen(
                    profile = profile,
                    emoteCount = state.emoteTriggerCount,
                    onEmoteClick = controller::triggerEmote,
                    onSyncClick = controller::runManualSync,
                    onMusicToggle = controller::toggleMusicQuick,
                    onSettingsClick = { controller.navigate(AppDestination.SETTINGS) },
                    onModesClick = { controller.navigate(AppDestination.MODES) },
                    onLoadoutClick = { controller.navigate(AppDestination.LOADOUT) },
                    onStoreClick = {
                        storeInitialTab = 0
                        controller.navigate(AppDestination.STORE)
                    },
                    onLuckRoyaleClick = {
                        storeInitialTab = 1
                        controller.navigate(AppDestination.STORE)
                    },
                    onRulesClick = { controller.navigate(AppDestination.RULES) },
                    onSeasonSelect = controller::selectSeason,
                    onClaimMission = controller::claimMission,
                    onStartMatch = { controller.startMatch() },
                    onTutorialClick = controller::openTutorial
                )

                AppDestination.MODES -> ModeSelectorScreen(
                    profile = profile,
                    onSelectMode = controller::selectMode,
                    onStartMode = { mode -> controller.startMatch(mode) },
                    onBack = { controller.navigate(AppDestination.LOBBY) }
                )

                AppDestination.LOADOUT -> LoadoutArmoryScreen(
                    profile = profile,
                    lastCrateRewardText = state.lastCrateRewardText,
                    onClearCrateReward = controller::clearCrateReward,
                    onSelectPreset = controller::selectPreset,
                    onEquipOutfit = controller::equipOutfit,
                    onEquipWeapon = controller::equipWeapon,
                    onUpgradeWeapon = controller::upgradeWeapon,
                    onEquipSkill = controller::equipSkill,
                    onEquipPet = controller::equipPet,
                    onOpenCrate = controller::openSupplyCrate,
                    onGoToStore = {
                        storeInitialTab = 0
                        controller.navigate(AppDestination.STORE)
                    },
                    onBack = { controller.navigate(AppDestination.LOBBY) }
                )

                AppDestination.STORE -> StoreLuckRoyaleScreen(
                    profile = profile,
                    initialTab = storeInitialTab,
                    lastRoyalePrize = state.lastRoyalePrize,
                    onClearRoyalePrize = controller::clearRoyalePrize,
                    onPurchaseOffer = controller::purchaseOffer,
                    onSpinRoyale = controller::spinLuckRoyale,
                    onBuySeasonPass = controller::purchaseSeasonPass,
                    onClaimPassTier = controller::claimPassTier,
                    onBack = { controller.navigate(AppDestination.LOBBY) }
                )

                AppDestination.SETTINGS -> SettingsScreen(
                    profile = profile,
                    onUpdateSettings = controller::updateSettings,
                    onUpdateHudControl = controller::updateHudControl,
                    onResetHud = controller::resetCustomHud,
                    onSelectSeason = controller::selectSeason,
                    onToggleOffline = controller::toggleOfflineSimulation,
                    onRunSync = controller::runManualSync,
                    onResetAllData = controller::resetAllLocalData,
                    onOpenTutorial = controller::openTutorial,
                    onBack = { controller.navigate(AppDestination.LOBBY) }
                )

                AppDestination.RULES -> RulesAndFairPlayScreen(
                    profile = profile,
                    onBack = { controller.navigateBack() }
                )

                AppDestination.LAN_LOBBY -> LanLobbyScreen(
                    profile = profile,
                    lanEngine = controller.lanEngine,
                    onStartLanMatch = { controller.startLanMatch(withBotBackfillOnly = false) },
                    onStartLanMatchWithBackfill = { controller.startLanMatch(withBotBackfillOnly = true) },
                    onPlaySameDevice2PWithBots = { controller.startMatch(GameMode.MULTIPLAYER_WITH_BOTS) },
                    onPlaySameDevice2P = { controller.startMatch(GameMode.LOCAL_2P_DUEL) },
                    onBack = { controller.navigate(AppDestination.MODES) }
                )

                AppDestination.IN_MATCH -> MatchArenaScreen(
                    profile = profile,
                    mode = profile.selectedMode,
                    audio = controller.audio,
                    lanEngine = controller.lanEngine,
                    onMatchFinished = { durationSec, placement, total, kills, knocks, tmFinishes, selfHaz, earlyExit ->
                        controller.completeMatch(
                            mode = profile.selectedMode,
                            durationSec = durationSec,
                            placement = placement,
                            totalParticipants = total,
                            kills = kills,
                            knocks = knocks,
                            teammateFinishesOnMyKnocks = tmFinishes,
                            selfOrHazards = selfHaz,
                            earlyExit = earlyExit
                        )
                    }
                )

                AppDestination.LOCAL_2P_MATCH -> {
                    val activeLocalMode = if (profile.selectedMode == GameMode.MULTIPLAYER_WITH_BOTS) {
                        GameMode.MULTIPLAYER_WITH_BOTS
                    } else {
                        GameMode.LOCAL_2P_DUEL
                    }
                    LocalTwoPlayerDuelScreen(
                        profile = profile,
                        audio = controller.audio,
                        mode = activeLocalMode,
                        onMatchFinished = { durationSec, placement, total, kills, knocks, tmFinishes, selfHaz, earlyExit ->
                            controller.completeMatch(
                                mode = activeLocalMode,
                                durationSec = durationSec,
                                placement = placement,
                                totalParticipants = total,
                                kills = kills,
                                knocks = knocks,
                                teammateFinishesOnMyKnocks = tmFinishes,
                                selfOrHazards = selfHaz,
                                earlyExit = earlyExit
                            )
                        }
                    )
                }

                AppDestination.POST_MATCH -> {
                    val result = state.lastMatchResult
                    if (result != null) {
                        PostMatchSummaryScreen(
                            profile = profile,
                            result = result,
                            onSyncNow = controller::runManualSync,
                            onPlayAgain = { controller.startMatch(result.mode) },
                            onReturnToLobby = { controller.navigate(AppDestination.LOBBY) }
                        )
                    } else {
                        LobbyScreen(
                            profile = profile,
                            emoteCount = state.emoteTriggerCount,
                            onEmoteClick = controller::triggerEmote,
                            onSyncClick = controller::runManualSync,
                            onMusicToggle = controller::toggleMusicQuick,
                            onSettingsClick = { controller.navigate(AppDestination.SETTINGS) },
                            onModesClick = { controller.navigate(AppDestination.MODES) },
                            onLoadoutClick = { controller.navigate(AppDestination.LOADOUT) },
                            onStoreClick = { controller.navigate(AppDestination.STORE) },
                            onLuckRoyaleClick = { controller.navigate(AppDestination.STORE) },
                            onRulesClick = { controller.navigate(AppDestination.RULES) },
                            onSeasonSelect = controller::selectSeason,
                            onClaimMission = controller::claimMission,
                            onStartMatch = { controller.startMatch() },
                            onTutorialClick = controller::openTutorial
                        )
                    }
                }
            }

            if (state.showStartupTutorial) {
                TutorialOverlay(
                    showOnStartup = profile.settings.showTutorialOnStartup,
                    showControlLabels = profile.settings.showControlLabels,
                    onToggleShowOnStartup = controller::setShowTutorialOnStartup,
                    onToggleControlLabels = controller::setShowControlLabels,
                    onDismiss = controller::dismissTutorial
                )
            }

            BannerToastOverlay(
                banner = state.bannerMessage,
                onDismiss = controller::dismissBanner,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Preview(name = "Landscape Lobby — Ignite Core", showBackground = true, widthDp = 915, heightDp = 412)
@Composable
fun LobbyIgnitePreview() {
    PrudhviDionStrikeTheme(season = SeasonThemeId.IGNITE_CORE) {
        LobbyScreen(
            profile = PlayerProfile(totalDions = 185, goldCoins = 2450, verifiedDiamonds = 260, provisionalDiamonds = 45, honorScore = 100),
            emoteCount = 0,
            onEmoteClick = {},
            onSyncClick = {},
            onMusicToggle = {},
            onSettingsClick = {},
            onModesClick = {},
            onLoadoutClick = {},
            onStoreClick = {},
            onLuckRoyaleClick = {},
            onRulesClick = {},
            onSeasonSelect = {},
            onClaimMission = {},
            onStartMatch = {}
        )
    }
}

@Preview(name = "Landscape Lobby — Diwali Blaze", showBackground = true, widthDp = 915, heightDp = 412)
@Composable
fun LobbyDiwaliPreview() {
    PrudhviDionStrikeTheme(season = SeasonThemeId.DIWALI_BLAZE) {
        LobbyScreen(
            profile = PlayerProfile(
                activeSeason = SeasonThemeId.DIWALI_BLAZE,
                equippedOutfitId = "outfit_diwali",
                equippedWeaponId = "wpn_ak_diya",
                totalDions = 320,
                goldCoins = 4200,
                verifiedDiamonds = 480,
                provisionalDiamonds = 30
            ),
            emoteCount = 0,
            onEmoteClick = {},
            onSyncClick = {},
            onMusicToggle = {},
            onSettingsClick = {},
            onModesClick = {},
            onLoadoutClick = {},
            onStoreClick = {},
            onLuckRoyaleClick = {},
            onRulesClick = {},
            onSeasonSelect = {},
            onClaimMission = {},
            onStartMatch = {}
        )
    }
}

@Preview(name = "Landscape Post-Match Summary", showBackground = true, widthDp = 915, heightDp = 412)
@Composable
fun PostMatchPreview() {
    PrudhviDionStrikeTheme(season = SeasonThemeId.WINTER_FROST) {
        PostMatchSummaryScreen(
            profile = PlayerProfile(level = 4, activeSeason = SeasonThemeId.WINTER_FROST),
            result = MatchResult(
                matchId = "preview_1",
                mode = GameMode.BATTLE_ROYALE_SQUAD_BOT,
                durationSec = 142,
                placement = 1,
                totalParticipants = 20,
                kills = 6,
                knocks = 4,
                teammateFinishesOnMyKnocks = 2,
                selfOrHazards = 1,
                dionsEarned = 80,
                goldEarned = 452,
                provisionalDiamondsRequested = 44,
                provisionalDiamondsCredited = 44,
                diamondCapHit = false,
                xpEarned = 245,
                honorDelta = 2,
                earlyExit = false,
                syncState = SyncStatus.OFFLINE
            ),
            onSyncNow = {},
            onPlayAgain = {},
            onReturnToLobby = {}
        )
    }
}
