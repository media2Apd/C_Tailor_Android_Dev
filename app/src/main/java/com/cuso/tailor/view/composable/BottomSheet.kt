package com.cuso.tailor.view.composable

import android.annotation.SuppressLint
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.whiteBg
import kotlinx.coroutines.launch

/** The three resting positions of the bottom sheet. */
enum class SheetValue { Hidden, Collapsed, Expanded }

/**
 * Applies a blur to the layer when [radius] is greater than zero.
 * Blur is only rendered on Android 12 (API 31) and above; older versions are left untouched.
 */
fun Modifier.blurScrim(radius: Dp): Modifier = this.then(
    if (radius.value > 0f) {
        Modifier.graphicsLayer {
            if (Build.VERSION.SDK_INT >= 31) {
                val px = radius.toPx().coerceAtLeast(0.01f)
                renderEffect = RenderEffect
                    .createBlurEffect(px, px, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        }
    } else Modifier
)

/**
 * A draggable bottom sheet with three states (Hidden, Collapsed, Expanded),
 * an animated blur + dim scrim behind it, and a handle that turns into a close button.
 *
 * @param state Current sheet state.
 * @param onStateChange Called when a drag settles on a new state.
 * @param title Optional title shown in the header.
 * @param subtitle Optional subtitle shown under the title.
 * @param headerContent Optional custom header; replaces title and subtitle when provided.
 * @param peekHeight Visible height of the sheet in the Collapsed state.
 * @param topInset Gap kept between the top of the screen and the sheet in the Expanded state.
 * @param collapsedFraction If set, Collapsed height as a fraction of screen height (overrides [peekHeight]).
 * @param expandedFraction If set, Expanded height as a fraction of screen height (overrides [topInset]).
 * @param maxBlurRadius Blur radius applied behind the sheet when it is fully visible.
 * @param maxScrimAlpha Scrim opacity when the sheet is fully visible.
 * @param sheetBackgroundColor Background color of the sheet.
 * @param collapsedCornerRadius Top corner radius in the Collapsed state; shrinks to 0 when Expanded.
 * @param dragCloseEnabled Whether dragging down or tapping the scrim can close the sheet.
 * @param scrollableContent Whether the content area is wrapped in a vertical scroll.
 * @param onDismissRequest Called when the sheet is dismissed (scrim tap, drag down, close button).
 * @param onBlurScrimChange Reports the live blur radius and scrim alpha so the caller can sync other UI.
 * @param content The sheet body.
 */
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun SmoothBottomSheet(
    state: SheetValue,
    onStateChange: (SheetValue) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    headerContent: (@Composable () -> Unit)? = null,
    peekHeight: Dp = 280.dp,
    topInset: Dp = 0.dp,
    collapsedFraction: Float? = null,
    expandedFraction: Float? = null,
    maxBlurRadius: Dp = 14.dp,
    maxScrimAlpha: Float = 0.35f,
    sheetBackgroundColor: Color = whiteBg,
    collapsedCornerRadius: Dp = 24.dp,
    dragCloseEnabled: Boolean = true,
    scrollableContent: Boolean = true,
    onDismissRequest: () -> Unit = { onStateChange(SheetValue.Hidden) },
    onBlurScrimChange: (blurRadius: Dp, scrimAlpha: Float) -> Unit = { _, _ -> },
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    // Read the screen height from the configuration. This is safe to use inside
    // vertically scrolling parents, where measuring the container would crash.
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp

    Box(modifier = modifier.fillMaxSize().background(Color.Transparent)) {
        val containerHeightPx = with(density) { screenHeightDp.toPx() }
        val peekHeightPx = collapsedFraction?.let { containerHeightPx * it }
            ?: with(density) { peekHeight.toPx() }
        val topInsetPx = expandedFraction?.let { containerHeightPx * (1f - it) }
            ?: with(density) { topInset.toPx() }

        // Y offsets (from the top of the screen) for each resting state.
        val hiddenY = containerHeightPx
        val collapsedY = containerHeightPx - peekHeightPx
        val expandedY = topInsetPx

        val offsetY = remember { Animatable(hiddenY) }

        // Keep the sheet parked off-screen while hidden, even if the layout size changes.
        LaunchedEffect(hiddenY, collapsedY, expandedY) {
            if (state == SheetValue.Hidden) {
                offsetY.snapTo(hiddenY)
            }
        }

        var blurRadiusDp by remember { mutableFloatStateOf(0f) }
        var scrimAlpha by remember { mutableFloatStateOf(0f) }

        // Derive blur and scrim strength from how far the sheet has travelled up.
        LaunchedEffect(offsetY.value) {
            val fraction = (1f - (offsetY.value / hiddenY)).coerceIn(0f, 1f)
            blurRadiusDp = maxBlurRadius.value * fraction
            scrimAlpha = maxScrimAlpha * fraction
            onBlurScrimChange(blurRadiusDp.dp, scrimAlpha)
        }

        // Animate to the target position whenever the requested state changes.
        LaunchedEffect(state) {
            val target = when (state) {
                SheetValue.Hidden -> hiddenY
                SheetValue.Collapsed -> collapsedY
                SheetValue.Expanded -> expandedY
            }
            offsetY.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        }

        // Nothing to draw while the sheet is fully hidden.
        if (state == SheetValue.Hidden && offsetY.value >= hiddenY) return@Box

        // Corners are rounded when collapsed and square off as the sheet expands.
        val cornerFraction = (offsetY.value / collapsedY).coerceIn(0f, 1f)
        val cornerRadius = collapsedCornerRadius * cornerFraction

        // 0f = collapsed, 1f = fully expanded. Drives the handle and close button animation.
        val expandRange = (collapsedY - expandedY).let { if (it == 0f) 1f else it }
        val expandFraction = ((collapsedY - offsetY.value) / expandRange).coerceIn(0f, 1f)

        val sheetHeightPx = (containerHeightPx - offsetY.value).coerceAtLeast(0f)
        val sheetHeightDp = with(density) { sheetHeightPx.toDp() }

        // Background scrim: blurred and dimmed, tap to dismiss.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blurScrim(blurRadiusDp.dp)
                .background(blackTitle.copy(alpha = scrimAlpha))
                .then(
                    if (scrimAlpha > 0.01f) {
                        Modifier.clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            scope.launch {
                                offsetY.animateTo(hiddenY, tween(300, easing = FastOutSlowInEasing))
                                onDismissRequest()
                            }
                        }
                    } else Modifier
                )
        )

        // Sheet container, anchored to the bottom and sized by the current offset.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(sheetHeightDp)
                .align(Alignment.BottomStart)
                .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
                .background(sheetBackgroundColor)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { /* Consume clicks so they do not reach the scrim */ }
        ) {
            // Drag handle and header. This whole area is the drag target.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sheetBackgroundColor)
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            scope.launch {
                                val newY = (offsetY.value + delta).coerceIn(expandedY, hiddenY)
                                offsetY.snapTo(newY)
                            }
                        },
                        onDragStopped = { velocity ->
                            scope.launch {
                                // Pick the nearest state based on position and fling velocity.
                                val target = resolveDragTarget(
                                    currentY = offsetY.value,
                                    velocity = velocity,
                                    expandedY = expandedY,
                                    collapsedY = collapsedY,
                                    hiddenY = hiddenY,
                                    dragCloseEnabled = dragCloseEnabled
                                )
                                offsetY.animateTo(
                                    targetValue = target,
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                                onStateChange(
                                    when (target) {
                                        expandedY -> SheetValue.Expanded
                                        hiddenY -> SheetValue.Hidden
                                        else -> SheetValue.Collapsed
                                    }
                                )
                                if (target == hiddenY) onDismissRequest()
                            }
                        }
                    )
            ) {
                // Drag handle, centered. It fades and shrinks as the sheet expands.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = 1f - expandFraction
                            val s = 1f - expandFraction * 0.6f
                            scaleX = s
                            scaleY = s
                        }
                    ) {
                        DashedHandle()
                    }
                }

                // Header row: title/subtitle (or custom header) on the left, close button on the right.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (headerContent != null) {
                            headerContent()
                        } else if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                            Column {
                                if (!title.isNullOrBlank()) {
                                    Text(
                                        text = title,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                if (!subtitle.isNullOrBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = subtitle,
                                        fontSize = 13.sp,
                                        color = mutedText
                                    )
                                }
                            }
                        }
                    }

                    // Close "X" button. It fades in, scales up and rotates into place as the sheet expands.
                    // Clicks are only enabled once it is mostly visible.
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF6B7280),
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                alpha = expandFraction
                                val s = 0.4f + expandFraction * 0.6f
                                scaleX = s
                                scaleY = s
                                rotationZ = (1f - expandFraction) * 90f
                            }
                            .clickable(
                                enabled = expandFraction > 0.5f,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                scope.launch {
                                    offsetY.animateTo(hiddenY, tween(300, easing = FastOutSlowInEasing))
                                    onStateChange(SheetValue.Hidden)
                                    onDismissRequest()
                                }
                            }
                    )
                }
            }

            // Sheet body. Scrolls vertically when [scrollableContent] is true.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (scrollableContent) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        content()
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * Decides which state the sheet should settle on after a drag ends.
 * A fast fling wins over position; otherwise the sheet snaps to the nearest sensible state.
 */
