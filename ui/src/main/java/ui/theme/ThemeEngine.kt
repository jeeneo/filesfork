package ui.theme

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect

@Composable
fun AppTheme(
    darkTheme: Boolean = true,
    colorScheme: ColorScheme = deriveColorScheme(emptyMap(), darkTheme),
    content: @Composable () -> Unit,
) {
    val activity = LocalActivity.current
    SideEffect {
        val style = if (darkTheme) {
            SystemBarStyle.dark(
                scrim = android.graphics.Color.TRANSPARENT
            )
        } else {
            SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        }
        (activity as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = style, navigationBarStyle = style
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
