package io.github.halilozel1903.timeline.sample

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.halilozel1903.timeline.core.StepState

/*
 * Demo content for the sample. Everything here is invented and generic: a demo order, a changelog of a made-up
 * "Demo Notes" app and a signup form. None of it describes a real shop, carrier, app or person.
 */

/** One update of the demo order. */
data class OrderUpdate(
    val title: String,
    val detail: String,
    val day: String,
    val time: String,
    val icon: ImageVector,
    val state: StepState,
)

/** One stop on the demo order's route. */
data class RouteStop(val name: String, val time: String, val state: StepState)

object DemoOrder {
    const val NUMBER = "DEMO-1042"

    val updates = listOf(
        OrderUpdate("Order placed", "3 items from the demo store", "Mon", "09:12", DemoIcons.Receipt, StepState.Done),
        OrderUpdate("Payment confirmed", "Demo card ending 0000", "Mon", "09:13", DemoIcons.Card, StepState.Done),
        OrderUpdate("Packed", "1 parcel, 2.4 kg", "Tue", "16:40", DemoIcons.Box, StepState.Done),
        OrderUpdate("On the way", "Left the sorting hub for the city depot", "Wed", "07:55", DemoIcons.Truck, StepState.Active),
        OrderUpdate("Out for delivery", "The courier brings it to your door", "Thu", "est.", DemoIcons.Pin, StepState.Upcoming),
        OrderUpdate("Delivered", "Signed at the door", "Thu", "est.", DemoIcons.Home, StepState.Upcoming),
    )

    /** Partway from "On the way" to "Out for delivery", so the connector between them is partly filled. */
    const val PROGRESS = 3.45f

    val route = listOf(
        RouteStop("Warehouse", "Tue 18:05", StepState.Done),
        RouteStop("Sorting hub", "Wed 07:40", StepState.Active),
        RouteStop("City depot", "Wed, est.", StepState.Upcoming),
        RouteStop("Your door", "Thu, est.", StepState.Upcoming),
    )

    /** The parcel is just under halfway from the sorting hub to the city depot. */
    const val ROUTE_PROGRESS = 1.45f
}

/** The kind of a release, which picks its indicator. */
enum class ReleaseKind { Major, Minor, Patch, Rollback, First }

/** One release in the demo changelog. */
data class Release(
    val version: String,
    val date: String,
    val title: String,
    val notes: List<String>,
    val kind: ReleaseKind,
    val state: StepState,
    val status: String? = null,
)

/** The changelog of "Demo Notes", a made-up notes app, newest first. */
object DemoChangelog {
    const val APP = "Demo Notes"

    val releases = listOf(
        Release(
            "3.2.0", "Planned", "Offline sync",
            listOf("Edit notes without a connection", "Changes sync when you are back online"),
            ReleaseKind.Minor, StepState.Upcoming, status = "Planned",
        ),
        Release(
            "3.1.0", "In beta", "Widgets and quick actions",
            listOf("A home screen widget for pinned notes", "Long press the icon to start a new note"),
            ReleaseKind.Minor, StepState.Active, status = "In beta",
        ),
        Release(
            "3.0.0", "6 weeks ago", "A redesigned home",
            listOf("Notes and folders on one screen", "Larger touch targets everywhere"),
            ReleaseKind.Major, StepState.Done,
        ),
        Release(
            "2.4.1", "4 months ago", "Sync fix, rolled back",
            listOf("Caused duplicate notes for some testers", "Reverted the same day"),
            ReleaseKind.Rollback, StepState.Error, status = "Rolled back",
        ),
        Release(
            "2.4.0", "4 months ago", "Tags and search",
            listOf("Tag notes and filter by tag", "Search inside every note"),
            ReleaseKind.Minor, StepState.Done,
        ),
        Release(
            "2.0.1", "9 months ago", "Small fixes",
            listOf("Fixed a crash when sharing an empty note"),
            ReleaseKind.Patch, StepState.Done,
        ),
        Release(
            "2.0.0", "10 months ago", "Dark theme",
            listOf("A dark theme that follows the system", "New icons"),
            ReleaseKind.Major, StepState.Done,
        ),
        Release(
            "1.0.0", "2 years ago", "First release",
            listOf("Write, pin and share notes"),
            ReleaseKind.First, StepState.Done,
        ),
    )
}

/** The demo signup flow. Nothing is sent anywhere. */
object DemoSignup {
    val steps = listOf("Account", "Profile", "Interests", "Review")
    val interests = listOf("Design", "Travel", "Cooking", "Music", "Photography", "Running", "Books", "Gardening")
    val initialInterests = setOf("Design", "Music", "Books")
}
