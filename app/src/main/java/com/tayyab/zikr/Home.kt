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

private val Navy = Color(0xFF0E2A47)
private val SkyA = Color(0xFF2B6CB0)
private val SkyB = Color(0xFF0E3A66)
private val SkyC = Color(0xFF1C5D99)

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

/** Home: an animated sky hero with today's progress, the next zikr to do, all azkar and the week. */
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
            .statusBarsPadding()
            .padding(bottom = 18.dp)
            .testTag("home"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Greeting
        Row(Modifier.padding(start = 18.dp, end = 18.dp, top = 10.dp).rise(0), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    LocalDate.ofEpochDay(today).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                    style = MaterialTheme.typography.labelMedium,
                    color = p.muted,
                )
                Text(stringResource(R.string.greeting), style = MaterialTheme.typography.headlineSmall, color = p.text)
                Text(stringResource(greetingPart()), style = MaterialTheme.typography.bodyMedium, color = p.accent)
            }
            Text(
                "ذِکر",
                style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontWeight = FontWeight.Bold, fontSize = 40.sp, color = p.accent),
            )
        }

        Hero(todayAll, targetAll, streak, done, Modifier.padding(horizontal = 16.dp).rise(1))

        if (next != null) {
            NextUp(next, state.of(next), today, Modifier.padding(horizontal = 16.dp).rise(2)) { onOpen(next) }
        }

        Text(
            stringResource(R.string.your_azkar).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = p.muted,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 18.dp).rise(3),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.rise(4).testTag("azkar_carousel"),
        ) {
            items(ZikrItem.entries.size) { i ->
                val z = ZikrItem.entries[i]
                AzkarTile(z, state.of(z), today) { onOpen(z) }
            }
        }

        Text(
            stringResource(R.string.last_7_days).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = p.muted,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 18.dp).rise(5),
        )
        Week(all, today, Modifier.padding(horizontal = 16.dp).rise(6))
        Text(
            stringResource(R.string.credit),
            style = MaterialTheme.typography.labelSmall,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Hero(todayAll: Int, targetAll: Int, streak: Int, done: Int, modifier: Modifier) {
    val p = LocalPalette.current
    val t = rememberInfiniteTransition(label = "sky")
    val shift by t.animateFloat(0f, 1f, infiniteRepeatable(tween(9_000), RepeatMode.Reverse), label = "shift")
    val angle by t.animateFloat(0f, 360f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "angle")
    val glow by t.animateFloat(0.2f, 0.45f, infiniteRepeatable(tween(2_400), RepeatMode.Reverse), label = "glow")
    val ring by animateFloatAsState((todayAll.toFloat() / targetAll.coerceAtLeast(1)).coerceAtMost(1f), tween(1_200), label = "ring")
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(SkyA, SkyC, SkyB),
                    start = Offset(0f, 600f * shift),
                    end = Offset(900f, 600f * (1 - shift)),
                ),
            )
            .border(1.2.dp, Brush.linearGradient(listOf(p.accentSoft, p.accent.copy(alpha = 0.3f), p.accentSoft)), RoundedCornerShape(30.dp))
            .testTag("hero"),
    ) {
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width * 0.86f, size.height * 0.5f)
            drawCircle(p.accentSoft.copy(alpha = glow * 0.35f), radius = size.height * 0.62f, center = c)
            rotate(angle, c) { drawPath(khatam(c, size.height * 0.78f), p.accentSoft.copy(alpha = 0.16f), style = Stroke(1.5.dp.toPx())) }
            rotate(-angle * 1.4f, c) { drawPath(khatam(c, size.height * 0.56f), p.accentSoft.copy(alpha = 0.22f), style = Stroke(1.dp.toPx())) }
            // A few stars in the sky.
            listOf(0.08f to 0.2f, 0.22f to 0.78f, 0.42f to 0.12f, 0.55f to 0.86f, 0.3f to 0.46f).forEachIndexed { i, (x, y) ->
                drawPath(khatam(Offset(size.width * x, size.height * y), (2.5f + i % 2).dp.toPx()), Color.White.copy(alpha = 0.25f + glow * 0.5f))
            }
        }
        Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.today).uppercase(), style = MaterialTheme.typography.labelMedium, color = Color(0xFFBFD7EE), letterSpacing = 2.sp)
                Text(fmt(todayAll), style = MaterialTheme.typography.displayMedium, color = Color.White)
                Text(stringResource(R.string.of_target, fmt(targetAll)), style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBFD7EE))
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Badge(pluralStringResource(R.plurals.streak_days, streak, streak))
                    Badge(stringResource(R.string.done_count, done, ZikrItem.entries.size))
                }
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(108.dp)) {
                Canvas(Modifier.size(108.dp)) {
                    val st = 11.dp.toPx()
                    val box = Size(size.width - st, size.height - st)
                    val tl = Offset(st / 2, st / 2)
                    drawArc(Color.White.copy(alpha = 0.14f), 0f, 360f, false, topLeft = tl, size = box, style = Stroke(st))
                    drawArc(
                        Brush.sweepGradient(listOf(p.accentSoft, p.accent, Color(0xFFFFF1C9), p.accentSoft)),
                        -90f, 360f * ring, false, topLeft = tl, size = box, style = Stroke(st, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(ring * 100).toInt()}%", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text(stringResource(R.string.of_day), style = MaterialTheme.typography.labelSmall, color = Color(0xFFBFD7EE))
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = Navy,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFF1C9), Color(0xFFF1D58C))))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun NextUp(z: ZikrItem, c: Counts, today: Long, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val t = c.today(today)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFF8E6), Color.White)))
            .border(1.dp, p.accent.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("next_up"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.next_up).uppercase(), style = MaterialTheme.typography.labelSmall, color = p.accent, letterSpacing = 1.5.sp)
            Text(
                z.titleUr,
                style = TextStyle(fontFamily = Nastaliq, fontSize = 20.sp, lineHeight = 44.sp, textDirection = TextDirection.Rtl),
                color = Navy,
            )
            Text(stringResource(R.string.left_today, fmt((c.target - t).coerceAtLeast(0))), style = MaterialTheme.typography.bodyMedium, color = p.muted)
        }
        Box(
            Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(p.accentSoft, p.accent))),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons24.Right, stringResource(R.string.open), tint = Navy) }
    }
}

