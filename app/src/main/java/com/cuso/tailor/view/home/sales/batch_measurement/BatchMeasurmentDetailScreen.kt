@file:Suppress("unused","SpellCheckingInspection","AssignedValueIsNeverRead")

package com.cuso.tailor.view.home.sales.batch_measurement

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.BatchMeasurementTrackingDto
import com.cuso.tailor.model.sales.BulkMeasurementEntryRequest
import com.cuso.tailor.model.sales.BulkMeasurementFieldInput
import com.cuso.tailor.model.sales.BulkMeasurementsRequest
import com.cuso.tailor.model.sales.RosterAssignedGarmentDto
import com.cuso.tailor.model.sales.RosterBeneficiaryDto
import com.cuso.tailor.model.settings.GarmentStyleItem
import com.cuso.tailor.model.settings.StyleMeasurementFieldEntry
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.viewmodel.BulkMeasurementSaveState
import com.cuso.tailor.viewmodel.MeasurementsViewModel
import com.cuso.tailor.viewmodel.SettingsViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import com.cuso.tailor.R
private data class StudentFieldUiItem(
    val fieldId: String,
    val fieldName: String,
    val label: String,
    val unit: String,
    val isRequired: Boolean,
    val defaultValue: String
)

@SuppressLint("UnrememberedMutableState")
@Composable
fun StudentMeasurementDetailScreen(
    student: RosterBeneficiaryDto,
    batchSummary: BatchMeasurementTrackingDto? = null,
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    measurementsViewModel: MeasurementsViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onMarkUnavailable: (RosterBeneficiaryDto) -> Unit = {},
    onSaveMeasurement: (
        garment: RosterAssignedGarmentDto,
        values: Map<String, String>,
        unit: String,
        remarks: String
    ) -> Unit = { _, _, _, _ -> }
) {
    val tokens = LocalAppTokens.current
    val rosterState by measurementsViewModel.orderRosterState.collectAsStateWithLifecycle()
    val orderId = remember(student.salesOrderId, batchSummary?.salesOrderId) {
        student.salesOrderId.ifBlank { batchSummary?.salesOrderId.orEmpty() }
    }

    // Fetch order roster whenever the screen opens so garment names and garmentCategoryId are always fresh
    LaunchedEffect(orderId) {
        if (orderId.isNotBlank()) {
            measurementsViewModel.fetchOrderRoster(
                orderId = orderId,
                reset = true,
                search = ""
            )
        }
    }

    // Resolve the latest student record and reconciliation lines from fetchOrderRoster
    val activeStudent = remember(rosterState.beneficiaries, student) {
        rosterState.beneficiaries.find { it.id == student.id } ?: student
    }
    val garments: List<RosterAssignedGarmentDto> = remember(
        activeStudent,
        rosterState.reconciliation
    ) {
        val reconciliationLines = rosterState.reconciliation?.lines.orEmpty()
        val assigned = activeStudent.assignedGarments

        if (assigned.isNotEmpty()) {
            assigned.map { garment ->
                val matchedLine = reconciliationLines.find {
                    it.salesOrderItemId == garment.salesOrderItemId
                }
                garment.copy(
                    garmentCategoryId = garment.garmentCategoryId.ifBlank {
                        matchedLine?.garmentCategoryId.orEmpty()
                    },
                    garmentName = garment.garmentName.ifBlank {
                        matchedLine?.garmentName.orEmpty()
                    }
                )
            }
        } else {
            reconciliationLines.map { line ->
                RosterAssignedGarmentDto(
                    id = line.salesOrderItemId,
                    salesOrderItemId = line.salesOrderItemId,
                    garmentCategoryId = line.garmentCategoryId,
                    garmentName = line.garmentName,
                    allocatedQuantity = line.allocatedQuantity,
                    status = if (activeStudent.isMeasured) "Completed" else "Pending"
                )
            }
        }
    }

    var selectedGarmentIndex by remember(student.id) { mutableIntStateOf(0) }
    var remarks by remember(student.id) { mutableStateOf("") }

    // Holds typed measurement values and field metadata per garment key across tab switches
    val measurementValuesByGarment = remember(student.id) {
        mutableStateMapOf<String, SnapshotStateMap<String, String>>()
    }
    val fieldsByGarmentKey = remember(student.id) {
        mutableStateMapOf<String, List<StudentFieldUiItem>>()
    }
    val bulkSaveState by measurementsViewModel.bulkSaveState.collectAsStateWithLifecycle()
    val isSavingMeasurements = bulkSaveState is BulkMeasurementSaveState.Loading

    val safeGarmentIndex = selectedGarmentIndex.coerceIn(0, (garments.size - 1).coerceAtLeast(0))
    val currentGarment: RosterAssignedGarmentDto? = garments.getOrNull(safeGarmentIndex)
    val garmentCategoryId = currentGarment?.garmentCategoryId.orEmpty()

    // Lock measurements only when status is In Production and the student is already measured
    val isInProduction = remember(
        rosterState.reconciliation?.rosterStatus,
        batchSummary?.status,
        activeStudent.status,
        activeStudent.isMeasured
    ) {
        val statuses = listOfNotNull(
            rosterState.reconciliation?.rosterStatus,
            batchSummary?.status,
            activeStudent.status
        )
        val hasProductionStatus = statuses.any { rawStatus ->
            val clean = rawStatus.replace("_", " ").trim()
            clean.equals("In Production", ignoreCase = true) || clean.contains("Production", ignoreCase = true)
        }
        hasProductionStatus && activeStudent.isMeasured
    }

    // Observe garment category view-one detail from SettingsViewModel
    val styleDetail by settingsViewModel.selectedStyleDetail.collectAsStateWithLifecycle()
    val isLoadingStyleDetail by settingsViewModel.isLoadingStyleDetail.collectAsStateWithLifecycle()
    val styleError by settingsViewModel.errorMessage.collectAsStateWithLifecycle()

    // Cache loaded category details by ID so tab titles remain available across tab switches
    val categoryDetailsById = remember(student.id) {
        mutableStateMapOf<String, GarmentStyleItem>()
    }
    LaunchedEffect(styleDetail) {
        styleDetail?.let { detail ->
            if (detail.id.isNotBlank()) {
                categoryDetailsById[detail.id] = detail
            }
        }
    }

    // Fetch garment category fields whenever the selected garment's garmentCategoryId changes
    LaunchedEffect(garmentCategoryId) {
        if (garmentCategoryId.isNotBlank()) {
            settingsViewModel.clearSelectedStyleDetail()
            settingsViewModel.fetchGarmentCategoryById(garmentCategoryId)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            settingsViewModel.clearSelectedStyleDetail()
        }
    }

    // Build dynamic fields and match existing measurements from the order roster
    val activeFields = remember(styleDetail, currentGarment) {
        val savedMeasurements = currentGarment?.measurements.orEmpty()
        val apiEntries = styleDetail?.let { extractCategoryMeasurementFields(it) }.orEmpty()

        if (apiEntries.isNotEmpty()) {
            apiEntries.map { entry ->
                val detail = entry.fieldDetail
                val fId = detail?.id ?: entry.id.orEmpty()
                val fApiName = detail?.name?.takeIf { it.isNotBlank() }
                    ?: detail?.displayName?.takeIf { it.isNotBlank() }
                    ?: "Field ${entry.displayOrder}"
                val fLabel = detail?.displayName?.takeIf { it.isNotBlank() } ?: fApiName

                // Look up matching recorded measurement from current garment
                val matchingSaved = savedMeasurements.find { s ->
                    (s.fieldId.isNotBlank() && s.fieldId == fId) ||
                            s.fieldName.equals(fApiName, ignoreCase = true) ||
                            s.fieldName.equals(fLabel, ignoreCase = true)
                }
                val defaultVal = if (matchingSaved != null && matchingSaved.targetValue > 0.0) {
                    if (matchingSaved.targetValue % 1.0 == 0.0) {
                        matchingSaved.targetValue.toInt().toString()
                    } else {
                        matchingSaved.targetValue.toString()
                    }
                } else ""

                StudentFieldUiItem(
                    fieldId = fId.ifBlank { fApiName },
                    fieldName = fApiName,
                    label = fLabel,
                    unit = detail?.unit?.takeIf { it.isNotBlank() } ?: "in",
                    isRequired = entry.isRequired,
                    defaultValue = defaultVal
                )
            }
        } else {
            // Fallback to recorded field measurements from the student garment
            savedMeasurements.map { saved ->
                val defaultVal = if (saved.targetValue > 0.0) {
                    if (saved.targetValue % 1.0 == 0.0) {
                        saved.targetValue.toInt().toString()
                    } else {
                        saved.targetValue.toString()
                    }
                } else ""

                StudentFieldUiItem(
                    fieldId = saved.fieldId.ifBlank { saved.fieldName },
                    fieldName = saved.fieldName,
                    label = saved.fieldName,
                    unit = "in",
                    isRequired = false,
                    defaultValue = defaultVal
                )
            }
        }
    }

    val activeGarmentKey = remember(currentGarment?.id, garmentCategoryId, currentGarment?.salesOrderItemId) {
        currentGarment?.id?.ifBlank { garmentCategoryId }
            ?: garmentCategoryId.ifBlank { currentGarment?.salesOrderItemId.orEmpty() }
    }

    // Verify all required measurement fields are filled with valid positive numbers
    val isSaveEnabled by remember(activeGarmentKey, measurementValuesByGarment, activeFields) {
        derivedStateOf {
            if (activeFields.isEmpty()) return@derivedStateOf false
            val currentValues = measurementValuesByGarment[activeGarmentKey]
            val requiredFields = activeFields.filter { it.isRequired }
            val fieldsToCheck = if (requiredFields.isNotEmpty()) requiredFields else activeFields

            fieldsToCheck.all { field: StudentFieldUiItem ->
                val rawValue = currentValues?.get(field.fieldId)?.trim().orEmpty()
                rawValue.isNotBlank() && (rawValue.toDoubleOrNull() ?: 0.0) > 0.0
            }
        }
    }

    // Store field definitions and prefill existing measurements for the active garment
    LaunchedEffect(currentGarment?.id, garmentCategoryId, activeFields) {
        val garmentKey = currentGarment?.id?.ifBlank { garmentCategoryId }
            ?: garmentCategoryId.ifBlank { currentGarment?.salesOrderItemId }
            ?: return@LaunchedEffect
        fieldsByGarmentKey[garmentKey] = activeFields
        val map = measurementValuesByGarment.getOrPut(garmentKey) {
            mutableStateMapOf<String, String>()
        }

        // Prefill measurement map with roster measurements or activeFields defaults
        activeFields.forEach { field ->
            if (map[field.fieldId].isNullOrBlank()) {
                val matchingSaved = currentGarment?.measurements?.find { s ->
                    (s.fieldId.isNotBlank() && s.fieldId == field.fieldId) ||
                            s.fieldName.equals(field.fieldName, ignoreCase = true) ||
                            s.fieldName.equals(field.label, ignoreCase = true)
                }
                if (matchingSaved != null && matchingSaved.targetValue > 0.0) {
                    val formatted = if (matchingSaved.targetValue % 1.0 == 0.0) {
                        matchingSaved.targetValue.toInt().toString()
                    } else {
                        matchingSaved.targetValue.toString()
                    }
                    map[field.fieldId] = formatted
                } else if (field.defaultValue.isNotBlank()) {
                    map[field.fieldId] = field.defaultValue
                }
            }
        }
    }

    // Observe bulk measurement upload result and trigger feedback
    LaunchedEffect(bulkSaveState) {
        when (val state = bulkSaveState) {
            is BulkMeasurementSaveState.Success -> {
                DynamicIslandManager.showSuccess(state.message)
                measurementsViewModel.resetBulkSaveState()
                val garment = currentGarment
                if (garment != null) {
                    val key = garment.id.ifBlank {
                        garment.garmentCategoryId.ifBlank { garment.salesOrderItemId }
                    }
                    val enteredValues = measurementValuesByGarment[key]?.toMap().orEmpty()
                    val apiUnit = activeFields.firstOrNull()?.unit.orEmpty()
                    onSaveMeasurement(garment, enteredValues, apiUnit, remarks)
                } else {
                    onBack()
                }
            }
            is BulkMeasurementSaveState.Error -> {
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetBulkSaveState()
            }
            else -> Unit
        }
    }

    val batchLabel = remember(activeStudent.department, activeStudent.designationOrSection) {
        listOf(activeStudent.department, activeStudent.designationOrSection)
            .filter { it.isNotBlank() }
            .joinToString(" - ")
    }
    val orderAndBatchText = remember(batchSummary?.salesOrderCode, batchLabel) {
        listOfNotNull(
            batchSummary?.salesOrderCode?.takeIf { it.isNotBlank() },
            batchLabel.takeIf { it.isNotBlank() }
        ).joinToString(" · ")
    }
    val lastUpdatedLabel = remember(activeStudent.measuredAt, activeStudent.updatedAt) {
        val timestamp = activeStudent.measuredAt.ifBlank { activeStudent.updatedAt }
        if (timestamp.isNotBlank()) "Last saved: ${formatStudentDate(timestamp)}" else activeStudent.status
    }

    Scaffold(
        containerColor = Primary_background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TitleBar(
                title = "Measurements",
                onClose = {
                    settingsViewModel.clearSelectedStyleDetail()
                    onBack()
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Warning Banner when order is already in production
            if (isInProduction) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                            .background(redBg)
                            .border(
                                1.dp,
                                redText,
                                RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
                            )
                            .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lock),
                            contentDescription = null,
                            tint = redText,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Text(
                            text = "Production locked. Measurements are Read only",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = redText
                        )
                    }
                }
            }

            // 1. Student Identity Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${activeStudent.rollOrBadgeNumber.ifBlank { activeStudent.beneficiaryCode }} - ${activeStudent.name}",
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(tokens.extraPadding))
                            Text(
                                text = lastUpdatedLabel,
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }

                        if (orderAndBatchText.isNotBlank()) {
                            Text(
                                text = orderAndBatchText,
                                fontSize = tokens.bodySmall,
                                color = TextSecondary
                            )
                        }

                        // Mark As Unavailable Button (disabled when in production)
