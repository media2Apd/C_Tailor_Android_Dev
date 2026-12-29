@file:Suppress("unused","unusedVariable","SameParameterValue","AssignedValueIsNeverRead")
package com.cuso.tailor.view.home.sales.work_order

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.painterResource
import com.cuso.tailor.R
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.PieceLookupData
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.badgeGrey
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.chartViolet
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.statLogoBg
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.AppButton
import com.cuso.tailor.view.composable.DataCard
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.FormLabel
import com.cuso.tailor.view.composable.FormTextField
import com.cuso.tailor.view.composable.SettingsTabs
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.view.composable.TabItem
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.BagLookupUiState
import com.cuso.tailor.viewmodel.MeasurementsViewModel
import com.cuso.tailor.viewmodel.PackBagScanUiState
import com.cuso.tailor.viewmodel.PieceLookupUiState
import com.cuso.tailor.viewmodel.ResolveScanUiState
import com.cuso.tailor.viewmodel.SecureScanUiState
import com.cuso.tailor.viewmodel.WorkerLookupData
import com.cuso.tailor.viewmodel.WorkerLookupUiState

// Supported scan types
enum class ScanType {
    QR_CODE,
    BARCODE
}
private fun getStageDrawableRes(stageName: String): Int {
    val cleanName = stageName.lowercase().trim()
    return when {
        cleanName.contains("cut") -> R.drawable.ic_cutting
        cleanName.contains("trial") -> R.drawable.ic_trial
        cleanName.contains("stitch") -> R.drawable.ic_stitching
        cleanName.contains("qc") || cleanName.contains("quality") -> R.drawable.ic_qc
        cleanName.contains("pack") -> R.drawable.ic_packing
        else -> R.drawable.ic_tick_circle // fallback icon
    }
}

// Plays distinct audio feedback for scan success or failure
private fun playScanFeedbackSound(isSuccess: Boolean) {
    try {
        val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        val toneType = if (isSuccess) {
            ToneGenerator.TONE_PROP_ACK
        } else {
            ToneGenerator.TONE_PROP_NACK
        }
        val durationMs = if (isSuccess) 200 else 350
        toneGenerator.startTone(toneType, durationMs)

        // Release ToneGenerator safely after playback completes
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                toneGenerator.release()
            } catch (_: Exception) {
            }
        }, 500L)
    } catch (_: Exception) {
    }
}
// ---------------------------------------------------------------------------
// UI State Models
// ---------------------------------------------------------------------------

data class OperatorProfileUi(
    val greeting: String = "Good Morning",
    val name: String = "Ravi Kumar",
    val employeeId: String = "EMP-00124",
    val roleTitle: String = "Cutting Operator",
    val activeStage: String = "Cutting",
    val avatarUrl: String? = null
)

data class RecentScanUi(
    val workOrderNumber: String,
    val customerName: String,
    val stage: String,
    val status: String,
    val scannedTime: String
)

data class WorkOrderVerifiedUi(
    val workOrderNumber: String = "",
    val customerName: String = "",
    val linkedSalesOrder: String = "",
    val customerPo: String = "",
    val deliveryDate: String = "",
    val garmentName: String = "",
    val garmentCode: String = "",
    val productionQuantity: String = "",
    val assignedStage: String = "",
    val taskStatus: String = "",
    val employeeName: String = "",
    val employeeId: String = "",
    val productionInstruction: String = ""
)

