@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.hr.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ContentCut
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
import com.cuso.tailor.model.report.PieceRateRecordDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.orangeBg
import com.cuso.tailor.ui.theme.orangeText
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
fun PieceRateReportScreen(
    onClose: () -> Unit,
    onViewDetail: (PieceRateRecordDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val analytics by viewModel.pieceRateAnalytics.collectAsState()
    val pagingState by viewModel.pieceRatePagingState.collectAsState()
    val filteredList by viewModel.filteredPieceRateList.collectAsState()
    val searchQuery by viewModel.pieceRateSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Tariff Status",
                    options = listOf(
                        FilterOption("Active", "Active"),
                        FilterOption("Scheduled", "Scheduled"),
                        FilterOption("Expired", "Expired"),
                        FilterOption("Inactive", "Inactive")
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
        viewModel.loadPieceRateReport()
    }

    val summary = analytics?.pieceRateSummary
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL PIECE RATES",
                value = (summary?.totalPieceRates ?: 0).toString(),
                subtitle = "Configured operations",
                icon = Icons.Default.ContentCut,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ACTIVE TARIFFS",
                value = (summary?.activeCount ?: 0).toString(),
                subtitle = "In current workshop use",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "AVG REGULAR PIECE RATE",
                value = viewModel.formatCurrency(summary?.averageRegularRate ?: 0.0),
                subtitle = "Per operation unit",
                icon = Icons.Default.AttachMoney,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "PEAK OPERATION RATE",
                value = viewModel.formatCurrency(summary?.highestRegularRate ?: 0.0),
                subtitle = "Highest craft tariff",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = orangeText,
                iconTint = orangeText,
                iconBgColor = orangeBg
            )
        )
    }

    val columns = listOf(
        "Operation" to 160.dp,
        "Garment Type" to 140.dp,
        "Category" to 140.dp,
        "Regular Rate" to 130.dp,
        "OT Rate" to 120.dp,
        "Effective Date" to 130.dp,
        "Approved By" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Piece Rate Master & Wage Report",
        subtitle = "Tariff Register",
        sectionTitle = "Piece Rate Tariff Schedule",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onPieceRateSearchQueryChange,
        searchPlaceholder = "Search by operation, garment or creator...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Tariff Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyPieceRateFilters(statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearPieceRateFilters()
        },
        onLoadMore = viewModel::loadMorePieceRates,
        onShareClick = { DynamicIslandManager.showSuccess("Piece rate report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Piece rate report export started") },
        onClose = onClose,
        emptyMessage = "No piece rate tariffs found."
    ) { item: PieceRateRecordDto ->
        val (statusTextColor, statusBgColor) = when (item.status.lowercase()) {
            "active" -> greentext to greenBg
            "scheduled" -> yellowText to yellowBg
            "inactive" -> redText to redBg
            else -> mutedText to light_grey
        }
        val effectiveDate = viewModel.formatDate(item.effectiveFrom)

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 160.dp) {
                    Text(item.workflowName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.garmentName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.garmentCategoryName.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.regularRatePerPiece),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(item.otRatePerPiece), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(effectiveDate, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.createdBy.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Active" }, bgColor = statusBgColor, textColor = statusTextColor)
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