@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.sales.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PhoneInTalk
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
import com.cuso.tailor.model.report.LeadFollowupActivityItemDto
import com.cuso.tailor.model.report.LeadMasterRegisterItemDto
import com.cuso.tailor.model.report.LeadOverdueFollowupItemDto
import com.cuso.tailor.model.report.LeadSourcePerformanceItemDto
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
fun LeadMasterRegisterReportScreen(
    onClose: () -> Unit,
    onViewDetail: (LeadMasterRegisterItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.leadMasterSummary.collectAsState()
    val pagingState by viewModel.leadMasterPaging.collectAsState()
    val filteredList by viewModel.filteredLeadMasterList.collectAsState()
    val searchQuery by viewModel.leadMasterSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Lead Status",
                    options = listOf(
                        FilterOption("New", "New"),
                        FilterOption("Contacted", "Contacted"),
                        FilterOption("Qualified", "Qualified"),
                        FilterOption("Lost", "Lost")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Priority",
                    options = listOf(
                        FilterOption("Low", "Low"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("High", "High"),
                        FilterOption("Urgent", "Urgent")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadLeadMasterReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL LEADS",
                value = (summary?.totalLeads ?: 0).toString(),
                subtitle = "${summary?.activeLeads ?: 0} active pipeline",
                icon = Icons.Default.Group,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "CONVERTED LEADS",
                value = (summary?.convertedLeads ?: 0).toString(),
                subtitle = "${summary?.conversionRate ?: "0%"} conversion",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "LOST LEADS",
                value = (summary?.lostLeads ?: 0).toString(),
                subtitle = "Dropped enquiries",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "EST. BUDGET POOL",
                value = viewModel.formatCurrency(summary?.totalEstimatedBudget ?: 0.0),
                subtitle = "Total declared value",
                icon = Icons.Default.CurrencyRupee,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Lead Code" to 130.dp,
        "Prospect Name" to 170.dp,
        "Mobile" to 130.dp,
        "Branch" to 140.dp,
        "Source" to 120.dp,
        "Enquiry Type" to 130.dp,
        "Priority" to 110.dp,
        "Budget Range" to 130.dp,
        "Salesperson" to 140.dp,
        "Appointment" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Lead Master Register Report",
        sectionTitle = "Lead Enquiry Directory",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onLeadMasterSearchChange,
        searchPlaceholder = "Search by name, code, source or phone...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Lead Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val priorities = updated.find { it.title == "Priority" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyLeadMasterFilters(statuses, priorities)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearLeadMasterFilters()
        },
        onLoadMore = { viewModel.loadLeadMasterReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Lead master report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Lead master report export started") },
        onClose = onClose,
        emptyMessage = "No lead records found."
    ) { item: LeadMasterRegisterItemDto ->
        val (statusText, statusBg) = when (item.leadStatus.lowercase()) {
            "qualified", "converted" -> greentext to greenBg
            "lost", "junk" -> redText to redBg
            "new" -> Primary to primary_light
            else -> yellowText to yellowBg
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.leadCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.fullName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.mobileNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.branch.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.leadSource.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.enquiryType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.priorityLevel.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.budgetRange.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.appointmentStatus.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.leadStatus.ifBlank { "New" }, bgColor = statusBg, textColor = statusText)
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
fun LeadSourcePerformanceReportScreen(
    onClose: () -> Unit,
    onViewDetail: (LeadSourcePerformanceItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.leadSourceSummary.collectAsState()
    val pagingState by viewModel.leadSourcePaging.collectAsState()
    val filteredList by viewModel.filteredLeadSourceList.collectAsState()
    val searchQuery by viewModel.leadSourceSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadLeadSourcePerformanceReport() }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "LEAD CHANNELS",
                value = (summary?.totalSourcesCount ?: 0).toString(),
                subtitle = "Active acquisition sources",
                icon = Icons.Default.Campaign,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL LEADS",
                value = (summary?.totalAllLeads ?: 0).toString(),
                subtitle = "Across all channels",
                icon = Icons.Default.Group,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "CONVERTED",
                value = (summary?.totalAllConverted ?: 0).toString(),
                subtitle = "Won opportunities",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "OVERALL CONV. RATE",
                value = summary?.overallConversionRate ?: "0%",
                subtitle = "Channel efficiency",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Source Channel" to 170.dp,
        "Total Leads" to 120.dp,
        "Active Leads" to 120.dp,
        "Converted" to 110.dp,
        "Lost" to 100.dp,
        "Conversion Rate" to 130.dp,
        "Total Budget" to 130.dp,
        "Avg Budget" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Lead Source Performance & ROI Report",
        sectionTitle = "Source Conversion Breakdown",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onLeadSourceSearchChange,
        searchPlaceholder = "Search by source channel...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.sourceName },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onLeadSourceSearchChange("") },
        onLoadMore = {},
        onShareClick = { DynamicIslandManager.showSuccess("Lead source report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Lead source report export started") },
        onClose = onClose,
        emptyMessage = "No lead source metrics found."
    ) { item: LeadSourcePerformanceItemDto ->
        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.sourceName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.totalLeads.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.activeLeads.toString(), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.convertedLeads.toString(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.lostLeads.toString(), fontSize = 13.sp, color = redText)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.conversionRate, bgColor = greenBg, textColor = greentext)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.totalBudget), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.avgBudget), fontSize = 13.sp, color = TextSecondary)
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
fun LeadOverdueFollowupsReportScreen(
    onClose: () -> Unit,
    onViewDetail: (LeadOverdueFollowupItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.leadOverdueSummary.collectAsState()
    val pagingState by viewModel.leadOverduePaging.collectAsState()
    val filteredList by viewModel.filteredLeadOverdueList.collectAsState()
    val searchQuery by viewModel.leadOverdueSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Priority",
                    options = listOf(
                        FilterOption("Urgent", "Urgent"),
                        FilterOption("High", "High"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("Low", "Low")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadLeadOverdueReport(isLoadMore = false) }

    val overdueCount = summary?.totalOverdueCount ?: 0
    val urgentCount = summary?.urgentPriorityCount ?: 0
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL OVERDUE",
                value = overdueCount.toString(),
                subtitle = "Missed follow-ups",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "URGENT PRIORITY",
                value = urgentCount.toString(),
                subtitle = "Immediate action",
                icon = Icons.Default.PhoneInTalk,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "STANDARD OVERDUE",
                value = (overdueCount - urgentCount).coerceAtLeast(0).toString(),
                subtitle = "Regular priority",
                icon = Icons.Default.Group,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "SLA HEALTH",
                value = if (overdueCount == 0) "Clear" else "Delayed",
                subtitle = "Follow-up adherence",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = if (overdueCount == 0) greentext else redText,
                iconTint = if (overdueCount == 0) greentext else redText,
                iconBgColor = if (overdueCount == 0) greenBg else redBg
            )
        )
    }

    val columns = listOf(
        "Lead Code" to 130.dp,
        "Lead Name" to 170.dp,
        "Mobile" to 130.dp,
        "Branch" to 140.dp,
        "Source" to 120.dp,
        "Priority" to 110.dp,
        "Salesperson" to 140.dp,
        "Next Follow-up" to 150.dp,
        "Days Overdue" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Overdue Follow-ups Audit Report",
        sectionTitle = "Overdue Lead Follow-up Queue",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onLeadOverdueSearchChange,
        searchPlaceholder = "Search by lead name or code...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val priorities = updated.find { it.title == "Priority" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyLeadOverdueFilters(priorities)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearLeadOverdueFilters()
        },
        onLoadMore = { viewModel.loadLeadOverdueReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Overdue follow-ups report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Overdue follow-ups report export started") },
        onClose = onClose,
        emptyMessage = "No overdue follow-ups found."
    ) { item: LeadOverdueFollowupItemDto ->
        val dueDateFormatted = buildString {
            append(viewModel.formatDate(item.nextFollowUpDate))
            if (!item.nextFollowUpTime.isNullOrBlank()) {
                append(" • ${item.nextFollowUpTime}")
            }
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.leadCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.fullName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.mobileNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.branch.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.leadSource.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.priorityLevel.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 150.dp) {
                    Text(dueDateFormatted, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = "${item.daysOverdue}d Overdue", bgColor = redBg, textColor = redText)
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
fun LeadFollowupActivityReportScreen(
    onClose: () -> Unit,
    onViewDetail: (LeadFollowupActivityItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.leadActivitySummary.collectAsState()
    val pagingState by viewModel.leadActivityPaging.collectAsState()
    val filteredList by viewModel.filteredLeadActivityList.collectAsState()
    val searchQuery by viewModel.leadActivitySearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Channel",
                    options = listOf(
                        FilterOption("Call", "Call"),
                        FilterOption("Whatsapp", "WhatsApp"),
                        FilterOption("Appointment", "Appointment"),
                        FilterOption("Email", "Email")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadLeadActivityReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ACTIVITIES",
                value = (summary?.totalActivities ?: 0).toString(),
                subtitle = "Logged interactions",
                icon = Icons.Default.EventAvailable,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "CALLS / WHATSAPP",
                value = "${summary?.callsCount ?: 0} / ${summary?.whatsAppCount ?: 0}",
                subtitle = "${summary?.emailsCount ?: 0} emails sent",
                icon = Icons.Default.PhoneInTalk,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "APPOINTMENTS",
                value = (summary?.appointmentsCount ?: 0).toString(),
                subtitle = "Scheduled visits",
                icon = Icons.Default.EventAvailable,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "QUALIFIED",
                value = (summary?.qualifiedCount ?: 0).toString(),
                subtitle = "Progressed leads",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            )
        )
    }

    val columns = listOf(
        "Lead Code" to 130.dp,
        "Lead Name" to 170.dp,
        "Mobile" to 130.dp,
        "Source" to 120.dp,
        "Channel" to 130.dp,
        "Follow-Up Date" to 150.dp,
        "Next Follow-Up" to 150.dp,
        "Logged By" to 140.dp,
        "Remarks" to 160.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Follow-up Activity Register Report",
        sectionTitle = "Interaction & Activity Log",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onLeadActivitySearchChange,
        searchPlaceholder = "Search by lead, code or channel...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val channels = updated.find { it.title == "Channel" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyLeadActivityFilters(channels)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearLeadActivityFilters()
        },
        onLoadMore = { viewModel.loadLeadActivityReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Follow-up activity report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Follow-up activity report export started") },
        onClose = onClose,
        emptyMessage = "No follow-up activities recorded."
    ) { item: LeadFollowupActivityItemDto ->
        val followUpFormatted = buildString {
            append(viewModel.formatDate(item.followUpDate))
            if (!item.followUpTime.isNullOrBlank()) {
                append(" • ${item.followUpTime}")
            }
        }
        val nextFollowUpFormatted = buildString {
            append(viewModel.formatDate(item.nextFollowUpDate))
            if (!item.nextFollowUpTime.isNullOrBlank()) {
                append(" • ${item.nextFollowUpTime}")
            }
        }
        val (statusText, statusBg) = when (item.status.lowercase()) {
            "qualified", "converted", "completed" -> greentext to greenBg
            "lost", "missed", "cancelled" -> redText to redBg
            else -> Primary to primary_light
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.leadCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.fullName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.mobileNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.leadSource.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.followUpType.ifBlank { "Call" }, bgColor = primary_light, textColor = Primary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(followUpFormatted, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(nextFollowUpFormatted, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.loggedBy.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.remarks.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Completed" }, bgColor = statusBg, textColor = statusText)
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