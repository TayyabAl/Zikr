package com.tayyab.zikr

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.em
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.NumberFormat

fun fmt(n: Number): String = NumberFormat.getIntegerInstance().format(n)

@Composable
fun ZikrApp(state: ZikrState, vm: ZikrViewModel) {
    val p = LocalPalette.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var zikr by rememberSaveable { mutableIntStateOf(0) }
    val view = LocalView.current
    DisposableEffect(state.settings.keepScreenOn) {
        view.keepScreenOn = state.settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.background, p.backgroundEnd))),
    ) {
        BackgroundOrnament(p.accent, Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> HomePage(state, vm.today()) { z ->
                        zikr = z.ordinal
                        tab = 1
                    }
                    1 -> ZikrPage(state, vm, ZikrItem.entries[zikr]) { zikr = it.ordinal }
                    2 -> AnalysisPage(state, vm.today())
                    else -> SettingsPage(
                        state.settings, state, vm.today(),
                        onDuha = { r, start -> vm.setDuha(r, start) },
                        onTarget = { z, n -> vm.setTarget(z, n) },
                    ) { f -> vm.update(f) }
                }
            }
            BottomBar(tab) { tab = it }
        }
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        Triple(R.string.tab_home, Icons24.Home, "tab_home"),
        Triple(R.string.tab_zikr, Icons24.Bead, "tab_zikr"),
        Triple(R.string.tab_analysis, Icons24.Stats, "tab_analysis"),
        Triple(R.string.tab_settings, Icons24.Gear, "tab_settings"),
    )
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(31.dp))
                .background(Deep)
                .border(1.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(31.dp))
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, (label, icon, tag) ->
                val on = i == selected
                val name = stringResource(label)
                Box(
                    Modifier
                        .weight(if (on) 1.6f else 1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(if (on) Brush.horizontalGradient(listOf(GoldSoft, Gold.copy(alpha = 0.85f))) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
                        .clickable { onSelect(i) }
                        .semantics { contentDescription = name }
                        .testTag(tag),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = if (on) OnGold else OnDeep, modifier = Modifier.size(22.dp))
                        if (on) {
                            Spacer(Modifier.width(6.dp))
                            Text(name, style = MaterialTheme.typography.labelLarge, color = OnGold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

/** The whole Durood on one page (the text size adapts to the screen) with a small counter. */
@Composable
private fun ZikrPage(state: ZikrState, vm: ZikrViewModel, item: ZikrItem, onSelect: (ZikrItem) -> Unit) {
    val p = LocalPalette.current
    val s = state.settings
    val view = LocalView.current
    val counts = state.of(item)
    val today = counts.today(vm.today())
    val dayNo = vm.today()
    val duhaPos = Wazifa.position(today, state.duhaRound)
    val text: AnnotatedString = if (item == ZikrItem.DUHA) {
        duhaText(state.duhaRound, duhaPos.first, today >= counts.target, p.accent, p.accentSoft)
    } else {
        AnnotatedString(Azkar.arabic(item))
    }
    val short = text.length < 220
    var sparks by remember { mutableIntStateOf(0) }
    var celebrate by remember { mutableStateOf(false) }
    LaunchedEffect(celebrate) {
        if (celebrate) {
            kotlinx.coroutines.delay(2_600)
            celebrate = false
        }
    }
    val shimmerT = androidx.compose.animation.core.rememberInfiniteTransition(label = "shimmer")
    val sh by shimmerT.animateFloat(
        0f, 1f,
        androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(3_200, easing = androidx.compose.animation.core.LinearEasing)),
        label = "sh",
    )
    val shimmer = Brush.linearGradient(
        listOf(p.accent.copy(alpha = 0.25f), p.accentSoft, Color(0xFFFFF1C9), p.accentSoft, p.accent.copy(alpha = 0.25f)),
        start = androidx.compose.ui.geometry.Offset(1400f * sh - 700f, 0f),
        end = androidx.compose.ui.geometry.Offset(1400f * sh, 900f),
    )
    val onTap: () -> Unit = {
        if (s.haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (CountLog.isMilestone(today, today + 1, counts.target)) {
            sparks++
            if (s.haptics) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        if (today + 1 == counts.target) celebrate = true
        vm.tap(item)
    }
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 14.dp),
    ) {
        ZikrSelector(item, onSelect)
        val tapNow = androidx.compose.runtime.rememberUpdatedState(onTap)
        // The manuscript page: gold double frame, an illuminated heading and the full text.
        val frame = RoundedCornerShape(10.dp)
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(frame)
                .background(Paper)
                .border(2.dp, Gold, frame)
                .padding(5.dp)
                .border(1.dp, FrameLine, RoundedCornerShape(6.dp))
                .background(Brush.verticalGradient(listOf(Paper, PaperDeep)), RoundedCornerShape(6.dp))
                .then(
                    if (item.long) Modifier
                    // A plain tap gesture (not clickable) so the page's text keeps its own semantics.
                    else Modifier.pointerInput(item) { detectTapGestures { tapNow.value() } },
                )
                .testTag("page"),
        ) {
            Unwan(item)
            Box(Modifier.padding(horizontal = 12.dp)) { ItemInfo(item, state, dayNo, today, duhaPos) }
            if (item.long) {
                LongReader(item, counts, s.font, s.readMode, Modifier.weight(1f).fillMaxWidth())
            } else {
                BoxWithConstraints(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    val measurer = rememberTextMeasurer()
                    val family = arabicFamily(s.font)
                    val widthPx = constraints.maxWidth
                    val heightPx = constraints.maxHeight
                    val style = remember(widthPx, heightPx, s.font, text, short) {
                        fun styleOf(size: Float) = TextStyle(
                            fontFamily = family,
                            fontWeight = FontWeight.Bold,
                            fontSize = size.sp,
                            lineHeight = (size * 1.85f).sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = if (short) TextAlign.Center else TextAlign.Justify,
                        )
                        var lo = 12f
                        var hi = if (short) 38f else 44f
                        repeat(12) {
                            val mid = (lo + hi) / 2
                            val h = measurer.measure(text, styleOf(mid), constraints = Constraints(maxWidth = widthPx)).size.height
                            if (h <= heightPx) lo = mid else hi = mid
                        }
                        styleOf(lo)
                    }
                    Text(text, style = style, color = Ink, modifier = Modifier.fillMaxWidth().align(Alignment.Center).testTag("zikr_text"))
                }
            }
            if (!item.long) GoldDivider(Modifier.fillMaxWidth().height(12.dp).padding(bottom = 2.dp))
            Spacer(Modifier.height(6.dp))
        }
        CounterRow(counts, today, sparks, onTap, onUndo = { vm.undo(item) }, onReset = { vm.resetSession(item) })
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = celebrate,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.7f),
        exit = androidx.compose.animation.fadeOut(),
        modifier = Modifier.align(Alignment.Center),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Sparks(sparks + 1000, p.accent, Modifier.size(340.dp))
            Column(
                Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(Deep2, Deep)))
                    .border(1.5.dp, p.accentSoft, RoundedCornerShape(28.dp))
                    .padding(horizontal = 28.dp, vertical = 20.dp)
                    .testTag("celebrate"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("ماشاءاللہ", style = TextStyle(fontFamily = Nastaliq, fontSize = 30.sp, lineHeight = 64.sp, color = p.accentSoft))
                Text(stringResource(R.string.target_done), style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(item.titleUr, style = TextStyle(fontFamily = Nastaliq, fontSize = 15.sp, lineHeight = 34.sp, color = OnDeep))
            }
        }
    }
    }
}

