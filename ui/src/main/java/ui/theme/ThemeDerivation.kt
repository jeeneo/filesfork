package ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

@Immutable
data class DocumentThemeColors(
    val background: Color? = null,
    val foreground: Color? = null,
    val accent: Color? = null,
    val onAccent: Color? = null,
    val error: Color? = null,
    val outline: Color? = null,
    val scrollbarThumb: Color? = null,
    val currentLine: Color? = null,
    val bracketHighlight: Color? = null,
    val indentGuide: Color? = null,
    val indentGuideCurrent: Color? = null,
    val selectionHandle: Color? = null,
    val matchedTextBackground: Color? = null,
    val selection: Color? = null,
    val lineNumberBackground: Color? = null,
    val lineNumber: Color? = null,
    val lineDivider: Color? = null,
    val nonPrintableChar: Color? = null,
    val barContainer: Color? = null,
    val onBarContainer: Color? = null,
    val topBarContainer: Color? = null,
    val onTopBarContainer: Color? = null,
    val fieldBorderFocused: Color? = null,
    val fieldBorderUnfocused: Color? = null,
)

internal fun deriveThemeColors(mode: ThemeMode, source: DocumentThemeColors): ThemeColors {
    val fallback = DefaultTheme.colors(mode)
    val dark = mode != ThemeMode.LIGHT

    val background = (source.background ?: fallback.editorBackground)
        .compositeOver(fallback.editorBackground)
    val foreground = (source.foreground ?: fallback.colorScheme.onBackground)
        .compositeOver(background)

    val accent = (source.accent ?: fallback.colorScheme.primary).compositeOver(background)
    val onAccent = when {
        source.onAccent != null -> source.onAccent.compositeOver(accent)
        source.accent == null -> fallback.colorScheme.onPrimary
        else -> background
    }
    val errorColor = (source.error ?: fallback.colorScheme.error).compositeOver(background)
    val onError = if (source.error == null) fallback.colorScheme.onError else background
    val outline = (source.outline ?: fallback.colorScheme.outline).compositeOver(background)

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
        onError = onError,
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

    val scrollbarThumb = source.scrollbarThumb ?: fallback.scrollbarThumb
    val barContainer =
        source.barContainer?.compositeOver(background) ?: fallback.barContainer
    val onBarContainer =
        source.onBarContainer?.compositeOver(barContainer) ?: fallback.onBarContainer
    val topBarContainer =
        source.topBarContainer?.compositeOver(background) ?: fallback.topBarContainer
    val onTopBarContainer =
        source.onTopBarContainer?.compositeOver(topBarContainer) ?: fallback.onTopBarContainer

    return ThemeColors(
        colorScheme = scheme,
        editorBackground = background,
        currentLine = source.currentLine?.compositeOver(background) ?: fallback.currentLine,
        bracketHighlight = source.bracketHighlight?.asBackgroundTint()
            ?: fallback.bracketHighlight,
        indentGuide = source.indentGuide?.compositeOver(background) ?: fallback.indentGuide,
        indentGuideCurrent = source.indentGuideCurrent?.compositeOver(background)
            ?: fallback.indentGuideCurrent,
        selectionHandle = source.selectionHandle?.compositeOver(background)
            ?: fallback.selectionHandle,
        matchedTextBackground = (source.matchedTextBackground ?: source.bracketHighlight)
            ?.asBackgroundTint()
            ?: fallback.matchedTextBackground,
        selection = (source.selection ?: source.matchedTextBackground)
            ?.asBackgroundTint()
            ?: fallback.selection,
        lineNumberBackground = source.lineNumberBackground?.compositeOver(background)
            ?: fallback.lineNumberBackground,
        lineNumber = source.lineNumber?.compositeOver(background) ?: fallback.lineNumber,
        lineDivider = source.lineDivider?.compositeOver(background) ?: fallback.lineDivider,
        nonPrintableChar = source.nonPrintableChar?.compositeOver(background)
            ?: fallback.nonPrintableChar,
        scrollbarTrack = source.scrollbarThumb?.copy(alpha = scrollbarThumb.alpha * 0.4f)
            ?: fallback.scrollbarTrack,
        scrollbarThumb = scrollbarThumb,
        barContainer = barContainer,
        onBarContainer = onBarContainer,
        topBarContainer = topBarContainer,
        onTopBarContainer = onTopBarContainer,
        fieldBorderFocused = source.fieldBorderFocused?.compositeOver(background)
            ?: fallback.fieldBorderFocused,
        fieldBorderUnfocused = source.fieldBorderUnfocused?.compositeOver(background)
            ?: fallback.fieldBorderUnfocused,
        markdownPreviewBackground = fallback.markdownPreviewBackground,
        htmlPreviewBackground = fallback.htmlPreviewBackground,
    )
}

private fun Color.asBackgroundTint(): Color = if (alpha >= 1f) copy(alpha = 0.35f) else this
