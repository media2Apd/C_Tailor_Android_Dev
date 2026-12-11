package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel
import com.cuso.tailor.model.finance.BranchComparisonChartDto
import com.cuso.tailor.utils.formatCurrency

@Composable
fun BranchPerformanceReportScreen(
    onClose: () -> Unit,
    onViewBranchDetails: (String) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.branchPerformance.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchBranchPerformance(page = 1)
    }

    val kpis = response?.kpis
    val rows = response?.data.orEmpty()
    val chartItems = response?.comparisonChart.orEmpty()

    val highestRevenueBranch = remember(kpis, rows) {
        kpis?.highestRevenueBranch?.takeIf { it.isNotBlank() }
            ?: rows.maxByOrNull { it.netRevenue }?.branchName?.takeIf { it.isNotBlank() }
            ?: "—"
    }
    val metrics = remember(kpis, highestRevenueBranch) {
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
                subtitle = "Net revenue realized",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL INVOICES",
                value = "${kpis?.totalInvoices ?: 0}",
                subtitle = "Invoices generated",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "HIGHEST REVENUE BRANCH",
                value = highestRevenueBranch,
                subtitle = "Top contributing location",
                icon = Icons.Default.LocationOn,
                iconBgColor = primary_light,
                iconTint = Primary,
                valueColor = Primary
            )
        )
    }

    val tableColumns = remember {
        listOf(
            "Branch Name" to 220.dp,
            "Total Invoices" to 140.dp,
            "Gross Sales (${formatCurrency()})" to 150.dp,
            "Discount (${formatCurrency()})" to 130.dp,
            "Taxable Value (${formatCurrency()})" to 150.dp,
            "GST Amount (${formatCurrency()})" to 140.dp,
            "Net Revenue (${formatCurrency()})" to 150.dp,
            "Action" to 120.dp
        )
    }

    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter { it.branchName.contains(searchQuery, ignoreCase = true) }
    }

    val filteredChartItems = remember(chartItems, searchQuery) {
        if (searchQuery.isBlank()) chartItems
        else chartItems.filter { it.branch.contains(searchQuery, ignoreCase = true) }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Branch-wise Sales and Revenue",
                subtitle = "Visual comparison of gross sales vs. net revenue realized across operational branches",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_Sales_Report",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_Sales_Report",
                        items = filteredRows
                    )
                }
            )

            HorizontalDivider(color = dividerColor)

            if (isLoading && response == null) {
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

                    item {
                        BranchSalesRevenueComparisonCard(chartItems = filteredChartItems)
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by branch name...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Branch-wise Sales Details",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )
                        }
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
                                            text = "No branch sales records available.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 220.dp) {
                                                Column {
                                                    Text(
                                                        text = row.branchName,
                                                        fontSize = tokens.bodySmall,
                                                        fontWeight = FontWeight.Medium,
                                                        color = TextPrimary
                                                    )
                                                    if (row.branchCode.isNotBlank()) {
                                                        Text(
                                                            text = row.branchCode,
                                                            fontSize = tokens.caption,
                                                            color = mutedText
                                                        )
                                                    }
                                                }
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text(row.totalInvoices.toString(), fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.grossSales}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text("${formatCurrency()}${row.discount}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.taxableValue}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.gstAmount}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.netRevenue}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                Text(
                                                    text = "View Details",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Primary,
                                                    modifier = Modifier.clickable {
                                                        onViewBranchDetails(row.branchId.ifBlank { row._id })
                                                    }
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

@Composable
private fun BranchSalesRevenueComparisonCard(
    chartItems: List<BranchComparisonChartDto>
) {
    val tokens = LocalAppTokens.current
    val grossSalesColor = Color(0xFF64748B)
    val netRevenueColor = Primary
    var selectedItem by remember(chartItems) { mutableStateOf<BranchComparisonChartDto?>(null) }

    val maxDataValue = remember(chartItems) {
        chartItems.maxOfOrNull { maxOf(it.grossSales.toFloat(), it.netRevenue.toFloat()) } ?: 0f
    }
    val yStep = remember(maxDataValue) { computeNiceYAxisStep(maxDataValue) }
    val yMax = yStep * 4f
    val yTicks = remember(yStep) { (4 downTo 0).map { it * yStep } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = tokens.screenPadding),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.cardPadding)
        ) {
            // Card Title & Subtitle
            Text(
                text = "Branch-wise Sales & Net Revenue Comparison",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Visual comparison of gross sales vs. net revenue realized across branches.",
                fontSize = tokens.caption,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(tokens.extraPadding))

            // Legend Row (right-aligned)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(grossSalesColor)
                    )
                    Text(
                        text = "Gross Sales",
                        fontSize = tokens.caption,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(netRevenueColor)
                    )
                    Text(
                        text = "Net Revenue",
                        fontSize = tokens.caption,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(tokens.extraPadding))

            if (chartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comparison chart data available.",
                        fontSize = tokens.bodySmall,
                        color = mutedText
                    )
                }
            } else {
                val chartHeight = 190.dp
                val yAxisWidth = 46.dp

                Row(modifier = Modifier.fillMaxWidth()) {
                    // Fixed Y-Axis Tick Labels
                    Column(
                        modifier = Modifier
                            .width(yAxisWidth)
                            .height(chartHeight),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        yTicks.forEach { tick ->
                            Text(
                                text = tick.toString(),
                                fontSize = tokens.label,
                                color = mutedText,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    }

                    // Scrollable Grouped Bar Chart Plot Area
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        val slotWidth = if (chartItems.size <= 3) {
                            (maxWidth / chartItems.size).coerceAtLeast(110.dp)
                        } else {
                            120.dp
                        }
                        val totalPlotWidth = slotWidth * chartItems.size

                        Column(modifier = Modifier.width(totalPlotWidth)) {
                            Canvas(
                                modifier = Modifier
                                    .width(totalPlotWidth)
                                    .height(chartHeight)
                            ) {
                                val topInsetPx = 8.dp.toPx()
                                val bottomInsetPx = 8.dp.toPx()
                                val drawableHeight = (size.height - topInsetPx - bottomInsetPx).coerceAtLeast(1f)
                                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                                // Draw 5 horizontal gridlines aligned with Y-axis ticks
                                for (i in 0..4) {
                                    val y = topInsetPx + drawableHeight * (i / 4f)
                                    drawLine(
                                        color = dividerColor,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = if (i == 4) null else dashEffect
                                    )
                                }

                                val slotWidthPx = size.width / chartItems.size
                                val barWidthPx = 14.dp.toPx().coerceAtMost(slotWidthPx * 0.22f)
                                val barGapPx = 6.dp.toPx()
                                val cornerRadiusPx = 4.dp.toPx()
                                val baselineY = size.height - bottomInsetPx

                                // Draw paired Gross Sales & Net Revenue bars for each comparisonChart item
                                chartItems.forEachIndexed { index, item ->
                                    val centerX = (index + 0.5f) * slotWidthPx
                                    val grossRatio = (item.grossSales.toFloat() / yMax).coerceIn(0f, 1f)
                                    val netRatio = (item.netRevenue.toFloat() / yMax).coerceIn(0f, 1f)

                                    val grossHeight = drawableHeight * grossRatio
                                    val netHeight = drawableHeight * netRatio

                                    val leftBarX = centerX - barWidthPx - (barGapPx / 2f)
                                    val rightBarX = centerX + (barGapPx / 2f)

                                    if (grossHeight > 0f) {
                                        drawRoundRect(
                                            color = grossSalesColor,
                                            topLeft = Offset(leftBarX, baselineY - grossHeight),
                                            size = Size(barWidthPx, grossHeight),
                                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                        )
                                    }

                                    if (netHeight > 0f) {
                                        drawRoundRect(
                                            color = netRevenueColor,
                                            topLeft = Offset(rightBarX, baselineY - netHeight),
                                            size = Size(barWidthPx, netHeight),
                                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // X-Axis Branch Labels aligned under each bar pair
                            Row(modifier = Modifier.width(totalPlotWidth)) {
                                chartItems.forEach { item ->
                                    val isSelected = selectedItem?.branch == item.branch
                                    Text(
                                        text = item.branch,
                                        fontSize = tokens.label,
                                        color = if (isSelected) Primary else TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .width(slotWidth)
                                            .clickable {
                                                selectedItem = if (isSelected) null else item
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected branch summary banner on tap
                selectedItem?.let { item ->
                    Spacer(modifier = Modifier.height(tokens.extraPadding))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .background(Primary_background)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.branch,
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gross: ${formatCurrency()}${item.grossSales}  •  Net: ${formatCurrency()}${item.netRevenue}",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = Primary
                        )
                    }
                }
            }
        }
    }
}

private fun computeNiceYAxisStep(rawMax: Float): Int {
    if (rawMax <= 0f) return 250
    val rawStep = rawMax / 4f
    val magnitude = 10.0.pow(floor(log10(rawStep.toDouble()))).toFloat()
    val normalized = rawStep / magnitude
    val niceNormalized = when {
        normalized <= 1f -> 1f
        normalized <= 2f -> 2f
        normalized <= 2.5f -> 2.5f
        normalized <= 5f -> 5f
        normalized <= 7f -> 7f
        else -> 10f
    }
    return (niceNormalized * magnitude).toInt().coerceAtLeast(1)
}