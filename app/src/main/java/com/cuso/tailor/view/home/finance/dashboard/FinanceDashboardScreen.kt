@file:Suppress("unused", "SpellCheckingInspection")

package com.cuso.tailor.view.home.finance.dashboard

import android.annotation.SuppressLint
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.FinanceDashboardSkeleton
import com.cuso.tailor.view.composable.FormDropdown
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.FinanceViewModel

private data class FinanceKpiUiItem(
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val title: String,
    val value: String,
    val trend: String? = null,
    val badge: String? = null
)

private data class SummaryAreaUiItem(
    val title: String,
    val firstLabel: String,
    val firstValue: String,
    val secondLabel: String,
    val secondValue: String,
    val actionText: String
)

@SuppressLint("DefaultLocale")
@Composable
fun FinanceOverviewScreen(
    viewModel: FinanceViewModel = hiltViewModel(),
    onClose: () -> Unit = {},
    onViewDistribution: () -> Unit = {},
    onViewFunds: () -> Unit = {},
    onSummaryView: (String) -> Unit = {},
    onGoTo: (String) -> Unit = {},
    onAlertClick: (String) -> Unit = {}
) {
    val tokens = LocalAppTokens.current

    // Observe API states
    val kpiData by viewModel.kpiData.collectAsState()
    val cashFlowData by viewModel.cashFlowData.collectAsState()
    val distributionData by viewModel.distributionData.collectAsState()
    val salesOverview by viewModel.salesOverview.collectAsState()
    val purchaseOverview by viewModel.purchaseOverview.collectAsState()
    val ledgerOverview by viewModel.ledgerOverview.collectAsState()
    val expensesOverview by viewModel.expensesOverview.collectAsState()
    val fundsOverview by viewModel.fundsOverview.collectAsState()
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val alertsList by viewModel.alertsList.collectAsState()
    val bankSnapshot by viewModel.bankSnapshot.collectAsState()
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Dashboard filter states
    val branches by viewModel.branches.collectAsState()
    val selectedBranch by viewModel.selectedBranch.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val selectedCashFlowRange by viewModel.selectedCashFlowRange.collectAsState()

    var branchDropdownExpanded by remember { mutableStateOf(false) }
    var periodDropdownExpanded by remember { mutableStateOf(false) }

    val branchOptions = remember(branches) {
        listOf("All Branches") + branches.mapNotNull { it.name }
    }
    val periodOptions = remember {
        listOf("This Month", "This Year")
    }

    // Trigger staggered entry animations when screen loads
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isVisible = true
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Primary_background,
        topBar = {
            TitleBar(
                title = "Finance Dashboard",
                onClose = onClose
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = isLoading && kpiData == null,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "loading_state_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { loading ->
            if (loading) {
                FinanceDashboardSkeleton()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)
                ) {
                    // Section 1: Adaptive KPI Cards + Branch and Period Filters
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { 50 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionTitle("Key Metrics")

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val dropdownWidth = if (tokens.isTablet) 170.dp else 130.dp
                                    FormDropdown(
                                        modifier = Modifier.width(dropdownWidth),
                                        value = selectedBranch?.name ?: "All Branches",
                                        expanded = branchDropdownExpanded,
                                        onExpandChange = { branchDropdownExpanded = it },
                                        options = branchOptions,
                                        onOptionSelected = { chosenBranchName ->
                                            val branch = if (chosenBranchName == "All Branches") {
                                                null
                                            } else {
                                                branches.find { it.name == chosenBranchName }
                                            }
                                            viewModel.setBranch(branch)
                                        }
                                    )

                                    val currentPeriodLabel = if (selectedPeriod == "this_year") "This Year" else "This Month"
                                    FormDropdown(
                                        modifier = Modifier.width(if (tokens.isTablet) 150.dp else 120.dp),
                                        value = currentPeriodLabel,
                                        expanded = periodDropdownExpanded,
                                        onExpandChange = { periodDropdownExpanded = it },
                                        options = periodOptions,
                                        onOptionSelected = { chosenLabel ->
                                            val periodKey = if (chosenLabel == "This Year") "this_year" else "this_month"
                                            viewModel.setPeriod(periodKey)
                                        }
                                    )
                                }
                            }

                            val kpiItems = listOf(
                                FinanceKpiUiItem(
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    iconBg = primary_light,
                                    iconTint = BluePrimary,
                                    title = "Total Receivables",
                                    value = "${formatCurrency()} ${formatAmount(kpiData?.totalReceivables?.amount ?: 0.0)}",
                                    trend = kpiData?.totalReceivables?.salesGrowth
                                ),
                                FinanceKpiUiItem(
                                    icon = Icons.Outlined.ShoppingCart,
                                    iconBg = redBg,
                                    iconTint = redText,
                                    title = "Total Payables",
                                    value = "${formatCurrency()} ${formatAmount(kpiData?.totalPayables?.amount ?: 0.0)}",
                                    trend = kpiData?.totalPayables?.billingGrowth
                                ),
                                FinanceKpiUiItem(
                                    icon = Icons.Outlined.AccountBalance,
                                    iconBg = primary_light,
                                    iconTint = BluePrimary,
                                    title = "Total Funds",
                                    value = "${formatCurrency()} ${formatAmount(kpiData?.totalFunds?.amount ?: 0.0)}",
                                    trend = kpiData?.totalFunds?.growth
                                ),
                                FinanceKpiUiItem(
                                    icon = Icons.AutoMirrored.Outlined.TrendingUp,
                                    iconBg = greenBg,
                                    iconTint = darkGreenBg,
                                    title = "Monthly Collected",
                                    value = "${formatCurrency()} ${formatAmount(kpiData?.periodCollected?.amount ?: 0.0)}",
                                    trend = kpiData?.periodCollected?.growth
                                ),
                                FinanceKpiUiItem(
                                    icon = Icons.Outlined.CreditCard,
                                    iconBg = orangeBg,
                                    iconTint = orangeText,
                                    title = "Monthly Expenses",
                                    value = "${formatCurrency()} ${formatAmount(kpiData?.periodExpenses?.amount ?: 0.0)}",
                                    trend = kpiData?.periodExpenses?.growth
                                ),
                                FinanceKpiUiItem(
                                    icon = Icons.Default.Warning,
                                    iconBg = orangeBg,
                                    iconTint = orangeText,
                                    title = "Pending Approvals",
                                    value = "${kpiData?.pendingApprovals?.total ?: 0} Tasks",
                                    badge = "Outstanding"
                                )
                            )

                            // Adaptive metric grid: 2 columns on phone, 3 on medium tablet, 4 on expanded tablet
                            kpiItems.chunked(tokens.gridColumns).forEach { rowCards ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)
                                ) {
                                    rowCards.forEach { card ->
                                        FinanceKpiCard(
                                            icon = card.icon,
                                            iconBg = card.iconBg,
                                            iconTint = card.iconTint,
                                            title = card.title,
                                            value = card.value,
                                            trend = card.trend,
                                            badge = card.badge,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(tokens.gridColumns - rowCards.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            PendingActionsCard(
                                label = "Pending Approvals",
                                count = String.format("%02d", kpiData?.pendingApprovals?.total ?: 0)
                            )
                        }
                    }

                    // Section 2: Cash Flow Trends
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { 60 }
                    ) {
                        CashFlowTrendsCard(
                            cashFlowData = cashFlowData,
                            selectedRange = selectedCashFlowRange,
                            onRangeSelected = { chosenRange ->
                                viewModel.setCashFlowRange(chosenRange)
                            }
                        )
                    }

                    // Section 3 & 4: Side-by-side on tablets, stacked on mobile
                    if (tokens.isTablet) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)
                        ) {
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                FinanceDistributionCard(
                                    distributionData = distributionData,
                                    onViewClick = onViewDistribution
                                )
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                BankSnapshotCard(
                                    snapshot = bankSnapshot,
                                    categories = expenseCategories,
                                    onViewFunds = onViewFunds
                                )
                            }
                        }
                    } else {
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { 70 }
                        ) {
                            FinanceDistributionCard(
                                distributionData = distributionData,
                                onViewClick = onViewDistribution
                            )
                        }

                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { 80 }
                        ) {
                            BankSnapshotCard(
                                snapshot = bankSnapshot,
                                categories = expenseCategories,
                                onViewFunds = onViewFunds
                            )
                        }
                    }

                    // Section 5: Recent Transactions
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { 90 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                            SectionTitle("Recent Transactions")
                            RecentTransactionsCard(transactions = recentTransactions)
                        }
                    }

                    // Section 6: Summary Areas (adaptive columns on tablet)
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(900)) + slideInVertically(tween(900)) { 100 }
                    ) {
                        val summaryItems = listOf(
                            SummaryAreaUiItem(
                                title = "Sales",
                                firstLabel = "Customers",
                                firstValue = "${salesOverview?.summary?.get("customers") ?: 0}",
                                secondLabel = "Sales Invoices",
                                secondValue = "${salesOverview?.summary?.get("salesInvoices") ?: 0}",
                                actionText = "Go to Sales"
                            ),
                            SummaryAreaUiItem(
                                title = "Purchase",
                                firstLabel = "Suppliers",
                                firstValue = "${purchaseOverview?.summary?.get("suppliers") ?: 0}",
                                secondLabel = "Purchase Invoices",
                                secondValue = "${purchaseOverview?.summary?.get("purchaseInvoices") ?: 0}",
                                actionText = "Go to Purchase"
                            ),
                            SummaryAreaUiItem(
                                title = "General Ledger",
                                firstLabel = "Chart of Accounts",
                                firstValue = "${ledgerOverview?.summary?.get("chartOfAccounts") ?: 0}",
                                secondLabel = "Journal Entries",
                                secondValue = "${ledgerOverview?.summary?.get("journalEntries") ?: 0}",
                                actionText = "Go to Ledger"
                            ),
                            SummaryAreaUiItem(
                                title = "Expenses",
                                firstLabel = "Submitted",
                                firstValue = "${expensesOverview?.summary?.get("submitted") ?: 0}",
                                secondLabel = "Pending Claims",
                                secondValue = "${expensesOverview?.summary?.get("pendingClaims") ?: 0}",
                                actionText = "Go to Expenses"
                            ),
                            SummaryAreaUiItem(
                                title = "Funds",
                                firstLabel = "Bank Accounts",
                                firstValue = "${fundsOverview?.summary?.get("bankAccounts") ?: 0}",
                                secondLabel = "Unreconciled",
                                secondValue = "${fundsOverview?.summary?.get("unreconciled") ?: 0}",
                                actionText = "Go to Funds"
                            )
                        )

                        val summaryColumns = if (tokens.isTablet) tokens.gridColumns.coerceAtMost(3) else 1
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                            SectionTitle("Summary Areas")
                            summaryItems.chunked(summaryColumns).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                                ) {
                                    rowItems.forEach { item ->
                                        SummaryAreaCard(
                                            modifier = Modifier.weight(1f),
                                            title = item.title,
                                            firstLabel = item.firstLabel,
                                            firstValue = item.firstValue,
                                            secondLabel = item.secondLabel,
                                            secondValue = item.secondValue,
                                            actionText = item.actionText,
                                            onView = { onSummaryView(item.title) },
                                            onGoTo = { onGoTo(item.title) }
                                        )
                                    }
                                    repeat(summaryColumns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Section 7: Pending Actions & Alerts
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(1000)) + slideInVertically(tween(1000)) { 110 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                            SectionTitle("Pending Actions & Alerts")
                            alertsList.forEach { alert ->
                                AlertCard(
                                    title = alert.title,
                                    subtitle = alert.description,
                                    count = alert.count.toString(),
                                    badgeColorHex = alert.badgeColor,
                                    onClick = { onAlertClick(alert.title) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceKpiCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    value: String,
    trend: String? = null,
    badge: String? = null
) {
    val tokens = LocalAppTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "kpi_card_scale"
    )

    FinanceCard(
        modifier = modifier
            .fillMaxHeight()
            .defaultMinSize(minHeight = tokens.cardHeight)
            .scale(scale),
        contentPadding = tokens.extraPadding * 1.2f
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FinanceIconBox(icon = icon, bg = iconBg, tint = iconTint)
            when {
                trend != null -> Text(
                    text = trend,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = greentext
                )
                badge != null -> Text(
                    text = badge,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Normal,
                    color = chartAmber
                )
            }
        }
        Spacer(Modifier.height(tokens.extraPadding))
        Text(
            text = title,
            fontSize = tokens.bodySmall,
            color = mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = tokens.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PendingActionsCard(label: String, count: String) {
    val tokens = LocalAppTokens.current
    FinanceCard(contentPadding = tokens.extraPadding * 1.2f) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1.5f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FinanceIconBox(icon = Icons.Default.Warning, bg = orangeBg, tint = orangeText)
                Spacer(Modifier.width(tokens.extraPadding))
                Text(
                    text = label,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1
                )
            }
            Text(
                text = count,
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CashFlowTrendsCard(
    cashFlowData: CashFlowData?,
    selectedRange: String,
    onRangeSelected: (String) -> Unit
) {
    val tokens = LocalAppTokens.current
    val points = cashFlowData?.chartData.orEmpty()
    val inflowPoints = points.map { it.inflow.toFloat() }
    val outflowPoints = points.map { it.outflow.toFloat() }
    val maxVal = (inflowPoints + outflowPoints).maxOrNull()?.takeIf { it > 0 } ?: 1000f

    val inflowColor = BluePrimary
    val outflowColor = BluePrimary.copy(alpha = 0.4f)

    var rangeDropdownExpanded by remember { mutableStateOf(false) }
    val rangeOptions = listOf("Last 6 Months", "Last 12 Months", "Year Wise")
    val currentRangeLabel = when (selectedRange) {
        "last_12_months" -> "Last 12 Months"
        "year_wise" -> "Year Wise"
        else -> "Last 6 Months"
    }

    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "cash_flow_progress"
    )

    FinanceCard(contentPadding = tokens.screenPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle("Cash Flow Trends")

            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cashFlowData?.summary?.status ?: "Surplus",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = if (cashFlowData?.summary?.status == "Surplus") greentext else redText
                )

                FormDropdown(
                    modifier = Modifier.width(if (tokens.isTablet) 165.dp else 140.dp),
                    value = currentRangeLabel,
                    expanded = rangeDropdownExpanded,
                    onExpandChange = { rangeDropdownExpanded = it },
                    options = rangeOptions,
                    onOptionSelected = { chosen ->
                        val code = when (chosen) {
                            "Last 12 Months" -> "last_12_months"
                            "Year Wise" -> "year_wise"
                            else -> "last_6_months"
                        }
                        onRangeSelected(code)
                    }
                )
            }
        }

        Spacer(Modifier.height(tokens.extraPadding * 0.8f))
        Row(horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding), verticalAlignment = Alignment.CenterVertically) {
            LegendDot(color = inflowColor, label = "Inflow")
            LegendDot(color = outflowColor, label = "Outflow")
        }
        Spacer(Modifier.height(tokens.extraPadding))

        val chartHeight = if (tokens.isTablet) tokens.cardHeight * 1.4f else tokens.cardHeight * 1.2f
        Row(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                for (i in 0..3) {
                    val y = h * i / 3f
                    drawLine(grey_border, Offset(0f, y), Offset(w, y), 1.dp.toPx())
                }

                if (points.isNotEmpty()) {
                    val slot = w / points.size
                    fun offsets(values: List<Float>) = values.mapIndexed { i, v ->
                        val animatedY = h * (1f - ((v * animatedProgress) / maxVal).coerceIn(0f, 1f))
                        Offset(slot * (i + 0.5f), animatedY)
                    }
                    if (outflowPoints.any { it > 0 }) {
                        drawPath(smoothPath(offsets(outflowPoints)), outflowColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    }
                    if (inflowPoints.any { it > 0 }) {
                        drawPath(smoothPath(offsets(inflowPoints)), inflowColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }
        }
        Spacer(Modifier.height(tokens.extraPadding * 0.8f))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Text(
                    text = pt.periodLabel.take(3),
                    fontSize = tokens.label,
                    color = headerGrey,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FinanceDistributionCard(
    distributionData: FinanceDistributionData?,
    onViewClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val items = distributionData?.distribution.orEmpty()

    var animateBar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animateBar = true
    }
    val barProgress by animateFloatAsState(
        targetValue = if (animateBar) 1f else 0f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "distribution_bar_anim"
    )

    FinanceCard(modifier = Modifier.fillMaxHeight(), contentPadding = tokens.screenPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle("Finance Distribution")
            LinkText(text = "View", onClick = onViewClick)
        }
        Spacer(Modifier.height(tokens.extraPadding))

        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
            items.forEach { item ->
                val itemColor = parseColorSafely(item.color)
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(tokens.extraPadding)
                            .clip(CircleShape)
                            .background(itemColor)
                    )
                    Spacer(Modifier.width(tokens.extraPadding))
                    Column {
                        Text(
                            text = item.label,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${item.percentage.toInt()}% - ${formatCurrency()}${formatAmount(item.amount)}",
                            fontSize = tokens.caption,
                            color = mutedText
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(tokens.extraPadding))
        if (items.isEmpty() || items.all { it.percentage <= 0f }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(light_grey)
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().height(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items.forEach { item ->
                    val targetWeight = (item.percentage * barProgress).coerceAtLeast(0.01f)
                    Box(
                        modifier = Modifier
                            .weight(targetWeight)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(parseColorSafely(item.color))
                    )
                }
            }
        }
    }
}

@Composable
private fun BankSnapshotCard(
    snapshot: BankSnapshotData?,
    categories: List<CategoryExpenseSlice>,
    onViewFunds: () -> Unit
) {
    val tokens = LocalAppTokens.current
    FinanceCard(modifier = Modifier.fillMaxHeight(), contentPadding = tokens.screenPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle("Bank Snapshot")
            LinkText(text = "View Funds", onClick = onViewFunds)
        }
        Spacer(Modifier.height(tokens.extraPadding))
        Text(text = "Total Cash & Bank Balance", fontSize = tokens.caption, color = mutedText)
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${formatCurrency()} ${formatAmount(snapshot?.totalBalance ?: 0.0)}",
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(Modifier.height(tokens.extraPadding))

        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)) {
            snapshot?.accounts.orEmpty().forEach { bank ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(parseColorSafely(bank.color)))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = bank.name,
                        fontSize = tokens.bodySmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${formatCurrency()} ${formatAmount(bank.balance)}",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionsCard(transactions: List<RecentTransactionDto>) {
    val tokens = LocalAppTokens.current
    FinanceCard(contentPadding = 0.dp) {
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(tokens.cardPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No recent transactions found", fontSize = tokens.bodySmall, color = mutedText)
            }
        } else {
            transactions.forEachIndexed { index, item ->
                TransactionRow(item)
                if (index < transactions.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = tokens.extraPadding), color = grey_border)
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(item: RecentTransactionDto) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = tokens.extraPadding, vertical = tokens.extraPadding * 1.2f),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.party.ifBlank { item.type },
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(6.dp))
                FinanceTag(text = item.type, bg = primary_light, fg = BluePrimary, shape = RoundedCornerShape(4.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(text = item.reference, fontSize = tokens.caption, color = mutedText)
            Spacer(Modifier.height(2.dp))
            Text(text = item.date.take(10), fontSize = tokens.caption, color = mutedText)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${formatCurrency()} ${formatAmount(item.amount)}",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            val (bg, fg) = transactionStatusColors(item.status)
            FinanceTag(text = item.status, bg = bg, fg = fg, shape = RoundedCornerShape(50))
        }
    }
}

private fun transactionStatusColors(status: String): Pair<Color, Color> = when (status.lowercase()) {
    "completed", "paid" -> greenBg to greentext
    "open", "sent" -> orangeBg to orangeText
    "pending", "draft" -> yellowBg to yellowText
    else -> light_grey to headerGrey
}

@Composable
private fun SummaryAreaCard(
    modifier: Modifier = Modifier,
    title: String,
    firstLabel: String,
    firstValue: String,
    secondLabel: String,
    secondValue: String,
    actionText: String,
    onView: () -> Unit,
    onGoTo: () -> Unit
) {
    val tokens = LocalAppTokens.current
    FinanceCard(modifier = modifier, contentPadding = tokens.screenPadding) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle(title)
            Box(modifier = Modifier.clickable { onView() }) {
                FinanceTag(text = "View", bg = primary_light, fg = BluePrimary, shape = RoundedCornerShape(4.dp))
            }
        }
        Spacer(Modifier.height(tokens.extraPadding))
        Text(text = firstLabel, fontSize = tokens.bodySmall, color = mutedText)
        Spacer(Modifier.height(2.dp))
        Text(
            text = firstValue,
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(Modifier.height(tokens.extraPadding))
        Text(text = secondLabel, fontSize = tokens.bodySmall, color = mutedText)
        Spacer(Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = secondValue,
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Text(
                text = "$actionText ->",
                fontSize = tokens.bodySmall,
                color = BluePrimary,
                modifier = Modifier.clickable { onGoTo() }
            )
        }
    }
}

@Composable
private fun AlertCard(
    title: String,
    subtitle: String,
    count: String,
    badgeColorHex: String,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val parsedColor = parseColorSafely(badgeColorHex)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "alert_scale"
    )

    FinanceCard(
        contentPadding = tokens.extraPadding * 1.2f,
        modifier = Modifier
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(tokens.buttonHeight * 0.9f)
                    .clip(CircleShape)
                    .background(parsedColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = parsedColor, modifier = Modifier.size(tokens.iconSize))
            }
            Spacer(Modifier.width(tokens.extraPadding))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = subtitle, fontSize = tokens.caption, color = mutedText, maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            FinanceTag(text = count, bg = parsedColor.copy(alpha = 0.15f), fg = parsedColor, shape = RoundedCornerShape(4.dp))
        }
    }
}