@Composable
private fun CounterRow(state: Counts, today: Int, sparks: Int, onTap: () -> Unit, onUndo: () -> Unit, onReset: () -> Unit) {
    val target = state.target
    val progress by animateFloatAsState((today.toFloat() / target.coerceAtLeast(1)).coerceAtMost(1f), tween(500), label = "p")
    val pulse = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val tapLabel = stringResource(R.string.tap_to_count)
    val light = OnDeep
    val enabledTint = if (state.session > 0) light else light.copy(alpha = 0.3f)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Deep2, Deep)))
            .border(1.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .padding(start = 2.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            IconButton(onClick = onUndo, enabled = state.session > 0, modifier = Modifier.size(40.dp).testTag("undo")) {
                Icon(Icons24.Undo, stringResource(R.string.undo), tint = enabledTint, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onReset, enabled = state.session > 0, modifier = Modifier.size(40.dp).testTag("reset")) {
                Icon(Icons24.Reset, stringResource(R.string.reset), tint = enabledTint, modifier = Modifier.size(20.dp))
            }
        }
        Column(Modifier.weight(1f).padding(horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Tasbeeh beads fill up with today's progress.
            Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                val n = 15
                val gap = size.width / n
                val lit = (progress * n).toInt()
                for (i in 0 until n) {
                    val c = androidx.compose.ui.geometry.Offset(gap * (n - 1 - i) + gap / 2, size.height / 2)
                    val now = i == lit && progress < 1f
                    val r = if (now) 6.5.dp.toPx() else 4.6.dp.toPx()
                    drawCircle(
                        when {
                            i < lit -> Gold
                            now -> GoldSoft
                            else -> Color.White.copy(alpha = 0.18f)
                        },
                        r, c,
                    )
                    if (i < lit) drawCircle(Color.White.copy(alpha = 0.35f), r * 0.35f, c.copy(x = c.x - r * 0.3f, y = c.y - r * 0.3f))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    fmt(state.session),
                    style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 40.sp),
                    color = GoldSoft,
                    modifier = Modifier.testTag("session"),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.today_of, fmt(today), fmt(target)), style = MaterialTheme.typography.labelMedium, color = light, maxLines = 1, softWrap = false)
            }
        }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(78.dp)) {
            val breath = Breathing()
            Canvas(Modifier.size(78.dp)) {
                drawCircle(GoldSoft.copy(alpha = 0.10f + 0.22f * breath), radius = size.minDimension / 2 * (0.9f + 0.1f * breath))
            }
            Sparks(sparks, GoldSoft, Modifier.size(150.dp))
            Box(
                Modifier
                    .size(68.dp)
                    .graphicsLayer {
                        scaleX = pulse.value
                        scaleY = pulse.value
                    }
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFFFF3CF), GoldSoft, Gold)))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onTap()
                        scope.launch {
                            pulse.snapTo(0.88f)
                            pulse.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 650f))
                        }
                    }
                    .semantics { contentDescription = tapLabel }
                    .testTag("tap"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                    val st = 3.5.dp.toPx()
                    drawArc(OnGold.copy(alpha = 0.15f), 0f, 360f, false, style = Stroke(st))
                    drawArc(OnGold, -90f, 360f * progress, false, style = Stroke(st, cap = StrokeCap.Round))
                }
                Text("+", fontSize = 30.sp, fontWeight = FontWeight.Light, color = OnGold)
            }
        }
    }
}

