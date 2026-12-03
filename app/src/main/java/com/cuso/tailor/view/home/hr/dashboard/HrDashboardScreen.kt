@file:Suppress("unused", "AssignedValueIsNeverRead", "unusedVariable", "VariableNeverRead")

package com.cuso.tailor.view.home.hr.dashboard

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.hr.AnnouncementItemData
import com.cuso.tailor.model.hr.CheckInOutTodayData
import com.cuso.tailor.model.hr.DesignationDetailData
import com.cuso.tailor.model.hr.LegalEmployeeData
import com.cuso.tailor.model.hr.MyProfileData
import com.cuso.tailor.model.hr.OrgDashboardData
import com.cuso.tailor.model.hr.ShiftDetailData
import com.cuso.tailor.model.hr.TeamDashboardData
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.DataCardProgressBar
import com.cuso.tailor.view.composable.FormDropdown
import com.cuso.tailor.view.composable.FormTextField
import com.cuso.tailor.view.composable.HrDashboardSkeleton
import com.cuso.tailor.view.composable.OrgSpaceSkeleton
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.view.composable.TeamOperationsDashboardSkeleton
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.HrDashboardViewModel
import com.cuso.tailor.viewmodel.HrViewModel
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HrDashboardScreen(
    onClose: () -> Unit,
    onNavigateToLeave: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToShift: () -> Unit,
    onNavigateToCreateFeed: () -> Unit = {},
    viewModel: HrDashboardViewModel = hiltViewModel(),
    hrViewModel: HrViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current

    var selectedSpace by remember { mutableStateOf("My Space") }
    val spaces = listOf("My Space", "Team", "Org")

    var selectedSection by remember { mutableStateOf("Overview") }
    val sections = listOf("Overview", "Dashboard")

    var selectedDashboardTab by remember { mutableStateOf("Profile") }
    val dashboardTabs = listOf(
        "Profile", "Feed", "Approvals", "Leave", "Attendance", "Shift", "Files", "Time Logs", "Career History"
    )

    val todayAttendance by viewModel.todayAttendance.collectAsState()
    val myProfile by viewModel.myProfile.collectAsState()
    val teamData by viewModel.teamData.collectAsState()
    val orgData by viewModel.orgData.collectAsState()
    val shiftDetail by hrViewModel.shiftDetail.collectAsState()
    val attendanceHistory by viewModel.attendanceHistoryMonthToDate.collectAsState()

    // Sub-tab API states collected from ViewModel
    val feedList by viewModel.feedList.collectAsState()
    val legalFiles by viewModel.legalFiles.collectAsState()
    val designationDetail by viewModel.designationHistory.collectAsState()

    // Determine initial full-page loading state across active dashboard models
    val isInitialLoading = myProfile == null && todayAttendance == null && orgData == null && teamData == null

    // Trigger lazy fetch only when the corresponding space is selected by the user
    LaunchedEffect(selectedSpace) {
        when (selectedSpace) {
            "Team" -> {
                if (teamData == null) {
                    viewModel.fetchTeamDashboard()
                }
            }
            "Org" -> {
                if (orgData == null) {
                    viewModel.fetchOrgDashboard()
                }
            }
            "My Space" -> {
                if (myProfile == null) {
                    viewModel.fetchMyProfile()
                }
            }
        }
    }

    // Automatically trigger sub-tab APIs only when Dashboard section is active
    LaunchedEffect(selectedSpace, selectedSection, selectedDashboardTab, myProfile) {
        if (selectedSpace == "My Space" && selectedSection == "Dashboard") {
            when (selectedDashboardTab) {
                "Feed" -> viewModel.fetchEmployeeFeed()
                "Shift" -> {
                    val shiftId = myProfile?.shiftId
                    if (!shiftId.isNullOrBlank()) {
                        hrViewModel.fetchShiftDetail(shiftId)
                    }
                }
                "Career History" -> {
                    val desId = myProfile?.designationId?._id
                    if (!desId.isNullOrBlank()) {
                        viewModel.fetchCareerDesignationHistory(desId)
                    }
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Primary_background,
        topBar = {
            TitleBar(
                title = "HR Dashboard",
                onClose = onClose
            )
        }
    ) { innerPadding ->
        // Show full-page shimmer skeleton while initial data is being fetched
        if (isInitialLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HrDashboardSkeleton()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                // Space Selector Row (My Space / Team / Org)
            Surface(
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.extraPadding * 0.35f),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
                ) {
                    spaces.forEach { space ->
                        val isSelected = selectedSpace == space
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(tokens.buttonHeight * 0.85f)
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                .background(if (isSelected) Primary else whiteBg)
                                .clickable { selectedSpace = space },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = space,
                                fontSize = tokens.bodySmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) whiteBg else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
// Render Content or Space Skeleton depending on API response availability
                when (selectedSpace) {
                    "My Space" -> {
                        if (myProfile == null && todayAttendance == null) {
                            HrDashboardSkeleton()
                        } else {
                            MySpaceContent(
                                todayAttendance = todayAttendance,
                                myProfile = myProfile,
                                shiftDetail = shiftDetail,
                                orgData = orgData,
                                attendanceHistory = attendanceHistory,
                                feedList = feedList,
                                legalFiles = legalFiles,
                                designationDetail = designationDetail,
                                selectedSection = selectedSection,
                                sections = sections,
                                onSelectSection = { selectedSection = it },
                                selectedDashboardTab = selectedDashboardTab,
                                dashboardTabs = dashboardTabs,
                                onSelectDashboardTab = { selectedDashboardTab = it },
                                onPunch = { viewModel.performPunchAction() },
                                onNavigateToLeave = onNavigateToLeave,
                                onNavigateToAttendance = onNavigateToAttendance,
                                onNavigateToShift = onNavigateToShift,
                                onNavigateToCreateFeed = onNavigateToCreateFeed
                            )
                        }
                    }
                    "Team" -> {
                        if (teamData == null) {
                            TeamOperationsDashboardSkeleton()
                        } else {
                            TeamSpaceContent(teamData = teamData)
                        }
                    }
                    "Org" -> {
                        if (orgData == null) {
                            OrgSpaceSkeleton()
                        } else {
                            OrgSpaceContent(orgData = orgData)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// ADAPTIVE LAYOUT HELPERS
// =========================================================================

@Composable
private fun <T> AdaptiveGrid(
    itemsList: List<T>,
    columns: Int,
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    val safeColumns = columns.coerceAtLeast(1)
    val rows = itemsList.chunked(safeColumns)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        itemContent(item)
                    }
                }
                repeat(safeColumns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AdaptiveTwoColumnRow(
    isTwoColumn: Boolean,
    spacing: Dp,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    if (isTwoColumn) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                first()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                second()
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            first()
            second()
        }
    }
}

// =========================================================================
// SUB-TAB 1: PROFILE CONTENT (/api/members/me)
// =========================================================================

@Composable
private fun ProfileSubTabContent(profile: MyProfileData?) {
    val tokens = LocalAppTokens.current
    val p = profile
    val gap = tokens.extraPadding

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // Identity Banner Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(tokens.imageDp * 0.75f)
                                .clip(CircleShape)
                                .background(Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${p?.firstName?.take(1) ?: "N"}${p?.lastName?.take(1) ?: "S"}",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = whiteBg
                            )
                        }
                        Column {
                            Text(
                                text = "${p?.firstName ?: "—"} ${p?.lastName ?: ""}",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "• ${p?.memberId ?: "—"}",
                                fontSize = tokens.caption,
                                color = TextSecondary
                            )
                            Text(
                                text = p?.departmentId?.name ?: "Management",
                                fontSize = tokens.label,
                                color = headerGrey
                            )
                        }
                    }

                    StatusBadge(
                        text = (p?.status ?: "Active").replaceFirstChar { it.uppercase() },
                        bgColor = greenBg,
                        textColor = greentext
                    )
                }

                // Profile Completion Progress Bar
                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    color = light_grey,
                    border = BorderStroke(0.5.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(gap * 0.85f),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Profile Completion",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = title_color
                            )
                            Text(
                                text = "10%",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary
                            )
                        }
                        DataCardProgressBar(
                            progress = 0.10f,
                            progressColor = Primary,
                            trackColor = sectionBorder,
                            height = tokens.extraPadding * 0.5f
                        )
                    }
                }
            }
        }

        // Personal Information & Employment Details (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PERSONAL INFORMATION",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            StatusBadge(text = "Verified Profile", bgColor = light_grey, textColor = TextSecondary)
                        }

                        InfoFieldGrid("First Name", p?.firstName ?: "—", "Last Name", p?.lastName ?: "—")
                        InfoFieldGrid("Date of Birth", p?.dob?.take(10) ?: "—", "Gender", p?.gender ?: "—")
                        InfoFieldGrid("Marital Status", p?.maritalStatus ?: "—", "Blood Group", p?.bloodGroup ?: "—")
                        InfoFieldGrid("Nationality", p?.nationality ?: "—", "Language", p?.language ?: "—")
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EMPLOYMENT DETAILS",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            StatusBadge(text = "HR Controlled / Read-Only", bgColor = light_grey, textColor = TextSecondary)
                        }

                        InfoFieldGrid("Employee ID", p?.memberId ?: "—", "Designation", p?.designationId?.name ?: "—")
                        InfoFieldGrid("Department", p?.departmentId?.name ?: "Management", "Employment Type", (p?.employmentType ?: "Full Time").replace("-", " "))
                        InfoFieldGrid("Work Location / Branch", p?.branchId?.name ?: "Sample - Main Branch", "Joining Date", p?.doj?.take(10) ?: "—")
                    }
                }
            }
        )

        // Contact Information Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONTACT INFORMATION",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    StatusBadge(text = "Self-Service Editable", bgColor = primary_light, textColor = Primary)
                }

                InfoFieldGrid(
                    label1 = "Work Email (Read-Only)",
                    val1 = p?.userId?.email ?: p?.workEmail ?: "—",
                    label2 = "Primary Mobile",
                    val2 = p?.userId?.mobile ?: p?.mobile ?: "—"
                )
            }
        }
    }
}

// =========================================================================
// SUB-TAB 2: ATTENDANCE CONTENT (/api/hr/attendance/by-employee)
// =========================================================================

