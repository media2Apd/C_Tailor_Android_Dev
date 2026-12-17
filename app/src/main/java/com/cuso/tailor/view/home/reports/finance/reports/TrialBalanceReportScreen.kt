package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun TrialBalanceReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val reportData by viewModel.trialBalanceReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    var hideZeroBalances by remember { mutableStateOf(true) }

    LaunchedEffect(hideZeroBalances) {
        viewModel.fetchTrialBalanceReport(hideZeroBalances = hideZeroBalances)
    }

    val kpis = reportData?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL DEBIT",
                value = "₹${kpis?.totalDebit?.toLong() ?: 0}",
                subtitle = "Total closing debit balances",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = Color(0xFF10B981)
            ),
            ReportMetricSpec(
                label = "TOTAL CREDIT",
                value = "₹${kpis?.totalCredit?.toLong() ?: 0}",
                subtitle = "Total closing credit balances",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                valueColor = Primary
            ),
            ReportMetricSpec(
                label = "DIFFERENCE",
                value = if ((kpis?.difference ?: 0.0) == 0.0) "Balanced" else "₹${kpis?.difference?.toLong() ?: 0}",
                subtitle = "Debit - Credit variance",
                icon = Icons.Default.Scale,
                valueColor = Color(0xFF10B981)
            ),
            ReportMetricSpec(
                label = "TOTAL LEDGERS",
                value = "${kpis?.totalLedgers ?: 0}",
                subtitle = "Active accounts compiled",
                icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                valueColor = TextPrimary
            )
        )
    }

    val columns = listOf(
        "Code" to 100.dp,
        "Name" to 180.dp,
        "Ledger Group" to 120.dp,
        "Opening Debit" to 110.dp,
        "Opening Credit" to 110.dp,
        "Period Debit" to 110.dp,
        "Period Credit" to 110.dp,
        "Closing Debit" to 110.dp,
        "Closing Credit" to 110.dp
    )

    val items = reportData?.data.orEmpty()

    ReportInfinitelyPaginatedScaffold(
        title = "Trial Balance",
        subtitle = "Ledger-wise debit and credit summary showing opening balances, period movements, and closing positions",
        sectionTitle = "Ledger Trial Balance",
        searchQuery = "",
        onSearchQueryChange = {},
        searchPlaceholder = "Search code, ledger name, group...",
        metrics = metrics,
        pagingState = PagingUiState(items = items, isInitialLoading = isLoading),
        filteredItems = items,
        itemKey = { it.id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = {},
        onLoadMore = {},
        onClose = onClose,
        tableColumns = columns
    ) { row ->
        ReportTableRow {
            ReportTableCell(100.dp) { Text(row.code, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
            ReportTableCell(180.dp) { Text(row.name, fontSize = 13.sp, fontWeight = FontWeight.Normal) }
            ReportTableCell(120.dp) { ReportTablePillBadge(row.ledgerGroup) }
            ReportTableCell(110.dp) { Text(if (row.openingDebit > 0) "₹${row.openingDebit.toLong()}" else "—", fontSize = 13.sp) }
            ReportTableCell(110.dp) { Text(if (row.openingCredit > 0) "₹${row.openingCredit.toLong()}" else "—", fontSize = 13.sp) }
            ReportTableCell(110.dp) { Text(if (row.periodDebit > 0) "₹${row.periodDebit.toLong()}" else "—", fontSize = 13.sp) }
            ReportTableCell(110.dp) { Text(if (row.periodCredit > 0) "₹${row.periodCredit.toLong()}" else "—", fontSize = 13.sp) }
            ReportTableCell(110.dp) { Text(if (row.closingDebit > 0) "₹${row.closingDebit.toLong()}" else "—", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            ReportTableCell(110.dp) { Text(if (row.closingCredit > 0) "₹${row.closingCredit.toLong()}" else "—", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}