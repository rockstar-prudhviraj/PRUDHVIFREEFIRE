package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.prudhviraj.prudhvidionstrike.data.AntiCrashGuard
import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.data.LanTeamMode
import com.prudhviraj.prudhvidionstrike.data.LocalLanMultiplayerEngine
import com.prudhviraj.prudhvidionstrike.data.SafeAudioFeedback
import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.ui.components.CrosshairIcon
import com.prudhviraj.prudhvidionstrike.ui.components.DionCrestIcon
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private enum class Stance(val label: String, val speedMul: Float, val radiusMul: Float) {
    STAND("STAND", 1.0f, 1.0f),
    CROUCH("CROUCH", 0.72f, 0.85f),
    PRONE("PRONE", 0.45f, 0.72f)
}

private enum class GrenadeType(val label: String, val radius: Float, val damage: Float, val color: Long) {
    FRAG("FRAG", 98f, 68f, 0xFFFF5252),
    FLASH("FLASH", 115f, 18f, 0xFFFFF59D),
    SMOKE("SMOKE", 125f, 0f, 0xFFB0BEC5)
}

private class CombatBot(
    val id: String,
    val isAlly: Boolean,
    var x: Float,
    var y: Float,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var knocked: Boolean = false,
    var knockTimer: Float = 0f,
    var knockerId: String? = null,
    var alive: Boolean = true,
    var shootCooldown: Float = 1.2f,
    var moveAngle: Float = 0f,
    var respawnTimer: Float = 0f,
    var hitFlash: Float = 0f,
    var flashBlindTimer: Float = 0f
)

private class Bullet(
    val ownerId: String,
    val isAllySide: Boolean,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float,
    var life: Float
)

private class CoverBlock(val x: Float, val y: Float, val w: Float, val h: Float)

private class GlooWall(var x: Float, var y: Float, val angle: Float, var hp: Float = 160f, var life: Float = 18f)

private class HazardZone(val x: Float, val y: Float, val radius: Float)

private class LootPickup(val x: Float, val y: Float, val kind: String, var collected: Boolean = false)

private class ThrownGrenade(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val type: GrenadeType,
    var fuse: Float = 1.05f
)

private class ExplosionEffect(val x: Float, val y: Float, val radius: Float, val color: Color, var life: Float = 0.5f, val isSmoke: Boolean = false)

private class DamagePop(var x: Float, var y: Float, val color: Color, var life: Float = 0.65f)

private data class EventToast(val id: Long, val title: String, val subtitle: String, val colorHex: Long)

