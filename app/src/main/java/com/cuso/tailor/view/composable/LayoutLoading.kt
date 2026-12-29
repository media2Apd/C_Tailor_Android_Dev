@file:Suppress("UNUSED_PARAMETER", "AssignedValueIsNeverRead", "VariableNeverRead", "DEPRECATION", "unusedVariable")

package com.cuso.tailor.view.composable

import android.graphics.BlurMaskFilter
import android.graphics.Matrix as AndroidMatrix
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.PrimaryBorder
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.chartAmber
import com.cuso.tailor.ui.theme.chartBlue
import com.cuso.tailor.ui.theme.chartEmerald
import com.cuso.tailor.ui.theme.chartRose
import com.cuso.tailor.ui.theme.darkPurple
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.iconMuted
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.ui.theme.yellowText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

// Calibrated industrial shimmer brush (kept for utility compatibility)
@Composable
fun rememberShimmerBrush(
    shimmerColors: List<Color> = listOf(
        sectionBorder,
        light_grey,
        sectionBorder
    )
): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnim by transition.animateFloat(
        initialValue = -600f,
        targetValue = 1800f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 400f, translateAnim - 400f),
        end = Offset(translateAnim, translateAnim)
    )
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(LocalAppTokens.current.cardCornerRadius * 0.5f),
    brush: Brush = rememberShimmerBrush()
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

// =============================================================
// PAGE LOADER — Tailor SaaS Brand Loader
// =============================================================

private const val DIAMOND_D = 126f
private const val DIAMOND_R = 32f

private data class DiamondPieceSpec(
    val key: String,
    val tx: Float,
    val ty: Float,
    val deg: Float,
    val colorTop: Color,
    val colorBottom: Color,
    val delayMs: Int
)

// Use theme tokens for brand diamond loader pieces
private val LOADER_PIECES: List<DiamondPieceSpec>
    get() = listOf(
        DiamondPieceSpec("blue", 0f, -DIAMOND_D, 0f, chartBlue, darkPurple, 0),
        DiamondPieceSpec("yellow", -DIAMOND_D, 0f, 270f, chartAmber, yellowText, 60),
        DiamondPieceSpec("red", DIAMOND_D, 0f, 90f, chartRose, redText, 120),
        DiamondPieceSpec("green", 0f, DIAMOND_D, 180f, chartEmerald, greentext, 180)
    )

private fun buildDiamondPiecePath(deg: Float): Path {
    val a = DIAMOND_R / sqrt(2f)
    val arcCenterY = -DIAMOND_D + 2f * a
    val base = Path().apply {
        moveTo(-a, -DIAMOND_D + a)
        arcTo(
            rect = Rect(
                left = -DIAMOND_R,
                top = arcCenterY - DIAMOND_R,
                right = DIAMOND_R,
                bottom = arcCenterY + DIAMOND_R
            ),
            startAngleDegrees = -135f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )
        lineTo(DIAMOND_D, 0f)
        lineTo(0f, DIAMOND_D)
        lineTo(-DIAMOND_D, 0f)
        close()
    }
    if (deg == 0f) return base
    val matrix = AndroidMatrix().apply { setRotate(deg) }
    base.asAndroidPath().transform(matrix)
    return base
}

private fun buildScissorHalfPath(): Path = Path().apply {
    fillType = PathFillType.EvenOdd
    // Outer outline
    moveTo(0f, -190f)
    cubicTo(12f, -130f, 20f, -70f, 18f, -22f)
    cubicTo(17f, -6f, 12f, 8f, 10f, 26f)
    cubicTo(9f, 48f, 12f, 64f, 24f, 80f)
    cubicTo(40f, 90f, 46f, 110f, 46f, 132f)
    cubicTo(46f, 160f, 26f, 182f, 0f, 182f)
    cubicTo(-26f, 182f, -46f, 160f, -46f, 132f)
    cubicTo(-46f, 110f, -40f, 90f, -24f, 80f)
    cubicTo(-12f, 64f, -12f, 48f, -12f, 26f)
    cubicTo(-14f, 8f, -22f, -6f, -26f, -30f)
    cubicTo(-28f, -70f, -16f, -130f, 0f, -190f)
    close()
    // Inner finger hole (rx=28, ry=33 centered at (0, 132))
    addOval(Rect(left = -28f, top = 132f - 33f, right = 28f, bottom = 132f + 33f))
}

private fun buildBevelHighlight1(): Path = Path().apply {
    moveTo(1f, -184f)
    cubicTo(12f, -130f, 19f, -70f, 17f, -24f)
}

private fun buildBevelHighlight2(): Path = Path().apply {
    moveTo(-3f, -170f)
    cubicTo(4f, -112f, 6f, -62f, 4f, -24f)
}

private fun buildSparkStarPath(): Path = Path().apply {
    moveTo(0f, -15f)
    cubicTo(1.6f, -4f, 4f, -1.6f, 15f, 0f)
    cubicTo(4f, 1.6f, 1.6f, 4f, 0f, 15f)
    cubicTo(-1.6f, 4f, -4f, 1.6f, -15f, 0f)
    cubicTo(-4f, -1.6f, -1.6f, -4f, 0f, -15f)
    close()
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun evalSegment(
    p: Float,
    startP: Float,
    endP: Float,
    startV: Float,
    endV: Float,
    easing: Easing = LinearEasing
): Float {
    val span = (endP - startP).coerceAtLeast(0.0001f)
    val t = ((p - startP) / span).coerceIn(0f, 1f)
    return lerpFloat(startV, endV, easing.transform(t))
}

private val EasePieceIn = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1.12f)
private val EaseScIn = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1.1f)
private val EaseOpen = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.15f)
private val EaseSnipClose = CubicBezierEasing(0.55f, 0f, 0.9f, 0.5f)
private val EaseSnipOpen1 = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
private val EaseSnipOpen2 = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.25f)
private val EaseLiftUp1 = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1f)
private val EaseLiftUp2 = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.3f)
private val EaseLiftDown = CubicBezierEasing(0.45f, 0f, 0.25f, 1f)
private val EaseBar = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

private fun evalSnipAngleA(p: Float): Float = when {
    p < 0.12f -> -44f
    p < 0.19f -> evalSegment(p, 0.12f, 0.19f, -44f, -9f, EaseSnipClose)
    p < 0.26f -> evalSegment(p, 0.19f, 0.26f, -9f, -34f, EaseSnipOpen1)
    p < 0.33f -> evalSegment(p, 0.26f, 0.33f, -34f, -9f, EaseSnipClose)
    p < 0.43f -> evalSegment(p, 0.33f, 0.43f, -9f, -44f, EaseSnipOpen2)
    else -> -44f
}

private fun evalThrustY(p: Float): Float = when {
    p < 0.12f -> 0f
    p < 0.19f -> evalSegment(p, 0.12f, 0.19f, 0f, -5f, EaseSnipOpen1)
    p < 0.26f -> evalSegment(p, 0.19f, 0.26f, -5f, 0f, FastOutSlowInEasing)
    p < 0.33f -> evalSegment(p, 0.26f, 0.33f, 0f, -5f, EaseSnipOpen1)
    p < 0.43f -> evalSegment(p, 0.33f, 0.43f, -5f, 0f, FastOutSlowInEasing)
    else -> 0f
}

private data class SparkState(val alpha: Float, val scale: Float, val rotDeg: Float)

private fun evalSpark(p: Float): SparkState = when {
    p < 0.17f -> SparkState(0f, 0f, 0f)
    p < 0.195f -> SparkState(
        alpha = evalSegment(p, 0.17f, 0.195f, 0f, 1f),
        scale = evalSegment(p, 0.17f, 0.195f, 0f, 1.1f),
        rotDeg = evalSegment(p, 0.17f, 0.195f, 0f, 20f)
    )
    p < 0.26f -> SparkState(
        alpha = evalSegment(p, 0.195f, 0.26f, 1f, 0f),
        scale = evalSegment(p, 0.195f, 0.26f, 1.1f, 0f),
        rotDeg = evalSegment(p, 0.195f, 0.26f, 20f, 50f)
    )
    p < 0.31f -> SparkState(0f, 0f, 0f)
    p < 0.335f -> SparkState(
        alpha = evalSegment(p, 0.31f, 0.335f, 0f, 1f),
        scale = evalSegment(p, 0.31f, 0.335f, 0f, 1.35f),
        rotDeg = evalSegment(p, 0.31f, 0.335f, 0f, 25f)
    )
    p < 0.42f -> SparkState(
        alpha = evalSegment(p, 0.335f, 0.42f, 1f, 0f),
        scale = evalSegment(p, 0.335f, 0.42f, 1.35f, 0f),
        rotDeg = evalSegment(p, 0.335f, 0.42f, 25f, 60f)
    )
    else -> SparkState(0f, 0f, 60f)
}

private fun evalBlueLiftY(p: Float): Float = when {
    p < 0.18f -> 0f
    p < 0.27f -> evalSegment(p, 0.18f, 0.27f, 0f, -7f, EaseLiftUp1)
    p < 0.33f -> -7f
    p < 0.46f -> evalSegment(p, 0.33f, 0.46f, -7f, -17f, EaseLiftUp2)
    p < 0.76f -> -17f
    p < 0.98f -> evalSegment(p, 0.76f, 0.98f, -17f, 0f, EaseLiftDown)
    else -> 0f
}

