@file:Suppress("SpellCheckingInspection")

package com.cuso.tailor.view.home.it.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.it.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.viewmodel.ItViewModel

@Composable
fun ItDashboardScreen(
    onNavigateToRoute: (String) -> Unit = {},
    viewModel: ItViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val dashboardData by viewModel.dashboardData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Primary_background
    ) { paddingValues ->
        if (isLoading && dashboardData == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        } else if (errorMessage != null && dashboardData == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = errorMessage ?: "Failed to load dashboard",
                        fontSize = tokens.bodySmall,
                        color = redText
                    )
                    Spacer(Modifier.height(gap))
                    Button(
                        onClick = { viewModel.fetchDashboard() },
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        modifier = Modifier.height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = "Retry",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg
                        )
                    }
                }
            }
        } else {
            val data = dashboardData ?: ItDashboardData()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = tokens.screenPadding, vertical = gap * 1.2f),
                verticalArrangement = Arrangement.spacedBy(gap * 1.3f)
            ) {
                // Header: Title & Last Updated Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "IT Dashboard",
                            fontSize = tokens.h1,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                    }

                    Spacer(Modifier.width(gap * 0.7f))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius))
                            .background(greenBg)
                            .padding(horizontal = gap * 0.85f, vertical = gap * 0.35f),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(gap * 0.5f)
                                    .clip(CircleShape)
                                    .background(greentext)
                            )
                            Spacer(Modifier.width(gap * 0.45f))
                            Text(
                                text = "Last updated: ${viewModel.formatTimeAgo(data.lastUpdated)}",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = greentext
                            )
                        }
                    }
                }

                // Adaptive Metric Cards Grid (2 columns on mobile, 3 columns on tablet)
                val kpis = data.kpis
                val kpiItems = listOf(
                    ItKpiUiModel(
                        title = "SYSTEMS",
                        value = kpis?.systems?.displayValue() ?: "N/A",
                        subText = kpis?.systems?.sub ?: "Operational",
                        dotColor = greentext,
                        valueColor = title_color
                    ),
                    ItKpiUiModel(
                        title = "DEVICES",
                        value = kpis?.devices?.displayValue() ?: "0",
                        subText = kpis?.devices?.sub ?: "0 offline",
                        dotColor = orangeText,
                        valueColor = title_color
                    ),
                    ItKpiUiModel(
                        title = "APPLICATIONS",
                        value = kpis?.applications?.displayValue() ?: "0",
                        subText = kpis?.applications?.sub ?: "Integrations",
                        dotColor = greentext,
                        valueColor = title_color
                    ),
                    ItKpiUiModel(
                        title = "NETWORK UPTIME",
                        value = kpis?.network?.displayValue() ?: "Not monitored",
                        subText = kpis?.network?.sub ?: "Telemetry",
                        dotColor = orangeText,
                        valueColor = title_color
                    ),
                    ItKpiUiModel(
                        title = "CRITICAL ALERTS",
                        value = kpis?.alerts?.displayValue() ?: "0",
                        subText = kpis?.alerts?.sub?.take(18) ?: "Action required",
                        dotColor = redText,
                        valueColor = redText
                    ),
                    ItKpiUiModel(
                        title = "OPEN TICKETS",
                        value = kpis?.tickets?.displayValue() ?: "0",
                        subText = kpis?.tickets?.sub ?: "0 SLA breached",
                        dotColor = greentext,
                        valueColor = title_color
                    )
                )

                AdaptiveGrid(
                    itemsList = kpiItems,
                    columns = if (tokens.isTablet) 3 else 2,
                    horizontalSpacing = gap * 0.85f,
                    verticalSpacing = gap * 0.85f
                ) { kpi ->
                    ItMetricCard(
                        title = kpi.title,
                        value = kpi.value,
                        subText = kpi.subText,
                        dotColor = kpi.dotColor,
                        valueColor = kpi.valueColor,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Overall IT Health Banner
                val health = data.overallHealth
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
                    ) {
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
                                    text = "Overall IT Health",
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                Spacer(Modifier.width(gap * 0.7f))
                                StatusBadge(
                                    text = "${health?.percent ?: 0}% Healthy",
                                    bgColor = greenBg,
                                    textColor = greentext,
                                    cornerRadius = tokens.cardCornerRadius * 0.4f
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onNavigateToRoute("it_device_management") }
                            ) {
                                Text(
                                    text = "View Monitoring",
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Primary
                                )
                                Spacer(Modifier.width(gap * 0.25f))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(tokens.iconSize * 0.8f)
                                )
                            }
                        }

                        Text(
                            text = "Total Monitored: ${health?.total ?: 0}  •  Healthy: ${health?.healthy ?: 0}  •  Warning: ${health?.warning ?: 0}  •  Critical: ${health?.critical ?: 0}",
                            fontSize = tokens.caption,
                            color = mutedText
                        )
                    }
                }

                // Section Header: SYSTEM MODULES
                Text(
                    text = "SYSTEM MODULES",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary
                )

                // Core Health & Module Overview Cards (1 column on mobile, 2 columns on tablet)
                val allModules = remember(data.coreHealth, data.moduleOverviews) {
                    val core = data.coreHealth.map { module ->
                        ItModuleCardUiModel(
                            title = module.title,
                            badge = module.badge,
                            healthPercent = module.healthPercent,
                            stats = module.stats.map { it.label to it.isWarn },
                            buttonText = "View Details →",
                            icon = resolveModuleIcon(module.icon),
                            route = resolveItRoute(module.link, module.title, module.icon)
                        )
                    }
                    val overviews = data.moduleOverviews.map { module ->
                        ItModuleCardUiModel(
                            title = module.title,
                            badge = module.subtitle,
                            healthPercent = null,
                            stats = module.details.map { it.text to false },
                            buttonText = module.btnText,
                            icon = resolveModuleIcon(module.icon),
                            route = resolveItRoute(module.link, module.title, module.icon)
                        )
                    }
                    core + overviews
                }

                AdaptiveGrid(
                    itemsList = allModules,
                    columns = if (tokens.isTablet) 2 else 1,
                    horizontalSpacing = gap,
                    verticalSpacing = gap
                ) { module ->
                    ItSystemModuleCard(
                        title = module.title,
                        badge = module.badge,
                        healthPercent = module.healthPercent,
                        stats = module.stats,
                        buttonText = module.buttonText,
                        icon = module.icon,
                        modifier = Modifier.fillMaxSize(),
                        onButtonClick = { onNavigateToRoute(module.route) }
                    )
                }

                // Integration Issues + IT Health Trend (Paired on tablet when issues exist, stacked on mobile)
                val trendCard: @Composable () -> Unit = {
                    ItHealthTrendCard(
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (data.integrationIssues.isNotEmpty()) {
                    val issuesCard: @Composable () -> Unit = {
                        IntegrationIssuesCard(
                            data = data,
                            onReviewClick = { onNavigateToRoute("it_integrations") },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AdaptiveTwoColumnRow(
                        isTwoColumn = tokens.isTablet,
                        spacing = gap,
                        first = issuesCard,
                        second = trendCard
                    )
                } else {
                    trendCard()
                }

                // Support & Triage + Recent IT Activity (Paired on tablet, stacked on mobile)
                AdaptiveTwoColumnRow(
                    isTwoColumn = tokens.isTablet,
                    spacing = gap,
                    first = {
                        SupportTriageCard(
                            data = data,
                            onViewAllClick = { onNavigateToRoute("it_service_desk") },
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    second = {
                        RecentItActivityCard(
                            data = data,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )

                Spacer(Modifier.height(gap))
            }
        }
    }
}

// =========================================================================
// ADAPTIVE LAYOUT HELPERS
// =========================================================================

@Composable
private fun <T> AdaptiveGrid(
    itemsList: List<T>,
    columns: Int,
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    val safeColumns = columns.coerceAtLeast(1)
    val rows = itemsList.chunked(safeColumns)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                rowItems.forEach { item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        itemContent(item)
                    }
                }
                repeat(safeColumns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AdaptiveTwoColumnRow(
    isTwoColumn: Boolean,
    spacing: Dp,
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

// =========================================================================
// INTERNAL UI MODELS
// =========================================================================

private data class ItKpiUiModel(
    val title: String,
    val value: String,
    val subText: String,
    val dotColor: Color,
    val valueColor: Color
)

private data class ItModuleCardUiModel(
    val title: String,
    val badge: String,
    val healthPercent: String?,
    val stats: List<Pair<String, Boolean>>,
    val buttonText: String,
    val icon: ImageVector,
    val route: String
)

// =========================================================================
// SECTION CARDS
// =========================================================================

@Composable
private fun IntegrationIssuesCard(
    data: ItDashboardData,
    onReviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap * 0.9f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Integration Issues",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    Text(
                        text = "Requires technical review and resolution.",
                        fontSize = tokens.caption,
                        color = mutedText
                    )
                }

                Spacer(Modifier.width(gap * 0.5f))

                StatusBadge(
                    text = "${data.integrationIssueCount} Issues",
                    bgColor = orangeBg,
                    textColor = orangeText,
                    cornerRadius = tokens.cardCornerRadius
                )
            }

            data.integrationIssues.forEach { issue ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                    color = cardBgLight,
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(gap * 0.9f),
                        verticalArrangement = Arrangement.spacedBy(gap * 0.35f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = issue.name,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(gap * 0.5f))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                    .background(orangeBg)
                                    .padding(horizontal = gap * 0.55f, vertical = gap * 0.2f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(gap * 0.45f)
                                            .clip(CircleShape)
                                            .background(orangeText)
                                    )
                                    Spacer(Modifier.width(gap * 0.35f))
                                    Text(
                                        text = "Warning",
                                        fontSize = tokens.label,
                                        fontWeight = FontWeight.Medium,
                                        color = orangeText
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${issue.reason} • ${issue.sub}",
                            fontSize = tokens.caption,
                            color = mutedText
                        )

                        Spacer(Modifier.height(gap * 0.3f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onReviewClick() },
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Review",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                            Spacer(Modifier.width(gap * 0.25f))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(tokens.iconSize * 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItHealthTrendCard(
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val trendCategories = listOf(
        Triple("Network", "99.8%", greentext),
        Triple("Servers", "98.2%", orangeText),
        Triple("Applications", "99.5%", greentext),
        Triple("Database", "99.9%", greentext)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap * 0.9f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IT Health Trend (7 Days)",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                    Text(
                        text = "Past 7 days performance",
                        fontSize = tokens.caption,
                        color = mutedText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(gap * 0.5f)
                            .clip(CircleShape)
                            .background(greentext)
                    )
                    Spacer(Modifier.width(gap * 0.35f))
                    Text(
                        text = "Healthy",
                        fontSize = tokens.caption,
                        color = greentext,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Adaptive Category Health Indicators Grid
            AdaptiveGrid(
                itemsList = trendCategories,
                columns = 2,
                horizontalSpacing = gap * 0.7f,
                verticalSpacing = gap * 0.7f
            ) { (category, percentage, color) ->
                TrendBadgePill(
                    category = category,
                    percentage = percentage,
                    color = color,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(gap * 0.4f))

            ItSevenDayTrendChart(
                points = listOf(96, 97, 96, 98, 97, 98, 97),
                days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            )
        }
    }
}

@Composable
private fun SupportTriageCard(
    data: ItDashboardData,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap * 0.85f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Support & Triage",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = "View All Tickets",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Primary,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }

            data.supportTriage.forEach { ticket ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                    color = cardBgLight,
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(gap * 0.9f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = gap * 0.6f)
                        ) {
                            Text(
                                text = "${ticket.id} — ${ticket.title}",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(gap * 0.2f))
                            Text(
                                text = "${ticket.sub} • ${ticket.location}",
                                fontSize = tokens.caption,
                                color = mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        StatusBadge(
                            text = ticket.time,
                            bgColor = greenBg,
                            textColor = greentext,
                            cornerRadius = tokens.cardCornerRadius * 0.4f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentItActivityCard(
    data: ItDashboardData,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Text(
                text = "Recent IT Activity",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )

            data.recentActivity.forEach { act ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = gap * 0.6f),
                        verticalAlignment = Alignment.Top
                    ) {
                        val dotColor = when (act.type.lowercase()) {
                            "error" -> redText
                            "success" -> greentext
                            "warn" -> orangeText
                            else -> Primary
                        }
                        Box(
                            modifier = Modifier
                                .padding(top = gap * 0.45f)
                                .size(gap * 0.55f)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(Modifier.width(gap * 0.8f))
                        Column {
                            Text(
                                text = act.title,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = title_color
                            )
                            Spacer(Modifier.height(gap * 0.2f))
                            Text(
                                text = "${act.location} • ${act.subtitle}",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }
                    }

                    Text(
                        text = act.time,
                        fontSize = tokens.caption,
                        color = mutedText
                    )
                }
            }
        }
    }
}

// =========================================================================
// REUSABLE SUB-COMPONENTS
// =========================================================================

@Composable
private fun ItMetricCard(
    title: String,
    value: String,
    subText: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = title_color
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(gap),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = tokens.label,
                color = mutedText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(gap * 0.35f))
            Text(
                text = value,
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(gap * 0.35f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(gap * 0.45f)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(Modifier.width(gap * 0.45f))
                Text(
                    text = subText,
                    fontSize = tokens.label,
                    color = mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ItSystemModuleCard(
    title: String,
    badge: String,
    healthPercent: String?,
    stats: List<Pair<String, Boolean>>,
    buttonText: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onButtonClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap * 0.8f)
        ) {
            // Header Row: Icon + Title + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = gap * 0.5f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(tokens.iconSize * 2f)
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .background(cardBgLight)
                            .border(1.dp, BorderGray, RoundedCornerShape(tokens.cardCornerRadius * 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }
                    Spacer(Modifier.width(gap * 0.8f))
                    Text(
                        text = title,
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                StatusBadge(
                    text = badge,
                    bgColor = greenBg,
                    textColor = greentext,
                    cornerRadius = tokens.cardCornerRadius
                )
            }

            // Health Status Headline
            if (!healthPercent.isNullOrBlank()) {
                Text(
                    text = healthPercent,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
            }

            // Details/Stats row items
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.45f)) {
                stats.forEach { (label, isWarn) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(gap * 0.45f)
                                .clip(CircleShape)
                                .background(if (isWarn) orangeText else greentext)
                        )
                        Spacer(Modifier.width(gap * 0.5f))
                        Text(
                            text = label,
                            fontSize = tokens.caption,
                            color = if (isWarn) orangeText else mutedText
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f, fill = true))

            // Primary Action Button
            Button(
                onClick = onButtonClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.buttonHeight),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text(
                    text = buttonText,
                    fontSize = tokens.bodySmall,
                    color = whiteBg,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun TrendBadgePill(
    category: String,
    percentage: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
        color = cardBgLight,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = gap * 0.85f, vertical = gap * 0.65f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category,
                fontSize = tokens.caption,
                color = title_color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(gap * 0.4f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(gap * 0.45f)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(Modifier.width(gap * 0.35f))
                Text(
                    text = percentage,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }
        }
    }
}

// Custom Canvas Line Chart for 7-Day Performance Trend
@Composable
private fun ItSevenDayTrendChart(
    points: List<Int>,
    days: List<String>
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    if (points.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(tokens.cardHeight * 1.3f)
                .padding(horizontal = gap * 0.85f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val spacing = if (points.size > 1) width / (points.size - 1) else width / 2f

                val minVal = 94f
                val maxVal = 100f

                val path = Path()
                val coordinates = points.mapIndexed { idx, value ->
                    val x = if (points.size > 1) idx * spacing else width / 2f
                    val normalizedY = (value - minVal) / (maxVal - minVal)
                    val y = height - (normalizedY * height * 0.8f) - (height * 0.1f)
                    Offset(x, y)
                }

                // Draw smooth curved connecting path
                if (coordinates.isNotEmpty()) {
                    path.moveTo(coordinates.first().x, coordinates.first().y)
                    for (i in 0 until coordinates.size - 1) {
                        val p1 = coordinates[i]
                        val p2 = coordinates[i + 1]
                        val controlX = (p1.x + p2.x) / 2f
                        path.cubicTo(
                            controlX, p1.y,
                            controlX, p2.y,
                            p2.x, p2.y
                        )
                    }
                }

                if (coordinates.size > 1) {
                    drawPath(
                        path = path,
                        color = chartEmerald,
                        style = Stroke(
                            width = (gap * 0.25f).toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                val pointRadiusPx = (gap * 0.35f).toPx()
                val pointStrokePx = (gap * 0.18f).toPx()

                // Draw point circles
                coordinates.forEach { offset ->
                    drawCircle(
                        color = whiteBg,
                        radius = pointRadiusPx,
                        center = offset
                    )
                    drawCircle(
                        color = chartEmerald,
                        radius = pointRadiusPx,
                        center = offset,
                        style = Stroke(width = pointStrokePx)
                    )
                }
            }
        }

        // X-Axis Day Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = gap * 0.85f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { day ->
                Text(
                    text = day,
                    fontSize = tokens.label,
                    color = mutedText
                )
            }
        }
    }
}

// Route Resolver for Dynamic IT Module Cards
private fun resolveItRoute(
    rawLink: String?,
    title: String = "",
    iconName: String = ""
): String {
    val link = rawLink?.trim()?.lowercase().orEmpty()
    val titleLower = title.trim().lowercase()
    val iconLower = iconName.trim().lowercase()

    return when {
        link in setOf(
            "it_device_management",
            "it_integrations",
            "it_backup_recovery",
            "it_pos_billing",
            "it_asset_management",
            "it_service_desk"
        ) -> link
        link == "it_monitoring" || link.contains("device") || link.contains("monitor") -> "it_device_management"
        link == "it_tickets" || link.contains("ticket") || link.contains("service-desk") || link.contains("service_desk") -> "it_service_desk"
        link.contains("integrat") -> "it_integrations"
        link.contains("backup") || link.contains("recovery") -> "it_backup_recovery"
        link.contains("pos") || link.contains("billing") -> "it_pos_billing"
        link.contains("asset") -> "it_asset_management"
        titleLower.contains("backup") || titleLower.contains("recovery") || iconLower == "database" -> "it_backup_recovery"
        titleLower.contains("pos") || titleLower.contains("billing") || iconLower == "creditcard" -> "it_pos_billing"
        titleLower.contains("asset") || iconLower == "laptop" -> "it_asset_management"
        titleLower.contains("integrat") || iconLower in setOf("layouttemplate", "integrations", "linkicon") -> "it_integrations"
        titleLower.contains("ticket") || titleLower.contains("support") || titleLower.contains("service desk") -> "it_service_desk"
        else -> "it_device_management"
    }
}

// Module Icon Resolver
private fun resolveModuleIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "server" -> Icons.Outlined.Dns
        "smartphone", "devices" -> Icons.Outlined.Smartphone
        "network" -> Icons.Outlined.Hub
        "layouttemplate", "integrations", "linkicon" -> Icons.Outlined.IntegrationInstructions
        "database" -> Icons.Outlined.Storage
        "creditcard" -> Icons.Outlined.CreditCard
        "laptop" -> Icons.Outlined.Laptop
        else -> Icons.Outlined.Settings
    }
}