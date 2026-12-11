@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.DailyCashSummaryItemDto
import com.cuso.tailor.model.finance.DailyCashTransactionItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.dividerColor
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.ListSkeleton
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.composable.SearchFilterBar
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.home.reports.ReportActionButtonsRow
import com.cuso.tailor.view.home.reports.ReportMetricGrid
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlin.math.abs

@Composable
fun DailyCashBalanceReportScreen(
    onClose: () -> Unit,
    onViewDailyMovement: (DailyCashSummaryItemDto) -> Unit = {},
    onViewTransaction: (DailyCashTransactionItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.dailyCashBalanceReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingDailyCashBalance.collectAsStateWithLifecycle()

    var summarySearchQuery by remember { mutableStateOf("") }
    var txSearchQuery by remember { mutableStateOf("") }
    val summaryScrollState = rememberScrollState()
    val txScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchDailyCashBalanceReport(page = 1, limit = 10)
    }

    val formatAmount: (Double) -> String = remember {
        { amount ->
            val absVal = abs(amount)
            val num = if (absVal % 1.0 == 0.0) absVal.toLong().toString() else "%.2f".format(absVal)
            if (amount < 0.0) "-${formatCurrency()}$num" else "${formatCurrency()}$num"
        }
    }

    val kpis = response?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "OPENING CASH BALANCE",
                value = formatAmount(kpis?.openingCashBalance ?: 0.0),
                subtitle = "Cash in drawer at start",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL CASH RECEIVED",
                value = formatAmount(kpis?.totalCashReceived ?: 0.0),
                subtitle = "Sales + receipts intake",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "TOTAL CASH PAID",
                value = formatAmount(kpis?.totalCashPaid ?: 0.0),
                subtitle = "Expenses & supplier payouts",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "BANK DEPOSIT",
                value = formatAmount(kpis?.bankDeposit ?: 0.0),
                subtitle = "Contra sent to bank",
                icon = Icons.Default.AccountBalance,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "CLOSING CASH BALANCE",
                value = formatAmount(kpis?.closingCashBalance ?: 0.0),
                subtitle = "Net physical cash on hand",
                icon = Icons.Default.Payments,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            )
        )
    }

    val dailySummaryList = response?.dailySummary.orEmpty()
    val filteredSummary = remember(dailySummaryList, summarySearchQuery) {
        if (summarySearchQuery.isBlank()) dailySummaryList
        else dailySummaryList.filter {
            it.branchName.contains(summarySearchQuery, ignoreCase = true) ||
                    it.date.contains(summarySearchQuery, ignoreCase = true)
        }
    }

    val transactions = response?.data.orEmpty()
    val filteredTransactions = remember(transactions, txSearchQuery) {
        if (txSearchQuery.isBlank()) transactions
        else transactions.filter {
            it.voucherNumber.contains(txSearchQuery, ignoreCase = true) ||
                    it.description.contains(txSearchQuery, ignoreCase = true) ||
                    it.enteredBy.contains(txSearchQuery, ignoreCase = true)
        }
    }

    val summaryColumns = remember {
        listOf(
            "Date" to 120.dp,
            "Branch Name" to 210.dp,
            "Opening Balance" to 140.dp,
            "Cash Collection" to 140.dp,
            "Other Cash Receipts" to 150.dp,
            "Cash Expenses" to 130.dp,
            "Cash Payments" to 130.dp,
            "Bank Deposit" to 130.dp,
            "Closing Balance" to 140.dp,
            "Action" to 80.dp
        )
    }

    val txColumns = remember {
        listOf(
            "Transaction Date" to 130.dp,
            "Voucher Number" to 150.dp,
            "Description" to 190.dp,
            "Transaction Type" to 140.dp,
            "Cash In (${formatCurrency()})" to 120.dp,
            "Cash Out (${formatCurrency()})" to 120.dp,
            "Running Balance (${formatCurrency()})" to 150.dp,
            "Entered By" to 130.dp,
            "Action" to 80.dp
        )
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Daily Cash Balance",
                subtitle = "Consolidated day-by-day cash drawer positions, sales intake, operational expenses, and bank deposits",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(context, coroutineScope, "Daily_Cash_Balance", filteredTransactions)
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(context, coroutineScope, "Daily_Cash_Balance", filteredTransactions)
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
                    item { ReportMetricGrid(metrics = metrics) }

                    // Section 1: Day-wise Branch Cash Movement
                    item {
                        Text(
                            text = "Day-wise Branch Cash Movement",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    item {
                        SearchFilterBar(
                            query = summarySearchQuery,
                            onQueryChange = { summarySearchQuery = it },
                            placeholder = "Search by branch or date...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(summaryScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = summaryColumns)
                                if (filteredSummary.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No daily branch cash movement records found.", fontSize = tokens.bodySmall, color = mutedText)
                                    }
                                } else {
                                    filteredSummary.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 120.dp) { Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 210.dp) { Text(row.branchName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary) }
                                            ReportTableCell(width = 140.dp) { Text(formatAmount(row.openingBalance), fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 140.dp) { Text(formatAmount(row.cashCollection), fontSize = tokens.bodySmall, color = greentext) }
                                            ReportTableCell(width = 150.dp) { Text(formatAmount(row.otherCashReceipts), fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 130.dp) { Text(formatAmount(row.cashExpenses), fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 130.dp) { Text(formatAmount(row.cashPayments), fontSize = tokens.bodySmall, color = redText) }
                                            ReportTableCell(width = 130.dp) { Text(formatAmount(row.bankDeposit), fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 140.dp) { Text(formatAmount(row.closingBalance), fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary) }
                                            ReportTableActionCell(
                                                actions = listOf(MenuAction("View", Icons.Default.Visibility) { onViewDailyMovement(row) }),
                                                width = 80.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Daily Transaction Details
                    item {
                        Spacer(Modifier.height(tokens.extraPadding * 0.5f))
                        Text(
                            text = "Daily Transaction Details",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    item {
                        SearchFilterBar(
                            query = txSearchQuery,
                            onQueryChange = { txSearchQuery = it },
                            placeholder = "Search voucher, description, staff...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(txScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = txColumns)
                                if (filteredTransactions.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No daily cash transactions found.", fontSize = tokens.bodySmall, color = mutedText)
                                    }
                                } else {
                                    filteredTransactions.forEach { row ->
                                        val isCashIn = row.cashIn > 0.0
                                        ReportTableRow {
                                            ReportTableCell(width = 130.dp) { Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 150.dp) { Text(row.voucherNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary) }
                                            ReportTableCell(width = 190.dp) { Text(row.description, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 140.dp) {
                                                ReportTablePillBadge(
                                                    text = row.transactionType,
                                                    bgColor = if (isCashIn) greenBg else redBg,
                                                    textColor = if (isCashIn) greentext else redText
                                                )
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                Text(
                                                    text = if (row.cashIn > 0.0) formatAmount(row.cashIn) else "—",
                                                    fontSize = tokens.bodySmall,
                                                    color = if (row.cashIn > 0.0) greentext else mutedText
                                                )
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                Text(
                                                    text = if (row.cashOut > 0.0) formatAmount(row.cashOut) else "—",
                                                    fontSize = tokens.bodySmall,
                                                    color = if (row.cashOut > 0.0) redText else mutedText
                                                )
                                            }
                                            ReportTableCell(width = 150.dp) { Text(formatAmount(row.runningBalance), fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary) }
                                            ReportTableCell(width = 130.dp) { Text(row.enteredBy, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableActionCell(
                                                actions = listOf(MenuAction("View", Icons.Default.Visibility) { onViewTransaction(row) }),
                                                width = 80.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(tokens.extraPadding)) }
                }
            }
        }
    }
}