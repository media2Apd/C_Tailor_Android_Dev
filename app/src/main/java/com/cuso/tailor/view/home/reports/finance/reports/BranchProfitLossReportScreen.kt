package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.BranchPnlRowDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun BranchPnlSummaryReportScreen(
    onClose: () -> Unit,
    onViewPnlDetails: (String) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.pnlSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchPnlSummary(page = 1)
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL REVENUE",
                value = "${formatCurrency()}${kpis?.totalRevenue ?: 0.0}",
                subtitle = "Net realized revenue",
                icon = Icons.Default.AttachMoney,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL EXPENSES",
                value = "${formatCurrency()}${kpis?.totalExpenses ?: 0.0}",
                subtitle = "Total operational spend",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = redBg,
                iconTint = redText
            ),
            ReportMetricSpec(
                label = "GROSS PROFIT",
                value = "${formatCurrency()}${kpis?.totalRevenue ?: 0.0}",
                subtitle = "Revenue minus Cost of Sales",
                icon = Icons.Default.MonetizationOn,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "NET PROFIT / LOSS",
                value = "-${formatCurrency()}${kpis?.netProfit ?: 0.0}",
                subtitle = "Bottom line profit margin",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val tableColumns = remember {
        listOf(
            "Branch Name" to 220.dp,
            "Total Revenue (${formatCurrency()})" to 150.dp,
            "Cost of Sales (${formatCurrency()})" to 140.dp,
            "Gross Profit (${formatCurrency()})" to 140.dp,
            "Operating Expenses (${formatCurrency()})" to 160.dp,
            "Other Income (${formatCurrency()})" to 140.dp,
            "Net Profit / Loss (${formatCurrency()})" to 160.dp,
            "Action" to 130.dp
        )
    }

    val rawList = (response?.data as? List<*>) ?: emptyList<Any>()
    val rows = remember(rawList) {
        rawList.mapNotNull { it as? BranchPnlRowDto }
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
                title = "Branch-wise Profit and Loss",
                subtitle = "Visual performance breakdown of operational revenue, direct costs, and net profitability",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_PnL_Report",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_PnL_Report",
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
                            placeholder = "Search branch p&l...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Branch-wise Profit and Loss Details",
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
                                            text = "No profit & loss records available.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        val isPositive = row.netProfitLoss >= 0
                                        val pnlBadgeBg = if (isPositive) greenBg else redBg
                                        val pnlBadgeText = if (isPositive) greentext else redText
                                        val formattedValue = if (isPositive) "+${formatCurrency()}${row.netProfitLoss}" else "-${formatCurrency()}${Math.abs(row.netProfitLoss)}"

                                        ReportTableRow {
                                            ReportTableCell(width = 220.dp) {
                                                Column {
                                                    Text(row.branchName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                                    if (row.branchCode.isNotBlank()) {
                                                        Text(row.branchCode, fontSize = tokens.caption, color = mutedText)
                                                    }
                                                }
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.totalRevenue}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.costOfSales}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.grossProfit}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text("${formatCurrency()}${row.operatingExpenses}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.otherIncome}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                ReportTablePillBadge(text = formattedValue, bgColor = pnlBadgeBg, textColor = pnlBadgeText)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(
                                                    text = "View P&L Details",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Primary,
                                                    modifier = Modifier.clickable { onViewPnlDetails(row.branchId) }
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