@file:Suppress("unused", "UNUSED_VARIABLE")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.GstRateComparisonDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.DonutChartCard
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel
import androidx.core.graphics.toColorInt
import com.cuso.tailor.utils.formatCurrency
import kotlin.math.ceil
import kotlin.math.max

@Composable
fun GstTaxBreakupReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val breakupData by viewModel.gstBreakupData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstBreakup.collectAsStateWithLifecycle()

    val horizontalScrollState1 = rememberScrollState()
    val horizontalScrollState2 = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchGstBreakupReport()
    }

    val kpis = breakupData?.kpis

    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CGST",
                value = "${formatCurrency()}${kpis?.totalCgst ?: 0.0}",
                subtitle = "Central tax component",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL SGST",
                value = "${formatCurrency()}${kpis?.totalSgst ?: 0.0}",
                subtitle = "State tax component",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL IGST",
                value = "${formatCurrency()}${kpis?.totalIgst ?: 0.0}",
                subtitle = "Integrated interstate tax",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "TOTAL GST",
                value = "${formatCurrency()}${kpis?.totalGst ?: 0.0}",
                subtitle = "Overall tax pool",
                icon = Icons.Default.AccountBalance,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val typeColumns = listOf(
        "GST Type" to 160.dp,
        "Taxable Value" to 150.dp,
        "GST Amount" to 140.dp,
        "Transactions" to 130.dp,
        "Contribution" to 130.dp
    )

    val paymentColumns = listOf(
        "Tax Head" to 200.dp,
        "Total Liability" to 140.dp,
        "ITC Utilized" to 130.dp,
        "Cash Payable" to 130.dp,
        "Tax Paid" to 120.dp,
        "Status" to 120.dp
    )

    FabScaffold(modifier = Modifier.fillMaxSize().background(Primary_background), fab = null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GST Tax Breakup Report",
                subtitle = "Visual analytics and component-wise distribution of CGST, SGST, and IGST tax liabilities",
                onClose = onClose
            )
            HorizontalDivider(color = dividerColor)

            if (isLoading && breakupData == null) {
                ListSkeleton(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        ReportMetricGrid(metrics = metrics)
                    }

                    // --- Dynamic Charts Section ---
                    item {
                        val distributionList = breakupData?.distribution.orEmpty()

                        // Map API data to DonutChartCard components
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
                                count = "${formatCurrency()}${it.amount.toInt()}",
                                color = try {
                                    Color(it.color.toColorInt())
                                } catch (_: Exception) {
                                    Primary
                                }
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding)
                        ) {
                            DonutChartCard(
                                title = "GST Distribution",
                                subtitle = "Visual breakdown of tax distribution",
                                centerValue = "${formatCurrency()}${kpis?.totalGst?.toInt() ?: 0}",
                                centerLabel = "TOTAL GST",
                                segments = segments,
                                legends = legends
                            )
                        }
                    }

                    item {
                        val rateComparisonList = breakupData?.rateComparison.orEmpty()
                        if (rateComparisonList.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.screenPadding)
                            ) {
                                GstRateComparisonBarChartCard(
                                    rateComparison = rateComparisonList
                                )
                            }
                        }
                    }

                    // Section 1: Breakup By Tax Type Table
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "GST Breakup by Tax Type",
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
                                .horizontalScroll(horizontalScrollState1)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = typeColumns)
                                breakupData?.breakupByType?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 160.dp) {
                                            Text(row.gstType, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 150.dp) {
                                            Text("${formatCurrency()}${row.taxableValue}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text("${formatCurrency()}${row.gstAmount}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text(row.transactionCount.toString(), fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            ReportTablePillBadge(text = row.percentageContribution, bgColor = primary_light, textColor = Primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Tax Payment Details Table
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tax Payment Details (ITC Set-off & Cash Challan Ledger)",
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
                                .horizontalScroll(horizontalScrollState2)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = paymentColumns)
                                breakupData?.taxPaymentTable?.forEach { row ->
                                    val isSettled = row.paymentStatus.equals("Settled", true) || row.paymentStatus.equals("Paid", true)
                                    val badgeText = row.paymentStatus.ifBlank { "Settled" }
                                    val badgeBg = if (isSettled) greenBg else yellowBg
                                    val badgeTextCol = if (isSettled) greentext else yellowText

                                    ReportTableRow {
                                        ReportTableCell(width = 200.dp) {
                                            Text(row.taxType, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text("${formatCurrency()}${row.totalLiability}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text("${formatCurrency()}${row.itcUtilized}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text("${formatCurrency()}${row.cashPayable}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            Text("${formatCurrency()}${row.taxPaid}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            ReportTablePillBadge(text = badgeText, bgColor = badgeBg, textColor = badgeTextCol)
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
fun GstRateComparisonBarChartCard(
    rateComparison: List<GstRateComparisonDto>,
    modifier: Modifier = Modifier
) {
    val cgstColor = Color(0xFF6366F1)
    val igstColor = Color(0xFFD97706)
    val sgstColor = Color(0xFF10B981)

    // Trigger bar height animation when data loads/changes
    var startAnimation by remember(rateComparison) { mutableStateOf(false) }
    LaunchedEffect(rateComparison) {
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "GstBarChartAnimation"
    )

    // Calculate clean 5-tick Y-axis scale (0, step, 2*step, 3*step, 4*step)
    val rawMax = remember(rateComparison) {
        rateComparison.maxOfOrNull { max(it.cgst, max(it.sgst, it.igst)) } ?: 0.0
    }
    val yAxisMax = remember(rawMax) {
        if (rawMax <= 0.0) 100
        else {
            val padded = ceil(rawMax * 1.08 / 20.0).toInt() * 20
            max(padded, 20)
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, dividerColor),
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
                    tint = cgstColor,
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
                    GstChartLegendItem(label = "CGST", color = cgstColor)
                    Spacer(Modifier.width(12.dp))
                    GstChartLegendItem(label = "IGST", color = igstColor)
                    Spacer(Modifier.width(12.dp))
                    GstChartLegendItem(label = "SGST", color = sgstColor)
                }

                // Chart Body: Y-Axis Labels + Dashed Gridlines + Animated Bars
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

                    // Plot Area (Gridlines + Bars)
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

                            // Grouped Bars per Slab
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                rateComparison.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxHeight(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        AnimatedGstBar(
                                            value = item.cgst,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = cgstColor
                                        )
                                        AnimatedGstBar(
                                            value = item.sgst,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = sgstColor
                                        )
                                        AnimatedGstBar(
                                            value = item.igst,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = igstColor
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // X-Axis Slab Labels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rateComparison.forEach { item ->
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
 fun AnimatedGstBar(
    value: Double,
    maxValue: Double,
    progress: Float,
    maxBarHeight: androidx.compose.ui.unit.Dp,
    color: Color
) {
    val ratio = if (maxValue > 0.0) (value / maxValue).toFloat().coerceIn(0f, 1f) else 0f
    // Small 4.dp rounded base stub when value is 0 (matching the reference chart), otherwise proportional height
    val targetHeight = if (value <= 0.0) 4.dp * progress else (maxBarHeight * ratio * progress).coerceAtLeast(4.dp)

    Box(
        modifier = Modifier
            .width(18.dp)
            .height(targetHeight)
            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
            .background(color)
    )
}

@Composable
 fun GstChartLegendItem(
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