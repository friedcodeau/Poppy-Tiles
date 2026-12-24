package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.ToyDefinition

private val InkOutline = Color(0xFF332049)
private val CheekBlush = Color(0xFFFF8DB6)
private val SkinPeach = Color(0xFFFFE0C8)

/**
 * Rich, animated custom Compose Canvas artwork for all 10 collectible surprise toys
 * (5 adorable baby animals + 5 chibi K-pop idol superstars).
 */
@Composable
fun ToyCharacterArtwork(
    toy: ToyDefinition,
    modifier: Modifier = Modifier,
    dancePhase: Float = 0f,
    animateIdle: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "toy_idle_${toy.id}")
    val idleBob by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "toy_bob"
    )
    val blinkTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200),
            repeatMode = RepeatMode.Restart
        ),
        label = "toy_blink"
    )
    val isBlinking = animateIdle && blinkTick > 0.93f
    val bobOffset = if (animateIdle) idleBob else 0f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.54f
        val unit = minOf(w, h)
        val strokeW = (unit * 0.026f).coerceAtLeast(2.4f)

        // Soft shadow on ground
        drawOval(
            color = Color(0x262D1E3E),
            topLeft = Offset(cx - unit * 0.28f, h * 0.85f),
            size = Size(unit * 0.56f, unit * 0.11f)
        )

        withTransform({
            translate(top = bobOffset * unit * 0.025f - dancePhase * unit * 0.10f)
            rotate(degrees = dancePhase * 8f + bobOffset * 2.2f, pivot = Offset(cx, cy))
        }) {
            when (toy.id) {
                "mochi_bunny" -> drawMochiBunny(cx, cy, unit, strokeW, toy, isBlinking)
                "boba_corgi" -> drawBobaCorgi(cx, cy, unit, strokeW, toy, isBlinking)
                "mina_star" -> drawKpopIdol(cx, cy, unit, strokeW, toy, isBlinking, IdolStyle.TWIN_TAILS)
                "puddle_penguin" -> drawPuddlePenguin(cx, cy, unit, strokeW, toy, isBlinking)
                "kai_beat" -> drawKpopIdol(cx, cy, unit, strokeW, toy, isBlinking, IdolStyle.DJ_CAP)
                "bamboo_panda" -> drawBambooPanda(cx, cy, unit, strokeW, toy, isBlinking)
                "sora_spark" -> drawKpopIdol(cx, cy, unit, strokeW, toy, isBlinking, IdolStyle.STAR_MIC)
                "peaches_kitty" -> drawPeachesKitty(cx, cy, unit, strokeW, toy, isBlinking)
                "juno_groove" -> drawKpopIdol(cx, cy, unit, strokeW, toy, isBlinking, IdolStyle.DANCE_HEADPHONES)
                "hana_crown" -> drawKpopIdol(cx, cy, unit, strokeW, toy, isBlinking, IdolStyle.RAINBOW_QUEEN)
                else -> drawMochiBunny(cx, cy, unit, strokeW, toy, isBlinking)
            }
        }
    }
}

private enum class IdolStyle {
    TWIN_TAILS,
    DJ_CAP,
    STAR_MIC,
    DANCE_HEADPHONES,
    RAINBOW_QUEEN
}

private fun DrawScope.drawMochiBunny(
    cx: Float,
    cy: Float,
    u: Float,
    strokeW: Float,
    toy: ToyDefinition,
    isBlinking: Boolean
) {
    // Tall bunny ears
    listOf(-1f, 1f).forEach { dir ->
        withTransform({
            rotate(degrees = dir * 12f, pivot = Offset(cx + dir * u * 0.14f, cy - u * 0.18f))
        }) {
            drawOval(
                color = toy.secondaryColor,
                topLeft = Offset(cx + dir * u * 0.13f - u * 0.085f, cy - u * 0.48f),
                size = Size(u * 0.17f, u * 0.36f)
            )
            drawOval(
                color = toy.primaryColor,
                topLeft = Offset(cx + dir * u * 0.13f - u * 0.048f, cy - u * 0.42f),
                size = Size(u * 0.096f, u * 0.25f)
            )
            drawOval(
                color = InkOutline,
                topLeft = Offset(cx + dir * u * 0.13f - u * 0.085f, cy - u * 0.48f),
                size = Size(u * 0.17f, u * 0.36f),
                style = Stroke(strokeW)
            )
        }
    }
    // Plump mochi body
    drawOval(
        color = toy.secondaryColor,
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.20f),
        size = Size(u * 0.56f, u * 0.50f)
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.20f),
        size = Size(u * 0.56f, u * 0.50f),
        style = Stroke(strokeW)
    )
    drawCuteFace(cx, cy + u * 0.01f, u * 0.24f, isBlinking, hasCatMouth = true)
    // Holding a glowing golden star
    drawStarShape(Offset(cx, cy + u * 0.21f), u * 0.11f, toy.accentColor)
}