//                        OutlinedButton(
//                            onClick = { if (!isInProduction) onMarkUnavailable(activeStudent) },
//                            enabled = !isInProduction,
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .height(tokens.buttonHeight),
//                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
//                            border = BorderStroke(1.dp, if (isInProduction) disabled else redBg),
//                            colors = ButtonDefaults.outlinedButtonColors(
//                                containerColor = if (isInProduction) light_grey else redBg.copy(alpha = 0.5f),
//                                contentColor = if (isInProduction) mutedText else redText,
//                                disabledContainerColor = light_grey,
//                                disabledContentColor = mutedText
//                            )
//                        ) {
//                            Row(
//                                verticalAlignment = Alignment.CenterVertically,
//                                horizontalArrangement = Arrangement.spacedBy(6.dp)
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.CheckCircle,
//                                    contentDescription = null,
//                                    tint = redText,
//                                    modifier = Modifier.size(tokens.iconSize)
//                                )
//                                Text(
//                                    text = "Mark As Unavailable",
//                                    fontSize = tokens.bodySmall,
//                                    fontWeight = FontWeight.Medium,
//                                    color = redText
//                                )
//                            }
//                        }
                    }
                }
            }

            // 2. Dynamic Garment Selector Tabs Row from fetchOrderRoster
            if (garments.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        garments.forEachIndexed { index, garment ->
                            val dotColor = when {
                                garment.status.equals("Completed", ignoreCase = true) ||
                                        garment.measurements.isNotEmpty() -> complete_button_bg
                                garment.status.equals("Unavailable", ignoreCase = true) -> redText
                                else -> orangeText
                            }
                            val cachedDetail = categoryDetailsById[garment.garmentCategoryId]
                            val tabTitle = garment.garmentName.takeIf { it.isNotBlank() }
                                ?: cachedDetail?.displayName?.takeIf { it.isNotBlank() }
                                ?: cachedDetail?.name?.takeIf { it.isNotBlank() }
                                ?: "Garment ${index + 1}"

                            GarmentTab(
                                modifier = Modifier.widthIn(min = tokens.fieldHeight * 3.8f),
                                title = tabTitle,
                                code = "Qty ${garment.allocatedQuantity} · ${garment.status}",
                                dotColor = dotColor,
                                isSelected = safeGarmentIndex == index,
                                onClick = { selectedGarmentIndex = index }
                            )
                        }
                    }
                }
            }

            // 3. Garment Measurements Dynamic Form Card
            item {
                val activeValuesMap = measurementValuesByGarment.getOrPut(activeGarmentKey) {
                    mutableStateMapOf()
                }

                // Use garment name from fetchOrderRoster first, falling back to category detail
                val garmentTitle = currentGarment?.garmentName?.takeIf { it.isNotBlank() }
                    ?: styleDetail?.displayName?.takeIf { it.isNotBlank() }
                    ?: styleDetail?.name?.takeIf { it.isNotBlank() }
                    ?: "Garment Measurement"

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
                        // Section title using full card width
                        Text(
                            text = "$garmentTitle Measurement",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Loading, Error, Empty, or Single-Column Dynamic Fields List
                        when {
                            isLoadingStyleDetail && activeFields.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = tokens.screenPadding),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Primary,
                                        modifier = Modifier.size(tokens.iconSize * 1.4f),
                                        strokeWidth = 2.dp
                                    )
                                }
                            }

                            !styleError.isNullOrBlank() && activeFields.isEmpty() -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = tokens.extraPadding),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                                ) {
                                    Text(
                                        text = styleError.orEmpty(),
                                        fontSize = tokens.caption,
                                        color = redText
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            if (garmentCategoryId.isNotBlank()) {
                                                settingsViewModel.fetchGarmentCategoryById(garmentCategoryId)
                                            }
                                        },
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                        border = BorderStroke(1.dp, Primary)
                                    ) {
                                        Text(
                                            text = "Retry",
                                            fontSize = tokens.caption,
                                            color = Primary
                                        )
                                    }
                                }
                            }

                            activeFields.isEmpty() -> {
                                Text(
                                    text = "No measurement fields configured for this garment.",
                                    fontSize = tokens.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            else -> {
                                // Render measurement fields one by one in a single vertical column
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                                ) {
                                    activeFields.forEach { field ->
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            FormLabel(
                                                text = field.label,
                                                isRequired = field.isRequired && !isInProduction
                                            )
                                            FormTextField(
                                                value = activeValuesMap[field.fieldId] ?: "",
                                                onValueChange = { nextValue ->
                                                    if (!isInProduction) {
                                                        activeValuesMap[field.fieldId] = nextValue
                                                    }
                                                },
                                                placeholder = "0.0",
                                                trailingText = field.unit,
                                                keyboardType = KeyboardType.Decimal,
                                                enabled = !isInProduction
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Measurement Remarks (disabled when in production)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    FormLabel(text = "Measurement Remarks (Optional)")
                    FormTextField(
                        value = remarks,
                        onValueChange = { if (!isInProduction) remarks = it },
                        placeholder = "Enter any remarks",
                        enabled = !isInProduction
                    )
                }
            }

            // 5. Save Measurement Primary Action Button (disabled when in production)
            item {
                Button(
                    onClick = {
                        if (isSavingMeasurements || isInProduction) return@Button

                        // Build bulk measurement entries for all garments that have entered values
                        val entries = garments.mapNotNull { garment ->
                            val key = garment.id.ifBlank {
                                garment.garmentCategoryId.ifBlank { garment.salesOrderItemId }
                            }
                            val valuesMap = measurementValuesByGarment[key].orEmpty()
                            val fieldDefs = fieldsByGarmentKey[key].orEmpty()

                            val measurementInputs = if (fieldDefs.isNotEmpty()) {
                                fieldDefs.mapNotNull { field ->
                                    val numericValue = valuesMap[field.fieldId]
                                        ?.trim()
                                        ?.toDoubleOrNull()
                                        ?: return@mapNotNull null
                                    BulkMeasurementFieldInput(
                                        fieldId = field.fieldId,
                                        fieldName = field.fieldName,
                                        targetValue = numericValue
                                    )
                                }
                            } else {
                                valuesMap.entries.mapNotNull { (fId, rawVal) ->
                                    val numericValue = rawVal.trim().toDoubleOrNull()
                                        ?: return@mapNotNull null
                                    val savedName = garment.measurements
                                        .find { it.fieldId == fId }
                                        ?.fieldName
                                        ?: fId
                                    BulkMeasurementFieldInput(
                                        fieldId = fId,
                                        fieldName = savedName,
                                        targetValue = numericValue
                                    )
                                }
                            }

                            if (measurementInputs.isEmpty() || garment.salesOrderItemId.isBlank()) {
                                null
                            } else {
                                BulkMeasurementEntryRequest(
                                    beneficiaryCode = activeStudent.beneficiaryCode,
                                    salesOrderItemId = garment.salesOrderItemId,
                                    measurements = measurementInputs
                                )
                            }
                        }

                        if (entries.isEmpty()) {
                            DynamicIslandManager.showError("Please enter at least one measurement value")
                            return@Button
                        }

                        measurementsViewModel.saveBulkMeasurements(
                            orderId = orderId,
                            request = BulkMeasurementsRequest(entries = entries)
                        )
                    },
                    enabled = currentGarment != null && !isSavingMeasurements && isSaveEnabled && !isInProduction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        disabledContainerColor = disabled,
                        contentColor = whiteBg,
                        disabledContentColor = whiteBg.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.buttonHeight)
                ) {
                    if (isSavingMeasurements) {
                        CircularProgressIndicator(
                            color = whiteBg,
                            modifier = Modifier.size(tokens.iconSize),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = if (isSaveEnabled) whiteBg else whiteBg.copy(alpha = 0.6f),
                                modifier = Modifier.size(tokens.iconSize)
                            )
                            Text(
                                text = "Save Measurement",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = if (isSaveEnabled) whiteBg else whiteBg.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Merges category-specific measurement fields with parent garment measurement fields.
 */
private fun extractCategoryMeasurementFields(styleItem: GarmentStyleItem): List<StyleMeasurementFieldEntry> {
    val merged = mutableListOf<StyleMeasurementFieldEntry>()
    val seenIds = mutableSetOf<String>()

    styleItem.measurementFields.forEach { entry ->
        val fieldId = entry.fieldDetail?.id ?: entry.id
        if (fieldId != null && seenIds.add(fieldId)) {
            merged.add(entry)
        }
    }

    styleItem.garment?.measurementFields?.forEach { entry ->
        val fieldId = entry.fieldDetail?.id ?: entry.id
        if (fieldId != null && seenIds.add(fieldId)) {
            merged.add(entry.copy(displayOrder = merged.size + 1))
        }
    }

    return merged.sortedBy { it.displayOrder }
}

private fun formatStudentDate(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val parsed = parser.parse(isoDate) ?: return isoDate.take(10)
        SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(parsed)
    } catch (_: Exception) {
        isoDate.take(10)
    }
}

@Composable
private fun GarmentTab(
    modifier: Modifier = Modifier,
    title: String,
    code: String,
    dotColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
            .background(whiteBg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) Primary else sectionBorder,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
            )
            .clickable { onClick() }
            .padding(tokens.extraPadding)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Avoid weight(1f) inside horizontalScroll where maxWidth is unbounded
                Text(
                    text = title,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = tokens.fieldHeight * 4.5f)
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = code,
                fontSize = tokens.caption,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}