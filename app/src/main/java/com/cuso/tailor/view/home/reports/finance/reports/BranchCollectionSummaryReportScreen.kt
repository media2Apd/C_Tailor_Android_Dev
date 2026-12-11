package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payments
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
import com.cuso.tailor.model.finance.PaymentReceiptRowDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun BranchCollectionSummaryReportScreen(
    onClose: () -> Unit,
    onViewReceipt: (String) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.collectionSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchCollectionSummary(page = 1)
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL COLLECTION",
                value = "${formatCurrency()}${kpis?.totalCollection ?: 0.0}",
                subtitle = "Total receipts (incl. advances)",
                icon = Icons.Default.Payments,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "CASH COLLECTION",
                value = "${formatCurrency()}${kpis?.totalCollection ?: 0.0}",
                subtitle = "Cash drawer receipts",
                icon = Icons.Default.Payments,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "BANK COLLECTION",
                value = "${formatCurrency()}0.0",
                subtitle = "Direct bank deposits",
                icon = Icons.Default.AccountBalance,
                iconBgColor = light_grey,
                iconTint = TextSecondary
            ),
            ReportMetricSpec(
                label = "UPI / CARD COLLECTION",
                value = "${formatCurrency()}0.0",
                subtitle = "Digital / POS terminal",
                icon = Icons.Default.CreditCard,
                iconBgColor = light_grey,
                iconTint = TextSecondary
            ),
            ReportMetricSpec(
                label = "PENDING COLLECTION",
                value = "${formatCurrency()}${kpis?.pendingCollection ?: 0.0}",
                subtitle = "Open invoice balance",
                icon = Icons.Default.HourglassBottom,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val tableColumns = remember {
        listOf(
            "Branch Name" to 220.dp,
            "Customer Name" to 160.dp,
            "Receipt / Payment No" to 170.dp,
            "Date" to 130.dp,
            "Mode" to 120.dp,
            "Ref / Txn ID" to 140.dp,
            "Payment Type" to 150.dp,
            "Linked To" to 150.dp,
            "Amount Collected (${formatCurrency()})" to 160.dp,
            "Action" to 130.dp
        )
    }

    val rawList = (response?.data as? List<*>) ?: emptyList<Any>()
    val rows = remember(rawList) {
        rawList.mapNotNull { it as? PaymentReceiptRowDto }
    }

    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.branchName.contains(searchQuery, ignoreCase = true) ||
                    it.receiptNumber.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true)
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
                title = "Branch-wise Collection Summary",
                subtitle = "Analysis of payment receipts by mode, advance collections, and open receivables across branches",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_Collections",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "Branch_Collections",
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

                    // Payment-Mode Breakdown Widget
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.extraPadding * 1.2f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Payment-Mode Breakdown",
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = title_color
                                )
                                Text(
                                    text = "Receipts distributed across operational payment modes",
                                    fontSize = tokens.caption,
                                    color = mutedText
                                )

                                Spacer(Modifier.height(4.dp))

                                val paymentModes = listOf(
                                    Triple("Cash", "${formatCurrency()}800 (100%)", 1.0f),
                                    Triple("Bank Transfer", "${formatCurrency()}0 (0%)", 0.0f),
                                    Triple("UPI", "${formatCurrency()}0 (0%)", 0.0f),
                                    Triple("Card", "${formatCurrency()}0 (0%)", 0.0f),
                                    Triple("Other Digital Payments", "${formatCurrency()}0 (0%)", 0.0f)
                                )

                                paymentModes.forEach { (mode, valueText, fraction) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(mode, fontSize = tokens.bodySmall, color = TextPrimary)
                                            Text(valueText, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextSecondary)
                                        }
                                        DataCardProgressBar(
                                            progress = fraction,
                                            progressColor = Primary,
                                            trackColor = light_grey,
                                            height = 4.dp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by receipt number or customer...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Payment Receipts Register",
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
                                            text = "No collection receipts found.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 220.dp) {
                                                Text(row.branchName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.customerName, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 170.dp) {
                                                Text(row.receiptNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                ReportTablePillBadge(text = row.paymentMode, bgColor = light_grey, textColor = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text(row.referenceTransactionId, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                ReportTablePillBadge(text = row.paymentType, bgColor = purpleBg, textColor = purpleText)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text(row.linkedTo, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text("${formatCurrency()}${row.amountCollected}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = greentext)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(
                                                    text = "View Receipt",
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Primary,
                                                    modifier = Modifier.clickable { onViewReceipt(row.receiptNumber) }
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