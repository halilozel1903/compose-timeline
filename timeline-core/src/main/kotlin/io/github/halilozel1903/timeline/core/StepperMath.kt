package io.github.halilozel1903.timeline.core

/**
 * The geometry behind `Stepper`: every step gets an equal slot across the width, its indicator centered in the
 * slot, and the progress track runs from the first center to the last.
 */
public object StepperMath {

    /** The width of one step's slot. */
    public fun slotWidth(count: Int, width: Float): Float = if (count <= 0) 0f else width / count

    /** The centers of [count] steps across [width]. */
    public fun centers(count: Int, width: Float): List<Float> {
        val slot = slotWidth(count, width)
        return List(count.coerceAtLeast(0)) { slot * (it + 0.5f) }
    }

    /** The step whose slot contains [x], clamped to the steps. */
    public fun stepAt(x: Float, count: Int, width: Float): Int {
        if (count <= 0 || width <= 0f) return 0
        return (x / slotWidth(count, width)).toInt().coerceIn(0, count - 1)
    }

    /** Where the filled part of the track ends at [progress] (in steps), interpolated between [centers]. */
    public fun fillEnd(centers: List<Float>, progress: Float): Float {
        if (centers.isEmpty()) return 0f
        val clamped = progress.coerceIn(0f, (centers.size - 1).toFloat())
        val lower = clamped.toInt().coerceAtMost(centers.size - 1)
        val upper = (lower + 1).coerceAtMost(centers.size - 1)
        val fraction = clamped - lower
        return centers[lower] + (centers[upper] - centers[lower]) * fraction
    }

    /**
     * The progress (in steps) a stepper animates to: the current step, or the last step once [completed].
     */
    public fun progressTarget(currentStep: Int, count: Int, completed: Boolean = false): Float {
        if (count <= 0) return 0f
        return if (completed) (count - 1).toFloat() else currentStep.coerceIn(0, count - 1).toFloat()
    }

    /** The overall progress as a fraction, `0..1`: how much of the track is filled. */
    public fun fraction(progress: Float, count: Int): Float {
        if (count < 2) return if (count == 1 && progress >= 0f) 1f else 0f
        return (progress / (count - 1)).coerceIn(0f, 1f)
    }
}

/** The pulse drawn behind an active indicator: a ring that grows and fades out. */
public object PulseMath {

    /** The frame at [fraction] (`0..1`) of one pulse: the ring grows quickly at first and fades out as it grows. */
    public fun frame(fraction: Float, maxScale: Float = 1.9f, maxAlpha: Float = 0.35f): PulseFrame {
        val f = fraction.coerceIn(0f, 1f)
        val eased = 1f - (1f - f) * (1f - f)
        return PulseFrame(scale = 1f + (maxScale - 1f) * eased, alpha = maxAlpha * (1f - f))
    }

    /** A still halo for when animations are off: what an active indicator shows instead of the pulse. */
    public fun still(maxScale: Float = 1.9f, maxAlpha: Float = 0.35f): PulseFrame =
        PulseFrame(scale = 1f + (maxScale - 1f) * 0.5f, alpha = maxAlpha * 0.6f)
}

/**
 * What accessibility services announce for a step: its state and its position in the timeline. Override the
 * strings to translate them.
 */
public class StepDescriptions(
    public val done: String = "Completed",
    public val active: String = "In progress",
    public val upcoming: String = "Not started",
    public val error: String = "Error",
    position: (index: Int, count: Int) -> String = { index, count -> "Step ${index + 1} of $count" },
) {
    private val positionFormat = position

    /** The description of [state]. */
    public fun describe(state: StepState): String = when (state) {
        StepState.Done -> done
        StepState.Active -> active
        StepState.Upcoming -> upcoming
        StepState.Error -> error
    }

    /** The position of the item at [index] among [count], such as "Step 2 of 5". */
    public fun position(index: Int, count: Int): String = positionFormat(index, count)

    /** The state description announced for an item: its state and its position, such as "In progress, Step 2 of 5". */
    public fun stateDescription(state: StepState, index: Int, count: Int): String =
        "${describe(state)}, ${position(index, count)}"
}
