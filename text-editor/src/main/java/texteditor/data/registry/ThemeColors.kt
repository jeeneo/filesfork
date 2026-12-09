package texteditor.data.registry

import androidx.compose.ui.graphics.Color
import ui.theme.DocumentThemeColors
import ui.theme.ThemeColors
import ui.theme.ThemeEngine
import ui.theme.ThemeMode

private val STATIC_UI_THEME_IDS = setOf<String>()

private val themeColorsCache = mutableMapOf<String, ThemeColors>()

internal fun themeColorsFor(id: String): ThemeColors = synchronized(themeColorsCache) {
    themeColorsCache.getOrPut(id) { buildThemeColors(id) }
}

private fun buildThemeColors(id: String): ThemeColors {
    val mode = themeModeFor(id)
    val swatches = ThemeRegistry.find(id)?.colors
        ?.mapValues { (_, argb) -> Color(argb) }
        .orEmpty()
    val source = if (id in STATIC_UI_THEME_IDS) null else documentColors(swatches)
    return if (source == null) {
        ThemeEngine.colorsFor(mode)
    } else {
        ThemeEngine.colorsFor(mode, source)
    }
}

private fun documentColors(swatches: Map<String, Color>): DocumentThemeColors? {
    if (swatches.isEmpty()) return null
    val accent = swatches.pickAccent()
    val bar = swatches.pickPair(
        "editorGroupHeader.tabsBackground" to "tab.activeForeground",
        "sideBar.background" to "sideBar.foreground",
        "activityBar.background" to "activityBar.foreground",
        "titleBar.activeBackground" to "titleBar.activeForeground",
    )
    val topBar = swatches.pickPair(
        "titleBar.activeBackground" to "titleBar.activeForeground",
        "editorGroupHeader.tabsBackground" to "tab.activeForeground",
        "sideBar.background" to "sideBar.foreground",
        "activityBar.background" to "activityBar.foreground",
    )
    return DocumentThemeColors(
        background = swatches.pick("editor.background"),
        foreground = swatches.pick("editor.foreground", "foreground"),
        accent = accent?.first,
        onAccent = accent?.second,
        error = swatches.pick("errorForeground"),
        outline = swatches.pick("editorGroup.border", "editorWidget.border", "panel.border"),
        scrollbarThumb = swatches.pick(
            "scrollbarSlider.background",
            "scrollbarSlider.hoverBackground",
        ),
        currentLine = swatches.pick("editor.lineHighlightBackground"),
        bracketHighlight = swatches.pick("editorBracketMatch.background"),
        indentGuide = swatches.pick(
            "editorIndentGuide.background1",
            "editorIndentGuide.background",
        ),
        indentGuideCurrent = swatches.pick(
            "editorIndentGuide.activeBackground1",
            "editorIndentGuide.activeBackground",
        ),
        selectionHandle = swatches.pick("editorCursor.foreground"),
        matchedTextBackground = swatches.pick("editor.selectionHighlightBackground"),
        selection = swatches.pick("editor.selectionBackground"),
        lineNumberBackground = swatches.pick("editorGutter.background"),
        lineNumber = swatches.pick("editorLineNumber.foreground"),
        lineDivider = swatches.pick("editorGroup.border", "editorWidget.border"),
        nonPrintableChar = swatches.pick("editorWhitespace.foreground"),
        barContainer = bar?.first,
        onBarContainer = bar?.second,
        topBarContainer = topBar?.first,
        onTopBarContainer = topBar?.second,
        fieldBorderFocused = swatches.pick("focusBorder"),
        fieldBorderUnfocused = swatches.pick("input.border", "editorWidget.border"),
    )
}

private fun Map<String, Color>.pickAccent(): Pair<Color, Color?>? {
    pick("textLink.foreground")?.let { return it to null }
    pickPair("button.background" to "button.foreground")?.let { return it }
    pickPair("activityBarBadge.background" to "activityBarBadge.foreground")?.let { return it }
    pick("focusBorder")?.let { return it to null }
    return null
}

private fun Map<String, Color>.pickPair(
    vararg keys: Pair<String, String>,
): Pair<Color, Color>? =
    keys.firstNotNullOfOrNull { (backgroundKey, foregroundKey) ->
        val background = this[backgroundKey]
        val foreground = this[foregroundKey]
        if (background != null && foreground != null) background to foreground else null
    }

private fun Map<String, Color>.pick(vararg keys: String): Color? =
    keys.firstNotNullOfOrNull { this[it] }

private fun themeModeFor(id: String): ThemeMode = when {
    id == ThemeRegistry.OLED_THEME_ID -> ThemeMode.OLED
    ThemeRegistry.isDark(id) -> ThemeMode.DARK
    else -> ThemeMode.LIGHT
}
