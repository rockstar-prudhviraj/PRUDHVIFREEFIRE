package com.prudhviraj.prudhvidionstrike.model

enum class AppDestination {
    LOBBY,
    MODES,
    LOADOUT,
    STORE,
    SETTINGS,
    RULES,
    IN_MATCH,
    LOCAL_2P_MATCH,
    LAN_LOBBY,
    POST_MATCH
}

enum class SeasonThemeId(
    val displayName: String,
    val festivalBadge: String,
    val eventSubtitle: String
) {
    IGNITE_CORE(
        displayName = "Ignite Core",
        festivalBadge = "SEASON 01",
        eventSubtitle = "10 Kill / 5 Knock Tactical Ops"
    ),
    DIWALI_BLAZE(
        displayName = "Diwali Blaze",
        festivalBadge = "FESTIVAL LIVE",
        eventSubtitle = "Bonus Gold & Diya Crates Active"
    ),
    WINTER_FROST(
        displayName = "Winter Frost",
        festivalBadge = "WINTER EVENT",
        eventSubtitle = "Frostbite Skins & Double XP"
    ),
    CYBER_NEON(
        displayName = "Cyber Neon",
        festivalBadge = "ARCADE DROP",
        eventSubtitle = "Neon Vouchers & High-Velocity Loot"
    )
}

enum class SyncStatus(val label: String) {
    OFFLINE("Offline"),
    PENDING("Pending"),
    SYNCED("Synced")
}

enum class GameMode(
    val title: String,
    val subtitle: String,
    val category: String,
    val enemyBots: Int,
    val allyBots: Int,
    val matchDurationSec: Int,
    val eventModifier: String,
    val baseGoldReward: Int,
    val baseDiamondGrant: Int,
    val requiresHighHonor: Boolean = false,
    val isTraining: Boolean = false,
    val isLocalMultiplayer: Boolean = false,
    val arenaRadius: Float = 820f
) {
    BATTLE_ROYALE_SOLO(
        title = "Battle Royale · Solo",
        subtitle = "1 vs 15 Tactical Bots",
        category = "BATTLE ROYALE",
        enemyBots = 15,
        allyBots = 0,
        matchDurationSec = 180,
        eventModifier = "Shrinking Zone · Loot Drops",
        baseGoldReward = 140,
        baseDiamondGrant = 18,
        requiresHighHonor = true,
        arenaRadius = 900f
    ),
    BATTLE_ROYALE_DUO_BOT(
        title = "Battle Royale · Duo-Bot",
        subtitle = "2-Bot Squad vs 14",
        category = "BATTLE ROYALE",
        enemyBots = 14,
        allyBots = 1,
        matchDurationSec = 180,
        eventModifier = "Knocker Keeps +5 Dions",
        baseGoldReward = 160,
        baseDiamondGrant = 20,
        requiresHighHonor = true,
        arenaRadius = 900f
    ),
    BATTLE_ROYALE_SQUAD_BOT(
        title = "Battle Royale · Squad-Bot",
        subtitle = "4-Bot Squad vs 16",
        category = "BATTLE ROYALE",
        enemyBots = 16,
        allyBots = 3,
        matchDurationSec = 200,
        eventModifier = "Teammate Finishes · +5 Kept",
        baseGoldReward = 190,
        baseDiamondGrant = 24,
        requiresHighHonor = true,
        arenaRadius = 940f
    ),
    CLASH_SQUAD(
        title = "Clash Squad",
        subtitle = "4 vs 4 Compact Arena",
        category = "ARENA",
        enemyBots = 4,
        allyBots = 3,
        matchDurationSec = 95,
        eventModifier = "Fast Gloo & Close Quarters",
        baseGoldReward = 110,
        baseDiamondGrant = 12,
        arenaRadius = 640f
    ),
    LONE_WOLF(
        title = "Lone Wolf",
        subtitle = "1 vs 1 Duel",
        category = "DUEL",
        enemyBots = 1,
        allyBots = 0,
        matchDurationSec = 65,
        eventModifier = "Precision Rifle · High Tension",
        baseGoldReward = 90,
        baseDiamondGrant = 10,
        arenaRadius = 520f
    ),
    CUSTOM_CRAFTLAND(
        title = "Custom / Craftland",
        subtitle = "Hazard & Cover Sandbox",
        category = "CUSTOM",
        enemyBots = 8,
        allyBots = 1,
        matchDurationSec = 120,
        eventModifier = "Extra Hazard Barrels (0 Dions)",
        baseGoldReward = 80,
        baseDiamondGrant = 6,
        arenaRadius = 720f
    ),
    TRAINING_GROUNDS(
        title = "Training Grounds",
        subtitle = "Infinite Ammo · Target Bots",
        category = "PRACTICE",
        enemyBots = 5,
        allyBots = 0,
        matchDurationSec = 300,
        eventModifier = "No Honor Penalty · Instant Respawn",
        baseGoldReward = 35,
        baseDiamondGrant = 0,
        isTraining = true,
        arenaRadius = 620f
    ),
    LOCAL_2P_DUEL(
        title = "2P Offline Duel",
        subtitle = "Same-Device Split Controls",
        category = "OFFLINE MP",
        enemyBots = 1,
        allyBots = 0,
        matchDurationSec = 90,
        eventModifier = "P1 vs P2 Offline · Dual Touch Pads",
        baseGoldReward = 120,
        baseDiamondGrant = 12,
        isLocalMultiplayer = true,
        arenaRadius = 520f
    ),
    MULTIPLAYER_WITH_BOTS(
        title = "2P + Bots Squad",
        subtitle = "P1 & P2 + AI Bots Together",
        category = "MULTIPLAYER",
        enemyBots = 6,
        allyBots = 2,
        matchDurationSec = 120,
        eventModifier = "Co-op or VS + AI Bot Backfill · 10K/5N",
        baseGoldReward = 155,
        baseDiamondGrant = 16,
        isLocalMultiplayer = true,
        arenaRadius = 640f
    ),
    LAN_HOTSPOT_VERSUS(
        title = "Local Hotspot / LAN",
        subtitle = "Friends + Bot Squad · No Internet",
        category = "MULTIPLAYER",
        enemyBots = 6,
        allyBots = 2,
        matchDurationSec = 135,
        eventModifier = "Private LAN + AI Bot Backfill · Co-op / VS",
        baseGoldReward = 165,
        baseDiamondGrant = 18,
        isLocalMultiplayer = true,
        arenaRadius = 700f
    )
}

