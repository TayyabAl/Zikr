package com.tayyab.zikr

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle as DayStyle
import java.util.Locale


/** Cards rise and fade in one after another when Home opens. */
fun Modifier.rise(index: Int): Modifier = composed {
    val v = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(70L * index)
        v.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 200f))
    }
    graphicsLayer {
        alpha = v.value.coerceIn(0f, 1f)
        translationY = (1f - v.value) * 36.dp.toPx()
    }
}

@Composable
private fun greetingPart(): Int {
    val h = LocalTime.now().hour
    return when (h) {
        in 4..11 -> R.string.part_morning
        in 12..15 -> R.string.part_noon
        in 16..18 -> R.string.part_evening
        else -> R.string.part_night
    }
}

/** Home (2.0): blue tiles, a mihrab with today's count and streak, the next zikr and every zikr in a list. */
@Composable
fun HomePage(state: ZikrState, today: Long, onOpen: (ZikrItem) -> Unit) {
    val p = LocalPalette.current
    val all = state.allDays
    val todayAll = all[today] ?: 0
    val targetAll = state.counts.values.sumOf { it.target }
    val streak = CountLog.streak(all, today)
    val done = ZikrItem.entries.count { state.of(it).today(today) >= state.of(it).target }
    val next = ZikrItem.entries
        .filter { state.of(it).today(today) < state.of(it).target }
        .minByOrNull { state.of(it).today(today).toFloat() / state.of(it).target }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp)
            .testTag("home"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            // Blue tiles behind the top of the screen, with a gold band below.
            Canvas(Modifier.fillMaxWidth().height(300.dp)) {
                tiles(44.dp.toPx())
                drawRect(Gold, topLeft = Offset(0f, size.height - 12.dp.toPx()), size = Size(size.width, 12.dp.toPx()))
                drawRect(Brush.verticalGradient(listOf(Deep.copy(alpha = 0.35f), Color.Transparent), endY = 120.dp.toPx()))
            }
            Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp)) {
                Row(
                    Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Deep)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .rise(0),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            LocalDate.ofEpochDay(today).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)).uppercase(),
                            style = MaterialTheme.typography.labelSmall, color = OnDeep, letterSpacing = 1.2.sp, maxLines = 1,
                        )
                        Text(stringResource(R.string.greeting) + " · " + stringResource(greetingPart()), style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
                    }
                    Text("ذِکر", style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontWeight = FontWeight.Bold, fontSize = 28.sp, color = GoldSoft))
                }
                Mihrab(todayAll, targetAll, streak, Modifier.padding(top = 14.dp).rise(1))
            }
        }
        Row(Modifier.padding(horizontal = 18.dp).rise(2), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Badge(stringResource(R.string.done_count, done, ZikrItem.entries.size))
            Badge(pluralStringResource(R.plurals.streak_days, streak, streak))
        }
        if (next != null) {
            NextUp(next, state.of(next), today, Modifier.padding(horizontal = 16.dp).rise(3)) { onOpen(next) }
        }
        Ornate(stringResource(R.string.your_azkar), Modifier.padding(horizontal = 18.dp).rise(4))
        Column(
            Modifier.padding(horizontal = 16.dp).rise(5).testTag("azkar_carousel"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ZikrItem.entries.forEach { z -> AzkarRow(z, state.of(z), today) { onOpen(z) } }
        }
        Ornate(stringResource(R.string.last_7_days), Modifier.padding(horizontal = 18.dp).rise(6))
        Week(all, today, Modifier.padding(horizontal = 16.dp).rise(7))
        Text(
            stringResource(R.string.credit),
            style = MaterialTheme.typography.labelSmall,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Section title with a gold star and rule. */
@Composable
fun Ornate(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(12.dp)) { drawPath(khatam(center, size.minDimension / 2), Gold) }
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), style = MaterialTheme.typography.labelMedium, color = Ink, letterSpacing = 1.6.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Gold.copy(alpha = 0.6f), Color.Transparent))))
    }
}

