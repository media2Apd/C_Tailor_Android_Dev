@file:Suppress("AssignedValueIsNeverRead", "unused")

package com.cuso.tailor.view.home.reports.inventory.report

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.orangeBg
import com.cuso.tailor.ui.theme.orangeText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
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

// =============================================================================
// SMALL HELPERS
// =============================================================================

@SuppressLint("DefaultLocale")
private fun Double.fmtQty(): String =
    if (this % 1.0 == 0.0) this.toLong().toString() else String.format("%.2f", this)

private fun Double.fmtSigned(): String =
    if (this >= 0) "+${this.fmtQty()}" else this.fmtQty()

private fun stockStatusColors(label: String): Pair<Color, Color> {
    val key = label.lowercase()
    return when {
        key.contains("out") -> redText to redBg
        key.contains("low") -> yellowText to yellowBg
        key.contains("in stock") || key.contains("available") -> greentext to greenBg
        else -> Primary to primary_light
    }
}

private fun movementTypeColors(type: String): Pair<Color, Color> {
    val key = type.lowercase()
    return when {
        key.contains("purchase") || key.contains("receipt") || key.contains("return") -> greentext to greenBg
        key.contains("sale") || key.contains("consum") || key.contains("issue") -> redText to redBg
        key.contains("adjust") -> orangeText to orangeBg
        else -> Primary to primary_light
    }
}

private fun List<FilterSection>.selectedOf(title: String): Set<String> =
    find { it.title == title }
        ?.options
        ?.filter { it.isSelected }
        ?.map { it.id }
        ?.toSet()
        .orEmpty()

private fun List<FilterSection>.activeCount(): Int =
    sumOf { section -> section.options.count { it.isSelected } }

private fun List<FilterSection>.cleared(): List<FilterSection> =
    map { section ->
        section.copy(options = section.options.map { it.copy(isSelected = false) })
    }

// =============================================================================
// 1. STOCK SUMMARY REPORT
// =============================================================================

