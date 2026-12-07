package texteditor.data.registry

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import ui.theme.DefaultTheme
import ui.theme.ThemeColors
import ui.theme.ThemeMode

private val themeColorsCache = mutableMapOf<String, ThemeColors>()

internal fun themeColorsFor(id: String): ThemeColors = synchronized(themeColorsCache) {
    themeColorsCache.getOrPut(id) { deriveThemeColors(id) }
}

private fun deriveThemeColors(id: String): ThemeColors {
    val dark = ThemeRegistry.isDark(id)
    val base = DefaultTheme.colors(if (dark) ThemeMode.DARK else ThemeMode.LIGHT)
    val swatches = ThemeRegistry.find(id)?.colors?.mapValues { (_, argb) -> Color(argb) }
    if (swatches.isNullOrEmpty()) return base

    val background = swatches.pick("editor.background") ?: base.editorBackground
    val foreground =
        swatches.pick("editor.foreground", "foreground") ?: base.colorScheme.onBackground
    val accentSource =
        swatches.pick(
            "button.background",
            "activityBarBadge.background",
            "focusBorder",
            "textLink.foreground",
        ) ?: base.colorScheme.primary
    val accent = accentSource.compositeOver(background)
    val themeOnAccent = swatches.pick("button.foreground", "activityBarBadge.foreground")
        ?.compositeOver(accent)
    val onAccent = themeOnAccent?.takeIf { it.contrastAgainst(accent) >= 3f }
        ?: accent.contrasting()
    val errorColor = (swatches.pick("errorForeground") ?: base.colorScheme.error)
        .compositeOver(background)
    val themeOutline = swatches.pick("editorGroup.border", "editorWidget.border", "panel.border")
        ?.compositeOver(background)
    val outline = themeOutline?.takeIf { it.contrastAgainst(background) >= 3f }
        ?: foreground.copy(alpha = 0.7f).compositeOver(background)
    val subtleSurface = foreground.copy(alpha = 0.04f).compositeOver(background)
    val surfaceContainerHigh = foreground.copy(alpha = if (dark) 0.10f else 0.05f)
        .compositeOver(background)
    val surfaceContainerHighest = foreground.copy(alpha = if (dark) 0.16f else 0.08f)
        .compositeOver(background)

    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.20f).compositeOver(background),
        onPrimaryContainer = accent,
        inversePrimary = accent,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accent.copy(alpha = 0.14f).compositeOver(background),
        onSecondaryContainer = accent,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = accent.copy(alpha = 0.14f).compositeOver(background),
        onTertiaryContainer = accent,
        background = background,
        onBackground = foreground,
        surface = background,
        onSurface = foreground,
        surfaceVariant = subtleSurface,
        onSurfaceVariant = foreground.copy(alpha = 0.75f).compositeOver(background),
        surfaceTint = accent,
        inverseSurface = foreground,
        inverseOnSurface = background,
        error = errorColor,
        onError = errorColor.contrasting(),
        errorContainer = errorColor.copy(alpha = 0.18f).compositeOver(background),
        onErrorContainer = errorColor,
        outline = outline,
        outlineVariant = foreground.copy(alpha = 0.14f).compositeOver(background),
        scrim = Color.Black,
        surfaceBright = if (dark) surfaceContainerHighest else background,
        surfaceDim = if (dark) background else surfaceContainerHigh,
        surfaceContainer = subtleSurface,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = foreground.copy(alpha = 0.02f).compositeOver(background),
        surfaceContainerLowest = background,
    )

    val scrollbarThumb = swatches.pick("scrollbarSlider.background", "scrollbarSlider.hoverBackground")
        ?: foreground.copy(alpha = 0.35f)

    fun tint(vararg keys: String, fallbackAlpha: Float): Color =
        (swatches.pick(*keys) ?: accent.copy(alpha = fallbackAlpha)).asBackgroundTint()

    return ThemeColors(
        colorScheme = scheme,
        editorBackground = background,
        currentLine = swatches.pick("editor.lineHighlightBackground")
            ?: foreground.copy(alpha = 0.06f),
        bracketHighlight = tint("editorBracketMatch.background", fallbackAlpha = 0.16f),
        indentGuide = swatches.pick(
            "editorIndentGuide.background1", "editorIndentGuide.background"
        ) ?: foreground.copy(alpha = 0.12f),
        indentGuideCurrent = swatches.pick(
            "editorIndentGuide.activeBackground1", "editorIndentGuide.activeBackground"
        ) ?: foreground.copy(alpha = 0.40f),
        selectionHandle = swatches.pick("editorCursor.foreground")?.compositeOver(background)
            ?: accent,
        matchedTextBackground = tint(
            "editor.selectionHighlightBackground", "editorBracketMatch.background",
            fallbackAlpha = 0.25f,
        ),
        selection = tint(
            "editor.selectionBackground", "editor.selectionHighlightBackground",
            fallbackAlpha = 0.35f,
        ),
        lineNumberBackground = swatches.pick("editorGutter.background") ?: background,
        lineNumber = swatches.pick("editorLineNumber.foreground")
            ?: foreground.copy(alpha = 0.55f),
        lineDivider = swatches.pick("editorGroup.border", "editorWidget.border")
            ?: foreground.copy(alpha = 0.15f).compositeOver(background),
        nonPrintableChar = swatches.pick("editorWhitespace.foreground")
            ?: foreground.copy(alpha = 0.40f),
        scrollbarTrack = scrollbarThumb.copy(alpha = scrollbarThumb.alpha * 0.4f),
        scrollbarThumb = scrollbarThumb,
        barContainer = swatches.pick(
            "editorGroupHeader.tabsBackground",
            "sideBar.background",
            "activityBar.background",
            "titleBar.activeBackground",
        ) ?: foreground.copy(alpha = 0.04f).compositeOver(background),
        fieldBorderFocused = swatches.pick("focusBorder") ?: accent,
        fieldBorderUnfocused = swatches.pick("input.border", "editorWidget.border")
            ?: foreground.copy(alpha = 0.25f).compositeOver(background),
        markdownPreviewBackground = base.markdownPreviewBackground,
        htmlPreviewBackground = base.htmlPreviewBackground,
    )
}

private fun Map<String, Color>.pick(vararg keys: String): Color? =
    keys.firstNotNullOfOrNull { this[it] }

private fun Color.contrasting(): Color = if (luminance() > 0.5f) Color.Black else Color.White

private fun Color.contrastAgainst(other: Color): Float {
    val first = luminance()
    val second = other.luminance()
    return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

private fun Color.asBackgroundTint(): Color = if (alpha >= 1f) copy(alpha = 0.35f) else this
