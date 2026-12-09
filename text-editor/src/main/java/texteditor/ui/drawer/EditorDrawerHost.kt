package texteditor.ui.drawer

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
class EditorDrawerState(initialValue: DrawerValue = DrawerValue.Closed) {
    internal val anchoredState = AnchoredDraggableState(initialValue)
    val currentValue: DrawerValue
        get() = anchoredState.currentValue
    val isOpen: Boolean
        get() = currentValue == DrawerValue.Open
    val isClosed: Boolean
        get() = currentValue == DrawerValue.Closed
    val currentOffset: Float
        get() = anchoredState.offset

    internal fun updateAnchors(closedOffset: Float) {
        anchoredState.updateAnchors(
            DraggableAnchors {
                DrawerValue.Closed at closedOffset
                DrawerValue.Open at 0f
            },
        )
    }

    suspend fun open() = animateTo(DrawerValue.Open)
    suspend fun close() = animateTo(DrawerValue.Closed)
    private suspend fun animateTo(target: DrawerValue) {
        anchoredState.anchoredDrag(target) { anchors, latestTarget ->
            val end = anchors.positionOf(latestTarget)
            if (end.isNaN()) return@anchoredDrag
            val start = anchoredState.offset.takeIf { !it.isNaN() } ?: end
            animate(start, end, animationSpec = tween(durationMillis = 250)) { value, _ ->
                dragTo(value)
            }
        }
    }
}

@Composable
fun rememberEditorDrawerState(
    initialValue: DrawerValue = DrawerValue.Closed,
): EditorDrawerState = remember { EditorDrawerState(initialValue) }

@Composable
fun Modifier.drawerDragHandle(state: EditorDrawerState): Modifier {
    val flingBehavior = AnchoredDraggableDefaults.flingBehavior(state.anchoredState)
    return anchoredDraggable(
        state = state.anchoredState,
        orientation = Orientation.Horizontal,
        flingBehavior = flingBehavior,
    )
}

private const val ContentDarken = 0.4f

@Composable
fun EditorNavigationDrawer(
    state: EditorDrawerState,
    sheetWidth: Dp,
    modifier: Modifier = Modifier,
    scrimColor: Color = DrawerDefaults.scrimColor,
    drawerContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val sheetWidthPx = with(LocalDensity.current) { sheetWidth.toPx() }
    val flingBehavior = AnchoredDraggableDefaults.flingBehavior(state.anchoredState)

    SideEffect { state.updateAnchors(-sheetWidthPx) }

    val closedOffset = -sheetWidthPx
    fun offset(): Float = state.currentOffset.let { if (it.isNaN()) closedOffset else it }
    fun fraction(): Float = ((offset() - closedOffset) / sheetWidthPx).coerceIn(0f, 1f)

    val scrimVisible by remember(state, sheetWidthPx) {
        derivedStateOf { offset() > closedOffset + 0.5f }
    }

    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    drawRect(Color.Black.copy(alpha = ContentDarken * fraction()))
                },
        ) { content() }

        if (scrimVisible) {
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            color = scrimColor,
                            alpha = scrimColor.alpha * fraction()
                        )
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) { scope.launch { state.close() } }
                    .anchoredDraggable(
                        state = state.anchoredState,
                        orientation = Orientation.Horizontal,
                        flingBehavior = flingBehavior,
                    ),
            )
        }

        Box(
            Modifier
                .offset { IntOffset(offset().roundToInt(), 0) }
                .anchoredDraggable(
                    state = state.anchoredState,
                    orientation = Orientation.Horizontal,
                    flingBehavior = flingBehavior,
                ),
        ) {
            drawerContent()
        }
    }
}
