package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.data.LanRole
import com.prudhviraj.prudhvidionstrike.data.LanTeamMode
import com.prudhviraj.prudhvidionstrike.data.LocalLanMultiplayerEngine
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.ui.components.SubScreenHeader
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette

@Composable
fun LanLobbyScreen(
    profile: PlayerProfile,
    lanEngine: LocalLanMultiplayerEngine,
    onStartLanMatch: () -> Unit,
    onStartLanMatchWithBackfill: () -> Unit,
    onPlaySameDevice2PWithBots: () -> Unit,
    onPlaySameDevice2P: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val status by lanEngine.status.collectAsState()
    val roomConfig = status.roomConfig
    val (effEnemies, effAllies) = roomConfig.computeEffectiveBots(status.peerConnected)
    var targetIp by remember { mutableStateOf("192.168.43.1") }

    // Auto-launch client into the synced arena when the host broadcasts START.
    LaunchedEffect(status.matchStarted) {
        if (status.matchStarted) {
            lanEngine.clearMatchStartedFlag()
            onStartLanMatch()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgDeep, palette.bgSurface)))
    ) {
        SubScreenHeader(
            title = "Multiplayer Room · Players + Bots",
            subtitle = "Zero Internet · Private Wi-Fi/Hotspot + AI Bot Backfill",
            profile = profile,
            onBack = {
                lanEngine.stop()
                onBack()
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Room Status & Connection Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.bgCard,
                border = BorderStroke(1.5.dp, palette.secondary.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("YOUR LOCAL IP", color = palette.secondary, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = "${status.localIp}:${status.port}",
                                color = palette.textPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (status.peerConnected) palette.synced.copy(alpha = 0.2f) else palette.primary.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (status.peerConnected) palette.synced else palette.primaryBright)
                        ) {
                            Text(
                                text = if (status.peerConnected) "P1 + P2 LINKED" else "BACKFILL READY",
                                color = if (status.peerConnected) palette.synced else palette.primaryBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(status.statusText, color = palette.textSecondary, fontSize = 11.sp)
                    status.errorText?.let { err ->
                        Text(err, color = palette.kill, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                    if (status.peerConnected) {
                        Text(
                            text = "Connected Peer: ${status.peerCallsign ?: "PEER-02"} · ${roomConfig.teamMode.label}",
                            color = palette.synced,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Room Setup & AI Bot Matchmaking Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.bgCard,
                border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "ROOM SETUP & MATCHMAKING",
                            color = palette.primaryBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "LIVE: $effEnemies ENEMY · $effAllies ALLY BOTS",
                            color = palette.dion,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // Team mode toggle
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        LanTeamMode.entries.forEach { tm ->
                            val selected = roomConfig.teamMode == tm
                            if (selected) {
                                Button(
                                    onClick = { lanEngine.updateRoomConfig(roomConfig.copy(teamMode = tm)) },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.secondary,
                                        contentColor = Color(0xFF0B0E14)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        if (tm == LanTeamMode.COOP_WITH_BOTS) "CO-OP + BOTS" else "VERSUS + BOTS",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.5.sp
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { lanEngine.updateRoomConfig(roomConfig.copy(teamMode = tm)) },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    border = BorderStroke(1.dp, palette.borderGlow),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        if (tm == LanTeamMode.COOP_WITH_BOTS) "CO-OP + BOTS" else "VERSUS + BOTS",
                                        color = palette.textSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }

                    // Enemy & Ally bot count chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ENEMY BOTS", color = palette.textSecondary, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(4, 6, 8, 12).forEach { count ->
                                    CountChip(
                                        label = "$count",
                                        selected = roomConfig.enemyBotCount == count,
                                        activeColor = palette.kill,
                                        onClick = { lanEngine.updateRoomConfig(roomConfig.copy(enemyBotCount = count)) }
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ALLY BOTS", color = palette.textSecondary, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(0, 1, 2, 3).forEach { count ->
                                    CountChip(
                                        label = "$count",
                                        selected = roomConfig.allyBotCount == count,
                                        activeColor = palette.synced,
                                        onClick = { lanEngine.updateRoomConfig(roomConfig.copy(allyBotCount = count)) }
                                    )
                                }
                            }
                        }
                    }

                    // Bot Backfill switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "AI Bot Backfill",
                                color = palette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (roomConfig.botBackfillEnabled && !status.peerConnected) {
                                    "No peer yet — auto-filling +1 ${if (roomConfig.teamMode == LanTeamMode.COOP_WITH_BOTS) "ally" else "enemy"} AI bot ($effEnemies E / $effAllies A)."
                                } else {
                                    "Automatically fills empty human slot with an AI bot if peer is away."
                                },
                                color = palette.textSecondary,
                                fontSize = 9.5.sp
                            )
                        }
                        Switch(
                            checked = roomConfig.botBackfillEnabled,
                            onCheckedChange = {
                                lanEngine.updateRoomConfig(roomConfig.copy(botBackfillEnabled = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.synced,
                                checkedTrackColor = palette.synced.copy(alpha = 0.35f)
                            )
                        )
                    }
                }
            }

            // Start buttons
            if (status.peerConnected) {
                Button(
                    onClick = onStartLanMatch,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.synced, contentColor = Color(0xFF0B0E14)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "START MATCH (P1 + P2 + BOTS)",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }

            Button(
                onClick = onStartLanMatchWithBackfill,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "PLAY NOW WITH BOT BACKFILL ($effEnemies E / $effAllies A)",
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }

            // Host & Join side-by-side on wide screens via compact row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.bgCard,
                    border = BorderStroke(1.dp, palette.borderGlow.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("HOST OFFLINE ROOM", color = palette.primaryBright, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(
                            "Share your Local IP above over Wi-Fi or Hotspot (no internet).",
                            color = palette.textSecondary,
                            fontSize = 10.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { lanEngine.startHost(profile.callsign) },
                                enabled = status.role == LanRole.IDLE,
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Text("HOST ROOM", fontWeight = FontWeight.Black, fontSize = 10.sp)
                            }
                            if (status.role != LanRole.IDLE) {
                                Button(
                                    onClick = { lanEngine.stop() },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.kill, contentColor = Color.White),
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Text("STOP", fontWeight = FontWeight.Black, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.bgCard,
                    border = BorderStroke(1.dp, palette.borderGlow.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("JOIN OFFLINE ROOM", color = palette.secondary, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        OutlinedTextField(
                            value = targetIp,
                            onValueChange = { targetIp = it },
                            label = { Text("Host Private IP", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.secondary,
                                unfocusedBorderColor = palette.borderGlow,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            )
                        )
                        Button(
                            onClick = { lanEngine.joinRoom(targetIp, profile.callsign) },
                            enabled = status.role == LanRole.IDLE,
                            modifier = Modifier.fillMaxWidth().height(36.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.secondary, contentColor = Color(0xFF0B0E14)),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Text("JOIN LOCAL HOST", fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            // Instant same-device fallback options
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.festivalBadgeBg,
                border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("SAME-DEVICE MULTIPLAYER", color = palette.gold, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text(
                        "No second phone handy? Play P1 + P2 together right here with AI bots or in a classic 1v1 duel.",
                        color = palette.festivalBadgeText,
                        fontSize = 10.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                lanEngine.stop()
                                onPlaySameDevice2PWithBots()
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF0B0E14)),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Text("LAUNCH 2P + BOTS (SAME DEVICE)", fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                lanEngine.stop()
                                onPlaySameDevice2P()
                            },
                            modifier = Modifier.height(38.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            border = BorderStroke(1.dp, palette.gold),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Text("LAUNCH 2P DUEL", color = palette.gold, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val palette = LocalSeasonPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(7.dp),
        color = if (selected) activeColor else palette.bgSurface,
        border = BorderStroke(1.dp, if (selected) Color.White else palette.borderGlow.copy(alpha = 0.6f))
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF0B0E14) else palette.textPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
