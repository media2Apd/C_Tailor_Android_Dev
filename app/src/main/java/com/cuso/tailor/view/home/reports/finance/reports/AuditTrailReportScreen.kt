package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.material.icons.Icons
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
fun AuditTrailReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val reportData by viewModel.auditTrailReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }

    LaunchedEffect(search) {
        viewModel.fetchAuditTrailReport(search = search.ifBlank { null })
    }

    val kpis = reportData?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ACTIVITIES",
                value = "${kpis?.totalActivities ?: 0}",
                subtitle = "Total logged events",
                icon = Icons.Default.History,
                valueColor = TextPrimary
            ),
            ReportMetricSpec(
                label = "CREATED RECORDS",
                value = "${kpis?.createdRecords ?: 0}",
                subtitle = "New records added",
                icon = Icons.Default.AddCircleOutline,
                valueColor = Color(0xFF10B981)
            ),
            ReportMetricSpec(
                label = "UPDATED RECORDS",
                value = "${kpis?.updatedRecords ?: 0}",
                subtitle = "Modifications applied",
                icon = Icons.Default.Edit,
                valueColor = Primary
            ),
            ReportMetricSpec(
                label = "DELETED RECORDS",
                value = "${kpis?.deletedRecords ?: 0}",
                subtitle = "Removed / purged items",
                icon = Icons.Default.DeleteOutline,
                valueColor = Color(0xFFEF4444)
            )
        )
    }

    val columns = listOf(
        "Date & Time" to 130.dp,
        "User Name" to 140.dp,
        "User Role" to 140.dp,
        "Module Name" to 140.dp,
        "Record ID" to 180.dp,
        "Action Type" to 110.dp,
        "Description" to 240.dp,
        "Previous Value" to 120.dp,
        "Updated Value" to 120.dp,
        "IP Address" to 110.dp
    )

    val items = reportData?.data.orEmpty()

    ReportInfinitelyPaginatedScaffold(
        title = "Audit Trail",
        subtitle = "User-wise financial transaction and modification history showing created, updated, and deleted records",
        sectionTitle = "Activity History",
        searchQuery = search,
        onSearchQueryChange = { search = it },
        searchPlaceholder = "Search user, role, module, record, IP...",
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
            ReportTableCell(130.dp) { Text(row.dateTime, fontSize = 12.sp) }
            ReportTableCell(140.dp) { Text(row.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            ReportTableCell(140.dp) { Text(row.userRole, color = TextSecondary, fontSize = 12.sp) }
            ReportTableCell(140.dp) { Text(row.moduleName, fontWeight = FontWeight.Medium, fontSize = 13.sp) }
            ReportTableCell(180.dp) { Text(row.recordId, color = Primary, fontSize = 12.sp) }
            ReportTableCell(110.dp) {
                val (bg, txt) = when (row.actionType.uppercase()) {
                    "CREATE" -> Color(0xFFE6F4EA) to Color(0xFF137333)
                    "UPDATE" -> Color(0xFFFEF3C7) to Color(0xFFD97706)
                    "DELETE" -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
                    else -> light_grey to TextSecondary
                }
                ReportTablePillBadge(text = row.actionType, bgColor = bg, textColor = txt)
            }
            ReportTableCell(240.dp) { Text(row.description, maxLines = 1) }
            ReportTableCell(120.dp) { Text(row.previousValue, color = TextSecondary) }
            ReportTableCell(120.dp) { Text(row.updatedValue, fontWeight = FontWeight.Medium) }
            ReportTableCell(110.dp) { Text(row.ipAddress, color = headerGrey) }
        }
    }
}