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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.DonutChartCard
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel
import androidx.core.graphics.toColorInt
import com.cuso.tailor.utils.formatCurrency

@Composable
fun GstTaxSummaryReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val summaryData by viewModel.gstTaxSummaryData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstTaxSummary.collectAsStateWithLifecycle()
    val horizontalScrollState1 = rememberScrollState()
    val horizontalScrollState2 = rememberScrollState()
    LaunchedEffect(Unit) {
        viewModel.fetchGstTaxSummaryReport()
    }

    val kpis = summaryData?.kpis

    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL SALES GST",
                value = "${formatCurrency()}${kpis?.totalSalesGst ?: 0.0}",
                subtitle = "Outward tax liability",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL PURCHASE GST",
                value = "${formatCurrency()}${kpis?.totalPurchaseGst ?: 0.0}",
                subtitle = "Inward tax paid",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "ELIGIBLE ITC",
                value = "${formatCurrency()}${kpis?.eligibleItc ?: 0.0}",
                subtitle = "Input tax credit available",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "NET GST LIABILITY",
                value = "${formatCurrency()}${kpis?.netGstLiability ?: 0.0}",
                subtitle = "Final payable tax",
                icon = Icons.Default.AccountBalance,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val rateColumns = listOf(
        "GST Rate Slab" to 140.dp,
        "Sales Taxable Value" to 160.dp,
        "Sales GST Amount" to 150.dp,
        "Purchase Taxable Value" to 170.dp,
        "Purchase GST Amount" to 160.dp,
        "Net GST Difference" to 150.dp
    )

    val overallColumns = listOf(
        "Particulars" to 220.dp,
        "Taxable Value" to 140.dp,
        "IGST" to 110.dp,
        "CGST" to 110.dp,
        "SGST" to 110.dp,
        "Total GST" to 130.dp
    )

    FabScaffold(modifier = Modifier.fillMaxSize().background(Primary_background), fab = null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GST / Tax Summary Report",
                subtitle = "Consolidated summary of taxable values, GST rates, and total tax amounts across transactions.",
                onClose = onClose
            )
            HorizontalDivider(color = dividerColor)

            if (isLoading && summaryData == null) {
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

                    // GST Distribution Chart from API
                    item {
                        val distributionList = summaryData?.distribution.orEmpty()
                        val totalDistributionAmount = distributionList.sumOf { it.amount }.toFloat()

                        val segments = distributionList.map {
                            DonutSegment(
                                value = it.amount.toFloat(),
                                color = try { Color(it.color.toColorInt()) } catch(_: Exception) { Primary }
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

                        if (distributionList.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.screenPadding)
                            ) {
                                DonutChartCard(
                                    title = "GST Rate Distribution",
                                    subtitle = "Visual breakdown of tax distribution",
                                    centerValue = "${formatCurrency()}${summaryData?.rateWiseTotals?.salesGstAmount?.toInt() ?: 0}",
                                    centerLabel = "TOTAL GST",
                                    segments = segments,
                                    legends = legends
                                )
                            }
                        }
                    }

                    // GST Rate-wise Tax Comparison Bar Chart (Reused from GstTaxBreakupReportScreen)
                    item {
                        val rateComparisonList = summaryData?.rateComparison.orEmpty()
                        if (rateComparisonList.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.screenPadding)
                            ) {
                                GstRateComparisonBarChartCard(
                                    title = "GST Rate-wise Tax Comparison",
                                    showValueLabels = true,
                                    series = listOf(
                                        GstBarSeriesSpec(label = "Sales GST", color = Color(0xFF6366F1)),
                                        GstBarSeriesSpec(label = "Purchase GST", color = Color(0xFF10B981))
                                    ),
                                    groups = rateComparisonList.map {
                                        GstBarGroupData(
                                            slab = it.slab,
                                            values = listOf(it.salesGst, it.purchaseGst)
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Section 1: Rate-Wise Summary Table
                    item {
                        Text(
                            text = "Rate-Wise GST Summary Table",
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
                                .horizontalScroll(horizontalScrollState1) // Use state 1
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = rateColumns)
                                summaryData?.rateWiseSummaryTable?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 140.dp) {
                                            Text(row.gstRate, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 160.dp) {
                                            Text("${formatCurrency()}${row.salesTaxableValue}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 150.dp) {
                                            Text("${formatCurrency()}${row.salesGstAmount}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 170.dp) {
                                            Text("${formatCurrency()}${row.purchaseTaxableValue}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 160.dp) {
                                            Text("${formatCurrency()}${row.purchaseGstAmount}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 150.dp) {
                                            Text("${formatCurrency()}${row.netGstDifference}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (row.netGstDifference >= 0) greentext else redText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Overall Audit Summary Table
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Overall Audit Summary Register",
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
                                .horizontalScroll(horizontalScrollState2) // Use state 2
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = overallColumns)
                                summaryData?.overallSummaryTable?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 220.dp) {
                                            Text(row.particulars, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text(row.taxableValue?.let { "${formatCurrency()}$it" } ?: "—", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 110.dp) {
                                            Text("${formatCurrency()}${row.igst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 110.dp) {
                                            Text("${formatCurrency()}${row.cgst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 110.dp) {
                                            Text("${formatCurrency()}${row.sgst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text("${formatCurrency()}${row.totalGst}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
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

private data class GstBarSeriesSpec(
    val label: String,
    val color: Color
)

private data class GstBarGroupData(
    val slab: String,
    val values: List<Double>
)

@Composable
private fun GstRateComparisonBarChartCard(
    series: List<GstBarSeriesSpec>,
    groups: List<GstBarGroupData>,
    modifier: Modifier = Modifier,
    title: String = "GST Rate-wise Tax Comparison",
    showValueLabels: Boolean = false
) {
    val currency = formatCurrency()

    var startAnimation by remember(groups) { mutableStateOf(false) }
    LaunchedEffect(groups) {
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "TaxSummaryBarChartAnimation"
    )

    val rawMax = remember(groups) {
        groups.flatMap { it.values }.maxOrNull() ?: 0.0
    }
    val yAxisMax = remember(rawMax) {
        if (rawMax <= 0.0) 100
        else {
            val rawStep = (rawMax * 1.08) / 4.0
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                    tint = Color(0xFF6366F1),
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    series.forEachIndexed { index, spec ->
                        if (index > 0) Spacer(Modifier.width(12.dp))
                        TaxSummaryBarLegendItem(label = spec.label, color = spec.color)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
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

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                groups.forEach { group ->
                                    Row(
                                        modifier = Modifier.fillMaxHeight(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        series.forEachIndexed { idx, spec ->
                                            val value = group.values.getOrElse(idx) { 0.0 }
                                            TaxSummaryAnimatedBar(
                                                value = value,
                                                maxValue = yAxisMax.toDouble(),
                                                progress = animProgress,
                                                maxBarHeight = chartHeight,
                                                color = spec.color,
                                                currency = currency,
                                                showValueLabel = showValueLabels
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            groups.forEach { group ->
                                Text(
                                    text = group.slab,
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
private fun TaxSummaryAnimatedBar(
    value: Double,
    maxValue: Double,
    progress: Float,
    maxBarHeight: Dp,
    color: Color,
    currency: String,
    showValueLabel: Boolean
) {
    val ratio = if (maxValue > 0.0) (value / maxValue).toFloat().coerceIn(0f, 1f) else 0f
    val availableHeight = if (showValueLabel) maxBarHeight - 18.dp else maxBarHeight
    val targetHeight = if (value <= 0.0) {
        4.dp * progress
    } else {
        (availableHeight * ratio * progress).coerceAtLeast(4.dp)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (showValueLabel && value > 0.0) {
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
                .width(18.dp)
                .height(targetHeight)
                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                .background(color)
        )
    }
}

@Composable
private fun TaxSummaryBarLegendItem(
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