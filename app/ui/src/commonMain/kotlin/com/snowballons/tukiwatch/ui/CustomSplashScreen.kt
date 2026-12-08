package com.snowballons.tukiwatch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Brand constants, lifted verbatim from the TukiWatch splash reference.
// The splash is intentionally theme-independent: its whole identity is the
// dark night-sky backdrop with cyan/purple light, so it does not follow the
// user's palette.
// ---------------------------------------------------------------------------

private val SplashBackground = Color(0xFF0D0D10)
private val SplashBackgroundGlow = Color(0xFF17111F)
private val SplashCyan = Color(0xFF2EC4F5)
private val SplashPurple = Color(0xFF9B4DFF)
private val SplashGlowPurple = Color(0xFF7C3AED)
private val SplashDotBase = Color(0xFF3B2466)
private val SplashText = Color(0xFFEEEEEE)

/** Logo entrance / hold beats are fixed; the exit occupies the final 700 ms. */
private const val ExitDurationMs = 700f
private const val Wordmark = "TukiWatch"

/**
 * Choreographed cold-start brand moment.
 *
 * Timeline (ms), matching the reference frame-for-frame:
 *  0      particles begin drifting
 *  200    logo falls from above (1.25 s: squash, rebound, settle)
 *  250+i  "TukiWatch" letters rise, 50 ms apart, 0.95 s each
 *  1000   purple glow bursts behind the mark
 *  1050   cyan rim light fades up
 *  1700   white shine sweeps across the mark
 *  2100   loader dots fade in and start pulsing
 *  2400   mark begins its slow float
 *  exit   stage zooms to 1.3x, blurs 6 px and fades; dots leave first
 *
 * @param onFinish invoked once the splash has fully faded out.
 * @param durationMs total time the splash is on screen, including the exit.
 * @param reduceMotion renders the settled final frame and skips all motion.
 */
