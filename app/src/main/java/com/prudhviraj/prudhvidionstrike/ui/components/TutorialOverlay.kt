package com.prudhviraj.prudhvidionstrike.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.TutorialItem
import com.prudhviraj.prudhvidionstrike.model.TutorialPage
import com.prudhviraj.prudhvidionstrike.ui.theme.LocalSeasonPalette

@Composable
fun TutorialOverlay(
    showOnStartup: Boolean,
    showControlLabels: Boolean,
    onToggleShowOnStartup: (Boolean) -> Unit,
    onToggleControlLabels: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSeasonPalette.current
    val pages = GameCatalog.tutorialPages
    var pageIndex by remember { mutableIntStateOf(0) }
    val currentPage = pages[pageIndex.coerceIn(0, pages.lastIndex)]
    val isLastPage = pageIndex >= pages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xDD06090F))
            .clickable(enabled = false) {}
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            shape = RoundedCornerShape(18.dp),
            color = palette.bgDeep,
            border = BorderStroke(1.6.dp, palette.borderGlow)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(palette.bgSurface.copy(alpha = 0.96f), palette.bgDeep)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Header: Emblem + Title + Tabs + Close/Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DionCrestIcon(color = palette.primaryBright, size = 22.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PRUDHVI DION STRIKE · TUTORIAL GUIDE",
                            color = palette.primaryBright,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentPage.title} — ${currentPage.subtitle}",
                            color = palette.textSecondary,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pages.forEachIndexed { idx, page ->
                            val selected = idx == pageIndex
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Brush.horizontalGradient(listOf(palette.primary, palette.primaryBright))
                                        else Brush.horizontalGradient(listOf(palette.bgCard, palette.bgCard))
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) Color.White.copy(alpha = 0.8f) else palette.borderGlow.copy(alpha = 0.45f),
                                        CircleShape
                                    )
                                    .clickable { pageIndex = idx }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .semantics { contentDescription = "Tutorial tab ${page.tabLabel}" }
                            ) {
                                Text(
                                    text = "${idx + 1}. ${page.tabLabel}",
                                    color = if (selected) Color(0xFF0B0E14) else palette.textPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(9.dp),
                        color = palette.bgCard,
                        border = BorderStroke(1.dp, palette.kill.copy(alpha = 0.65f)),
                        modifier = Modifier.semantics { contentDescription = "Close tutorial guide" }
                    ) {
                        Text(
                            text = "CLOSE",
                            color = palette.textPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                // Body: 2-column labeled cards in landscape, 1-column in narrow portrait
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.bgDeep.copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    AnimatedContent(
                        targetState = currentPage,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "tutorial_page_content"
                    ) { page: TutorialPage ->
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val twoColumn = maxWidth >= 520.dp
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (twoColumn) {
                                    page.items.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            TutorialItemCard(pair[0], Modifier.weight(1f))
                                            if (pair.size > 1) {
                                                TutorialItemCard(pair[1], Modifier.weight(1f))
                                            } else {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                } else {
                                    page.items.forEach { item ->
                                        TutorialItemCard(item, Modifier.fillMaxWidth())
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(9.dp),
                                    color = palette.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "TIP",
                                            color = palette.primaryBright,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = page.tip,
                                            color = palette.textPrimary,
                                            fontSize = 10.sp,
                                            lineHeight = 13.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer: Startup Option + Control Labels Option + Back / Dots / Next or Play
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .toggleable(
                                    value = showOnStartup,
                                    role = Role.Checkbox,
                                    onValueChange = onToggleShowOnStartup
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = showOnStartup,
                                onCheckedChange = null,
                                modifier = Modifier.size(18.dp),
                                colors = CheckboxDefaults.colors(
                                    checkedColor = palette.primaryBright,
                                    checkmarkColor = Color(0xFF0B0E14),
                                    uncheckedColor = palette.textSecondary
                                )
                            )
                            Text(
                                text = "Show on every startup",
                                color = palette.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .toggleable(
                                    value = showControlLabels,
                                    role = Role.Checkbox,
                                    onValueChange = onToggleControlLabels
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = showControlLabels,
                                onCheckedChange = null,
                                modifier = Modifier.size(18.dp),
                                colors = CheckboxDefaults.colors(
                                    checkedColor = palette.secondary,
                                    checkmarkColor = Color(0xFF0B0E14),
                                    uncheckedColor = palette.textSecondary
                                )
                            )
                            Text(
                                text = "Show all control names",
                                color = palette.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (pageIndex > 0) {
                            TextButton(
                                onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    text = "BACK",
                                    color = palette.textSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            pages.indices.forEach { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(width = if (idx == pageIndex) 14.dp else 6.dp, height = 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (idx == pageIndex) palette.primaryBright
                                            else Color.White.copy(alpha = 0.22f)
                                        )
                                )
                            }
                        }

                        Spacer(Modifier.width(2.dp))

                        Button(
                            onClick = {
                                if (isLastPage) onDismiss()
                                else pageIndex = (pageIndex + 1).coerceAtMost(pages.lastIndex)
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLastPage) palette.synced else palette.primaryBright,
                                contentColor = Color(0xFF0B0E14)
                            )
                        ) {
                            Text(
                                text = if (isLastPage) "START PLAYING" else "NEXT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialItemCard(item: TutorialItem, modifier: Modifier = Modifier) {
    val palette = LocalSeasonPalette.current
    val accent = Color(item.accentHex)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = palette.bgCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                    .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.badge,
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = palette.textPrimary,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    color = palette.textSecondary,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
