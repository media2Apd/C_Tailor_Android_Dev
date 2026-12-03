package com.cuso.tailor.view.home.services.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.KeyboardReturn
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.service.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.ServicesDashboardSkeleton
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.ServicesViewModel

@Composable
fun ServicesDashboardScreen(
    onNavigateToRequests: () -> Unit = {},
    onNavigateToJobCards: () -> Unit = {},
    onNavigateToComplaints: () -> Unit = {},
    onNavigateToReviews: () -> Unit = {},
    viewModel: ServicesViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val charts by viewModel.charts.collectAsStateWithLifecycle()
    val recentRequests by viewModel.recentRequests.collectAsStateWithLifecycle()
    val recentJobCards by viewModel.recentJobCards.collectAsStateWithLifecycle()
    val recentComplaints by viewModel.recentComplaints.collectAsStateWithLifecycle()
    val recentFeedbacks by viewModel.recentFeedbacks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isDashboardLoading.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Primary_background,
        topBar = {
            TitleBar(
                title = "Service Dashboard"
            )
        }
    ) { innerPadding ->
        // Show full-page skeleton while loading or until analytics data is ready
        if (isLoading || analytics == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ServicesDashboardSkeleton()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Transparent),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            // 1. Dynamic 6 KPI Cards from API (2 cols on mobile, 3 cols on tablet)
            item {
                val kpis = analytics?.kpi
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    val kpiCards: List<@Composable (Modifier) -> Unit> = listOf(
                    { mod ->
                        DynamicKpiCard(
                            modifier = mod,
                            title = "Total Service Orders",
                            item = kpis?.totalOrders,
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            iconBg = cyanBg,
                            lineColor = BluePrimary
                        )
                    },
                    { mod ->
                        DynamicKpiCard(
                            modifier = mod,
                            title = "In Workshop",
                            item = kpis?.inWorkshop,
                            icon = Icons.Outlined.Sync,
                            iconBg = primary_light,
                            lineColor = chartBlue
                        )
                    },
                    { mod ->
                        DynamicKpiCard(
                            modifier = mod,
                            title = "Ready for Delivery",
                            item = kpis?.readyDelivery,
                            icon = Icons.Outlined.CheckCircleOutline,
                            iconBg = yellowBg,
                            lineColor = chartAmber
                        )
                    },
                    { mod ->
                        DynamicKpiCard(
                            modifier = mod,
                            title = "Urgent Priority",
                            item = kpis?.urgentJobs,
                            icon = Icons.AutoMirrored.Outlined.KeyboardReturn,
                            iconBg = redBg,
                            lineColor = redText
                        )
                    },
                    { mod ->
                        DynamicKpiCard(
                            modifier = mod,
                            title = "Open Complaints",
                            item = kpis?.openComplaints,
                            icon = Icons.Outlined.ReportProblem,
                            iconBg = redBg,
                            lineColor = redText
                        )
                    },
                    { mod ->
                        DynamicKpiCard(
                            modifier = mod,
                            title = "Customer Rating",
                            item = kpis?.customerSatisfaction,
                            icon = Icons.Outlined.StarOutline,
                            iconBg = greenBg,
                            lineColor = greentext
                        )
                    }
                )

                val kpiColumns = if (tokens.isTablet) 3 else 2
                kpiCards.chunked(kpiColumns).forEach { rowCards ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowCards.forEach { renderCard ->
                            renderCard(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        repeat(kpiColumns - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 2 & 3. Line Chart + Donut Chart (Side-by-side on tablet, stacked on mobile)
        if (tokens.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DynamicRequestsCompletionsGraphCard(
                        lineData = charts?.lineChartData.orEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    DynamicRequestDistributionCard(
                        pieData = charts?.statusPieChart.orEmpty(),
                        totalCount = charts?.totalJobsCount ?: 0,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            item {
                DynamicRequestsCompletionsGraphCard(lineData = charts?.lineChartData.orEmpty())
            }
            item {
                DynamicRequestDistributionCard(
                    pieData = charts?.statusPieChart.orEmpty(),
                    totalCount = charts?.totalJobsCount ?: 0
                )
            }
        }

        // 4. Dynamic Recent Service Requests Table
        item {
            DynamicRecentRequestsTableCard(
                items = recentRequests,
                onViewAll = onNavigateToRequests
            )
        }

        // 5. Dynamic Active Workshop Job Cards Table
        item {
            DynamicJobCardsTableCard(
                items = recentJobCards,
                onViewAll = onNavigateToJobCards
            )
        }

        // 6. Dynamic Complaints & Support Queue Table
        item {
            DynamicComplaintsTableCard(
                items = recentComplaints,
                onViewAll = onNavigateToComplaints
            )
        }
// 7. Dynamic Recent Customer Reviews Table
            item {
                DynamicCustomerReviewsTableCard(
                    items = recentFeedbacks,
                    onViewAll = onNavigateToReviews
                )
            }
        }
    }
}

// =============================================================================
// 1. Dynamic Metric Card (Uses real sparkline & trend values from API)
// =============================================================================
@Composable
private fun DynamicKpiCard(
    modifier: Modifier = Modifier,
    title: String,
    item: ServiceKpiItem?,
    icon: ImageVector,
    iconBg: Color,
    lineColor: Color
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val valueText = item?.value?.toString() ?: "0"
    val trendText = item?.trend ?: "+ 0%"
    val trendUp = item?.trendUp ?: true
    val sparkline = item?.sparkline.orEmpty()

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(gap * 1.15f),
            verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 1.65f)
                        .background(iconBg, RoundedCornerShape(tokens.cardCornerRadius * 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = lineColor, modifier = Modifier.size(tokens.iconSize * 0.9f))
                }

                // Dynamic Canvas Sparkline sized proportionally
                Box(
                    modifier = Modifier
                        .width(tokens.fieldHeight * 1.2f)
                        .height(tokens.iconSize * 0.78f)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        val numericValues = sparkline.mapNotNull {
                            when (it) {
                                is Number -> it.toFloat()
                                is String -> it.toFloatOrNull()
                                else -> null
                            }
                        }

                        if (numericValues.size >= 2) {
                            val minVal = numericValues.minOrNull() ?: 0f
                            val maxVal = numericValues.maxOrNull() ?: 1f
                            val range = (maxVal - minVal).coerceAtLeast(1f)
                            val stepX = w / (numericValues.size - 1)

                            val path = Path()
                            numericValues.forEachIndexed { i, v ->
                                val x = i * stepX
                                val y = if (maxVal == minVal) h / 2f else h - ((v - minVal) / range * h)
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = lineColor, style = Stroke(width = (gap * 0.2f).toPx(), cap = StrokeCap.Round))
                        } else {
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, h / 2f),
                                end = Offset(w, h / 2f),
                                strokeWidth = (gap * 0.2f).toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Text(
                text = title,
                fontSize = tokens.caption,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = valueText,
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap * 0.3f)
            ) {
                Icon(
                    imageVector = if (trendUp) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = if (trendUp) greentext else redText,
                    modifier = Modifier.size(tokens.iconSize * 0.68f)
                )
                Text(
                    text = trendText,
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    color = if (trendUp) greentext else redText
                )
                Text(
                    text = "vs Last Month",
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    color = mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// =============================================================================
// 2. Dynamic Service Requests & Completions Graph
// =============================================================================
@Composable
private fun DynamicRequestsCompletionsGraphCard(
    lineData: List<ServiceLineChartItem>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier.padding(gap),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.4f)) {
                Text(
                    text = "Service Requests & Completions",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.78f))
            }
            Text(
                text = "Requests received vs successfully completed",
                fontSize = tokens.caption,
                fontWeight = FontWeight.Medium,
                color = mutedText
            )

            // Dynamic Chart Canvas
            Box(modifier = Modifier.fillMaxWidth().height(tokens.cardHeight * 1.4f)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    if (lineData.isNotEmpty()) {
                        val maxRequests = lineData.maxOfOrNull { it.requests ?: 0 } ?: 1
                        val maxCompletions = lineData.maxOfOrNull { it.completions ?: 0 } ?: 1
                        val peak = maxOf(maxRequests, maxCompletions).coerceAtLeast(1).toFloat()
                        val stepX = if (lineData.size > 1) w / (lineData.size - 1) else w

                        // Requests curve (BluePrimary)
                        val reqPath = Path()
                        lineData.forEachIndexed { i, pt ->
                            val x = i * stepX
                            val count = (pt.requests ?: 0).toFloat()
                            val y = h - (count / peak * (h - 24f)) - 12f
                            if (i == 0) reqPath.moveTo(x, y) else reqPath.lineTo(x, y)
                        }
                        drawPath(reqPath, color = BluePrimary, style = Stroke(width = (gap * 0.25f).toPx(), cap = StrokeCap.Round))

                        // Completions curve (chartBlue)
                        val compPath = Path()
                        lineData.forEachIndexed { i, pt ->
                            val x = i * stepX
                            val count = (pt.completions ?: 0).toFloat()
                            val y = h - (count / peak * (h - 24f)) - 12f
                            if (i == 0) compPath.moveTo(x, y) else compPath.lineTo(x, y)
                        }
                        drawPath(compPath, color = chartBlue, style = Stroke(width = (gap * 0.25f).toPx(), cap = StrokeCap.Round))
                    } else {
                        drawLine(chartBlue, Offset(0f, h - 10f), Offset(w, h - 10f), strokeWidth = (gap * 0.2f).toPx())
                    }
                }
            }

            // Month Labels from lineData
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                lineData.forEach {
                    Text(it.name.orEmpty(), fontSize = tokens.label, fontWeight = FontWeight.Medium, color = mutedText)
                }
            }
        }
    }
}