private fun evalSweepX(p: Float): Float = when {
    p < 0.52f -> -520f
    p < 0.78f -> evalSegment(p, 0.52f, 0.78f, -520f, 420f, FastOutSlowInEasing)
    else -> 420f
}

private fun DrawScope.drawPathWithBlurShadow(
    path: Path,
    dx: Float,
    dy: Float,
    blur: Float,
    shadowColor: Color
) {
    withTransform({
        translate(dx, dy)
    }) {
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                color = shadowColor
                nativePaint.apply {
                    isAntiAlias = true
                    maskFilter = BlurMaskFilter(blur.coerceAtLeast(0.5f), BlurMaskFilter.Blur.NORMAL)
                }
            }
            canvas.drawPath(path, paint)
        }
    }
}

private fun DrawScope.drawScissorHalf(
    outlinePath: Path,
    bevel1: Path,
    bevel2: Path,
    alpha: Float
) {
    // Scissor drop shadow using theme dark title color
    drawPathWithBlurShadow(
        path = outlinePath,
        dx = 0f,
        dy = 7f,
        blur = 7.5f,
        shadowColor = blackTitle.copy(alpha = 0.38f * alpha)
    )

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(whiteBg, sectionBorder),
            center = Offset(0f, 132f - 6.8f),
            radius = 47.6f
        ),
        topLeft = Offset(-29f, 132f - 34f),
        size = Size(58f, 68f),
        alpha = alpha
    )

    drawPath(
        path = outlinePath,
        brush = Brush.horizontalGradient(
            0.0f to iconMuted,
            0.3f to grey_border,
            0.55f to whiteBg,
            0.8f to sectionBorder,
            1.0f to iconMuted,
            startX = -46f,
            endX = 46f
        ),
        alpha = alpha
    )

    drawPath(
        path = outlinePath,
        color = title_color,
        alpha = alpha,
        style = Stroke(width = 2.2f, join = StrokeJoin.Round)
    )

    drawPath(
        path = bevel1,
        color = whiteBg.copy(alpha = 0.95f),
        alpha = alpha,
        style = Stroke(width = 1.6f, cap = StrokeCap.Round)
    )
    drawPath(
        path = bevel2,
        color = headerGrey.copy(alpha = 0.32f),
        alpha = alpha,
        style = Stroke(width = 1f, cap = StrokeCap.Round)
    )

    drawOval(
        color = title_color.copy(alpha = 0.5f),
        topLeft = Offset(-28f, 132f - 33f),
        size = Size(56f, 66f),
        alpha = alpha,
        style = Stroke(width = 1.4f)
    )
    drawOval(
        color = whiteBg.copy(alpha = 0.75f),
        topLeft = Offset(-38f, 132f - 44f),
        size = Size(76f, 88f),
        alpha = alpha,
        style = Stroke(width = 1.6f)
    )
}

// =============================================================
// GLOBAL FULL-SCREEN LOADER CONTROLLER & OVERLAY
// =============================================================

data class AppLoaderUiState(
    val isLoading: Boolean = false,
    val label: String = "Loading",
    val messages: List<String> = listOf("Fetching data", "Processing", "Almost done")
)

object AppLoader {
    private val _state = MutableStateFlow(AppLoaderUiState())
    val state: StateFlow<AppLoaderUiState> = _state.asStateFlow()

    fun show(
        label: String = "Loading",
        messages: List<String> = listOf("Fetching data", "Processing", "Almost done")
    ) {
        _state.value = AppLoaderUiState(isLoading = true, label = label, messages = messages)
    }

    fun hide() {
        _state.value = _state.value.copy(isLoading = false)
    }

    suspend inline fun <T> withLoader(
        label: String = "Loading",
        messages: List<String> = listOf("Fetching data", "Processing", "Almost done"),
        crossinline block: suspend () -> T
    ): T {
        show(label = label, messages = messages)
        return try {
            block()
        } finally {
            hide()
        }
    }
}
// =============================================================
// ORG SPACE SKELETON
// =============================================================

@Composable
fun OrgSpaceSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()
    val kpiCols = if (tokens.isTablet) 3 else 2

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 1. 6 KPI Tiles Skeleton
        List(6) { it }.chunked(kpiCols).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                rowItems.forEach { _ ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                        colors = CardDefaults.cardColors(containerColor = whiteBg),
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(gap * 0.85f),
                            verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.6f).height(gap * 0.85f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 1.45f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            }
                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(gap * 1.35f), brush = shimmerBrush)
                        }
                    }
                }
                repeat(kpiCols - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 2. Department-wise & Trend Cards Skeleton
        if (tokens.isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                repeat(2) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        colors = CardDefaults.cardColors(containerColor = whiteBg),
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(modifier = Modifier.padding(tokens.screenPadding), verticalArrangement = Arrangement.spacedBy(gap * 0.85f)) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.1f), brush = shimmerBrush)
                            repeat(3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                                ) {
                                    HomeSkeletonBox(modifier = Modifier.weight(0.35f).height(gap), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.weight(0.55f).height(gap * 0.55f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.3f))
                                    HomeSkeletonBox(modifier = Modifier.weight(0.1f).height(gap), brush = shimmerBrush)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            repeat(2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(modifier = Modifier.padding(tokens.screenPadding), verticalArrangement = Arrangement.spacedBy(gap * 0.85f)) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.1f), brush = shimmerBrush)
                        repeat(3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                            ) {
                                HomeSkeletonBox(modifier = Modifier.weight(0.35f).height(gap), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.weight(0.55f).height(gap * 0.55f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.3f))
                                HomeSkeletonBox(modifier = Modifier.weight(0.1f).height(gap), brush = shimmerBrush)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int? = null
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val count = itemCount ?: 6
    val columns = if (tokens.isTablet) 2 else 1

    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false
    ) {
        val rows = List(count) { it }.chunked(columns)
        items(rows.size) { rowIdx ->
            val rowItems = rows[rowIdx]
            if (columns > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    rowItems.forEach { _ ->
                        ListSkeletonCard(
                            brush = shimmerBrush,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                ListSkeletonCard(brush = shimmerBrush)
            }
        }
    }
}

// =============================================================
// HR DASHBOARD SKELETON (Full Page Loader)
// =============================================================

@Composable
fun HrDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(
            horizontal = tokens.screenPadding,
            vertical = tokens.extraPadding
        ),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 1. Space Selector Pill (My Space / Team / Org)
        item {
            HomeSkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.buttonHeight * 0.95f),
                brush = shimmerBrush,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
            )
        }

        // 2. Punch & Profile Card Skeleton (or Adaptive 2-Column on Tablet)
        item {
            if (tokens.isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    // Left Profile Punch Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        colors = CardDefaults.cardColors(containerColor = whiteBg),
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(tokens.screenPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                        ) {
                            HomeSkeletonBox(
                                modifier = Modifier.size(tokens.imageDp * 1.1f),
                                brush = shimmerBrush,
                                shape = CircleShape
                            )
                            HomeSkeletonBox(
                                modifier = Modifier.fillMaxWidth(0.55f).height(gap * 1.25f),
                                brush = shimmerBrush
                            )
                            HomeSkeletonBox(
                                modifier = Modifier.fillMaxWidth(0.4f).height(gap * 0.9f),
                                brush = shimmerBrush
                            )
                            HomeSkeletonBox(
                                modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(tokens.iconSize * 1.1f),
                                brush = shimmerBrush,
                                shape = CircleShape
                            )
                            HomeSkeletonBox(
                                modifier = Modifier.width(tokens.fieldHeight * 2.5f).height(tokens.iconSize * 1.4f),
                                brush = shimmerBrush
                            )
                            Spacer(Modifier.height(gap * 0.3f))
                            HomeSkeletonBox(
                                modifier = Modifier.fillMaxWidth().height(tokens.buttonHeight),
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                            )
                        }
                    }

                    // Right Summary + Shift Stack
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        repeat(2) {
                            Card(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(tokens.screenPadding),
                                    verticalArrangement = Arrangement.spacedBy(gap * 0.65f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.4f).height(gap), brush = shimmerBrush)
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.5f).height(gap * 1.1f), brush = shimmerBrush)
                                    }
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.6f).height(gap * 1.2f), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.35f).height(gap * 0.85f), brush = shimmerBrush)
                                }
                            }
                        }
                    }
                }
            } else {
                // Mobile stacked layout
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        HomeSkeletonBox(
                            modifier = Modifier.size(tokens.imageDp * 1.1f),
                            brush = shimmerBrush,
                            shape = CircleShape
                        )
                        HomeSkeletonBox(
                            modifier = Modifier.fillMaxWidth(0.55f).height(gap * 1.25f),
                            brush = shimmerBrush
                        )
                        HomeSkeletonBox(
                            modifier = Modifier.fillMaxWidth(0.35f).height(gap * 0.85f),
                            brush = shimmerBrush
                        )
                        HomeSkeletonBox(
                            modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(tokens.iconSize * 1.1f),
                            brush = shimmerBrush,
                            shape = CircleShape
                        )
                        HomeSkeletonBox(
                            modifier = Modifier.width(tokens.fieldHeight * 2.3f).height(tokens.iconSize * 1.3f),
                            brush = shimmerBrush
                        )
                        Spacer(Modifier.height(gap * 0.3f))
                        HomeSkeletonBox(
                            modifier = Modifier.fillMaxWidth().height(tokens.buttonHeight),
                            brush = shimmerBrush,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                        )
                    }
                }
            }
        }

        // 3. Today's Shift Card Skeleton (Mobile only)
        if (!tokens.isTablet) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.2f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(gap * 1.1f), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.55f).height(gap * 1.25f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.35f).height(gap * 0.85f), brush = shimmerBrush)
                    }
                }
            }
        }

        // 4. Section Switcher Skeleton (Overview / Dashboard)
        item {
            HomeSkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.buttonHeight * 0.8f),
                brush = shimmerBrush,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
            )
        }

        // 5. 6-7 Overview KPI Cards Grid Skeleton
        item {
            val cols = tokens.gridColumns
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                List(6) { it }.chunked(cols).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(gap),
                                    verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.6f).height(gap * 0.85f), brush = shimmerBrush)
                                        HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize), brush = shimmerBrush, shape = CircleShape)
                                    }
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(gap * 1.3f), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.5f).height(gap * 0.75f), brush = shimmerBrush)
                                }
                            }
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 6. Bottom Table Card Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier.padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3f).height(gap * 1.1f), brush = shimmerBrush)
                    HorizontalDivider(color = grey_border)
                    repeat(3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.5f).height(gap), brush = shimmerBrush)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================
