package com.cuso.tailor.view.home.sales.batch_measurement

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*

data class BatchMeasurementSummaryItem(
    val id: String,
    val institutionName: String,
    val measurementId: String,
    val orderId: String,
    val status: String,
    val statusBg: Color,
    val statusText: Color,
    val completedCount: Int,
    val totalCount: Int,
    val progressColor: Color,
    val studentsCount: String,
    val measDate: String,
    val createdBy: String
)

@Composable
fun BatchMeasurementsListScreen(
    onClose: () -> Unit = {},
    onBatchClick: (BatchMeasurementSummaryItem) -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    var searchQuery by remember { mutableStateOf("") }

    val batchRecords = remember {
        listOf(
            BatchMeasurementSummaryItem(
                id = "1",
                institutionName = "Greenfield International School",
                measurementId = "MEAS-2026-0012",
                orderId = "SO-2026-0045",
                status = "Completed",
                statusBg = greenBg,
                statusText = greentext,
                completedCount = 240,
                totalCount = 240,
                progressColor = complete_button_bg,
                studentsCount = "120",
                measDate = "15 Dec 2026",
                createdBy = "Arjun Menon"
            ),
            BatchMeasurementSummaryItem(
                id = "2",
                institutionName = "Sunrise Public School",
                measurementId = "MEAS-2026-0013",
                orderId = "SO-2026-0048",
                status = "Partial",
                statusBg = yellowBg,
                statusText = yellowText,
                completedCount = 120,
                totalCount = 170,
                progressColor = orangeText,
                studentsCount = "85",
                measDate = "16 Dec 2026",
                createdBy = "Kavya Sharma"
            ),
            BatchMeasurementSummaryItem(
                id = "3",
                institutionName = "Bright Future College",
                measurementId = "MEAS-2026-0014",
                orderId = "SO-2026-0051",
                status = "Pending",
                statusBg = light_grey,
                statusText = TextSecondary,
                completedCount = 0,
                totalCount = 120,
                progressColor = mutedText,
                studentsCount = "60",
                measDate = "16 Dec 2026",
                createdBy = "Rohan Verma"
            ),
            BatchMeasurementSummaryItem(
                id = "4",
                institutionName = "Royal Academy",
                measurementId = "MEAS-2026-0015",
                orderId = "SO-2026-0055",
                status = "Partial",
                statusBg = yellowBg,
                statusText = yellowText,
                completedCount = 45,
                totalCount = 90,
                progressColor = orangeText,
                studentsCount = "45",
                measDate = "16 Dec 2026",
                createdBy = "Sneha Iyer"
            )
        )
    }

    val filteredRecords = remember(searchQuery, batchRecords) {
        if (searchQuery.isBlank()) batchRecords
        else batchRecords.filter {
            it.institutionName.contains(searchQuery, ignoreCase = true) ||
                    it.measurementId.contains(searchQuery, ignoreCase = true) ||
                    it.orderId.contains(searchQuery, ignoreCase = true) ||
                    it.createdBy.contains(searchQuery, ignoreCase = true)
        }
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
                            text = "8",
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
                            count = "2",
                            dotColor = greentext,
                            countColor = greentext,
                            modifier = Modifier.weight(1f)
                        )
                        StatusCounterCard(
                            label = "Partially Completed",
                            count = "3",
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
                            count = "1",
                            dotColor = TextSecondary,
                            countColor = title_color,
                            modifier = Modifier.weight(1f)
                        )
                        StatusCounterCard(
                            label = "Unavailable",
                            count = "1",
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
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search Measurement ID, Order, or S..."
                    )
                }
            }

            // Measurement Records List using DataCard
            items(filteredRecords, key = { it.id }) { record ->
                val cardShape = RoundedCornerShape(tokens.cardCornerRadius)
                val progress = if (record.totalCount > 0) {
                    record.completedCount.toFloat() / record.totalCount.toFloat()
                } else 0f

                DataCard(
                    item = record,
                    modifier = Modifier
                        .clip(cardShape)
                        .border(1.dp, sectionBorder, cardShape),
                    title = record.institutionName,
                    topBadgeText = record.status,
                    topBadgeBgColor = record.statusBg,
                    topBadgeTextColor = record.statusText,
                    topBadgeShowDot = false,
                    topBadgeInline = true,
                    onClick = { _ -> onBatchClick(record) },
                    content = {
                        // Reference ID row
                        Text(
                            text = "${record.measurementId} · ${record.orderId}",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = Primary
                        )

                        Spacer(Modifier.height(tokens.extraPadding * 0.8f))

                        // Garment Progress Row & Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Garment Progress",
                                fontSize = tokens.caption,
                                color = TextSecondary
                            )
                            Text(
                                text = "${record.completedCount} / ${record.totalCount}",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        DataCardProgressBar(
                            progress = progress,
                            progressColor = record.progressColor,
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
                                .border(1.dp, grey_border, RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                .padding(tokens.extraPadding),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BatchInfoColumn(label = "Students", value = record.studentsCount, modifier = Modifier.weight(0.8f))
                            BatchInfoColumn(label = "Meas. Date", value = record.measDate, modifier = Modifier.weight(1.1f))
                            BatchInfoColumn(label = "Created By", value = record.createdBy, modifier = Modifier.weight(1.1f))
                        }
                    }
                )
            }
        }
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