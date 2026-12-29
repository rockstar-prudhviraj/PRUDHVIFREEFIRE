package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.prudhviraj.prudhvidionstrike.data.AntiCrashGuard
import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.data.SafeAudioFeedback
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.ui.components.CrosshairIcon
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private class DuelBullet(
    val ownerId: String,
    val ownerTeam: Int, // 1 = P1/Allies, 2 = P2 (in VERSUS), 3 = Enemy bots
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float = 20f,
    var life: Float = 1.1f
)

private class DuelGloo(val x: Float, val y: Float, val angle: Float, var hp: Float = 100f)

private class DuelBot(
    val id: String,
    val isAlly: Boolean,
    var x: Float,
    var y: Float,
    var hp: Float = 80f,
    val maxHp: Float = 80f,
    var alive: Boolean = true,
    var knocked: Boolean = false,
    var knockTimer: Float = 6.5f,
    var knockerId: String? = null,
    var moveAngle: Float = 0f,
    var shootCooldown: Float = 1.2f
)

/**
 * 100% offline same-device 2-Player Tactical Arena!
 * - In [GameMode.LOCAL_2P_DUEL]: classic P1 vs P2 duel.
 * - In [GameMode.MULTIPLAYER_WITH_BOTS]: P1 + P2 together with AI Ally Bots & Enemy Bots
 *   with a live CO-OP / VERSUS toggle while preserving Dion scoring (+10 kill, +5 knock
 *   kept on teammate finish, 0 self/hazard).
 */
