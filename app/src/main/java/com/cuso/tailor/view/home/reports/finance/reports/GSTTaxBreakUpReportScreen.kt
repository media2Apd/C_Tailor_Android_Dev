@file:Suppress("unused", "UNUSED_VARIABLE")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.DonutChartCard
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel
import androidx.core.graphics.toColorInt
import com.cuso.tailor.utils.formatCurrency

@Composable
fun GstTaxBreakupReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val breakupData by viewModel.gstBreakupData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstBreakup.collectAsStateWithLifecycle()

    val horizontalScrollState1 = rememberScrollState()
    val horizontalScrollState2 = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchGstBreakupReport()
    }

    val kpis = breakupData?.kpis

    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CGST",
                value = "${formatCurrency()}${kpis?.totalCgst ?: 0.0}",
                subtitle = "Central tax component",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL SGST",
                value = "${formatCurrency()}${kpis?.totalSgst ?: 0.0}",
                subtitle = "State tax component",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL IGST",
                value = "${formatCurrency()}${kpis?.totalIgst ?: 0.0}",
                subtitle = "Integrated interstate tax",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "TOTAL GST",
                value = "${formatCurrency()}${kpis?.totalGst ?: 0.0}",
                subtitle = "Overall tax pool",
                icon = Icons.Default.AccountBalance,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val typeColumns = listOf(
        "GST Type" to 160.dp,
        "Taxable Value" to 150.dp,
        "GST Amount" to 140.dp,
        "Transactions" to 130.dp,
        "Contribution" to 130.dp
    )

    val paymentColumns = listOf(
        "Tax Head" to 200.dp,
        "Total Liability" to 140.dp,
        "ITC Utilized" to 130.dp,
        "Cash Payable" to 130.dp,
        "Tax Paid" to 120.dp,
        "Status" to 120.dp
    )

    FabScaffold(modifier = Modifier.fillMaxSize().background(Primary_background), fab = null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GST Tax Breakup Report",
                subtitle = "Visual analytics and component-wise distribution of CGST, SGST, and IGST tax liabilities",
                onClose = onClose
            )
            HorizontalDivider(color = dividerColor)

            if (isLoading && breakupData == null) {
                ListSkeleton(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        ReportMetricGrid(metrics = metrics)
                    }

                    // --- Dynamic Charts Section ---
                    item {
                        val distributionList = breakupData?.distribution.orEmpty()

                        // Map API data to DonutChartCard components
                        val segments = distributionList.map {
                            DonutSegment(
                                value = it.amount.toFloat(),
                                color = try {
                                    Color(it.color.toColorInt())
                                } catch (_: Exception) {
                                    Primary
                                }
                            )
                        }
                        val legends = distributionList.map {
                            LegendItemData(
                                label = it.label,
                                count = "${formatCurrency()}${it.amount.toInt()}",
                                color = try {
                                    Color(it.color.toColorInt())
                                } catch (_: Exception) {
                                    Primary
                                }
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding)
                        ) {
                            DonutChartCard(
                                title = "GST Distribution",
                                subtitle = "Visual breakdown of tax distribution",
                                centerValue = "${formatCurrency()}${kpis?.totalGst?.toInt() ?: 0}",
                                centerLabel = "TOTAL GST",
                                segments = segments,
                                legends = legends
                            )
                        }
                    }
                    // Section 1: Breakup By Tax Type Table
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "GST Breakup by Tax Type",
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
                                .horizontalScroll(horizontalScrollState1)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = typeColumns)
                                breakupData?.breakupByType?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 160.dp) {
                                            Text(row.gstType, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 150.dp) {
                                            Text("${formatCurrency()}${row.taxableValue}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text("${formatCurrency()}${row.gstAmount}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = greentext)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text(row.transactionCount.toString(), fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            ReportTablePillBadge(text = row.percentageContribution, bgColor = primary_light, textColor = Primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Tax Payment Details Table
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tax Payment Details (ITC Set-off & Cash Challan Ledger)",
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
                                .horizontalScroll(horizontalScrollState2)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = paymentColumns)
                                breakupData?.taxPaymentTable?.forEach { row ->
                                    val isSettled = row.paymentStatus.equals("Settled", true) || row.paymentStatus.equals("Paid", true)
                                    val badgeText = row.paymentStatus.ifBlank { "Settled" }
                                    val badgeBg = if (isSettled) greenBg else yellowBg
                                    val badgeTextCol = if (isSettled) greentext else yellowText

                                    ReportTableRow {
                                        ReportTableCell(width = 200.dp) {
                                            Text(row.taxType, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text("${formatCurrency()}${row.totalLiability}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text("${formatCurrency()}${row.itcUtilized}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text("${formatCurrency()}${row.cashPayable}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            Text("${formatCurrency()}${row.taxPaid}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            ReportTablePillBadge(text = badgeText, bgColor = badgeBg, textColor = badgeTextCol)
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