@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.marketing.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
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
import com.cuso.tailor.model.report.CampaignPerformanceItemDto
import com.cuso.tailor.model.report.ChannelPerformanceItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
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

// =============================================================================
// 1. CAMPAIGN PERFORMANCE & ROI REPORT
// =============================================================================

@Composable
fun CampaignPerformanceReportScreen(
    onClose: () -> Unit,
    onViewDetail: (CampaignPerformanceItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.campaignPerfSummary.collectAsState()
    val pagingState by viewModel.campaignPerfPaging.collectAsState()
    val filteredList by viewModel.filteredCampaignPerfList.collectAsState()
    val searchQuery by viewModel.campaignPerfSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Active", "Active"),
                        FilterOption("Paused", "Paused"),
                        FilterOption("Completed", "Completed")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Platform",
                    options = listOf(
                        FilterOption("Meta", "Meta"),
                        FilterOption("Google", "Google"),
                        FilterOption("Instagram", "Instagram")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { s -> s.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadCampaignPerformanceReport(isLoadMore = false)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CAMPAIGNS",
                value = (summary?.totalCampaigns ?: 0).toString(),
                subtitle = "Active marketing initiatives",
                icon = Icons.Default.Share,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL AD SPEND",
                value = viewModel.formatCurrency(summary?.totalActualSpend ?: 0.0),
                subtitle = "Budget: ${viewModel.formatCurrency(summary?.totalBudgetAllocated ?: 0.0)}",
                icon = Icons.Default.CurrencyRupee,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "ATTRIBUTED REVENUE",
                value = viewModel.formatCurrency(summary?.totalAttributedRevenue ?: 0.0),
                subtitle = "${summary?.totalConversionsCount ?: 0} orders generated",
                icon = Icons.Default.Inventory2,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "OVERALL CAMPAIGN ROI",
                value = summary?.overallRoi?.ifBlank { "0%" } ?: "0%",
                subtitle = "${summary?.totalClicksCount ?: 0} ad clicks tracked",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Campaign Code" to 130.dp,
        "Campaign Name" to 170.dp,
        "Platform" to 120.dp,
        "Channel Type" to 130.dp,
        "Budget" to 130.dp,
        "Spend" to 130.dp,
        "Revenue" to 130.dp,
        "ROAS" to 100.dp,
        "ROI %" to 100.dp,
        "Net Profit" to 130.dp,
        "Clicks" to 100.dp,
        "Conversions" to 110.dp,
        "Start Date" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Campaign Performance & ROI Report",
        sectionTitle = "Campaign ROI Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onCampaignPerfSearchChange,
        searchPlaceholder = "Search by campaign name, code or platform...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { it.campaignCode } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val platforms = updated.find { it.title == "Platform" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyCampaignPerfFilters(statuses, platforms)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearCampaignPerfFilters()
        },
        onLoadMore = { viewModel.loadCampaignPerformanceReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Campaign ROI report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Campaign ROI report export started") },
        onClose = onClose,
        emptyMessage = "No campaign performance records found."
    ) { item: CampaignPerformanceItemDto ->
        val isActive = item.statusBadge.equals("active", ignoreCase = true)
        val isNegativeRoi = item.netProfit < 0 || item.roiPercent.startsWith("-")

        val (badgeTextColor, badgeBgColor) = if (isActive) greentext to greenBg else Primary to primary_light

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.campaignCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.campaignName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.platform.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.channelType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.budget), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.spend), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.revenue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.roas.ifBlank { "0x" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 100.dp) {
                    Text(
                        text = item.roiPercent.ifBlank { "0%" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isNegativeRoi) redText else greentext
                    )
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.netProfit),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.netProfit < 0) redText else greentext
                    )
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.clicks.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.conversions.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.startDate), fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = viewModel.formatStatusLabel(item.statusBadge), bgColor = badgeBgColor, textColor = badgeTextColor)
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

// =============================================================================
// 2. MARKETING CHANNEL PERFORMANCE REPORT
// =============================================================================

@Composable
fun ChannelPerformanceReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ChannelPerformanceItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.channelPerfSummary.collectAsState()
    val pagingState by viewModel.channelPerfPaging.collectAsState()
    val filteredList by viewModel.filteredChannelPerfList.collectAsState()
    val searchQuery by viewModel.channelPerfSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Platform",
                    options = listOf(
                        FilterOption("Meta", "Meta"),
                        FilterOption("Google", "Google"),
                        FilterOption("Instagram", "Instagram"),
                        FilterOption("Multichannel", "Multichannel")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { s -> s.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadChannelPerformanceReport(isLoadMore = false)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CHANNELS",
                value = (summary?.totalChannels ?: 0).toString(),
                subtitle = "Active acquisition sources",
                icon = Icons.Default.Hub,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ACQUIRED CUSTOMERS",
                value = (summary?.totalAcquiredCustomers ?: 0).toString(),
                subtitle = "Attributed signups",
                icon = Icons.Default.Group,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "TOTAL ORDERS",
                value = (summary?.totalOrders ?: 0).toString(),
                subtitle = "Channel conversions",
                icon = Icons.Default.ShoppingBag,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "CHANNEL REVENUE",
                value = viewModel.formatCurrency(summary?.totalChannelRevenue ?: 0.0),
                subtitle = "Gross attributed sales",
                icon = Icons.Default.CurrencyRupee,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            )
        )
    }

    val columns = listOf(
        "Channel Name" to 170.dp,
        "Platform" to 130.dp,
        "Acquired Customers" to 140.dp,
        "Total Orders" to 120.dp,
        "Channel Revenue" to 140.dp,
        "Avg Order Value" to 140.dp,
        "Avg CLV" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Marketing Channel Performance Report",
        sectionTitle = "Channel Attribution Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onChannelPerfSearchChange,
        searchPlaceholder = "Search by channel name or platform...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { "${it.channelName}_${it.platform}" } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val platforms = updated.find { it.title == "Platform" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyChannelPerfFilters(platforms)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearChannelPerfFilters()
        },
        onLoadMore = { viewModel.loadChannelPerformanceReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Channel performance report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Channel performance report export started") },
        onClose = onClose,
        emptyMessage = "No channel performance records found."
    ) { item: ChannelPerformanceItemDto ->
        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.channelName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.platform.ifBlank { "Multichannel" }, bgColor = primary_light, textColor = Primary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.acquiredCustomers.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.totalOrders.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.revenue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.avgOrderValue), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.avgClv), fontSize = 13.sp, color = TextSecondary)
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