@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Percent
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
import com.cuso.tailor.model.finance.AdditionalSalesCollectionItemDto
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
fun SalesCollectionAdditionalReportScreen(
    onClose: () -> Unit,
    onViewInvoice: (AdditionalSalesCollectionItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.additionalSalesCollection.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingAdditionalSalesCollection.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Collected", "Collected"),
                        FilterOption("Partially Paid", "Partially Paid"),
                        FilterOption("Pending", "Pending")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Payment Mode",
                    options = listOf(
                        FilterOption("Cash", "Cash"),
                        FilterOption("UPI", "UPI"),
                        FilterOption("Card", "Card"),
                        FilterOption("Bank Transfer", "Bank Transfer")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchAdditionalSalesCollectionReport(page = 1, limit = 10)
    }

    val selectedStatuses = remember(filterSections) {
        filterSections.find { it.title == "Status" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val selectedModes = remember(filterSections) {
        filterSections.find { it.title == "Payment Mode" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedStatuses, selectedModes) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                    row.customerName.contains(searchQuery, ignoreCase = true) ||
                    row.branchName.contains(searchQuery, ignoreCase = true) ||
                    row.paymentMode.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatuses.isEmpty() || row.status.lowercase() in selectedStatuses
            val matchesMode = selectedModes.isEmpty() || row.paymentMode.lowercase() in selectedModes
            matchesSearch && matchesStatus && matchesMode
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
                label = "TOTAL SALES",
                value = formatAmount(kpis?.totalSales ?: 0.0),
                subtitle = "Gross sales volume",
                icon = Icons.Default.AttachMoney,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL COLLECTION",
                value = formatAmount(kpis?.totalCollection ?: 0.0),
                subtitle = "Total received payments",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "PENDING COLLECTION",
                value = formatAmount(kpis?.pendingCollection ?: 0.0),
                subtitle = "Unsettled receivables",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "COLLECTION PERCENTAGE",
                value = "${kpis?.collectionPercentage ?: 0.0}%",
                subtitle = "Realization recovery rate",
                icon = Icons.Default.Percent,
                iconBgColor = greenBg,
                iconTint = greentext
            )
        )
    }

    val columns = remember {
        listOf(
            "Date" to 120.dp,
            "Invoice Number" to 150.dp,
            "Customer Name" to 150.dp,
            "Branch" to 210.dp,
            "Total Sales Amt (${formatCurrency()})" to 150.dp,
            "Collected Amt (${formatCurrency()})" to 140.dp,
            "Pending Amt (${formatCurrency()})" to 140.dp,
            "Payment Mode" to 130.dp,
            "Status" to 130.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Sales & Collection",
        subtitle = "Tracking sales revenue performance against actual payment realisations and pending collections",
        sectionTitle = "Sales & Collection Details",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search invoice, customer, branch, mode...",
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
        val (statusBg, statusText) = when {
            item.status.equals("Collected", ignoreCase = true) -> greenBg to greentext
            item.status.equals("Partially Paid", ignoreCase = true) -> yellowBg to yellowText
            else -> redBg to redText
        }

        ReportTableRow {
            ReportTableCell(width = 120.dp) {
                Text(item.date, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 150.dp) {
                Text(item.invoiceNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 150.dp) {
                Text(item.customerName, fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 210.dp) {
                Text(item.branchName, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 150.dp) {
                Text(formatAmount(item.totalSalesAmt), fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 140.dp) {
                Text(formatAmount(item.collectedAmt), fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = greentext)
            }
            ReportTableCell(width = 140.dp) {
                Text(
                    text = formatAmount(item.pendingAmt),
                    fontSize = tokens.bodySmall,
                    color = if (item.pendingAmt > 0.0) redText else mutedText
                )
            }
            ReportTableCell(width = 130.dp) {
                Text(item.paymentMode, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                ReportTablePillBadge(text = item.status, bgColor = statusBg, textColor = statusText)
            }
            ReportTableActionCell(
                actions = listOf(
                    MenuAction(
                        label = "View",
                        icon = Icons.Default.Visibility,
                        onClick = { onViewInvoice(item) }
                    )
                ),
                width = 80.dp
            )
        }
    }
}