@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.service.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.model.service.ServicePerformanceSlaItemDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.ReportViewModel
import androidx.compose.material3.Text

@Composable
fun ServicePerformanceSlaReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ServicePerformanceSlaItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.serviceSlaSummary.collectAsState()
    val pagingState by viewModel.serviceSlaPaging.collectAsState()
    val filteredList by viewModel.filteredServiceSlaList.collectAsState()
    val searchQuery by viewModel.serviceSlaSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "SLA Status",
                    options = listOf(
                        FilterOption("On Time", "On Time"),
                        FilterOption("Delayed", "Delayed"),
                        FilterOption("Breached", "Breached")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Order Type",
                    options = listOf(
                        FilterOption("New_Stitching", "New Stitching"),
                        FilterOption("Alteration", "Alteration")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) { viewModel.loadServiceSlaReport() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ORDERS",
                value = (summary?.totalOrders ?: 0).toString(),
                subtitle = "${summary?.deliveredOrders ?: 0} delivered",
                icon = Icons.Default.Inventory2,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ON-TIME DELIVERY RATE",
                value = summary?.onTimeDeliveryRate ?: "0%",
                subtitle = "${summary?.onTimeDeliveries ?: 0} on-time deliveries",
                subtitleColor = greentext,
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "DELAYED DELIVERIES",
                value = (summary?.delayedDeliveries ?: 0).toString(),
                subtitle = "Delivered after due date",
                subtitleColor = yellowText,
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "ACTIVE SLA BREACHES",
                value = (summary?.activeSlaBreaches ?: 0).toString(),
                subtitle = "Open orders past due",
                subtitleColor = redText,
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Order Code" to 140.dp,
        "Customer Name" to 160.dp,
        "Customer Phone" to 130.dp,
        "Order Type" to 130.dp,
        "Priority" to 110.dp,
        "Order Date" to 130.dp,
        "Due Date" to 130.dp,
        "Delivered At" to 130.dp,
        "Status" to 110.dp,
        "SLA Status" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Service Performance & SLA Report",
        subtitle = null,
        sectionTitle = "Service Fulfilment Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onServiceSlaSearchChange,
        searchPlaceholder = "Search by order, customer or mobile...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.orderId },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val sla = updated.find { it.title == "SLA Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val types = updated.find { it.title == "Order Type" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyServiceSlaFilters(sla, types)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearServiceSlaFilters()
        },
        onLoadMore = { viewModel.loadServiceSlaReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Service SLA report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Service SLA report export started") },
        onClose = onClose,
        emptyMessage = "No service orders found."
    ) { item: ServicePerformanceSlaItemDto ->
        val badgeText = when {
            item.slaStatus.equals("On Time", true) -> greentext
            item.slaStatus.equals("Breached", true) -> redText
            else -> yellowText
        }
        val badgeBg = when {
            item.slaStatus.equals("On Time", true) -> greenBg
            item.slaStatus.equals("Breached", true) -> redBg
            else -> yellowBg
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.orderCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.customerName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.customerPhone.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatStatusLabel(item.orderType), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.priority.ifBlank { "Normal" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.orderDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.dueDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.deliveredAt), fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 110.dp) {
                    Text(viewModel.formatStatusLabel(item.status), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.slaStatus.ifBlank { "On Time" }, bgColor = badgeBg, textColor = badgeText)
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