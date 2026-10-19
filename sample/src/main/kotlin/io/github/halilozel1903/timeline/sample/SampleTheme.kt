package io.github.halilozel1903.timeline.sample

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** A teal theme with an amber accent for the Timeline sample. */
@Composable
fun SampleTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFF82D5C8),
            onPrimary = Color(0xFF003731),
            primaryContainer = Color(0xFF005048),
            onPrimaryContainer = Color(0xFF9EF2E4),
            secondary = Color(0xFFB1CCC6),
            onSecondary = Color(0xFF1C3531),
            secondaryContainer = Color(0xFF334B47),
            onSecondaryContainer = Color(0xFFCCE8E2),
            tertiary = Color(0xFFFFB870),
            onTertiary = Color(0xFF4A2800),
            tertiaryContainer = Color(0xFF693C00),
            onTertiaryContainer = Color(0xFFFFDCBE),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF0E1513),
            onBackground = Color(0xFFDDE4E1),
            surface = Color(0xFF0E1513),
            onSurface = Color(0xFFDDE4E1),
            surfaceVariant = Color(0xFF3F4947),
            onSurfaceVariant = Color(0xFFBEC9C6),
            surfaceContainerLowest = Color(0xFF090F0E),
            surfaceContainerLow = Color(0xFF161D1C),
            surfaceContainer = Color(0xFF1A2120),
            surfaceContainerHigh = Color(0xFF252B2A),
            surfaceContainerHighest = Color(0xFF303635),
            outline = Color(0xFF899390),
            outlineVariant = Color(0xFF3F4947),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF006A60),
            onPrimary = Color.White,
            primaryContainer = Color(0xFF9EF2E4),
            onPrimaryContainer = Color(0xFF00201C),
            secondary = Color(0xFF4A635F),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFCCE8E2),
            onSecondaryContainer = Color(0xFF05201C),
            tertiary = Color(0xFF8B5000),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFDCBE),
            onTertiaryContainer = Color(0xFF2C1600),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFF4FBF9),
            onBackground = Color(0xFF161D1C),
            surface = Color(0xFFF4FBF9),
            onSurface = Color(0xFF161D1C),
            surfaceVariant = Color(0xFFDAE5E1),
            onSurfaceVariant = Color(0xFF3F4947),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEFF5F3),
            surfaceContainer = Color(0xFFE9EFED),
            surfaceContainerHigh = Color(0xFFE3EAE7),
            surfaceContainerHighest = Color(0xFFDDE4E1),
            outline = Color(0xFF6F7977),
            outlineVariant = Color(0xFFBEC9C6),
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
