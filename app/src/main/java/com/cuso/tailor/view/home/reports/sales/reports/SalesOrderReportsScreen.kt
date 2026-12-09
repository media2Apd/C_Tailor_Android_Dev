@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.sales.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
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
import com.cuso.tailor.model.report.BranchWiseSalesItemDto
import com.cuso.tailor.model.report.OrderDeliverySlaItemDto
import com.cuso.tailor.model.report.OrderMasterRegisterItemDto
import com.cuso.tailor.model.report.OrderProductStreamItemDto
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
fun OrderMasterRegisterReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OrderMasterRegisterItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.orderMasterSummary.collectAsState()
    val pagingState by viewModel.orderMasterPaging.collectAsState()
    val filteredList by viewModel.filteredOrderMasterList.collectAsState()
    val searchQuery by viewModel.orderMasterSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Payment Status",
                    options = listOf(
                        FilterOption("Paid", "Paid"),
                        FilterOption("Partial", "Partial"),
                        FilterOption("Pending", "Pending")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadOrderMasterReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ORDERS",
                value = (summary?.totalOrdersCount ?: 0).toString(),
                subtitle = "${summary?.deliveredOrdersCount ?: 0} delivered",
                icon = Icons.Default.ShoppingBag,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "GROSS REVENUE",
                value = viewModel.formatCurrency(summary?.grossSalesRevenue ?: 0.0),
                subtitle = "Total booked sales",
                icon = Icons.Default.CurrencyRupee,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "ADVANCE COLLECTED",
                value = viewModel.formatCurrency(summary?.totalAdvanceCollected ?: 0.0),
                subtitle = "Received payments",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "BALANCE DUE",
                value = viewModel.formatCurrency(summary?.totalBalanceOutstanding ?: 0.0),
                subtitle = "Pending collection",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Order Code" to 140.dp,
        "Client Name" to 160.dp,
        "Item Preview" to 160.dp,
        "Grand Total" to 130.dp,
        "Advance Paid" to 130.dp,
        "Balance Due" to 130.dp,
        "Payment Status" to 120.dp,
        "Order Type" to 120.dp,
        "Priority" to 110.dp,
        "Due Date" to 130.dp,
        "Salesperson" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Sales Order Master Register Report",
        sectionTitle = "Sales Order Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onOrderMasterSearchChange,
        searchPlaceholder = "Search by order code, client or item...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val payStatuses = updated.find { it.title == "Payment Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyOrderMasterFilters(payStatuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearOrderMasterFilters()
        },
        onLoadMore = { viewModel.loadOrderMasterReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Sales order report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Sales order report export started") },
        onClose = onClose,
        emptyMessage = "No sales orders found."
    ) { item: OrderMasterRegisterItemDto ->
        val isPaid = item.paymentStatus.equals("paid", ignoreCase = true)
        val (badgeText, badgeBg) = if (isPaid) greentext to greenBg else yellowText to yellowBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.orderCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.itemPreview.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.grandTotal), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.advancePaid), fontSize = 13.sp, color = greentext)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.balanceDue),
                        fontSize = 13.sp,
                        color = if (item.balanceDue > 0) redText else greentext
                    )
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.paymentStatus.ifBlank { "Pending" }, bgColor = badgeBg, textColor = badgeText)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.orderType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.priority.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.dueDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = viewModel.formatStatusLabel(item.status), bgColor = primary_light, textColor = Primary)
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

@Composable
fun OrderProductStreamReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OrderProductStreamItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.productStreamSummary.collectAsState()
    val pagingState by viewModel.productStreamPaging.collectAsState()
    val filteredList by viewModel.filteredProductStreamList.collectAsState()
    val searchQuery by viewModel.productStreamSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadProductStreamReport() }

    val totalRev = summary?.totalRevenue ?: 0.0
    val streamCount = summary?.streamsCount ?: 0
    val avgPerStream = if (streamCount > 0) totalRev / streamCount else 0.0

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "PRODUCT STREAMS",
                value = streamCount.toString(),
                subtitle = "Revenue categories",
                icon = Icons.Default.Category,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL REVENUE",
                value = viewModel.formatCurrency(totalRev),
                subtitle = "Combined streams",
                icon = Icons.Default.CurrencyRupee,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "TOTAL ORDERS",
                value = (summary?.totalOrders ?: 0).toString(),
                subtitle = "Across streams",
                icon = Icons.Default.ShoppingBag,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "AVG / STREAM",
                value = viewModel.formatCurrency(avgPerStream),
                subtitle = "Stream yield",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Stream Name" to 170.dp,
        "Line Type" to 140.dp,
        "Orders Count" to 120.dp,
        "Items Sold" to 120.dp,
        "Total Revenue" to 140.dp,
        "Revenue Share" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Sales by Product Stream Report",
        sectionTitle = "Revenue Stream Breakdown",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onProductStreamSearchChange,
        searchPlaceholder = "Search by product stream...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.lineType },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onProductStreamSearchChange("") },
        onLoadMore = {},
        onShareClick = { DynamicIslandManager.showSuccess("Product stream report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Product stream report export started") },
        onClose = onClose,
        emptyMessage = "No product stream data found."
    ) { item: OrderProductStreamItemDto ->
        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.label.ifBlank { item.lineType }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatStatusLabel(item.lineType), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.ordersCount.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.itemsCount.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.totalRevenue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.revenueShare, bgColor = primary_light, textColor = Primary)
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

