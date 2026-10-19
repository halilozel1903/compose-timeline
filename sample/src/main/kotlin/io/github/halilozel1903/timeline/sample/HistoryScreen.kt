package io.github.halilozel1903.timeline.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.LinePattern
import io.github.halilozel1903.timeline.Timeline
import io.github.halilozel1903.timeline.TimelineDefaults
import io.github.halilozel1903.timeline.TimelineIndicator
import io.github.halilozel1903.timeline.TimelineItemScope
import io.github.halilozel1903.timeline.TimelineSizes
import io.github.halilozel1903.timeline.core.ContentSide
import io.github.halilozel1903.timeline.core.Side
import io.github.halilozel1903.timeline.core.StepState

/**
 * The changelog of the made-up "Demo Notes" app, newest first, with a gradient connector. Phones put every card on
 * the end side; wide screens alternate the cards around a centered line, with the version and date opposite.
 */
@Composable
fun HistoryScreen(wide: Boolean, animate: Boolean) {
    val gradient = listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary)
    val opposite: (@Composable TimelineItemScope.(Release) -> Unit)? = if (wide) {
        { release -> ReleaseDate(release) }
    } else {
        null
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Timeline(
            items = DemoChangelog.releases,
            stepState = { _, release -> release.state },
            contentSide = if (wide) ContentSide.Alternate else ContentSide.End,
            indicator = { _, release -> indicatorFor(release) },
            connector = TimelineDefaults.gradientConnector(gradient, pendingPattern = LinePattern.Dashed()),
            sizes = TimelineSizes(
                indicatorSize = 32.dp,
                dotSize = 14.dp,
                indicatorOffset = 10.dp,
                contentSpacing = if (wide) 24.dp else 14.dp,
                itemSpacing = if (wide) 8.dp else 16.dp,
            ),
            pulse = animate,
            key = { _, release -> release.version },
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            modifier = Modifier.widthIn(max = if (wide) 1040.dp else 600.dp).fillMaxWidth(),
            header = { HistoryHeader(wide) },
            opposite = opposite,
        ) { release ->
            ReleaseCard(release, showDate = !wide)
        }
    }
}

private fun indicatorFor(release: Release): TimelineIndicator = when (release.kind) {
    ReleaseKind.Major -> TimelineIndicator.Icon(DemoIcons.Star)
    ReleaseKind.Minor -> TimelineIndicator.Icon(DemoIcons.Sparkle)
    ReleaseKind.Patch -> TimelineIndicator.Dot
    ReleaseKind.Rollback -> TimelineIndicator.Icon(DemoIcons.Undo)
    ReleaseKind.First -> TimelineIndicator.Custom { FirstReleaseBadge() }
}

/** A custom indicator: a gradient badge with "1.0". */
@Composable
private fun FirstReleaseBadge() {
    val brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary))
    Box(Modifier.size(32.dp).background(brush, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
        Text("1.0", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
private fun HistoryHeader(wide: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 24.dp),
        horizontalAlignment = if (wide) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text("Changelog", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "${DemoChangelog.APP}, a made-up app · sample release history",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = if (wide) TextAlign.Center else TextAlign.Start,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Legend(TimelineIndicator.Icon(DemoIcons.Star), "Major")
            Legend(TimelineIndicator.Icon(DemoIcons.Sparkle), "Feature")
            Legend(TimelineIndicator.Dot, "Fix")
            Legend(TimelineIndicator.Icon(DemoIcons.Undo), "Rolled back")
        }
    }
}

@Composable
private fun Legend(indicator: TimelineIndicator, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val color = if (label == "Rolled back") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        when (indicator) {
            is TimelineIndicator.Icon -> Image(indicator.imageVector, null, colorFilter = ColorFilter.tint(color), modifier = Modifier.size(16.dp))
            else -> Box(Modifier.size(10.dp).background(color, CircleShape))
        }
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** The opposite slot on wide screens: version and date, aligned toward the line. */
@Composable
private fun TimelineItemScope.ReleaseDate(release: Release) {
    val towardLine = if (side == Side.Start) Alignment.End else Alignment.Start
    Column(horizontalAlignment = towardLine, modifier = Modifier.padding(top = 8.dp)) {
        Text(
            release.version,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (state == StepState.Error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(release.date, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TimelineItemScope.ReleaseCard(release: Release, showDate: Boolean) {
    val container = when (state) {
        StepState.Error -> MaterialTheme.colorScheme.errorContainer
        StepState.Upcoming -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = container,
        border = if (state == StepState.Upcoming) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        } else {
            null
        },
        modifier = Modifier.widthIn(max = 460.dp),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showDate) {
                    Text(
                        release.version,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (state == StepState.Error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "  ·  ${release.date}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                }
                release.status?.let { status ->
                    when (state) {
                        StepState.Error -> Pill(status, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
                        StepState.Active -> Pill(status, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                        else -> Pill(status, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
            if (showDate || release.status != null) Spacer(Modifier.height(6.dp))
            Text(
                release.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (state == StepState.Error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
            )
            release.notes.forEach { note ->
                Text(
                    "•  $note",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state == StepState.Error) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
