package io.github.halilozel1903.timeline.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

/**
 * The compose-timeline sample: order tracking, a changelog and a signup stepper, all with bundled demo data.
 * `scripts/screenshots.sh` starts it with `--es scene <scene>`:
 *
 * - `order`: the order tracking screen
 * - `history`: the changelog, one sided on phones
 * - `stepper`: the signup stepper on its third step
 * - `tablet-history`: the changelog alternating on both sides of the line (tablets in landscape)
 *
 * Without a scene it opens order tracking on phones and the changelog on wide screens.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val scene = Scene.from(intent.getStringExtra(EXTRA_SCENE))
        setContent {
            SampleTheme(dark = isSystemInDarkTheme()) {
                // The Surface makes text default to onBackground, so it stays readable in dark mode.
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    SampleApp(scene = scene)
                }
            }
        }
    }

    companion object {
        const val EXTRA_SCENE = "scene"
    }
}
