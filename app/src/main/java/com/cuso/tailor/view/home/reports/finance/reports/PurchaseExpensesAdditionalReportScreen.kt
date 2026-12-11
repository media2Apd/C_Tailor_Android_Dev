@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.ShoppingBag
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
import com.cuso.tailor.model.finance.AdditionalPurchaseExpenseItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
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
fun PurchaseExpensesAdditionalReportScreen(
    onClose: () -> Unit,
    onViewRecord: (AdditionalPurchaseExpenseItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.additionalPurchaseExpenses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingAdditionalPurchaseExpenses.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Entry Type",
                    options = listOf(
                        FilterOption("Purchase Bill", "Purchase Bill"),
                        FilterOption("Expense", "Expense")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchAdditionalPurchaseExpensesReport(page = 1, limit = 10)
    }

    val selectedTypes = remember(filterSections) {
        filterSections.find { it.title == "Entry Type" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedTypes) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.billVoucherNum.contains(searchQuery, ignoreCase = true) ||
                    row.supplierPayeeName.contains(searchQuery, ignoreCase = true) ||
                    row.branchName.contains(searchQuery, ignoreCase = true)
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
        listOf(
            ReportMetricSpec(
                label = "TOTAL PURCHASE AMOUNT",
                value = formatAmount(kpis?.totalPurchaseAmount ?: 0.0),
                subtitle = "Vendor procurements",
                icon = Icons.Default.ShoppingBag,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL EXPENSES",
                value = formatAmount(kpis?.totalExpenses ?: 0.0),
                subtitle = "Operational expenditure",
                icon = Icons.Default.MoneyOff,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "PAID AMOUNT",
                value = formatAmount(kpis?.paidAmount ?: 0.0),
                subtitle = "Settled bills & expenses",
                icon = Icons.Default.CheckCircle,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "PENDING AMOUNT",
                value = formatAmount(kpis?.pendingAmount ?: 0.0),
                subtitle = "Vendor outstanding dues",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val columns = remember {
        listOf(
            "Bill / Voucher Num" to 150.dp,
            "Type" to 110.dp,
            "Date" to 120.dp,
            "Supplier / Payee Name" to 180.dp,
            "Branch" to 180.dp,
            "Bill Amount" to 130.dp,
            "Tax Amount" to 120.dp,
            "Total Amount" to 130.dp,
            "Paid Amount" to 130.dp,
            "Pending Amount" to 130.dp,
            "Payment Status" to 130.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Purchase & Expenses",
        subtitle = "Consolidated ledger of vendor procurements, operating expenditure, input taxes, and unpaid dues",
        sectionTitle = "Purchases & Expenses Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by number, supplier/payee, branch...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.billVoucherNum}" },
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
        val (statusBg, statusText) = when {
            item.paymentStatus.equals("Paid", ignoreCase = true) -> greenBg to greentext
            item.paymentStatus.equals("Partially Paid", ignoreCase = true) -> yellowBg to yellowText
            else -> redBg to redText
        }

        ReportTableRow {
            ReportTableCell(width = 150.dp) {
                Text(item.billVoucherNum, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 110.dp) {
                ReportTablePillBadge(text = item.type, bgColor = primary_light, textColor = Primary)
            }
            ReportTableCell(width = 120.dp) {
                Text(item.date, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 180.dp) {
                Text(item.supplierPayeeName, fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 180.dp) {
                Text(item.branchName, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.billAmount), fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 120.dp) {
                Text(formatAmount(item.taxAmount), fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.totalAmount), fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.paidAmount), fontSize = tokens.bodySmall, color = greentext)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.pendingAmount), fontSize = tokens.bodySmall, color = redText)
            }
            ReportTableCell(width = 130.dp) {
                ReportTablePillBadge(text = item.paymentStatus, bgColor = statusBg, textColor = statusText)
            }
            ReportTableActionCell(
                actions = listOf(
                    MenuAction(
                        label = "View",
                        icon = Icons.Default.Visibility,
                        onClick = { onViewRecord(item) }
                    )
                ),
                width = 80.dp
            )
        }
    }
}