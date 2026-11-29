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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as DayStyle
import java.util.Locale

/** Page heading on a strip of blue tiles inside a gold arch-topped band. */
@Composable
private fun PageTitle(text: String) {
    Box(
        Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .height(86.dp)
            .clip(RoundedCornerShape(topStart = 43.dp, topEnd = 43.dp, bottomStart = 14.dp, bottomEnd = 14.dp))
            .border(2.dp, Gold, RoundedCornerShape(topStart = 43.dp, topEnd = 43.dp, bottomStart = 14.dp, bottomEnd = 14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) { tiles(34.dp.toPx()) }
        Text(
            text,
            style = MaterialTheme.typography.titleLarge,
            color = Ink,
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(Paper)
                .border(1.dp, Gold, RoundedCornerShape(22.dp))
                .padding(horizontal = 26.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(p.card)
            .border(1.2.dp, p.accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .padding(4.dp)
            .border(0.6.dp, p.accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) { content() }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    val p = LocalPalette.current
    Card(modifier) {
        Column {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.muted, letterSpacing = 1.sp)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = p.accent)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalysisPage(all: ZikrState, today: Long) {
    val p = LocalPalette.current
    // 0 = all azkar together, then one per zikr.
    var filter by rememberSaveable { mutableStateOf(0) }
    val state = if (filter == 0) {
        Counts(days = all.allDays, total = all.counts.values.sumOf { it.total }, target = all.counts.values.sumOf { it.target })
    } else {
        all.of(ZikrItem.entries[filter - 1])
    }
    val week = CountLog.lastDays(state.days, today)
    var month by rememberSaveable { mutableStateOf(YearMonth.from(LocalDate.ofEpochDay(today)).toString()) }
    val ym = YearMonth.parse(month)
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .testTag("analysis"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PageTitle(stringResource(R.string.tab_analysis))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter == 0, onClick = { filter = 0 }, label = { Text(stringResource(R.string.all_azkar)) })
            ZikrItem.entries.forEach { z ->
                FilterChip(selected = filter == z.ordinal + 1, onClick = { filter = z.ordinal + 1 }, label = { Text(zikrShortName(z)) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(stringResource(R.string.today), fmt(state.today(today)), Modifier.weight(1f))
            Stat(stringResource(R.string.this_week), fmt(week.sumOf { it.second }), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val streak = CountLog.streak(state.days, today)
            Stat(stringResource(R.string.streak), pluralStringResource(R.plurals.days, streak, streak), Modifier.weight(1f))
            Stat(stringResource(R.string.total), fmt(state.total), Modifier.weight(1f))
        }

        // Month calendar: every day shows how much was recited.
        Card(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { month = ym.minusMonths(1).toString() }, modifier = Modifier.testTag("prev_month")) {
                        Icon(Icons24.Left, stringResource(R.string.previous_month), tint = p.text)
                    }
                    Text(
                        "${ym.month.getDisplayName(DayStyle.FULL, Locale.getDefault())} ${ym.year}",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.text,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { month = ym.plusMonths(1).toString() }) {
                        Icon(Icons24.Right, stringResource(R.string.next_month), tint = p.text)
                    }
                }
                val first = ym.atDay(1)
                val lead = (first.dayOfWeek.value % 7) // Sunday first
                val cells = List(lead) { null } + (1..ym.lengthOfMonth()).map { ym.atDay(it) }
                Row {
                    listOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY).forEach {
                        Text(it.getDisplayName(DayStyle.NARROW, Locale.getDefault()), style = MaterialTheme.typography.labelSmall, color = p.muted, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                }
                val monthMax = cells.filterNotNull().maxOfOrNull { state.days[it.toEpochDay()] ?: 0 }?.coerceAtLeast(1) ?: 1
                cells.chunked(7).forEach { week7 ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (0 until 7).forEach { i ->
                            val d = week7.getOrNull(i)
                            val n = d?.let { state.days[it.toEpochDay()] } ?: 0
                            val isToday = d?.toEpochDay() == today
                            val metTarget = n >= state.target
                            val bg = when {
                                d == null -> Color.Transparent
                                n == 0 -> p.chip
                                metTarget -> p.accent
                                else -> p.accentSoft.copy(alpha = 0.35f + 0.65f * n / monthMax)
                            }
                            Column(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(0.82f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .then(if (isToday) Modifier.border(1.5.dp, p.text, RoundedCornerShape(10.dp)) else Modifier),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                if (d != null) {
                                    Text("${d.dayOfMonth}", style = MaterialTheme.typography.labelMedium, color = if (metTarget) Color.White else p.text)
                                    if (n > 0) Text(fmt(n), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = if (metTarget) Color.White else p.text, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                val monthTotal = cells.filterNotNull().sumOf { state.days[it.toEpochDay()] ?: 0 }
                val activeDays = cells.filterNotNull().count { (state.days[it.toEpochDay()] ?: 0) > 0 }
                Text(stringResource(R.string.month_summary, fmt(monthTotal), activeDays), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.padding(end = 6.dp).height(12.dp).aspectRatio(1f).clip(RoundedCornerShape(3.dp)).background(p.accent))
                    Text(stringResource(R.string.legend_target), style = MaterialTheme.typography.labelSmall, color = p.muted)
                }
            }
        }

        SectionLabel(stringResource(R.string.last_7_days))
        Card(Modifier.fillMaxWidth().height(180.dp)) {
            val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(state.target).coerceAtLeast(1)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                week.forEachIndexed { i, (day, n) ->
                    val grow = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { grow.animateTo(1f, tween(700, delayMillis = 60 * i)) }
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Text(if (n > 0) fmt(n) else "", style = MaterialTheme.typography.labelSmall, color = p.text, maxLines = 1)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .fillMaxHeight(((n.toFloat() / max) * grow.value).coerceAtLeast(0.02f) * 0.78f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(p.accentSoft, p.accent))),
                        )
                        Text(
                            LocalDate.ofEpochDay(day).dayOfWeek.getDisplayName(DayStyle.NARROW, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day == today) p.accent else p.muted,
                        )
                    }
                }
            }
        }
        val best = state.days.maxByOrNull { it.value }
        if (best != null) {
            Text(stringResource(R.string.best_day, fmt(best.value), LocalDate.ofEpochDay(best.key).toString()), style = MaterialTheme.typography.bodyMedium, color = p.muted)
        }
    }
}

private fun fontName(f: ArabicFont) = when (f) {
    ArabicFont.AMIRI_QURAN -> "Amiri Quran"
    ArabicFont.SCHEHERAZADE -> "Scheherazade"
    ArabicFont.NASKH -> "Noto Naskh"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPage(
    s: Settings,
    state: ZikrState,
    today: Long,
    onDuha: (Int, Long) -> Unit,
    onTarget: (ZikrItem, Int) -> Unit,
    onChange: ((Settings) -> Settings) -> Unit,
) {
    val p = LocalPalette.current
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .testTag("settings"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PageTitle(stringResource(R.string.tab_settings))
        SectionLabel(stringResource(R.string.arabic_script))
        Card(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArabicFont.entries.forEach { f ->
                        FilterChip(selected = f == s.font, onClick = { onChange { it.copy(font = f) } }, label = { Text(fontName(f)) }, modifier = Modifier.testTag("font_${f.name}"))
                    }
                }
                Text(
                    "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
                    style = TextStyle(fontFamily = arabicFamily(s.font), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 26.sp, lineHeight = 52.sp, textDirection = TextDirection.Rtl),
                    color = p.text,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        SectionLabel(stringResource(R.string.daily_target))
        Card(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ZikrItem.DUHA.titleEn, style = MaterialTheme.typography.titleSmall, color = p.text)
                Text(stringResource(R.string.duha_round_label), style = MaterialTheme.typography.bodySmall, color = p.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..3).forEach { r ->
                        FilterChip(
                            selected = r == state.duhaRound,
                            onClick = { onDuha(r, state.duhaStart) },
                            label = { Text(stringResource(R.string.duha_round_chip, r, Wazifa.repsFor(r))) },
                            modifier = Modifier.testTag("duha_round_$r"),
                        )
                    }
                }
                val day = Wazifa.dayOf(state.duhaStart, today)
                Text(
                    if (day > 0) stringResource(R.string.duha_started, day) else stringResource(R.string.duha_not_started),
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.accent,
                )
                androidx.compose.material3.Button(
                    onClick = { onDuha(state.duhaRound, today) },
                    modifier = Modifier.testTag("duha_start"),
                ) { Text(stringResource(R.string.duha_start_today)) }
            }
        }
        ZikrItem.entries.filter { it != ZikrItem.DUHA }.forEach { z ->
            val target = state.of(z).target
            Card(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(zikrShortName(z), style = MaterialTheme.typography.titleSmall, color = p.text)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 7, 11, 33, 100, 313, 1000).forEach { n ->
                            FilterChip(selected = n == target, onClick = { onTarget(z, n) }, label = { Text(fmt(n)) }, modifier = Modifier.testTag("target_${z.name}_$n"))
                        }
                    }
                    var custom by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = custom,
                        onValueChange = { v ->
                            custom = v.filter(Char::isDigit).take(6)
                            custom.toIntOrNull()?.takeIf { it > 0 }?.let { n -> onTarget(z, n) }
                        },
                        label = { Text(stringResource(R.string.custom_target)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        SectionLabel(stringResource(R.string.while_counting))
        Card(Modifier.fillMaxWidth()) {
            Column {
                SwitchRow(stringResource(R.string.vibrate), s.haptics) { v -> onChange { it.copy(haptics = v) } }
                SwitchRow(stringResource(R.string.keep_screen_on), s.keepScreenOn) { v -> onChange { it.copy(keepScreenOn = v) } }
            }
        }
        SectionLabel(stringResource(R.string.about))
        Card(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.source_note), style = MaterialTheme.typography.bodySmall, color = p.muted)
                Text(stringResource(R.string.privacy), style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.credit), style = MaterialTheme.typography.labelLarge, color = p.accent, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = LocalPalette.current.text, modifier = Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = onChange)
    }
}

@Composable
fun zikrShortName(z: ZikrItem) = if (Locale.getDefault().language == "ur") z.titleUr else z.titleEn

private fun Modifier.androidxClickable(onClick: () -> Unit) = this.then(Modifier.clickable(onClick = onClick))
