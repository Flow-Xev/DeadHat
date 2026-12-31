/*
 * DeadHat branded post-splash animation.
 */

package app.deadhat.ui.startup

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.deadhat.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DEADHAT_RED = Color(0xFFC4121E)
private val SPLASH_BLACK = Color(0xFF000000)

/**
 * The platform splash (`splash_icon_deadhat` -> `splash_hat_frame`) is this same hat image baked at
 * exactly 143dp in the middle of its 288dp frame, so the hand-off is pixel-identical: no jump.
 * Change both together.
 */
private val LOGO_SIZE = 143.dp

/** Centre of the play triangle inside `deadhat_logo_play`, as a fraction of the image. */
private val PLAY_PIVOT = TransformOrigin(0.554f, 0.652f)

/** Where the play mark starts, in logo widths left of its spot (well off a phone screen). */
private const val RUN_FROM = -3.4f

/** The brim rises to the right at about this slope, so the mark runs in along it. */
private const val BRIM_SLOPE = 0.39f

/** Degrees the mark rolls per logo width travelled. */
private const val ROLL_PER_WIDTH = 105f

/** How far the logo zooms through the screen on exit (multiples of its size). */
private const val ZOOM_REACH = 9f

/** Ghost copies trailing the mark while it runs, and how far apart (seconds of velocity). */
private const val TRAIL_COPIES = 4
private const val TRAIL_STEP = 0.018f

/**
 * Takes over from the platform splash on its first frame. The platform splash (`splash_icon_deadhat`) shows
 * the hat alone, no name, no play mark; the overlay then plays the full launch, about 2.8s:
 *  1. Breathe: the hat eases back while a red glow builds behind it.
 *  2. Run-in: the play triangle comes running from off-screen along the line of the brim, rolling
 *     as it goes with a motion trail, overshoots its spot and springs back into place.
 *  3. Impact: the mark punches, the hat kicks and the glow flares.
 *  4. Shine: a light sweep glints across the whole logo (clipped to the artwork).
 *  5. Reveal: the logo rushes toward the camera and fades while the black falls away, opening
 *     straight onto the app underneath.
 * Then [onFinished].
 */
