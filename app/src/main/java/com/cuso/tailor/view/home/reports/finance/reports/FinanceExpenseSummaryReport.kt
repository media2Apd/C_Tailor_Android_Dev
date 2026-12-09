@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.model.finance.RevenueExpenseItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.ReportViewModel

@Composable
fun RevenueExpenseSummaryReportScreen(
    onClose: () -> Unit,
    onViewDetail: (RevenueExpenseItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.revenueExpenseSummary.collectAsState()
    val pagingState by viewModel.revenueExpensePagingState.collectAsState()
    val filteredList by viewModel.filteredRevenueExpenseList.collectAsState()
    val searchQuery by viewModel.revenueExpenseSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Account Type",
                    options = listOf(
                        FilterOption("Income", "Income"),
                        FilterOption("Expense", "Expense")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Category",
                    options = listOf(
                        FilterOption("Cost of Goods Sold", "Cost of Goods Sold"),
                        FilterOption("Indirect Expense", "Indirect Expense"),
                        FilterOption("Direct Income", "Direct Income")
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
        viewModel.loadRevenueExpenseReport()
    }

    val metrics = remember(summary) {
        val netProfit = summary?.netProfit ?: 0.0
        val isProfit = netProfit >= 0.0
        listOf(
            ReportMetricSpec(
                label = "TOTAL REVENUE",
                value = viewModel.formatCurrency(summary?.totalRevenue ?: 0.0),
                subtitle = "Total income accounts",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "TOTAL EXPENSE",
                value = viewModel.formatCurrency(summary?.totalExpense ?: 0.0),
                subtitle = "COGS & indirect expenses",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "NET PROFIT",
                value = viewModel.formatCurrency(netProfit),
                subtitle = if (isProfit) "Net surplus" else "Net deficit",
                icon = Icons.Default.AccountBalanceWallet,
                valueColor = if (isProfit) greentext else redText,
                subtitleColor = if (isProfit) greentext else redText,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "PROFIT MARGIN",
                value = summary?.profitMargin ?: "0%",
                subtitle = "Net margin percentage",
                icon = Icons.Default.Percent,
                valueColor = purpleText,
                subtitleColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Account Code" to 130.dp,
        "Account Name" to 180.dp,
        "Account Type" to 130.dp,
        "Category" to 160.dp,
        "Currency" to 100.dp,
        "Net Amount" to 140.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Revenue & Expense Summary Report",
        subtitle = "Profit & Loss account breakdown across income and expense ledgers",
        sectionTitle = "Account Ledger Summary",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onRevenueExpenseSearchQueryChange,
        searchPlaceholder = "Search by account name or code...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.accountId },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val types = updated.find { it.title == "Account Type" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val categories = updated.find { it.title == "Category" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyRevenueExpenseFilters(types, categories)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearRevenueExpenseFilters()
        },
        onLoadMore = { viewModel.loadRevenueExpenseReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Revenue & expense report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Revenue & expense report export started") },
        onClose = onClose,
        emptyMessage = "No revenue or expense account records found."
    ) { item: RevenueExpenseItemDto ->
        val isExpense = item.accountType.equals("Expense", ignoreCase = true)
        val badgeTextColor = if (isExpense) redText else greentext
        val badgeBgColor = if (isExpense) redBg else greenBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.accountCode.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 180.dp) {
                    Text(item.accountName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(
                        text = item.accountType.ifBlank { "Account" },
                        bgColor = badgeBgColor,
                        textColor = badgeTextColor
                    )
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.category.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.currency.ifBlank { "INR" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.netAmount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeTextColor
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