// SECURITY DASHBOARD SKELETON (Full Page Loader)
// =============================================================

@Composable
fun SecurityDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()
    val statCols = if (tokens.isTablet) 4 else 2

    val chartCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(gap * 1.5f),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(
                        modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.25f),
                        brush = shimmerBrush
                    )
                    HomeSkeletonBox(
                        modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(tokens.buttonHeight * 0.75f),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(gap * 0.85f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap * 0.85f), brush = shimmerBrush)
                }

                Spacer(Modifier.height(gap * 0.5f))
                HomeSkeletonBox(
                    modifier = Modifier.fillMaxWidth().height(tokens.imageDp * 2.1f),
                    brush = shimmerBrush
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(6) {
                        HomeSkeletonBox(modifier = Modifier.width(gap * 1.4f).height(gap * 0.85f), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    val healthCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(gap * 1.5f),
                verticalArrangement = Arrangement.spacedBy(gap * 1.2f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.8f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(
                        modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap * 1.4f),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                    )
                }

                repeat(4) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(
                            modifier = Modifier.fillMaxWidth().height(gap * 0.6f),
                            brush = shimmerBrush,
                            shape = CircleShape
                        )
                    }
                }
            }
        }
    }

    val donutCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        val donutSize = tokens.imageDp * 2.2f
        val innerSize = (donutSize - gap * 2.4f).coerceAtLeast(tokens.fieldHeight)
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(gap * 1.5f),
                verticalArrangement = Arrangement.spacedBy(gap * 1.2f)
            ) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap * 1.25f), brush = shimmerBrush)

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(donutSize), contentAlignment = Alignment.Center) {
                        HomeSkeletonBox(modifier = Modifier.fillMaxSize(), brush = shimmerBrush, shape = CircleShape)
                        Box(
                            modifier = Modifier.size(innerSize).clip(CircleShape).background(whiteBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.8f).height(gap * 1.2f), brush = shimmerBrush)
                                Spacer(Modifier.height(gap * 0.35f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight).height(gap * 0.8f), brush = shimmerBrush)
                            }
                        }
                    }
                }

                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HomeSkeletonBox(modifier = Modifier.size(gap * 0.8f), brush = shimmerBrush, shape = CircleShape)
                            Spacer(Modifier.width(gap * 0.8f))
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.2f).height(gap), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    val attackTypesCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(gap * 1.5f),
                verticalArrangement = Arrangement.spacedBy(gap * 1.2f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(
                        modifier = Modifier.width(tokens.fieldHeight * 2f).height(tokens.buttonHeight * 0.75f),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                    )
                }

                repeat(4) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.5f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 0.85f), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(
                            modifier = Modifier.fillMaxWidth().height(gap * 0.6f),
                            brush = shimmerBrush,
                            shape = CircleShape
                        )
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(horizontal = tokens.screenPadding, vertical = gap),
        verticalArrangement = Arrangement.spacedBy(gap * 1.5f)
    ) {
        // 1. Date Range Picker Skeleton
        item {
            HomeSkeletonBox(
                modifier = Modifier.fillMaxWidth().height(tokens.fieldHeight),
                brush = shimmerBrush,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
            )
        }

        // 2. Key Metrics Header + 4 KPI Cards + Alert Banner Skeleton
        item {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                HomeSkeletonBox(
                    modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap),
                    brush = shimmerBrush
                )

                List(4) { it }.chunked(statCols).forEach { rowCards ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowCards.forEach { _ ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(gap * 1.4f),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HomeSkeletonBox(
                                            modifier = Modifier.size(tokens.buttonHeight * 0.75f),
                                            brush = shimmerBrush,
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                                        )
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.1f).height(gap * 0.9f), brush = shimmerBrush)
                                    }
                                    Spacer(Modifier.height(gap))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.6f).height(gap * 0.85f), brush = shimmerBrush)
                                    Spacer(Modifier.height(gap * 0.4f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.4f).height(gap * 1.3f), brush = shimmerBrush)
                                }
                            }
                        }
                        repeat(statCols - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Security Alerts Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(gap * 1.4f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HomeSkeletonBox(
                                modifier = Modifier.size(tokens.buttonHeight * 0.85f),
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                            )
                            Spacer(Modifier.width(gap))
                            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.3f).height(gap * 0.85f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 1.3f), brush = shimmerBrush)
                            }
                        }
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap), brush = shimmerBrush)
                    }
                }
            }
        }

        // 3 & 4. Login Trend + Security Health (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)
                ) {
                    chartCardBlock(Modifier.weight(1f).fillMaxHeight())
                    healthCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { chartCardBlock(Modifier) }
            item { healthCardBlock(Modifier) }
        }

        // 5 & 6. Users by Role + Attack Types (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)
                ) {
                    donutCardBlock(Modifier.weight(1f).fillMaxHeight())
                    attackTypesCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { donutCardBlock(Modifier) }
            item { attackTypesCardBlock(Modifier) }
        }

        // 7. Recent Alerts Table Card Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(gap * 1.5f), verticalArrangement = Arrangement.spacedBy(gap)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.25f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap), brush = shimmerBrush)
                    }

                    HorizontalDivider(color = grey_border)

                    repeat(3) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = gap * 0.4f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(gap * 0.85f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.2f).height(gap * 1.1f), brush = shimmerBrush)
                            }
                            HomeSkeletonBox(modifier = Modifier.weight(0.9f).height(gap * 0.9f), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.weight(1.1f).height(gap * 0.9f), brush = shimmerBrush)
                            HomeSkeletonBox(
                                modifier = Modifier.weight(0.8f).height(gap * 1.4f),
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(tokens.screenPadding * 2))
        }
    }
}
@Composable
private fun ListSkeletonCard(
    brush: Brush,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val avatarSize = if (tokens.isTablet) tokens.imageDp * 0.85f else tokens.imageDp * 0.73f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = gap),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = gap * 1.2f)
        ) {
            // Header Row (Date + StatusBadge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonItem(
                        modifier = Modifier.size(tokens.iconSize * 0.8f),
                        brush = brush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f)
                    )
                    Spacer(Modifier.width(gap * 0.5f))
                    SkeletonItem(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 2.3f)
                            .height(gap),
                        brush = brush
                    )
                }

                SkeletonItem(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 1.7f)
                        .height(tokens.iconSize * 1.1f),
                    brush = brush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 1.3f)
                )
            }

            Spacer(Modifier.height(gap))

            // Primary Identity Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                SkeletonItem(
                    modifier = Modifier.size(avatarSize),
                    brush = brush,
                    shape = CircleShape
                )

                Spacer(Modifier.width(gap))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        SkeletonItem(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(gap * 1.3f),
                            brush = brush
                        )
                        SkeletonItem(
                            modifier = Modifier
                                .width(tokens.fieldHeight)
                                .height(gap),
                            brush = brush
                        )
                    }

                    Spacer(Modifier.height(gap * 0.5f))

                    SkeletonItem(
                        modifier = Modifier
                            .fillMaxWidth(0.38f)
                            .height(gap),
                        brush = brush
                    )
                }

                Spacer(Modifier.width(gap * 0.7f))

                SkeletonItem(
                    modifier = Modifier
                        .width(gap * 0.5f)
                        .height(tokens.iconSize),
                    brush = brush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.2f)
                )
            }

            Spacer(Modifier.height(gap))

            // Footer Columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                    SkeletonItem(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 1.6f)
                            .height(gap * 0.85f),
                        brush = brush
                    )
                    SkeletonItem(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 2f)
                            .height(gap * 1.2f),
                        brush = brush
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(gap * 0.35f)
                ) {
                    SkeletonItem(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 1.6f)
                            .height(gap * 0.85f),
                        brush = brush
                    )
                    SkeletonItem(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 1.8f)
                            .height(gap * 1.2f),
                        brush = brush
                    )
                }
            }

            Spacer(Modifier.height(gap))

            // Footer Bottom Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonItem(
                        modifier = Modifier.size(tokens.iconSize * 0.8f),
                        brush = brush,
                        shape = CircleShape
                    )
                    Spacer(Modifier.width(gap * 0.5f))
                    SkeletonItem(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 2.5f)
                            .height(gap),
                        brush = brush
                    )
                }

                SkeletonItem(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 1.6f)
                        .height(tokens.iconSize * 1.2f),
                    brush = brush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 1.3f)
                )
            }
        }
    }
}

