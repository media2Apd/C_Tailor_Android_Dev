@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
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
import com.cuso.tailor.model.finance.BankWiseAccountCardDto
import com.cuso.tailor.model.finance.BankWiseTransactionItemDto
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
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.ListSkeleton
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.composable.SearchFilterBar
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.home.reports.ReportActionButtonsRow
import com.cuso.tailor.view.home.reports.ReportEmptyState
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
fun BankWiseTransactionReportScreen(
    onClose: () -> Unit,
    onViewBankDetails: (BankWiseAccountCardDto) -> Unit = {},
    onViewTransaction: (BankWiseTransactionItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.bankWiseTransactionReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingBankWiseTransactions.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchBankWiseTransactionsReport(page = 1, limit = 10)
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
        val balance = kpis?.totalBankBalance ?: 0.0
        listOf(
            ReportMetricSpec(
                label = "TOTAL BANK BALANCE",
                value = formatAmount(balance),
                subtitle = "Total liquid bank funds",
                icon = Icons.Default.AccountBalance,
                iconBgColor = if (balance < 0.0) redBg else primary_light,
                iconTint = if (balance < 0.0) redText else Primary,
                valueColor = if (balance < 0.0) redText else TextPrimary
            ),
            ReportMetricSpec(
                label = "TOTAL DEPOSITS",
                value = formatAmount(kpis?.totalDeposits ?: 0.0),
                subtitle = "Incoming fund credits",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "TOTAL WITHDRAWALS",
                value = formatAmount(kpis?.totalWithdrawals ?: 0.0),
                subtitle = "Outgoing bank debits",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "TOTAL TRANSACTIONS",
                value = "${kpis?.totalTransactions ?: 0}",
                subtitle = "Bank journal vouchers",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBgColor = primary_light,
                iconTint = Primary
            )
        )
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.transactionId.contains(searchQuery, ignoreCase = true) ||
                    it.voucherNum.contains(searchQuery, ignoreCase = true) ||
                    it.bankName.contains(searchQuery, ignoreCase = true) ||
                    it.accountNumMasked.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    val columns = remember {
        listOf(
            "Transaction Date" to 130.dp,
            "Bank Name" to 170.dp,
            "Account Num (Masked)" to 150.dp,
            "Transaction ID / UTR Num" to 170.dp,
            "Voucher Num" to 120.dp,
            "Description" to 220.dp,
            "Transaction Type" to 130.dp,
            "Deposit Amt (${formatCurrency()})" to 130.dp,
            "Withdrawal Amt (${formatCurrency()})" to 140.dp,
            "Running Balance (${formatCurrency()})" to 150.dp,
            "Status" to 110.dp,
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
                title = "Bank-wise Transaction Report",
                subtitle = "Individual bank account transaction audit tracking deposits, withdrawals, and ledger balances",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(context, coroutineScope, "Bank_Wise_Transactions", filteredRows)
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(context, coroutineScope, "Bank_Wise_Transactions", filteredRows)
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

                    // Bank Account Summary Cards
                    items(response?.bankCards.orEmpty(), key = { it._id }) { card ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                            color = whiteBg,
                            border = BorderStroke(tokens.extraPadding * 0.1f, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.extraPadding * 1.2f),
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(card.bankName, fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                                        Text(card.accountDisplayName, fontSize = tokens.caption, color = TextSecondary)
                                    }
                                    Text(
                                        text = "View Bank Details",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = Primary,
                                        modifier = Modifier.clickable { onViewBankDetails(card) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(card.accountNumberMasked, fontSize = tokens.caption, color = mutedText)
                                    Text(
                                        text = formatAmount(card.currentBalance),
                                        fontSize = tokens.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (card.currentBalance < 0.0) redText else greentext
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by UTR, voucher, bank, account...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Bank Transaction Details",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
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
                                ReportTableHeader(columns = columns)

                                if (filteredRows.isEmpty()) {
                                    ReportEmptyState(message = "No data available")

                                } else {
                                    filteredRows.forEach { row ->
                                        val isDeposit = row.transactionType.equals("Deposit", ignoreCase = true)
                                        val isCleared = row.status.equals("Cleared", ignoreCase = true)

                                        ReportTableRow {
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.transactionDate, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 170.dp) {
                                                Text(row.bankName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text(row.accountNumMasked, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 170.dp) {
                                                Text(row.transactionId, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                Text(row.voucherNum, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 220.dp) {
                                                Text(row.description, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                ReportTablePillBadge(
                                                    text = row.transactionType,
                                                    bgColor = if (isDeposit) greenBg else redBg,
                                                    textColor = if (isDeposit) greentext else redText
                                                )
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(
                                                    text = if (row.depositAmt > 0.0) formatAmount(row.depositAmt) else "—",
                                                    fontSize = tokens.bodySmall,
                                                    color = if (row.depositAmt > 0.0) greentext else mutedText
                                                )
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text(
                                                    text = if (row.withdrawalAmt > 0.0) formatAmount(row.withdrawalAmt) else "—",
                                                    fontSize = tokens.bodySmall,
                                                    color = if (row.withdrawalAmt > 0.0) redText else mutedText
                                                )
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text(
                                                    text = formatAmount(row.runningBalance),
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (row.runningBalance < 0.0) redText else greentext
                                                )
                                            }
                                            ReportTableCell(width = 110.dp) {
                                                ReportTablePillBadge(
                                                    text = row.status,
                                                    bgColor = if (isCleared) greenBg else primary_light,
                                                    textColor = if (isCleared) greentext else Primary
                                                )
                                            }
                                            ReportTableActionCell(
                                                actions = listOf(
                                                    MenuAction(
                                                        label = "View",
                                                        icon = Icons.Default.Visibility,
                                                        onClick = { onViewTransaction(row) }
                                                    )
                                                ),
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