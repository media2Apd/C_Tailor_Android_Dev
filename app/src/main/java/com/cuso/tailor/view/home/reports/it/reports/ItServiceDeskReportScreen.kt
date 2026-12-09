@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.it.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Schedule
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
import com.cuso.tailor.model.report.ItServiceDeskReportItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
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
fun ItServiceDeskReportScreen(
    onClose: () -> Unit,
    onViewTicketAudit: (ItServiceDeskReportItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.itServiceDeskSummary.collectAsState()
    val pagingState by viewModel.itServiceDeskPagingState.collectAsState()
    val filteredList by viewModel.filteredItServiceDeskList.collectAsState()
    val searchQuery by viewModel.itServiceDeskSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Ticket Status",
                    options = listOf(
                        FilterOption("Open", "Open"),
                        FilterOption("In Progress", "In Progress"),
                        FilterOption("Resolved", "Resolved"),
                        FilterOption("Closed", "Closed")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Priority",
                    options = listOf(
                        FilterOption("Low", "Low"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("High", "High"),
                        FilterOption("Critical", "Critical")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "SLA Milestone",
                    options = listOf(
                        FilterOption("ON TRACK", "On Track"),
                        FilterOption("BREACHED", "Breached")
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
        viewModel.loadItServiceDeskReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL TICKETS",
                value = (summary?.totalTickets ?: 0).toString(),
                subtitle = "Logged requests",
                icon = Icons.Default.HeadsetMic,
                valueColor = TextPrimary,
                subtitleColor = mutedText,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "OPEN / IN PROGRESS",
                value = (summary?.openTicketsCount ?: 0).toString(),
                subtitle = "${summary?.criticalHighCount ?: 0} critical/high priority",
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "SLA COMPLIANCE",
                value = summary?.slaComplianceRate ?: "0%",
                subtitle = "${summary?.resolvedTicketsCount ?: 0} resolved tickets",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = mutedText,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "SLA BREACHED",
                value = (summary?.slaBreachedCount ?: 0).toString(),
                subtitle = "Overdue resolutions",
                icon = Icons.Default.ErrorOutline,
                valueColor = redText,
                subtitleColor = mutedText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Ticket ID" to 130.dp,
        "Subject" to 170.dp,
        "Requester" to 150.dp,
        "Department" to 140.dp,
        "Category" to 130.dp,
        "Priority" to 110.dp,
        "Assigned Tech" to 150.dp,
        "Linked Asset" to 150.dp,
        "SLA Milestone" to 130.dp,
        "Target SLA" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "IT Service Desk Report",
        subtitle = null,
        sectionTitle = "Service Desk Ticket Registry",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onItServiceDeskSearchQueryChange,
        searchPlaceholder = "Search by ticket ID, subject, requester or tech...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Ticket Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val priorities = updated.find { it.title == "Priority" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val slaStatuses = updated.find { it.title == "SLA Milestone" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyItServiceDeskFilters(statuses, priorities, slaStatuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearItServiceDeskFilters()
        },
        onLoadMore = viewModel::loadMoreItServiceDesk,
        onShareClick = { DynamicIslandManager.showSuccess("IT service desk report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("IT service desk report export started") },
        onClose = onClose,
        emptyMessage = "No service desk tickets found."
    ) { item: ItServiceDeskReportItemDto ->
        val (statusTextColor, statusBgColor) = when (item.statusBadge.lowercase()) {
            "open", "resolved", "closed" -> greentext to greenBg
            "in progress" -> yellowText to yellowBg
            else -> redText to redBg
        }
        val (slaTextColor, slaBgColor) = if (item.slaStatus.contains("breach", ignoreCase = true)) {
            redText to redBg
        } else {
            greentext to greenBg
        }
        val priorityColor = when (item.priority.lowercase()) {
            "critical", "high" -> redText
            "medium" -> yellowText
            else -> TextPrimary
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.ticketId.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.subject.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.requesterName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.requesterDept.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.category.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(
                        text = item.priority.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = priorityColor
                    )
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.technician.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.relatedAsset.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.slaStatus.ifBlank { "ON TRACK" }, bgColor = slaBgColor, textColor = slaTextColor)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.targetResolutionTime), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.statusBadge.ifBlank { "—" }, bgColor = statusBgColor, textColor = statusTextColor)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Ticket Audit",
                            icon = Icons.Default.Visibility,
                            onClick = { onViewTicketAudit(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}