@Composable
fun CustomSplashScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 4000L,
    reduceMotion: Boolean = false,
) {
    var elapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(durationMs, reduceMotion) {
        if (reduceMotion) {
            delay(1400)
            onFinish()
            return@LaunchedEffect
        }

        val start = withFrameNanos { it }
        var elapsed = 0L
        while (elapsed < durationMs) {
            val now = withFrameNanos { it }
            elapsed = ((now - start) / 1_000_000L).coerceAtMost(durationMs)
            elapsedMs = elapsed
        }
        onFinish()
    }

    // Hold the settled entrance frame for the reduced-motion path.
    val t = if (reduceMotion) 2750f else elapsedMs.toFloat()
    val exitStartMs = (durationMs - ExitDurationMs.toLong()).coerceAtLeast(0L)
    val particles = remember { createParticles() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            // Swallow every pointer event while the splash covers the app.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                }
            },
    ) {
        val density = LocalDensity.current
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        val screenHeightPx = with(density) { screenHeight.toPx() }
        val px14 = with(density) { 14.dp.toPx() }

        // ---- exit ---------------------------------------------------------
        val exitT = ((t - exitStartMs) / ExitDurationMs).coerceIn(0f, 1f)
        val exitEase = cubicBezier(0.5f, 0f, 0.75f, 0f, exitT)
        // Keep the backdrop opaque while the stage zooms away, then reveal the
        // app over the last 45% (the reference fades its "app" layer in late).
        val backdropAlpha = 1f - easeOut(
            ((t - (exitStartMs + ExitDurationMs * 0.55f)) / (ExitDurationMs * 0.45f))
                .coerceIn(0f, 1f),
        )

        // ---- logo fall ----------------------------------------------------
        val fallT = ((t - 200f) / 1250f).coerceIn(0f, 1f)
        var fallAlpha = (fallT / 0.08f).coerceIn(0f, 1f)
        var fallShift = -0.85f * screenHeightPx
        var fallScaleX = 1f
        var fallScaleY = 1f
        when {
            fallT < 0.70f -> {
                val e = cubicBezier(0.5f, 0f, 0.9f, 0.6f, fallT / 0.70f)
                fallShift = -0.85f * screenHeightPx * (1f - e)
            }

            fallT < 0.85f -> {
                val e = cubicBezier(0.2f, 0.8f, 0.4f, 1f, (fallT - 0.70f) / 0.15f)
                fallShift = -px14 * e
                fallScaleX = 1.07f + (0.98f - 1.07f) * e
                fallScaleY = 0.90f + (1.03f - 0.90f) * e
            }

            else -> {
                val e = cubicBezier(0.42f, 0f, 1f, 1f, (fallT - 0.85f) / 0.15f)
                fallShift = -px14 * (1f - e)
                fallScaleX = 0.98f + (1f - 0.98f) * e
                fallScaleY = 1.03f + (1f - 1.03f) * e
            }
        }
        if (fallT <= 0f) fallAlpha = 0f

        // ---- logo float ---------------------------------------------------
        val floatShift = if (t >= 2400f) {
            val phase = ((t - 2400f) / 3600f) % 1f
            val triangle = if (phase <= 0.5f) phase / 0.5f else (1f - phase) / 0.5f
            -6f * density.density * easeInOut(triangle)
        } else {
            0f
        }

        // ---- purple glow --------------------------------------------------
        val burstT = ((t - 1000f) / 1000f).coerceIn(0f, 1f)
        var glowAlpha = when {
            t < 1000f -> 0f
            burstT < 0.4f -> easeOut(burstT / 0.4f)
            else -> 1f
        }
        var glowScale = 0.4f + 0.6f * easeOut(burstT)
        if (t >= 2100f) {
            val phase = ((t - 2100f) / 3400f) % 1f
            val triangle = if (phase <= 0.5f) phase / 0.5f else (1f - phase) / 0.5f
            val breathe = easeInOut(triangle)
            glowScale *= 1f + 0.1f * breathe
            glowAlpha *= 1f - 0.3f * breathe
        }

        // ---- cyan rim light & shine --------------------------------------
        val litAlpha = easeOut(((t - 1050f) / 900f).coerceIn(0f, 1f)) * 0.55f
        val shineP = easeInOut(((t - 1700f) / 1000f).coerceIn(0f, 1f))
        val shineActive = t in 1700f..2700f

        // ---- loader dots --------------------------------------------------
        val dotsIn = if (t < 2100f) 0f else easeOut(((t - 2100f) / 600f).coerceIn(0f, 1f))
        val dotsExit = 1f - (exitT / 0.3f).coerceIn(0f, 1f)
        val dotsAlpha = dotsIn * dotsExit

        // ---- stage exit ---------------------------------------------------
        val stageScale = 1f + 0.3f * exitEase
        val stageAlpha = 1f - exitEase
        val stageBlurDp = 6f * exitEase

        // ---- responsive sizes --------------------------------------------
        val logoWrap = minOf(screenWidth * 0.62f, screenHeight * 0.42f)
        val markWidth = logoWrap * 0.78f
        val markHeight = markWidth * (830f / 940f)
        val glowSize = logoWrap * 1.28f
        val wordmarkSize = (screenHeight.value * 0.052f).coerceIn(26f, 40f).sp
        val wordmarkGap = logoWrap * 0.07f

        // ---- background + particles --------------------------------------
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    0f to SplashBackgroundGlow,
                    0.6f to SplashBackground,
                    1f to SplashBackground,
                    center = Offset(size.width * 0.5f, size.height * 0.38f),
                    radius = size.width * 1.05f,
                ),
                alpha = backdropAlpha,
            )

            particles.forEach { particle ->
                val local = t / 1000f - particle.delaySeconds
                if (local >= 0f) {
                    val phase = (local / particle.durationSeconds) % 1f
                    val envelope = when {
                        phase < 0.15f -> phase / 0.15f
                        phase > 0.85f -> (1f - phase) / 0.15f
                        else -> 1f
                    }
                    val alpha = envelope * particle.opacity * backdropAlpha
                    if (alpha > 0.001f) {
                        drawCircle(
                            color = if (particle.purple) SplashPurple else SplashCyan,
                            radius = particle.sizeDp.dp.toPx() / 2f,
                            center = Offset(
                                x = particle.left * size.width +
                                    particle.driftDp.dp.toPx() * phase,
                                y = size.height - size.height * 0.95f * phase,
                            ),
                            alpha = alpha,
                        )
                    }
                }
            }
        }

        // ---- stage -------------------------------------------------------
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer {
                        translationY = -0.06f * size.height
                        scaleX = stageScale
                        scaleY = stageScale
                        alpha = stageAlpha
                    }
                    .then(
                        if (stageBlurDp > 0.05f) {
                            Modifier.blur(stageBlurDp.dp, BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Box(Modifier.size(logoWrap), contentAlignment = Alignment.Center) {
                    // Purple burst / breathe, larger than the logo-wrap.
                    Canvas(
                        Modifier
                            .size(glowSize)
                            .graphicsLayer {
                                alpha = glowAlpha
                                scaleX = glowScale
                                scaleY = glowScale
                            },
                    ) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                0f to SplashGlowPurple.copy(alpha = 0.6f),
                                0.42f to SplashGlowPurple.copy(alpha = 0.2f),
                                0.7f to Color.Transparent,
                                1f to Color.Transparent,
                                center = center,
                                radius = size.minDimension / 2f,
                            ),
                            radius = size.minDimension / 2f,
                            center = center,
                        )
                    }

                    // Falling, squashing, floating mark.
                    Box(
                        Modifier
                            .size(markWidth, markHeight)
                            .graphicsLayer {
                                translationY = fallShift + floatShift
                                scaleX = fallScaleX
                                scaleY = fallScaleY
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                alpha = fallAlpha
                            },
                    ) {
                        // Cyan rim light: a blurred duplicate sits exactly under
                        // the sharp mark, so on platforms without blur support it
                        // is simply hidden by the mark above it.
                        Canvas(
                            Modifier
                                .matchParentSize()
                                .blur(16.dp, BlurredEdgeTreatment.Unbounded),
                        ) {
                            drawTukiMark(SplashCyan, alpha = litAlpha)
                        }

                        // Sharp mark + masked shine sweep.
                        Canvas(
                            Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    compositingStrategy = CompositingStrategy.Offscreen
                                },
                        ) {
                            drawTukiMark(
                                color = SplashCyan,
                                shine = if (shineActive) shineP else null,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(wordmarkGap))

                Wordmark(
                    t = t,
                    screenHeightPx = screenHeightPx,
                    fontSize = wordmarkSize,
                )
            }
        }

        // ---- loader dots -------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = screenHeight * 0.09f),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.graphicsLayer { alpha = dotsAlpha },
            ) {
                repeat(3) { index ->
                    val local = t - (2200f + index * 250f)
                    val pulse = if (local < 0f) {
                        0f
                    } else {
                        val phase = (local / 1500f) % 1f
                        val triangle = if (phase <= 0.4f) {
                            phase / 0.4f
                        } else {
                            (1f - phase) / 0.6f
                        }
                        easeInOut(triangle)
                    }
                    Box(
                        Modifier
                            .size(9.dp)
                            .graphicsLayer {
                                scaleX = 1f + 0.35f * pulse
                                scaleY = 1f + 0.35f * pulse
                            }
                            .background(
                                lerp(SplashDotBase, SplashPurple, pulse),
                                CircleShape,
                            ),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Wordmark
// ---------------------------------------------------------------------------

@Composable
private fun Wordmark(
    t: Float,
    screenHeightPx: Float,
    fontSize: TextUnit,
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics { contentDescription = Wordmark },
    ) {
        // One span per letter, each rising from below on its own 50 ms delay.
        Wordmark.forEachIndexed { index, letter ->
            val progress = ((t - (250f + index * 50f)) / 950f).coerceIn(0f, 1f)
            val eased = cubicBezier(0.16f, 1f, 0.3f, 1f, progress)
            val alpha = cubicBezier(
                0.16f,
                1f,
                0.3f,
                1f,
                (progress / 0.25f).coerceIn(0f, 1f),
            )
            val rise = (1f - eased) * 0.85f * screenHeightPx
            val scaleY = 1f + 0.4f * (1f - eased)
            val blurPx = 10f * (1f - eased)

            Text(
                text = letter.toString(),
                color = SplashText,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .graphicsLayer {
                        translationY = rise
                        this.scaleY = scaleY
                        this.alpha = alpha
                    }
                    .then(
                        if (blurPx > 0.15f) {
                            Modifier.blur(blurPx.dp, BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// The mark
// ---------------------------------------------------------------------------

/**
 * Draws the flat TukiWatch mark in the reference viewBox (-20 -20 940 830).
 *
 * When [shine] is non-null (0..1) a skewed white gradient band sweeps across
 * the mark using [BlendMode.SrcAtop], which clips the sweep to the mark's own
 * alpha without needing an SVG mask. The caller must place this in an
 * offscreen layer for that blend mode to be bounded to the mark.
 */
private fun DrawScope.drawTukiMark(
    color: Color,
    alpha: Float = 1f,
    shine: Float? = null,
) {
    val scale = size.width / 940f
    withTransform({
        translate(left = 20f * scale, top = 20f * scale)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        val solid = color.copy(alpha = alpha)

        // Top bar
        drawRoundRect(
            color = solid,
            topLeft = Offset(0f, 30f),
            size = Size(470f, 135f),
            cornerRadius = CornerRadius(60f),
        )

        // Chevron
        val chevron = Path().apply {
            moveTo(480f, 80f)
            lineTo(850f, 410f)
            lineTo(500f, 750f)
        }
        drawPath(
            path = chevron,
            color = solid,
            style = Stroke(width = 115f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Middle, third and bottom bars
        drawRoundRect(
            color = solid,
            topLeft = Offset(180f, 200f),
            size = Size(285f, 130f),
            cornerRadius = CornerRadius(50f),
        )
        drawRoundRect(
            color = solid,
            topLeft = Offset(5f, 365f),
            size = Size(460f, 135f),
            cornerRadius = CornerRadius(60f),
        )
        drawRoundRect(
            color = solid,
            topLeft = Offset(10f, 545f),
            size = Size(455f, 130f),
            cornerRadius = CornerRadius(55f),
        )

        // Play triangle
        val play = Path().apply {
            moveTo(510f, 330f)
            quadraticTo(510f, 320f, 520f, 325f)
            lineTo(640f, 395f)
            quadraticTo(650f, 405f, 640f, 415f)
            lineTo(520f, 490f)
            quadraticTo(510f, 495f, 510f, 485f)
            close()
        }
        drawPath(path = play, color = solid)

        if (shine != null) {
            val bandAlpha = when {
                shine < 0.15f -> shine / 0.15f
                shine > 0.85f -> (1f - shine) / 0.15f
                else -> 1f
            }
            val bandX = -500f + 1800f * shine
            rotate(degrees = -20f, pivot = Offset(470f, 415f)) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.White.copy(alpha = 0f),
                        0.5f to Color.White.copy(alpha = 0.9f),
                        1f to Color.White.copy(alpha = 0f),
                        startX = bandX,
                        endX = bandX + 240f,
                    ),
                    topLeft = Offset(bandX, -60f),
                    size = Size(240f, 900f),
                    alpha = bandAlpha,
                    blendMode = BlendMode.SrcAtop,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Particles
// ---------------------------------------------------------------------------

private data class Particle(
    val left: Float,
    val sizeDp: Float,
    val purple: Boolean,
    val durationSeconds: Float,
    val delaySeconds: Float,
    val opacity: Float,
    val driftDp: Float,
)

/** Deterministic particle field so every cold start looks identical. */
private fun createParticles(): List<Particle> {
    val random = Random(0x7A9C31)
    return List(18) {
        Particle(
            left = random.nextFloat(),
            sizeDp = 2f + random.nextFloat() * 3f,
            purple = random.nextFloat() > 0.5f,
            durationSeconds = 6f + random.nextFloat() * 6f,
            delaySeconds = random.nextFloat() * 5f,
            opacity = 0.25f + random.nextFloat() * 0.4f,
            driftDp = (random.nextFloat() - 0.5f) * 60f,
        )
    }
}

// ---------------------------------------------------------------------------
// Easing
// ---------------------------------------------------------------------------

/** CSS cubic-bezier(x1, y1, x2, y2) with the usual (0,0) / (1,1) endpoints. */
private fun cubicBezier(x1: Float, y1: Float, x2: Float, y2: Float, t: Float): Float {
    if (t <= 0f) return 0f
    if (t >= 1f) return 1f

    var low = 0f
    var high = 1f
    var mid = t
    repeat(24) {
        mid = (low + high) * 0.5f
        if (bezierAxis(x1, x2, mid) < t) low = mid else high = mid
    }
    return bezierAxis(y1, y2, mid)
}

private fun bezierAxis(a1: Float, a2: Float, t: Float): Float {
    val inverse = 1f - t
    return 3f * inverse * inverse * t * a1 +
        3f * inverse * t * t * a2 +
        t * t * t
}

private fun easeOut(t: Float): Float = cubicBezier(0f, 0f, 0.58f, 1f, t)

private fun easeInOut(t: Float): Float = cubicBezier(0.42f, 0f, 0.58f, 1f, t)