// ---------------------------------------------------------------------------
// Screen 1: Scan Work Order Screen
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkOrderScanScreen(
    measurementsViewModel: MeasurementsViewModel,
    workerBarcode: String, // Pass the memberId e.g. "VEL-002" or "Emp-002" from Authenticate/User state
    operatorName: String = "Operator",
    onClose: () -> Unit = {},
    onViewAllScansClick: () -> Unit = {},
    onMyHistoryClick: () -> Unit = {},
    onSupervisorHelpClick: () -> Unit = {},
    onBundleDetailsClick: () -> Unit = {}
){
    val tokens = LocalAppTokens.current
    val scrollState = rememberScrollState()

    // Clear any stale ViewModel states before collecting so messages do not auto-trigger on redirect
    remember(measurementsViewModel) {
        measurementsViewModel.resetPieceLookupState()
        measurementsViewModel.resetWorkerLookupState()
        measurementsViewModel.resetSecureScanState()
        measurementsViewModel.resetQcInspectionState()
        measurementsViewModel.resetPackBagScanState()
        measurementsViewModel.resetResolveScanState()
        measurementsViewModel.resetBagLookupState()
        true
    }

    DisposableEffect(Unit) {
        onDispose {
            measurementsViewModel.resetPieceLookupState()
            measurementsViewModel.resetWorkerLookupState()
            measurementsViewModel.resetSecureScanState()
            measurementsViewModel.resetQcInspectionState()
            measurementsViewModel.resetPackBagScanState()
            measurementsViewModel.resetResolveScanState()
            measurementsViewModel.resetBagLookupState()
        }
    }

    var showManualEntryDialog by remember { mutableStateOf(false) }
    var showQrScannerDialog by remember { mutableStateOf(false) }
    var isBagPackingScanMode by remember { mutableStateOf(false) }
    var selectedScanType by remember { mutableStateOf(ScanType.QR_CODE) }

    val lookupState by measurementsViewModel.pieceLookupState.collectAsState()
    val workerLookupState by measurementsViewModel.workerLookupState.collectAsState()
    val savedWorker by measurementsViewModel.savedWorker.collectAsState()
    val scanState by measurementsViewModel.secureScanState.collectAsState()
    val qcState by measurementsViewModel.qcInspectionState.collectAsState()
    val packBagScanState by measurementsViewModel.packBagScanState.collectAsState()
    val resolveScanState by measurementsViewModel.resolveScanState.collectAsState()
    val bagLookupState by measurementsViewModel.bagLookupState.collectAsState()
    val savedPackedBarcode by measurementsViewModel.savedPackedBarcode.collectAsState()

    // Use saved workerQrToken from Room DB if available; otherwise fall back to organization memberId
    val effectiveWorkerBarcode = savedWorker?.workerQrToken?.takeIf { it.isNotBlank() } ?: workerBarcode
    val displayEmployeeName = savedWorker?.fullName?.takeIf { it.isNotBlank() } ?: operatorName
    val displayEmployeeId = savedWorker?.memberId?.takeIf { it.isNotBlank() } ?: workerBarcode

    var lookupDetail by remember { mutableStateOf<PieceLookupData?>(null) }
    var showVerifiedSheet by remember { mutableStateOf(false) }

    var workerDetail by remember { mutableStateOf<WorkerLookupData?>(null) }
    var showWorkerSheet by remember { mutableStateOf(false) }

    // Step 1A: Open piece bottom sheet when QR piece lookup succeeds
    LaunchedEffect(lookupState) {
        when (val state = lookupState) {
            is PieceLookupUiState.Success -> {
                playScanFeedbackSound(isSuccess = true)
                lookupDetail = state.data
                showVerifiedSheet = true
                measurementsViewModel.resetPieceLookupState()
            }
            is PieceLookupUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetPieceLookupState()
            }
            else -> Unit
        }
    }

    // Step 1B: Open worker bottom sheet when barcode worker lookup succeeds
    LaunchedEffect(workerLookupState) {
        when (val state = workerLookupState) {
            is WorkerLookupUiState.Success -> {
                playScanFeedbackSound(isSuccess = true)
                workerDetail = state.data
                showWorkerSheet = true
                measurementsViewModel.resetWorkerLookupState()
            }
            is WorkerLookupUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetWorkerLookupState()
            }
            else -> Unit
        }
    }

    // Step 2A: Handle Standard Secure Scan Success
    LaunchedEffect(scanState) {
        when (val state = scanState) {
            is SecureScanUiState.Success -> {
                playScanFeedbackSound(isSuccess = true)
                DynamicIslandManager.showSuccess(state.data.message ?: "Stage completed successfully")
                showVerifiedSheet = false
                lookupDetail = null
                measurementsViewModel.resetPieceLookupState()
                measurementsViewModel.resetSecureScanState()
            }
            is SecureScanUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetSecureScanState()
            }
            else -> Unit
        }
    }

    // Step 2B: Handle QC Inspection Scan Success
    LaunchedEffect(qcState) {
        when (val state = qcState) {
            is com.cuso.tailor.viewmodel.QcInspectionUiState.Success -> {
                playScanFeedbackSound(isSuccess = true)
                DynamicIslandManager.showSuccess(state.message)
                showVerifiedSheet = false
                lookupDetail = null
                measurementsViewModel.resetPieceLookupState()
                measurementsViewModel.resetQcInspectionState()
            }
            is com.cuso.tailor.viewmodel.QcInspectionUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetQcInspectionState()
            }
            else -> Unit
        }
    }

    // Step 2C: Handle Bag Packing Scan Success
    LaunchedEffect(packBagScanState) {
        when (val state = packBagScanState) {
            is PackBagScanUiState.Success -> {
                playScanFeedbackSound(isSuccess = true)
                DynamicIslandManager.showSuccess(state.message)
                showVerifiedSheet = false
                lookupDetail = null
                isBagPackingScanMode = false
                measurementsViewModel.resetPieceLookupState()
                measurementsViewModel.resetPackBagScanState()
            }
            is PackBagScanUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetPackBagScanState()
            }
            else -> Unit
        }
    }

    // Navigate to BundleDetailsScreen when bag-lookup succeeds
    LaunchedEffect(bagLookupState) {
        when (val state = bagLookupState) {
            is BagLookupUiState.Success -> {
                playScanFeedbackSound(isSuccess = true)
                showQrScannerDialog = false
                showVerifiedSheet = false
                isBagPackingScanMode = false
                measurementsViewModel.resetBagLookupState()
                onBundleDetailsClick()
            }
            is BagLookupUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                measurementsViewModel.resetBagLookupState()
            }
            else -> Unit
        }
    }

    // Handle resolve-scan result for worker vs packing bag barcodes
    LaunchedEffect(resolveScanState) {
        when (val state = resolveScanState) {
            is ResolveScanUiState.BagFullyPacked -> {
                // Fetch bag details using saved Room DB packedBarcodeId without showing top error banner
                isBagPackingScanMode = false
                showQrScannerDialog = false
                showVerifiedSheet = false
                lookupDetail = null
                measurementsViewModel.resetPieceLookupState()
                measurementsViewModel.resetResolveScanState()
                val savedBagCode = savedPackedBarcode?.packedBarcodeId?.trim().orEmpty()
                if (savedBagCode.isNotBlank()) {
                    measurementsViewModel.fetchBagLookup(savedBagCode)
                }
            }
            is ResolveScanUiState.BagReadyForQr -> {
                // Bag token is saved in Room DB; switch to QR mode and open QR scanner
                playScanFeedbackSound(isSuccess = true)
                DynamicIslandManager.showSuccess(state.message)
                isBagPackingScanMode = false
                showVerifiedSheet = false
                lookupDetail = null
                selectedScanType = ScanType.QR_CODE
                showQrScannerDialog = true
                measurementsViewModel.resetPieceLookupState()
                measurementsViewModel.resetResolveScanState()
            }
            is ResolveScanUiState.Error -> {
                playScanFeedbackSound(isSuccess = false)
                DynamicIslandManager.showError(state.message)
                isBagPackingScanMode = false
                measurementsViewModel.resetResolveScanState()
            }
            else -> Unit
        }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "Product Scanner",
                onClose = onClose
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                val headerActiveStage = if ((lookupDetail?.readyForPacking == true || lookupDetail?.isPackedInBag == true) &&
                    !lookupDetail?.scanAction.isNullOrBlank()
                ) {
                    lookupDetail?.scanAction.orEmpty().trim()
                } else {
                    lookupDetail?.nextPendingStage?.stageName ?: ""
                }

                // Header with active scanned worker or logged-in operator details
                OperatorHeaderCard(
                    operator = OperatorProfileUi(
                        name = displayEmployeeName,
                        employeeId = displayEmployeeId,
                        roleTitle = savedWorker?.role?.takeIf { it.isNotBlank() } ?: "",
                        activeStage = headerActiveStage
                    )
                )

                val isScanningLoading = lookupState is PieceLookupUiState.Loading ||
                        workerLookupState is WorkerLookupUiState.Loading ||
                        resolveScanState is ResolveScanUiState.Loading ||
                        bagLookupState is BagLookupUiState.Loading
                // Scan trigger card
                ScanWorkOrderCard(
                    selectedScanType = selectedScanType,
                    onScanTypeChange = { selectedScanType = it },
                    isScanningLoading = isScanningLoading,
                    onScanQrClick = { showQrScannerDialog = true },
                    onManualEntryClick = { showManualEntryDialog = true }
                )

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    SecondaryActionTile(
                        label = "My History",
                        icon = Icons.Default.History,
                        onClick = onMyHistoryClick,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryActionTile(
                        label = "Supervisor Help",
                        icon = Icons.Default.SupportAgent,
                        onClick = onSupervisorHelpClick,
                        modifier = Modifier.weight(1f)
                    )
                }

//                // Fetch saved bag details if available or open Bundle Details screen
//                SecondaryActionTile(
//                    label = "Bundle Details",
//                    icon = Icons.Outlined.Inventory2,
//                    onClick = {
//                        val savedBagCode = savedPackedBarcode?.packedBarcodeId?.trim().orEmpty()
//                        if (savedBagCode.isNotBlank()) {
//                            measurementsViewModel.fetchBagLookup(savedBagCode)
//                        } else {
//                            onBundleDetailsClick()
//                        }
//                    },
//                    modifier = Modifier.fillMaxWidth()
//                )
            }
        }
    }

    // QR and Barcode Camera Scanner Dialog
    if (showQrScannerDialog) {
        CompositionLocalProvider(LocalAppTokens provides tokens) {
            QrScannerCameraDialog(
                workOrderNumber = "",
                initialScanType = if (isBagPackingScanMode) ScanType.BARCODE else selectedScanType,
                titleOverride = if (isBagPackingScanMode) "Scan Packing Barcode" else null,
                onBack = {
                    showQrScannerDialog = false
                    isBagPackingScanMode = false
                },
                onQrDetected = { scannedCode, detectedScanType ->
                    showQrScannerDialog = false
                    if (isBagPackingScanMode || detectedScanType == ScanType.BARCODE) {
                        isBagPackingScanMode = false
                        // Resolve barcode first to check entityType (WORKER or BAG)
                        measurementsViewModel.resolveScan(barcode = scannedCode)
                    } else {
                        selectedScanType = detectedScanType
                        // Step 1: Call piece-lookup first on QR scan
                        measurementsViewModel.fetchPieceLookup(pieceBarcode = scannedCode)
                    }
                },
                onDetectValidWorkOrder = {
                    showQrScannerDialog = false
                    isBagPackingScanMode = false
                }
            )
        }
    }

    // Manual Entry Dialog
    if (showManualEntryDialog) {
        ManualWorkOrderDialog(
            scanType = selectedScanType,
            onDismiss = { showManualEntryDialog = false },
            onSubmit = { enteredCode ->
                showManualEntryDialog = false
                if (selectedScanType == ScanType.BARCODE) {
                    // Resolve manually entered barcode to check entityType (WORKER or BAG)
                    measurementsViewModel.resolveScan(barcode = enteredCode)
                } else {
                    // Step 1: Call piece-lookup first on manual submit
                    measurementsViewModel.fetchPieceLookup(pieceBarcode = enteredCode)
                }
            }
        )
    }

    // Worker Lookup Bottom Sheet displaying worker API response data
    if (showWorkerSheet && workerDetail != null) {
        val workerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = {
                showWorkerSheet = false
                workerDetail = null
                measurementsViewModel.resetWorkerLookupState()
            },
            sheetState = workerSheetState,
            containerColor = whiteBg,
            shape = RoundedCornerShape(
                topStart = tokens.cardCornerRadius,
                topEnd = tokens.cardCornerRadius
            ),
            dragHandle = null
        ) {
            WorkerVerifiedSheetContent(
                workerData = workerDetail!!,
                onDismiss = {
                    showWorkerSheet = false
                    workerDetail = null
                    measurementsViewModel.resetWorkerLookupState()
                }
            )
        }
    }

    // Dynamic Bottom Sheet displaying piece-lookup response with QC & Bag Packing Routing
    if (showVerifiedSheet && lookupDetail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isSubmitting = scanState is SecureScanUiState.Loading ||
                qcState is com.cuso.tailor.viewmodel.QcInspectionUiState.Loading ||
                packBagScanState is PackBagScanUiState.Loading

        ModalBottomSheet(
            onDismissRequest = {
                showVerifiedSheet = false
                isBagPackingScanMode = false
                measurementsViewModel.resetPieceLookupState()
                measurementsViewModel.resetSecureScanState()
                measurementsViewModel.resetQcInspectionState()
                measurementsViewModel.resetPackBagScanState()
            },
            sheetState = sheetState,
            containerColor = whiteBg,
            shape = RoundedCornerShape(
                topStart = tokens.cardCornerRadius,
                topEnd = tokens.cardCornerRadius
            ),
            dragHandle = null
        ) {
            WorkOrderVerifiedSheetContent(
                scanData = lookupDetail!!,
                operatorName = displayEmployeeName,
                workerBarcode = displayEmployeeId,
                isSubmitting = isSubmitting,
                onDismiss = {
                    showVerifiedSheet = false
                    isBagPackingScanMode = false
                    measurementsViewModel.resetPieceLookupState()
                    measurementsViewModel.resetSecureScanState()
                    measurementsViewModel.resetQcInspectionState()
                    measurementsViewModel.resetPackBagScanState()
                },
                onCompleteStandardTask = {
                    measurementsViewModel.performSecureScan(
                        pieceBarcode = lookupDetail!!.pieceBarcode,
                        workerBarcode = effectiveWorkerBarcode,
                        targetStageId = lookupDetail!!.nextPendingStage?.stageId
                    )
                },
                //QC COMMENTED API
                onCompleteQcTask = {
                    // Directly hits qc-inspection-scan with pieceBarcode, effective workerBarcode, Passed, All checked OK
                    measurementsViewModel.submitQcInspectionScan(
                        pieceBarcode = lookupDetail!!.pieceBarcode,
                        workerBarcode = effectiveWorkerBarcode,
                        qcStatus = "Passed",
                        qcNotes = "All checked OK"
                    )
                },
                onStartBagPackingScan = {
                    isBagPackingScanMode = true
                    showQrScannerDialog = true
                }
            )
        }
    }
}

