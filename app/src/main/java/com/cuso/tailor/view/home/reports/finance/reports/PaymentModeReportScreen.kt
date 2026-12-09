@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.SwapVert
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
import com.cuso.tailor.model.finance.PaymentModeItemDto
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
fun PaymentModeReportScreen(
    onClose: () -> Unit,
    onViewDetail: (PaymentModeItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.paymentModeSummary.collectAsState()
    val pagingState by viewModel.paymentModePagingState.collectAsState()
    val filteredList by viewModel.filteredPaymentModeList.collectAsState()
    val searchQuery by viewModel.paymentModeSearchQuery.collectAsState()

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

    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadPaymentModeReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "INCOMING COLLECTIONS",
                value = viewModel.formatCurrency(summary?.totalIncomingCollections ?: 0.0),
                subtitle = "${summary?.totalIncomingTransactions ?: 0} incoming receipts",
                icon = Icons.Default.ArrowDownward,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "OUTGOING PAYMENTS",
                value = viewModel.formatCurrency(summary?.totalOutgoingPayments ?: 0.0),
                subtitle = "${summary?.totalOutgoingTransactions ?: 0} outgoing txns",
                icon = Icons.Default.ArrowUpward,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "NET CASH FLOW",
                value = viewModel.formatCurrency(summary?.netCashFlowFromPayments ?: 0.0),
                subtitle = "Net payment cash flow",
                icon = Icons.Default.SwapVert,
                valueColor = Primary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL TRANSACTIONS",
                value = ((summary?.totalIncomingTransactions ?: 0) + (summary?.totalOutgoingTransactions ?: 0)).toString(),
                subtitle = "Across all payment modes",
                icon = Icons.Default.AccountBalance,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Receipt No" to 140.dp,
        "Customer" to 160.dp,
        "Customer Code" to 130.dp,
        "Mobile" to 130.dp,
        "Payment Mode" to 130.dp,
        "Payment Date" to 130.dp,
        "Reference / UTR" to 140.dp,
        "Deposited To" to 140.dp,
        "Amount" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Payment Mode Breakdown Report",
        subtitle = "Channel-wise payment inflows and drawer deposit register",
        sectionTitle = "Payment Mode Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onPaymentModeSearchQueryChange,
        searchPlaceholder = "Search by receipt, mode or customer...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.paymentId.ifBlank { it.paymentNumber } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val modes = updated.find { it.title == "Payment Mode" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyPaymentModeFilters(modes)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearPaymentModeFilters()
        },
        onLoadMore = { viewModel.loadPaymentModeReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Payment mode report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Payment mode report export started") },
        onClose = onClose,
        emptyMessage = "No payment mode transactions found."
    ) { item: PaymentModeItemDto ->
        val customerName = item.customer?.customerName.orEmpty().ifBlank { "Walk-in Customer" }
        val customerPhone = item.customer?.mobileNumber.orEmpty().ifBlank { "—" }
        val customerCode = item.customer?.customerCode.orEmpty().ifBlank { "—" }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.paymentNumber.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(customerName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(customerCode, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(customerPhone, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.paymentMode.ifBlank { "Cash" }, bgColor = primary_light, textColor = Primary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.paymentDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.referenceNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.depositedTo.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.amount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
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