@Composable
private fun SkeletonItem(
    modifier: Modifier = Modifier,
    brush: Brush,
    shape: Shape = RoundedCornerShape(LocalAppTokens.current.cardCornerRadius * 0.4f)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun ProductionTeamsSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 1. Search & Filter Bar Skeleton
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding, vertical = gap * 0.5f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSkeletonBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.fieldHeight),
                    brush = shimmerBrush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                )
                Spacer(Modifier.width(gap * 0.7f))
                HomeSkeletonBox(
                    modifier = Modifier.size(tokens.fieldHeight),
                    brush = shimmerBrush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                )
            }
        }

        // 2. KPI Summary Grid Skeleton (2 cols on mobile, 4 cols on tablet)
        item {
            val kpiColumns = if (tokens.isTablet) 4 else 2
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(whiteBg)
                    .padding(horizontal = tokens.screenPadding, vertical = gap),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                List(4) { it }.chunked(kpiColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HomeSkeletonBox(
                                            modifier = Modifier.fillMaxWidth(0.55f).height(gap * 0.85f),
                                            brush = shimmerBrush
                                        )
                                        HomeSkeletonBox(
                                            modifier = Modifier.size(tokens.iconSize * 1.4f),
                                            brush = shimmerBrush,
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f)
                                        )
                                    }
                                    Spacer(Modifier.height(gap * 0.5f))
                                    HomeSkeletonBox(
                                        modifier = Modifier.fillMaxWidth(0.35f).height(gap * 1.5f),
                                        brush = shimmerBrush
                                    )
                                    Spacer(Modifier.height(gap * 0.3f))
                                    HomeSkeletonBox(
                                        modifier = Modifier.fillMaxWidth(0.75f).height(gap * 0.9f),
                                        brush = shimmerBrush
                                    )
                                }
                            }
                        }
                        repeat(kpiColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 3. Teams Table Card Skeleton
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(grey_border)
                            .padding(horizontal = tokens.screenPadding, vertical = gap),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap * 0.9f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(gap * 0.9f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.5f).height(gap * 0.9f), brush = shimmerBrush)
                    }
                    HorizontalDivider(color = sectionBorder)

                    repeat(5) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding, vertical = gap),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap * 1.1f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2f).height(gap), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                            HomeSkeletonBox(
                                modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(tokens.iconSize * 1.1f),
                                brush = shimmerBrush,
                                shape = CircleShape
                            )
                        }
                        if (index < 4) {
                            HorizontalDivider(color = grey_border)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceCalendarSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(bottom = tokens.screenPadding)
    ) {
        // 1. Sub-header Title & Description
        item {
            Column(
                modifier = Modifier.padding(
                    horizontal = tokens.screenPadding,
                    vertical = gap * 0.5f
                ),
                verticalArrangement = Arrangement.spacedBy(gap * 0.35f)
            ) {
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.55f).height(gap * 1.3f), brush = shimmerBrush)
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(gap * 0.9f), brush = shimmerBrush)
            }
        }

        // 2 & 3. View Switcher + Export Button (Side-by-side on tablet, stacked on mobile)
        item {
            if (tokens.isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.4f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    HomeSkeletonBox(
                        modifier = Modifier.weight(1f).height(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius)
                    )
                    HomeSkeletonBox(
                        modifier = Modifier.weight(1f).height(tokens.buttonHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                    )
                }
            } else {
                Column {
                    HomeSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = tokens.screenPadding, vertical = gap * 0.4f)
                            .height(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius)
                    )
                    HomeSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = tokens.screenPadding, vertical = gap * 0.4f)
                            .height(tokens.buttonHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                    )
                }
            }
        }

        // 4. Month & Employee Dropdowns (Side-by-side on tablet, stacked on mobile)
        item {
            if (tokens.isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.4f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    repeat(2) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(
                                modifier = Modifier.fillMaxWidth().height(tokens.fieldHeight),
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.4f),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                ) {
                    repeat(2) {
                        Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(
                                modifier = Modifier.fillMaxWidth().height(tokens.fieldHeight),
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                            )
                        }
                    }
                }
            }
        }

        // 5. Status Filters Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding, vertical = gap * 0.5f),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, grey_border)
            ) {
                Column(modifier = Modifier.padding(gap * 0.8f)) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap * 0.85f), brush = shimmerBrush)
                    Spacer(Modifier.height(gap * 0.6f))
                    Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.6f)) {
                        repeat(4) {
                            HomeSkeletonBox(
                                modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(gap * 2f),
                                brush = shimmerBrush,
                                shape = CircleShape
                            )
                        }
                    }
                }
            }
        }

        // 6. Calendar Grid Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding, vertical = gap * 0.5f),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(grey_border)
                            .padding(vertical = gap * 0.5f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(7) {
                            HomeSkeletonBox(modifier = Modifier.width(gap * 1.2f).height(gap), brush = shimmerBrush)
                        }
                    }
                    HorizontalDivider(color = sectionBorder)

                    repeat(5) { weekIdx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gap * 0.5f, vertical = gap * 0.5f),
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)
                        ) {
                            repeat(7) {
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(tokens.cardHeight * 0.6f),
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f)
                                )
                            }
                        }
                        if (weekIdx < 4) {
                            HorizontalDivider(color = grey_border)
                        }
                    }
                }
            }
        }

        // 7. Employee Summary Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding, vertical = gap * 0.4f),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, grey_border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(gap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.size(tokens.buttonHeight), brush = shimmerBrush, shape = CircleShape)
                    Spacer(Modifier.width(gap * 0.8f))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3f).height(gap * 1.2f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 0.9f), brush = shimmerBrush)
                    }
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap * 1.7f), brush = shimmerBrush, shape = CircleShape)
                }
            }
        }
    }
}

@Composable
fun HomeSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(
            horizontal = tokens.screenPadding,
            vertical = tokens.screenPadding
        ),
        verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)
    ) {
        // 1. Greeting Card Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(tokens.screenPadding)) {
                    HomeSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(tokens.iconSize),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap * 0.5f))
                    HomeSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(gap * 1.1f),
                        brush = shimmerBrush
                    )
                }
            }
        }

        // 2. Branch & Period Filter Dropdowns Skeleton
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                repeat(2) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                        colors = CardDefaults.cardColors(containerColor = whiteBg),
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gap, vertical = gap * 0.85f),
                            verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
                        ) {
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .width(tokens.fieldHeight * 1.2f)
                                    .height(gap * 0.85f),
                                brush = shimmerBrush
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height(gap * 1.2f),
                                    brush = shimmerBrush
                                )
                                HomeSkeletonBox(
                                    modifier = Modifier.size(tokens.iconSize * 0.9f),
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Key Metrics Grid Skeleton (Adaptive via tokens.gridColumns)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                HomeSkeletonBox(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 2.4f)
                        .height(gap * 1.25f),
                    brush = shimmerBrush
                )
                HomeSkeletonBox(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 4.7f)
                        .height(gap * 0.9f),
                    brush = shimmerBrush
                )

                List(6) { it }.chunked(tokens.gridColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap)) {
                                    HomeSkeletonBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.65f)
                                            .height(gap),
                                        brush = shimmerBrush
                                    )
                                    Spacer(Modifier.height(gap * 0.5f))
                                    HomeSkeletonBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(tokens.iconSize),
                                        brush = shimmerBrush
                                    )
                                    Spacer(Modifier.height(gap * 0.4f))
                                    HomeSkeletonBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.45f)
                                            .height(gap * 0.9f),
                                        brush = shimmerBrush
                                    )
                                }
                            }
                        }
                        repeat(tokens.gridColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 4. Sales Targets Progress Bar Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(tokens.screenPadding)) {
                    HomeSkeletonBox(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 2.6f)
                            .height(gap * 1.25f),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap * 0.5f))
                    HomeSkeletonBox(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 4.4f)
                            .height(gap * 0.9f),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HomeSkeletonBox(
                            modifier = Modifier
                                .width(tokens.fieldHeight * 2.75f)
                                .height(gap),
                            brush = shimmerBrush
                        )
                        HomeSkeletonBox(
                            modifier = Modifier
                                .width(tokens.fieldHeight * 1.6f)
                                .height(gap),
                            brush = shimmerBrush
                        )
                    }
                    Spacer(Modifier.height(gap * 0.5f))
                    HomeSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(gap * 0.6f),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.3f)
                    )
                }
            }
        }

        // 5. Donut Chart Cards Skeleton (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)
                ) {
                    repeat(2) {
                        HomeDonutCardSkeleton(
                            brush = shimmerBrush,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        } else {
            items(2) {
                HomeDonutCardSkeleton(brush = shimmerBrush)
            }
        }

        // 6. Marketing Performance Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(tokens.screenPadding)) {
                    HomeSkeletonBox(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 3.75f)
                            .height(gap * 1.25f),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap * 0.5f))
                    HomeSkeletonBox(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 4.1f)
                            .height(gap * 0.9f),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap))

                    repeat(3) {
                        Column(modifier = Modifier.padding(vertical = gap * 0.3f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .width(tokens.fieldHeight * 2.2f)
                                        .height(gap * 0.9f),
                                    brush = shimmerBrush
                                )
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .width(tokens.fieldHeight * 1.4f)
                                        .height(gap * 0.9f),
                                    brush = shimmerBrush
                                )
                            }
                            Spacer(Modifier.height(gap * 0.4f))
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(gap * 0.5f),
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.2f)
                            )
                        }
                    }
                }
            }
        }

        // 7. Top Products Ranking Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(tokens.screenPadding)) {
                    HomeSkeletonBox(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 3.85f)
                            .height(gap * 1.25f),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap * 0.5f))
                    HomeSkeletonBox(
                        modifier = Modifier
                            .width(tokens.fieldHeight * 5f)
                            .height(gap * 0.9f),
                        brush = shimmerBrush
                    )
                    Spacer(Modifier.height(gap))

                    repeat(3) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = gap * 0.6f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(gap * 1.1f),
                                    brush = shimmerBrush
                                )
                                Spacer(Modifier.height(gap * 0.3f))
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.45f)
                                        .height(gap * 0.9f),
                                    brush = shimmerBrush
                                )
                            }
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .width(tokens.fieldHeight)
                                    .height(gap),
                                brush = shimmerBrush
                            )
                        }
                        if (index != 2) {
                            HorizontalDivider(color = grey_border, thickness = 1.dp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(tokens.screenPadding * 2))
        }
    }
}