@Composable
private fun FinanceCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
private fun SectionTitle(text: String) {
    val tokens = LocalAppTokens.current
    Text(
        text = text,
        fontSize = tokens.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = TextPrimary
    )
}

@Composable
private fun CardTitle(text: String) {
    val tokens = LocalAppTokens.current
    Text(
        text = text,
        fontSize = tokens.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun LinkText(text: String, onClick: () -> Unit) {
    val tokens = LocalAppTokens.current
    Text(
        text = text,
        fontSize = tokens.bodySmall,
        fontWeight = FontWeight.Normal,
        color = BluePrimary,
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
private fun FinanceIconBox(icon: ImageVector, bg: Color, tint: Color) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = Modifier
            .size(tokens.buttonHeight * 0.9f)
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(tokens.iconSize))
    }
}

@Composable
private fun FinanceTag(text: String, bg: Color, fg: Color, shape: Shape) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = tokens.label,
            fontWeight = FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val tokens = LocalAppTokens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(text = label, fontSize = tokens.caption, color = headerGrey)
    }
}

private fun smoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
        val p0 = points[i - 1]
        val p1 = points[i]
        val cx = (p0.x + p1.x) / 2f
        path.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
    }
    return path
}

@SuppressLint("DefaultLocale")
private fun formatAmount(amount: Double): String {
    return String.format("%,.0f", amount)
}

private fun parseColorSafely(hexColor: String): Color {
    return try {
        Color(hexColor.toColorInt())
    } catch (_: Exception) {
        BluePrimary
    }
}