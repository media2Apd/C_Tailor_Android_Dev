@file:Suppress("unused", "UNUSED_PARAMETER","DEPRECATION", "AssignedValueIsNeverRead")

package com.cuso.tailor.view.home.inventory.dashboard

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.inventory.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.DataCardProgressBar
import com.cuso.tailor.view.composable.InventoryDashboardSkeleton
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.InventoryViewModel
import java.util.Locale

@Composable
fun InventoryDashboardScreen(
    viewModel: InventoryViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    val summary by viewModel.dashboardSummary.collectAsState()
    val stockHealth by viewModel.stockHealth.collectAsState()
    val stockTrends by viewModel.stockTrends.collectAsState()
    val categories by viewModel.categoryBreakdown.collectAsState()
    val fastMoving by viewModel.fastMovingProducts.collectAsState()
    val warehouseHealth by viewModel.warehouseHealthList.collectAsState()
    val slowMoving by viewModel.slowMovingProducts.collectAsState()
    val isLoading by viewModel.isDashboardLoading.collectAsState()
    val isLoadingStockTrends by viewModel.isLoadingStockTrends.collectAsState()

    var selectedTrendPeriod by remember { mutableStateOf("this_year") }

    LaunchedEffect(Unit) {
        viewModel.fetchDashboardOverview()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Primary_background,
        topBar = {
            TitleBar(
                title = "Inventory Dashboard"
            )
        }
    ) { padding ->
        if (isLoading || isLoadingStockTrends || summary == null) {
            // Show layout-matched skeleton loader while inventory API data is loading
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                InventoryDashboardSkeleton()
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap),
                contentPadding = PaddingValues(top = gap, bottom = tokens.cardPadding)
            ) {
                // Adaptive Metric Summary Cards Grid (2 columns on mobile, 3 columns on tablet)
                item {
                    val metricCards = listOf(
                        MetricCardUiData(
                            title = "Total Products",
                            value = summary?.totalProducts?.formattedValue?.toString() ?: "0",
                            changePercent = summary?.totalProducts?.changePercent ?: 0.0,
                            isPositive = (summary?.totalProducts?.changePercent ?: 0.0) >= 0,
                            icon = Icons.Outlined.Inventory2,
                            iconTint = chartIndigo,
                            iconBg = primary_light,
                            sparkline = summary?.totalProducts?.sparkline ?: listOf(10.0, 15.0, 25.0)
                        ),
                        MetricCardUiData(
                            title = "Inventory Value",
                            value = summary?.inventoryValue?.displayValue ?: "${formatCurrency()}${summary?.inventoryValue?.value ?: 0}",
                            changePercent = summary?.inventoryValue?.changePercent ?: 0.0,
                            isPositive = (summary?.inventoryValue?.changePercent ?: 0.0) >= 0,
                            icon = Icons.AutoMirrored.Outlined.TrendingUp,
                            iconTint = chartEmerald,
                            iconBg = greenBg,
                            sparkline = summary?.inventoryValue?.sparkline ?: listOf(2.0, 2.2, 2.5)
                        ),
                        MetricCardUiData(
                            title = "Low Stock Items",
                            value = summary?.lowStockItems?.formattedValue?.toString() ?: "0",
                            changePercent = summary?.lowStockItems?.changePercent ?: 0.0,
                            isPositive = false,
                            icon = Icons.Outlined.WarningAmber,
                            iconTint = orangeText,
                            iconBg = orangeBg,
                            sparkline = summary?.lowStockItems?.sparkline ?: listOf(180.0, 162.0)
                        ),
                        MetricCardUiData(
                            title = "Out of Stock",
                            value = summary?.outOfStock?.formattedValue?.toString() ?: "0",
                            changePercent = summary?.outOfStock?.changePercent ?: 0.0,
                            isPositive = false,
                            icon = Icons.Outlined.Block,
                            iconTint = redText,
                            iconBg = redBg,
                            sparkline = summary?.outOfStock?.sparkline ?: listOf(30.0, 37.0)
                        ),
                        MetricCardUiData(
                            title = "Pending POs",
                            value = summary?.pendingPOs?.formattedValue?.toString() ?: "0",
                            changePercent = summary?.pendingPOs?.changePercent ?: 0.0,
                            isPositive = (summary?.pendingPOs?.changePercent ?: 0.0) >= 0,
                            icon = Icons.Outlined.ShoppingBag,
                            iconTint = chartBlue,
                            iconBg = activity_purple_bg,
                            sparkline = summary?.pendingPOs?.sparkline ?: listOf(32.0, 24.0)
                        ),
                        MetricCardUiData(
                            title = "Inventory Accuracy",
                            value = summary?.inventoryAccuracy?.formattedValue?.toString() ?: "0%",
                            changePercent = summary?.inventoryAccuracy?.changePercent ?: 0.0,
                            isPositive = (summary?.inventoryAccuracy?.changePercent ?: 0.0) >= 0,
                            icon = Icons.Outlined.Verified,
                            iconTint = chartViolet,
                            iconBg = purpleBg,
                            sparkline = summary?.inventoryAccuracy?.sparkline ?: listOf(95.0, 98.6)
                        )
                    )

                    val metricColumns = if (tokens.isTablet) 3 else tokens.gridColumns
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        metricCards.chunked(metricColumns).forEach { rowCards ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(gap)
                            ) {
                                rowCards.forEach { card ->
                                    SummaryMetricCard(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        data = card
                                    )
                                }
                                repeat(metricColumns - rowCards.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Inventory Value & Stock Trends Chart (Full width across mobile and tablet)
                item {
                    InventoryValueStockCard(
                        trendsData = stockTrends,
                        selectedPeriod = selectedTrendPeriod,
                        isLoading = false,
                        onPeriodSelected = { newPeriod ->
                            selectedTrendPeriod = newPeriod
                            viewModel.fetchStockTrends(period = newPeriod)
                        }
                    )
                }

                // Warehouse Health & Stock Health Donut Chart (Paired on tablet, stacked on mobile)
                item {
                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = gap,
                        first = {
                            WarehouseHealthSectionCard(
                                warehouses = warehouseHealth,
                                modifier = Modifier.fillMaxHeight()
                            )
                        },
                        second = {
                            StockHealthSectionCard(
                                stockHealth = stockHealth,
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    )
                }

                // Inventory Categories & Fast Moving Products (Paired on tablet, stacked on mobile)
                item {
                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = gap,
                        first = {
                            InventoryCategoriesCard(
                                categories = categories,
                                modifier = Modifier.fillMaxHeight()
                            )
                        },
                        second = {
                            FastMovingSectionCard(
                                products = fastMoving,
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    )
                }

                // Slow Moving / Dead Stock Section
                item {
                    SlowMovingSectionCard(products = slowMoving)
                }
            }
        }
    }
}

// =============================================================================
// ADAPTIVE LAYOUT HELPER
// =============================================================================

@Composable
private fun AdaptiveTwoColumnRow(
    isTwoColumn: Boolean,
    spacing: Dp,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    if (isTwoColumn) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                first()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                second()
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            first()
            second()
        }
    }
}

// =============================================================================
// DATA HOLDER FOR METRIC CARD
// =============================================================================

data class MetricCardUiData(
    val title: String,
    val value: String,
    val changePercent: Double,
    val isPositive: Boolean,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val sparkline: List<Double>
)

// =============================================================================
// SUB-COMPONENTS
// =============================================================================

@Composable
fun SummaryMetricCard(
    modifier: Modifier = Modifier,
    data: MetricCardUiData
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(gap),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 2f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .background(data.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = null,
                        tint = data.iconTint,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                }

                MiniSparkline(
                    data = data.sparkline,
                    lineColor = data.iconTint,
                    modifier = Modifier
                        .width(tokens.fieldHeight * 1.25f)
                        .height(tokens.iconSize * 1.3f)
                )
            }

            Spacer(Modifier.height(gap * 0.85f))

            Column {
                Text(
                    text = data.title,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(gap * 0.2f))
                Text(
                    text = data.value,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(gap * 0.35f))

                val trendColor = if (data.isPositive) greentext else redText
                val trendIcon = if (data.isPositive) "↑" else "↓"
                Text(
                    text = "$trendIcon ${kotlin.math.abs(data.changePercent)}% vs last month",
                    fontSize = tokens.label,
                    color = trendColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MiniSparkline(
    data: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    if (data.size < 2) return
    Canvas(modifier = modifier) {
        val minVal = data.minOrNull() ?: 0.0
        val maxVal = data.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).coerceAtLeast(0.0001)

        val path = Path()
        val stepX = size.width / (data.size - 1)

        data.forEachIndexed { i, value ->
            val x = i * stepX
            val y = size.height - (((value - minVal) / range) * size.height).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = (tokens.extraPadding * 0.18f).toPx(), cap = StrokeCap.Round)
        )
    }
}

@SuppressLint("UseKtx")
@Composable
fun InventoryValueStockCard(
    trendsData: StockTrendsData?,
    selectedPeriod: String = "this_year",
    isLoading: Boolean = false,
    onPeriodSelected: (String) -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val density = LocalDensity.current
    val points = trendsData?.points ?: emptyList()
    var isDropdownOpen by remember { mutableStateOf(false) }

    // Backend query parameters
    val filterOptions = listOf(
        "This Year" to "this_year",
        "Last Year" to "last_year",
        "Last 6 Months" to "last_6_months",
        "Last 12 Months" to "last_12_months"
    )

    val currentLabel = filterOptions.firstOrNull { it.second == selectedPeriod }?.first ?: "This Year"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(modifier = Modifier.padding(gap)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Inventory Value & Stock",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(gap * 0.5f))
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(tokens.iconSize),
                        tint = iconMuted
                    )
                }

                // Interactive Period Dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .clickable { isDropdownOpen = true }
                            .padding(horizontal = gap * 0.85f, vertical = gap * 0.45f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$currentLabel ▾",
                            fontSize = tokens.caption,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    DropdownMenu(
                        expanded = isDropdownOpen,
                        onDismissRequest = { isDropdownOpen = false },
                        modifier = Modifier.background(whiteBg)
                    ) {
                        filterOptions.forEach { (label, value) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontSize = tokens.bodySmall,
                                        fontWeight = if (value == selectedPeriod) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (value == selectedPeriod) Primary else TextPrimary
                                    )
                                },
                                onClick = {
                                    isDropdownOpen = false
                                    onPeriodSelected(value)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(gap * 0.85f))

            // Chart Legends
            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(color = Primary, text = "Value (${formatCurrency()})", isCircle = true)
                ChartLegendItem(color = chartCyan, text = "Incoming", isCircle = false)
                ChartLegendItem(color = chartBlue, text = "Outgoing", isCircle = false)
            }

            Spacer(Modifier.height(gap * 1.4f))

            if (points.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.cardHeight * 1.6f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No stock trend data available",
                        fontSize = tokens.bodySmall,
                        color = mutedText
                    )
                }
            } else {
                val incomingColor = chartCyan
                val outgoingColor = chartBlue
                val valueLineColor = Primary
                val gridLineColor = grey_border
                val axisLabelColorInt = iconMuted.toArgb()
                val axisTextSizePx = with(density) { tokens.label.toPx() }
                val chartAreaHeight = if (tokens.isTablet) tokens.cardHeight * 1.85f else tokens.cardHeight * 1.9f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartAreaHeight)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yAxisLabelWidth = tokens.fieldHeight.toPx()
                        val bottomLabelHeight = (tokens.extraPadding * 2f).toPx()
                        val chartWidth = size.width - yAxisLabelWidth
                        val chartHeight = size.height - bottomLabelHeight

                        val maxStock = points.maxOfOrNull { maxOf(it.incomingStock, it.outgoingStock) }?.takeIf { it > 0 } ?: 1.0
                        val maxInventoryValue = points.maxOfOrNull { it.inventoryValue }?.takeIf { it > 0 } ?: 1.0
                        val minInventoryValue = points.minOfOrNull { it.inventoryValue } ?: 0.0

                        val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        val gridSteps = 2

                        for (i in 0..gridSteps) {
                            val y = (chartHeight / gridSteps) * i
                            drawLine(
                                color = gridLineColor,
                                start = Offset(0f, y),
                                end = Offset(chartWidth, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dashedEffect
                            )

                            val tickValue = maxInventoryValue - ((maxInventoryValue - minInventoryValue) / gridSteps) * i
                            val labelText = if (tickValue >= 1.0) {
                                String.format(Locale.US, "%.1f Cr", tickValue)
                            } else if (tickValue > 0) {
                                String.format(Locale.US, "%.0f L", tickValue * 100)
                            } else {
                                "0"
                            }

                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    color = axisLabelColorInt
                                    textSize = axisTextSizePx
                                    isAntiAlias = true
                                }
                                canvas.nativeCanvas.drawText(
                                    labelText,
                                    chartWidth + (tokens.extraPadding * 0.5f).toPx(),
                                    y + (tokens.extraPadding * 0.35f).toPx(),
                                    paint
                                )
                            }
                        }

                        val stepX = chartWidth / points.size
                        val barWidth = (stepX * 0.28f).coerceIn(
                            (tokens.extraPadding * 0.3f).toPx(),
                            (tokens.extraPadding * 0.75f).toPx()
                        )
                        val barSpacing = (tokens.extraPadding * 0.18f).toPx()
                        val cornerRadiusPx = (tokens.extraPadding * 0.2f).toPx()
                        val linePath = Path()

                        points.forEachIndexed { index, point ->
                            val centerX = (index + 0.5f) * stepX

                            val incomingHeight = ((point.incomingStock / maxStock) * (chartHeight * 0.82f)).toFloat()
                            val outgoingHeight = ((point.outgoingStock / maxStock) * (chartHeight * 0.82f)).toFloat()

                            if (incomingHeight > 0f) {
                                drawRoundRect(
                                    color = incomingColor,
                                    topLeft = Offset(centerX - barWidth - (barSpacing / 2f), chartHeight - incomingHeight),
                                    size = Size(barWidth, incomingHeight),
                                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                )
                            }

                            if (outgoingHeight > 0f) {
                                drawRoundRect(
                                    color = outgoingColor,
                                    topLeft = Offset(centerX + (barSpacing / 2f), chartHeight - outgoingHeight),
                                    size = Size(barWidth, outgoingHeight),
                                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                )
                            }

                            val valueRange = (maxInventoryValue - minInventoryValue).coerceAtLeast(0.01)
                            val normalizedValue = ((point.inventoryValue - minInventoryValue) / valueRange).toFloat().coerceIn(0f, 1f)
                            val valueY = chartHeight - (normalizedValue * (chartHeight * 0.70f) + (chartHeight * 0.15f))

                            if (index == 0) {
                                linePath.moveTo(centerX, valueY)
                            } else {
                                linePath.lineTo(centerX, valueY)
                            }

                            drawIntoCanvas { canvas ->
                                val textPaint = android.graphics.Paint().apply {
                                    color = axisLabelColorInt
                                    textSize = axisTextSizePx
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isAntiAlias = true
                                }
                                canvas.nativeCanvas.drawText(
                                    point.month,
                                    centerX,
                                    size.height - (tokens.extraPadding * 0.35f).toPx(),
                                    textPaint
                                )
                            }
                        }

                        drawPath(
                            path = linePath,
                            color = valueLineColor,
                            style = Stroke(
                                width = (tokens.extraPadding * 0.22f).toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChartLegendItem(color: Color, text: String, isCircle: Boolean) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(if (isCircle) gap * 0.7f else gap * 0.85f)
                .background(
                    color = color,
                    shape = if (isCircle) CircleShape else RoundedCornerShape(tokens.cardCornerRadius * 0.15f)
                )
        )
        Spacer(Modifier.width(gap * 0.35f))
        Text(
            text = text,
            fontSize = tokens.caption,
            color = headerGrey,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun WarehouseHealthSectionCard(
    warehouses: List<WarehouseHealthItem>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(modifier = Modifier.padding(gap)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Warehouse Health",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Primary
                )
                Text(
                    text = "${warehouses.size} Locations",
                    fontSize = tokens.bodySmall,
                    color = BluePrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(gap))

            warehouses.forEach { wh ->
                val barColor = when (wh.color.lowercase()) {
                    "emerald", "green" -> chartEmerald
                    "orange", "amber" -> chartAmber
                    "blue" -> chartBlue
                    else -> redText
                }

                Column(modifier = Modifier.padding(vertical = gap * 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = gap),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = wh.name,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(gap * 0.5f))
                            Text(
                                text = wh.location,
                                fontSize = tokens.caption,
                                color = mutedText,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "${wh.percent.toInt()}% ",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = barColor,
                                maxLines = 1
                            )
                            Text(
                                text = wh.status,
                                fontSize = tokens.bodySmall,
                                color = TextSecondary,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(Modifier.height(gap * 0.5f))

                    DataCardProgressBar(
                        progress = (wh.percent.toFloat() / 100f).coerceIn(0f, 1f),
                        progressColor = barColor,
                        trackColor = lightGray,
                        height = gap * 0.5f
                    )
                }
            }
        }
    }
}

