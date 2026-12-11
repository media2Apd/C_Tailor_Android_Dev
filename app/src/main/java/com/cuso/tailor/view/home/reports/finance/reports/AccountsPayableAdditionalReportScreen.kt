@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassBottom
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
import com.cuso.tailor.model.finance.AdditionalAccountsPayableItemDto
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
fun AccountsPayableAdditionalReportScreen(
    onClose: () -> Unit,
    onViewBill: (AdditionalAccountsPayableItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.additionalAccountsPayable.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingAdditionalAccountsPayable.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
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
        viewModel.fetchAdditionalAccountsPayableReport(page = 1, limit = 10)
    }

    val selectedStatuses = remember(filterSections) {
        filterSections.find { it.title == "Status" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedStatuses) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.supplierName.contains(searchQuery, ignoreCase = true) ||
                    row.billNumber.contains(searchQuery, ignoreCase = true) ||
                    row.branchName.contains(searchQuery, ignoreCase = true)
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
        val buckets = kpis?.buckets
        listOf(
            ReportMetricSpec(
                label = "TOTAL PAYABLE",
                value = formatAmount(kpis?.totalPayable ?: 0.0),
                subtitle = "Total supplier billings",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL PAID",
                value = formatAmount(kpis?.totalPaid ?: 0.0),
                subtitle = "Total settled payouts",
                icon = Icons.Default.CheckCircle,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "OVERDUE AMOUNT",
                value = formatAmount(kpis?.overdueAmount ?: 0.0),
                subtitle = "Past bill due date",
                icon = Icons.Default.ErrorOutline,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "OVERDUE PAYMENTS",
                value = "${kpis?.overduePayments ?: 0}",
                subtitle = "Bills requiring payment",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = redBg,
                iconTint = redText
            ),
            ReportMetricSpec(
                label = "NOT DUE",
                value = formatAmount(buckets?.notDue?.amount ?: 0.0),
                subtitle = "Within credit period",
                icon = Icons.Default.Schedule,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "0-30 DAYS",
                value = formatAmount(buckets?.days0To30?.amount ?: 0.0),
                subtitle = "0-30 days overdue",
                icon = Icons.Default.Schedule,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "31-60 DAYS",
                value = formatAmount(buckets?.days31To60?.amount ?: 0.0),
                subtitle = "31-60 days overdue",
                icon = Icons.Default.Schedule,
                iconBgColor = yellowBg,
                iconTint = yellowText,
                valueColor = yellowText
            ),
            ReportMetricSpec(
                label = "61-90 DAYS",
                value = formatAmount(buckets?.days61To90?.amount ?: 0.0),
                subtitle = "61-90 days overdue",
                icon = Icons.Default.Schedule,
                iconBgColor = yellowBg,
                iconTint = yellowText,
                valueColor = yellowText
            ),
            ReportMetricSpec(
                label = "ABOVE 90 DAYS",
                value = formatAmount(buckets?.daysAbove90?.amount ?: 0.0),
                subtitle = "90+ days overdue",
                icon = Icons.Default.Schedule,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val columns = remember {
        listOf(
            "Supplier Name" to 160.dp,
            "Bill Number" to 140.dp,
            "Bill Date" to 120.dp,
            "Due Date" to 120.dp,
            "Branch" to 180.dp,
            "Bill Amount (${formatCurrency()})" to 130.dp,
            "Paid Amt (${formatCurrency()})" to 120.dp,
            "Outstanding Amt (${formatCurrency()})" to 150.dp,
            "Overdue Days" to 110.dp,
            "Status" to 120.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Accounts Payable",
        subtitle = "Supplier-wise open bills, pending payment commitments, and aging bucket analysis",
        sectionTitle = "Supplier Payables",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search supplier, bill number, branch...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.billNumber}" },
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
        val isPaid = item.status.equals("Paid", ignoreCase = true)

        ReportTableRow {
            ReportTableCell(width = 160.dp) {
                Text(item.supplierName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 140.dp) {
                Text(item.billNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 120.dp) {
                Text(item.billDate, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 120.dp) {
                Text(item.dueDate, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 180.dp) {
                Text(item.branchName, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.billAmt), fontSize = tokens.bodySmall, color = TextPrimary)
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
            ReportTableCell(width = 120.dp) {
                ReportTablePillBadge(
                    text = item.status,
                    bgColor = if (isPaid) greenBg else redBg,
                    textColor = if (isPaid) greentext else redText
                )
            }
            ReportTableActionCell(
                actions = listOf(
                    MenuAction(
                        label = "View",
                        icon = Icons.Default.Visibility,
                        onClick = { onViewBill(item) }
                    )
                ),
                width = 80.dp
            )
        }
    }
}