@Composable
private fun OperatorHeaderCard(operator: OperatorProfileUi) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val avatarSize = tokens.imageDp * 0.72f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular operator avatar
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(light_grey),
                contentAlignment = Alignment.Center
            ) {
                if (!operator.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(operator.avatarUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = operator.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = operator.name.take(1).uppercase(),
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(tokens.extraPadding))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.15f)
            ) {
                Text(
                    text = operator.greeting,
                    fontSize = tokens.caption,
                    color = mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = operator.name,
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val employeeSubtitle = listOf(operator.employeeId, operator.roleTitle)
                    .filter { it.isNotBlank() }
                    .joinToString("  •  ")
                Text(
                    text = employeeSubtitle,
                    fontSize = tokens.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Show stage badge only when an active stage is available
            if (operator.activeStage.isNotBlank()) {
                Spacer(modifier = Modifier.width(tokens.extraPadding * 0.5f))

                IconPillBadge(
                    text = operator.activeStage,
                    bgColor = yellowBg,
                    textColor = yellowText,
                    borderColor = yellowText.copy(alpha = 0.35f)
                )
            }
        }
    }
}

@Composable
private fun ScanWorkOrderCard(
    selectedScanType: ScanType = ScanType.QR_CODE,
    onScanTypeChange: (ScanType) -> Unit = {},
    isScanningLoading: Boolean = false,
    onScanQrClick: () -> Unit,
    onManualEntryClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val cardShape = RoundedCornerShape(tokens.cardCornerRadius)
    val innerShape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f)
    val isBarcodeMode = selectedScanType == ScanType.BARCODE

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Card title and status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scan Work Order",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )

                ReadyToScanBadge(text = "Ready to Scan")
            }

            Text(
                text = if (isBarcodeMode) {
                    "Scan the barcode attached to your Work Order to view your assigned production task."
                } else {
                    "Scan the QR code attached to your Work Order to view your assigned production task."
                },
                fontSize = tokens.bodySmall,
                color = TextSecondary
            )

            // Scan type selector reusing SettingsTabs
            val scanTabs = remember {
                listOf(
                    TabItem(label = "QR Code", icon = Icons.Default.QrCode2),
                    TabItem(label = "Barcode", icon = Icons.Default.ViewWeek)
                )
            }
            val selectedTabIndex = if (selectedScanType == ScanType.QR_CODE) 0 else 1
            val tabCornerRadius = tokens.cardCornerRadius * 0.45f

            SettingsTabs(
                tabs = scanTabs,
                selectedIndex = selectedTabIndex,
                onTabSelected = { index ->
                    onScanTypeChange(if (index == 0) ScanType.QR_CODE else ScanType.BARCODE)
                }
            )

            // Viewfinder frame container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(innerShape)
                    .background(badgeGrey)
                    .border(1.dp, sectionBorder, innerShape)
                    .padding(vertical = tokens.cardPadding, horizontal = tokens.screenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                ScanFramePreview(isBarcodeMode = isBarcodeMode)

                Text(
                    text = if (isBarcodeMode) {
                        "Position the Work Order barcode inside the frame."
                    } else {
                        "Position the Work Order QR inside the frame."
                    },
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }

            // Primary scan CTA button with loading support
            AppButton(
                text = if (isBarcodeMode) "Scan Work Order Barcode" else "Scan Work Order QR",
                onClick = onScanQrClick,
                isLoading = isScanningLoading,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(thickness = 1.dp, color = grey_border)

            // Manual entry trigger row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onManualEntryClick() }
                    .padding(vertical = tokens.extraPadding * 0.35f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Keyboard,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(tokens.iconSize)
                )
                Spacer(modifier = Modifier.width(tokens.extraPadding * 0.6f))
                Text(
                    text = if (isBarcodeMode) {
                        "Can't scan? Enter Worker Barcode manually"
                    } else {
                        "Can't scan? Enter Work Order # manually"
                    },
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun QrScannerCornerBrackets(
    bracketColor: Color,
    bracketLength: Dp,
    strokeWidth: Dp
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val len = bracketLength.toPx()
        val stroke = strokeWidth.toPx()
        val offset = stroke / 2f
        val cornerRadius = 12.dp.toPx()

        // Draw attractive glowing/styled L-shaped corner frames with padding inset
        val w = size.width
        val h = size.height

        // Top-Left Corner
        drawLine(bracketColor, Offset(offset, offset + cornerRadius), Offset(offset, offset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(offset, offset), Offset(offset + cornerRadius, offset), stroke, StrokeCap.Round)

        // Top-Right Corner
        drawLine(bracketColor, Offset(w - offset - cornerRadius, offset), Offset(w - offset, offset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(w - offset, offset), Offset(w - offset, offset + cornerRadius), stroke, StrokeCap.Round)

        // Bottom-Left Corner
        drawLine(bracketColor, Offset(offset, h - offset - cornerRadius), Offset(offset, h - offset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(offset, h - offset), Offset(offset + cornerRadius, h - offset), stroke, StrokeCap.Round)

        // Bottom-Right Corner
        drawLine(bracketColor, Offset(w - offset - cornerRadius, h - offset), Offset(w - offset, h - offset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(w - offset, h - offset - cornerRadius), Offset(w - offset, h - offset), stroke, StrokeCap.Round)
    }
}
@Composable
private fun ScanFramePreview(isBarcodeMode: Boolean) {
    val tokens = LocalAppTokens.current
    val transition = rememberInfiniteTransition(label = "preview_line")
    val progress by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "preview_line_progress"
    )

    // Tinted background tile
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 1.8f))
            .background(primary_light)
            .padding(tokens.screenPadding),
        contentAlignment = Alignment.Center
    ) {
        val frameModifier = if (isBarcodeMode) {
            Modifier
                .fillMaxWidth()
                .height(tokens.cardHeight * 1.5f)
        } else {
            Modifier.size(tokens.cardHeight * 2.2f)
        }

        Box(modifier = frameModifier, contentAlignment = Alignment.Center) {
            val codeModifier = if (isBarcodeMode) {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding)
                    .height(tokens.cardHeight * 0.95f)
            } else {
                Modifier.size(tokens.cardHeight * 1.35f)
            }

            // White tile holding the code image
            Surface(
                modifier = codeModifier,
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg
            ) {
                if (isBarcodeMode) {
                    // Fill horizontal bounds in barcode mode so start/end padding stays compact and uniform
                    Image(
                        painter = painterResource(R.drawable.ic_barcode),
                        contentDescription = "Work Order Barcode",
                        colorFilter = ColorFilter.tint(title_color),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = tokens.extraPadding * 0.7f,
                                vertical = tokens.extraPadding * 0.85f
                            )
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_qr),
                        contentDescription = "Work Order QR",
                        tint = title_color,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(tokens.extraPadding)
                    )
                }
            }

            // Corner brackets, glow and animated scan line
            Canvas(modifier = Modifier.matchParentSize()) {
                val stroke = (tokens.extraPadding * 0.35f).toPx()
                val inset = stroke
                val arm = (tokens.cardCornerRadius * 2.1f).toPx()
                val radius = (tokens.cardCornerRadius * 1.4f).toPx()

                val corners = Path().apply {
                    listOf(inset, size.width - inset).forEach { x ->
                        val dirX = if (x == inset) 1f else -1f
                        listOf(inset, size.height - inset).forEach { y ->
                            val dirY = if (y == inset) 1f else -1f
                            moveTo(x, y + arm * dirY)
                            lineTo(x, y + radius * dirY)
                            quadraticTo(x, y, x + radius * dirX, y)
                            lineTo(x + arm * dirX, y)
                        }
                    }
                }
                val gradient = Brush.linearGradient(
                    colors = listOf(Primary, chartViolet),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                drawPath(corners, gradient, style = Stroke(stroke, cap = StrokeCap.Round))

                val lineY = size.height * progress
                val side = size.width * 0.1f
                val trail = size.height * 0.12f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Primary.copy(alpha = 0.22f)),
                        startY = lineY - trail,
                        endY = lineY
                    ),
                    topLeft = Offset(side, lineY - trail),
                    size = Size(size.width - side * 2f, trail)
                )
                drawLine(
                    color = Primary,
                    start = Offset(side, lineY),
                    end = Offset(size.width - side, lineY),
                    strokeWidth = stroke * 0.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun RecentScansCard(
    scans: List<RecentScanUi>,
    onViewAllClick: () -> Unit,
    onScanItemClick: (RecentScanUi) -> Unit
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = tokens.screenPadding, bottom = tokens.extraPadding * 0.5f)
        ) {
            // Section header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT SCANS",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = "View All",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }

            Spacer(modifier = Modifier.height(tokens.extraPadding * 0.5f))

            // Recent scan rows rendered via reusable DataCard
            scans.forEachIndexed { index, scan ->
                DataCard(
                    item = scan,
                    onClick = onScanItemClick,
                    modifier = Modifier.padding(bottom = 0.dp),
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.25f)
                            ) {
                                Text(
                                    text = scan.workOrderNumber,
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${scan.customerName}  •  ${scan.stage}",
                                    fontSize = tokens.caption,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.8f))

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.35f)
                            ) {
                                StatusBadge(
                                    text = scan.status,
                                    bgColor = greenBg,
                                    textColor = greentext,
                                    cornerRadius = tokens.cardCornerRadius
                                )
                                Text(
                                    text = scan.scannedTime,
                                    fontSize = tokens.label,
                                    color = mutedText
                                )
                            }
                        }
                    }
                )

                if (index < scans.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = tokens.screenPadding),
                        thickness = 1.dp,
                        color = grey_border
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondaryActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f)

    Surface(
        modifier = modifier
            .height(tokens.buttonHeight * 1.15f)
            .clip(shape)
            .clickable { onClick() },
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = tokens.extraPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = title_color,
                modifier = Modifier.size(tokens.iconSize)
            )
            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.6f))
            Text(
                text = label,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ManualWorkOrderDialog(
    scanType: ScanType = ScanType.QR_CODE,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val tokens = LocalAppTokens.current
    val isBarcodeMode = scanType == ScanType.BARCODE
    var workOrderInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.cardPadding)
            ) {
                Text(
                    text = if (isBarcodeMode) "Enter Worker Barcode" else "Enter Work Order #",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Spacer(modifier = Modifier.height(tokens.extraPadding * 0.5f))
                Text(
                    text = if (isBarcodeMode) {
                        "Type the worker barcode printed on the ID card."
                    } else {
                        "Type the Work Order number printed on the job card."
                    },
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(tokens.screenPadding))

                FormLabel(
                    text = if (isBarcodeMode) "Worker Barcode" else "Work Order Number",
                    isRequired = true
                )
                FormTextField(
                    value = workOrderInput,
                    onValueChange = {
                        workOrderInput = it
                        if (isError && it.isNotBlank()) isError = false
                    },
                    placeholder = if (isBarcodeMode) "e.g. VEL-003" else "e.g. WO-2026-0045",
                    isError = isError,
                    errorMessage = if (isBarcodeMode) {
                        "Worker barcode is required"
                    } else {
                        "Work Order number is required"
                    }
                )

                Spacer(modifier = Modifier.height(tokens.screenPadding))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        border = BorderStroke(1.dp, sectionBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = {
                            if (workOrderInput.isBlank()) {
                                isError = true
                                DynamicIslandManager.showError(
                                    if (isBarcodeMode) {
                                        "Please enter a valid worker barcode"
                                    } else {
                                        "Please enter a valid Work Order number"
                                    }
                                )
                            } else {
                                onSubmit(workOrderInput.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = "Verify",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Screen 2: Work Order Verified Bottom Sheet
// ---------------------------------------------------------------------------

@Composable
fun WorkOrderVerifiedSheetContent(
    workOrder: WorkOrderVerifiedUi,
    onDismiss: () -> Unit,
    onCompleteTask: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(whiteBg)
    ) {
        // Sheet drag handle indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = tokens.extraPadding * 0.8f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(tokens.screenPadding * 2.5f)
                    .height(tokens.extraPadding * 0.35f)
                    .clip(CircleShape)
                    .background(sectionBorder)
            )
        }

        // Top verified header with close button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
            ) {
                IconPillBadge(
                    text = "Work Order Verified",
                    icon = Icons.Outlined.Verified,
                    bgColor = greenBg,
                    textColor = greentext,
                    borderColor = greentext.copy(alpha = 0.25f)
                )
                Text(
                    text = workOrder.workOrderNumber,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = workOrder.customerName,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Close icon box
            Surface(
                modifier = Modifier
                    .size(tokens.fieldHeight * 0.9f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                    .clickable { onDismiss() },
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                color = badgeGrey,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = title_color,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = grey_border)

        // Scrollable sheet body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(scrollState)
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Card 1: Work Order Information
            WorkOrderInfoCard(workOrder = workOrder)

            // Card 2: Assigned Production Task (highlighted with Primary border)
            AssignedProductionTaskCard(workOrder = workOrder)
        }

        HorizontalDivider(thickness = 1.dp, color = grey_border)

        // Sticky bottom CTA button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(whiteBg)
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding)
        ) {
            Button(
                onClick = onCompleteTask,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.buttonHeight * 1.15f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = whiteBg,
                    modifier = Modifier.size(tokens.iconSize)
                )
                Spacer(modifier = Modifier.width(tokens.extraPadding * 0.75f))
                Text(
                    text = "Complete ${workOrder.assignedStage}",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = whiteBg
                )
            }
        }
    }
}

@Composable
private fun WorkOrderInfoCard(workOrder: WorkOrderVerifiedUi) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Text(
                text = "WORK ORDER INFORMATION",
                fontSize = tokens.caption,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )

            InfoTwoColumnRow(
                leftLabel = "Linked Sales Order",
                leftValue = workOrder.linkedSalesOrder,
                rightLabel = "Customer PO",
                rightValue = workOrder.customerPo
            )

            InfoTwoColumnRow(
                leftLabel = "Delivery Date",
                leftValue = workOrder.deliveryDate,
                rightLabel = "Garment",
                rightValue = workOrder.garmentName
            )

            InfoTwoColumnRow(
                leftLabel = "Garment Code",
                leftValue = workOrder.garmentCode,
                rightLabel = "Production Quantity",
                rightValue = workOrder.productionQuantity
            )
        }
    }
}

