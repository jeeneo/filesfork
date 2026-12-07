package texteditor.ui.dialogs.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import texteditor.data.registry.ThemeRegistry

@Composable
fun ThemeChoiceDialog(
    themes: List<ThemeRegistry.ThemeInfo>,
    selectedId: String,
    onThemeSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    SingleChoiceDialog(
        title = "Theme",
        options = themes,
        selected = themes.firstOrNull { it.id == selectedId },
        label = { it.displayName },
        trailing = { ThemeSwatch(it) },
        onSelect = { onThemeSelected(it.id) },
        onDismiss = onDismiss,
    )
}

@Composable
private fun ThemeSwatch(theme: ThemeRegistry.ThemeInfo) {
    val background =
        theme.color("editor.background") ?: Color(if (theme.isDark) 0xFF1E1E1E else 0xFFFFFFFF)
    val foreground = theme.color("editor.foreground", "foreground")
        ?: Color(if (theme.isDark) 0xFFD4D4D4 else 0xFF303030)
    val accent = theme.color(
        "button.background",
        "activityBarBadge.background",
        "focusBorder",
        "textLink.foreground",
    ) ?: foreground

    Row(
        modifier = Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SwatchLine(foreground.copy(alpha = 0.85f), width = 18.dp)
            SwatchLine(foreground.copy(alpha = 0.45f), width = 12.dp)
        }
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accent)
        )
    }
}

@Composable
private fun SwatchLine(color: Color, width: Dp) {
    Box(
        Modifier
            .size(width = width, height = 3.dp)
            .clip(RoundedCornerShape(1.5.dp))
            .background(color)
    )
}

private fun ThemeRegistry.ThemeInfo.color(vararg keys: String): Color? =
    keys.firstNotNullOfOrNull { colors[it] }?.let(::Color)

@Composable
private fun <T> SingleChoiceDialog(
    title: String,
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    trailing: @Composable (T) -> Unit = {},
) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column {
            LazyColumn {
                items(options) { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(option)
                                onDismiss()
                            }
                            .padding(vertical = 4.dp),
                    ) {
                        RadioButton(selected = option == selected, onClick = {
                            onSelect(option)
                            onDismiss()
                        })
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = label(option),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(12.dp))
                        trailing(option)
                    }
                }
            }
        }
    }, confirmButton = {
        TextButton(onClick = onDismiss) { Text("Cancel") }
    })
}