@Composable
private fun AttendanceSubTabContent(
    todayAttendance: CheckInOutTodayData?,
    history: List<CheckInOutTodayData>
) {
    val tokens = LocalAppTokens.current
    val t = todayAttendance
    val gap = tokens.extraPadding

    val metrics = listOf(
        Triple("Check-in", formatIsoTimeToAmPm(t?.firstIn), TextPrimary),
        Triple("Check-out", formatIsoTimeToAmPm(t?.lastOut), TextPrimary),
        Triple("Working Time", "${t?.totalWorkingMinutes ?: 0}m", Primary),
        Triple("Break Time", "${t?.totalBreakMinutes ?: 0}m Elapsed", yellowText)
    )

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // Today Status Box
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.8f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Attendance",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    StatusBadge(
                        text = if (t?.checkedIn == true) "Checked In" else "Not Checked In",
                        bgColor = if (t?.checkedIn == true) greenBg else yellowBg,
                        textColor = if (t?.checkedIn == true) greentext else yellowText
                    )
                }

                AdaptiveGrid(
                    itemsList = metrics,
                    columns = if (tokens.isTablet) 4 else 2,
                    horizontalSpacing = gap * 0.7f,
                    verticalSpacing = gap * 0.7f
                ) { (title, value, color) ->
                    MetricBox(
                        modifier = Modifier.fillMaxWidth(),
                        title = title,
                        value = value,
                        valueColor = color
                    )
                }
            }
        }

        // Attendance History Table (Month-to-Date)
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.8f)
            ) {
                Text(
                    text = "Attendance History (Month-to-Date)",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )

                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    color = whiteBg,
                    border = BorderStroke(0.8.dp, sectionBorder)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(light_grey)
                                .padding(horizontal = gap, vertical = gap * 0.6f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("DATE & DAY", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                            Text("SHIFT", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                            Text("STATUS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                        }

                        if (history.isEmpty()) {
                            Text(
                                text = "No records logged yet for this month",
                                fontSize = tokens.caption,
                                color = mutedText,
                                modifier = Modifier.padding(tokens.screenPadding)
                            )
                        } else {
                            history.forEachIndexed { idx, rec ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = gap, vertical = gap * 0.75f),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(rec.date?.take(10) ?: "—", fontSize = tokens.caption, color = TextPrimary, modifier = Modifier.weight(1f))
                                    Text("General Shift", fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                                    val recStatus = rec.status
                                    StatusBadge(
                                        text = recStatus.uppercase().ifBlank { "—" },
                                        bgColor = if (recStatus.equals("present", true)) greenBg else redBg,
                                        textColor = if (recStatus.equals("present", true)) greentext else redText
                                    )
                                }
                                if (idx < history.lastIndex) {
                                    HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SUB-TAB 3: SHIFT CONTENT
// =========================================================================

data class ShiftScheduleDay(
    val dayKey: String,
    val dayLabel: String,
    val dateLabel: String,
    val isWorking: Boolean,
    val isToday: Boolean,
    val isPast: Boolean,
    val hours: String
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ShiftSubTabContent(
    shift: ShiftDetailData?,
    profile: MyProfileData? = null
) {
    val tokens = LocalAppTokens.current
    val s = shift
    val p = profile
    val gap = tokens.extraPadding

    // Shift properties with fallbacks
    val shiftName = s?.name ?: "General Shift"
    val shiftCode = s?.shiftId ?: "SHIFT-001"
    val startTime = s?.startTime ?: "09:00 AM"
    val endTime = s?.endTime ?: "06:00 PM"
    val timingRange = "$startTime – $endTime"
    val breakDuration = s?.breakDuration ?: 0
    val breakLabel = if (breakDuration > 0) "${breakDuration} mins" else "No break"
    val branchName = p?.branchId?.name ?: "dummy branch"
    val effectiveFrom = p?.doj?.take(10) ?: "01 Nov 2026"
    val isActive = s?.status ?: true
    val graceMinutes = 10
    val fullDayMinutes = 480

    // Next upcoming shift calculation
    val today = remember { LocalDate.now() }
    val tomorrow = today.plusDays(1)
    val nextShiftDateLabel = tomorrow.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.US))

    // Interactive 7-day week offset state
    var weekOffset by remember { mutableIntStateOf(0) }

    val weekSchedule = remember(weekOffset, today) {
        val targetDate = today.plusWeeks(weekOffset.toLong())
        val monday = targetDate.minusDays(((targetDate.dayOfWeek.value - 1) % 7).toLong())
        (0..6).map { offset ->
            val date = monday.plusDays(offset.toLong())
            val dayOfWeek = date.dayOfWeek.value
            val isSunday = dayOfWeek == 7
            val isCurrentToday = date.isEqual(today)
            val isPastDay = date.isBefore(today)

            ShiftScheduleDay(
                dayKey = date.dayOfWeek.name.take(3),
                dayLabel = date.dayOfWeek.name.take(3),
                dateLabel = date.format(DateTimeFormatter.ofPattern("dd MMM", Locale.US)),
                isWorking = !isSunday,
                isToday = isCurrentToday,
                isPast = isPastDay,
                hours = if (!isSunday) "9h" else "0h"
            )
        }
    }

    val weekRangeLabel = remember(weekOffset, today) {
        val targetDate = today.plusWeeks(weekOffset.toLong())
        val monday = targetDate.minusDays(((targetDate.dayOfWeek.value - 1) % 7).toLong())
        val sunday = monday.plusDays(6)
        val mLabel = monday.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US))
        val sLabel = sunday.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US))
        "$mLabel – $sLabel" + if (weekOffset == 0) " (Current)" else ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 1. Header Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Shift",
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    StatusBadge(
                        text = if (isActive) "● Assigned Shift Active" else "● Shift Inactive",
                        bgColor = if (isActive) greenBg else light_grey,
                        textColor = if (isActive) greentext else TextSecondary
                    )
                }
                Text(
                    text = "View your assigned shift, weekly schedule and shift-change requests.",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }
        }

        // 2 & 3. Current Assigned Shift + Next Upcoming Shift (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(tokens.iconSize * 1.8f)
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        .background(primary_light),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Primary, modifier = Modifier.size(tokens.iconSize))
                                }
                                Column {
                                    Text(
                                        text = "Current Assigned Shift",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "Auto-created default shift",
                                        fontSize = tokens.caption,
                                        color = headerGrey
                                    )
                                }
                            }

                            StatusBadge(
                                text = "Default Policy",
                                bgColor = primary_light,
                                textColor = Primary
                            )
                        }

                        HorizontalDivider(color = grey_border, thickness = 0.8.dp)

                        InfoFieldGrid("Shift Name", shiftName, "Shift Timing", timingRange)
                        InfoFieldGrid("Shift Code", shiftCode, "Scheduled", "(9h scheduled)")
                        InfoFieldGrid("Break Allocation", breakLabel, "Work Location", branchName)
                        InfoFieldGrid("Effective From", effectiveFrom, "Weekly Off", "Sunday")

                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                            color = light_grey,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = gap * 0.7f, vertical = gap * 0.6f),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(gap * 0.45f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(tokens.iconSize * 0.85f))
                                    Text(
                                        text = "Grace period: ${graceMinutes} mins • Min full-day: ${fullDayMinutes / 60}h 00m",
                                        fontSize = tokens.label,
                                        color = TextPrimary
                                    )
                                }
                                Spacer(Modifier.width(gap * 0.4f))
                                StatusBadge(
                                    text = if (isActive) "Status: Active" else "Status: Inactive",
                                    bgColor = if (isActive) greenBg else light_grey,
                                    textColor = if (isActive) greentext else TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(tokens.iconSize * 1.7f)
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        .background(yellowBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = yellowText, modifier = Modifier.size(tokens.iconSize * 0.9f))
                                }
                                Column {
                                    Text(
                                        text = "Next Upcoming Shift",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "Scheduled sequence",
                                        fontSize = tokens.caption,
                                        color = headerGrey
                                    )
                                }
                            }
                            StatusBadge(text = "Tomorrow", bgColor = light_grey, textColor = TextSecondary)
                        }

                        Text(
                            text = nextShiftDateLabel,
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )
                        Text(
                            text = timingRange,
                            fontSize = tokens.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Primary
                        )
                        Text(
                            text = "$shiftName • $branchName",
                            fontSize = tokens.caption,
                            color = headerGrey
                        )

                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                            color = light_grey,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(gap * 0.7f),
                                verticalArrangement = Arrangement.spacedBy(gap * 0.2f)
                            ) {
                                Text(
                                    text = "Expected check-in: before 09:10 AM",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = title_color
                                )
                                Text(
                                    text = "(Grace limit included)",
                                    fontSize = tokens.label,
                                    color = headerGrey
                                )
                            }
                        }

                        Text(
                            text = "View Weekly Schedule ",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = Primary,
                            modifier = Modifier.padding(top = gap * 0.2f)
                        )
                    }
                }
            }
        )

        // 4. MY WEEKLY SCHEDULE Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.75f)
            ) {
                Text(
                    text = "MY WEEKLY SCHEDULE",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = "Continuous 7-day schedule distribution",
                    fontSize = tokens.label,
                    color = headerGrey
                )

                // Date Navigator Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "< Prev",
                        fontSize = tokens.caption,
                        color = TextSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .clickable { weekOffset -= 1 }
                            .padding(horizontal = gap * 0.65f, vertical = gap * 0.35f)
                    )
                    Text(
                        text = weekRangeLabel,
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Next >",
                        fontSize = tokens.caption,
                        color = TextSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .clickable { weekOffset += 1 }
                            .padding(horizontal = gap * 0.65f, vertical = gap * 0.35f)
                    )
                }

                // 7-Day Schedule Cards (1 column on mobile, multi-column grid on tablet)
                AdaptiveGrid(
                    itemsList = weekSchedule,
                    columns = if (tokens.isTablet) tokens.gridColumns else 1,
                    horizontalSpacing = gap * 0.7f,
                    verticalSpacing = gap * 0.7f
                ) { day ->
                    val isSunday = !day.isWorking
                    val statusText = when {
                        isSunday -> "Weekly Off"
                        day.isPast -> "Completed"
                        else -> "Scheduled"
                    }

                    Surface(
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        color = if (isSunday) light_grey.copy(alpha = 0.5f) else whiteBg,
                        border = BorderStroke(
                            width = if (day.isToday) 1.5.dp else 1.dp,
                            color = if (day.isToday) Primary else sectionBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(gap * 0.75f),
                            verticalArrangement = Arrangement.spacedBy(gap * 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (day.isToday) Primary else title_color
                                )
                                Text(
                                    text = day.dateLabel,
                                    fontSize = tokens.label,
                                    color = headerGrey
                                )
                            }

                            Text(
                                text = if (isSunday) "Weekly Off" else shiftName,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSunday) headerGrey else title_color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = if (isSunday) "Rest Day" else timingRange,
                                fontSize = tokens.caption,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = if (isSunday) "Holiday / Weekend" else "No scheduled break",
                                fontSize = tokens.label,
                                color = headerGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(Modifier.height(gap * 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = statusText,
                                    bgColor = when {
                                        isSunday -> light_grey
                                        day.isPast -> light_grey
                                        else -> greenBg
                                    },
                                    textColor = when {
                                        isSunday -> TextSecondary
                                        day.isPast -> TextSecondary
                                        else -> greentext
                                    }
                                )
                                Text(
                                    text = day.hours,
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = headerGrey
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5 & 6. Shift Change Requests + Shift Policy Rules (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.45f),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "MY SHIFT CHANGE REQUESTS",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                StatusBadge(text = "0 Total", bgColor = primary_light, textColor = Primary)
                            }
                            Text(
                                text = "Recent 30 days",
                                fontSize = tokens.label,
                                color = headerGrey
                            )
                        }

                        Text(
                            text = "Submitted requests for shift adjustments and their current approval status.",
                            fontSize = tokens.caption,
                            color = headerGrey
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = gap * 0.8f)
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                .background(light_grey.copy(alpha = 0.3f))
                                .padding(vertical = tokens.screenPadding * 1.4f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No shift change requests found.",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.75f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(tokens.iconSize * 1.3f)
                                    .clip(CircleShape)
                                    .background(primary_light),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(tokens.iconSize * 0.78f))
                            }
                            Text(
                                text = "SHIFT POLICY RULES",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                        }

                        ShiftPolicyRuleItem("Advance Notice", "Requests must be submitted at least 48 hours prior to the requested shift date.")
                        ShiftPolicyRuleItem("Allowed Swaps", "Maximum of 3 shift change requests permitted per calendar month.")
                        ShiftPolicyRuleItem("Break Timings", "Mandatory break interval is included for full working days.")
                        ShiftPolicyRuleItem("Review Authority", "Shift adjustments are reviewed and sanctioned by the reporting manager / HR.")
                    }
                }
            }
        )
    }
}

@Composable
private fun ShiftPolicyRuleItem(title: String, description: String) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = tokens.extraPadding * 0.4f)
                .size(tokens.extraPadding * 0.45f)
                .clip(CircleShape)
                .background(Primary)
        )
        Column {
            Text(
                text = "$title:",
                fontSize = tokens.caption,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
            Text(
                text = description,
                fontSize = tokens.label,
                color = TextSecondary
            )
        }
    }
}

// =========================================================================
// SUB-TABS 4 & 5: APPROVALS, LEAVE
// =========================================================================

@Composable
private fun ApprovalsSubTabContent(
    pendingCount: Int = 1,
    history: List<CheckInOutTodayData> = emptyList()
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier.padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
        ) {
            Text(
                text = "My Approvals",
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
            Text(
                text = "No pending requests awaiting approval.",
                fontSize = tokens.caption,
                color = mutedText
            )
        }
    }
}