/** Illuminated heading: a tiled band with gold stars, a paper cartouche with the title and an info button. */
@Composable
private fun Unwan(item: ZikrItem) {
    var show by remember(item) { mutableStateOf(false) }
    val tag = when (item) {
        ZikrItem.DUHA -> "duha_how"
        ZikrItem.YASEEN_MUBEEN -> "mubeen_how"
        else -> "info"
    }
    Box(Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 6.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val r = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
            drawRoundRect(TileSky, cornerRadius = r)
            val cell = 15.dp.toPx()
            var x = cell / 2
            while (x < size.width) {
                drawPath(star4(androidx.compose.ui.geometry.Offset(x, size.height * 0.28f), cell * 0.32f), Gold.copy(alpha = 0.5f))
                drawPath(star4(androidx.compose.ui.geometry.Offset(x + cell / 2, size.height * 0.72f), cell * 0.32f), Gold.copy(alpha = 0.5f))
                x += cell
            }
            drawRoundRect(Gold, cornerRadius = r, style = Stroke(1.4.dp.toPx()))
            val cw = size.width * 0.62f
            val ch = size.height - 10.dp.toPx()
            val tl = androidx.compose.ui.geometry.Offset((size.width - cw) / 2, 5.dp.toPx())
            drawRoundRect(Paper, topLeft = tl, size = androidx.compose.ui.geometry.Size(cw, ch), cornerRadius = androidx.compose.ui.geometry.CornerRadius(ch / 2))
            drawRoundRect(Gold, topLeft = tl, size = androidx.compose.ui.geometry.Size(cw, ch), cornerRadius = androidx.compose.ui.geometry.CornerRadius(ch / 2), style = Stroke(1.dp.toPx()))
        }
        Text(
            item.titleUr,
            style = TextStyle(fontFamily = arabicFamily(ArabicFont.NASKH), fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 22.sp, textDirection = TextDirection.Rtl),
            color = Ink,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(0.56f),
            textAlign = TextAlign.Center,
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 5.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(GoldSoft, Gold)))
                .clickable { show = true }
                .semantics { contentDescription = "Info" }
                .testTag(tag),
            contentAlignment = Alignment.Center,
        ) {
            Text("i", style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontWeight = FontWeight.Bold, fontSize = 18.sp), color = OnGold)
        }
    }
    if (show) InfoDialog(item) { show = false }
}

