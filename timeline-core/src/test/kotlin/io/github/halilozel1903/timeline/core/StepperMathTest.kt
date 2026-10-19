package io.github.halilozel1903.timeline.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StepperMathTest {

    @Test
    fun stepsAreCenteredInEqualSlots() {
        assertEquals(100f, StepperMath.slotWidth(4, 400f))
        assertEquals(listOf(50f, 150f, 250f, 350f), StepperMath.centers(4, 400f))
        assertEquals(emptyList(), StepperMath.centers(0, 400f))
        assertEquals(0f, StepperMath.slotWidth(0, 400f))
    }

    @Test
    fun stepAtHitTestsTheSlots() {
        assertEquals(0, StepperMath.stepAt(10f, 4, 400f))
        assertEquals(2, StepperMath.stepAt(250f, 4, 400f))
        assertEquals(3, StepperMath.stepAt(400f, 4, 400f))
        assertEquals(0, StepperMath.stepAt(-5f, 4, 400f))
        assertEquals(0, StepperMath.stepAt(50f, 0, 400f))
    }

    @Test
    fun fillEndInterpolatesBetweenCenters() {
        val centers = StepperMath.centers(4, 400f)
        assertEquals(50f, StepperMath.fillEnd(centers, 0f))
        assertEquals(200f, StepperMath.fillEnd(centers, 1.5f))
        assertEquals(350f, StepperMath.fillEnd(centers, 3f))
        assertEquals(350f, StepperMath.fillEnd(centers, 9f))
        assertEquals(50f, StepperMath.fillEnd(centers, -1f))
        assertEquals(0f, StepperMath.fillEnd(emptyList(), 1f))
    }

    @Test
    fun progressTargetIsTheCurrentStepOrTheEnd() {
        assertEquals(2f, StepperMath.progressTarget(2, 4))
        assertEquals(3f, StepperMath.progressTarget(1, 4, completed = true))
        assertEquals(3f, StepperMath.progressTarget(7, 4))
        assertEquals(0f, StepperMath.progressTarget(-1, 4))
        assertEquals(0f, StepperMath.progressTarget(2, 0))
    }

    @Test
    fun fractionIsTheShareOfTheTrack() {
        assertEquals(0.5f, StepperMath.fraction(1.5f, 4))
        assertEquals(1f, StepperMath.fraction(5f, 4))
        assertEquals(1f, StepperMath.fraction(0f, 1))
        assertEquals(0f, StepperMath.fraction(0f, 0))
    }

    @Test
    fun aPulseGrowsAndFades() {
        val start = PulseMath.frame(0f)
        val middle = PulseMath.frame(0.5f)
        val end = PulseMath.frame(1f)
        assertEquals(PulseFrame(1f, 0.35f), start)
        assertEquals(1.9f, end.scale, 1e-5f)
        assertEquals(0f, end.alpha)
        assertTrue(middle.scale > 1f + 0.9f * 0.5f, "the ring grows quickly at first")
        assertTrue(middle.alpha < start.alpha && middle.alpha > end.alpha)
        assertEquals(PulseMath.frame(1f), PulseMath.frame(3f))
    }

    @Test
    fun theStillHaloSitsHalfway() {
        val still = PulseMath.still(maxScale = 2f, maxAlpha = 0.5f)
        assertEquals(1.5f, still.scale)
        assertEquals(0.3f, still.alpha, 1e-5f)
    }

    @Test
    fun descriptionsNameTheStateAndThePosition() {
        val descriptions = StepDescriptions()
        assertEquals("Completed", descriptions.describe(StepState.Done))
        assertEquals("Error", descriptions.describe(StepState.Error))
        assertEquals("Step 2 of 5", descriptions.position(1, 5))
        assertEquals("In progress, Step 3 of 4", descriptions.stateDescription(StepState.Active, 2, 4))
    }

    @Test
    fun descriptionsCanBeTranslated() {
        val turkish = StepDescriptions(
            done = "Tamamlandı",
            active = "Devam ediyor",
            upcoming = "Başlamadı",
            error = "Hata",
            position = { index, count -> "Adım ${index + 1} / $count" },
        )
        assertEquals("Başlamadı, Adım 4 / 4", turkish.stateDescription(StepState.Upcoming, 3, 4))
    }
}