private fun DrawScope.drawBobaCorgi(
    cx: Float,
    cy: Float,
    u: Float,
    strokeW: Float,
    toy: ToyDefinition,
    isBlinking: Boolean
) {
    // Pointy corgi ears
    listOf(-1f, 1f).forEach { dir ->
        val ear = Path().apply {
            moveTo(cx + dir * u * 0.09f, cy - u * 0.18f)
            lineTo(cx + dir * u * 0.29f, cy - u * 0.42f)
            lineTo(cx + dir * u * 0.28f, cy - u * 0.08f)
            close()
        }
        drawPath(ear, color = toy.primaryColor)
        drawPath(ear, color = InkOutline, style = Stroke(strokeW))
    }
    // Round golden body + head
    drawOval(
        color = toy.primaryColor,
        topLeft = Offset(cx - u * 0.29f, cy - u * 0.22f),
        size = Size(u * 0.58f, u * 0.52f)
    )
    // Cream corgi muzzle & belly patch
    drawOval(
        color = toy.secondaryColor,
        topLeft = Offset(cx - u * 0.19f, cy - u * 0.02f),
        size = Size(u * 0.38f, u * 0.31f)
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(cx - u * 0.29f, cy - u * 0.22f),
        size = Size(u * 0.58f, u * 0.52f),
        style = Stroke(strokeW)
    )
    // Cool star-shaped shades!
    drawStarShape(Offset(cx - u * 0.11f, cy - u * 0.02f), u * 0.095f, toy.accentColor)
    drawStarShape(Offset(cx + u * 0.11f, cy - u * 0.02f), u * 0.095f, toy.accentColor)
    drawLine(
        color = InkOutline,
        start = Offset(cx - u * 0.04f, cy - u * 0.02f),
        end = Offset(cx + u * 0.04f, cy - u * 0.02f),
        strokeWidth = strokeW
    )
    if (!isBlinking) {
        drawCircle(Color.White.copy(alpha = 0.7f), u * 0.02f, Offset(cx - u * 0.13f, cy - u * 0.04f))
        drawCircle(Color.White.copy(alpha = 0.7f), u * 0.02f, Offset(cx + u * 0.09f, cy - u * 0.04f))
    }
    // Cute nose & happy tongue
    drawCircle(InkOutline, u * 0.032f, Offset(cx, cy + u * 0.07f))
    drawOval(
        color = Color(0xFFFF6BA9),
        topLeft = Offset(cx - u * 0.045f, cy + u * 0.11f),
        size = Size(u * 0.09f, u * 0.08f)
    )
}