// =============================================================================
// 3. Dynamic Request Distribution Donut Chart & Legend
// =============================================================================
@Composable
private fun DynamicRequestDistributionCard(
    pieData: List<ServicePieChartItem>,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier.padding(gap),
            verticalArrangement = Arrangement.spacedBy(gap * 1.4f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.4f)) {
                Text(
                    text = "Request Distribution",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.78f))
            }
            Text(
                text = "Current service request status breakdown",
                fontSize = tokens.caption,
                fontWeight = FontWeight.Medium,
                color = mutedText
            )

            val donutDiameter = tokens.cardHeight * 1.25f
            val strokeWidthDp = tokens.extraPadding * 1.35f
            val total = totalCount.takeIf { it > 0 } ?: pieData.sumOf { it.value ?: 0 }.coerceAtLeast(1)
            val animatedProgress = remember { Animatable(0f) }

            LaunchedEffect(pieData, totalCount) {
                animatedProgress.snapTo(0f)
                animatedProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                )
            }

            // Elevated Animated Donut Chart
            Box(
                modifier = Modifier
                    .size(donutDiameter)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = strokeWidthDp.toPx()
                    val arcDiameter = size.minDimension - strokePx
                    val topLeftOffset = Offset(strokePx / 2f, strokePx / 2f)
                    val arcSize = Size(arcDiameter, arcDiameter)

                    // Track ring
                    drawArc(
                        color = light_grey,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeftOffset,
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )

                    val activeSlices = pieData.filter { (it.value ?: 0) > 0 }
                    val segmentGapAngle = if (activeSlices.size > 1) 3.5f else 0f
                    var startAngle = -90f

                    activeSlices.forEach { slice ->
                        val sliceValue = slice.value ?: 0
                        val rawSweep = (sliceValue.toFloat() / total.toFloat()) * 360f
                        val sweep = ((rawSweep - segmentGapAngle) * animatedProgress.value).coerceAtLeast(0f)
                        val sliceColor = mapPieSliceColor(slice.name.orEmpty())

                        if (sweep > 0f) {
                            drawArc(
                                color = sliceColor,
                                startAngle = startAngle + (segmentGapAngle / 2f),
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeftOffset,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                        startAngle += rawSweep
                    }
                }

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
                        Text("$totalCount", fontSize = tokens.bodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.height(1.dp))
                        Text("REQUESTS", fontSize = tokens.label, fontWeight = FontWeight.Medium, color = mutedText)
                    }
                }
            }

            // Legend Rows
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.6f)) {
                pieData.forEach { item ->
                    val dotColor = mapPieSliceColor(item.name.orEmpty())
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
                        color = Primary_background,
                        border = BorderStroke(1.dp, sectionBorder.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gap * 0.75f, vertical = gap * 0.45f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.6f)) {
                                Box(modifier = Modifier.size(gap * 0.55f).clip(CircleShape).background(dotColor))
                                Text(item.name.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary)
                            }
                            Text("${item.value ?: 0} (${item.percent.orEmpty()})", fontSize = tokens.caption, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 4. Dynamic Recent Service Requests Table
// =============================================================================
@Composable
private fun DynamicRecentRequestsTableCard(
    items: List<RecentServiceRequestItem>,
    onViewAll: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(modifier = Modifier.padding(vertical = gap)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.4f)) {
                    Text("Recent Service Requests", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.78f))
                }
                Text("View All ↗", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, modifier = Modifier.clickable { onViewAll() })
            }

            Spacer(modifier = Modifier.height(gap))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 15.5f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.width(tableWidth)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBgLight)
                                .padding(horizontal = gap * 1.4f, vertical = gap * 0.8f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("REQUEST ID", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("CUSTOMER", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.4f))
                            Text("CATEGORY", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.2f))
                            Text("PRIORITY", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.9f))
                            Text("STATUS", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                        }

                        HorizontalDivider(color = dividerColor)

                        items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = gap * 1.4f, vertical = gap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.serviceRequestCode.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(item.customerSnapshot?.name ?: "—", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.4f))
                                Text(item.primaryCategory.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.2f))
                                Box(modifier = Modifier.weight(0.9f)) {
                                    AppPriorityBadge(priority = item.priority ?: "")
                                }
                                Box(modifier = Modifier.weight(1.3f)) {
                                    AppServiceStatusBadge(status = item.status ?: "")
                                }
                            }
                            HorizontalDivider(color = cardBgLight)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 5. Dynamic Active Workshop Job Cards Table
