package com.cuso.tailor.view.home.sales.batch_measurement

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.BatchMeasurementTrackingDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.viewmodel.MeasurementsViewModel

@Composable
fun BatchMeasurementsListScreen(
    viewModel: MeasurementsViewModel = hiltViewModel(),
    onClose: () -> Unit = {},
    onBatchClick: (BatchMeasurementTrackingDto) -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val uiState by viewModel.batchMeasurementsState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var searchQuery by remember { mutableStateOf("") }

    // Fetch measurement tracking list when the screen enters composition
    LaunchedEffect(Unit) {
        viewModel.fetchBatchMeasurements(reset = true, search = "")
    }

    // Trigger next page load when scrolling near the end of the list
    val shouldLoadMore by remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleIndex >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && uiState.hasNextPage && !uiState.isLoadingMore) {
            viewModel.loadMoreBatchMeasurements()
        }
    }

    // Derive status counters dynamically from the API items
    val completedCount = remember(uiState.items) {
        uiState.items.count { it.status.equals("Completed", ignoreCase = true) }
    }
    val partialCount = remember(uiState.items) {
        uiState.items.count {
            it.status.equals("Partial", ignoreCase = true) ||
                    it.status.equals("Partially Completed", ignoreCase = true)
        }
    }
    val pendingCount = remember(uiState.items) {
        uiState.items.count { it.status.equals("Pending", ignoreCase = true) }
    }
    val unavailableCount = remember(uiState.items) {
        uiState.items.count { it.status.equals("Unavailable", ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        TitleBar(
            title = "Measurements",
            onClose = onClose
        )

        HorizontalDivider(thickness = 1.dp, color = sectionBorder)

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Total Measurement Records Summary Card
            item {
                val shape = RoundedCornerShape(tokens.cardCornerRadius)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(whiteBg)
                        .border(1.dp, sectionBorder, shape)
                        .padding(tokens.screenPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Total Measurement Records",
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )
                        Text(
                            text = uiState.totalCount.toString(),
                            fontSize = tokens.h2,
                            fontWeight = FontWeight.Bold,
                            color = title_color
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(tokens.buttonHeight)
                            .clip(CircleShape)
                            .background(primary_light),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Straighten,
                            contentDescription = "Measurements",
                            tint = Primary,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }
                }
            }

            // 2x2 Status Breakdown Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        StatusCounterCard(
                            label = "Completed",
                            count = completedCount.toString(),
                            dotColor = greentext,
                            countColor = greentext,
                            modifier = Modifier.weight(1f)
                        )
                        StatusCounterCard(
                            label = "Partially Completed",
                            count = partialCount.toString(),
                            dotColor = orangeText,
                            countColor = orangeText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        StatusCounterCard(
                            label = "Pending",
                            count = pendingCount.toString(),
                            dotColor = TextSecondary,
                            countColor = title_color,
                            modifier = Modifier.weight(1f)
                        )
                        StatusCounterCard(
                            label = "Unavailable",
                            count = unavailableCount.toString(),
                            dotColor = redText,
                            countColor = redText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Full-width Search & Filter Bar
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val horizontalOffset = tokens.screenPadding.roundToPx()
                            val placeable = measurable.measure(
                                constraints.copy(
                                    minWidth = constraints.maxWidth + (horizontalOffset * 2),
                                    maxWidth = constraints.maxWidth + (horizontalOffset * 2)
                                )
                            )
                            layout(constraints.maxWidth, placeable.height) {
                                placeable.placeRelative(-horizontalOffset, 0)
                            }
                        }
                ) {
                    SearchFilterBar(
                        query = searchQuery,
                        onQueryChange = { query ->
                            searchQuery = query
                            viewModel.onBatchSearchChanged(query)
                        },
                        placeholder = "Search Order Code, Institution..."
                    )
                }
            }

            // Loading, Error, Empty, or API Data List States
            when {
                uiState.isInitialLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Primary)
                        }
                    }
                }

                !uiState.errorMessage.isNullOrBlank() && uiState.items.isEmpty() -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage.orEmpty(),
                                fontSize = tokens.bodySmall,
                                color = redText
                            )
                            Button(
                                onClick = {
                                    viewModel.fetchBatchMeasurements(
                                        reset = true,
                                        search = searchQuery
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
                            ) {
                                Text(
                                    text = "Retry",
                                    fontSize = tokens.bodySmall,
                                    color = whiteBg
                                )
                            }
                        }
                    }
                }

                uiState.items.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No measurement tracking records found.",
                                fontSize = tokens.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                else -> {
                    items(
                        items = uiState.items,
                        key = { it.salesOrderId }
                    ) { record ->
                        val cardShape = RoundedCornerShape(tokens.cardCornerRadius)
                        val (statusBg, statusText, progressColor) = resolveBatchStatusColors(record.status)
                        val progress = (record.progressPercentage.coerceIn(0, 100)) / 100f
                        val formattedDate = remember(record.measDate) {
                            viewModel.formatMeasuredDate(record.measDate)
                        }

                        DataCard(
                            item = record,
                            modifier = Modifier
                                .clip(cardShape)
                                .border(1.dp, sectionBorder, cardShape),
                            title = record.institutionName.ifBlank { "-" },
                            topBadgeText = record.status.ifBlank { "-" },
                            topBadgeBgColor = statusBg,
                            topBadgeTextColor = statusText,
                            topBadgeShowDot = false,
                            topBadgeInline = true,
                            onClick = { onBatchClick(it) },
                            content = {
                                // Sales Order Code & Garment Count row
                                Text(
                                    text = "${record.salesOrderCode} · ${record.garmentsCount} Garments",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = Primary
                                )

                                Spacer(Modifier.height(tokens.extraPadding * 0.8f))

                                // Progress Row & Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Progress",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "${record.progressText.ifBlank { "0/${record.studentsCount}" }} (${record.progressPercentage}%)",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                DataCardProgressBar(
                                    progress = progress,
                                    progressColor = progressColor,
                                    trackColor = light_grey,
                                    height = 6.dp
                                )

                                Spacer(Modifier.height(tokens.extraPadding))

                                // Details Summary Box
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                        .background(Primary_background)
                                        .border(
                                            1.dp,
                                            grey_border,
                                            RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
                                        )
                                        .padding(tokens.extraPadding),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    BatchInfoColumn(
                                        label = "Students",
                                        value = record.studentsCount.toString(),
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    BatchInfoColumn(
                                        label = "Meas. Date",
                                        value = formattedDate,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                    BatchInfoColumn(
                                        label = "Created By",
                                        value = record.createdByUser.ifBlank { "-" },
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }
                        )
                    }

                    // Pagination loading footer
                    if (uiState.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Primary,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Resolves badge background, badge text, and progress bar colors based on status.
 */
private fun resolveBatchStatusColors(status: String): Triple<Color, Color, Color> {
    return when {
        status.equals("Completed", ignoreCase = true) ->
            Triple(greenBg, greentext, complete_button_bg)
        status.equals("Partial", ignoreCase = true) ||
                status.equals("Partially Completed", ignoreCase = true) ->
            Triple(yellowBg, yellowText, orangeText)
        status.equals("Unavailable", ignoreCase = true) ->
            Triple(redBg, redText, redText)
        else ->
            Triple(light_grey, TextSecondary, mutedText)
    }
}

@Composable
private fun StatusCounterCard(
    label: String,
    count: String,
    dotColor: Color,
    countColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(whiteBg)
            .border(1.dp, sectionBorder, shape)
            .padding(tokens.extraPadding * 1.2f),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                fontSize = tokens.caption,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = count,
            fontSize = tokens.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = countColor
        )
    }
}

@Composable
private fun BatchInfoColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = tokens.label,
            color = TextSecondary
        )
        Text(
            text = value,
            fontSize = tokens.caption,
            fontWeight = FontWeight.Medium,
            color = title_color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}