private fun DrawScope.drawPuddlePenguin(
    cx: Float,
    cy: Float,
    u: Float,
    strokeW: Float,
    toy: ToyDefinition,
    isBlinking: Boolean
) {
    // Flippers
    listOf(-1f, 1f).forEach { dir ->
        withTransform({ rotate(dir * 26f, Offset(cx + dir * u * 0.24f, cy + u * 0.08f)) }) {
            drawOval(
                color = toy.primaryColor,
                topLeft = Offset(cx + dir * u * 0.22f - u * 0.07f, cy - u * 0.02f),
                size = Size(u * 0.14f, u * 0.25f)
            )
            drawOval(
                color = InkOutline,
                topLeft = Offset(cx + dir * u * 0.22f - u * 0.07f, cy - u * 0.02f),
                size = Size(u * 0.14f, u * 0.25f),
                style = Stroke(strokeW)
            )
        }
    }
    // Plump penguin body
    drawOval(
        color = toy.primaryColor,
        topLeft = Offset(cx - u * 0.27f, cy - u * 0.24f),
        size = Size(u * 0.54f, u * 0.55f)
    )
    drawOval(
        color = toy.secondaryColor,
        topLeft = Offset(cx - u * 0.19f, cy - u * 0.11f),
        size = Size(u * 0.38f, u * 0.40f)
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(cx - u * 0.27f, cy - u * 0.24f),
        size = Size(u * 0.54f, u * 0.55f),
        style = Stroke(strokeW)
    )
    // Mint DJ headphones!
    drawArc(
        color = toy.accentColor,
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - u * 0.30f, cy - u * 0.32f),
        size = Size(u * 0.60f, u * 0.44f),
        style = Stroke(width = u * 0.05f, cap = StrokeCap.Round)
    )
    listOf(-1f, 1f).forEach { dir ->
        drawCircle(toy.accentColor, u * 0.08f, Offset(cx + dir * u * 0.29f, cy - u * 0.07f))
        drawCircle(InkOutline, u * 0.08f, Offset(cx + dir * u * 0.29f, cy - u * 0.07f), style = Stroke(strokeW * 0.8f))
    }
    drawCuteFace(cx, cy - u * 0.02f, u * 0.22f, isBlinking, hasCatMouth = false)
    // Little orange beak
    val beak = Path().apply {
        moveTo(cx - u * 0.06f, cy + u * 0.02f)
        lineTo(cx + u * 0.06f, cy + u * 0.02f)
        lineTo(cx, cy + u * 0.10f)
        close()
    }
    drawPath(beak, color = Color(0xFFFFB703))
    drawPath(beak, color = InkOutline, style = Stroke(strokeW * 0.7f))
    // Cozy scarf
    drawRoundRect(
        color = Color(0xFFFF6BA9),
        topLeft = Offset(cx - u * 0.21f, cy + u * 0.13f),
        size = Size(u * 0.42f, u * 0.09f),
        cornerRadius = CornerRadius(u * 0.04f)
    )
}

private fun DrawScope.drawBambooPanda(
    cx: Float,
    cy: Float,
    u: Float,
    strokeW: Float,
    toy: ToyDefinition,
    isBlinking: Boolean
) {
    // Round dark panda ears
    listOf(-1f, 1f).forEach { dir ->
        drawCircle(toy.primaryColor, u * 0.10f, Offset(cx + dir * u * 0.21f, cy - u * 0.24f))
    }
    // White round panda body
    drawOval(
        color = toy.secondaryColor,
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.23f),
        size = Size(u * 0.56f, u * 0.54f)
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.23f),
        size = Size(u * 0.56f, u * 0.54f),
        style = Stroke(strokeW)
    )
    // Panda eye patches
    drawOval(
        color = toy.primaryColor,
        topLeft = Offset(cx - u * 0.19f, cy - u * 0.11f),
        size = Size(u * 0.13f, u * 0.15f)
    )
    drawOval(
        color = toy.primaryColor,
        topLeft = Offset(cx + u * 0.06f, cy - u * 0.11f),
        size = Size(u * 0.13f, u * 0.15f)
    )
    // Sparkling white eyes inside patches
    if (!isBlinking) {
        drawCircle(Color.White, u * 0.032f, Offset(cx - u * 0.12f, cy - u * 0.04f))
        drawCircle(Color.White, u * 0.032f, Offset(cx + u * 0.12f, cy - u * 0.04f))
    }
    drawCircle(CheekBlush, u * 0.04f, Offset(cx - u * 0.18f, cy + u * 0.06f))
    drawCircle(CheekBlush, u * 0.04f, Offset(cx + u * 0.18f, cy + u * 0.06f))
    drawCircle(InkOutline, u * 0.03f, Offset(cx, cy + u * 0.04f))

    // Tiny rainbow keyboard held by paws!
    val kbTop = cy + u * 0.15f
    val kbWidth = u * 0.36f
    val kbColors = listOf(Color(0xFFFF5A8E), Color(0xFFFFB703), Color(0xFF18C99E), Color(0xFF42A5FF))
    kbColors.forEachIndexed { idx, col ->
        drawRoundRect(
            color = col,
            topLeft = Offset(cx - kbWidth * 0.5f + idx * (kbWidth / 4f), kbTop),
            size = Size(kbWidth / 4f - 2f, u * 0.12f),
            cornerRadius = CornerRadius(4f)
        )
    }
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(cx - kbWidth * 0.5f, kbTop),
        size = Size(kbWidth, u * 0.12f),
        cornerRadius = CornerRadius(6f),
        style = Stroke(strokeW * 0.8f)
    )
}

