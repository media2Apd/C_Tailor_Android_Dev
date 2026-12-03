@file:Suppress("AssignedValueIsNeverRead")

package com.cuso.tailor.view.home.legal.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.legal.*
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.DataCardProgressBar
import com.cuso.tailor.view.composable.LegalDashboardSkeleton
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.view.home.pdfgenerator.LegalDashboardExporter
import com.cuso.tailor.viewmodel.LegalViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cuso.tailor.view.composable.TitleBar

// Describes one selectable export format shown in the dialog
private data class ExportOption(
    val key: String,
    val badge: String,
    val label: String,
    val title: String,
    val description: String,
    val bg: Color,
    val fg: Color
)

@Composable
fun ExportFormatDialog(
    onDismiss: () -> Unit,
    onSelectFormat: (String) -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    // Currently highlighted format (null until the user picks one)
    var selectedKey by remember { mutableStateOf<String?>(null) }

    // Entrance animation: dialog pops in with a soft spring
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val entranceScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.85f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "exportDialogScale"
    )

    val options = remember {
        listOf(
            ExportOption(
                key = "excel",
                badge = "XLS",
                label = "Excel",
                title = "Excel Spreadsheet (.csv)",
                description = "Opens directly in Microsoft Excel and Sheets",
                bg = greenBg,
                fg = greentext
            ),
            ExportOption(
                key = "pdf",
                badge = "PDF",
                label = "PDF",
                title = "PDF Document (.pdf)",
                description = "Formatted for printing and PDF viewers",
                bg = redBg,
                fg = redText
            ),
            ExportOption(
                key = "txt",
                badge = "TXT",
                label = "Text",
                title = "Notepad Text Document (.txt)",
                description = "Plain text table with all summary metrics",
                bg = cyanBg,
                fg = chartBlue
            )
        )
    }
    val selectedOption = options.firstOrNull { it.key == selectedKey }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = entranceScale
                    scaleY = entranceScale
                    alpha = if (visible) 1f else 0f
                },
            shape = RoundedCornerShape(tokens.cardCornerRadius * 1.2f),
            color = whiteBg,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = tokens.screenPadding,
                    vertical = tokens.screenPadding
                ),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                // Header: icon, title, subtitle and close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap * 0.85f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(tokens.iconSize * 2.1f)
                            .clip(CircleShape)
                            .background(primary_light),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Export Data",
                            fontSize = tokens.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Pick a format to download or share",
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                    }
                }

                // Format cards
                options.forEach { option ->
                    ExportOptionCard(
                        option = option,
                        isSelected = option.key == selectedKey,
                        onClick = { selectedKey = option.key }
                    )
                }

                Spacer(modifier = Modifier.height(gap * 0.2f))

                // Action buttons: Export stays disabled until a format is picked
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                        border = BorderStroke(1.dp, dividerColor),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }

                    Button(
                        onClick = { selectedKey?.let(onSelectFormat) },
                        enabled = selectedKey != null,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary,
                            disabledContainerColor = cardBgLight
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = selectedOption?.let { "Export as ${it.label}" } ?: "Select a format",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (selectedKey != null) whiteBg else mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportOptionCard(
    option: ExportOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)

    // Animated border color: transparent-ish when idle, format color when selected
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) option.fg else dividerColor,
        label = "exportCardBorder"
    )
    // Animated background tint: soft format color when selected
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) option.bg.copy(alpha = 0.55f) else cardBgLight,
        label = "exportCardBg"
    )
    // Small "press in" pop when the card becomes selected
    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "exportCardScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(shape)
            .background(containerColor)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable { onClick() }
            .padding(gap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(gap * 0.85f)
    ) {
        // Format badge (XLS / PDF / TXT)
        Box(
            modifier = Modifier
                .size(tokens.iconSize * 1.9f)
                .background(
                    color = if (isSelected) whiteBg else option.bg,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option.badge,
                fontSize = tokens.caption,
                fontWeight = FontWeight.SemiBold,
                color = option.fg
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.title,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = option.description,
                fontSize = tokens.label,
                color = mutedText
            )
        }

        // Selection indicator: filled check when selected, empty ring when idle
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = option.fg,
                modifier = Modifier.size(tokens.iconSize)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(tokens.iconSize * 0.85f)
                    .border(1.5.dp, mutedText.copy(alpha = 0.6f), CircleShape)
            )
        }
    }
}

