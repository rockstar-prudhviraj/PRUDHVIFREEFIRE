package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.ItemRarity
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.ui.components.GoldCoinIcon
import com.prudhviraj.prudhvidionstrike.ui.components.SubScreenHeader
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette

@Composable
fun LoadoutArmoryScreen(
    profile: PlayerProfile,
    lastCrateRewardText: String?,
    onClearCrateReward: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onEquipOutfit: (String) -> Unit,
    onEquipWeapon: (String) -> Unit,
    onUpgradeWeapon: (String) -> Unit,
    onEquipSkill: (String) -> Unit,
    onEquipPet: (String) -> Unit,
    onOpenCrate: () -> Unit,
    onGoToStore: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Weapons", "Outfits", "Skills", "Pets", "Crates")

    if (lastCrateRewardText != null) {
        AlertDialog(
            onDismissRequest = onClearCrateReward,
            containerColor = palette.bgCard,
            title = {
                Text("Supply Crate Opened!", color = palette.primaryBright, fontWeight = FontWeight.Black)
            },
            text = {
                Text(lastCrateRewardText, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            },
            confirmButton = {
                Button(
                    onClick = onClearCrateReward,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14))
                ) {
                    Text("NICE!", fontWeight = FontWeight.Black)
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
            title = "Loadout & Armory",
            subtitle = "Skills, Pets, Presets, Skins & Upgrades",
            profile = profile,
            onBack = onBack
        )

        // 3 Preset selector bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            profile.presets.forEach { preset ->
                val active = preset.index == profile.activePresetIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.primary else palette.bgCard)
                        .border(1.dp, if (active) palette.primaryBright else palette.borderGlow.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { onSelectPreset(preset.index) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PRESET ${preset.index + 1}: ${preset.name}",
                        color = if (active) Color(0xFF0B0E14) else palette.textPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Category tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val sel = selectedTab == idx
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (sel) palette.secondary else palette.bgCard)
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (idx == 4) "$label (${profile.supplyCrates})" else label,
                        color = if (sel) Color(0xFF0B0E14) else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = palette.festivalBadgeBg,
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "SEASONAL MASTERY TRACK · ${profile.totalKills} KILLS",
                                    color = palette.festivalBadgeText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (profile.totalKills / 25f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                    color = palette.primaryBright,
                                    trackColor = Color.White.copy(alpha = 0.14f)
                                )
                            }
                        }
                    }
                    items(GameCatalog.weapons) { w ->
                        val owned = w.id in profile.ownedItemIds
                        val equipped = profile.equippedWeaponId == w.id
                        val level = profile.weaponLevels[w.id] ?: 1
                        val cost = GameRulesEngine.weaponUpgradeCost(w.id, level)
                        ArmoryCard(
                            title = w.name,
                            badge = "${w.weaponClass} · ${w.rarity.label}",
                            subtitle = "DMG ${w.baseDamage + (level - 1) * 2} · MAG ${w.magazineSize} · LV.$level/10",
                            swatch = Color(w.glowColorHex),
                            isFestival = w.rarity == ItemRarity.FESTIVAL,
                            primaryAction = {
                                if (!owned) {
                                    TextButton(onClick = onGoToStore) {
                                        Text("GET IN STORE", color = palette.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onUpgradeWeapon(w.id) },
                                            enabled = level < 10 && profile.goldCoins >= cost,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.gold,
                                                contentColor = Color(0xFF0B0E14)
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            GoldCoinIcon(Color(0xFF0B0E14), 12.dp)
                                            Spacer(Modifier.width(3.dp))
                                            Text(if (level >= 10) "MAX" else "$cost", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        }
                                        Button(
                                            onClick = { onEquipWeapon(w.id) },
                                            enabled = !equipped,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.primary,
                                                contentColor = Color(0xFF0B0E14)
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(if (equipped) "EQUIPPED" else "EQUIP", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                1 -> items(GameCatalog.outfits) { o ->
                    val owned = o.id in profile.ownedItemIds
                    val equipped = profile.equippedOutfitId == o.id
                    ArmoryCard(
                        title = o.name,
                        badge = o.rarity.label,
                        subtitle = o.description,
                        swatch = Color(o.accentColorHex),
                        isFestival = o.rarity == ItemRarity.FESTIVAL,
                        primaryAction = {
                            if (!owned) {
                                TextButton(onClick = onGoToStore) {
                                    Text("STORE", color = palette.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { onEquipOutfit(o.id) },
                                    enabled = !equipped,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(if (equipped) "EQUIPPED" else "EQUIP", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    )
                }

                2 -> items(GameCatalog.skills) { sk ->
                    val owned = sk.id in profile.ownedItemIds
                    val equipped = profile.equippedSkillId == sk.id
                    ArmoryCard(
                        title = sk.name,
                        badge = if (sk.isActive) "ACTIVE · ${sk.bonusLabel}" else "PASSIVE · ${sk.bonusLabel}",
                        subtitle = sk.summary,
                        swatch = if (sk.isActive) palette.primaryBright else palette.secondary,
                        isFestival = false,
                        primaryAction = {
                            if (!owned) {
                                TextButton(onClick = onGoToStore) {
                                    Text("UNLOCK", color = palette.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { onEquipSkill(sk.id) },
                                    enabled = !equipped,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(if (equipped) "ACTIVE" else "EQUIP", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    )
                }

                3 -> items(GameCatalog.pets) { pet ->
                    val owned = pet.id in profile.ownedItemIds
                    val equipped = profile.equippedPetId == pet.id
                    ArmoryCard(
                        title = pet.name,
                        badge = "COMPANION",
                        subtitle = pet.perkSummary,
                        swatch = Color(pet.accentColorHex),
                        isFestival = false,
                        primaryAction = {
                            if (!owned) {
                                TextButton(onClick = onGoToStore) {
                                    Text("ADOPT", color = palette.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { onEquipPet(pet.id) },
                                    enabled = !equipped,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(if (equipped) "EQUIPPED" else "EQUIP", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    )
                }

                4 -> item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.bgCard,
                        border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "SUPPLY CRATE VAULT",
                                color = palette.gold,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Available Crates: ${profile.supplyCrates}",
                                color = palette.textPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Contains Gold Coins, Royale Vouchers, Provisional Diamonds, or locked Weapon Skins.",
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = onOpenCrate,
                                enabled = profile.supplyCrates > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF0B0E14)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(
                                    text = if (profile.supplyCrates > 0) "OPEN 1 CRATE" else "BUY MORE IN STORE",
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

@Composable
private fun ArmoryCard(
    title: String,
    badge: String,
    subtitle: String,
    swatch: Color,
    isFestival: Boolean,
    primaryAction: @Composable () -> Unit
) {
    val palette = LocalSeasonPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.bgCard,
        border = BorderStroke(1.dp, if (isFestival) palette.gold.copy(alpha = 0.8f) else palette.borderGlow.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(swatch.copy(alpha = 0.25f))
                        .border(1.5.dp, swatch, RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Text(badge, color = swatch, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = palette.textSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                primaryAction()
            }
        }
    }
}
