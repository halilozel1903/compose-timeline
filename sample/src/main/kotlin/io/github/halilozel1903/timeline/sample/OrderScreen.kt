package io.github.halilozel1903.timeline.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.Timeline
import io.github.halilozel1903.timeline.TimelineDefaults
import io.github.halilozel1903.timeline.TimelineIndicator
import io.github.halilozel1903.timeline.TimelineOrientation
import io.github.halilozel1903.timeline.TimelineSizes
import io.github.halilozel1903.timeline.core.StepState

/**
 * Order tracking for a demo order: a horizontal route in the header and a vertical timeline of updates with the
 * times on the start side. The connector fills partway to the next update, and the part still to come is dashed.
 */
@Composable
fun OrderScreen(wide: Boolean, animate: Boolean) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Timeline(
            items = DemoOrder.updates,
            stepState = { _, update -> update.state },
            indicator = { _, update -> TimelineIndicator.Icon(update.icon) },
            connector = TimelineDefaults.dashedConnector(thickness = 3.dp),
            progress = DemoOrder.PROGRESS,
            sizes = TimelineSizes(indicatorSize = 36.dp, contentSpacing = 12.dp, itemSpacing = 22.dp, oppositeFraction = 0.17f),
            pulse = animate,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            key = { _, update -> update.title },
            header = { OrderHeader(animate) },
            modifier = Modifier.widthIn(max = if (wide) 720.dp else 600.dp).fillMaxWidth(),
            opposite = { update ->
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(top = 2.dp)) {
                    Text(update.day, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(update.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        ) { update ->
            Column(Modifier.padding(top = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        update.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (state == StepState.Upcoming) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                    )
                    if (state == StepState.Active) {
                        Spacer(Modifier.padding(start = 8.dp))
                        Pill("Live", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Text(update.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun OrderHeader(animate: Boolean) {
    Column(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Text("Order tracking", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Demo order #${DemoOrder.NUMBER} · sample data",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 18.dp)) {
                Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Arriving Thursday", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Between 10:00 and 14:00",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Pill("On the way", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                }
                Spacer(Modifier.height(18.dp))
                RouteTimeline(animate)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Shipment updates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** The route as a horizontal timeline with a gradient connector, filled partway to the next stop. */
@Composable
private fun RouteTimeline(animate: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stops = DemoOrder.route
        val itemWidth = (maxWidth - 8.dp) / stops.size
        Timeline(
            items = stops,
            stepState = { _, stop -> stop.state },
            orientation = TimelineOrientation.Horizontal,
            indicator = { _, _ -> TimelineIndicator.Dot },
            connector = TimelineDefaults.gradientConnector(
                listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary),
                thickness = 4.dp,
            ),
            progress = DemoOrder.ROUTE_PROGRESS,
            sizes = TimelineSizes(indicatorSize = 22.dp, dotSize = 16.dp, contentSpacing = 8.dp, horizontalItemWidth = itemWidth),
            pulse = animate,
            contentPadding = PaddingValues(horizontal = 4.dp),
            userScrollEnabled = false,
        ) { stop ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stop.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (state == StepState.Active) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                Text(
                    stop.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun Pill(text: String, container: Color, content: Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = content,
        modifier = Modifier
            .background(container, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
