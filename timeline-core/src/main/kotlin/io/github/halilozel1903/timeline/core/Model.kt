package io.github.halilozel1903.timeline.core

/** The state of one timeline item or stepper step. */
public enum class StepState {
    /** Finished: drawn in the done color, and the connector into it is filled. */
    Done,

    /** The current step: drawn in the active color with a pulse. */
    Active,

    /** Not reached yet: drawn as a muted outline. */
    Upcoming,

    /** Failed or rolled back: drawn in the error color. */
    Error,
    ;

    /** Whether the step has been reached: every state except [Upcoming]. */
    public val isReached: Boolean get() = this != Upcoming
}

/** Where item content goes relative to the line. */
public enum class ContentSide {
    /** Content before the line: on the left (right in right-to-left layouts) or above a horizontal line. */
    Start,

    /** Content after the line: on the right (left in right-to-left layouts) or below a horizontal line. */
    End,

    /** Content alternates: even items on the end side, odd items on the start side. */
    Alternate,
}

/** One side of the line. */
public enum class Side {
    Start,
    End,
    ;

    /** The other side. */
    public val opposite: Side get() = if (this == Start) End else Start
}

/** A part of the line from [start] to [end], in pixels along the line. */
public data class Span(val start: Float, val end: Float) {
    /** The length of the span; zero or less when it is empty. */
    public val length: Float get() = end - start

    /** Whether the span has no length. */
    public val isEmpty: Boolean get() = end <= start
}

/**
 * The connector parts drawn inside one item: [before] runs from the item's leading edge to the indicator (the
 * second half of the link from the previous item), [after] from the indicator to the trailing edge (the first half
 * of the link to the next item). Either is `null` at the ends of the timeline or when there is no room.
 */
public data class RailSegments(val before: Span?, val after: Span?)

/** How much of each half of a link between two items is filled, `0..1` each. */
public data class LinkHalves(val first: Float, val second: Float)

/** The widths given to the start and end sides of a vertical timeline item. */
public data class SideWidths(val start: Float, val end: Float)

/** Two neighboring gradient stops and how far a position is between them. */
public data class StopSample(val lower: Int, val upper: Int, val fraction: Float)

/** One frame of the pulse drawn behind an active indicator: a scale of the indicator and an alpha. */
public data class PulseFrame(val scale: Float, val alpha: Float)
