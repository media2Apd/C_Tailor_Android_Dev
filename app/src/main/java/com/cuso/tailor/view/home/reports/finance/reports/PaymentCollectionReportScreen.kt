@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.SouthWest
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
import com.cuso.tailor.model.finance.PaymentCollectionItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.activity_purple_bg
import com.cuso.tailor.ui.theme.blueText
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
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
fun PaymentCollectionReportScreen(
    onClose: () -> Unit,
    onViewDetail: (PaymentCollectionItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.paymentCollectionSummary.collectAsState()
    val pagingState by viewModel.paymentCollectionPagingState.collectAsState()
    val filteredList by viewModel.filteredPaymentCollectionList.collectAsState()
    val searchQuery by viewModel.paymentCollectionSearchQuery.collectAsState()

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
                ),
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Completed", "Completed"),
                        FilterOption("Pending", "Pending")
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
        viewModel.loadPaymentCollectionReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL COLLECTED",
                value = viewModel.formatCurrency(summary?.totalCollected ?: 0.0),
                subtitle = "Total incoming funds",
                icon = Icons.Default.CreditCard,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "TRANSACTIONS COUNT",
                value = (summary?.totalTransactions ?: 0).toString(),
                subtitle = "Total payment receipts",
                icon = Icons.Default.AttachMoney,
                valueColor = TextPrimary,
                iconTint = blueText,
                iconBgColor = activity_purple_bg
            ),
            ReportMetricSpec(
                label = "ADVANCE COLLECTED",
                value = viewModel.formatCurrency(summary?.advanceCollected ?: 0.0),
                subtitle = "Order advance payments",
                icon = Icons.Default.SouthWest,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "INVOICE SETTLEMENTS",
                value = viewModel.formatCurrency(summary?.invoicePaymentsCollected ?: 0.0),
                subtitle = "Direct invoice payments",
                icon = Icons.Default.Description,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Receipt No" to 140.dp,
        "Customer" to 160.dp,
        "Mobile" to 130.dp,
        "Payment Date" to 130.dp,
        "Mode" to 110.dp,
        "Amount" to 130.dp,
        "Reference / UTR" to 140.dp,
        "Deposited To" to 140.dp,
        "Linked Document" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Payment Collection Report",
        subtitle = null,
        sectionTitle = "Customer Collection Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onPaymentCollectionSearchQueryChange,
        searchPlaceholder = "Search by receipt, customer or mobile...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.paymentId },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val modes = updated.find { it.title == "Payment Mode" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val statuses = updated.find { it.title == "Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyPaymentCollectionFilters(modes, statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearPaymentCollectionFilters()
        },
        onLoadMore = { viewModel.loadPaymentCollectionReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Payment collection report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Payment collection report export started") },
        onClose = onClose,
        emptyMessage = "No payment collection receipts found."
    ) { item: PaymentCollectionItemDto ->
        val isCompleted = item.status.equals("Completed", ignoreCase = true)
        val badgeTextColor = if (isCompleted) greentext else yellowText
        val badgeBgColor = if (isCompleted) greenBg else yellowBg
        val linkedDoc = item.linkedDocument?.invoiceNumber ?: item.linkedDocument?.orderCode ?: "—"

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.paymentNumber.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.customer.customerName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.customer.mobileNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.paymentDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.paymentMode.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.amount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = greentext
                    )
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.referenceNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.depositedTo.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(linkedDoc, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Completed" }, bgColor = badgeBgColor, textColor = badgeTextColor)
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