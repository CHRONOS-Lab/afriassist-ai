package com.example.afriassist.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.afriassist.ui.theme.RelayCardWhite
import com.example.afriassist.ui.theme.RelayGold
import com.example.afriassist.ui.theme.RelayNavy
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LOGO_FADE_MS = 420
private const val LOGO_SCALE_MS = 450
private const val WAVE_FADE_MS = 300
private const val WAVE_PULSE_MS = 420
private const val SPLASH_HOLD_MS = 1250L
private const val INITIAL_LOGO_SCALE = 0.72f
private const val MIN_BAR_SCALE = 0.35f

private val waveGreen = Color(0xFF28A745)
private val barBaseRatios = listOf(0.24f, 0.48f, 0.72f, 0.48f, 0.24f)
private val barOffsets = listOf(-0.18f, -0.09f, 0f, 0.09f, 0.18f)
private val barDelays = listOf(0, 110, 220, 110, 0)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(INITIAL_LOGO_SCALE) }
    val waveAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(LOGO_FADE_MS, easing = FastOutSlowInEasing)) }
        logoScale.animateTo(1f, tween(LOGO_SCALE_MS, easing = FastOutSlowInEasing))
        waveAlpha.animateTo(1f, tween(WAVE_FADE_MS))
        delay(SPLASH_HOLD_MS.milliseconds)
        onFinished()
    }

    val barScales = rememberWaveBarScales()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RelayNavy),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            scale(scale = logoScale.value, pivot = center) {
                drawGoldChevron(alpha = logoAlpha.value)
                drawTopRightStar(alpha = logoAlpha.value)
            }
            drawAudioWave(alpha = waveAlpha.value, scales = barScales)
        }
    }
}

@Composable
private fun rememberWaveBarScales(): List<Float> {
    val transition = rememberInfiniteTransition(label = "splash_wave")
    return barDelays.mapIndexed { index, delayMs ->
        val animated by transition.animateFloat(
            initialValue = MIN_BAR_SCALE,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = WAVE_PULSE_MS,
                    delayMillis = delayMs,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wave_bar_$index"
        )
        animated
    }
}

private fun DrawScope.drawGoldChevron(alpha: Float) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.24f, h * 0.78f)
        lineTo(w * 0.50f, h * 0.24f)
        lineTo(w * 0.76f, h * 0.78f)
    }
    drawPath(
        path = path,
        color = RelayGold.copy(alpha = alpha),
        style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawTopRightStar(alpha: Float) {
    val cx = size.width * 0.80f
    val cy = size.height * 0.25f
    val outer = size.width * 0.075f
    val inner = outer * 0.34f
    val star = Path().apply {
        moveTo(cx, cy - outer)
        quadraticTo(cx, cy, cx + outer, cy)
        quadraticTo(cx, cy, cx, cy + outer)
        quadraticTo(cx, cy, cx - outer, cy)
        quadraticTo(cx, cy, cx, cy - outer)
        close()
    }
    drawPath(path = star, color = RelayGold.copy(alpha = alpha * 0.45f))
    drawCircle(color = RelayCardWhite.copy(alpha = alpha), radius = inner, center = Offset(cx, cy))
}

private fun DrawScope.drawAudioWave(alpha: Float, scales: List<Float>) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.76f
    barOffsets.forEachIndexed { index, xOffset ->
        val x = w * (0.50f + xOffset)
        val barHeight = h * 0.34f * barBaseRatios[index] * scales[index]
        val color = if (index == 2) waveGreen else RelayCardWhite
        drawLine(
            color = color.copy(alpha = alpha),
            start = Offset(x, baseY),
            end = Offset(x, baseY - barHeight),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round
        )
    }
}
