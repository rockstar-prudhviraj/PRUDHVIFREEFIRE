package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.model.GameSettings
import com.prudhviraj.prudhvidionstrike.model.GraphicsQuality
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import com.prudhviraj.prudhvidionstrike.ui.components.SubScreenHeader
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    profile: PlayerProfile,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onUpdateHudControl: (id: String, xFraction: Float, yFraction: Float, scale: Float?) -> Unit,
    onResetHud: () -> Unit,
    onSelectSeason: (SeasonThemeId) -> Unit,
    onToggleOffline: (Boolean) -> Unit,
    onRunSync: () -> Unit,
    onResetAllData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenTutorial: () -> Unit = {}
) {
    val palette = LocalSeasonPalette.current
    val s = profile.settings
    var section by remember { mutableIntStateOf(0) }
    val sections = listOf("Basic", "Sensitivity", "Controls", "Custom HUD", "Audio", "Display")
    var confirmReset by remember { mutableStateOf(false) }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = palette.bgCard,
            title = { Text("Reset Local Data?", color = palette.kill, fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "This clears local Gold, Diamonds, Dions, skins, missions, and settings back to a fresh offline profile.",
                    color = palette.textPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.kill, contentColor = Color.White)
                ) { Text("RESET", fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("CANCEL", color = palette.textSecondary)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgDeep, palette.bgSurface)))
    ) {
        SubScreenHeader(
            title = "Settings",
            subtitle = "Stable Layout Across All Seasons",
            profile = profile,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEachIndexed { idx, label ->
                val sel = section == idx
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (sel) palette.primary else palette.bgCard)
                        .clickable { section = idx }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        color = if (sel) Color(0xFF0B0E14) else palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (section) {
                0 -> {
                    SettingsCard("Tutorial & Control Names") {
                        ToggleRow(
                            title = "Show Tutorial on Every Startup",
                            subtitle = "Automatically display the labeled guide each time the game opens",
                            checked = s.showTutorialOnStartup,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(showTutorialOnStartup = v) } }
                        )
                        ToggleRow(
                            title = "Show All Control Names",
                            subtitle = "Display readable names on MOVE, FIRE, MAP, MUSIC, SETUP & duel buttons",
                            checked = s.showControlLabels,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(showControlLabels = v) } }
                        )
                        Button(
                            onClick = onOpenTutorial,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primaryBright,
                                contentColor = Color(0xFF0B0E14)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("OPEN TUTORIAL GUIDE NOW", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    SettingsCard("Graphics Quality") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            GraphicsQuality.entries.forEach { q ->
                                val sel = s.graphicsQuality == q
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (sel) palette.primary else palette.bgSurface)
                                        .clickable { onUpdateSettings { it.copy(graphicsQuality = q) } }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = q.label,
                                        color = if (sel) Color(0xFF0B0E14) else palette.textPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    SettingsCard("Target Frame Rate (FPS)") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(30, 60, 90, 120).forEach { fps ->
                                val sel = s.targetFps == fps
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (sel) palette.secondary else palette.bgSurface)
                                        .clickable { onUpdateSettings { it.copy(targetFps = fps) } }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$fps",
                                        color = if (sel) Color(0xFF0B0E14) else palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    SettingsCard("Semi-Offline Sync Engine") {
                        ToggleRow(
                            title = "Offline Simulation Mode",
                            subtitle = "Queue match records locally until manual sync",
                            checked = s.offlineSimulationMode,
                            onCheckedChange = onToggleOffline
                        )
                        ToggleRow(
                            title = "Auto-Reconcile After Match",
                            subtitle = "Automatically verify rewards when online sim is active",
                            checked = s.autoSyncOnMatchEnd,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(autoSyncOnMatchEnd = v) } }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onRunSync,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.synced, contentColor = Color(0xFF0B0E14)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("VERIFY & SYNC NOW", fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                            Button(
                                onClick = { confirmReset = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.kill, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("RESET DATA", fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                1 -> SettingsCard("Aim Sensitivity") {
                    SliderRow("General", s.sensitivityGeneral) { v -> onUpdateSettings { it.copy(sensitivityGeneral = v) } }
                    SliderRow("Red Dot", s.sensitivityRedDot) { v -> onUpdateSettings { it.copy(sensitivityRedDot = v) } }
                    SliderRow("2x Scope", s.sensitivityScope2x) { v -> onUpdateSettings { it.copy(sensitivityScope2x = v) } }
                    SliderRow("4x Scope", s.sensitivityScope4x) { v -> onUpdateSettings { it.copy(sensitivityScope4x = v) } }
                }

                2 -> SettingsCard("Combat Controls") {
                    ToggleRow("Aim Assist", "Subtle auto-tracking toward closest enemy in fire arc", s.aimAssistEnabled) { v ->
                        onUpdateSettings { it.copy(aimAssistEnabled = v) }
                    }
                    ToggleRow("Auto Pickup", "Collect medkits & gloo wall drops automatically", s.autoPickupEnabled) { v ->
                        onUpdateSettings { it.copy(autoPickupEnabled = v) }
                    }
                    ToggleRow("Left Fire Button", "Adds secondary fire button on the left side", s.leftFireButtonEnabled) { v ->
                        onUpdateSettings { it.copy(leftFireButtonEnabled = v) }
                    }
                }

                3 -> {
                    SettingsCard("Custom HUD Drag Pad") {
                        Text(
                            text = "Drag buttons to customize your in-match layout. Positions save automatically.",
                            color = palette.textSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.bgDeep)
                                .border(1.5.dp, palette.borderGlow, RoundedCornerShape(14.dp))
                        ) {
                            val density = LocalDensity.current
                            val boxW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                            val boxH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

                            Text(
                                text = "JOYSTICK ZONE",
                                color = palette.textSecondary.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                            )

                            s.customHud.forEach { pos ->
                                val sizeDp = (46f * pos.scale).dp
                                val sizePx = with(density) { sizeDp.toPx() }
                                val offsetX = (pos.xFraction * boxW - sizePx / 2f).roundToInt()
                                val offsetY = (pos.yFraction * boxH - sizePx / 2f).roundToInt()

                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(offsetX, offsetY) }
                                        .size(sizeDp)
                                        .clip(CircleShape)
                                        .background(palette.primary.copy(alpha = 0.25f))
                                        .border(1.5.dp, palette.primaryBright, CircleShape)
                                        .pointerInput(pos.id, boxW, boxH) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                val nx = (pos.xFraction + dragAmount.x / boxW).coerceIn(0.08f, 0.92f)
                                                val ny = (pos.yFraction + dragAmount.y / boxH).coerceIn(0.12f, 0.92f)
                                                onUpdateHudControl(pos.id, nx, ny, null)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = pos.label.take(5),
                                        color = palette.textPrimary,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onResetHud,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.bgSurface, contentColor = palette.primaryBright),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("RESET HUD DEFAULTS", fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                }

                4 -> SettingsCard("Music & Sound Effects (Offline Synth)") {
                    ToggleRow("Background Music", "Seasonal tactical synth soundtrack", s.musicEnabled) { v ->
                        onUpdateSettings { it.copy(musicEnabled = v) }
                    }
                    SliderRow("Music Volume", s.musicVolume) { v ->
                        onUpdateSettings { it.copy(musicVolume = v) }
                    }
                    ToggleRow("Combat Sound Effects", "Weapons, explosions, +10 kill & +5 knock cues", s.sfxEnabled) { v ->
                        onUpdateSettings { it.copy(sfxEnabled = v) }
                    }
                    SliderRow("SFX Volume", s.sfxVolume) { v ->
                        onUpdateSettings { it.copy(sfxVolume = v) }
                    }
                    ToggleRow("Haptic Feedback", "Subtle pulse on fire, knocks & eliminations", s.hapticsEnabled) { v ->
                        onUpdateSettings { it.copy(hapticsEnabled = v) }
                    }
                }

                5 -> {
                    SettingsCard("Display & Combat Markers") {
                        ToggleRow("Show Damage Numbers", "Floating hit values above enemy targets", s.showDamageNumbers) { v ->
                            onUpdateSettings { it.copy(showDamageNumbers = v) }
                        }
                        ToggleRow("Compact Kill Feed", "Smaller top event banners in match", s.compactKillFeed) { v ->
                            onUpdateSettings { it.copy(compactKillFeed = v) }
                        }
                        ToggleRow("Rotate Minimap", "Keep player facing upward on minimap", s.rotateMinimap) { v ->
                            onUpdateSettings { it.copy(rotateMinimap = v) }
                        }
                    }

                    SettingsCard("Seasonal / Festival UI Theme") {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            SeasonThemeId.entries.forEach { theme ->
                                val active = theme == profile.activeSeason
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) palette.primary.copy(alpha = 0.2f) else palette.bgSurface)
                                        .border(1.dp, if (active) palette.primaryBright else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { onSelectSeason(theme) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(theme.displayName, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(theme.festivalBadge, color = palette.secondary, fontSize = 10.sp)
                                    }
                                    Text(
                                        text = if (active) "ACTIVE" else "APPLY",
                                        color = if (active) palette.primaryBright else palette.textSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val palette = LocalSeasonPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = palette.bgCard,
        border = BorderStroke(1.dp, palette.borderGlow.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title.uppercase(), color = palette.primaryBright, fontSize = 12.sp, fontWeight = FontWeight.Black)
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalSeasonPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .semantics { contentDescription = title },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = palette.textSecondary, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0B0E14),
                checkedTrackColor = palette.primaryBright
            )
        )
    }
}

@Composable
private fun SliderRow(label: String, value: Float, onValueChange: (Float) -> Unit) {
    val palette = LocalSeasonPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${(value * 100).roundToInt()}%", color = palette.primaryBright, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = palette.primaryBright,
                activeTrackColor = palette.primary
            )
        )
    }
}