/** Purpose, source and (for the two wazaif) the full method, shown only when asked for. */
@Composable
private fun InfoDialog(item: ZikrItem, onClose: () -> Unit) {
    val body = when (item) {
        ZikrItem.DUHA -> stringResource(R.string.duha_how_body)
        ZikrItem.YASEEN_MUBEEN -> stringResource(R.string.mubeen_how_body)
        else -> listOf(item.purposeUr, item.source).filter { it.isNotBlank() }.joinToString("\n\n")
    }
    val title = when (item) {
        ZikrItem.DUHA -> stringResource(R.string.duha_how_title)
        ZikrItem.YASEEN_MUBEEN -> stringResource(R.string.mubeen_how_title)
        else -> item.titleUr
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onClose,
        containerColor = Paper,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.size(22.dp)) { drawPath(khatam(center, size.minDimension / 2), Gold) }
                Spacer(Modifier.height(6.dp))
                Text(title, style = TextStyle(fontFamily = Nastaliq, fontSize = 18.sp, lineHeight = 40.sp, textDirection = TextDirection.Rtl), color = Ink, textAlign = TextAlign.Center)
            }
        },
        text = {
            Text(
                body,
                style = TextStyle(fontFamily = Nastaliq, fontSize = 15.sp, lineHeight = 36.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Right),
                color = Ink,
                modifier = Modifier.fillMaxWidth().verticalScroll(androidx.compose.foundation.rememberScrollState()),
            )
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onClose) { Text(stringResource(R.string.ok), color = Gold) } },
    )
}

@Composable
private fun ZikrSelector(item: ZikrItem, onSelect: (ZikrItem) -> Unit) {
    val p = LocalPalette.current
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(item) { listState.animateScrollToItem(item.ordinal) }
    androidx.compose.foundation.lazy.LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp).testTag("selector"),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        reverseLayout = true,
    ) {
        items(ZikrItem.entries.size) { i ->
            val z = ZikrItem.entries[i]
            val on = z == item
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(if (on) Deep else p.card)
                    .border(1.dp, Gold.copy(alpha = if (on) 0.9f else 0.45f), CircleShape)
                    .clickable { onSelect(z) }
                    .padding(horizontal = 14.dp)
                    .testTag("select_${z.name}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    z.titleUr,
                    style = TextStyle(fontFamily = Nastaliq, fontSize = 14.sp, lineHeight = 34.sp, textDirection = TextDirection.Rtl),
                    color = if (on) GoldSoft else p.text,
                    maxLines = 1,
                )
            }
        }
    }
}

fun zikrTitleUr(z: ZikrItem) = z.titleUr
fun zikrTitleEn(z: ZikrItem) = z.titleEn

/** Ad-Duha with a gold «يا كريم ×n» marker after every kaaf word; the marker in progress is highlighted. */
fun duhaText(round: Int, currentKaaf: Int, done: Boolean, accent: Color, soft: Color): AnnotatedString {
    val reps = Wazifa.repsFor(round)
    val digits = java.text.NumberFormat.getInstance(java.util.Locale.forLanguageTag("ar-EG"))
    return buildAnnotatedString {
        var kaaf = 0
        Duha.VERSES.forEachIndexed { vi, verse ->
            verse.split(' ').forEach { word ->
                append(word)
                append(' ')
                if (word.contains(Duha.KAAF)) {
                    kaaf++
                    val now = !done && kaaf == currentKaaf
                    withStyle(
                        SpanStyle(
                            color = if (now) OnGold else accent,
                            background = if (now) soft else Color.Transparent,
                            fontSize = 0.62.em,
                            fontWeight = FontWeight.Bold,
                        ),
                    ) { append("\u00A0" + Duha.YA_KAREEM + "\u00A0(" + digits.format(reps.toLong()) + ")\u00A0") }
                    append(' ')
                }
            }
            withStyle(SpanStyle(color = accent)) { append("\uFD3F" + digits.format((vi + 1).toLong()) + "\uFD3E ") }
        }
    }
}

