@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Store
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
import com.cuso.tailor.model.finance.OverduePaymentItemDto
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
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
fun OverduePaymentReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OverduePaymentItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.overduePaymentSummary.collectAsState()
    val pagingState by viewModel.overduePaymentPagingState.collectAsState()
    val filteredList by viewModel.filteredOverduePaymentList.collectAsState()
    val searchQuery by viewModel.overduePaymentSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Party Type",
                    options = listOf(
                        FilterOption("Receivable", "Customer (Receivable)"),
                        FilterOption("Payable", "Supplier (Payable)")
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
        viewModel.loadOverduePaymentReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "CUSTOMER OVERDUE (AR)",
                value = viewModel.formatCurrency(summary?.totalCustomerOverdueAmount ?: 0.0),
                subtitle = "${summary?.totalCustomerOverdueInvoices ?: 0} overdue invoices",
                icon = Icons.Default.Group,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "SUPPLIER OVERDUE (AP)",
                value = viewModel.formatCurrency(summary?.totalSupplierOverdueAmount ?: 0.0),
                subtitle = "${summary?.totalSupplierOverdueBills ?: 0} overdue bills",
                icon = Icons.Default.Store,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "NET OVERDUE BALANCE",
                value = viewModel.formatCurrency(summary?.netOverdueBalance ?: 0.0),
                subtitle = "AR Overdue minus AP Overdue",
                icon = Icons.Default.Balance,
                valueColor = TextPrimary,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Doc No" to 140.dp,
        "Party Name" to 160.dp,
        "Party Code" to 130.dp,
        "Mobile" to 130.dp,
        "Party Type" to 120.dp,
        "Doc Date" to 130.dp,
        "Due Date" to 130.dp,
        "Days Overdue" to 110.dp,
        "Grand Total" to 130.dp,
        "Balance Due" to 130.dp,
        "Status" to 100.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Overdue Payment",
        subtitle = "Actionable audit of customer receivables and supplier payables past their statutory due dates",
        sectionTitle = "Overdue Invoices & Bills Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onOverduePaymentSearchQueryChange,
        searchPlaceholder = "Search by invoice/bill, party or mobile...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { "${it.partyType}_${it.invoiceId.ifBlank { it.billId.ifBlank { it.documentNumber } }}" },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val partyTypes = updated.find { it.title == "Party Type" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyOverduePaymentFilters(partyTypes)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearOverduePaymentFilters()
        },
        onLoadMore = { viewModel.loadOverduePaymentReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Overdue payment report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Overdue payment report export started") },
        onClose = onClose,
        emptyMessage = "All invoices and supplier bills are settled or within statutory due dates."
    ) { item: OverduePaymentItemDto ->
        val docNumber = item.documentNumber.ifBlank {
            item.invoiceNumber.ifBlank { item.billNumber }
        }.ifBlank { "—" }
        val docDate = item.invoiceDate ?: item.billDate
        val partyName = item.partyName.ifBlank {
            item.customer?.customerName ?: item.supplier?.supplierName.orEmpty()
        }.ifBlank { "—" }
        val partyCode = item.partyCode.ifBlank {
            item.customer?.customerCode ?: item.supplier?.supplierCode.orEmpty()
        }.ifBlank { "—" }
        val partyPhone = item.mobileNumber.ifBlank {
            item.customer?.mobileNumber ?: item.supplier?.mobileNumber.orEmpty()
        }.ifBlank { "—" }
        val badgeLabel = item.status.ifBlank { "Overdue" }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(docNumber, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(partyName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(partyCode, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(partyPhone, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.partyType.ifBlank { "Receivable" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(docDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.dueDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(
                        text = item.daysOverdue.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = redText
                    )
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.grandTotal), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.balanceDue),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = redText
                    )
                }

                ReportTableCell(width = 100.dp) {
                    ReportTablePillBadge(text = badgeLabel, bgColor = redBg, textColor = redText)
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