private fun resolveDragTarget(
    currentY: Float,
    velocity: Float,
    expandedY: Float,
    collapsedY: Float,
    hiddenY: Float,
    dragCloseEnabled: Boolean
): Float {
    val flingThreshold = 800f

    // Fast upward fling expands; fast downward fling closes (or returns to collapsed).
    if (velocity < -flingThreshold) return expandedY
    if (velocity > flingThreshold) {
        return if (dragCloseEnabled && currentY >= collapsedY - 40f) hiddenY else collapsedY
    }

    return when {
        // Between collapsed and expanded: expand once dragged past 20% of the range.
        currentY < collapsedY -> {
            val range = collapsedY - expandedY
            val progress = 1f - (currentY - expandedY) / range
            if (progress > 0.2f) expandedY else collapsedY
        }
        // Below collapsed: close once dragged past 35% of the way down.
        else -> {
            if (!dragCloseEnabled) return collapsedY
            val range = hiddenY - collapsedY
            val progress = (currentY - collapsedY) / range
            if (progress > 0.35f) hiddenY else collapsedY
        }
    }
}

/** The small rounded pill shown at the top of the sheet as a drag affordance. */
@Composable
private fun DashedHandle() {
    Box(
        modifier = Modifier
            .width(40.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFD1D5DB))
    )
}