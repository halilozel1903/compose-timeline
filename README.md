<p align="center">
  <img src="docs/banner.svg" alt="compose-timeline: vertical and horizontal timelines and steppers for Jetpack Compose" width="100%">
</p>

<p align="center">
  <a href="https://github.com/halilozel1903/compose-timeline/actions/workflows/ci.yml"><img src="https://github.com/halilozel1903/compose-timeline/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://jitpack.io/#halilozel1903/compose-timeline"><img src="https://jitpack.io/v/halilozel1903/compose-timeline.svg" alt="JitPack"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24">
  <img src="https://img.shields.io/badge/phone%20%26%20tablet-ready-006A60" alt="Phone and tablet">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
</p>

**compose-timeline** draws vertical and horizontal timelines and steppers in Jetpack Compose: order tracking, histories and changelogs, onboarding and checkout progress. Timelines are lazy (a `LazyColumn` or a `LazyRow`). Each item has a state (done, active with a pulse, upcoming or error) and an indicator (a dot, an icon, a number or your own composable). Connectors can be solid, dashed, a gradient along the whole timeline, or filled up to a progress point. Content goes on one side of the line or on both, and it can alternate sides on tablets. `Stepper` puts labeled steps across the width and animates its track as you move between steps. Both announce each item's state and position to TalkBack. The layout math is in a small pure Kotlin module with unit tests.

```kotlin
Timeline(
    items = updates,
    stepState = { _, update -> update.state },          // Done, Active, Upcoming or Error
    indicator = { _, update -> TimelineIndicator.Icon(update.icon) },
    connector = TimelineDefaults.dashedConnector(),     // solid when reached, dashed after
    progress = 3.45f,                                   // fill part of the way to the next item
    opposite = { update -> Text(update.time) },         // times on the other side of the line
) { update ->
    Text(update.title, style = MaterialTheme.typography.titleMedium)
    Text(update.detail)
}
```

## Screenshots

CI captures these from the sample app on Android emulators. **All content in the sample is demo data bundled with the app:** a made-up order (`#DEMO-1042` from "the demo store"), the changelog of "Demo Notes", an app that doesn't exist, and a signup form with placeholder values (`alex@example.com`). Nothing comes from a real shop, carrier, app or person. Screenshot scenes turn the pulse animation off, so active items show the still halo that is also shown when the system's "Remove animations" setting is on.

| Order tracking | Changelog | Signup stepper |
| :---: | :---: | :---: |
| <img src="docs/screenshots/phone-order.png" alt="Order tracking for the demo order: a card with the delivery estimate and a horizontal route with four stops, then a vertical timeline of six updates with icons, times on the left, solid connectors up to the active On the way update and a dashed line after it" width="250"> | <img src="docs/screenshots/phone-history.png" alt="The changelog of the made-up Demo Notes app: release cards down a gradient line with star, sparkle, dot and undo indicators, a planned release at the top, one in beta with a halo and a rolled back release in red" width="250"> | <img src="docs/screenshots/phone-stepper.png" alt="A demo signup flow with a four step numbered stepper on its third step, Interests, with topic chips below, Back and Next buttons, and two more steppers: one with icons and an error, one with dots and a gradient track" width="250"> |

**Dark mode**

<img src="docs/screenshots/phone-order-dark.png" alt="The order tracking screen in the dark theme" width="250">

**Tablet:** on a Pixel Tablet in landscape the changelog alternates around a centered line, with the version and date on the other side of each card.

<img src="docs/screenshots/tablet-history.png" alt="A tablet in landscape with a navigation rail and the Demo Notes changelog: release cards alternate left and right of a centered gradient line, with the version and date across the line from each card" width="800">

## Features

- **Lazy timelines in both directions.** `TimelineOrientation.Vertical` uses a `LazyColumn` and `Horizontal` uses a `LazyRow`. You can pass a `LazyListState`, content padding, item keys, and a header and footer that scroll with the timeline.
- **Item states.** `StepState.Done`, `Active`, `Upcoming` and `Error` set the colors of the indicator and the connector. Active items get a pulsing halo. The pulse holds still when you pass `pulse = false` or when the user has turned animations off.
- **Indicators.** `TimelineIndicator.Dot`, `Icon(imageVector)`, `Number()` (a check mark when done, `!` on an error) or `Custom { state -> ... }` for anything you draw. You can choose the indicator per item.
- **Connectors.** Solid, dashed (`LinePattern.Dashed`), dashed only for the pending part, or a gradient that runs through your colors from the first item to the last. The line leaves a gap around each indicator, and a link into an error item is drawn in the error color.
- **Progress-filled connectors.** `progress = 2.5f` fills the line halfway from the third item to the fourth. Without `progress`, every link between two reached items is filled.
- **One or both sides.** Content goes on the `End` side, the `Start` side, or `Alternate`s between them. An `opposite` slot puts a time, date or version across the line. Content gets a `TimelineItemScope` with its index, state and side, so it can align toward the line.
- **Stepper.** Labeled steps get equal slots across the width. The track animates as `currentStep` changes, and you can mark steps as errors, finish the stepper with `completed`, or make steps clickable.
- **Accessibility.** Each item is one merged node with a collection item position and a state description such as "In progress, Step 4 of 6". The stepper reports its progress, the selected step and each step's position. You can translate all strings with `StepDescriptions`.
- **Right-to-left layouts.** Sides and horizontal lines mirror automatically.
- **Pure Kotlin core** (`compose-timeline-core`). It has step states, sides, side widths, connector segments, link fills, dashes, gradient positions, stepper geometry and pulse frames, all unit tested.

