@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Cancel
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
import com.cuso.tailor.model.finance.ReceivablesAgingItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.activity_purple_bg
import com.cuso.tailor.ui.theme.blueText
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.orangeBg
import com.cuso.tailor.ui.theme.orangeText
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
fun ReceivablesAgingReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ReceivablesAgingItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.receivablesAgingSummary.collectAsState()
    val pagingState by viewModel.receivablesAgingPagingState.collectAsState()
    val filteredList by viewModel.filteredReceivablesAgingList.collectAsState()
    val searchQuery by viewModel.receivablesAgingSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Aging Status",
                    options = listOf(
                        FilterOption("Active", "Active"),
                        FilterOption("Follow-up", "Follow-up"),
                        FilterOption("Critical", "Critical")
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
        viewModel.loadReceivablesAgingReport()
    }

    val metrics = remember(summary) {
        val buckets = summary?.buckets
        listOf(
            ReportMetricSpec(
                label = "TOTAL AR",
                value = viewModel.formatCurrency(summary?.totalReceivables ?: 0.0),
                subtitle = "Total Outstanding",
                icon = Icons.Default.AttachMoney,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "CURRENT",
                value = viewModel.formatCurrency(summary?.totalCurrent ?: 0.0),
                subtitle = "Not yet due",
                icon = Icons.Default.AccessTime,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "1 - 30 DAYS",
                value = viewModel.formatCurrency(buckets?.days1To30 ?: 0.0),
                subtitle = "Slightly overdue",
                icon = Icons.Default.AccessTime,
                valueColor = blueText,
                iconTint = blueText,
                iconBgColor = activity_purple_bg
            ),
            ReportMetricSpec(
                label = "31 - 60 DAYS",
                value = viewModel.formatCurrency(buckets?.days31To60 ?: 0.0),
                subtitle = "Requires follow-up",
                icon = Icons.Default.AccessTime,
                valueColor = orangeText,
                iconTint = orangeText,
                iconBgColor = orangeBg
            ),
            ReportMetricSpec(
                label = "61 - 90 DAYS",
                value = viewModel.formatCurrency(buckets?.days61To90 ?: 0.0),
                subtitle = "High risk",
                icon = Icons.Default.WarningAmber,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "90+ DAYS",
                value = viewModel.formatCurrency(buckets?.daysOver90 ?: 0.0),
                subtitle = "Critical overdue",
                icon = Icons.Default.Cancel,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Customer Name" to 170.dp,
        "Customer Code" to 130.dp,
        "Mobile" to 130.dp,
        "Current" to 120.dp,
        "1 - 30 Days" to 120.dp,
        "31 - 60 Days" to 120.dp,
        "61 - 90 Days" to 120.dp,
        "90+ Days" to 120.dp,
        "Total Receivables" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Receivables Aging Report (AR Aging)",
        subtitle = "Dynamic overdue bucket analysis of customer outstanding balances based on invoice due dates",
        sectionTitle = "Customer Outstanding & Aging Buckets",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onReceivablesAgingSearchQueryChange,
        searchPlaceholder = "Search by customer name, code or mobile...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.customerId.ifBlank { it.customerCode } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Aging Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyReceivablesAgingFilters(statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearReceivablesAgingFilters()
        },
        onLoadMore = { viewModel.loadReceivablesAgingReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Receivables aging report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Receivables aging report export started") },
        onClose = onClose,
        emptyMessage = "There are no outstanding aging customer records to display."
    ) { item: ReceivablesAgingItemDto ->
        val total = if (item.totalOutstanding > 0.0) item.totalOutstanding else item.totalReceivable
        val d1To30 = item.buckets?.days1To30 ?: item.days1To30
        val d31To60 = item.buckets?.days31To60 ?: item.days31To60
        val d61To90 = item.buckets?.days61To90 ?: item.days61To90
        val dOver90 = item.buckets?.daysOver90 ?: item.daysOver90
        val agingLabel = item.agingStatus.ifBlank {
            item.status.ifBlank {
                when {
                    dOver90 > 0.0 || d61To90 > 0.0 -> "Critical"
                    d31To60 > 0.0 || d1To30 > 0.0 -> "Follow-up"
                    else -> "Active"
                }
            }
        }
        val (badgeTextColor, badgeBgColor) = when (agingLabel.lowercase()) {
            "critical" -> redText to redBg
            "follow-up" -> yellowText to yellowBg
            else -> greentext to greenBg
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 170.dp) {
                    Text(item.customerName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.customerCode.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.mobileNumber.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(item.current), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(d1To30), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(d31To60), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(d61To90), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(dOver90), fontSize = 13.sp, color = redText)
                }

                ReportTableCell(width = 140.dp) {
                    Text(
                        text = viewModel.formatCurrency(total),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = agingLabel, bgColor = badgeBgColor, textColor = badgeTextColor)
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