@Composable
private fun LeaveSubTabContent(
    orgData: OrgDashboardData? = null,
    onNavigateToLeave: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier.padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.75f)
        ) {
            Text(
                text = "My Leave",
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
            Text(
                text = "Review entitlement and submit leave applications.",
                fontSize = tokens.caption,
                color = TextSecondary
            )
            Button(
                onClick = onNavigateToLeave,
                modifier = Modifier.height(tokens.buttonHeight),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("Apply Leave", color = whiteBg, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// =========================================================================
// SUB-TAB 7: FILES CONTENT
// =========================================================================

data class UiLegalDocument(
    val id: String,
    val name: String,
    val ext: String,
    val url: String,
    val refNo: String,
    val category: String,
    val uploadedAt: String,
    val expiryDate: String,
    val status: String
)

private data class FileStatModel(
    val label: String,
    val count: String,
    val note: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val valueColor: Color
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun FilesSubTabContent(
    legalRecords: List<LegalEmployeeData> = emptyList()
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    fun formatDisplayDate(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return "—"
        return try {
            val instant = Instant.parse(dateStr)
            val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)
                .withZone(ZoneId.systemDefault())
            formatter.format(instant)
        } catch (_: Exception) {
            dateStr.take(10)
        }
    }

    fun getExtension(name: String): String {
        val ext = name.substringAfterLast('.', "FILE").uppercase()
        return if (ext.length > 4) ext.take(4) else ext
    }

    // Flatten document groups from all legal records
    val allDocuments = remember(legalRecords) {
        legalRecords.flatMap { rec ->
            val refNo = rec.legalRecordNumber
            val expiry = formatDisplayDate(rec.endDate)

            val contracts = rec.employmentContractDocuments.map { doc ->
                val docName = doc.documentName
                UiLegalDocument(
                    id = doc._id,
                    name = docName,
                    ext = getExtension(docName),
                    url = doc.documentUrl,
                    refNo = refNo,
                    category = "Employment Contract",
                    uploadedAt = formatDisplayDate(doc.uploadedAt),
                    expiryDate = expiry,
                    status = "Pending Review"
                )
            }
            val labours = rec.labourDocuments.map { doc ->
                val docName = doc.documentName
                UiLegalDocument(
                    id = doc._id,
                    name = docName,
                    ext = getExtension(docName),
                    url = doc.documentUrl,
                    refNo = refNo,
                    category = "Labour Document",
                    uploadedAt = formatDisplayDate(doc.uploadedAt),
                    expiryDate = expiry,
                    status = "Pending Review"
                )
            }
            val supportings = rec.supportingDocuments.map { doc ->
                val docName = doc.documentName
                UiLegalDocument(
                    id = doc._id,
                    name = docName,
                    ext = getExtension(docName),
                    url = doc.documentUrl,
                    refNo = refNo,
                    category = "Supporting Document",
                    uploadedAt = formatDisplayDate(doc.uploadedAt),
                    expiryDate = expiry,
                    status = "Pending Review"
                )
            }
            contracts + labours + supportings
        }
    }

    // Filter states
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryTab by remember { mutableStateOf("ALL") }

    var selectedStatus by remember { mutableStateOf("All Status") }
    var isStatusDropdownExpanded by remember { mutableStateOf(false) }

    var selectedExpiry by remember { mutableStateOf("All") }
    var isExpiryDropdownExpanded by remember { mutableStateOf(false) }

    // Counts per category
    val contractCount = remember(allDocuments) { allDocuments.count { it.category == "Employment Contract" } }
    val labourCount = remember(allDocuments) { allDocuments.count { it.category == "Labour Document" } }
    val supportingCount = remember(allDocuments) { allDocuments.count { it.category == "Supporting Document" } }

    val categoryTabs = listOf(
        "ALL" to "All Documents (${allDocuments.size})",
        "CONTRACT" to "Employment Contract ($contractCount)",
        "LABOUR" to "Labour Document ($labourCount)",
        "SUPPORTING" to "Supporting Document ($supportingCount)"
    )

    // Filtered documents list
    val filteredDocuments = remember(allDocuments, searchQuery, selectedCategoryTab, selectedStatus, selectedExpiry) {
        allDocuments.filter { doc ->
            val matchesCategory = when (selectedCategoryTab) {
                "CONTRACT" -> doc.category == "Employment Contract"
                "LABOUR" -> doc.category == "Labour Document"
                "SUPPORTING" -> doc.category == "Supporting Document"
                else -> true
            }

            val matchesSearch = searchQuery.isBlank() ||
                    doc.name.contains(searchQuery, ignoreCase = true) ||
                    doc.refNo.contains(searchQuery, ignoreCase = true)

            val matchesStatus = when (selectedStatus) {
                "Verified" -> doc.status.equals("Verified", ignoreCase = true)
                "Pending Review" -> doc.status.equals("Pending Review", ignoreCase = true)
                "Rejected" -> doc.status.equals("Rejected", ignoreCase = true)
                "Expired" -> doc.status.equals("Expired", ignoreCase = true)
                else -> true
            }

            val matchesExpiry = when (selectedExpiry) {
                "No Expiry" -> doc.expiryDate == "—"
                "Has Expiry" -> doc.expiryDate != "—"
                else -> true
            }

            matchesCategory && matchesSearch && matchesStatus && matchesExpiry
        }
    }

    val fileStats = listOf(
        FileStatModel("Total Documents", "${allDocuments.size}", "Across 3 categories", Icons.Default.Description, light_grey, headerGrey, title_color),
        FileStatModel("Verified", "0", "Approved by HR", Icons.Default.CheckCircle, greenBg, greentext, greentext),
        FileStatModel("Pending Review", "${allDocuments.size}", "Awaiting verification", Icons.Default.Schedule, yellowBg, yellowText, yellowText),
        FileStatModel("Action Required", "0", "Requires re-upload", Icons.Default.Warning, redBg, redText, redText)
    )

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 1. Top Header Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
            ) {
                Text(
                    text = "My Files",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = "View your employee documents, upload requested files and track verification status.",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }
        }

        // 2. Four KPI Summary Cards (2x2 on Mobile, 4-across on Tablet)
        AdaptiveGrid(
            itemsList = fileStats,
            columns = if (tokens.isTablet) 4 else 2,
            horizontalSpacing = gap * 0.7f,
            verticalSpacing = gap * 0.7f
        ) { stat ->
            FileStatCard(
                modifier = Modifier.fillMaxWidth(),
                label = stat.label,
                count = stat.count,
                note = stat.note,
                icon = stat.icon,
                iconBg = stat.iconBg,
                iconTint = stat.iconTint,
                valueColor = stat.valueColor
            )
        }

        // 3. Category Tabs + Search + Dropdown Filters Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categoryTabs, key = { it.first }) { (key, label) ->
                        val isSelected = selectedCategoryTab == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                .background(if (isSelected) Primary else light_grey)
                                .clickable { selectedCategoryTab = key }
                                .padding(horizontal = gap, vertical = gap * 0.5f)
                        ) {
                            Text(
                                text = label,
                                fontSize = tokens.caption,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) whiteBg else TextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = grey_border, thickness = 0.8.dp)

                if (tokens.isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1.4f)) {
                            Text(text = "Search:", fontSize = tokens.label, color = headerGrey)
                            Spacer(Modifier.height(gap * 0.3f))
                            FormTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = "Search document name or ID...",
                                containerColor = whiteBg
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Verification:", fontSize = tokens.label, color = headerGrey)
                            Spacer(Modifier.height(gap * 0.3f))
                            FormDropdown(
                                value = selectedStatus,
                                expanded = isStatusDropdownExpanded,
                                onExpandChange = { isStatusDropdownExpanded = it },
                                options = listOf("All Status", "Verified", "Pending Review", "Rejected", "Expired"),
                                onOptionSelected = {
                                    selectedStatus = it
                                    isStatusDropdownExpanded = false
                                }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Expiry:", fontSize = tokens.label, color = headerGrey)
                            Spacer(Modifier.height(gap * 0.3f))
                            FormDropdown(
                                value = selectedExpiry,
                                expanded = isExpiryDropdownExpanded,
                                onExpandChange = { isExpiryDropdownExpanded = it },
                                options = listOf("All", "No Expiry", "Has Expiry", "Expiring Soon", "Expired"),
                                onOptionSelected = {
                                    selectedExpiry = it
                                    isExpiryDropdownExpanded = false
                                }
                            )
                        }
                    }
                } else {
                    FormTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search document name or ID...",
                        containerColor = whiteBg
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Verification:", fontSize = tokens.label, color = headerGrey)
                            Spacer(Modifier.height(gap * 0.3f))
                            FormDropdown(
                                value = selectedStatus,
                                expanded = isStatusDropdownExpanded,
                                onExpandChange = { isStatusDropdownExpanded = it },
                                options = listOf("All Status", "Verified", "Pending Review", "Rejected", "Expired"),
                                onOptionSelected = {
                                    selectedStatus = it
                                    isStatusDropdownExpanded = false
                                }
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Expiry:", fontSize = tokens.label, color = headerGrey)
                            Spacer(Modifier.height(gap * 0.3f))
                            FormDropdown(
                                value = selectedExpiry,
                                expanded = isExpiryDropdownExpanded,
                                onExpandChange = { isExpiryDropdownExpanded = it },
                                options = listOf("All", "No Expiry", "Has Expiry", "Expiring Soon", "Expired"),
                                onOptionSelected = {
                                    selectedExpiry = it
                                    isExpiryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // 4. Documents Table Card (Adaptive width using BoxWithConstraints)
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val minTableWidth = tokens.fieldHeight * 15.5f
                    val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth
                    val tableScrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(tableScrollState)
                    ) {
                        // Table Header Row
                        Row(
                            modifier = Modifier
                                .width(tableWidth)
                                .background(light_grey)
                                .padding(horizontal = tokens.screenPadding, vertical = gap * 0.7f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DOCUMENT",
                                fontSize = tokens.label,
                                fontWeight = FontWeight.SemiBold,
                                color = headerGrey,
                                modifier = Modifier.weight(2.2f)
                            )
                            Text(
                                text = "CATEGORY",
                                fontSize = tokens.label,
                                fontWeight = FontWeight.SemiBold,
                                color = headerGrey,
                                modifier = Modifier.weight(1.4f)
                            )
                            Text(
                                text = "UPLOADED ON",
                                fontSize = tokens.label,
                                fontWeight = FontWeight.SemiBold,
                                color = headerGrey,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "EXPIRY DATE",
                                fontSize = tokens.label,
                                fontWeight = FontWeight.SemiBold,
                                color = headerGrey,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = sectionBorder, thickness = 0.8.dp)

                        // Table Data Rows
                        if (filteredDocuments.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .width(tableWidth)
                                    .padding(vertical = tokens.screenPadding * 2f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No documents match your filters.",
                                    fontSize = tokens.caption,
                                    color = mutedText
                                )
                            }
                        } else {
                            filteredDocuments.forEachIndexed { index, doc ->
                                Row(
                                    modifier = Modifier
                                        .width(tableWidth)
                                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.85f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Column 1: Document File + Extension Badge
                                    Row(
                                        modifier = Modifier.weight(2.2f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(tokens.iconSize * 1.85f)
                                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                                .background(greenBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = doc.ext,
                                                fontSize = tokens.label,
                                                fontWeight = FontWeight.SemiBold,
                                                color = greentext
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = doc.name,
                                                fontSize = tokens.caption,
                                                fontWeight = FontWeight.SemiBold,
                                                color = title_color,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = doc.refNo,
                                                fontSize = tokens.label,
                                                color = headerGrey
                                            )
                                        }
                                    }

                                    // Column 2: Category Badge
                                    Box(modifier = Modifier.weight(1.4f)) {
                                        val (catBg, catText) = when (doc.category) {
                                            "Employment Contract" -> Pair(primary_light, Primary)
                                            "Labour Document" -> Pair(purpleBg, purpleText)
                                            else -> Pair(light_grey, TextSecondary)
                                        }
                                        StatusBadge(
                                            text = doc.category,
                                            bgColor = catBg,
                                            textColor = catText
                                        )
                                    }

                                    // Column 3: Uploaded On
                                    Text(
                                        text = doc.uploadedAt,
                                        fontSize = tokens.caption,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Column 4: Expiry Date
                                    Text(
                                        text = doc.expiryDate,
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (index < filteredDocuments.lastIndex) {
                                    HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                                }
                            }
                        }
                    }
                }

                // Table Pagination Footer
                HorizontalDivider(color = sectionBorder, thickness = 0.8.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.7f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Showing ${filteredDocuments.size} of ${allDocuments.size} documents",
                        fontSize = tokens.label,
                        color = headerGrey
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.45f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Text(
                                text = "Previous",
                                fontSize = tokens.label,
                                color = mutedText,
                                modifier = Modifier.padding(horizontal = gap * 0.6f, vertical = gap * 0.3f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(tokens.iconSize * 1.3f)
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                .background(Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1",
                                fontSize = tokens.label,
                                fontWeight = FontWeight.Medium,
                                color = whiteBg
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Text(
                                text = "Next",
                                fontSize = tokens.label,
                                color = mutedText,
                                modifier = Modifier.padding(horizontal = gap * 0.6f, vertical = gap * 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FileStatCard(
    modifier: Modifier = Modifier,
    label: String,
    count: String,
    note: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    valueColor: Color
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier.padding(tokens.extraPadding * 0.85f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.35f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = tokens.label,
                    color = headerGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 1.3f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(tokens.iconSize * 0.78f))
                }
            }
            Text(
                text = count,
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
            Text(
                text = note,
                fontSize = tokens.label,
                color = headerGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Reusable 2-column key-value grid for profile and shift details
@Composable
private fun InfoFieldGrid(label1: String, val1: String, label2: String, val2: String) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.85f)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label1, fontSize = tokens.label, color = headerGrey)
            Text(val1, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = title_color)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label2, fontSize = tokens.label, color = headerGrey)
            Text(val2, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = title_color)
        }
    }
}

// =========================================================================
// ORGANIZATION (ORG) DASHBOARD VIEW
// =========================================================================

private data class OrgKpiModel(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color
)

@Composable
private fun OrgSpaceContent(orgData: OrgDashboardData?) {
    val tokens = LocalAppTokens.current
    val overview = orgData?.overview
    val gap = tokens.extraPadding

    val kpiTiles = listOf(
        OrgKpiModel("Total Employees", "${overview?.totalEmployees ?: 0}", Icons.Default.PeopleOutline, Primary, primary_light),
        OrgKpiModel("Active Employees", "${overview?.activeEmployees ?: 0}", Icons.Default.Shield, greentext, greenBg),
        OrgKpiModel("Departments", "${overview?.departments ?: 0}", Icons.Default.Domain, Primary, primary_light),
        OrgKpiModel("New Hires (Month)", "${overview?.newHiresThisMonth ?: 0}", Icons.Default.PersonAddAlt1, yellowText, yellowBg),
        OrgKpiModel("Attrition Rate", "${overview?.estimatedMonthlyAttritionRate?.toInt() ?: 0}%", Icons.AutoMirrored.Filled.TrendingDown, redText, redBg),
        OrgKpiModel("Open Positions", "--", Icons.Default.WorkOutline, blueText, primary_light)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 1. Top 6 KPI Stat Tiles (2 cols on Compact, 3 cols on Tablet)
        AdaptiveGrid(
            itemsList = kpiTiles,
            columns = if (tokens.isTablet) 3 else 2,
            horizontalSpacing = gap * 0.7f,
            verticalSpacing = gap * 0.7f
        ) { tile ->
            OrgKpiTile(
                modifier = Modifier.fillMaxWidth(),
                label = tile.label,
                value = tile.value,
                icon = tile.icon,
                iconTint = tile.iconTint,
                iconBg = tile.iconBg
            )
        }

        // 2 & 3. Department-wise Headcount + Monthly Attrition & Hiring Trend
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Department-wise Headcount",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "View All Depts →",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                        }

                        if (orgData?.departmentHeadcount.isNullOrEmpty()) {
                            Text(
                                text = "No department data available",
                                fontSize = tokens.caption,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = gap * 0.6f)
                            )
                        } else {
                            val maxHeadcount = (overview?.totalEmployees ?: 1).coerceAtLeast(1)

                            orgData.departmentHeadcount.forEach { dept ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                                ) {
                                    Text(
                                        text = dept.departmentName.ifBlank { "—" },
                                        fontSize = tokens.caption,
                                        color = TextSecondary,
                                        modifier = Modifier.weight(0.35f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    val progress = (dept.employeeCount.toFloat() / maxHeadcount).coerceIn(0.05f, 1f)

                                    Box(
                                        modifier = Modifier
                                            .weight(0.55f)
                                            .height(gap * 0.55f)
                                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.3f))
                                            .background(light_grey)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(progress)
                                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.3f))
                                                .background(Primary)
                                        )
                                    }

                                    Text(
                                        text = "${dept.employeeCount}",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color,
                                        modifier = Modifier.weight(0.1f),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Text(
                            text = "Monthly Attrition & Hiring Trend",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.45f)
                            ) {
                                Box(modifier = Modifier.size(gap * 0.6f).background(greentext, RoundedCornerShape(tokens.cardCornerRadius * 0.15f)))
                                Text("New Hires", fontSize = tokens.caption, color = TextSecondary)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.45f)
                            ) {
                                Box(modifier = Modifier.size(gap * 0.6f).background(redText, RoundedCornerShape(tokens.cardCornerRadius * 0.15f)))
                                Text("Exits", fontSize = tokens.caption, color = TextSecondary)
                            }
                        }

                        val trendMonths = orgData?.monthlyHiringAttritionTrend?.months.orEmpty()
                        val hasTrend = trendMonths.any { it.hires > 0 || it.exits > 0 }
                        if (!hasTrend) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = tokens.screenPadding * 1.8f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No trend data available",
                                    fontSize = tokens.caption,
                                    color = mutedText
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = gap * 0.5f),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                trendMonths.takeLast(6).forEach { m ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${m.hires}", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = greentext)
                                        Spacer(Modifier.height(gap * 0.3f))
                                        Text(m.monthName.take(3), fontSize = tokens.caption, color = headerGrey)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )

        // 4 & 5. Organisation Health Score + Gender Diversity Ratio
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Text(
                            text = "Organisation Health Score",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Text(
                            text = "Global Health Index",
                            fontSize = tokens.caption,
                            color = headerGrey
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = gap * 0.85f),
                            contentAlignment = Alignment.Center
                        ) {
                            DonutScoreGauge(score = 0, size = tokens.cardHeight * 0.9f)
                        }

                        Text(
                            text = "Based on retention, performance parity, project completion times, and overall satisfaction.",
                            fontSize = tokens.caption,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Text(
                            text = "Gender Diversity Ratio",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)
                        ) {
                            Box(
                                modifier = Modifier.size(tokens.cardHeight * 0.85f),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = sectionBorder,
                                        style = Stroke(width = tokens.extraPadding.toPx() * 0.8f, cap = StrokeCap.Round)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.45f)) {
                                DiversityLegendRow(color = blueText, label = "Male: 0 (0%)")
                                DiversityLegendRow(color = redText, label = "Female: 0 (0%)")
                                DiversityLegendRow(color = yellowText, label = "Other: 0 (0%)")
                                val unspecifiedCount = overview?.totalEmployees ?: 0
                                DiversityLegendRow(color = mutedText, label = "Unspecified: $unspecifiedCount (100%)")
                            }
                        }
                    }
                }
            }
        )

        // 6 & 7. Top Performers This Quarter + Upcoming Payroll Summary
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Text(
                            text = "Top Performers This Quarter",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 1.4f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No performance data yet",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Upcoming Payroll Summary",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "Configure Payroll →",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                            color = light_grey,
                            border = BorderStroke(0.5.dp, sectionBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = gap * 0.7f, vertical = gap * 0.55f),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("PAYROLL PERIOD", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                                Text("TOTAL COST / MO", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                                Text("EMPLOYEE COUNT", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 1.5f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No data found",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            }
        )

        // 8 & 9. Compliance & Policy Alerts + Budget Allocation by Department
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Text(
                            text = "Compliance & Policy Alerts",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 1.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No compliance alerts",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Text(
                            text = "Budget Allocation by Department",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 1.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No budget data available",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            }
        )

        // 10 & 11. Recent Organisation Announcements + Leave Balance (Org-wide)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Text(
                            text = "Recent Organisation Announcements",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 1.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No active organization announcements",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Leave Balance (Org-wide)",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "View Details →",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                        }

                        val leaveBal = orgData?.organizationLeaveBalance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("TOTAL ENTITLEMENT", fontSize = tokens.label, color = headerGrey)
                                Text("${leaveBal?.totalEntitlement ?: 0} Days", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                            Column {
                                Text("USED DAYS", fontSize = tokens.label, color = headerGrey)
                                Text("${leaveBal?.totalUsed ?: 0} Days", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = redText)
                            }
                            Column {
                                Text("AVAILABLE", fontSize = tokens.label, color = headerGrey)
                                Text("${leaveBal?.totalAvailable ?: 0} Days", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = greentext)
                            }
                        }
                    }
                }
            }
        )
    }
}

