@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Receipt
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
import com.cuso.tailor.model.finance.OutputGstItemDto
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
fun OutputGstReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val outputList by viewModel.outputGstList.collectAsStateWithLifecycle()
    val summary by viewModel.outputGstSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingOutputGst.collectAsStateWithLifecycle()

    LaunchedEffect(searchQuery) {
        viewModel.fetchOutputGstReport(page = 1, search = searchQuery)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL SALES (GROSS)",
                value = "${formatCurrency()}${summary?.totalInvoiceValue ?: 0.0}",
                subtitle = "${summary?.totalInvoices ?: 0} Invoices Generated",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL TAXABLE VALUE",
                value = "${formatCurrency()}${summary?.totalTaxableValue ?: 0.0}",
                subtitle = "Base revenue without tax",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "NET OUTPUT GST PAYABLE",
                value = "${formatCurrency()}${summary?.netOutputGstPayable ?: 0.0}",
                subtitle = "Gross Tax minus Credit Notes",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "TAX BREAKDOWN",
                value = "C: ${formatCurrency()}${summary?.totalCgst ?: 0} | S: ${formatCurrency()}${summary?.totalSgst ?: 0} | I: ${formatCurrency()}${summary?.totalIgst ?: 0}",
                subtitle = "Reversals (CN): ${formatCurrency()}${summary?.creditNoteTaxReversal ?: 0}",
                icon = Icons.Default.AccountBalance,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val pagingState = remember(isLoading, outputList) {
        PagingUiState(
            items = outputList,
            isInitialLoading = isLoading && outputList.isEmpty(),
            isLoadingMore = false,
            canLoadMore = false
        )
    }

    val columns = listOf(
        "Invoice No" to 140.dp,
        "Tax Type" to 110.dp,
        "Customer" to 160.dp,
        "GSTIN" to 140.dp,
        "POS" to 100.dp,
        "Taxable Value" to 130.dp,
        "CGST" to 110.dp,
        "SGST" to 110.dp,
        "IGST" to 110.dp,
        "Total GST" to 120.dp,
        "Invoice Total" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Output GST Report",
        subtitle = "Comprehensive register of GST collected on sales, outward supplies, and net statutory tax liabilities",
        sectionTitle = "Sales Tax Collections Register",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by invoice no or customer...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = outputList,
        itemKey = { it._id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = {},
        onLoadMore = {},
        onClose = onClose,
        emptyMessage = "No output tax records found."
    ) { item: OutputGstItemDto ->
        Column {
            if (outputList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.invoiceNumber.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.taxType.ifBlank { "Output" }, bgColor = primary_light, textColor = Primary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.customerName.ifBlank { "—" }, fontSize = 13.sp, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.customerGstin.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 100.dp) {
                    Text(item.placeOfSupply.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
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
                    Text("${formatCurrency()}${item.invoiceValue}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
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