@Composable
fun MatchArenaScreen(
    profile: PlayerProfile,
    mode: GameMode,
    audio: SafeAudioFeedback,
    lanEngine: LocalLanMultiplayerEngine,
    onMatchFinished: (
        durationSec: Int,
        placement: Int,
        totalParticipants: Int,
        kills: Int,
        knocks: Int,
        teammateFinishesOnMyKnocks: Int,
        selfOrHazards: Int,
        earlyExit: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val haptics = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val s = profile.settings
    val weapon = remember(profile.equippedWeaponId) { GameCatalog.weaponById(profile.equippedWeaponId) }
    val weaponLv = profile.weaponLevels[weapon.id] ?: 1
    val skill = remember(profile.equippedSkillId) { GameCatalog.skillById(profile.equippedSkillId) }
    val pet = remember(profile.equippedPetId) { GameCatalog.petById(profile.equippedPetId) }
    val outfit = remember(profile.equippedOutfitId) { GameCatalog.outfitById(profile.equippedOutfitId) }
    val lanStatus by lanEngine.status.collectAsState()
    val lanPeer by lanEngine.peerState.collectAsState()
    val isLanMode = mode == GameMode.LAN_HOTSPOT_VERSUS
    val peerIsAlly = lanStatus.roomConfig.teamMode == LanTeamMode.COOP_WITH_BOTS
    val (effEnemyBots, effAllyBots) = remember(mode, lanStatus.roomConfig, lanStatus.peerConnected) {
        if (isLanMode) {
            lanStatus.roomConfig.computeEffectiveBots(lanStatus.peerConnected)
        } else {
            mode.enemyBots to mode.allyBots
        }
    }

    val arenaR = mode.arenaRadius
    val maxPlayerHp = 100f + skill.shieldBonus.toFloat()
    val playerMoveSpeed = 200f * skill.speedMultiplier * (1f + pet.speedBonus)
    val weaponDmg = (weapon.baseDamage + (weaponLv - 1) * 2 + skill.damageBonus).toFloat()

    // Mutable world entities kept inside remember (zero allocations per recomposition)
    val covers = remember(mode) {
        listOf(
            CoverBlock(-220f, -180f, 110f, 34f),
            CoverBlock(130f, -150f, 96f, 38f),
            CoverBlock(-180f, 160f, 120f, 36f),
            CoverBlock(150f, 150f, 40f, 110f),
            CoverBlock(-340f, -20f, 42f, 115f),
            CoverBlock(310f, -50f, 42f, 100f),
            CoverBlock(-40f, -330f, 100f, 34f),
            CoverBlock(-35f, 310f, 96f, 34f)
        )
    }

    val hazards = remember(mode) {
        val base = mutableListOf(
            HazardZone(-120f, -20f, 46f),
            HazardZone(220f, 40f, 46f)
        )
        if (mode == GameMode.CUSTOM_CRAFTLAND) {
            base.add(HazardZone(0f, -210f, 52f))
            base.add(HazardZone(-240f, 240f, 52f))
        }
        base
    }

    val bots = remember(mode, effEnemyBots, effAllyBots, lanStatus.roomConfig.matchSeed) {
        val spawnRng = if (isLanMode) Random(lanStatus.roomConfig.matchSeed) else Random
        val list = mutableListOf<CombatBot>()
        for (i in 0 until effEnemyBots) {
            val angle = (i.toFloat() / effEnemyBots.coerceAtLeast(1)) * (2f * PI.toFloat())
            val dist = (arenaR * 0.58f) + spawnRng.nextFloat() * (arenaR * 0.30f)
            list.add(
                CombatBot(
                    id = "enemy_$i",
                    isAlly = false,
                    x = cos(angle) * dist,
                    y = sin(angle) * dist,
                    shootCooldown = 1.8f + spawnRng.nextFloat() * 1.4f,
                    moveAngle = angle + PI.toFloat()
                )
            )
        }
        for (i in 0 until effAllyBots) {
            val angle = (i.toFloat() / effAllyBots.coerceAtLeast(1)) * (2f * PI.toFloat())
            list.add(
                CombatBot(
                    id = "ally_$i",
                    isAlly = true,
                    x = cos(angle) * 90f,
                    y = sin(angle) * 90f,
                    maxHp = 135f,
                    hp = 135f,
                    moveAngle = angle
                )
            )
        }
        list
    }

    val loots = remember(mode) {
        mutableListOf(
            LootPickup(-280f, -240f, "MED"),
            LootPickup(260f, -220f, "GLOO"),
            LootPickup(-260f, 250f, "GLOO"),
            LootPickup(290f, 240f, "MED"),
            LootPickup(40f, -120f, "GLOO")
        )
    }

    val bullets = remember(mode) { mutableListOf<Bullet>() }
    val glooWalls = remember(mode) { mutableListOf<GlooWall>() }
    val grenades = remember(mode) { mutableListOf<ThrownGrenade>() }
    val explosions = remember(mode) { mutableListOf<ExplosionEffect>() }
    val damagePops = remember(mode) { mutableListOf<DamagePop>() }

    // Reactive HUD state (primitive state holders avoid boxing & GC churn at 60 FPS)
    var playerX by remember { mutableFloatStateOf(0f) }
    var playerY by remember { mutableFloatStateOf(0f) }
    var playerAim by remember { mutableFloatStateOf(0f) }
    var playerHp by remember { mutableFloatStateOf(maxPlayerHp) }
    var spawnShieldTimer by remember { mutableFloatStateOf(if (mode.isTraining) 0f else 3.5f) }
    var ammo by remember { mutableIntStateOf(weapon.magazineSize) }
    var reloadTimer by remember { mutableFloatStateOf(0f) }
    var glooCount by remember { mutableIntStateOf(3 + pet.extraGlooWalls) }
    var medkitCount by remember { mutableIntStateOf(2 + pet.extraMedkits) }
    var grenadeCount by remember { mutableIntStateOf(3) }
    var selectedGrenade by remember { mutableStateOf(GrenadeType.FRAG) }
    var showGrenadeWheel by remember { mutableStateOf(false) }
    var scoped by remember { mutableStateOf(false) }
    var stance by remember { mutableStateOf(Stance.STAND) }
    var jumpOffset by remember { mutableFloatStateOf(0f) }
    var jumpVel by remember { mutableFloatStateOf(0f) }
    var healTimer by remember { mutableFloatStateOf(0f) }
    var safeZoneRadius by remember { mutableFloatStateOf(arenaR) }

    var kills by remember { mutableIntStateOf(0) }
    var knocks by remember { mutableIntStateOf(0) }
    var teammateFinishes by remember { mutableIntStateOf(0) }
    var selfHazards by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var fireCooldown by remember { mutableFloatStateOf(0f) }
    var hazardCooldown by remember { mutableFloatStateOf(0f) }
    var lanSyncTimer by remember { mutableFloatStateOf(0f) }

    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }
    var firingHeld by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var matchEnded by remember { mutableStateOf(false) }
    var tickCounter by remember { mutableLongStateOf(0L) }

    var activeToast by remember { mutableStateOf<EventToast?>(null) }
    var toastCounter by remember { mutableLongStateOf(1L) }

    fun emitToast(title: String, subtitle: String, colorHex: Long) {
        activeToast = EventToast(toastCounter++, title, subtitle, colorHex)
    }

    LaunchedEffect(activeToast?.id) {
        if (activeToast != null) {
            kotlinx.coroutines.delay(1900L)
            activeToast = null
        }
    }

    // Pause cleanly if app goes into background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !matchEnded) {
                paused = true
                firingHeld = false
                joyX = 0f
                joyY = 0f
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun finishMatch(won: Boolean, earlyExit: Boolean) {
        if (matchEnded) return
        matchEnded = true
        val aliveEnemies = bots.count { !it.isAlly && it.alive }
        val placement = if (won) 1 else (aliveEnemies + 1).coerceAtLeast(2)
        val totalParticipants = bots.size + 1 + (if (lanStatus.peerConnected) 1 else 0)
        onMatchFinished(
            elapsedSec.toInt().coerceAtLeast(1),
            placement,
            totalParticipants,
            kills,
            knocks,
            teammateFinishes,
            selfHazards,
            earlyExit
        )
    }

    fun firePlayerShot() {
        if (paused || matchEnded) return
        if (reloadTimer > 0f) return
        if (ammo <= 0) {
            reloadTimer = 1.1f
            return
        }
        val aimAssistTarget = if (s.aimAssistEnabled) {
            bots.filter { !it.isAlly && it.alive }
                .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                ?.takeIf { hypot(it.x - playerX, it.y - playerY) <= weapon.range * (if (scoped) 1.35f else 1.05f) }
        } else null

        val baseAngle = if (aimAssistTarget != null) {
            atan2(aimAssistTarget.y - playerY, aimAssistTarget.x - playerX)
        } else {
            playerAim
        }
        playerAim = baseAngle

        val spread = if (scoped) weapon.spread * 0.35f else weapon.spread
        val shotAngle = baseAngle + (Random.nextFloat() - 0.5f) * 2f * spread
        val speed = 820f
        if (bullets.size >= 80) bullets.removeAt(0)
        bullets.add(
            Bullet(
                ownerId = "player",
                isAllySide = true,
                x = playerX + cos(shotAngle) * 22f,
                y = playerY + sin(shotAngle) * 22f,
                vx = cos(shotAngle) * speed,
                vy = sin(shotAngle) * speed,
                damage = weaponDmg,
                life = (weapon.range * (if (scoped) 1.35f else 1f)) / speed
            )
        )
        if (!mode.isTraining) ammo--
        if (ammo == 0 && !mode.isTraining) reloadTimer = 1.15f
        fireCooldown = weapon.fireRateMs / 1000f
        audio.playShotCue(s.sfxEnabled, s.sfxVolume, weapon.weaponClass)
        if (s.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun deployGlooWall() {
        if (paused || matchEnded || glooCount <= 0) return
        glooCount--
        if (glooWalls.size >= 24) glooWalls.removeAt(0)
        val gx = (playerX + cos(playerAim) * 52f).coerceIn(-arenaR + 24f, arenaR - 24f)
        val gy = (playerY + sin(playerAim) * 52f).coerceIn(-arenaR + 24f, arenaR - 24f)
        glooWalls.add(GlooWall(gx, gy, playerAim))
        audio.playGlooDeployCue(s.sfxEnabled, s.sfxVolume)
        emitToast("GLOO WALL", "Cover deployed!", 0xFF00E5FF)
    }

    fun throwGrenade() {
        if (paused || matchEnded || grenadeCount <= 0) return
        grenadeCount--
        showGrenadeWheel = false
        val speed = 340f
        grenades.add(
            ThrownGrenade(
                x = playerX + cos(playerAim) * 18f,
                y = playerY + sin(playerAim) * 18f,
                vx = cos(playerAim) * speed,
                vy = sin(playerAim) * speed,
                type = selectedGrenade
            )
        )
        audio.playUiClick(s.sfxEnabled, s.sfxVolume)
    }

    fun startMedkit() {
        if (paused || matchEnded || medkitCount <= 0 || playerHp >= maxPlayerHp || healTimer > 0f) return
        medkitCount--
        healTimer = 1.3f
        audio.playHealCue(s.sfxEnabled, s.sfxVolume)
    }

    fun triggerJump() {
        if (paused || matchEnded) return
        if (jumpOffset <= 1f && jumpVel == 0f) {
            stance = Stance.STAND
            jumpVel = 240f
        }
    }

    fun handleBotDamage(bot: CombatBot, dmg: Float, attackerId: String, isHazard: Boolean) {
        if (!bot.alive) return
        bot.hp -= dmg
        bot.hitFlash = 0.16f
        if (s.showDamageNumbers) {
            if (damagePops.size >= 40) damagePops.removeAt(0)
            damagePops.add(
                DamagePop(
                    x = bot.x + (Random.nextFloat() - 0.5f) * 20f,
                    y = bot.y - 20f,
                    color = if (attackerId == "player") Color(0xFFFFEA00) else Color.White
                )
            )
        }
        if (bot.hp <= 0f) {
            if (!bot.knocked && !bot.isAlly) {
                bot.knocked = true
                bot.hp = 45f
                bot.knockTimer = 11f
                bot.knockerId = attackerId
                if (attackerId == "player" && !isHazard) {
                    val dions = GameRulesEngine.evaluateKnockdown("player", bot.id, isHazard = false)
                    if (dions > 0) {
                        knocks++
                        audio.playKnockCue(s.sfxEnabled, s.sfxVolume)
                        if (s.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        emitToast("+5 DIONS", "KNOCKDOWN CONFIRMED", 0xFF00E5FF)
                    }
                }
            } else {
                // Confirmed elimination
                bot.alive = false
                bot.respawnTimer = if (mode.isTraining) 2.5f else 0f
                if (!bot.isAlly) {
                    val credit = GameRulesEngine.evaluateElimination(
                        originalKnockerId = bot.knockerId,
                        finisherId = attackerId,
                        targetId = bot.id,
                        isHazard = isHazard
                    )
                    if (attackerId == "player" && !isHazard) {
                        kills++
                        audio.playKillCue(s.sfxEnabled, s.sfxVolume)
                        if (s.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        emitToast("+10 DIONS", "ELIMINATION CONFIRMED!", 0xFFFF3D57)
                    } else if (bot.knockerId == "player" && attackerId != "player" && !isHazard) {
                        teammateFinishes++
                        emitToast("+5 KEPT", "TEAMMATE FINISHED YOUR KNOCK", 0xFF00E676)
                    }
                    // Drop credit used logically (always verified)
                    if (credit.finisherDions == 0 && isHazard && bot.knockerId == "player") {
                        emitToast("0 DIONS", "HAZARD ELIMINATION", 0xFFB0BEC5)
                    }
                }
            }
        }
    }

    // Main 60 FPS safe simulation loop
    LaunchedEffect(mode) {
        var lastNanos = 0L
        while (!matchEnded) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
                lastNanos = nanos
                if (paused) return@withFrameNanos

                elapsedSec += dt
                if (!mode.isTraining) {
                    val progress = (elapsedSec / mode.matchDurationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
                    safeZoneRadius = (arenaR * (1f - progress * 0.72f)).coerceAtLeast(140f)
                }

                // Cooldowns & timers
                if (spawnShieldTimer > 0f) spawnShieldTimer = (spawnShieldTimer - dt).coerceAtLeast(0f)
                if (fireCooldown > 0f) fireCooldown -= dt
                if (hazardCooldown > 0f) hazardCooldown -= dt
                if (reloadTimer > 0f) {
                    reloadTimer -= dt
                    if (reloadTimer <= 0f) ammo = weapon.magazineSize
                }
                if (healTimer > 0f) {
                    healTimer -= dt
                    if (healTimer <= 0f) {
                        playerHp = (playerHp + 45f + skill.healBonus).coerceAtMost(maxPlayerHp)
                        emitToast("HEALED", "+${45 + skill.healBonus} HP", 0xFF00E676)
                    }
                }
                if (jumpOffset > 0f || jumpVel != 0f) {
                    jumpOffset += jumpVel * dt
                    jumpVel -= 780f * dt
                    if (jumpOffset <= 0f) {
                        jumpOffset = 0f
                        jumpVel = 0f
                    }
                }

                // Move player
                val mag = hypot(joyX, joyY).coerceAtMost(1f)
                if (mag > 0.05f) {
                    val nx = joyX / mag
                    val ny = joyY / mag
                    val spd = playerMoveSpeed * stance.speedMul * dt
                    val nextX = (playerX + nx * spd).coerceIn(-arenaR + 24f, arenaR - 24f)
                    val nextY = (playerY + ny * spd).coerceIn(-arenaR + 24f, arenaR - 24f)
                    val blocked = covers.any {
                        nextX > it.x - 16f && nextX < it.x + it.w + 16f &&
                            nextY > it.y - 16f && nextY < it.y + it.h + 16f
                    }
                    if (!blocked) {
                        playerX = nextX
                        playerY = nextY
                    }
                    playerAim = atan2(ny, nx)
                }

                // Auto pickup loot
                if (s.autoPickupEnabled) {
                    loots.forEach { loot ->
                        if (!loot.collected && hypot(loot.x - playerX, loot.y - playerY) < 42f) {
                            loot.collected = true
                            if (loot.kind == "MED") {
                                medkitCount++
                                emitToast("+1 MEDKIT", "Picked up", 0xFF00E676)
                            } else {
                                glooCount++
                                emitToast("+1 GLOO WALL", "Picked up", 0xFF00E5FF)
                            }
                        }
                    }
                }

                // Hazard zones (Self-Knock / Hazard = 0 Dions!)
                if (hazardCooldown <= 0f) {
                    val inHazard = hazards.any { hypot(playerX - it.x, playerY - it.y) <= it.radius }
                    if (inHazard) {
                        hazardCooldown = 1.25f
                        playerHp -= 10f
                        selfHazards++
                        audio.playHazardCue(s.sfxEnabled, s.sfxVolume)
                        emitToast("0 DIONS · HAZARD", "Leave danger zone!", 0xFFFF9100)
                    } else if (hypot(playerX, playerY) > safeZoneRadius) {
                        hazardCooldown = 1.1f
                        playerHp -= 6f
                        selfHazards++
                        emitToast("0 DIONS · STORM", "Move inside safe zone!", 0xFFEA80FC)
                    }
                }

                // Auto-fire if held
                if (firingHeld && fireCooldown <= 0f) {
                    firePlayerShot()
                }

                // Optional LAN state sync pulse (strictly local IP)
                if (lanStatus.peerConnected) {
                    lanSyncTimer += dt
                    if (lanSyncTimer >= 0.12f) {
                        lanSyncTimer = 0f
                        AntiCrashGuard.safeLaunch("MatchArena.lanSend") {
                            lanEngine.sendState(playerX, playerY, playerHp, kills, knocks)
                        }
                    }
                }

                // Update Bots AI
                for (bot in bots) {
                    if (bot.hitFlash > 0f) bot.hitFlash -= dt
                    if (bot.flashBlindTimer > 0f) bot.flashBlindTimer -= dt
                    if (!bot.alive) {
                        if (mode.isTraining && !bot.isAlly) {
                            bot.respawnTimer -= dt
                            if (bot.respawnTimer <= 0f) {
                                bot.alive = true
                                bot.knocked = false
                                bot.knockerId = null
                                bot.hp = bot.maxHp
                                val a = Random.nextFloat() * 2f * PI.toFloat()
                                bot.x = cos(a) * 260f
                                bot.y = sin(a) * 260f
                            }
                        }
                        continue
                    }

                    if (bot.knocked) {
                        bot.knockTimer -= dt
                        if (bot.knockTimer <= 0f) {
                            handleBotDamage(bot, 999f, bot.knockerId ?: "player", false)
                        }
                        continue
                    }

                    // Keep bots inside safe zone and move gently
                    val targetX: Float
                    val targetY: Float
                    val distToCenter = hypot(bot.x, bot.y)
                    if (distToCenter > safeZoneRadius * 0.88f) {
                        bot.moveAngle = atan2(-bot.y, -bot.x)
                    } else if (Random.nextFloat() < 0.015f) {
                        bot.moveAngle += (Random.nextFloat() - 0.5f) * 1.4f
                    }

                    if (bot.isAlly) {
                        // Allies prioritize finishing knocked enemies or fighting nearest enemy
                        val knockedTarget = bots.firstOrNull { !it.isAlly && it.alive && it.knocked }
                        val nearestEnemy = knockedTarget ?: bots.filter { !it.isAlly && it.alive }
                            .minByOrNull { hypot(it.x - bot.x, it.y - bot.y) }
                        if (nearestEnemy != null) {
                            targetX = nearestEnemy.x
                            targetY = nearestEnemy.y
                            val d = hypot(targetX - bot.x, targetY - bot.y)
                            val ang = atan2(targetY - bot.y, targetX - bot.x)
                            if (d > 170f) {
                                bot.x = (bot.x + cos(ang) * 98f * dt).coerceIn(-arenaR + 28f, arenaR - 28f)
                                bot.y = (bot.y + sin(ang) * 98f * dt).coerceIn(-arenaR + 28f, arenaR - 28f)
                            }
                            bot.shootCooldown -= dt
                            if (bot.shootCooldown <= 0f && d < 340f) {
                                bot.shootCooldown = 0.72f
                                if (bullets.size >= 80) bullets.removeAt(0)
                                bullets.add(
                                    Bullet(
                                        ownerId = bot.id,
                                        isAllySide = true,
                                        x = bot.x,
                                        y = bot.y,
                                        vx = cos(ang) * 600f,
                                        vy = sin(ang) * 600f,
                                        damage = 19f,
                                        life = 0.65f
                                    )
                                )
                            }
                        }
                    } else {
                        val bSpd = if (mode.isTraining) 40f else 82f
                        bot.x = (bot.x + cos(bot.moveAngle) * bSpd * dt).coerceIn(-arenaR + 28f, arenaR - 28f)
                        bot.y = (bot.y + sin(bot.moveAngle) * bSpd * dt).coerceIn(-arenaR + 28f, arenaR - 28f)

                        if (!mode.isTraining && bot.flashBlindTimer <= 0f) {
                            val dPlayer = hypot(playerX - bot.x, playerY - bot.y)
                            val dPeer = if (lanStatus.peerConnected && lanPeer.hp > 0f && lanPeer.x.isFinite() && lanPeer.y.isFinite()) {
                                hypot(lanPeer.x - bot.x, lanPeer.y - bot.y)
                            } else {
                                Float.MAX_VALUE
                            }
                            val targetPeer = dPeer < dPlayer
                            val tx = if (targetPeer) lanPeer.x else playerX
                            val ty = if (targetPeer) lanPeer.y else playerY
                            val dTarget = minOf(dPlayer, dPeer)
                            bot.shootCooldown -= dt
                            if (bot.shootCooldown <= 0f && dTarget < 360f) {
                                bot.shootCooldown = 1.6f + Random.nextFloat() * 1.0f
                                val ang = atan2(ty - bot.y, tx - bot.x) + (Random.nextFloat() - 0.5f) * 0.24f
                                bullets.add(
                                    Bullet(
                                        ownerId = bot.id,
                                        isAllySide = false,
                                        x = bot.x,
                                        y = bot.y,
                                        vx = cos(ang) * 440f,
                                        vy = sin(ang) * 440f,
                                        damage = when (mode) {
                                            GameMode.LONE_WOLF -> 8f
                                            GameMode.CLASH_SQUAD -> 5.5f
                                            else -> 4f
                                        },
                                        life = 0.85f
                                    )
                                )
                            }
                        }
                    }
                }

                // Update Gloo Walls
                val gIter = glooWalls.iterator()
                while (gIter.hasNext()) {
                    val gw = gIter.next()
                    gw.life -= dt
                    if (gw.life <= 0f || gw.hp <= 0f) gIter.remove()
                }

                // Update Bullets
                val bIter = bullets.iterator()
                while (bIter.hasNext()) {
                    val b = bIter.next()
                    b.x += b.vx * dt
                    b.y += b.vy * dt
                    b.life -= dt
                    if (b.life <= 0f) {
                        bIter.remove()
                        continue
                    }
                    // Cover collision
                    if (covers.any { b.x >= it.x && b.x <= it.x + it.w && b.y >= it.y && b.y <= it.y + it.h }) {
                        bIter.remove()
                        continue
                    }
                    // Gloo wall collision
                    val hitGloo = glooWalls.firstOrNull { hypot(b.x - it.x, b.y - it.y) < 34f }
                    if (hitGloo != null) {
                        hitGloo.hp -= b.damage
                        bIter.remove()
                        continue
                    }
                    // Bot/Player hit checks
                    var hit = false
                    if (b.isAllySide) {
                        for (bot in bots) {
                            if (!bot.isAlly && bot.alive && hypot(b.x - bot.x, b.y - bot.y) < 23f) {
                                handleBotDamage(bot, b.damage, b.ownerId, false)
                                hit = true
                                break
                            }
                        }
                        if (!hit && b.ownerId == "player" && lanStatus.peerConnected && !peerIsAlly && lanPeer.hp > 0f &&
                            lanPeer.x.isFinite() && lanPeer.y.isFinite() && hypot(b.x - lanPeer.x, b.y - lanPeer.y) < 22f
                        ) {
                            if (s.showDamageNumbers) {
                                if (damagePops.size >= 40) damagePops.removeAt(0)
                                damagePops.add(
                                    DamagePop(
                                        x = lanPeer.x,
                                        y = lanPeer.y - 20f,
                                        color = Color(0xFFFF4081)
                                    )
                                )
                            }
                            emitToast("HIT ${lanPeer.callsign}", "Versus rival hit!", 0xFFFF4081)
                            hit = true
                        }
                    } else {
                        if (hypot(b.x - playerX, b.y - playerY) < 20f * stance.radiusMul) {
                            if (spawnShieldTimer <= 0f) {
                                playerHp -= b.damage
                            }
                            hit = true
                        } else {
                            for (bot in bots) {
                                if (bot.isAlly && bot.alive && hypot(b.x - bot.x, b.y - bot.y) < 22f) {
                                    handleBotDamage(bot, b.damage * 0.6f, b.ownerId, false)
                                    hit = true
                                    break
                                }
                            }
                        }
                    }
                    if (hit) bIter.remove()
                }

                // Update Grenades
                val grIter = grenades.iterator()
                while (grIter.hasNext()) {
                    val gr = grIter.next()
                    gr.x += gr.vx * dt * 0.72f
                    gr.y += gr.vy * dt * 0.72f
                    gr.fuse -= dt
                    if (gr.fuse <= 0f) {
                        if (explosions.size >= 24) explosions.removeAt(0)
                        explosions.add(
                            ExplosionEffect(
                                x = gr.x,
                                y = gr.y,
                                radius = gr.type.radius,
                                color = Color(gr.type.color),
                                life = if (gr.type == GrenadeType.SMOKE) 4.0f else 0.55f,
                                isSmoke = gr.type == GrenadeType.SMOKE
                            )
                        )
                        audio.playExplosionCue(s.sfxEnabled, s.sfxVolume)
                        if (gr.type != GrenadeType.SMOKE) {
                            bots.filter { !it.isAlly && it.alive }.forEach { bot ->
                                if (hypot(bot.x - gr.x, bot.y - gr.y) <= gr.type.radius) {
                                    if (gr.type == GrenadeType.FLASH) {
                                        bot.flashBlindTimer = 3.0f
                                    }
                                    handleBotDamage(bot, gr.type.damage, "player", false)
                                }
                            }
                        }
                        grIter.remove()
                    }
                }

                // Update visual effects
                val exIter = explosions.iterator()
                while (exIter.hasNext()) {
                    val ex = exIter.next()
                    ex.life -= dt
                    if (ex.life <= 0f) exIter.remove()
                }
                val popIter = damagePops.iterator()
                while (popIter.hasNext()) {
                    val pop = popIter.next()
                    pop.y -= 32f * dt
                    pop.life -= dt
                    if (pop.life <= 0f) popIter.remove()
                }

                // End conditions
                val enemiesLeft = bots.count { !it.isAlly && it.alive }
                if (!mode.isTraining && enemiesLeft == 0) {
                    finishMatch(won = true, earlyExit = false)
                } else if (playerHp <= 0f) {
                    if (mode.isTraining) {
                        playerHp = maxPlayerHp
                        emitToast("RESPAWNED", "Training mode", 0xFF00E676)
                    } else {
                        finishMatch(won = false, earlyExit = false)
                    }
                } else if (elapsedSec >= mode.matchDurationSec) {
                    finishMatch(won = true, earlyExit = false)
                }

                tickCounter++
            }
        }
    }

    BackHandler {
        paused = true
        showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = {
                showExitConfirm = false
                paused = false
            },
            containerColor = palette.bgCard,
            title = {
                Text(
                    text = if (mode.isTraining) "Leave Training?" else "Leave Match Early?",
                    color = palette.primaryBright,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text(
                    text = if (mode.isTraining) {
                        "No Honor Score penalty in Training Grounds."
                    } else {
                        "Early exit deducts ${GameRulesEngine.HONOR_EARLY_EXIT_PENALTY} Honor Score points and reduces match bonus."
                    },
                    color = palette.textPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        finishMatch(won = false, earlyExit = !mode.isTraining)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.kill, contentColor = Color.White)
                ) {
                    Text("EXIT MATCH", fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    paused = false
                }) {
                    Text("RESUME", color = palette.primaryBright, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val safeZoneStroke = remember {
        Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
    }
    val hazardStroke = remember { Stroke(3f) }
    val liveDions = GameRulesEngine.calculateDions(kills, knocks, selfHazards)
    val aliveEnemies = bots.count { !it.isAlly && it.alive }
    val remainingSec = (mode.matchDurationSec - elapsedSec.toInt()).coerceAtLeast(0)

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF0E151B))) {
        // World Arena Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read tickCounter so Canvas redraws smoothly every simulation tick
            @Suppress("UNUSED_EXPRESSION") tickCounter

            val zoom = if (scoped) 1.24f else 1.0f
            val cx = size.width / 2f
            val cy = size.height / 2f
            fun sx(wx: Float) = cx + (wx - playerX) * zoom
            fun sy(wy: Float) = cy + (wy - playerY) * zoom

            // Ground tactical grid
            val gridStep = 100f
            val minX = -arenaR
            val maxX = arenaR
            var gx = minX
            while (gx <= maxX) {
                drawLine(Color(0x22FFFFFF), Offset(sx(gx), sy(-arenaR)), Offset(sx(gx), sy(arenaR)), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = -arenaR
            while (gy <= arenaR) {
                drawLine(Color(0x22FFFFFF), Offset(sx(-arenaR), sy(gy)), Offset(sx(arenaR), sy(gy)), strokeWidth = 1f)
                gy += gridStep
            }

            // Safe zone circle
            drawCircle(
                color = palette.secondary.copy(alpha = 0.72f),
                radius = safeZoneRadius * zoom,
                center = Offset(sx(0f), sy(0f)),
                style = safeZoneStroke
            )

            // Hazard zones (0 Dions)
            hazards.forEach { hz ->
                drawCircle(
                    color = Color(0x44FF3D00),
                    radius = hz.radius * zoom,
                    center = Offset(sx(hz.x), sy(hz.y))
                )
                drawCircle(
                    color = Color(0xFFFF6D00),
                    radius = hz.radius * zoom,
                    center = Offset(sx(hz.x), sy(hz.y)),
                    style = hazardStroke
                )
                drawCircle(Color(0xFFFF3D00), radius = 10f * zoom, center = Offset(sx(hz.x), sy(hz.y)))
            }

            // Cover blocks
            covers.forEach { c ->
                drawRoundRect(
                    color = Color(0xFF2B3545),
                    topLeft = Offset(sx(c.x), sy(c.y)),
                    size = Size(c.w * zoom, c.h * zoom),
                    cornerRadius = CornerRadius(6f)
                )
                drawRoundRect(
                    color = Color(0xFF455A64),
                    topLeft = Offset(sx(c.x), sy(c.y)),
                    size = Size(c.w * zoom, c.h * zoom),
                    cornerRadius = CornerRadius(6f),
                    style = Stroke(2f)
                )
            }

            // Loot pickups
            loots.filter { !it.collected }.forEach { l ->
                val lColor = if (l.kind == "MED") Color(0xFF00E676) else Color(0xFF00E5FF)
                drawCircle(lColor.copy(alpha = 0.25f), radius = 18f * zoom, center = Offset(sx(l.x), sy(l.y)))
                drawCircle(lColor, radius = 9f * zoom, center = Offset(sx(l.x), sy(l.y)))
            }

            // Gloo Walls
            glooWalls.forEach { gw ->
                val nx = -sin(gw.angle) * 28f * zoom
                val ny = cos(gw.angle) * 28f * zoom
                drawLine(
                    color = Color(0xFF00E5FF),
                    start = Offset(sx(gw.x) - nx, sy(gw.y) - ny),
                    end = Offset(sx(gw.x) + nx, sy(gw.y) + ny),
                    strokeWidth = 14f * zoom,
                    cap = StrokeCap.Round
                )
            }

            // LAN Peer avatar (if connected)
            if (lanStatus.peerConnected && lanPeer.x.isFinite() && lanPeer.y.isFinite()) {
                val px = sx(lanPeer.x)
                val py = sy(lanPeer.y)
                val peerColor = if (peerIsAlly) Color(0xFF00E5FF) else Color(0xFFFF4081)
                drawCircle(peerColor, radius = 18f * zoom, center = Offset(px, py))
                drawCircle(Color.White, radius = 18f * zoom, center = Offset(px, py), style = Stroke(2.2f))
                val barW = 36f * zoom
                val peerHpFrac = (lanPeer.hp / 100f).coerceIn(0f, 1f)
                drawRect(Color(0x88000000), Offset(px - barW / 2f, py - 29f * zoom), Size(barW, 5f * zoom))
                drawRect(peerColor, Offset(px - barW / 2f, py - 29f * zoom), Size(barW * peerHpFrac, 5f * zoom))
            }

            // Bots
            bots.filter { it.alive }.forEach { bot ->
                val bx = sx(bot.x)
                val by = sy(bot.y)
                val baseColor = when {
                    bot.hitFlash > 0f -> Color.White
                    bot.isAlly -> Color(0xFF00E676)
                    bot.knocked -> Color(0xFFFFAB00)
                    else -> Color(0xFFFF3D57)
                }
                drawCircle(baseColor, radius = (if (bot.knocked) 14f else 17f) * zoom, center = Offset(bx, by))
                drawCircle(Color.Black, radius = (if (bot.knocked) 14f else 17f) * zoom, center = Offset(bx, by), style = Stroke(2f))
                // HP bar above bot
                val barW = 34f * zoom
                val hpFrac = (bot.hp / bot.maxHp).coerceIn(0f, 1f)
                drawRect(Color(0x88000000), Offset(bx - barW / 2f, by - 28f * zoom), Size(barW, 5f * zoom))
                drawRect(
                    if (bot.knocked) Color(0xFFFFAB00) else baseColor,
                    Offset(bx - barW / 2f, by - 28f * zoom),
                    Size(barW * hpFrac, 5f * zoom)
                )
            }

            // Player character
            val pColor = Color(outfit.accentColorHex)
            val pScale = stance.radiusMul * zoom
            val pyOff = jumpOffset * 0.25f
            if (spawnShieldTimer > 0f) {
                val shieldAlpha = (spawnShieldTimer / 3.5f).coerceIn(0.3f, 0.9f)
                drawCircle(
                    color = Color(0xFF00E5FF).copy(alpha = shieldAlpha * 0.22f),
                    radius = 29f * pScale,
                    center = Offset(cx, cy - pyOff)
                )
                drawCircle(
                    color = Color(0xFF00E5FF).copy(alpha = shieldAlpha),
                    radius = 29f * pScale,
                    center = Offset(cx, cy - pyOff),
                    style = Stroke(width = 3.5f * zoom)
                )
            }
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = 17f * pScale, center = Offset(cx, cy + 5f))
            drawCircle(pColor, radius = 17f * pScale, center = Offset(cx, cy - pyOff))
            drawCircle(Color.White, radius = 17f * pScale, center = Offset(cx, cy - pyOff), style = Stroke(2.5f))
            // Weapon barrel direction
            drawLine(
                color = Color(weapon.glowColorHex),
                start = Offset(cx, cy - pyOff),
                end = Offset(cx + cos(playerAim) * 30f * zoom, cy - pyOff + sin(playerAim) * 30f * zoom),
                strokeWidth = 6f * zoom,
                cap = StrokeCap.Round
            )

            // Bullets
            bullets.forEach { b ->
                drawCircle(
                    color = if (b.isAllySide) Color(0xFFFFEA00) else Color(0xFFFF5252),
                    radius = 4f * zoom,
                    center = Offset(sx(b.x), sy(b.y))
                )
            }

            // Grenades
            grenades.forEach { gr ->
                drawCircle(Color(gr.type.color), radius = 8f * zoom, center = Offset(sx(gr.x), sy(gr.y)))
            }

            // Explosions / Smoke
            explosions.forEach { ex ->
                drawCircle(
                    color = ex.color.copy(alpha = if (ex.isSmoke) 0.55f else (ex.life * 1.4f).coerceIn(0f, 0.7f)),
                    radius = ex.radius * zoom,
                    center = Offset(sx(ex.x), sy(ex.y))
                )
            }

            // Damage indicator pops
            damagePops.forEach { pop ->
                drawCircle(pop.color.copy(alpha = (pop.life * 1.5f).coerceIn(0f, 1f)), radius = 4f, center = Offset(sx(pop.x), sy(pop.y)))
            }

            // Scope vignette ring
            if (scoped) {
                drawCircle(
                    color = palette.primaryBright.copy(alpha = 0.65f),
                    radius = minOf(size.width, size.height) * 0.36f,
                    center = Offset(cx, cy),
                    style = Stroke(2f)
                )
            }
        }

        // Top HUD: Pinned Dions Tally + Match Timer + Minimap
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Pause + Pinned Dions Tally
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = {
                            paused = true
                            showExitConfirm = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC141923),
                        border = BorderStroke(1.dp, palette.borderGlow)
                    ) {
                        Text(
                            text = "EXIT",
                            color = palette.textPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC141923),
                        border = BorderStroke(1.dp, palette.dion)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DionCrestIcon(palette.dion, 14.dp)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$liveDions DIONS  |  K:$kills  N:$knocks",
                                color = palette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ALIVE: ${aliveEnemies + 1}",
                        color = palette.primaryBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "${remainingSec}s",
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (lanStatus.peerConnected) {
                        val badgeLabel = if (peerIsAlly) {
                            "LAN CO-OP · P2 HP:${lanPeer.hp.toInt().coerceIn(0, 150)}"
                        } else {
                            "LAN VS · P2 HP:${lanPeer.hp.toInt().coerceIn(0, 150)}"
                        }
                        Text(
                            badgeLabel,
                            color = if (peerIsAlly) palette.synced else Color(0xFFFF4081),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else if (isLanMode) {
                        Text(
                            "BOT BACKFILL",
                            color = palette.primaryBright,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Right: Minimap
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(Color(0xBB0B1219))
                        .border(1.5.dp, palette.borderGlow, CircleShape)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val mr = size.minDimension / 2f
                        val scale = mr / arenaR
                        val mc = Offset(mr, mr)
                        drawCircle(
                            color = palette.secondary.copy(alpha = 0.7f),
                            radius = (safeZoneRadius * scale).coerceAtMost(mr),
                            center = mc,
                            style = Stroke(1.5f)
                        )
                        hazards.forEach { hz ->
                            drawCircle(Color(0xFFFF6D00), radius = 3.5f, center = Offset(mc.x + hz.x * scale, mc.y + hz.y * scale))
                        }
                        bots.filter { it.alive }.forEach { bot ->
                            drawCircle(
                                color = if (bot.isAlly) Color(0xFF00E676) else Color(0xFFFF3D57),
                                radius = 3f,
                                center = Offset(mc.x + bot.x * scale, mc.y + bot.y * scale)
                            )
                        }
                        drawCircle(Color.White, radius = 4f, center = Offset(mc.x + playerX * scale, mc.y + playerY * scale))
                    }
                }
                if (s.showControlLabels) {
                    Text(
                        text = "SAFE MAP",
                        color = palette.secondary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB0B1219))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Live Event Toast Banner (+10 Kill / +5 Knock / 0 Hazard)
        AnimatedVisibility(
            visible = activeToast != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (s.compactKillFeed) 52.dp else 72.dp)
        ) {
            activeToast?.let { toast ->
                val accent = Color(toast.colorHex)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE141923),
                    border = BorderStroke(2.dp, accent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DionCrestIcon(accent, 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(toast.title, color = accent, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text(toast.subtitle, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Bottom-center HP & Ammo bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .width(190.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC141923))
                .border(1.dp, palette.borderGlow.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HP ${playerHp.toInt().coerceAtLeast(0)}/${maxPlayerHp.toInt()}  ·  ${weapon.weaponClass} ${if (mode.isTraining) "∞" else "$ammo/${weapon.magazineSize}"}",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (playerHp / maxPlayerHp).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (playerHp > maxPlayerHp * 0.35f) palette.synced else palette.kill,
                trackColor = Color.White.copy(alpha = 0.16f)
            )
            if (reloadTimer > 0f || healTimer > 0f) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (healTimer > 0f) "HEALING..." else "RELOADING...",
                    color = palette.primaryBright,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Bottom-left Virtual Joystick
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = if (s.showControlLabels) 12.dp else 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF))
                    .border(1.5.dp, Color(0x66FFFFFF), CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                joyX = 0f
                                joyY = 0f
                            },
                            onDragCancel = {
                                joyX = 0f
                                joyY = 0f
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val center = 63.dp.toPx()
                                val dx = (change.position.x - center) / center
                                val dy = (change.position.y - center) / center
                                val d = hypot(dx, dy).coerceAtLeast(1f)
                                joyX = (dx / d).coerceIn(-1f, 1f)
                                joyY = (dy / d).coerceIn(-1f, 1f)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(palette.primary.copy(alpha = 0.78f))
                        .border(2.dp, Color.White, CircleShape)
                )
            }
            if (s.showControlLabels) {
                Text(
                    text = "MOVE",
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clip(CircleShape)
                        .background(Color(0xBB141923))
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                )
            }
        }

        // Optional Left Fire Button
        if (s.leftFireButtonEnabled) {
            Surface(
                onClick = { firePlayerShot() },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 26.dp, bottom = 166.dp)
                    .size(54.dp),
                shape = CircleShape,
                color = palette.kill.copy(alpha = 0.85f),
                border = BorderStroke(2.dp, Color.White)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CrosshairIcon(Color.White, if (s.showControlLabels) 18.dp else 24.dp)
                    if (s.showControlLabels) {
                        Text("L-FIRE", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Right-side Action Controls Cluster
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Grenade wheel expansion
            AnimatedVisibility(visible = showGrenadeWheel) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GrenadeType.entries.forEach { gt ->
                        Surface(
                            onClick = {
                                selectedGrenade = gt
                                throwGrenade()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(gt.color).copy(alpha = 0.9f),
                            border = BorderStroke(1.5.dp, Color.White)
                        ) {
                            Text(
                                text = gt.label,
                                color = Color(0xFF0B0E14),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                HudActionCircle("SCOPE", if (scoped) palette.secondary else Color(0xAA1C2331)) {
                    scoped = !scoped
                }
                HudActionCircle("GRN($grenadeCount)", Color(0xAA5D1D2E)) {
                    showGrenadeWheel = !showGrenadeWheel
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                HudActionCircle("MED($medkitCount)", Color(0xAA0A4A35)) {
                    startMedkit()
                }
                HudActionCircle("GLOO($glooCount)", Color(0xAA0D4759)) {
                    deployGlooWall()
                }
                // Main Fire button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(palette.kill.copy(alpha = 0.92f))
                        .border(2.5.dp, Color.White, CircleShape)
                        .clickable { firePlayerShot() }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { firingHeld = true },
                                onDragEnd = { firingHeld = false },
                                onDragCancel = { firingHeld = false },
                                onDrag = { _, _ -> }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CrosshairIcon(Color.White, if (s.showControlLabels) 26.dp else 32.dp)
                        if (s.showControlLabels) {
                            Text("FIRE", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HudActionPill(stance.label) {
                    stance = when (stance) {
                        Stance.STAND -> Stance.CROUCH
                        Stance.CROUCH -> Stance.PRONE
                        Stance.PRONE -> Stance.STAND
                    }
                }
                HudActionPill("JUMP") { triggerJump() }
                HudActionPill("RLD") {
                    if (!mode.isTraining && ammo < weapon.magazineSize && reloadTimer <= 0f) {
                        reloadTimer = 1.0f
                    }
                }
            }
        }
    }
}

@Composable
private fun HudActionCircle(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun HudActionPill(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xBB1C2331),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}
