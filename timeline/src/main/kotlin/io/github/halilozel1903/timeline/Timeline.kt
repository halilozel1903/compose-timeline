package io.github.halilozel1903.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.core.ContentSide
import io.github.halilozel1903.timeline.core.Side
import io.github.halilozel1903.timeline.core.StepDescriptions
import io.github.halilozel1903.timeline.core.StepState
import io.github.halilozel1903.timeline.core.TimelineMath
import kotlin.math.max
import kotlin.math.roundToInt

/** What the content of a timeline item knows about its place in the timeline. */
@Stable
public interface TimelineItemScope {
    /** The item's index. */
    public val index: Int

    /** The number of items in the timeline. */
    public val count: Int

    /** The item's state. */
    public val state: StepState

    /** The side of the line this slot is on, so content can align toward the line. */
    public val side: Side

    /** The direction of the timeline. */
    public val orientation: TimelineOrientation

    /** Whether this is the first item. */
    public val isFirst: Boolean get() = index == 0

    /** Whether this is the last item. */
    public val isLast: Boolean get() = index == count - 1
}

private data class ItemScope(
    override val index: Int,
    override val count: Int,
    override val state: StepState,
    override val side: Side,
    override val orientation: TimelineOrientation,
) : TimelineItemScope

/**
 * A lazy timeline: [items] down a line (or across it, with [TimelineOrientation.Horizontal]), each marked by an
 * indicator and joined to the next by a connector.
 *
 * @param items the items, in order along the line.
 * @param stepState the state of each item: done, active (with a pulse), upcoming or error.
 * @param orientation a vertical [LazyColumn] or a horizontal [LazyRow].
 * @param contentSide where [content] goes: after the line, before it, or alternating (good on tablets).
 * @param indicator what marks each item: a dot, an icon, a number or anything you draw.
 * @param connector how the lines between items are drawn: solid, dashed or a gradient.
 * @param progress fills the connectors up to this point (in items: `2.5` is halfway between the third and fourth),
 *   instead of filling the links between reached items.
 * @param pulse animates a halo around active indicators. It holds still when this is false or when the user turned
 *   animations off.
 * @param descriptions what accessibility services announce for each item's state and position.
 * @param userScrollEnabled whether the user can scroll the timeline; see [LazyColumn].
 * @param key a stable key for each item; see [LazyListScope.items].
 * @param header content before the first item, scrolling with the timeline.
 * @param footer content after the last item.
 * @param opposite content on the other side of the line from [content], such as a date or a time.
 * @param content the item's content. Both slots are columns aligned toward the line (centered in horizontal
 *   timelines), so several children stack.
 */
@Composable
public fun <T> Timeline(
    items: List<T>,
    stepState: (index: Int, item: T) -> StepState,
    modifier: Modifier = Modifier,
    orientation: TimelineOrientation = TimelineOrientation.Vertical,
    contentSide: ContentSide = ContentSide.End,
    indicator: (index: Int, item: T) -> TimelineIndicator = { _, _ -> TimelineIndicator.Dot },
    connector: ConnectorStyle = TimelineDefaults.connector(),
    progress: Float? = null,
    colors: TimelineColors = TimelineDefaults.colors(),
    sizes: TimelineSizes = TimelineDefaults.sizes(),
    pulse: Boolean = true,
    descriptions: StepDescriptions = TimelineDefaults.descriptions(),
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    userScrollEnabled: Boolean = true,
    key: ((index: Int, item: T) -> Any)? = null,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    opposite: (@Composable TimelineItemScope.(item: T) -> Unit)? = null,
    content: @Composable TimelineItemScope.(item: T) -> Unit,
) {
    val states = items.mapIndexed(stepState)
    val fills = linkFills(states, progress)
    val body: LazyListScope.() -> Unit = {
        if (header != null) item(key = HeaderKey, contentType = HeaderKey) { header() }
        items(
            count = items.size,
            key = key?.let { k -> { index: Int -> k(index, items[index]) } },
            contentType = { "timeline-item" },
        ) { index ->
            TimelineItem(
                item = items[index],
                index = index,
                states = states,
                fills = fills,
                orientation = orientation,
                contentSide = contentSide,
                indicator = indicator(index, items[index]),
                connector = connector,
                colors = colors,
                sizes = sizes,
                pulse = pulse,
                descriptions = descriptions,
                opposite = opposite,
                content = content,
            )
        }
        if (footer != null) item(key = FooterKey, contentType = FooterKey) { footer() }
    }
    when (orientation) {
        TimelineOrientation.Vertical -> LazyColumn(
            modifier = modifier,
            state = state,
            contentPadding = contentPadding,
            userScrollEnabled = userScrollEnabled,
            content = body,
        )
        TimelineOrientation.Horizontal -> LazyRow(
            modifier = modifier,
            state = state,
            contentPadding = contentPadding,
            userScrollEnabled = userScrollEnabled,
            content = body,
        )
    }
}

