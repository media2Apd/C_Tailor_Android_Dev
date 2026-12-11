@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.darkGreenBg
import com.cuso.tailor.ui.theme.dividerColor
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.ListSkeleton
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.home.reports.ReportMetricGrid
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun Gstr3bSummaryReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val gstr3bData by viewModel.gstr3bData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingGstr3b.collectAsStateWithLifecycle()
    val horizontalScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchGstr3bReport()
    }

    val kpis = gstr3bData?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL OUTPUT TAX",
                value = "${formatCurrency()}${kpis?.totalOutputTax ?: 0.0}",
                subtitle = "Sales liability",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "ELIGIBLE INPUT TAX CREDIT",
                value = "${formatCurrency()}${kpis?.eligibleItc ?: 0.0}",
                subtitle = "Purchase ITC available",
                icon = Icons.Default.Verified,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "NET GST LIABILITY",
                value = "${formatCurrency()}${kpis?.netGstLiability ?: 0.0}",
                subtitle = "Output minus Eligible ITC",
                icon = Icons.Default.AccountBalance,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "TAX PAID",
                value = "${formatCurrency()}${kpis?.taxPaid ?: 0.0}",
                subtitle = "Cash challan remitted",
                icon = Icons.Default.CheckCircle,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val columns = listOf(
        "Particulars" to 240.dp,
        "Taxable Value" to 140.dp,
        "IGST" to 120.dp,
        "CGST" to 120.dp,
        "SGST" to 120.dp
    )

    FabScaffold(modifier = Modifier.fillMaxSize().background(Primary_background), fab = null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GSTR-3B Summary Report",
                subtitle = "Self-declaration summary of outward supplies, input tax credit claimed, net tax liability, and cash settlements",
                onClose = onClose
            )
            HorizontalDivider(color = dividerColor)

            if (isLoading && gstr3bData == null) {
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

                    item {
                        Text(
                            text = "GST Summary Table",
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
                                .horizontalScroll(horizontalScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = columns)

                                gstr3bData?.gstSummaryTable?.forEach { row ->
                                    ReportTableRow {
                                        ReportTableCell(width = 240.dp) {
                                            Text(row.particulars, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                        ReportTableCell(width = 140.dp) {
                                            Text(row.taxableValue?.let { "${formatCurrency()}$it" } ?: "—", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            Text("${formatCurrency()}${row.igst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            Text("${formatCurrency()}${row.cgst}", fontSize = 13.sp, color = TextSecondary)
                                        }
                                        ReportTableCell(width = 120.dp) {
                                            Text("${formatCurrency()}${row.sgst}", fontSize = 13.sp, color = TextSecondary)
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