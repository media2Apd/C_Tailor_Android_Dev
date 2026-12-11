@file:Suppress("unused", "UNUSED_VARIABLE")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.GstSalesPurchaseItemDto
import com.cuso.tailor.model.finance.GstSalesPurchaseRateComparisonDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.DonutChartCard
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun GstWiseRegisterScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var registerType by remember { mutableStateOf("sales") }
    val response by viewModel.gstSalesReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstSalesReport.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(registerType) {
        // Fetch report data whenever the selected register tab changes
        viewModel.fetchGstSalesReport(type = registerType, page = 1, limit = 10)
    }

    val kpis = response?.kpis

    val metrics = remember(kpis, registerType) {
        listOf(
            ReportMetricSpec(
                label = if (registerType == "sales") "TOTAL SALES VALUE" else "TOTAL PURCHASE VALUE",
                value = "${formatCurrency()}${kpis?.totalValue ?: 0.0}",
                subtitle = "Gross transaction volume",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL TAXABLE VALUE",
                value = "${formatCurrency()}${kpis?.totalTaxable ?: 0.0}",
                subtitle = "Base amount without tax",
                icon = Icons.Default.Receipt,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL GST AMOUNT",
                value = "${formatCurrency()}${kpis?.totalGst ?: 0.0}",
                subtitle = "Total tax pool",
                icon = Icons.Default.AccountBalance,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "TOTAL RECORDS",
                value = "${kpis?.totalCount ?: 0}",
                subtitle = "Line items count",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val tableColumns = remember(registerType) {
        listOf(
            "Date" to 130.dp,
            "Invoice Number" to 160.dp,
            "Branch" to 160.dp,
            if (registerType == "sales") "Customer Name" to 160.dp else "Supplier Name" to 160.dp,
            "Product / Item Name" to 180.dp,
            "Qty" to 100.dp,
            "Taxable Value (${formatCurrency()})" to 150.dp,
            "GST Amount (${formatCurrency()})" to 140.dp,
            "Total Amount (${formatCurrency()})" to 150.dp
        )
    }

    val rows: List<GstSalesPurchaseItemDto> = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.productName.contains(searchQuery, ignoreCase = true) ||
                    it.branch.contains(searchQuery, ignoreCase = true)
        }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GST-wise Register",
                subtitle = "Item-level chronological audit grouped by tax slabs",
                onClose = onClose
            )

            // Reuse SettingsTabs for full-width equal Sales / Purchases tabs
            val registerTabs = remember {
                listOf(
                    TabItem(label = "Sales"),
                    TabItem(label = "Purchases")
                )
            }
            SettingsTabs(
                tabs = registerTabs,
                selectedIndex = if (registerType == "sales") 0 else 1,
                onTabSelected = { index ->
                    // Map Purchases tab to "purchase" to match ?type=purchase&page=1&limit=10
                    registerType = if (index == 0) "sales" else "purchase"
                },
                modifier = Modifier.padding(horizontal = tokens.screenPadding, vertical = 6.dp)
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "GST_Wise_Register_${registerType.replaceFirstChar { it.uppercase() }}",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "GST_Wise_Register_${registerType.replaceFirstChar { it.uppercase() }}",
                        items = filteredRows
                    )
                }
            )

            HorizontalDivider(color = dividerColor)

            // Show skeleton while fetching initial data or switching between Sales and Purchases
            if (isLoading) {
                ListSkeleton(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    // 1. Metric Cards
                    item {
                        ReportMetricGrid(metrics = metrics)
                    }

                    // 2. Dual Charts Section (Donut Chart + Comparison Bar Chart)
                    item {
                        val distributionList = response?.distribution.orEmpty()
                        val rateComparisonList = response?.rateComparison.orEmpty()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Donut Chart
                            if (distributionList.any { it.amount > 0.0 }) {
                                val segments = distributionList.map {
                                    DonutSegment(
                                        value = it.amount.toFloat(),
                                        color = try {
                                            Color(it.color.toColorInt())
                                        } catch (_: Exception) {
                                            Primary
                                        }
                                    )
                                }
                                val legends = distributionList.map {
                                    LegendItemData(
                                        label = it.label,
                                        count = "${formatCurrency()}${"%.2f".format(it.amount)} (${it.percentage.toInt()}%)",
                                        color = try {
                                            Color(it.color.toColorInt())
                                        } catch (_: Exception) {
                                            Primary
                                        }
                                    )
                                }

                                DonutChartCard(
                                    title = "GST Rate Distribution",
                                    subtitle = "Visual tax breakdown grouped by rate slabs",
                                    centerValue = "${formatCurrency()}${kpis?.totalGst?.toInt() ?: 0}",
                                    centerLabel = "TOTAL",
                                    segments = segments,
                                    legends = legends
                                )
                            }

                            // Rate Comparison Bar Chart
                            if (rateComparisonList.isNotEmpty()) {
                                GstRateComparisonBarChartCard(
                                    comparisonList = rateComparisonList,
                                    registerType = registerType
                                )
                            }
                        }
                    }

                    // 3. Search Filter Bar
                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by invoice, item, or customer...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    // 4. Section Title
                    item {
                        Text(
                            text = if (registerType == "sales") "GST-wise Sales Register" else "GST-wise Purchase Register",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    // 5. Horizontally Scrollable Table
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
                                            text = "No records found in this register.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.invoiceNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.branch, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.customerName, fontSize = tokens.bodySmall, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 180.dp) {
                                                Text(row.productName, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 100.dp) {
                                                Text("${row.quantity}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.taxableValue}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.totalTax}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = greentext)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.grandTotal}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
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

/**
 * Animated & Rounded-Border Bar Chart Card for GST Rate Comparison
 */
@Composable
fun GstRateComparisonBarChartCard(
    comparisonList: List<GstSalesPurchaseRateComparisonDto>,
    registerType: String,
    modifier: Modifier = Modifier
) {
    val salesColor = Color(0xFF6366F1)
    val purchaseColor = Color(0xFF10B981)
    val currency = formatCurrency()

    val showBoth = remember(comparisonList) {
        comparisonList.any { it.salesGst > 0.0 } && comparisonList.any { it.purchaseGst > 0.0 }
    }

    var startAnimation by remember(comparisonList, registerType) { mutableStateOf(false) }
    LaunchedEffect(comparisonList, registerType) {
        startAnimation = false
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "RegisterBarChartAnimation"
    )

    val rawMax: Double = remember(comparisonList, registerType, showBoth) {
        comparisonList.maxOfOrNull { item ->
            when {
                showBoth -> max(item.salesGst, item.purchaseGst)
                registerType == "sales" -> item.salesGst
                else -> item.purchaseGst
            }
        } ?: 0.0
    }

    val yAxisMax = remember(rawMax) {
        if (rawMax <= 0.0) 100
        else {
            val rawStep = (rawMax * 1.12) / 4.0
            val mag = 10.0.pow(floor(log10(rawStep)))
            val norm = rawStep / mag
            val niceNorm = listOf(1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 5.5, 6.0, 8.0, 10.0)
                .firstOrNull { norm <= it } ?: 10.0
            val step = max((niceNorm * mag).toInt(), 1)
            step * 4
        }
    }
    val yTicks = remember(yAxisMax) {
        val step = yAxisMax / 4
        listOf(yAxisMax, step * 3, step * 2, step, 0)
    }

    val chartHeight = 190.dp

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = salesColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "GST Rate-wise Tax Comparison",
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
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBoth) {
                        RegisterGstLegendItem(label = "Purchase GST", color = purchaseColor)
                        Spacer(Modifier.width(12.dp))
                        RegisterGstLegendItem(label = "Sales GST", color = salesColor)
                    } else if (registerType == "sales") {
                        RegisterGstLegendItem(label = "Sales GST", color = salesColor)
                    } else {
                        RegisterGstLegendItem(label = "Purchase GST", color = purchaseColor)
                    }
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

                    val useScroll = comparisonList.size > 5
                    val plotModifier = if (useScroll) {
                        Modifier.weight(1f).horizontalScroll(rememberScrollState())
                    } else {
                        Modifier.weight(1f)
                    }

                    Column(modifier = plotModifier) {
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

                            // Animated Bars
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = if (useScroll) Arrangement.spacedBy(24.dp) else Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                comparisonList.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxHeight(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        if (showBoth) {
                                            RegisterAnimatedGstBar(
                                                value = item.salesGst,
                                                maxValue = yAxisMax.toDouble(),
                                                progress = animProgress,
                                                maxBarHeight = chartHeight,
                                                color = salesColor,
                                                currency = currency
                                            )
                                            RegisterAnimatedGstBar(
                                                value = item.purchaseGst,
                                                maxValue = yAxisMax.toDouble(),
                                                progress = animProgress,
                                                maxBarHeight = chartHeight,
                                                color = purchaseColor,
                                                currency = currency
                                            )
                                        } else {
                                            val value = if (registerType == "sales") item.salesGst else item.purchaseGst
                                            val barColor = if (registerType == "sales") salesColor else purchaseColor
                                            RegisterAnimatedGstBar(
                                                value = value,
                                                maxValue = yAxisMax.toDouble(),
                                                progress = animProgress,
                                                maxBarHeight = chartHeight,
                                                color = barColor,
                                                currency = currency
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // X-Axis Slab Labels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (useScroll) Arrangement.spacedBy(24.dp) else Arrangement.SpaceEvenly
                        ) {
                            comparisonList.forEach { item ->
                                Text(
                                    text = item.slab,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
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
private fun RegisterAnimatedGstBar(
    value: Double,
    maxValue: Double,
    progress: Float,
    maxBarHeight: Dp,
    color: Color,
    currency: String
) {
    val ratio = if (maxValue > 0.0) (value / maxValue).toFloat().coerceIn(0f, 1f) else 0f
    val availableHeight = maxBarHeight - 18.dp
    val targetHeight = if (value <= 0.0) {
        4.dp * progress
    } else {
        (availableHeight * ratio * progress).coerceAtLeast(4.dp)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (value > 0.0) {
            val formatted = if (value % 1.0 == 0.0) "${value.toInt()}" else "$value"
            Text(
                text = "$currency$formatted",
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
        }
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(targetHeight)
                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                .background(color)
        )
    }
}

@Composable
private fun RegisterGstLegendItem(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 14.dp, height = 10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}