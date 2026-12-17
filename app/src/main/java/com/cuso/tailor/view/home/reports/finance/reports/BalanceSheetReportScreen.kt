package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun BalanceSheetReportScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val balanceData by viewModel.balanceSheetReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.fetchBalanceSheetReport()
    }

    val kpis = balanceData?.kpis
    val metrics = remember(kpis) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL ASSETS",
                value = "₹${kpis?.totalAssets?.toLong() ?: 0}",
                subtitle = "Total economic resources",
                icon = Icons.Default.AccountBalance,
                valueColor = if ((kpis?.totalAssets ?: 0.0) < 0) Color(0xFFEF4444) else TextPrimary
            ),
            ReportMetricSpec(
                label = "TOTAL LIABILITIES",
                value = "₹${kpis?.totalLiabilities?.toLong() ?: 0}",
                subtitle = "Total external obligations",
                icon = Icons.Default.MoneyOff,
                valueColor = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL CAPITAL / EQUITY",
                value = "₹${kpis?.totalCapital?.toLong() ?: 0}",
                subtitle = "Net worth & retained surplus",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                valueColor = if ((kpis?.totalCapital ?: 0.0) < 0) Color(0xFFEF4444) else TextPrimary
            ),
            ReportMetricSpec(
                label = "BALANCE DIFFERENCE",
                value = "₹${kpis?.balanceDifference?.toLong() ?: 0}",
                subtitle = if (balanceData?.summary?.isBalanced == true) "Balanced" else "Unbalanced",
                icon = Icons.Default.CheckCircle,
                valueColor = if (balanceData?.summary?.isBalanced == true) Color(0xFF10B981) else Color(0xFFEF4444)
            )
        )
    }

    FabScaffold(
        modifier = Modifier.fillMaxSize().background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Balance Sheet",
                subtitle = "Financial position statement showing assets, liabilities, and owner's capital equity",
                onClose = onClose
            )

            ReportActionButtonsRow(
                onShareClick = {},
                onExportClick = {}
            )

            HorizontalDivider(color = dividerColor)

            if (isLoading && balanceData == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { ReportMetricGrid(metrics = metrics) }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Assets Section
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Assets", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                                        Text("Amount (₹)", fontSize = 12.sp, color = mutedText)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    BalanceSheetSection("Current Assets", balanceData?.assets?.currentAssets?.total ?: 0.0)
                                    balanceData?.assets?.currentAssets?.subGroups?.forEach { (_, subGroup) ->
                                        BalanceSheetSubSection(subGroup.title, subGroup.total, subGroup.items)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider()
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total Assets", fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("₹${balanceData?.summary?.totalAssets?.toLong() ?: 0}", fontWeight = FontWeight.Bold, color = Primary)
                                    }
                                }
                            }

                            // Liabilities Section
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius),
                                colors = CardDefaults.cardColors(containerColor = whiteBg)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Liabilities & Capital", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                                        Text("Amount (₹)", fontSize = 12.sp, color = mutedText)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    balanceData?.liabilitiesAndCapital?.let { lc ->
                                        BalanceSheetSubSection(lc.ownersCapital.title, lc.ownersCapital.total, lc.ownersCapital.items)
                                        BalanceSheetSubSection(lc.outstandingExpenses.title, lc.outstandingExpenses.total, lc.outstandingExpenses.items)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider()
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total Liabilities & Capital", fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("₹${balanceData?.summary?.totalLiabilitiesAndCapital?.toLong() ?: 0}", fontWeight = FontWeight.Bold, color = Primary)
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

@Composable
fun BalanceSheetSection(title: String, total: Double) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("— $title", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
        Text("₹${total.toLong()}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
    }
}

@Composable
fun BalanceSheetSubSection(title: String, total: Double, items: List<BalanceSheetLineItem>) {
    var expanded by remember { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = headerGrey
                )
                Text(title, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = TextPrimary)
            }
            Text("₹${total.toLong()}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
        if (expanded) {
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, top = 2.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.name, fontSize = 12.sp, color = TextSecondary)
                    Text("₹${item.amount.toLong()}", fontSize = 12.sp, color = TextSecondary)
                }
            }
        }
    }
}