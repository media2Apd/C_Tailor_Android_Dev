@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.AdditionalPettyCashItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlin.math.abs

@Composable
fun PettyCashAdditionalReportScreen(
    onClose: () -> Unit,
    onViewEntry: (AdditionalPettyCashItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.additionalPettyCash.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingAdditionalPettyCash.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Transaction Type",
                    options = listOf(
                        FilterOption("Cash Received", "Cash Received"),
                        FilterOption("Expense", "Expense")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchAdditionalPettyCashReport(page = 1, limit = 10)
    }

    val selectedTypes = remember(filterSections) {
        filterSections.find { it.title == "Transaction Type" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedTypes) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.entryId.contains(searchQuery, ignoreCase = true) ||
                    row.description.contains(searchQuery, ignoreCase = true) ||
                    row.cashierName.contains(searchQuery, ignoreCase = true) ||
                    row.expenseCategory.contains(searchQuery, ignoreCase = true)
            val matchesType = selectedTypes.isEmpty() || row.transactionType.lowercase() in selectedTypes
            matchesSearch && matchesType
        }
    }

    val pagingState = remember(filteredRows, isLoading) {
        PagingUiState(
            items = filteredRows,
            isInitialLoading = isLoading,
            isLoadingMore = false,
            canLoadMore = false
        )
    }

    val formatAmount: (Double) -> String = remember {
        { amount ->
            val absVal = abs(amount)
            val num = if (absVal % 1.0 == 0.0) absVal.toLong().toString() else "%.2f".format(absVal)
            if (amount < 0.0) "-${formatCurrency()}$num" else "${formatCurrency()}$num"
        }
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "OPENING CASH BALANCE",
                value = formatAmount(kpis?.openingCashBalance ?: 0.0),
                subtitle = "Float at period start",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL CASH RECEIVED",
                value = formatAmount(kpis?.totalCashReceived ?: 0.0),
                subtitle = "Imprest top-ups from bank",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "TOTAL CASH EXPENSES",
                value = formatAmount(kpis?.totalCashExpenses ?: 0.0),
                subtitle = "Daily out-of-pocket costs",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "CLOSING CASH BALANCE",
                value = formatAmount(kpis?.closingCashBalance ?: 0.0),
                subtitle = "Available float on hand",
                icon = Icons.Default.Payments,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            )
        )
    }

    val columns = remember {
        listOf(
            "Date" to 120.dp,
            "ID" to 130.dp,
            "Branch" to 180.dp,
            "Cashier Name" to 140.dp,
            "Transaction Type" to 140.dp,
            "Expense Category" to 150.dp,
            "Description" to 200.dp,
            "Cash Received (${formatCurrency()})" to 140.dp,
            "Cash Paid (${formatCurrency()})" to 130.dp,
            "Closing Balance (${formatCurrency()})" to 150.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Petty Cash Management",
        subtitle = "Tracking branch imprest cash float, bank replenishments, daily out-of-pocket expenses, and running float balances",
        sectionTitle = "Petty Cash Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by ID, description, cashier, category...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.entryId}" },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { filterSections = it },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
        },
        onLoadMore = {},
        onClose = onClose,
        tableColumns = columns,
        emptyMessage = "No data available"
    ) { item ->
        val isCashIn = item.cashReceived > 0.0

        ReportTableRow {
            ReportTableCell(width = 120.dp) {
                Text(item.date, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(item.entryId, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 180.dp) {
                Text(item.branchName, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 140.dp) {
                Text(item.cashierName, fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 140.dp) {
                ReportTablePillBadge(
                    text = item.transactionType,
                    bgColor = if (isCashIn) greenBg else redBg,
                    textColor = if (isCashIn) greentext else redText
                )
            }
            ReportTableCell(width = 150.dp) {
                Text(item.expenseCategory, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 200.dp) {
                Text(item.description, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 140.dp) {
                Text(
                    text = if (item.cashReceived > 0.0) formatAmount(item.cashReceived) else "—",
                    fontSize = tokens.bodySmall,
                    color = if (item.cashReceived > 0.0) greentext else mutedText
                )
            }
            ReportTableCell(width = 130.dp) {
                Text(
                    text = if (item.cashPaid > 0.0) formatAmount(item.cashPaid) else "—",
                    fontSize = tokens.bodySmall,
                    color = if (item.cashPaid > 0.0) redText else mutedText
                )
            }
            ReportTableCell(width = 150.dp) {
                Text(formatAmount(item.closingBalance), fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
            ReportTableActionCell(
                actions = listOf(
                    MenuAction(
                        label = "View",
                        icon = Icons.Default.Visibility,
                        onClick = { onViewEntry(item) }
                    )
                ),
                width = 80.dp
            )
        }
    }
}