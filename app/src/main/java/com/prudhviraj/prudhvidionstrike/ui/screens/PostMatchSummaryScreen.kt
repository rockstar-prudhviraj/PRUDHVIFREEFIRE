package com.prudhviraj.prudhvidionstrike.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.prudhviraj.prudhvidionstrike.model.MatchResult
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SyncStatus
import com.prudhviraj.prudhvidionstrike.ui.components.DiamondGemIcon
import com.prudhviraj.prudhvidionstrike.ui.components.DionCrestIcon
import com.prudhviraj.prudhvidionstrike.ui.components.GoldCoinIcon
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette

@Composable
fun PostMatchSummaryScreen(
    profile: PlayerProfile,
    result: MatchResult,
    onSyncNow: () -> Unit,
    onPlayAgain: () -> Unit,
    onReturnToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val won = result.placement == 1 && !result.earlyExit
    val syncColor = when (result.syncState) {
        SyncStatus.SYNCED -> palette.synced
        SyncStatus.PENDING -> palette.gold
        SyncStatus.OFFLINE -> Color(0xFFB0BEC5)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.stageTop, palette.bgDeep)))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (won) palette.primary else palette.bgCard)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = when {
                    result.earlyExit -> "EXITED EARLY"
                    won -> "BOOYAH! #1"
                    else -> "RANK #${result.placement} / ${result.totalParticipants}"
                },
                color = if (won) Color(0xFF0B0E14) else palette.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        }

        Text(
            text = "${result.mode.title} · ${result.durationSec}s",
            color = palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        // Net Dions Hero Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.bgCard,
            border = BorderStroke(2.dp, palette.dion)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DionCrestIcon(palette.dion, 26.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "+${result.dionsEarned} NET DIONS",
                        color = palette.dion,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                SummaryBreakdownRow("Confirmed Kills (×10)", "${result.kills}  →  +${result.kills * 10} Dions", palette.kill)
                SummaryBreakdownRow("Knockdowns (×5)", "${result.knocks}  →  +${result.knocks * 5} Dions", palette.knock)
                if (result.teammateFinishesOnMyKnocks > 0) {
                    SummaryBreakdownRow(
                        "Teammate Finishes (Kept)",
                        "${result.teammateFinishesOnMyKnocks} knock(s) kept +5",
                        palette.synced
                    )
                }
                SummaryBreakdownRow("Self-Knock / Hazards (×0)", "${result.selfOrHazards}  →  0 Dions", palette.textSecondary)
            }
        }

        // Dual Currency Rewards & Sync Status
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.bgCard,
            border = BorderStroke(1.dp, palette.borderGlow)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("MATCH REWARDS & RECONCILIATION", color = palette.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Black)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RewardTile(
                        modifier = Modifier.weight(1f),
                        label = "GOLD COINS",
                        value = "+${result.goldEarned}",
                        color = palette.gold,
                        icon = { GoldCoinIcon(palette.gold, 18.dp) }
                    )
                    RewardTile(
                        modifier = Modifier.weight(1f),
                        label = if (result.diamondCapHit) "PROV. (CAP HIT)" else "PROV. DIAMONDS",
                        value = "+${result.provisionalDiamondsCredited}",
                        color = palette.diamond,
                        icon = { DiamondGemIcon(palette.diamond, 18.dp) }
                    )
                }

                SummaryBreakdownRow(
                    "XP Earned (Lv.${profile.level})",
                    "+${result.xpEarned} XP",
                    palette.primaryBright
                )
                SummaryBreakdownRow(
                    "Honor Score Change",
                    "${if (result.honorDelta >= 0) "+" else ""}${result.honorDelta}  (Now ${profile.honorScore}/100)",
                    if (result.honorDelta >= 0) palette.synced else palette.kill
                )
                SummaryBreakdownRow(
                    "Sync State",
                    result.syncState.label,
                    syncColor
                )

                if (result.syncState != SyncStatus.SYNCED) {
                    Button(
                        onClick = onSyncNow,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 320.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.synced, contentColor = Color(0xFF0B0E14)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("VERIFY & SYNC REWARDS", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onReturnToLobby,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.bgCard, contentColor = palette.textPrimary),
                border = BorderStroke(1.dp, palette.borderGlow),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("LOBBY", fontWeight = FontWeight.Black)
            }
            Button(
                onClick = onPlayAgain,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("PLAY AGAIN", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun SummaryBreakdownRow(label: String, value: String, valueColor: Color) {
    val palette = LocalSeasonPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun RewardTile(
    label: String,
    value: String,
    color: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.bgSurface)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = palette.textSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