// =========================================================================
// REUSABLE SUB-COMPONENTS FOR ORG DASHBOARD
// =========================================================================

@Composable
private fun OrgKpiTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color
) {
    val tokens = LocalAppTokens.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier.padding(tokens.extraPadding * 0.85f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = tokens.caption,
                    color = headerGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 1.45f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                    )
                }
            }

            Text(
                text = value,
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = blackTitle
            )
        }
    }
}

@Composable
private fun DonutScoreGauge(
    score: Int,
    size: Dp
) {
    val tokens = LocalAppTokens.current
    val strokeWidthDp = tokens.extraPadding * 1.35f
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(score) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidthDp.toPx()
            val arcDiameter = size.toPx() - strokePx
            val topLeftOffset = Offset(strokePx / 2f, strokePx / 2f)
            val arcSize = Size(arcDiameter, arcDiameter)

            // Background Track
            drawArc(
                color = light_grey,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeftOffset,
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            // Animated Value Arc
            if (score > 0) {
                val sweep = ((score / 100f) * 360f * animatedProgress.value).coerceAtLeast(0f)
                drawArc(
                    color = Primary,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeftOffset,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Surface(
            modifier = Modifier
                .size(size - (strokeWidthDp * 2.1f))
                .clip(CircleShape),
            shape = CircleShape,
            color = whiteBg,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, sectionBorder.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$score",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = title_color
                )
                Text(
                    text = "SCORE",
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    color = headerGrey
                )
            }
        }
    }
}

@Composable
private fun DiversityLegendRow(
    color: Color,
    label: String
) {
    val tokens = LocalAppTokens.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
    ) {
        Box(
            modifier = Modifier
                .size(tokens.extraPadding * 0.55f)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = tokens.caption,
            color = TextSecondary
        )
    }
}

