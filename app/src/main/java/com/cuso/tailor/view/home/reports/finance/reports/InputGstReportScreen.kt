@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.model.finance.InputGstItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.darkGreenBg
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun InputGstReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val inputList by viewModel.inputGstList.collectAsStateWithLifecycle()
    val summary by viewModel.inputGstSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingInputGst.collectAsStateWithLifecycle()

    LaunchedEffect(searchQuery) {
        viewModel.fetchInputGstReport(page = 1, search = searchQuery)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL PURCHASES (GROSS)",
                value = "${formatCurrency()}${summary?.totalPurchaseValue ?: 0.0}",
                subtitle = "${summary?.totalBills ?: 0} Purchase Bills Incurred",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TAXABLE PURCHASES",
                value = "${formatCurrency()}${summary?.totalTaxableValue ?: 0.0}",
                subtitle = "Raw materials & expenses base",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "NET ELIGIBLE ITC",
                value = "${formatCurrency()}${summary?.netEligibleItc ?: 0.0}",
                subtitle = "GSTR-3B Table 4 Tax Credit",
                icon = Icons.Default.Verified,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "ITC TAX SPLIT",
                value = "C: ${formatCurrency()}${summary?.totalCgst ?: 0} | S: ${formatCurrency()}${summary?.totalSgst ?: 0} | I: ${formatCurrency()}${summary?.totalIgst ?: 0}",
                subtitle = "Reversals: ${formatCurrency()}${summary?.vendorCreditTaxReversal ?: 0}",
                icon = Icons.Default.AccountBalance,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val pagingState = remember(isLoading, inputList) {
        PagingUiState(
            items = inputList,
            isInitialLoading = isLoading && inputList.isEmpty(),
            isLoadingMore = false,
            canLoadMore = false
        )
    }

    val columns = listOf(
        "Bill No" to 140.dp,
        "Tax Type" to 110.dp,
        "Supplier" to 160.dp,
        "GSTIN" to 140.dp,
        "Vendor Ref" to 130.dp,
        "Taxable Value" to 130.dp,
        "CGST" to 110.dp,
        "SGST" to 110.dp,
        "IGST" to 110.dp,
        "Input Tax" to 120.dp,
        "Bill Total" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Input GST Report",
        subtitle = "Detailed register of GST paid on purchase bills, raw materials, and eligible Input Tax Credit (ITC)",
        sectionTitle = "Purchase Tax & ITC Register",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by bill no or supplier...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = inputList,
        itemKey = { it._id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = {},
        onLoadMore = {},
        onClose = onClose,
        emptyMessage = "No purchase tax records found."
    ) { item: InputGstItemDto ->
        Column {
            if (inputList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.billNumber.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.taxType.ifBlank { "ITC" }, bgColor = primary_light, textColor = Primary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.supplierName.ifBlank { "—" }, fontSize = 13.sp, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.supplierGstin.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.supplierBillReference.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text("${formatCurrency()}${item.taxableValue}", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text("${formatCurrency()}${item.cgstAmount}", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text("${formatCurrency()}${item.sgstAmount}", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text("${formatCurrency()}${item.igstAmount}", fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text("${formatCurrency()}${item.totalTax}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text("${formatCurrency()}${item.billValue}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = {}
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}