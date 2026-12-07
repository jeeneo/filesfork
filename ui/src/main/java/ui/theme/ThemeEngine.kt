package ui.theme

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode { LIGHT, DARK }

@Immutable
data class ThemeColors(
    val colorScheme: ColorScheme,
    /** Behind the editor, the drawer's file list, settings and the preview chrome. */
    val editorBackground: Color,
    /** Tint painted behind the cursor's line. */
    val currentLine: Color,
    /** Tint painted behind a matched bracket pair. */
    val bracketHighlight: Color,
    /** Vertical indent guide on lines other than the cursor's. */
    val indentGuide: Color,
    /** Indent guide on the cursor's line. */
    val indentGuideCurrent: Color,
    /** Grab handles on a text selection. */
    val selectionHandle: Color,
    /** Tint behind the other half of a matched bracket pair. */
    val matchedTextBackground: Color,
    /** Selected text and the text cursor. */
    val selection: Color,
    /** Gutter behind the line numbers. */
    val lineNumberBackground: Color,
    /** Line numbers, for both the current line and the rest. */
    val lineNumber: Color,
    /** Rule between the line number gutter and the text. */
    val lineDivider: Color,
    /** Invisible characters: tabs, trailing spaces and the line separator. */
    val nonPrintableChar: Color,
    /** Groove an editor scrollbar runs in. */
    val scrollbarTrack: Color,
    /** The draggable part of an editor scrollbar. */
    val scrollbarThumb: Color,
    /** All bars around the editor: symbol bar, search bar and document tabs. */
    val barContainer: Color,
    /** Outline of a text field while it has focus. */
    val fieldBorderFocused: Color,
    /** Outline of a text field while it does not have focus. */
    val fieldBorderUnfocused: Color,
    /** Canvas behind a rendered markdown document; the viewer ships its own dark style. */
    val markdownPreviewBackground: Color,
    /** Canvas behind a previewed HTML document, which looks like a browser in any theme. */
    val htmlPreviewBackground: Color,
)

interface AppColorTheme {
    val id: String
    val displayName: String
    fun colors(mode: ThemeMode): ThemeColors
}

object DefaultTheme : AppColorTheme {
    override val id: String = ThemeEngine.DEFAULT_THEME_ID
    override val displayName: String = "Default"

    override fun colors(mode: ThemeMode): ThemeColors = when (mode) {
        ThemeMode.DARK -> ThemeColors(
            colorScheme = DarkColorScheme,
            editorBackground = Color(0xFF2B2B2B),
            currentLine = Color(0xFF323232),
            bracketHighlight = Color(0xFF323232),
            indentGuide = Color(0xFF3A3A3A),
            indentGuideCurrent = Color(0xFF555555),
            selectionHandle = Color(0xFFE3E3E3),
            matchedTextBackground = Color(0x33E3E3E3),
            selection = Color(0x33E3E3E3),
            lineNumberBackground = Color(0xFF36383A),
            lineNumber = Color(0xFF919191),
            lineDivider = Color(0xFF4A4A4A),
            nonPrintableChar = Color(0xFF545454),
            scrollbarTrack = Color(0x29FFFFFF),
            scrollbarThumb = Color(0x80FFFFFF),
            barContainer = Color(0xFF2A2A2A),
            fieldBorderFocused = Color(0xFF888888),
            fieldBorderUnfocused = Color(0xFF525252),
            markdownPreviewBackground = Color(0xFF1E1E1E),
            htmlPreviewBackground = Color(0xFFFFFFFF),
        )

        ThemeMode.LIGHT -> ThemeColors(
            colorScheme = LightColorScheme,
            editorBackground = Color(0xFFF5F5F5),
            currentLine = Color(0xFFEAEAEA),
            bracketHighlight = Color(0xFFDCDCDC),
            indentGuide = Color(0xFFD3D3D3),
            indentGuideCurrent = Color(0xFFA9A9A9),
            selectionHandle = Color(0xFF54494B),
            matchedTextBackground = Color(0x44C9D0D9),
            selection = Color(0x44C9D0D9),
            lineNumberBackground = Color(0xFFEFEFEF),
            lineNumber = Color(0xFF6D705B),
            lineDivider = Color(0xFFDCDCDC),
            nonPrintableChar = Color(0xFFAAAAAA),
            scrollbarTrack = Color(0x1F000000),
            scrollbarThumb = Color(0x59000000),
            barContainer = Color(0xFFE4E4E4),
            fieldBorderFocused = Color(0xFF5E5E5E),
            fieldBorderUnfocused = Color(0xFFB0B0B0),
            markdownPreviewBackground = Color(0xFF1E1E1E),
            htmlPreviewBackground = Color(0xFFFFFFFF),
        )
    }
}

object ThemeEngine {
    const val DEFAULT_THEME_ID = "default"
    val themes: List<AppColorTheme> = listOf(DefaultTheme)
    fun byId(id: String?): AppColorTheme =
        themes.firstOrNull { it.id == id } ?: DefaultTheme
    fun colors(themeId: String?, mode: ThemeMode): ThemeColors = byId(themeId).colors(mode)
    val colors: ThemeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeColors.current
}

internal val LocalThemeColors = staticCompositionLocalOf { DefaultTheme.colors(ThemeMode.DARK) }

@Composable
fun AppTheme(
    themeId: String = ThemeEngine.DEFAULT_THEME_ID,
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = remember(themeId, darkTheme) {
        ThemeEngine.colors(themeId, if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT)
    }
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
    CompositionLocalProvider(LocalThemeColors provides colors) {
        MaterialTheme(colorScheme = colors.colorScheme, content = content)
    }
}
