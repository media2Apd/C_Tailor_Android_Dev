@file:Suppress("unused", "SpellCheckingInspection")

package com.cuso.tailor.view.home

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.adaptive_screen.getAdaptiveTokens
import com.cuso.tailor.model.home.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.HomeSkeleton
import com.cuso.tailor.viewmodel.HomeViewModel
import java.time.LocalTime
import androidx.core.graphics.toColorInt

import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.viewmodel.BranchUiState
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.view.composable.FormDropdown
private const val ALL_BRANCHES_LABEL = "All Branches"

@Composable
private fun AdaptiveTwoColumnRow(
    isTwoColumn: Boolean,
    spacing: androidx.compose.ui.unit.Dp,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    if (isTwoColumn) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                first()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                second()
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            first()
            second()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeDashboardScreen(
    widthSizeClass: WindowWidthSizeClass,
    adminName: String = "Admin",
    viewModel: HomeViewModel = hiltViewModel(),
    branchViewModel: BranchViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val designTokens = getAdaptiveTokens(widthSizeClass)
    val baseDensity = LocalDensity.current

    // Load the branch list only to populate the dropdown.
    // It must never trigger a dashboard fetch on its own.
    val branchState by branchViewModel.uiState.collectAsState()

    // Commented out so branch API is not called on initial home launch
    // LaunchedEffect(Unit) {
    //     branchViewModel.loadBranches()
    // }

    // Branch selection state.
    // null means "All Branches" (no branchId is sent to the API).
    // rememberSaveable keeps the selection across recomposition and rotation.
    var selectedBranchId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedBranchLabel by rememberSaveable { mutableStateOf(ALL_BRANCHES_LABEL) }
    var branchDropdownExpanded by remember { mutableStateOf(false) }

    // Period options mapping (label shown to the user -> key sent to the API)
    val periodMapping = remember {
        listOf(
            "This Month (MTD)" to "this_month",
            "This Quarter" to "this_quarter",
            "This Year (YTD)" to "this_year"
        )
    }
    var selectedPeriodLabel by rememberSaveable { mutableStateOf(periodMapping[0].first) }
    var selectedPeriodKey by rememberSaveable { mutableStateOf(periodMapping[0].second) }
    var periodDropdownExpanded by remember { mutableStateOf(false) }

    // Branch list used only for the dropdown options.
    // No branch is auto-selected here. Auto-selecting a branch (for example the
    // first one flagged isMainBranch) caused a second fetch that replaced the
    // correct organization-wide data with an empty branch's data (all zeros).
    val branchItems = (branchState as? BranchUiState.Success)?.branches.orEmpty()

    // Single source of truth for loading dashboard data.
    // Runs once on first composition (All Branches + default period) and again
    // only when the user explicitly changes the branch or the period.
    // If the keys change while a previous run is active, that run is cancelled.
    LaunchedEffect(selectedBranchId, selectedPeriodKey) {
        viewModel.fetchAllHomeDashboardData(
            branchId = selectedBranchId,
            period = selectedPeriodKey
        )
    }

    // Collect API states
    val kpis by viewModel.kpis.collectAsState()
    val revenueTrend by viewModel.revenueTrend.collectAsState()
    val marketing by viewModel.marketing.collectAsState()
    val orderStatus by viewModel.orderStatus.collectAsState()
    val stockStatus by viewModel.stockStatus.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val serviceStatus by viewModel.serviceStatus.collectAsState()
    val topProducts by viewModel.topProducts.collectAsState()
    val actionTasks by viewModel.actionTasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // First load + Branch/Period change rendu time-layum API response vara varai skeleton hold pannum
    var isAwaitingDashboard by remember(selectedBranchId, selectedPeriodKey) {
        mutableStateOf(true)
    }
    var hasSeenLoading by remember(selectedBranchId, selectedPeriodKey) {
        mutableStateOf(false)
    }

    LaunchedEffect(isLoading, selectedBranchId, selectedPeriodKey) {
        if (isLoading) {
            hasSeenLoading = true
        } else if (hasSeenLoading) {
            isAwaitingDashboard = false
        }
    }

    // Safety fallback: ViewModel cached data-oda isLoading toggle pannama return aanaal
    LaunchedEffect(selectedBranchId, selectedPeriodKey, kpis) {
        if (!isLoading && kpis != null && !hasSeenLoading) {
            kotlinx.coroutines.delay(150)
            isAwaitingDashboard = false
        }
    }

    CompositionLocalProvider(
        LocalDensity provides Density(density = baseDensity.density, fontScale = 1f),
        LocalAppTokens provides designTokens
    ) {
        val tokens = LocalAppTokens.current

        if (isLoading || isAwaitingDashboard) {
            HomeSkeleton()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                contentPadding = PaddingValues(
                    horizontal = tokens.screenPadding,
                    vertical = tokens.screenPadding
                ),
                verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)
            ) {

                // 1. Top greeting card & Filter Row (Paired on tablet, stacked on mobile)
                item {
                    val branchOptions = remember(branchItems) {
                        listOf(ALL_BRANCHES_LABEL) + branchItems.map { it.name ?: "" }
                    }

                    val greetingBlock: @Composable () -> Unit = {
                        GreetingCard(
                            userName = adminName,
                            newLeadsCount = actionTasks.find { it.module.equals("Sales", ignoreCase = true) }?.count ?: 0,
                            onNavigate = onNavigate
                        )
                    }

                    val filterBlock: @Composable () -> Unit = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            // Branch dropdown
                            Box(modifier = Modifier.weight(1f)) {
                                FormDropdown(
                                    label = "Branch",
                                    value = selectedBranchLabel,
                                    expanded = branchDropdownExpanded,
                                    onExpandChange = { expanded ->
                                        branchDropdownExpanded = expanded
                                        if (expanded && branchItems.isEmpty()) {
                                            branchViewModel.loadBranches()
                                        }
                                    },
                                    options = branchOptions,
                                    onOptionSelected = { chosen ->
                                        selectedBranchLabel = chosen
                                        selectedBranchId = if (chosen == ALL_BRANCHES_LABEL) {
                                            null
                                        } else {
                                            branchItems.find { (it.name ?: "") == chosen }?.id
                                        }
                                    }
                                )
                            }

                            // Period dropdown
                            Box(modifier = Modifier.weight(1f)) {
                                FormDropdown(
                                    label = "Period",
                                    value = selectedPeriodLabel,
                                    expanded = periodDropdownExpanded,
                                    onExpandChange = { periodDropdownExpanded = it },
                                    options = periodMapping.map { it.first },
                                    onOptionSelected = { chosenLabel ->
                                        selectedPeriodLabel = chosenLabel
                                        selectedPeriodKey = periodMapping
                                            .firstOrNull { it.first == chosenLabel }?.second
                                            ?: "this_month"
                                    }
                                )
                            }
                        }
                    }

                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = tokens.extraPadding,
                        first = greetingBlock,
                        second = filterBlock
                    )
                }

                // 2. Key metrics grid (2 cols on mobile, 3 cols on tablet)
                item {
                    KeyMetricsSection(kpis = kpis)
                }

                // 3. Sales Targets & Marketing Performance (Paired on tablet, stacked on mobile)
                item {
                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = tokens.extraPadding,
                        first = {
                            SalesTargetsSection(revenueData = revenueTrend)
                        },
                        second = {
                            MarketingPerformanceSection(marketingData = marketing)
                        }
                    )
                }

                // 4. Order Status & Stock Status Donut Charts (Paired on tablet, stacked on mobile)
                item {
                    val orderBlock: @Composable () -> Unit = {
                        orderStatus?.let { data ->
                            DonutChartCard(
                                title = data.title.ifBlank { "Order Status" },
                                subtitle = data.subtitle,
                                centerValue = "${data.totalOrders ?: 0}",
                                centerLabel = "ORDERS",
                                segments = data.segments.map { DonutSegment(it.count, parseColorSafely(it.color)) },
                                legends = data.segments.map { LegendItemData(it.status, "${it.count.toInt()}", parseColorSafely(it.color)) }
                            )
                        }
                    }

                    val stockBlock: @Composable () -> Unit = {
                        stockStatus?.let { data ->
                            DonutChartCard(
                                title = data.title.ifBlank { "Stock Status" },
                                subtitle = data.subtitle,
                                centerValue = "${data.totalSKUs ?: 0}",
                                centerLabel = "SKUS",
                                segments = data.segments.map { DonutSegment(it.count, parseColorSafely(it.color)) },
                                legends = data.segments.map { LegendItemData(it.status, "${it.count.toInt()}", parseColorSafely(it.color)) }
                            )
                        }
                    }

                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = tokens.extraPadding,
                        first = orderBlock,
                        second = stockBlock
                    )
                }

                // 5. Today's Attendance & Service Status Donut Charts (Paired on tablet, stacked on mobile)
                item {
                    val attendanceBlock: @Composable () -> Unit = {
                        attendance?.let { data ->
                            DonutChartCard(
                                title = data.title.ifBlank { "Today's Attendance" },
                                subtitle = data.subtitle,
                                centerValue = "${data.totalEmployees ?: 0}",
                                centerLabel = "EMPLOYEES",
                                segments = data.segments.map { DonutSegment(it.count, parseColorSafely(it.color)) },
                                legends = data.segments.map { LegendItemData(it.status, "${it.count.toInt()}", parseColorSafely(it.color)) }
                            )
                        }
                    }

                    val serviceBlock: @Composable () -> Unit = {
                        serviceStatus?.let { data ->
                            DonutChartCard(
                                title = data.title.ifBlank { "Service Status" },
                                subtitle = data.subtitle,
                                centerValue = "${data.totalRequests ?: 0}",
                                centerLabel = "REQUESTS",
                                segments = data.segments.map { DonutSegment(it.count, parseColorSafely(it.color)) },
                                legends = data.segments.map { LegendItemData(it.status, "${it.count.toInt()}", parseColorSafely(it.color)) }
                            )
                        }
                    }

                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = tokens.extraPadding,
                        first = attendanceBlock,
                        second = serviceBlock
                    )
                }

                // 6. Top products ranking list
                item {
                    TopProductsSection(
                        products = topProducts,
                        onViewDetails = { onNavigate("inventory_items") }
                    )
                }