@Composable
fun StockSummaryReportScreen(
    onClose: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val paging by viewModel.stockSummaryPagingState.collectAsState()
    val items by viewModel.filteredStockSummaryList.collectAsState()
    val query by viewModel.stockSummarySearchQuery.collectAsState()
    val summary by viewModel.stockSummary.collectAsState()

    var sections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("In Stock", "In Stock"),
                        FilterOption("Low Stock", "Low Stock"),
                        FilterOption("Out of Stock", "Out of Stock")
                    )
                ),
                FilterSection(
                    title = "Type",
                    options = listOf(
                        FilterOption("Fabric", "Fabric"),
                        FilterOption("Standard Item", "Standard Item")
                    )
                )
            )
        )
    }

    LaunchedEffect(Unit) { viewModel.loadStockSummaryReport() }

    val activeFilterCount = remember(sections) { sections.activeCount() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ACTIVE SKUS",
                value = "${summary?.totalSkus ?: 0}",
                subtitle = "${summary?.totalOnHandUnits?.fmtQty() ?: "0"} total units in stock",
                icon = Icons.Default.GridView,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "STOCK VALUATION",
                value = viewModel.formatCurrency(summary?.totalStockValuation ?: 0.0),
                subtitle = "On-hand asset value",
                icon = Icons.Default.CurrencyRupee,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "LOW STOCK ITEMS",
                value = "${summary?.lowStockCount ?: 0}",
                subtitle = "Below reorder point",
                icon = Icons.Default.Warning,
                valueColor = orangeText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "OUT OF STOCK",
                value = "${summary?.outOfStockCount ?: 0}",
                subtitle = "Depleted inventory",
                icon = Icons.Default.Block,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Item Name" to 170.dp,
        "SKU" to 130.dp,
        "Category" to 140.dp,
        "Type" to 130.dp,
        "UOM" to 100.dp,
        "On Hand" to 110.dp,
        "Reserved" to 110.dp,
        "Available" to 110.dp,
        "Valuation" to 140.dp,
        "Status" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Stock Summary Report",
        sectionTitle = "Stock Inventory Directory",
        searchQuery = query,
        onSearchQueryChange = viewModel::onStockSummarySearchQueryChange,
        searchPlaceholder = "Search by name, SKU or barcode...",
        metrics = metrics,
        pagingState = paging,
        filteredItems = items,
        itemKey = { it.id },
        filterSections = sections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { applied ->
            sections = applied
            viewModel.applyStockSummaryFilters(
                statuses = applied.selectedOf("Status"),
                types = applied.selectedOf("Type")
            )
        },
        onClearAllFilters = {
            sections = sections.cleared()
            viewModel.clearStockSummaryFilters()
        },
        onLoadMore = { viewModel.loadStockSummaryReport(isLoadMore = true) },
        onShareClick = { },
        onExportClick = { },
        onClose = onClose,
        emptyMessage = "No stock records found."
    ) { item ->
        val (txt, bg) = stockStatusColors(item.statusBadge)

        Column {
            if (items.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.name.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.sku.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.category.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(if (item.isFabric) "Fabric" else "Standard Item", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.unit.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.onHandQuantity.fmtQty(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.reservedQuantity.fmtQty(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.availableQuantity.fmtQty(), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.stockValuation), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.statusBadge, bgColor = bg, textColor = txt)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

// =============================================================================
// 2. LOW STOCK & REORDER REPORT
// =============================================================================

@Composable
fun LowStockReorderReportScreen(
    onClose: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val paging by viewModel.lowStockPagingState.collectAsState()
    val items by viewModel.filteredLowStockList.collectAsState()
    val query by viewModel.lowStockSearchQuery.collectAsState()
    val summary by viewModel.lowStockSummary.collectAsState()

    var sections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Low Stock", "Low Stock"),
                        FilterOption("Out of Stock", "Out of Stock")
                    )
                )
            )
        )
    }

    LaunchedEffect(Unit) { viewModel.loadLowStockReorderReport() }

    val activeFilterCount = remember(sections) { sections.activeCount() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "LOW STOCK SKUS",
                value = "${summary?.totalLowStockItems ?: 0}",
                subtitle = "${summary?.totalShortageUnits?.fmtQty() ?: "0"} units deficit",
                icon = Icons.Default.Warning,
                valueColor = orangeText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "COMPLETELY OUT OF STOCK",
                value = "${summary?.outOfStockItems ?: 0}",
                subtitle = "Urgent replenishment",
                icon = Icons.Default.Block,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "AUTOMATED RULES ACTIVE",
                value = "${summary?.autoRulesCoveredCount ?: 0}",
                subtitle = "${summary?.pendingApprovalCount ?: 0} pending PO approvals",
                icon = Icons.Default.Bolt,
                valueColor = Primary,
                subtitleColor = Primary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "EST. REORDER COST",
                value = viewModel.formatCurrency(summary?.totalEstimatedCost ?: 0.0),
                subtitle = "Procurement budget needed",
                icon = Icons.Default.CurrencyRupee,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            )
        )
    }

    val columns = listOf(
        "Item Name" to 170.dp,
        "SKU" to 130.dp,
        "Available" to 110.dp,
        "Threshold" to 110.dp,
        "UOM" to 100.dp,
        "Suggested Order" to 140.dp,
        "Preferred Supplier" to 160.dp,
        "Automation Rule" to 140.dp,
        "Est. Cost" to 130.dp,
        "Status" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Low Stock & Reorder Report",
        sectionTitle = "Reorder Procurement Schedule",
        searchQuery = query,
        onSearchQueryChange = viewModel::onLowStockSearchQueryChange,
        searchPlaceholder = "Search by name, SKU or supplier...",
        metrics = metrics,
        pagingState = paging,
        filteredItems = items,
        itemKey = { it.id },
        filterSections = sections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { applied ->
            sections = applied
            viewModel.applyLowStockFilters(applied.selectedOf("Status"))
        },
        onClearAllFilters = {
            sections = sections.cleared()
            viewModel.clearLowStockFilters()
        },
        onLoadMore = { viewModel.loadLowStockReorderReport(isLoadMore = true) },
        onShareClick = { },
        onExportClick = { },
        onClose = onClose,
        emptyMessage = "No low stock items found."
    ) { item ->
        val (txt, bg) = stockStatusColors(item.statusBadge)

        Column {
            if (items.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.name.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.sku.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.availableQuantity.fmtQty(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.reorderLevel.fmtQty(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.unit.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text("${item.suggestedOrderQty.fmtQty()} ${item.unit}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Primary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.preferredSupplier.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.automationRule.ifBlank { "—" }, fontSize = 13.sp, color = orangeText)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.estimatedCost), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.statusBadge, bgColor = bg, textColor = txt)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

// =============================================================================
// 3. STOCK MOVEMENT REPORT
// =============================================================================

@Composable
fun StockMovementReportScreen(
    onClose: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val paging by viewModel.stockMovementPagingState.collectAsState()
    val items by viewModel.filteredStockMovementList.collectAsState()
    val query by viewModel.stockMovementSearchQuery.collectAsState()
    val summary by viewModel.stockMovementSummary.collectAsState()

    var sections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Movement Type",
                    options = listOf(
                        FilterOption("Purchase", "Purchase"),
                        FilterOption("Sale", "Sale"),
                        FilterOption("Adjustment", "Adjustment"),
                        FilterOption("Consumption", "Consumption"),
                        FilterOption("Transfer", "Transfer")
                    )
                ),
                FilterSection(
                    title = "Direction",
                    options = listOf(
                        FilterOption("inward", "Inward"),
                        FilterOption("outward", "Outward")
                    )
                )
            )
        )
    }

    LaunchedEffect(Unit) { viewModel.loadStockMovementReport() }

    val activeFilterCount = remember(sections) { sections.activeCount() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL MOVEMENTS",
                value = "${summary?.totalMovementsCount ?: 0}",
                subtitle = "Ledger transitions",
                icon = Icons.Default.SwapHoriz,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "TOTAL INWARD QTY",
                value = (summary?.totalInwardQty ?: 0.0).fmtSigned(),
                subtitle = "Received into inventory",
                icon = Icons.Default.SouthWest,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "TOTAL OUTWARD QTY",
                value = "-${kotlin.math.abs(summary?.totalOutwardQty ?: 0.0).fmtQty()}",
                subtitle = "Sold & consumed",
                icon = Icons.Default.NorthEast,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "MANUAL ADJUSTMENTS",
                value = "${summary?.adjustmentsCount ?: 0}",
                subtitle = "Physical corrections",
                icon = Icons.Default.Tune,
                valueColor = orangeText,
                iconTint = orangeText,
                iconBgColor = orangeBg
            )
        )
    }

    val columns = listOf(
        "Item Name" to 170.dp,
        "SKU" to 130.dp,
        "Movement Type" to 140.dp,
        "Quantity & Unit" to 130.dp,
        "Date" to 130.dp,
        "Warehouse" to 140.dp,
        "Bin / Rack" to 120.dp,
        "Logged By" to 140.dp,
        "Reason / Notes" to 160.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Stock Movement Report",
        sectionTitle = "Stock Movement Ledger",
        searchQuery = query,
        onSearchQueryChange = viewModel::onStockMovementSearchQueryChange,
        searchPlaceholder = "Search by item, SKU or warehouse...",
        metrics = metrics,
        pagingState = paging,
        filteredItems = items,
        itemKey = { it.id },
        filterSections = sections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { applied ->
            sections = applied
            viewModel.applyStockMovementFilters(
                movementTypes = applied.selectedOf("Movement Type"),
                directions = applied.selectedOf("Direction")
            )
        },
        onClearAllFilters = {
            sections = sections.cleared()
            viewModel.clearStockMovementFilters()
        },
        onLoadMore = { viewModel.loadStockMovementReport(isLoadMore = true) },
        onShareClick = { },
        onExportClick = { },
        onClose = onClose,
        emptyMessage = "No stock movements found."
    ) { item ->
        val (txt, bg) = movementTypeColors(item.movementType)
        val qtyColor = if (item.isPositive) greentext else redText

        Column {
            if (items.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.itemName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.sku.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 140.dp) {
                    ReportTablePillBadge(text = item.movementType.uppercase().ifBlank { "MOVE" }, bgColor = bg, textColor = txt)
                }

                ReportTableCell(width = 130.dp) {
                    Text("${item.quantity} ${item.unit}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = qtyColor)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.createdAt), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.warehouse.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.bin.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.handledBy.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.reason.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

// =============================================================================
// 4. MATERIAL CONSUMPTION REPORT
// =============================================================================

@Composable
fun MaterialConsumptionReportScreen(
    onClose: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val paging by viewModel.materialConsumptionPagingState.collectAsState()
    val items by viewModel.filteredMaterialConsumptionList.collectAsState()
    val query by viewModel.materialConsumptionSearchQuery.collectAsState()
    val summary by viewModel.materialConsumptionSummary.collectAsState()

    var sections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Usage Stream",
                    options = listOf(
                        FilterOption("PRODUCTION CONSUMPTION", "Production Consumption"),
                        FilterOption("JOB CARD", "Job Card"),
                        FilterOption("OVERHEAD", "Overhead")
                    )
                )
            )
        )
    }

    LaunchedEffect(Unit) { viewModel.loadMaterialConsumptionReport() }

    val activeFilterCount = remember(sections) { sections.activeCount() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "CONSUMPTION EVENTS",
                value = "${summary?.totalConsumptionEvents ?: 0}",
                subtitle = "Job card & overhead cuts",
                icon = Icons.Default.MonitorHeart,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL CONSUMED UNITS",
                value = (summary?.totalUnitsConsumed ?: 0.0).fmtQty(),
                subtitle = "Meters & components drawn",
                icon = Icons.Default.ContentCut,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "CONSUMED VALUATION",
                value = viewModel.formatCurrency(summary?.totalConsumptionValuation ?: 0.0),
                subtitle = "Material cost absorbed",
                icon = Icons.Default.AttachMoney,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "FABRIC DRAW EVENTS",
                value = "${summary?.fabricEventsCount ?: 0}",
                subtitle = "Bespoke fabric issues",
                icon = Icons.Default.Description,
                valueColor = orangeText,
                iconTint = orangeText,
                iconBgColor = orangeBg
            )
        )
    }

    val columns = listOf(
        "Item Name" to 170.dp,
        "SKU" to 130.dp,
        "Consumed Qty" to 130.dp,
        "Total Value" to 130.dp,
        "Date" to 130.dp,
        "Classification" to 150.dp,
        "Warehouse" to 140.dp,
        "Cost Price" to 120.dp,
        "Craftsman" to 140.dp,
        "Usage Stream" to 150.dp,
        "Reason / Notes" to 160.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Material Consumption Report",
        sectionTitle = "Material Consumption Registry",
        searchQuery = query,
        onSearchQueryChange = viewModel::onMaterialConsumptionSearchQueryChange,
        searchPlaceholder = "Search by item, SKU or staff...",
        metrics = metrics,
        pagingState = paging,
        filteredItems = items,
        itemKey = { it.id },
        filterSections = sections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { applied ->
            sections = applied
            viewModel.applyMaterialConsumptionFilters(applied.selectedOf("Usage Stream"))
        },
        onClearAllFilters = {
            sections = sections.cleared()
            viewModel.clearMaterialConsumptionFilters()
        },
        onLoadMore = { viewModel.loadMaterialConsumptionReport(isLoadMore = true) },
        onShareClick = { },
        onExportClick = { },
        onClose = onClose,
        emptyMessage = "No consumption records found."
    ) { item ->
        Column {
            if (items.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.itemName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.sku.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text("${item.quantity.fmtQty()} ${item.unit}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.consumptionValue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.createdAt), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.materialType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.warehouse.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(item.costPrice), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.handledBy.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    ReportTablePillBadge(text = item.typeBadge.ifBlank { "PRODUCTION" })
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.reason.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

// =============================================================================
// 5. INVENTORY VALUATION REPORT
// =============================================================================

@Composable
fun InventoryValuationReportScreen(
    onClose: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val paging by viewModel.inventoryValuationPagingState.collectAsState()
    val items by viewModel.filteredInventoryValuationList.collectAsState()
    val query by viewModel.inventoryValuationSearchQuery.collectAsState()
    val summary by viewModel.inventoryValuationSummary.collectAsState()

    var sections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Margin",
                    options = listOf(
                        FilterOption("positive", "Positive"),
                        FilterOption("negative", "Negative"),
                        FilterOption("breakeven", "Breakeven")
                    )
                )
            )
        )
    }

    LaunchedEffect(Unit) { viewModel.loadInventoryValuationReport() }

    val activeFilterCount = remember(sections) { sections.activeCount() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "ASSET COST VALUE",
                value = viewModel.formatCurrency(summary?.totalAssetCostValue ?: 0.0),
                subtitle = "Total cost investment",
                icon = Icons.Default.Link,
                valueColor = Primary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "EXPECTED RETAIL REVENUE",
                value = viewModel.formatCurrency(summary?.totalRetailValue ?: 0.0),
                subtitle = "Total realizable sales",
                icon = Icons.Default.AttachMoney,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "POTENTIAL GROSS PROFIT",
                value = viewModel.formatCurrency(summary?.totalPotentialProfit ?: 0.0),
                subtitle = "Forecasted profit gain",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "OVERALL GROSS MARGIN",
                value = summary?.overallMargin ?: "0%",
                subtitle = "Across all stock units",
                icon = Icons.Default.Schedule,
                iconTint = orangeText,
                iconBgColor = orangeBg
            )
        )
    }

    val columns = listOf(
        "Item Name" to 170.dp,
        "SKU" to 130.dp,
        "Category" to 140.dp,
        "Stock Units" to 110.dp,
        "Cost Price" to 120.dp,
        "Retail Price" to 120.dp,
        "Asset Cost Value" to 140.dp,
        "Expected Retail" to 140.dp,
        "Gross Margin" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Inventory Valuation Report",
        sectionTitle = "Stock Valuation Ledger",
        searchQuery = query,
        onSearchQueryChange = viewModel::onInventoryValuationSearchQueryChange,
        searchPlaceholder = "Search by name, SKU or category...",
        metrics = metrics,
        pagingState = paging,
        filteredItems = items,
        itemKey = { it.id },
        filterSections = sections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { applied ->
            sections = applied
            viewModel.applyInventoryValuationFilters(applied.selectedOf("Margin"))
        },
        onClearAllFilters = {
            sections = sections.cleared()
            viewModel.clearInventoryValuationFilters()
        },
        onLoadMore = { viewModel.loadInventoryValuationReport(isLoadMore = true) },
        onShareClick = { },
        onExportClick = { },
        onClose = onClose,
        emptyMessage = "No valuation records found."
    ) { item ->
        val marginColor = when {
            item.potentialProfit > 0.0 -> greentext
            item.potentialProfit < 0.0 -> redText
            else -> TextPrimary
        }

        Column {
            if (items.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.name.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.sku.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 140.dp) {
                    ReportTablePillBadge(text = item.category.ifBlank { "Standard" }, bgColor = greenBg, textColor = greentext)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.currentStock.fmtQty(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(item.costPrice), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(item.sellingPrice), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.totalCostValue), fontSize = 13.sp, color = Primary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.totalRetailValue), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = greentext)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.marginPercent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = marginColor)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}