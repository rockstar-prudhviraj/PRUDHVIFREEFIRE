package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.model.GameMode
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.ui.components.DionCrestIcon
import com.prudhviraj.prudhvidionstrike.ui.components.SubScreenHeader
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette

@Composable
fun ModeSelectorScreen(
    profile: PlayerProfile,
    onSelectMode: (GameMode) -> Unit,
    onStartMode: (GameMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgDeep, palette.bgSurface)))
    ) {
        SubScreenHeader(
            title = "Mode Selector",
            subtitle = "Offline Solo · Bot Squads · Local Multiplayer",
            profile = profile,
            onBack = onBack
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth >= 600.dp
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.festivalBadgeBg,
                        border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.72f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DionCrestIcon(palette.dion, 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Active Ruleset: +10 Dions Kill · +5 Dions Knock (Kept on Teammate Finish) · 0 Self/Hazard",
                                color = palette.festivalBadgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (isLandscape) {
                    val rows = GameMode.entries.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            pair.forEach { mode ->
                                ModeCard(
                                    mode = mode,
                                    selected = profile.selectedMode == mode,
                                    eligible = GameRulesEngine.isModeEligible(mode, profile.honorScore),
                                    onSelect = { onSelectMode(mode) },
                                    onStart = { onStartMode(mode) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(GameMode.entries) { mode ->
                        ModeCard(
                            mode = mode,
                            selected = profile.selectedMode == mode,
                            eligible = GameRulesEngine.isModeEligible(mode, profile.honorScore),
                            onSelect = { onSelectMode(mode) },
                            onStart = { onStartMode(mode) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun ModeCard(
    mode: GameMode,
    selected: Boolean,
    eligible: Boolean,
    onSelect: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val accent = when {
        mode.isLocalMultiplayer -> palette.secondary
        mode.isTraining -> palette.synced
        else -> palette.primaryBright
    }
    Surface(
        onClick = onSelect,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = when {
                !eligible -> palette.kill.copy(alpha = 0.55f)
                selected -> palette.primaryBright
                mode.isLocalMultiplayer -> palette.secondary.copy(alpha = 0.72f)
                else -> palette.borderGlow.copy(alpha = 0.45f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (selected) accent.copy(alpha = 0.20f) else accent.copy(alpha = 0.08f),
                            palette.bgCard
                        )
                    )
                )
                .padding(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = mode.category,
                            color = accent,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = mode.title,
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "10K / 5N",
                    color = palette.dion,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "${mode.subtitle} · ${mode.eventModifier}",
                color = palette.textSecondary,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (!eligible) {
                        "Locked: Honor ${GameRulesEngine.MIN_HONOR_FOR_RANKED_MODES}+"
                    } else {
                        "+${mode.baseGoldReward}G · +${mode.baseDiamondGrant}D · ${mode.matchDurationSec}s"
                    },
                    color = if (!eligible) palette.kill else palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = if (!eligible) FontWeight.Bold else FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onStart,
                    enabled = eligible,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mode.isLocalMultiplayer) palette.secondary else palette.primary,
                        contentColor = Color(0xFF0B0E14)
                    )
                ) {
                    Text(
                        text = when (mode) {
                            GameMode.LAN_HOTSPOT_VERSUS -> "OPEN ROOM"
                            GameMode.MULTIPLAYER_WITH_BOTS -> "PLAY 2P+BOTS"
                            GameMode.LOCAL_2P_DUEL -> "PLAY 2P"
                            else -> "PLAY"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