private fun DrawScope.drawPeachesKitty(
    cx: Float,
    cy: Float,
    u: Float,
    strokeW: Float,
    toy: ToyDefinition,
    isBlinking: Boolean
) {
    // Kitty triangular ears
    listOf(-1f, 1f).forEach { dir ->
        val ear = Path().apply {
            moveTo(cx + dir * u * 0.07f, cy - u * 0.20f)
            lineTo(cx + dir * u * 0.26f, cy - u * 0.38f)
            lineTo(cx + dir * u * 0.25f, cy - u * 0.08f)
            close()
        }
        drawPath(ear, color = toy.primaryColor)
        drawPath(ear, color = InkOutline, style = Stroke(strokeW))
    }
    // Round cream-peach head & body
    drawOval(
        color = toy.secondaryColor,
        topLeft = Offset(cx - u * 0.27f, cy - u * 0.21f),
        size = Size(u * 0.54f, u * 0.51f)
    )
    // Cute peach forehead patch
    drawOval(
        color = toy.primaryColor,
        topLeft = Offset(cx - u * 0.14f, cy - u * 0.21f),
        size = Size(u * 0.28f, u * 0.12f)
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(cx - u * 0.27f, cy - u * 0.21f),
        size = Size(u * 0.54f, u * 0.51f),
        style = Stroke(strokeW)
    )
    // Sparkling pink & gold kitty crown
    drawMiniCrown(Offset(cx, cy - u * 0.24f), u * 0.18f, Color(0xFFFFD166), toy.accentColor, strokeW * 0.8f)
    drawCuteFace(cx, cy + u * 0.01f, u * 0.23f, isBlinking, hasCatMouth = true)
    // Whiskers
    listOf(-1f, 1f).forEach { dir ->
        drawLine(InkOutline, Offset(cx + dir * u * 0.19f, cy + u * 0.02f), Offset(cx + dir * u * 0.31f, cy), strokeW * 0.7f)
        drawLine(InkOutline, Offset(cx + dir * u * 0.19f, cy + u * 0.07f), Offset(cx + dir * u * 0.31f, cy + u * 0.09f), strokeW * 0.7f)
    }
}