@Composable
fun LegalDashboardScreen(
    viewModel: LegalViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val context = LocalContext.current
    val dashboardData by viewModel.dashboardData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()

    var showExportDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Primary_background,
        topBar = {
            TitleBar(
                title = "Legal Dashboard"
            )
        }
    ) { innerPadding ->
        // Display skeleton while data is fetching or before initial response arrives
        if (isLoading || dashboardData == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LegalDashboardSkeleton()
            }
            return@Scaffold
        }

        // Export dialog trigger
        if (showExportDialog) {
            ExportFormatDialog(
                onDismiss = { showExportDialog = false },
                onSelectFormat = { format ->
                    showExportDialog = false
                    dashboardData?.let { data ->
                        when (format) {
                            "excel" -> LegalDashboardExporter.exportToExcel(context, data)
                            "pdf" -> LegalDashboardExporter.exportToPdf(context, data)
                            "txt" -> LegalDashboardExporter.exportToText(context, data)
                        }
                    }
                }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Primary_background),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
        // 1. Dashboard Header Section
        item {
            ExecutiveHeader(onExportClick = { showExportDialog = true })
        }

        // 2. Metrics Snapshot (Horizontal swipeable on mobile, adaptive grid on tablet)
        item {
            MetricsSnapshotSection(kpis = dashboardData?.kpis)
        }

        // 3 & 4. Compliance Trend + Legal Health Status (Paired on tablet, stacked on mobile)
        item {
            AdaptiveTwoColumnRow(
                isTwoColumn = tokens.isTablet,
                spacing = gap,
                first = {
                    ComplianceTrendCard(
                        trendList = dashboardData?.trend.orEmpty(),
                        selectedYear = selectedYear,
                        onYearSelected = { year ->
                            viewModel.fetchDashboardSummary(year)
                        },
                        modifier = Modifier.fillMaxHeight()
                    )
                },
                second = {
                    LegalHealthStatusCard(
                        healthList = dashboardData?.health.orEmpty(),
                        modifier = Modifier.fillMaxHeight()
                    )
                }
            )
        }

        // 5 & 6. Risk Distribution Donut + Legal Categories Breakdown (Paired on tablet, stacked on mobile)
        item {
            AdaptiveTwoColumnRow(
                isTwoColumn = tokens.isTablet,
                spacing = gap,
                first = {
                    RiskDistributionCard(
                        riskDist = dashboardData?.riskDistribution,
                        modifier = Modifier.fillMaxHeight()
                    )
                },
                second = {
                    LegalCategoriesCard(
                        categories = dashboardData?.categories.orEmpty(),
                        total = dashboardData?.riskDistribution?.total ?: 0,
                        modifier = Modifier.fillMaxHeight()
                    )
                }
            )
        }

        // 7. Critical Legal Items Table
        item {
            CriticalLegalItemsCard(items = dashboardData?.upcoming.orEmpty())
        }

            // 8. Approval Queue Table
            item {
                ApprovalQueueCard(approvals = dashboardData?.approvals.orEmpty())
            }
        }
    }
}

// =============================================================================
// Adaptive Layout Helpers
// =============================================================================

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

// =============================================================================
// Header Section
// =============================================================================

@Composable
private fun ExecutiveHeader(onExportClick: () -> Unit) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
            color = whiteBg
        ) {
            Row(
                modifier = Modifier
                    .clickable { onExportClick() }
                    .padding(horizontal = gap * 0.75f, vertical = gap * 0.45f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FileDownload,
                    contentDescription = "Export",
                    tint = TextPrimary,
                    modifier = Modifier.size(tokens.iconSize * 0.85f)
                )
                Text(
                    text = "Export",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }
        }
    }
}