private const val HeaderKey = "io.github.halilozel1903.timeline.header"
private const val FooterKey = "io.github.halilozel1903.timeline.footer"

@Composable
private fun <T> TimelineItem(
    item: T,
    index: Int,
    states: List<StepState>,
    fills: FloatArray,
    orientation: TimelineOrientation,
    contentSide: ContentSide,
    indicator: TimelineIndicator,
    connector: ConnectorStyle,
    colors: TimelineColors,
    sizes: TimelineSizes,
    pulse: Boolean,
    descriptions: StepDescriptions,
    opposite: (@Composable TimelineItemScope.(item: T) -> Unit)?,
    content: @Composable TimelineItemScope.(item: T) -> Unit,
) {
    val count = states.size
    val state = states[index]
    val vertical = orientation == TimelineOrientation.Vertical
    val contentSideHere = TimelineMath.sideOf(index, contentSide)
    val contentScope = ItemScope(index, count, state, contentSideHere, orientation)
    val oppositeScope = contentScope.copy(side = contentSideHere.opposite)

    // Each slot is a column, so content with several children stacks, aligned toward the line.
    val slot: @Composable (Side) -> Unit = { side ->
        val horizontalAlignment = when {
            !vertical -> Alignment.CenterHorizontally
            side == Side.Start -> Alignment.End
            else -> Alignment.Start
        }
        val verticalArrangement = if (!vertical && side == Side.Start) Arrangement.Bottom else Arrangement.Top
        val padding = if (vertical) Modifier.padding(bottom = sizes.itemSpacing) else Modifier.padding(horizontal = 6.dp)
        Column(
            modifier = Modifier.fillMaxWidth().then(padding),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
        ) {
            when {
                side == contentSideHere -> contentScope.content(item)
                opposite != null -> oppositeScope.opposite(item)
            }
        }
    }

    val position = descriptions.stateDescription(state, index, count)
    val itemModifier = Modifier
        .then(if (vertical) Modifier.fillMaxWidth() else Modifier.width(sizes.horizontalItemWidth))
        .semantics(mergeDescendants = true) {
            collectionItemInfo = if (vertical) {
                CollectionItemInfo(rowIndex = index, rowSpan = 1, columnIndex = 0, columnSpan = 1)
            } else {
                CollectionItemInfo(rowIndex = 0, rowSpan = 1, columnIndex = index, columnSpan = 1)
            }
            stateDescription = position
        }

    val hasOpposite = opposite != null
    TimelineItemLayout(
        vertical = vertical,
        startFraction = TimelineMath.startFraction(contentSide, hasOpposite, sizes.oppositeFraction),
        hasStartArea = contentSide != ContentSide.End || hasOpposite,
        hasEndArea = contentSide != ContentSide.Start || hasOpposite,
        sizes = sizes,
        railCross = max(sizes.indicatorSize.value, connector.thickness.value).dp,
        start = { slot(Side.Start) },
        rail = {
            Rail(
                index = index,
                states = states,
                fills = fills,
                vertical = vertical,
                indicator = indicator,
                connector = connector,
                colors = colors,
                sizes = sizes,
                pulse = pulse,
            )
        },
        end = { slot(Side.End) },
        modifier = itemModifier,
    )
}

