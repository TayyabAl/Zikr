package com.tayyab.zikr

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Eight-point khatam star. */
fun khatam(center: Offset, radius: Float): Path {
    val inner = radius * (cos(Math.toRadians(45.0)) / cos(Math.toRadians(22.5))).toFloat()
    return Path().apply {
        for (k in 0 until 16) {
            val a = Math.toRadians(-90.0 + k * 22.5)
            val r = if (k % 2 == 0) radius else inner
            val x = center.x + r * cos(a).toFloat()
            val y = center.y + r * sin(a).toFloat()
            if (k == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** Two slowly turning khatam stars in the corners of the screen. */
@Composable
fun BackgroundOrnament(color: Color, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "bg")
    val angle by t.animateFloat(0f, 360f, infiniteRepeatable(tween(90_000, easing = LinearEasing)), label = "a")
    Canvas(modifier) {
        val a = Offset(size.width * 0.92f, size.height * 0.08f)
        val b = Offset(size.width * 0.05f, size.height * 0.62f)
        rotate(angle, a) {
            drawPath(khatam(a, size.width * 0.42f), color.copy(alpha = 0.10f), style = Stroke(1.5.dp.toPx()))
            drawPath(khatam(a, size.width * 0.30f), color.copy(alpha = 0.07f), style = Stroke(1.dp.toPx()))
        }
        rotate(-angle, b) {
            drawPath(khatam(b, size.width * 0.30f), color.copy(alpha = 0.07f), style = Stroke(1.dp.toPx()))
        }
    }
}

/** A breathing glow behind the counter button. */
@Composable
fun Breathing(): Float {
    val t = rememberInfiniteTransition(label = "breath")
    val v by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2_600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    return v
}

/** Gold sparks that fly out when a milestone is reached. [trigger] changes for each burst. */
@Composable
fun Sparks(trigger: Int, color: Color, modifier: Modifier) {
    val progress = remember { Animatable(1f) }
    val seeds = remember(trigger) { List(28) { Random(trigger * 31 + it).let { r -> Triple(r.nextFloat() * 360f, 0.55f + r.nextFloat() * 0.6f, 2f + r.nextFloat() * 4f) } } }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1_300, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val c = Offset(size.width / 2, size.height / 2)
        seeds.forEach { (angle, speed, r) ->
            val a = Math.toRadians(angle.toDouble())
            val d = size.minDimension * 0.55f * speed * p
            val pos = Offset(c.x + d * cos(a).toFloat(), c.y + d * sin(a).toFloat())
            drawPath(khatam(pos, r.dp.toPx() * (1.2f - p)), color.copy(alpha = 1f - p))
        }
    }
}

/** Line icons (24 × 24). */
object Icons24 {
    private fun line(name: String, vararg d: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        d.forEach {
            addPath(PathParser().parsePathString(it).toNodes(), fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }
    }.build()

    val Stats = line("stats", "M5 20V11", "M12 20V4", "M19 20v-7")
    val Palette = line("palette", "M12 3a9 9 0 0 0 0 18c1.2 0 2-0.8 2-1.8 0-1.2-1-1.6-1-2.7 0-1 0.8-1.5 1.8-1.5H17a4 4 0 0 0 4-4c0-4.4-4-8-9-8z", "M7.5 11h0.01", "M10 7h0.01", "M15 7.5h0.01")
    val Undo = line("undo", "M9 14L4 9l5-5", "M4 9h10.5a5.5 5.5 0 0 1 0 11H11")
    val Reset = line("reset", "M3 12a9 9 0 1 0 3-6.7L3 8", "M3 3v5h5")
    val Focus = line("focus", "M4 9V4h5", "M20 9V4h-5", "M4 15v5h5", "M20 15v5h-5")
    val Close = line("close", "M6 6l12 12", "M18 6L6 18")
    val Bead = line("bead", "M12 4a8 8 0 1 0 0.01 0z", "M12 2.5v3", "M12 18.5v3", "M2.5 12h3", "M18.5 12h3")
    val Gear = line("gear", "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z", "M19.4 15a1.7 1.7 0 0 0 0.3 1.8l0.1 0.1a2 2 0 1 1-2.8 2.8l-0.1-0.1a1.7 1.7 0 0 0-1.8-0.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-0.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8 0.3l-0.1 0.1a2 2 0 1 1-2.8-2.8l0.1-0.1a1.7 1.7 0 0 0 0.3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h0.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-0.3-1.8l-0.1-0.1a2 2 0 1 1 2.8-2.8l0.1 0.1a1.7 1.7 0 0 0 1.8 0.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v0.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-0.3l0.1-0.1a2 2 0 1 1 2.8 2.8l-0.1 0.1a1.7 1.7 0 0 0-0.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-0.1a1.7 1.7 0 0 0-1.5 1z")
    val Home = line("home", "M4 11l8-7 8 7v9h-5v-6H9v6H4z")
    val Left = line("left", "M15 5l-7 7 7 7")
    val Right = line("right", "M9 5l7 7-7 7")
}

// ---- Zikr 2.0: Mihrab & Tiles + Royal Manuscript ----

// Colours of the active look (see Theme.kt). Plain getters so Canvas code can read them too.
val Ink: Color get() = Brand.look.ink
val Deep: Color get() = Brand.look.deep
val Deep2: Color get() = Brand.look.deep2
val OnDeep: Color get() = Brand.look.onDeep
val OnGold: Color get() = Brand.look.onGold
val TileBlue: Color get() = Brand.look.tile
val TileSky: Color get() = Brand.look.tileStar
val Gold: Color get() = Brand.look.gold
val GoldSoft: Color get() = Brand.look.goldSoft
val Paper: Color get() = Brand.look.paper
val PaperDeep: Color get() = Brand.look.paperDeep
val FrameLine: Color get() = Brand.look.frame

/** Four-point star used in the blue tiles. */
fun star4(c: Offset, r: Float): Path = Path().apply {
    val inner = r * 0.42f
    for (k in 0 until 8) {
        val a = Math.toRadians(-90.0 + k * 45.0)
        val rr = if (k % 2 == 0) r else inner
        val x = c.x + rr * cos(a).toFloat()
        val y = c.y + rr * sin(a).toFloat()
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Blue and gold Islamic tiles filling the whole draw area. */
fun androidx.compose.ui.graphics.drawscope.DrawScope.tiles(cell: Float, sky: Color = TileSky, alpha: Float = 1f, look: Look = Brand.look) {
    drawRect(look.tile.copy(alpha = alpha))
    var y = 0f
    while (y < size.height + cell) {
        var x = 0f
        while (x < size.width + cell) {
            drawPath(star4(Offset(x + cell / 2, y + cell / 2), cell * 0.46f), (if (look === Brand.look) sky else look.tileStar).copy(alpha = 0.92f * alpha))
            drawCircle(look.gold.copy(alpha = alpha), cell * 0.09f, Offset(x + cell / 2, y + cell / 2))
            drawCircle(look.gold.copy(alpha = alpha), cell * 0.12f, Offset(x, y))
            x += cell
        }
        y += cell
    }
}

/** A pointed mihrab arch inside [w]×[h], inset by [i]. Open at the bottom when [closed] is false. */
fun mihrab(w: Float, h: Float, i: Float, closed: Boolean = true, shoulder: Float = 0.40f): Path = Path().apply {
    val s = h * shoulder
    moveTo(i, h)
    lineTo(i, s)
    quadraticTo(i, h * 0.12f + i * 0.4f, w / 2, i)
    quadraticTo(w - i, h * 0.12f + i * 0.4f, w - i, s)
    lineTo(w - i, h)
    if (closed) close()
}

/** Small gold divider: line · star · line. */
@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.height / 2
        drawLine(Gold.copy(alpha = 0.45f), Offset(c.x - size.width * 0.3f, c.y), Offset(c.x - r * 1.8f, c.y), 1.dp.toPx())
        drawLine(Gold.copy(alpha = 0.45f), Offset(c.x + r * 1.8f, c.y), Offset(c.x + size.width * 0.3f, c.y), 1.dp.toPx())
        drawPath(khatam(c, r), Gold)
    }
}
