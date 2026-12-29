package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import com.prudhviraj.prudhvidionstrike.ui.components.AnimatedCharacterStage
import com.prudhviraj.prudhvidionstrike.ui.components.BottomActionBar
import com.prudhviraj.prudhvidionstrike.ui.components.CrosshairIcon
import com.prudhviraj.prudhvidionstrike.ui.components.DiamondGemIcon
import com.prudhviraj.prudhvidionstrike.ui.components.DionCrestIcon
import com.prudhviraj.prudhvidionstrike.ui.components.GoldCoinIcon
import com.prudhviraj.prudhvidionstrike.ui.components.ShieldBadgeIcon
import com.prudhviraj.prudhvidionstrike.ui.components.TopHudBar
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    emoteCount: Int,
    onEmoteClick: () -> Unit,
    onSyncClick: () -> Unit,
    onMusicToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    onModesClick: () -> Unit,
    onLoadoutClick: () -> Unit,
    onStoreClick: () -> Unit,
    onLuckRoyaleClick: () -> Unit,
    onRulesClick: () -> Unit,
    onSeasonSelect: (SeasonThemeId) -> Unit,
    onClaimMission: (String) -> Unit,
    onStartMatch: () -> Unit,
    modifier: Modifier = Modifier,
    onTutorialClick: () -> Unit = {}
) {
    val palette = LocalSeasonPalette.current
    val outfit = GameCatalog.outfitById(profile.equippedOutfitId)
    val weapon = GameCatalog.weaponById(profile.equippedWeaponId)
    val pet = GameCatalog.petById(profile.equippedPetId)
    val lobbyMotion = rememberInfiniteTransition(label = "lobby_active_ui")
    val shimmerProgress by lobbyMotion.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "start_shimmer"
    )
    val glowPulse by lobbyMotion.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "start_glow"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.bgDeep, palette.bgSurface))
            )
    ) {
        TopHudBar(
            profile = profile,
            onSyncClick = onSyncClick,
            onMusicToggle = onMusicToggle,
            onSettingsClick = onSettingsClick,
            onTutorialClick = onTutorialClick
        )

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isLandscape = maxWidth >= 600.dp
            if (isLandscape) {
                // Prudhvi Dion Strike classic 3-column landscape lobby
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LEFT RAIL: Brand, Honor/Shield, Quick Nav, Career Stats
                    Column(
                        modifier = Modifier
                            .weight(0.28f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = "PRUDHVI DION STRIKE",
                                        color = palette.primaryBright,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.3.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "v1.5 OFFLINE · ${profile.activeSeason.eventSubtitle}",
                                    color = palette.textSecondary,
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = onRulesClick,
                                shape = RoundedCornerShape(8.dp),
                                color = palette.bgCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (profile.honorScore >= 70) palette.synced.copy(alpha = 0.6f)
                                    else palette.kill.copy(alpha = 0.8f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ShieldBadgeIcon(
                                        color = if (profile.honorScore >= 70) palette.synced else palette.kill,
                                        size = 13.dp
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${profile.honorScore}",
                                        color = palette.textPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Compact seasonal selector row (scrolls cleanly)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SeasonThemeId.entries.forEach { season ->
                                val selected = season == profile.activeSeason
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) Brush.horizontalGradient(listOf(palette.primary, palette.primaryBright))
                                            else Brush.horizontalGradient(listOf(palette.bgCard, palette.bgCard))
                                        )
                                        .border(
                                            if (selected) 1.4.dp else 1.dp,
                                            if (selected) Color.White.copy(alpha = 0.72f) else palette.borderGlow.copy(alpha = 0.42f),
                                            CircleShape
                                        )
                                        .clickable { onSeasonSelect(season) }
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = season.displayName.substringBefore(" "),
                                        color = if (selected) Color(0xFF0B0E14) else palette.textPrimary,
                                        fontSize = 9.sp,
                                        fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Left quick Prudhvi Dion Strike action buttons with custom icons & gradient sheen
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                QuickLobbyTile("LOADOUT", palette.secondary, onLoadoutClick, Modifier.weight(1f)) {
                                    CrosshairIcon(palette.secondary, 13.dp)
                                }
                                QuickLobbyTile("STORE", palette.gold, onStoreClick, Modifier.weight(1f)) {
                                    GoldCoinIcon(palette.gold, 13.dp)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                QuickLobbyTile("ROYALE", palette.primaryBright, onLuckRoyaleClick, Modifier.weight(1f)) {
                                    DiamondGemIcon(palette.primaryBright, 13.dp)
                                }
                                QuickLobbyTile("RULES", palette.synced, onRulesClick, Modifier.weight(1f)) {
                                    ShieldBadgeIcon(palette.synced, 13.dp)
                                }
                            }
                        }

                        // 2x2 Career Stats Grid
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                MiniStatCard("MATCHES", "${profile.matchesPlayed}", palette.textPrimary, Modifier.weight(1f))
                                MiniStatCard("BOOYAHS", "${profile.booyahs}", palette.gold, Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                MiniStatCard("KILLS x10", "${profile.totalKills}", palette.kill, Modifier.weight(1f))
                                MiniStatCard("KNOCKS x5", "${profile.totalKnocks}", palette.knock, Modifier.weight(1f))
                            }
                        }
                    }

                    // CENTER STAGE: Hero Animated Character + Weapon + Pet
                    AnimatedCharacterStage(
                        season = profile.activeSeason,
                        outfit = outfit,
                        weapon = weapon,
                        pet = pet,
                        emoteCount = emoteCount,
                        onEmoteClick = onEmoteClick,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    )

                    // RIGHT RAIL: Active Mode Selector, Local Missions, Big Fiery START button
                    Column(
                        modifier = Modifier
                            .weight(0.30f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // Local Missions compact scrollable box
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.bgCard,
                            border = BorderStroke(1.dp, palette.borderGlow.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "MISSIONS",
                                        color = palette.primaryBright,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "C:${profile.supplyCrates} · V:${profile.luckRoyaleVouchers}",
                                        color = palette.textSecondary,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                GameCatalog.localMissions.forEach { mission ->
                                    val progress = (profile.missionProgress[mission.id] ?: 0).coerceAtMost(mission.target)
                                    val claimed = mission.id in profile.claimedMissionIds
                                    val ready = progress >= mission.target && !claimed
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(palette.bgSurface.copy(alpha = 0.78f))
                                            .border(
                                                0.8.dp,
                                                if (ready) palette.primaryBright.copy(alpha = glowPulse) else Color.White.copy(alpha = 0.06f),
                                                RoundedCornerShape(7.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mission.title,
                                                color = palette.textPrimary,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(1.dp))
                                            LinearProgressIndicator(
                                                progress = { progress.toFloat() / mission.target.coerceAtLeast(1) },
                                                modifier = Modifier
                                                    .fillMaxWidth(0.92f)
                                                    .height(3.dp)
                                                    .clip(CircleShape),
                                                color = if (claimed) palette.synced else palette.primaryBright,
                                                trackColor = Color.White.copy(alpha = 0.14f)
                                            )
                                            Text(
                                                text = "$progress/${mission.target} · +${mission.goldReward}G +${mission.diamondReward}D",
                                                color = palette.textSecondary,
                                                fontSize = 7.5.sp
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Button(
                                            onClick = { onClaimMission(mission.id) },
                                            enabled = ready,
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp, vertical = 1.dp),
                                            modifier = Modifier
                                                .height(24.dp)
                                                .semantics {
                                                    contentDescription = when {
                                                        claimed -> "${mission.title} completed"
                                                        ready -> "Claim reward for ${mission.title}"
                                                        else -> "Mission in progress: ${mission.title}"
                                                    }
                                                },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.primary,
                                                contentColor = Color(0xFF0B0E14),
                                                disabledContainerColor = palette.bgCard,
                                                disabledContentColor = palette.textSecondary
                                            ),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    claimed -> "DONE"
                                                    ready -> "CLAIM"
                                                    else -> "GO"
                                                },
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Active Mode Pill (Prudhvi Dion Strike bottom-right mode selector above START)
                        Surface(
                            onClick = onModesClick,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = palette.bgCard,
                            border = BorderStroke(1.dp, palette.borderGlow)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DionCrestIcon(color = palette.dion, size = 20.dp)
                                Spacer(Modifier.width(7.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.selectedMode.title,
                                        color = palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "10K / 5N · Tap to switch",
                                        color = palette.textSecondary,
                                        fontSize = 9.sp,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "MODES",
                                    color = palette.secondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Iconic Big Prudhvi Dion Strike START Button with live diagonal shimmer + pulsing border
                        Surface(
                            onClick = onStartMatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.8.dp, Color.White.copy(alpha = 0.45f + 0.45f * glowPulse))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(palette.primary, palette.primaryBright, palette.gold))),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val sx = size.width * shimmerProgress
                                    val band = size.width * 0.22f
                                    drawPath(
                                        path = Path().apply {
                                            moveTo(sx - band * 0.4f, 0f)
                                            lineTo(sx + band * 0.4f, 0f)
                                            lineTo(sx - band * 0.9f, size.height)
                                            lineTo(sx - band * 1.7f, size.height)
                                            close()
                                        },
                                        color = Color.White.copy(alpha = 0.28f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (profile.selectedMode.isLocalMultiplayer) "START MP" else "START",
                                        color = Color(0xFF0B0E14),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.6.sp
                                    )
                                    Text(
                                        text = profile.activeSeason.festivalBadge,
                                        color = Color(0xFF0B0E14).copy(alpha = 0.80f),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Fallback portrait / narrow split-screen column
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PRUDHVI DION STRIKE",
                                    color = palette.primaryBright,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = profile.activeSeason.eventSubtitle,
                                    color = palette.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                onClick = onRulesClick,
                                shape = RoundedCornerShape(10.dp),
                                color = palette.bgCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (profile.honorScore >= 70) palette.synced.copy(alpha = 0.6f)
                                    else palette.kill.copy(alpha = 0.8f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ShieldBadgeIcon(
                                        color = if (profile.honorScore >= 70) palette.synced else palette.kill,
                                        size = 15.dp
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Honor ${profile.honorScore}",
                                        color = palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            SeasonThemeId.entries.forEach { season ->
                                val selected = season == profile.activeSeason
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) palette.primary else palette.bgCard)
                                        .border(
                                            1.dp,
                                            if (selected) palette.primaryBright else palette.borderGlow.copy(alpha = 0.4f),
                                            CircleShape
                                        )
                                        .clickable { onSeasonSelect(season) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = season.displayName,
                                        color = if (selected) Color(0xFF0B0E14) else palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        AnimatedCharacterStage(
                            season = profile.activeSeason,
                            outfit = outfit,
                            weapon = weapon,
                            pet = pet,
                            emoteCount = emoteCount,
                            onEmoteClick = onEmoteClick,
                            modifier = Modifier.height(275.dp)
                        )

                        Surface(
                            onClick = onModesClick,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.bgCard,
                            border = BorderStroke(1.dp, palette.borderGlow)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DionCrestIcon(color = palette.dion, size = 28.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.selectedMode.title,
                                        color = palette.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${profile.selectedMode.subtitle} · ${profile.selectedMode.eventModifier}",
                                        color = palette.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "CHANGE",
                                    color = palette.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatCard("MATCHES", "${profile.matchesPlayed}", palette.textPrimary, Modifier.weight(1f))
                            MiniStatCard("KILLS (x10)", "${profile.totalKills}", palette.kill, Modifier.weight(1f))
                            MiniStatCard("KNOCKS (x5)", "${profile.totalKnocks}", palette.knock, Modifier.weight(1f))
                            MiniStatCard("BOOYAHS", "${profile.booyahs}", palette.gold, Modifier.weight(1f))
                        }
                    }

                    BottomActionBar(
                        onModesClick = onModesClick,
                        onLoadoutClick = onLoadoutClick,
                        onStartClick = onStartMatch,
                        onStoreClick = onStoreClick,
                        onLuckRoyaleClick = onLuckRoyaleClick,
                        startLabel = if (profile.selectedMode.isLocalMultiplayer) "START MP" else "START MATCH",
                        festivalTag = profile.activeSeason.festivalBadge
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickLobbyTile(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    val palette = LocalSeasonPalette.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(9.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.68f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), palette.bgCard)))
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                icon?.invoke()
                Text(
                    text = label,
                    color = palette.textPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.55f)
                    .height(2.dp)
                    .background(accent.copy(alpha = 0.85f), CircleShape)
            )
        }
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val palette = LocalSeasonPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.14f), palette.bgCard)))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.5f)
                .height(2.dp)
                .background(color.copy(alpha = 0.78f), CircleShape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = color,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
