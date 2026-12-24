package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.EggPattern
import com.example.model.EggStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws any of the 10 stage-themed glossy pastel surprise eggs with unique shell patterns,
 * progressive zigzag cracks (crackStage 0..2), and glowing inner magic light before popping open.
 */
@Composable
fun SurpriseEggArtwork(
    eggStyle: EggStyle,
    crackStage: Int = 0,
    isSilhouette: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.52f
        val rx = w * 0.36f
        val ry = h * 0.44f

        val eggPath = buildEggPath(cx, cy, rx, ry)

        // Soft floor shadow
        drawOval(
            color = Color(0x282D1E3E),
            topLeft = Offset(cx - rx * 0.78f, cy + ry * 0.86f),
            size = Size(rx * 1.56f, ry * 0.24f)
        )

        if (isSilhouette) {
            drawPath(
                path = eggPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE7DCF5), Color(0xFFD3C3EB))
                )
            )
            drawPath(
                path = eggPath,
                color = Color(0xFFB39DDB),
                style = Stroke(width = w * 0.03f)
            )
            // Question sparkle dot
            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = rx * 0.22f,
                center = Offset(cx, cy)
            )
            return@Canvas
        }

        // Outer glowing halo when cracking
        if (crackStage > 0) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF59D).copy(alpha = 0.45f * crackStage),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = ry * 1.25f
                ),
                radius = ry * 1.25f,
                center = Offset(cx, cy)
            )
        }

        // Base glossy shell fill
        drawPath(
            path = eggPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.9f),
                    eggStyle.primaryColor,
                    eggStyle.primaryColor.copy(
                        red = (eggStyle.primaryColor.red * 0.88f).coerceIn(0f, 1f),
                        green = (eggStyle.primaryColor.green * 0.88f).coerceIn(0f, 1f),
                        blue = (eggStyle.primaryColor.blue * 0.92f).coerceIn(0f, 1f)
                    )
                ),
                center = Offset(cx - rx * 0.35f, cy - ry * 0.35f),
                radius = ry * 1.6f
            )
        )

        // Pattern clipped inside the egg shell
        clipPath(eggPath) {
            drawEggPattern(eggStyle, cx, cy, rx, ry)

            // Glossy curved rim highlight
            drawOval(
                color = Color.White.copy(alpha = 0.48f),
                topLeft = Offset(cx - rx * 0.65f, cy - ry * 0.72f),
                size = Size(rx * 0.42f, ry * 0.56f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = rx * 0.11f,
                center = Offset(cx - rx * 0.48f, cy - ry * 0.02f)
            )
        }

        // Playful outline stroke
        drawPath(
            path = eggPath,
            color = Color(0xFF432A5C),
            style = Stroke(width = (w * 0.028f).coerceAtLeast(3f))
        )

        // Progressive cracks with magical rainbow glow peeking through!
        if (crackStage >= 1) {
            val crack1 = Path().apply {
                moveTo(cx - rx * 0.38f, cy - ry * 0.08f)
                lineTo(cx - rx * 0.14f, cy + ry * 0.05f)
                lineTo(cx + rx * 0.06f, cy - ry * 0.10f)
                lineTo(cx + rx * 0.24f, cy + ry * 0.03f)
            }
            drawPath(
                path = crack1,
                color = Color(0xFFFFF176),
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = crack1,
                color = Color(0xFF432A5C),
                style = Stroke(width = w * 0.024f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        if (crackStage >= 2) {
            val crack2 = Path().apply {
                moveTo(cx - rx * 0.92f, cy + ry * 0.02f)
                lineTo(cx - rx * 0.55f, cy - ry * 0.14f)
                lineTo(cx - rx * 0.38f, cy - ry * 0.08f)
                moveTo(cx + rx * 0.24f, cy + ry * 0.03f)
                lineTo(cx + rx * 0.58f, cy - ry * 0.11f)
                lineTo(cx + rx * 0.92f, cy + ry * 0.04f)
                moveTo(cx - rx * 0.14f, cy + ry * 0.05f)
                lineTo(cx - rx * 0.02f, cy + ry * 0.34f)
            }
            drawPath(
                path = crack2,
                color = Color(0xFFFFF59D),
                style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = crack2,
                color = Color(0xFF432A5C),
                style = Stroke(width = w * 0.026f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Draws the popped-open top and bottom eggshell halves flying apart during reveal!
 */
@Composable
fun HatchedShellHalves(
    eggStyle: EggStyle,
    separationProgress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.54f
        val rx = w * 0.34f
        val ry = h * 0.38f
        val offset = separationProgress * h * 0.26f
        val alpha = (1f - separationProgress * 0.35f).coerceIn(0.25f, 1f)

        // Bottom shell cup
        withTransform({
            translate(top = offset * 0.85f)
        }) {
            val bottomShell = Path().apply {
                moveTo(cx - rx, cy)
                lineTo(cx - rx * 0.5f, cy + ry * 0.16f)
                lineTo(cx, cy - ry * 0.06f)
                lineTo(cx + rx * 0.5f, cy + ry * 0.16f)
                lineTo(cx + rx, cy)
                cubicTo(cx + rx, cy + ry * 0.95f, cx - rx, cy + ry * 0.95f, cx - rx, cy)
                close()
            }
            drawPath(bottomShell, color = eggStyle.primaryColor.copy(alpha = alpha))
            drawPath(
                bottomShell,
                color = Color(0xFF432A5C).copy(alpha = alpha),
                style = Stroke(width = (w * 0.025f).coerceAtLeast(3f))
            )
        }

        // Top shell cap popping up and tilting
        withTransform({
            translate(left = -offset * 0.25f, top = -offset * 1.1f)
            rotate(degrees = -24f * separationProgress, pivot = Offset(cx, cy - ry * 0.3f))
        }) {
            val topShell = Path().apply {
                moveTo(cx - rx, cy)
                cubicTo(cx - rx * 0.95f, cy - ry * 1.08f, cx + rx * 0.95f, cy - ry * 1.08f, cx + rx, cy)
                lineTo(cx + rx * 0.5f, cy + ry * 0.12f)
                lineTo(cx, cy - ry * 0.08f)
                lineTo(cx - rx * 0.5f, cy + ry * 0.12f)
                close()
            }
            drawPath(topShell, color = eggStyle.primaryColor.copy(alpha = alpha))
            drawPath(
                topShell,
                color = Color(0xFF432A5C).copy(alpha = alpha),
                style = Stroke(width = (w * 0.025f).coerceAtLeast(3f))
            )
        }
    }
}

private fun buildEggPath(cx: Float, cy: Float, rx: Float, ry: Float): Path {
    return Path().apply {
        moveTo(cx, cy - ry)
        cubicTo(
            cx + rx * 0.72f, cy - ry,
            cx + rx * 1.05f, cy - ry * 0.12f,
            cx + rx * 0.98f, cy + ry * 0.32f
        )
        cubicTo(
            cx + rx * 0.90f, cy + ry * 0.82f,
            cx + rx * 0.45f, cy + ry,
            cx, cy + ry
        )
        cubicTo(
            cx - rx * 0.45f, cy + ry,
            cx - rx * 0.90f, cy + ry * 0.82f,
            cx - rx * 0.98f, cy + ry * 0.32f
        )
        cubicTo(
            cx - rx * 1.05f, cy - ry * 0.12f,
            cx - rx * 0.72f, cy - ry,
            cx, cy - ry
        )
        close()
    }
}

private fun DrawScope.drawEggPattern(
    eggStyle: EggStyle,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float
) {
    when (eggStyle.pattern) {
        EggPattern.STARS -> {
            drawStarShape(Offset(cx, cy - ry * 0.38f), rx * 0.24f, eggStyle.accentColor)
            drawStarShape(Offset(cx - rx * 0.45f, cy + ry * 0.18f), rx * 0.20f, eggStyle.shimmerColor)
            drawStarShape(Offset(cx + rx * 0.46f, cy + ry * 0.24f), rx * 0.22f, eggStyle.accentColor)
            drawStarShape(Offset(cx, cy + ry * 0.56f), rx * 0.16f, eggStyle.shimmerColor)
        }
        EggPattern.POLKA_DOTS -> {
            val centers = listOf(
                Offset(cx - rx * 0.42f, cy - ry * 0.36f),
                Offset(cx + rx * 0.38f, cy - ry * 0.24f),
                Offset(cx, cy + ry * 0.08f),
                Offset(cx - rx * 0.48f, cy + ry * 0.42f),
                Offset(cx + rx * 0.45f, cy + ry * 0.46f)
            )
            centers.forEachIndexed { idx, pt ->
                drawCircle(
                    color = if (idx % 2 == 0) eggStyle.accentColor else eggStyle.shimmerColor,
                    radius = rx * 0.19f,
                    center = pt
                )
            }
        }
        EggPattern.HEARTS -> {
            drawMiniHeart(Offset(cx, cy - ry * 0.15f), rx * 0.34f, eggStyle.accentColor)
            drawMiniHeart(Offset(cx - rx * 0.48f, cy + ry * 0.34f), rx * 0.22f, eggStyle.shimmerColor)
            drawMiniHeart(Offset(cx + rx * 0.48f, cy + ry * 0.34f), rx * 0.22f, eggStyle.accentColor)
        }
        EggPattern.WAVES -> {
            for (row in -1..2) {
                val yBase = cy + row * ry * 0.34f
                val wave = Path().apply {
                    moveTo(cx - rx * 1.2f, yBase)
                    for (step in -2..2) {
                        val x1 = cx + step * rx * 0.55f
                        quadraticTo(x1 + rx * 0.14f, yBase - ry * 0.14f, x1 + rx * 0.28f, yBase)
                        quadraticTo(x1 + rx * 0.42f, yBase + ry * 0.14f, x1 + rx * 0.55f, yBase)
                    }
                }
                drawPath(
                    wave,
                    color = if (row % 2 == 0) eggStyle.accentColor else eggStyle.shimmerColor,
                    style = Stroke(width = ry * 0.11f, cap = StrokeCap.Round)
                )
            }
        }
        EggPattern.RIBBONS -> {
            drawRect(
                color = eggStyle.accentColor,
                topLeft = Offset(cx - rx * 1.1f, cy - ry * 0.12f),
                size = Size(rx * 2.2f, ry * 0.26f)
            )
            drawRect(
                color = eggStyle.shimmerColor,
                topLeft = Offset(cx - rx * 0.14f, cy - ry * 1.1f),
                size = Size(rx * 0.28f, ry * 2.2f)
            )
            drawCircle(color = eggStyle.accentColor, radius = rx * 0.22f, center = Offset(cx, cy))
        }
        EggPattern.RAINBOW_STRIPES -> {
            val stripeColors = listOf(
                Color(0xFFFF5A8E),
                Color(0xFFFFB703),
                Color(0xFF18C99E),
                Color(0xFF42A5FF),
                Color(0xFF9366FF)
            )
            stripeColors.forEachIndexed { i, color ->
                drawRect(
                    color = color.copy(alpha = 0.78f),
                    topLeft = Offset(cx - rx * 1.1f, cy - ry + i * (ry * 0.42f)),
                    size = Size(rx * 2.2f, ry * 0.28f)
                )
            }
        }
        EggPattern.GALAXY_SWIRL -> {
            drawCircle(color = eggStyle.accentColor.copy(alpha = 0.45f), radius = rx * 0.78f, center = Offset(cx + rx * 0.2f, cy + ry * 0.25f))
            drawStarShape(Offset(cx - rx * 0.25f, cy - ry * 0.30f), rx * 0.22f, eggStyle.shimmerColor)
            drawStarShape(Offset(cx + rx * 0.32f, cy + ry * 0.15f), rx * 0.26f, eggStyle.shimmerColor)
            drawStarShape(Offset(cx - rx * 0.32f, cy + ry * 0.48f), rx * 0.16f, Color.White)
        }
        EggPattern.CONFETTI -> {
            val dots = listOf(
                Triple(Offset(cx - rx * 0.4f, cy - ry * 0.4f), Color(0xFFFF4F8B), rx * 0.14f),
                Triple(Offset(cx + rx * 0.35f, cy - ry * 0.3f), Color(0xFF2CE0B8), rx * 0.13f),
                Triple(Offset(cx - rx * 0.12f, cy + ry * 0.05f), Color(0xFFFFB703), rx * 0.16f),
                Triple(Offset(cx + rx * 0.45f, cy + ry * 0.22f), Color(0xFF8B5CF6), rx * 0.15f),
                Triple(Offset(cx - rx * 0.42f, cy + ry * 0.44f), Color(0xFF42A5FF), rx * 0.14f),
                Triple(Offset(cx + rx * 0.15f, cy + ry * 0.56f), Color(0xFFFF4F8B), rx * 0.14f)
            )
            dots.forEach { (pt, color, r) ->
                drawCircle(color = color, radius = r, center = pt)
            }
        }
        EggPattern.PRISM_DIAMONDS -> {
            val pts = listOf(
                Offset(cx, cy - ry * 0.32f),
                Offset(cx - rx * 0.44f, cy + ry * 0.16f),
                Offset(cx + rx * 0.44f, cy + ry * 0.16f),
                Offset(cx, cy + ry * 0.52f)
            )
            pts.forEachIndexed { idx, p ->
                val d = rx * 0.24f
                val diamond = Path().apply {
                    moveTo(p.x, p.y - d)
                    lineTo(p.x + d * 0.78f, p.y)
                    lineTo(p.x, p.y + d)
                    lineTo(p.x - d * 0.78f, p.y)
                    close()
                }
                drawPath(diamond, color = if (idx % 2 == 0) eggStyle.accentColor else eggStyle.shimmerColor)
            }
        }
        EggPattern.ROYAL_CROWN -> {
            drawRect(
                color = eggStyle.accentColor.copy(alpha = 0.32f),
                topLeft = Offset(cx - rx * 1.1f, cy + ry * 0.22f),
                size = Size(rx * 2.2f, ry * 0.35f)
            )
            val crown = Path().apply {
                moveTo(cx - rx * 0.42f, cy + ry * 0.08f)
                lineTo(cx - rx * 0.46f, cy - ry * 0.28f)
                lineTo(cx - rx * 0.18f, cy - ry * 0.08f)
                lineTo(cx, cy - ry * 0.36f)
                lineTo(cx + rx * 0.18f, cy - ry * 0.08f)
                lineTo(cx + rx * 0.46f, cy - ry * 0.28f)
                lineTo(cx + rx * 0.42f, cy + ry * 0.08f)
                close()
            }
            drawPath(crown, color = Color(0xFFFFB703))
            drawPath(crown, color = Color(0xFF432A5C), style = Stroke(width = rx * 0.06f))
            drawStarShape(Offset(cx, cy + ry * 0.46f), rx * 0.22f, eggStyle.shimmerColor)
        }
    }
}

fun DrawScope.drawStarShape(center: Offset, outerRadius: Float, color: Color) {
    val innerRadius = outerRadius * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (-PI / 2.0) + i * (PI / 5.0)
        val x = center.x + (cos(angle) * radius).toFloat()
        val y = center.y + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

fun DrawScope.drawMiniHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.65f)
        cubicTo(
            center.x - size * 0.95f, center.y + size * 0.08f,
            center.x - size * 0.85f, center.y - size * 0.72f,
            center.x, center.y - size * 0.22f
        )
        cubicTo(
            center.x + size * 0.85f, center.y - size * 0.72f,
            center.x + size * 0.95f, center.y + size * 0.08f,
            center.x, center.y + size * 0.65f
        )
        close()
    }
    drawPath(path, color = color)
}