## Installation

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    implementation("com.github.halilozel1903.compose-timeline:compose-timeline:1.1.0")

    // Pure Kotlin logic only (states, geometry, fills):
    // implementation("com.github.halilozel1903.compose-timeline:compose-timeline-core:1.1.0")
}
```

> The build is also set up for Maven Central (`io.github.halilozel1903:compose-timeline`) through the vanniktech publish plugin.

## Usage

**States from a current index**

```kotlin
val steps = listOf("Ordered", "Packed", "Shipped", "Delivered")
val states = TimelineMath.statesOf(count = steps.size, currentIndex = 2)   // Done, Done, Active, Upcoming

Timeline(items = steps, stepState = { index, _ -> states[index] }) { title ->
    Text(title, Modifier.padding(top = 4.dp))
}
```

**Alternating on tablets, with something across the line**

```kotlin
Timeline(
    items = releases,
    stepState = { _, release -> release.state },
    contentSide = if (isWide) ContentSide.Alternate else ContentSide.End,
    connector = TimelineDefaults.gradientConnector(listOf(Color(0xFFFFB870), Color(0xFF006A60))),
    sizes = TimelineSizes(indicatorOffset = 10.dp),
    opposite = if (isWide) { { release -> Text(release.date) } } else null,
    header = { Text("Changelog", style = MaterialTheme.typography.headlineSmall) },
) { release ->
    // side is Side.Start or Side.End: align toward the line
    ReleaseCard(release, alignEnd = side == Side.Start)
}
```

**Horizontal**

```kotlin
Timeline(
    items = stops,
    stepState = { _, stop -> stop.state },
    orientation = TimelineOrientation.Horizontal,
    progress = 1.45f,
    sizes = TimelineSizes(horizontalItemWidth = 96.dp),
) { stop ->
    Text(stop.name, textAlign = TextAlign.Center)
}
```

Horizontal items are `horizontalItemWidth` wide. Content below the line wraps to its height. The area above the line (for `opposite` or start-side content) is `horizontalStartHeight` tall, which keeps every item's line at the same height.

**Stepper**

```kotlin
var step by rememberSaveable { mutableIntStateOf(0) }

Stepper(
    steps = listOf("Account", "Profile", "Interests", "Review"),
    currentStep = step,
    onStepClick = { if (it < step) step = it },     // go back to a finished step
    modifier = Modifier.fillMaxWidth(),
)
Button(onClick = { step++ }) { Text("Next") }
```

### `Timeline` parameters

| Parameter | Default | What it does |
| --- | --- | --- |
| `items` | | The items, in order along the line |
| `stepState` | | `(index, item) -> StepState` |
| `orientation` | `Vertical` | `Vertical` (lazy column) or `Horizontal` (lazy row) |
| `contentSide` | `ContentSide.End` | `End`, `Start` or `Alternate` |
| `indicator` | `Dot` | `(index, item) -> TimelineIndicator`: `Dot`, `Icon`, `Number`, `Custom` |
| `connector` | `TimelineDefaults.connector()` | Thickness, reached and pending `LinePattern`s, gradient, gap, cap |
| `progress` | `null` | Fills connectors up to this point, in items |
| `colors` | `TimelineDefaults.colors()` | Done, active, upcoming, error and track colors, from the Material 3 scheme |
| `sizes` | `TimelineSizes()` | Indicator size and offset, spacing, opposite share, horizontal item size |
| `pulse` | `true` | The halo around active indicators |
| `descriptions` | English | `StepDescriptions`: what TalkBack says for states and positions |
| `state`, `contentPadding`, `userScrollEnabled`, `key` | | Passed to the lazy list |
| `header`, `footer` | `null` | Content before and after the items |
| `opposite` | `null` | `TimelineItemScope.(item)` content across the line |
| `content` | | `TimelineItemScope.(item)` content |

### `Stepper` parameters

| Parameter | Default | What it does |
| --- | --- | --- |
| `steps` | | The label of each step |
| `currentStep` | | The active step |
| `completed` | `false` | Marks every step done |
| `errorSteps` | none | Steps drawn as errors |
| `indicator` | `Number()` | `(index) -> TimelineIndicator` |
| `connector`, `colors` | defaults | As for `Timeline` |
| `indicatorSize` | `32.dp` | The size of each indicator |
| `pulse` | `true` | The halo around the active step |
| `animationSpec` | 500 ms tween | How the track fills; it snaps when animations are off |
| `labelStyle` | `labelMedium` | The label text style |
| `onStepClick` | `null` | Makes steps clickable |

### Styling

| API | What it does |
| --- | --- |
| `TimelineDefaults.connector()`, `dashedConnector()`, `gradientConnector(colors)` | Ready-made `ConnectorStyle`s |
| `ConnectorStyle(thickness, reachedPattern, pendingPattern, gradient, gap, cap)` | A custom connector |
| `TimelineDefaults.colors(...)`, `TimelineColors.copy(...)` | Colors per state, the track, and content on indicators |
| `TimelineSizes(...)` | `indicatorSize`, `dotSize`, `indicatorOffset`, `contentSpacing`, `itemSpacing`, `oppositeFraction`, `horizontalItemWidth`, `horizontalStartHeight` |
| `TimelineItemScope` | `index`, `count`, `state`, `side`, `orientation`, `isFirst`, `isLast` |
| `StepDescriptions(done, active, upcoming, error, position)` | Accessibility strings, translatable |

## The core module

`compose-timeline-core` doesn't depend on Android or Compose. The composables are built on it, and you can use it in tests or in other UI toolkits:

```kotlin
TimelineMath.statesOf(4, currentIndex = 2, errorIndices = setOf(3))   // Done, Done, Active, Error
TimelineMath.sideOf(index = 3, ContentSide.Alternate)                 // Side.Start
TimelineMath.sideWidths(total = 400f, rail = 40f, spacing = 20f, startFraction = 0.5f)  // 160, 160
TimelineMath.railSegments(length = 120f, indicatorStart = 10f, indicatorSize = 30f, gap = 4f,
    hasBefore = true, hasAfter = true)                                // before 0..6, after 44..120
