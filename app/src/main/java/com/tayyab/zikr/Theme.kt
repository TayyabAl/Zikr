package com.tayyab.zikr

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

@Immutable
data class Palette(
    val dark: Boolean,
    val background: Color,
    val backgroundEnd: Color,
    val card: Color,
    val chip: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val track: Color,
)

object Palettes {
    val EmeraldRoyal = Palette(true, Color(0xFF071F18), Color(0xFF0F3A2E), Color(0xFF123328), Color(0xFF1A463A), Color(0xFFF4EEDC), Color(0xFFA9BEB3), Color(0xFFE0BC66), Color(0xFFF3DC9C), Color(0xFF1D1504), Color(0xFF24493D))
    val MidnightGold = Palette(true, Color(0xFF070C22), Color(0xFF16205A), Color(0xFF121A3B), Color(0xFF1C2754), Color(0xFFEEF0FA), Color(0xFFA6ADCF), Color(0xFFEDC56A), Color(0xFFF6DFA4), Color(0xFF1C1503), Color(0xFF26305C))
    val DesertSand = Palette(false, Color(0xFFF7F0E4), Color(0xFFEBD6BC), Color(0xFFFFFFFF), Color(0xFFF3E3D2), Color(0xFF2A1F16), Color(0xFF6B5B4C), Color(0xFFA8471F), Color(0xFFD9824F), Color(0xFFFFFFFF), Color(0xFFEAD9C6))
    val PearlTeal = Palette(false, Color(0xFFF3F8F7), Color(0xFFD3EAE4), Color(0xFFFFFFFF), Color(0xFFDDEFEA), Color(0xFF0F221E), Color(0xFF4E625C), Color(0xFF0A7A64), Color(0xFF3FAF95), Color(0xFFFFFFFF), Color(0xFFD5E6E1))

    fun of(t: ZikrTheme) = when (t) {
        ZikrTheme.EMERALD_ROYAL -> EmeraldRoyal
        ZikrTheme.MIDNIGHT_GOLD -> MidnightGold
        ZikrTheme.DESERT_SAND -> DesertSand
        ZikrTheme.PEARL_TEAL -> PearlTeal
    }
}

val LocalPalette = staticCompositionLocalOf { Palettes.EmeraldRoyal }

@OptIn(ExperimentalTextApi::class)
private fun manrope(w: Int) = Font(R.font.manrope, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

@OptIn(ExperimentalTextApi::class)
val Manrope = FontFamily(manrope(300), manrope(400), manrope(500), manrope(600), manrope(700), manrope(800))

@OptIn(ExperimentalTextApi::class)
val Nastaliq = FontFamily(Font(R.font.noto_nastaliq_urdu, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))))

/** Each Arabic family has a bold face; the azkar are shown bold for easy reading. */
@OptIn(ExperimentalTextApi::class)
fun arabicFamily(f: ArabicFont): FontFamily = when (f) {
    ArabicFont.AMIRI_QURAN -> FontFamily(Font(R.font.amiri_quran, FontWeight.Normal), Font(R.font.amiri_bold, FontWeight.Bold))
    ArabicFont.SCHEHERAZADE -> FontFamily(Font(R.font.scheherazade_new, FontWeight.Normal), Font(R.font.scheherazade_new_bold, FontWeight.Bold))
    ArabicFont.NASKH -> FontFamily(
        Font(R.font.noto_naskh_arabic, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
        Font(R.font.noto_naskh_arabic, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    )
}

private val typography = Typography().let { t ->
    fun TextStyle.m(w: FontWeight? = null) = copy(fontFamily = Manrope, fontWeight = w ?: fontWeight)
    Typography(
        displayLarge = t.displayLarge.m(FontWeight.Light), displayMedium = t.displayMedium.m(FontWeight.Light),
        displaySmall = t.displaySmall.m(FontWeight.Normal), headlineLarge = t.headlineLarge.m(FontWeight.ExtraBold),
        headlineMedium = t.headlineMedium.m(FontWeight.ExtraBold), headlineSmall = t.headlineSmall.m(FontWeight.Bold),
        titleLarge = t.titleLarge.m(FontWeight.ExtraBold), titleMedium = t.titleMedium.m(FontWeight.Bold),
        titleSmall = t.titleSmall.m(FontWeight.Bold), bodyLarge = t.bodyLarge.m(), bodyMedium = t.bodyMedium.m(),
        bodySmall = t.bodySmall.m(), labelLarge = t.labelLarge.m(FontWeight.Bold), labelMedium = t.labelMedium.m(FontWeight.Bold),
        labelSmall = t.labelSmall.m(FontWeight.Bold),
    )
}

/** Zikr 2.0: manuscript paper with tile blue and gold. */
val SkyGold = Palette(
    dark = false, background = Color(0xFFFBF6EA), backgroundEnd = Color(0xFFF3EAD6), card = Color(0xFFFFFDF7),
    chip = Color(0xFFDCEBF8), text = Color(0xFF10294A), muted = Color(0xFF5A6E86), accent = Color(0xFFB8862B),
    accentSoft = Color(0xFFF3DC9C), onAccent = Color(0xFF10294A), track = Color(0xFFE9DFC8),
)

@Composable
fun ZikrTheme(@Suppress("UNUSED_PARAMETER") theme: ZikrTheme, content: @Composable () -> Unit) {
    val p = SkyGold
    val scheme = if (p.dark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent, secondary = p.accent, onSecondary = p.onAccent,
            background = p.background, onBackground = p.text, surface = p.card, onSurface = p.text,
            surfaceContainer = p.card, surfaceContainerHigh = p.chip, surfaceContainerLow = p.card,
            onSurfaceVariant = p.muted, outline = p.muted, outlineVariant = p.track, secondaryContainer = p.chip,
            onSecondaryContainer = p.accent, primaryContainer = p.chip, onPrimaryContainer = p.accent,
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent, secondary = p.accent, onSecondary = p.onAccent,
            background = p.background, onBackground = p.text, surface = p.card, onSurface = p.text,
            surfaceContainer = p.card, surfaceContainerHigh = p.chip, surfaceContainerLow = p.card,
            onSurfaceVariant = p.muted, outline = p.muted, outlineVariant = p.track, secondaryContainer = p.chip,
            onSecondaryContainer = p.accent, primaryContainer = p.chip, onPrimaryContainer = p.accent,
        )
    }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
