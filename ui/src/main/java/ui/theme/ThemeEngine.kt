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

enum class ThemeMode { LIGHT, DARK, OLED }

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
    /** Text and icons drawn on [barContainer]. */
    val onBarContainer: Color,
    val topBarContainer: Color,
    /** Text and icons drawn on [topBarContainer]. */
    val onTopBarContainer: Color,
    /** Outline of a text field while it has focus. */
    val fieldBorderFocused: Color,
    /** Outline of a text field while it does not have focus. */
    val fieldBorderUnfocused: Color,
    /** Canvas behind a rendered markdown document; the viewer ships its own dark style. */
    val markdownPreviewBackground: Color,
    /** Canvas behind a previewed HTML document, which looks like a browser in any theme. */
    val htmlPreviewBackground: Color,
)

object DefaultTheme {
    fun colors(mode: ThemeMode): ThemeColors = when (mode) {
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
            onBarContainer = Color(0xFFE3E3E3),
            topBarContainer = Color(0xFF161616),
            onTopBarContainer = Color(0xFFE3E3E3),
            fieldBorderFocused = Color(0xFF888888),
            fieldBorderUnfocused = Color(0xFF525252),
            markdownPreviewBackground = Color(0xFF1E1E1E),
            htmlPreviewBackground = Color(0xFFFFFFFF),
        )

        ThemeMode.OLED -> ThemeColors(
            colorScheme = DarkColorScheme,
            editorBackground = Color(0xFF000000),
            currentLine = Color(0xFF111111),
            bracketHighlight = Color(0xFF202020),
            indentGuide = Color(0xFF242424),
            indentGuideCurrent = Color(0xFF5A5A5A),
            selectionHandle = Color(0xFFF2F2F2),
            matchedTextBackground = Color(0x40F2F2F2),
            selection = Color(0x40F2F2F2),
            lineNumberBackground = Color(0xFF000000),
            lineNumber = Color(0xFF7A7A7A),
            lineDivider = Color(0xFF262626),
            nonPrintableChar = Color(0xFF4A4A4A),
            scrollbarTrack = Color(0x24FFFFFF),
            scrollbarThumb = Color(0x80FFFFFF),
            barContainer = Color(0xFF0A0A0A),
            onBarContainer = Color(0xFFF2F2F2),
            topBarContainer = Color(0xFF0A0A0A),
            onTopBarContainer = Color(0xFFF2F2F2),
            fieldBorderFocused = Color(0xFFA8A8A8),
            fieldBorderUnfocused = Color(0xFF333333),
            markdownPreviewBackground = Color(0xFF000000),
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
            topBarContainer = Color(0xFF616161),
            onTopBarContainer = Color(0xFFFFFFFF),
            barContainer = Color(0xFFE4E4E4),
            onBarContainer = Color(0xFF303030),
            fieldBorderFocused = Color(0xFF5E5E5E),
            fieldBorderUnfocused = Color(0xFFB0B0B0),
            markdownPreviewBackground = Color(0xFF1E1E1E),
            htmlPreviewBackground = Color(0xFFFFFFFF),
        )
    }
}

object ThemeEngine {
    val colors: ThemeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeColors.current

    fun colorsFor(mode: ThemeMode): ThemeColors = DefaultTheme.colors(mode)

    fun colorsFor(mode: ThemeMode, source: DocumentThemeColors): ThemeColors =
        deriveThemeColors(mode, source)
}

internal val LocalThemeColors = staticCompositionLocalOf { DefaultTheme.colors(ThemeMode.DARK) }

@Composable
fun AppTheme(
    darkTheme: Boolean = true,
    colors: ThemeColors? = null,
    content: @Composable () -> Unit,
) {
    val fallback = remember(darkTheme) {
        DefaultTheme.colors(if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT)
    }
    val theme = colors ?: fallback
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
    CompositionLocalProvider(LocalThemeColors provides theme) {
        MaterialTheme(colorScheme = theme.colorScheme, content = content)
    }
}
