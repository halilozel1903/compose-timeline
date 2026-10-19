package io.github.halilozel1903.timeline

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.core.Span
import io.github.halilozel1903.timeline.core.StepDescriptions
import io.github.halilozel1903.timeline.core.StepState
import io.github.halilozel1903.timeline.core.StepperMath
import io.github.halilozel1903.timeline.core.TimelineMath

/**
 * A horizontal stepper: [steps] spread evenly across the width, each with an indicator and a label, joined by a
 * track that fills up to the current step with an animation.
 *
 * @param steps the label of each step.
 * @param currentStep the active step. Earlier steps are done, later ones upcoming.
 * @param completed marks every step done (for example after the last step was submitted).
 * @param errorSteps steps drawn as errors.
 * @param indicator what marks each step; numbers by default.
 * @param connector how the track between steps is drawn.
 * @param pulse animates a halo around the active step's indicator.
 * @param animationSpec how the track fills when [currentStep] changes. It snaps when the user turned animations off.
 * @param descriptions what accessibility services announce for each step's state and position.
 * @param onStepClick makes steps clickable, for example to go back to a finished step.
 */
@Composable
public fun Stepper(
    steps: List<String>,
    currentStep: Int,
    modifier: Modifier = Modifier,
    completed: Boolean = false,
    errorSteps: Set<Int> = emptySet(),
    indicator: (index: Int) -> TimelineIndicator = { TimelineIndicator.Number() },
    connector: ConnectorStyle = TimelineDefaults.connector(),
    colors: TimelineColors = TimelineDefaults.colors(),
    indicatorSize: Dp = 32.dp,
    pulse: Boolean = true,
    animationSpec: AnimationSpec<Float> = tween(durationMillis = 500, easing = FastOutSlowInEasing),
    labelStyle: TextStyle = MaterialTheme.typography.labelMedium,
    descriptions: StepDescriptions = TimelineDefaults.descriptions(),
    onStepClick: ((index: Int) -> Unit)? = null,
) {
    val count = steps.size
    val target = StepperMath.progressTarget(currentStep, count, completed)
    val spec = if (animationsDisabled()) snap() else animationSpec
    val progress by animateFloatAsState(target, spec, label = "stepperProgress")
    Box(
        modifier.semantics {
            collectionInfo = CollectionInfo(rowCount = 1, columnCount = count)
            progressBarRangeInfo = ProgressBarRangeInfo(
                current = StepperMath.fraction(target, count),
                range = 0f..1f,
                steps = (count - 2).coerceAtLeast(0),
            )
        },
    ) {
        Canvas(Modifier.matchParentSize()) {
            if (count < 2) return@Canvas
            val centers = StepperMath.centers(count, size.width)
            val radius = indicatorSize.toPx() / 2
            val gap = connector.gap.toPx()
            val y = radius
            val mirror = layoutDirection == LayoutDirection.Rtl
            for (link in 0 until count - 1) {
                val span = Span(centers[link] + radius + gap, centers[link + 1] - radius - gap)
                if (span.isEmpty) continue
                val half = LinkHalf(
                    span = span,
                    fill = TimelineMath.linkFill(link, progress),
                    link = link,
                    tStart = 0f,
                    tEnd = 1f,
                    intoError = link + 1 in errorSteps && link + 1 <= target,
                )
                drawLinkHalf(half, count, vertical = false, cross = y, mirror = mirror, style = connector, colors = colors)
            }
        }
        Row(Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, label ->
                val state = TimelineMath.stateOf(index, currentStep, errorSteps, completed)
                val description = descriptions.stateDescription(state, index, count)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onStepClick != null) {
                                Modifier.clickable(role = Role.Tab) { onStepClick(index) }
                            } else {
                                Modifier
                            },
                        )
                        .semantics(mergeDescendants = true) {
                            collectionItemInfo = CollectionItemInfo(0, 1, index, 1)
                            stateDescription = description
                            selected = state == StepState.Active
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TimelineIndicatorView(
                        indicator = indicator(index),
                        state = state,
                        number = index + 1,
                        colors = colors,
                        size = indicatorSize,
                        dotSize = indicatorSize * 0.45f,
                        pulse = pulse,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = label,
                        style = labelStyle,
                        color = if (state == StepState.Upcoming) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else if (state == StepState.Error) {
                            colors.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontWeight = if (state == StepState.Active) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}
