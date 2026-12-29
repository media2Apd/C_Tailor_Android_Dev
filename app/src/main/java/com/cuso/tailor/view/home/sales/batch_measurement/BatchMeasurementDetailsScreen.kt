@file:Suppress("unused", "unusedVariable")
package com.cuso.tailor.view.home.sales.batch_measurement

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.BatchMeasurementTrackingDto
import com.cuso.tailor.model.sales.RosterAssignedGarmentDto
import com.cuso.tailor.model.sales.RosterBeneficiaryDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.composable.SheetValue
import com.cuso.tailor.view.home.pdfgenerator.MeasurementReportPdfExporter
import com.cuso.tailor.viewmodel.MeasurementsViewModel
import kotlinx.coroutines.launch

@Composable
fun BatchMeasurementDetailsScreen(
    batchSummary: BatchMeasurementTrackingDto,
    viewModel: MeasurementsViewModel = hiltViewModel(),
    organizationName: String = "",
    organizationAddress: String = "",
    organizationPhone: String = "",
    organizationLogoUrl: String? = null,
    onClose: () -> Unit = {},
    onExportClick: (BatchMeasurementTrackingDto) -> Unit = {},
    onRemeasureOrderClick: (BatchMeasurementTrackingDto, String) -> Unit = { _, _ -> },
    onViewStudentMeasurements: (RosterBeneficiaryDto) -> Unit = {},
    onRemeasureStudentClick: (RosterBeneficiaryDto) -> Unit = {},
    onContinueMeasurementClick: (BatchMeasurementTrackingDto, String) -> Unit = { _, _ -> }
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val rosterState by viewModel.orderRosterState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Export format menu and PDF generation state
    var showExportOptionsMenu by remember { mutableStateOf(false) }
    var isExportingPdf by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    val filterDrawerState = rememberFilterDrawerState()
    var filterSections by remember { mutableStateOf<List<FilterSection>>(emptyList()) }

    // Track expanded/collapsed state per batch group key
    val expandedBatches = remember { mutableStateMapOf<String, Boolean>() }

    // Selected student for viewing measurements in bottom sheet
    var selectedStudentForDetails by remember { mutableStateOf<RosterBeneficiaryDto?>(null) }
    var sheetState by remember { mutableStateOf(SheetValue.Hidden) }

    // Load roster beneficiaries for the selected sales order
    LaunchedEffect(batchSummary.salesOrderId) {
        viewModel.fetchOrderRoster(
            orderId = batchSummary.salesOrderId,
            reset = true,
            search = ""
        )
    }

    // Clear roster state only when explicitly closing this screen, not during forward transitions
    val handleClose: () -> Unit = {
        viewModel.clearOrderRoster()
        onClose()
    }

    // Trigger pagination when scrolling near the end of the list
    val shouldLoadMore by remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && rosterState.hasNextPage && !rosterState.isLoadingMore) {
            viewModel.loadMoreOrderRoster(batchSummary.salesOrderId)
        }
    }

    // Build dynamic filter options from loaded beneficiaries
    val dynamicFilterSections = remember(rosterState.beneficiaries, filterSections) {
        val departments: List<String> = rosterState.beneficiaries
            .mapNotNull { it.department.takeIf { d -> d.isNotBlank() } }
            .distinct()
        val genders: List<String> = rosterState.beneficiaries
            .mapNotNull { it.gender.takeIf { g -> g.isNotBlank() } }
            .distinct()

        val selectedDepartments: Set<String> = filterSections.find { it.title == "Department" }
            ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
        val selectedStatuses: Set<String> = filterSections.find { it.title == "Status" }
            ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
        val selectedGenders: Set<String> = filterSections.find { it.title == "Gender" }
            ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()

        listOf(
            FilterSection(
                title = "Status",
                options = listOf("Completed", "Partially Completed", "Re-meas. Pending", "Unavailable", "Pending").map {
                    FilterOption(id = it, label = it, isSelected = selectedStatuses.contains(it))
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Department",
                options = departments.map {
                    FilterOption(id = it, label = it, isSelected = selectedDepartments.contains(it))
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Gender",
                options = genders.map {
                    FilterOption(id = it, label = it, isSelected = selectedGenders.contains(it))
                },
                isMultiSelect = true
            )
        ).filter { it.options.isNotEmpty() }
    }

    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    // Apply local attribute filters on top of API search results
    val filteredBeneficiaries = remember(rosterState.beneficiaries, filterSections) {
        val selectedStatuses: List<String> = filterSections.find { it.title == "Status" }
            ?.options?.filter { it.isSelected }?.map { it.id } ?: emptyList()
        val selectedDepartments: List<String> = filterSections.find { it.title == "Department" }
            ?.options?.filter { it.isSelected }?.map { it.id } ?: emptyList()
        val selectedGenders: List<String> = filterSections.find { it.title == "Gender" }
            ?.options?.filter { it.isSelected }?.map { it.id } ?: emptyList()

        rosterState.beneficiaries.filter { student ->
            val studentStatus = resolveStudentStatus(student).text
            val matchesStatus = selectedStatuses.isEmpty() || selectedStatuses.contains(studentStatus)
            val matchesDept = selectedDepartments.isEmpty() || selectedDepartments.contains(student.department)
            val matchesGender = selectedGenders.isEmpty() || selectedGenders.contains(student.gender)
            matchesStatus && matchesDept && matchesGender
        }
    }

    // Group beneficiaries by department and section into batches
    val groupedBatches = remember(filteredBeneficiaries) {
        filteredBeneficiaries.groupBy { student ->
            listOf(student.department, student.designationOrSection)
                .filter { it.isNotBlank() }
                .joinToString(" - ")
                .ifBlank { "General Batch" }
        }.entries.toList()
    }

    // Compute quantity-level summary metrics from API responses
    val allGarments: List<RosterAssignedGarmentDto> = remember(rosterState.beneficiaries) {
        rosterState.beneficiaries.flatMap { it.assignedGarments }
    }
    val totalStudentsCount = if (rosterState.totalStudents > 0) {
        rosterState.totalStudents
    } else {
        batchSummary.studentsCount
    }
    // Calculate total allocated quantity across all assigned garments
    val totalQuantityCount = remember(allGarments, batchSummary.garmentsCount) {
        if (allGarments.isNotEmpty()) {
            allGarments.sumOf { it.allocatedQuantity.coerceAtLeast(1) }
        } else {
            batchSummary.garmentsCount.coerceAtLeast(0)
        }
    }
    val completedQuantityCount = remember(allGarments) {
        allGarments
            .filter { isGarmentMeasured(it) }
            .sumOf { it.allocatedQuantity.coerceAtLeast(1) }
    }
    val pendingQuantityCount = remember(totalQuantityCount, completedQuantityCount) {
        (totalQuantityCount - completedQuantityCount).coerceAtLeast(0)
    }
    val unavailableQuantityCount = remember(allGarments) {
        allGarments
            .filter { it.status.equals("Unavailable", ignoreCase = true) }
            .sumOf { it.allocatedQuantity.coerceAtLeast(1) }
    }
    val remeasurementCount = remember(allGarments) {
        allGarments
            .filter { it.hasAlteration || it.status.contains("Re-meas", ignoreCase = true) }
            .sumOf { it.allocatedQuantity.coerceAtLeast(1) }
    }

    val overallPercent = remember(completedQuantityCount, totalQuantityCount, batchSummary.progressPercentage) {
        if (totalQuantityCount > 0 && allGarments.isNotEmpty()) {
            ((completedQuantityCount.toFloat() / totalQuantityCount.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else {
            batchSummary.progressPercentage.coerceIn(0, 100)
        }
    }

    val formattedMeasDate = remember(batchSummary.measDate) {
        viewModel.formatMeasuredDate(batchSummary.measDate)
    }
    val latestUpdatedIso = remember(rosterState.beneficiaries, batchSummary.measDate) {
        rosterState.beneficiaries.maxOfOrNull { it.updatedAt } ?: batchSummary.measDate
    }
    val formattedLastUpdated = remember(latestUpdatedIso) {
        viewModel.formatMeasuredDate(latestUpdatedIso)
    }
    val (headerBadgeBg, headerBadgeText, overallProgressColor) = resolveOrderStatusStyle(batchSummary.status)
// Select the first pending/unmeasured batch so completing Batch 1 automatically targets Batch 2
    val defaultSection = remember(groupedBatches) {
        val pendingBatch = groupedBatches.firstOrNull { (_, students) ->
            students.any { s -> !s.isMeasured && s.assignedGarments.any { !isGarmentMeasured(it) } }
        } ?: groupedBatches.firstOrNull()
        pendingBatch?.value?.firstOrNull()?.designationOrSection.orEmpty()
    }

    // Show "Re-measurement" for Partial/Completed orders and "Measurement" for Pending orders
    val isPartialOrCompleted = remember(batchSummary.status) {
        batchSummary.status.equals("Partial", ignoreCase = true) ||
                batchSummary.status.equals("Partially Completed", ignoreCase = true) ||
                batchSummary.status.equals("Completed", ignoreCase = true)
    }
    val actionButtonLabel = if (isPartialOrCompleted) "Edit measurement" else "Measurement"
    val actionButtonIcon = if (isPartialOrCompleted) Icons.Default.Refresh else Icons.Default.Straighten

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Measurement Details",
                subtitle = batchSummary.salesOrderCode,
                onClose = handleClose
            )

            HorizontalDivider(thickness = 1.dp, color = sectionBorder)

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                // 1. Institution Header & Action Card
                item {
                    val shape = RoundedCornerShape(tokens.cardCornerRadius)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(whiteBg)
                            .border(1.dp, sectionBorder, shape)
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = batchSummary.institutionName.ifBlank { "-" },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = tokens.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                Text(
                                    text = "${batchSummary.salesOrderCode} · Date: $formattedMeasDate",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                            }

                            Spacer(Modifier.width(tokens.extraPadding))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusBadge(
                                    text = batchSummary.status.ifBlank { "-" },
                                    bgColor = headerBadgeBg,
                                    textColor = headerBadgeText,
                                    showDot = false
                                )
                                // Helper to trigger PDF export for With Fields or Without Fields
                                val triggerPdfExport: (Boolean) -> Unit = { includeFields ->
                                    showExportOptionsMenu = false
                                    if (!isExportingPdf) {
                                        isExportingPdf = true
                                        coroutineScope.launch {
                                            val result = MeasurementReportPdfExporter.exportToDownloads(
                                                context = context,
                                                includeFields = includeFields,
                                                batchSummary = batchSummary,
                                                beneficiaries = rosterState.beneficiaries,
                                                formattedSoDate = formattedMeasDate,
                                                organizationName = organizationName,
                                                organizationAddress = organizationAddress,
                                                organizationPhone = organizationPhone,
                                                organizationLogoUrl = organizationLogoUrl
                                            )
                                            isExportingPdf = false
                                            result.onSuccess { fileName ->
                                                DynamicIslandManager.showSuccess("Saved PDF: $fileName")
                                            }.onFailure { err ->
                                                DynamicIslandManager.showError(
                                                    err.message ?: "Failed to export measurement PDF"
                                                )
                                            }
                                        }
                                    }
                                }

                                ActionDropdownMenu(
                                    actions = listOf(
                                        MenuAction(
                                            label = "Export",
                                            icon = Icons.Default.FileDownload,
                                            onClick = { showExportOptionsMenu = true }
                                        ),
                                        MenuAction(
                                            label = actionButtonLabel,
                                            icon = actionButtonIcon,
                                            onClick = { onRemeasureOrderClick(batchSummary, defaultSection) }
                                        )
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                // Keep existing Export button design unchanged
                                OutlinedButton(
                                    onClick = {
                                        onExportClick(batchSummary)
                                        showExportOptionsMenu = true
                                    },
                                    enabled = !isExportingPdf,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(tokens.buttonHeight),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                                    border = BorderStroke(1.dp, sectionBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = whiteBg,
                                        contentColor = title_color
                                    ),
                                    contentPadding = PaddingValues(horizontal = tokens.extraPadding)
                                ) {
                                    if (isExportingPdf) {
                                        CircularProgressIndicator(
                                            color = Primary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(tokens.iconSize)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.FileDownload,
                                            contentDescription = null,
                                            modifier = Modifier.size(tokens.iconSize)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isExportingPdf) "Exporting..." else "Export",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Export format selection popup matching the sheet format menu
                                MaterialTheme(
                                    shapes = MaterialTheme.shapes.copy(
                                        extraSmall = RoundedCornerShape(tokens.cardCornerRadius)
                                    )
                                ) {
                                    DropdownMenu(
                                        expanded = showExportOptionsMenu,
                                        onDismissRequest = { showExportOptionsMenu = false },
                                        modifier = Modifier
                                            .width(260.dp)
                                            .background(whiteBg)
                                            .border(
                                                1.dp,
                                                sectionBorder,
                                                RoundedCornerShape(tokens.cardCornerRadius)
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = tokens.screenPadding,
                                                    vertical = tokens.extraPadding * 0.8f
                                                ),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Export Measurement",
                                                fontSize = tokens.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = title_color
                                            )
                                            Text(
                                                text = "Choose your preferred sheet format",
                                                fontSize = tokens.label,
                                                color = TextSecondary
                                            )
                                        }

                                        HorizontalDivider(thickness = 1.dp, color = grey_border)

                                        ExportFormatOptionRow(
                                            title = "With Fields",
                                            subtitle = "Field names, Size & Used rows",
                                            icon = Icons.Default.Description,
                                            iconBgColor = yellowBg,
                                            iconTint = yellowText,
                                            onClick = {
                                                showExportOptionsMenu = false
                                                if (!isExportingPdf) {
                                                    isExportingPdf = true
                                                    coroutineScope.launch {
                                                        val result = MeasurementReportPdfExporter.exportToDownloads(
                                                            context = context,
                                                            includeFields = true,
                                                            batchSummary = batchSummary,
                                                            beneficiaries = rosterState.beneficiaries,
                                                            formattedSoDate = formattedMeasDate,
                                                            organizationName = organizationName,
                                                            organizationAddress = organizationAddress,
                                                            organizationPhone = organizationPhone,
                                                            organizationLogoUrl = organizationLogoUrl
                                                        )
                                                        isExportingPdf = false
                                                        result.onSuccess { fileName ->
                                                            DynamicIslandManager.showSuccess("Saved PDF: $fileName")
                                                        }.onFailure { err ->
                                                            DynamicIslandManager.showError(
                                                                err.message ?: "Failed to export PDF"
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        )

                                        ExportFormatOptionRow(
                                            title = "Without Fields",
                                            subtitle = "Only Size & Used rows",
                                            icon = Icons.Default.FileDownload,
                                            iconBgColor = Primary_background,
                                            iconTint = TextSecondary,
                                            onClick = {
                                                showExportOptionsMenu = false
                                                if (!isExportingPdf) {
                                                    isExportingPdf = true
                                                    coroutineScope.launch {
                                                        val result = MeasurementReportPdfExporter.exportToDownloads(
                                                            context = context,
                                                            includeFields = false,
                                                            batchSummary = batchSummary,
                                                            beneficiaries = rosterState.beneficiaries,
                                                            formattedSoDate = formattedMeasDate,
                                                            organizationName = organizationName,
                                                            organizationAddress = organizationAddress,
                                                            organizationPhone = organizationPhone,
                                                            organizationLogoUrl = organizationLogoUrl
                                                        )
                                                        isExportingPdf = false
                                                        result.onSuccess { fileName ->
                                                            DynamicIslandManager.showSuccess("Saved PDF: $fileName")
                                                        }.onFailure { err ->
                                                            DynamicIslandManager.showError(
                                                                err.message ?: "Failed to export PDF"
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // Primary action button: "Measurement" when Pending, "Re-measurement" when Partial/Completed
                            Button(
                                onClick = { onRemeasureOrderClick(batchSummary, defaultSection) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(tokens.buttonHeight),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = whiteBg
                                ),
                                contentPadding = PaddingValues(horizontal = tokens.extraPadding)
                            ) {
                                Icon(
                                    imageVector = actionButtonIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(tokens.iconSize)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = actionButtonLabel,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 2. Order Information Card
                item {
                    val shape = RoundedCornerShape(tokens.cardCornerRadius)
                    val reconciliation = rosterState.reconciliation
                    val rosterStatusText = reconciliation?.rosterStatus
                        ?.replace("_", " ")
                        ?.takeIf { it.isNotBlank() } ?: "-"
                    val reconciliationState = when {
                        reconciliation == null -> "-"
                        reconciliation.isAllMatched -> "All Matched"
                        else -> "Mismatch Found"
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(whiteBg)
                            .border(1.dp, sectionBorder, shape)
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Order Information",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "Read-Only",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            InfoPairColumn(
                                label = "Sales Order",
                                value = batchSummary.salesOrderCode.ifBlank { "-" },
                                modifier = Modifier.weight(1f)
                            )
                            InfoPairColumn(
                                label = "Roster Status",
                                value = rosterStatusText,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            InfoPairColumn(
                                label = "Measurement Date",
                                value = formattedMeasDate,
                                modifier = Modifier.weight(1f)
                            )
                            InfoPairColumn(
                                label = "Created By",
                                value = batchSummary.createdByUser.ifBlank { "-" },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            InfoPairColumn(
                                label = "Garment Lines",
                                value = "${reconciliation?.lines?.size ?: 0}",
                                modifier = Modifier.weight(1f)
                            )
                            InfoPairColumn(
                                label = "Reconciliation",
                                value = reconciliationState,
                                modifier = Modifier.weight(1f)
                            )
                        }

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
                                .padding(horizontal = tokens.extraPadding, vertical = tokens.extraPadding * 0.8f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Last Updated",
                                fontSize = tokens.caption,
                                color = TextSecondary
                            )
                            Text(
                                text = formattedLastUpdated,
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = title_color
                            )
                        }
                    }
                }

                // 3. Summary Metrics Grid & Overall Completion Card
                item {
                    val shape = RoundedCornerShape(tokens.cardCornerRadius)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(whiteBg)
                            .border(1.dp, sectionBorder, shape)
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                        ) {
                            MetricTile(
                                label = "Students",
                                value = totalStudentsCount.toString(),
                                valueColor = title_color,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "Quantity",
                                value = totalQuantityCount.toString(),
                                valueColor = title_color,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "Completed",
                                value = completedQuantityCount.toString(),
                                valueColor = greentext,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                        ) {
                            MetricTile(
                                label = "Pending",
                                value = pendingQuantityCount.toString(),
                                valueColor = title_color,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "Unavailable",
                                value = unavailableQuantityCount.toString(),
                                valueColor = redText,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "Re-meas.",
                                value = remeasurementCount.toString(),
                                valueColor = orangeText,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Overall Completion",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "$completedQuantityCount / $totalQuantityCount ($overallPercent%)",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                            }

                            DataCardProgressBar(
                                progress = overallPercent / 100f,
                                progressColor = overallProgressColor,
                                trackColor = light_grey,
                                height = tokens.extraPadding * 0.6f
                            )
                        }
                    }
                }

                // 4. Full-width Search & Filter Bar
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
                                viewModel.onRosterSearchChanged(
                                    orderId = batchSummary.salesOrderId,
                                    query = query
                                )
                            },
                            placeholder = "Search Student Name or ID...",
                            filterCount = activeFilterCount,
                            onFilterClick = { filterDrawerState.open() }
                        )
                    }
                }

                // 5. Loading / Error / Empty / Grouped Batch Cards
                when {
                    rosterState.isInitialLoading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = tokens.screenPadding * 2f),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Primary)
                            }
                        }
                    }

                    !rosterState.errorMessage.isNullOrBlank() && rosterState.beneficiaries.isEmpty() -> {
                        item {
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
                                            orderId = batchSummary.salesOrderId,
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

                    groupedBatches.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = tokens.screenPadding * 2f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No students found in this roster.",
                                    fontSize = tokens.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    else -> {
                        items(
                            items = groupedBatches,
                            key = { it.key }
                        ) { (groupName, students) ->
                            val batchIndex = groupedBatches.indexOfFirst { it.key == groupName } + 1
                            val isExpanded = expandedBatches.getOrPut(groupName) { true }

                            val batchSection = students.firstOrNull()?.designationOrSection.orEmpty()
                            BatchGroupAccordionCard(
                                batchNumber = batchIndex,
                                groupTitle = groupName,
                                students = students,
                                isExpanded = isExpanded,
                                onToggleExpand = { expandedBatches[groupName] = !isExpanded },
                                onOpenBatchClick = {
                                    onRemeasureOrderClick(batchSummary, batchSection)
                                },
                                onViewStudentMeasurements = { student ->
                                    // Open bottom sheet only; do not navigate away
                                    selectedStudentForDetails = student
                                    sheetState = SheetValue.Expanded
                                },
                                onRemeasureStudentClick = onRemeasureStudentClick
                            )
                        }

                        if (rosterState.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = tokens.extraPadding),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Primary,
                                        modifier = Modifier.size(tokens.iconSize * 1.3f),
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Bottom Footer Continue Measurement Card
                item {
                    val shape = RoundedCornerShape(tokens.cardCornerRadius)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(whiteBg)
                            .border(1.dp, sectionBorder, shape)
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Text(
                            text = "Measurement QC records remain separate and reference the specific revision checked.",
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )

                        Button(
                            onClick = { onContinueMeasurementClick(batchSummary, defaultSection) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tokens.buttonHeight),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = whiteBg
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Continue Measurement",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Slide-in Filter Drawer for filtering students by Status, Department, or Gender
        FilterDrawer(
            state = filterDrawerState,
            title = "Filter Roster",
            sections = dynamicFilterSections,
            onApply = { updatedSections -> filterSections = updatedSections },
            onClearAll = { filterSections = emptyList() }
        )

        // SmoothBottomSheet for viewing student measurement details
        if (selectedStudentForDetails != null) {
            val student = selectedStudentForDetails!!
            val (badgeText, badgeBg, badgeTextCol, _) = resolveStudentStatus(student)
            val completedGarments = student.assignedGarments.count { isGarmentMeasured(it) }
            val totalGarments = student.assignedGarments.size
            var selectedGarmentFilterId by remember(student.id) { mutableStateOf<String?>(null) }

            SmoothBottomSheet(
                state = sheetState,
                onStateChange = { sheetState = it },
                onDismissRequest = {
                    sheetState = SheetValue.Hidden
                    selectedStudentForDetails = null
                },
                dragCloseEnabled = true,
                scrollableContent = true,
                expandedFraction = 0.70f,
                collapsedFraction = 0.55f,
                headerContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, grey_border, RoundedCornerShape(6.dp))
                                .background(Primary_background)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = student.beneficiaryCode.ifBlank { student.rollOrBadgeNumber.ifBlank { "STU" } },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                        }

                        Text(
                            text = student.name.ifBlank { "" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = title_color,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    // Status Badge and Garments count row
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = badgeTextCol,
                            modifier = Modifier.size(tokens.iconSize * 0.8f)
                        )
                        Text(
                            text = "$badgeText · $completedGarments/$totalGarments Garments",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeTextCol
                        )
                    }

                    // Batch, Order & Section Subtitle
                    val subtitleParts = listOfNotNull(
                        student.department.takeIf { it.isNotBlank() },
                        student.designationOrSection.takeIf { it.isNotBlank() },
                        batchSummary.salesOrderCode.takeIf { it.isNotBlank() }
                    )
                    Text(
                        text = subtitleParts.joinToString(" · "),
                        fontSize = tokens.caption,
                        color = TextSecondary
                    )

                    // Filter tabs for garments reusing SettingsTabs
                    if (student.assignedGarments.isNotEmpty()) {
                        val hasMultipleGarments = student.assignedGarments.size > 1
                        val garmentTabs = remember(student.assignedGarments, totalGarments) {
                            buildList {
                                // Show "All Garments" tab only when more than 1 garment is assigned
                                if (hasMultipleGarments) {
                                    add(TabItem(label = "All Garments", badge = totalGarments.toString()))
                                }
                                student.assignedGarments.forEach { garment ->
                                    add(TabItem(label = garment.garmentName.ifBlank { "Garment" }))
                                }
                            }
                        }

                        val selectedTabIndex = if (hasMultipleGarments) {
                            if (selectedGarmentFilterId == null) {
                                0
                            } else {
                                val index = student.assignedGarments.indexOfFirst { it.id == selectedGarmentFilterId }
                                if (index >= 0) index + 1 else 0
                            }
                        } else {
                            0
                        }

                        val tabCornerRadius = tokens.cardCornerRadius * 0.45f
                        SettingsTabs(
                            tabs = garmentTabs,
                            selectedIndex = selectedTabIndex,
                            onTabSelected = { index ->
                                selectedGarmentFilterId = if (hasMultipleGarments) {
                                    if (index == 0) null else student.assignedGarments.getOrNull(index - 1)?.id
                                } else {
                                    student.assignedGarments.getOrNull(index)?.id
                                }
                            }
                        )
                    }

                    // List of Garment measurement cards
                    val visibleGarments = if (selectedGarmentFilterId == null) {
                        student.assignedGarments
                    } else {
                        student.assignedGarments.filter { it.id == selectedGarmentFilterId }
                    }

                    visibleGarments.forEach { garment ->
                        val garmentCardShape = RoundedCornerShape(tokens.cardCornerRadius)
                        val formattedDate = viewModel.formatMeasuredDate(
                            student.measuredAt.takeIf { it.isNotBlank() } ?: student.updatedAt
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(garmentCardShape)
                                .background(whiteBg)
                                .border(1.dp, sectionBorder, garmentCardShape)
                                .padding(tokens.screenPadding),
                            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            // Garment Header Info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = garment.garmentName.ifBlank { "Garment" },
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "Qty: ${garment.allocatedQuantity.coerceAtLeast(1)} pcs",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Text(
                                text = "Recorded at $formattedDate",
                                fontSize = tokens.caption,
                                color = mutedText
                            )

                            // Sizing Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                                    .background(yellowBg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (!garment.standardSize.isNullOrBlank()) {
                                        "Standard Size - ${garment.standardSize}"
                                    } else {
                                        "Individual Measurement"
                                    },
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = yellowText
                                )
                            }

                            // 2-Column Measurement Tiles Grid
                            if (garment.measurements.isNotEmpty()) {
                                garment.measurements.chunked(2).forEach { rowFields ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                                    ) {
                                        rowFields.forEach { field ->
                                            MeasurementDetailTile(
                                                modifier = Modifier.weight(1f),
                                                label = field.fieldName,
                                                value = field.targetValue

                                            )
                                        }
                                        if (rowFields.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else if (!garment.standardSize.isNullOrBlank()) {
                                Text(
                                    text = "Standard size template assigned: ${garment.standardSize}",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                            }

                            // Notes Section
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                    .background(Primary_background)
                                    .padding(tokens.extraPadding),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Notes,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(tokens.iconSize * 0.8f)
                                )
                                Text(
                                    text = "Fit Note: Measurement recorded for ${garment.garmentName.ifBlank { "garment" }}.",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Request Re-measurement CTA Button
                    Button(
                        onClick = {
                            sheetState = SheetValue.Hidden
                            selectedStudentForDetails = null
                            onRemeasureStudentClick(student)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = whiteBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Edit measurement",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BatchGroupAccordionCard(
    batchNumber: Int,
    groupTitle: String,
    students: List<RosterBeneficiaryDto>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenBatchClick: () -> Unit,
    onViewStudentMeasurements: (RosterBeneficiaryDto) -> Unit,
    onRemeasureStudentClick: (RosterBeneficiaryDto) -> Unit
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "batchChevronRotation"
    )

    // Take the maximum garments a student has in this batch instead of adding across students
    val groupGarmentsTotal = remember(students) {
        students.maxOfOrNull { it.assignedGarments.size } ?: 0
    }
    val groupCompletedTotal = remember(students, groupGarmentsTotal) {
        if (students.isEmpty() || groupGarmentsTotal == 0) 0
        else {
            val allCompleted = students.all { s ->
                s.assignedGarments.isNotEmpty() && s.assignedGarments.all { isGarmentMeasured(it) }
            }
            if (allCompleted) {
                groupGarmentsTotal
            } else {
                (0 until groupGarmentsTotal).count { index ->
                    students.all { s ->
                        val garment = s.assignedGarments.getOrNull(index)
                        garment != null && isGarmentMeasured(garment)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(whiteBg)
            .border(1.dp, sectionBorder, shape)
            .padding(tokens.screenPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpand() },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Batch ${batchNumber.toString().padStart(2, '0')} - $groupTitle",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${students.size} Students · $groupGarmentsTotal Garments · $groupCompletedTotal Completed",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Toggle batch",
                tint = TextSecondary,
                modifier = Modifier
                    .size(tokens.iconSize)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier.padding(top = tokens.extraPadding),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                // Button to open only this batch inside BatchMeasurementsScreen
                val isBatchCompletedOrPartial = remember(students) {
                    students.any { s -> s.assignedGarments.any { isGarmentMeasured(it) } }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                        .background(primary_light)
                        .clickable { onOpenBatchClick() }
                        .padding(vertical = tokens.extraPadding * 0.6f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBatchCompletedOrPartial) {
                            "Edit measurement ($groupTitle)"
                        } else {
                            "Measurement ($groupTitle)"
                        },
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
                }

                students.forEach { student ->
                    val studentShape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)
                    val totalGarments = student.assignedGarments.size
                    val completedGarments = student.assignedGarments.count { isGarmentMeasured(it) }
                    val progress = if (totalGarments > 0) {
                        (completedGarments.toFloat() / totalGarments.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    val (badgeText, badgeBg, badgeTextCol, barColor) = resolveStudentStatus(student)

                    DataCard(
                        item = student,
                        modifier = Modifier
                            .clip(studentShape)
                            .border(1.dp, grey_border, studentShape),
                        title = student.name.ifBlank { "-" },
                        subtitle = "${student.beneficiaryCode} · $totalGarments garments",
                        topBadgeText = badgeText,
                        topBadgeBgColor = badgeBg,
                        topBadgeTextColor = badgeTextCol,
                        topBadgeShowDot = false,
                        topBadgeInline = true,
                        onClick = { onViewStudentMeasurements(it) },
                        content = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    DataCardProgressBar(
                                        progress = progress,
                                        progressColor = barColor,
                                        trackColor = light_grey,
                                        height = tokens.extraPadding * 0.6f
                                    )
                                }
                                Text(
                                    text = "$completedGarments/$totalGarments",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = title_color
                                )
                            }

                            Spacer(Modifier.height(tokens.extraPadding))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View Measurements",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = Primary,
                                    modifier = Modifier.clickable {
                                        onViewStudentMeasurements(student)
                                    }
                                )

                                // Show "Re-measurement" if student measurements are Partial/Completed, otherwise "Measurement"
                                val studentActionLabel = if (
                                    badgeText == "Completed" ||
                                    badgeText == "Partially Completed" ||
                                    badgeText == "Re-meas. Pending"
                                ) {
                                    "Re-measurement"
                                } else {
                                    "Measurement"
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                        .border(
                                            1.dp,
                                            sectionBorder,
                                            RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
                                        )
                                        .background(whiteBg)
                                        .clickable { onRemeasureStudentClick(student) }
                                        .padding(
                                            horizontal = tokens.extraPadding,
                                            vertical = tokens.extraPadding * 0.4f
                                        )
                                ) {
                                    Text(
                                        text = studentActionLabel,
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = title_color
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoPairColumn(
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
            fontSize = tokens.caption,
            color = TextSecondary
        )
        Text(
            text = value,
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            color = title_color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Primary_background)
            .border(1.dp, grey_border, shape)
            .padding(tokens.extraPadding),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = tokens.label,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = tokens.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

private data class StudentBadgeStyle(
    val text: String,
    val bgColor: Color,
    val textColor: Color,
    val progressColor: Color
)

/**
 * Checks whether an assigned garment has valid recorded measurements or a standard size assigned.
 */
fun isGarmentMeasured(garment: RosterAssignedGarmentDto): Boolean {
    return garment.status.equals("Completed", ignoreCase = true) ||
            garment.measurements.any { it.targetValue > 0.0 } ||
            !garment.standardSize.isNullOrBlank()
}

/**
 * Resolves badge label and theme colors for a beneficiary based on assigned garment statuses.
 */
private fun resolveStudentStatus(student: RosterBeneficiaryDto): StudentBadgeStyle {
    val garments = student.assignedGarments
    if (garments.isEmpty()) {
        return if (student.isMeasured) {
            StudentBadgeStyle("Completed", greenBg, greentext, complete_button_bg)
        } else {
            StudentBadgeStyle("Pending", light_grey, TextSecondary, mutedText)
        }
    }

    val allCompleted = garments.all { isGarmentMeasured(it) }
    val hasRemeasure = garments.any { it.hasAlteration || it.status.contains("Re-meas", ignoreCase = true) }
    val allUnavailable = garments.all { it.status.equals("Unavailable", ignoreCase = true) }
    val someCompleted = garments.any { isGarmentMeasured(it) }

    return when {
        allCompleted || student.isMeasured ->
            StudentBadgeStyle("Completed", greenBg, greentext, complete_button_bg)
        hasRemeasure ->
            StudentBadgeStyle("Re-meas. Pending", yellowBg, yellowText, orangeText)
        allUnavailable ->
            StudentBadgeStyle("Unavailable", redBg, redText, redText)
        someCompleted ->
            StudentBadgeStyle("Partially Completed", yellowBg, yellowText, orangeText)
        else ->
            StudentBadgeStyle("Pending", light_grey, TextSecondary, mutedText)
    }
}

@Composable
private fun MeasurementDetailTile(
    modifier: Modifier = Modifier,
    label: String,
    value: Double,
    unit: String = "in"
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Primary_background)
            .border(1.dp, grey_border, shape)
            .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 0.8f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = tokens.caption,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (value % 1.0 == 0.0) "${value.toInt()}.0 $unit" else "$value $unit",
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = title_color
        )
    }
}

/**
 * Renders a single export format option row inside the Export Measurement menu.
 */
@Composable
private fun ExportFormatOptionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 0.9f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(tokens.iconSize)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = title_color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = tokens.label,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.Default.FileDownload,
            contentDescription = null,
            tint = mutedText,
            modifier = Modifier.size(tokens.iconSize * 0.9f)
        )
    }
}

/**
 * Resolves badge and progress bar theme colors for the overall order status.
 */
private fun resolveOrderStatusStyle(status: String): Triple<Color, Color, Color> {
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