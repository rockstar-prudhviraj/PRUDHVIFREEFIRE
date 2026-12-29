package com.prudhviraj.prudhvidionstrike.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId

@Immutable
data class SeasonPalette(
    val id: SeasonThemeId,
    val bgDeep: Color,
    val bgSurface: Color,
    val bgCard: Color,
    val stageTop: Color,
    val stageBottom: Color,
    val primary: Color,
    val primaryBright: Color,
    val secondary: Color,
    val borderGlow: Color,
    val particleColor: Color,
    val festivalBadgeBg: Color,
    val festivalBadgeText: Color,
    val gold: Color = CoinGold,
    val diamond: Color = DiamondCyan,
    val dion: Color = DionAmber,
    val kill: Color = KillRed,
    val knock: Color = KnockCyan,
    val synced: Color = SyncGreen,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary
)

fun paletteForSeason(season: SeasonThemeId): SeasonPalette = when (season) {
    SeasonThemeId.IGNITE_CORE -> SeasonPalette(
        id = season,
        bgDeep = Color(0xFF0B0E14),
        bgSurface = Color(0xFF141923),
        bgCard = Color(0xFF1C2331),
        stageTop = Color(0xFF1F1614),
        stageBottom = Color(0xFF0D1119),
        primary = Color(0xFFFF6D00),
        primaryBright = Color(0xFFFFAB40),
        secondary = Color(0xFF00E5FF),
        borderGlow = Color(0x66FF6D00),
        particleColor = Color(0xFFFF8F00),
        festivalBadgeBg = Color(0xFF3E1F0D),
        festivalBadgeText = Color(0xFFFFD180)
    )

    SeasonThemeId.DIWALI_BLAZE -> SeasonPalette(
        id = season,
        bgDeep = Color(0xFF120810),
        bgSurface = Color(0xFF1E0E1A),
        bgCard = Color(0xFF2B1424),
        stageTop = Color(0xFF33141C),
        stageBottom = Color(0xFF140811),
        primary = Color(0xFFFFB300),
        primaryBright = Color(0xFFFFE57F),
        secondary = Color(0xFFFF4081),
        borderGlow = Color(0x77FFB300),
        particleColor = Color(0xFFFFD54F),
        festivalBadgeBg = Color(0xFF4B1E08),
        festivalBadgeText = Color(0xFFFFECB3)
    )

    SeasonThemeId.WINTER_FROST -> SeasonPalette(
        id = season,
        bgDeep = Color(0xFF07111C),
        bgSurface = Color(0xFF0F1F30),
        bgCard = Color(0xFF162C42),
        stageTop = Color(0xFF11314F),
        stageBottom = Color(0xFF07111D),
        primary = Color(0xFF00B8D4),
        primaryBright = Color(0xFF84FFFF),
        secondary = Color(0xFF40C4FF),
        borderGlow = Color(0x6600E5FF),
        particleColor = Color(0xFFB2EBF2),
        festivalBadgeBg = Color(0xFF0A3248),
        festivalBadgeText = Color(0xFFE0F7FA)
    )

    SeasonThemeId.CYBER_NEON -> SeasonPalette(
        id = season,
        bgDeep = Color(0xFF0B0718),
        bgSurface = Color(0xFF150E2B),
        bgCard = Color(0xFF1E163D),
        stageTop = Color(0xFF24134A),
        stageBottom = Color(0xFF0B0719),
        primary = Color(0xFF00E676),
        primaryBright = Color(0xFF69F0AE),
        secondary = Color(0xFFE040FB),
        borderGlow = Color(0x6600E676),
        particleColor = Color(0xFFEA80FC),
        festivalBadgeBg = Color(0xFF261248),
        festivalBadgeText = Color(0xFFB9F6CA)
    )
}

val LocalSeasonPalette = staticCompositionLocalOf { paletteForSeason(SeasonThemeId.IGNITE_CORE) }

@Composable
fun PrudhviDionStrikeTheme(
    season: SeasonThemeId = SeasonThemeId.IGNITE_CORE,
    content: @Composable () -> Unit
) {
    val palette = paletteForSeason(season)
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = Color(0xFF0B0E14),
        secondary = palette.secondary,
        onSecondary = Color(0xFF0B0E14),
        background = palette.bgDeep,
        onBackground = palette.textPrimary,
        surface = palette.bgSurface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.bgCard,
        onSurfaceVariant = palette.textSecondary,
        error = KillRed,
        onError = Color.White
    )

    CompositionLocalProvider(LocalSeasonPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
