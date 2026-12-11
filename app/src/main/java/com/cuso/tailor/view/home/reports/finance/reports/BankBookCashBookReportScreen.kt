package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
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
import com.cuso.tailor.model.finance.BankCashBookItemDto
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
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlin.math.abs

@Composable
fun BankBookCashBookReportScreen(
    onClose: () -> Unit,
    onViewTransaction: (BankCashBookItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.bankCashBookReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingBankCashBook.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Transaction Type",
                    options = listOf(
                        FilterOption("Payment", "Payment"),
                        FilterOption("Receipt", "Receipt")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchBankCashBookReport(page = 1, limit = 10)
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
                    row.voucherNumber.contains(searchQuery, ignoreCase = true) ||
                    row.referenceNumber.contains(searchQuery, ignoreCase = true) ||
                    row.bankName.contains(searchQuery, ignoreCase = true) ||
                    row.transactionDescription.contains(searchQuery, ignoreCase = true)
            val matchesType = selectedTypes.isEmpty() || row.type.lowercase() in selectedTypes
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
        val closing = kpis?.closingBalance ?: 0.0
        listOf(
            ReportMetricSpec(
                label = "OPENING BALANCE",
                value = formatAmount(kpis?.openingBalance ?: 0.0),
                subtitle = "Balance prior to period",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL RECEIPTS",
                value = formatAmount(kpis?.totalReceipts ?: 0.0),
                subtitle = "Deposits & Cash Inflow",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "TOTAL PAYMENTS",
                value = formatAmount(kpis?.totalPayments ?: 0.0),
                subtitle = "Withdrawals & Outflow",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "CLOSING BALANCE",
                value = formatAmount(closing),
                subtitle = "Net available liquidity",
                icon = Icons.Default.AccountBalance,
                iconBgColor = if (closing < 0.0) redBg else greenBg,
                iconTint = if (closing < 0.0) redText else greentext,
                valueColor = if (closing < 0.0) redText else greentext
            )
        )
    }

    val columns = remember {
        listOf(
            "Date" to 120.dp,
            "Voucher Number" to 140.dp,
            "Bank Name" to 160.dp,
            "Transaction Description" to 220.dp,
            "Type" to 110.dp,
            "Deposit Amt (${formatCurrency()})" to 130.dp,
            "Withdrawal Amt (${formatCurrency()})" to 140.dp,
            "Running Balance (${formatCurrency()})" to 150.dp,
            "Reference Number" to 150.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Bank Book & Cash Book",
        subtitle = "Consolidated chronology of cash drawer receipts, bank deposits, withdrawals, transfers, and real-time running balances",
        sectionTitle = "Bank Book & Cash Book",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search voucher, reference, bank...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.voucherNumber}" },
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
        emptyMessage = "No data available",
        tableColumns = columns
    ) { item ->
        val isReceipt = item.type.equals("Receipt", ignoreCase = true)

        ReportTableRow {
            ReportTableCell(width = 120.dp) {
                Text(item.date, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 140.dp) {
                Text(item.voucherNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 160.dp) {
                Text(item.bankName, fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 220.dp) {
                Text(item.transactionDescription, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 110.dp) {
                ReportTablePillBadge(
                    text = item.type,
                    bgColor = if (isReceipt) greenBg else redBg,
                    textColor = if (isReceipt) greentext else redText
                )
            }
            ReportTableCell(width = 130.dp) {
                Text(
                    text = if (item.depositAmt > 0.0) formatAmount(item.depositAmt) else "—",
                    fontSize = tokens.bodySmall,
                    color = if (item.depositAmt > 0.0) greentext else mutedText
                )
            }
            ReportTableCell(width = 140.dp) {
                Text(
                    text = if (item.withdrawalAmt > 0.0) formatAmount(item.withdrawalAmt) else "—",
                    fontSize = tokens.bodySmall,
                    color = if (item.withdrawalAmt > 0.0) redText else mutedText
                )
            }
            ReportTableCell(width = 150.dp) {
                Text(
                    text = formatAmount(item.runningBalance),
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.runningBalance < 0.0) redText else greentext
                )
            }
            ReportTableCell(width = 150.dp) {
                Text(item.referenceNumber.ifBlank { "—" }, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableActionCell(
                actions = listOf(
                    MenuAction(
                        label = "View Transaction",
                        icon = Icons.Default.Visibility,
                        onClick = { onViewTransaction(item) }
                    )
                ),
                width = 80.dp
            )
        }
    }
}