@Composable
private fun AssignedProductionTaskCard(workOrder: WorkOrderVerifiedUi) {
    val tokens = LocalAppTokens.current
    val outerShape = RoundedCornerShape(tokens.cardCornerRadius)
    val stageBoxShape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f)
    val iconBoxShape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
    val instructionShape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = outerShape,
        color = whiteBg,
        border = BorderStroke(1.5.dp, Primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Card header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ASSIGNED PRODUCTION TASK",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )

                IconPillBadge(
                    text = workOrder.taskStatus,
                    icon = Icons.Outlined.Schedule,
                    bgColor = yellowBg,
                    textColor = yellowText,
                    borderColor = yellowText.copy(alpha = 0.35f)
                )
            }

            // Highlighted assigned stage box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = stageBoxShape,
                color = primary_light
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(tokens.fieldHeight * 2f),
                        shape = iconBoxShape,
                        color = whiteBg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = getStageDrawableRes(workOrder.assignedStage)),
                                contentDescription = workOrder.assignedStage,
                                tint = Primary,
                                modifier = Modifier.size(tokens.iconSize*2)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(tokens.extraPadding))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.15f)
                    ) {
                        Text(
                            text = "Assigned Stage (Auto-assigned)",
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )
                        Text(
                            text = workOrder.assignedStage,
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = "Active Task",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.Medium,
                        color = Primary
                    )
                }
            }

            // Logged-in employee details
            InfoTwoColumnRow(
                leftLabel = "Logged-in Employee",
                leftValue = workOrder.employeeName,
                rightLabel = "Employee ID",
                rightValue = workOrder.employeeId
            )

            // Production instruction callout box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = instructionShape,
                color = badgeGrey,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.extraPadding),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = yellowText,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Spacer(modifier = Modifier.width(tokens.extraPadding * 0.75f))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)
                    ) {
                        Text(
                            text = "Production Instruction",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = workOrder.productionInstruction,
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Shared Helper Composables
// ---------------------------------------------------------------------------

@Composable
private fun InfoTwoColumnRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    val tokens = LocalAppTokens.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)
        ) {
            Text(
                text = leftLabel,
                fontSize = tokens.caption,
                color = mutedText
            )
            Text(
                text = leftValue,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)
        ) {
            Text(
                text = rightLabel,
                fontSize = tokens.caption,
                color = mutedText
            )
            Text(
                text = rightValue,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReadyToScanBadge(text: String) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)

    Row(
        modifier = Modifier
            .clip(shape)
            .background(greenBg)
            .border(1.dp, greentext.copy(alpha = 0.25f), shape)
            .padding(
                horizontal = tokens.extraPadding * 0.85f,
                vertical = tokens.extraPadding * 0.35f
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
    ) {
        Box(
            modifier = Modifier
                .size(tokens.extraPadding * 0.55f)
                .clip(CircleShape)
                .background(greentext)
        )
        Text(
            text = text,
            fontSize = tokens.label,
            fontWeight = FontWeight.Medium,
            color = greentext,
            maxLines = 1
        )
    }
}

@Composable
private fun IconPillBadge(
    text: String,
    icon: ImageVector?=null,
    bgColor: Color,
    textColor: Color,
    borderColor: Color
) {
    // Do not render an empty pill if there is no text or icon
    if (text.isBlank() && icon == null) return
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)

    Row(
        modifier = Modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .padding(
                horizontal = tokens.extraPadding * 0.9f,
                vertical = tokens.extraPadding * 0.4f
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(tokens.iconSize * 0.78f)
            )
        }
        Text(
            text = text,
            fontSize = tokens.label,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}

// ---------------------------------------------------------------------------
// Full-Screen Camera QR Scanner Dialog
// ---------------------------------------------------------------------------

@Composable
private fun QrScannerCameraDialog(
    workOrderNumber: String,
    initialScanType: ScanType = ScanType.QR_CODE,
    titleOverride: String? = null,
    onBack: () -> Unit,
    onQrDetected: (String, ScanType) -> Unit,
    onDetectValidWorkOrder: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isFlashOn by remember { mutableStateOf(false) }
    var isNoCameraSimulated by remember { mutableStateOf(false) }
    var activeErrorMessage by remember { mutableStateOf<String?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            DynamicIslandManager.showError("Camera permission denied. Enable camera access to scan QR.")
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Animated scan line sweep inside the QR viewfinder
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_line")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_progress"
    )

    val outcomeOptions = remember {
        listOf(
            "Invalid QR" to "Invalid QR code. Please scan a valid Work Order QR.",
            "Unauthorized" to "Unauthorized: You are not assigned to this Work Order.",
            "Prev Pending" to "Previous production stage is still pending.",
            "Already Done" to "This production stage is already completed.",
            "WO Inactive" to "Work Order is inactive or cancelled.",
            "Network Error" to "Network error while verifying Work Order.",
            "No Camera" to "Camera hardware is unavailable on this device."
        )
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(blackTitle)
        ) {
            // Live Camera2 preview with ML Kit QR and barcode detection
            if (hasCameraPermission && !isNoCameraSimulated) {
                CameraPreviewSurface(
                    modifier = Modifier.fillMaxSize(),
                    scanType = initialScanType,
                    isFlashOn = isFlashOn,
                    onQrScanned = { scannedValue ->
                        onQrDetected(scannedValue, initialScanType)
                    }
                )
            }
            // Dark translucent overlay matching scanner design
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(blackTitle.copy(alpha = if (hasCameraPermission && !isNoCameraSimulated) 0.55f else 0.94f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Top scanner bar: Back button, Title, Flash toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                            .clickable { onBack() },
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        color = title_color,
                        border = BorderStroke(1.dp, statLogoBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = tokens.extraPadding,
                                vertical = tokens.extraPadding * 0.6f
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = whiteBg,
                                modifier = Modifier.size(tokens.iconSize * 0.9f)
                            )
                            Text(
                                text = "Back",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = whiteBg
                            )
                        }
                    }

                    Text(
                        text = titleOverride ?: if (initialScanType == ScanType.BARCODE) {
                            "Scan Work Order Barcode"
                        } else {
                            "Scan Work Order QR"
                        },
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = whiteBg
                    )
                    Surface(
                        modifier = Modifier
                            .size(tokens.fieldHeight)
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                            .clickable {
                                if (hasCameraPermission && !isNoCameraSimulated) {
                                    isFlashOn = !isFlashOn
                                }
                            },
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        color = if (isFlashOn) Primary else title_color,
                        border = BorderStroke(1.dp, if (isFlashOn) Primary else statLogoBg)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = "Toggle Flashlight",
                                tint = whiteBg,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                        }
                    }
                }

                // Center viewfinder area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = tokens.screenPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val isBarcodeMode = initialScanType == ScanType.BARCODE
                    val frameSize = tokens.cardHeight * 2.1f
                    val frameModifier = if (isBarcodeMode) {
                        Modifier
                            .fillMaxWidth()
                            .height(frameSize * 0.65f)
                    } else {
                        Modifier.size(frameSize)
                    }

                    Box(
                        modifier = frameModifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.75f))
                            .background(
                                if (hasCameraPermission && !isNoCameraSimulated) {
                                    Color.Transparent
                                } else {
                                    title_color.copy(alpha = 0.65f)
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = statLogoBg.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        QrScannerCornerBrackets(
                            bracketColor = Primary,
                            bracketLength = tokens.screenPadding * 1.4f,
                            strokeWidth = 3.dp
                        )

                        // Centered icon shown when camera is unavailable or initializing
                        if (!hasCameraPermission || isNoCameraSimulated) {
                            Icon(
                                imageVector = if (isBarcodeMode) Icons.Default.ViewWeek else Icons.Default.QrCode2,
                                contentDescription = if (isBarcodeMode) "Barcode Frame" else "QR Frame",
                                tint = mutedText.copy(alpha = 0.7f),
                                modifier = Modifier.size(tokens.imageDp * 0.9f)
                            )
                        }

                        // Animated golden horizontal laser scan line
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val lineY = size.height * scanLineProgress
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Primary,
                                        Primary,
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(0f, lineY),
                                end = Offset(size.width, lineY),
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(tokens.screenPadding))

                    Text(
                        text = when {
                            isNoCameraSimulated -> "Camera unavailable. Use manual Work Order entry or simulate outcome below."
                            isBarcodeMode -> "Align the Work Order barcode inside the frame. Detection is automatic."
                            else -> "Align the Work Order QR code inside the frame. Detection is automatic."
                        },
                        fontSize = tokens.bodySmall,
                        color = whiteBg.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )

                    if (!activeErrorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(tokens.extraPadding))
                        Surface(
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                            color = redBg,
                            border = BorderStroke(1.dp, redText)
                        ) {
                            Text(
                                text = activeErrorMessage.orEmpty(),
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = redText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(
                                    horizontal = tokens.extraPadding,
                                    vertical = tokens.extraPadding * 0.6f
                                )
                            )
                        }
                    }
                }

