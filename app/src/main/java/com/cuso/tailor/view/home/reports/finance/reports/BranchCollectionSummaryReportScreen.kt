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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payments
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuso.tailor.model.finance.BranchCollectionComparisonDto
import com.cuso.tailor.model.finance.PaymentModeStatItem
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.PaymentReceiptRowDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun BranchCollectionSummaryReportScreen(
    onClose: () -> Unit,
    onViewReceipt: (String) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.collectionSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingCollectionSummary.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchCollectionSummary(page = 1, limit = 10)
    }

    val rows: List<PaymentReceiptRowDto> = response?.data.orEmpty()

    // Compute payment-mode breakdown from API response or fall back to aggregating receipt rows
    val paymentModeStats = remember(response, rows) {
        val apiStats = response?.paymentModeBreakdown.orEmpty()
        if (apiStats.isNotEmpty()) {
            apiStats
        } else {
            val defaultModes = listOf("Cash", "Bank Transfer", "UPI", "Card", "Other Digital Payments")
            val total = rows.sumOf { it.amountCollected }
            defaultModes.map { modeName ->
                val amount = rows.filter {
                    it.paymentMode.equals(modeName, ignoreCase = true) ||
                            (modeName == "Bank Transfer" && it.paymentMode.contains("Bank", ignoreCase = true))
                }.sumOf { it.amountCollected }
                val pct = if (total > 0.0) ((amount / total) * 100.0).roundToInt() else 0
                PaymentModeStatItem(mode = modeName, amount = amount, percentage = pct)
            }
        }
    }

    val kpis = response?.kpis
    val metrics = remember(kpis, paymentModeStats) {
        val cashTotal = kpis?.cashCollection
            ?: paymentModeStats.firstOrNull { it.mode.equals("Cash", ignoreCase = true) }?.amount
            ?: 0.0
        val bankTotal = kpis?.bankCollection
            ?: paymentModeStats.firstOrNull { it.mode.contains("Bank", ignoreCase = true) }?.amount
            ?: 0.0
        val upiCardTotal = kpis?.upiCardCollection
            ?: paymentModeStats.filter {
                it.mode.equals("UPI", ignoreCase = true) || it.mode.equals("Card", ignoreCase = true)
            }.sumOf { it.amount }

        listOf(
            ReportMetricSpec(
                label = "TOTAL COLLECTION",
                value = "${formatCurrency()}${kpis?.totalCollection ?: 0.0}",
                subtitle = "Total receipts (incl. advances)",
                icon = Icons.Default.Payments,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "CASH COLLECTION",
                value = "${formatCurrency()}$cashTotal",
                subtitle = "Cash drawer receipts",
                icon = Icons.Default.Payments,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "BANK COLLECTION",
                value = "${formatCurrency()}$bankTotal",
                subtitle = "Direct bank deposits",
                icon = Icons.Default.AccountBalance,
                iconBgColor = light_grey,
                iconTint = TextSecondary
            ),
            ReportMetricSpec(
                label = "UPI / CARD COLLECTION",
                value = "${formatCurrency()}$upiCardTotal",
                subtitle = "Digital / POS terminal",
                icon = Icons.Default.CreditCard,
                iconBgColor = light_grey,
                iconTint = TextSecondary
            ),
            ReportMetricSpec(
                label = "PENDING COLLECTION",
                value = "${formatCurrency()}${kpis?.pendingCollection ?: 0.0}",
                subtitle = "Open invoice balance",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val tableColumns = remember {
        listOf(
            "Branch Name" to 220.dp,
            "Customer Name" to 160.dp,
            "Receipt / Payment No" to 170.dp,
            "Date" to 130.dp,
            "Mode" to 120.dp,
            "Ref / Txn ID" to 140.dp,
            "Payment Type" to 150.dp,
            "Linked To" to 150.dp,
            "Amount Collected (${formatCurrency()})" to 160.dp,
            "Action" to 130.dp
        )
    }

    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.branchName.contains(searchQuery, ignoreCase = true) ||
                    it.receiptNumber.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true)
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
                title = "Branch-wise Collection Summary",
                subtitle = "Analysis of payment receipts by mode, advance collections, and open receivables across branches",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_Collections",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_Collections",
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

                    // Payment-Mode Breakdown + Branch-wise Collection vs Pending Charts
                    item {
                        val chartItems = remember(response, rows) {
                            val apiChart = response?.comparisonChart.orEmpty()
                            if (apiChart.isNotEmpty()) {
                                apiChart
                            } else {
                                rows.groupBy { it.branchName.ifBlank { "Main Branch" } }
                                    .map { (branch, items) ->
                                        BranchCollectionComparisonDto(
                                            branch = branch,
                                            collected = items.sumOf { it.amountCollected },
                                            pending = 0.0
                                        )
                                    }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            PaymentModeBreakdownCard(
                                stats = paymentModeStats
                            )

                            if (chartItems.isNotEmpty()) {
                                BranchCollectionVsPendingBarChartCard(
                                    chartItems = chartItems
                                )
                            }
                        }
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by receipt number or customer...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Payment Receipts Register",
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
                                            text = "No collection receipts found.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 220.dp) {
                                                Text(row.branchName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.customerName, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 170.dp) {
                                                Text(row.receiptNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                ReportTablePillBadge(text = row.paymentMode, bgColor = light_grey, textColor = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text(row.referenceTransactionId, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                ReportTablePillBadge(text = row.paymentType, bgColor = purpleBg, textColor = purpleText)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text(row.linkedTo, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text("${formatCurrency()}${row.amountCollected}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = greentext)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(
                                                    text = "View Receipt",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Primary,
                                                    modifier = Modifier.clickable { onViewReceipt(row.receiptNumber) }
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
private fun PaymentModeBreakdownCard(
    stats: List<PaymentModeStatItem>,
    modifier: Modifier = Modifier
) {
    val barColor = Color(0xFF4F46E5)
    val currency = formatCurrency()

    var startAnimation by remember(stats) { mutableStateOf(false) }
    LaunchedEffect(stats) {
        startAnimation = false
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "PaymentModeBreakdownAnim"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Payment-Mode Breakdown",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Receipts distributed across operational payment modes",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            HorizontalDivider(color = dividerColor)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                stats.forEach { stat ->
                    val amountText = if (stat.amount % 1.0 == 0.0) {
                        "${stat.amount.toInt()}"
                    } else {
                        "${stat.amount}"
                    }
                    val targetFraction = (stat.percentage / 100f).coerceIn(0f, 1f) * animProgress

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stat.mode,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Text(
                                text = "$currency$amountText (${stat.percentage}%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                        }

                        // Rounded animated progress track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFF1F5F9))
                        ) {
                            if (targetFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(targetFraction)
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor)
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
private fun BranchCollectionVsPendingBarChartCard(
    chartItems: List<BranchCollectionComparisonDto>,
    modifier: Modifier = Modifier
) {
    val collectedColor = Color(0xFF10B981)
    val pendingColor = Color(0xFF4F46E5)

    var startAnimation by remember(chartItems) { mutableStateOf(false) }
    LaunchedEffect(chartItems) {
        startAnimation = false
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "CollectionVsPendingBarAnim"
    )

    val rawMax = remember(chartItems) {
        chartItems.maxOfOrNull { max(it.collected, it.pending) } ?: 0.0
    }
    val yAxisMax = remember(rawMax) {
        if (rawMax <= 0.0) 100
        else {
            val rawStep = (rawMax * 1.08) / 4.0
            val mag = 10.0.pow(floor(log10(rawStep)))
            val norm = rawStep / mag
            val niceNorm = listOf(1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 10.0)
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Branch-wise Collection vs Pending",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Total collected amounts compared against open receivables",
                    fontSize = 12.sp,
                    color = TextSecondary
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
                    CollectionBarLegendItem(label = "Collected", color = collectedColor)
                    Spacer(Modifier.width(12.dp))
                    CollectionBarLegendItem(label = "Pending", color = pendingColor)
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

                    val useScroll = chartItems.size > 3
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

                            // Grouped Bars per Branch
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = if (useScroll) Arrangement.spacedBy(28.dp) else Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                chartItems.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxHeight(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        CollectionRoundedBar(
                                            value = item.collected,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = collectedColor
                                        )
                                        CollectionRoundedBar(
                                            value = item.pending,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = pendingColor
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // X-Axis Branch Labels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (useScroll) Arrangement.spacedBy(28.dp) else Arrangement.SpaceEvenly
                        ) {
                            chartItems.forEach { item ->
                                Text(
                                    text = item.branch,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp)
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
private fun CollectionRoundedBar(
    value: Double,
    maxValue: Double,
    progress: Float,
    maxBarHeight: Dp,
    color: Color
) {
    val ratio = if (maxValue > 0.0) (value / maxValue).toFloat().coerceIn(0f, 1f) else 0f
    val targetHeight = if (value <= 0.0) {
        4.dp * progress
    } else {
        (maxBarHeight * ratio * progress).coerceAtLeast(4.dp)
    }

    Box(
        modifier = Modifier
            .width(20.dp)
            .height(targetHeight)
            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
            .background(color)
    )
}

@Composable
private fun CollectionBarLegendItem(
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