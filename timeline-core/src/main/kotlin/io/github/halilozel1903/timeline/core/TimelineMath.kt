package io.github.halilozel1903.timeline.core

import kotlin.math.floor

/**
 * The layout and drawing math behind `Timeline`. Everything is in pixels and has no Android or Compose dependency,
 * so it is easy to unit test and to reuse in other UI toolkits.
 *
 * A *link* is the connector between item `i` and item `i + 1`; it is drawn in two halves, the first inside item `i`
 * (after its indicator) and the second inside item `i + 1` (before its indicator). *Progress* is measured in steps:
 * `0` is the first item, `2.5` is halfway between the third and the fourth.
 */
public object TimelineMath {

    /**
     * The state of the item at [index] when [currentIndex] is the active one: earlier items are done, later ones
     * upcoming. Indices in [errorIndices] are errors; with [completed] every other item is done.
     */
    public fun stateOf(
        index: Int,
        currentIndex: Int,
        errorIndices: Set<Int> = emptySet(),
        completed: Boolean = false,
    ): StepState = when {
        index in errorIndices -> StepState.Error
        completed || index < currentIndex -> StepState.Done
        index == currentIndex -> StepState.Active
        else -> StepState.Upcoming
    }

    /** [stateOf] for each of [count] items. */
    public fun statesOf(
        count: Int,
        currentIndex: Int,
        errorIndices: Set<Int> = emptySet(),
        completed: Boolean = false,
    ): List<StepState> = List(count.coerceAtLeast(0)) { stateOf(it, currentIndex, errorIndices, completed) }

    /** The side the content of the item at [index] goes on. */
    public fun sideOf(index: Int, contentSide: ContentSide): Side = when (contentSide) {
        ContentSide.Start -> Side.Start
        ContentSide.End -> Side.End
        ContentSide.Alternate -> if (index % 2 == 0) Side.End else Side.Start
    }

    /**
     * The share of a vertical item's width (without the line) that the start side gets. One sided items give all of
     * it to the content side. With [hasOpposite] the opposite slot gets [oppositeFraction]; alternating items split
     * evenly so the line stays centered.
     */
    public fun startFraction(contentSide: ContentSide, hasOpposite: Boolean, oppositeFraction: Float = 0.3f): Float {
        val opposite = oppositeFraction.coerceIn(0f, 1f)
        return when (contentSide) {
            ContentSide.Alternate -> 0.5f
            ContentSide.End -> if (hasOpposite) opposite else 0f
            ContentSide.Start -> if (hasOpposite) 1f - opposite else 1f
        }
    }

    /**
     * Splits a vertical item's [total] width into the start and end sides around a line of width [rail], with
     * [spacing] between the line and each side that has content. A [startFraction] of `0` or `1` makes the item one
     * sided.
     */
    public fun sideWidths(total: Float, rail: Float, spacing: Float, startFraction: Float): SideWidths {
        val fraction = startFraction.coerceIn(0f, 1f)
        return when {
            fraction <= 0f -> SideWidths(0f, (total - rail - spacing).coerceAtLeast(0f))
            fraction >= 1f -> SideWidths((total - rail - spacing).coerceAtLeast(0f), 0f)
            else -> {
                val available = (total - rail - 2 * spacing).coerceAtLeast(0f)
                val start = available * fraction
                SideWidths(start, available - start)
            }
        }
    }

    /**
     * The connector parts inside an item that is [length] long along the line, with its indicator from
     * [indicatorStart] to [indicatorStart] + [indicatorSize] and [gap] between the indicator and the line.
     * [hasBefore] is false for the first item and [hasAfter] for the last.
     */
    public fun railSegments(
        length: Float,
        indicatorStart: Float,
        indicatorSize: Float,
        gap: Float,
        hasBefore: Boolean,
        hasAfter: Boolean,
    ): RailSegments {
        val before = if (hasBefore) Span(0f, (indicatorStart - gap).coerceIn(0f, length)) else null
        val after = if (hasAfter) Span((indicatorStart + indicatorSize + gap).coerceIn(0f, length), length) else null
        return RailSegments(before?.takeUnless { it.isEmpty }, after?.takeUnless { it.isEmpty })
    }

    /** How much of the link after item [link] is filled at [progress] (in steps). */
    public fun linkFill(link: Int, progress: Float): Float = (progress - link).coerceIn(0f, 1f)

    /** Without explicit progress, a link is filled when both of its ends have been reached. */
    public fun linkFill(from: StepState, to: StepState): Float = if (from.isReached && to.isReached) 1f else 0f

    /** Splits a link's [fill] into its two halves: the first fills up before the second starts. */
    public fun halves(fill: Float): LinkHalves {
        val doubled = fill.coerceIn(0f, 1f) * 2f
        return LinkHalves(doubled.coerceIn(0f, 1f), (doubled - 1f).coerceIn(0f, 1f))
    }

    /** Splits [span] at [fraction] into the filled part (first) and the pending part (second); empty parts are null. */
    public fun split(span: Span, fraction: Float): Pair<Span?, Span?> {
        val at = span.start + span.length * fraction.coerceIn(0f, 1f)
        val filled = Span(span.start, at).takeUnless { it.isEmpty }
        val pending = Span(at, span.end).takeUnless { it.isEmpty }
        return filled to pending
    }

    /**
     * The dashes of a dashed line over [span]: [dash] long with [gap] between them. The pattern is anchored at
     * [anchor] (for example the item's leading edge) so neighboring parts of one line share it; dashes cut by the
     * span's ends are clipped.
     */
    public fun dashes(span: Span, dash: Float, gap: Float, anchor: Float = 0f): List<Span> {
        require(dash > 0f) { "dash must be positive" }
        require(gap >= 0f) { "gap must not be negative" }
        if (span.isEmpty) return emptyList()
        val period = dash + gap
        var position = anchor + floor((span.start - anchor) / period) * period
        val result = ArrayList<Span>()
        while (position < span.end) {
            val start = maxOf(position, span.start)
            val end = minOf(position + dash, span.end)
            if (end > start) result += Span(start, end)
            position += period
        }
        return result
    }

    /**
     * The position along the whole timeline, `0..1`, of a point at [t] (`0..1`) along the link after item [link]
     * in a timeline of [count] items. Gradient connectors color the line by this position.
     */
    public fun gradientPosition(link: Int, t: Float, count: Int): Float {
        if (count < 2) return 0f
        return ((link + t.coerceIn(0f, 1f)) / (count - 1)).coerceIn(0f, 1f)
    }

    /** The two of [stops] evenly spaced gradient stops around [position] (`0..1`) and how far it is between them. */
    public fun stopAt(position: Float, stops: Int): StopSample {
        require(stops > 0) { "stops must be positive" }
        if (stops == 1) return StopSample(0, 0, 0f)
        val scaled = position.coerceIn(0f, 1f) * (stops - 1)
        val lower = floor(scaled).toInt().coerceAtMost(stops - 2)
        return StopSample(lower, lower + 1, scaled - lower)
    }
}