//                // Bottom outcome simulation panel
//                Surface(
//                    modifier = Modifier.fillMaxWidth(),
//                    color = title_color.copy(alpha = 0.92f),
//                    border = BorderStroke(1.dp, statLogoBg.copy(alpha = 0.6f))
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .navigationBarsPadding()
//                            .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
//                    ) {
//                        Text(
//                            text = if (activeScanType == ScanType.BARCODE) {
//                                "SIMULATE BARCODE SCAN OUTCOME"
//                            } else {
//                                "SIMULATE QR SCAN OUTCOME"
//                            },
//                            fontSize = tokens.label,
//                            fontWeight = FontWeight.Medium,
//                            color = mutedText
//                        )
//
//                        Button(
//                            onClick = {
//                                activeErrorMessage = null
//                                onDetectValidWorkOrder()
//                            },
//                            colors = ButtonDefaults.buttonColors(containerColor = chartAmber),
//                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .height(tokens.buttonHeight * 1.15f)
//                        ) {
//                            Icon(
//                                imageVector = Icons.Outlined.CheckCircle,
//                                contentDescription = null,
//                                tint = blackTitle,
//                                modifier = Modifier.size(tokens.iconSize)
//                            )
//                            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.65f))
//                            Text(
//                                text = "Detect Valid Work Order ($workOrderNumber)",
//                                fontSize = tokens.bodySmall,
//                                fontWeight = FontWeight.SemiBold,
//                                color = blackTitle,
//                                maxLines = 1,
//                                overflow = TextOverflow.Ellipsis
//                            )
//                        }
//
//                        FlowRow(
//                            modifier = Modifier.fillMaxWidth(),
//                            horizontalArrangement = Arrangement.spacedBy(
//                                tokens.extraPadding * 0.75f,
//                                Alignment.CenterHorizontally
//                            ),
//                            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.75f)
//                        ) {
//                            outcomeOptions.forEach { (label, errorMessage) ->
//                                val isNoCameraChip = label == "No Camera"
//                                val isSelected = isNoCameraChip && isNoCameraSimulated
//
//                                Surface(
//                                    modifier = Modifier
//                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
//                                        .clickable {
//                                            if (isNoCameraChip) {
//                                                isNoCameraSimulated = !isNoCameraSimulated
//                                                if (isNoCameraSimulated) {
//                                                    isFlashOn = false
//                                                    activeErrorMessage = errorMessage
//                                                    DynamicIslandManager.showError(errorMessage)
//                                                } else {
//                                                    activeErrorMessage = null
//                                                }
//                                            } else {
//                                                activeErrorMessage = errorMessage
//                                                DynamicIslandManager.showError(errorMessage)
//                                            }
//                                        },
//                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
//                                    color = if (isSelected) redText.copy(alpha = 0.25f) else statLogoBg.copy(alpha = 0.45f),
//                                    border = BorderStroke(
//                                        1.dp,
//                                        if (isSelected) redText else statLogoBg
//                                    )
//                                ) {
//                                    Text(
//                                        text = label,
//                                        fontSize = tokens.caption,
//                                        fontWeight = FontWeight.Medium,
//                                        color = whiteBg.copy(alpha = 0.9f),
//                                        modifier = Modifier.padding(
//                                            horizontal = tokens.extraPadding,
//                                            vertical = tokens.extraPadding * 0.55f
//                                        )
//                                    )
//                                }
//                            }
//                        }
//                    }
//                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun CameraPreviewSurface(
    modifier: Modifier = Modifier,
    scanType: ScanType = ScanType.QR_CODE,
    isFlashOn: Boolean,
    onQrScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val currentScanType by rememberUpdatedState(scanType)
    val currentOnQrScanned by rememberUpdatedState(onQrScanned)
    val cameraManager = remember(context) {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }

    val backCameraId = remember(cameraManager) {
        try {
            cameraManager.cameraIdList.firstOrNull { id ->
                val facing = cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.LENS_FACING)
                facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameraManager.cameraIdList.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    var cameraDeviceRef by remember { mutableStateOf<CameraDevice?>(null) }
    var captureSessionRef by remember { mutableStateOf<CameraCaptureSession?>(null) }
    var previewBuilderRef by remember { mutableStateOf<CaptureRequest.Builder?>(null) }

    val backgroundThread = remember {
        HandlerThread("WorkOrderScannerCamera").apply { start() }
    }
    val backgroundHandler = remember(backgroundThread) {
        Handler(backgroundThread.looper)
    }

    // Update flash mode dynamically on the active repeating capture request
    LaunchedEffect(isFlashOn, captureSessionRef, previewBuilderRef) {
        val session = captureSessionRef ?: return@LaunchedEffect
        val builder = previewBuilderRef ?: return@LaunchedEffect
        try {
            builder.set(
                CaptureRequest.FLASH_MODE,
                if (isFlashOn) CaptureRequest.FLASH_MODE_TORCH else CaptureRequest.FLASH_MODE_OFF
            )
            session.setRepeatingRequest(builder.build(), null, backgroundHandler)
        } catch (_: Exception) {
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                captureSessionRef?.close()
                cameraDeviceRef?.close()
                backgroundThread.quitSafely()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                var isProcessing = false
                var hasDetected = false
                var lastAnalyzedTimestamp = 0L

                // Dedicated ML Kit scanner configured for QR and 2D matrix codes
                val qrScanner = BarcodeScanning.getClient(
                    BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(
                            Barcode.FORMAT_QR_CODE,
                            Barcode.FORMAT_AZTEC,
                            Barcode.FORMAT_DATA_MATRIX
                        )
                        .build()
                )

                // Dedicated ML Kit scanner configured for 1D linear barcodes
                val linearBarcodeScanner = BarcodeScanning.getClient(
                    BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(
                            Barcode.FORMAT_CODE_128,
                            Barcode.FORMAT_CODE_39,
                            Barcode.FORMAT_CODE_93,
                            Barcode.FORMAT_CODABAR,
                            Barcode.FORMAT_EAN_13,
                            Barcode.FORMAT_EAN_8,
                            Barcode.FORMAT_ITF,
                            Barcode.FORMAT_UPC_A,
                            Barcode.FORMAT_UPC_E,
                            Barcode.FORMAT_PDF417
                        )
                        .build()
                )

                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        val camId = backCameraId ?: return
                        try {
                            cameraManager.openCamera(
                                camId,
                                object : CameraDevice.StateCallback() {
                                    override fun onOpened(camera: CameraDevice) {
                                        cameraDeviceRef = camera
                                        try {
                                            surfaceTexture.setDefaultBufferSize(width, height)
                                            val previewSurface = Surface(surfaceTexture)
                                            val builder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                                addTarget(previewSurface)
                                                set(
                                                    CaptureRequest.CONTROL_AF_MODE,
                                                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE
                                                )
                                                set(
                                                    CaptureRequest.FLASH_MODE,
                                                    if (isFlashOn) CaptureRequest.FLASH_MODE_TORCH else CaptureRequest.FLASH_MODE_OFF
                                                )
                                            }
                                            previewBuilderRef = builder
                                            @Suppress("DEPRECATION")
                                            camera.createCaptureSession(
                                                listOf(previewSurface),
                                                object : CameraCaptureSession.StateCallback() {
                                                    override fun onConfigured(session: CameraCaptureSession) {
                                                        captureSessionRef = session
                                                        try {
                                                            session.setRepeatingRequest(
                                                                builder.build(),
                                                                null,
                                                                backgroundHandler
                                                            )
                                                        } catch (_: Exception) {
                                                        }
                                                    }

                                                    override fun onConfigureFailed(session: CameraCaptureSession) {}
                                                },
                                                backgroundHandler
                                            )
                                        } catch (_: Exception) {
                                        }
                                    }

                                    override fun onDisconnected(camera: CameraDevice) {
                                        camera.close()
                                        cameraDeviceRef = null
                                    }

                                    override fun onError(camera: CameraDevice, error: Int) {
                                        camera.close()
                                        cameraDeviceRef = null
                                    }
                                },
                                backgroundHandler
                            )
                        } catch (_: Exception) {
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(
                        surface: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {}

                    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                        try {
                            qrScanner.close()
                            linearBarcodeScanner.close()
                            captureSessionRef?.close()
                            cameraDeviceRef?.close()
                        } catch (_: Exception) {
                        }
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                        val currentTime = System.currentTimeMillis()
                        // Throttle frame processing to every 250 milliseconds
                        if (!hasDetected && !isProcessing && currentTime - lastAnalyzedTimestamp > 250L) {
                            val frameBitmap = bitmap ?: return
                            isProcessing = true
                            lastAnalyzedTimestamp = currentTime

                            val inputImage = InputImage.fromBitmap(frameBitmap, 0)
                            val activeScanner = if (currentScanType == ScanType.BARCODE) {
                                linearBarcodeScanner
                            } else {
                                qrScanner
                            }

                            activeScanner.process(inputImage)
                                .addOnSuccessListener { barcodes ->
                                    for (barcode in barcodes) {
                                        val scannedValue = barcode.rawValue
                                        if (!scannedValue.isNullOrBlank()) {
                                            // Valid QR code or barcode detected
                                            hasDetected = true
                                            currentOnQrScanned(scannedValue)
                                            break
                                        }
                                    }
                                }
                                .addOnCompleteListener {
                                    isProcessing = false
                                }
                        }
                    }
                }
            }
        }
    )
}


