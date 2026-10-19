package io.github.halilozel1903.timeline

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.core.StepDescriptions
import io.github.halilozel1903.timeline.core.StepState

/** The direction a [Timeline] runs in. */
public enum class TimelineOrientation {
    /** Top to bottom, in a lazy column. */
    Vertical,

    /** Start to end, in a lazy row. */
    Horizontal,
}

/** What marks each item on the line. */
@Immutable
public sealed interface TimelineIndicator {
    /** A small dot: filled when reached, an outline when upcoming. */
    public data object Dot : TimelineIndicator

    /** A circle with an icon, tinted for the item's state. */
    public data class Icon(val imageVector: ImageVector) : TimelineIndicator

    /**
     * A circle with a number: [value], or the item's position (starting at 1) when it is `null`. Done items show a
     * check mark when [checkWhenDone] is true, and errors show an exclamation mark.
     */
    public data class Number(val value: Int? = null, val checkWhenDone: Boolean = true) : TimelineIndicator

    /** Anything you draw. It is centered in a box of the indicator size and gets the item's state. */
    public class Custom(public val content: @Composable (state: StepState) -> Unit) : TimelineIndicator
}

/** How a connector line is drawn. */
@Immutable
public sealed interface LinePattern {
    /** A continuous line. */
    public data object Solid : LinePattern

    /** Dashes [dash] long with [gap] between them. */
    public data class Dashed(val dash: Dp = 6.dp, val gap: Dp = 5.dp) : LinePattern
}

/**
 * How connectors between items are drawn. The reached part of a link (between two reached items, or up to the
 * progress) uses [reachedPattern] and the done color, or [gradient] when it is set; the rest uses
 * [pendingPattern] and the track color. A link into an error item is drawn in the error color.
 *
 * @param thickness the width of the line.
 * @param gradient colors spread along the whole timeline, from the first item to the last, for the reached part.
 * @param gap the space between an indicator and the line.
 */
@Immutable
public class ConnectorStyle(
    public val thickness: Dp = 2.dp,
    public val reachedPattern: LinePattern = LinePattern.Solid,
    public val pendingPattern: LinePattern = LinePattern.Solid,
    public val gradient: List<Color>? = null,
    public val gap: Dp = 4.dp,
    public val cap: StrokeCap = StrokeCap.Round,
) {
    /** A copy with some values replaced. */
    public fun copy(
        thickness: Dp = this.thickness,
        reachedPattern: LinePattern = this.reachedPattern,
        pendingPattern: LinePattern = this.pendingPattern,
        gradient: List<Color>? = this.gradient,
        gap: Dp = this.gap,
        cap: StrokeCap = this.cap,
    ): ConnectorStyle = ConnectorStyle(thickness, reachedPattern, pendingPattern, gradient, gap, cap)

    override fun equals(other: Any?): Boolean = other is ConnectorStyle && thickness == other.thickness &&
        reachedPattern == other.reachedPattern && pendingPattern == other.pendingPattern &&
        gradient == other.gradient && gap == other.gap && cap == other.cap

    override fun hashCode(): Int {
        var result = thickness.hashCode()
        result = 31 * result + reachedPattern.hashCode()
        result = 31 * result + pendingPattern.hashCode()
        result = 31 * result + (gradient?.hashCode() ?: 0)
        result = 31 * result + gap.hashCode()
        return 31 * result + cap.hashCode()
    }
}

/**
 * The colors of a timeline or stepper. Indicators use [indicator] as their fill and [onIndicator] for icons and
 * numbers; dots, labels and connectors use [accent].
 */
@Immutable
public class TimelineColors(
    public val done: Color,
    public val active: Color,
    public val upcoming: Color,
    public val error: Color,
    public val track: Color,
    public val onDone: Color,
    public val onActive: Color,
    public val onUpcoming: Color,
    public val onError: Color,
    public val upcomingContainer: Color,
) {
    /** The fill of an icon or number indicator in [state]. */
    public fun indicator(state: StepState): Color = when (state) {
        StepState.Done -> done
        StepState.Active -> active
        StepState.Upcoming -> upcomingContainer
        StepState.Error -> error
    }

    /** The color of the icon or number on an indicator in [state]. */
    public fun onIndicator(state: StepState): Color = when (state) {
        StepState.Done -> onDone
        StepState.Active -> onActive
        StepState.Upcoming -> onUpcoming
        StepState.Error -> onError
    }

    /** The color that stands for [state]: dots, outlines and the pulse. */
    public fun accent(state: StepState): Color = when (state) {
        StepState.Done -> done
        StepState.Active -> active
        StepState.Upcoming -> upcoming
        StepState.Error -> error
    }

    /** A copy with some colors replaced. */
    public fun copy(
        done: Color = this.done,
        active: Color = this.active,
        upcoming: Color = this.upcoming,
        error: Color = this.error,
        track: Color = this.track,
        onDone: Color = this.onDone,
        onActive: Color = this.onActive,
        onUpcoming: Color = this.onUpcoming,
        onError: Color = this.onError,
        upcomingContainer: Color = this.upcomingContainer,
    ): TimelineColors = TimelineColors(
        done, active, upcoming, error, track, onDone, onActive, onUpcoming, onError, upcomingContainer,
    )

    override fun equals(other: Any?): Boolean = other is TimelineColors && done == other.done &&
        active == other.active && upcoming == other.upcoming && error == other.error && track == other.track &&
        onDone == other.onDone && onActive == other.onActive && onUpcoming == other.onUpcoming &&
        onError == other.onError && upcomingContainer == other.upcomingContainer

    override fun hashCode(): Int = listOf(
        done, active, upcoming, error, track, onDone, onActive, onUpcoming, onError, upcomingContainer,
    ).hashCode()
}

