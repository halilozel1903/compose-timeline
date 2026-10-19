package io.github.halilozel1903.timeline.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TimelineMathTest {

    @Test
    fun statesBeforeAtAndAfterTheCurrentItem() {
        assertEquals(
            listOf(StepState.Done, StepState.Done, StepState.Active, StepState.Upcoming),
            TimelineMath.statesOf(count = 4, currentIndex = 2),
        )
    }

    @Test
    fun errorsWinOverEveryOtherState() {
        assertEquals(StepState.Error, TimelineMath.stateOf(0, currentIndex = 2, errorIndices = setOf(0)))
        assertEquals(StepState.Error, TimelineMath.stateOf(2, currentIndex = 2, errorIndices = setOf(2)))
        assertEquals(StepState.Error, TimelineMath.stateOf(3, currentIndex = 2, errorIndices = setOf(3), completed = true))
    }

    @Test
    fun completedMakesEveryItemDone() {
        assertEquals(List(3) { StepState.Done }, TimelineMath.statesOf(3, currentIndex = 1, completed = true))
        assertEquals(emptyList(), TimelineMath.statesOf(-2, currentIndex = 0))
    }

    @Test
    fun onlyUpcomingIsNotReached() {
        assertTrue(StepState.Done.isReached)
        assertTrue(StepState.Active.isReached)
        assertTrue(StepState.Error.isReached)
        assertFalse(StepState.Upcoming.isReached)
    }

    @Test
    fun alternateSidesStartWithTheEndSide() {
        assertEquals(listOf(Side.End, Side.Start, Side.End, Side.Start), List(4) { TimelineMath.sideOf(it, ContentSide.Alternate) })
        assertEquals(Side.Start, TimelineMath.sideOf(1, ContentSide.Start))
        assertEquals(Side.End, TimelineMath.sideOf(1, ContentSide.End))
        assertEquals(Side.Start, Side.End.opposite)
    }

    @Test
    fun startFractionDependsOnTheSideAndTheOppositeSlot() {
        assertEquals(0f, TimelineMath.startFraction(ContentSide.End, hasOpposite = false))
        assertEquals(1f, TimelineMath.startFraction(ContentSide.Start, hasOpposite = false))
        assertEquals(0.3f, TimelineMath.startFraction(ContentSide.End, hasOpposite = true))
        assertEquals(0.75f, TimelineMath.startFraction(ContentSide.Start, hasOpposite = true, oppositeFraction = 0.25f))
        assertEquals(0.5f, TimelineMath.startFraction(ContentSide.Alternate, hasOpposite = false))
        assertEquals(0.5f, TimelineMath.startFraction(ContentSide.Alternate, hasOpposite = true, oppositeFraction = 0.2f))
        assertEquals(1f, TimelineMath.startFraction(ContentSide.End, hasOpposite = true, oppositeFraction = 3f))
    }

    @Test
    fun oneSidedItemsGiveTheContentEverythingButTheLine() {
        assertEquals(SideWidths(0f, 340f), TimelineMath.sideWidths(total = 400f, rail = 40f, spacing = 20f, startFraction = 0f))
        assertEquals(SideWidths(340f, 0f), TimelineMath.sideWidths(400f, 40f, 20f, startFraction = 1f))
    }

    @Test
    fun twoSidedItemsSplitWhatIsLeftAroundTheLine() {
        assertEquals(SideWidths(160f, 160f), TimelineMath.sideWidths(400f, 40f, 20f, startFraction = 0.5f))
        val widths = TimelineMath.sideWidths(400f, 40f, 20f, startFraction = 0.25f)
        assertEquals(80f, widths.start)
        assertEquals(240f, widths.end)
        assertEquals(SideWidths(0f, 0f), TimelineMath.sideWidths(30f, 40f, 20f, startFraction = 0.5f))
    }

    @Test
    fun railSegmentsLeaveAGapAroundTheIndicator() {
        val segments = TimelineMath.railSegments(
            length = 120f, indicatorStart = 10f, indicatorSize = 30f, gap = 4f, hasBefore = true, hasAfter = true,
        )
        assertEquals(Span(0f, 6f), segments.before)
        assertEquals(Span(44f, 120f), segments.after)
    }

    @Test
    fun theEndsOfTheTimelineHaveNoOuterSegment() {
        val first = TimelineMath.railSegments(120f, 10f, 30f, 4f, hasBefore = false, hasAfter = true)
        assertNull(first.before)
        assertEquals(Span(44f, 120f), first.after)
        val last = TimelineMath.railSegments(120f, 10f, 30f, 4f, hasBefore = true, hasAfter = false)
        assertNull(last.after)
    }

    @Test
    fun segmentsWithoutRoomAreDropped() {
        // The indicator touches the top edge, so there is nothing to draw before it.
        val segments = TimelineMath.railSegments(40f, 0f, 30f, 4f, hasBefore = true, hasAfter = true)
        assertNull(segments.before)
        assertEquals(Span(34f, 40f), segments.after)
        // A short item whose indicator and gap reach past its end.
        assertNull(TimelineMath.railSegments(30f, 0f, 30f, 4f, hasBefore = false, hasAfter = true).after)
    }

    @Test
    fun linkFillFollowsProgressInSteps() {
        assertEquals(1f, TimelineMath.linkFill(link = 0, progress = 2.4f))
        assertEquals(1f, TimelineMath.linkFill(link = 1, progress = 2.4f))
        assertEquals(0.4f, TimelineMath.linkFill(link = 2, progress = 2.4f), 1e-5f)
        assertEquals(0f, TimelineMath.linkFill(link = 3, progress = 2.4f))
    }

    @Test
    fun withoutProgressALinkIsFilledWhenBothEndsAreReached() {
        assertEquals(1f, TimelineMath.linkFill(StepState.Done, StepState.Active))
        assertEquals(1f, TimelineMath.linkFill(StepState.Done, StepState.Error))
        assertEquals(1f, TimelineMath.linkFill(StepState.Error, StepState.Done))
        assertEquals(0f, TimelineMath.linkFill(StepState.Active, StepState.Upcoming))
        assertEquals(0f, TimelineMath.linkFill(StepState.Upcoming, StepState.Done))
    }

    @Test
    fun theFirstHalfFillsBeforeTheSecond() {
        assertEquals(LinkHalves(0f, 0f), TimelineMath.halves(0f))
        assertEquals(LinkHalves(0.5f, 0f), TimelineMath.halves(0.25f))
        assertEquals(LinkHalves(1f, 0f), TimelineMath.halves(0.5f))
        assertEquals(LinkHalves(1f, 0.5f), TimelineMath.halves(0.75f))
        assertEquals(LinkHalves(1f, 1f), TimelineMath.halves(1.4f))
    }

    @Test
    fun splitSeparatesTheFilledAndThePendingParts() {
        assertEquals(Span(10f, 40f) to Span(40f, 70f), TimelineMath.split(Span(10f, 70f), 0.5f))
        assertEquals(null to Span(10f, 70f), TimelineMath.split(Span(10f, 70f), 0f))
        assertEquals(Span(10f, 70f) to null, TimelineMath.split(Span(10f, 70f), 2f))
    }

    @Test
    fun dashesRepeatFromTheAnchorAndAreClipped() {
        assertEquals(
            listOf(Span(0f, 6f), Span(10f, 16f), Span(20f, 25f)),
            TimelineMath.dashes(Span(0f, 25f), dash = 6f, gap = 4f),
        )
        // Starting inside a dash of the anchored pattern clips the first dash.
        assertEquals(listOf(Span(13f, 16f), Span(20f, 22f)), TimelineMath.dashes(Span(13f, 22f), 6f, 4f))
        // Starting inside a gap skips to the next dash.
        assertEquals(listOf(Span(20f, 26f)), TimelineMath.dashes(Span(17f, 27f), 6f, 4f))
        assertEquals(listOf(Span(5f, 8f)), TimelineMath.dashes(Span(5f, 8f), 6f, 4f, anchor = 5f))
        assertEquals(emptyList(), TimelineMath.dashes(Span(5f, 5f), 6f, 4f))
    }

    @Test
    fun dashesRejectABadPattern() {
        assertFailsWith<IllegalArgumentException> { TimelineMath.dashes(Span(0f, 10f), dash = 0f, gap = 4f) }
        assertFailsWith<IllegalArgumentException> { TimelineMath.dashes(Span(0f, 10f), dash = 4f, gap = -1f) }
    }

    @Test
    fun gradientPositionRunsAlongTheWholeTimeline() {
        assertEquals(0f, TimelineMath.gradientPosition(link = 0, t = 0f, count = 5))
        assertEquals(0.125f, TimelineMath.gradientPosition(link = 0, t = 0.5f, count = 5))
        assertEquals(0.625f, TimelineMath.gradientPosition(link = 2, t = 0.5f, count = 5))
        assertEquals(1f, TimelineMath.gradientPosition(link = 3, t = 1f, count = 5))
        assertEquals(0f, TimelineMath.gradientPosition(link = 0, t = 1f, count = 1))
    }

    @Test
    fun stopAtFindsTheNeighboringStops() {
        assertEquals(StopSample(0, 1, 0f), TimelineMath.stopAt(0f, 3))
        assertEquals(StopSample(0, 1, 0.5f), TimelineMath.stopAt(0.25f, 3))
        assertEquals(StopSample(1, 2, 0.5f), TimelineMath.stopAt(0.75f, 3))
        assertEquals(StopSample(1, 2, 1f), TimelineMath.stopAt(1f, 3))
        assertEquals(StopSample(0, 0, 0f), TimelineMath.stopAt(0.6f, 1))
        assertFailsWith<IllegalArgumentException> { TimelineMath.stopAt(0.5f, 0) }
    }
}
