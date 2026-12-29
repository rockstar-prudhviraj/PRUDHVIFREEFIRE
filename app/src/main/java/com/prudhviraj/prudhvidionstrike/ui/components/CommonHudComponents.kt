package com.prudhviraj.prudhvidionstrike.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.model.CharacterOutfit
import com.prudhviraj.prudhvidionstrike.model.PetCompanion
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import com.prudhviraj.prudhvidionstrike.model.UiBannerMessage
import com.prudhviraj.prudhvidionstrike.model.WeaponSpec
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TopHudBar(
    profile: PlayerProfile,
    onSyncClick: () -> Unit,
    onMusicToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTutorialClick: (() -> Unit)? = null
) {
    val palette = LocalSeasonPalette.current
    val showLabels = profile.settings.showControlLabels
    val syncColor = when (profile.syncStatus) {
        SyncStatus.SYNCED -> palette.synced
        SyncStatus.PENDING -> palette.gold
        SyncStatus.OFFLINE -> Color(0xFFB0BEC5)
    }
    val hudPulseTransition = rememberInfiniteTransition(label = "hud_pulse")
    val hudPulse by hudPulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_pulse_alpha"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.bgSurface.copy(alpha = 0.94f),
        shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
        border = BorderStroke(1.dp, palette.borderGlow)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 600.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Level / XP pill
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(palette.primary, palette.secondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${profile.level}",
                                color = Color(0xFF0B0E14),
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(
                                text = profile.callsign,
                                color = palette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            LinearProgressIndicator(
                                progress = {
                                    (profile.xp.toFloat() / profile.xpToNextLevel.coerceAtLeast(1).toFloat())
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .width(62.dp)
                                    .height(4.dp)
                                    .clip(CircleShape),
                                color = palette.primaryBright,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )
                        }
                    }

                    // Currencies inline in landscape
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CurrencyChip(
                            label = "DIONS",
                            value = "${profile.totalDions}",
                            accent = palette.dion,
                            icon = { DionCrestIcon(palette.dion, 13.dp) }
                        )
                        CurrencyChip(
                            label = "GOLD",
                            value = "${profile.goldCoins}",
                            accent = palette.gold,
                            icon = { GoldCoinIcon(palette.gold, 13.dp) }
                        )
                        CurrencyChip(
                            label = if (profile.provisionalDiamonds > 0) "GEM (+${profile.provisionalDiamonds}P)" else "DIAMONDS",
                            value = "${profile.totalDiamondsDisplay}",
                            accent = palette.diamond,
                            icon = { DiamondGemIcon(palette.diamond, 13.dp) }
                        )
                    }

                    // Sync status pill
                    Surface(
                        onClick = onSyncClick,
                        shape = CircleShape,
                        color = syncColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, syncColor.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(syncColor.copy(alpha = hudPulse))
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = profile.syncStatus.label,
                                color = syncColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Tutorial / Guide button (reopen startup guide anytime)
                    if (onTutorialClick != null) {
                        Surface(
                            onClick = onTutorialClick,
                            shape = CircleShape,
                            color = palette.primary.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.85f)),
                            modifier = Modifier.semantics { contentDescription = "Open tutorial guide" }
                        ) {
                            Text(
                                text = "GUIDE",
                                color = palette.primaryBright,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Quick music toggle
                    if (showLabels) {
                        Surface(
                            onClick = onMusicToggle,
                            shape = CircleShape,
                            color = palette.bgCard,
                            border = BorderStroke(1.dp, palette.borderGlow),
                            modifier = Modifier.semantics {
                                contentDescription = if (profile.settings.musicEnabled) "Mute background music" else "Unmute background music"
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MusicNoteIcon(
                                    color = if (profile.settings.musicEnabled) palette.primaryBright else palette.textSecondary,
                                    muted = !profile.settings.musicEnabled,
                                    size = 13.dp
                                )
                                Text(
                                    text = if (profile.settings.musicEnabled) "MUSIC" else "MUTED",
                                    color = if (profile.settings.musicEnabled) palette.textPrimary else palette.textSecondary,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onMusicToggle() }
                                .semantics {
                                    contentDescription = if (profile.settings.musicEnabled) "Mute background music" else "Unmute background music"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(palette.bgCard)
                                    .border(1.dp, palette.borderGlow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                MusicNoteIcon(
                                    color = if (profile.settings.musicEnabled) palette.primaryBright else palette.textSecondary,
                                    muted = !profile.settings.musicEnabled,
                                    size = 15.dp
                                )
                            }
                        }
                    }

                    // Settings gear
                    if (showLabels) {
                        Surface(
                            onClick = onSettingsClick,
                            shape = CircleShape,
                            color = palette.bgCard,
                            border = BorderStroke(1.dp, palette.borderGlow),
                            modifier = Modifier.semantics { contentDescription = "Open settings" }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SettingsGearIcon(color = palette.textPrimary, size = 13.dp)
                                Text(
                                    text = "SETUP",
                                    color = palette.textPrimary,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onSettingsClick() }
                                .semantics { contentDescription = "Open settings" },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(palette.bgCard)
                                    .border(1.dp, palette.borderGlow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                SettingsGearIcon(color = palette.textPrimary, size = 15.dp)
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Level / XP pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(listOf(palette.primary, palette.secondary))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${profile.level}",
                                    color = Color(0xFF0B0E14),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = profile.callsign,
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                LinearProgressIndicator(
                                    progress = {
                                        (profile.xp.toFloat() / profile.xpToNextLevel.coerceAtLeast(1).toFloat())
                                            .coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .width(68.dp)
                                        .height(4.dp)
                                        .clip(CircleShape),
                                    color = palette.primaryBright,
                                    trackColor = Color.White.copy(alpha = 0.14f)
                                )
                            }
                        }

                        // Sync status pill
                        Surface(
                            onClick = onSyncClick,
                            shape = CircleShape,
                            color = syncColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, syncColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(syncColor)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = profile.syncStatus.label,
                                    color = syncColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.width(6.dp))

                        // Portrait Guide pill
                        if (onTutorialClick != null) {
                            Surface(
                                onClick = onTutorialClick,
                                shape = CircleShape,
                                color = palette.primary.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.8f)),
                                modifier = Modifier.semantics { contentDescription = "Open tutorial guide" }
                            ) {
                                Text(
                                    text = "GUIDE",
                                    color = palette.primaryBright,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                        }

                        // Quick music toggle
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onMusicToggle() }
                                .semantics {
                                    contentDescription = if (profile.settings.musicEnabled) "Mute background music" else "Unmute background music"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.bgCard)
                                    .border(1.dp, palette.borderGlow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                MusicNoteIcon(
                                    color = if (profile.settings.musicEnabled) palette.primaryBright else palette.textSecondary,
                                    muted = !profile.settings.musicEnabled,
                                    size = 16.dp
                                )
                            }
                        }

                        // Settings gear
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onSettingsClick() }
                                .semantics { contentDescription = "Open settings" },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.bgCard)
                                    .border(1.dp, palette.borderGlow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                SettingsGearIcon(color = palette.textPrimary, size = 16.dp)
                            }
                        }
                    }

                    Spacer(Modifier.height(7.dp))

                    // Currencies strip: Dions | Gold Coins | Diamonds (+provisional)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CurrencyChip(
                            label = "DIONS",
                            value = "${profile.totalDions}",
                            accent = palette.dion,
                            icon = { DionCrestIcon(palette.dion, 14.dp) }
                        )
                        CurrencyChip(
                            label = "GOLD",
                            value = "${profile.goldCoins}",
                            accent = palette.gold,
                            icon = { GoldCoinIcon(palette.gold, 14.dp) }
                        )
                        CurrencyChip(
                            label = if (profile.provisionalDiamonds > 0) "GEM (+${profile.provisionalDiamonds}P)" else "DIAMONDS",
                            value = "${profile.totalDiamondsDisplay}",
                            accent = palette.diamond,
                            icon = { DiamondGemIcon(palette.diamond, 14.dp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyChip(
    label: String,
    value: String,
    accent: Color,
    icon: @Composable () -> Unit
) {
    val palette = LocalSeasonPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.bgCard)
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(5.dp))
        Text(
            text = value,
            color = palette.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = accent,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String,
    profile: PlayerProfile,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.bgSurface,
        border = BorderStroke(1.dp, palette.borderGlow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.bgCard)
                    .border(1.dp, palette.borderGlow, RoundedCornerShape(10.dp))
                    .semantics { contentDescription = "Back" }
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                BackArrowIcon(color = palette.textPrimary, size = 18.dp)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoldCoinIcon(palette.gold, 13.dp)
                    Spacer(Modifier.width(3.dp))
                    Text("${profile.goldCoins}", color = palette.gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DiamondGemIcon(palette.diamond, 13.dp)
                    Spacer(Modifier.width(3.dp))
                    Text("${profile.totalDiamondsDisplay}", color = palette.diamond, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AnimatedCharacterStage(
    season: SeasonThemeId,
    outfit: CharacterOutfit,
    weapon: WeaponSpec,
    pet: PetCompanion,
    emoteCount: Int,
    onEmoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val transition = rememberInfiniteTransition(label = "stage_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    var lastEmoteTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(emoteCount) {
        if (emoteCount > 0) {
            lastEmoteTime = System.currentTimeMillis()
        }
    }
    val isEmoting = emoteCount > 0 && (System.currentTimeMillis() - lastEmoteTime) < 1600L

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(listOf(palette.stageTop, palette.stageBottom))
            )
            .border(1.5.dp, palette.borderGlow, RoundedCornerShape(22.dp))
            .clickable { onEmoteClick() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val baseY = h * 0.80f

            // Perspective neon floor grid beneath pedestal
            val horizonY = baseY - 22f
            drawLine(
                color = palette.primaryBright.copy(alpha = 0.16f),
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = 1.5f
            )
            for (g in 1..4) {
                val gy = horizonY + (h - horizonY) * (g / 4.2f) * (g / 4.2f)
                drawLine(
                    color = palette.primary.copy(alpha = 0.12f + g * 0.02f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.2f
                )
            }
            for (v in -4..4) {
                drawLine(
                    color = palette.primary.copy(alpha = 0.10f),
                    start = Offset(cx + v * w * 0.07f, horizonY),
                    end = Offset(cx + v * w * 0.22f, h),
                    strokeWidth = 1.2f
                )
            }

            // Ambient spotlight cone + animated sweeping light sheen
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.14f, 0f)
                    lineTo(cx + w * 0.14f, 0f)
                    lineTo(cx + w * 0.38f, baseY)
                    lineTo(cx - w * 0.38f, baseY)
                    close()
                },
                brush = Brush.verticalGradient(
                    listOf(palette.primary.copy(alpha = 0.26f), Color.Transparent)
                )
            )
            val sweepX = w * (((phase / (Math.PI * 2f).toFloat()) * 1.4f) - 0.2f)
            drawPath(
                path = Path().apply {
                    moveTo(sweepX - w * 0.06f, 0f)
                    lineTo(sweepX + w * 0.04f, 0f)
                    lineTo(sweepX - w * 0.14f, h)
                    lineTo(sweepX - w * 0.24f, h)
                    close()
                },
                color = Color.White.copy(alpha = 0.045f)
            )

            // Seasonal floating particles (24 lively glowing embers/sparks)
            for (i in 0 until 24) {
                val seed = i * 1.37f
                val px = ((w * ((i * 73 % 100) / 100f)) + sin(phase + seed) * 16f).coerceIn(0f, w)
                val py = (h - (((phase / (Math.PI * 2f).toFloat()) + i * 0.085f) % 1f) * h)
                val pr = if (season == SeasonThemeId.WINTER_FROST) 3.8f else 2.9f
                val alpha = 0.42f + 0.45f * sin(phase * 2.2f + seed).coerceAtLeast(0f)
                drawCircle(
                    color = palette.particleColor.copy(alpha = alpha * 0.28f),
                    radius = pr * 2.4f,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = palette.particleColor.copy(alpha = alpha),
                    radius = pr,
                    center = Offset(px, py)
                )
            }

            // Holographic stage pedestal + rotating energy dashed outer ring
            val ringBreath = 0.5f + 0.5f * sin(phase * 2f)
            drawOval(
                color = palette.primary.copy(alpha = 0.22f + 0.08f * ringBreath),
                topLeft = Offset(cx - w * 0.30f, baseY - 14f),
                size = Size(w * 0.60f, 44f)
            )
            drawOval(
                color = palette.secondary.copy(alpha = 0.42f + 0.25f * ringBreath),
                topLeft = Offset(cx - w * 0.33f, baseY - 17f),
                size = Size(w * 0.66f, 50f),
                style = Stroke(
                    width = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), phase * 24f)
                )
            )
            drawOval(
                color = palette.primaryBright.copy(alpha = 0.85f),
                topLeft = Offset(cx - w * 0.26f, baseY - 8f),
                size = Size(w * 0.52f, 30f),
                style = Stroke(width = 3.2f)
            )
            // Character soft floor shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.36f),
                topLeft = Offset(cx - 46f, baseY - 6f),
                size = Size(92f, 18f)
            )
            if (isEmoting) {
                val pulse = (sin(phase * 5f) + 1f) * 0.5f
                drawOval(
                    color = palette.secondary.copy(alpha = 0.72f),
                    topLeft = Offset(cx - w * (0.29f + 0.09f * pulse), baseY - 18f),
                    size = Size(w * (0.58f + 0.18f * pulse), 52f),
                    style = Stroke(width = 4.5f)
                )
            }

            // Bobbing motion (stronger when emoting)
            val bob = sin(phase * if (isEmoting) 4f else 1.5f) * if (isEmoting) 10f else 4f
            val outfitPrimary = Color(outfit.primaryColorHex)
            val outfitAccent = Color(outfit.accentColorHex)
            val visor = Color(outfit.visorColorHex)
            val weaponBody = Color(weapon.skinColorHex)
            val weaponGlow = Color(weapon.glowColorHex)

            // Legs
            drawRoundRect(outfitPrimary, Offset(cx - 28f, baseY - 76f + bob * 0.3f), Size(21f, 70f), CornerRadius(10f))
            drawRoundRect(outfitPrimary, Offset(cx + 7f, baseY - 76f + bob * 0.3f), Size(21f, 70f), CornerRadius(10f))
            drawRoundRect(outfitAccent, Offset(cx - 28f, baseY - 18f), Size(24f, 14f), CornerRadius(6f))
            drawRoundRect(outfitAccent, Offset(cx + 4f, baseY - 18f), Size(24f, 14f), CornerRadius(6f))

            // Torso armor
            drawRoundRect(outfitPrimary, Offset(cx - 38f, baseY - 162f + bob), Size(76f, 92f), CornerRadius(18f))
            // Tactical chest plate & trim
            drawPath(
                path = Path().apply {
                    moveTo(cx - 30f, baseY - 154f + bob)
                    lineTo(cx + 30f, baseY - 154f + bob)
                    lineTo(cx + 22f, baseY - 102f + bob)
                    lineTo(cx, baseY - 90f + bob)
                    lineTo(cx - 22f, baseY - 102f + bob)
                    close()
                },
                color = outfitAccent.copy(alpha = 0.85f)
            )
            // Center core glow
            drawCircle(visor, radius = 8f, center = Offset(cx, baseY - 128f + bob))

            // Shoulders & Arms
            val waveOffset = if (isEmoting) sin(phase * 6f) * 28f - 18f else 0f
            drawRoundRect(outfitPrimary, Offset(cx - 56f, baseY - 156f + bob + waveOffset), Size(20f, 66f), CornerRadius(10f))
            drawRoundRect(outfitPrimary, Offset(cx + 36f, baseY - 156f + bob), Size(20f, 60f), CornerRadius(10f))
            drawRoundRect(outfitAccent, Offset(cx - 58f, baseY - 160f + bob + waveOffset), Size(24f, 18f), CornerRadius(8f))
            drawRoundRect(outfitAccent, Offset(cx + 34f, baseY - 160f + bob), Size(24f, 18f), CornerRadius(8f))

            // Head & Tactical Helmet
            drawCircle(outfitPrimary, radius = 29f, center = Offset(cx, baseY - 192f + bob))
            drawRoundRect(
                color = visor,
                topLeft = Offset(cx - 19f, baseY - 201f + bob),
                size = Size(38f, 13f),
                cornerRadius = CornerRadius(6f)
            )
            drawLine(
                color = outfitAccent,
                start = Offset(cx - 22f, baseY - 216f + bob),
                end = Offset(cx + 22f, baseY - 216f + bob),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Equipped Weapon held across right arm
            val wx = cx + 10f
            val wy = baseY - 122f + bob
            drawRoundRect(weaponBody, Offset(wx, wy), Size(92f, 16f), CornerRadius(5f))
            drawRoundRect(weaponGlow, Offset(wx + 12f, wy + 3f), Size(54f, 5f), CornerRadius(2f))
            drawRoundRect(Color(0xFF101318), Offset(wx + 24f, wy + 15f), Size(10f, 18f), CornerRadius(3f))
            drawCircle(weaponGlow.copy(alpha = 0.8f), radius = 6f, center = Offset(wx + 94f, wy + 8f))

            // Floating Companion Pet on left side
            val petX = cx - w * 0.25f + cos(phase * 1.4f) * 8f
            val petY = baseY - 96f + sin(phase * 2.2f) * 10f
            val petBody = Color(pet.bodyColorHex)
            val petAccent = Color(pet.accentColorHex)
            drawCircle(petAccent.copy(alpha = 0.2f), radius = 30f, center = Offset(petX, petY))
            drawCircle(petBody, radius = 20f, center = Offset(petX, petY))
            // Pet ears / antennae
            drawLine(petAccent, Offset(petX - 10f, petY - 16f), Offset(petX - 16f, petY - 29f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(petAccent, Offset(petX + 10f, petY - 16f), Offset(petX + 16f, petY - 29f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF0B0E14), radius = 4f, center = Offset(petX - 7f, petY - 2f))
            drawCircle(Color(0xFF0B0E14), radius = 4f, center = Offset(petX + 7f, petY - 2f))
            drawCircle(petAccent, radius = 3f, center = Offset(petX, petY + 6f))
        }

        // Top-left active weapon / outfit chip
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.festivalBadgeBg.copy(alpha = 0.94f))
                    .border(1.dp, palette.primaryBright.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(palette.primaryBright.copy(alpha = (0.55f + 0.45f * sin(phase * 3f)).coerceIn(0f, 1f)))
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = season.festivalBadge,
                        color = palette.festivalBadgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "OUTFIT · ${outfit.name}",
                color = palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "GUN · ${weapon.name}  |  PET · ${pet.name}",
                color = palette.primaryBright,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Tap-to-emote pill
        Surface(
            onClick = onEmoteClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            shape = CircleShape,
            color = palette.bgCard.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.6f))
        ) {
            Text(
                text = if (isEmoting) "EMOTE!" else "TAP EMOTE",
                color = palette.secondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
fun BottomActionBar(
    onModesClick: () -> Unit,
    onLoadoutClick: () -> Unit,
    onStartClick: () -> Unit,
    onStoreClick: () -> Unit,
    onLuckRoyaleClick: () -> Unit,
    startLabel: String,
    festivalTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.bgSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, palette.borderGlow)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavButton("Modes", "modes", onModesClick, Modifier.weight(1f))
                BottomNavButton("Loadout", "loadout", onLoadoutClick, Modifier.weight(1f))
                Button(
                    onClick = onStartClick,
                    modifier = Modifier
                        .weight(1.65f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = Color(0xFF0B0E14)
                    )
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = startLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Text(
                            text = festivalTag,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
                BottomNavButton("Store", "store", onStoreClick, Modifier.weight(1f))
                BottomNavButton("Royale", "royale", onLuckRoyaleClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BottomNavButton(
    label: String,
    iconKind: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.bgCard)
            .border(1.dp, palette.borderGlow.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NavActionIcon(kind = iconKind, color = palette.primaryBright, size = 18.dp)
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = palette.textPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BannerToastOverlay(
    banner: UiBannerMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    LaunchedEffect(banner?.id) {
        if (banner != null) {
            delay(2800L)
            onDismiss()
        }
    }
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        banner?.let { msg ->
            val accent = if (msg.isError) palette.kill else palette.primaryBright
            Surface(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = palette.bgCard.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, accent)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DionCrestIcon(color = accent, size = 20.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = msg.title,
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (msg.subtitle.isNotBlank()) {
                            Text(
                                text = msg.subtitle,
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
