@file:Suppress("unused", "AssignedValueIsNeverRead", "UnusedVariable")

package com.cuso.tailor.view.home.security.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.security.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.DateRangePickerField
import com.cuso.tailor.view.composable.SecurityDashboardSkeleton
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.SecurityViewModel

@Composable
fun SecurityDashboardScreen(
    viewModel: SecurityViewModel,
    onClose: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    val isLoading by viewModel.isLoading.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val loginTrend by viewModel.loginTrend.collectAsState()
    val health by viewModel.securityHealth.collectAsState()
    val usersByRole by viewModel.usersByRole.collectAsState()
    val attackTypes by viewModel.attackTypes.collectAsState()
    val recentAlerts by viewModel.recentAlertsList.collectAsState()
    val activeSessions by viewModel.activeSessionsList.collectAsState()

    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val trendGranularity by viewModel.trendGranularity.collectAsState()
    val attackPeriod by viewModel.attackPeriod.collectAsState()

    // Show skeleton if API is in loading state or summary data has not yet arrived
    val isInitialLoading = isLoading || summary == null

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TitleBar(
                title = "Security Dashboard",
                trailingContent = {
                    IconButton(onClick = { viewModel.fetchAllDashboardData() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = close_color,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }
                }
            )
        },
        containerColor = Primary_background
    ) { innerPadding ->
        // Display full-page skeleton while initial dashboard data is loading
        if (isInitialLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                SecurityDashboardSkeleton()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = tokens.screenPadding, vertical = gap),
                verticalArrangement = Arrangement.spacedBy(gap * 1.5f)
            ) {
                // 1. Date Range Picker Field
            item {
                DateRangePickerField(
                    startDate = startDate,
                    endDate = endDate,
                    onRangeSelected = { s, e -> viewModel.onDateRangeSelected(s, e) }
                )
            }

            // 2. Key Metrics (2 cols on mobile, 4 cols on tablet)
            item {
                Text(
                    text = "KEY METRICS",
                    fontSize = tokens.label,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary
                )
                Spacer(Modifier.height(gap))

                val sum = summary
                val statCards: List<@Composable (Modifier) -> Unit> = listOf(
                    { mod ->
                        SecurityStatCard(
                            title = "Total Users",
                            value = (sum?.totalUsers?.value ?: 0).toString(),
                            trend = if (sum?.totalUsers?.trend == "new") "New" else "+8.7%",
                            isPositive = true,
                            icon = Icons.Default.People,
                            iconTint = Primary,
                            iconBg = primary_light,
                            modifier = mod
                        )
                    },
                    { mod ->
                        SecurityStatCard(
                            title = "Active Users",
                            value = (sum?.activeUsers?.value ?: 0).toString(),
                            trend = if (sum?.activeUsers?.trend == "new") "New" else "+10.2%",
                            isPositive = true,
                            icon = Icons.Default.Bolt,
                            iconTint = greentext,
                            iconBg = greenBg,
                            modifier = mod
                        )
                    },
                    { mod ->
                        SecurityStatCard(
                            title = "Login Attempts",
                            value = (sum?.loginAttempts?.value ?: 0).toString(),
                            trend = if (sum?.loginAttempts?.trend == "new") "New" else "-6.3%",
                            isPositive = false,
                            icon = Icons.AutoMirrored.Filled.Login,
                            iconTint = orangeText,
                            iconBg = orangeBg,
                            modifier = mod
                        )
                    },
                    { mod ->
                        SecurityStatCard(
                            title = "Failed Logins",
                            value = (sum?.failedLogins?.value ?: 0).toString(),
                            trend = if (sum?.failedLogins?.trend == "new") "New" else "-12.4%",
                            isPositive = false,
                            icon = Icons.Default.Lock,
                            iconTint = redText,
                            iconBg = redBg,
                            modifier = mod
                        )
                    }
                )

                val statCols = if (tokens.isTablet) 4 else 2
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    statCards.chunked(statCols).forEach { rowCards ->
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
                            repeat(statCols - rowCards.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    SecurityAlertsSummaryCard(
                        count = (sum?.securityAlerts?.value ?: 0).toInt(),
                        trend = if (sum?.securityAlerts?.trend == "new") "Active threats" else "-5.6% vs last month"
                    )
                }
            }

            // 3 & 4. Login Attempts Trend + Security Health (Side-by-side on tablet, stacked on mobile)
            if (tokens.isTablet) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)
                    ) {
                        LoginAttemptsTrendWidget(
                            trendData = loginTrend,
                            selectedGranularity = trendGranularity,
                            onGranularitySelected = { viewModel.onTrendGranularityChanged(it) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        SecurityHealthWidget(
                            healthData = health,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            } else {
                item {
                    LoginAttemptsTrendWidget(
                        trendData = loginTrend,
                        selectedGranularity = trendGranularity,
                        onGranularitySelected = { viewModel.onTrendGranularityChanged(it) }
                    )
                }
                item {
                    SecurityHealthWidget(healthData = health)
                }
            }

            // 5 & 6. Users by Role + Top Attack Types (Side-by-side on tablet, stacked on mobile)
            if (tokens.isTablet) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)
                    ) {
                        UsersByRoleWidget(
                            rolesData = usersByRole,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        TopAttackTypesWidget(
                            data = attackTypes,
                            selectedPeriod = attackPeriod,
                            onPeriodChanged = { viewModel.onAttackPeriodChanged(it) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            } else {
                item {
                    UsersByRoleWidget(rolesData = usersByRole)
                }
                item {
                    TopAttackTypesWidget(
                        data = attackTypes,
                        selectedPeriod = attackPeriod,
                        onPeriodChanged = { viewModel.onAttackPeriodChanged(it) }
                    )
                }
            }

            // 7 & 8. Recent Security Alerts + Active Sessions (Side-by-side on tablet, stacked on mobile)
            if (tokens.isTablet) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)
                    ) {
                        RecentAlertsWidget(
                            alerts = recentAlerts,
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                        )
                        ActiveSessionsWidget(
                            sessions = activeSessions,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            } else {
                item {
                    RecentAlertsWidget(alerts = recentAlerts)
                }
                item {
                    ActiveSessionsWidget(sessions = activeSessions)
                }
            }

                item { Spacer(Modifier.height(tokens.screenPadding * 2)) }
            }
        }
    }
}

