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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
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
import com.cuso.tailor.model.finance.DigitalPaymentTransactionItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.dividerColor
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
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
fun DigitalCollectionReportScreen(
    onClose: () -> Unit,
    onViewTransaction: (DigitalPaymentTransactionItemDto) -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.digitalCollectionReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingDigitalCollection.collectAsStateWithLifecycle()

    var modeSearchQuery by remember { mutableStateOf("") }
    var txSearchQuery by remember { mutableStateOf("") }
    val modeScrollState = rememberScrollState()
    val txScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchDigitalCollectionReport(page = 1, limit = 10)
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
                label = "TOTAL DIGITAL COLLECTION",
                value = formatAmount(kpis?.totalDigitalCollection ?: 0.0),
                subtitle = "All digital channels",
                icon = Icons.Default.Payments,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "UPI COLLECTION",
                value = formatAmount(kpis?.upiCollection ?: 0.0),
                subtitle = "GPay, PhonePe, Paytm",
                icon = Icons.Default.QrCode2,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "DEBIT CARD COLLECTION",
                value = formatAmount(kpis?.debitCardCollection ?: 0.0),
                subtitle = "POS terminal card debits",
                icon = Icons.Default.CreditCard,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "CREDIT CARD COLLECTION",
                value = formatAmount(kpis?.creditCardCollection ?: 0.0),
                subtitle = "POS credit card swipes",
                icon = Icons.Default.CreditCard,
                iconBgColor = purpleBg,
                iconTint = purpleText,
                valueColor = purpleText
            ),
            ReportMetricSpec(
                label = "OTHER DIGITAL COLLECTION",
                value = formatAmount(kpis?.otherDigitalCollection ?: 0.0),
                subtitle = "Gateway & NetBanking",
                icon = Icons.Default.Payments,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "SUCCESSFUL TRANSACTIONS",
                value = "${kpis?.successfulTransactions ?: 0}",
                subtitle = "Settled payments",
                icon = Icons.Default.CheckCircle,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "FAILED TRANSACTIONS",
                value = "${kpis?.failedTransactions ?: 0}",
                subtitle = "Void / Failed attempts",
                icon = Icons.Default.ErrorOutline,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            )
        )
    }

    val modeSummary = response?.paymentModeSummary.orEmpty()
    val filteredModes = remember(modeSummary, modeSearchQuery) {
        if (modeSearchQuery.isBlank()) modeSummary
        else modeSummary.filter { it.mode.contains(modeSearchQuery, ignoreCase = true) }
    }

    val transactions = response?.data.orEmpty()
    val filteredTransactions = remember(transactions, txSearchQuery) {
        if (txSearchQuery.isBlank()) transactions
        else transactions.filter {
            it.transactionId.contains(txSearchQuery, ignoreCase = true) ||
                    it.customerName.contains(txSearchQuery, ignoreCase = true) ||
                    it.invoiceNumber.contains(txSearchQuery, ignoreCase = true) ||
                    it.paymentProvider.contains(txSearchQuery, ignoreCase = true)
        }
    }

    val modeColumns = remember {
        listOf(
            "Payment Mode" to 180.dp,
            "Transactions" to 120.dp,
            "Gross Amount (${formatCurrency()})" to 150.dp,
            "Transaction Charges (${formatCurrency()})" to 160.dp,
            "Net Settlement (${formatCurrency()})" to 150.dp
        )
    }

    val txColumns = remember {
        listOf(
            "Date" to 120.dp,
            "Branch Name" to 180.dp,
            "Customer Name" to 160.dp,
            "Invoice Number" to 140.dp,
            "Payment Mode" to 130.dp,
            "Payment Provider" to 140.dp,
            "Transaction ID" to 150.dp,
            "Gross Amount (${formatCurrency()})" to 130.dp,
            "Charges (${formatCurrency()})" to 110.dp,
            "Net Settlement (${formatCurrency()})" to 140.dp,
            "Payment Status" to 130.dp,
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
                title = "Digital Payment Collection Report",
                subtitle = "Consolidated analysis of collections via UPI, Cards, NetBanking, and Payment Gateways with fee settlements",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(context, coroutineScope, "Digital_Payment_Collections", filteredTransactions)
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(context, coroutineScope, "Digital_Payment_Collections", filteredTransactions)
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

                    // Section 1: Payment Mode Summary
                    item {
                        Text(
                            text = "Payment Mode Summary",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    item {
                        SearchFilterBar(
                            query = modeSearchQuery,
                            onQueryChange = { modeSearchQuery = it },
                            placeholder = "Search by payment mode...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(modeScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = modeColumns)
                                if (filteredModes.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No payment mode summary found.", fontSize = tokens.bodySmall, color = mutedText)
                                    }
                                } else {
                                    filteredModes.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 180.dp) { Text(row.mode, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary) }
                                            ReportTableCell(width = 120.dp) { Text("${row.txCount}", fontSize = tokens.bodySmall, color = TextPrimary) }
                                            ReportTableCell(width = 150.dp) { Text(formatAmount(row.gross), fontSize = tokens.bodySmall, color = TextPrimary) }
                                            ReportTableCell(width = 160.dp) { Text(formatAmount(row.charges), fontSize = tokens.bodySmall, color = mutedText) }
                                            ReportTableCell(width = 150.dp) { Text(formatAmount(row.net), fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Digital Payment Transactions
                    item {
                        Spacer(Modifier.height(tokens.extraPadding * 0.5f))
                        Text(
                            text = "Digital Payment Transactions",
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
                            placeholder = "Search by UTR, customer, invoice, provider...",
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
                                        Text("No data found", fontSize = tokens.bodySmall, color = mutedText)
                                    }
                                } else {
                                    filteredTransactions.forEach { row ->
                                        val isSuccess = row.paymentStatus.equals("Settled", ignoreCase = true) ||
                                                row.paymentStatus.equals("Success", ignoreCase = true)
                                        ReportTableRow {
                                            ReportTableCell(width = 120.dp) { Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 180.dp) { Text(row.branchName, fontSize = tokens.bodySmall, color = TextPrimary) }
                                            ReportTableCell(width = 160.dp) { Text(row.customerName, fontSize = tokens.bodySmall, color = TextPrimary) }
                                            ReportTableCell(width = 140.dp) { Text(row.invoiceNumber, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 130.dp) { ReportTablePillBadge(text = row.paymentMode, bgColor = primary_light, textColor = Primary) }
                                            ReportTableCell(width = 140.dp) { Text(row.paymentProvider, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 150.dp) { Text(row.transactionId, fontSize = tokens.bodySmall, color = TextSecondary) }
                                            ReportTableCell(width = 130.dp) { Text(formatAmount(row.grossAmount), fontSize = tokens.bodySmall, color = TextPrimary) }
                                            ReportTableCell(width = 110.dp) { Text(formatAmount(row.charges), fontSize = tokens.bodySmall, color = redText) }
                                            ReportTableCell(width = 140.dp) { Text(formatAmount(row.netSettlement), fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = greentext) }
                                            ReportTableCell(width = 130.dp) {
                                                ReportTablePillBadge(
                                                    text = row.paymentStatus,
                                                    bgColor = if (isSuccess) greenBg else redBg,
                                                    textColor = if (isSuccess) greentext else redText
                                                )
                                            }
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