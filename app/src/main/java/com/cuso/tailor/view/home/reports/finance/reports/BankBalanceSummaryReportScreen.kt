@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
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
import com.cuso.tailor.model.finance.BankBalanceAccountRowDto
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
fun BankBalanceSummaryReportScreen(
    onClose: () -> Unit,
    onViewAccountDetails: (BankBalanceAccountRowDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.bankBalanceSummaryReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingBankBalanceSummary.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchBankBalanceSummaryReport(page = 1, limit = 10)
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
                label = "TOTAL BANK ACCOUNTS",
                value = "${kpis?.totalBankAccounts ?: 0}",
                subtitle = "Active bank accounts",
                icon = Icons.Default.CreditCard,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL DEPOSITS",
                value = formatAmount(kpis?.totalDeposits ?: 0.0),
                subtitle = "Total incoming credits",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "TOTAL WITHDRAWALS",
                value = formatAmount(kpis?.totalWithdrawals ?: 0.0),
                subtitle = "Total outgoing debits",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.bankName.contains(searchQuery, ignoreCase = true) ||
                    it.accountName.contains(searchQuery, ignoreCase = true) ||
                    it.branchName.contains(searchQuery, ignoreCase = true) ||
                    it.accountNum.contains(searchQuery, ignoreCase = true)
        }
    }

    val columns = remember {
        listOf(
            "Bank Name" to 170.dp,
            "Account Name" to 140.dp,
            "Account Num" to 140.dp,
            "Branch Name" to 130.dp,
            "Account" to 110.dp,
            "Opening Balance (${formatCurrency()})" to 150.dp,
            "Total Deposits (${formatCurrency()})" to 140.dp,
            "Total Withdrawals (${formatCurrency()})" to 150.dp,
            "Closing Balance (${formatCurrency()})" to 150.dp,
            "A/c Status" to 110.dp,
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
                title = "Bank Balance Summary",
                subtitle = "Consolidated liquidity overview of all operational bank accounts showing opening positions, credits, debits, and net book balances",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(context, coroutineScope, "Bank_Balance_Summary", filteredRows)
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(context, coroutineScope, "Bank_Balance_Summary", filteredRows)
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

                    // Bank Balance Cards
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
                                        Text(card.subtitle, fontSize = tokens.caption, color = TextSecondary)
                                    }
                                    ReportTablePillBadge(text = card.accountType, bgColor = primary_light, textColor = Primary)
                                }

                                Text(card.maskedAccount, fontSize = tokens.caption, color = mutedText)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Available Balance", fontSize = tokens.caption, color = TextSecondary)
                                    Text(
                                        text = formatAmount(card.availableBalance),
                                        fontSize = tokens.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (card.availableBalance < 0.0) redText else greentext
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by bank, account, branch...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Bank Balance Details",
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
                                .horizontalScroll(tableScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = columns)
                                if (filteredRows.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No bank account balances found.", fontSize = tokens.bodySmall, color = mutedText)
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        val isActive = row.status.equals("Active", ignoreCase = true)
                                        ReportTableRow {
                                            ReportTableCell(width = 170.dp) { Text(row.bankName, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary) }
                                            ReportTableCell(width = 140.dp) { Text(row.accountName, fontSize = tokens.bodySmall, color = TextPrimary) }
                                            ReportTableCell(width = 140.dp) { Text(row.accountNum, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 130.dp) { Text(row.branchName, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 110.dp) { ReportTablePillBadge(text = row.accountType, bgColor = primary_light, textColor = Primary) }
                                            ReportTableCell(width = 150.dp) { Text(formatAmount(row.openingBalance), fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 140.dp) { Text(formatAmount(row.totalDeposits), fontSize = tokens.bodySmall, color = greentext) }
                                            ReportTableCell(width = 150.dp) { Text(formatAmount(row.totalWithdrawals), fontSize = tokens.bodySmall, color = redText) }
                                            ReportTableCell(width = 150.dp) {
                                                Text(
                                                    text = formatAmount(row.closingBalance),
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (row.closingBalance < 0.0) redText else greentext
                                                )
                                            }
                                            ReportTableCell(width = 110.dp) {
                                                ReportTablePillBadge(
                                                    text = row.status,
                                                    bgColor = if (isActive) greenBg else redBg,
                                                    textColor = if (isActive) greentext else redText
                                                )
                                            }
                                            ReportTableActionCell(
                                                actions = listOf(MenuAction("View Account Details", Icons.Default.Visibility) { onViewAccountDetails(row) }),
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