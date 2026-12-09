@file:Suppress("unused","unusedVariable")

package com.cuso.tailor.view.home.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.dividerColor
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.headerBg
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.FilterDrawer
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.ListSkeleton
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.composable.SearchFilterBar
import com.cuso.tailor.view.composable.ThreeDotLoading
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.composable.rememberFilterDrawerState
import com.cuso.tailor.view.home.paywall.LocalScreenPermissions
import kotlinx.coroutines.flow.distinctUntilChanged

data class ReportMetricSpec(
    val label: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val valueColor: Color = TextPrimary,
    val subtitleColor: Color = mutedText,
    val iconTint: Color = Primary,
    val iconBgColor: Color = primary_light
)

data class ReportGridCell(
    val label: String,
    val value: String,
    val valueColor: Color = TextPrimary
)

val LocalReportRowIndex = compositionLocalOf { 0 }

@Composable
fun ReportActionPillButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val borderThickness = tokens.extraPadding * 0.1f

    Surface(
        modifier = modifier
            .height(tokens.fieldHeight * 0.9f)
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
            .clickable { onClick() },
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
        color = whiteBg,
        border = BorderStroke(borderThickness, sectionBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = tokens.extraPadding * 1.2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = TextSecondary,
                modifier = Modifier.size(tokens.iconSize * 0.85f)
            )
            Spacer(Modifier.width(tokens.extraPadding * 0.6f))
            Text(
                text = label,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ReportMetricGrid(
    metrics: List<ReportMetricSpec>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val columnCount = tokens.gridColumns.coerceAtLeast(1)
    val rows = remember(metrics, columnCount) { metrics.chunked(columnCount) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
    ) {
        rows.forEach { rowMetrics ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                rowMetrics.forEach { metric ->
                    ReportMetricCard(
                        spec = metric,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                repeat(columnCount - rowMetrics.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ReportMetricCard(
    spec: ReportMetricSpec,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val borderThickness = tokens.extraPadding * 0.1f
    val cornerRadius = tokens.cardCornerRadius * 0.8f

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = whiteBg,
        border = BorderStroke(borderThickness, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(tokens.extraPadding * 1.2f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spec.label,
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    color = mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(tokens.extraPadding * 0.4f))
                Box(
                    modifier = Modifier
                        .size(tokens.iconSize * 1.4f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                        .background(spec.iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = null,
                        tint = spec.iconTint,
                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                    )
                }
            }

            Spacer(Modifier.height(tokens.extraPadding * 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.4f)) {
                Text(
                    text = spec.value,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = spec.valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = spec.subtitle,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Normal,
                    color = spec.subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun resolveTableColumnWidth(label: String): Dp {
    val clean = label.lowercase().trim()
    return when {
        clean.contains("branch") -> 220.dp
        clean.contains("code") || clean.contains("invoice") || clean.contains("bill") -> 150.dp
        clean.contains("date") -> 130.dp
        clean.contains("name") || clean.contains("customer") || clean.contains("prospect") || clean.contains("supplier") -> 160.dp
        clean.contains("phone") || clean.contains("mobile") -> 130.dp
        clean.contains("source") -> 110.dp
        clean.contains("type") -> 130.dp
        clean.contains("priority") -> 100.dp
        clean.contains("status") -> 100.dp
        clean.contains("budget") || clean.contains("amount") || clean.contains("value") || clean.contains("tax") || clean.contains("total") -> 120.dp
        clean.contains("rep") || clean.contains("salesperson") || clean.contains("assigned") -> 140.dp
        else -> 140.dp
    }
}

/**
 * Standard ERP Table Header row with strict single-line ellipsis clamping.
 */
@Composable
fun ReportTableHeader(
    columns: List<Pair<String, Dp>>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = headerBg
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                columns.forEach { (columnName, columnWidth) ->
                    Box(
                        modifier = Modifier
                            .width(columnWidth)
                            .padding(end = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = columnName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider(color = sectionBorder, thickness = 1.dp)
        }
    }
}

/**
 * Standard ERP Table Data row.
 */
@Composable
fun ReportTableRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = whiteBg
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                content()
            }
            HorizontalDivider(color = grey_border, thickness = 1.dp)
        }
    }
}

/**
 * Individual Table Data Cell enforcing strict 1-line truncation across all columns.
 */
@Composable
fun ReportTableCell(
    width: Dp,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.CenterStart,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .width(width)
            .padding(end = 12.dp),
        contentAlignment = alignment
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(
                    fontSize = 13.sp,
                    color = TextPrimary
                )
            ) {
                content()
            }
        }
    }
}

/**
 * Pill badge using theme light_grey and TextSecondary with single-line clamping.
 */
@Composable
fun ReportTablePillBadge(
    text: String,
    bgColor: Color = light_grey,
    textColor: Color = TextSecondary
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Action cell rendering a 3-dot dropdown menu.
 */
@Composable
fun ReportTableActionCell(
    actions: List<MenuAction>,
    modifier: Modifier = Modifier,
    width: Dp = 80.dp
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(width)
            .padding(end = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Actions",
                tint = headerGrey,
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(whiteBg)
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = action.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    },
                    leadingIcon = {
                        action.icon?.let { iconVec ->
                            Icon(
                                imageVector = iconVec,
                                contentDescription = action.label,
                                tint = headerGrey,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        action.onClick()
                    }
                )
            }
        }
    }
}

/**
 * Data table row renderer matching Image 1 layout.
 */
@Composable
fun ReportDetailGridBox(
    rows: List<List<ReportGridCell>>,
    modifier: Modifier = Modifier
) {
    val allCells = remember(rows) { rows.flatten() }
    val rowIndex = LocalReportRowIndex.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(whiteBg)
    ) {
        if (rowIndex == 0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = headerBg
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        allCells.forEach { cell ->
                            val colWidth = resolveTableColumnWidth(cell.label)
                            Box(
                                modifier = Modifier
                                    .width(colWidth)
                                    .padding(end = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = cell.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = sectionBorder, thickness = 1.dp)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = whiteBg
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    allCells.forEach { cell ->
                        val colWidth = resolveTableColumnWidth(cell.label)
                        Box(
                            modifier = Modifier
                                .width(colWidth)
                                .padding(end = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            val isBranch = cell.label.contains("branch", ignoreCase = true) &&
                                    cell.value.isNotBlank() && cell.value != "—"

                            if (isBranch) {
                                ReportTablePillBadge(
                                    text = cell.value,
                                    bgColor = light_grey,
                                    textColor = TextSecondary
                                )
                            } else {
                                Text(
                                    text = cell.value.ifBlank { "—" },
                                    fontSize = 13.sp,
                                    fontWeight = if (cell.label.contains("Code", true) || cell.label.contains("Number", true) || cell.label.contains("No", true)) FontWeight.Medium else FontWeight.Normal,
                                    color = cell.valueColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = grey_border, thickness = 1.dp)
            }
        }
    }
}

@Composable
fun ReportInlineMetricRow(
    label: String,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = whiteBg
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.width(180.dp)) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    CompositionLocalProvider(
                        LocalTextStyle provides TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextSecondary
                        )
                    ) {
                        trailingContent()
                    }
                }
            }
            HorizontalDivider(color = sectionBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun ReportCardFooterCaption(
    text: String,
    modifier: Modifier = Modifier
) {
    val cleanText = text.trim()
    val parts = if (cleanText.contains(":")) {
        cleanText.split(":", limit = 2)
    } else {
        listOf("Information", cleanText)
    }
    val label = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "Date" }
    val value = parts.getOrNull(1)?.trim().orEmpty().ifBlank { cleanText }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = whiteBg
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.width(180.dp)) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = headerGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    Text(
                        text = value,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            HorizontalDivider(color = sectionBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun ReportActionButtonsRow(
    modifier: Modifier = Modifier,
    onShareClick: () -> Unit,
    onExportClick: () -> Unit,
    onPrintClick: (() -> Unit)? = null,
) {
    val tokens = LocalAppTokens.current
    val permissions = LocalScreenPermissions.current
    val showShare = permissions.canShare
    val showExport = permissions.canExport
    val showPrint = permissions.canPrint && onPrintClick != null

    if (showShare || showExport || showPrint) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(whiteBg)
                .padding(
                    start = tokens.screenPadding,
                    end = tokens.screenPadding,
                    bottom = tokens.extraPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            if (showShare) {
                ReportActionPillButton(
                    label = "Share",
                    icon = Icons.Default.Share,
                    onClick = onShareClick,
                    modifier = Modifier.weight(1f)
                )
            }
            if (showExport) {
                ReportActionPillButton(
                    label = "Export",
                    icon = Icons.Default.Download,
                    onClick = onExportClick,
                    modifier = Modifier.weight(1f)
                )
            }
            if (showPrint) {
                ReportActionPillButton(
                    label = "Print",
                    icon = Icons.Default.Print,
                    onClick = onPrintClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun <T> ReportInfinitelyPaginatedScaffold(
    title: String,
    subtitle: String? = null,
    sectionTitle: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchPlaceholder: String,
    metrics: List<ReportMetricSpec>,
    pagingState: PagingUiState<T>,
    filteredItems: List<T>,
    itemKey: (T) -> String,
    filterSections: List<FilterSection>,
    activeFilterCount: Int,
    onApplyFilters: (List<FilterSection>) -> Unit,
    onClearAllFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onShareClick: (() -> Unit)? = null,
    onExportClick: (() -> Unit)? = null,
    onPrintClick: (() -> Unit)? = null,
    autoExportCsv: Boolean = true,
    onClose: () -> Unit,
    emptyMessage: String = "No records found.",
    itemContent: @Composable (T) -> Unit
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val filterDrawerState = rememberFilterDrawerState()
    var blurRadius by remember { mutableStateOf(tokens.extraPadding * 0f) }

    val horizontalTableScrollState = rememberScrollState()

    val latestPagingState by rememberUpdatedState(pagingState)
    val latestOnLoadMore by rememberUpdatedState(onLoadMore)

    val shouldTriggerLoadMore by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            latestPagingState.canLoadMore &&
                    !latestPagingState.isLoadingMore &&
                    !latestPagingState.isInitialLoading &&
                    latestPagingState.items.isNotEmpty() &&
                    totalItems > 0 &&
                    lastVisible >= totalItems - 3
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { shouldTriggerLoadMore }
            .distinctUntilChanged()
            .collect { trigger ->
                if (trigger) latestOnLoadMore()
            }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .blur(blurRadius)
        ) {
            TitleBar(
                title = title,
                subtitle = subtitle,
                onClose = onClose
            )

            if (pagingState.isInitialLoading && filteredItems.isEmpty()) {
                HorizontalDivider(color = dividerColor)
                ListSkeleton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                ReportActionButtonsRow(
                    onShareClick = {
                        if (onShareClick != null && !autoExportCsv) {
                            onShareClick()
                        } else {
                            shareAnyDataAsCsv(
                                context = context,
                                coroutineScope = coroutineScope,
                                fileNamePrefix = title,
                                items = filteredItems
                            )
                        }
                    },
                    onExportClick = {
                        if (onExportClick != null && !autoExportCsv) {
                            onExportClick()
                        } else {
                            exportAnyDataToCsvDownloads(
                                context = context,
                                coroutineScope = coroutineScope,
                                fileNamePrefix = title,
                                items = filteredItems
                            )
                        }
                    },
                    onPrintClick = onPrintClick
                )

                HorizontalDivider(color = dividerColor)

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = tokens.extraPadding * 2f)
                ) {
                    item(key = "search_filter_bar") {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = onSearchQueryChange,
                            placeholder = searchPlaceholder,
                            filterCount = activeFilterCount,
                            onFilterClick = { filterDrawerState.open() },
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    item(key = "metrics_grid") {
                        ReportMetricGrid(metrics = metrics)
                        Spacer(Modifier.height(tokens.extraPadding * 1.5f))
                    }

                    item(key = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = tokens.screenPadding,
                                    vertical = tokens.extraPadding * 0.4f
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sectionTitle,
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )

                            if (filteredItems.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = primary_light,
                                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Scroll horizontally ⇄",
                                            fontSize = tokens.label,
                                            fontWeight = FontWeight.Medium,
                                            color = Primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        item(key = "empty_state") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = tokens.screenPadding * 2f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = emptyMessage,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Normal,
                                    color = mutedText
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = filteredItems,
                            key = { index, record ->
                                val rawKey = try { itemKey(record) } catch (_: Exception) { "" }
                                val cleanKey = rawKey.trim().ifBlank { "item" }
                                "${cleanKey}_$index"
                            }
                        ) { index, record ->
                            CompositionLocalProvider(LocalReportRowIndex provides index) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(horizontalTableScrollState)
                                ) {
                                    itemContent(record)
                                }
                            }
                        }
                    }

                    if (filteredItems.isNotEmpty() && pagingState.isLoadingMore) {
                        item(key = "loading_more_footer") {
                            ThreeDotLoading()
                        }
                    }
                }
            }
        }

        FilterDrawer(
            state = filterDrawerState,
            title = "Filters",
            sections = filterSections,
            onApply = onApplyFilters,
            onClearAll = onClearAllFilters,
            onBackgroundBlurChange = { blurRadius = it }
        )
    }
}