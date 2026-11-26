package com.tayyab.zikr

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle
import java.util.Locale

@Composable
private fun themeName(t: ZikrTheme) = stringResource(
    when (t) {
        ZikrTheme.EMERALD_ROYAL -> R.string.theme_emerald
        ZikrTheme.MIDNIGHT_GOLD -> R.string.theme_midnight
        ZikrTheme.DESERT_SAND -> R.string.theme_sand
        ZikrTheme.PEARL_TEAL -> R.string.theme_pearl
    },
)

private fun fontName(f: ArabicFont) = when (f) {
    ArabicFont.AMIRI_QURAN -> "Amiri Quran"
    ArabicFont.SCHEHERAZADE -> "Scheherazade"
    ArabicFont.NASKH -> "Noto Naskh"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(s: Settings, onChange: ((Settings) -> Settings) -> Unit, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.card) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineSmall, color = p.text)
            SectionLabel(stringResource(R.string.theme))
            ZikrTheme.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { t ->
                        val tp = Palettes.of(t)
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .border(2.5.dp, if (t == s.theme) p.accent else Color.Transparent, RoundedCornerShape(20.dp))
                                .background(Brush.verticalGradient(listOf(tp.background, tp.backgroundEnd)))
                                .clickable { onChange { it.copy(theme = t) } }
                                .padding(14.dp)
                                .testTag("theme_${t.name}"),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(34.dp).clip(CircleShape).background(Brush.radialGradient(listOf(tp.accentSoft, tp.accent))), contentAlignment = Alignment.Center) {
                                    Text("+", color = tp.onAccent, style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(Modifier.weight(1f).height(10.dp).clip(CircleShape).background(tp.track)) {
                                    Box(Modifier.fillMaxWidth(0.6f).height(10.dp).clip(CircleShape).background(tp.accent))
                                }
                            }
                            Text(themeName(t), style = MaterialTheme.typography.titleSmall, color = tp.text)
                        }
                    }
                }
            }
            SectionLabel(stringResource(R.string.arabic_script))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ArabicFont.entries.forEach { f ->
                    FilterChip(selected = f == s.font, onClick = { onChange { it.copy(font = f) } }, label = { Text(fontName(f)) }, modifier = Modifier.testTag("font_${f.name}"))
                }
            }
            Text(
                "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
                style = TextStyle(fontFamily = arabicFamily(s.font), fontSize = (26 * s.arabicScale).sp, lineHeight = (52 * s.arabicScale).sp, textDirection = TextDirection.Rtl),
                color = p.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.chip).padding(12.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.text_size), style = MaterialTheme.typography.bodyMedium, color = p.text, modifier = Modifier.width(96.dp))
                Slider(value = s.arabicScale, onValueChange = { v -> onChange { it.copy(arabicScale = v) } }, valueRange = 0.8f..1.6f, modifier = Modifier.weight(1f))
            }
            SectionLabel(stringResource(R.string.translations))
            SwitchRow(stringResource(R.string.urdu), s.showUrdu) { v -> onChange { it.copy(showUrdu = v) } }
            SwitchRow(stringResource(R.string.english), s.showEnglish) { v -> onChange { it.copy(showEnglish = v) } }
            SwitchRow(stringResource(R.string.roman), s.showRoman) { v -> onChange { it.copy(showRoman = v) } }
            SectionLabel(stringResource(R.string.daily_target))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(11, 33, 100, 313, 1000).forEach { n ->
                    FilterChip(selected = n == s.target, onClick = { onChange { it.copy(target = n) } }, label = { Text(NumberFormat.getIntegerInstance().format(n)) })
                }
            }
            var custom by remember { mutableStateOf("") }
            OutlinedTextField(
                value = custom,
                onValueChange = { v ->
                    custom = v.filter(Char::isDigit).take(6)
                    custom.toIntOrNull()?.takeIf { it > 0 }?.let { n -> onChange { it.copy(target = n) } }
                },
                label = { Text(stringResource(R.string.custom_target)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            SectionLabel(stringResource(R.string.while_counting))
            SwitchRow(stringResource(R.string.vibrate), s.haptics) { v -> onChange { it.copy(haptics = v) } }
            SwitchRow(stringResource(R.string.keep_screen_on), s.keepScreenOn) { v -> onChange { it.copy(keepScreenOn = v) } }
            Divider()
            Text(stringResource(R.string.source_note), style = MaterialTheme.typography.bodySmall, color = p.muted)
            Text(stringResource(R.string.privacy), style = MaterialTheme.typography.bodySmall, color = p.muted)
            Text(stringResource(R.string.credit), style = MaterialTheme.typography.labelLarge, color = p.accent, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = p.text, modifier = Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = onChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsSheet(state: ZikrState, today: Long, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val nf = NumberFormat.getIntegerInstance()
    val week = CountLog.lastDays(state.days, today)
    val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(state.settings.target).coerceAtLeast(1)
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.card) {
        Column(
            Modifier
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .testTag("stats"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.stats), style = MaterialTheme.typography.headlineSmall, color = p.text)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat(stringResource(R.string.today), nf.format(state.today(today)), Modifier.weight(1f))
                Stat(stringResource(R.string.this_week), nf.format(week.sumOf { it.second }), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat(stringResource(R.string.streak), stringResource(R.string.days_n, CountLog.streak(state.days, today)), Modifier.weight(1f))
                Stat(stringResource(R.string.total), nf.format(state.total), Modifier.weight(1f))
            }
            SectionLabel(stringResource(R.string.last_7_days))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.chip)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                week.forEachIndexed { i, (day, n) ->
                    val grow = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { grow.animateTo(1f, tween(700, delayMillis = 60 * i)) }
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Text(if (n > 0) nf.format(n) else "", style = MaterialTheme.typography.labelSmall, color = p.text, maxLines = 1)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .fillMaxHeight(((n.toFloat() / max) * grow.value).coerceAtLeast(0.02f) * 0.78f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (day == today) Brush.verticalGradient(listOf(p.accentSoft, p.accent)) else Brush.verticalGradient(listOf(p.accent.copy(alpha = 0.55f), p.accent.copy(alpha = 0.35f)))),
                        )
                        Text(
                            LocalDate.ofEpochDay(day).dayOfWeek.getDisplayName(DayStyle.NARROW, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day == today) p.accent else p.muted,
                        )
                    }
                }
            }
            val best = state.days.maxByOrNull { it.value }
            if (best != null) {
                Text(
                    stringResource(R.string.best_day, nf.format(best.value), LocalDate.ofEpochDay(best.key).toString()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.muted,
                )
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    val p = LocalPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(p.chip)
            .padding(16.dp),
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.muted, letterSpacing = 1.sp)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = p.accent)
    }
}