// =============================================================================
@Composable
private fun DynamicJobCardsTableCard(
    items: List<RecentJobCardItem>,
    onViewAll: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(modifier = Modifier.padding(vertical = gap)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.4f)) {
                    Text("Active Workshop Job Cards", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.78f))
                }
                Text("View All ↗", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, modifier = Modifier.clickable { onViewAll() })
            }

            Spacer(modifier = Modifier.height(gap))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 15.5f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.width(tableWidth)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBgLight)
                                .padding(horizontal = gap * 1.4f, vertical = gap * 0.8f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("JOB CARD", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("ORDER", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.4f))
                            Text("STAGE", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.1f))
                            Text("STATUS", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("PROGRESS", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.9f))
                        }

                        HorizontalDivider(color = dividerColor)

                        items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = gap * 1.4f, vertical = gap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.jobCardCode.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(item.salesOrderId?.orderCode.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.4f))
                                Text(item.currentStageName.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.1f))
                                Box(modifier = Modifier.weight(1.3f)) {
                                    AppServiceStatusBadge(status = item.status ?: "Completed")
                                }
                                Text("${item.completedQuantity ?: 0}/${item.totalQuantity ?: 1} pcs", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.9f))
                            }
                            HorizontalDivider(color = cardBgLight)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 6. Dynamic Complaints & Support Queue Table