@Composable
fun StockHealthSectionCard(
    stockHealth: StockHealthData?,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val donutDiameter = tokens.cardHeight * 1.15f
    val strokeWidthDp = tokens.extraPadding * 1.35f

    val segments = stockHealth?.segments ?: emptyList()
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(segments) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(modifier = Modifier.padding(gap)) {
            Text(
                text = "Stock Health",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Primary
            )

            Spacer(Modifier.height(gap * 1.15f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.cardHeight * 1.25f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(donutDiameter),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = strokeWidthDp.toPx()
                        val arcDiameter = size.minDimension - strokePx
                        val topLeftOffset = Offset(strokePx / 2f, strokePx / 2f)
                        val arcSize = Size(arcDiameter, arcDiameter)

                        // Background track ring
                        drawArc(
                            color = light_grey,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeftOffset,
                            size = arcSize,
                            style = Stroke(width = strokePx)
                        )

                        val segmentGapAngle = if (segments.size > 1) 3.5f else 0f
                        var startAngle = -90f

                        segments.forEach { seg ->
                            val rawSweep = (seg.percent.toFloat() / 100f) * 360f
                            val sweep = ((rawSweep - segmentGapAngle) * animatedProgress.value).coerceAtLeast(0f)
                            val parsedColor = try {
                                Color(seg.color.toColorInt())
                            } catch (_: Exception) {
                                chartEmerald
                            }

                            if (sweep > 0f) {
                                drawArc(
                                    color = parsedColor,
                                    startAngle = startAngle + (segmentGapAngle / 2f),
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeftOffset,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            startAngle += rawSweep
                        }
                    }

                    // Elevated center pill
                    Surface(
                        modifier = Modifier
                            .size(donutDiameter - (strokeWidthDp * 2.1f))
                            .clip(CircleShape),
                        shape = CircleShape,
                        color = whiteBg,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, sectionBorder.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${stockHealth?.total ?: 0}",
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = "TOTAL ITEMS",
                                fontSize = tokens.label,
                                color = iconMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(gap * 1.15f))

            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                stockHealth?.segments?.forEach { seg ->
                    val parsedColor = try {
                        Color(seg.color.toColorInt())
                    } catch (_: Exception) {
                        chartEmerald
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
                        color = Primary_background,
                        border = BorderStroke(1.dp, sectionBorder.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gap * 0.75f, vertical = gap * 0.45f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(tokens.iconSize * 0.5f)
                                        .clip(CircleShape)
                                        .background(parsedColor)
                                )
                                Spacer(Modifier.width(gap * 0.5f))
                                Text(
                                    text = seg.label,
                                    fontSize = tokens.bodySmall,
                                    color = textSubdued,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${seg.count}",
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "(${seg.percent}%)",
                                    fontSize = tokens.caption,
                                    color = mutedText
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
fun InventoryCategoriesCard(
    categories: List<CategoryBreakdownItem>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(modifier = Modifier.padding(gap)) {
            Text(
                text = "Inventory Categories",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Primary
            )

            Spacer(Modifier.height(gap))

            categories.forEach { cat ->
                Column(modifier = Modifier.padding(vertical = gap * 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = cat.name,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = textSubdued,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(gap * 0.5f))
                        Text(
                            text = "${cat.count} (${cat.percent}%)",
                            fontSize = tokens.bodySmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(gap * 0.5f))
                    DataCardProgressBar(
                        progress = (cat.percent.toFloat() / 100f).coerceIn(0f, 1f),
                        progressColor = BluePrimary,
                        trackColor = lightGray,
                        height = gap * 0.45f
                    )
                }
            }
        }
    }
}

@Composable
fun FastMovingSectionCard(
    products: List<FastMovingProductItem>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(modifier = Modifier.padding(gap)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fast Moving Products",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Primary
                )
                Text(
                    text = "View all",
                    fontSize = tokens.bodySmall,
                    color = BluePrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(gap * 0.85f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Product", fontSize = tokens.caption, color = mutedText, fontWeight = FontWeight.Medium)
                Text("Current Stock / Usage", fontSize = tokens.caption, color = mutedText, fontWeight = FontWeight.Medium)
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = gap * 0.7f),
                thickness = 0.5.dp,
                color = dividerColor
            )

            products.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = gap * 0.5f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(tokens.iconSize * 2f)
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                .background(badgeGrey),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!item.image.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.image,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Layers,
                                    contentDescription = null,
                                    tint = iconMuted,
                                    modifier = Modifier.size(tokens.iconSize)
                                )
                            }
                        }
                        Spacer(Modifier.width(gap * 0.85f))
                        Column {
                            Text(
                                text = item.name,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = title_color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.sku,
                                fontSize = tokens.label,
                                color = mutedText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.width(gap * 0.6f))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = item.currentStock,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Text(
                            text = "↑ ${item.monthlyUsage}",
                            fontSize = tokens.caption,
                            color = greentext,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SlowMovingSectionCard(products: List<SlowMovingProductItem>) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryBorder))
    ) {
        Column(modifier = Modifier.padding(gap)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Slow Moving / Dead Stock",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Primary
                )
                Text(
                    text = "View all",
                    fontSize = tokens.bodySmall,
                    color = BluePrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(gap * 1.15f))

            // Responsive table: fits full width on tablets and scrolls horizontally on narrow devices
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 9f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.width(tableWidth),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Product",
                            fontSize = tokens.caption,
                            color = mutedText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(2.3f)
                        )
                        Text(
                            text = "Days Idle",
                            fontSize = tokens.caption,
                            color = mutedText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1.1f)
                        )
                        Text(
                            text = "Value (${formatCurrency()})",
                            fontSize = tokens.caption,
                            color = mutedText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "Status",
                            fontSize = tokens.caption,
                            color = mutedText,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1.4f)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier
                            .width(tableWidth)
                            .padding(vertical = gap * 0.85f),
                        thickness = 0.5.dp,
                        color = dividerColor
                    )

                    products.forEach { item ->
                        Row(
                            modifier = Modifier
                                .width(tableWidth)
                                .padding(vertical = gap * 0.65f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(2.3f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(tokens.iconSize * 2f)
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        .background(badgeGrey),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!item.image.isNullOrBlank()) {
                                        AsyncImage(
                                            model = item.image,
                                            contentDescription = item.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Inventory2,
                                            contentDescription = null,
                                            tint = iconMuted,
                                            modifier = Modifier.size(tokens.iconSize)
                                        )
                                    }
                                }

                                Spacer(Modifier.width(gap * 0.85f))

                                Text(
                                    text = item.name,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TitleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(end = gap * 0.5f)
                                )
                            }

                            Text(
                                text = item.daysIdle,
                                fontSize = tokens.bodySmall,
                                color = TextSecondary,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                modifier = Modifier.weight(1.1f)
                            )

                            Text(
                                text = item.stockValue,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TitleColor,
                                maxLines = 1,
                                modifier = Modifier.weight(1.3f)
                            )

                            val isDisposal = item.recommendation.contains("Disposal", ignoreCase = true)
                            Box(
                                modifier = Modifier.weight(1.4f),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                StatusBadge(
                                    text = item.recommendation,
                                    bgColor = if (isDisposal) redBg else yellowBg,
                                    textColor = if (isDisposal) redText else yellowText,
                                    cornerRadius = tokens.cardCornerRadius * 0.4f,
                                    showDot = false,
                                    modifier = Modifier.border(
                                        width = 1.dp,
                                        color = if (isDisposal) redText.copy(alpha = 0.35f) else orangeBg,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}