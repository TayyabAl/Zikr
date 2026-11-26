package com.tayyab.zikr

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.NumberFormat

@Composable
fun ZikrApp(state: ZikrState, vm: ZikrViewModel) {
    val p = LocalPalette.current
    val s = state.settings
    val today = state.today(vm.today())
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    var focus by rememberSaveable { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var sparks by remember { mutableIntStateOf(0) }
    val view = LocalView.current

    androidx.activity.compose.BackHandler(enabled = focus) { focus = false }

    DisposableEffect(s.keepScreenOn) {
        view.keepScreenOn = s.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    val onTap: () -> Unit = {
        val before = today
        if (s.haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (CountLog.isMilestone(before, before + 1, s.target)) {
            sparks++
            if (s.haptics) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        vm.tap()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.background, p.backgroundEnd))),
    ) {
        BackgroundOrnament(p.accent, Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            TopBar(onStats = { sheet = "stats" }, onSettings = { sheet = "settings" })
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
            ) {
                DuroodCard(s)
                Spacer(Modifier.height(16.dp))
            }
            CounterPanel(
                state = state,
                today = today,
                sparks = sparks,
                onTap = onTap,
                onUndo = { vm.undo() },
                onReset = { confirmReset = true },
                onFocus = { focus = true },
            )
        }
        AnimatedVisibility(focus, enter = fadeIn() + scaleIn(initialScale = 0.96f), exit = fadeOut() + scaleOut(targetScale = 0.96f)) {
            FocusMode(state, today, sparks, onTap, onClose = { focus = false })
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.reset_title)) },
            text = { Text(stringResource(R.string.reset_body)) },
            confirmButton = { TextButton(onClick = { vm.resetSession(); confirmReset = false }) { Text(stringResource(R.string.reset)) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    when (sheet) {
        "settings" -> SettingsSheet(s, onChange = { f -> vm.update(f) }, onDismiss = { sheet = null })
        "stats" -> StatsSheet(state, vm.today(), onDismiss = { sheet = null })
    }
}

@Composable
private fun TopBar(onStats: () -> Unit, onSettings: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "ذِکر",
            style = TextStyle(fontFamily = arabicFamily(ArabicFont.AMIRI_QURAN), fontSize = 34.sp, color = p.accent),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("ZIKR", style = MaterialTheme.typography.titleMedium, color = p.text, letterSpacing = 4.sp)
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
        IconButton(onClick = onStats, modifier = Modifier.testTag("open_stats")) { Icon(Icons24.Stats, stringResource(R.string.stats), tint = p.accent) }
        IconButton(onClick = onSettings, modifier = Modifier.testTag("open_settings")) { Icon(Icons24.Palette, stringResource(R.string.settings), tint = p.accent) }
    }
}

@Composable
private fun DuroodCard(s: Settings) {
    val p = LocalPalette.current
    val arabic = TextStyle(
        fontFamily = arabicFamily(s.font),
        fontSize = (26 * s.arabicScale).sp,
        lineHeight = (54 * s.arabicScale).sp,
        textDirection = TextDirection.Rtl,
        textAlign = TextAlign.Center,
        color = p.text,
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(p.card.copy(alpha = if (p.dark) 0.78f else 0.92f))
            .border(1.dp, p.accent.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            .padding(6.dp)
            .border(0.6.dp, p.accent.copy(alpha = 0.22f), RoundedCornerShape(23.dp))
            .padding(horizontal = 18.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(Durood.TITLE_UR, style = TextStyle(fontFamily = Nastaliq, fontSize = 20.sp, lineHeight = 44.sp, color = p.accent))
        Text(Durood.TITLE_EN.uppercase(), style = MaterialTheme.typography.labelMedium, color = p.muted, letterSpacing = 2.sp)
        Ornament()
        Text(Durood.ARABIC, style = arabic, modifier = Modifier.fillMaxWidth().testTag("durood_text"))
        if (s.showRoman) {
            Ornament()
            Text(Durood.ROMAN, style = MaterialTheme.typography.bodyMedium.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), color = p.muted, textAlign = TextAlign.Center)
        }
        if (s.showUrdu) {
            Ornament()
            Text(
                Durood.URDU,
                style = TextStyle(fontFamily = Nastaliq, fontSize = 17.sp, lineHeight = 42.sp, textDirection = TextDirection.Rtl, textAlign = TextAlign.Center),
                color = p.text.copy(alpha = 0.86f),
            )
        }
        if (s.showEnglish) {
            Ornament()
            Text(Durood.ENGLISH, style = MaterialTheme.typography.bodyMedium, color = p.text.copy(alpha = 0.86f), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Ornament() {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(48.dp).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, p.accent.copy(alpha = 0.6f)))))
        Canvas(Modifier.size(14.dp).padding(horizontal = 2.dp)) { drawPath(khatam(center, size.minDimension / 2), p.accent) }
        Box(Modifier.width(48.dp).height(1.dp).background(Brush.horizontalGradient(listOf(p.accent.copy(alpha = 0.6f), Color.Transparent))))
    }
}

private fun fmt(n: Number): String = NumberFormat.getIntegerInstance().format(n)

