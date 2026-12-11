package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.BranchOutstandingRowDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun BranchOutstandingPaymentsReportScreen(
    onClose: () -> Unit,
    onViewInvoice: (String) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.outstandingPayments.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchOutstandingPayments(page = 1)
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL OUTSTANDING",
                value = "${formatCurrency()}${kpis?.totalOutstanding ?: 0.0}",
                subtitle = "Total unsettled receivables",
                icon = Icons.Default.MoneyOff,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "TOTAL OVERDUE",
                value = "${formatCurrency()}${kpis?.totalOutstanding ?: 0.0}",
                subtitle = "Past payment due date",
                icon = Icons.Default.HourglassEmpty,
                iconBgColor = yellowBg,
                iconTint = yellowText,
                valueColor = yellowText
            ),
            ReportMetricSpec(
                label = "TOTAL COLLECTED",
                value = "${formatCurrency()}${kpis?.totalCollection ?: 0.0}",
                subtitle = "Realized invoice receipts",
                icon = Icons.Default.Paid,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "PENDING INVOICES",
                value = "${kpis?.totalInvoices ?: 0}",
                subtitle = "Invoices awaiting payment",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBgColor = primary_light,
                iconTint = Primary
            )
        )
    }

    val tableColumns = remember {
        listOf(
            "Branch Name" to 200.dp,
            "Customer Name" to 160.dp,
            "Invoice Number" to 160.dp,
            "Invoice Date" to 130.dp,
            "Due Date" to 130.dp,
            "Invoice Amount (${formatCurrency()})" to 150.dp,
            "Paid Amount (${formatCurrency()})" to 140.dp,
            "Outstanding Amount (${formatCurrency()})" to 160.dp,
            "Payment Status" to 130.dp,
            "Action" to 130.dp
        )
    }

    val rawList = (response?.data as? List<*>) ?: emptyList<Any>()
    val rows = remember(rawList) {
        rawList.mapNotNull { it as? BranchOutstandingRowDto }
    }

    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.branchName.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.invoiceNumber.contains(searchQuery, ignoreCase = true)
        }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Branch-wise Outstanding Payments",
                subtitle = "Tracking customer receivables, unsettled invoices, and overdue balances across branch locations",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Outstanding_Payments",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Outstanding_Payments",
                        items = filteredRows
                    )
                }
            )

            HorizontalDivider(color = dividerColor)

            if (isLoading && response == null) {
                ListSkeleton(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    item {
                        ReportMetricGrid(metrics = metrics)
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by invoice or customer...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Branch-wise Outstanding Invoices",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(tableHorizontalScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = tableColumns)

                                if (filteredRows.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No outstanding invoices recorded.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 200.dp) {
                                                Text(row.branchName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.customerName, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.invoiceNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.invoiceDate, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.dueDate, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.invoiceAmount}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.paidAmount}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text("${formatCurrency()}${row.outstandingAmount}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = redText)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                ReportTablePillBadge(text = row.paymentStatus, bgColor = redBg, textColor = redText)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(
                                                    text = "View Invoice",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Primary,
                                                    modifier = Modifier.clickable { onViewInvoice(row.invoiceNumber) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}