/**
 * The sizes of a [Timeline].
 *
 * @param indicatorSize the size of icon and number indicators, and the width of the line's column.
 * @param dotSize the size of [TimelineIndicator.Dot].
 * @param indicatorOffset vertical timelines: the space above each indicator, to line it up with the first line of
 *   the content.
 * @param contentSpacing the space between the line and the content.
 * @param itemSpacing vertical timelines: the space after each item's content.
 * @param oppositeFraction the share of the width the opposite slot gets in a one sided vertical timeline.
 * @param horizontalItemWidth horizontal timelines: the width of each item.
 * @param horizontalStartHeight horizontal timelines: the height of the area above the line, used by the opposite
 *   slot and by start side content. Items in a lazy row can't share a measured height, so it is fixed.
 */
@Immutable
public class TimelineSizes(
    public val indicatorSize: Dp = 28.dp,
    public val dotSize: Dp = 14.dp,
    public val indicatorOffset: Dp = 0.dp,
    public val contentSpacing: Dp = 16.dp,
    public val itemSpacing: Dp = 24.dp,
    public val oppositeFraction: Float = 0.3f,
    public val horizontalItemWidth: Dp = 136.dp,
    public val horizontalStartHeight: Dp = 48.dp,
) {
    override fun equals(other: Any?): Boolean = other is TimelineSizes && indicatorSize == other.indicatorSize &&
        dotSize == other.dotSize && indicatorOffset == other.indicatorOffset &&
        contentSpacing == other.contentSpacing && itemSpacing == other.itemSpacing &&
        oppositeFraction == other.oppositeFraction && horizontalItemWidth == other.horizontalItemWidth &&
        horizontalStartHeight == other.horizontalStartHeight

    override fun hashCode(): Int = listOf(
        indicatorSize, dotSize, indicatorOffset, contentSpacing, itemSpacing, oppositeFraction,
        horizontalItemWidth, horizontalStartHeight,
    ).hashCode()
}

/** Defaults for [Timeline] and [Stepper]. */
public object TimelineDefaults {

    /** Colors from the Material 3 color scheme: primary for done and active, error for errors, outlines for upcoming. */
    @Composable
    public fun colors(
        done: Color = MaterialTheme.colorScheme.primary,
        active: Color = MaterialTheme.colorScheme.primary,
        upcoming: Color = MaterialTheme.colorScheme.outline,
        error: Color = MaterialTheme.colorScheme.error,
        track: Color = MaterialTheme.colorScheme.outlineVariant,
        onDone: Color = MaterialTheme.colorScheme.onPrimary,
        onActive: Color = MaterialTheme.colorScheme.onPrimary,
        onUpcoming: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        onError: Color = MaterialTheme.colorScheme.onError,
        upcomingContainer: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ): TimelineColors = TimelineColors(
        done, active, upcoming, error, track, onDone, onActive, onUpcoming, onError, upcomingContainer,
    )

    /** The default sizes. */
    public fun sizes(): TimelineSizes = TimelineSizes()

    /** A solid line. */
    public fun connector(thickness: Dp = 2.dp, gap: Dp = 4.dp): ConnectorStyle =
        ConnectorStyle(thickness = thickness, gap = gap)

    /** A dashed line; with [pendingOnly] the reached part stays solid and only the part still to come is dashed. */
    public fun dashedConnector(
        thickness: Dp = 2.dp,
        dash: Dp = 6.dp,
        dashGap: Dp = 5.dp,
        pendingOnly: Boolean = true,
        gap: Dp = 4.dp,
    ): ConnectorStyle {
        val dashed = LinePattern.Dashed(dash, dashGap)
        return ConnectorStyle(
            thickness = thickness,
            reachedPattern = if (pendingOnly) LinePattern.Solid else dashed,
            pendingPattern = dashed,
            gap = gap,
        )
    }

    /** A line whose reached part runs through [colors] from the first item to the last. */
    public fun gradientConnector(
        colors: List<Color>,
        thickness: Dp = 3.dp,
        pendingPattern: LinePattern = LinePattern.Solid,
        gap: Dp = 4.dp,
    ): ConnectorStyle {
        require(colors.isNotEmpty()) { "A gradient connector needs at least one color" }
        return ConnectorStyle(thickness = thickness, pendingPattern = pendingPattern, gradient = colors, gap = gap)
    }

    /** English descriptions for accessibility services. Pass your own [StepDescriptions] to translate them. */
    public fun descriptions(): StepDescriptions = StepDescriptions()
}
