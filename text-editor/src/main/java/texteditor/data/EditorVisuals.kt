package texteditor.data

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DriveFileMoveRtl
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.theme.ThemeEngine

@Composable
internal fun PreloadSurface() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ThemeEngine.colors.editorBackground,
        content = {},
    )
}

@Composable
internal fun EmptyEditor(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(ThemeEngine.colors.editorBackground),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.DriveFileMoveRtl,
            contentDescription = null,
            modifier = Modifier.size(54.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "No files open",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Open or create a file",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}

@Composable
internal fun EditorLoadingIndicator(modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        color = MaterialTheme.colorScheme.onTertiary,
        trackColor = Color.Transparent,
        gapSize = 0.dp,
        modifier = modifier,
    )
}

private const val PREDICTIVE_BACK_EXIT_MIN_SCALE = 0.75f
private const val PREDICTIVE_BACK_ENTER_MIN_SCALE = 0.95f
private const val PREDICTIVE_BACK_SLIDE_FRACTION = 0.08f

@Composable
internal fun PredictiveFadeOverlay(
    visible: Boolean,
    reveal: () -> Float,
    slideIn: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    scrimColor: Color = Color.Black,
    maxScrimAlpha: Float = 0.8f,
    content: @Composable () -> Unit,
) {
    if (!visible) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val fraction = reveal().coerceIn(0f, 1f)
                drawRect(scrimColor, alpha = fraction * maxScrimAlpha)
            }) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val fraction = reveal().coerceIn(0f, 1f)
                    val minScale = if (slideIn) {
                        PREDICTIVE_BACK_ENTER_MIN_SCALE
                    } else {
                        PREDICTIVE_BACK_EXIT_MIN_SCALE
                    }
                    val scale = minScale + (1f - minScale) * fraction
                    scaleX = scale
                    scaleY = scale
                    if (slideIn) {
                        translationX = size.width * PREDICTIVE_BACK_SLIDE_FRACTION * (1f - fraction)
                    }
                    shape = RoundedCornerShape(cornerRadius.toPx())
                    clip = true
                },
        ) {
            content()
        }
    }
}
