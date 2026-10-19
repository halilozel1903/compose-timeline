package io.github.halilozel1903.timeline.sample

/** Screenshot scenes, picked with the `scene` intent extra. */
enum class Scene(val key: String, val tab: Tab) {
    /** Order tracking: a horizontal route and a vertical timeline with times on the start side. */
    Order("order", Tab.Order),

    /** The changelog, one sided. */
    History("history", Tab.History),

    /** The signup stepper on its third step. */
    Stepper("stepper", Tab.Signup),

    /** The changelog alternating on both sides of the line (tablets in landscape). */
    TabletHistory("tablet-history", Tab.History),
    ;

    companion object {
        fun from(key: String?): Scene? = entries.firstOrNull { it.key == key }
    }
}

/** The sample's three screens. */
enum class Tab(val label: String) {
    Order("Order"),
    History("History"),
    Signup("Signup"),
}