@Composable
fun DeadHatSplashOverlay(
    isReady: () -> Boolean = { true },
    onFirstFrame: () -> Unit = {},
    onFinished: () -> Unit,
) {
    val settle = remember { Animatable(1f) }
    val glow = remember { Animatable(0f) }
    val run = remember { Animatable(RUN_FROM) }
    val pulse = remember { Animatable(1f) }
    val shine = remember { Animatable(0f) }
    val zoom = remember { Animatable(0f) }
    val backdrop = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Our first frame (the still hat, identical to the platform splash) is on screen after this,
        // so the platform splash can go and the motion starts at once. Content keeps loading behind;
        // only the reveal waits for it.
        withFrameNanos { }
        onFirstFrame()
        val startedAt = System.currentTimeMillis()

        // 1. Breathe (0-450ms)
        launch { glow.animateTo(0.7f, tween(durationMillis = 450, easing = LinearOutSlowInEasing)) }
        launch { settle.animateTo(0.94f, tween(durationMillis = 450, easing = FastOutSlowInEasing)) }
        delay(250)

        // 2. Run-in (~1s, spring overshoot then settle)
        var landed = false
        run.animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow),
        ) {
            // 3. Impact the first time the mark reaches its spot.
            if (!landed && value >= 0f) {
                landed = true
                launch {
                    pulse.animateTo(1.22f, tween(durationMillis = 110, easing = FastOutSlowInEasing))
                    pulse.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    settle.animateTo(0.99f, tween(durationMillis = 90))
                    settle.animateTo(0.95f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
                }
                launch {
                    glow.animateTo(1f, tween(durationMillis = 120))
                    glow.animateTo(0.75f, tween(durationMillis = 500))
                }
            }
        }

        // 4. Shine (~700ms)
        delay(80)
        shine.animateTo(1f, tween(durationMillis = 700, easing = LinearOutSlowInEasing))
        delay(120)

        // Content not drawn yet? Keep the glow breathing (never a frozen frame) until it is,
        // capped so a stalled start can't hide the app.
        if (!isReady()) {
            val breathing: Job =
                launch {
                    glow.animateTo(
                        0.5f,
                        infiniteRepeatable(tween(durationMillis = 700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    )
                }
            while (!isReady() && System.currentTimeMillis() - startedAt < 4_000L) delay(16)
            breathing.cancel()
        }

        // 5. Reveal (~550ms)
        launch { zoom.animateTo(1f, tween(durationMillis = 520, easing = FastOutLinearInEasing)) }
        delay(130)
        backdrop.animateTo(0f, tween(durationMillis = 400, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // The black backdrop fades on its own, so the app shows through behind the zooming logo.
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = SPLASH_BLACK.copy(alpha = backdrop.value))
        }
        Box(
            modifier =
                Modifier
                    .size(LOGO_SIZE)
                    .graphicsLayer {
                        val z = zoom.value
                        val s = settle.value * (1f + ZOOM_REACH * z * z)
                        scaleX = s
                        scaleY = s
                        alpha = (1f - z * 1.15f).coerceIn(0f, 1f)
                    },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.6f
                            scaleY = 1.6f
                        },
            ) {
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            colors = listOf(DEADHAT_RED.copy(alpha = 0.42f * glow.value), Color.Transparent),
                        ),
                    radius = size.minDimension / 2f,
                )
            }
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            val p = shine.value
                            if (p > 0f && p < 1f) {
                                val w = size.width
                                val x = -0.5f * w + 2f * w * p
                                drawRect(
                                    brush =
                                        Brush.linearGradient(
                                            colors =
                                                listOf(
                                                    Color.Transparent,
                                                    Color.White.copy(alpha = 0.55f),
                                                    Color.Transparent,
                                                ),
                                            start = Offset(x - 0.22f * w, 0f),
                                            end = Offset(x + 0.22f * w, size.height),
                                        ),
                                    blendMode = BlendMode.SrcAtop,
                                )
                            }
                        },
            ) {
                Image(
                    painter = painterResource(R.drawable.deadhat_logo_hat),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
                val playPainter = painterResource(R.drawable.deadhat_logo_play)
                // Motion trail: fading copies behind the mark, spaced by its current speed.
                for (i in TRAIL_COPIES downTo 1) {
                    Image(
                        painter = playPainter,
                        contentDescription = null,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val lag = (run.value - run.velocity * TRAIL_STEP * i).coerceAtMost(0f)
                                    val speed = (kotlin.math.abs(run.velocity) / 6f).coerceIn(0f, 1f)
                                    transformOrigin = PLAY_PIVOT
                                    translationX = lag * size.width
                                    translationY = -BRIM_SLOPE * lag * size.width
                                    rotationZ = ROLL_PER_WIDTH * lag
                                    alpha = speed * 0.32f * (1f - i / (TRAIL_COPIES + 1f))
                                },
                    )
                }
                Image(
                    painter = playPainter,
                    contentDescription = null,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val x = run.value
                                transformOrigin = PLAY_PIVOT
                                translationX = x * size.width
                                translationY = -BRIM_SLOPE * x * size.width
                                rotationZ = ROLL_PER_WIDTH * x
                                scaleX = pulse.value
                                scaleY = pulse.value
                            },
                )
            }
        }
    }
}

/**
 * Lays [DeadHatSplashOverlay] over the activity's content and removes it when it finishes.
 * Call after `setContent` (MainActivity posts it to the decor view), so the view tree owners exist.
 */
fun ComponentActivity.showDeadHatSplashOverlay(
    isReady: () -> Boolean = { true },
    onFirstFrame: () -> Unit = {},
) {
    val content = findViewById<ViewGroup>(android.R.id.content) ?: return
    val overlay = ComposeView(this)
    overlay.setContent {
        DeadHatSplashOverlay(
            isReady = isReady,
            onFirstFrame = onFirstFrame,
            onFinished = { content.post { content.removeView(overlay) } },
        )
    }
    content.addView(
        overlay,
        ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
    )
}