/** One compact status line (only the Ad-Duha wazifa needs one on the page). */
@Composable
private fun ItemInfo(item: ZikrItem, state: ZikrState, dayNo: Long, today: Int, pos: Pair<Int, Int>) {
    val p = LocalPalette.current
    if (item != ZikrItem.DUHA) return
    val day = Wazifa.dayOf(state.duhaStart, dayNo)
    val reps = Wazifa.repsFor(state.duhaRound)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(GoldSoft.copy(alpha = 0.28f))
            .border(0.8.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.duha_round_day, state.duhaRound, reps, if (day > 0) "$day/9" else "—"),
            style = MaterialTheme.typography.labelSmall,
            color = p.muted,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Text(
            if (today >= Wazifa.dailyTarget(state.duhaRound)) stringResource(R.string.duha_done_today)
            else stringResource(R.string.duha_position, pos.first, pos.second, reps),
            style = MaterialTheme.typography.labelMedium,
            color = Ink,
            maxLines = 1,
            modifier = Modifier.testTag("duha_position"),
        )
    }
}

private fun verseText(
    verse: String, n: Int, mubeen: Boolean, stopVerse: Int?, accent: Color, soft: Color,
    digits: java.text.NumberFormat,
): AnnotatedString = buildAnnotatedString {
    verse.split(' ').forEach { w ->
        val isMubeen = mubeen && n in Surahs.MUBEEN_VERSES && w.replace(Regex("[\\u064B-\\u065F\\u0670]"), "").contains("مبين")
        if (isMubeen) {
            withStyle(SpanStyle(color = OnGold, background = if (n == stopVerse) soft else soft.copy(alpha = 0.35f))) { append(w) }
        } else {
            append(w)
        }
        append(' ')
    }
    withStyle(SpanStyle(color = accent)) { append("\uFD3F" + digits.format(n.toLong()) + "\uFD3E") }
}

/**
 * Long surahs: page by page like a book (Flip) or one scroll. For Ya-Sin 7 Mubeen the stop verse of the
 * current pass is lit, later verses are dimmed, and the reader goes back to the start after each tap.
 */
