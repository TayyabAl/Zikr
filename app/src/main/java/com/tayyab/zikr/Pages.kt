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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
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

fun lookName(id: LookId): String {
    val ur = Locale.getDefault().language == "ur"
    return when (id) {
        LookId.SKY_GOLD -> if (ur) "آسمانی سنہری" else "Sky & Gold"
        LookId.ISFAHAN -> if (ur) "اصفہان فیروزی" else "Isfahan"
        LookId.PEARL_ROSE -> if (ur) "موتی گلابی" else "Pearl Rose"
        LookId.MIDNIGHT -> if (ur) "آدھی رات سنہری" else "Midnight Gold"
        LookId.EMERALD -> if (ur) "زمرد شاہی" else "Emerald Royal"
        LookId.ONYX -> if (ur) "سیاہ سنہری" else "Onyx & Gold"
    }
}

/** A small live preview of a look: tiles, a mihrab page and the gold nav. */
@Composable
private fun LookCard(look: Look, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier.width(112.dp).clickable(onClick = onClick).testTag("look_${look.id.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .width(112.dp)
                .height(168.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(if (selected) 3.dp else 1.dp, if (selected) p.accent else p.muted.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
        ) {
            androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                drawRect(look.bg)
                clipRect(bottom = size.height * 0.38f) { tiles(18.dp.toPx(), look = look) }
                val w = size.width
                val h = size.height
                translate(left = w * 0.12f, top = h * 0.16f) {
                    val mw = w * 0.76f
                    val mh = h * 0.58f
                    val arch = mihrab(mw, mh, 1.dp.toPx())
                    drawPath(arch, look.paper)
                    drawPath(arch, look.gold, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                    for (k in 0 until 4) {
                        val y = mh * 0.45f + k * 9.dp.toPx()
                        val lw = if (k == 3) mw * 0.35f else mw * 0.62f
                        drawRoundRect(look.ink.copy(alpha = 0.55f), topLeft = androidx.compose.ui.geometry.Offset((mw - lw) / 2, y), size = androidx.compose.ui.geometry.Size(lw, 3.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                    }
                }
                val nh = 16.dp.toPx()
                drawRoundRect(look.deep, topLeft = androidx.compose.ui.geometry.Offset(w * 0.1f, h - nh - 8.dp.toPx()), size = androidx.compose.ui.geometry.Size(w * 0.8f, nh), cornerRadius = androidx.compose.ui.geometry.CornerRadius(nh / 2))
                drawRoundRect(look.goldSoft, topLeft = androidx.compose.ui.geometry.Offset(w * 0.14f, h - nh - 5.dp.toPx()), size = androidx.compose.ui.geometry.Size(w * 0.26f, nh - 6.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(nh / 2))
            }
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).clip(androidx.compose.foundation.shape.CircleShape).background(p.accent),
                    contentAlignment = Alignment.Center,
                ) { Text("✓", style = MaterialTheme.typography.labelMedium, color = p.onAccent) }
            }
        }
        Text(
            lookName(look.id),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) p.accent else p.text,
            maxLines = 1,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** A big selectable option with a drawn symbol. */
@Composable
private fun ModeOption(label: String, selected: Boolean, tag: String, modifier: Modifier, symbol: androidx.compose.ui.graphics.drawscope.DrawScope.(Color) -> Unit, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Brush.verticalGradient(listOf(GoldSoft.copy(alpha = 0.45f), p.card)) else Brush.verticalGradient(listOf(p.card, p.card)))
            .border(if (selected) 2.dp else 1.dp, if (selected) p.accent else p.muted.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        androidx.compose.foundation.Canvas(Modifier.size(44.dp, 34.dp)) { symbol(if (selected) p.accent else p.muted) }
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) p.text else p.muted, modifier = Modifier.padding(top = 6.dp))
    }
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
            .padding(bottom = 16.dp)
            .testTag("settings"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.padding(horizontal = 16.dp)) { PageTitle(stringResource(R.string.tab_settings)) }

        // Look
        Box(Modifier.padding(horizontal = 18.dp)) { Ornate(stringResource(R.string.section_look)) }
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.testTag("looks"),
        ) {
            items(Looks.all.size) { i ->
                val l = Looks.all[i]
                LookCard(l, l.id == s.look) { onChange { it.copy(look = l.id) } }
            }
        }

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Reading
            Ornate(stringResource(R.string.section_reading), Modifier.padding(horizontal = 2.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.arabic_script).uppercase(), style = MaterialTheme.typography.labelSmall, color = p.muted, letterSpacing = 1.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ArabicFont.entries.forEach { f ->
                            FilterChip(selected = f == s.font, onClick = { onChange { it.copy(font = f) } }, label = { Text(fontName(f)) }, modifier = Modifier.testTag("font_${f.name}"))
                        }
                    }
                    Text(
                        "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
                        style = TextStyle(fontFamily = arabicFamily(s.font), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 26.sp, lineHeight = 52.sp, textDirection = TextDirection.Rtl),
                        color = p.text,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PaperDeep)
                            .border(1.dp, FrameLine, RoundedCornerShape(14.dp))
                            .padding(vertical = 6.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModeOption(stringResource(R.string.mode_flip), s.readMode == ReadMode.FLIP, "mode_FLIP", Modifier.weight(1f), { c ->
                            // An open book.
                            val st = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx())
                            val m = size.width / 2
                            val path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(m, size.height * 0.2f); quadraticTo(m * 0.5f, 0f, 0f, size.height * 0.15f); lineTo(0f, size.height); quadraticTo(m * 0.5f, size.height * 0.85f, m, size.height)
                                quadraticTo(m * 1.5f, size.height * 0.85f, size.width, size.height); lineTo(size.width, size.height * 0.15f); quadraticTo(m * 1.5f, 0f, m, size.height * 0.2f); lineTo(m, size.height)
                            }
                            drawPath(path, c, style = st)
                        }) { onChange { it.copy(readMode = ReadMode.FLIP) } }
                        ModeOption(stringResource(R.string.mode_scroll), s.readMode == ReadMode.SCROLL, "mode_SCROLL", Modifier.weight(1f), { c ->
                            for (k in 0 until 4) {
                                val y = size.height * (0.15f + k * 0.23f)
                                drawLine(c, androidx.compose.ui.geometry.Offset(size.width * 0.1f, y), androidx.compose.ui.geometry.Offset(size.width * (if (k == 3) 0.55f else 0.9f), y), 2.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            }
                        }) { onChange { it.copy(readMode = ReadMode.SCROLL) } }
                    }
                    Text(stringResource(R.string.mode_note), style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
            }

            // While counting
            Ornate(stringResource(R.string.while_counting), Modifier.padding(horizontal = 2.dp))
            Card(Modifier.fillMaxWidth()) {
                Column {
                    SwitchRow(stringResource(R.string.vibrate), s.haptics) { v -> onChange { it.copy(haptics = v) } }
                    SwitchRow(stringResource(R.string.keep_screen_on), s.keepScreenOn) { v -> onChange { it.copy(keepScreenOn = v) } }
                }
            }

            // Daily targets: one compact list, a row opens to change it.
            Ornate(stringResource(R.string.daily_target), Modifier.padding(horizontal = 2.dp))
            Card(Modifier.fillMaxWidth()) {
                var open by rememberSaveable { mutableStateOf(-1) }
                Column {
                    Text(stringResource(R.string.targets_note), style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(bottom = 4.dp))
                    ZikrItem.entries.filter { it != ZikrItem.DUHA }.forEachIndexed { i, z ->
                        val target = state.of(z).target
                        if (i > 0) androidx.compose.material3.HorizontalDivider(color = p.track)
                        Row(
                            Modifier.fillMaxWidth().clickable { open = if (open == z.ordinal) -1 else z.ordinal }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                fmt(target),
                                style = MaterialTheme.typography.labelLarge,
                                color = p.onAccent,
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(GoldSoft, Gold))).padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                            Text(
                                z.titleUr,
                                style = TextStyle(fontFamily = Nastaliq, fontSize = 14.sp, lineHeight = 32.sp, textDirection = TextDirection.Rtl),
                                color = p.text,
                                textAlign = TextAlign.Right,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        androidx.compose.animation.AnimatedVisibility(open == z.ordinal) {
                            Column(Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                }
            }

            // Wazaif guide: rounds, start day and the full methods live here, not on the reading page.
            Ornate(stringResource(R.string.section_wazaif), Modifier.padding(horizontal = 2.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ZikrItem.DUHA.titleUr, style = TextStyle(fontFamily = Nastaliq, fontSize = 17.sp, lineHeight = 38.sp, textDirection = TextDirection.Rtl), color = p.text, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (day > 0) stringResource(R.string.duha_started, day) else stringResource(R.string.duha_not_started),
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.accent,
                            modifier = Modifier.weight(1f),
                        )
                        androidx.compose.material3.Button(
                            onClick = { onDuha(state.duhaRound, today) },
                            modifier = Modifier.testTag("duha_start"),
                        ) { Text(stringResource(R.string.duha_start_today)) }
                    }
                    Method(stringResource(R.string.duha_how_body), "guide_duha")
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ZikrItem.YASEEN_MUBEEN.titleUr, style = TextStyle(fontFamily = Nastaliq, fontSize = 17.sp, lineHeight = 38.sp, textDirection = TextDirection.Rtl), color = p.text, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                    Text(ZikrItem.YASEEN_MUBEEN.purposeUr, style = TextStyle(fontFamily = Nastaliq, fontSize = 13.sp, lineHeight = 30.sp, textDirection = TextDirection.Rtl), color = p.muted, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                    Method(stringResource(R.string.mubeen_how_body), "guide_mubeen")
                }
            }

            Ornate(stringResource(R.string.about), Modifier.padding(horizontal = 2.dp))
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
}

/** "Method" row that opens to show the full method text. */
@Composable
private fun Method(body: String, tag: String) {
    val p = LocalPalette.current
    var open by rememberSaveable(tag) { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PaperDeep)
            .border(1.dp, FrameLine, RoundedCornerShape(14.dp))
            .clickable { open = !open }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.method), style = MaterialTheme.typography.labelLarge, color = p.accent, modifier = Modifier.weight(1f))
            Text(if (open) "−" else "+", style = MaterialTheme.typography.titleMedium, color = p.accent)
        }
        androidx.compose.animation.AnimatedVisibility(open) {
            Text(
                body,
                style = TextStyle(fontFamily = Nastaliq, fontSize = 14.sp, lineHeight = 34.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Right),
                color = p.text,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            )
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