@Composable
private fun Rail(
    index: Int,
    states: List<StepState>,
    fills: FloatArray,
    vertical: Boolean,
    indicator: TimelineIndicator,
    connector: ConnectorStyle,
    colors: TimelineColors,
    sizes: TimelineSizes,
    pulse: Boolean,
) {
    val count = states.size
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val length = if (vertical) size.height else size.width
            val indicatorSize = sizes.indicatorSize.toPx()
            val indicatorStart = if (vertical) sizes.indicatorOffset.toPx() else (size.width - indicatorSize) / 2
            val segments = TimelineMath.railSegments(
                length = length,
                indicatorStart = indicatorStart,
                indicatorSize = indicatorSize,
                gap = connector.gap.toPx(),
                hasBefore = index > 0,
                hasAfter = index < count - 1,
            )
            val cross = if (vertical) size.width / 2 else size.height / 2
            val mirror = !vertical && layoutDirection == LayoutDirection.Rtl
            segments.before?.let { span ->
                val link = index - 1
                val half = LinkHalf(
                    span = span,
                    fill = TimelineMath.halves(fills[link]).second,
                    link = link,
                    tStart = 0.5f,
                    tEnd = 1f,
                    intoError = states[index] == StepState.Error,
                )
                drawLinkHalf(half, count, vertical, cross, mirror, connector, colors)
            }
            segments.after?.let { span ->
                val half = LinkHalf(
                    span = span,
                    fill = TimelineMath.halves(fills[index]).first,
                    link = index,
                    tStart = 0f,
                    tEnd = 0.5f,
                    intoError = states[index + 1] == StepState.Error,
                )
                drawLinkHalf(half, count, vertical, cross, mirror, connector, colors)
            }
        }
        TimelineIndicatorView(
            indicator = indicator,
            state = states[index],
            number = index + 1,
            colors = colors,
            size = sizes.indicatorSize,
            dotSize = sizes.dotSize,
            pulse = pulse,
            modifier = if (vertical) {
                Modifier.align(Alignment.TopCenter).padding(top = sizes.indicatorOffset)
            } else {
                Modifier.align(Alignment.Center)
            },
        )
    }
}

/**
 * Lays out an item as start slot, line, end slot: side by side in a vertical timeline (the line's column sized to
 * the taller slot), stacked in a horizontal one (the start area a fixed height so lines in a row line up).
 */
@Composable
private fun TimelineItemLayout(
    vertical: Boolean,
    startFraction: Float,
    hasStartArea: Boolean,
    hasEndArea: Boolean,
    sizes: TimelineSizes,
    railCross: Dp,
    start: @Composable () -> Unit,
    rail: @Composable () -> Unit,
    end: @Composable () -> Unit,
    modifier: Modifier,
) {
    Layout(contents = listOf(start, rail, end), modifier = modifier) { (startSlot, railSlot, endSlot), constraints ->
        val railPx = railCross.roundToPx()
        val spacing = sizes.contentSpacing.roundToPx()
        if (vertical) {
            val total = if (constraints.hasBoundedWidth) constraints.maxWidth else railPx + spacing + 320.dp.roundToPx()
            val widths = TimelineMath.sideWidths(total.toFloat(), railPx.toFloat(), spacing.toFloat(), startFraction)
            val startWidth = widths.start.roundToInt()
            val endWidth = widths.end.roundToInt()
            val startPlaceable = if (startWidth > 0) startSlot.first().measure(Constraints(startWidth, startWidth)) else null
            val endPlaceable = if (endWidth > 0) endSlot.first().measure(Constraints(endWidth, endWidth)) else null
            val minHeight = (sizes.indicatorOffset + sizes.indicatorSize).roundToPx()
            val height = maxOf(startPlaceable?.height ?: 0, endPlaceable?.height ?: 0, minHeight)
            val railPlaceable = railSlot.first().measure(Constraints.fixed(railPx, height))
            layout(total, height) {
                var x = 0
                if (startPlaceable != null) {
                    startPlaceable.placeRelative(0, 0)
                    x = startWidth + spacing
                }
                railPlaceable.placeRelative(x, 0)
                endPlaceable?.placeRelative(x + railPx + spacing, 0)
            }
        } else {
            val width = if (constraints.hasBoundedWidth) constraints.maxWidth else sizes.horizontalItemWidth.roundToPx()
            val startHeight = sizes.horizontalStartHeight.roundToPx()
            val startPlaceable = if (hasStartArea) {
                startSlot.first().measure(Constraints.fixed(width, startHeight))
            } else {
                null
            }
            val railPlaceable = railSlot.first().measure(Constraints.fixed(width, railPx))
            val endPlaceable = if (hasEndArea) endSlot.first().measure(Constraints(width, width)) else null
            val height = (startPlaceable?.let { it.height + spacing } ?: 0) + railPx +
                (endPlaceable?.let { it.height + spacing } ?: 0)
            layout(width, height) {
                var y = 0
                if (startPlaceable != null) {
                    startPlaceable.placeRelative(0, 0)
                    y = startPlaceable.height + spacing
                }
                railPlaceable.placeRelative(0, y)
                endPlaceable?.placeRelative(0, y + railPx + spacing)
            }
        }
    }
}
