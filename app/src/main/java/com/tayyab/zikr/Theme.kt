package com.tayyab.zikr

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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

/** One complete premium look: paper, ink, deep surfaces, tiles and gold. */
@Immutable
data class Look(
    val id: LookId,
    val dark: Boolean,
    val bg: Color, val bgEnd: Color,
    val paper: Color, val paperDeep: Color,
    val ink: Color, val muted: Color,
    val deep: Color, val deep2: Color, val onDeep: Color,
    val tile: Color, val tileStar: Color,
    val gold: Color, val goldSoft: Color, val onGold: Color,
    val track: Color, val frame: Color,
) {
    val palette: Palette
        get() = Palette(
            dark = dark, background = bg, backgroundEnd = bgEnd, card = paper,
            chip = if (dark) deep2 else tileStar, text = ink, muted = muted, accent = gold,
            accentSoft = goldSoft, onAccent = onGold, track = track,
        )
}

private fun c(v: Long) = Color(v)

object Looks {
    val SkyGold = Look(LookId.SKY_GOLD, false, c(0xFFFBF6EA), c(0xFFF3EAD6), c(0xFFFFFDF7), c(0xFFFBF1DC), c(0xFF10294A), c(0xFF5A6E86),
        c(0xFF10294A), c(0xFF1B4373), c(0xFFBFD2E8), c(0xFF1F5C99), c(0xFFDCEBF8), c(0xFFB8862B), c(0xFFF3DC9C), c(0xFF10294A), c(0xFFE9DFC8), c(0xFFD9C694))
    val Isfahan = Look(LookId.ISFAHAN, false, c(0xFFF1F7F5), c(0xFFDCECE8), c(0xFFFCFEFD), c(0xFFEAF5F2), c(0xFF0B2E33), c(0xFF4F6A6C),
        c(0xFF0B3B40), c(0xFF136068), c(0xFFBFE3E0), c(0xFF0F6E73), c(0xFFCFEDEA), c(0xFFB0812A), c(0xFFF1D58C), c(0xFF0B2E33), c(0xFFD4E6E2), c(0xFFC9B98C))
    val PearlRose = Look(LookId.PEARL_ROSE, false, c(0xFFFBF4F2), c(0xFFF3E2DF), c(0xFFFFFCFB), c(0xFFFAEDEA), c(0xFF3B1522), c(0xFF7C5B63),
        c(0xFF4A1A2B), c(0xFF7A3049), c(0xFFF2D2DA), c(0xFF7E2F45), c(0xFFF7E3E8), c(0xFFB8862B), c(0xFFF3DC9C), c(0xFF3B1522), c(0xFFEED9D6), c(0xFFDDBFA0))
    val Midnight = Look(LookId.MIDNIGHT, true, c(0xFF08101F), c(0xFF0E1A33), c(0xFF111C36), c(0xFF0C1529), c(0xFFF4EAD2), c(0xFF98A6C4),
        c(0xFF040A16), c(0xFF17295A), c(0xFFAFC0E0), c(0xFF0F1E40), c(0xFF2B4782), c(0xFFD9AE55), c(0xFFF2D58E), c(0xFF120E04), c(0xFF23304F), c(0xFF5C4A25))
    val Emerald = Look(LookId.EMERALD, true, c(0xFF061A14), c(0xFF0B2A20), c(0xFF0E2C22), c(0xFF0A221A), c(0xFFF3EEDC), c(0xFFA3BBAF),
        c(0xFF03130E), c(0xFF124535), c(0xFFB7D2C5), c(0xFF0C3A2C), c(0xFF2C7A5E), c(0xFFE0BC66), c(0xFFF3DC9C), c(0xFF1D1504), c(0xFF1F4237), c(0xFF6B5A2B))
    val Onyx = Look(LookId.ONYX, true, c(0xFF0B0B0C), c(0xFF151412), c(0xFF171613), c(0xFF100F0D), c(0xFFF2E7C9), c(0xFFA49C88),
        c(0xFF000000), c(0xFF26231C), c(0xFFCFC6AE), c(0xFF1A1814), c(0xFF4A3F27), c(0xFFD4AF37), c(0xFFF0D98A), c(0xFF1A1404), c(0xFF2A2720), c(0xFF5E4D22))

    val all = listOf(SkyGold, Isfahan, PearlRose, Midnight, Emerald, Onyx)
    fun of(id: LookId) = all.first { it.id == id }
}

/** The active look; read by the colour getters in Ornaments.kt. */
object Brand {
    var look: Look by androidx.compose.runtime.mutableStateOf(Looks.SkyGold)
}

/** Kept for older code paths. */
val SkyGold: Palette get() = Brand.look.palette

@Composable
fun ZikrTheme(lookId: LookId, content: @Composable () -> Unit) {
    val look = Looks.of(lookId)
    if (Brand.look !== look) Brand.look = look
    val p = look.palette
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