// Component Widget Implementations

@Composable
fun SecurityStatCard(
    title: String,
    value: String,
    trend: String,
    isPositive: Boolean,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(gap * 1.4f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.buttonHeight * 0.75f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(tokens.iconSize))
                }
                Text(
                    text = trend,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = if (isPositive) greentext else redText
                )
            }
            Spacer(Modifier.height(gap))
            Column {
                Text(
                    text = title,
                    fontSize = tokens.caption,
                    color = mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
            }
        }
    }
}

@Composable
fun SecurityAlertsSummaryCard(count: Int, trend: String) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(gap * 1.4f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(tokens.buttonHeight * 0.85f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .background(redBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = redText,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                }
                Spacer(Modifier.width(gap))
                Column {
                    Text("Security Alerts", fontSize = tokens.caption, color = mutedText)
                    Text(count.toString(), fontSize = tokens.bodyLarge, fontWeight = FontWeight.SemiBold, color = title_color)
                }
            }
            Text(trend, fontSize = tokens.caption, color = redText, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun LoginAttemptsTrendWidget(
    trendData: LoginTrendData?,
    selectedGranularity: String,
    onGranularitySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(gap * 1.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Login Attempts Trend",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(gap * 0.4f))
                    Icon(Icons.Default.Info, contentDescription = null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.8f))
                }

                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        contentPadding = PaddingValues(horizontal = gap, vertical = 0.dp),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        modifier = Modifier.height(tokens.buttonHeight * 0.75f)
                    ) {
                        Text(selectedGranularity.replaceFirstChar { it.uppercase() }, fontSize = tokens.caption, color = title_color)
                        Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(tokens.iconSize), tint = mutedText)
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(whiteBg)
                    ) {
                        listOf("daily", "weekly", "monthly").forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.replaceFirstChar { it.uppercase() }, fontSize = tokens.bodySmall, color = title_color) },
                                onClick = {
                                    onGranularitySelected(item)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(gap))

            Row(horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)) {
                LegendIndicator(label = "Successful Logins", color = chartEmerald)
                LegendIndicator(label = "Failed Logins", color = chartRose)
            }

            Spacer(Modifier.height(gap * 1.5f))

            val points = trendData?.points ?: emptyList()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.imageDp * 2.2f)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val stepY = h / 4

                    for (i in 0..4) {
                        drawLine(
                            color = grey_border,
                            start = Offset(0f, i * stepY),
                            end = Offset(w, i * stepY),
                            strokeWidth = 1f
                        )
                    }

                    if (points.isNotEmpty()) {
                        val maxSuccess = points.maxOfOrNull { it.successful }?.coerceAtLeast(1L) ?: 1L
                        val maxFailed = points.maxOfOrNull { it.failed }?.coerceAtLeast(1L) ?: 1L
                        val maxOverall = maxOf(maxSuccess, maxFailed).toFloat()
                        val stepX = if (points.size > 1) w / (points.size - 1) else w / 2
                        val baseBottom = h - 6f
                        val chartHeight = h * 0.8f

                        val successOffsets = points.mapIndexed { index, point ->
                            val x = if (points.size > 1) index * stepX else w / 2
                            val y = baseBottom - (point.successful.toFloat() / maxOverall) * chartHeight
                            Offset(x, y)
                        }

                        val failedOffsets = points.mapIndexed { index, point ->
                            val x = if (points.size > 1) index * stepX else w / 2
                            val y = baseBottom - (point.failed.toFloat() / maxOverall) * chartHeight
                            Offset(x, y)
                        }

                        fun buildSmoothPath(offsets: List<Offset>): Path {
                            return Path().apply {
                                if (offsets.isNotEmpty()) {
                                    moveTo(offsets.first().x, offsets.first().y)
                                    for (i in 0 until offsets.size - 1) {
                                        val p1 = offsets[i]
                                        val p2 = offsets[i + 1]
                                        val controlX = (p1.x + p2.x) / 2f
                                        cubicTo(
                                            controlX, p1.y,
                                            controlX, p2.y,
                                            p2.x, p2.y
                                        )
                                    }
                                }
                            }
                        }

                        // Successful Logins smooth curve
                        if (successOffsets.size > 1) {
                            drawPath(
                                path = buildSmoothPath(successOffsets),
                                color = chartEmerald,
                                style = Stroke(
                                    width = 6f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                        successOffsets.forEach { offset ->
                            drawCircle(chartEmerald, radius = 6f, center = offset)
                        }

                        // Failed Logins smooth curve
                        if (failedOffsets.size > 1) {
                            drawPath(
                                path = buildSmoothPath(failedOffsets),
                                color = chartRose,
                                style = Stroke(
                                    width = 6f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                        failedOffsets.forEach { offset ->
                            drawCircle(chartRose, radius = 6f, center = offset)
                        }
                    }
                }
            }

            Spacer(Modifier.height(gap * 0.8f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { point ->
                    Text(
                        text = extractDayLabel(point.period),
                        fontSize = tokens.label,
                        color = mutedText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

private fun extractDayLabel(period: String): String {
    val cleanDate = period.trim().substringBefore("T").substringBefore(" ")
    val isoMatch = Regex("""^\d{4}[-/]\d{1,2}[-/](\d{1,2})$""").find(cleanDate)
    if (isoMatch != null) {
        return isoMatch.groupValues[1].padStart(2, '0')
    }
    val dmyMatch = Regex("""^(\d{1,2})[-/]\d{1,2}[-/]\d{4}$""").find(cleanDate)
    if (dmyMatch != null) {
        return dmyMatch.groupValues[1].padStart(2, '0')
    }
    return period
}

@Composable
fun SecurityHealthWidget(
    healthData: SecurityHealthData?,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(gap * 1.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Security Health", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                    Spacer(Modifier.width(gap * 0.4f))
                    Icon(Icons.Default.Info, null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.8f))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                        .background(greenBg)
                        .padding(horizontal = gap * 0.8f, vertical = gap * 0.2f)
                ) {
                    Text(
                        text = "Overall: ${healthData?.overall ?: 0}%",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.Medium,
                        color = greentext
                    )
                }
            }

            Spacer(Modifier.height(gap * 1.4f))

            val items = healthData?.items ?: emptyList()
            items.forEach { item ->
                SecurityHealthRow(item)
                Spacer(Modifier.height(gap))
            }
        }
    }
}

@Composable
fun SecurityHealthRow(item: SecurityHealthItemDto) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val (statusBg, statusText) = when (item.status.lowercase()) {
        "excellent" -> greenBg to greentext
        "good" -> cyanBg to chartCyan
        "medium" -> yellowBg to yellowText
        else -> redBg to redText
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = Primary, modifier = Modifier.size(tokens.iconSize * 0.9f))
                Spacer(Modifier.width(gap * 0.6f))
                Text(
                    text = item.label,
                    fontSize = tokens.bodySmall,
                    color = title_color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${item.percent}%", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = title_color)
                Spacer(Modifier.width(gap * 0.8f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                        .background(statusBg)
                        .padding(horizontal = gap * 0.6f, vertical = gap * 0.2f)
                ) {
                    Text(
                        text = item.status.replaceFirstChar { it.uppercase() },
                        fontSize = tokens.label,
                        fontWeight = FontWeight.Medium,
                        color = statusText
                    )
                }
            }
        }

        Spacer(Modifier.height(gap * 0.5f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(gap * 0.6f)
                .clip(CircleShape)
                .background(light_grey)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (item.percent / 100f).coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(Primary)
            )
        }
    }
}

@Composable
fun UsersByRoleWidget(
    rolesData: UsersByRoleData?,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val roleColors = listOf(chartEmerald, chartBlue, chartAmber, chartRose, chartCyan, chartViolet)

    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(gap * 1.5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Users by Role", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                Spacer(Modifier.width(gap * 0.4f))
                Icon(Icons.Default.Info, null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.8f))
            }

            Spacer(Modifier.height(gap * 1.5f))

            val roles = rolesData?.roles ?: emptyList()
            val total = rolesData?.total ?: 0L

            val donutDiameter = tokens.cardHeight * 1.25f
            val strokeWidthDp = tokens.extraPadding * 1.35f
            val animatedProgress = remember { Animatable(0f) }

            LaunchedEffect(roles) {
                animatedProgress.snapTo(0f)
                animatedProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                )
            }

            // Animated Donut Chart Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.cardHeight * 1.35f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(donutDiameter),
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

                        val activeRoles = roles.filter { it.percent > 0 }
                        val segmentGapAngle = if (activeRoles.size > 1) 3.5f else 0f
                        var startAngle = -90f

                        activeRoles.forEachIndexed { index, role ->
                            val rawSweep = (role.percent.toFloat() / 100f) * 360f
                            val sweep = ((rawSweep - segmentGapAngle) * animatedProgress.value).coerceAtLeast(0f)
                            val color = roleColors[index % roleColors.size]

                            if (sweep > 0f) {
                                drawArc(
                                    color = color,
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
                            Text(
                                text = total.toString(),
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = "USERS",
                                fontSize = tokens.label,
                                fontWeight = FontWeight.Medium,
                                color = mutedText
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(gap * 1.5f))

            // Roles Breakdown Legend List
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.8f)) {
                roles.forEachIndexed { index, role ->
                    val color = roleColors[index % roleColors.size]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(gap * 0.8f)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(Modifier.width(gap * 0.8f))
                            Text(
                                text = role.name.replaceFirstChar { it.uppercase() },
                                fontSize = tokens.bodySmall,
                                color = title_color
                            )
                        }
                        Text(
                            text = "${role.count} (${role.percent}%)",
                            fontSize = tokens.bodySmall,
                            color = mutedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopAttackTypesWidget(
    data: TopAttackTypesData?,
    selectedPeriod: String,
    onPeriodChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(gap * 1.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Top Attack Types",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(gap * 0.4f))
                    Icon(Icons.Default.Info, null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.8f))
                }

                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        contentPadding = PaddingValues(horizontal = gap, vertical = 0.dp),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        modifier = Modifier.height(tokens.buttonHeight * 0.75f)
                    ) {
                        val displayPeriod = when (selectedPeriod) {
                            "this_month" -> "This Month"
                            "last_month" -> "Last Month"
                            else -> "This Year"
                        }
                        Text(displayPeriod, fontSize = tokens.caption, color = title_color)
                        Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(tokens.iconSize), tint = mutedText)
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(whiteBg)
                    ) {
                        listOf("this_month" to "This Month", "last_month" to "Last Month", "this_year" to "This Year").forEach { (id, label) ->
                            DropdownMenuItem(
                                text = { Text(label, fontSize = tokens.bodySmall, color = title_color) },
                                onClick = {
                                    onPeriodChanged(id)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(gap * 1.4f))

            val items = data?.items ?: emptyList()
            items.forEach { item ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.label, fontSize = tokens.bodySmall, color = title_color)
                        Text("${item.count} (${item.percent}%)", fontSize = tokens.caption, color = mutedText)
                    }
                    Spacer(Modifier.height(gap * 0.5f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(gap * 0.6f)
                            .clip(CircleShape)
                            .background(light_grey)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = (item.percent.toFloat() / 100f).coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(chartIndigo)
                        )
                    }
                }
                Spacer(Modifier.height(gap))
            }
        }
    }
}

