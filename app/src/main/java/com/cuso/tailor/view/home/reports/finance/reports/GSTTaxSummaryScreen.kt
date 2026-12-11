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
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel
import androidx.core.graphics.toColorInt
import com.cuso.tailor.utils.formatCurrency

@Composable
fun GstTaxSummaryReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val summaryData by viewModel.gstTaxSummaryData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstTaxSummary.collectAsStateWithLifecycle()
    val horizontalScrollState1 = rememberScrollState()
    val horizontalScrollState2 = rememberScrollState()
    LaunchedEffect(Unit) {
        viewModel.fetchGstTaxSummaryReport()
    }

    val kpis = summaryData?.kpis

    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL SALES GST",
                value = "${formatCurrency()}${kpis?.totalSalesGst ?: 0.0}",
                subtitle = "Outward tax liability",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL PURCHASE GST",
                value = "${formatCurrency()}${kpis?.totalPurchaseGst ?: 0.0}",
                subtitle = "Inward tax paid",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "ELIGIBLE ITC",
                value = "${formatCurrency()}${kpis?.eligibleItc ?: 0.0}",
                subtitle = "Input tax credit available",
                icon = Icons.Default.Receipt,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "NET GST LIABILITY",
                value = "${formatCurrency()}${kpis?.netGstLiability ?: 0.0}",
                subtitle = "Final payable tax",
                icon = Icons.Default.AccountBalance,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val rateColumns = listOf(
        "GST Rate Slab" to 140.dp,
        "Sales Taxable Value" to 160.dp,
        "Sales GST Amount" to 150.dp,
        "Purchase Taxable Value" to 170.dp,
        "Purchase GST Amount" to 160.dp,
        "Net GST Difference" to 150.dp
    )

    val overallColumns = listOf(
        "Particulars" to 220.dp,
        "Taxable Value" to 140.dp,
        "IGST" to 110.dp,
        "CGST" to 110.dp,
        "SGST" to 110.dp,
        "Total GST" to 130.dp
    )

    FabScaffold(modifier = Modifier.fillMaxSize().background(Primary_background), fab = null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GST / Tax Summary Report",
                subtitle = "Consolidated summary of taxable values, GST rates, and total tax amounts across transactions.",
                onClose = onClose
            )
            HorizontalDivider(color = dividerColor)

            if (isLoading && summaryData == null) {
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

                    // GST Distribution Chart from API
                    item {
                        val distributionList = summaryData?.distribution.orEmpty()
                        val totalDistributionAmount = distributionList.sumOf { it.amount }.toFloat()

                        val segments = distributionList.map {
                            DonutSegment(
                                value = it.amount.toFloat(),
                                color = try { Color(it.color.toColorInt()) } catch(_: Exception) { Primary }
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

                        if (distributionList.isNotEmpty()) {
                            DonutChartCard(
                                title = "GST Distribution",
                                subtitle = "Visual breakdown of tax distribution",
                                centerValue = "${formatCurrency()}${summaryData?.rateWiseTotals?.salesGstAmount?.toInt() ?: 0}",
                                centerLabel = "TOTAL GST",
                                segments = segments,
                                legends = legends
                            )
                        }
                    }

                    // Section 1: Rate-Wise Summary Table
                    item {
                        Text(
                            text = "Rate-Wise GST Summary Table",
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
                                .horizontalScroll(horizontalScrollState1) // Use state 1
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = rateColumns)
                                summaryData?.rateWiseSummaryTable?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 140.dp) {
                                            Text(row.gstRate, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 160.dp) {
                                            Text("${formatCurrency()}${row.salesTaxableValue}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 150.dp) {
                                            Text("${formatCurrency()}${row.salesGstAmount}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 170.dp) {
                                            Text("${formatCurrency()}${row.purchaseTaxableValue}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 160.dp) {
                                            Text("${formatCurrency()}${row.purchaseGstAmount}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 150.dp) {
                                            Text("${formatCurrency()}${row.netGstDifference}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (row.netGstDifference >= 0) greentext else redText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Overall Audit Summary Table
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Overall Audit Summary Register",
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
                                .horizontalScroll(horizontalScrollState2) // Use state 2
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = overallColumns)
                                summaryData?.overallSummaryTable?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 220.dp) {
                                            Text(row.particulars, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text(row.taxableValue?.let { "${formatCurrency()}$it" } ?: "—", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 110.dp) {
                                            Text("${formatCurrency()}${row.igst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 110.dp) {
                                            Text("${formatCurrency()}${row.cgst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 110.dp) {
                                            Text("${formatCurrency()}${row.sgst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 130.dp) {
                                            Text("${formatCurrency()}${row.totalGst}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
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