// =============================================================================
// Metrics Snapshot Section (Horizontal Swipe on Mobile, Adaptive Grid on Tablet)
// =============================================================================

private data class LegalMetricCardUiModel(
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val title: String,
    val value: String,
    val change: Double,
    val lineColor: Color
)

@Composable
private fun MetricsSnapshotSection(kpis: LegalKpis?) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    val metricItems = listOf(
        LegalMetricCardUiModel(
            icon = Icons.Outlined.Description,
            iconBg = cyanBg,
            iconTint = chartBlue,
            title = "Total Records",
            value = formatInteger(kpis?.totalRecords?.value ?: 0.0),
            change = kpis?.totalRecords?.change ?: 0.0,
            lineColor = chartBlue
        ),
        LegalMetricCardUiModel(
            icon = Icons.Outlined.WarningAmber,
            iconBg = redBg,
            iconTint = redText,
            title = "Critical Risks",
            value = formatInteger(kpis?.criticalRisks?.value ?: 0.0),
            change = kpis?.criticalRisks?.change ?: 0.0,
            lineColor = redText
        ),
        LegalMetricCardUiModel(
            icon = Icons.Outlined.Description,
            iconBg = yellowBg,
            iconTint = orangeText,
            title = "Expiring Contracts",
            value = formatInteger(kpis?.expiringContracts?.value ?: 0.0),
            change = kpis?.expiringContracts?.change ?: 0.0,
            lineColor = chartAmber
        ),
        LegalMetricCardUiModel(
            icon = Icons.Outlined.WarningAmber,
            iconBg = redBg,
            iconTint = redText,
            title = "Overdue Actions",
            value = formatInteger(kpis?.overdueActions?.value ?: 0.0),
            change = kpis?.overdueActions?.change ?: 0.0,
            lineColor = redText
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "METRICS SNAPSHOT",
                fontSize = tokens.caption,
                fontWeight = FontWeight.SemiBold,
                color = mutedText
            )
            if (!tokens.isTablet) {
                Text(
                    text = "Swipe for more →",
                    fontSize = tokens.caption,
                    color = mutedText
                )
            }
        }

        if (tokens.isTablet) {
            val cols = if (tokens.gridColumns >= 4) 4 else 2
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.8f)) {
                metricItems.chunked(cols).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(gap * 0.8f)
                    ) {
                        rowItems.forEach { card ->
                            MetricCardItem(
                                icon = card.icon,
                                iconBg = card.iconBg,
                                iconTint = card.iconTint,
                                title = card.title,
                                value = card.value,
                                change = card.change,
                                lineColor = card.lineColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(gap * 0.8f),
                contentPadding = PaddingValues(end = tokens.screenPadding * 0.5f)
            ) {
                items(metricItems.size) { idx ->
                    val card = metricItems[idx]
                    MetricCardItem(
                        icon = card.icon,
                        iconBg = card.iconBg,
                        iconTint = card.iconTint,
                        title = card.title,
                        value = card.value,
                        change = card.change,
                        lineColor = card.lineColor,
                        modifier = Modifier.width(tokens.fieldHeight * 4.35f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCardItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    value: String,
    change: Double,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val isPositive = change >= 0

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier.padding(gap),
            verticalArrangement = Arrangement.spacedBy(gap * 0.7f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 1.9f)
                        .background(iconBg, RoundedCornerShape(tokens.cardCornerRadius * 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(tokens.iconSize * 0.9f)
                    )
                }
                Text(
                    text = title,
                    fontSize = tokens.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = value,
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)
            ) {
                Icon(
                    imageVector = if (isPositive) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = if (isPositive) greentext else redText,
                    modifier = Modifier.size(tokens.iconSize * 0.6f)
                )
                Text(
                    text = "${if (isPositive) "+" else ""}$change%",
                    fontSize = tokens.label,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isPositive) greentext else redText
                )
                Text(
                    text = "vs last mo",
                    fontSize = tokens.label,
                    color = mutedText
                )
            }

            // Wave line graphic
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.iconSize)
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.8f)
                    cubicTo(
                        size.width * 0.35f, size.height * 0.85f,
                        size.width * 0.65f, size.height * 0.1f,
                        size.width, size.height * 0.3f
                    )
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = (gap * 0.25f).toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

// =============================================================================
// Compliance & Risk Trend Chart Card (Dynamic Year Switching)
// =============================================================================

@Composable
private fun ComplianceTrendCard(
    trendList: List<LegalTrendItem>,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val lastYear = remember { currentYear - 1 }
    val selectedLabel = if (selectedYear == currentYear) "This Year" else "Last Year"

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier.padding(gap),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            // Header Row with Interactive Dropdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Compliance & Risk Trend",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Performance over current cycle",
                        fontSize = tokens.caption,
                        color = mutedText
                    )
                }

                // Year Selector Dropdown
                Box {
                    Surface(
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        color = cardBgLight,
                        modifier = Modifier.clickable { isDropdownExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = gap * 0.85f, vertical = gap * 0.45f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)
                        ) {
                            Text(selectedLabel, fontSize = tokens.caption, fontWeight = FontWeight.Medium, color = TextPrimary)
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select Year",
                                tint = TextSecondary,
                                modifier = Modifier.size(tokens.iconSize * 0.7f)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier.background(whiteBg)
                    ) {
                        DropdownMenuItem(
                            text = { Text("This Year ($currentYear)", fontSize = tokens.bodySmall, color = TextPrimary) },
                            onClick = {
                                isDropdownExpanded = false
                                onYearSelected(currentYear)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Last Year ($lastYear)", fontSize = tokens.bodySmall, color = TextPrimary) },
                            onClick = {
                                isDropdownExpanded = false
                                onYearSelected(lastYear)
                            }
                        )
                    }
                }
            }

            // Legend Row
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                    Box(modifier = Modifier.size(gap * 0.7f).background(purpleText, CircleShape))
                    Text("Compliance Status (%)", fontSize = tokens.caption, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                    Box(modifier = Modifier.size(gap * 0.7f).background(greentext, CircleShape))
                    Text("Open Risks", fontSize = tokens.caption, color = TextSecondary)
                }
            }

            // Trend Chart Area with Dynamic Graph & Y-Axis Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.cardHeight * 1.4f)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val totalPoints = trendList.size.coerceAtLeast(1)
                        val stepX = if (totalPoints > 1) w / (totalPoints - 1) else w / 2

                        // Dashed Grid Lines (100%, 75%, 50%, 25%, 0%)
                        val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        for (i in 0..4) {
                            val y = h * (i / 4f)
                            drawLine(
                                color = dividerColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dashedEffect
                            )
                        }

                        fun toCanvasY(percentage: Double): Float {
                            val clamped = percentage.coerceIn(0.0, 100.0).toFloat()
                            return h - (clamped / 100f * h)
                        }

                        val strokePx = (gap * 0.22f).toPx()
                        val outerRadiusPx = (gap * 0.4f).toPx()
                        val innerRadiusPx = (gap * 0.22f).toPx()

                        // Dynamic Compliance Points & Line
                        val compliancePoints = trendList.mapIndexedNotNull { index, item ->
                            item.compliance?.let { value ->
                                Offset(x = index * stepX, y = toCanvasY(value))
                            }
                        }

                        if (compliancePoints.isNotEmpty()) {
                            val compliancePath = Path().apply {
                                compliancePoints.forEachIndexed { idx, pt ->
                                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                }
                            }
                            drawPath(
                                path = compliancePath,
                                color = purpleText,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            compliancePoints.forEach { pt ->
                                drawCircle(color = whiteBg, radius = outerRadiusPx, center = pt)
                                drawCircle(color = purpleText, radius = innerRadiusPx, center = pt)
                            }
                        }

                        // Dynamic Open Risk Points & Line
                        val riskPoints = trendList.mapIndexedNotNull { index, item ->
                            item.openRisk?.let { value ->
                                Offset(x = index * stepX, y = toCanvasY(value))
                            }
                        }

                        if (riskPoints.isNotEmpty()) {
                            val riskPath = Path().apply {
                                riskPoints.forEachIndexed { idx, pt ->
                                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                }
                            }
                            drawPath(
                                path = riskPath,
                                color = greentext,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            riskPoints.forEach { pt ->
                                drawCircle(color = whiteBg, radius = outerRadiusPx, center = pt)
                                drawCircle(color = greentext, radius = innerRadiusPx, center = pt)
                            }
                        }
                    }
                }

                // Y-Axis Static Percentage Scale
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = gap * 0.7f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("100%", fontSize = tokens.label, color = mutedText)
                    Text("75%", fontSize = tokens.label, color = mutedText)
                    Text("50%", fontSize = tokens.label, color = mutedText)
                    Text("25%", fontSize = tokens.label, color = mutedText)
                    Text("0%", fontSize = tokens.label, color = mutedText)
                }
            }

            // Month Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = tokens.fieldHeight * 0.9f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                trendList.forEach { item ->
                    Text(
                        text = item.month.orEmpty(),
                        fontSize = tokens.caption,
                        color = mutedText
                    )
                }
            }
        }
    }
}