@Composable
fun RecentAlertsWidget(
    alerts: List<SecurityAlertItemDto>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(gap * 1.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Security Alerts", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                    Spacer(Modifier.width(gap * 0.4f))
                    Icon(Icons.Default.Info, null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.8f))
                }
                Text("View all", fontSize = tokens.caption, color = Primary, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(gap * 1.2f))

            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(grey_border)
                    .padding(horizontal = gap, vertical = gap * 0.6f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ALERT", fontSize = tokens.label, color = mutedText, modifier = Modifier.weight(1.4f))
                Text("SEVERITY", fontSize = tokens.label, color = mutedText, modifier = Modifier.weight(0.9f))
                Text("LOCATION", fontSize = tokens.label, color = mutedText, modifier = Modifier.weight(1.1f))
                Text("STATUS", fontSize = tokens.label, color = mutedText, modifier = Modifier.weight(0.8f))
            }

            HorizontalDivider(color = sectionBorder, thickness = 1.dp)

            if (alerts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No recent alerts", fontSize = tokens.bodySmall, color = mutedText)
                }
            } else {
                alerts.forEach { alert ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = gap, vertical = gap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.4f)) {
                            Text(alert.alertId, fontSize = tokens.label, color = mutedText)
                            Text(alert.type, fontSize = tokens.bodySmall, color = title_color, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        // Severity Tag
                        val (_, sevText) = when (alert.severity.lowercase()) {
                            "high" -> redBg to redText
                            "medium" -> yellowBg to yellowText
                            else -> greenBg to greentext
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.9f)
                                .wrapContentWidth(Alignment.Start)
                        ) {
                            Text(
                                text = alert.severity.replaceFirstChar { it.uppercase() },
                                fontSize = tokens.label,
                                color = sevText,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Location
                        Row(
                            modifier = Modifier.weight(1.1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.7f))
                            Spacer(Modifier.width(gap * 0.3f))
                            Text(alert.location, fontSize = tokens.caption, color = title_color, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        // Status Tag
                        val (stBg, stText) = when (alert.status.lowercase()) {
                            "open" -> redBg to redText
                            "investigating" -> orangeBg to orangeText
                            else -> greenBg to greentext
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.8f)
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                .background(stBg)
                                .padding(horizontal = gap * 0.6f, vertical = gap * 0.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alert.status.replaceFirstChar { it.uppercase() },
                                fontSize = tokens.label,
                                color = stText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    HorizontalDivider(color = grey_border, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun ActiveSessionsWidget(
    sessions: List<ActiveSessionItemDto>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Surface(
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        border = BorderStroke(1.dp, sectionBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(gap * 1.5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Active Sessions", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                Spacer(Modifier.width(gap * 0.4f))
                Icon(Icons.Default.Info, null, tint = mutedText, modifier = Modifier.size(tokens.iconSize * 0.8f))
            }

            Spacer(Modifier.height(gap * 1.2f))

            if (sessions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No active sessions", fontSize = tokens.bodySmall, color = mutedText)
                }
            } else {
                sessions.forEach { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = gap * 0.8f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.name, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = title_color)
                            Text(
                                text = "${session.role.replaceFirstChar { it.uppercase() }} • ${session.ipAddress}",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                .background(greenBg)
                                .padding(horizontal = gap * 0.8f, vertical = gap * 0.3f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(gap * 0.6f)
                                    .clip(CircleShape)
                                    .background(greentext)
                            )
                            Spacer(Modifier.width(gap * 0.4f))
                            Text("Active", fontSize = tokens.label, color = greentext, fontWeight = FontWeight.Medium)
                        }
                    }
                    HorizontalDivider(color = grey_border, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun LegendIndicator(label: String, color: Color) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(gap * 0.8f)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(gap * 0.5f))
        Text(label, fontSize = tokens.caption, color = mutedText)
    }
}