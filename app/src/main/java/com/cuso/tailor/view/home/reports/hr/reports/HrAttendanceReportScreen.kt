@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.hr.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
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
import com.cuso.tailor.model.report.AttendanceRecordDto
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

@Composable
fun AttendanceReportScreen(
    onClose: () -> Unit,
    onViewDetail: (AttendanceRecordDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val analytics by viewModel.attendanceAnalytics.collectAsState()
    val pagingState by viewModel.attendancePagingState.collectAsState()
    val filteredList by viewModel.filteredAttendanceList.collectAsState()
    val searchQuery by viewModel.attendanceSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Attendance Status",
                    options = listOf(
                        FilterOption("present", "Present"),
                        FilterOption("absent", "Absent"),
                        FilterOption("on_leave", "On Leave"),
                        FilterOption("half_day_leave", "Half Day")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Work Mode",
                    options = listOf(
                        FilterOption("office", "Office"),
                        FilterOption("remote", "Remote"),
                        FilterOption("field", "Field")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Flags",
                    options = listOf(
                        FilterOption("late_only", "Late Arrivals Only")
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
        viewModel.loadAttendanceReport()
    }

    val summary = analytics?.attendanceSummary
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL PUNCH LOGS",
                value = (summary?.totalRecords ?: 0).toString(),
                subtitle = "In selected period",
                icon = Icons.Default.Group,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ATTENDANCE RATE",
                value = summary?.attendanceRate ?: "0%",
                subtitle = "${summary?.presentCount ?: 0} Present records",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "LATE ARRIVALS",
                value = (summary?.lateCount ?: 0).toString(),
                subtitle = "${summary?.totalLateMinutes ?: 0} total late mins",
                icon = Icons.Default.WarningAmber,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "OVERTIME ACCUMULATION",
                value = viewModel.formatHoursFromMinutesZeroAllowed(summary?.totalOvertimeMinutes ?: 0),
                subtitle = "Overtime worked",
                icon = Icons.Default.AccessTime,
                valueColor = purpleText,
                subtitleColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Employee Name" to 160.dp,
        "Employee Code" to 130.dp,
        "Date" to 130.dp,
        "Status" to 110.dp,
        "Work Mode" to 120.dp,
        "Punch In" to 120.dp,
        "Punch Out" to 120.dp,
        "Work Hours" to 120.dp,
        "Overtime" to 120.dp,
        "Late (Mins)" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Attendance Register & Analytics Report",
        subtitle = analytics?.filterApplied?.monthLabel?.takeIf { it.isNotBlank() },
        sectionTitle = "Attendance Punch Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onAttendanceSearchQueryChange,
        searchPlaceholder = "Search by employee or code...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Attendance Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val modes = updated.find { it.title == "Work Mode" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val lateOnly = updated.find { it.title == "Flags" }
                ?.options?.any { it.id == "late_only" && it.isSelected } ?: false
            viewModel.applyAttendanceFilters(statuses, modes, lateOnly)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearAttendanceFilters()
        },
        onLoadMore = viewModel::loadMoreAttendanceRecords,
        onShareClick = { DynamicIslandManager.showSuccess("Attendance report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Attendance report export started") },
        onClose = onClose,
        emptyMessage = "No attendance records found."
    ) { item: AttendanceRecordDto ->
        val isPresent = item.status.equals("present", ignoreCase = true)
        val badgeTextColor = if (isPresent) greentext else redText
        val badgeBgColor = if (isPresent) greenBg else redBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 160.dp) {
                    Text(item.employeeName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.employeeCode.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.date), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(
                        text = item.status.uppercase().ifBlank { "ABSENT" },
                        bgColor = badgeBgColor,
                        textColor = badgeTextColor
                    )
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.workMode.uppercase().ifBlank { "OFFICE" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatTime(item.firstIn), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatTime(item.lastOut), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatMinutesToHours(item.totalWorkingMinutes), fontSize = 13.sp, color = TextPrimary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatMinutesToHours(item.overtimeMinutes), fontSize = 13.sp, color = purpleText)
                }

                ReportTableCell(width = 110.dp) {
                    if (item.isLate && item.lateMinutes > 0) {
                        Text("${item.lateMinutes}m", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = redText)
                    } else {
                        Text("—", fontSize = 13.sp, color = headerGrey)
                    }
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