@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.SouthWest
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
import com.cuso.tailor.model.finance.GstRateBreakdownItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.activity_purple_bg
import com.cuso.tailor.ui.theme.blueText
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.ReportViewModel

@Composable
fun GstSummaryReportScreen(
    onClose: () -> Unit,
    onViewDetail: (GstRateBreakdownItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val gstData by viewModel.gstSummaryData.collectAsState()
    val isLoading by viewModel.isLoadingGstSummary.collectAsState()
    val filteredList by viewModel.filteredGstRateBreakdownList.collectAsState()
    val searchQuery by viewModel.gstRateSearchQuery.collectAsState()

    val pagingState = remember(filteredList, isLoading) {
        PagingUiState(
            items = filteredList,
            isInitialLoading = isLoading,
            isLoadingMore = false,
            canLoadMore = false
        )
    }

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Tax Type",
                    options = listOf(
                        FilterOption("CGST", "CGST"),
                        FilterOption("SGST", "SGST"),
                        FilterOption("IGST", "IGST")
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
        viewModel.loadGstSummaryReport()
    }

    val summary = gstData?.summary
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL OUTPUT TAX",
                value = viewModel.formatCurrency(summary?.totalOutputTax ?: 0.0),
                subtitle = "Collected on sales & returns",
                icon = Icons.Default.NorthEast,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "INPUT TAX CREDIT (ITC)",
                value = viewModel.formatCurrency(summary?.totalInputTaxCredit ?: 0.0),
                subtitle = "Eligible purchase & expense tax",
                icon = Icons.Default.SouthWest,
                valueColor = blueText,
                iconTint = blueText,
                iconBgColor = activity_purple_bg
            ),
            ReportMetricSpec(
                label = "NET TAX PAYABLE",
                value = viewModel.formatCurrency(summary?.netTaxPayable ?: 0.0),
                subtitle = "Payable to tax authority",
                icon = Icons.Default.Balance,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ITC CARRY FORWARD",
                value = viewModel.formatCurrency(summary?.itcCarryForward ?: 0.0),
                subtitle = "Excess tax credit balance",
                icon = Icons.Default.Description,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val periodSubtitle = gstData?.period?.let { period ->
        if (period.from.isNotBlank() && period.to.isNotBlank()) "${period.from} - ${period.to}" else null
    }

    val columns = listOf(
        "Tax Name / Type" to 160.dp,
        "Rate (%)" to 100.dp,
        "Outward Taxable" to 140.dp,
        "Output Tax" to 130.dp,
        "Inward Taxable" to 140.dp,
        "Input Tax (ITC)" to 130.dp,
        "Net Tax Payable" to 140.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "GST / Tax Summary Report",
        subtitle = periodSubtitle,
        sectionTitle = "Rate-Wise Tax Breakdown (GSTR-3B Register)",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onGstRateSearchQueryChange,
        searchPlaceholder = "Search by tax type or rate...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { "${it.taxName}_${it.ratePercent}" },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val taxTypes = updated.find { it.title == "Tax Type" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyGstTaxTypeFilters(taxTypes)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearGstFilters()
        },
        onLoadMore = {},
        onShareClick = { DynamicIslandManager.showSuccess("GST summary report link ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("GST summary report export started") },
        onClose = onClose,
        emptyMessage = "No rate-wise GST tax breakdown records found."
    ) { item: GstRateBreakdownItemDto ->
        val displayTitle = item.taxName.ifBlank {
            "${item.taxType.ifBlank { "GST" }} ${item.ratePercent}%"
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 160.dp) {
                    Text(displayTitle, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 100.dp) {
                    Text("${item.ratePercent}%", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.outputTaxable), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.outputTax), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(viewModel.formatCurrency(item.inputTaxable), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.inputTax), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(
                        text = viewModel.formatCurrency(item.netTax),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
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