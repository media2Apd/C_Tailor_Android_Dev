@file:Suppress("unused")
package com.cuso.tailor.view.home.sales.batch_measurement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.BatchMeasurementTrackingDto
import com.cuso.tailor.model.sales.RosterBeneficiaryDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.viewmodel.MeasurementsViewModel

@Composable
fun BatchMeasurementsScreen(
    batchSummary: BatchMeasurementTrackingDto,
    selectedDesignationOrSection: String = "",
    viewModel: MeasurementsViewModel = hiltViewModel(),
    onClose: () -> Unit = {},
    onSaveDraft: () -> Unit = {},
    onSaveMeasurements: () -> Unit = {},
    onStudentClick: (RosterBeneficiaryDto) -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val rosterState by viewModel.orderRosterState.collectAsStateWithLifecycle()
    val trackingState by viewModel.batchMeasurementsState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var activeOrder by remember(batchSummary) { mutableStateOf(batchSummary) }
    var searchOrderQuery by remember { mutableStateOf("") }
    var orderDropdownExpanded by remember { mutableStateOf(false) }

    var studentSearchQuery by remember { mutableStateOf("") }
    var isBatchExpanded by remember { mutableStateOf(true) }

    // Fetch roster beneficiaries for the active sales order
    LaunchedEffect(activeOrder.salesOrderId) {
        viewModel.fetchOrderRoster(
            orderId = activeOrder.salesOrderId,
            reset = true,
            search = ""
        )
    }

    // Load additional pages automatically so all students in the selected batch are retrieved
    LaunchedEffect(rosterState.hasNextPage, rosterState.isLoadingMore, rosterState.isInitialLoading) {
        if (rosterState.hasNextPage && !rosterState.isLoadingMore && !rosterState.isInitialLoading) {
            viewModel.loadMoreOrderRoster(activeOrder.salesOrderId)
        }
    }

    // Build dynamic sales order selector options from the fetched tracking list
    val availableOrders = remember(trackingState.items, activeOrder, searchOrderQuery) {
        val baseList = if (trackingState.items.isNotEmpty()) {
            trackingState.items
        } else {
            listOf(activeOrder)
        }
        if (searchOrderQuery.isBlank()) {
            baseList
        } else {
            baseList.filter {
                it.salesOrderCode.contains(searchOrderQuery, ignoreCase = true) ||
                        it.institutionName.contains(searchOrderQuery, ignoreCase = true)
            }
        }
    }

    val orderOptionLabels = remember(availableOrders) {
        availableOrders.map { "${it.salesOrderCode} - ${it.institutionName}" }
    }
    val selectedOrderLabel = "${activeOrder.salesOrderCode} - ${activeOrder.institutionName}"

    // Filter beneficiaries strictly to the clicked designationOrSection batch
    val batchStudents = remember(rosterState.beneficiaries, selectedDesignationOrSection) {
        if (selectedDesignationOrSection.isBlank()) {
            rosterState.beneficiaries
        } else {
            rosterState.beneficiaries.filter {
                it.designationOrSection.equals(selectedDesignationOrSection, ignoreCase = true)
            }
        }
    }

    // Apply student search filter within the selected batch
    val filteredStudents = remember(batchStudents, studentSearchQuery) {
        if (studentSearchQuery.isBlank()) {
            batchStudents
        } else {
            batchStudents.filter { student ->
                student.name.contains(studentSearchQuery, ignoreCase = true) ||
                        student.beneficiaryCode.contains(studentSearchQuery, ignoreCase = true) ||
                        student.rollOrBadgeNumber.contains(studentSearchQuery, ignoreCase = true)
            }
        }
    }

    // Total garments is based on the maximum garments assigned to any student in this batch
    val requiredCount = remember(batchStudents) {
        batchStudents.maxOfOrNull { it.assignedGarments.size } ?: 0
    }
    val measuredGarmentCount = remember(batchStudents, requiredCount) {
        if (batchStudents.isEmpty() || requiredCount == 0) 0
        else {
            val allCompleted = batchStudents.all { s ->
                s.assignedGarments.isNotEmpty() && s.assignedGarments.all { isGarmentMeasured(it) }
            }
            if (allCompleted) {
                requiredCount
            } else {
                (0 until requiredCount).count { index ->
                    batchStudents.all { s ->
                        val garment = s.assignedGarments.getOrNull(index)
                        garment != null && isGarmentMeasured(garment)
                    }
                }
            }
        }
    }
    val unavailableGarmentCount = remember(batchStudents) {
        batchStudents.maxOfOrNull { s ->
            s.assignedGarments.count { it.status.equals("Unavailable", ignoreCase = true) }
        } ?: 0
    }
    val pendingGarmentCount = remember(requiredCount, measuredGarmentCount, unavailableGarmentCount) {
        (requiredCount - measuredGarmentCount - unavailableGarmentCount).coerceAtLeast(0)
    }
    val partialStudentCount = remember(batchStudents) {
        batchStudents.count { student ->
            val completed = student.assignedGarments.count { isGarmentMeasured(it) }
            completed > 0 && completed < student.assignedGarments.size
        }
    }

    val measuredStudentCount = remember(batchStudents) {
        batchStudents.count { student ->
            student.isMeasured ||
                    (student.assignedGarments.isNotEmpty() &&
                            student.assignedGarments.all { isGarmentMeasured(it) })
        }
    }
    val unavailableStudentCount = remember(batchStudents) {
        batchStudents.count { student ->
            student.assignedGarments.isNotEmpty() &&
                    student.assignedGarments.all { it.status.equals("Unavailable", ignoreCase = true) }
        }
    }
    val pendingStudentCount = remember(batchStudents, measuredStudentCount, unavailableStudentCount) {
        (batchStudents.size - measuredStudentCount - unavailableStudentCount).coerceAtLeast(0)
    }

    val batchProgressPercent = remember(measuredGarmentCount, requiredCount) {
        if (requiredCount > 0) {
            ((measuredGarmentCount.toFloat() / requiredCount.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else 0
    }

    val batchDepartmentTitle = remember(batchStudents, selectedDesignationOrSection) {
        val dept = batchStudents.firstOrNull()?.department.orEmpty()
        listOf(dept, selectedDesignationOrSection)
            .filter { it.isNotBlank() }
            .joinToString(" - ")
            .ifBlank { "Selected Batch" }
    }

    // Compute dynamic batch sequence number from the full roster grouping
    val allBatchKeys = remember(rosterState.beneficiaries) {
        rosterState.beneficiaries.groupBy { student ->
            listOf(student.department, student.designationOrSection)
                .filter { it.isNotBlank() }
                .joinToString(" - ")
                .ifBlank { "General Batch" }
        }.keys.toList()
    }

    val currentBatchNumber = remember(allBatchKeys, batchDepartmentTitle, selectedDesignationOrSection) {
        val matchedIndex = allBatchKeys.indexOfFirst { key ->
            key.equals(batchDepartmentTitle, ignoreCase = true) ||
                    (selectedDesignationOrSection.isNotBlank() && key.contains(selectedDesignationOrSection, ignoreCase = true))
        }
        if (matchedIndex >= 0) matchedIndex + 1 else 1
    }
    val batchNumberPrefix = "Batch ${currentBatchNumber.toString().padStart(2, '0')}"

    val formattedMeasDate = remember(activeOrder.measDate) {
        viewModel.formatMeasuredDate(activeOrder.measDate)
    }
    val (orderStatusBg, orderStatusText) = resolveBatchOrderBadgeColors(activeOrder.status)

    Scaffold(
        containerColor = Primary_background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TitleBar(
                title = "Measurements",
                onClose = onClose
            )
        }
//        },
//        bottomBar = {
//            Surface(
//                modifier = Modifier.fillMaxWidth(),
//                color = whiteBg,
//                shadowElevation = 8.dp,
//                border = BorderStroke(1.dp, sectionBorder)
//            ) {
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .navigationBarsPadding()
//                        .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
//                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
//                ) {
//                    OutlinedButton(
//                        onClick = onSaveDraft,
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(tokens.buttonHeight),
//                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
//                        border = BorderStroke(1.dp, sectionBorder),
//                        colors = ButtonDefaults.outlinedButtonColors(
//                            containerColor = whiteBg,
//                            contentColor = TextPrimary
//                        )
//                    ) {
//                        Text(
//                            text = "Save Draft",
//                            fontSize = tokens.bodySmall,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//
//                    Button(
//                        onClick = onSaveMeasurements,
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(tokens.buttonHeight),
//                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = Primary,
//                            contentColor = whiteBg
//                        )
//                    ) {
//                        Text(
//                            text = "Save Measurements",
//                            fontSize = tokens.bodySmall,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//                }
//            }
//        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
//            // Top Action Buttons Row
//            item {
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
//                ) {
//                    OutlinedButton(
//                        onClick = onSaveDraft,
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(tokens.buttonHeight),
//                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
//                        border = BorderStroke(1.dp, sectionBorder),
//                        colors = ButtonDefaults.outlinedButtonColors(
//                            containerColor = whiteBg,
//                            contentColor = TextPrimary
//                        )
//                    ) {
//                        Text(
//                            text = "Save Draft",
//                            fontSize = tokens.bodySmall,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//
//                    OutlinedButton(
//                        onClick = onSaveMeasurements,
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(tokens.buttonHeight),
//                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
//                        border = BorderStroke(1.dp, sectionBorder),
//                        colors = ButtonDefaults.outlinedButtonColors(
//                            containerColor = whiteBg,
//                            contentColor = TextPrimary
//                        )
//                    ) {
//                        Text(
//                            text = "Save Measurements",
//                            fontSize = tokens.bodySmall,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//                }
//            }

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
//                        // Search Sales Order
//                        Column {
//                            FormLabel(text = "Search Sales Order")
//                            FormTextField(
//                                value = searchOrderQuery,
//                                onValueChange = { searchOrderQuery = it },
//                                placeholder = "Search by SO number or institution"
//                            )
//                        }

                        // Select Confirmed Sales Order Dropdown
                        Column {
                            FormLabel(text = "Select Confirmed Sales Order")
                            FormDropdown(
                                value = selectedOrderLabel,
                                expanded = orderDropdownExpanded,
                                onExpandChange = { orderDropdownExpanded = it },
                                options = orderOptionLabels,
                                onOptionSelected = { chosenLabel ->
                                    val chosenIndex = orderOptionLabels.indexOf(chosenLabel)
                                    if (chosenIndex in availableOrders.indices) {
                                        activeOrder = availableOrders[chosenIndex]
                                    }
                                }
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
                                text = activeOrder.status.ifBlank { "-" },
                                bgColor = orderStatusBg,
                                textColor = orderStatusText,
                                showDot = false
                            )
                        }

                        // Info Boxes (Sales Order & Created By / Date)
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
                                        text = activeOrder.salesOrderCode.ifBlank { "-" },
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = activeOrder.institutionName.ifBlank { "-" },
                                        fontSize = tokens.caption,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                        text = "Created By",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = activeOrder.createdByUser.ifBlank { "-" },
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formattedMeasDate,
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Batch Garment Progress Summary Box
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
                                        text = "$batchProgressPercent% Completed",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = title_color
                                    )
                                }

                                // Segmented Progress Bar (guarding against zero weights)
                                val completedFraction = if (requiredCount > 0) {
                                    (measuredGarmentCount.toFloat() / requiredCount.toFloat()).coerceIn(0f, 1f)
                                } else 0f
                                val unavailableFraction = if (requiredCount > 0) {
                                    (unavailableGarmentCount.toFloat() / requiredCount.toFloat()).coerceIn(0f, 1f - completedFraction)
                                } else 0f
                                val pendingFraction = (1f - completedFraction - unavailableFraction).coerceAtLeast(0f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(tokens.extraPadding * 0.6f)
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius))
                                        .background(light_grey)
                                ) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        if (completedFraction > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .weight(completedFraction)
                                                    .background(complete_button_bg)
                                            )
                                        }
                                        if (unavailableFraction > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .weight(unavailableFraction)
                                                    .background(redText)
                                            )
                                        }
                                        if (pendingFraction > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .weight(pendingFraction)
                                                    .background(light_grey)
                                            )
                                        }
                                    }
                                }

                                // Metrics Columns
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    MetricColumn(label = "Required", value = requiredCount.toString(), valueColor = title_color)
                                    MetricColumn(label = "Measured", value = measuredGarmentCount.toString(), valueColor = title_color)
                                    MetricColumn(label = "Pending", value = pendingGarmentCount.toString(), valueColor = title_color)
                                    MetricColumn(label = "Partial", value = partialStudentCount.toString(), valueColor = title_color)
                                    MetricColumn(label = "Unavailable", value = unavailableGarmentCount.toString(), valueColor = redText)
                                }
                            }
                        }
                    }
                }
            }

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

            // Single Selected Batch Section Container
            item {
                when {
                    rosterState.isInitialLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 2f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Primary)
                        }
                    }

                    !rosterState.errorMessage.isNullOrBlank() && batchStudents.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = tokens.screenPadding * 2f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            Text(
                                text = rosterState.errorMessage.orEmpty(),
                                fontSize = tokens.bodySmall,
                                color = redText
                            )
                            Button(
                                onClick = {
                                    viewModel.fetchOrderRoster(
                                        orderId = activeOrder.salesOrderId,
                                        reset = true,
                                        search = ""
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

                    else -> {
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
                                        text = "$batchNumberPrefix - $batchDepartmentTitle",
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                            .background(light_grey)
                                            .padding(horizontal = tokens.extraPadding * 0.8f, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Ref: ${activeOrder.salesOrderCode}",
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
                                        text = "${batchStudents.size} Students · $requiredCount Garments",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "$batchProgressPercent%",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = title_color
                                    )
                                }

                                // Progress Bar
                                DataCardProgressBar(
                                    progress = batchProgressPercent / 100f,
                                    progressColor = complete_button_bg,
                                    trackColor = light_grey,
                                    height = tokens.extraPadding * 0.4f
                                )

                                // Status Chips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                                ) {
                                    StatusBadge(
                                        text = "$measuredStudentCount Measured",
                                        bgColor = greenBg,
                                        textColor = greentext,
                                        showDot = false
                                    )
                                    StatusBadge(
                                        text = "$pendingStudentCount Pending",
                                        bgColor = light_grey,
                                        textColor = TextSecondary,
                                        showDot = false
                                    )
                                    StatusBadge(
                                        text = "$unavailableStudentCount Unavailable",
                                        bgColor = redBg,
                                        textColor = redText,
                                        showDot = false
                                    )
                                }

                                if (isBatchExpanded) {
                                    HorizontalDivider(color = sectionBorder, thickness = 1.dp)

                                    if (filteredStudents.isEmpty()) {
                                        Text(
                                            text = "No students found in this batch.",
                                            fontSize = tokens.bodySmall,
                                            color = TextSecondary
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                                            filteredStudents.forEach { student ->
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
        }
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    valueColor: Color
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
    student: RosterBeneficiaryDto,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val totalGarments = student.assignedGarments.size
    val completedGarments = student.assignedGarments.count { isGarmentMeasured(it) }
    val hasPartial = completedGarments > 0 && completedGarments < totalGarments
    val isUnavailable = student.assignedGarments.isNotEmpty() &&
            student.assignedGarments.all { it.status.equals("Unavailable", ignoreCase = true) }
    val isMeasured = student.isMeasured || (totalGarments > 0 && completedGarments == totalGarments)

    val (statusLabel, statusBg, statusTextCol) = when {
        isMeasured -> Triple("Measured", greenBg, greentext)
        hasPartial -> Triple("In Progress", yellowBg, yellowText)
        isUnavailable -> Triple("Unavailable", redBg, redText)
        else -> Triple("Pending", light_grey, TextSecondary)
    }

    val progressText = "$completedGarments/$totalGarments"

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
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.25f))
                        .background(light_grey)
                        .padding(horizontal = tokens.extraPadding * 0.6f, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${student.rollOrBadgeNumber.ifBlank { student.beneficiaryCode }}",
                        fontSize = tokens.caption,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(tokens.extraPadding * 0.8f))
                Text(
                    text = student.name.ifBlank { "-" },
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color,
                    modifier = Modifier.weight(1f)
                )
                ActionDropdownMenu(
                    icon = Icons.Default.MoreVert,
                    actions = listOf(
                        MenuAction(label = "View Details", onClick = onClick)
                    )
                )
            }

            Text(
                text = "ID: ${student.beneficiaryCode} · ${student.designationOrSection}",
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
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                ) {
                    StatusBadge(
                        text = statusLabel,
                        bgColor = statusBg,
                        textColor = statusTextCol,
                        showDot = false
                    )
                    Text(
                        text = progressText,
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = title_color
                    )
                }
            }
        }
    }
}

private fun resolveBatchOrderBadgeColors(status: String): Pair<Color, Color> {
    return when {
        status.equals("Completed", ignoreCase = true) -> Pair(greenBg, greentext)
        status.equals("Partial", ignoreCase = true) ||
                status.equals("Partially Completed", ignoreCase = true) -> Pair(yellowBg, yellowText)
        status.equals("Unavailable", ignoreCase = true) -> Pair(redBg, redText)
        else -> Pair(light_grey, TextSecondary)
    }
}