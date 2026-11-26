package com.tayyab.zikr

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ZikrTheme(val dark: Boolean) { EMERALD_ROYAL(true), MIDNIGHT_GOLD(true), DESERT_SAND(false), PEARL_TEAL(false) }

enum class ArabicFont { AMIRI_QURAN, SCHEHERAZADE, NASKH }

data class Settings(
    val theme: ZikrTheme = ZikrTheme.EMERALD_ROYAL,
    val font: ArabicFont = ArabicFont.AMIRI_QURAN,
    val arabicScale: Float = 1f,
    val showUrdu: Boolean = true,
    val showEnglish: Boolean = false,
    val showRoman: Boolean = false,
    val target: Int = 100,
    val haptics: Boolean = true,
    val keepScreenOn: Boolean = true,
)

data class ZikrState(
    val loaded: Boolean = false,
    val settings: Settings = Settings(),
    /** Count in the current sitting (reset by the user). */
    val session: Int = 0,
    /** Counts per day (epoch day → count). */
    val days: Map<Long, Int> = emptyMap(),
    val total: Long = 0,
) {
    fun today(day: Long) = days[day] ?: 0
}

/** Pure helpers, unit-tested. */
object CountLog {
    fun encode(days: Map<Long, Int>): String =
        days.filterValues { it > 0 }.toSortedMap().entries.joinToString(";") { "${it.key}:${it.value}" }

    fun decode(raw: String?): Map<Long, Int> =
        raw.orEmpty().split(';').mapNotNull { part ->
            val i = part.indexOf(':')
            if (i <= 0) null else part.substring(0, i).toLongOrNull()?.let { k -> part.substring(i + 1).toIntOrNull()?.let { k to it } }
        }.toMap()

    /** Consecutive days with at least one count, ending today (or yesterday if today has none yet). */
    fun streak(days: Map<Long, Int>, today: Long): Int {
        var d = if ((days[today] ?: 0) > 0) today else today - 1
        var n = 0
        while ((days[d] ?: 0) > 0) {
            n++
            d--
        }
        return n
    }

    /** Last [n] days, oldest first. */
    fun lastDays(days: Map<Long, Int>, today: Long, n: Int = 7): List<Pair<Long, Int>> =
        (n - 1 downTo 0).map { today - it }.map { it to (days[it] ?: 0) }

    /** True when going from [before] to [after] crosses the target or a multiple of 100. */
    fun isMilestone(before: Int, after: Int, target: Int): Boolean =
        after > before && ((target in (before + 1)..after) || after / 100 > before / 100)
}

private val Context.store by preferencesDataStore("zikr")

class ZikrStore(private val context: Context) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val font = stringPreferencesKey("font")
        val scale = floatPreferencesKey("arabic_scale")
        val urdu = booleanPreferencesKey("show_urdu")
        val english = booleanPreferencesKey("show_english")
        val roman = booleanPreferencesKey("show_roman")
        val target = intPreferencesKey("target")
        val haptics = booleanPreferencesKey("haptics")
        val screen = booleanPreferencesKey("keep_screen_on")
        val session = intPreferencesKey("session")
        val days = stringPreferencesKey("days")
        val total = longPreferencesKey("total")
    }

    private inline fun <reified E : Enum<E>> enumOr(raw: String?, d: E): E =
        raw?.let { r -> enumValues<E>().firstOrNull { it.name == r } } ?: d

    val state: Flow<ZikrState> = context.store.data.map { p ->
        val d = Settings()
        ZikrState(
            loaded = true,
            settings = Settings(
                theme = enumOr(p[K.theme], d.theme),
                font = enumOr(p[K.font], d.font),
                arabicScale = p[K.scale] ?: d.arabicScale,
                showUrdu = p[K.urdu] ?: d.showUrdu,
                showEnglish = p[K.english] ?: d.showEnglish,
                showRoman = p[K.roman] ?: d.showRoman,
                target = p[K.target] ?: d.target,
                haptics = p[K.haptics] ?: d.haptics,
                keepScreenOn = p[K.screen] ?: d.keepScreenOn,
            ),
            session = p[K.session] ?: 0,
            days = CountLog.decode(p[K.days]),
            total = p[K.total] ?: 0L,
        )
    }

    /** Adds [delta] (+1 or −1) to the sitting, today and the total; never below zero. */
    suspend fun count(day: Long, delta: Int) {
        context.store.edit { p ->
            val session = p[K.session] ?: 0
            val days = CountLog.decode(p[K.days]).toMutableMap()
            val today = days[day] ?: 0
            if (delta < 0 && (session == 0 || today == 0)) return@edit
            p[K.session] = session + delta
            days[day] = today + delta
            p[K.days] = CountLog.encode(days)
            p[K.total] = ((p[K.total] ?: 0L) + delta).coerceAtLeast(0L)
        }
    }

    suspend fun resetSession() = context.store.edit { it[K.session] = 0 }

    suspend fun update(block: (Settings) -> Settings) {
        context.store.edit { p ->
            val cur = Settings(
                theme = enumOr(p[K.theme], ZikrTheme.EMERALD_ROYAL),
                font = enumOr(p[K.font], ArabicFont.AMIRI_QURAN),
                arabicScale = p[K.scale] ?: 1f,
                showUrdu = p[K.urdu] ?: true,
                showEnglish = p[K.english] ?: false,
                showRoman = p[K.roman] ?: false,
                target = p[K.target] ?: 100,
                haptics = p[K.haptics] ?: true,
                keepScreenOn = p[K.screen] ?: true,
            )
            val s = block(cur)
            p[K.theme] = s.theme.name
            p[K.font] = s.font.name
            p[K.scale] = s.arabicScale.coerceIn(0.8f, 1.6f)
            p[K.urdu] = s.showUrdu
            p[K.english] = s.showEnglish
            p[K.roman] = s.showRoman
            p[K.target] = s.target.coerceIn(1, 100_000)
            p[K.haptics] = s.haptics
            p[K.screen] = s.keepScreenOn
        }
    }
}