private fun DrawScope.drawKpopIdol(
    cx: Float,
    cy: Float,
    u: Float,
    strokeW: Float,
    toy: ToyDefinition,
    isBlinking: Boolean,
    style: IdolStyle
) {
    // Stage dress / idol jacket torso
    val bodyPath = Path().apply {
        moveTo(cx - u * 0.15f, cy + u * 0.08f)
        lineTo(cx + u * 0.15f, cy + u * 0.08f)
        lineTo(cx + u * 0.22f, cy + u * 0.33f)
        lineTo(cx - u * 0.22f, cy + u * 0.33f)
        close()
    }
    drawPath(bodyPath, color = toy.secondaryColor)
    drawPath(bodyPath, color = InkOutline, style = Stroke(strokeW))
    // Sparkle star emblem on stage outfit
    drawStarShape(Offset(cx, cy + u * 0.22f), u * 0.065f, toy.accentColor)

    // Back hair / twin-tails for K-pop hairstyles
    when (style) {
        IdolStyle.TWIN_TAILS -> {
            listOf(-1f, 1f).forEach { dir ->
                drawOval(
                    color = toy.primaryColor,
                    topLeft = Offset(cx + dir * u * 0.24f - u * 0.11f, cy - u * 0.14f),
                    size = Size(u * 0.22f, u * 0.35f)
                )
                drawOval(
                    color = InkOutline,
                    topLeft = Offset(cx + dir * u * 0.24f - u * 0.11f, cy - u * 0.14f),
                    size = Size(u * 0.22f, u * 0.35f),
                    style = Stroke(strokeW)
                )
            }
        }
        IdolStyle.RAINBOW_QUEEN -> {
            // Flowing rainbow idol hair halo
            drawOval(
                color = Color(0xFF9366FF),
                topLeft = Offset(cx - u * 0.33f, cy - u * 0.24f),
                size = Size(u * 0.66f, u * 0.44f)
            )
            drawOval(
                color = InkOutline,
                topLeft = Offset(cx - u * 0.33f, cy - u * 0.24f),
                size = Size(u * 0.66f, u * 0.44f),
                style = Stroke(strokeW)
            )
        }
        else -> Unit
    }

    // Chibi round head
    drawCircle(color = SkinPeach, radius = u * 0.22f, center = Offset(cx, cy - u * 0.08f))
    drawCircle(color = InkOutline, radius = u * 0.22f, center = Offset(cx, cy - u * 0.08f), style = Stroke(strokeW))

    // Stylised K-pop bangs / hair crown
    drawArc(
        color = toy.primaryColor,
        startAngle = 175f,
        sweepAngle = 190f,
        useCenter = true,
        topLeft = Offset(cx - u * 0.24f, cy - u * 0.32f),
        size = Size(u * 0.48f, u * 0.34f)
    )
    drawArc(
        color = InkOutline,
        startAngle = 175f,
        sweepAngle = 190f,
        useCenter = false,
        topLeft = Offset(cx - u * 0.24f, cy - u * 0.32f),
        size = Size(u * 0.48f, u * 0.34f),
        style = Stroke(strokeW)
    )

    // Sparkling chibi eyes & smile
    drawCuteFace(cx, cy - u * 0.04f, u * 0.19f, isBlinking, hasCatMouth = false)

    // Signature K-Pop Accessories!
    when (style) {
        IdolStyle.TWIN_TAILS -> {
            // Glowing Heart K-pop Lightstick!
            val stickX = cx + u * 0.28f
            drawLine(Color.White, Offset(stickX, cy + u * 0.24f), Offset(stickX, cy + u * 0.04f), strokeW * 1.6f, StrokeCap.Round)
            drawCircle(Color(0xFFFFD6E8), u * 0.085f, Offset(stickX, cy))
            drawMiniHeart(Offset(stickX, cy), u * 0.055f, toy.secondaryColor)
            drawCircle(InkOutline, u * 0.085f, Offset(stickX, cy), style = Stroke(strokeW * 0.7f))
        }
        IdolStyle.DJ_CAP -> {
            // Backwards trendy pop cap + glowing music note
            drawRoundRect(
                color = toy.secondaryColor,
                topLeft = Offset(cx - u * 0.22f, cy - u * 0.34f),
                size = Size(u * 0.44f, u * 0.13f),
                cornerRadius = CornerRadius(u * 0.08f)
            )
            drawRoundRect(
                color = toy.accentColor,
                topLeft = Offset(cx + u * 0.14f, cy - u * 0.25f),
                size = Size(u * 0.17f, u * 0.06f),
                cornerRadius = CornerRadius(u * 0.03f)
            )
        }
        IdolStyle.STAR_MIC -> {
            // Glowing star microphone!
            val micX = cx + u * 0.26f
            drawLine(InkOutline, Offset(micX, cy + u * 0.22f), Offset(micX, cy + u * 0.05f), strokeW * 1.4f, StrokeCap.Round)
            drawStarShape(Offset(micX, cy + u * 0.01f), u * 0.09f, toy.secondaryColor)
        }
        IdolStyle.DANCE_HEADPHONES -> {
            // Neon studio headphones
            drawArc(
                color = toy.accentColor,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - u * 0.27f, cy - u * 0.36f),
                size = Size(u * 0.54f, u * 0.42f),
                style = Stroke(width = u * 0.045f, cap = StrokeCap.Round)
            )
            drawCircle(toy.accentColor, u * 0.065f, Offset(cx - u * 0.25f, cy - u * 0.09f))
            drawCircle(toy.accentColor, u * 0.065f, Offset(cx + u * 0.25f, cy - u * 0.09f))
        }
        IdolStyle.RAINBOW_QUEEN -> {
            // Golden superstar crown + rainbow lightstick!
            drawMiniCrown(Offset(cx, cy - u * 0.33f), u * 0.20f, Color(0xFFFFD166), Color(0xFFFF4F8B), strokeW * 0.8f)
            val stickX = cx + u * 0.30f
            drawLine(Color(0xFFFFD166), Offset(stickX, cy + u * 0.25f), Offset(stickX, cy + u * 0.02f), strokeW * 1.5f, StrokeCap.Round)
            drawStarShape(Offset(stickX, cy - u * 0.02f), u * 0.10f, Color(0xFFFFD166))
        }
    }
}