/** The big tap button: progress ring, breathing glow, ripple waves and a spring on each tap. */
@Composable
fun TapButton(diameter: Int, today: Int, target: Int, sparks: Int, onTap: () -> Unit, label: String? = null) {
    val p = LocalPalette.current
    val progress by animateFloatAsState((today.toFloat() / target.coerceAtLeast(1)).coerceAtMost(1f), tween(500), label = "ring")
    val breath = Breathing()
    val scale = remember { Animatable(1f) }
    val waves = remember { mutableStateListOf<Animatable<Float, AnimationVector1D>>() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val tapLabel = stringResource(R.string.tap_to_count)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size((diameter * 1.35f).dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2
            drawCircle(p.accent.copy(alpha = 0.10f + 0.10f * breath), radius = r * (0.78f + 0.04f * breath))
            waves.forEach { w ->
                val v = w.value
                drawCircle(p.accent.copy(alpha = (1f - v) * 0.45f), radius = r * (0.72f + 0.28f * v), style = Stroke(2.dp.toPx()))
            }
        }
        Sparks(sparks, p.accent, Modifier.fillMaxSize())
        Box(
            Modifier
                .size(diameter.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(p.accentSoft, p.accent)))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    onTap()
                    scope.launch {
                        scale.snapTo(0.9f)
                        scale.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 650f))
                    }
                    val w = Animatable(0f)
                    waves.add(w)
                    scope.launch {
                        w.animateTo(1f, tween(700))
                        waves.remove(w)
                    }
                }
                .semantics { contentDescription = tapLabel }
                .testTag("tap"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize().padding(7.dp)) {
                val st = 5.dp.toPx()
                drawArc(p.onAccent.copy(alpha = 0.18f), 0f, 360f, false, style = Stroke(st))
                drawArc(p.onAccent, -90f, 360f * progress, false, style = Stroke(st, cap = StrokeCap.Round), topLeft = Offset.Zero, size = Size(size.width, size.height))
            }
            Canvas(Modifier.size((diameter * 0.42f).dp)) { drawPath(khatam(center, size.minDimension / 2), p.onAccent.copy(alpha = 0.12f)) }
            Text(label ?: "+", fontSize = (diameter * if (label == null) 0.34f else 0.24f).sp, maxLines = 1, fontWeight = FontWeight.Light, color = p.onAccent)
        }
    }
}

@Composable
private fun CounterPanel(
    state: ZikrState,
    today: Int,
    sparks: Int,
    onTap: () -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onFocus: () -> Unit,
) {
    val p = LocalPalette.current
    val target = state.settings.target
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state.session) {
        if (state.session > 0) {
            pulse.snapTo(1.12f)
            pulse.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 500f))
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(p.card.copy(alpha = 0.96f))
            .border(1.dp, p.accent.copy(alpha = 0.25f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.this_sitting).uppercase(), style = MaterialTheme.typography.labelSmall, color = p.muted, letterSpacing = 1.5.sp)
                Text(
                    fmt(state.session),
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Light,
                    color = p.text,
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = pulse.value
                            scaleY = pulse.value
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                        }
                        .testTag("session"),
                )
                Text(stringResource(R.string.today_of, fmt(today), fmt(target)), style = MaterialTheme.typography.titleSmall, color = p.accent, modifier = Modifier.testTag("today"))
                Text(stringResource(R.string.total_count, fmt(state.total)), style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            TapButton(118, today, target, sparks, onTap)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Action(Icons24.Undo, stringResource(R.string.undo), enabled = state.session > 0, onClick = onUndo, tag = "undo")
            Action(Icons24.Reset, stringResource(R.string.reset), enabled = state.session > 0, onClick = onReset, tag = "reset")
            Spacer(Modifier.weight(1f))
            Action(Icons24.Focus, stringResource(R.string.focus), enabled = true, onClick = onFocus, tag = "focus")
        }
    }
}

@Composable
private fun Action(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit, tag: String) {
    val p = LocalPalette.current
    TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.testTag(tag)) {
        Icon(icon, null, tint = if (enabled) p.accent else p.muted.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (enabled) p.text else p.muted.copy(alpha = 0.5f), style = MaterialTheme.typography.labelLarge)
    }
}

/** Full-screen counting: the whole screen is the button. */
@Composable
private fun FocusMode(state: ZikrState, today: Int, sparks: Int, onTap: () -> Unit, onClose: () -> Unit) {
    val p = LocalPalette.current
    val width = LocalConfiguration.current.screenWidthDp
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.background, p.backgroundEnd)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTap)
            .testTag("focus_screen"),
    ) {
        BackgroundOrnament(p.accent, Modifier.fillMaxSize())
        IconButton(onClick = onClose, modifier = Modifier.statusBarsPadding().padding(8.dp).align(Alignment.TopEnd)) {
            Icon(Icons24.Close, stringResource(R.string.close), tint = p.text)
        }
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(Durood.TITLE_UR, style = TextStyle(fontFamily = Nastaliq, fontSize = 22.sp, lineHeight = 46.sp, color = p.accent))
            Spacer(Modifier.height(8.dp))
            TapButton((width * 0.58f).toInt(), today, state.settings.target, sparks, onTap, label = fmt(state.session))
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.today_of, fmt(today), fmt(state.settings.target)), style = MaterialTheme.typography.titleLarge, color = p.text)
            Text(stringResource(R.string.tap_anywhere), style = MaterialTheme.typography.bodyMedium, color = p.muted)
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelMedium, color = LocalPalette.current.muted, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 6.dp))
}

@Composable
fun Divider() = HorizontalDivider(color = LocalPalette.current.track)
