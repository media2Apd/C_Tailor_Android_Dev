@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.security.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsNone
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
import com.cuso.tailor.model.report.SecurityIncidentReportItemDto
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.badgeGrey
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.mutedText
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
fun SecurityIncidentsReportScreen(
    onClose: () -> Unit,
    onViewDetail: (SecurityIncidentReportItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.securityIncidentSummary.collectAsState()
    val pagingState by viewModel.securityIncidentsPagingState.collectAsState()
    val filteredList by viewModel.filteredSecurityIncidentsList.collectAsState()
    val searchQuery by viewModel.securityIncidentSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Severity",
                    options = listOf(
                        FilterOption("LOW", "Low"),
                        FilterOption("MEDIUM", "Medium"),
                        FilterOption("HIGH", "High"),
                        FilterOption("CRITICAL", "Critical")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("open", "Open"),
                        FilterOption("resolved", "Resolved"),
                        FilterOption("closed", "Closed")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Alert Trigger",
                    options = listOf(
                        FilterOption("alerts_only", "Triggered Alerts Only")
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
        viewModel.loadSecurityIncidentsReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL",
                value = (summary?.totalIncidents ?: 0).toString(),
                subtitle = "All logs",
                icon = Icons.Default.Info,
                valueColor = TextPrimary,
                subtitleColor = mutedText,
                iconTint = mutedText,
                iconBgColor = badgeGrey
            ),
            ReportMetricSpec(
                label = "HIGH SEV",
                value = (summary?.criticalHighSeverity ?: 0).toString(),
                subtitle = "Critical",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "RESOLUTION",
                value = summary?.resolutionRate ?: "0%",
                subtitle = "Closed",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "OPEN",
                value = (summary?.openUnresolved ?: 0).toString(),
                subtitle = "${summary?.alertTriggered ?: 0} alerts",
                icon = Icons.Default.NotificationsNone,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Alert Code" to 140.dp,
        "Event Type" to 140.dp,
        "Target Account" to 150.dp,
        "Severity" to 110.dp,
        "IP Address" to 130.dp,
        "Geo Location" to 130.dp,
        "Device / Client" to 160.dp,
        "Timestamp" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Security Incidents & Alerts Report",
        subtitle = null,
        sectionTitle = "Incident Telemetry Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSecurityIncidentSearchQueryChange,
        searchPlaceholder = "Search by alert code, user, IP or event...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val severities = updated.find { it.title == "Severity" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val statuses = updated.find { it.title == "Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val alertsOnly = updated.find { it.title == "Alert Trigger" }
                ?.options?.any { it.id == "alerts_only" && it.isSelected } ?: false
            viewModel.applySecurityIncidentFilters(severities, statuses, alertsOnly)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearSecurityIncidentFilters()
        },
        onLoadMore = viewModel::loadMoreSecurityIncidents,
        onShareClick = { DynamicIslandManager.showSuccess("Security incidents report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Security incidents report export started") },
        onClose = onClose,
        emptyMessage = "No security incidents found."
    ) { item: SecurityIncidentReportItemDto ->
        val isOpen = item.status.equals("open", ignoreCase = true)
        val badgeTextColor = if (isOpen) yellowText else greentext
        val badgeBgColor = if (isOpen) yellowBg else greenBg
        val severityColor = when (item.severity.uppercase()) {
            "CRITICAL", "HIGH" -> redText
            "MEDIUM" -> yellowText
            else -> TextPrimary
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.alertCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.eventType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.user.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.severity.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = severityColor)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.ipAddress.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.location.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.userAgent.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.createdAt), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Open" }, bgColor = badgeBgColor, textColor = badgeTextColor)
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