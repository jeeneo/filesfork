package ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Bases for [deriveColorScheme]. Only the roles a theme JSON can be missing are listed;
 * the derivation assigns every other role itself, so Material's own purple palette never
 * reaches the app.
 */
internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF5E5E5E),
    background = Color(0xFFF9F9F9),
    onBackground = Color(0xFF303030),
    error = Color(0xFFB3261E),
    outline = Color(0xFF767676),
)

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFC6C6C6),
    background = Color(0xFF1E1E1E),
    onBackground = Color(0xFFF1F1F1),
    error = Color(0xFFF2B8B5),
    outline = Color(0xFF919191),
)