@Composable
private fun LongReader(item: ZikrItem, counts: Counts, font: ArabicFont, mode: ReadMode, modifier: Modifier) {
    val p = LocalPalette.current
    val verses = Azkar.verses(item)
    val mubeen = item == ZikrItem.YASEEN_MUBEEN
    val pass = counts.session.coerceIn(0, 7)
    val stopVerse = if (mubeen && pass < 7) Surahs.MUBEEN_VERSES[pass] else null
    val digits = remember { java.text.NumberFormat.getInstance(java.util.Locale.forLanguageTag("ar-EG")) }
    val family = arabicFamily(font)
    val style = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 42.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Justify)
    Column(modifier) {
        if (mubeen) {
            Text(
                if (stopVerse != null) stringResource(R.string.mubeen_chip, pass + 1, stopVerse) else stringResource(R.string.mubeen_finish),
                style = MaterialTheme.typography.labelMedium,
                color = Ink,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GoldSoft.copy(alpha = 0.35f))
                    .border(0.8.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("mubeen_status"),
            )
        }
        if (mode == ReadMode.SCROLL) {
            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
            LaunchedEffect(counts.session) { if (mubeen) listState.animateScrollToItem(0) }
            androidx.compose.foundation.lazy.LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).testTag("long_reader"),
            ) {
                items(verses.size) { i ->
                    val n = i + 1
                    val dim = stopVerse != null && n > stopVerse
                    Text(
                        verseText(verses[i], n, mubeen, stopVerse, p.accent, p.accentSoft, digits),
                        style = style,
                        color = Ink.copy(alpha = if (dim) 0.3f else 1f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    )
                    if (n == stopVerse) StopBanner(pass)
                }
            }
        } else {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).testTag("long_reader")) {
                val measurer = rememberTextMeasurer()
                val density = androidx.compose.ui.platform.LocalDensity.current
                val widthPx = constraints.maxWidth
                val footer = with(density) { 30.dp.toPx() }
                val gap = with(density) { 6.dp.toPx() }
                val pageH = constraints.maxHeight - footer
                // Split the verses into pages that fit the frame exactly.
                val pages = remember(widthPx, pageH, item, font) {
                    val out = mutableListOf<IntRange>()
                    var start = 0
                    var used = 0f
                    verses.indices.forEach { i ->
                        val h = measurer.measure(verseText(verses[i], i + 1, false, null, p.accent, p.accentSoft, digits), style, constraints = Constraints(maxWidth = widthPx)).size.height + gap
                        if (used + h > pageH * 0.97f && i > start) {
                            out += start until i
                            start = i
                            used = 0f
                        }
                        used += h
                    }
                    out += start until verses.size
                    out
                }
                val pager = androidx.compose.foundation.pager.rememberPagerState { pages.size }
                LaunchedEffect(counts.session) { if (mubeen && pager.currentPage != 0) pager.animateScrollToPage(0) }
                Column(Modifier.fillMaxSize()) {
                    androidx.compose.foundation.pager.HorizontalPager(
                        state = pager,
                        reverseLayout = true,
                        beyondViewportPageCount = 1,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) { pg ->
                        Column(
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    // Pages turn like a book around the spine.
                                    val off = (pager.currentPage - pg) + pager.currentPageOffsetFraction
                                    cameraDistance = 16f * density.density
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(if (off > 0) 0f else 1f, 0.5f)
                                    rotationY = (off * 70f).coerceIn(-90f, 90f)
                                    alpha = 1f - kotlin.math.abs(off).coerceAtMost(1f) * 0.5f
                                },
                            verticalArrangement = Arrangement.Center,
                        ) {
                            pages.getOrNull(pg)?.forEach { i ->
                                val n = i + 1
                                val dim = stopVerse != null && n > stopVerse
                                Text(
                                    verseText(verses[i], n, mubeen, stopVerse, p.accent, p.accentSoft, digits),
                                    style = style,
                                    color = Ink.copy(alpha = if (dim) 0.3f else 1f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .then(if (n == stopVerse) Modifier.clip(RoundedCornerShape(10.dp)).background(GoldSoft.copy(alpha = 0.25f)) else Modifier),
                                )
                            }
                        }
                    }
                    PageIndicator(pager.currentPage, pages.size, digits)
                }
            }
        }
    }
}

@Composable
private fun StopBanner(pass: Int) {
    Text(
        stringResource(R.string.mubeen_stop, pass + 1),
        style = TextStyle(fontFamily = Nastaliq, fontSize = 14.sp, lineHeight = 32.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Center),
        color = OnGold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(GoldSoft)
            .padding(8.dp),
    )
}

/** «٢ / ٩» between two small gold stars, with a dot for each page. */
@Composable
private fun PageIndicator(page: Int, count: Int, digits: java.text.NumberFormat) {
    Row(
        Modifier.fillMaxWidth().height(30.dp).testTag("page_indicator"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(9.dp)) { drawPath(khatam(center, size.minDimension / 2), Gold) }
        Text(
            "  " + digits.format((page + 1).toLong()) + " / " + digits.format(count.toLong()) + "  ",
            style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontWeight = FontWeight.Bold, fontSize = 15.sp),
            color = Gold,
        )
        Canvas(Modifier.size(9.dp)) { drawPath(khatam(center, size.minDimension / 2), Gold) }
        if (count in 2..20) {
            Spacer(Modifier.width(10.dp))
            Canvas(Modifier.width((count * 9).dp).height(6.dp)) {
                val g = size.width / count
                for (k in 0 until count) {
                    // Page one sits on the right, like a mushaf.
                    val x = size.width - (k * g + g / 2)
                    drawCircle(if (k == page) Gold else Gold.copy(alpha = 0.25f), if (k == page) 3.dp.toPx() else 2.dp.toPx(), androidx.compose.ui.geometry.Offset(x, size.height / 2))
                }
            }
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = LocalPalette.current.muted,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
fun Divider() = HorizontalDivider(color = LocalPalette.current.track)
