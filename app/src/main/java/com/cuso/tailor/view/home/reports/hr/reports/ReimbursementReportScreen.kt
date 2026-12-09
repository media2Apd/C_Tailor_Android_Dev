@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.hr.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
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
import com.cuso.tailor.model.report.ReimbursementRecordDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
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
fun ReimbursementReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ReimbursementRecordDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val analytics by viewModel.reimbursementAnalytics.collectAsState()
    val pagingState by viewModel.reimbursementPagingState.collectAsState()
    val filteredList by viewModel.filteredReimbursementList.collectAsState()
    val searchQuery by viewModel.reimbursementSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Approval Status",
                    options = listOf(
                        FilterOption("Pending_Approval", "Pending Approval"),
                        FilterOption("Approved", "Approved"),
                        FilterOption("Paid", "Paid"),
                        FilterOption("Rejected", "Rejected"),
                        FilterOption("Cancelled", "Cancelled")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Payment Status",
                    options = listOf(
                        FilterOption("Paid", "Paid"),
                        FilterOption("Not_Paid", "Not Paid"),
                        FilterOption("Payment_Pending", "Payment Pending")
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
        viewModel.loadReimbursementReport()
    }

    val summary = analytics?.reimbursementSummary
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CLAIMS FILED",
                value = (summary?.totalClaims ?: 0).toString(),
                subtitle = "All submitted requests",
                icon = Icons.Default.Description,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL CLAIM VALUE",
                value = viewModel.formatCurrency(summary?.totalClaimAmount ?: 0.0),
                subtitle = "Claimed expenses",
                icon = Icons.Default.CurrencyRupee,
                valueColor = purpleText,
                subtitleColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "SETTLED & PAID",
                value = viewModel.formatCurrency(summary?.paidAmount ?: 0.0),
                subtitle = "${summary?.paidClaims ?: 0} claims disbursed",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "PENDING PAYOUTS",
                value = viewModel.formatCurrency(summary?.pendingPaymentAmount ?: 0.0),
                subtitle = "Awaiting finance release",
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Member Name" to 160.dp,
        "Department" to 140.dp,
        "Claim Type" to 140.dp,
        "Expense Date" to 130.dp,
        "Claim Amount" to 130.dp,
        "Approval Status" to 140.dp,
        "Payment Status" to 130.dp,
        "Approver" to 150.dp,
        "Logged Date" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Reimbursement Claims & Settlement Report",
        subtitle = null,
        sectionTitle = "Reimbursement Settlement Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onReimbursementSearchQueryChange,
        searchPlaceholder = "Search by employee, department or claim type...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Approval Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val paymentStatuses = updated.find { it.title == "Payment Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyReimbursementFilters(statuses, paymentStatuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearReimbursementFilters()
        },
        onLoadMore = viewModel::loadMoreReimbursements,
        onShareClick = { DynamicIslandManager.showSuccess("Reimbursement report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Reimbursement report export started") },
        onClose = onClose,
        emptyMessage = "No reimbursement claims found."
    ) { item: ReimbursementRecordDto ->
        val approvalLabel = viewModel.formatStatusLabel(item.status)
        val paymentLabel = viewModel.formatStatusLabel(item.paymentStatus)
        val (statusTextColor, statusBgColor) = when (item.status.lowercase()) {
            "paid", "approved" -> greentext to greenBg
            "rejected", "cancelled" -> redText to redBg
            "pending_approval", "submitted" -> yellowText to yellowBg
            else -> mutedText to light_grey
        }
        val memberName = item.organizationMemberId?.fullName ?: "—"
        val departmentName = item.departmentId?.name?.ifBlank { "—" } ?: "—"
        val expenseDate = viewModel.formatDate(item.expenseDate)
        val loggedDate = viewModel.formatDate(item.createdAt)

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 160.dp) {
                    Text(memberName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(departmentName, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.claimType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(expenseDate, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.totalClaimAmount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                ReportTableCell(width = 140.dp) {
                    ReportTablePillBadge(text = approvalLabel, bgColor = statusBgColor, textColor = statusTextColor)
                }

                ReportTableCell(width = 130.dp) {
                    Text(paymentLabel, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.resolveApproverName().ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(loggedDate, fontSize = 13.sp, color = TextSecondary)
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