package com.example.prudhvifreefire.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prudhvifreefire.data.LanRole
import com.example.prudhvifreefire.data.LocalLanMultiplayerEngine
import com.example.prudhvifreefire.model.PlayerProfile
import com.example.prudhvifreefire.ui.components.SubScreenHeader
import com.example.prudhvifreefire.ui.theme.LocalSeasonPalette

@Composable
fun LanLobbyScreen(
    profile: PlayerProfile,
    lanEngine: LocalLanMultiplayerEngine,
    onStartLanMatch: () -> Unit,
    onPlaySameDevice2P: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val status by lanEngine.status.collectAsState()
    var targetIp by remember { mutableStateOf("192.168.43.1") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgDeep, palette.bgSurface)))
    ) {
        SubScreenHeader(
            title = "Offline LAN / Hotspot Room",
            subtitle = "Zero Internet · Private Wi-Fi/Hotspot Only",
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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.bgCard,
                border = BorderStroke(1.5.dp, palette.secondary.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("YOUR LOCAL IP", color = palette.secondary, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = "${status.localIp}:${status.port}",
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(status.statusText, color = palette.textSecondary, fontSize = 12.sp)
                    status.errorText?.let { err ->
                        Text(err, color = palette.kill, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (status.peerConnected) {
                        Text(
                            text = "Connected Peer: ${status.peerCallsign ?: "PEER-02"}",
                            color = palette.synced,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.bgCard,
                border = BorderStroke(1.dp, palette.borderGlow.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("HOST OFFLINE ROOM", color = palette.primaryBright, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Text(
                        "Turn on your phone Hotspot or connect both devices to the same Wi-Fi (no internet needed). Share your Local IP above with Player 2.",
                        color = palette.textSecondary,
                        fontSize = 11.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { lanEngine.startHost(profile.callsign) },
                            enabled = status.role == LanRole.IDLE,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("HOST ROOM", fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        if (status.role != LanRole.IDLE) {
                            Button(
                                onClick = { lanEngine.stop() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.kill, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("STOP", fontWeight = FontWeight.Black, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.bgCard,
                border = BorderStroke(1.dp, palette.borderGlow.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("JOIN OFFLINE ROOM", color = palette.secondary, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    OutlinedTextField(
                        value = targetIp,
                        onValueChange = { targetIp = it },
                        label = { Text("Host Private IP (e.g. 192.168.43.1)") },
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
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.secondary, contentColor = Color(0xFF0B0E14)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("JOIN LOCAL HOST", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            if (status.peerConnected) {
                Button(
                    onClick = onStartLanMatch,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.synced, contentColor = Color(0xFF0B0E14)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("START LAN MATCH NOW", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(4.dp))

            // Instant fallback / Couch 2P button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.festivalBadgeBg,
                border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NO SECOND PHONE HANDY?", color = palette.gold, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Text(
                        "Play 2P Offline Duel right now on this same screen with dual touch joysticks & fire buttons!",
                        color = palette.festivalBadgeText,
                        fontSize = 11.sp
                    )
                    Button(
                        onClick = {
                            lanEngine.stop()
                            onPlaySameDevice2P()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF0B0E14)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("LAUNCH 2P SAME-DEVICE DUEL", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
