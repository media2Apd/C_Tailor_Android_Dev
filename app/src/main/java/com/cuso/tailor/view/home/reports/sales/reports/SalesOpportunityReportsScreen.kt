@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.sales.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkOutline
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
import com.cuso.tailor.model.report.OpportunityClosingAlertItemDto
import com.cuso.tailor.model.report.OpportunityMasterRegisterItemDto
import com.cuso.tailor.model.report.OpportunityStageFunnelItemDto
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
fun OpportunityMasterRegisterReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OpportunityMasterRegisterItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.oppMasterSummary.collectAsState()
    val pagingState by viewModel.oppMasterPaging.collectAsState()
    val filteredList by viewModel.filteredOppMasterList.collectAsState()
    val searchQuery by viewModel.oppMasterSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Deal Status",
                    options = listOf(
                        FilterOption("Active", "Active"),
                        FilterOption("Won", "Won"),
                        FilterOption("Lost", "Lost")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadOppMasterReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL DEALS",
                value = (summary?.totalDealsCount ?: 0).toString(),
                subtitle = "${summary?.activeDealsCount ?: 0} active deals",
                icon = Icons.Default.WorkOutline,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "PIPELINE VALUE",
                value = viewModel.formatCurrency(summary?.totalPipelineValue ?: 0.0),
                subtitle = "Weighted: ${viewModel.formatCurrency(summary?.weightedForecastValue ?: 0.0)}",
                icon = Icons.Default.AttachMoney,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "WON DEALS",
                value = (summary?.wonDealsCount ?: 0).toString(),
                subtitle = "${viewModel.formatCurrency(summary?.wonDealsValue ?: 0.0)} won",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "WIN RATE",
                value = summary?.winRate ?: "0%",
                subtitle = "${summary?.closingIn7DaysCount ?: 0} closing in 7d",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Opportunity Code" to 140.dp,
        "Deal Name" to 170.dp,
        "Client Name" to 150.dp,
        "Client Phone" to 130.dp,
        "Estimated Value" to 130.dp,
        "Stage Name" to 130.dp,
        "Probability" to 110.dp,
        "Salesperson" to 140.dp,
        "Expected Close" to 130.dp,
        "Sales Order Code" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Opportunity Pipeline Master Register",
        sectionTitle = "Opportunity Deal Directory",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onOppMasterSearchChange,
        searchPlaceholder = "Search by code, deal name, client or stage...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Deal Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyOppMasterFilters(statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearOppMasterFilters()
        },
        onLoadMore = { viewModel.loadOppMasterReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Opportunity register ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Opportunity register export started") },
        onClose = onClose,
        emptyMessage = "No opportunities found."
    ) { item: OpportunityMasterRegisterItemDto ->
        val (statusText, statusBg) = when (item.status.lowercase()) {
            "won", "active" -> greentext to greenBg
            "lost" -> redText to redBg
            else -> yellowText to yellowBg
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.opportunityCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.name.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.clientPhone.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.estimatedValue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.stageName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.probability.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.expectedClosingDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesOrderCode.orEmpty().ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Active" }, bgColor = statusBg, textColor = statusText)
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
fun OpportunityStageFunnelReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OpportunityStageFunnelItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.oppFunnelSummary.collectAsState()
    val pagingState by viewModel.oppFunnelPaging.collectAsState()
    val filteredList by viewModel.filteredOppFunnelList.collectAsState()
    val searchQuery by viewModel.oppFunnelSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadOppStageFunnelReport() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "PIPELINE STAGES",
                value = (summary?.totalStagesCount ?: 0).toString(),
                subtitle = "Configured funnel steps",
                icon = Icons.Default.FilterList,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL DEALS",
                value = (summary?.totalDeals ?: 0).toString(),
                subtitle = "Active in funnel",
                icon = Icons.Default.WorkOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "PIPELINE VALUE",
                value = viewModel.formatCurrency(summary?.totalPipelineValue ?: 0.0),
                subtitle = "Gross stage volume",
                icon = Icons.Default.AttachMoney,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "WEIGHTED FORECAST",
                value = viewModel.formatCurrency(summary?.totalWeightedValue ?: 0.0),
                subtitle = "Probability adjusted",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Stage Code" to 130.dp,
        "Stage Name" to 170.dp,
        "Display Order" to 110.dp,
        "Deals Count" to 110.dp,
        "Converted Count" to 110.dp,
        "Probability" to 110.dp,
        "Total Stage Value" to 140.dp,
        "Weighted Value" to 140.dp,
        "Pipeline Share" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Opportunity Stage Funnel & Forecast",
        sectionTitle = "Funnel Stage Breakdown",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onOppFunnelSearchChange,
        searchPlaceholder = "Search by stage name or code...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onOppFunnelSearchChange("") },
        onLoadMore = {},
        onShareClick = { DynamicIslandManager.showSuccess("Stage funnel report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Stage funnel report export started") },
        onClose = onClose,
        emptyMessage = "No stage funnel data found."
    ) { item: OpportunityStageFunnelItemDto ->
        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.stageCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.stageName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.displayOrder.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.dealsCount.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.convertedCount.toString(), fontSize = 13.sp, color = greentext)
                }

                ReportTableCell(width = 110.dp) {
                    Text("${item.probability}%", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.totalStageValue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.weightedValue), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.percentOfPipeline, bgColor = primary_light, textColor = Primary)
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
fun OpportunityClosingAlertsReportScreen(
    onClose: () -> Unit,
    onViewDetail: (OpportunityClosingAlertItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.oppAlertsSummary.collectAsState()
    val pagingState by viewModel.oppAlertsPaging.collectAsState()
    val filteredList by viewModel.filteredOppAlertsList.collectAsState()
    val searchQuery by viewModel.oppAlertsSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Urgency",
                    options = listOf(FilterOption("overdue_only", "Overdue Deals Only")),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadOppClosingAlertsReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "ALERT DEALS",
                value = (summary?.totalAlertDeals ?: 0).toString(),
                subtitle = "Requiring attention",
                icon = Icons.Default.WarningAmber,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "AT-RISK VALUE",
                value = viewModel.formatCurrency(summary?.atRiskValue ?: 0.0),
                subtitle = "Deal value exposed",
                icon = Icons.Default.AttachMoney,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "OVERDUE DEALS",
                value = (summary?.overdueDealsCount ?: 0).toString(),
                subtitle = "Past expected close",
                icon = Icons.Default.Schedule,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "CLOSING SOON",
                value = (summary?.closingSoonCount ?: 0).toString(),
                subtitle = "Due within 7 days",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            )
        )
    }

    val columns = listOf(
        "Opportunity Code" to 140.dp,
        "Deal Name" to 170.dp,
        "Client Name" to 150.dp,
        "Estimated Value" to 130.dp,
        "Stage Name" to 130.dp,
        "Probability" to 110.dp,
        "Salesperson" to 140.dp,
        "Expected Close" to 130.dp,
        "Urgency Status" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Closing Soon & Overdue Deals Report",
        sectionTitle = "Urgent Deal Watchlist",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onOppAlertsSearchChange,
        searchPlaceholder = "Search by deal, code or client...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val overdueOnly = updated.find { it.title == "Urgency" }?.options?.any { it.id == "overdue_only" && it.isSelected } ?: false
            viewModel.applyOppAlertsFilters(overdueOnly)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearOppAlertsFilters()
        },
        onLoadMore = { viewModel.loadOppClosingAlertsReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Closing alerts report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Closing alerts report export started") },
        onClose = onClose,
        emptyMessage = "No closing alert deals found."
    ) { item: OpportunityClosingAlertItemDto ->
        val badgeTextColor = if (item.isOverdue) redText else yellowText
        val badgeBgColor = if (item.isOverdue) redBg else yellowBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.opportunityCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.name.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.estimatedValue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.stageName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.probability.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.expectedClosingDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = item.urgencyStatus.ifBlank { "Alert" }, bgColor = badgeBgColor, textColor = badgeTextColor)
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