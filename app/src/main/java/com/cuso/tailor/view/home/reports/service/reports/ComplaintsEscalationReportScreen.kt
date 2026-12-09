@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.service.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.model.service.ComplaintEscalationItemDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.ReportViewModel
import androidx.compose.material3.Text

@Composable
fun ComplaintsEscalationReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ComplaintEscalationItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.complaintsSummary.collectAsState()
    val pagingState by viewModel.complaintsPaging.collectAsState()
    val filteredList by viewModel.filteredComplaintsList.collectAsState()
    val searchQuery by viewModel.complaintsSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Severity",
                    options = listOf(
                        FilterOption("Critical", "Critical"),
                        FilterOption("High", "High"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("Low", "Low")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Open", "Open"),
                        FilterOption("In Progress", "In Progress"),
                        FilterOption("Resolved", "Resolved")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Flags",
                    options = listOf(FilterOption("breached_only", "SLA Breached Only")),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) { viewModel.loadComplaintsReport() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL COMPLAINTS",
                value = (summary?.totalComplaints ?: 0).toString(),
                subtitle = "${summary?.openComplaints ?: 0} currently open",
                icon = Icons.Default.Report,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "RESOLUTION RATE",
                value = summary?.resolutionRate ?: "0%",
                subtitle = "${summary?.resolvedComplaints ?: 0} resolved",
                subtitleColor = greentext,
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "SLA BREACHED",
                value = (summary?.slaBreachedCount ?: 0).toString(),
                subtitle = "Past resolution deadline",
                subtitleColor = redText,
                icon = Icons.Default.Timer,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "CRITICAL / HIGH",
                value = "${summary?.severityBreakdown?.critical ?: 0} / ${summary?.severityBreakdown?.high ?: 0}",
                subtitle = "Escalation priority",
                icon = Icons.Default.ErrorOutline,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Complaint Code" to 140.dp,
        "Customer Name" to 160.dp,
        "Customer Phone" to 130.dp,
        "Garment Name" to 150.dp,
        "Complaint Category" to 150.dp,
        "Severity" to 110.dp,
        "Complaint Title" to 160.dp,
        "SLA Status" to 120.dp,
        "Target Date" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Complaints & Escalation Report",
        subtitle = null,
        sectionTitle = "Complaint Escalation Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onComplaintsSearchChange,
        searchPlaceholder = "Search by complaint, garment or customer...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.complaintId.ifBlank { it.complaintCode } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val sev = updated.find { it.title == "Severity" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val st = updated.find { it.title == "Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val breached = updated.find { it.title == "Flags" }
                ?.options?.any { it.id == "breached_only" && it.isSelected } ?: false
            viewModel.applyComplaintsFilters(sev, st, breached)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearComplaintsFilters()
        },
        onLoadMore = { viewModel.loadComplaintsReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Complaints report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Complaints report export started") },
        onClose = onClose,
        emptyMessage = "No complaints or escalations found."
    ) { item: ComplaintEscalationItemDto ->
        val isResolved = item.status.equals("Resolved", true)
        val badgeText = if (isResolved) greentext else if (item.slaBreached) redText else yellowText
        val badgeBg = if (isResolved) greenBg else if (item.slaBreached) redBg else yellowBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.complaintCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.customerName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.customerPhone.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.garmentName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.complaintCategory.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(
                        text = item.severity.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.severity.equals("Critical", true)) redText else TextPrimary
                    )
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.complaintTitle.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(
                        text = if (item.slaBreached) "Breached" else "Within SLA",
                        bgColor = if (item.slaBreached) redBg else greenBg,
                        textColor = if (item.slaBreached) redText else greentext
                    )
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.targetResolutionDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Open" }, bgColor = badgeBg, textColor = badgeText)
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