enum class CurrencyType {
    GOLD,
    DIAMOND,
    VOUCHER
}

enum class ItemCategory {
    CHARACTER_OUTFIT,
    WEAPON_SKIN,
    SKILL,
    PET,
    CRATE,
    BUNDLE
}

enum class ItemRarity(val label: String) {
    STANDARD("Standard"),
    RARE("Rare"),
    EPIC("Epic"),
    FESTIVAL("Festival")
}

data class CharacterOutfit(
    val id: String,
    val name: String,
    val description: String,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val visorColorHex: Long,
    val rarity: ItemRarity,
    val festivalSeason: SeasonThemeId? = null
)

data class WeaponSpec(
    val id: String,
    val name: String,
    val weaponClass: String,
    val baseDamage: Int,
    val fireRateMs: Long,
    val magazineSize: Int,
    val range: Float,
    val spread: Float,
    val skinColorHex: Long,
    val glowColorHex: Long,
    val rarity: ItemRarity,
    val upgradeGoldBase: Int = 120,
    val festivalSeason: SeasonThemeId? = null
)

data class CharacterSkill(
    val id: String,
    val name: String,
    val isActive: Boolean,
    val summary: String,
    val bonusLabel: String,
    val speedMultiplier: Float = 1f,
    val shieldBonus: Int = 0,
    val healBonus: Int = 0,
    val damageBonus: Int = 0
)

data class PetCompanion(
    val id: String,
    val name: String,
    val perkSummary: String,
    val bodyColorHex: Long,
    val accentColorHex: Long,
    val extraGlooWalls: Int = 0,
    val extraMedkits: Int = 0,
    val speedBonus: Float = 0f
)

data class StoreOffer(
    val id: String,
    val title: String,
    val description: String,
    val category: ItemCategory,
    val rarity: ItemRarity,
    val currency: CurrencyType,
    val price: Int,
    val unlockItemId: String? = null,
    val bonusGold: Int = 0,
    val bonusVouchers: Int = 0,
    val bonusCrates: Int = 0,
    val festivalSeason: SeasonThemeId? = null
)

data class LocalMission(
    val id: String,
    val title: String,
    val target: Int,
    val kind: MissionKind,
    val goldReward: Int,
    val diamondReward: Int,
    val xpReward: Int
)

enum class MissionKind {
    MATCHES_PLAYED,
    KILLS,
    KNOCKS,
    DIONS_EARNED
}

data class SeasonPassTier(
    val tier: Int,
    val xpRequired: Int,
    val freeLabel: String,
    val freeGold: Int,
    val freeVouchers: Int = 0,
    val premiumLabel: String,
    val premiumDiamonds: Int = 0,
    val premiumGold: Int = 0,
    val premiumItemId: String? = null
)

data class LuckRoyalePrize(
    val id: String,
    val label: String,
    val rarity: ItemRarity,
    val unlockItemId: String? = null,
    val goldGrant: Int = 0,
    val diamondGrant: Int = 0,
    val voucherGrant: Int = 0
)

data class PendingSyncRecord(
    val eventId: String,
    val matchId: String,
    val timestampMs: Long,
    val kills: Int,
    val knocks: Int,
    val dions: Int,
    val goldDelta: Int,
    val provisionalDiamondsDelta: Int,
    val checksum: String
)