// =============================================================================
@Composable
private fun DynamicComplaintsTableCard(
    items: List<RecentComplaintItem>,
    onViewAll: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(modifier = Modifier.padding(vertical = gap)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.4f)) {
                    Text("Complaints & Support Queue", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.78f))
                }
                Text("View All ↗", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, modifier = Modifier.clickable { onViewAll() })
            }

            Spacer(modifier = Modifier.height(gap))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 16.5f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.width(tableWidth)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBgLight)
                                .padding(horizontal = gap * 1.4f, vertical = gap * 0.8f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TICKET", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("CUSTOMER", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("COMPLAINT ISSUE", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.9f))
                            Text("SEVERITY", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.9f))
                            Text("ACTION", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.8f))
                        }

                        HorizontalDivider(color = dividerColor)

                        items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = gap * 1.4f, vertical = gap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.complaintCode.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(item.customerSnapshot?.name ?: "—", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(item.complaintTitle.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.9f))
                                Box(modifier = Modifier.weight(0.9f)) {
                                    AppPriorityBadge(priority = item.severity ?: "High")
                                }
                                Box(modifier = Modifier.weight(0.8f)) {
                                    Surface(
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.25f),
                                        color = cardBgLight,
                                        modifier = Modifier.clickable { /* Handle view action */ }
                                    ) {
                                        Text("View", fontSize = tokens.label, fontWeight = FontWeight.Medium, color = BluePrimary, modifier = Modifier.padding(horizontal = gap * 1.2f, vertical = gap * 0.4f))
                                    }
                                }
                            }
                            HorizontalDivider(color = cardBgLight)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 7. Dynamic Recent Customer Reviews Table
