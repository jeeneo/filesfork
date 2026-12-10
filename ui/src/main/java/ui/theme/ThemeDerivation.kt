package ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min

private const val TEXT_CONTRAST = 4.5f
private const val OUTLINE_CONTRAST = 3f
private const val BORDER_CONTRAST = 1.6f

fun deriveColorScheme(swatches: Map<String, Color>, isDark: Boolean): ColorScheme {
    val base = if (isDark) DarkColorScheme else LightColorScheme

    val background = swatches.swatch("editor.background") ?: base.background
    val text = readable(
        (swatches.swatch("editor.foreground", "foreground") ?: base.onBackground)
            .compositeOver(background),
        background,
        TEXT_CONTRAST,
    )
    val accent = readable(
        (swatches.swatch(
            "button.background",
            "activityBarBadge.background",
            "focusBorder",
            "textLink.foreground",
        ) ?: base.primary).compositeOver(background),
        background,
        TEXT_CONTRAST,
    )
    val error = readable(
        (swatches.swatch("errorForeground") ?: base.error).compositeOver(background),
        background,
        TEXT_CONTRAST,
    )

    val tabsBar = swatches.swatch(
        "editorGroupHeader.tabsBackground",
        "sideBar.background",
        "activityBar.background",
    )?.compositeOver(background)
        ?: elevated(background, text, if (isDark) 0.05f else 0.03f, 1.10f)
    val topBar = swatches.swatch(
        "titleBar.activeBackground",
        "editorGroupHeader.tabsBackground",
        "sideBar.background",
    )?.compositeOver(background)
        ?: elevated(background, text, if (isDark) 0.03f else 0.02f, 1.06f)

    val container = elevated(
        background, text,
        if (isDark) 0.05f else 0.03f,
        if (isDark) 1.15f else 1.08f,
    )
    val containerHigh = elevated(
        background, text,
        if (isDark) 0.08f else 0.05f,
        if (isDark) 1.26f else 1.15f,
    )
    val containerHighest = elevated(
        background, text,
        if (isDark) 0.12f else 0.08f,
        if (isDark) 1.38f else 1.24f,
    )
    val outline = readable(
        (swatches.swatch("editorGroup.border", "editorWidget.border", "panel.border")
            ?: base.outline).compositeOver(background),
        containerHighest,
        OUTLINE_CONTRAST,
    )

    val accentContainer =
        accent.copy(alpha = if (isDark) 0.22f else 0.16f).compositeOver(background)
    val accentContainerSubtle =
        accent.copy(alpha = if (isDark) 0.14f else 0.10f).compositeOver(background)
    val errorContainer =
        error.copy(alpha = if (isDark) 0.20f else 0.14f).compositeOver(background)
    val onAccent = onColor(accent, text, background)
    val onAccentContainer = onColor(accentContainer, text, background)
    val onAccentContainerSubtle = onColor(accentContainerSubtle, text, background)

    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        inversePrimary = accent,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accentContainerSubtle,
        onSecondaryContainer = onAccentContainerSubtle,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = accentContainerSubtle,
        onTertiaryContainer = onAccentContainerSubtle,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = container,
        onSurfaceVariant = readable(
            text.copy(alpha = 0.75f).compositeOver(background),
            background,
            TEXT_CONTRAST,
        ),
        surfaceTint = containerHigh,
        inverseSurface = text,
        inverseOnSurface = background,
        error = error,
        onError = onColor(error, text, background),
        errorContainer = errorContainer,
        onErrorContainer = onColor(errorContainer, text, background),
        outline = outline,
        outlineVariant = elevated(
            background,
            text,
            if (isDark) 0.14f else 0.10f,
            BORDER_CONTRAST,
        ),
        scrim = Color.Black,
        surfaceBright = if (isDark) containerHighest else background,
        surfaceDim = if (isDark) background else containerHigh,
        surfaceContainer = container,
        surfaceContainerHigh = containerHigh,
        surfaceContainerHighest = containerHighest,
        surfaceContainerLow = tabsBar,
        surfaceContainerLowest = topBar,
    )
}

private fun Map<String, Color>.swatch(vararg keys: String): Color? =
    keys.firstNotNullOfOrNull { this[it] }

private fun contrastRatio(a: Color, b: Color): Float {
    val aLuminance = a.luminance() + 0.05f
    val bLuminance = b.luminance() + 0.05f
    return max(aLuminance, bLuminance) / min(aLuminance, bLuminance)
}

private fun onColor(surface: Color, text: Color, page: Color): Color =
    if (contrastRatio(surface, text) >= contrastRatio(surface, page)) text else page

private fun readable(color: Color, background: Color, minContrast: Float): Color {
    if (contrastRatio(color, background) >= minContrast) return color
    val target = if (background.luminance() > 0.5f) Color.Black else Color.White
    var amount = 0f
    var result = color
    while (contrastRatio(result, background) < minContrast && amount < 1f) {
        amount = min(1f, amount + 0.05f)
        result = lerp(color, target, amount)
    }
    return result
}

private fun elevated(
    background: Color,
    foreground: Color,
    alpha: Float,
    minContrast: Float,
): Color {
    var amount = alpha
    var result = foreground.copy(alpha = amount).compositeOver(background)
    while (contrastRatio(result, background) < minContrast && amount < 0.75f) {
        amount = min(0.75f, amount + 0.02f)
        result = foreground.copy(alpha = amount).compositeOver(background)
    }
    return result
}