@Composable
private fun AzkarTile(z: ZikrItem, c: Counts, today: Long, onClick: () -> Unit) {
    val p = LocalPalette.current
    val t = c.today(today)
    val frac by animateFloatAsState((t.toFloat() / c.target.coerceAtLeast(1)).coerceAtMost(1f), tween(900), label = "tile")
    val complete = t >= c.target
    Column(
        Modifier
            .width(152.dp)
            .height(178.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (complete) Brush.verticalGradient(listOf(Color(0xFFFFF4D6), Color(0xFFF1D58C)))
                else Brush.verticalGradient(listOf(Color.White, Color(0xFFE8F2FB))),
            )
            .border(1.dp, p.accent.copy(alpha = if (complete) 0.7f else 0.3f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("tile_${z.name}"),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
            Canvas(Modifier.size(52.dp)) {
                val st = 5.dp.toPx()
                val box = Size(size.width - st, size.height - st)
                val tl = Offset(st / 2, st / 2)
                drawArc(p.track, 0f, 360f, false, topLeft = tl, size = box, style = Stroke(st))
                drawArc(p.accent, -90f, 360f * frac, false, topLeft = tl, size = box, style = Stroke(st, cap = StrokeCap.Round))
            }
            Text(if (complete) "✓" else "${(frac * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Navy)
        }
        Text(
            z.titleUr,
            style = TextStyle(fontFamily = Nastaliq, fontSize = 15.sp, lineHeight = 34.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Right),
            color = Navy,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("${fmt(t)} / ${fmt(c.target)}", style = MaterialTheme.typography.labelLarge, color = p.accent)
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
            .background(Color.White)
            .border(1.dp, p.accent.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEachIndexed { i, (day, n) ->
            val grow = remember { Animatable(0f) }
            LaunchedEffect(Unit) { grow.animateTo(1f, tween(800, delayMillis = 400 + 70 * i)) }
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Text(if (n > 0) fmt(n) else "", style = MaterialTheme.typography.labelSmall, color = Navy, maxLines = 1)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .fillMaxHeight(((n.toFloat() / max) * grow.value).coerceAtLeast(0.03f) * 0.8f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (day == today) Brush.verticalGradient(listOf(Color(0xFFFFF1C9), p.accent))
                            else Brush.verticalGradient(listOf(Color(0xFF9CC4E8), SkyC)),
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
