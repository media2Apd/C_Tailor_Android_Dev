@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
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
import com.cuso.tailor.model.finance.CashCollectionItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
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
fun CashCollectionReportScreen(
    onClose: () -> Unit,
    onViewReceipt: (CashCollectionItemDto) -> Unit = {},
    onPrintReceipt: (CashCollectionItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.cashCollectionReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingCashCollection.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Deposit Status",
                    options = listOf(
                        FilterOption("Pending Deposit", "Pending Deposit"),
                        FilterOption("Deposited", "Deposited")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchCashCollectionReport(page = 1, limit = 10)
    }

    val selectedStatuses = remember(filterSections) {
        filterSections.find { it.title == "Deposit Status" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedStatuses) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.receiptNum.contains(searchQuery, ignoreCase = true) ||
                    row.customerName.contains(searchQuery, ignoreCase = true) ||
                    row.collectedBy.contains(searchQuery, ignoreCase = true) ||
                    row.invoiceNumber.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatuses.isEmpty() || row.status.lowercase() in selectedStatuses
            matchesSearch && matchesStatus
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
                label = "TOTAL CASH COLLECTION",
                value = formatAmount(kpis?.totalCashCollection ?: 0.0),
                subtitle = "Total physical cash intake",
                icon = Icons.Default.Payments,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "TOTAL COLLECTION TRANSACTIONS",
                value = "${kpis?.totalTransactions ?: 0}",
                subtitle = "Cash receipts generated",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL CUSTOMERS",
                value = "${kpis?.totalCustomers ?: 0}",
                subtitle = "Unique cash buyers",
                icon = Icons.Default.Group,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "PENDING CASH DEPOSITS",
                value = formatAmount(kpis?.pendingCashDeposits ?: 0.0),
                subtitle = "Cash awaiting bank transfer",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = yellowBg,
                iconTint = yellowText,
                valueColor = yellowText
            )
        )
    }

    val columns = remember {
        listOf(
            "Collection Date" to 130.dp,
            "Receipt Num" to 150.dp,
            "Branch Name" to 210.dp,
            "Customer Name" to 160.dp,
            "Invoice Number" to 140.dp,
            "Collected By" to 140.dp,
            "Invoice Amount (${formatCurrency()})" to 140.dp,
            "Previous Paid Amt (${formatCurrency()})" to 150.dp,
            "Cash Received (${formatCurrency()})" to 140.dp,
            "Balance Amt (${formatCurrency()})" to 130.dp,
            "Status" to 140.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Cash Collection Report",
        subtitle = "Chronological audit of point-of-sale cash takings, counter cashier collections, and bank deposit statuses",
        sectionTitle = "Cash Collection Details",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by receipt, customer, cashier, invoice...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.receiptNum}" },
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
        emptyMessage = "No cash collection records found."
    ) { item ->
        val isDeposited = item.status.equals("Deposited", ignoreCase = true)

        Column {
            if (filteredRows.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.collectionDate, fontSize = tokens.bodySmall, color = TextSecondary)
                }
                ReportTableCell(width = 150.dp) {
                    Text(item.receiptNum, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                }
                ReportTableCell(width = 210.dp) {
                    Text(item.branchName, fontSize = tokens.bodySmall, color = TextPrimary)
                }
                ReportTableCell(width = 160.dp) {
                    Text(item.customerName, fontSize = tokens.bodySmall, color = TextPrimary)
                }
                ReportTableCell(width = 140.dp) {
                    Text(item.invoiceNumber, fontSize = tokens.bodySmall, color = TextSecondary)
                }
                ReportTableCell(width = 140.dp) {
                    Text(item.collectedBy, fontSize = tokens.bodySmall, color = TextSecondary)
                }
                ReportTableCell(width = 140.dp) {
                    Text(formatAmount(item.invoiceAmount), fontSize = tokens.bodySmall, color = TextSecondary)
                }
                ReportTableCell(width = 150.dp) {
                    Text(formatAmount(item.previousPaidAmt), fontSize = tokens.bodySmall, color = TextSecondary)
                }
                ReportTableCell(width = 140.dp) {
                    Text(
                        text = formatAmount(item.cashReceived),
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = greentext
                    )
                }
                ReportTableCell(width = 130.dp) {
                    Text(formatAmount(item.balanceAmt), fontSize = tokens.bodySmall, color = TextSecondary)
                }
                ReportTableCell(width = 140.dp) {
                    ReportTablePillBadge(
                        text = item.status,
                        bgColor = if (isDeposited) greenBg else yellowBg,
                        textColor = if (isDeposited) greentext else yellowText
                    )
                }
                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Receipt",
                            icon = Icons.Default.Visibility,
                            onClick = { onViewReceipt(item) }
                        ),
                        MenuAction(
                            label = "Print",
                            icon = Icons.Default.Print,
                            onClick = { onPrintReceipt(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}