@Composable
private fun HomeDonutCardSkeleton(
    brush: Brush,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val outerSize = tokens.cardHeight * 1.1f
    val innerHoleSize = (outerSize - (gap * 3f)).coerceAtLeast(tokens.fieldHeight)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(modifier = Modifier.padding(tokens.screenPadding)) {
            HomeSkeletonBox(
                modifier = Modifier
                    .width(tokens.fieldHeight * 2.75f)
                    .height(gap * 1.25f),
                brush = brush
            )
            Spacer(Modifier.height(gap * 0.5f))
            HomeSkeletonBox(
                modifier = Modifier
                    .width(tokens.fieldHeight * 4f)
                    .height(gap * 0.9f),
                brush = brush
            )
            Spacer(Modifier.height(gap))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(outerSize),
                    contentAlignment = Alignment.Center
                ) {
                    HomeSkeletonBox(
                        modifier = Modifier.fillMaxSize(),
                        brush = brush,
                        shape = CircleShape
                    )
                    Box(
                        modifier = Modifier
                            .size(innerHoleSize)
                            .clip(CircleShape)
                            .background(whiteBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .width(tokens.iconSize * 1.65f)
                                    .height(gap * 1.2f),
                                brush = brush
                            )
                            Spacer(Modifier.height(gap * 0.35f))
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .width(tokens.fieldHeight)
                                    .height(gap * 0.8f),
                                brush = brush
                            )
                        }
                    }
                }

                Spacer(Modifier.width(tokens.screenPadding))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                ) {
                    repeat(3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HomeSkeletonBox(
                                    modifier = Modifier.size(tokens.iconSize * 0.45f),
                                    brush = brush,
                                    shape = CircleShape
                                )
                                Spacer(Modifier.width(gap * 0.5f))
                                HomeSkeletonBox(
                                    modifier = Modifier
                                        .width(tokens.fieldHeight * 1.8f)
                                        .height(gap * 0.9f),
                                    brush = brush
                                )
                            }
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .width(tokens.iconSize * 1.3f)
                                    .height(gap * 0.9f),
                                brush = brush
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSkeletonBox(
    modifier: Modifier = Modifier,
    brush: Brush,
    shape: Shape = RoundedCornerShape(LocalAppTokens.current.cardCornerRadius * 0.4f)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun FinanceDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    val cashFlowCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(tokens.screenPadding)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.25f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(
                        modifier = Modifier.width(tokens.fieldHeight * 3f).height(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                    )
                }
                Spacer(Modifier.height(gap * 0.85f))
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap * 0.85f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap * 0.85f), brush = shimmerBrush)
                }
                Spacer(Modifier.height(gap * 1.2f))
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(tokens.cardHeight * 1.2f), brush = shimmerBrush)
                Spacer(Modifier.height(gap * 0.7f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(6) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.45f).height(gap * 0.85f), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    val distributionCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(tokens.screenPadding), verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight).height(gap * 1.1f), brush = shimmerBrush)
                }
                repeat(3) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HomeSkeletonBox(modifier = Modifier.size(gap), brush = shimmerBrush, shape = CircleShape)
                        Spacer(Modifier.width(gap * 0.85f))
                        Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.75f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 0.85f), brush = shimmerBrush)
                        }
                    }
                }
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.7f), brush = shimmerBrush, shape = CircleShape)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(horizontal = tokens.screenPadding, vertical = tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(gap * 1.2f)
    ) {
        // Page Title
        item {
            HomeSkeletonBox(
                modifier = Modifier.width(tokens.fieldHeight * 4.75f).height(tokens.iconSize * 1.35f),
                brush = shimmerBrush
            )
        }

        // Key Metrics Header + Branch & Period Filter Dropdowns + KPI Grid (2 cols on mobile, 3 cols on tablet)
        item {
            val kpiColumns = if (tokens.isTablet) 3 else 2
            Column(verticalArrangement = Arrangement.spacedBy(gap * 1.2f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.25f).height(gap * 1.25f), brush = shimmerBrush)
                    Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                        HomeSkeletonBox(
                            modifier = Modifier.width(tokens.fieldHeight * 2.9f).height(tokens.fieldHeight),
                            brush = shimmerBrush,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                        )
                        HomeSkeletonBox(
                            modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(tokens.fieldHeight),
                            brush = shimmerBrush,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                        )
                    }
                }

                List(6) { it }.chunked(kpiColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap * 1.2f)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap * 1.2f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HomeSkeletonBox(
                                            modifier = Modifier.size(tokens.iconSize * 2f),
                                            brush = shimmerBrush,
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
                                        )
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.15f).height(gap), brush = shimmerBrush)
                                    }
                                    Spacer(Modifier.height(gap))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.72f).height(gap), brush = shimmerBrush)
                                    Spacer(Modifier.height(gap * 0.5f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.55f).height(gap * 1.35f), brush = shimmerBrush)
                                }
                            }
                        }
                        repeat(kpiColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Pending Actions Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(gap * 1.2f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                            Spacer(Modifier.width(gap * 0.85f))
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3f).height(gap * 1.1f), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.85f).height(gap * 1.35f), brush = shimmerBrush)
                    }
                }
            }
        }

        // Cash Flow Trends & Finance Distribution (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap * 1.2f)
                ) {
                    cashFlowCardBlock(Modifier.weight(1f).fillMaxHeight())
                    distributionCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { cashFlowCardBlock(Modifier) }
            item { distributionCardBlock(Modifier) }
        }

        // Bank Snapshot Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(tokens.screenPadding), verticalArrangement = Arrangement.spacedBy(gap * 0.85f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.75f).height(gap * 1.25f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap * 1.1f), brush = shimmerBrush)
                    }
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 0.9f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.75f).height(gap * 1.35f), brush = shimmerBrush)
                    repeat(3) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.75f).height(gap), brush = shimmerBrush)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalesDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    val revenueTrendCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(tokens.screenPadding)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.1f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 2.2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = gap), color = grey_border)
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 0.9f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.5f).height(gap * 0.9f), brush = shimmerBrush)
                }
                Spacer(Modifier.height(tokens.screenPadding))
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(tokens.cardHeight * 1.9f), brush = shimmerBrush)
            }
        }
    }

    val pipelineHealthCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(tokens.screenPadding)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.1f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 0.9f), brush = shimmerBrush)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = gap), color = grey_border)
                Column(verticalArrangement = Arrangement.spacedBy(gap * 1.15f)) {
                    repeat(4) {
                        Column(verticalArrangement = Arrangement.spacedBy(gap * 0.65f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.85f).height(gap), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap * 1.5f), brush = shimmerBrush, shape = CircleShape)
                            }
                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.65f), brush = shimmerBrush, shape = CircleShape)
                        }
                    }
                }
            }
        }
    }

    val orderStatusMixCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(tokens.screenPadding)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.4f).height(gap * 1.25f), brush = shimmerBrush)
                Spacer(Modifier.height(gap))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.3f).height(tokens.fieldHeight * 0.85f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                    Spacer(Modifier.width(gap * 0.7f))
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.8f).height(tokens.fieldHeight * 0.85f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = gap), color = grey_border)
                OrderStatusMixSkeletonContent()
            }
        }
    }

    val revenueCategoryCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(tokens.screenPadding)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 2.2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = gap), color = grey_border)
                Column(verticalArrangement = Arrangement.spacedBy(gap * 1.15f)) {
                    repeat(4) {
                        Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.5f).height(gap), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.75f).height(gap), brush = shimmerBrush)
                            }
                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.5f), brush = shimmerBrush, shape = CircleShape)
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(horizontal = tokens.screenPadding, vertical = tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(gap * 1.15f)
    ) {
        // Top Bar (Title + Period Dropdown)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.4f).height(tokens.iconSize * 1.45f), brush = shimmerBrush)
                HomeSkeletonBox(
                    modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(tokens.fieldHeight),
                    brush = shimmerBrush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                )
            }
        }

        // 6 KPI Cards (2 cols on mobile, 3 cols on tablet)
        item {
            val kpiColumns = if (tokens.isTablet) 3 else 2
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                List(6) { it }.chunked(kpiColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap * 1.15f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(tokens.iconSize * 1.4f), brush = shimmerBrush)
                                    }
                                    Spacer(Modifier.height(gap * 1.15f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(gap), brush = shimmerBrush)
                                    Spacer(Modifier.height(gap * 0.5f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.55f).height(tokens.iconSize), brush = shimmerBrush)
                                    Spacer(Modifier.height(gap * 0.7f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.65f).height(gap * 0.9f), brush = shimmerBrush)
                                }
                            }
                        }
                        repeat(kpiColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Revenue Trend & Pipeline Health (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap * 1.15f)
                ) {
                    revenueTrendCardBlock(Modifier.weight(1f).fillMaxHeight())
                    pipelineHealthCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { revenueTrendCardBlock(Modifier) }
            item { pipelineHealthCardBlock(Modifier) }
        }

        // Order Status Mix & Revenue by Category (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap * 1.15f)
                ) {
                    orderStatusMixCardBlock(Modifier.weight(1f).fillMaxHeight())
                    revenueCategoryCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { orderStatusMixCardBlock(Modifier) }
        }
    }
}

