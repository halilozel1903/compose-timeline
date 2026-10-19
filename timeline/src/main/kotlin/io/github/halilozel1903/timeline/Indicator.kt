package io.github.halilozel1903.timeline

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.core.PulseMath
import io.github.halilozel1903.timeline.core.StepState

/**
 * Draws [indicator] for an item in [state], [size] square. Active items get a pulsing halo (a still one when
 * [pulse] is false or the user turned animations off). [number] is the item's position, starting at 1.
 */
@Composable
internal fun TimelineIndicatorView(
    indicator: TimelineIndicator,
    state: StepState,
    number: Int,
    colors: TimelineColors,
    size: Dp,
    dotSize: Dp,
    pulse: Boolean,
    modifier: Modifier = Modifier,
) {
    val container by animateColorAsState(colors.indicator(state), label = "indicator")
    val onContainer by animateColorAsState(colors.onIndicator(state), label = "onIndicator")
    val accent by animateColorAsState(colors.accent(state), label = "accent")
    val haloSize = if (indicator is TimelineIndicator.Dot) dotSize else size
    Box(
        modifier = modifier
            .size(size)
            .halo(active = state == StepState.Active, color = colors.active, base = haloSize, animate = pulse),
        contentAlignment = Alignment.Center,
    ) {
        when (indicator) {
            TimelineIndicator.Dot -> Canvas(Modifier.size(dotSize)) {
                val radius = this.size.minDimension / 2
                when (state) {
                    StepState.Upcoming -> {
                        val stroke = 2.dp.toPx()
                        drawCircle(colors.upcomingContainer, radius)
                        drawCircle(accent, radius - stroke / 2, style = Stroke(stroke))
                    }
                    StepState.Active -> {
                        drawCircle(accent, radius)
                        drawCircle(onContainer, radius * 0.4f)
                    }
                    else -> drawCircle(accent, radius)
                }
            }
            is TimelineIndicator.Icon -> Circle(container) {
                Image(
                    imageVector = indicator.imageVector,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(onContainer),
                    modifier = Modifier.size(size * 0.58f),
                )
            }
            is TimelineIndicator.Number -> Circle(container) {
                when {
                    state == StepState.Done && indicator.checkWhenDone -> CheckMark(onContainer, Modifier.size(size * 0.5f))
                    state == StepState.Error -> Text(
                        "!",
                        color = onContainer,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    else -> Text(
                        (indicator.value ?: number).toString(),
                        color = onContainer,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            is TimelineIndicator.Custom -> indicator.content(state)
        }
    }
}

@Composable
private fun Circle(color: Color, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(color, CircleShape), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun CheckMark(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.52f)
            lineTo(w * 0.40f, h * 0.80f)
            lineTo(w * 0.88f, h * 0.24f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** A ring behind an active indicator that grows and fades, or holds still when animations are off. */
@Composable
private fun Modifier.halo(active: Boolean, color: Color, base: Dp, animate: Boolean): Modifier {
    if (!active) return this
    val animated = animate && !animationsDisabled()
    return if (animated) {
        val transition = rememberInfiniteTransition(label = "pulse")
        val fraction = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1_400, easing = LinearEasing), RepeatMode.Restart),
            label = "pulseFraction",
        )
        drawBehind {
            val frame = PulseMath.frame(fraction.value)
            drawCircle(color.copy(alpha = frame.alpha), radius = base.toPx() / 2 * frame.scale, center = Offset(size.width / 2, size.height / 2))
        }
    } else {
        drawBehind {
            val frame = PulseMath.still()
            drawCircle(color.copy(alpha = frame.alpha), radius = base.toPx() / 2 * frame.scale, center = Offset(size.width / 2, size.height / 2))
        }
    }
}
