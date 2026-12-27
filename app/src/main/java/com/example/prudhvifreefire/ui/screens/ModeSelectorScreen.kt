package com.example.prudhvifreefire.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prudhvifreefire.data.GameRulesEngine
import com.example.prudhvifreefire.model.GameMode
import com.example.prudhvifreefire.model.PlayerProfile
import com.example.prudhvifreefire.ui.components.DionCrestIcon
import com.example.prudhvifreefire.ui.components.SubScreenHeader
import com.example.prudhvifreefire.ui.theme.LocalSeasonPalette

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
            subtitle = "Offline Solo · Bot Squads · Offline Multiplayer",
            profile = profile,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.festivalBadgeBg,
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DionCrestIcon(palette.dion, 20.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Active Ruleset: +10 Dions Kill · +5 Dions Knock (Kept on Teammate Finish) · 0 Self/Hazard",
                            color = palette.festivalBadgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            items(GameMode.entries) { mode ->
                val selected = profile.selectedMode == mode
                val eligible = GameRulesEngine.isModeEligible(mode, profile.honorScore)
                Surface(
                    onClick = { onSelectMode(mode) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.bgCard,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = when {
                            !eligible -> palette.kill.copy(alpha = 0.55f)
                            selected -> palette.primaryBright
                            mode.isLocalMultiplayer -> palette.secondary.copy(alpha = 0.75f)
                            else -> palette.borderGlow.copy(alpha = 0.45f)
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when {
                                                mode.isLocalMultiplayer -> palette.secondary.copy(alpha = 0.22f)
                                                mode.isTraining -> palette.synced.copy(alpha = 0.20f)
                                                else -> palette.primary.copy(alpha = 0.22f)
                                            }
                                        )
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = mode.category,
                                        color = when {
                                            mode.isLocalMultiplayer -> palette.secondary
                                            mode.isTraining -> palette.synced
                                            else -> palette.primaryBright
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = mode.title,
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "10 Kill / 5 Knock",
                                color = palette.dion,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "${mode.subtitle} · ${mode.eventModifier}",
                            color = palette.textSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (!eligible) {
                                    "Locked: Requires Honor ${GameRulesEngine.MIN_HONOR_FOR_RANKED_MODES}+"
                                } else {
                                    "Base +${mode.baseGoldReward} Gold · +${mode.baseDiamondGrant} Prov. Diamonds · ${mode.matchDurationSec}s"
                                },
                                color = if (!eligible) palette.kill else palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (!eligible) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onStartMode(mode) },
                                enabled = eligible,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (mode.isLocalMultiplayer) palette.secondary else palette.primary,
                                    contentColor = Color(0xFF0B0E14)
                                )
                            ) {
                                Text(
                                    text = when (mode) {
                                        GameMode.LAN_HOTSPOT_VERSUS -> "OPEN ROOM"
                                        GameMode.LOCAL_2P_DUEL -> "PLAY 2P"
                                        else -> "PLAY"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
