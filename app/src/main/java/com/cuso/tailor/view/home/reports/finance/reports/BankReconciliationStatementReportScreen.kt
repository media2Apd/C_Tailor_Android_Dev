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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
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
import com.cuso.tailor.view.composable.SearchFilterBar
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.home.reports.ReportActionButtonsRow
import com.cuso.tailor.view.home.reports.ReportMetricGrid
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlin.math.abs

@Composable
fun BankReconciliationReportScreen(
    onClose: () -> Unit,
    initialBankAccountId: String? = null,
    onChooseStatementFile: () -> Unit = {},
    onProcessStatement: () -> Unit = {},
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val response by viewModel.bankReconciliationReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingBankReconciliation.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(initialBankAccountId) {
        viewModel.fetchBankReconciliationReport(bankAccountId = initialBankAccountId, page = 1, limit = 10)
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
        val sysBal = kpis?.systemBankBalance ?: 0.0
        val diff = kpis?.differenceAmount ?: 0.0
        listOf(
            ReportMetricSpec(
                label = "SYSTEM BANK BALANCE",
                value = formatAmount(sysBal),
                subtitle = "General ledger book balance",
                icon = Icons.Default.AccountBalance,
                iconBgColor = if (sysBal < 0.0) redBg else primary_light,
                iconTint = if (sysBal < 0.0) redText else Primary,
                valueColor = if (sysBal < 0.0) redText else TextPrimary
            ),
            ReportMetricSpec(
                label = "BANK STATEMENT BALANCE",
                value = formatAmount(kpis?.statementBalance ?: 0.0),
                subtitle = "Balance as per bank statement",
                icon = Icons.Default.Description,
                iconBgColor = greenBg,
                iconTint = greentext
            ),
            ReportMetricSpec(
                label = "MATCHED TRANSACTIONS",
                value = "${kpis?.matchedTransactions ?: 0}",
                subtitle = "Reconciled lines count",
                icon = Icons.Default.CheckCircle,
                iconBgColor = greenBg,
                iconTint = greentext,
                valueColor = greentext
            ),
            ReportMetricSpec(
                label = "UNMATCHED TRANSACTIONS",
                value = "${kpis?.unmatchedTransactions ?: 0}",
                subtitle = "Discrepant lines count",
                icon = Icons.Default.ErrorOutline,
                iconBgColor = redBg,
                iconTint = redText,
                valueColor = redText
            ),
            ReportMetricSpec(
                label = "DIFFERENCE AMOUNT",
                value = formatAmount(diff),
                subtitle = "Net variance between records",
                icon = Icons.Default.CompareArrows,
                iconBgColor = if (diff != 0.0) redBg else greenBg,
                iconTint = if (diff != 0.0) redText else greentext,
                valueColor = if (diff != 0.0) redText else greentext
            )
        )
    }

    val rows = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.description.contains(searchQuery, ignoreCase = true) ||
                    it.bankRefUtr.contains(searchQuery, ignoreCase = true) ||
                    it.systemVoucherNum.contains(searchQuery, ignoreCase = true)
        }
    }

    val columns = remember {
        listOf(
            "Transaction Date" to 130.dp,
            "Description" to 200.dp,
            "System Voucher Num" to 150.dp,
            "Bank Ref / UTR" to 150.dp,
            "System Amt (${formatCurrency()})" to 130.dp,
            "Bank Statement Amt (${formatCurrency()})" to 160.dp,
            "Difference (${formatCurrency()})" to 130.dp,
            "Status" to 120.dp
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
                title = "Bank Reconciliation Statement",
                subtitle = "Automated comparison of general ledger bank balances against uploaded bank statements with disparity detection",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(context, coroutineScope, "Bank_Reconciliation_Statement", filteredRows)
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(context, coroutineScope, "Bank_Reconciliation_Statement", filteredRows)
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

                    // Upload Statement Card
                    item {
                        val statementInfo = response?.statementInfo
                        val selectedBank = response?.selectedBankAccount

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
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(tokens.fieldHeight)
                                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                            .background(primary_light),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.UploadFile,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(tokens.iconSize)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Upload Bank Statement", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                                        Text("Supported file formats: CSV, Excel (.xlsx), PDF", fontSize = tokens.caption, color = TextSecondary)
                                        if (selectedBank != null) {
                                            Text("${selectedBank.bankName} • ${selectedBank.name}", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = Primary)
                                        }
                                        if (statementInfo != null && statementInfo.fileName.isNotBlank()) {
                                            Text("${statementInfo.fileName} (${statementInfo.status})", fontSize = tokens.caption, color = mutedText)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                                ) {
                                    OutlinedButton(
                                        onClick = onChooseStatementFile,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                        border = BorderStroke(tokens.extraPadding * 0.1f, sectionBorder),
                                        modifier = Modifier.weight(1f).height(tokens.buttonHeight)
                                    ) {
                                        Text("Choose File", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                                    }

                                    Button(
                                        onClick = onProcessStatement,
                                        enabled = statementInfo?.status != "Empty",
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                        modifier = Modifier.weight(1f).height(tokens.buttonHeight)
                                    ) {
                                        Text("Process Statement", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = whiteBg)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by description, ref / UTR, voucher...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item {
                        Text(
                            text = "Reconciliation Comparison",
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
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No data found", fontSize = tokens.bodySmall, color = mutedText)
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        val isMatched = row.status.equals("Matched", ignoreCase = true)
                                        ReportTableRow {
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.transactionDate, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 200.dp) {
                                                Text(row.description, fontSize = tokens.bodySmall, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text(row.systemVoucherNum.ifBlank { "—" }, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text(row.bankRefUtr.ifBlank { "—" }, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(formatAmount(row.systemAmt), fontSize = tokens.bodySmall, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(formatAmount(row.bankStatementAmt), fontSize = tokens.bodySmall, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 130.dp) {
                                                Text(
                                                    text = formatAmount(row.difference),
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (row.difference != 0.0) redText else greentext
                                                )
                                            }
                                            ReportTableCell(width = 120.dp) {
                                                ReportTablePillBadge(
                                                    text = row.status,
                                                    bgColor = if (isMatched) greenBg else redBg,
                                                    textColor = if (isMatched) greentext else redText
                                                )
                                            }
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