@Composable
fun DeliverySlaReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OrderDeliverySlaItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.deliverySlaSummary.collectAsState()
    val pagingState by viewModel.deliverySlaPaging.collectAsState()
    val filteredList by viewModel.filteredDeliverySlaList.collectAsState()
    val searchQuery by viewModel.deliverySlaSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadDeliverySlaReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL DELIVERED",
                value = (summary?.totalDeliveredCount ?: 0).toString(),
                subtitle = "Completed deliveries",
                icon = Icons.Default.LocalShipping,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ON-TIME",
                value = (summary?.onTimeCount ?: 0).toString(),
                subtitle = "Within SLA target",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "DELAYED",
                value = (summary?.delayedCount ?: 0).toString(),
                subtitle = "SLA breached",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "OTD RATE",
                value = summary?.otdRate ?: "100%",
                subtitle = "On-time performance",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            )
        )
    }

    val columns = listOf(
        "Order Code" to 140.dp,
        "Client Name" to 170.dp,
        "Due Date" to 130.dp,
        "Delivered Date" to 130.dp,
        "Delay Days" to 110.dp,
        "SLA Status" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Delivery SLA On-Time Performance",
        sectionTitle = "Delivered Order SLA Log",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onDeliverySlaSearchChange,
        searchPlaceholder = "Search by order code or client...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onDeliverySlaSearchChange("") },
        onLoadMore = { viewModel.loadDeliverySlaReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Delivery SLA report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Delivery SLA report export started") },
        onClose = onClose,
        emptyMessage = "No delivered SLA records found."
    ) { item: OrderDeliverySlaItemDto ->
        val isDelayed = item.delayDays > 0 || item.slaStatus.contains("delay", ignoreCase = true)
        val (badgeText, badgeBg) = if (isDelayed) redText to redBg else greentext to greenBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.orderCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.dueDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.deliveredDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text("${item.delayDays}d", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (item.delayDays > 0) redText else TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.slaStatus.ifBlank { "On Time" }, bgColor = badgeBg, textColor = badgeText)
                }

                ReportTableCell(width = 110.dp) {
                    Text(viewModel.formatStatusLabel(item.status), fontSize = 13.sp, color = TextSecondary)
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

@Composable
fun BranchWiseSalesReportScreen(
    onClose: () -> Unit,
    onViewDetail: (BranchWiseSalesItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.branchSalesSummary.collectAsState()
    val pagingState by viewModel.branchSalesPaging.collectAsState()
    val filteredList by viewModel.filteredBranchSalesList.collectAsState()
    val searchQuery by viewModel.branchSalesSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadBranchWiseSalesReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "OVERALL REVENUE",
                value = viewModel.formatCurrency(summary?.overallRevenue ?: 0.0),
                subtitle = "All branches combined",
                icon = Icons.Default.CurrencyRupee,
                valueColor = Primary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL ORDERS",
                value = (summary?.overallOrders ?: 0).toString(),
                subtitle = "Network volume",
                icon = Icons.Default.Storefront,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "PAID REVENUE",
                value = viewModel.formatCurrency(summary?.overallPaidRevenue ?: 0.0),
                subtitle = "Collected across branches",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "PENDING REVENUE",
                value = viewModel.formatCurrency(summary?.overallPendingRevenue ?: 0.0),
                subtitle = "Outstanding balance",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Branch Code" to 130.dp,
        "Branch Name" to 170.dp,
        "Total Orders" to 120.dp,
        "Branch Revenue" to 140.dp,
        "Avg Order Value" to 140.dp,
        "Paid Revenue" to 140.dp,
        "Pending Revenue" to 140.dp,
        "Revenue Share" to 120.dp,
        "Currency" to 100.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Branch-Wise Sales Comparison Report",
        sectionTitle = "Branch Revenue Directory",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onBranchSalesSearchChange,
        searchPlaceholder = "Search by branch name or code...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.branchId },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onBranchSalesSearchChange("") },
        onLoadMore = { viewModel.loadBranchWiseSalesReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Branch sales report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Branch sales report export started") },
        onClose = onClose,
        emptyMessage = "No branch sales data found."
    ) { item: BranchWiseSalesItemDto ->
        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.branchCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.branchName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.totalOrders.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.totalRevenue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.averageOrderValue), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.paidRevenue), fontSize = 13.sp, color = greentext)
                }

                ReportTableCell(width = 140.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.pendingRevenue),
                        fontSize = 13.sp,
                        color = if (item.pendingRevenue > 0) redText else greentext
                    )
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.revenueShare, bgColor = primary_light, textColor = Primary)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.currency.ifBlank { "INR" }, fontSize = 13.sp, color = TextSecondary)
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