TimelineMath.linkFill(link = 2, progress = 2.4f)                      // 0.4
TimelineMath.halves(0.75f)                                            // first half full, second half 0.5
TimelineMath.dashes(Span(0f, 25f), dash = 6f, gap = 4f)               // 0..6, 10..16, 20..25
StepperMath.centers(count = 4, width = 400f)                          // 50, 150, 250, 350
StepperMath.fillEnd(StepperMath.centers(4, 400f), progress = 1.5f)    // 200
PulseMath.frame(0.5f)                                                 // scale 1.675, alpha 0.175
StepDescriptions().stateDescription(StepState.Active, 2, 4)           // "In progress, Step 3 of 4"
```

| API | What it does |
| --- | --- |
| `StepState`, `ContentSide`, `Side` | Item states and sides |
| `TimelineMath` | States from a current index, sides, side widths, connector segments, link fills and halves, dashes, gradient positions |
| `StepperMath` | Step slots and centers, hit testing, track fill, progress target |
| `PulseMath` | The pulse animation's frames and the still halo |
| `StepDescriptions` | Accessibility descriptions of states and positions |

## Sample app

The `sample` module has three screens, all built from **demo data** in [`DemoData.kt`](sample/src/main/kotlin/io/github/halilozel1903/timeline/sample/DemoData.kt):

- **Order**: demo order `#DEMO-1042`. It has a horizontal route with a gradient connector, then a vertical timeline of updates with icon indicators, times across the line, a dashed pending line and a connector filled partway to the next update.
- **History**: the changelog of "Demo Notes", a made-up app, with major, feature, fix and rolled back releases, a custom indicator for 1.0 and a gradient line. It's one-sided on phones and alternates on tablets.
- **Signup**: a demo signup flow with a numbered stepper above each step's form, plus steppers with icons and an error, and with dots and a gradient track. Nothing is sent anywhere.

Phones get a bottom navigation bar. Screens 840 dp and wider get a navigation rail. The sample opens a fixed screen from an intent extra, which `scripts/screenshots.sh` uses:

```bash
./gradlew :sample:installDebug
adb shell am start -n io.github.halilozel1903.timeline.sample/.MainActivity --es scene stepper
```

`scene` is one of `order`, `history`, `stepper` or `tablet-history`. Each scene logs `SCENE_READY <scene>` once it has settled. CI waits for that line, then captures the phone scenes on a Pixel 7 (plus order tracking in dark mode) and `tablet-history` on a Pixel Tablet in landscape. It checks each capture for the screen's text and fails on blank images.

## Project structure

| Module | What it is |
| --- | --- |
| `timeline-core` | Pure Kotlin: states, sides, connector geometry and fills, stepper math. Published as `compose-timeline-core` |
| `timeline` | Compose: `Timeline`, `Stepper`, `TimelineDefaults`. Published as `compose-timeline` |
| `sample` | Order tracking, a changelog and a signup stepper, with screenshot scenes |

## Requirements

- Android with `minSdk` 24 or higher
- `compileSdk` 37.1 or higher (Compose BOM 2026.12 asks for it)
- For the pure Kotlin module: any JVM or Android project on Java 17
- To build this repository: JDK 17 or newer and Android SDK 37.2; the Gradle wrapper downloads the rest

## Tech stack

Kotlin 2.5 · AGP 9.5 with built-in Kotlin · Gradle 9.9 · Jetpack Compose (BOM 2026.12) and Material 3 · lazy lists, a multi-slot `Layout` and `Canvas` connectors · GitHub Actions with Android emulators

## Contributing

Issues and pull requests are welcome. Please run `./gradlew test` before opening a PR.

## License

MIT. See [LICENSE](LICENSE).
