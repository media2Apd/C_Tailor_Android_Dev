package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(viewMode) {
        viewModel.fetchPerformanceComparison(viewMode = viewMode, page = 1)
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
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
                value = "-${formatCurrency()}${kpis?.netProfit ?: 0.0}",
                subtitle = "Bottom line profit",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "AVERAGE GROWTH %",
                value = "+100%",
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

    val rawList = (response?.data as? List<*>) ?: emptyList<Any>()
    val rows = remember(rawList) {
        rawList.mapNotNull { it as? PerformanceComparisonRowDto }
    }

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
                                        val isPositive = row.netProfitLoss >= 0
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
                                                    text = "$pnlPrefix${Math.abs(row.netProfitLoss)}",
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