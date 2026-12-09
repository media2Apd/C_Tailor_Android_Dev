@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.security.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonOutline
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
import com.cuso.tailor.model.report.SecurityAccessReportItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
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
import androidx.compose.material3.Text

@Composable
fun AccessActivityReportScreen(
    onClose: () -> Unit,
    onAuditLogClick: (SecurityAccessReportItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.securityAccessSummary.collectAsState()
    val pagingState by viewModel.securityAccessPagingState.collectAsState()
    val filteredList by viewModel.filteredSecurityAccessList.collectAsState()
    val searchQuery by viewModel.securityAccessSearchQuery.collectAsState()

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
                    title = "Security Flag",
                    options = listOf(
                        FilterOption("suspicious_only", "Security Flagged Only")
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
        viewModel.loadSecurityAccessReport()
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ACCESS EVENTS",
                value = (summary?.totalAccessEvents ?: 0).toString(),
                subtitle = "All login attempts",
                icon = Icons.Default.PersonOutline,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "SUCCESSFUL LOGINS",
                value = (summary?.successfulLogins ?: 0).toString(),
                subtitle = "Authorized sessions",
                icon = Icons.Default.HowToReg,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "FAILED LOGINS",
                value = (summary?.failedLogins ?: 0).toString(),
                subtitle = "Password/auth errors",
                icon = Icons.Default.LockOpen,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "BREACH / ESCALATION",
                value = (summary?.unauthorizedBreaches ?: 0).toString(),
                subtitle = "Suspicious IP / privilege",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "User Account" to 150.dp,
        "Event Type" to 140.dp,
        "Origin IP" to 130.dp,
        "Location" to 140.dp,
        "Action Detail" to 170.dp,
        "Client App" to 170.dp,
        "Timestamp" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Access & Permission Activity Report",
        subtitle = "Chronological audit of member authentications, privilege boundary transitions, failed login attempts, and suspicious access",
        sectionTitle = "Authentication & Activity Log",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSecurityAccessSearchQueryChange,
        searchPlaceholder = "Search by account, IP, event or action...",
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
            val suspiciousOnly = updated.find { it.title == "Security Flag" }
                ?.options?.any { it.id == "suspicious_only" && it.isSelected } ?: false
            viewModel.applySecurityAccessFilters(severities, suspiciousOnly)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearSecurityAccessFilters()
        },
        onLoadMore = viewModel::loadMoreSecurityAccess,
        onShareClick = { DynamicIslandManager.showSuccess("Access activity report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Access activity report export started") },
        onClose = onClose,
        emptyMessage = "No access activity records found."
    ) { item: SecurityAccessReportItemDto ->
        val badgeTextColor = if (item.isSuspicious) redText else greentext
        val badgeBgColor = if (item.isSuspicious) redBg else greenBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 150.dp) {
                    Text(item.user.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.eventType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.ipAddress.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.location.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.actionDetail.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.deviceAgent.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.createdAt), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.statusBadge.ifBlank { "Normal" }, bgColor = badgeBgColor, textColor = badgeTextColor)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "Audit Log",
                            icon = Icons.Default.Visibility,
                            onClick = { onAuditLogClick(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}