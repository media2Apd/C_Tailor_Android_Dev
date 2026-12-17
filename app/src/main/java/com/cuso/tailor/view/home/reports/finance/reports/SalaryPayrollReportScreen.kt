package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun SalaryPayrollReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val reportData by viewModel.salaryPayrollReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }

    LaunchedEffect(search) {
        viewModel.fetchSalaryPayrollReport(search = search.ifBlank { null })
    }

    val kpis = reportData?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL SALARY",
                value = "₹${kpis?.totalSalary?.toLong() ?: 0}",
                subtitle = "Monthly gross entitlement",
                icon = Icons.Default.Payments,
                valueColor = Primary
            ),
            ReportMetricSpec(
                label = "ADVANCES PAID",
                value = "₹${kpis?.totalAdvances?.toLong() ?: 0}",
                subtitle = "Salary advances released",
                icon = Icons.Default.AccountBalanceWallet,
                valueColor = TextPrimary
            ),
            ReportMetricSpec(
                label = "NET SALARY PAID",
                value = "₹${kpis?.netSalaryPaid?.toLong() ?: 0}",
                subtitle = "Disbursed via bank / cash",
                icon = Icons.Default.CheckCircle,
                valueColor = Color(0xFF10B981)
            ),
            ReportMetricSpec(
                label = "PENDING SALARY",
                value = "₹${kpis?.pendingSalary?.toLong() ?: 0}",
                subtitle = "Payable dues",
                icon = Icons.Default.Pending,
                valueColor = Color(0xFFEF4444)
            )
        )
    }

    val columns = listOf(
        "Employee" to 160.dp,
        "Code" to 100.dp,
        "Department" to 140.dp,
        "Month" to 110.dp,
        "Basic" to 110.dp,
        "Net Salary" to 120.dp,
        "Status" to 110.dp
    )

    val items = reportData?.data.orEmpty()

    ReportInfinitelyPaginatedScaffold(
        title = "Salary & Payroll",
        subtitle = "Employee salary, salary advances, deductions, and payment status",
        sectionTitle = "Payroll History",
        searchQuery = search,
        onSearchQueryChange = { search = it },
        searchPlaceholder = "Search employee name, code...",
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
        emptyMessage = "No payroll records found for this period",
        tableColumns = columns
    ) { row ->
        ReportTableRow {
            ReportTableCell(160.dp) { Text(row.employeeName, fontWeight = FontWeight.SemiBold) }
            ReportTableCell(100.dp) { Text(row.employeeCode, color = TextSecondary) }
            ReportTableCell(140.dp) { ReportTablePillBadge(row.department) }
            ReportTableCell(110.dp) { Text(row.month) }
            ReportTableCell(110.dp) { Text("₹${row.basicSalary.toLong()}") }
            ReportTableCell(120.dp) { Text("₹${row.netSalary.toLong()}", fontWeight = FontWeight.Bold, color = Primary) }
            ReportTableCell(110.dp) {
                ReportTablePillBadge(
                    text = row.paymentStatus,
                    bgColor = if (row.paymentStatus.equals("Paid", true)) Color(0xFFE6F4EA) else Color(0xFFFEE2E2),
                    textColor = if (row.paymentStatus.equals("Paid", true)) Color(0xFF137333) else Color(0xFFB91C1C)
                )
            }
        }
    }
}