data class MatchResult(
    val matchId: String,
    val mode: GameMode,
    val durationSec: Int,
    val placement: Int,
    val totalParticipants: Int,
    val kills: Int,
    val knocks: Int,
    val teammateFinishesOnMyKnocks: Int,
    val selfOrHazards: Int,
    val dionsEarned: Int,
    val goldEarned: Int,
    val provisionalDiamondsRequested: Int,
    val provisionalDiamondsCredited: Int,
    val diamondCapHit: Boolean,
    val xpEarned: Int,
    val honorDelta: Int,
    val earlyExit: Boolean,
    val syncState: SyncStatus
)

data class HudControlPosition(
    val id: String,
    val label: String,
    val xFraction: Float,
    val yFraction: Float,
    val scale: Float = 1f
)

enum class GraphicsQuality(val label: String) {
    SMOOTH("Smooth"),
    STANDARD("Standard"),
    ULTRA("Ultra"),
    MAX("Max")
}

data class GameSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.ULTRA,
    val targetFps: Int = 60,
    val offlineSimulationMode: Boolean = true,
    val autoSyncOnMatchEnd: Boolean = true,
    val sensitivityGeneral: Float = 0.72f,
    val sensitivityRedDot: Float = 0.65f,
    val sensitivityScope2x: Float = 0.55f,
    val sensitivityScope4x: Float = 0.45f,
    val aimAssistEnabled: Boolean = true,
    val autoPickupEnabled: Boolean = true,
    val leftFireButtonEnabled: Boolean = false,
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.45f,
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.78f,
    val hapticsEnabled: Boolean = true,
    val showDamageNumbers: Boolean = true,
    val compactKillFeed: Boolean = false,
    val rotateMinimap: Boolean = false,
    val showTutorialOnStartup: Boolean = true,
    val showControlLabels: Boolean = true,
    val customHud: List<HudControlPosition> = defaultHudLayout()
) {
    companion object {
        fun defaultHudLayout(): List<HudControlPosition> = listOf(
            HudControlPosition("fire", "FIRE", 0.84f, 0.72f, 1.15f),
            HudControlPosition("scope", "SCOPE", 0.88f, 0.46f, 0.95f),
            HudControlPosition("gloo", "GLOO", 0.69f, 0.78f, 0.95f),
            HudControlPosition("grenade", "GRENADE", 0.70f, 0.56f, 0.90f),
            HudControlPosition("medkit", "MEDKIT", 0.54f, 0.80f, 0.90f),
            HudControlPosition("stance", "STANCE", 0.84f, 0.90f, 0.90f)
        )
    }
}

data class WeaponPreset(
    val index: Int,
    val name: String,
    val outfitId: String,
    val weaponId: String,
    val skillId: String,
    val petId: String
)