// =============================================================================
// Legal Health Status Progress Card
// =============================================================================

@Composable
private fun LegalHealthStatusCard(
    healthList: List<LegalHealthItem>,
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
            verticalArrangement = Arrangement.spacedBy(gap * 0.8f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Legal Health Status",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                StatusBadge(
                    text = "Overall Good",
                    bgColor = greenBg,
                    textColor = greentext,
                    cornerRadius = tokens.cardCornerRadius * 0.65f
                )
            }

            healthList.forEach { item ->
                val percent = item.percent ?: 0
                val barColor = when (item.status) {
                    "Healthy" -> greentext
                    "Review" -> chartBlue
                    "Attention" -> chartAmber
                    else -> redText
                }

                Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.label.orEmpty(),
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f)
                        ) {
                            Text("$percent%", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            HealthStatusTag(status = item.status.orEmpty())
                        }
                    }

                    DataCardProgressBar(
                        progress = (percent / 100f).coerceIn(0f, 1f),
                        progressColor = barColor,
                        trackColor = cardBgLight,
                        height = gap * 0.5f
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthStatusTag(status: String) {
    val tokens = LocalAppTokens.current
    val (bg, fg) = when (status) {
        "Healthy" -> Pair(greenBg, greentext)
        "Review" -> Pair(cyanBg, chartBlue)
        "Attention" -> Pair(yellowBg, orangeText)
        else -> Pair(redBg, redText)
    }

    StatusBadge(
        text = status,
        bgColor = bg,
        textColor = fg,
        cornerRadius = tokens.cardCornerRadius * 0.5f
    )
}

// =============================================================================
// Risk Distribution Donut Chart Card
// =============================================================================

@Composable
private fun RiskDistributionCard(
    riskDist: LegalRiskDistribution?,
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
            verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)
        ) {
            Text(
                text = "Risk Distribution",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            val donutDiameter = tokens.cardHeight * 1.25f
            val strokeWidthDp = tokens.extraPadding * 1.35f
            val items = riskDist?.items.orEmpty()
            val total = (riskDist?.total ?: items.sumOf { it.count ?: 0 }).coerceAtLeast(1).toFloat()
            val animatedProgress = remember { Animatable(0f) }

            LaunchedEffect(riskDist) {
                animatedProgress.snapTo(0f)
                animatedProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                )
            }

            // Centered Animated Donut Chart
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

                    val activeItems = items.filter { (it.count ?: 0) > 0 }
                    val segmentGapAngle = if (activeItems.size > 1) 3.5f else 0f
                    var startAngle = -90f

                    activeItems.forEach { item ->
                        val count = item.count ?: 0
                        val rawSweep = (count.toFloat() / total) * 360f
                        val sweep = ((rawSweep - segmentGapAngle) * animatedProgress.value).coerceAtLeast(0f)
                        val color = when (item.key) {
                            "healthy" -> greentext
                            "review" -> chartAmber
                            "highRisk" -> redText
                            "pending" -> chartBlue
                            else -> purpleText
                        }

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
                            text = "${riskDist?.total ?: 0}",
                            fontSize = tokens.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = "RECORDS",
                            fontSize = tokens.label,
                            fontWeight = FontWeight.Medium,
                            color = mutedText
                        )
                    }
                }
            }

            // Legend Rows
            Column(verticalArrangement = Arrangement.spacedBy(gap * 0.85f)) {
                riskDist?.items?.forEach { item ->
                    val dotColor = when (item.key) {
                        "healthy" -> greentext
                        "review" -> chartAmber
                        "highRisk" -> redText
                        "pending" -> chartBlue
                        else -> purpleText
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(modifier = Modifier.size(gap * 0.7f).background(dotColor, CircleShape))
                            Text(
                                text = item.label.orEmpty(),
                                fontSize = tokens.bodySmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.5f)) {
                            Text("${item.count ?: 0}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("(${item.percent ?: 0.0}%)", fontSize = tokens.caption, color = mutedText)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Legal Categories Breakdown Card
// =============================================================================

@Composable
private fun LegalCategoriesCard(
    categories: List<LegalCategoryItem>,
    total: Int,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Legal Categories",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                StatusBadge(
                    text = "By Records",
                    bgColor = cardBgLight,
                    textColor = TextSecondary,
                    cornerRadius = tokens.cardCornerRadius * 0.5f
                )
            }

            categories.forEach { cat ->
                val recordCount = cat.records ?: 0
                val safeTotal = if (total > 0) total else 1
                val percent = ((recordCount.toFloat() / safeTotal) * 100).toInt()

                Column(verticalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cat.label.orEmpty(),
                            fontSize = tokens.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(gap * 0.35f)) {
                            Text("$percent%", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("($recordCount)", fontSize = tokens.caption, color = mutedText)
                        }
                    }
                    DataCardProgressBar(
                        progress = (percent / 100f).coerceIn(0f, 1f),
                        progressColor = BluePrimary,
                        trackColor = cardBgLight,
                        height = gap * 0.5f
                    )
                }
            }
        }
    }
}