/**
 * Bottom Sheet displaying dynamic response fields from piece-lookup API.
 * Automatically checks if workType == "QC" to hit qc-inspection-scan.
 */
@Composable
fun WorkOrderVerifiedSheetContent(
    scanData: PieceLookupData,
    operatorName: String,
    workerBarcode: String,
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onCompleteStandardTask: () -> Unit,
    //QC COMMENTED API
    onCompleteQcTask: () -> Unit,
    onStartBagPackingScan: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val scrollState = rememberScrollState()

    val scanActionText = scanData.scanAction.orEmpty().trim()
    val useScanActionText = (scanData.readyForPacking || scanData.isPackedInBag) && scanActionText.isNotBlank()
    val isReadyForPacking = scanData.readyForPacking && !scanData.isPackedInBag
    val pendingStageName = scanData.nextPendingStage?.stageName?.takeIf { it.isNotBlank() }

    // Automatic check: If workType == "QC" or requiresQcScreen == true
    val isQcStage = !useScanActionText && (
            scanData.nextPendingStage?.workType.equals("QC", ignoreCase = true) ||
                    scanData.nextPendingStage?.requiresQcScreen == true
            )

    val hasActionableStage = isReadyForPacking || isQcStage || pendingStageName != null

    val completedStages = scanData.stages.count { it.isCompletedForPiece }
    val totalStages = scanData.stages.size
    val stageProgressText = if (totalStages > 0) "$completedStages/$totalStages" else "-"

    val currentPendingStageName = when {
        useScanActionText -> scanActionText
        pendingStageName != null -> pendingStageName
        else -> "-"
    }
    val currentWorkType = when {
        useScanActionText -> scanActionText
        !scanData.nextPendingStage?.workType.isNullOrBlank() -> scanData.nextPendingStage.workType
        else -> "-"
    }
    val studentInfo = listOfNotNull(scanData.student?.name, scanData.student?.department)
        .filter { it.isNotBlank() }
        .joinToString(" • ")
        .ifBlank { scanData.garmentName }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(whiteBg)
    ) {
        // Drag handle bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = tokens.extraPadding * 0.8f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(tokens.screenPadding * 2.5f)
                    .height(tokens.extraPadding * 0.35f)
                    .clip(CircleShape)
                    .background(sectionBorder)
            )
        }

        // Header section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
            ) {
                IconPillBadge(
                    text = when {
                        useScanActionText -> scanActionText
                        isQcStage -> "QC Stage Ready"
                        else -> "Piece Verified"
                    },
                    icon = Icons.Outlined.Verified,
                    bgColor = if (isQcStage) yellowBg else greenBg,
                    textColor = if (isQcStage) yellowText else greentext,
                    borderColor = (if (isQcStage) yellowText else greentext).copy(alpha = 0.25f)
                )
                Text(
                    text = scanData.pieceBarcode,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = studentInfo,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier
                    .size(tokens.fieldHeight * 0.9f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                    .clickable(enabled = !isSubmitting) { onDismiss() },
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                color = badgeGrey,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = title_color,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = grey_border)

        // Dynamic content cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(scrollState)
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Card 1: Piece & Work Order Details
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    Text(
                        text = "PIECE INFORMATION",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )

                    InfoTwoColumnRow(
                        leftLabel = "Work Order #",
                        leftValue = scanData.workOrderNumber.ifBlank { "-" },
                        rightLabel = "Job Card Code",
                        rightValue = scanData.jobCardCode.ifBlank { "-" }
                    )

                    InfoTwoColumnRow(
                        leftLabel = "Garment Name",
                        leftValue = scanData.garmentName.ifBlank { "-" },
                        rightLabel = "Piece # / Size",
                        rightValue = "${scanData.pieceNumber.ifBlank { "-" }} (${scanData.size.ifBlank { "-" }})"
                    )

                    InfoTwoColumnRow(
                        leftLabel = "QC Status",
                        leftValue = scanData.qcStatus.ifBlank { "Pending" },
                        rightLabel = "Stage Progress",
                        rightValue = stageProgressText
                    )

                    if (scanData.student != null) {
                        InfoTwoColumnRow(
                            leftLabel = "Student / Roll #",
                            leftValue = "${scanData.student.name} (${scanData.student.rollNumber})",
                            rightLabel = "Department",
                            rightValue = scanData.student.department.ifBlank { "-" }
                        )
                    }
                }
            }

            // Card 2: Assigned Production Task populated with logged-in employee details
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg,
                border = BorderStroke(1.5.dp, Primary)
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ASSIGNED PRODUCTION TASK",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )

                        IconPillBadge(
                            text = currentPendingStageName,
                            icon = Icons.Outlined.Schedule,
                            bgColor = yellowBg,
                            textColor = yellowText,
                            borderColor = yellowText.copy(alpha = 0.35f)
                        )
                    }

                    // Highlighted assigned stage box with dynamic stage icon
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f),
                        color = primary_light
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(tokens.screenPadding),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(tokens.fieldHeight * 2f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                color = whiteBg
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = getStageDrawableRes(currentPendingStageName)),
                                        contentDescription = currentPendingStageName,
                                        tint = Primary,
                                        modifier = Modifier.size(tokens.iconSize * 2)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(tokens.extraPadding))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.15f)
                            ) {
                                Text(
                                    text = "Assigned Stage (Auto-assigned)",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )
                                Text(
                                    text = currentPendingStageName,
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }

                            Text(
                                text = "Active Task",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                        }
                    }

                    val activeOperatorName = operatorName.takeIf { it.isNotBlank() } ?: "-"
                    val activeOperatorId = workerBarcode.takeIf { it.isNotBlank() } ?: "-"

                    InfoTwoColumnRow(
                        leftLabel = "Operator Name",
                        leftValue = activeOperatorName,
                        rightLabel = "Employee ID",
                        rightValue = activeOperatorId
                    )

                    InfoTwoColumnRow(
                        leftLabel = "Assigned Stage",
                        leftValue = currentPendingStageName,
                        rightLabel = "Work Type",
                        rightValue = currentWorkType
                    )
                }
            }
        }