data class PlayerProfile(
    val callsign: String = "STRIKER-01",
    val level: Int = 1,
    val xp: Int = 0,
    val totalDions: Int = 0,
    val goldCoins: Int = 1200,
    val verifiedDiamonds: Int = 120,
    val provisionalDiamonds: Int = 0,
    val honorScore: Int = 100,
    val matchesPlayed: Int = 0,
    val totalKills: Int = 0,
    val totalKnocks: Int = 0,
    val booyahs: Int = 0,
    val selectedMode: GameMode = GameMode.BATTLE_ROYALE_SOLO,
    val activeSeason: SeasonThemeId = SeasonThemeId.IGNITE_CORE,
    val equippedOutfitId: String = "outfit_blaze",
    val equippedWeaponId: String = "wpn_scar_ember",
    val equippedSkillId: String = "skill_dash",
    val equippedPetId: String = "pet_mr_waggor_local",
    val ownedItemIds: Set<String> = setOf(
        "outfit_blaze",
        "wpn_scar_ember",
        "wpn_mp40_tactical",
        "skill_dash",
        "skill_armor",
        "pet_mr_waggor_local"
    ),
    val weaponLevels: Map<String, Int> = mapOf("wpn_scar_ember" to 1, "wpn_mp40_tactical" to 1),
    val supplyCrates: Int = 2,
    val luckRoyaleVouchers: Int = 3,
    val luckRoyalePity: Int = 0,
    val seasonPassOwned: Boolean = false,
    val claimedFreePassTiers: Set<Int> = emptySet(),
    val claimedPremiumPassTiers: Set<Int> = emptySet(),
    val activePresetIndex: Int = 0,
    val presets: List<WeaponPreset> = listOf(
        WeaponPreset(0, "Rush", "outfit_blaze", "wpn_mp40_tactical", "skill_dash", "pet_mr_waggor_local"),
        WeaponPreset(1, "Mid-Range", "outfit_blaze", "wpn_scar_ember", "skill_armor", "pet_mr_waggor_local"),
        WeaponPreset(2, "Festival", "outfit_blaze", "wpn_scar_ember", "skill_dash", "pet_mr_waggor_local")
    ),
    val missionProgress: Map<String, Int> = emptyMap(),
    val claimedMissionIds: Set<String> = emptySet(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val lastSyncMs: Long = 0L,
    val pendingSyncRecords: List<PendingSyncRecord> = emptyList(),
    val processedEventIds: Set<String> = emptySet(),
    val settings: GameSettings = GameSettings(),
    val integrityOk: Boolean = true,
    val lastIntegrityMessage: String = "Local integrity check passed"
) {
    val xpToNextLevel: Int
        get() = 200 + (level - 1) * 75

    val totalDiamondsDisplay: Int
        get() = verifiedDiamonds + provisionalDiamonds

    val seasonPassTier: Int
        get() = ((totalDions / 30) + 1).coerceIn(1, 10)
}

data class UiBannerMessage(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isError: Boolean = false
)

data class GameUiState(
    val destination: AppDestination = AppDestination.LOBBY,
    val previousDestination: AppDestination = AppDestination.LOBBY,
    val profile: PlayerProfile = PlayerProfile(),
    val lastMatchResult: MatchResult? = null,
    val lastRoyalePrize: LuckRoyalePrize? = null,
    val lastCrateRewardText: String? = null,
    val bannerMessage: UiBannerMessage? = null,
    val emoteTriggerCount: Int = 0,
    val showStartupTutorial: Boolean = false
)

data class TutorialItem(
    val badge: String,
    val name: String,
    val description: String,
    val accentHex: Long
)

data class TutorialPage(
    val id: String,
    val tabLabel: String,
    val title: String,
    val subtitle: String,
    val tip: String,
    val items: List<TutorialItem>
)

object GameCatalog {
    val outfits: List<CharacterOutfit> = listOf(
        CharacterOutfit(
            id = "outfit_blaze",
            name = "Ignite Vanguard",
            description = "Standard tactical exo-suit with ember trim.",
            primaryColorHex = 0xFF282E3A,
            accentColorHex = 0xFFFF6D00,
            visorColorHex = 0xFFFFD54F,
            rarity = ItemRarity.STANDARD
        ),
        CharacterOutfit(
            id = "outfit_diwali",
            name = "Diya Sovereign",
            description = "Limited festival crimson & royal gold armor.",
            primaryColorHex = 0xFF4A1025,
            accentColorHex = 0xFFFFB300,
            visorColorHex = 0xFFFFF176,
            rarity = ItemRarity.FESTIVAL,
            festivalSeason = SeasonThemeId.DIWALI_BLAZE
        ),
        CharacterOutfit(
            id = "outfit_frost",
            name = "Glacier Phantom",
            description = "Winter ops cryo-weave coat with ice visor.",
            primaryColorHex = 0xFF102A43,
            accentColorHex = 0xFF00E5FF,
            visorColorHex = 0xFFB2EBF2,
            rarity = ItemRarity.FESTIVAL,
            festivalSeason = SeasonThemeId.WINTER_FROST
        ),
        CharacterOutfit(
            id = "outfit_cyber",
            name = "Neon Ronin",
            description = "Cyber-grid stealth armor with emerald lines.",
            primaryColorHex = 0xFF1B1535,
            accentColorHex = 0xFF00E676,
            visorColorHex = 0xFFEA80FC,
            rarity = ItemRarity.EPIC,
            festivalSeason = SeasonThemeId.CYBER_NEON
        )
    )

    val weapons: List<WeaponSpec> = listOf(
        WeaponSpec(
            id = "wpn_scar_ember",
            name = "SCAR · Ember",
            weaponClass = "AR",
            baseDamage = 26,
            fireRateMs = 155L,
            magazineSize = 30,
            range = 390f,
            spread = 0.055f,
            skinColorHex = 0xFF37474F,
            glowColorHex = 0xFFFF6D00,
            rarity = ItemRarity.STANDARD
        ),
        WeaponSpec(
            id = "wpn_mp40_tactical",
            name = "MP40 · Viper",
            weaponClass = "SMG",
            baseDamage = 19,
            fireRateMs = 95L,
            magazineSize = 28,
            range = 280f,
            spread = 0.11f,
            skinColorHex = 0xFF263238,
            glowColorHex = 0xFF00E676,
            rarity = ItemRarity.RARE
        ),
        WeaponSpec(
            id = "wpn_ak_diya",
            name = "AK47 · Golden Diya",
            weaponClass = "AR",
            baseDamage = 34,
            fireRateMs = 185L,
            magazineSize = 30,
            range = 420f,
            spread = 0.075f,
            skinColorHex = 0xFF5D1D2E,
            glowColorHex = 0xFFFFCA28,
            rarity = ItemRarity.FESTIVAL,
            upgradeGoldBase = 160,
            festivalSeason = SeasonThemeId.DIWALI_BLAZE
        ),
        WeaponSpec(
            id = "wpn_awm_frost",
            name = "AWM · Permafrost",
            weaponClass = "SR",
            baseDamage = 78,
            fireRateMs = 680L,
            magazineSize = 8,
            range = 560f,
            spread = 0.015f,
            skinColorHex = 0xFF0D3B66,
            glowColorHex = 0xFF00E5FF,
            rarity = ItemRarity.FESTIVAL,
            upgradeGoldBase = 200,
            festivalSeason = SeasonThemeId.WINTER_FROST
        ),
        WeaponSpec(
            id = "wpn_m1887_neon",
            name = "M1887 · Pulse",
            weaponClass = "SG",
            baseDamage = 58,
            fireRateMs = 460L,
            magazineSize = 6,
            range = 210f,
            spread = 0.14f,
            skinColorHex = 0xFF2B1B4F,
            glowColorHex = 0xFFD500F9,
            rarity = ItemRarity.EPIC,
            upgradeGoldBase = 180,
            festivalSeason = SeasonThemeId.CYBER_NEON
        )
    )

    val skills: List<CharacterSkill> = listOf(
        CharacterSkill(
            id = "skill_dash",
            name = "Overdrive Sprint",
            isActive = true,
            summary = "Boosts combat movement speed by +18% for crisp repositioning.",
            bonusLabel = "+18% SPEED",
            speedMultiplier = 1.18f
        ),
        CharacterSkill(
            id = "skill_armor",
            name = "Aegis Plating",
            isActive = false,
            summary = "Starts every match with +25 extra tactical shield HP.",
            bonusLabel = "+25 MAX HP",
            shieldBonus = 25
        ),
        CharacterSkill(
            id = "skill_medic",
            name = "Field Triage",
            isActive = true,
            summary = "Medkits restore +20 bonus HP during firefights.",
            bonusLabel = "+20 HEAL",
            healBonus = 20
        ),
        CharacterSkill(
            id = "skill_breaker",
            name = "Tungsten Core",
            isActive = false,
            summary = "Adds +5 flat weapon damage per hit against bots & gloo walls.",
            bonusLabel = "+5 DMG",
            damageBonus = 5
        )
    )

    val pets: List<PetCompanion> = listOf(
        PetCompanion(
            id = "pet_mr_waggor_local",
            name = "GlooBot",
            perkSummary = "Deploys +2 extra Gloo Walls at match start.",
            bodyColorHex = 0xFFCFD8DC,
            accentColorHex = 0xFF00E5FF,
            extraGlooWalls = 2
        ),
        PetCompanion(
            id = "pet_ember_fox",
            name = "Ember Fox",
            perkSummary = "Carries +1 spare Medkit for sustained skirmishes.",
            bodyColorHex = 0xFFFF8A65,
            accentColorHex = 0xFFFFD54F,
            extraMedkits = 1
        ),
        PetCompanion(
            id = "pet_volt_hawk",
            name = "Volt Hawk",
            perkSummary = "Lightweight scout drone granting +8% strafe agility.",
            bodyColorHex = 0xFF7E57C2,
            accentColorHex = 0xFF00E676,
            speedBonus = 0.08f
        )
    )

    val storeOffers: List<StoreOffer> = listOf(
        StoreOffer(
            id = "offer_crate_single",
            title = "Standard Supply Crate",
            description = "Open in Armory for Gold, vouchers, or skins.",
            category = ItemCategory.CRATE,
            rarity = ItemRarity.STANDARD,
            currency = CurrencyType.GOLD,
            price = 250,
            bonusCrates = 1
        ),
        StoreOffer(
            id = "offer_voucher_pack",
            title = "Royale Voucher x2",
            description = "Two Luck Royale draws toward pity 10 guarantee.",
            category = ItemCategory.BUNDLE,
            rarity = ItemRarity.RARE,
            currency = CurrencyType.GOLD,
            price = 450,
            bonusVouchers = 2
        ),
        StoreOffer(
            id = "offer_skill_medic",
            title = "Field Triage Skill",
            description = "Active skill: +20 bonus healing per Medkit.",
            category = ItemCategory.SKILL,
            rarity = ItemRarity.RARE,
            currency = CurrencyType.GOLD,
            price = 600,
            unlockItemId = "skill_medic"
        ),
        StoreOffer(
            id = "offer_skill_breaker",
            title = "Tungsten Core Skill",
            description = "Passive skill: +5 damage per shot.",
            category = ItemCategory.SKILL,
            rarity = ItemRarity.EPIC,
            currency = CurrencyType.GOLD,
            price = 800,
            unlockItemId = "skill_breaker"
        ),
        StoreOffer(
            id = "offer_pet_fox",
            title = "Ember Fox Pet",
            description = "Starts every match with +1 bonus Medkit.",
            category = ItemCategory.PET,
            rarity = ItemRarity.RARE,
            currency = CurrencyType.GOLD,
            price = 700,
            unlockItemId = "pet_ember_fox"
        ),
        StoreOffer(
            id = "offer_pet_hawk",
            title = "Volt Hawk Pet",
            description = "Scout companion granting +8% movement speed.",
            category = ItemCategory.PET,
            rarity = ItemRarity.EPIC,
            currency = CurrencyType.DIAMOND,
            price = 90,
            unlockItemId = "pet_volt_hawk"
        ),
        StoreOffer(
            id = "offer_ak_diya",
            title = "AK47 · Golden Diya",
            description = "Limited Festival Rifle skin with high damage.",
            category = ItemCategory.WEAPON_SKIN,
            rarity = ItemRarity.FESTIVAL,
            currency = CurrencyType.DIAMOND,
            price = 110,
            unlockItemId = "wpn_ak_diya",
            festivalSeason = SeasonThemeId.DIWALI_BLAZE
        ),
        StoreOffer(
            id = "offer_outfit_diwali",
            title = "Diya Sovereign Bundle",
            description = "Festival outfit + 1 bonus supply crate.",
            category = ItemCategory.BUNDLE,
            rarity = ItemRarity.FESTIVAL,
            currency = CurrencyType.DIAMOND,
            price = 140,
            unlockItemId = "outfit_diwali",
            bonusCrates = 1,
            festivalSeason = SeasonThemeId.DIWALI_BLAZE
        ),
        StoreOffer(
            id = "offer_outfit_frost",
            title = "Glacier Phantom Set",
            description = "Winter Frost cryo-weave armor + 1 voucher.",
            category = ItemCategory.CHARACTER_OUTFIT,
            rarity = ItemRarity.FESTIVAL,
            currency = CurrencyType.DIAMOND,
            price = 140,
            unlockItemId = "outfit_frost",
            bonusVouchers = 1,
            festivalSeason = SeasonThemeId.WINTER_FROST
        ),
        StoreOffer(
            id = "offer_awm_frost",
            title = "AWM · Permafrost",
            description = "Precision sniper rifle with ice-core barrel.",
            category = ItemCategory.WEAPON_SKIN,
            rarity = ItemRarity.FESTIVAL,
            currency = CurrencyType.DIAMOND,
            price = 130,
            unlockItemId = "wpn_awm_frost",
            festivalSeason = SeasonThemeId.WINTER_FROST
        ),
        StoreOffer(
            id = "offer_m1887_neon",
            title = "M1887 · Pulse",
            description = "Close-range cyber shotgun built for Clash Squad.",
            category = ItemCategory.WEAPON_SKIN,
            rarity = ItemRarity.EPIC,
            currency = CurrencyType.GOLD,
            price = 950,
            unlockItemId = "wpn_m1887_neon",
            festivalSeason = SeasonThemeId.CYBER_NEON
        ),
        StoreOffer(
            id = "offer_outfit_cyber",
            title = "Neon Ronin Armor",
            description = "Cyber Neon stealth armor with emerald accents.",
            category = ItemCategory.CHARACTER_OUTFIT,
            rarity = ItemRarity.EPIC,
            currency = CurrencyType.DIAMOND,
            price = 120,
            unlockItemId = "outfit_cyber",
            festivalSeason = SeasonThemeId.CYBER_NEON
        )
    )

    val luckRoyalePool: List<LuckRoyalePrize> = listOf(
        LuckRoyalePrize("lr_gold_200", "200 Gold Coins", ItemRarity.STANDARD, goldGrant = 200),
        LuckRoyalePrize("lr_gold_350", "350 Gold Coins", ItemRarity.STANDARD, goldGrant = 350),
        LuckRoyalePrize("lr_voucher", "1 Royale Voucher", ItemRarity.RARE, voucherGrant = 1),
        LuckRoyalePrize("lr_diamonds_25", "25 Provisional Diamonds", ItemRarity.RARE, diamondGrant = 25),
        LuckRoyalePrize("lr_m1887", "M1887 · Pulse", ItemRarity.EPIC, unlockItemId = "wpn_m1887_neon"),
        LuckRoyalePrize("lr_ak_diya", "AK47 · Golden Diya", ItemRarity.FESTIVAL, unlockItemId = "wpn_ak_diya"),
        LuckRoyalePrize("lr_frost_outfit", "Glacier Phantom", ItemRarity.FESTIVAL, unlockItemId = "outfit_frost"),
        LuckRoyalePrize("lr_cyber_outfit", "Neon Ronin", ItemRarity.EPIC, unlockItemId = "outfit_cyber")
    )

    val localMissions: List<LocalMission> = listOf(
        LocalMission("m_play_1", "Complete 1 Local Match", 1, MissionKind.MATCHES_PLAYED, 150, 15, 90),
        LocalMission("m_knock_3", "Score 3 Knockdowns (+5 each)", 3, MissionKind.KNOCKS, 180, 15, 110),
        LocalMission("m_kill_5", "Confirm 5 Eliminations (+10 each)", 5, MissionKind.KILLS, 240, 25, 140),
        LocalMission("m_dions_60", "Earn 60 Total Dions", 60, MissionKind.DIONS_EARNED, 300, 35, 180)
    )

    val seasonPassTiers: List<SeasonPassTier> = listOf(
        SeasonPassTier(1, 0, "150 Gold", 150, premiumLabel = "25 Diamonds", premiumDiamonds = 25),
        SeasonPassTier(2, 30, "1 Voucher", 0, 1, "200 Gold", premiumGold = 200),
        SeasonPassTier(3, 60, "200 Gold", 200, premiumLabel = "30 Diamonds", premiumDiamonds = 30),
        SeasonPassTier(4, 90, "1 Voucher", 0, 1, "AK47 · Golden Diya", premiumItemId = "wpn_ak_diya"),
        SeasonPassTier(5, 120, "300 Gold", 300, premiumLabel = "40 Diamonds", premiumDiamonds = 40),
        SeasonPassTier(6, 150, "2 Vouchers", 0, 2, "Glacier Phantom", premiumItemId = "outfit_frost"),
        SeasonPassTier(7, 180, "350 Gold", 350, premiumLabel = "50 Diamonds", premiumDiamonds = 50),
        SeasonPassTier(8, 210, "400 Gold", 400, premiumLabel = "Neon Ronin", premiumItemId = "outfit_cyber")
    )

    val fairPlaySections: List<Pair<String, List<String>>> = listOf(
        "Integrity & Anti-Tamper" to listOf(
            "No modified APKs, OBB edits, or model replacements.",
            "No macros, auto-clickers, app cloners, or anti-cheat bypasses.",
            "No glitch exploitation or tampering with local currency records.",
            "Provisional offline diamonds are capped and verified via checksum reconciliation."
        ),
        "Match Conduct & Honor Score" to listOf(
            "Avoid AFK idling or early match exits to protect your Honor Score (0–100).",
            "Early exit in non-training modes deducts 8 Honor Score points.",
            "Honor Score below 70 restricts Battle Royale modes until restored via clean matches.",
            "Self-knocks and environmental hazards award exactly 0 Dions."
        ),
        "Tournament Rules" to listOf(
            "Approved mobile hardware with stock, unmodified OS required.",
            "Locked rosters and fixed 10 Kill / 5 Knock scoring apply.",
            "Admin rulings are final on disputes, disconnections, or replays."
        ),
        "Strict Offline Privacy Scope" to listOf(
            "Zero social hubs, zero friend lists, zero guilds, and zero chat/voice systems.",
            "Zero account linking or external sign-in binding.",
            "All match simulation and settings stay locally on your device."
        )
    )

    val tutorialPages: List<TutorialPage> = listOf(
        TutorialPage(
            id = "lobby",
            tabLabel = "LOBBY",
            title = "Lobby & Navigation Names",
            subtitle = "Every bar, tile, and button on your home screen explained",
            tip = "Tap the Hero Stage to play a quick emote preview anytime. You can reopen this Guide from the top GUIDE button.",
            items = listOf(
                TutorialItem("TOP", "Level & Callsign", "Shows your rank level, callsign, and XP bar to the next level.", 0xFFFF8F00),
                TutorialItem("TOP", "Dions / Gold / Diamonds", "Dions = match score (+10K/+5N). Gold = upgrades & crates. Diamonds = skins & Royale.", 0xFF00E5FF),
                TutorialItem("TOP", "Sync Status Pill", "Shows Offline/Synced local integrity status. Tap to verify & save rewards.", 0xFF00E676),
                TutorialItem("TOP", "Guide · Music · Settings", "Named top-right icon buttons: reopen Tutorial, mute synth music, or open Settings.", 0xFFFFD54F),
                TutorialItem("LEFT", "Season Theme Chips", "Switch live themes: Ignite Core, Diwali Blaze, Winter Frost, or Cyber Neon.", 0xFFFF6D00),
                TutorialItem("LEFT", "Loadout · Store · Royale · Rules", "Quick tiles for weapons/outfits, shop offers, Luck Royale spins, and Honor Rules.", 0xFF64FFDA),
                TutorialItem("RIGHT", "Missions · Modes · START", "Claim daily rewards, tap Modes to switch arena, and tap START to drop in.", 0xFFFF5252),
                TutorialItem("CENTER", "Hero Character Stage", "Displays your equipped Outfit, Weapon, and Pet. Tap it to trigger an Emote.", 0xFFEA80FC)
            )
        ),
        TutorialPage(
            id = "combat",
            tabLabel = "CONTROLS",
            title = "In-Match HUD & Control Names",
            subtitle = "Know every button before you land in the arena",
            tip = "Keep 'Control Names & Labels' ON in Settings (or below) to display text names directly on every icon and joystick.",
            items = listOf(
                TutorialItem("LEFT", "MOVE Joystick", "Drag with your left thumb to sprint, strafe, and dodge enemy shots.", 0xFFFF8F00),
                TutorialItem("RIGHT", "FIRE Button", "Tap or hold to shoot your equipped weapon. Optional Left Fire available in Settings.", 0xFFFF3D57),
                TutorialItem("RIGHT", "SCOPE Button", "Toggle zoom reticle for tighter mid-range and long-range shots.", 0xFF00E5FF),
                TutorialItem("RIGHT", "GRN (Grenade Wheel)", "Tap to open Frag, Smoke, or Flashbang throwables and clear cover.", 0xFFFF7043),
                TutorialItem("RIGHT", "GLOO (Gloo Wall)", "Drop instant tactical shield cover to block incoming bullets.", 0xFF26C6DA),
                TutorialItem("RIGHT", "MED (Medkit)", "Heal yourself back up when behind a Gloo Wall or cover.", 0xFF00E676),
                TutorialItem("LOWER", "STANCE · JUMP · RLD", "Cycle Stand / Crouch / Prone, leap hazards with JUMP, or refill ammo with RLD.", 0xFFFFD54F),
                TutorialItem("TOP", "EXIT · DIONS · ALIVE · MAP", "Top bar tracks live Dions, Kills, Knocks, timer, survivors, and rotating Safe-Zone MAP.", 0xFFB388FF)
            )
        ),
        TutorialPage(
            id = "scoring",
            tabLabel = "SCORING",
            title = "Dion Rules & Game Modes",
            subtitle = "How points, Honor Score, and offline modes work",
            tip = "Your first few seconds after spawning include a cyan Spawn Shield—use it to spot hazards and enemies safely.",
            items = listOf(
                TutorialItem("+10", "Elimination (Kill)", "Finishing an opponent awards +10 Dions plus Gold and XP.", 0xFFFF3D57),
                TutorialItem("+5", "Knockdown", "Knocking an opponent awards +5 Dions. You keep +5 even if a teammate finishes them.", 0xFFFFAB00),
                TutorialItem("0", "Self-Knock & Hazards", "Self damage, lava/zone hazards, and friendly errors give exactly 0 Dions.", 0xFF90A4AE),
                TutorialItem("100", "Honor Score", "Clean matches keep Honor at 100. Leaving non-training matches early costs 8 Honor.", 0xFF00E676),
                TutorialItem("MODE", "BR Solo / Squad Bots", "Classic Battle Royale survival against AI bots with shrinking safe zones.", 0xFFFF8F00),
                TutorialItem("MODE", "Training Ground", "Infinite ammo practice arena to test weapons, sensitivity, and Gloo Walls.", 0xFF00E5FF),
                TutorialItem("MODE", "2P Offline Duel", "Two players on one device: Player 1 & Player 2 each get MOVE, FIRE, MED & GLOO.", 0xFFEA80FC),
                TutorialItem("MODE", "Local Hotspot / LAN", "Private-IP Wi-Fi room play between nearby devices — completely offline from the web.", 0xFFFFD54F)
            )
        ),
        TutorialPage(
            id = "gear",
            tabLabel = "GEAR",
            title = "Loadout, Store & Settings Names",
            subtitle = "Customize every weapon, preset, HUD button, and startup tip",
            tip = "Toggle 'Show Tutorial on Startup' at the bottom of this guide or inside Settings → Basic anytime.",
            items = listOf(
                TutorialItem("ARMORY", "Presets (Rush / Mid / Fest)", "Save 3 quick combinations of Outfit, Weapon, Active Skill, and Pet.", 0xFF00E5FF),
                TutorialItem("ARMORY", "Weapon Upgrades", "Spend Gold to level up your weapons for stronger damage and faster control.", 0xFFFF8F00),
                TutorialItem("ARMORY", "Supply Crates", "Open earned crates inside Loadout for Gold, vouchers, and bonus gear.", 0xFFFFD54F),
                TutorialItem("STORE", "Shop & Luck Royale", "Buy outfits/skins with Gold or Diamonds; hard-pity guarantees a top prize!", 0xFFEA80FC),
                TutorialItem("STORE", "Season Pass Tiers", "Earn Dions in matches to unlock Free and Premium Season Pass rewards.", 0xFF00E676),
                TutorialItem("SETUP", "Custom HUD Drag Pad", "Settings → Custom HUD lets you drag and reposition every combat button.", 0xFF26C6DA),
                TutorialItem("SETUP", "Sensitivity & Audio", "Tune General/Red-Dot/2x/4x aim, Music, SFX, Haptics, and FPS (30–120).", 0xFFFF7043),
                TutorialItem("SETUP", "Anti-Crash Shield", "View Rules & Fair-Play for local crash-guard health (zero data uploaded).", 0xFFB388FF)
            )
        )
    )

    fun outfitById(id: String): CharacterOutfit =
        outfits.firstOrNull { it.id == id } ?: outfits.first()

    fun weaponById(id: String): WeaponSpec =
        weapons.firstOrNull { it.id == id } ?: weapons.first()

    fun skillById(id: String): CharacterSkill =
        skills.firstOrNull { it.id == id } ?: skills.first()

    fun petById(id: String): PetCompanion =
        pets.firstOrNull { it.id == id } ?: pets.first()
}