@Composable
fun OrderStatusMixSkeletonContent() {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()
    val diameter = tokens.cardHeight * 1.45f
    val innerDiameter = (diameter - gap * 3.7f).coerceAtLeast(tokens.fieldHeight)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.size(diameter), contentAlignment = Alignment.Center) {
                HomeSkeletonBox(modifier = Modifier.fillMaxSize(), brush = shimmerBrush, shape = CircleShape)
                Box(
                    modifier = Modifier
                        .size(innerDiameter)
                        .clip(CircleShape)
                        .background(whiteBg),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight).height(tokens.iconSize), brush = shimmerBrush)
                        Spacer(Modifier.height(gap * 0.35f))
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(gap * 0.85f), brush = shimmerBrush)
                    }
                }
            }
        }
        Spacer(Modifier.height(tokens.cardPadding))
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            repeat(4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HomeSkeletonBox(modifier = Modifier.size(gap * 0.85f), brush = shimmerBrush, shape = CircleShape)
                        Spacer(Modifier.width(gap))
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap), brush = shimmerBrush)
                    }
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap), brush = shimmerBrush)
                }
            }
        }
    }
}

@Composable
fun LegalDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    val trendCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4f).height(gap * 1.25f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 0.9f), brush = shimmerBrush)
                    }
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 2.2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                }
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(tokens.cardHeight * 1.4f), brush = shimmerBrush)
            }
        }
    }

    val healthCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.6f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.2f).height(gap * 1.85f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                }
                repeat(3) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.75f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2f).height(gap * 1.35f), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.5f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f))
                    }
                }
            }
        }
    }

    val riskCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        val donutSize = tokens.cardHeight * 1.4f
        val innerDonutSize = (donutSize - gap * 3f).coerceAtLeast(tokens.fieldHeight)
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.25f).height(gap * 1.25f), brush = shimmerBrush)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(donutSize), contentAlignment = Alignment.Center) {
                        HomeSkeletonBox(modifier = Modifier.fillMaxSize(), brush = shimmerBrush, shape = CircleShape)
                        Box(
                            modifier = Modifier.size(innerDonutSize).clip(CircleShape).background(whiteBg),
                            contentAlignment = Alignment.Center
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(tokens.iconSize), brush = shimmerBrush)
                        }
                    }
                }
                repeat(3) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(gap), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    val categoriesCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.4f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap * 1.6f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                }
                repeat(4) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.45f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.5f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.5f).height(gap), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.5f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f))
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Executive Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.1f).height(tokens.iconSize), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.4f).height(gap), brush = shimmerBrush)
                }
                HomeSkeletonBox(
                    modifier = Modifier.width(tokens.fieldHeight * 2.15f).height(tokens.fieldHeight * 0.85f),
                    brush = shimmerBrush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                )
            }
        }

        // Metrics Snapshot (2 cols on mobile, 2 or 4 cols on tablet)
        item {
            val cols = if (tokens.isTablet) {
                if (tokens.gridColumns >= 4) 4 else 2
            } else 2

            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3f).height(gap), brush = shimmerBrush)
                    if (!tokens.isTablet) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap), brush = shimmerBrush)
                    }
                }

                if (tokens.isTablet) {
                    List(4) { it }.chunked(cols).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.8f)
                        ) {
                            rowItems.forEach { _ ->
                                Card(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                                    border = BorderStroke(1.dp, sectionBorder)
                                ) {
                                    Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                                            HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 1.9f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.75f).height(gap), brush = shimmerBrush)
                                        }
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(tokens.iconSize), brush = shimmerBrush)
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap * 0.9f), brush = shimmerBrush)
                                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(tokens.iconSize), brush = shimmerBrush)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.8f)) {
                        repeat(2) {
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                                        HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 1.9f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.75f).height(gap), brush = shimmerBrush)
                                    }
                                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(tokens.iconSize), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap * 0.9f), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(tokens.iconSize), brush = shimmerBrush)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compliance Trend & Legal Health Status (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    trendCardBlock(Modifier.weight(1f).fillMaxHeight())
                    healthCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { trendCardBlock(Modifier) }
            item { healthCardBlock(Modifier) }
        }

        // Risk Distribution & Legal Categories (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    riskCardBlock(Modifier.weight(1f).fillMaxHeight())
                    categoriesCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { riskCardBlock(Modifier) }
        }
    }
}

@Composable
fun ServicesDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    val graphCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.6f).height(gap * 1.2f), brush = shimmerBrush)
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 5.2f).height(gap * 0.9f), brush = shimmerBrush)
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(tokens.cardHeight * 1.4f), brush = shimmerBrush)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(6) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.35f).height(gap * 0.85f), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    val donutCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        val donutSize = tokens.cardHeight * 1.4f
        val innerSize = (donutSize - gap * 3.6f).coerceAtLeast(tokens.fieldHeight)
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap * 1.4f)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.2f), brush = shimmerBrush)
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.75f).height(gap * 0.9f), brush = shimmerBrush)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(donutSize), contentAlignment = Alignment.Center) {
                        HomeSkeletonBox(modifier = Modifier.fillMaxSize(), brush = shimmerBrush, shape = CircleShape)
                        Box(modifier = Modifier.size(innerSize).clip(CircleShape).background(whiteBg))
                    }
                }
                repeat(4) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap * 0.9f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap * 0.9f), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Title + 6 KPI Cards (2 cols on mobile, 3 cols on tablet)
        item {
            val kpiColumns = if (tokens.isTablet) 3 else 2
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(modifier = Modifier.fillMaxWidth().padding(tokens.screenPadding)) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.6f).height(gap * 1.35f), brush = shimmerBrush)
                }
                List(6) { it }.chunked(kpiColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap * 1.15f), verticalArrangement = Arrangement.spacedBy(gap * 0.6f)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 1.65f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(tokens.iconSize * 0.78f), brush = shimmerBrush)
                                    }
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.75f).height(gap * 0.9f), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(gap * 1.35f), brush = shimmerBrush)
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.65f).height(gap * 0.85f), brush = shimmerBrush)
                                }
                            }
                        }
                        repeat(kpiColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Graph & Donut Cards (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    graphCardBlock(Modifier.weight(1f).fillMaxHeight())
                    donutCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { graphCardBlock(Modifier) }
            item { donutCardBlock(Modifier) }
        }

        // Table Cards Placeholder
        items(2) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4f).height(gap * 1.2f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.45f).height(gap), brush = shimmerBrush)
                    }
                    HorizontalDivider(color = grey_border)
                    repeat(3) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.5f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(tokens.iconSize), brush = shimmerBrush, shape = CircleShape)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamOperationsDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Segmented Switch
        item {
            HomeSkeletonBox(
                modifier = Modifier.fillMaxWidth().height(tokens.buttonHeight),
                brush = shimmerBrush,
                shape = RoundedCornerShape(tokens.cardCornerRadius)
            )
        }

        // 6 Overview Stat Cards (2 cols on mobile, 3 cols on tablet)
        item {
            val cols = if (tokens.isTablet) 3 else 2
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                List(6) { it }.chunked(cols).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(gap),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(gap)
                                ) {
                                    HomeSkeletonBox(
                                        modifier = Modifier.size(tokens.buttonHeight),
                                        brush = shimmerBrush,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.9f).height(gap * 1.25f), brush = shimmerBrush)
                                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(gap * 0.9f), brush = shimmerBrush)
                                    }
                                }
                            }
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Search & Filter Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                    HomeSkeletonBox(
                        modifier = Modifier.weight(1f).height(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius)
                    )
                    HomeSkeletonBox(
                        modifier = Modifier.size(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                    repeat(3) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.7f).height(tokens.iconSize * 1.45f), brush = shimmerBrush)
                    }
                }
            }
        }

        // Horizontal Employee Profile Selector Row
        item {
            val profileCount = if (tokens.isTablet) 4 else 3
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                repeat(profileCount) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        colors = CardDefaults.cardColors(containerColor = whiteBg),
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(gap),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
                        ) {
                            HomeSkeletonBox(modifier = Modifier.size(tokens.imageDp * 0.8f), brush = shimmerBrush, shape = CircleShape)
                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.8f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.6f).height(gap * 0.85f), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(tokens.iconSize), brush = shimmerBrush, shape = CircleShape)
                        }
                    }
                }
            }
        }

        // Selected Employee Detail Card
        item {
            val tileColumns = if (tokens.isTablet) 4 else 2
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.padding(gap), verticalArrangement = Arrangement.spacedBy(gap * 1.2f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.85f)) {
                            HomeSkeletonBox(modifier = Modifier.size(tokens.buttonHeight), brush = shimmerBrush, shape = CircleShape)
                            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap * 1.2f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.25f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                        }
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(tokens.iconSize * 1.1f), brush = shimmerBrush, shape = CircleShape)
                    }

                    List(4) { it }.chunked(tileColumns).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                            rowItems.forEach { _ ->
                                HomeSkeletonBox(
                                    modifier = Modifier.weight(1f).height(tokens.fieldHeight * 1.3f),
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrganizationStructureSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenPadding),
        userScrollEnabled = false,
        contentPadding = PaddingValues(top = tokens.screenPadding, bottom = tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(gap * 1.2f)
    ) {
        // Department Filter Dropdown Skeleton
        item {
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.15f).height(gap), brush = shimmerBrush)
                HomeSkeletonBox(
                    modifier = Modifier.fillMaxWidth().height(tokens.fieldHeight),
                    brush = shimmerBrush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                )
            }
        }

        // Organization Tree Card Skeleton
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding * 0.85f),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    // Owner Card
                    OrgMemberSkeletonCard(brush = shimmerBrush)

                    // Child Member Cards (Indented)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = tokens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        if (tokens.isTablet) {
                            List(4) { it }.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(gap)
                                ) {
                                    rowItems.forEach { _ ->
                                        OrgMemberSkeletonCard(brush = shimmerBrush, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            repeat(4) {
                                OrgMemberSkeletonCard(brush = shimmerBrush)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrgMemberSkeletonCard(
    brush: Brush,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = gap, vertical = gap * 0.85f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeSkeletonBox(
                modifier = Modifier.size(tokens.imageDp * 0.75f),
                brush = brush,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f)
            )
            Spacer(Modifier.width(gap))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
            ) {
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.55f).height(gap * 1.2f), brush = brush)
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.35f).height(gap * 0.85f), brush = brush)
                HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(gap * 0.85f), brush = brush)
            }
        }
    }
}