// =============================================================================
@Composable
private fun DynamicCustomerReviewsTableCard(
    items: List<RecentFeedbackItem>,
    onViewAll: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(modifier = Modifier.padding(vertical = gap)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.4f)) {
                    Text("Recent Customer Reviews", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.78f))
                }
                Text("View All ↗", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, modifier = Modifier.clickable { onViewAll() })
            }

            Spacer(modifier = Modifier.height(gap))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 16.5f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.width(tableWidth)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBgLight)
                                .padding(horizontal = gap * 1.4f, vertical = gap * 0.8f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CODE", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("CLIENT", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("ORDER", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("RATING", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.0f))
                            Text("FEEDBACK REVIEW", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.7f))
                        }

                        HorizontalDivider(color = dividerColor)

                        items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = gap * 1.4f, vertical = gap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.feedbackCode.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(item.customerSnapshot?.name ?: "—", fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(item.salesOrderId?.orderCode.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = BluePrimary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                                Text(
                                    text = "★".repeat(item.overallRating ?: 5),
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = chartAmber,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.weight(1.0f)
                                )
                                Text(item.reviewTitle.orEmpty(), fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.7f))
                            }
                            HorizontalDivider(color = cardBgLight)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Helper Color Mappers (Theme Palette Only)
// =============================================================================
private fun mapPieSliceColor(name: String): Color = when (name.lowercase()) {
    "completed", "delivered" -> greentext
    "in progress" -> chartBlue
    "in workshop", "received in workshop" -> chartAmber
    "pending approval" -> redText
    "cancelled" -> purpleText
    "ready for delivery" -> chartBlue
    else -> mutedText
}

// =============================================================================
// Reusable Status & Priority Badges (Delegating to shared StatusBadge)
// =============================================================================
@Composable
private fun AppPriorityBadge(priority: String) {
    val tokens = LocalAppTokens.current
    val (bg, fg) = when (priority.lowercase()) {
        "high", "urgent" -> Pair(redBg, redText)
        "low" -> Pair(greenBg, greentext)
        else -> Pair(yellowBg, orangeText)
    }

    StatusBadge(
        text = priority,
        bgColor = bg,
        textColor = fg,
        cornerRadius = tokens.cardCornerRadius * 0.8f,
        showDot = false
    )
}

@Composable
private fun AppServiceStatusBadge(status: String) {
    val tokens = LocalAppTokens.current
    val clean = status.replace("_", " ")

    val (bg, fg) = when (clean.lowercase()) {
        "completed", "delivered" -> Pair(greenBg, greentext)
        "received in workshop", "in workshop" -> Pair(cyanBg, chartBlue)
        "pending allocation", "pending" -> Pair(yellowBg, orangeText)
        else -> Pair(primary_light, BluePrimary)
    }

    StatusBadge(
        text = clean,
        bgColor = bg,
        textColor = fg,
        cornerRadius = tokens.cardCornerRadius * 0.8f,
        showDot = false
    )
}