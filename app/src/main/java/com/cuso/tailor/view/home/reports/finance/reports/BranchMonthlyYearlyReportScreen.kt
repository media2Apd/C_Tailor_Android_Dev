package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.PerformanceComparisonRowDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun PerformanceComparisonReportScreen(
    onClose: () -> Unit,
    onViewBranchDetails: (String) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var viewMode by remember { mutableStateOf("monthly") } // "monthly" or "yearly"
    val response by viewModel.performanceComparison.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingPerformanceComparison.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(viewMode) {
        // Fetch monthly or yearly performance comparison report
        viewModel.fetchPerformanceComparison(viewMode = viewMode, page = 1, limit = 10)
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
        val netProfit = kpis?.netProfit ?: 0.0
        val netProfitFormatted = if (netProfit < 0) {
            "-${formatCurrency()}${abs(netProfit)}"
        } else {
            "${formatCurrency()}$netProfit"
        }
        val netProfitColor = if (netProfit < 0) redText else greentext

        listOf(
            ReportMetricSpec(
                label = "TOTAL SALES",
                value = "${formatCurrency()}${kpis?.totalSales ?: 0.0}",
                subtitle = "Gross sales volume",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL REVENUE",
                value = "${formatCurrency()}${kpis?.totalRevenue ?: 0.0}",
                subtitle = "Net realized revenue",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL EXPENSES",
                value = "${formatCurrency()}${kpis?.totalExpenses ?: 0.0}",
                subtitle = "Operating overhead",
                icon = Icons.Default.MoneyOff,
                iconBgColor = redBg,
                iconTint = redText
            ),
            ReportMetricSpec(
                label = "NET PROFIT / LOSS",
                value = netProfitFormatted,
                subtitle = "Bottom line profit",
                icon = if (netProfit < 0) Icons.AutoMirrored.Filled.TrendingDown else Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = if (netProfit < 0) redBg else greenBg,
                iconTint = netProfitColor,
                valueColor = netProfitColor
            ),
            ReportMetricSpec(
                label = "AVERAGE GROWTH %",
                value = kpis?.averageGrowth ?: "+0%",
                subtitle = "Compared to prior cycle",
                icon = Icons.AutoMirrored.Filled.ShowChart,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            )
        )
    }

    val tableColumns = remember {
        listOf(
            "Branch Name" to 220.dp,
            "Period" to 130.dp,
            "Total Sales (${formatCurrency()})" to 140.dp,
            "Total Revenue (${formatCurrency()})" to 140.dp,
            "Total Expenses (${formatCurrency()})" to 140.dp,
            "Net Profit / Loss (${formatCurrency()})" to 160.dp,
            "Previous Period Revenue (${formatCurrency()})" to 180.dp,
            "Growth %" to 120.dp,
            "Action" to 140.dp
        )
    }

    val rows: List<PerformanceComparisonRowDto> = response?.data.orEmpty()

    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter { it.branchName.contains(searchQuery, ignoreCase = true) }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Monthly & Yearly Financial Performance Comparison",
                subtitle = "Cross-period financial trends comparing monthly and annual revenues, expenses, and net profit trajectories",
                onClose = onClose,
                trailingContent = {
                    // Monthly / Yearly View Mode Toggle
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .background(light_grey)
                            .padding(2.dp)
                    ) {
                        listOf("monthly" to "Monthly", "yearly" to "Yearly").forEach { (key, label) ->
                            val isSelected = viewMode == key
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                                    .background(if (isSelected) whiteBg else light_grey)
                                    .clickable { viewMode = key }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Primary else TextSecondary
                                )
                            }
                        }
                    }
                }
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Performance_Comparison",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Performance_Comparison",
                        items = filteredRows
                    )
                }
            )

            HorizontalDivider(color = dividerColor)

            if (isLoading) {
                ListSkeleton(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    item {
                        ReportMetricGrid(metrics = metrics)
                    }

                    // 4 Performance Analytics Charts (2 Line Charts + 2 Bar Charts)
                    item {
                        val charts = response?.charts
                        if (charts != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.screenPadding),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // 1. Monthly / Yearly Revenue Trend (Line Chart)
                                if (charts.monthlyRevenueTrend.isNotEmpty()) {
                                    PerformanceAnimatedLineChartCard(
                                        title = if (viewMode == "yearly") {
                                            "Yearly Revenue Trend (Line Chart)"
                                        } else {
                                            "Monthly Revenue Trend (Line Chart)"
                                        },
                                        legendLabel = "Revenue",
                                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                                        lineColor = Color(0xFF4F46E5),
                                        points = charts.monthlyRevenueTrend.map {
                                            PerformanceChartPoint(slab = it.slab, value = it.revenue)
                                        },
                                        compactKLabels = true
                                    )
                                }

                                // 2. Branch-wise Revenue Comparison (Bar Chart)
                                if (charts.branchRevenueComparison.isNotEmpty()) {
                                    PerformanceAnimatedBarChartCard(
                                        title = "Branch-wise Revenue Comparison (Bar Chart)",
                                        legendLabel = "Revenue",
                                        icon = Icons.Default.BarChart,
                                        barColor = Color(0xFF4F46E5),
                                        points = charts.branchRevenueComparison.map {
                                            PerformanceChartPoint(slab = it.slab, value = it.revenue)
                                        }
                                    )
                                }

                                // 3. Monthly / Yearly Expenses Comparison (Bar Chart)
                                if (charts.monthlyExpensesComparison.isNotEmpty()) {
                                    PerformanceAnimatedBarChartCard(
                                        title = if (viewMode == "yearly") {
                                            "Yearly Expenses Comparison (Bar Chart)"
                                        } else {
                                            "Monthly Expenses Comparison (Bar Chart)"
                                        },
                                        legendLabel = "Expenses",
                                        icon = Icons.Default.CreditCard,
                                        barColor = Color(0xFF64748B),
                                        points = charts.monthlyExpensesComparison.map {
                                            PerformanceChartPoint(slab = it.slab, value = it.expenses)
                                        }
                                    )
                                }

                                // 4. Profit and Loss Trend (Line Chart - supports negative values)
                                if (charts.profitTrend.isNotEmpty()) {
                                    PerformanceAnimatedLineChartCard(
                                        title = "Profit and Loss Trend (Line Chart)",
                                        legendLabel = "Net Profit",
                                        icon = Icons.AutoMirrored.Filled.ShowChart,
                                        lineColor = Color(0xFF10B981),
                                        points = charts.profitTrend.map {
                                            PerformanceChartPoint(slab = it.slab, value = it.netProfit)
                                        },
                                        compactKLabels = true
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search branch performance...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Branch Performance Comparison",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(tableHorizontalScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = tableColumns)

                                if (filteredRows.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No performance comparison data available.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        val profitValue = row.netProfit ?: row.netProfitLoss
                                        val isPositive = profitValue >= 0
                                        val pnlColor = if (isPositive) greentext else redText
                                        val pnlPrefix = if (isPositive) "+${formatCurrency()}" else "-${formatCurrency()}"

                                        ReportTableRow {
                                            ReportTableCell(width = 220.dp) {
                                                Column {
                                                    Text(row.branchName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                                    if (row.branchCode.isNotBlank()) {
                                                        Text(row.branchCode, fontSize = tokens.caption, color = mutedText)
                                                    }
                                                }
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.period, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.totalSales}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.totalRevenue}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.totalExpenses}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(
                                                    text = "$pnlPrefix${abs(profitValue)}",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = pnlColor
                                                )
                                            }
                                            ReportTableCell(width = 180.dp) {
                                                Text("${formatCurrency()}${row.previousPeriodRevenue}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                ReportTablePillBadge(text = row.growthPercentage, bgColor = greenBg, textColor = greentext)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text(
                                                    text = "View Branch Details",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Primary,
                                                    modifier = Modifier.clickable { onViewBranchDetails(row.branchName) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PerformanceChartPoint(
    val slab: String,
    val value: Double
)

private fun niceAxisBound(absVal: Double): Int {
    if (absVal <= 0.0) return 100
    val rawStep = (absVal * 1.1) / 4.0
    val mag = 10.0.pow(floor(log10(rawStep)))
    val norm = rawStep / mag
    val niceNorm = listOf(1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0)
        .firstOrNull { norm <= it } ?: 10.0
    val step = max((niceNorm * mag).toInt(), 1)
    return step * 4
}

private fun formatPerfAxisTick(tick: Int, compactKLabels: Boolean): String {
    if (!compactKLabels || tick == 0) return tick.toString()
    val absTick = abs(tick)
    return if (absTick >= 1000 && absTick % 1000 == 0) {
        "${tick / 1000}K"
    } else {
        tick.toString()
    }
}

@Composable
private fun PerformanceAnimatedLineChartCard(
    modifier: Modifier = Modifier,
    title: String,
    legendLabel: String,
    icon: ImageVector,
    lineColor: Color,
    points: List<PerformanceChartPoint>,
    compactKLabels: Boolean = true
) {
    var startAnimation by remember(points) { mutableStateOf(false) }
    LaunchedEffect(points) {
        startAnimation = false
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "PerformanceLineChartAnimation"
    )

    // Compute Y-axis bounds supporting positive, negative, and mixed profit/loss values
    val (yMin, yMax) = remember(points) {
        val minVal = points.minOfOrNull { it.value } ?: 0.0
        val maxVal = points.maxOfOrNull { it.value } ?: 0.0
        when {
            minVal < 0.0 && maxVal <= 0.0 -> -niceAxisBound(abs(minVal)) to 0
            minVal >= 0.0 -> 0 to niceAxisBound(maxVal)
            else -> {
                val bound = niceAxisBound(max(abs(minVal), abs(maxVal)))
                -bound to bound
            }
        }
    }

    val yTicks = remember(yMin, yMax) {
        val step = (yMax - yMin) / 4
        listOf(yMax, yMax - step, yMax - step * 2, yMax - step * 3, yMin)
    }

    val chartHeight = 180.dp

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = lineColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
            }

            HorizontalDivider(color = dividerColor)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Line Legend (Top Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(2.dp)
                            .background(lineColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(whiteBg)
                                .padding(1.dp)
                                .background(lineColor, CircleShape)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = legendLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                // Chart Body
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Y-Axis Labels
                    Column(
                        modifier = Modifier
                            .height(chartHeight)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        yTicks.forEach { tick ->
                            Text(
                                text = formatPerfAxisTick(tick, compactKLabels),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartHeight)
                        ) {
                            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            val lines = yTicks.size - 1
                            for (i in 0..lines) {
                                val y = (size.height / lines) * i
                                drawLine(
                                    color = Color(0xFFE5E7EB),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = dashEffect
                                )
                            }

                            if (points.isNotEmpty()) {
                                val span = (yMax - yMin).toDouble().coerceAtLeast(1.0)
                                val horizontalPad = 10.dp.toPx()
                                val usableWidth = (size.width - horizontalPad * 2).coerceAtLeast(1f)
                                val verticalPad = 6.dp.toPx()
                                val usableHeight = (size.height - verticalPad * 2).coerceAtLeast(1f)

                                val coords = points.mapIndexed { idx, pt ->
                                    val x = if (points.size == 1) {
                                        size.width / 2f
                                    } else {
                                        horizontalPad + (usableWidth * idx / (points.size - 1))
                                    }
                                    val yRatio = ((yMax - pt.value) / span).toFloat().coerceIn(0f, 1f)
                                    val y = verticalPad + usableHeight * yRatio
                                    Offset(x, y)
                                }

                                val path = Path().apply {
                                    moveTo(coords.first().x, coords.first().y)
                                    for (i in 0 until coords.size - 1) {
                                        val p0 = coords[i]
                                        val p1 = coords[i + 1]
                                        val ctrlX = (p0.x + p1.x) / 2f
                                        cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                                    }
                                }

                                // Reveal line and dots smoothly from left to right
                                clipRect(right = size.width * animProgress) {
                                    drawPath(
                                        path = path,
                                        color = lineColor,
                                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    coords.forEach { pt ->
                                        drawCircle(
                                            color = whiteBg,
                                            radius = 3.5.dp.toPx(),
                                            center = pt
                                        )
                                        drawCircle(
                                            color = lineColor,
                                            radius = 3.5.dp.toPx(),
                                            center = pt,
                                            style = Stroke(width = 1.8.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // X-Axis Labels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            points.forEach { pt ->
                                Text(
                                    text = pt.slab,
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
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
private fun PerformanceAnimatedBarChartCard(
    title: String,
    legendLabel: String,
    icon: ImageVector,
    barColor: Color,
    points: List<PerformanceChartPoint>,
    modifier: Modifier = Modifier
) {
    var startAnimation by remember(points) { mutableStateOf(false) }
    LaunchedEffect(points) {
        startAnimation = false
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "PerformanceBarChartAnimation"
    )

    val rawMax = remember(points) {
        points.maxOfOrNull { it.value } ?: 0.0
    }
    val yAxisMax = remember(rawMax) {
        niceAxisBound(rawMax)
    }
    val yTicks = remember(yAxisMax) {
        val step = yAxisMax / 4
        listOf(yAxisMax, step * 3, step * 2, step, 0)
    }

    val chartHeight = 180.dp

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
            }

            HorizontalDivider(color = dividerColor)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Legend (Top Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 14.dp, height = 10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = legendLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                // Chart Body
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Y-Axis Labels
                    Column(
                        modifier = Modifier
                            .height(chartHeight)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        yTicks.forEach { tick ->
                            Text(
                                text = tick.toString(),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartHeight)
                        ) {
                            // Dashed Horizontal Gridlines
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                val lines = yTicks.size - 1
                                for (i in 0..lines) {
                                    val y = (size.height / lines) * i
                                    drawLine(
                                        color = Color(0xFFE5E7EB),
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = dashEffect
                                    )
                                }
                            }

                            // Animated Rounded Bars
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                points.forEach { pt ->
                                    val ratio = if (yAxisMax > 0) (pt.value / yAxisMax).toFloat().coerceIn(0f, 1f) else 0f
                                    val targetHeight: Dp = if (pt.value <= 0.0) {
                                        4.dp * animProgress
                                    } else {
                                        (chartHeight * ratio * animProgress).coerceAtLeast(4.dp)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(targetHeight)
                                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                            .background(barColor)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // X-Axis Labels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            points.forEach { pt ->
                                Text(
                                    text = pt.slab,
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}