@Composable
fun LogisticsDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    val trendCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.4f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.95f).height(gap * 2.2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)) {
                    repeat(3) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                            HomeSkeletonBox(modifier = Modifier.size(gap * 0.5f), brush = shimmerBrush, shape = CircleShape)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.35f).height(gap * 0.85f), brush = shimmerBrush)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.cardHeight * 1.3f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            repeat(4) {
                                HorizontalDivider(color = grey_border, thickness = 1.dp)
                            }
                        }
                        HomeSkeletonBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tokens.cardHeight * 0.65f),
                            brush = shimmerBrush,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                        )
                    }

                    Spacer(Modifier.height(gap * 0.5f))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        repeat(6) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.35f).height(gap * 0.85f), brush = shimmerBrush)
                        }
                    }
                }
            }
        }
    }

    val perfCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.25f), brush = shimmerBrush)

                repeat(5) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.85f).height(gap * 0.9f), brush = shimmerBrush)
                            Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 0.85f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.9f).height(gap * 0.9f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.15f).height(gap * 1.35f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            }
                        }
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.45f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.2f))
                    }
                }
            }
        }
    }

    val statusDonutCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        val donutSize = tokens.cardHeight * 1.1f
        val innerSize = (donutSize - gap * 2f).coerceAtLeast(tokens.fieldHeight)
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.85f).height(gap * 1.25f), brush = shimmerBrush)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.size(donutSize), contentAlignment = Alignment.Center) {
                        HomeSkeletonBox(modifier = Modifier.fillMaxSize(), brush = shimmerBrush, shape = CircleShape)
                        Box(
                            modifier = Modifier.size(innerSize).clip(CircleShape).background(whiteBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.8f).height(gap * 1.2f), brush = shimmerBrush)
                                Spacer(Modifier.height(gap * 0.35f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.5f).height(gap * 0.8f), brush = shimmerBrush)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f).padding(start = tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
                    ) {
                        repeat(5) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                                    HomeSkeletonBox(modifier = Modifier.size(gap * 0.5f), brush = shimmerBrush, shape = CircleShape)
                                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.85f).height(gap * 0.85f), brush = shimmerBrush)
                                }
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight).height(gap * 0.85f), brush = shimmerBrush)
                            }
                        }
                    }
                }
            }
        }
    }

    val courierCardBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.5f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.3f).height(gap * 2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                }

                Column(verticalArrangement = Arrangement.spacedBy(gap * 0.85f)) {
                    repeat(4) {
                        Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap * 0.9f), brush = shimmerBrush)
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.35f).height(gap * 0.9f), brush = shimmerBrush)
                            }
                            HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.45f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.2f))
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        userScrollEnabled = false,
        contentPadding = PaddingValues(vertical = gap),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 1 & 2. Header + Date Pickers (Side-by-side on tablet, stacked on mobile)
        item {
            val dateRowBlock: @Composable (Modifier) -> Unit = { rowMod ->
                Row(
                    modifier = rowMod,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap * 0.65f)
                ) {
                    HomeSkeletonBox(
                        modifier = Modifier.weight(1f).height(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                    )
                    HomeSkeletonBox(modifier = Modifier.width(gap * 1.2f).height(gap * 0.85f), brush = shimmerBrush)
                    HomeSkeletonBox(
                        modifier = Modifier.weight(1f).height(tokens.fieldHeight),
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                    )
                }
            }

            if (tokens.isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeSkeletonBox(modifier = Modifier.weight(1f).height(tokens.iconSize * 1.35f), brush = shimmerBrush)
                    Spacer(Modifier.width(gap))
                    dateRowBlock(Modifier.weight(1.2f))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.6f).height(tokens.iconSize * 1.35f), brush = shimmerBrush)
                    dateRowBlock(Modifier.fillMaxWidth())
                }
            }
        }

        // 3. Key Metrics 7-Card Grid Skeleton (Adaptive via tokens.gridColumns)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                HomeSkeletonBox(
                    modifier = Modifier.width(tokens.fieldHeight * 2.15f).height(gap * 1.25f),
                    brush = shimmerBrush
                )

                List(7) { it }.chunked(tokens.gridColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            LogisticsKpiSkeletonCard(
                                brush = shimmerBrush,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        repeat(tokens.gridColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 4 & 5. Trend + Delivery Performance (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .padding(horizontal = tokens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    trendCardBlock(Modifier.weight(1f).fillMaxHeight())
                    perfCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { trendCardBlock(Modifier.padding(horizontal = tokens.screenPadding)) }
            item { perfCardBlock(Modifier.padding(horizontal = tokens.screenPadding)) }
        }

        // 6 & 7. Shipment Status + Shipments by Courier (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .padding(horizontal = tokens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    statusDonutCardBlock(Modifier.weight(1f).fillMaxHeight())
                    courierCardBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { statusDonutCardBlock(Modifier.padding(horizontal = tokens.screenPadding)) }
            item { courierCardBlock(Modifier.padding(horizontal = tokens.screenPadding)) }
        }

        // 8 & 9. Recent Shipments + COD Orders Summary (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .padding(horizontal = tokens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    LogisticsTableSkeletonSection(
                        brush = shimmerBrush,
                        titleWidth = tokens.fieldHeight * 3f,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    LogisticsTableSkeletonSection(
                        brush = shimmerBrush,
                        titleWidth = tokens.fieldHeight * 3.5f,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        } else {
            item {
                LogisticsTableSkeletonSection(
                    brush = shimmerBrush,
                    titleWidth = tokens.fieldHeight * 3f,
                    modifier = Modifier.padding(horizontal = tokens.screenPadding)
                )
            }
            item {
                LogisticsTableSkeletonSection(
                    brush = shimmerBrush,
                    titleWidth = tokens.fieldHeight * 3.5f,
                    modifier = Modifier.padding(horizontal = tokens.screenPadding)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(gap))
        }
    }
}

@Composable
private fun LogisticsKpiSkeletonCard(
    brush: Brush,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier.padding(gap),
            verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(gap * 0.9f),
                    brush = brush
                )
                HomeSkeletonBox(
                    modifier = Modifier.size(tokens.iconSize * 1.45f),
                    brush = brush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f)
                )
            }

            HomeSkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(gap * 1.35f),
                brush = brush
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSkeletonBox(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 1.2f)
                        .height(gap * 0.85f),
                    brush = brush
                )
                HomeSkeletonBox(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 0.9f)
                        .height(tokens.iconSize * 0.75f),
                    brush = brush,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f)
                )
            }
        }
    }
}

