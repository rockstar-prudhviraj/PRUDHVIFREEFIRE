package com.prudhviraj.prudhvidionstrike.state

import android.content.Context
import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.data.LocalLanMultiplayerEngine
import com.prudhviraj.prudhvidionstrike.data.LocalPersistenceStore
import com.prudhviraj.prudhvidionstrike.data.SafeAudioFeedback
import com.prudhviraj.prudhvidionstrike.model.AppDestination
import com.prudhviraj.prudhvidionstrike.model.CurrencyType
import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.GameSettings
import com.prudhviraj.prudhvidionstrike.model.GameUiState
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import com.prudhviraj.prudhvidionstrike.model.StoreOffer
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import com.prudhviraj.prudhvidionstrike.model.UiBannerMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class GameController(
    private val persistenceStore: LocalPersistenceStore? = null,
    val audio: SafeAudioFeedback = SafeAudioFeedback(),
    val lanEngine: LocalLanMultiplayerEngine = LocalLanMultiplayerEngine()
) {
    constructor(context: Context) : this(
        persistenceStore = LocalPersistenceStore(context.applicationContext),
        audio = SafeAudioFeedback(),
        lanEngine = LocalLanMultiplayerEngine()
    )

    private val initialProfile: PlayerProfile =
        persistenceStore?.loadProfile() ?: PlayerProfile()

    private val _uiState = MutableStateFlow(
        GameUiState(
            profile = initialProfile,
            showStartupTutorial = initialProfile.settings.showTutorialOnStartup
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var bannerCounter = 1L

    private fun commitProfile(
        updater: (PlayerProfile) -> PlayerProfile,
        bannerTitle: String? = null,
        bannerSubtitle: String? = null,
        isError: Boolean = false
    ) {
        _uiState.update { state ->
            val updated = updater(state.profile)
            persistenceStore?.saveProfile(updated)
            state.copy(
                profile = updated,
                bannerMessage = if (bannerTitle != null) {
                    UiBannerMessage(
                        id = bannerCounter++,
                        title = bannerTitle,
                        subtitle = bannerSubtitle.orEmpty(),
                        isError = isError
                    )
                } else {
                    state.bannerMessage
                }
            )
        }
    }

    private fun showBanner(title: String, subtitle: String, isError: Boolean = false) {
        _uiState.update {
            it.copy(
                bannerMessage = UiBannerMessage(
                    id = bannerCounter++,
                    title = title,
                    subtitle = subtitle,
                    isError = isError
                )
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun clearRoyalePrize() {
        _uiState.update { it.copy(lastRoyalePrize = null) }
    }

    fun clearCrateReward() {
        _uiState.update { it.copy(lastCrateRewardText = null) }
    }

    fun navigate(destination: AppDestination) {
        val profile = _uiState.value.profile
        audio.playUiClick(profile.settings.sfxEnabled, profile.settings.sfxVolume)
        _uiState.update { state ->
            state.copy(
                previousDestination = if (state.destination != destination && state.destination != AppDestination.IN_MATCH) {
                    state.destination
                } else {
                    state.previousDestination
                },
                destination = destination
            )
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value.destination
        return when (current) {
            AppDestination.LOBBY -> false
            AppDestination.IN_MATCH, AppDestination.LOCAL_2P_MATCH -> false // handled by in-match pause confirmation dialog
            AppDestination.LAN_LOBBY -> {
                lanEngine.stop()
                navigate(AppDestination.MODES)
                true
            }
            AppDestination.RULES -> {
                val target = _uiState.value.previousDestination.takeUnless {
                    it == AppDestination.RULES || it == AppDestination.IN_MATCH || it == AppDestination.LOCAL_2P_MATCH
                } ?: AppDestination.LOBBY
                navigate(target)
                true
            }
            else -> {
                navigate(AppDestination.LOBBY)
                true
            }
        }
    }

    fun triggerEmote() {
        val s = _uiState.value.profile.settings
        audio.playUiClick(s.sfxEnabled, s.sfxVolume)
        _uiState.update { it.copy(emoteTriggerCount = it.emoteTriggerCount + 1) }
    }

    fun selectSeason(season: SeasonThemeId) {
        commitProfile(
            updater = { it.copy(activeSeason = season) },
            bannerTitle = "${season.displayName} Active",
            bannerSubtitle = "${season.festivalBadge} · UI palette & stage synced"
        )
        val s = _uiState.value.profile.settings
        audio.playRewardCue(s.sfxEnabled, s.sfxVolume)
    }

    fun selectMode(mode: GameMode) {
        val honor = _uiState.value.profile.honorScore
        if (!GameRulesEngine.isModeEligible(mode, honor)) {
            showBanner(
                title = "Honor Score Too Low ($honor/100)",
                subtitle = "Play Clash Squad or Lone Wolf cleanly to reach ${GameRulesEngine.MIN_HONOR_FOR_RANKED_MODES}+",
                isError = true
            )
            return
        }
        commitProfile(
            updater = { it.copy(selectedMode = mode) },
            bannerTitle = mode.title,
            bannerSubtitle = "10 Kill / 5 Knock · ${mode.eventModifier}"
        )
    }

    fun startMatch(mode: GameMode = _uiState.value.profile.selectedMode) {
        val honor = _uiState.value.profile.honorScore
        if (!GameRulesEngine.isModeEligible(mode, honor)) {
            showBanner(
                title = "Mode Restricted",
                subtitle = "Restore Honor Score to ${GameRulesEngine.MIN_HONOR_FOR_RANKED_MODES}+ for Battle Royale.",
                isError = true
            )
            return
        }
        val s = _uiState.value.profile.settings
        audio.playUiClick(s.sfxEnabled, s.sfxVolume)
        val targetDest = when (mode) {
            GameMode.LOCAL_2P_DUEL,
            GameMode.MULTIPLAYER_WITH_BOTS -> AppDestination.LOCAL_2P_MATCH
            GameMode.LAN_HOTSPOT_VERSUS -> {
                lanEngine.refreshLocalIp()
                lanEngine.clearMatchStartedFlag()
                AppDestination.LAN_LOBBY
            }
            else -> AppDestination.IN_MATCH
        }
        _uiState.update { state ->
            val updatedProfile = state.profile.copy(selectedMode = mode)
            persistenceStore?.saveProfile(updatedProfile)
            state.copy(
                profile = updatedProfile,
                destination = targetDest,
                lastMatchResult = null,
                bannerMessage = null
            )
        }
    }

    fun startLanMatch(withBotBackfillOnly: Boolean = false) {
        val s = _uiState.value.profile.settings
        audio.playUiClick(s.sfxEnabled, s.sfxVolume)
        if (!withBotBackfillOnly) {
            lanEngine.broadcastStartMatch()
        }
        lanEngine.clearMatchStartedFlag()
        _uiState.update { state ->
            val updatedProfile = state.profile.copy(selectedMode = GameMode.LAN_HOTSPOT_VERSUS)
            persistenceStore?.saveProfile(updatedProfile)
            state.copy(
                profile = updatedProfile,
                destination = AppDestination.IN_MATCH,
                lastMatchResult = null,
                bannerMessage = null
            )
        }
    }

    fun syncMusic() {
        val st = _uiState.value
        val inMatch = st.destination == AppDestination.IN_MATCH || st.destination == AppDestination.LOCAL_2P_MATCH
        audio.updateMusicState(
            enabled = st.profile.settings.musicEnabled,
            volume = st.profile.settings.musicVolume,
            season = st.profile.activeSeason,
            inMatch = inMatch
        )
    }

    fun toggleMusicQuick() {
        updateSettings { it.copy(musicEnabled = !it.musicEnabled) }
        syncMusic()
    }

    fun completeMatch(
        mode: GameMode,
        durationSec: Int,
        placement: Int,
        totalParticipants: Int,
        kills: Int,
        knocks: Int,
        teammateFinishesOnMyKnocks: Int,
        selfOrHazards: Int,
        earlyExit: Boolean
    ) {
        val nowMs = System.currentTimeMillis()
        val matchId = "m_${nowMs}_${Random.nextInt(1000, 9999)}"
        _uiState.update { state ->
            val (nextProfile, result) = GameRulesEngine.computeMatchRewards(
                profile = state.profile,
                matchId = matchId,
                mode = mode,
                durationSec = durationSec,
                placement = placement,
                totalParticipants = totalParticipants,
                kills = kills,
                knocks = knocks,
                teammateFinishesOnMyKnocks = teammateFinishesOnMyKnocks,
                selfOrHazards = selfOrHazards,
                earlyExit = earlyExit,
                nowMs = nowMs
            )
            persistenceStore?.saveProfile(nextProfile)
            state.copy(
                profile = nextProfile,
                lastMatchResult = result,
                destination = AppDestination.POST_MATCH,
                bannerMessage = if (result.diamondCapHit) {
                    UiBannerMessage(
                        id = bannerCounter++,
                        title = "Provisional Diamond Cap (${GameRulesEngine.PROVISIONAL_DIAMOND_CAP})",
                        subtitle = "Run Sync from the Top HUD to verify pending diamonds."
                    )
                } else {
                    null
                }
            )
        }
        val s = _uiState.value.profile.settings
        audio.playRewardCue(s.sfxEnabled, s.sfxVolume)
    }

    fun runManualSync() {
        val nowMs = System.currentTimeMillis()
        val res = GameRulesEngine.reconcileSyncQueue(_uiState.value.profile, nowMs)
        _uiState.update { state ->
            val syncedProfile = res.profile.copy(
                settings = state.profile.settings.copy(offlineSimulationMode = false)
            )
            persistenceStore?.saveProfile(syncedProfile)
            state.copy(
                profile = syncedProfile,
                lastMatchResult = state.lastMatchResult?.copy(syncState = SyncStatus.SYNCED),
                bannerMessage = UiBannerMessage(
                    id = bannerCounter++,
                    title = "Sync Complete · Verified",
                    subtitle = if (res.verifiedDiamondsPromoted > 0) {
                        "Verified ${res.verifiedDiamondsPromoted} diamonds · ${res.syncedRecordCount} record(s) reconciled"
                    } else {
                        "No duplicate or tampered records · ${res.skippedDuplicateCount} deduplicated"
                    }
                )
            )
        }
        val s = _uiState.value.profile.settings
        audio.playRewardCue(s.sfxEnabled, s.sfxVolume)
    }

    fun toggleOfflineSimulation(offline: Boolean) {
        commitProfile(
            updater = { p ->
                val nextStatus = when {
                    offline -> SyncStatus.OFFLINE
                    p.pendingSyncRecords.isNotEmpty() -> SyncStatus.PENDING
                    else -> SyncStatus.SYNCED
                }
                p.copy(
                    syncStatus = nextStatus,
                    settings = p.settings.copy(offlineSimulationMode = offline)
                )
            },
            bannerTitle = if (offline) "Offline Simulation ON" else "Semi-Offline Sync Ready",
            bannerSubtitle = if (offline) {
                "Matches queue locally; diamonds stay provisional."
            } else {
                "Tap the Sync pill to verify provisional rewards."
            }
        )
    }

    fun equipOutfit(outfitId: String) {
        if (outfitId !in _uiState.value.profile.ownedItemIds) return
        commitProfile(
            updater = { p ->
                val updatedPresets = p.presets.map {
                    if (it.index == p.activePresetIndex) it.copy(outfitId = outfitId) else it
                }
                p.copy(equippedOutfitId = outfitId, presets = updatedPresets)
            },
            bannerTitle = "Outfit Equipped",
            bannerSubtitle = GameCatalog.outfitById(outfitId).name
        )
    }

    fun equipWeapon(weaponId: String) {
        if (weaponId !in _uiState.value.profile.ownedItemIds) return
        commitProfile(
            updater = { p ->
                val updatedPresets = p.presets.map {
                    if (it.index == p.activePresetIndex) it.copy(weaponId = weaponId) else it
                }
                p.copy(equippedWeaponId = weaponId, presets = updatedPresets)
            },
            bannerTitle = "Weapon Equipped",
            bannerSubtitle = GameCatalog.weaponById(weaponId).name
        )
    }

    fun equipSkill(skillId: String) {
        if (skillId !in _uiState.value.profile.ownedItemIds) return
        commitProfile(
            updater = { p ->
                val updatedPresets = p.presets.map {
                    if (it.index == p.activePresetIndex) it.copy(skillId = skillId) else it
                }
                p.copy(equippedSkillId = skillId, presets = updatedPresets)
            },
            bannerTitle = "Skill Equipped",
            bannerSubtitle = GameCatalog.skillById(skillId).name
        )
    }

    fun equipPet(petId: String) {
        if (petId !in _uiState.value.profile.ownedItemIds) return
        commitProfile(
            updater = { p ->
                val updatedPresets = p.presets.map {
                    if (it.index == p.activePresetIndex) it.copy(petId = petId) else it
                }
                p.copy(equippedPetId = petId, presets = updatedPresets)
            },
            bannerTitle = "Pet Equipped",
            bannerSubtitle = GameCatalog.petById(petId).name
        )
    }

    fun selectPreset(index: Int) {
        val p = _uiState.value.profile
        val preset = p.presets.firstOrNull { it.index == index } ?: return
        commitProfile(
            updater = { profile ->
                profile.copy(
                    activePresetIndex = preset.index,
                    equippedOutfitId = if (preset.outfitId in profile.ownedItemIds) preset.outfitId else profile.equippedOutfitId,
                    equippedWeaponId = if (preset.weaponId in profile.ownedItemIds) preset.weaponId else profile.equippedWeaponId,
                    equippedSkillId = if (preset.skillId in profile.ownedItemIds) preset.skillId else profile.equippedSkillId,
                    equippedPetId = if (preset.petId in profile.ownedItemIds) preset.petId else profile.equippedPetId
                )
            },
            bannerTitle = "Preset Activated",
            bannerSubtitle = preset.name
        )
    }

    fun upgradeWeapon(weaponId: String) {
        val p = _uiState.value.profile
        if (weaponId !in p.ownedItemIds) return
        val curLevel = p.weaponLevels[weaponId] ?: 1
        if (curLevel >= 10) {
            showBanner("Max Level", "${GameCatalog.weaponById(weaponId).name} is already Lv.10")
            return
        }
        val cost = GameRulesEngine.weaponUpgradeCost(weaponId, curLevel)
        if (p.goldCoins < cost) {
            showBanner("Not Enough Gold", "Need $cost Gold Coins to upgrade.", isError = true)
            return
        }
        commitProfile(
            updater = { profile ->
                val levels = profile.weaponLevels.toMutableMap()
                levels[weaponId] = curLevel + 1
                profile.copy(
                    goldCoins = profile.goldCoins - cost,
                    weaponLevels = levels
                )
            },
            bannerTitle = "Upgraded to Lv.${curLevel + 1}",
            bannerSubtitle = "${GameCatalog.weaponById(weaponId).name} · +2 DMG"
        )
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun openSupplyCrate() {
        val p = _uiState.value.profile
        if (p.supplyCrates <= 0) {
            showBanner("No Crates", "Purchase crates in Store or complete missions.", isError = true)
            return
        }
        val roll = Random.nextInt(100)
        val lockedWeapons = GameCatalog.weapons.filter { it.id !in p.ownedItemIds }
        commitProfile(
            updater = { profile ->
                var gold = profile.goldCoins
                var vouchers = profile.luckRoyaleVouchers
                val owned = profile.ownedItemIds.toMutableSet()
                val rewardText: String
                val provRes = when {
                    roll < 20 && lockedWeapons.isNotEmpty() -> {
                        val unlocked = lockedWeapons.random()
                        owned.add(unlocked.id)
                        rewardText = "UNLOCKED SKIN: ${unlocked.name}!"
                        profile.provisionalDiamonds
                    }
                    roll < 50 -> {
                        vouchers += 1
                        gold += 140
                        rewardText = "+1 Royale Voucher & +140 Gold Coins"
                        profile.provisionalDiamonds
                    }
                    roll < 80 -> {
                        gold += 300
                        rewardText = "+300 Gold Coins"
                        profile.provisionalDiamonds
                    }
                    else -> {
                        val added = GameRulesEngine.addProvisionalDiamonds(profile.provisionalDiamonds, 20)
                        rewardText = "+${added.credited} Provisional Diamonds" +
                            if (added.capHit) " (Cap reached)" else ""
                        added.newProvisional
                    }
                }
                _uiState.update { it.copy(lastCrateRewardText = rewardText) }
                profile.copy(
                    supplyCrates = (profile.supplyCrates - 1).coerceAtLeast(0),
                    goldCoins = gold,
                    luckRoyaleVouchers = vouchers,
                    provisionalDiamonds = provRes,
                    ownedItemIds = owned
                )
            }
        )
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun purchaseOffer(offer: StoreOffer) {
        val p = _uiState.value.profile
        val alreadyOwnsExclusive = offer.unlockItemId != null &&
            offer.unlockItemId in p.ownedItemIds &&
            offer.bonusCrates == 0 &&
            offer.bonusVouchers == 0

        if (alreadyOwnsExclusive) {
            showBanner("Already Owned", offer.title)
            return
        }

        when (offer.currency) {
            CurrencyType.GOLD -> {
                if (p.goldCoins < offer.price) {
                    showBanner("Not Enough Gold", "Need ${offer.price} Gold Coins.", isError = true)
                    return
                }
                commitProfile(
                    updater = { profile ->
                        val owned = profile.ownedItemIds.toMutableSet()
                        offer.unlockItemId?.let { owned.add(it) }
                        profile.copy(
                            goldCoins = profile.goldCoins - offer.price + offer.bonusGold,
                            supplyCrates = profile.supplyCrates + offer.bonusCrates,
                            luckRoyaleVouchers = profile.luckRoyaleVouchers + offer.bonusVouchers,
                            ownedItemIds = owned
                        )
                    },
                    bannerTitle = "Purchased!",
                    bannerSubtitle = offer.title
                )
            }

            CurrencyType.DIAMOND -> {
                val spend = GameRulesEngine.spendDiamonds(
                    verifiedDiamonds = p.verifiedDiamonds,
                    provisionalDiamonds = p.provisionalDiamonds,
                    cost = offer.price
                )
                if (spend == null) {
                    showBanner("Not Enough Diamonds", "Need ${offer.price} Diamonds.", isError = true)
                    return
                }
                commitProfile(
                    updater = { profile ->
                        val owned = profile.ownedItemIds.toMutableSet()
                        offer.unlockItemId?.let { owned.add(it) }
                        profile.copy(
                            verifiedDiamonds = spend.first,
                            provisionalDiamonds = spend.second,
                            goldCoins = profile.goldCoins + offer.bonusGold,
                            supplyCrates = profile.supplyCrates + offer.bonusCrates,
                            luckRoyaleVouchers = profile.luckRoyaleVouchers + offer.bonusVouchers,
                            ownedItemIds = owned
                        )
                    },
                    bannerTitle = "Purchased!",
                    bannerSubtitle = offer.title
                )
            }

            CurrencyType.VOUCHER -> {
                if (p.luckRoyaleVouchers < offer.price) {
                    showBanner("Not Enough Vouchers", "Need ${offer.price} Voucher(s).", isError = true)
                    return
                }
                commitProfile(
                    updater = { profile ->
                        profile.copy(
                            luckRoyaleVouchers = profile.luckRoyaleVouchers - offer.price
                        )
                    },
                    bannerTitle = "Purchased!",
                    bannerSubtitle = offer.title
                )
            }
        }
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun spinLuckRoyale(useVoucher: Boolean) {
        val p = _uiState.value.profile
        val outcome = GameRulesEngine.rollLuckRoyale(
            profile = p,
            useVoucher = useVoucher,
            rollValue0To99 = Random.nextInt(100)
        )
        if (outcome == null) {
            showBanner(
                title = if (useVoucher) "No Vouchers Left" else "Need ${GameRulesEngine.LUCK_ROYALE_DIAMOND_COST} Diamonds",
                subtitle = "Earn more via matches, missions, or Store bundles.",
                isError = true
            )
            return
        }

        commitProfile(
            updater = { profile ->
                var verified = profile.verifiedDiamonds
                var provisional = profile.provisionalDiamonds
                var vouchers = profile.luckRoyaleVouchers
                if (useVoucher) {
                    vouchers = (vouchers - 1).coerceAtLeast(0)
                } else {
                    val spent = GameRulesEngine.spendDiamonds(
                        verified,
                        provisional,
                        GameRulesEngine.LUCK_ROYALE_DIAMOND_COST
                    ) ?: return@commitProfile profile
                    verified = spent.first
                    provisional = spent.second
                }
                val owned = profile.ownedItemIds.toMutableSet()
                outcome.prize.unlockItemId?.let { owned.add(it) }
                val addedProv = if (outcome.prize.diamondGrant > 0) {
                    GameRulesEngine.addProvisionalDiamonds(provisional, outcome.prize.diamondGrant).newProvisional
                } else {
                    provisional
                }
                profile.copy(
                    verifiedDiamonds = verified,
                    provisionalDiamonds = addedProv,
                    luckRoyaleVouchers = vouchers + outcome.prize.voucherGrant,
                    goldCoins = profile.goldCoins + outcome.prize.goldGrant + outcome.convertedToGold,
                    ownedItemIds = owned,
                    luckRoyalePity = outcome.nextPity
                )
            }
        )
        _uiState.update { it.copy(lastRoyalePrize = outcome.prize) }
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun purchaseSeasonPass() {
        val p = _uiState.value.profile
        if (p.seasonPassOwned) {
            showBanner("Season Pass Active", "All premium tiers unlock as you earn Dions.")
            return
        }
        val spent = GameRulesEngine.spendDiamonds(
            p.verifiedDiamonds,
            p.provisionalDiamonds,
            GameRulesEngine.SEASON_PASS_DIAMOND_COST
        )
        if (spent == null) {
            showBanner(
                "Need ${GameRulesEngine.SEASON_PASS_DIAMOND_COST} Diamonds",
                "Play matches & claim missions to earn Diamonds.",
                isError = true
            )
            return
        }
        commitProfile(
            updater = {
                it.copy(
                    verifiedDiamonds = spent.first,
                    provisionalDiamonds = spent.second,
                    seasonPassOwned = true
                )
            },
            bannerTitle = "Booyah / Season Pass Unlocked!",
            bannerSubtitle = "Claim all unlocked premium rewards below."
        )
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun claimPassTier(tierNumber: Int, isPremium: Boolean) {
        val p = _uiState.value.profile
        val tier = GameCatalog.seasonPassTiers.firstOrNull { it.tier == tierNumber } ?: return
        if (p.seasonPassTier < tier.tier) {
            showBanner("Tier Locked", "Earn ${tier.xpRequired} total Dions to unlock Tier ${tier.tier}.", isError = true)
            return
        }
        if (isPremium) {
            if (!p.seasonPassOwned) {
                showBanner("Premium Pass Required", "Unlock Season Pass to claim premium tiers.", isError = true)
                return
            }
            if (tier.tier in p.claimedPremiumPassTiers) return
            commitProfile(
                updater = { profile ->
                    val owned = profile.ownedItemIds.toMutableSet()
                    tier.premiumItemId?.let { owned.add(it) }
                    val prov = GameRulesEngine.addProvisionalDiamonds(
                        profile.provisionalDiamonds,
                        tier.premiumDiamonds
                    ).newProvisional
                    profile.copy(
                        goldCoins = profile.goldCoins + tier.premiumGold,
                        provisionalDiamonds = prov,
                        ownedItemIds = owned,
                        claimedPremiumPassTiers = profile.claimedPremiumPassTiers + tier.tier
                    )
                },
                bannerTitle = "Tier ${tier.tier} Claimed",
                bannerSubtitle = tier.premiumLabel
            )
        } else {
            if (tier.tier in p.claimedFreePassTiers) return
            commitProfile(
                updater = { profile ->
                    profile.copy(
                        goldCoins = profile.goldCoins + tier.freeGold,
                        luckRoyaleVouchers = profile.luckRoyaleVouchers + tier.freeVouchers,
                        claimedFreePassTiers = profile.claimedFreePassTiers + tier.tier
                    )
                },
                bannerTitle = "Tier ${tier.tier} Claimed",
                bannerSubtitle = tier.freeLabel
            )
        }
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun claimMission(missionId: String) {
        val p = _uiState.value.profile
        val mission = GameCatalog.localMissions.firstOrNull { it.id == missionId } ?: return
        if (missionId in p.claimedMissionIds) return
        val progress = p.missionProgress[missionId] ?: 0
        if (progress < mission.target) return
        commitProfile(
            updater = { profile ->
                val prov = GameRulesEngine.addProvisionalDiamonds(
                    profile.provisionalDiamonds,
                    mission.diamondReward
                )
                val lvl = GameRulesEngine.addXpAndLevelUp(profile.level, profile.xp, mission.xpReward)
                profile.copy(
                    goldCoins = profile.goldCoins + mission.goldReward,
                    provisionalDiamonds = prov.newProvisional,
                    level = lvl.newLevel,
                    xp = lvl.newXp,
                    claimedMissionIds = profile.claimedMissionIds + missionId
                )
            },
            bannerTitle = "Mission Claimed!",
            bannerSubtitle = "+${mission.goldReward} Gold · +${mission.diamondReward} Prov. Diamonds"
        )
        audio.playRewardCue(p.settings.sfxEnabled, p.settings.sfxVolume)
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        commitProfile(updater = { p ->
            val updatedSettings = transform(p.settings)
            val updatedStatus = if (updatedSettings.offlineSimulationMode) {
                SyncStatus.OFFLINE
            } else if (p.pendingSyncRecords.isNotEmpty()) {
                SyncStatus.PENDING
            } else {
                SyncStatus.SYNCED
            }
            p.copy(settings = updatedSettings, syncStatus = updatedStatus)
        })
    }

    fun updateHudControl(id: String, xFraction: Float, yFraction: Float, scale: Float? = null) {
        updateSettings { s ->
            s.copy(
                customHud = s.customHud.map { pos ->
                    if (pos.id == id) {
                        pos.copy(
                            xFraction = xFraction.coerceIn(0.08f, 0.92f),
                            yFraction = yFraction.coerceIn(0.12f, 0.92f),
                            scale = (scale ?: pos.scale).coerceIn(0.75f, 1.4f)
                        )
                    } else {
                        pos
                    }
                }
            )
        }
    }

    fun resetCustomHud() {
        updateSettings { it.copy(customHud = GameSettings.defaultHudLayout()) }
        showBanner("Custom HUD Reset", "Restored default tactical button positions.")
    }

    fun openTutorial() {
        val s = _uiState.value.profile.settings
        audio.playUiClick(s.sfxEnabled, s.sfxVolume)
        _uiState.update { it.copy(showStartupTutorial = true) }
    }

    fun dismissTutorial() {
        val s = _uiState.value.profile.settings
        audio.playUiClick(s.sfxEnabled, s.sfxVolume)
        _uiState.update { it.copy(showStartupTutorial = false) }
    }

    fun setShowTutorialOnStartup(enabled: Boolean) {
        updateSettings { it.copy(showTutorialOnStartup = enabled) }
    }

    fun setShowControlLabels(enabled: Boolean) {
        updateSettings { it.copy(showControlLabels = enabled) }
    }

    fun resetAllLocalData() {
        val fresh = persistenceStore?.resetProfile() ?: PlayerProfile()
        _uiState.value = GameUiState(
            profile = fresh,
            showStartupTutorial = fresh.settings.showTutorialOnStartup,
            bannerMessage = UiBannerMessage(
                id = bannerCounter++,
                title = "Local Data Reset",
                subtitle = "Started fresh offline profile safely."
            )
        )
    }

    fun release() {
        lanEngine.stop()
        audio.release()
    }
}
