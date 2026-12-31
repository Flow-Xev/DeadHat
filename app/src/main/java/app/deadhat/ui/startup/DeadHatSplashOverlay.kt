/*
 * DeadHat branded post-splash animation.
 */

package app.deadhat.ui.startup

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.deadhat.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DeadHatRed = Color(0xFFC4121E)
private val SplashBlack = Color(0xFF000000)

/**
 * Picks up where the platform splash (hat drop + play pulse, `splash_icon_deadhat`) leaves off:
 * the hat tilts in with a spring, the play triangle is drawn stroke-first and then filled, a red
 * glow blooms behind it and the "DeadHat" wordmark fades up. Then the overlay fades out and calls
 * [onFinished]. About 1.3s end to end.
 */
@Composable
fun DeadHatSplashOverlay(onFinished: () -> Unit) {
    val hat = remember { Animatable(0f) }
    val play = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    val word = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch { glow.animateTo(1f, tween(durationMillis = 700)) }
        hat.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
        launch { word.animateTo(1f, tween(durationMillis = 380)) }
        play.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        delay(260)
        exit.animateTo(0f, tween(durationMillis = 320))
        onFinished()
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = exit.value }
                .background(SplashBlack),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(DeadHatRed.copy(alpha = 0.45f * glow.value), Color.Transparent),
                            ),
                        radius = size.minDimension / 2f,
                    )
                }
                Image(
                    painter = painterResource(R.drawable.ic_deadhat_hat),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val p = hat.value
                                transformOrigin = TransformOrigin(0.5f, 0.62f)
                                rotationZ = -14f * (1f - p)
                                translationY = -60.dp.toPx() * (1f - p)
                                alpha = p.coerceIn(0f, 1f)
                            },
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Same coordinates as the play group in ic_deadhat_mark (108 x 108 viewport).
                    val s = size.minDimension / 108f
                    val triangle =
                        Path().apply {
                            moveTo(51.5f * s, 64f * s)
                            lineTo(51.5f * s, 81.5f * s)
                            lineTo(67f * s, 72.8f * s)
                            close()
                        }
                    val measure = PathMeasure()
                    measure.setPath(triangle, false)
                    val drawn = Path()
                    measure.getSegment(0f, measure.length * play.value, drawn, true)
                    drawPath(
                        path = drawn,
                        color = Color.White,
                        style = Stroke(width = 1.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    if (play.value > 0.85f) {
                        drawPath(path = triangle, color = Color.White.copy(alpha = ((play.value - 0.85f) / 0.15f).coerceIn(0f, 1f)))
                    }
                }
            }
            Text(
                text =
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Color(0xFFF2F2F2))) { append("Dead") }
                        withStyle(SpanStyle(color = DeadHatRed)) { append("Hat") }
                    },
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier =
                    Modifier.graphicsLayer {
                        alpha = word.value
                        translationY = 24.dp.toPx() * (1f - word.value)
                    },
            )
        }
    }
}

/**
 * Lays [DeadHatSplashOverlay] over the activity's content and removes it when it finishes.
 * Call after `setContent` (MainActivity posts it to the decor view), so the view tree owners exist.
 */
fun ComponentActivity.showDeadHatSplashOverlay() {
    val content = findViewById<ViewGroup>(android.R.id.content) ?: return
    val overlay = ComposeView(this)
    overlay.setContent {
        DeadHatSplashOverlay(onFinished = { content.post { content.removeView(overlay) } })
    }
    content.addView(
        overlay,
        ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
    )
}
