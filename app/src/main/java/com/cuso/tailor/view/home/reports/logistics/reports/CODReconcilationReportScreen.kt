@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.logistics.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Visibility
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
import com.cuso.tailor.model.logistics.CodReconciliationItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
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
import androidx.compose.material3.Text

@Composable
fun CodReconciliationReportScreen(
    onClose: () -> Unit,
    onViewDetail: (CodReconciliationItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.codReconSummary.collectAsState()
    val pagingState by viewModel.codReconPaging.collectAsState()
    val filteredList by viewModel.filteredCodReconList.collectAsState()
    val searchQuery by viewModel.codReconSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Settlement Status",
                    options = listOf(
                        FilterOption("settled", "Remitted / Settled"),
                        FilterOption("pending", "Pending Payout")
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
        viewModel.loadCodReconciliationReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL COD PARCELS",
                value = (summary?.totalCodOrders ?: 0).toString(),
                subtitle = "COD dispatches",
                icon = Icons.Default.CreditCard,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL EXPECTED COD",
                value = viewModel.formatCurrency(summary?.totalExpectedCodAmount ?: 0.0),
                subtitle = "Dispatched cash value",
                icon = Icons.Default.Inventory2,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "REMITTED / COLLECTED",
                value = viewModel.formatCurrency(summary?.collectedAmount ?: 0.0),
                subtitle = "Settled by couriers",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "PENDING COURIER PAYOUTS",
                value = viewModel.formatCurrency(summary?.pendingPayoutAmount ?: 0.0),
                subtitle = "Fees: ${viewModel.formatCurrency(summary?.totalDeliveryCharges ?: 0.0)}",
                icon = Icons.Default.AccessTime,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Recipient Name" to 160.dp,
        "Shipment ID" to 140.dp,
        "Order Code" to 130.dp,
        "Destination City" to 130.dp,
        "Courier Partner" to 140.dp,
        "COD Amount" to 130.dp,
        "Freight" to 110.dp,
        "Net Settlement" to 130.dp,
        "Dispatch Date" to 130.dp,
        "Status" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "COD Reconciliation Report",
        subtitle = null,
        sectionTitle = "COD Settlement Registry",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onCodReconSearchChange,
        searchPlaceholder = "Search by shipment, order, courier or recipient...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val settlements = updated.find { it.title == "Settlement Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyCodReconFilters(settlements)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearCodReconFilters()
        },
        onLoadMore = { viewModel.loadCodReconciliationReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("COD reconciliation report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("COD reconciliation report export started") },
        onClose = onClose,
        emptyMessage = "No COD reconciliation records found."
    ) { item: CodReconciliationItemDto ->
        val badgeTextColor = if (item.isSettled) greentext else yellowText
        val badgeBgColor = if (item.isSettled) greenBg else yellowBg
        val badgeLabel = item.remittanceBadge.ifBlank {
            if (item.isSettled) "Remitted / Settled" else "Pending Payout"
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 160.dp) {
                    Text(item.recipientName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.shipmentId.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.orderCode.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.destinationCity.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.courierPartner.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.codAmount), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(viewModel.formatCurrency(item.deliveryCharge), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.netReceivable), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.createdAt), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = badgeLabel, bgColor = badgeBgColor, textColor = badgeTextColor)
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