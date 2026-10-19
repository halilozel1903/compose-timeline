package io.github.halilozel1903.timeline

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.halilozel1903.timeline.core.Span
import io.github.halilozel1903.timeline.core.StepState
import io.github.halilozel1903.timeline.core.TimelineMath

/**
 * One half of a link drawn inside an item: [span] along the line, [fill] of it reached, covering `tStart..tEnd`
 * of the link after item [link].
 */
internal class LinkHalf(
    val span: Span,
    val fill: Float,
    val link: Int,
    val tStart: Float,
    val tEnd: Float,
    val intoError: Boolean,
)

/** Picks the color at [position] (`0..1`) of evenly spaced [colors]. */
internal fun sampleGradient(colors: List<Color>, position: Float): Color {
    val stop = TimelineMath.stopAt(position, colors.size)
    return lerp(colors[stop.lower], colors[stop.upper], stop.fraction)
}

/** The fill of every link in a timeline of [states], from [progress] when it is set or from the states. */
internal fun linkFills(states: List<StepState>, progress: Float?): FloatArray =
    FloatArray((states.size - 1).coerceAtLeast(0)) { link ->
        if (progress != null) TimelineMath.linkFill(link, progress) else TimelineMath.linkFill(states[link], states[link + 1])
    }

/**
 * Draws one half of a link along a line at [cross] (the x of a vertical line or the y of a horizontal one).
 * [mirror] flips horizontal lines for right-to-left layouts.
 */
internal fun DrawScope.drawLinkHalf(
    half: LinkHalf,
    count: Int,
    vertical: Boolean,
    cross: Float,
    mirror: Boolean,
    style: ConnectorStyle,
    colors: TimelineColors,
) {
    val thickness = style.thickness.toPx()
    fun point(along: Float): Offset = when {
        vertical -> Offset(cross, along)
        mirror -> Offset(size.width - along, cross)
        else -> Offset(along, cross)
    }
    val (filled, pending) = TimelineMath.split(half.span, half.fill)
    if (pending != null) {
        drawPattern(pending, style.pendingPattern, SolidColor(colors.track), thickness, style, ::point)
    }
    if (filled != null) {
        val brush = when {
            half.intoError -> SolidColor(colors.error)
            style.gradient != null -> {
                val reachedT = half.tStart + (half.tEnd - half.tStart) * half.fill
                val from = sampleGradient(style.gradient, TimelineMath.gradientPosition(half.link, half.tStart, count))
                val to = sampleGradient(style.gradient, TimelineMath.gradientPosition(half.link, reachedT, count))
                Brush.linearGradient(listOf(from, to), start = point(filled.start), end = point(filled.end))
            }
            else -> SolidColor(colors.done)
        }
        drawPattern(filled, style.reachedPattern, brush, thickness, style, ::point)
    }
}

/** Draws [span] (positions along the line, mapped to the canvas by [point]) in [pattern]. */
internal fun DrawScope.drawPattern(
    span: Span,
    pattern: LinePattern,
    brush: Brush,
    thickness: Float,
    style: ConnectorStyle,
    point: (Float) -> Offset,
) {
    when (pattern) {
        LinePattern.Solid -> drawLine(brush, point(span.start), point(span.end), thickness, style.cap)
        is LinePattern.Dashed -> TimelineMath.dashes(span, pattern.dash.toPx(), pattern.gap.toPx()).forEach { dash ->
            drawLine(brush, point(dash.start), point(dash.end), thickness, style.cap)
        }
    }
}
