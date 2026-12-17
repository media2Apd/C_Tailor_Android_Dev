package com.cuso.tailor.view.home.sales.batch_measurement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*

data class StudentMeasurementItem(
    val idCode: String,
    val name: String,
    val studentId: String,
    val status: String,
    val progress: String,
    val statusBg: androidx.compose.ui.graphics.Color,
    val statusText: androidx.compose.ui.graphics.Color
)

@Composable
fun BatchMeasurementsScreen(
    onClose: () -> Unit = {},
    onSaveDraft: () -> Unit = {},
    onSaveMeasurements: () -> Unit = {},
    onStudentClick: (StudentMeasurementItem) -> Unit = {}
) {
    val tokens = LocalAppTokens.current

    var searchOrderQuery by remember { mutableStateOf("") }
    var selectedOrder by remember { mutableStateOf("SO-2026-007 — St. Xavier's High School") }
    var orderDropdownExpanded by remember { mutableStateOf(false) }

    var studentSearchQuery by remember { mutableStateOf("") }
    var isBatchExpanded by remember { mutableStateOf(true) }

    val studentList = remember {
        listOf(
            StudentMeasurementItem(
                idCode = "001",
                name = "Rahul Kumar",
                studentId = "ID: SXH-6A-001",
                status = "Measured",
                progress = "2/2",
                statusBg = greenBg,
                statusText = greentext
            ),
            StudentMeasurementItem(
                idCode = "002",
                name = "Arjun Kumar",
                studentId = "ID: SXH-6A-002",
                status = "In Progress",
                progress = "1/2",
                statusBg = yellowBg,
                statusText = yellowText
            ),
            StudentMeasurementItem(
                idCode = "003",
                name = "Sneha Iyer",
                studentId = "ID: SXH-6A-003",
                status = "Unavailable",
                progress = "0/2",
                statusBg = redBg,
                statusText = redText
            ),
            StudentMeasurementItem(
                idCode = "004",
                name = "Karthik Raja",
                studentId = "ID: SXH-6A-004",
                status = "Pending",
                progress = "0/2",
                statusBg = light_grey,
                statusText = TextSecondary
            )
        )
    }

    Scaffold(
        containerColor = Primary_background,
        contentWindowInsets = WindowInsets(0,0,0,0),
        topBar = {
            TitleBar(
                title = "Measurements",
                onClose = onClose
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = whiteBg,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = tokens.screenPadding, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    OutlinedButton(
                        onClick = onSaveDraft,
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteBg,
                            contentColor = TextPrimary
                        )
                    ) {
                        Text(
                            text = "Save Draft",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = onSaveMeasurements,
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = whiteBg
                        )
                    ) {
                        Text(
                            text = "Save Measurements",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Action Buttons Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    OutlinedButton(
                        onClick = onSaveDraft,
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteBg,
                            contentColor = TextPrimary
                        )
                    ) {
                        Text(
                            text = "Save Draft",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    OutlinedButton(
                        onClick = onSaveMeasurements,
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                        border = BorderStroke(1.dp, sectionBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteBg,
                            contentColor = TextPrimary
                        )
                    ) {
                        Text(
                            text = "Save Measurements",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Sales Order Filter & Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        // Search Sales Order
                        Column {
                            FormLabel(text = "Search Sales Order")
                            FormTextField(
                                value = searchOrderQuery,
                                onValueChange = { searchOrderQuery = it },
                                placeholder = "Search by SO number or institution"
                            )
                        }

                        // Select Dropdown
                        Column {
                            FormLabel(text = "Select Confirmed Sales Order")
                            FormDropdown(
                                value = selectedOrder,
                                expanded = orderDropdownExpanded,
                                onExpandChange = { orderDropdownExpanded = it },
                                options = listOf(
                                    "SO-2026-007 — St. Xavier's High School",
                                    "SO-2026-008 — Loyola Academy",
                                    "SO-2026-009 — Delhi Public School"
                                ),
                                onOptionSelected = { selectedOrder = it }
                            )
                        }

                        // Order Status Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Order Status",
                                fontSize = tokens.bodySmall,
                                color = TextSecondary
                            )
                            StatusBadge(
                                text = "In Measurement",
                                bgColor = yellowBg,
                                textColor = yellowText,
                                showDot = false
                            )
                        }

                        // Info Boxes (Sales Order & Contact Person)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                    .background(Primary_background)
                                    .border(1.dp, grey_border, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                    .padding(tokens.extraPadding)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Sales Order",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "SO-2026-007",
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "St. Xavier's High School",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                    .background(Primary_background)
                                    .border(1.dp, grey_border, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                    .padding(tokens.extraPadding)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Contact Person",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Fr. Antony",
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "+91 422 231",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Garment Progress Card Inside
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                .background(Primary_background)
                                .border(1.dp, grey_border, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                .padding(tokens.extraPadding)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Garment Progress",
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "41% Completed",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = title_color
                                    )
                                }

                                // Dual Progress Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(light_grey)
                                ) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .weight(0.41f)
                                                .background(complete_button_bg)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .weight(0.12f)
                                                .background(redText)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .weight(0.47f)
                                                .background(light_grey)
                                        )
                                    }
                                }

                                // Metrics Columns
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    MetricColumn(label = "Required", value = "17", valueColor = title_color)
                                    MetricColumn(label = "Measured", value = "7", valueColor = title_color)
                                    MetricColumn(label = "Pending", value = "8", valueColor = title_color)
                                    MetricColumn(label = "Partial", value = "2", valueColor = title_color)
                                    MetricColumn(label = "Unavailable", value = "2", valueColor = redText)
                                }
                            }
                        }
                    }
                }
            }

            // Student Search and Filter Bar
            // Student Search and Filter Bar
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
                        query = studentSearchQuery,
                        onQueryChange = { studentSearchQuery = it },
                        placeholder = "Student name, no. or ID..."
                    )
                }
            }

            // Batch Section Container
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        // Batch Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isBatchExpanded = !isBatchExpanded },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isBatchExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = title_color,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Batch 01 – Class 6",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(light_grey)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Ref: CH-SXH-06A",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                            }
                        }

                        // Subtitle & Percentage
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "4 Students · 10 Garments",
                                fontSize = tokens.caption,
                                color = TextSecondary
                            )
                            Text(
                                text = "38%",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = title_color
                            )
                        }

                        // Progress Bar
                        DataCardProgressBar(
                            progress = 0.38f,
                            progressColor = complete_button_bg,
                            trackColor = light_grey,
                            height = 4.dp
                        )

                        // Status Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge(text = "3 Measured", bgColor = greenBg, textColor = greentext, showDot = false)
                            StatusBadge(text = "3 Pending", bgColor = light_grey, textColor = TextSecondary, showDot = false)
                            StatusBadge(text = "2 Unavailable", bgColor = redBg, textColor = redText, showDot = false)
                        }

                        if (isBatchExpanded) {
                            HorizontalDivider(color = sectionBorder, thickness = 1.dp)

                            // Students List
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                                studentList.forEach { student ->
                                    StudentRowCard(
                                        student = student,
                                        onClick = { onStudentClick(student) }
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

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    val tokens = LocalAppTokens.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            fontSize = tokens.label,
            color = mutedText
        )
        Text(
            text = value,
            fontSize = tokens.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun StudentRowCard(
    student: StudentMeasurementItem,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.extraPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(light_grey)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${student.idCode}",
                        fontSize = tokens.caption,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = student.name,
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color,
                    modifier = Modifier.weight(1f)
                )
                ActionDropdownMenu(
                    icon = Icons.Default.MoreVert,
                    actions = listOf(
                        MenuAction(label = "View Details", onClick = onClick),
                        MenuAction(label = "Mark Unavailable", onClick = {})
                    )
                )
            }

            Text(
                text = student.studentId,
                fontSize = tokens.caption,
                color = mutedText
            )

            HorizontalDivider(color = grey_border, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Measurement Progress",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(
                        text = student.status,
                        bgColor = student.statusBg,
                        textColor = student.statusText,
                        showDot = false
                    )
                    Text(
                        text = student.progress,
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = title_color
                    )
                }
            }
        }
    }
}