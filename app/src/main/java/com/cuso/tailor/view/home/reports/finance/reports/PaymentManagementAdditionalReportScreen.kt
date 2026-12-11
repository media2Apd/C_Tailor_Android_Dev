@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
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
import com.cuso.tailor.model.finance.AdditionalPaymentManagementItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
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
fun PaymentManagementAdditionalReportScreen(
    onClose: () -> Unit,
    onViewTransaction: (AdditionalPaymentManagementItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val response by viewModel.additionalPaymentManagement.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingAdditionalPaymentManagement.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterSections by remember {
        mutableStateOf(
            listOf(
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
        viewModel.fetchAdditionalPaymentManagementReport(page = 1, limit = 10)
    }

    val selectedModes = remember(filterSections) {
        filterSections.find { it.title == "Payment Mode" }
            ?.options?.filter { it.isSelected }?.map { it.id.lowercase() }?.toSet().orEmpty()
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery, selectedModes) {
        rows.filter { row ->
            val matchesSearch = searchQuery.isBlank() ||
                    row.transactionId.contains(searchQuery, ignoreCase = true) ||
                    row.referenceNumber.contains(searchQuery, ignoreCase = true) ||
                    row.partyName.contains(searchQuery, ignoreCase = true) ||
                    row.branchName.contains(searchQuery, ignoreCase = true) ||
                    row.bankUpiDetails.contains(searchQuery, ignoreCase = true)
            val matchesMode = selectedModes.isEmpty() || row.paymentMode.lowercase() in selectedModes
            matchesSearch && matchesMode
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
                label = "TOTAL PAYMENTS",
                value = formatAmount(kpis?.totalPayments ?: 0.0),
                subtitle = "Total transaction value",
                icon = Icons.Default.Payments,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "CASH TRANSACTIONS",
                value = formatAmount(kpis?.cashTransactions ?: 0.0),
                subtitle = "Physical cash volume",
                icon = Icons.Default.Payments,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "DIGITAL PAYMENTS",
                value = formatAmount(kpis?.digitalPayments ?: 0.0),
                subtitle = "UPI, Card & Gateway",
                icon = Icons.Default.CreditCard,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "BANK TRANSFERS",
                value = formatAmount(kpis?.bankTransfers ?: 0.0),
                subtitle = "NEFT, RTGS & Cheques",
                icon = Icons.Default.AccountBalance,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "FAILED / PENDING",
                value = "${kpis?.failedPending ?: 0}",
                subtitle = "Unsettled or void attempts",
                icon = Icons.Default.ErrorOutline,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val columns = remember {
        listOf(
            "Date" to 120.dp,
            "Transaction ID" to 150.dp,
            "Reference Number" to 140.dp,
            "Customer / Supplier Name" to 170.dp,
            "Branch" to 210.dp,
            "Transaction Type" to 130.dp,
            "Payment Mode" to 120.dp,
            "Amount (${formatCurrency()})" to 130.dp,
            "Bank / UPI Details" to 140.dp,
            "Transaction Status" to 130.dp,
            "Action" to 80.dp
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Payment Management",
        subtitle = "Tracking customer receipts, supplier payments, payment methods, transaction channels, and settlement statuses",
        sectionTitle = "Payment Transactions",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by ID, UTR, party name, branch, UPI...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredRows,
        itemKey = { "${it._id}_${it.transactionId}" },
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
        val isSuccess = item.transactionStatus.equals("Success", ignoreCase = true)

        ReportTableRow {
            ReportTableCell(width = 120.dp) {
                Text(item.date, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 150.dp) {
                Text(item.transactionId, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            ReportTableCell(width = 140.dp) {
                Text(item.referenceNumber.ifBlank { "—" }, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 170.dp) {
                Text(item.partyName, fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 210.dp) {
                Text(item.branchName, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                Text(item.transactionType, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 120.dp) {
                Text(item.paymentMode, fontSize = tokens.bodySmall, color = TextPrimary)
            }
            ReportTableCell(width = 130.dp) {
                Text(formatAmount(item.amount), fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
            ReportTableCell(width = 140.dp) {
                Text(item.bankUpiDetails, fontSize = tokens.bodySmall, color = TextSecondary)
            }
            ReportTableCell(width = 130.dp) {
                ReportTablePillBadge(
                    text = item.transactionStatus,
                    bgColor = if (isSuccess) greenBg else redBg,
                    textColor = if (isSuccess) greentext else redText
                )
            }
            ReportTableActionCell(
                actions = listOf(
                    MenuAction(
                        label = "View",
                        icon = Icons.Default.Visibility,
                        onClick = { onViewTransaction(item) }
                    )
                ),
                width = 80.dp
            )
        }
    }
}