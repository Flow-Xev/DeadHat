/*
 * DeadHat branded loading indicator.
 */

package app.deadhat.ui.components.shared

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.deadhat.R

private val LoaderRed = Color(0xFFC4121E)

/**
 * The DeadHat mark breathing inside a spinning blood-red arc, over a soft glow. Replaces the
 * generic progress indicators on full-surface and inline loading states.
 */
@Composable
fun DeadHatLoader(
    modifier: Modifier = Modifier,
    dimension: Dp = 56.dp,
) {
    val transition = rememberInfiniteTransition(label = "deadhat-loader")
    val pulse by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1100, easing = LinearEasing)),
        label = "sweep",
    )
    Box(
        modifier = modifier.size(dimension).semantics { contentDescription = "Loading" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.06f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            drawCircle(
                brush = Brush.radialGradient(listOf(LoaderRed.copy(alpha = 0.28f * pulse), Color.Transparent)),
                radius = size.minDimension / 2f,
            )
            drawArc(
                color = LoaderRed.copy(alpha = 0.22f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = LoaderRed,
                startAngle = sweep,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Image(
            painter = painterResource(R.drawable.deadhat_splash_logo),
            contentDescription = null,
            modifier =
                Modifier
                    .fillMaxSize(0.86f)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    },
        )
    }
}
