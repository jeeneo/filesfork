package texteditor.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import texteditor.SoraEditorViewModel
import texteditor.data.registry.FontRegistry
import ui.SimpleShadow
import ui.theme.ThemeEngine
import java.io.File

@Composable
fun EditorSettingsScreen(
    viewModel: SoraEditorViewModel,
    onNavigateUp: () -> Unit,
) {
    val context = LocalContext.current
    val fontDisplayName =
        viewModel.fontOptions.find { it.id == viewModel.selectedFont }?.displayName
            ?: viewModel.systemFontOptions.find { it.id == viewModel.selectedFont }?.displayName
            ?: File(viewModel.selectedFont).name
    val fontFamily = remember(viewModel.selectedFont) {
        FontFamily(FontRegistry.loadTypeface(context, viewModel.selectedFont))
    }
    Surface(
        modifier = Modifier.fillMaxSize(), color = ThemeEngine.colors.editorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ThemeEngine.colors.topBarContainer,
                contentColor = ThemeEngine.colors.onTopBarContainer,
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(bottom = 8.dp),
                ) {
                    SectionHeader("Appearance")
                    SettingsRow(
                        label = "Theme",
                        description = "Change themes",
                        onClick = { viewModel.openThemeDialog() },
                        trailing = { ValueWithChevron(viewModel.editorThemeName) },
                    )
                    SettingsRow(
                        label = "Font",
                        description = "Change the editors font",
                        onClick = { viewModel.openFontDialog() },
                        trailing = { ValueWithChevron(fontDisplayName, fontFamily) },
                    )
                    HorizontalDivider(thickness = 0.4.dp, color = DividerDefaults.color.copy(0.8f))
                    SectionHeader("Editor")
                    SettingsRow(
                        label = "Autofocus editor",
                        description = "Focus the editor automatically",
                        onClick = { viewModel.toggleAutofocus() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.autoFocus)
                        })
                    SettingsRow(
                        label = "Syntax highlighting",
                        description = "Show language colors",
                        onClick = { viewModel.toggleSyntaxHighlight() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.syntaxHighlight)
                        },
                    )
                    SettingsRow(
                        label = "Line numbers",
                        description = "Show number line",
                        onClick = { viewModel.toggleLineNumbers() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.lineNumbers)
                        },
                    )
                    SettingsRow(
                        label = "Minimap",
                        description = "Show minimap on end",
                        onClick = { viewModel.toggleMinimap() },
                        trailing = { SettingsSwitch(checked = viewModel.miniMap) },
                    )
                    SettingsRow(
                        label = "Minimap blocks",
                        description = "Show blocks in minimap instead of text",
                        enabled = viewModel.miniMap,
                        onClick = { viewModel.toggleMinimapBlocks() },
                        trailing = {
                            SettingsSwitch(
                                checked = viewModel.miniMapBlocks,
                                enabled = viewModel.miniMap,
                            )
                        },
                    )
                    SettingsRow(
                        label = "Symbol bar",
                        description = "Show bar on bottom",
                        onClick = { viewModel.toggleSymbolBar() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.symbolBar)
                        },
                    )
                    SettingsRow(
                        label = "Invisible characters",
                        description = "Show hinted glyphs",
                        onClick = { viewModel.toggleInvisibleChars() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.invisibleChars)
                        },
                    )
                    SettingsRow(
                        label = "Tabs",
                        description = "Show tabs at the top for opened files",
                        onClick = { viewModel.toggleTabs() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.documentTabs)
                        })
                    HorizontalDivider(thickness = 0.4.dp, color = DividerDefaults.color.copy(0.8f))
                    SectionHeader("Preview")
                    SettingsRow(
                        label = "JavaSript",
                        description = "Allow JS inside previewed HTML files to run",
                        onClick = { viewModel.togglePreviewJavaScript() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.previewJavaScript)
                        },
                    )
                    SettingsRow(
                        label = "Remote content",
                        description = "Allow the preview to load resources from the internet",
                        onClick = { viewModel.togglePreviewRemoteContent() },
                        trailing = {
                            SettingsSwitch(checked = viewModel.previewRemoteContent)
                        },
                    )
                }
                SimpleShadow()
            }
        }
    }
}

@Composable
private fun SettingsSwitch(
    checked: Boolean,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = null,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainer,
            uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            uncheckedThumbColor = MaterialTheme.colorScheme.surfaceTint,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingsRow(
    label: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.38f
    ListItem(
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
        ),
        headlineContent = { Text(label) },
        supportingContent = { Text(description) },
        trailingContent = trailing,
    )
}

@Composable
private fun ValueWithChevron(value: String, fontFamily: FontFamily? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = fontFamily,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 140.dp),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(start = 4.dp)
                .size(20.dp),
        )
    }
}
