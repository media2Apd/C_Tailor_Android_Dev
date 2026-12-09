@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.security.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Hub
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
import com.cuso.tailor.model.report.SecurityApiIntegrationReportItemDto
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
fun ApiIntegrationSecurityReportScreen(
    onClose: () -> Unit,
    onViewDetail: (SecurityApiIntegrationReportItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.securityApiIntegrationSummary.collectAsState()
    val pagingState by viewModel.securityApiIntegrationsPagingState.collectAsState()
    val filteredList by viewModel.filteredSecurityApiIntegrationsList.collectAsState()
    val searchQuery by viewModel.securityApiIntegrationSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Connection Status",
                    options = listOf(
                        FilterOption("Connected", "Connected"),
                        FilterOption("Error", "Error"),
                        FilterOption("Disconnected", "Disconnected")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Category",
                    options = listOf(
                        FilterOption("REST API", "REST API"),
                        FilterOption("Webhook", "Webhook")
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
        viewModel.loadSecurityApiIntegrationsReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL INTEGRATIONS",
                value = (summary?.totalIntegrations ?: 0).toString(),
                subtitle = "All configured keys",
                icon = Icons.Default.Hub,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "CONNECTED & HEALTHY",
                value = (summary?.connectedActiveCount ?: 0).toString(),
                subtitle = "Live connections",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "FAILED / DISRUPTED",
                value = (summary?.failedErrorCount ?: 0).toString(),
                subtitle = "Requires attention",
                icon = Icons.Default.ErrorOutline,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "DELIVERY SUCCESS SLA",
                value = summary?.avgDeliverySuccessRate ?: "0%",
                subtitle = "Avg latency: ${summary?.avgLatency ?: "0ms"}",
                icon = Icons.AutoMirrored.Filled.ShowChart,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Integration Name" to 170.dp,
        "Category" to 130.dp,
        "Auth Type" to 120.dp,
        "Success Rate" to 120.dp,
        "Latency" to 100.dp,
        "Rate Limit" to 120.dp,
        "Admin Owner" to 140.dp,
        "Last Sync" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "API & Integration Security Report",
        subtitle = null,
        sectionTitle = "API & Webhook Gateway Directory",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSecurityApiIntegrationSearchQueryChange,
        searchPlaceholder = "Search by integration, category or owner...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Connection Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val categories = updated.find { it.title == "Category" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applySecurityApiIntegrationFilters(statuses, categories)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearSecurityApiIntegrationFilters()
        },
        onLoadMore = viewModel::loadMoreSecurityApiIntegrations,
        onShareClick = { DynamicIslandManager.showSuccess("API security report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("API security report export started") },
        onClose = onClose,
        emptyMessage = "No API integrations found."
    ) { item: SecurityApiIntegrationReportItemDto ->
        val (statusTextColor, statusBgColor) = when (item.status.lowercase()) {
            "connected", "active" -> greentext to greenBg
            "error", "failed", "disconnected" -> redText to redBg
            else -> yellowText to yellowBg
        }
        val lastSyncDate = viewModel.formatDate(item.lastSync ?: item.createdAt)

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.name.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.category.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.authType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.deliverySuccessRate.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.latency.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.rateLimitUsage.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.createdBy.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(lastSyncDate, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Connected" }, bgColor = statusBgColor, textColor = statusTextColor)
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