private fun DrawScope.drawCuteFace(
    cx: Float,
    cy: Float,
    radius: Float,
    isBlinking: Boolean,
    hasCatMouth: Boolean
) {
    val eyeDx = radius * 0.46f
    val eyeY = cy - radius * 0.12f
    val eyeR = radius * 0.15f

    if (isBlinking) {
        listOf(-1f, 1f).forEach { dir ->
            drawArc(
                color = InkOutline,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx + dir * eyeDx - eyeR, eyeY - eyeR * 0.4f),
                size = Size(eyeR * 2f, eyeR * 1.5f),
                style = Stroke(width = (radius * 0.10f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
            )
        }
    } else {
        listOf(-1f, 1f).forEach { dir ->
            drawCircle(InkOutline, eyeR, Offset(cx + dir * eyeDx, eyeY))
            drawCircle(Color.White, eyeR * 0.42f, Offset(cx + dir * eyeDx - eyeR * 0.28f, eyeY - eyeR * 0.28f))
        }
    }

    // Rosy toddler-friendly blush cheeks
    drawOval(
        color = CheekBlush.copy(alpha = 0.72f),
        topLeft = Offset(cx - radius * 0.78f, cy + radius * 0.05f),
        size = Size(radius * 0.32f, radius * 0.20f)
    )
    drawOval(
        color = CheekBlush.copy(alpha = 0.72f),
        topLeft = Offset(cx + radius * 0.46f, cy + radius * 0.05f),
        size = Size(radius * 0.32f, radius * 0.20f)
    )

    // Happy smile
    val mouthStroke = (radius * 0.10f).coerceAtLeast(2.2f)
    if (hasCatMouth) {
        val wMouth = Path().apply {
            moveTo(cx - radius * 0.20f, cy + radius * 0.14f)
            quadraticTo(cx - radius * 0.10f, cy + radius * 0.28f, cx, cy + radius * 0.15f)
            quadraticTo(cx + radius * 0.10f, cy + radius * 0.28f, cx + radius * 0.20f, cy + radius * 0.14f)
        }
        drawPath(wMouth, InkOutline, style = Stroke(mouthStroke, cap = StrokeCap.Round))
    } else {
        drawArc(
            color = InkOutline,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - radius * 0.20f, cy + radius * 0.04f),
            size = Size(radius * 0.40f, radius * 0.26f),
            style = Stroke(mouthStroke, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawMiniCrown(
    baseCenter: Offset,
    width: Float,
    crownGold: Color,
    gemColor: Color,
    strokeW: Float
) {
    val halfW = width * 0.5f
    val h = width * 0.58f
    val crown = Path().apply {
        moveTo(baseCenter.x - halfW, baseCenter.y)
        lineTo(baseCenter.x - halfW * 1.05f, baseCenter.y - h * 0.85f)
        lineTo(baseCenter.x - halfW * 0.38f, baseCenter.y - h * 0.35f)
        lineTo(baseCenter.x, baseCenter.y - h)
        lineTo(baseCenter.x + halfW * 0.38f, baseCenter.y - h * 0.35f)
        lineTo(baseCenter.x + halfW * 1.05f, baseCenter.y - h * 0.85f)
        lineTo(baseCenter.x + halfW, baseCenter.y)
        close()
    }
    drawPath(crown, color = crownGold)
    drawPath(crown, color = InkOutline, style = Stroke(strokeW))
    drawCircle(gemColor, width * 0.10f, Offset(baseCenter.x, baseCenter.y - h * 0.26f))
}