// =========================================================================
// MY SPACE CONTENT
// =========================================================================

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun MySpaceContent(
    todayAttendance: CheckInOutTodayData?,
    myProfile: MyProfileData?,
    shiftDetail: ShiftDetailData?,
    orgData: OrgDashboardData?,
    attendanceHistory: List<CheckInOutTodayData>,
    feedList: List<AnnouncementItemData> = emptyList(),
    legalFiles: List<LegalEmployeeData> = emptyList(),
    designationDetail: DesignationDetailData? = null,
    selectedSection: String,
    sections: List<String>,
    onSelectSection: (String) -> Unit,
    selectedDashboardTab: String,
    dashboardTabs: List<String>,
    onSelectDashboardTab: (String) -> Unit,
    onPunch: () -> Unit,
    onNavigateToLeave: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToShift: () -> Unit,
    onNavigateToCreateFeed: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val t = todayAttendance
    val p = myProfile
    val gap = tokens.extraPadding
    val isCheckedIn = t?.checkedIn == true

    val initials = remember(p) {
        "${p?.firstName?.take(1) ?: "N"}${p?.lastName?.take(1) ?: "S"}".uppercase()
    }
    val fullName = remember(p) {
        "${p?.firstName ?: ""} ${p?.lastName ?: ""}".trim()
    }
    val roleMemberId = remember(p) {
        "${p?.role ?: "owner"} • ${p?.memberId ?: ""}"
    }

    val profilePunchCard: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.imageDp * 1.1f)
                        .clip(CircleShape)
                        .background(primary_light),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
                }

                Text(
                    text = fullName,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = roleMemberId,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary
                )

                StatusBadge(
                    text = if (isCheckedIn) "Checked-in" else "Checked-out",
                    bgColor = if (isCheckedIn) greenBg else primary_light,
                    textColor = if (isCheckedIn) greentext else Primary
                )

                LivePunchTimerText(
                    isCheckedIn = isCheckedIn,
                    firstIn = t?.firstIn,
                    totalWorkingMinutes = t?.totalWorkingMinutes ?: 0
                )

                val lastTimestamp = if (isCheckedIn) t.firstIn else t?.lastOut
                Text(
                    text = "${if (isCheckedIn) "Checked-in" else "Checked-out"} at ${formatIsoTimeToAmPm(lastTimestamp)}",
                    fontSize = tokens.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = formatIsoDateToPretty(lastTimestamp ?: t?.date),
                    fontSize = tokens.caption,
                    color = headerGrey
                )

                Spacer(Modifier.height(gap * 0.3f))

                Button(
                    onClick = onPunch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.buttonHeight),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Icon(
                        imageVector = if (isCheckedIn) Icons.AutoMirrored.Filled.Logout else Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        tint = whiteBg,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Spacer(Modifier.width(gap * 0.6f))
                    Text(
                        text = if (isCheckedIn) "Check Out" else "Check In",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = whiteBg
                    )
                }
            }
        }
    }

    val todaysShiftCard: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY'S SHIFT",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = headerGrey
                    )
                    StatusBadge(
                        text = shiftDetail?.name ?: "General Shift",
                        bgColor = primary_light,
                        textColor = Primary
                    )
                }

                val shiftStart = shiftDetail?.startTime ?: "09:00 AM"
                val shiftEnd = shiftDetail?.endTime ?: "06:00 PM"
                Text(
                    text = "$shiftStart – $shiftEnd",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = shiftDetail?.shiftType ?: "Standard Shift",
                    fontSize = tokens.bodySmall,
                    color = TextSecondary
                )

                Text(
                    text = "View Shift Details →",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary,
                    modifier = Modifier
                        .clickable { onNavigateToShift() }
                        .padding(top = gap * 0.3f)
                )
            }
        }
    }

    val todaysSummaryCard: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                Text(
                    text = "TODAY'S SUMMARY",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = headerGrey
                )

                val workingMins = t?.totalWorkingMinutes ?: 0
                val lateMins = t?.lateMinutes ?: 0

                SummaryRow(
                    label = "Effective Hours",
                    value = String.format(Locale.US, "%02dh %02dm", workingMins / 60, workingMins % 60)
                )
                SummaryRow(
                    label = "Late Time",
                    value = String.format(Locale.US, "%02dh %02dm", lateMins / 60, lateMins % 60)
                )
                SummaryRow(
                    label = "Last Check-in",
                    value = formatIsoTimeToAmPm(t?.firstIn)
                )
                SummaryRow(
                    label = "Check-out",
                    value = formatIsoTimeToAmPm(t?.lastOut)
                )
            }
        }
    }

    val myRequestsCard: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MY REQUESTS",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = headerGrey
                    )
                    Text(
                        text = "View All",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary,
                        modifier = Modifier.clickable { onNavigateToLeave() }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = tokens.screenPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No requests submitted",
                        fontSize = tokens.bodySmall,
                        color = mutedText
                    )
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 1 to 4: Adaptive 2x2 grid on tablet, stacked on mobile
        if (tokens.isTablet) {
            AdaptiveTwoColumnRow(
                isTwoColumn = true,
                spacing = gap,
                first = { profilePunchCard() },
                second = {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        Box(modifier = Modifier.weight(1f)) { todaysShiftCard() }
                        Box(modifier = Modifier.weight(1f)) { todaysSummaryCard() }
                    }
                }
            )
            myRequestsCard()
        } else {
            profilePunchCard()
            todaysShiftCard()
            todaysSummaryCard()
            myRequestsCard()
        }

        // 5. Overview | Dashboard Tabs
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding * 0.85f, vertical = gap * 0.45f),
                horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)
            ) {
                sections.forEach { sec ->
                    val isSelected = selectedSection == sec
                    Column(
                        modifier = Modifier
                            .clickable { onSelectSection(sec) }
                            .padding(vertical = gap * 0.3f)
                    ) {
                        Text(
                            text = sec,
                            fontSize = tokens.bodySmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Primary else TextSecondary
                        )
                        Spacer(Modifier.height(gap * 0.3f))
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .height(gap * 0.2f)
                                    .width(tokens.fieldHeight * 0.9f)
                                    .background(Primary)
                            )
                        }
                    }
                }
            }
        }

        // 6. Section Content Render
        if (selectedSection == "Overview") {
            OverviewSectionContent(
                orgData = orgData,
                onNavigateToLeave = onNavigateToLeave,
                onNavigateToAttendance = onNavigateToAttendance,
                onNavigateToShift = onNavigateToShift
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(dashboardTabs) { tab ->
                    val isSelected = selectedDashboardTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
                            .background(if (isSelected) primary_light else whiteBg)
                            .border(
                                1.dp,
                                if (isSelected) Primary else sectionBorder,
                                RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                            )
                            .clickable { onSelectDashboardTab(tab) }
                            .padding(horizontal = gap * 0.85f, vertical = gap * 0.45f)
                    ) {
                        Text(
                            text = tab,
                            fontSize = tokens.caption,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Primary else TextSecondary
                        )
                    }
                }
            }

            when (selectedDashboardTab) {
                "Profile" -> ProfileSubTabContent(profile = myProfile)
                "Feed" -> FeedSubTabContent(
                    feedItems = feedList,
                    onCreateFeedClick = onNavigateToCreateFeed
                )
                "Approvals" -> ApprovalsSubTabContent(
                    pendingCount = orgData?.overview?.totalEmployees ?: 1,
                    history = attendanceHistory
                )
                "Leave" -> LeaveSubTabContent(
                    orgData = orgData,
                    onNavigateToLeave = onNavigateToLeave
                )
                "Attendance" -> AttendanceSubTabContent(
                    todayAttendance = t,
                    history = attendanceHistory
                )
                "Shift" -> ShiftSubTabContent(shift = shiftDetail, profile = myProfile)
                "Files" -> FilesSubTabContent(legalRecords = legalFiles)
                "Time Logs" -> TimeLogsSubTabContent(
                    todayAttendance = t,
                    monthLogs = attendanceHistory
                )
                "Career History" -> CareerHistorySubTabContent(
                    profile = myProfile,
                    designationDetail = designationDetail
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun LivePunchTimerText(
    isCheckedIn: Boolean,
    firstIn: String?,
    totalWorkingMinutes: Int
) {
    val tokens = LocalAppTokens.current
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isCheckedIn, firstIn, totalWorkingMinutes) {
        if (isCheckedIn && !firstIn.isNullOrBlank()) {
            try {
                val checkInEpoch = Instant.parse(firstIn).epochSecond
                while (true) {
                    val currentEpoch = Instant.now().epochSecond
                    elapsedSeconds = (currentEpoch - checkInEpoch).coerceAtLeast(0L)
                    kotlinx.coroutines.delay(1000L)
                }
            } catch (_: Exception) {
                elapsedSeconds = 0L
            }
        } else {
            elapsedSeconds = totalWorkingMinutes.toLong() * 60L
        }
    }

    val timerText = remember(elapsedSeconds) {
        val hours = elapsedSeconds / 3600
        val mins = (elapsedSeconds % 3600) / 60
        val secs = elapsedSeconds % 60
        String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
    }

    Text(
        text = timerText,
        fontSize = tokens.h2,
        fontWeight = FontWeight.SemiBold,
        color = title_color
    )
}

// =========================================================================
// SUB-TAB 2: FEED CONTENT
// =========================================================================

data class FeedCategoryOption(
    val label: String,
    val key: String
)

@SuppressLint("NewApi")
@Composable
private fun FeedSubTabContent(
    feedItems: List<AnnouncementItemData>,
    onCreateFeedClick: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    var searchQuery by remember { mutableStateOf("") }
    var activeCategoryKey by remember { mutableStateOf("ALL") }

    val categories = listOf(
        FeedCategoryOption("All Updates", "ALL"),
        FeedCategoryOption("Company Announcements", "company_announcement"),
        FeedCategoryOption("General Updates", "general_update"),
        FeedCategoryOption("Events", "event"),
        FeedCategoryOption("Policy Updates", "policy_update"),
        FeedCategoryOption("Recognition", "recognition"),
        FeedCategoryOption("Other", "other")
    )

    fun formatDisplayTimeAgo(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "Today, 10:04"
        return try {
            val instant = Instant.parse(isoString)
            val now = Instant.now()
            val diffMins = Duration.between(instant, now).toMinutes()
            when {
                diffMins < 60 -> "${if (diffMins <= 0) 1 else diffMins}m ago"
                diffMins < 1440 -> "Today, " + DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
                    .withZone(ZoneId.systemDefault()).format(instant)
                else -> DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)
                    .withZone(ZoneId.systemDefault()).format(instant)
            }
        } catch (_: Exception) {
            "Today, 10:04"
        }
    }

    fun normalizeCategory(raw: String): String {
        return raw.trim().lowercase().replace(Regex("[\\s-]+"), "_")
    }

    val filteredAnnouncements = remember(feedItems, activeCategoryKey, searchQuery) {
        val query = searchQuery.trim().lowercase()
        feedItems.filter { item ->
            val itemCatKey = normalizeCategory(item.postCategory)
            val matchesCategory = activeCategoryKey == "ALL" || itemCatKey == activeCategoryKey

            val author = "${item.createdBy?.firstName.orEmpty()} ${item.createdBy?.lastName.orEmpty()}".trim()
            val matchesSearch = query.isBlank() ||
                    item.title.lowercase().contains(query) ||
                    item.description.lowercase().contains(query) ||
                    author.lowercase().contains(query)

            matchesCategory && matchesSearch
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 1. Top Header Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Employee Feed",
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    StatusBadge(
                        text = "● Live Updates",
                        bgColor = greenBg,
                        textColor = greentext
                    )
                }
                Text(
                    text = "Stay updated with company announcements, HR notices, and workplace updates.",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }
        }

        // 2. Search & Create Feed Action Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            if (tokens.isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FormTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search feed...",
                        containerColor = whiteBg,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = onCreateFeedClick,
                        modifier = Modifier.height(tokens.buttonHeight),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Spacer(Modifier.width(gap * 0.45f))
                        Text(
                            text = "Create Feed",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = whiteBg
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                ) {
                    FormTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search feed...",
                        containerColor = whiteBg
                    )

                    Button(
                        onClick = onCreateFeedClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Spacer(Modifier.width(gap * 0.45f))
                        Text(
                            text = "Create Feed",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = whiteBg
                        )
                    }
                }
            }
        }

        // 3. Category Tabs Strip (Scrollable)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                val isSelected = activeCategoryKey == cat.key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .background(if (isSelected) Primary else light_grey)
                        .clickable { activeCategoryKey = cat.key }
                        .padding(horizontal = gap, vertical = gap * 0.5f)
                ) {
                    Text(
                        text = cat.label,
                        fontSize = tokens.caption,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) whiteBg else TextSecondary
                    )
                }
            }
        }

        // 4. Feed Announcement Cards List (1 column on mobile, 2 columns on tablet)
        if (filteredAnnouncements.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = tokens.screenPadding * 2f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(tokens.iconSize * 2.2f)
                            .clip(CircleShape)
                            .background(light_grey),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = headerGrey,
                            modifier = Modifier.size(tokens.iconSize * 1.1f)
                        )
                    }
                    Text(
                        text = "No updates found",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) "No announcements match the keyword \"$searchQuery\"." else "There are no announcements posted in this category yet.",
                        fontSize = tokens.caption,
                        color = mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            AdaptiveGrid(
                itemsList = filteredAnnouncements,
                columns = if (tokens.isTablet) 2 else 1,
                horizontalSpacing = gap,
                verticalSpacing = gap
            ) { feed ->
                val author = "${feed.createdBy?.firstName.orEmpty()} ${feed.createdBy?.lastName.orEmpty()}".trim().ifBlank { "—" }
                val role = "Executive Office"
                val initials = author.split(" ").filter { it.isNotBlank() }.map { it.take(1) }.take(2).joinToString("").uppercase().ifBlank { "—" }
                val categoryName = feed.postCategory.replace("_", " ").ifBlank { "General" }
                val audienceLabel = if (feed.audience?.type?.contains("Filtered", ignoreCase = true) == true) "Selected Employees" else "All Employees"
                val timeAgo = formatDisplayTimeAgo(feed.publishedAt ?: feed.createdAt)

                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(tokens.iconSize * 2.1f)
                                        .clip(CircleShape)
                                        .background(primary_light),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Primary
                                    )
                                }
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)
                                    ) {
                                        Text(
                                            text = author,
                                            fontSize = tokens.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = title_color,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "• $role",
                                            fontSize = tokens.caption,
                                            color = headerGrey,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = timeAgo,
                                        fontSize = tokens.caption,
                                        color = headerGrey
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Actions",
                                tint = headerGrey,
                                modifier = Modifier
                                    .size(tokens.iconSize)
                                    .clickable { }
                            )
                        }

                        StatusBadge(
                            text = categoryName,
                            bgColor = primary_light,
                            textColor = Primary
                        )

                        Text(
                            text = feed.title,
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Text(
                            text = feed.description,
                            fontSize = tokens.bodySmall,
                            color = TextSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        HorizontalDivider(color = grey_border, thickness = 0.8.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View Details →",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary,
                                modifier = Modifier.clickable { }
                            )
                            Text(
                                text = "Target: $audienceLabel",
                                fontSize = tokens.caption,
                                color = headerGrey
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SUB-TAB 8: TIME LOGS CONTENT
// =========================================================================

private data class TimeLogKpiModel(
    val label: String,
    val value: String,
    val sub: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val valueColor: Color
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun TimeLogsSubTabContent(
    todayAttendance: CheckInOutTodayData?,
    monthLogs: List<CheckInOutTodayData>
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    var selectedDateOffset by remember { mutableLongStateOf(0L) }
    val selectedLocalDate = remember(selectedDateOffset) {
        LocalDate.now().plusDays(selectedDateOffset)
    }
    val isTodaySelected = selectedDateOffset == 0L
    val displayDateHeader = remember(selectedLocalDate) {
        selectedLocalDate.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.US))
    }

    val activeRecord = remember(selectedLocalDate, monthLogs, todayAttendance) {
        val ymd = selectedLocalDate.toString()
        monthLogs.find { it.date?.take(10) == ymd } ?: if (isTodaySelected) todayAttendance else null
    }

    val punches = activeRecord?.punches.orEmpty()
    val workingMins = activeRecord?.totalWorkingMinutes ?: 0
    val breakMins = activeRecord?.totalBreakMinutes ?: 0
    val grossMins = workingMins + breakMins
    val targetMinutes = 480

    @SuppressLint("DefaultLocale")
    fun formatMinutesToDuration(mins: Int): String {
        val h = mins / 60
        val m = mins % 60
        return if (h > 0) "${h}h ${String.format("%02dm", m)}" else "${m} min"
    }

    val firstSwipeInFormatted = formatIsoTimeToAmPm(activeRecord?.firstIn)
    val lastSwipeOutFormatted = formatIsoTimeToAmPm(activeRecord?.lastOut)
    val isOpen = punches.lastOrNull()?.type.equals("in", ignoreCase = true)
    val isComplete = punches.isNotEmpty() && !isOpen && (punches.size % 2 == 0)

    var selectedRange by remember { mutableStateOf("Last 7 Days") }
    var isRangeDropdownExpanded by remember { mutableStateOf(false) }

    var selectedStatus by remember { mutableStateOf("All Statuses") }
    var isStatusDropdownExpanded by remember { mutableStateOf(false) }

    val filteredLogs = remember(monthLogs, selectedRange, selectedStatus) {
        val daysLimit = when (selectedRange) {
            "Last 7 Days" -> 7
            "Last 15 Days" -> 15
            "Last 30 Days" -> 30
            else -> 30
        }
        val cutoffDate = LocalDate.now().minusDays(daysLimit.toLong())

        monthLogs.filter { log ->
            val logDate = try {
                LocalDate.parse(log.date?.take(10) ?: "")
            } catch (_: Exception) {
                null
            }

            val matchesRange = logDate == null || !logDate.isBefore(cutoffDate)
            val matchesStatus = when (selectedStatus) {
                "Complete" -> !log.lastOut.isNullOrBlank()
                "Late" -> log.lateMinutes > 0
                "Incomplete" -> log.lastOut.isNullOrBlank()
                else -> true
            }

            matchesRange && matchesStatus
        }
    }

    val timeLogKpis = listOf(
        TimeLogKpiModel(
            label = "FIRST SWIPE IN",
            value = firstSwipeInFormatted,
            sub = "Studio Terminal",
            icon = Icons.AutoMirrored.Filled.Login,
            iconBg = greenBg,
            iconTint = greentext,
            valueColor = title_color
        ),
        TimeLogKpiModel(
            label = "LAST SWIPE OUT",
            value = if (lastSwipeOutFormatted != "--") lastSwipeOutFormatted else "— Missing —",
            sub = if (lastSwipeOutFormatted != "--") "End of scheduled shift" else "Awaiting swipe-out",
            icon = Icons.AutoMirrored.Filled.Logout,
            iconBg = primary_light,
            iconTint = Primary,
            valueColor = if (lastSwipeOutFormatted != "--") title_color else redText
        ),
        TimeLogKpiModel(
            label = "TOTAL BREAK TIME",
            value = "${breakMins} min",
            sub = "${if (breakMins > 0) "2" else "0"} breaks taken",
            icon = Icons.Default.FreeBreakfast,
            iconBg = yellowBg,
            iconTint = yellowText,
            valueColor = title_color
        ),
        TimeLogKpiModel(
            label = "NET WORKING TIME",
            value = formatMinutesToDuration(workingMins),
            sub = "Target: 8h 00m • " + if (workingMins >= targetMinutes) "Target met" else "Under target",
            icon = Icons.Default.Schedule,
            iconBg = primary_light,
            iconTint = Primary,
            valueColor = title_color
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 1. Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Time Logs",
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
            StatusBadge(
                text = "● Biometric Sync Active",
                bgColor = greenBg,
                textColor = greentext
            )
        }
        Text(
            text = "View your daily swipe-in, swipe-out and break records.",
            fontSize = tokens.caption,
            color = TextSecondary
        )

        // 2. Date Navigator Bar
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(gap * 0.85f),
                verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.35f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .clickable { selectedDateOffset -= 1 }
                            .padding(horizontal = gap * 0.7f, vertical = gap * 0.45f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(tokens.iconSize * 0.68f)
                        )
                        Text("Prev Day", fontSize = tokens.caption, color = TextSecondary)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.45f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .padding(horizontal = gap * 0.85f, vertical = gap * 0.45f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = headerGrey,
                            modifier = Modifier.size(tokens.iconSize * 0.78f)
                        )
                        Text(
                            text = displayDateHeader,
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.35f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .clickable(enabled = !isTodaySelected) { if (!isTodaySelected) selectedDateOffset += 1 }
                            .padding(horizontal = gap * 0.7f, vertical = gap * 0.45f)
                    ) {
                        Text(
                            text = "Next Day",
                            fontSize = tokens.caption,
                            color = if (isTodaySelected) mutedText else TextSecondary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (isTodaySelected) mutedText else TextSecondary,
                            modifier = Modifier.size(tokens.iconSize * 0.68f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "● ${punches.size} Recorded Punches • " + when {
                            punches.isEmpty() -> "No Activity"
                            isComplete -> "Complete Sequence"
                            else -> "Incomplete Sequence"
                        },
                        bgColor = if (isComplete) greenBg else yellowBg,
                        textColor = if (isComplete) greentext else yellowText
                    )

                    Spacer(Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .background(if (isTodaySelected) primary_light else Primary)
                            .clickable(enabled = !isTodaySelected) { selectedDateOffset = 0L }
                            .padding(horizontal = gap * 0.85f, vertical = gap * 0.45f)
                    ) {
                        Text(
                            text = "Today",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = if (isTodaySelected) Primary else whiteBg
                        )
                    }
                }
            }
        }

        // 3. Four KPI Summary Cards (2x2 on mobile, 4-across on tablet)
        AdaptiveGrid(
            itemsList = timeLogKpis,
            columns = if (tokens.isTablet) 4 else 2,
            horizontalSpacing = gap * 0.7f,
            verticalSpacing = gap * 0.7f
        ) { tile ->
            TimeLogKpiTile(
                modifier = Modifier.fillMaxWidth(),
                label = tile.label,
                value = tile.value,
                sub = tile.sub,
                icon = tile.icon,
                iconBg = tile.iconBg,
                iconTint = tile.iconTint,
                valueColor = tile.valueColor
            )
        }

        // 4 & 5. Punch History Timeline + Working Time Breakdown (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "PUNCH HISTORY",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Primary
                                )
                                Text(
                                    text = "${punches.size} recorded swipe-in and swipe-out events for $displayDateHeader.",
                                    fontSize = tokens.caption,
                                    color = headerGrey
                                )
                            }
                        }

                        StatusBadge(
                            text = "Timezone: UTC+05:30",
                            bgColor = light_grey,
                            textColor = TextSecondary
                        )

                        if (punches.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = tokens.screenPadding * 1.5f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No punches recorded for this day.", fontSize = tokens.caption, color = mutedText)
                            }
                        } else {
                            punches.forEachIndexed { index, p ->
                                val isSwipeIn = p.type.equals("in", ignoreCase = true)
                                val isFirst = index == 0
                                val isLast = index == punches.lastIndex

                                val title = when {
                                    isFirst -> "First Check-In"
                                    isLast && !isSwipeIn -> "Final Check-Out"
                                    !isSwipeIn -> "Break Started"
                                    else -> "Returned from Break"
                                }

                                val description = when {
                                    isFirst -> "Started the working day • Studio Terminal"
                                    isLast && !isSwipeIn -> "The working day ended • Studio Terminal"
                                    !isSwipeIn -> "Employee left the active working session"
                                    else -> "Working session resumed"
                                }

                                val status = if (isSwipeIn) "Verified" else "Completed"

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(gap * 0.85f),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = gap * 0.3f)
                                                .size(gap * 0.7f)
                                                .clip(CircleShape)
                                                .background(if (isSwipeIn) greentext else yellowText)
                                        )
                                        if (index < punches.lastIndex) {
                                            Box(
                                                modifier = Modifier
                                                    .width(1.5.dp)
                                                    .height(tokens.cardHeight * 0.55f)
                                                    .background(sectionBorder)
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                        color = light_grey.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, sectionBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(gap * 0.7f),
                                            verticalArrangement = Arrangement.spacedBy(gap * 0.3f)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f, fill = false),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(gap * 0.45f)
                                                ) {
                                                    Text(
                                                        text = formatIsoTimeToAmPm(p.time),
                                                        fontSize = tokens.bodySmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = title_color
                                                    )
                                                    StatusBadge(
                                                        text = if (isSwipeIn) "Swipe In" else "Swipe Out",
                                                        bgColor = if (isSwipeIn) greenBg else yellowBg,
                                                        textColor = if (isSwipeIn) greentext else yellowText
                                                    )
                                                    Text(
                                                        text = title,
                                                        fontSize = tokens.caption,
                                                        fontWeight = FontWeight.Medium,
                                                        color = title_color,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                StatusBadge(
                                                    text = status,
                                                    bgColor = if (isSwipeIn) greenBg else primary_light,
                                                    textColor = if (isSwipeIn) greentext else Primary
                                                )
                                            }

                                            Text(
                                                text = description,
                                                fontSize = tokens.label,
                                                color = headerGrey
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Text(
                            text = "WORKING TIME BREAKDOWN",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Text(
                            text = "Duration breakdown for today",
                            fontSize = tokens.label,
                            color = headerGrey
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("First Swipe In", fontSize = tokens.caption, color = headerGrey)
                            Text(firstSwipeInFormatted, fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Final Swipe Out", fontSize = tokens.caption, color = headerGrey)
                            Text(lastSwipeOutFormatted, fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gross Elapsed Time", fontSize = tokens.caption, color = headerGrey)
                            Text(formatMinutesToDuration(grossMins), fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color)
                        }

                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                            color = yellowBg,
                            border = BorderStroke(1.dp, orangeBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = gap * 0.7f, vertical = gap * 0.45f),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total Break Time", fontSize = tokens.caption, color = yellowText)
                                Text("- ${breakMins} min", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = yellowText)
                            }
                        }

                        HorizontalDivider(color = grey_border, thickness = 0.8.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Net Working Time:", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = title_color)
                            Text(formatMinutesToDuration(workingMins), fontSize = tokens.bodyLarge, fontWeight = FontWeight.SemiBold, color = Primary)
                        }

                        Text(
                            text = "ACTIVITY DISTRIBUTION",
                            fontSize = tokens.label,
                            fontWeight = FontWeight.SemiBold,
                            color = headerGrey
                        )
                        val workPct = if (grossMins > 0) (workingMins.toFloat() / grossMins.toFloat()).coerceIn(0f, 1f) else 1f
                        DataCardProgressBar(progress = workPct, progressColor = complete_button_bg)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                Box(modifier = Modifier.size(gap * 0.45f).clip(CircleShape).background(complete_button_bg))
                                Text("Working (${(workPct * 100).toInt()}%)", fontSize = tokens.label, color = TextSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                                Box(modifier = Modifier.size(gap * 0.45f).clip(CircleShape).background(yellowText))
                                Text("Breaks (${((1f - workPct) * 100).toInt()}%)", fontSize = tokens.label, color = TextSecondary)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                            color = if (isComplete) greenBg else yellowBg,
                            border = BorderStroke(1.dp, if (isComplete) light_blue_border else orangeBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(gap * 0.7f),
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isComplete) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (isComplete) greentext else yellowText,
                                    modifier = Modifier.size(tokens.iconSize * 0.9f)
                                )
                                Column {
                                    Text(
                                        text = if (isComplete) "Standard Day Shift Completed!" else "Shift in progress",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isComplete) greentext else yellowText
                                    )
                                    Text(
                                        text = if (isComplete) "Punch policy compliant" else "A swipe-out is missing for this day",
                                        fontSize = tokens.label,
                                        color = if (isComplete) greentext else yellowText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )

        // 6. Punch Policy & Rules Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                Text(
                    text = "PUNCH POLICY & RULES",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = "Company attendance guidelines",
                    fontSize = tokens.label,
                    color = headerGrey
                )

                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    color = light_grey,
                    border = BorderStroke(0.5.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(gap * 0.75f),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
                    ) {
                        Text("• Minimum 30 min meal break deducted after 6h of continuous work.", fontSize = tokens.caption, color = TextSecondary)
                        Text("• Grace time: 15 mins permissible for morning first swipe.", fontSize = tokens.caption, color = TextSecondary)
                        Text("• Any missing punch can be regularized within 48 hours via 'Request Correction'.", fontSize = tokens.caption, color = TextSecondary)
                    }
                }

                Text(
                    text = "Apply for Punch Regularization →",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary,
                    modifier = Modifier.clickable { }
                )
            }
        }

        // 7. Recent Time Logs Table Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column {
                Column(modifier = Modifier.padding(tokens.screenPadding)) {
                    Text(
                        text = "RECENT TIME LOGS",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    Text(
                        text = "Overview of your past days punch activity and net work duration.",
                        fontSize = tokens.caption,
                        color = headerGrey
                    )

                    Spacer(Modifier.height(gap * 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        FormDropdown(
                            modifier = Modifier.weight(1f),
                            value = selectedRange,
                            expanded = isRangeDropdownExpanded,
                            onExpandChange = { isRangeDropdownExpanded = it },
                            options = listOf("Last 7 Days", "Last 15 Days", "Last 30 Days"),
                            onOptionSelected = {
                                selectedRange = it
                                isRangeDropdownExpanded = false
                            }
                        )

                        FormDropdown(
                            modifier = Modifier.weight(1f),
                            value = selectedStatus,
                            expanded = isStatusDropdownExpanded,
                            onExpandChange = { isStatusDropdownExpanded = it },
                            options = listOf("All Statuses", "Complete", "Late", "Incomplete"),
                            onOptionSelected = {
                                selectedStatus = it
                                isStatusDropdownExpanded = false
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(light_grey)
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.6f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("DATE", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1.2f))
                    Text("FIRST SWIPE IN", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                    Text("LAST SWIPE OUT", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                }

                if (filteredLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding * 1.5f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No time logs found for this period.", fontSize = tokens.caption, color = mutedText)
                    }
                } else {
                    filteredLogs.forEachIndexed { idx, log ->
                        val dateFormatted = log.date?.take(10) ?: "—"
                        val isToday = dateFormatted == LocalDate.now().toString()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding, vertical = gap * 0.7f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(dateFormatted, fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color)
                                if (isToday) {
                                    StatusBadge(text = "Today", bgColor = primary_light, textColor = Primary)
                                }
                            }
                            Text(formatIsoTimeToAmPm(log.firstIn), fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                            Text(formatIsoTimeToAmPm(log.lastOut), fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                        }

                        if (idx < filteredLogs.lastIndex) {
                            HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeLogKpiTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    valueColor: Color = title_color
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier.padding(tokens.extraPadding * 0.85f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.35f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = tokens.label,
                    fontWeight = FontWeight.SemiBold,
                    color = headerGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 1.45f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(tokens.iconSize * 0.78f))
                }
            }
            Text(
                text = value,
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
            Text(
                text = sub,
                fontSize = tokens.label,
                color = headerGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================================================================
// SUB-TAB 9: CAREER HISTORY CONTENT
// =========================================================================

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun CareerHistorySubTabContent(
    profile: MyProfileData?,
    designationDetail: DesignationDetailData? = null
) {
    val tokens = LocalAppTokens.current
    val p = profile
    val des = designationDetail
    val gap = tokens.extraPadding

    fun formatIsoDate(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return "—"
        return try {
            val instant = Instant.parse(dateStr)
            val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)
                .withZone(ZoneId.systemDefault())
            formatter.format(instant)
        } catch (_: Exception) {
            dateStr.take(10)
        }
    }

    fun calculateTenure(doj: String?): String {
        if (doj.isNullOrBlank()) return "Less than a month"
        return try {
            val joinDate = LocalDate.parse(doj.take(10))
            val now = LocalDate.now()
            val period = Period.between(joinDate, now)
            when {
                period.years > 0 -> "${period.years} yr ${period.months} mos"
                period.months > 0 -> "${period.months} mos"
                else -> "Less than a month"
            }
        } catch (_: Exception) {
            "Less than a month"
        }
    }

    val currentDesName = des?.name ?: p?.designationId?.name ?: "—"
    val departmentName = des?.departmentId?.name ?: p?.departmentId?.name ?: "Management"
    val branchName = p?.branchId?.name ?: "Sample - Main Branch"
    val employeeCode = p?.memberId ?: "SAM-001"
    val employeeName = "${p?.firstName ?: ""} ${p?.lastName ?: ""}".trim().ifBlank { "Nithishkumar S" }
    val formattedDoj = formatIsoDate(p?.doj ?: des?.createdAt)
    val totalTenure = calculateTenure(p?.doj ?: des?.createdAt)

    val historyList = des?.history.orEmpty()
    val totalMilestones = historyList.size + 1

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 1. Header Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Career History",
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    StatusBadge(
                        text = "● Verified Record • $employeeCode",
                        bgColor = greenBg,
                        textColor = greentext
                    )
                }
                Text(
                    text = "View your employment journey, role changes and career milestones.",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }
        }

        // 2 & 3. Current Employment + Career Timeline (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.45f)
                            ) {
                                Box(modifier = Modifier.size(gap * 0.55f).clip(CircleShape).background(Primary))
                                Text(
                                    text = "CURRENT EMPLOYMENT",
                                    fontSize = tokens.label,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                            }
                            StatusBadge(
                                text = "● Confirmed • Full Time",
                                bgColor = greenBg,
                                textColor = greentext
                            )
                        }

                        HorizontalDivider(color = grey_border, thickness = 0.8.dp)

                        InfoFieldGrid("Employee Name", employeeName, "Employee ID", employeeCode)
                        InfoFieldGrid("Current Designation", currentDesName, "Department", departmentName)
                        InfoFieldGrid("Branch / Work Location", branchName, "Reporting Manager", "—")
                        InfoFieldGrid("Date Joined", formattedDoj, "Total Tenure", totalTenure)
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CAREER TIMELINE",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "$totalMilestones Milestones",
                                fontSize = tokens.caption,
                                color = headerGrey
                            )
                        }
                        Text(
                            text = "A chronological record of your role changes and employment milestones.",
                            fontSize = tokens.caption,
                            color = headerGrey
                        )

                        // Milestone 1: Current Active Role
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = gap * 0.3f)
                                        .size(gap * 0.7f)
                                        .clip(CircleShape)
                                        .background(greentext)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.5.dp)
                                        .height(tokens.cardHeight * 1.25f)
                                        .background(sectionBorder)
                                )
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                color = whiteBg,
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(gap * 0.75f),
                                    verticalArrangement = Arrangement.spacedBy(gap * 0.3f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Current Role — $currentDesName",
                                            fontSize = tokens.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = title_color,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusBadge(text = "Current", bgColor = greenBg, textColor = greentext)
                                    }
                                    Text(
                                        text = "Effective: ${formatIsoDate(des?.updatedAt)}",
                                        fontSize = tokens.label,
                                        color = headerGrey
                                    )
                                    if (historyList.isNotEmpty()) {
                                        Text(
                                            text = "Previous: ${historyList.first().name} → New: $currentDesName",
                                            fontSize = tokens.label,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = des?.description.orEmpty().ifBlank { "" },
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(gap * 0.3f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Reference: REF-${des?.code ?: "MAD001"}",
                                            fontSize = tokens.label,
                                            color = headerGrey
                                        )
                                        Text(
                                            text = "View Details →",
                                            fontSize = tokens.caption,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Primary
                                        )
                                    }
                                }
                            }
                        }

                        // Milestone 2: Employment Started
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = gap * 0.3f)
                                    .size(gap * 0.7f)
                                    .clip(CircleShape)
                                    .background(headerGrey)
                            )

                            val initialRoleName = historyList.lastOrNull()?.name ?: currentDesName
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                color = whiteBg,
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(gap * 0.75f),
                                    verticalArrangement = Arrangement.spacedBy(gap * 0.3f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Employment Started",
                                            fontSize = tokens.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = title_color
                                        )
                                        StatusBadge(text = "Onboarding Milestone", bgColor = light_grey, textColor = TextSecondary)
                                    }
                                    Text(
                                        text = "Effective: $formattedDoj",
                                        fontSize = tokens.label,
                                        color = headerGrey
                                    )
                                    Text(
                                        text = "Initial Designation: $initialRoleName",
                                        fontSize = tokens.label,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Department: $departmentName  Location: $branchName",
                                        fontSize = tokens.label,
                                        color = headerGrey
                                    )
                                    Text(
                                        text = "Joined $branchName as $initialRoleName.",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(gap * 0.3f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Reference: REF-ONBOARD-$employeeCode",
                                            fontSize = tokens.label,
                                            color = headerGrey
                                        )
                                        Text(
                                            text = "View Details →",
                                            fontSize = tokens.caption,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )

        // 4. Employment History Table Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column {
                Column(modifier = Modifier.padding(tokens.screenPadding)) {
                    Text(
                        text = "EMPLOYMENT HISTORY",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    Text(
                        text = "Official service records and assignments table.",
                        fontSize = tokens.caption,
                        color = headerGrey
                    )
                    Spacer(Modifier.height(gap * 0.3f))
                    Text(
                        text = "Showing $totalMilestones historical records",
                        fontSize = tokens.label,
                        color = headerGrey
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(light_grey)
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.6f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("EFFECTIVE FROM", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                    Text("EFFECTIVE TO", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                    Text("DESIGNATION", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1.3f))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = gap * 0.7f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(formatIsoDate(des?.updatedAt ?: p?.doj), fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color, modifier = Modifier.weight(1f))
                    Text("Present", fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                    Text(currentDesName, fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color, modifier = Modifier.weight(1.3f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                HorizontalDivider(color = grey_border, thickness = 0.8.dp)

                if (historyList.isNotEmpty()) {
                    historyList.forEach { hist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding, vertical = gap * 0.7f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(formattedDoj, fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                            Text(formatIsoDate(hist.changedAt), fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                            Text(hist.name, fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color, modifier = Modifier.weight(1.3f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = tokens.screenPadding, vertical = gap * 0.7f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formattedDoj, fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text(formatIsoDate(des?.updatedAt), fontSize = tokens.caption, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text(currentDesName, fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = title_color, modifier = Modifier.weight(1.3f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(light_grey.copy(alpha = 0.4f))
                        .padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.2f)
                ) {
                    Text(
                        text = "Official HR Verification Status: Audit Compliant",
                        fontSize = tokens.label,
                        fontWeight = FontWeight.Medium,
                        color = title_color
                    )
                    Text(
                        text = "Last Updated by HR: ${formatIsoDate(des?.updatedAt ?: p?.doj)}",
                        fontSize = tokens.label,
                        color = headerGrey
                    )
                }
            }
        }
    }
}

// =========================================================================
// TEAM DASHBOARD VIEW
// =========================================================================

@Composable
private fun TeamSpaceContent(
    teamData: TeamDashboardData?
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    var searchQuery by remember { mutableStateOf("") }
    var selectedDepartmentFilter by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var selectedMemberId by remember { mutableStateOf("") }
    var selectedProfileTab by remember { mutableStateOf("Activity") }
    val profileTabs = listOf("Activity", "Attendance", "Leave", "Shift", "Requests")

    val members = teamData?.teamMembers.orEmpty()
    val totalCount = teamData?.summary?.totalTeamMembers ?: members.size

    LaunchedEffect(members) {
        if (selectedMemberId.isEmpty() && members.isNotEmpty()) {
            selectedMemberId = members.first()._id
        }
    }

    val filteredMembers = remember(members, searchQuery) {
        if (searchQuery.isBlank()) {
            members
        } else {
            val q = searchQuery.trim().lowercase()
            members.filter { m ->
                val fullName = "${m.firstName} ${m.lastName}".lowercase()
                val code = (m.employeeCode ?: m.memberId ?: "").lowercase()
                fullName.contains(q) || code.contains(q)
            }
        }
    }

    val selectedMember = members.find { it._id == selectedMemberId } ?: members.firstOrNull()

    val teamKpiTiles = listOf(
        OrgKpiModel("Team Members", "$totalCount", Icons.Default.PeopleOutline, Primary, primary_light),
        OrgKpiModel("In Office", "0", Icons.Default.Domain, greentext, greenBg),
        OrgKpiModel("On Leave", "0", Icons.Default.CalendarToday, yellowText, yellowBg),
        OrgKpiModel("WFH", "0", Icons.Default.Home, blueText, primary_light),
        OrgKpiModel("Absent", "$totalCount", Icons.Default.PersonOff, redText, redBg),
        OrgKpiModel("Late Today", "0", Icons.Default.AccessTime, yellowText, yellowBg)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 1. Top 6 KPI Stat Tiles (2 cols on Compact, 3 cols on Tablet)
        AdaptiveGrid(
            itemsList = teamKpiTiles,
            columns = if (tokens.isTablet) 3 else 2,
            horizontalSpacing = gap * 0.7f,
            verticalSpacing = gap * 0.7f
        ) { tile ->
            OrgKpiTile(
                modifier = Modifier.fillMaxWidth(),
                label = tile.label,
                value = tile.value,
                icon = tile.icon,
                iconTint = tile.iconTint,
                iconBg = tile.iconBg
            )
        }

        // 2. Search & Filter Bar
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            val searchBox: @Composable (Modifier) -> Unit = { boxModifier ->
                Row(
                    modifier = boxModifier
                        .height(tokens.fieldHeight)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .background(whiteBg)
                        .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .padding(horizontal = gap * 0.75f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = mutedText,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Spacer(Modifier.width(gap * 0.6f))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = tokens.bodySmall,
                            color = TextPrimary
                        ),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search employee by name or ID...",
                                    fontSize = tokens.bodySmall,
                                    color = mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    )
                }
            }

            val filterControls: @Composable (Modifier) -> Unit = { rowModifier ->
                Row(
                    modifier = rowModifier,
                    horizontalArrangement = Arrangement.spacedBy(gap * 0.6f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.fieldHeight * 0.9f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        color = light_grey
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = gap * 0.7f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("All Departm...", fontSize = tokens.caption, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(tokens.iconSize * 0.9f))
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.fieldHeight * 0.9f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        color = light_grey
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = gap * 0.7f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("All Status", fontSize = tokens.caption, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(tokens.iconSize * 0.9f))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(tokens.fieldHeight * 0.9f)
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .background(whiteBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Filters", tint = TextSecondary, modifier = Modifier.size(tokens.iconSize * 0.9f))
                    }
                }
            }

            if (tokens.isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(gap * 0.85f),
                    horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    searchBox(Modifier.weight(1.2f))
                    filterControls(Modifier.weight(1f))
                }
            } else {
                Column(
                    modifier = Modifier.padding(gap * 0.85f),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                ) {
                    searchBox(Modifier.fillMaxWidth())
                    filterControls(Modifier.fillMaxWidth())
                }
            }
        }

        // 3. Employee Carousel Horizontal Card Strip
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
        ) {
            items(filteredMembers) { m ->
                val isSelected = m._id == selectedMemberId
                val initials = "${m.firstName.take(1)}${m.lastName.take(1)}".uppercase().ifBlank { "EM" }

                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                    color = whiteBg,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Primary else sectionBorder),
                    modifier = Modifier
                        .width(tokens.fieldHeight * 4.6f)
                        .clickable { selectedMemberId = m._id }
                ) {
                    Row(
                        modifier = Modifier.padding(gap * 0.7f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(tokens.iconSize * 2.1f)
                                .clip(CircleShape)
                                .background(primary_light),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(gap * 0.15f)) {
                            Text(
                                text = "${m.firstName} ${m.lastName}",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Team Member",
                                fontSize = tokens.label,
                                color = TextSecondary
                            )
                            StatusBadge(
                                text = "Absent",
                                bgColor = redBg,
                                textColor = redText
                            )
                        }
                    }
                }
            }
        }

        // 4. Selected Employee Detail Card
        if (selectedMember != null) {
            val initials = "${selectedMember.firstName.take(1)}${selectedMember.lastName.take(1)}".uppercase().ifBlank { "EM" }
            val memberTiles = listOf(
                "CHECK-IN" to "--",
                "SHIFT" to "General Shift",
                "WORKING TODAY" to "--",
                "DEPARTMENT" to (selectedMember.departmentId?.name ?: "Management")
            )

            Surface(
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier.padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(tokens.imageDp * 0.7f)
                                    .clip(CircleShape)
                                    .background(primary_light),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = Primary)
                            }
                            Column {
                                Text(
                                    text = "${selectedMember.firstName} ${selectedMember.lastName}",
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                Text(
                                    text = "Team Member • ${selectedMember.employeeCode ?: selectedMember.memberId ?: "—"}",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                                Text(
                                    text = selectedMember.departmentId?.name ?: "Management",
                                    fontSize = tokens.label,
                                    color = headerGrey
                                )
                            }
                        }

                        StatusBadge(
                            text = "Absent",
                            bgColor = redBg,
                            textColor = redText
                        )
                    }

                    AdaptiveGrid(
                        itemsList = memberTiles,
                        columns = if (tokens.isTablet) 4 else 2,
                        horizontalSpacing = gap * 0.7f,
                        verticalSpacing = gap * 0.7f
                    ) { (label, value) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                            color = light_grey
                        ) {
                            Column(modifier = Modifier.padding(gap * 0.7f)) {
                                Text(label, fontSize = tokens.label, color = headerGrey)
                                Text(
                                    text = value,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = gap * 0.3f)
                    ) {
                        items(profileTabs) { tab ->
                            val isTabSelected = selectedProfileTab == tab
                            Column(
                                modifier = Modifier
                                    .clickable { selectedProfileTab = tab }
                                    .padding(bottom = gap * 0.3f)
                            ) {
                                Text(
                                    text = tab,
                                    fontSize = tokens.caption,
                                    fontWeight = if (isTabSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isTabSelected) Primary else TextSecondary
                                )
                                Spacer(Modifier.height(gap * 0.3f))
                                if (isTabSelected) {
                                    Box(
                                        modifier = Modifier
                                            .height(gap * 0.18f)
                                            .width(tokens.fieldHeight * 0.7f)
                                            .background(Primary)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = grey_border, thickness = 1.dp)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.45f)
                    ) {
                        Text(
                            text = "TODAY'S ACTIVITY TIMELINE",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = headerGrey
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No activity punches recorded for today",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            }
        }

        // 5. Today's Team Status Table Card (Adaptive width using BoxWithConstraints)
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
            ) {
                Text(
                    text = "Today's Team Status",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )

                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    color = whiteBg,
                    border = BorderStroke(0.8.dp, sectionBorder)
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val minTableWidth = tokens.fieldHeight * 16f
                        val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth
                        val tableScrollState = rememberScrollState()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(tableScrollState)
                        ) {
                            Row(
                                modifier = Modifier
                                    .width(tableWidth)
                                    .background(light_grey)
                                    .padding(horizontal = gap, vertical = gap * 0.7f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("EMPLOYEE", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(2.2f))
                                Text("STATUS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                                Text("CHECK-IN", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f))
                                Text("SHIFT", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1.2f))
                                Text("WORKING HOURS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1.1f))
                            }

                            HorizontalDivider(color = sectionBorder, thickness = 0.8.dp)

                            members.forEachIndexed { index, m ->
                                val initials = "${m.firstName.take(1)}${m.lastName.take(1)}".uppercase().ifBlank { "EM" }

                                Row(
                                    modifier = Modifier
                                        .width(tableWidth)
                                        .clickable { selectedMemberId = m._id }
                                        .padding(horizontal = gap, vertical = gap * 0.85f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(2.2f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(tokens.iconSize * 1.85f)
                                                .clip(CircleShape)
                                                .background(primary_light),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = initials,
                                                fontSize = tokens.caption,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Primary
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${m.firstName} ${m.lastName}",
                                                fontSize = tokens.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = title_color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = m.employeeCode ?: m.memberId ?: "—",
                                                fontSize = tokens.label,
                                                color = headerGrey,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f)) {
                                        StatusBadge(
                                            text = "Absent",
                                            bgColor = redBg,
                                            textColor = redText
                                        )
                                    }

                                    Text(
                                        text = "--",
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )

                                    Text(
                                        text = "General Shift",
                                        fontSize = tokens.bodySmall,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1.2f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = "--",
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary,
                                        modifier = Modifier.weight(1.1f),
                                        maxLines = 1
                                    )
                                }

                                if (index < members.lastIndex) {
                                    HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Weekly Attendance Table Card (Adaptive width using BoxWithConstraints)
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier.padding(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
            ) {
                Text(
                    text = "Weekly Attendance",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )

                Surface(
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    color = whiteBg,
                    border = BorderStroke(0.8.dp, sectionBorder)
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val minTableWidth = tokens.fieldHeight * 14f
                        val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth
                        val weeklyScrollState = rememberScrollState()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(weeklyScrollState)
                        ) {
                            Row(
                                modifier = Modifier
                                    .width(tableWidth)
                                    .background(light_grey)
                                    .padding(horizontal = gap, vertical = gap * 0.7f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("EMPLOYEE", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(2.2f))
                                listOf("MON", "TUE", "WED", "THU", "FRI").forEach { day ->
                                    Text(day, fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                }
                            }

                            HorizontalDivider(color = sectionBorder, thickness = 0.8.dp)

                            members.forEachIndexed { index, m ->
                                val initials = "${m.firstName.take(1)}${m.lastName.take(1)}".uppercase().ifBlank { "EM" }

                                Row(
                                    modifier = Modifier
                                        .width(tableWidth)
                                        .clickable { selectedMemberId = m._id }
                                        .padding(horizontal = gap, vertical = gap * 0.85f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(2.2f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(tokens.iconSize * 1.65f)
                                                .clip(CircleShape)
                                                .background(primary_light),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = initials,
                                                fontSize = tokens.label,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Primary
                                            )
                                        }
                                        Text(
                                            text = "${m.firstName} ${m.lastName}",
                                            fontSize = tokens.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = title_color,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    listOf("--", "A", "--", "--", "--").forEach { cell ->
                                        val isAbsent = cell == "A"
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(tokens.iconSize * 2f)
                                                    .height(tokens.iconSize * 1.45f)
                                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                                    .background(if (isAbsent) redBg else light_grey),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = cell,
                                                    fontSize = tokens.caption,
                                                    fontWeight = if (isAbsent) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isAbsent) redText else mutedText
                                                )
                                            }
                                        }
                                    }
                                }

                                if (index < members.lastIndex) {
                                    HorizontalDivider(color = grey_border, thickness = 0.8.dp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7 & 8. Team Shift Distribution + Pending Team Requests (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        Text(
                            text = "Team Shift Distribution",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)
                        ) {
                            Box(
                                modifier = Modifier.size(tokens.cardHeight * 0.9f),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = Primary,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = tokens.extraPadding.toPx() * 0.85f, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$totalCount",
                                        fontSize = tokens.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "Total",
                                        fontSize = tokens.label,
                                        color = headerGrey
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(gap * 0.45f)
                            ) {
                                Box(modifier = Modifier.size(gap * 0.55f).clip(CircleShape).background(Primary))
                                Text(
                                    text = "General Shift (100%)",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Text(
                            text = "Pending Team Requests",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 1.4f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No pending team requests",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }
                }
            }
        )

        // 9. Leave Balance Card
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Leave Balance",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = "View Details →",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = Primary
                )
            }
        }
    }
}

// =========================================================================
// SHARED HELPER COMPOSABLES
// =========================================================================

@Composable
private fun MetricBox(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    valueColor: Color
) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
            .background(light_grey)
            .padding(tokens.extraPadding * 0.7f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)) {
            Text(
                text = title,
                fontSize = tokens.caption,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = tokens.bodySmall, color = TextSecondary)
        Text(text = value, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}

@Composable
private fun RequestItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    badgeTextCol: Color
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
            .background(light_grey)
            .padding(tokens.extraPadding * 0.7f),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(tokens.iconSize))
            Column {
                Text(text = title, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(text = subtitle, fontSize = tokens.caption, color = TextSecondary)
            }
        }
        StatusBadge(text = badgeText, bgColor = badgeBg, textColor = badgeTextCol)
    }
}

private data class OverviewKpiModel(
    val title: String,
    val value: String,
    val subLabel: String?,
    val subLabelColor: Color,
    val icon: ImageVector
)

@Composable
private fun OverviewSectionContent(
    orgData: OrgDashboardData?,
    onNavigateToLeave: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToShift: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val totalEmp = orgData?.overview?.totalEmployees ?: 4

    val overviewKpis = listOf(
        OverviewKpiModel("Total Employees", "$totalEmp", "Active workforce", headerGrey, Icons.Default.PeopleOutline),
        OverviewKpiModel("Present Today", "0", "0% of total", greentext, Icons.Default.CheckCircleOutline),
        OverviewKpiModel("On Leave", "0", "0% of total", redText, Icons.Default.CalendarToday),
        OverviewKpiModel("Pending Approvals", "0", "Across modules", TextSecondary, Icons.Default.AssignmentTurnedIn),
        OverviewKpiModel("Payroll This Month", "${formatCurrency()} 0", "Processed payout", headerGrey, Icons.Default.AccountBalanceWallet),
        OverviewKpiModel("Training Due", "0", "Employees", greentext, Icons.Default.School),
        OverviewKpiModel("Open Exit Cases", "1", "In progress", yellowText, Icons.AutoMirrored.Filled.Logout)
    )

    val quickActions = listOf(
        Triple("Apply Leave", Icons.Default.FlightTakeoff, redBg),
        Triple("Regularize", Icons.Default.Autorenew, yellowBg),
        Triple("Encashment", Icons.Default.Description, primary_light),
        Triple("Muster", Icons.Default.PersonAddAlt1, greenBg),
        Triple("Expense", Icons.Default.AccountBalanceWallet, redBg),
        Triple("Raise Debit", Icons.AutoMirrored.Filled.ReceiptLong, yellowBg),
        Triple("Requisition", Icons.Default.Build, yellowBg),
        Triple("Helpdesk", Icons.Default.SupportAgent, primary_light)
    )

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // 7 KPI Stat Tiles (2 cols on Compact, 3 cols on Medium, 4 cols on Expanded)
        AdaptiveGrid(
            itemsList = overviewKpis,
            columns = tokens.gridColumns,
            horizontalSpacing = gap * 0.7f,
            verticalSpacing = gap * 0.7f
        ) { kpi ->
            KpiStatCard(
                modifier = Modifier.fillMaxWidth(),
                title = kpi.title,
                value = kpi.value,
                subLabel = kpi.subLabel,
                subLabelColor = kpi.subLabelColor,
                icon = kpi.icon
            )
        }

        // Reporting To + My Team (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Text("REPORTING TO", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = gap * 0.9f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Not assigned", fontSize = tokens.bodySmall, color = mutedText)
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("MY TEAM", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = title_color)
                            Text("View All →", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = Primary)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = gap),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No team members", fontSize = tokens.bodySmall, color = mutedText)
                        }
                    }
                }
            }
        )

        // My Reportees + HR Modules (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("MY REPORTEES", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = title_color)
                            Text("View All →", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = Primary)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = gap),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No reportees", fontSize = tokens.bodySmall, color = mutedText)
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("HR MODULES", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = title_color)
                            Text("View All Modules →", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = Primary)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                color = light_grey
                            ) {
                                Column(modifier = Modifier.padding(gap * 0.7f), verticalArrangement = Arrangement.spacedBy(gap * 0.2f)) {
                                    Icon(Icons.Default.PeopleOutline, contentDescription = null, tint = Primary, modifier = Modifier.size(tokens.iconSize))
                                    Text("4", fontSize = tokens.bodyLarge, fontWeight = FontWeight.SemiBold, color = title_color)
                                    Text("Employee", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = title_color)
                                    Text("Total Employees", fontSize = tokens.label, color = headerGrey)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                color = light_grey
                            ) {
                                Column(modifier = Modifier.padding(gap * 0.7f), verticalArrangement = Arrangement.spacedBy(gap * 0.2f)) {
                                    Icon(Icons.Default.Domain, contentDescription = null, tint = Primary, modifier = Modifier.size(tokens.iconSize))
                                    Text("1", fontSize = tokens.bodyLarge, fontWeight = FontWeight.SemiBold, color = title_color)
                                    Text("Organization", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = title_color)
                                    Text("Departments", fontSize = tokens.label, color = headerGrey)
                                }
                            }
                        }
                    }
                }
            }
        )

        // Leave Balance & Utilization + Weekly Attendance (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("LEAVE BALANCE & UTILIZATION", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                            Text(
                                text = "View Balances →",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary,
                                modifier = Modifier.clickable { onNavigateToLeave() }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = mutedText,
                                modifier = Modifier.size(tokens.iconSize * 0.85f)
                            )
                            Spacer(Modifier.width(gap * 0.4f))
                            Text("No leave balance records assigned.", fontSize = tokens.bodySmall, color = mutedText)
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("WEEKLY ATTENDANCE", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)
                            Text("This Week ", fontSize = tokens.caption, color = TextSecondary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val days = listOf("MON" to "9", "TUE" to "10", "WED" to "11", "THU" to "12", "FRI" to "13", "SAT" to "14", "SUN" to "15")
                            days.forEach { (day, num) ->
                                val isToday = day == "TUE"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        .border(
                                            if (isToday) 1.5.dp else 0.dp,
                                            if (isToday) Primary else Color.Transparent,
                                            RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                                        )
                                        .padding(vertical = gap * 0.45f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(day, fontSize = tokens.label, color = if (isToday) Primary else headerGrey)
                                        Text(num, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = title_color)
                                        Box(
                                            modifier = Modifier
                                                .padding(top = gap * 0.3f)
                                                .size(gap * 0.35f)
                                                .clip(CircleShape)
                                                .background(if (isToday) redText else Color.Transparent)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )

        // Quick Actions + Company Announcements (2 columns on tablet)
        AdaptiveTwoColumnRow(
            isTwoColumn = tokens.isTablet,
            spacing = gap,
            first = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
                    ) {
                        Text("QUICK ACTIONS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = headerGrey)

                        AdaptiveGrid(
                            itemsList = quickActions,
                            columns = 4,
                            horizontalSpacing = gap * 0.45f,
                            verticalSpacing = gap * 0.8f
                        ) { (label, icon, bg) ->
                            QuickActionItem(label = label, icon = icon, bg = bg)
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("COMPANY ANNOUNCEMENTS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = title_color)
                            Text("View All →", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = Primary)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No announcements", fontSize = tokens.bodySmall, color = mutedText)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun KpiStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subLabel: String? = null,
    subLabelColor: Color = greentext,
    icon: ImageVector
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.cardHeight * 0.95f),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = tokens.extraPadding, vertical = tokens.extraPadding * 0.85f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = headerGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(tokens.extraPadding * 0.45f))
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)) {
                Text(
                    text = value,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (!subLabel.isNullOrBlank()) subLabel else " ",
                    fontSize = tokens.label,
                    color = subLabelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    label: String,
    icon: ImageVector,
    bg: Color
) {
    val tokens = LocalAppTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(tokens.fieldHeight * 1.1f)
                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = Primary, modifier = Modifier.size(tokens.iconSize * 1.1f))
        }
        Text(
            text = label,
            fontSize = tokens.label,
            color = title_color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@SuppressLint("NewApi")
private fun formatIsoDateToPretty(isoString: String?): String {
    if (isoString.isNullOrBlank()) return "Today"
    return try {
        val instant = Instant.parse(isoString)
        val formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy").withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (_: Exception) {
        isoString.take(10)
    }
}

@SuppressLint("NewApi")
private fun formatIsoTimeToAmPm(isoString: String?): String {
    if (isoString.isNullOrBlank()) return "--"
    return try {
        val instant = Instant.parse(isoString)
        val formatter = DateTimeFormatter.ofPattern("hh:mm a").withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (_: Exception) {
        "--"
    }
}