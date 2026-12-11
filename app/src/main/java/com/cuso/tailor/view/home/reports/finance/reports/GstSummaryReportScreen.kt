@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.GstRateBreakdownItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.activity_purple_bg
import com.cuso.tailor.ui.theme.blueText
import com.cuso.tailor.ui.theme.dividerColor
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.DonutChartCard
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.ReportViewModel

@Composable
fun GstSummaryReportScreen(
    onClose: () -> Unit,
    onViewDetail: (GstRateBreakdownItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val gstData by viewModel.gstSummaryData.collectAsState()
    val isLoading by viewModel.isLoadingGstSummary.collectAsState()
    val filteredList by viewModel.filteredGstRateBreakdownList.collectAsState()
    val searchQuery by viewModel.gstRateSearchQuery.collectAsState()

    val pagingState = remember(filteredList, isLoading) {
        PagingUiState(
            items = filteredList,
            isInitialLoading = isLoading,
            isLoadingMore = false,
            canLoadMore = false
        )
    }

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Tax Type",
                    options = listOf(
                        FilterOption("CGST", "CGST"),
                        FilterOption("SGST", "SGST"),
                        FilterOption("IGST", "IGST")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadGstSummaryReport()
    }

    val summary = gstData?.summary
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL OUTPUT TAX",
                value = viewModel.formatCurrency(summary?.totalOutputTax ?: 0.0),
                subtitle = "Collected on sales & returns",
                icon = Icons.Default.NorthEast,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "INPUT TAX CREDIT (ITC)",
                value = viewModel.formatCurrency(summary?.totalInputTaxCredit ?: 0.0),
                subtitle = "Eligible purchase & expense tax",
                icon = Icons.Default.SouthWest,
                valueColor = blueText,
                iconTint = blueText,
                iconBgColor = activity_purple_bg
            ),
            ReportMetricSpec(
                label = "NET TAX PAYABLE",
                value = viewModel.formatCurrency(summary?.netTaxPayable ?: 0.0),
                subtitle = "Payable to tax authority",
                icon = Icons.Default.Balance,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ITC CARRY FORWARD",
                value = viewModel.formatCurrency(summary?.itcCarryForward ?: 0.0),
                subtitle = "Excess tax credit balance",
                icon = Icons.Default.Description,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val periodSubtitle = gstData?.period?.let { period ->
        if (period.from.isNotBlank() && period.to.isNotBlank()) "${period.from} - ${period.to}" else null
    }

    val columns = listOf(
        "Tax Name / Type" to 160.dp,
        "Rate (%)" to 100.dp,
        "Outward Taxable" to 140.dp,
        "Output Tax" to 130.dp,
        "Inward Taxable" to 140.dp,
        "Input Tax (ITC)" to 130.dp,
        "Net Tax Payable" to 140.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "GST / Tax Summary Report",
        subtitle = periodSubtitle,
        sectionTitle = "Rate-Wise Tax Breakdown (GSTR-3B Register)",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onGstRateSearchQueryChange,
        searchPlaceholder = "Search by tax type or rate...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { "${it.taxName}_${it.ratePercent}" },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val taxTypes = updated.find { it.title == "Tax Type" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyGstTaxTypeFilters(taxTypes)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearGstFilters()
        },
        onLoadMore = {},
        onShareClick = { DynamicIslandManager.showSuccess("GST summary report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("GST summary report export started") },
        onClose = onClose,
        emptyMessage = "No rate-wise GST tax breakdown records found."
    ) { item: GstRateBreakdownItemDto ->
        val displayTitle = item.taxName.ifBlank {
            "${item.taxType.ifBlank { "GST" }} ${item.ratePercent}%"
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                val rateBreakdown = gstData?.rateBreakdown.orEmpty()
                val chartColors = listOf(
                    Color(0xFF6366F1),
                    Color(0xFF10B981),
                    Color(0xFFD97706),
                    Color(0xFF3B82F6),
                    Color(0xFFEC4899)
                )
                val distributionItems = rateBreakdown.filter { (it.outputTax + it.inputTax) > 0.0 }

                if (rateBreakdown.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .width(screenWidth)
                            .padding(horizontal = tokens.screenPadding)
                            .padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (distributionItems.isNotEmpty()) {
                            val segments = distributionItems.mapIndexed { index, row ->
                                DonutSegment(
                                    value = (row.outputTax + row.inputTax).toFloat(),
                                    color = chartColors[index % chartColors.size]
                                )
                            }
                            val legends = distributionItems.mapIndexed { index, row ->
                                val label = row.taxName.ifBlank {
                                    "${row.taxType.ifBlank { "GST" }} ${row.ratePercent}%"
                                }
                                LegendItemData(
                                    label = label,
                                    count = viewModel.formatCurrency(row.outputTax + row.inputTax),
                                    color = chartColors[index % chartColors.size]
                                )
                            }
                            DonutChartCard(
                                title = "GST Rate Distribution",
                                subtitle = "Visual breakdown of tax distribution",
                                centerValue = viewModel.formatCurrency(summary?.totalOutputTax ?: 0.0),
                                centerLabel = "TOTAL GST",
                                segments = segments,
                                legends = legends
                            )
                        }

                        GstSummaryRateComparisonBarChartCard(
                            rateBreakdown = rateBreakdown,
                            formatAmount = viewModel::formatCurrency
                        )
                    }
                }

                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 160.dp) {
                    Text(displayTitle, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 100.dp) {
                    Text("${item.ratePercent}%", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.outputTaxable), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.outputTax), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.inputTaxable), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.inputTax), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.netTax),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { onViewDetail(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

@Composable
private fun GstSummaryRateComparisonBarChartCard(
    rateBreakdown: List<GstRateBreakdownItemDto>,
    formatAmount: (Double) -> String,
    modifier: Modifier = Modifier
) {
    val outputColor = Color(0xFF6366F1)
    val inputColor = Color(0xFF10B981)

    var startAnimation by remember(rateBreakdown) { mutableStateOf(false) }
    LaunchedEffect(rateBreakdown) {
        startAnimation = true
    }
    val animProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "GstSummaryBarChartAnimation"
    )

    val rawMax = remember(rateBreakdown) {
        rateBreakdown.maxOfOrNull { max(it.outputTax, it.inputTax) } ?: 0.0
    }
    val yAxisMax = remember(rawMax) {
        if (rawMax <= 0.0) 100
        else {
            val rawStep = (rawMax * 1.1) / 4.0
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
                    tint = outputColor,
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GstSummaryBarLegendItem(label = "Output Tax", color = outputColor)
                    Spacer(Modifier.width(12.dp))
                    GstSummaryBarLegendItem(label = "Input Tax (ITC)", color = inputColor)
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

                    val useScroll = rateBreakdown.size > 4
                    val scrollModifier = if (useScroll) {
                        Modifier.weight(1f).horizontalScroll(rememberScrollState())
                    } else {
                        Modifier.weight(1f)
                    }

                    Column(modifier = scrollModifier) {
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
                                horizontalArrangement = if (useScroll) Arrangement.spacedBy(24.dp) else Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                rateBreakdown.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxHeight(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        GstSummaryAnimatedBar(
                                            value = item.outputTax,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = outputColor,
                                            formatAmount = formatAmount
                                        )
                                        GstSummaryAnimatedBar(
                                            value = item.inputTax,
                                            maxValue = yAxisMax.toDouble(),
                                            progress = animProgress,
                                            maxBarHeight = chartHeight,
                                            color = inputColor,
                                            formatAmount = formatAmount
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (useScroll) Arrangement.spacedBy(24.dp) else Arrangement.SpaceEvenly
                        ) {
                            rateBreakdown.forEach { item ->
                                val label = item.taxName.ifBlank {
                                    "${item.taxType.ifBlank { "GST" }} ${item.ratePercent}%"
                                }
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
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
private fun GstSummaryAnimatedBar(
    value: Double,
    maxValue: Double,
    progress: Float,
    maxBarHeight: Dp,
    color: Color,
    formatAmount: (Double) -> String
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
            Text(
                text = formatAmount(value),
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
private fun GstSummaryBarLegendItem(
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