//                // 11. Action required task cards
//                item {
//                    ActionRequiredSection(
//                        actions = actionTasks,
//                        onResolveClick = { route -> onNavigate(route) }
//                    )
//                }
//
//                // 12. Business health status cards
//                item {
//                    BusinessHealthSection(onViewModule = { onNavigate("module_settings") })
//                }

                item {
                    Spacer(Modifier.height(tokens.screenPadding * 2))
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// GREETING CARD
// ---------------------------------------------------------------
@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun GreetingCard(
    userName: String,
    newLeadsCount: Int,
    onNavigate: (String) -> Unit
) {
    val tokens = LocalAppTokens.current
    val greeting = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clip(RoundedCornerShape(tokens.cardCornerRadius))
            .background(Primary)
            .clickable { onNavigate("sales_lead") }
            .padding(tokens.screenPadding)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
            contentDescription = null,
            tint = whiteBg.copy(alpha = 0.25f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(tokens.iconSize * 4f)
                .offset(x = tokens.extraPadding, y = tokens.extraPadding)
        )

        Column {
            Text(
                text = "$greeting, $userName",
                color = whiteBg,
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(tokens.extraPadding * 0.4f))
            Text(
                text = "You have $newLeadsCount items requiring your attention today.",
                color = whiteBg.copy(alpha = 0.85f),
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

// ---------------------------------------------------------------
// KEY METRICS (from the KPI API)
// ---------------------------------------------------------------
@Composable
private fun KeyMetricsSection(kpis: HomeKpisGroup?) {
    val tokens = LocalAppTokens.current

    val metrics = remember(kpis) {
        listOf(
            MetricItem("Sales Revenue",
                formatCurrency(kpis?.salesRevenue?.amount ?: 0.0), kpis?.salesRevenue?.growth ?: "0%", kpis?.salesRevenue?.trendUp),
            MetricItem("Total Orders", "${kpis?.totalOrders?.count ?: 0}", kpis?.totalOrders?.growth ?: "0%", kpis?.totalOrders?.trendUp),
            MetricItem("Net Profit",
                formatCurrency(kpis?.netProfit?.amount ?: 0.0), kpis?.netProfit?.growth ?: "0%", kpis?.netProfit?.trendUp),
            MetricItem("Receivables",
                formatCurrency(kpis?.receivables?.amount ?: 0.0), kpis?.receivables?.overdueLabel ?: "Outstanding claims", null),
            MetricItem("Inventory Value",
                formatCurrency(kpis?.inventoryValue?.amount ?: 0.0), kpis?.inventoryValue?.reorderLabel ?: "Total stock assets", null),
            MetricItem("Delivery Success", kpis?.deliverySuccess?.percentage ?: "", kpis?.deliverySuccess?.comparisonLabel ?: "", true)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
        Text(
            text = "Key Metrics",
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = title_color
        )
        Text(
            text = "Overview of operational performance",
            fontSize = tokens.caption,
            color = iconMuted
        )

        metrics.chunked(tokens.gridColumns).forEach { rowMetrics ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                rowMetrics.forEach { item ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                        colors = CardDefaults.cardColors(containerColor = whiteBg),
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(modifier = Modifier.padding(tokens.extraPadding)) {
                            Text(
                                text = item.title,
                                fontSize = tokens.bodySmall,
                                color = headerGrey
                            )
                            Spacer(Modifier.height(tokens.extraPadding * 0.5f))
                            Text(
                                text = item.value,
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(tokens.extraPadding * 0.3f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (item.isPositive != null) {
                                    Icon(
                                        imageVector = if (item.isPositive) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = if (item.isPositive) darkGreenBg else redText,
                                        modifier = Modifier.size(tokens.iconSize * 0.8f)
                                    )
                                }
                                Text(
                                    text = item.subtitle,
                                    fontSize = tokens.caption,
                                    color = when (item.isPositive) {
                                        true -> darkGreenBg
                                        false -> redText
                                        else -> iconMuted
                                    },
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class MetricItem(
    val title: String,
    val value: String,
    val subtitle: String,
    val isPositive: Boolean? = null
)

// ---------------------------------------------------------------
// SALES TARGETS (from the revenue trend API)
// ---------------------------------------------------------------
@Composable
private fun SalesTargetsSection(revenueData: RevenueTrendData?) {
    val tokens = LocalAppTokens.current
    var isStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { isStarted = true }

    val currentTotal = revenueData?.summary?.totalCurrentRevenue ?: 0.0
    val targetVal = 100000.0 // Baseline target
    val achievedFraction = (currentTotal / targetVal).coerceIn(0.0, 1.0).toFloat()

    val achievedProgress by animateFloatAsState(
        targetValue = if (isStarted) achievedFraction else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "AchievedProgressAnim"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(modifier = Modifier.padding(tokens.screenPadding)) {
            Text(
                text = "Sales Targets",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = title_color
            )
            Text(
                text = "Monthly progress vs goal (${revenueData?.summary?.overallGrowth ?: "+0%"})",
                fontSize = tokens.caption,
                color = iconMuted
            )
            Spacer(Modifier.height(tokens.extraPadding))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Achieved Revenue", fontSize = tokens.bodySmall, color = headerGrey)
                Text(
                    text = formatCurrency(currentTotal),
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = darkGreenBg
                )
            }
            Spacer(Modifier.height(tokens.extraPadding * 0.5f))
            LinearProgressIndicator(
                progress = { achievedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.extraPadding * 0.6f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.3f)),
                color = Primary,
                trackColor = sectionBorder
            )
        }
    }
}

// ---------------------------------------------------------------
// REUSABLE ATTRACTIVE ANIMATED DONUT CHART COMPONENT
// ---------------------------------------------------------------
private data class DonutSegment(val value: Float, val color: Color)
private data class LegendItemData(val label: String, val count: String, val color: Color)

@Composable
private fun DonutChartCard(
    title: String,
    subtitle: String,
    centerValue: String,
    centerLabel: String,
    segments: List<DonutSegment>,
    legends: List<LegendItemData>
) {
    val tokens = LocalAppTokens.current
    val animatedProgress = remember { Animatable(0f) }

    // Total count for percentage calculation
    val totalSum = remember(segments) {
        segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    }

    // Restart the sweep animation whenever segment values change
    LaunchedEffect(segments) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(tokens.screenPadding)
        ) {
            // Header Row: Card Title & Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = tokens.caption,
                        color = iconMuted,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(tokens.extraPadding * 1.15f))

            // Body: Elevated Donut Chart on Left, Card Legends on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Donut Chart Container
                val donutDiameter = tokens.cardHeight * 1.15f
                val strokeWidthDp = tokens.extraPadding * 1.35f

                Box(
                    modifier = Modifier.size(donutDiameter),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = strokeWidthDp.toPx()
                        val arcDiameter = size.minDimension - strokePx
                        val topLeftOffset = Offset(strokePx / 2f, strokePx / 2f)
                        val arcSize = Size(arcDiameter, arcDiameter)

                        // 1. Soft Background Track Ring
                        drawArc(
                            color = light_grey,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeftOffset,
                            size = arcSize,
                            style = Stroke(width = strokePx)
                        )

                        // 2. Animated Segments with Spacing Gap
                        val visibleSegments = segments.filter { it.value > 0f }
                        val segmentGapAngle = if (visibleSegments.size > 1) 3.5f else 0f
                        var startAngle = -90f

                        visibleSegments.forEach { segment ->
                            val rawSweep = (segment.value / totalSum) * 360f
                            val sweep = ((rawSweep - segmentGapAngle) * animatedProgress.value).coerceAtLeast(0f)

                            if (sweep > 0f) {
                                drawArc(
                                    color = segment.color,
                                    startAngle = startAngle + (segmentGapAngle / 2f),
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeftOffset,
                                    size = arcSize,
                                    style = Stroke(
                                        width = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                )
                            }
                            startAngle += rawSweep
                        }
                    }

                    // Elevated Center Circle with Value and Label
                    Surface(
                        modifier = Modifier
                            .size(donutDiameter - (strokeWidthDp * 2.1f))
                            .clip(CircleShape),
                        shape = CircleShape,
                        color = whiteBg,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, sectionBorder.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = centerValue,
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = centerLabel,
                                fontSize = tokens.label,
                                color = iconMuted,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.width(tokens.screenPadding))

                // Legends Breakdown List
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                ) {
                    legends.forEach { legend ->
                        val countFloat = legend.count.toFloatOrNull() ?: 0f
                        val percentInt = ((countFloat / totalSum) * 100).toInt()

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
                            color = Primary_background,
                            border = BorderStroke(1.dp, sectionBorder.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.extraPadding * 0.75f, vertical = tokens.extraPadding * 0.45f),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f, fill = false),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(tokens.iconSize * 0.5f)
                                            .clip(CircleShape)
                                            .background(legend.color)
                                    )
                                    Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                                    Text(
                                        text = legend.label,
                                        fontSize = tokens.caption,
                                        color = title_color,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = legend.count,
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "($percentInt%)",
                                        fontSize = tokens.label,
                                        color = iconMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// MARKETING PERFORMANCE (from the marketing API)
// ---------------------------------------------------------------
@Composable
private fun MarketingPerformanceSection(marketingData: HomeMarketingData?) {
    val tokens = LocalAppTokens.current
    var isStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { isStarted = true }

    val channels = marketingData?.channels.orEmpty()
    val headerStats = marketingData?.headerStats

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(modifier = Modifier.padding(tokens.screenPadding)) {
            Text(
                text = "Marketing Performance",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = title_color
            )
            Text(
                text = headerStats?.badgeText ?: "ROI 0.0x | 0 Leads Generated",
                fontSize = tokens.caption,
                color = iconMuted
            )
            Spacer(Modifier.height(tokens.extraPadding))

            channels.forEach { item ->
                val progress by animateFloatAsState(
                    targetValue = if (isStarted) item.barProgress else 0f,
                    animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                    label = "ChannelProgress"
                )

                Column(modifier = Modifier.padding(vertical = tokens.extraPadding * 0.3f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = item.channel, fontSize = tokens.caption, color = headerGrey)
                        Text(
                            text = formatCurrency(item.amount),
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.extraPadding * 0.5f)
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.2f)),
                        color = parseColorSafely(item.color),
                        trackColor = grey_border
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// TOP PRODUCTS (from the top products API)
// ---------------------------------------------------------------
@Composable
private fun TopProductsSection(
    products: List<LeaderboardProductItem>,
    onViewDetails: () -> Unit
) {
    val tokens = LocalAppTokens.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(modifier = Modifier.padding(tokens.screenPadding)) {
            Text(
                text = "Top Products & Services",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = title_color
            )
            Text(
                text = "Leading catalog items by sales and momentum",
                fontSize = tokens.caption,
                color = iconMuted
            )
            Spacer(Modifier.height(tokens.extraPadding))

            products.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = tokens.extraPadding * 0.6f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(tokens.extraPadding * 0.2f))
                        Text(
                            text = "Orders: ${item.orders}   ${formatCurrency(item.revenue)}",
                            fontSize = tokens.caption,
                            color = headerGrey
                        )
                    }
                    Text(
                        text = item.growth,
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.Medium,
                        color = if (item.growth.startsWith("-")) redText else darkGreenBg
                    )
                }
                if (index != products.lastIndex) {
                    HorizontalDivider(color = grey_border, thickness = 1.dp)
                }
            }

            Spacer(Modifier.height(tokens.extraPadding))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewDetails() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "View Details ->",
                    color = Primary,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ---------------------------------------------------------------
// ACTION REQUIRED (from the action required API)
// ---------------------------------------------------------------
@Composable
private fun ActionRequiredSection(
    actions: List<HomeActionTaskItem>,
    onResolveClick: (String) -> Unit
) {
    val tokens = LocalAppTokens.current

    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
        Text(
            text = "Action Required",
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = title_color
        )
        Text(
            text = "Important items requiring attention across your business",
            fontSize = tokens.caption,
            color = iconMuted
        )

        actions.forEach { item ->
            val priorityColor = parseColorSafely(item.priorityColor)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding * 0.8f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.module,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                            Surface(
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.3f),
                                color = priorityColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = item.priority,
                                    fontSize = tokens.label,
                                    color = priorityColor,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = tokens.extraPadding * 0.5f, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(tokens.extraPadding * 0.3f))
                        Text(
                            text = item.actionRequired,
                            fontSize = tokens.caption,
                            color = headerGrey
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = item.due, fontSize = tokens.label, color = iconMuted)
                        Spacer(Modifier.height(tokens.extraPadding * 0.2f))
                        Text(
                            text = "Resolve",
                            color = Primary,
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                val targetRoute = mapModuleToRoute(item.module)
                                onResolveClick(targetRoute)
                            }
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// BUSINESS HEALTH SECTION (static placeholder data)
// ---------------------------------------------------------------
@Composable
private fun BusinessHealthSection(onViewModule: () -> Unit) {
    val tokens = LocalAppTokens.current
    val items = listOf(
        HealthItem("IT", "99.8% System Uptime • 2 Critical Tickets", true),
        HealthItem("Legal", "94% Compliance • 3 Contracts Expiring", false),
        HealthItem("Security", "96% Security Health • 2 Critical Alerts", true),
        HealthItem("HR", "Payroll Ready • 4 Pending Approvals", false),
        HealthItem("Inventory", "Stock Healthy • 18 Reorders", false),
        HealthItem("Logistics", "96.8% Delivery Success • 7 Delays", true)
    )

    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
        Text(
            text = "Business Health",
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = title_color
        )
        Text(
            text = "Current health across key operational areas",
            fontSize = tokens.caption,
            color = iconMuted
        )

        items.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                colors = CardDefaults.cardColors(containerColor = whiteBg),
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding * 0.8f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(tokens.extraPadding * 0.3f))
                        Text(
                            text = item.subtitle,
                            fontSize = tokens.caption,
                            color = headerGrey
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        color = if (item.isHealthy) greenBg else yellowBg
                    ) {
                        Text(
                            text = if (item.isHealthy) "Healthy" else "Attention",
                            color = if (item.isHealthy) darkGreenBg else yellowText,
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = tokens.extraPadding * 0.8f, vertical = tokens.extraPadding * 0.3f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(tokens.extraPadding * 0.6f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onViewModule() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "View Module ->",
                color = Primary,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private data class HealthItem(
    val title: String,
    val subtitle: String,
    val isHealthy: Boolean
)

// ---------------------------------------------------------------
// HELPERS
// ---------------------------------------------------------------
@SuppressLint("DefaultLocale")
private fun formatCurrency(amount: Double): String {
    return String.format("%,.0f", amount)
}

private fun parseColorSafely(hexColor: String): Color {
    return try {
        Color(hexColor.toColorInt())
    } catch (_: Exception) {
        BluePrimary
    }
}

private fun mapModuleToRoute(module: String): String {
    return when (module.lowercase()) {
        "sales" -> "sales_lead"
        "finance" -> "finance_sales_invoices"
        "inventory" -> "inventory_low_stock_alerts"
        "logistics" -> "logistics_delivery"
        "services" -> "services_service_status"
        "hr" -> "hr_leave_approval"
        else -> "module_settings"
    }
}