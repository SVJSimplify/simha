package com.simha.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

const val SquircleSmoothing = 0.6f

@Immutable
class SquircleShape(val radius: Dp = SimhaRadius, val smoothing: Float = SquircleSmoothing) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { radius.toPx() }
        return Outline.Generic(squirclePath(size.width, size.height, r, smoothing))
    }

    override fun equals(other: Any?): Boolean = other is SquircleShape && other.radius == radius && other.smoothing == smoothing

    override fun hashCode(): Int = radius.hashCode() * 31 + smoothing.hashCode()
}

fun SimhaShape(radius: Dp = SimhaRadius): Shape = SquircleShape(radius)

val SimhaPill: Shape = SquircleShape(999.dp)

private fun rad(deg: Double) = deg * PI / 180.0

private fun squirclePath(w: Float, h: Float, radius: Float, smoothing: Float): Path {
    val path = Path()
    val budget = min(w, h) / 2f
    val r = radius.coerceIn(0f, budget)
    if (r <= 0.5f || w <= 0f || h <= 0f) {
        path.moveTo(0f, 0f)
        path.lineTo(w, 0f)
        path.lineTo(w, h)
        path.lineTo(0f, h)
        path.close()
        return path
    }
    val s = smoothing.coerceIn(0f, 1f).coerceAtMost(budget / r - 1f).coerceAtLeast(0f).toDouble()
    val rd = r.toDouble()
    val p = min((1.0 + s) * rd, budget.toDouble())
    val arcMeasure = 90.0 * (1.0 - s)
    val arcLen = sin(rad(arcMeasure / 2)) * rd * sqrt(2.0)
    val alpha = (90.0 - arcMeasure) / 2
    val p34 = rd * tan(rad(alpha / 2))
    val beta = 45.0 * s
    val c = p34 * cos(rad(beta))
    val d = c * tan(rad(beta))
    val b = (p - arcLen - c - d) / 3.0
    val a = 2.0 * b
    val hl = 4.0 / 3.0 * tan(rad(arcMeasure / 4)) * rd
    val cb = cos(rad(beta))
    val sb = sin(rad(beta))

    fun corner(e1x: Float, e1y: Float) {
        val e2x = -e1y
        val e2y = e1x
        fun rx(lx: Double, ly: Double) = (lx * e1x + ly * e2x).toFloat()
        fun ry(lx: Double, ly: Double) = (lx * e1y + ly * e2y).toFloat()
        path.relativeCubicTo(rx(a, 0.0), ry(a, 0.0), rx(a + b, 0.0), ry(a + b, 0.0), rx(a + b + c, d), ry(a + b + c, d))
        path.relativeCubicTo(
            rx(hl * cb, hl * sb), ry(hl * cb, hl * sb),
            rx(arcLen - hl * sb, arcLen - hl * cb), ry(arcLen - hl * sb, arcLen - hl * cb),
            rx(arcLen, arcLen), ry(arcLen, arcLen),
        )
        path.relativeCubicTo(rx(d, c), ry(d, c), rx(d, b + c), ry(d, b + c), rx(d, a + b + c), ry(d, a + b + c))
    }

    val pf = p.toFloat()
    path.moveTo(pf, 0f)
    path.lineTo(w - pf, 0f)
    corner(1f, 0f)
    path.lineTo(w, h - pf)
    corner(0f, 1f)
    path.lineTo(pf, h)
    corner(-1f, 0f)
    path.lineTo(0f, pf)
    corner(0f, -1f)
    path.close()
    return path
}