@Composable
fun LocalTwoPlayerDuelScreen(
    profile: PlayerProfile,
    audio: SafeAudioFeedback,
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
    modifier: Modifier = Modifier,
    mode: GameMode = GameMode.LOCAL_2P_DUEL
) {
    val palette = LocalSeasonPalette.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val s = profile.settings
    val withBots = mode == GameMode.MULTIPLAYER_WITH_BOTS

    val arenaW = if (withBots) 440f else 360f
    val arenaH = if (withBots) 460f else 420f
    val maxMatchSec = if (withBots) mode.matchDurationSec.toFloat() else 90f

    var coopMode by remember(mode) { mutableStateOf(withBots) }

    var p1x by remember(mode) { mutableFloatStateOf(if (withBots) -55f else 0f) }
    var p1y by remember(mode) { mutableFloatStateOf(if (withBots) 160f else 160f) }
    var p1Aim by remember { mutableFloatStateOf(-Math.PI.toFloat() / 2f) }
    var p1Hp by remember { mutableFloatStateOf(100f) }
    var p1Gloo by remember { mutableIntStateOf(3) }
    var p1Med by remember { mutableIntStateOf(2) }
    var p1Kills by remember { mutableIntStateOf(0) }
    var p1Knocks by remember { mutableIntStateOf(0) }
    var p1KnockedState by remember { mutableStateOf(false) }

    var p2x by remember(mode) { mutableFloatStateOf(if (withBots) 55f else 0f) }
    var p2y by remember(mode) { mutableFloatStateOf(if (withBots) 160f else -160f) }
    var p2Aim by remember(mode) { mutableFloatStateOf(if (withBots) -Math.PI.toFloat() / 2f else Math.PI.toFloat() / 2f) }
    var p2Hp by remember { mutableFloatStateOf(100f) }
    var p2Gloo by remember { mutableIntStateOf(3) }
    var p2Med by remember { mutableIntStateOf(2) }
    var p2Kills by remember { mutableIntStateOf(0) }
    var p2Knocks by remember { mutableIntStateOf(0) }
    var p2KnockedState by remember { mutableStateOf(false) }

    var teammateFinishes by remember { mutableIntStateOf(0) }

    var p1JoyX by remember { mutableFloatStateOf(0f) }
    var p1JoyY by remember { mutableFloatStateOf(0f) }
    var p2JoyX by remember { mutableFloatStateOf(0f) }
    var p2JoyY by remember { mutableFloatStateOf(0f) }

    val bots = remember(mode) {
        val list = mutableListOf<DuelBot>()
        if (withBots) {
            val allyCount = mode.allyBots.coerceIn(0, 4)
            val enemyCount = mode.enemyBots.coerceIn(1, 10)
            for (i in 0 until allyCount) {
                val offsetX = if (i % 2 == 0) -120f else 120f
                val offsetY = 110f + (i / 2) * 36f
                list.add(
                    DuelBot(
                        id = "ally_$i",
                        isAlly = true,
                        x = offsetX,
                        y = offsetY,
                        hp = 100f,
                        maxHp = 100f,
                        moveAngle = -PI.toFloat() / 2f,
                        shootCooldown = 0.8f + i * 0.25f
                    )
                )
            }
            for (i in 0 until enemyCount) {
                val angle = (i.toFloat() / enemyCount.coerceAtLeast(1)) * PI.toFloat()
                val bx = cos(angle) * (arenaW * 0.36f)
                val by = -110f - sin(angle) * 75f
                list.add(
                    DuelBot(
                        id = "enemy_$i",
                        isAlly = false,
                        x = bx.coerceIn(-arenaW / 2f + 22f, arenaW / 2f - 22f),
                        y = by.coerceIn(-arenaH / 2f + 22f, arenaH / 2f - 22f),
                        hp = 72f,
                        maxHp = 72f,
                        moveAngle = angle + PI.toFloat() / 2f,
                        shootCooldown = 1.4f + (i % 3) * 0.45f
                    )
                )
            }
        }
        list
    }

    val bullets = remember(mode) { mutableListOf<DuelBullet>() }
    val glooWalls = remember(mode) { mutableListOf<DuelGloo>() }
    val covers = remember(mode) {
        if (withBots) {
            listOf(
                Triple(-125f, -20f, Size(76f, 28f)),
                Triple(49f, -20f, Size(76f, 28f)),
                Triple(-34f, -120f, Size(68f, 24f))
            )
        } else {
            listOf(
                Triple(-95f, -15f, Size(72f, 30f)),
                Triple(23f, -15f, Size(72f, 30f))
            )
        }
    }

    var elapsed by remember { mutableFloatStateOf(0f) }
    var selfHazards by remember { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var showExit by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    var tick by remember { mutableLongStateOf(0L) }
    var hazardTick by remember { mutableFloatStateOf(0f) }
    var spawnShieldTimer by remember(mode) { mutableFloatStateOf(if (withBots) 2.5f else 0f) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !ended) {
                paused = true
                p1JoyX = 0f; p1JoyY = 0f
                p2JoyX = 0f; p2JoyY = 0f
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun finish(p1Won: Boolean, earlyExit: Boolean) {
        if (ended) return
        ended = true
        val aliveEnemies = if (withBots) bots.count { !it.isAlly && it.alive } else if (p1Won) 0 else 1
        val placement = if (p1Won) 1 else (aliveEnemies + 1).coerceAtLeast(2)
        val totalParticipants = if (withBots) bots.size + 2 else 2
        onMatchFinished(
            elapsed.toInt().coerceAtLeast(1),
            placement,
            totalParticipants,
            p1Kills,
            p1Knocks,
            teammateFinishes,
            selfHazards,
            earlyExit
        )
    }

    fun damageDuelBot(bot: DuelBot, dmg: Float, attackerId: String, isHazard: Boolean) {
        if (!bot.alive) return
        bot.hp = (bot.hp - dmg).coerceAtLeast(0f)
        if (bot.hp <= 0f) {
            if (!bot.knocked && !bot.isAlly) {
                bot.knocked = true
                bot.hp = 30f
                bot.knockTimer = 6.5f
                if (!isHazard) {
                    bot.knockerId = attackerId
                    if (attackerId == "p1") {
                        p1Knocks++
                        audio.playKnockCue(s.sfxEnabled, s.sfxVolume)
                    } else if (attackerId == "p2") {
                        p2Knocks++
                        audio.playKnockCue(s.sfxEnabled, s.sfxVolume)
                    }
                }
            } else {
                bot.alive = false
                if (!isHazard && !bot.isAlly) {
                    when {
                        attackerId == "p1" -> {
                            p1Kills++
                            audio.playKillCue(s.sfxEnabled, s.sfxVolume)
                        }
                        attackerId == "p2" -> {
                            p2Kills++
                            if (bot.knockerId == "p1") {
                                teammateFinishes++
                            }
                            audio.playKillCue(s.sfxEnabled, s.sfxVolume)
                        }
                        bot.knockerId == "p1" -> {
                            // Teammate / ally bot finished P1's knocked target — P1 keeps the +5 knock!
                            teammateFinishes++
                        }
                    }
                }
            }
        }
    }

    fun fire(owner: Int) {
        if (paused || ended) return
        if (bullets.size >= 90) bullets.removeAt(0)
        val ox = if (owner == 1) p1x else p2x
        val oy = if (owner == 1) p1y else p2y
        val aimAngle = if (withBots) {
            val enemies = bots.filter { !it.isAlly && it.alive }
            val nearestEnemy = enemies.minByOrNull { hypot(it.x - ox, it.y - oy) }
            if (owner == 1) {
                val target = if (!coopMode && nearestEnemy != null) {
                    val dEnemy = hypot(nearestEnemy.x - ox, nearestEnemy.y - oy)
                    val dP2 = hypot(p2x - ox, p2y - oy)
                    if (dP2 < dEnemy) Pair(p2x, p2y) else Pair(nearestEnemy.x, nearestEnemy.y)
                } else if (!coopMode) {
                    Pair(p2x, p2y)
                } else if (nearestEnemy != null) {
                    Pair(nearestEnemy.x, nearestEnemy.y)
                } else null
                if (target != null) atan2(target.second - oy, target.first - ox) else p1Aim
            } else {
                val target = if (!coopMode) {
                    val dEnemy = nearestEnemy?.let { hypot(it.x - ox, it.y - oy) } ?: Float.MAX_VALUE
                    val dP1 = hypot(p1x - ox, p1y - oy)
                    if (dP1 <= dEnemy) Pair(p1x, p1y) else nearestEnemy?.let { Pair(it.x, it.y) }
                } else {
                    nearestEnemy?.let { Pair(it.x, it.y) }
                }
                if (target != null) atan2(target.second - oy, target.first - ox) else p2Aim
            }
        } else {
            val tx = if (owner == 1) p2x else p1x
            val ty = if (owner == 1) p2y else p1y
            atan2(ty - oy, tx - ox)
        }
        if (owner == 1) p1Aim = aimAngle else p2Aim = aimAngle
        val ownerTeam = if (owner == 1) 1 else if (coopMode && withBots) 1 else 2
        bullets.add(
            DuelBullet(
                ownerId = if (owner == 1) "p1" else "p2",
                ownerTeam = ownerTeam,
                x = ox + cos(aimAngle) * 20f,
                y = oy + sin(aimAngle) * 20f,
                vx = cos(aimAngle) * 520f,
                vy = sin(aimAngle) * 520f,
                damage = if (withBots) 24f else 20f
            )
        )
        audio.playShotCue(s.sfxEnabled, s.sfxVolume, "AR")
    }

    fun dropGloo(owner: Int) {
        if (paused || ended) return
        if (glooWalls.size >= 18) glooWalls.removeAt(0)
        if (owner == 1 && p1Gloo > 0) {
            p1Gloo--
            glooWalls.add(DuelGloo(p1x + cos(p1Aim) * 38f, p1y + sin(p1Aim) * 38f, p1Aim))
            audio.playGlooDeployCue(s.sfxEnabled, s.sfxVolume)
        } else if (owner == 2 && p2Gloo > 0) {
            p2Gloo--
            glooWalls.add(DuelGloo(p2x + cos(p2Aim) * 38f, p2y + sin(p2Aim) * 38f, p2Aim))
            audio.playGlooDeployCue(s.sfxEnabled, s.sfxVolume)
        }
    }

    fun heal(owner: Int) {
        if (paused || ended) return
        if (owner == 1 && p1Med > 0 && p1Hp < 100f) {
            p1Med--
            p1Hp = (p1Hp + 45f).coerceAtMost(100f)
            if (p1Hp > 45f) p1KnockedState = false
            audio.playHealCue(s.sfxEnabled, s.sfxVolume)
        } else if (owner == 2 && p2Med > 0 && p2Hp < 100f) {
            p2Med--
            p2Hp = (p2Hp + 45f).coerceAtMost(100f)
            if (p2Hp > 45f) p2KnockedState = false
            audio.playHealCue(s.sfxEnabled, s.sfxVolume)
        }
    }

    LaunchedEffect(mode) {
        var last = 0L
        while (!ended) {
            withFrameNanos { now ->
                if (last == 0L) { last = now; return@withFrameNanos }
                val dt = ((now - last) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
                last = now
                if (paused) return@withFrameNanos

                elapsed += dt
                hazardTick += dt
                if (spawnShieldTimer > 0f) spawnShieldTimer = (spawnShieldTimer - dt).coerceAtLeast(0f)

                // Move P1
                val m1 = hypot(p1JoyX, p1JoyY).coerceAtMost(1f)
                if (m1 > 0.05f) {
                    val nx = (p1x + (p1JoyX / m1) * 165f * dt).coerceIn(-arenaW / 2f + 18f, arenaW / 2f - 18f)
                    val ny = (p1y + (p1JoyY / m1) * 165f * dt).coerceIn(-arenaH / 2f + 18f, arenaH / 2f - 18f)
                    if (covers.none { nx > it.first - 14f && nx < it.first + it.third.width + 14f && ny > it.second - 14f && ny < it.second + it.third.height + 14f }) {
                        p1x = nx; p1y = ny
                    }
                    p1Aim = atan2(p1JoyY, p1JoyX)
                }

                // Move P2 (controls already rotated 180° in portrait; inverted sign in landscape cancels)
                val m2 = hypot(p2JoyX, p2JoyY).coerceAtMost(1f)
                if (m2 > 0.05f) {
                    val ix = -p2JoyX
                    val iy = -p2JoyY
                    val nx = (p2x + (ix / m2) * 165f * dt).coerceIn(-arenaW / 2f + 18f, arenaW / 2f - 18f)
                    val ny = (p2y + (iy / m2) * 165f * dt).coerceIn(-arenaH / 2f + 18f, arenaH / 2f - 18f)
                    if (covers.none { nx > it.first - 14f && nx < it.first + it.third.width + 14f && ny > it.second - 14f && ny < it.second + it.third.height + 14f }) {
                        p2x = nx; p2y = ny
                    }
                    p2Aim = atan2(iy, ix)
                }

                // Center hazard core (0 Dions)
                if (hazardTick >= 1.2f) {
                    hazardTick = 0f
                    if (hypot(p1x, p1y) < 30f) {
                        p1Hp = (p1Hp - 8f).coerceAtLeast(0f)
                        selfHazards++
                        audio.playHazardCue(s.sfxEnabled, s.sfxVolume)
                        if (p1Hp <= 0f) {
                            if (!p1KnockedState) {
                                p1KnockedState = true
                                p1Hp = 40f
                            } else {
                                finish(p1Won = false, earlyExit = false)
                                return@withFrameNanos
                            }
                        }
                    }
                    if (hypot(p2x, p2y) < 30f) {
                        p2Hp = (p2Hp - 8f).coerceAtLeast(0f)
                        audio.playHazardCue(s.sfxEnabled, s.sfxVolume)
                        if (p2Hp <= 0f) {
                            if (!p2KnockedState) {
                                p2KnockedState = true
                                p2Hp = 40f
                            } else {
                                finish(p1Won = true, earlyExit = false)
                                return@withFrameNanos
                            }
                        }
                    }
                }

                // AI Bots tick (only for MULTIPLAYER_WITH_BOTS)
                if (withBots) {
                    AntiCrashGuard.safeLaunch("LocalMpBots.tick") {
                        for (bot in bots) {
                            if (!bot.alive) continue
                            if (bot.knocked) {
                                bot.knockTimer -= dt
                                if (bot.knockTimer <= 0f) {
                                    damageDuelBot(bot, 999f, bot.knockerId ?: "ally", isHazard = false)
                                }
                                continue
                            }

                            if (bot.isAlly) {
                                val knockedTarget = bots.firstOrNull { !it.isAlly && it.alive && it.knocked }
                                val target = knockedTarget ?: bots.filter { !it.isAlly && it.alive }
                                    .minByOrNull { hypot(it.x - bot.x, it.y - bot.y) }
                                if (target != null) {
                                    val ang = atan2(target.y - bot.y, target.x - bot.x)
                                    val dist = hypot(target.x - bot.x, target.y - bot.y)
                                    if (dist > 135f) {
                                        bot.x = (bot.x + cos(ang) * 72f * dt).coerceIn(-arenaW / 2f + 18f, arenaW / 2f - 18f)
                                        bot.y = (bot.y + sin(ang) * 72f * dt).coerceIn(-arenaH / 2f + 18f, arenaH / 2f - 18f)
                                    }
                                    bot.shootCooldown -= dt
                                    if (bot.shootCooldown <= 0f && dist < 290f) {
                                        bot.shootCooldown = 1.0f
                                        if (bullets.size < 90) {
                                            bullets.add(
                                                DuelBullet(
                                                    ownerId = bot.id,
                                                    ownerTeam = 1,
                                                    x = bot.x + cos(ang) * 16f,
                                                    y = bot.y + sin(ang) * 16f,
                                                    vx = cos(ang) * 460f,
                                                    vy = sin(ang) * 460f,
                                                    damage = 16f,
                                                    life = 0.8f
                                                )
                                            )
                                        }
                                    }
                                }
                            } else {
                                if (Random.nextFloat() < 0.015f) {
                                    bot.moveAngle += (Random.nextFloat() - 0.5f) * 1.4f
                                }
                                bot.x = (bot.x + cos(bot.moveAngle) * 56f * dt).coerceIn(-arenaW / 2f + 18f, arenaW / 2f - 18f)
                                bot.y = (bot.y + sin(bot.moveAngle) * 56f * dt).coerceIn(-arenaH / 2f + 18f, arenaH / 2f - 18f)
                                if (bot.x <= -arenaW / 2f + 20f || bot.x >= arenaW / 2f - 20f ||
                                    bot.y <= -arenaH / 2f + 20f || bot.y >= arenaH / 2f - 20f
                                ) {
                                    bot.moveAngle += PI.toFloat() * 0.75f
                                }

                                val d1 = hypot(p1x - bot.x, p1y - bot.y)
                                val d2 = hypot(p2x - bot.x, p2y - bot.y)
                                val tx = if (d1 <= d2) p1x else p2x
                                val ty = if (d1 <= d2) p1y else p2y
                                val dtTarget = minOf(d1, d2)
                                bot.shootCooldown -= dt
                                if (bot.shootCooldown <= 0f && dtTarget < 310f) {
                                    bot.shootCooldown = 1.9f + Random.nextFloat() * 1.0f
                                    val ang = atan2(ty - bot.y, tx - bot.x) + (Random.nextFloat() - 0.5f) * 0.25f
                                    if (bullets.size < 90) {
                                        bullets.add(
                                            DuelBullet(
                                                ownerId = bot.id,
                                                ownerTeam = 3,
                                                x = bot.x + cos(ang) * 16f,
                                                y = bot.y + sin(ang) * 16f,
                                                vx = cos(ang) * 340f,
                                                vy = sin(ang) * 340f,
                                                damage = 8f,
                                                life = 0.9f
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bullets update & collisions
                val iter = bullets.iterator()
                while (iter.hasNext()) {
                    val b = iter.next()
                    b.x += b.vx * dt
                    b.y += b.vy * dt
                    b.life -= dt
                    if (b.life <= 0f || b.x !in -arenaW / 2f..arenaW / 2f || b.y !in -arenaH / 2f..arenaH / 2f) {
                        iter.remove()
                        continue
                    }
                    if (covers.any { b.x in it.first..(it.first + it.third.width) && b.y in it.second..(it.second + it.third.height) }) {
                        iter.remove()
                        continue
                    }
                    val gw = glooWalls.firstOrNull { hypot(b.x - it.x, b.y - it.y) < 28f }
                    if (gw != null) {
                        gw.hp -= b.damage
                        if (gw.hp <= 0f) glooWalls.remove(gw)
                        iter.remove()
                        continue
                    }

                    var consumed = false
                    // Enemy bots hit by P1 / P2 / Ally bullets
                    if (withBots && b.ownerTeam != 3) {
                        val hitEnemy = bots.firstOrNull { !it.isAlly && it.alive && hypot(b.x - it.x, b.y - it.y) < 18f }
                        if (hitEnemy != null) {
                            damageDuelBot(hitEnemy, b.damage, b.ownerId, isHazard = false)
                            consumed = true
                        }
                    }
                    // Ally bots hit by enemy bot bullets
                    if (!consumed && withBots && b.ownerTeam == 3) {
                        val hitAlly = bots.firstOrNull { it.isAlly && it.alive && hypot(b.x - it.x, b.y - it.y) < 18f }
                        if (hitAlly != null) {
                            damageDuelBot(hitAlly, b.damage * 0.7f, b.ownerId, isHazard = false)
                            consumed = true
                        }
                    }
                    // P2 hit (classic duel, or VERSUS mode, or enemy bot bullets)
                    val canHitP2 = b.ownerId != "p2" && (
                        b.ownerTeam == 3 ||
                            (!coopMode && b.ownerId == "p1")
                        )
                    if (!consumed && canHitP2 && hypot(b.x - p2x, b.y - p2y) < 20f) {
                        if (spawnShieldTimer <= 0f || b.ownerTeam != 3) {
                            p2Hp = (p2Hp - b.damage).coerceAtLeast(0f)
                        }
                        consumed = true
                        if (p2Hp <= 0f) {
                            if (!p2KnockedState) {
                                p2KnockedState = true
                                p2Hp = 40f
                                if (b.ownerId == "p1") {
                                    p1Knocks++
                                    audio.playKnockCue(s.sfxEnabled, s.sfxVolume)
                                }
                            } else {
                                if (b.ownerId == "p1") {
                                    p1Kills++
                                    audio.playKillCue(s.sfxEnabled, s.sfxVolume)
                                }
                                val shouldEndForP1Win = !withBots || (!coopMode && b.ownerId == "p1")
                                if (shouldEndForP1Win) {
                                    finish(p1Won = true, earlyExit = false)
                                    break
                                } else {
                                    // Respawn teammate when eliminated by AI bots so 2P+Bots matches don't prematurely end as BOOYAH! #1
                                    p2Hp = 60f
                                    p2KnockedState = false
                                }
                            }
                        }
                    }
                    // P1 hit
                    val canHitP1 = b.ownerId != "p1" && (
                        b.ownerTeam == 3 ||
                            (!coopMode && b.ownerId == "p2")
                        )
                    if (!consumed && canHitP1 && hypot(b.x - p1x, b.y - p1y) < 20f) {
                        if (spawnShieldTimer <= 0f || b.ownerTeam != 3) {
                            p1Hp = (p1Hp - b.damage).coerceAtLeast(0f)
                        }
                        consumed = true
                        if (p1Hp <= 0f) {
                            if (!p1KnockedState) {
                                p1KnockedState = true
                                p1Hp = 40f
                                if (b.ownerId == "p2") {
                                    p2Knocks++
                                    audio.playKnockCue(s.sfxEnabled, s.sfxVolume)
                                }
                            } else {
                                if (b.ownerId == "p2") {
                                    p2Kills++
                                    audio.playKillCue(s.sfxEnabled, s.sfxVolume)
                                }
                                finish(p1Won = false, earlyExit = false)
                                break
                            }
                        }
                    }

                    if (consumed) {
                        iter.remove()
                    }
                }

                // Victory condition for MULTIPLAYER_WITH_BOTS
                if (!ended && withBots && bots.none { !it.isAlly && it.alive }) {
                    finish(p1Won = true, earlyExit = false)
                }

                if (!ended && elapsed >= maxMatchSec) {
                    finish(p1Won = p1Hp >= p2Hp, earlyExit = false)
                }
                tick++
            }
        }
    }

    BackHandler {
        paused = true
        showExit = true
    }

    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false; paused = false },
            containerColor = palette.bgCard,
            title = {
                Text(
                    if (withBots) "Exit 2P + Bots Squad?" else "Exit 2P Offline Duel?",
                    color = palette.primaryBright,
                    fontWeight = FontWeight.Black
                )
            },
            text = { Text("Finish the match or leave now to record current Dions.", color = palette.textPrimary) },
            confirmButton = {
                Button(
                    onClick = { showExit = false; finish(p1Won = p1Hp >= p2Hp, earlyExit = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.kill, contentColor = Color.White)
                ) { Text("EXIT", fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                TextButton(onClick = { showExit = false; paused = false }) { Text("RESUME", color = palette.primaryBright) }
            }
        )
    }

    val duelArenaContent: @Composable (Modifier) -> Unit = { arenaMod ->
        val aliveAllies = bots.count { it.isAlly && it.alive }
        val aliveEnemies = bots.count { !it.isAlly && it.alive }
        Box(modifier = arenaMod) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION") tick
                val scale = minOf(size.width / arenaW, size.height / arenaH) * 0.96f
                val cx = size.width / 2f
                val cy = size.height / 2f
                fun sx(x: Float) = cx + x * scale
                fun sy(y: Float) = cy + y * scale

                drawRoundRect(
                    color = Color(0xFF15202B),
                    topLeft = Offset(sx(-arenaW / 2f), sy(-arenaH / 2f)),
                    size = Size(arenaW * scale, arenaH * scale),
                    cornerRadius = CornerRadius(18f)
                )
                drawRoundRect(
                    color = palette.borderGlow,
                    topLeft = Offset(sx(-arenaW / 2f), sy(-arenaH / 2f)),
                    size = Size(arenaW * scale, arenaH * scale),
                    cornerRadius = CornerRadius(18f),
                    style = Stroke(3f)
                )
                // Hazard core
                drawCircle(Color(0x44FF3D00), 30f * scale, Offset(cx, cy))
                drawCircle(Color(0xFFFF6D00), 30f * scale, Offset(cx, cy), style = Stroke(2f))
                // Cover
                covers.forEach { (x, y, sz) ->
                    drawRoundRect(
                        Color(0xFF37474F),
                        Offset(sx(x), sy(y)),
                        Size(sz.width * scale, sz.height * scale),
                        CornerRadius(6f)
                    )
                }
                // Gloo walls
                glooWalls.forEach { gw ->
                    val nx = -sin(gw.angle) * 24f * scale
                    val ny = cos(gw.angle) * 24f * scale
                    drawLine(
                        Color(0xFF00E5FF),
                        Offset(sx(gw.x) - nx, sy(gw.y) - ny),
                        Offset(sx(gw.x) + nx, sy(gw.y) + ny),
                        strokeWidth = 10f * scale,
                        cap = StrokeCap.Round
                    )
                }
                // AI Bots (only in MULTIPLAYER_WITH_BOTS)
                if (withBots) {
                    bots.filter { it.alive }.forEach { bot ->
                        val bx = sx(bot.x)
                        val by = sy(bot.y)
                        val bColor = when {
                            bot.isAlly -> Color(0xFF00E676)
                            bot.knocked -> Color(0xFFFFAB00)
                            else -> Color(0xFFFF3D57)
                        }
                        drawCircle(bColor, (if (bot.knocked) 11f else 13f) * scale, Offset(bx, by))
                        drawCircle(Color.Black, (if (bot.knocked) 11f else 13f) * scale, Offset(bx, by), style = Stroke(1.8f))
                        val barW = 24f * scale
                        val hpFrac = (bot.hp / bot.maxHp).coerceIn(0f, 1f)
                        drawRect(Color(0x88000000), Offset(bx - barW / 2f, by - 20f * scale), Size(barW, 4f * scale))
                        drawRect(bColor, Offset(bx - barW / 2f, by - 20f * scale), Size(barW * hpFrac, 4f * scale))
                    }
                }
                // Players
                drawCircle(if (p1KnockedState) Color(0xFFFFAB00) else Color(0xFFFF6D00), 17f * scale, Offset(sx(p1x), sy(p1y)))
                drawCircle(Color.White, 17f * scale, Offset(sx(p1x), sy(p1y)), style = Stroke(2f))
                drawCircle(if (p2KnockedState) Color(0xFFFFAB00) else Color(0xFF00E5FF), 17f * scale, Offset(sx(p2x), sy(p2y)))
                drawCircle(Color.White, 17f * scale, Offset(sx(p2x), sy(p2y)), style = Stroke(2f))
                // Bullets
                bullets.forEach { b ->
                    val col = when (b.ownerTeam) {
                        1 -> if (b.ownerId == "p1") Color(0xFFFFD54F) else if (b.ownerId == "p2") Color(0xFF84FFFF) else Color(0xFF69F0AE)
                        2 -> Color(0xFF84FFFF)
                        else -> Color(0xFFFF5252)
                    }
                    drawCircle(col, 4.5f * scale, Offset(sx(b.x), sy(b.y)))
                }
            }

            Row(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (withBots) {
                    Surface(
                        onClick = { coopMode = !coopMode },
                        shape = RoundedCornerShape(8.dp),
                        color = if (coopMode) Color(0xCC0A4A35) else Color(0xCC5A1930),
                        border = BorderStroke(1.dp, if (coopMode) Color(0xFF00E676) else Color(0xFFFF4081))
                    ) {
                        Text(
                            text = if (coopMode) "CO-OP" else "VERSUS",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(9.dp, 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xCC141923),
                        border = BorderStroke(1.dp, palette.borderGlow)
                    ) {
                        Text(
                            text = "A:$aliveAllies E:$aliveEnemies",
                            color = palette.primaryBright,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(8.dp, 5.dp)
                        )
                    }
                }
                Surface(
                    onClick = { paused = true; showExit = true },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC141923),
                    border = BorderStroke(1.dp, palette.borderGlow)
                ) {
                    Text("EXIT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(10.dp, 5.dp))
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(Color(0xFF0A0F15))) {
        val isLandscape = maxWidth >= 600.dp
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Player 1 on Left (Landscape side-by-side)
                DuelSidePanel(
                    label = "P1 · ORANGE\nHP:${p1Hp.toInt().coerceAtLeast(0)} · D:${GameRulesEngine.calculateDions(p1Kills, p1Knocks)}",
                    color = Color(0xFFFF6D00),
                    glooCount = p1Gloo,
                    medCount = p1Med,
                    showLabels = s.showControlLabels,
                    onJoyChange = { x, y -> p1JoyX = x; p1JoyY = y },
                    onFire = { fire(1) },
                    onGloo = { dropGloo(1) },
                    onMed = { heal(1) },
                    modifier = Modifier.width(138.dp).fillMaxHeight()
                )
                duelArenaContent(Modifier.weight(1f).fillMaxHeight())
                // Player 2 on Right (Landscape side-by-side — invert inputs canceled since upright!)
                DuelSidePanel(
                    label = "P2 · CYAN\nHP:${p2Hp.toInt().coerceAtLeast(0)} · D:${GameRulesEngine.calculateDions(p2Kills, p2Knocks)}",
                    color = Color(0xFF00E5FF),
                    glooCount = p2Gloo,
                    medCount = p2Med,
                    showLabels = s.showControlLabels,
                    onJoyChange = { x, y -> p2JoyX = -x; p2JoyY = -y },
                    onFire = { fire(2) },
                    onGloo = { dropGloo(2) },
                    onMed = { heal(2) },
                    modifier = Modifier.width(138.dp).fillMaxHeight()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Player 2 Controls (Top, rotated 180°)
                DuelControlStrip(
                    label = "P2 (CYAN)  HP:${p2Hp.toInt().coerceAtLeast(0)}  DIONS:${GameRulesEngine.calculateDions(p2Kills, p2Knocks)}",
                    color = Color(0xFF00E5FF),
                    glooCount = p2Gloo,
                    medCount = p2Med,
                    showLabels = s.showControlLabels,
                    onJoyChange = { x, y -> p2JoyX = x; p2JoyY = y },
                    onFire = { fire(2) },
                    onGloo = { dropGloo(2) },
                    onMed = { heal(2) },
                    modifier = Modifier.rotate(180f)
                )

                duelArenaContent(Modifier.weight(1f).fillMaxWidth())

                // Player 1 Controls (Bottom)
                DuelControlStrip(
                    label = "P1 (ORANGE)  HP:${p1Hp.toInt().coerceAtLeast(0)}  DIONS:${GameRulesEngine.calculateDions(p1Kills, p1Knocks)}",
                    color = Color(0xFFFF6D00),
                    glooCount = p1Gloo,
                    medCount = p1Med,
                    showLabels = s.showControlLabels,
                    onJoyChange = { x, y -> p1JoyX = x; p1JoyY = y },
                    onFire = { fire(1) },
                    onGloo = { dropGloo(1) },
                    onMed = { heal(1) }
                )
            }
        }
    }
}

@Composable
private fun DuelSidePanel(
    label: String,
    color: Color,
    glooCount: Int,
    medCount: Int,
    showLabels: Boolean,
    onJoyChange: (Float, Float) -> Unit,
    onFire: () -> Unit,
    onGloo: () -> Unit,
    onMed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF141923))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(color)
                .border(2.dp, Color.White, CircleShape)
                .clickable { onFire() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CrosshairIcon(Color(0xFF0B0E14), if (showLabels) 20.dp else 26.dp)
                if (showLabels) {
                    Text("FIRE", color = Color(0xFF0B0E14), fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0A4A35)).border(1.dp, Color.White, CircleShape).clickable { onMed() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (showLabels) "MED\n$medCount" else "M:$medCount",
                    color = Color.White,
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0D4759)).border(1.dp, Color.White, CircleShape).clickable { onGloo() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (showLabels) "GLOO\n$glooCount" else "G:$glooCount",
                    color = Color.White,
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color(0x28FFFFFF))
                    .border(1.5.dp, color.copy(alpha = 0.8f), CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { onJoyChange(0f, 0f) },
                            onDragCancel = { onJoyChange(0f, 0f) },
                            onDrag = { change, _ ->
                                change.consume()
                                val c = 42.dp.toPx()
                                val dx = (change.position.x - c) / c
                                val dy = (change.position.y - c) / c
                                val d = hypot(dx, dy).coerceAtLeast(1f)
                                onJoyChange((dx / d).coerceIn(-1f, 1f), (dy / d).coerceIn(-1f, 1f))
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(color))
            }
            if (showLabels) {
                Text("MOVE", color = color, fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun DuelControlStrip(
    label: String,
    color: Color,
    glooCount: Int,
    medCount: Int,
    showLabels: Boolean,
    onJoyChange: (Float, Float) -> Unit,
    onFire: () -> Unit,
    onGloo: () -> Unit,
    onMed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF141923))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .background(Color(0x28FFFFFF))
                        .border(1.5.dp, color.copy(alpha = 0.8f), CircleShape)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = { onJoyChange(0f, 0f) },
                                onDragCancel = { onJoyChange(0f, 0f) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val c = 41.dp.toPx()
                                    val dx = (change.position.x - c) / c
                                    val dy = (change.position.y - c) / c
                                    val d = hypot(dx, dy).coerceAtLeast(1f)
                                    onJoyChange((dx / d).coerceIn(-1f, 1f), (dy / d).coerceIn(-1f, 1f))
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(color))
                }
                if (showLabels) {
                    Text("MOVE", color = color, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0A4A35)).border(1.dp, Color.White, CircleShape).clickable { onMed() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (showLabels) "MED\n$medCount" else "M:$medCount",
                        color = Color.White,
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0D4759)).border(1.dp, Color.White, CircleShape).clickable { onGloo() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (showLabels) "GLOO\n$glooCount" else "G:$glooCount",
                        color = Color.White,
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Box(
                    modifier = Modifier.size(58.dp).clip(CircleShape).background(color).border(2.dp, Color.White, CircleShape).clickable { onFire() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CrosshairIcon(Color(0xFF0B0E14), if (showLabels) 20.dp else 26.dp)
                        if (showLabels) {
                            Text("FIRE", color = Color(0xFF0B0E14), fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