// =============================================================================
// Critical Legal Items (Adaptive Table)
// =============================================================================

@Composable
private fun CriticalLegalItemsCard(items: List<LegalUpcomingItem>) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(modifier = Modifier.padding(vertical = gap)) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Critical Legal Items", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Needs review & action", fontSize = tokens.caption, color = mutedText)
                }
                Text("View All →", fontSize = tokens.bodySmall, color = BluePrimary, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(gap * 0.85f))

            // Responsive table: fills full width on tablets and scrolls horizontally on mobile
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 17.5f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column(modifier = Modifier.width(tableWidth)) {
                        // Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBgLight)
                                .padding(horizontal = tokens.screenPadding, vertical = gap * 0.85f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("RECORD / ITEM", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(2.2f))
                            Text("OWNER", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("DUE DATE", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.1f))
                            Text("PRIORITY", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1f))
                            Text("STATUS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.4f))
                        }

                        HorizontalDivider(color = dividerColor, thickness = 1.dp)

                        // Data Rows
                        items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.screenPadding, vertical = gap * 0.85f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title ?: item.number.orEmpty(),
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(2.2f)
                                        .padding(end = gap * 0.5f)
                                )
                                Text(
                                    text = item.owner ?: "—",
                                    fontSize = tokens.caption,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .padding(end = gap * 0.5f)
                                )
                                Text(
                                    text = formatDate(item.date),
                                    fontSize = tokens.caption,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.weight(1.1f)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    PriorityBadge(priority = item.riskLevel ?: "Medium")
                                }
                                Box(modifier = Modifier.weight(1.4f)) {
                                    StatusBadgePill(status = item.eventType ?: item.status ?: "In Progress")
                                }
                            }
                            HorizontalDivider(color = cardBgLight, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Approval Queue (Adaptive Table)
// =============================================================================

@Composable
private fun ApprovalQueueCard(approvals: List<LegalApprovalItem>) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg
    ) {
        Column(modifier = Modifier.padding(vertical = gap)) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = gap),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Approval Queue", fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("${approvals.size} pending decision items", fontSize = tokens.caption, color = mutedText)
                }
                Text("View All →", fontSize = tokens.bodySmall, color = BluePrimary, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(gap * 0.85f))

            // Responsive table: fills full width on tablets and scrolls horizontally on mobile
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val minTableWidth = tokens.fieldHeight * 17f
                val tableWidth = if (maxWidth > minTableWidth) maxWidth else minTableWidth

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column(modifier = Modifier.width(tableWidth)) {
                        // Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBgLight)
                                .padding(horizontal = tokens.screenPadding, vertical = gap * 0.85f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("REQUEST / ITEM", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(2.3f))
                            Text("REQUESTED BY", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.9f))
                            Text("DUE DATE", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                            Text("STATUS", fontSize = tokens.label, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                        }

                        HorizontalDivider(color = dividerColor, thickness = 1.dp)

                        // Data Rows
                        approvals.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = tokens.screenPadding, vertical = gap * 0.85f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title ?: item.requestNumber.orEmpty(),
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(2.3f)
                                        .padding(end = gap * 0.5f)
                                )
                                Text(
                                    text = "${item.requestedBy.orEmpty()} • ${item.moduleLabel ?: "Contracts"}",
                                    fontSize = tokens.caption,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1.9f)
                                        .padding(end = gap * 0.5f)
                                )
                                Text(
                                    text = formatDate(item.dueDate),
                                    fontSize = tokens.caption,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.weight(1.3f)
                                )
                                Box(modifier = Modifier.weight(1.3f)) {
                                    ApprovalStatusBadge(status = item.state ?: item.stage ?: "Pending")
                                }
                            }
                            HorizontalDivider(color = cardBgLight, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// Helper Badges & Formatters
// =============================================================================

@Composable
private fun PriorityBadge(priority: String) {
    val tokens = LocalAppTokens.current
    val (bg, fg) = when (priority.lowercase()) {
        "high" -> Pair(redBg, redText)
        "medium" -> Pair(yellowBg, orangeText)
        else -> Pair(greenBg, greentext)
    }

    StatusBadge(
        text = priority,
        bgColor = bg,
        textColor = fg,
        cornerRadius = tokens.cardCornerRadius * 0.65f
    )
}

@Composable
private fun StatusBadgePill(status: String) {
    val tokens = LocalAppTokens.current
    val (bg, fg) = when (status.lowercase()) {
        "expiry", "expiring soon" -> Pair(yellowBg, orangeText)
        "active", "in progress" -> Pair(greenBg, greentext)
        "renewal", "pending" -> Pair(cyanBg, chartBlue)
        else -> Pair(cardBgLight, TextSecondary)
    }

    StatusBadge(
        text = status,
        bgColor = bg,
        textColor = fg,
        cornerRadius = tokens.cardCornerRadius * 0.65f
    )
}

@Composable
private fun ApprovalStatusBadge(status: String) {
    val tokens = LocalAppTokens.current
    val (bg, fg) = when (status.lowercase()) {
        "approved" -> Pair(greenBg, greentext)
        "in review" -> Pair(primary_light, BluePrimary)
        else -> Pair(yellowBg, orangeText)
    }

    StatusBadge(
        text = status,
        bgColor = bg,
        textColor = fg,
        cornerRadius = tokens.cardCornerRadius * 0.65f
    )
}

private fun formatInteger(value: Double): String {
    return String.format(Locale.getDefault(), "%,d", value.toLong())
}

private fun formatDate(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "—"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val date = parser.parse(isoDate) ?: return isoDate.take(10)
        val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        formatter.format(date)
    } catch (_: Exception) {
        isoDate.take(10)
    }
}