/** The mihrab: today's total in the arch, the streak in a glowing gold inner arch. */
@Composable
private fun Mihrab(todayAll: Int, targetAll: Int, streak: Int, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "mihrab")
    val glow by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2_600), RepeatMode.Reverse), label = "glow")
    val angle by t.animateFloat(0f, 360f, infiniteRepeatable(tween(40_000, easing = LinearEasing)), label = "angle")
    val ring by animateFloatAsState((todayAll.toFloat() / targetAll.coerceAtLeast(1)).coerceAtMost(1f), tween(1_200), label = "ring")
    Box(modifier.fillMaxWidth().height(318.dp).testTag("hero")) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val outer = mihrab(w, h, 1.5.dp.toPx())
            drawPath(outer, Brush.verticalGradient(listOf(Paper, PaperDeep)))
            drawPath(outer, Gold, style = Stroke(3.dp.toPx()))
            drawPath(mihrab(w, h, 12.dp.toPx(), closed = false), Gold.copy(alpha = 0.55f), style = Stroke(1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 8f))))
            // Progress drawn along a gold arc under the count.
            val r = 70.dp.toPx()
            val c = Offset(w / 2, h * 0.36f)
            rotate(angle, c) { drawPath(khatam(c, r * 1.25f), Gold.copy(alpha = 0.10f), style = Stroke(1.dp.toPx())) }
            drawArc(Gold.copy(alpha = 0.15f), 160f, 220f, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
            drawArc(Brush.sweepGradient(listOf(GoldSoft, Gold, GoldSoft), c), 160f, 220f * ring, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
            // Inner arch: sky then glowing gold.
            val iw = w * 0.40f
            val ih = h * 0.42f
            translate(left = (w - iw) / 2, top = h - ih) {
                drawPath(mihrab(iw, ih, 0f, shoulder = 0.45f), TileSky)
                translate(left = iw * 0.09f, top = ih * 0.10f) {
                    val gw = iw * 0.82f
                    val gh = ih * 0.90f
                    drawPath(mihrab(gw, gh, 0f, shoulder = 0.45f), Brush.verticalGradient(listOf(GoldSoft.copy(alpha = 0.85f + 0.15f * glow), Gold)))
                }
            }
        }
        Column(Modifier.align(Alignment.TopCenter).padding(top = 62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.todays_zikr).uppercase(), style = MaterialTheme.typography.labelSmall, color = Gold, letterSpacing = 2.sp)
            Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    append(fmt(todayAll))
                    pushStyle(androidx.compose.ui.text.SpanStyle(fontSize = 20.sp, color = Brand.look.muted))
                    append(" / " + fmt(targetAll))
                    pop()
                },
                style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 56.sp),
                color = Ink,
                maxLines = 1,
                softWrap = false,
            )
            Text("${(ring * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = Gold)
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(fmt(streak), style = MaterialTheme.typography.headlineMedium, color = OnGold)
            Text(stringResource(R.string.day_streak_label).uppercase(), style = MaterialTheme.typography.labelSmall, color = OnGold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun Badge(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = Ink,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .clip(CircleShape)
            .background(Paper)
            .border(1.dp, Gold.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

/** A small mihrab badge holding a number or a tick. */
@Composable
private fun ArchBadge(label: String, filled: Boolean, size: androidx.compose.ui.unit.Dp = 40.dp) {
    Box(Modifier.width(size * 0.85f).height(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val path = mihrab(this.size.width, this.size.height, 0f, shoulder = 0.48f)
            if (filled) drawPath(path, Brush.verticalGradient(listOf(GoldSoft, Gold)))
            else {
                drawPath(path, PaperDeep)
                drawPath(path, Gold.copy(alpha = 0.55f), style = Stroke(1.dp.toPx()))
            }
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (filled) OnGold else Ink, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun NextUp(z: ZikrItem, c: Counts, today: Long, modifier: Modifier, onClick: () -> Unit) {
    val t = c.today(today)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(Deep2, Deep)))
            .border(1.dp, Gold, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("next_up"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(Brush.radialGradient(listOf(GoldSoft, Gold))),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons24.Right, stringResource(R.string.open), tint = OnGold) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(stringResource(R.string.next_up).uppercase(), style = MaterialTheme.typography.labelSmall, color = GoldSoft, letterSpacing = 1.5.sp)
            Text(
                z.titleUr,
                style = TextStyle(fontFamily = Nastaliq, fontSize = 19.sp, lineHeight = 42.sp, textDirection = TextDirection.Rtl),
                color = Color.White,
                maxLines = 1,
            )
            Text(stringResource(R.string.left_today, fmt((c.target - t).coerceAtLeast(0))), style = MaterialTheme.typography.labelMedium, color = OnDeep)
        }
    }
}

@Composable
private fun AzkarRow(z: ZikrItem, c: Counts, today: Long, onClick: () -> Unit) {
    val p = LocalPalette.current
    val t = c.today(today)
    val frac by animateFloatAsState((t.toFloat() / c.target.coerceAtLeast(1)).coerceAtMost(1f), tween(900), label = "row")
    val complete = t >= c.target
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (complete) Brush.horizontalGradient(listOf(GoldSoft.copy(alpha = 0.35f), Paper)) else Brush.horizontalGradient(listOf(Paper, Paper)))
            .border(1.dp, Gold.copy(alpha = if (complete) 0.75f else 0.35f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("tile_${z.name}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArchBadge(if (complete) "✓" else fmt(t), complete)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                z.titleUr,
                style = TextStyle(fontFamily = Nastaliq, fontSize = 15.sp, lineHeight = 34.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Right),
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${fmt(t)} / ${fmt(c.target)}", style = MaterialTheme.typography.labelSmall, color = Gold)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(p.track)) {
                    Box(Modifier.fillMaxWidth(frac).height(4.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(GoldSoft, Gold))))
                }
            }
        }
    }
}

@Composable
private fun Week(all: Map<Long, Int>, today: Long, modifier: Modifier) {
    val p = LocalPalette.current
    val week = CountLog.lastDays(all, today)
    val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Row(
        modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Paper)
            .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEachIndexed { i, (day, n) ->
            val grow = remember { Animatable(0f) }
            LaunchedEffect(Unit) { grow.animateTo(1f, tween(800, delayMillis = 400 + 70 * i)) }
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Text(if (n > 0) fmt(n) else "", style = MaterialTheme.typography.labelSmall, color = Ink, maxLines = 1)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .fillMaxHeight(((n.toFloat() / max) * grow.value).coerceAtLeast(0.03f) * 0.8f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (day == today) Brush.verticalGradient(listOf(Color(0xFFFFF1C9), p.accent))
                            else Brush.verticalGradient(listOf(TileSky, TileBlue)),
                        ),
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
