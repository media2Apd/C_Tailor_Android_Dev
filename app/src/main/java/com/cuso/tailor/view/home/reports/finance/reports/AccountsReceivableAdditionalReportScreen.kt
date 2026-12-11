@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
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
import com.cuso.tailor.model.finance.AdditionalAccountsReceivableItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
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
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlin.math.abs

@Composable
fun AccountsReceivableAdditionalReportScreen(
    onClose: () -> Unit,
    onViewInvoice: (AdditionalAccountsReceivableItemDto) -> Unit = {},
    onRecordPayment: (AdditionalAccountsReceivableItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.additionalAccountsReceivable.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingAdditionalAccountsReceivable.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Payment Status",
                    options = listOf(
                        FilterOption("Paid", "Paid"),
                        FilterOption("Overdue", "Overdue"),
                        FilterOption("Pending", "Pending")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchAdditionalAccountsReceivableReport(page = 1, limit = 10)
    }

    val selectedStatuses = remember(filterSections) {
        filterSections.find { it.title == "Payment Status" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedStatuses) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.customerName.contains(searchQuery, ignoreCase = true) ||
                    row.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                    row.branchName.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatuses.isEmpty() || row.paymentStatus.lowercase() in selectedStatuses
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
        val buckets = kpis?.buckets
        listOf(
            ReportMetricSpec(
                label = "TOTAL RECEIVABLE",
                value = formatAmount(kpis?.totalReceivable ?: 0.0),
                subtitle = "Total invoiced value",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL OUTSTANDING",
                value = formatAmount(kpis?.totalOutstanding ?: 0.0),
                subtitle = "Total open receivables",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "OVERDUE AMOUNT",
                value = formatAmount(kpis?.overdueAmount ?: 0.0),
                subtitle = "Past invoice due date",
                icon = Icons.Default.ErrorOutline,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "CUSTOMERS WITH PENDING",
                value = "${kpis?.customersWithPending ?: 0}",
                subtitle = "Buyers with open balances",
                icon = Icons.Default.Group,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "0-30 DAYS",
                value = formatAmount(buckets?.days0To30?.amount ?: 0.0),
                subtitle = "${buckets?.days0To30?.count ?: 0} invoices",
                icon = Icons.Default.Schedule,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "31-60 DAYS",
                value = formatAmount(buckets?.days31To60?.amount ?: 0.0),
                subtitle = "${buckets?.days31To60?.count ?: 0} invoices",
                icon = Icons.Default.Schedule,
                iconBgColor = yellowBg,
                iconTint = yellowText,
                valueColor = yellowText
            ),
            ReportMetricSpec(
                label = "61-90 DAYS",
                value = formatAmount(buckets?.days61To90?.amount ?: 0.0),
                subtitle = "${buckets?.days61To90?.count ?: 0} invoices",
                icon = Icons.Default.Schedule,
                iconBgColor = yellowBg,
                iconTint = yellowText,
                valueColor = yellowText
            ),
            ReportMetricSpec(
                label = "ABOVE 90 DAYS",
                value = formatAmount(buckets?.daysAbove90?.amount ?: 0.0),
                subtitle = "${buckets?.daysAbove90?.count ?: 0} invoices",
                icon = Icons.Default.Schedule,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val columns = remember {
        listOf(
            "Customer Name" to 150.dp,
            "Invoice Number" to 140.dp,
            "Invoice Date" to 120.dp,
            "Due Date" to 120.dp,
            "Branch" to 210.dp,
            "Invoice Amt (${formatCurrency()})" to 130.dp,
            "Paid Amt (${formatCurrency()})" to 120.dp,
            "Outstanding Amt (${formatCurrency()})" to 150.dp,
            "Overdue Days" to 110.dp,
            "Ageing Category" to 130.dp,
            "Payment Status" to 120.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Accounts Receivable",
        subtitle = "Customer-wise open invoices, overdue balances, and dynamic ageing category analysis",
        sectionTitle = "Customer Receivables",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search customer, invoice, branch...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.invoiceNumber}" },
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
        val isPaid = item.paymentStatus.equals("Paid", ignoreCase = true)
        val actions = buildList {
            add(
                MenuAction(
                    label = "View",
                    icon = Icons.Default.Visibility,
                    onClick = { onViewInvoice(item) }
                )
            )
            if (item.outstandingAmt > 0.0) {
                add(
                    MenuAction(
                        label = "Record Payment",
                        icon = Icons.Default.Payments,
                        onClick = { onRecordPayment(item) }
                    )
                )
            }
        }

        ReportTableRow {
            ReportTableCell(width = 150.dp) {
                Text(item.customerName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 140.dp) {
                Text(item.invoiceNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 120.dp) {
                Text(item.invoiceDate, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 120.dp) {
                Text(item.dueDate, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 210.dp) {
                Text(item.branchName, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.invoiceAmt), fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 120.dp) {
                Text(formatAmount(item.paidAmt), fontSize = tokens.bodySmall, color = greentext)
            }
            ReportTableCell(width = 150.dp) {
                Text(
                    text = formatAmount(item.outstandingAmt),
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.outstandingAmt > 0.0) redText else mutedText
                )
            }
            ReportTableCell(width = 110.dp) {
                Text("${item.overdueDays}", fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(item.ageingCategory, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 120.dp) {
                ReportTablePillBadge(
                    text = item.paymentStatus,
                    bgColor = if (isPaid) greenBg else redBg,
                    textColor = if (isPaid) greentext else redText
                )
            }
            ReportTableActionCell(actions = actions, width = 80.dp)
        }
    }
}