@Composable
private fun LogisticsTableSkeletonSection(
    brush: Brush,
    titleWidth: Dp,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeSkeletonBox(
                modifier = Modifier
                    .width(titleWidth)
                    .height(gap * 1.25f),
                brush = brush
            )
            HomeSkeletonBox(
                modifier = Modifier
                    .width(tokens.fieldHeight * 1.15f)
                    .height(gap),
                brush = brush
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(grey_border)
                        .padding(horizontal = gap, vertical = gap * 0.85f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.95f).height(gap * 0.85f), brush = brush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.15f).height(gap * 0.85f), brush = brush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.1f).height(gap * 0.85f), brush = brush)
                }

                repeat(3) { index ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = gap, vertical = gap * 0.85f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1.3f),
                            verticalArrangement = Arrangement.spacedBy(gap * 0.35f)
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap * 0.9f), brush = brush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.35f).height(gap * 0.75f), brush = brush)
                        }

                        Column(
                            modifier = Modifier.weight(1.4f),
                            verticalArrangement = Arrangement.spacedBy(gap * 0.35f)
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap * 0.9f), brush = brush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.55f).height(gap * 0.75f), brush = brush)
                        }

                        Box(modifier = Modifier.weight(1.0f)) {
                            HomeSkeletonBox(
                                modifier = Modifier
                                    .width(tokens.fieldHeight * 1.6f)
                                    .height(tokens.iconSize),
                                brush = brush,
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                            )
                        }
                    }

                    if (index < 2) {
                        HorizontalDivider(color = grey_border, thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shimmerBrush = rememberShimmerBrush()

    val warehouseHealthBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, PrimaryBorder)
        ) {
            Column(modifier = Modifier.padding(gap)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.25f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap * 1.1f), brush = shimmerBrush)
                }

                Spacer(Modifier.height(gap))

                repeat(3) {
                    Column(modifier = Modifier.padding(vertical = gap * 0.35f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.4f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.75f).height(gap), brush = shimmerBrush)
                        }
                        Spacer(Modifier.height(gap * 0.5f))
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.5f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f))
                    }
                }
            }
        }
    }

    val stockHealthBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        val donutContainerSize = tokens.cardHeight * 1.2f
        val donutRingSize = tokens.cardHeight * 1.05f
        val innerHoleSize = (donutRingSize - gap * 2.3f).coerceAtLeast(tokens.fieldHeight)
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, PrimaryBorder)
        ) {
            Column(modifier = Modifier.padding(gap)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.6f).height(gap * 1.25f), brush = shimmerBrush)

                Spacer(Modifier.height(gap * 1.15f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(donutContainerSize),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(donutRingSize), contentAlignment = Alignment.Center) {
                        HomeSkeletonBox(modifier = Modifier.fillMaxSize(), brush = shimmerBrush, shape = CircleShape)
                        Box(
                            modifier = Modifier.size(innerHoleSize).clip(CircleShape).background(whiteBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight).height(gap * 1.35f), brush = shimmerBrush)
                                Spacer(Modifier.height(gap * 0.35f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.3f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(gap * 1.15f))

                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = gap * 0.35f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HomeSkeletonBox(modifier = Modifier.size(gap * 0.65f), brush = shimmerBrush, shape = CircleShape)
                            Spacer(Modifier.width(gap * 0.7f))
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.1f).height(gap), brush = shimmerBrush)
                        }
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.45f).height(gap), brush = shimmerBrush)
                    }
                }
            }
        }
    }

    val categoriesBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, PrimaryBorder)
        ) {
            Column(modifier = Modifier.padding(gap)) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.75f).height(gap * 1.25f), brush = shimmerBrush)

                Spacer(Modifier.height(gap))

                repeat(3) {
                    Column(modifier = Modifier.padding(vertical = gap * 0.35f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.4f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.55f).height(gap), brush = shimmerBrush)
                        }
                        Spacer(Modifier.height(gap * 0.5f))
                        HomeSkeletonBox(modifier = Modifier.fillMaxWidth().height(gap * 0.45f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f))
                    }
                }
            }
        }
    }

    val fastMovingBlock: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, PrimaryBorder)
        ) {
            Column(modifier = Modifier.padding(gap)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 3.6f).height(gap * 1.25f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 1.1f), brush = shimmerBrush)
                }

                Spacer(Modifier.height(gap * 0.85f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.35f).height(gap * 0.9f), brush = shimmerBrush)
                    HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.85f).height(gap * 0.9f), brush = shimmerBrush)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = gap * 0.7f), thickness = 0.5.dp, color = grey_border)

                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = gap * 0.5f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            Spacer(Modifier.width(gap * 0.85f))
                            Column {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.75f).height(gap), brush = shimmerBrush)
                                Spacer(Modifier.height(gap * 0.35f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.6f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.4f).height(gap), brush = shimmerBrush)
                            Spacer(Modifier.height(gap * 0.35f))
                            HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.15f).height(gap * 0.9f), brush = shimmerBrush)
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Primary_background)
            .padding(horizontal = tokens.screenPadding),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(gap),
        contentPadding = PaddingValues(top = gap, bottom = tokens.cardPadding)
    ) {
        // 1. Overview Header & Live Sync Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.15f).height(tokens.iconSize), brush = shimmerBrush)
                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2f).height(gap * 2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius))
            }
        }

        // 2. Adaptive 6-Card Metric Summary Grid (2 cols on mobile, 3 cols on tablet)
        item {
            val metricColumns = if (tokens.isTablet) 3 else tokens.gridColumns
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                List(6) { it }.chunked(metricColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { _ ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg),
                                border = BorderStroke(1.dp, PrimaryBorder)
                            ) {
                                Column(modifier = Modifier.padding(gap)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HomeSkeletonBox(
                                            modifier = Modifier.size(tokens.iconSize * 2f),
                                            brush = shimmerBrush,
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                                        )
                                        HomeSkeletonBox(
                                            modifier = Modifier.width(tokens.fieldHeight * 1.25f).height(tokens.iconSize * 1.3f),
                                            brush = shimmerBrush,
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f)
                                        )
                                    }

                                    Spacer(Modifier.height(gap * 0.85f))

                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(gap), brush = shimmerBrush)
                                    Spacer(Modifier.height(gap * 0.5f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.5f).height(tokens.iconSize), brush = shimmerBrush)
                                    Spacer(Modifier.height(gap * 0.5f))
                                    HomeSkeletonBox(modifier = Modifier.fillMaxWidth(0.65f).height(gap * 0.85f), brush = shimmerBrush)
                                }
                            }
                        }
                        repeat(metricColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 3. Inventory Value & Stock Chart Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, PrimaryBorder)
            ) {
                Column(modifier = Modifier.padding(gap)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4f).height(gap * 1.25f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 2.2f).height(gap * 2.2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                    }

                    Spacer(Modifier.height(gap))

                    Row(horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)) {
                        repeat(3) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HomeSkeletonBox(modifier = Modifier.size(gap * 0.75f), brush = shimmerBrush, shape = CircleShape)
                                Spacer(Modifier.width(gap * 0.35f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.3f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                        }
                    }

                    Spacer(Modifier.height(gap * 1.4f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.cardHeight * 1.7f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val barHeights = listOf(0.45f, 0.72f, 0.55f, 0.85f, 0.62f, 0.92f)
                        barHeights.forEach { ratio ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(gap * 0.25f),
                                    verticalAlignment = Alignment.Bottom,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    HomeSkeletonBox(
                                        modifier = Modifier.width(gap * 0.6f).fillMaxHeight(ratio),
                                        brush = shimmerBrush,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.2f)
                                    )
                                    HomeSkeletonBox(
                                        modifier = Modifier.width(gap * 0.6f).fillMaxHeight((ratio * 0.75f).coerceAtLeast(0.25f)),
                                        brush = shimmerBrush,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.2f)
                                    )
                                }
                                Spacer(Modifier.height(gap * 0.7f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.iconSize * 1.2f).height(gap * 0.85f), brush = shimmerBrush)
                            }
                        }
                    }
                }
            }
        }

        // 4 & 5. Warehouse Health + Stock Health (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    warehouseHealthBlock(Modifier.weight(1f).fillMaxHeight())
                    stockHealthBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { warehouseHealthBlock(Modifier) }
            item { stockHealthBlock(Modifier) }
        }

        // 6 & 7. Inventory Categories + Fast Moving Products (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    categoriesBlock(Modifier.weight(1f).fillMaxHeight())
                    fastMovingBlock(Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            item { categoriesBlock(Modifier) }
            item { fastMovingBlock(Modifier) }
        }

        // 8. Slow Moving / Dead Stock Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, PrimaryBorder)
            ) {
                Column(modifier = Modifier.padding(gap)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 4.1f).height(gap * 1.25f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 1.1f), brush = shimmerBrush)
                    }

                    Spacer(Modifier.height(gap * 1.15f))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.3f).height(gap * 0.9f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.3f).height(gap * 0.9f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.2f).height(gap * 0.9f), brush = shimmerBrush)
                        HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.05f).height(gap * 0.9f), brush = shimmerBrush)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = gap * 0.85f), thickness = 0.5.dp, color = grey_border)

                    repeat(3) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = gap * 0.65f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(modifier = Modifier.weight(2.3f), verticalAlignment = Alignment.CenterVertically) {
                                HomeSkeletonBox(modifier = Modifier.size(tokens.iconSize * 2f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                Spacer(Modifier.width(gap * 0.85f))
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.8f).height(gap), brush = shimmerBrush)
                            }
                            HomeSkeletonBox(modifier = Modifier.weight(1.1f).padding(end = gap * 0.7f).height(gap), brush = shimmerBrush)
                            HomeSkeletonBox(modifier = Modifier.weight(1.3f).padding(end = gap * 0.7f).height(gap), brush = shimmerBrush)
                            Box(modifier = Modifier.weight(1.4f), contentAlignment = Alignment.CenterEnd) {
                                HomeSkeletonBox(modifier = Modifier.width(tokens.fieldHeight * 1.55f).height(tokens.iconSize * 1.1f), brush = shimmerBrush, shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            }
                        }
                    }
                }
            }
        }
    }
}