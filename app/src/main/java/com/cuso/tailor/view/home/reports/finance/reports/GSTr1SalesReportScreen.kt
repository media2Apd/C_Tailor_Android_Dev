@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Layers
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
import com.cuso.tailor.model.finance.Gstr1ItemDto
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
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.FilterSectionType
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
fun Gstr1SalesReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val gstr1List by viewModel.gstr1List.collectAsStateWithLifecycle()
    val gstr1Summary by viewModel.gstr1Summary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstr1.collectAsStateWithLifecycle()

    LaunchedEffect(searchQuery) {
        viewModel.fetchGstr1Report(page = 1, search = searchQuery)
    }

    val metrics = remember(gstr1Summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL SALES (GROSS)",
                value = "${formatCurrency()}${gstr1Summary?.totalInvoiceValue ?: 0.0}",
                subtitle = "${gstr1Summary?.totalInvoices ?: 0} Invoices Generated",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL TAXABLE VALUE",
                value = "${formatCurrency()}${gstr1Summary?.totalTaxableValue ?: 0.0}",
                subtitle = "Base revenue without tax",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL OUTPUT GST",
                value = "${formatCurrency()}${gstr1Summary?.totalTaxAmount ?: 0.0}",
                subtitle = "CGST + SGST + IGST liability",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "FILING BREAKDOWN",
                value = "0 B2B | 0 B2CL | ${gstr1Summary?.b2csCount ?: 0} B2CS",
                subtitle = "${gstr1Summary?.creditNotesCount ?: 0} Credit Notes",
                icon = Icons.Default.Layers,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val filterSections = remember {
        listOf(
            FilterSection(
                title = "Supply Type",
                icon = Icons.Filled.Category,
                type = FilterSectionType.CHIP_ROW,
                options = listOf(
                    FilterOption("all", "All Supplies", isSelected = true),
                    FilterOption("b2cs", "B2CS"),
                    FilterOption("b2b", "B2B")
                )
            )
        )
    }

    val pagingState = remember(isLoading, gstr1List) {
        PagingUiState(
            items = gstr1List,
            isInitialLoading = isLoading && gstr1List.isEmpty(),
            isLoadingMore = false,
            canLoadMore = false
        )
    }

    val columns = listOf(
        "Invoice No" to 140.dp,
        "Supply Type" to 110.dp,
        "Customer" to 160.dp,
        "GSTIN" to 140.dp,
        "POS" to 100.dp,
        "Taxable Value" to 130.dp,
        "CGST" to 110.dp,
        "SGST" to 110.dp,
        "IGST" to 110.dp,
        "Total Tax" to 120.dp,
        "Invoice Total" to 130.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "GSTR-1 Sales Report",
        subtitle = "Detailed statement of outward supplies, taxable sales, rate-wise GST breakdown, and client categories",
        sectionTitle = "Outward Supplies Audit Register",
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        searchPlaceholder = "Search by invoice no or customer name...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = gstr1List,
        itemKey = { it._id },
        filterSections = filterSections,
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = {},
        onLoadMore = {},
        onClose = onClose,
        emptyMessage = "No outward supplies found."
    ) { item: Gstr1ItemDto ->
        Column {
            if (gstr1List.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.invoiceNumber.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.supplyType.ifBlank { "B2CS" }, bgColor = primary_light, textColor = Primary)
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
                            label = "View Invoice",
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