// Hide all action buttons once the piece is already packed in a delivery bag
        if (!scanData.isPackedInBag) {
            HorizontalDivider(thickness = 1.dp, color = grey_border)

            // Action CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(whiteBg)
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding)
            ) {
                AppButton(
                    text = when {
                        isSubmitting -> "Processing..."
                        isReadyForPacking -> scanActionText.ifBlank { "READY_FOR_BAG_PACKING" }
                        isQcStage -> "QC Completed"
                        hasActionableStage -> "Complete $currentPendingStageName"
                        else -> "Done"
                    },
                    onClick = {
                        //QC COMMENTED API
                        when {
                            isReadyForPacking -> onStartBagPackingScan()
                            isQcStage -> {
                                // Automatically submits: pieceBarcode, qcStatus = "Passed", qcNotes = "All checked OK", workerBarcode
                                onCompleteQcTask()
                            }
                            hasActionableStage -> onCompleteStandardTask()
                            else -> onDismiss()
                        }
                    },
                    isLoading = isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Bottom Sheet displaying dynamic worker details from workers/lookup/{barcode} API.
 */
@Composable
fun WorkerVerifiedSheetContent(
    workerData: WorkerLookupData,
    onDismiss: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val scrollState = rememberScrollState()

    val roleDepartmentSubtitle = listOf(workerData.role, workerData.department)
        .filter { it.isNotBlank() }
        .joinToString(" • ")
        .ifBlank { "-" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(whiteBg)
    ) {
        // Drag handle bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = tokens.extraPadding * 0.8f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(tokens.screenPadding * 2.5f)
                    .height(tokens.extraPadding * 0.35f)
                    .clip(CircleShape)
                    .background(sectionBorder)
            )
        }

        // Header section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
            ) {
                IconPillBadge(
                    text = "Worker Verified",
                    icon = Icons.Outlined.Verified,
                    bgColor = greenBg,
                    textColor = greentext,
                    borderColor = greentext.copy(alpha = 0.25f)
                )
                Text(
                    text = workerData.fullName.ifBlank { "-" },
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = roleDepartmentSubtitle,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier
                    .size(tokens.fieldHeight * 0.9f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                    .clickable { onDismiss() },
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                color = badgeGrey,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = title_color,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = grey_border)

        // Worker details card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(scrollState)
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    Text(
                        text = "WORKER INFORMATION",
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )

                    InfoTwoColumnRow(
                        leftLabel = "Member ID",
                        leftValue = workerData.memberId.ifBlank { "-" },
                        rightLabel = "Employee Code",
                        rightValue = workerData.employeeCode.ifBlank { "-" }
                    )

                    InfoTwoColumnRow(
                        leftLabel = "Role",
                        leftValue = workerData.role.ifBlank { "-" },
                        rightLabel = "Department",
                        rightValue = workerData.department.ifBlank { "-" }
                    )

                    InfoTwoColumnRow(
                        leftLabel = "Mobile Number",
                        leftValue = workerData.mobileNumber.ifBlank { "-" },
                        rightLabel = "Sync Status",
                        rightValue = if (workerData.workerQrToken.isNotBlank()) "Saved for Scanning" else "Not Available"
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = grey_border)

        // Bottom dismiss CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(whiteBg)
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding)
        ) {
            AppButton(
                text = "Done",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}