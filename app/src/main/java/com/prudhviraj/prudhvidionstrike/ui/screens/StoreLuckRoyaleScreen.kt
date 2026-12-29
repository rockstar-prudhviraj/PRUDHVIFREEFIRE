package com.prudhviraj.prudhvidionstrike.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.data.GameRulesEngine
import com.prudhviraj.prudhvidionstrike.model.CurrencyType
import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.ItemRarity
import com.prudhviraj.prudhvidionstrike.model.LuckRoyalePrize
import com.prudhviraj.prudhvidionstrike.model.PlayerProfile
import com.prudhviraj.prudhvidionstrike.model.StoreOffer
import com.prudhviraj.prudhvidionstrike.ui.components.DiamondGemIcon
import com.prudhviraj.prudhvidionstrike.ui.components.GoldCoinIcon
import com.prudhviraj.prudhvidionstrike.ui.components.SubScreenHeader
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette
import kotlinx.coroutines.launch

@Composable
fun StoreLuckRoyaleScreen(
    profile: PlayerProfile,
    lastRoyalePrize: LuckRoyalePrize?,
    onClearRoyalePrize: () -> Unit,
    onPurchaseOffer: (StoreOffer) -> Unit,
    onSpinRoyale: (Boolean) -> Unit,
    onBuySeasonPass: () -> Unit,
    onClaimPassTier: (Int, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0
) {
    val palette = LocalSeasonPalette.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val tabs = listOf("Store", "Luck Royale", "Season Pass")
    val scope = rememberCoroutineScope()
    val wheelRotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }

    if (lastRoyalePrize != null) {
        AlertDialog(
            onDismissRequest = onClearRoyalePrize,
            containerColor = palette.bgCard,
            title = {
                Text(
                    text = if (lastRoyalePrize.rarity == ItemRarity.FESTIVAL || lastRoyalePrize.rarity == ItemRarity.EPIC) {
                        "JACKPOT DRAW!"
                    } else {
                        "Draw Reward"
                    },
                    color = palette.primaryBright,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = lastRoyalePrize.label,
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Rarity: ${lastRoyalePrize.rarity.label}",
                        color = palette.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onClearRoyalePrize,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color(0xFF0B0E14))
                ) {
                    Text("COLLECT", fontWeight = FontWeight.Black)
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
            title = "Store & Luck Royale",
            subtitle = "Bundles · Voucher Draws · Booyah Pass",
            profile = profile,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.primary else palette.bgCard)
                        .border(1.dp, if (active) palette.primaryBright else palette.borderGlow.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { selectedTab = idx }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) Color(0xFF0B0E14) else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            when (selectedTab) {
                0 -> items(GameCatalog.storeOffers) { offer ->
                    val owned = offer.unlockItemId != null &&
                        offer.unlockItemId in profile.ownedItemIds &&
                        offer.bonusCrates == 0 &&
                        offer.bonusVouchers == 0
                    val isGold = offer.currency == CurrencyType.GOLD
                    val canAfford = if (isGold) {
                        profile.goldCoins >= offer.price
                    } else {
                        profile.totalDiamondsDisplay >= offer.price
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.bgCard,
                        border = BorderStroke(
                            1.dp,
                            if (offer.rarity == ItemRarity.FESTIVAL) palette.gold.copy(alpha = 0.8f)
                            else palette.borderGlow.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${offer.rarity.label.uppercase()} · ${offer.category.name.replace('_', ' ')}",
                                    color = if (offer.rarity == ItemRarity.FESTIVAL) palette.gold else palette.secondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = offer.title,
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = offer.description,
                                    color = palette.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onPurchaseOffer(offer) },
                                enabled = !owned && canAfford,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isGold) palette.gold else palette.diamond,
                                    contentColor = Color(0xFF0B0E14)
                                )
                            ) {
                                if (owned) {
                                    Text("OWNED", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                } else {
                                    if (isGold) GoldCoinIcon(Color(0xFF0B0E14), 13.dp)
                                    else DiamondGemIcon(Color(0xFF0B0E14), 13.dp)
                                    Spacer(Modifier.width(4.dp))
                                    Text("${offer.price}", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                1 -> item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.bgCard,
                        border = BorderStroke(1.5.dp, palette.borderGlow)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Animated Spin Wheel (fits cleanly in landscape without scrolling)
                            Box(
                                modifier = Modifier.size(190.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val sliceColors = listOf(
                                    Color(0xFF263238),
                                    palette.primary,
                                    Color(0xFF1F2A44),
                                    palette.secondary,
                                    Color(0xFF4A148C),
                                    palette.gold,
                                    Color(0xFF00695C),
                                    palette.kill
                                )
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val r = size.minDimension * 0.45f
                                    rotate(wheelRotation.value) {
                                        for (i in 0 until 8) {
                                            drawArc(
                                                color = sliceColors[i % sliceColors.size],
                                                startAngle = i * 45f,
                                                sweepAngle = 45f,
                                                useCenter = true,
                                                topLeft = Offset(size.width / 2f - r, size.height / 2f - r),
                                                size = androidx.compose.ui.geometry.Size(r * 2, r * 2)
                                            )
                                        }
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.25f),
                                            radius = r,
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f)
                                        )
                                    }
                                    // Center hub
                                    drawCircle(color = palette.bgDeep, radius = 26f)
                                    drawCircle(color = palette.primaryBright, radius = 20f)
                                    // Top pointer
                                    val ptr = Path().apply {
                                        moveTo(size.width / 2f, 26f)
                                        lineTo(size.width / 2f - 14f, 0f)
                                        lineTo(size.width / 2f + 14f, 0f)
                                        close()
                                    }
                                    drawPath(ptr, color = palette.gold)
                                }
                                Text("PDS", color = Color(0xFF0B0E14), fontWeight = FontWeight.Black, fontSize = 8.5.sp, letterSpacing = (-0.2).sp)
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${profile.activeSeason.displayName.uppercase()} ROYALE",
                                        color = palette.primaryBright,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Guaranteed Epic/Festival at Pity ${GameRulesEngine.LUCK_ROYALE_HARD_PITY}",
                                        color = palette.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                // Pity progress bar
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Pity Counter",
                                            color = palette.textSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${profile.luckRoyalePity} / ${GameRulesEngine.LUCK_ROYALE_HARD_PITY}",
                                            color = palette.primaryBright,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = {
                                            (profile.luckRoyalePity.toFloat() / GameRulesEngine.LUCK_ROYALE_HARD_PITY)
                                                .coerceIn(0f, 1f)
                                        },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                        color = palette.gold,
                                        trackColor = Color.White.copy(alpha = 0.14f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (!spinning && profile.luckRoyaleVouchers > 0) {
                                                spinning = true
                                                scope.launch {
                                                    wheelRotation.animateTo(
                                                        targetValue = wheelRotation.value + 1080f + (1..7).random() * 45f,
                                                        animationSpec = tween(1050, easing = FastOutSlowInEasing)
                                                    )
                                                    spinning = false
                                                    onSpinRoyale(true)
                                                }
                                            }
                                        },
                                        enabled = !spinning && profile.luckRoyaleVouchers > 0,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF0B0E14)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("VOUCHER (${profile.luckRoyaleVouchers})", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }

                                    Button(
                                        onClick = {
                                            if (!spinning && profile.totalDiamondsDisplay >= GameRulesEngine.LUCK_ROYALE_DIAMOND_COST) {
                                                spinning = true
                                                scope.launch {
                                                    wheelRotation.animateTo(
                                                        targetValue = wheelRotation.value + 1080f + (1..7).random() * 45f,
                                                        animationSpec = tween(1050, easing = FastOutSlowInEasing)
                                                    )
                                                    spinning = false
                                                    onSpinRoyale(false)
                                                }
                                            }
                                        },
                                        enabled = !spinning && profile.totalDiamondsDisplay >= GameRulesEngine.LUCK_ROYALE_DIAMOND_COST,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.diamond, contentColor = Color(0xFF0B0E14)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        DiamondGemIcon(Color(0xFF0B0E14), 13.dp)
                                        Spacer(Modifier.width(4.dp))
                                        Text("${GameRulesEngine.LUCK_ROYALE_DIAMOND_COST}", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.festivalBadgeBg,
                            border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "BOOYAH / SEASON PASS",
                                        color = palette.gold,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Current Tier ${profile.seasonPassTier}/8 · ${profile.totalDions} Total Dions",
                                        color = palette.festivalBadgeText,
                                        fontSize = 11.sp
                                    )
                                }
                                Button(
                                    onClick = onBuySeasonPass,
                                    enabled = !profile.seasonPassOwned && profile.totalDiamondsDisplay >= GameRulesEngine.SEASON_PASS_DIAMOND_COST,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF0B0E14)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (profile.seasonPassOwned) "ACTIVE" else "${GameRulesEngine.SEASON_PASS_DIAMOND_COST} D",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    items(GameCatalog.seasonPassTiers) { tier ->
                        val unlocked = profile.seasonPassTier >= tier.tier
                        val freeClaimed = tier.tier in profile.claimedFreePassTiers
                        val premClaimed = tier.tier in profile.claimedPremiumPassTiers
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.bgCard,
                            border = BorderStroke(1.dp, if (unlocked) palette.primaryBright.copy(alpha = 0.55f) else palette.borderGlow.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) palette.primary else palette.bgSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${tier.tier}",
                                        color = if (unlocked) Color(0xFF0B0E14) else palette.textSecondary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("FREE: ${tier.freeLabel}", color = palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("PASS: ${tier.premiumLabel}", color = palette.gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Unlocks at ${tier.xpRequired} Dions", color = palette.textSecondary, fontSize = 9.sp)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = { onClaimPassTier(tier.tier, false) },
                                        enabled = unlocked && !freeClaimed,
                                        shape = RoundedCornerShape(7.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.synced, contentColor = Color(0xFF0B0E14))
                                    ) {
                                        Text(if (freeClaimed) "GOT" else "FREE", fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                    Button(
                                        onClick = { onClaimPassTier(tier.tier, true) },
                                        enabled = unlocked && profile.seasonPassOwned && !premClaimed,
                                        shape = RoundedCornerShape(7.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF0B0E14))
                                    ) {
                                        Text(if (premClaimed) "GOT" else "PASS", fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
