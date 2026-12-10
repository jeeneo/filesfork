package texteditor.data.registry

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import ui.theme.deriveColorScheme

internal fun colorSchemeFor(id: String): ColorScheme {
    val swatches = ThemeRegistry.find(id)?.colors.orEmpty()
        .mapValues { (_, argb) -> Color(argb) }
    return deriveColorScheme(swatches, ThemeRegistry.isDark(id))
}
