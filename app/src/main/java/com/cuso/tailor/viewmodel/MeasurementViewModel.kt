@file:Suppress("unused")
package com.cuso.tailor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuso.tailor.model.sales.CustomerMeasurementItem
import com.cuso.tailor.model.sales.CustomerMeasurementRecord
import com.cuso.tailor.model.sales.MeasurementDetailData
import com.cuso.tailor.model.sales.MeasurementDetailResponse
import com.cuso.tailor.database.AppDatabase
import com.cuso.tailor.database.entities.PackedBarcodeEntity
import com.cuso.tailor.database.entities.ScannedWorkerEntity
import com.cuso.tailor.model.sales.MeasurementItem
import com.cuso.tailor.repository.ApiRepository
import com.cuso.tailor.repository.SalesRepository
import com.cuso.tailor.view.home.sales.measurements.AvailableGarmentPreset
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import com.cuso.tailor.model.sales.BatchMeasurementTrackingDto
import com.cuso.tailor.model.sales.BulkMeasurementsRequest
import com.cuso.tailor.model.sales.BatchMeasurementTrackingResponse
import com.cuso.tailor.model.sales.BulkMeasurementsResponse
import com.cuso.tailor.model.sales.OrderRosterResponse
import com.cuso.tailor.model.sales.PackBagScanData
import com.cuso.tailor.model.sales.PackBagScanRequest
import com.cuso.tailor.model.sales.PackBagScanResponse
import com.cuso.tailor.model.sales.PieceLookupData
import com.cuso.tailor.model.sales.PieceLookupResponse
import com.cuso.tailor.model.sales.RosterBeneficiaryDto
import com.cuso.tailor.model.sales.RosterReconciliationDto
import com.cuso.tailor.model.sales.SecureScanData
import com.cuso.tailor.model.sales.SecureScanRequest
import com.cuso.tailor.model.sales.SecureScanResponse
import com.google.gson.JsonElement
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable
import java.net.URLEncoder
import kotlin.time.Duration.Companion.milliseconds

sealed class MeasurementsUiState {
    data object Loading : MeasurementsUiState()
    data class Success(
        val items: List<MeasurementItem>,
        val total: Int,
        val totalPages: Int
    ) : MeasurementsUiState()
    data class Error(val message: String) : MeasurementsUiState()
}

sealed interface MeasurementDeleteState {
    data object Idle : MeasurementDeleteState
    data object Loading : MeasurementDeleteState
    data class Success(val message: String?) : MeasurementDeleteState
    data class Error(val message: String) : MeasurementDeleteState
}

sealed interface MeasurementDetailState {
    data object Idle : MeasurementDetailState
    data object Loading : MeasurementDetailState
    data class Success(val detail: MeasurementDetailData) : MeasurementDetailState
    data class Error(val message: String) : MeasurementDetailState
}
/**
 * UI state for the paginated batch measurement tracking list.
 */
data class BatchMeasurementsUiState(
    val items: List<BatchMeasurementTrackingDto> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val totalCount: Int = 0,
    val totalPages: Int = 1,
    val hasNextPage: Boolean = false,
    val errorMessage: String? = null
)
/**
 * UI state for the order roster measurement details screen.
 */
data class OrderRosterUiState(
    val reconciliation: RosterReconciliationDto? = null,
    val beneficiaries: List<RosterBeneficiaryDto> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val totalStudents: Int = 0,
    val totalPages: Int = 1,
    val hasNextPage: Boolean = false,
    val errorMessage: String? = null
)
// Add this sealed interface to MeasurementsViewModel.kt
sealed interface SecureScanUiState {
    data object Idle : SecureScanUiState
    data object Loading : SecureScanUiState
    data class Success(val data: SecureScanData) : SecureScanUiState
    data class Error(val message: String) : SecureScanUiState
}
/**
 * UI state for uploading bulk roster garment measurements.
 */
sealed interface BulkMeasurementSaveState {
    data object Idle : BulkMeasurementSaveState
    data object Loading : BulkMeasurementSaveState
    data class Success(val message: String, val updatedCount: Int) : BulkMeasurementSaveState
    data class Error(val message: String) : BulkMeasurementSaveState
}

sealed interface PieceLookupUiState {
    data object Idle : PieceLookupUiState
    data object Loading : PieceLookupUiState
    data class Success(val data: PieceLookupData) : PieceLookupUiState
    data class Error(val message: String) : PieceLookupUiState
}

private const val PIECE_LOOKUP_URL = "/api/services/production/floor/piece-lookup"
private const val MEASUREMENT_VIEW_ONE_URL = "/api/sales/customers/measurements/view-one"
// Replace with your exact backend path if different
private const val BATCH_MEASUREMENT_TRACKING_URL = "/api/sales/orders/roster/measurements/view-all"
private const val ORDER_ROSTER_BASE_URL = "/api/sales/orders"
private const val SECURE_SCAN_URL = "/api/services/production/floor/piece/secure-scan"
private const val QC_INSPECTION_SCAN_URL = "/api/services/production/floor/qc-inspection-scan"
private const val WORKER_LOOKUP_URL = "/api/services/production/floor/workers/lookup"
private const val PACK_BAG_SCAN_URL = "/api/services/production/floor/pack-bag-scan"
private const val RESOLVE_SCAN_URL = "/api/services/production/floor/resolve-scan"
private const val BAG_LOOKUP_URL = "/api/services/production/floor/bag-lookup"

sealed interface PackBagScanUiState {
    data object Idle : PackBagScanUiState
    data object Loading : PackBagScanUiState
    data class Success(val data: PackBagScanData, val message: String) : PackBagScanUiState
    data class Error(val message: String) : PackBagScanUiState
}

@Serializable
data class WorkerLookupResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: WorkerLookupData? = null
)

@Serializable
data class WorkerLookupData(
    val workerId: String = "",
    val fullName: String = "",
    val role: String = "",
    val mobileNumber: String = "",
    val memberId: String = "",
    val employeeCode: String = "",
    val department: String = "",
    val workerQrToken: String = ""
)

sealed interface WorkerLookupUiState {
    data object Idle : WorkerLookupUiState
    data object Loading : WorkerLookupUiState
    data class Success(val data: WorkerLookupData, val message: String? = null) : WorkerLookupUiState
    data class Error(val message: String) : WorkerLookupUiState
}

sealed interface QcInspectionUiState {
    data object Idle : QcInspectionUiState
    data object Loading : QcInspectionUiState
    data class Success(val message: String) : QcInspectionUiState
    data class Error(val message: String) : QcInspectionUiState
}

@Serializable
data class ResolveScanRequest(
    val scannedCode: String
)

@Serializable
data class ResolveScanResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: ResolveScanData? = null
)

@Serializable
data class ResolveScanData(
    val entityType: String = "",
    val packingStatus: String = "",
    val status: String = "",
    val qrToken: String = "",
    val bagQrToken: String = "",
    val bagBarcode: String = "",
    val barcode: String = "",
    val message: String? = null
)

sealed interface ResolveScanUiState {
    data object Idle : ResolveScanUiState
    data object Loading : ResolveScanUiState
    data class BagReadyForQr(val savedQrToken: String, val message: String) : ResolveScanUiState
    data class BagFullyPacked(val message: String) : ResolveScanUiState
    data class Error(val message: String) : ResolveScanUiState
}

@Serializable
data class BagLookupResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: BagLookupData? = null
)

@Serializable
data class BagLookupData(
    val orderInfo: BagOrderInfoDto? = null,
    val studentInfo: BagStudentInfoDto? = null,
    val bagBarcode: String = "",
    val summary: BagSummaryDto? = null,
    val garments: List<BagGarmentDto> = emptyList()
)

@Serializable
data class BagOrderInfoDto(
    val salesOrderId: String = "",
    val orderCode: String = "",
    val institutionName: String = ""
)

@Serializable
data class BagStudentInfoDto(
    val rosterId: String = "",
    val beneficiaryCode: String = "",
    val name: String = "",
    val rollNumber: String = "",
    val department: String = "",
    val designationOrSection: String = "",
    val status: String = "",
    val packingStatus: String = ""
)

@Serializable
data class BagSummaryDto(
    val totalPieces: Int = 0,
    val qcPassed: Int = 0,
    val reworkPending: Int = 0,
    val packedInBag: Int = 0
)

@Serializable
data class BagWorkerRefDto(
    val workerId: String = "",
    val name: String = "",
    val workerBarcode: String = ""
)

@Serializable
data class BagStageTimelineDto(
    val stageId: String = "",
    val stageName: String = "",
    val outcome: String = "",
    val completedBy: BagWorkerRefDto? = null,
    val completedAt: String = "",
    val pieceRateAmount: Double = 0.0,
    val notes: String = ""
)

@Serializable
data class BagWorkerInvolvedDto(
    val stageName: String = "",
    val workerName: String = "",
    val workerBarcode: String = "",
    val pieceRateAmount: Double = 0.0,
    val completedAt: String = ""
)

@Serializable
data class BagGarmentDto(
    val pieceTagId: String = "",
    val pieceBarcode: String = "",
    val jobCardCode: String = "",
    val workOrderNumber: String = "",
    val garmentName: String = "",
    val size: String = "",
    val pieceIndex: Int = 0,
    val totalPieces: Int = 0,
    val currentStage: String = "",
    val stageStatus: String = "",
    val qcStatus: String = "",
    val qcNotes: String = "",
    val reworkCount: Int = 0,
    val reworkHistory: List<JsonElement> = emptyList(),
    val isPackedInBag: Boolean = false,
    val packedAt: String = "",
    val packedBy: BagWorkerRefDto? = null,
    val stageTimeline: List<BagStageTimelineDto> = emptyList(),
    val workersInvolved: List<BagWorkerInvolvedDto> = emptyList()
)

sealed interface BagLookupUiState {
    data object Idle : BagLookupUiState
    data object Loading : BagLookupUiState
    data class Success(val data: BagLookupData) : BagLookupUiState
    data class Error(val message: String) : BagLookupUiState
}

@HiltViewModel
class MeasurementsViewModel @Inject constructor(
    private val repository: SalesRepository,
    private val apiRepository: ApiRepository,
    private val appDatabase: AppDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow<MeasurementsUiState>(MeasurementsUiState.Loading)
    val uiState: StateFlow<MeasurementsUiState> = _uiState.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private val _canLoadMore = MutableStateFlow(false)
    val canLoadMore: StateFlow<Boolean> = _canLoadMore.asStateFlow()

    // Delete operation state
    private val _deleteState = MutableStateFlow<MeasurementDeleteState>(MeasurementDeleteState.Idle)
    val deleteState: StateFlow<MeasurementDeleteState> = _deleteState.asStateFlow()

    private var currentPage = 1
    private var totalPages = 1
    private val loadedItems = mutableListOf<MeasurementItem>()

    // Dynamic customer measurements for Available Measurements Dialog
    private val _availableGarments = MutableStateFlow<List<AvailableGarmentPreset>>(emptyList())
    val availableGarments: StateFlow<List<AvailableGarmentPreset>> = _availableGarments.asStateFlow()

    private val _isLoadingAvailableGarments = MutableStateFlow(false)
    val isLoadingAvailableGarments: StateFlow<Boolean> = _isLoadingAvailableGarments.asStateFlow()

    // Single Measurement Detail (view-one API)
    private val _measurementDetailState =
        MutableStateFlow<MeasurementDetailState>(MeasurementDetailState.Idle)
    val measurementDetailState: StateFlow<MeasurementDetailState> =
        _measurementDetailState.asStateFlow()

    fun fetchMeasurementDetail(measurementId: String) {
        if (measurementId.isBlank()) {
            _measurementDetailState.update {
                MeasurementDetailState.Error("Measurement ID is missing")
            }
            return
        }

        viewModelScope.launch {
            _measurementDetailState.update { MeasurementDetailState.Loading }

            val result = apiRepository.request<MeasurementDetailResponse> {
                get("$MEASUREMENT_VIEW_ONE_URL/$measurementId")
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        _measurementDetailState.update {
                            MeasurementDetailState.Success(data)
                        }
                    } else {
                        _measurementDetailState.update {
                            MeasurementDetailState.Error("Failed to load measurement details")
                        }
                    }
                },
                onFailure = { error ->
                    _measurementDetailState.update {
                        MeasurementDetailState.Error(
                            error.message ?: "Failed to load measurement details"
                        )
                    }
                }
            )
        }
    }

    fun clearMeasurementDetail() {
        _measurementDetailState.update { MeasurementDetailState.Idle }
    }

    fun formatMeasuredDate(isoDate: String?): String = formatIsoDate(isoDate)

    init {
        loadMeasurements()
    }

    fun loadMeasurements() {
        viewModelScope.launch {
            _uiState.update { MeasurementsUiState.Loading }
            currentPage = 1
            loadedItems.clear()

            val result = repository.getMeasurements(page = 1, limit = 10)

            result.fold(
                onSuccess = { response ->
                    val newItems = response.data.map { it.toUiItem() }
                    loadedItems.addAll(newItems)

                    totalPages = 1
                    _canLoadMore.update { currentPage < totalPages }

                    _uiState.update {
                        MeasurementsUiState.Success(
                            items = loadedItems.toList(),
                            total = loadedItems.size,
                            totalPages = totalPages
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        MeasurementsUiState.Error(error.message ?: "Failed to load measurements")
                    }
                }
            )
        }
    }

    fun loadMoreMeasurements(page: Int? = null) {
        if (_isLoadingMore.value || !_canLoadMore.value) return

        viewModelScope.launch {
            _isLoadingMore.update { true }
            val nextPage = page ?: (currentPage + 1)

            val result = repository.getMeasurements(page = nextPage, limit = 10)

            result.fold(
                onSuccess = { response ->
                    val newItems = response.data.map { it.toUiItem() }

                    if (newItems.isNotEmpty()) {
                        currentPage = nextPage
                        loadedItems.addAll(newItems)
                        _canLoadMore.update { currentPage < totalPages }

                        _uiState.update {
                            MeasurementsUiState.Success(
                                items = loadedItems.toList(),
                                total = loadedItems.size,
                                totalPages = totalPages
                            )
                        }
                    } else {
                        _canLoadMore.update { false }
                    }
                    _isLoadingMore.update { false }
                },
                onFailure = {
                    _isLoadingMore.update { false }
                }
            )
        }
    }

    /**
     * Resets the delete operation state to Idle.
     */
    fun resetDeleteState() {
        _deleteState.update { MeasurementDeleteState.Idle }
    }

    /**
     * Calls repository to delete measurement and updates the local list on success.
     */
    fun deleteMeasurement(id: String) {
        viewModelScope.launch {
            _deleteState.update { MeasurementDeleteState.Loading }
            val result = repository.deleteMeasurement(id)

            result.fold(
                onSuccess = { message ->
                    loadedItems.removeAll { it.id == id }
                    _uiState.update {
                        MeasurementsUiState.Success(
                            items = loadedItems.toList(),
                            total = loadedItems.size,
                            totalPages = totalPages
                        )
                    }
                    _deleteState.update { MeasurementDeleteState.Success(message) }
                },
                onFailure = { error ->
                    _deleteState.update {
                        MeasurementDeleteState.Error(error.message ?: "Failed to delete measurement")
                    }
                }
            )
        }
    }

    /**
     * Fetches dynamic measurements for a specific customer with comprehensive debug logging.
     */
    fun fetchAvailableGarments(customerId: String? = null) {

        if (customerId.isNullOrBlank()) {
            return
        }

        viewModelScope.launch {
            _isLoadingAvailableGarments.update { true }

            val result = repository.fetchCustomerMeasurements(customerId = customerId)

            result.fold(
                onSuccess = { response ->
                    val presets = response.data.mapIndexed { index, record ->
                        record.toPreset(isSelected = index == 0)
                    }
                    _availableGarments.update { presets }
                    _isLoadingAvailableGarments.update { false }
                },
                onFailure = { _ ->
                    _isLoadingAvailableGarments.update { false }
                }
            )
        }
    }

    private fun CustomerMeasurementRecord.toPreset(isSelected: Boolean): AvailableGarmentPreset {
        val displayName = garment?.displayName?.takeIf { it.isNotBlank() }
            ?: garment?.name?.takeIf { it.isNotBlank() }
            ?: garmentCategory?.displayName?.takeIf { it.isNotBlank() }
            ?: garmentCategory?.name?.takeIf { it.isNotBlank() }
            ?: "-"

        return AvailableGarmentPreset(
            id = id.ifBlank { garment?.id.orEmpty() },
            name = displayName,
            imageUrl = garment?.imageUrl ?: garmentCategory?.image,
            isSelected = isSelected
        )
    }

    private fun CustomerMeasurementItem.toUiItem(): MeasurementItem {
        val garment = latestMeasurement?.garment?.displayName?.takeIf { it.isNotBlank() }
            ?: latestMeasurement?.garment?.name?.takeIf { it.isNotBlank() }
            ?: "-"
        val category = latestMeasurement?.garmentCategory?.displayName?.takeIf { it.isNotBlank() }
            ?: latestMeasurement?.garmentCategory?.name?.takeIf { it.isNotBlank() }
            ?: "-"

        return MeasurementItem(
            id = latestMeasurement?.id.orEmpty().ifBlank { customer?.id.orEmpty() },
            customerId = customer?.id.orEmpty(),
            customerName = customer?.fullName?.takeIf { it.isNotBlank() } ?: "-",
            contact = customer?.mobileNumber?.takeIf { it.isNotBlank() } ?: "-",
            customerCode = customer?.customerCode?.takeIf { it.isNotBlank() } ?: "-",
            garmentName = garment,
            categoryName = category,
            measuredDate = formatIsoDate(latestMeasurement?.measuredAt ?: latestMeasurement?.createdAt),
            status = latestMeasurement?.status?.takeIf { it.isNotBlank() } ?: "-",
            profileImageUrl = customer?.profilePicture?.url
        )
    }

    private fun formatIsoDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val inputFormats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd"
            )
            var parsedDate: java.util.Date? = null
            for (pattern in inputFormats) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    parsedDate = sdf.parse(isoDate)
                    if (parsedDate != null) break
                } catch (_: Exception) {}
            }
            parsedDate?.let {
                val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                outputFormat.format(it)
            } ?: isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    //Badge Measurement list
    // Batch measurement tracking list state
    private val _batchMeasurementsState = MutableStateFlow(BatchMeasurementsUiState())
    val batchMeasurementsState: StateFlow<BatchMeasurementsUiState> = _batchMeasurementsState.asStateFlow()

    private var batchSearchQuery: String = ""
    private var batchSearchJob: Job? = null
    private val batchPageLimit = 10

    /**
     * Fetches the batch measurement tracking list using ApiRepository.
     */
    fun fetchBatchMeasurements(
        reset: Boolean = true,
        search: String = batchSearchQuery
    ) {
        val currentState = _batchMeasurementsState.value

        // Prevent duplicate concurrent requests or loading past the last page
        if (currentState.isInitialLoading || currentState.isLoadingMore) return
        if (!reset && !currentState.hasNextPage) return

        val targetPage = if (reset) 1 else currentState.currentPage + 1
        batchSearchQuery = search.trim()

        _batchMeasurementsState.update {
            it.copy(
                isInitialLoading = reset,
                isLoadingMore = !reset,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val queryBuilder = StringBuilder("$BATCH_MEASUREMENT_TRACKING_URL?page=$targetPage&limit=$batchPageLimit")
            if (batchSearchQuery.isNotBlank()) {
                val encodedSearch = URLEncoder.encode(batchSearchQuery, "UTF-8")
                queryBuilder.append("&search=$encodedSearch")
            }

            val result = apiRepository.request<BatchMeasurementTrackingResponse> {
                get(queryBuilder.toString())
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        val mergedList = if (reset) {
                            response.data
                        } else {
                            (_batchMeasurementsState.value.items + response.data)
                                .distinctBy { it.salesOrderId }
                        }

                        _batchMeasurementsState.update {
                            BatchMeasurementsUiState(
                                items = mergedList,
                                isInitialLoading = false,
                                isLoadingMore = false,
                                currentPage = response.pagination?.page ?: targetPage,
                                totalCount = response.pagination?.total ?: mergedList.size,
                                totalPages = response.pagination?.totalPages ?: 1,
                                hasNextPage = response.pagination?.hasNextPage ?: false,
                                errorMessage = null
                            )
                        }
                    } else {
                        _batchMeasurementsState.update {
                            it.copy(
                                isInitialLoading = false,
                                isLoadingMore = false,
                                errorMessage = response.message.ifBlank {
                                    "Failed to load measurement tracking list"
                                }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _batchMeasurementsState.update {
                        it.copy(
                            isInitialLoading = false,
                            isLoadingMore = false,
                            errorMessage = error.message ?: "Failed to load measurement tracking list"
                        )
                    }
                }
            )
        }
    }

    /**
     * Triggers a debounced search request for the batch measurement tracking list.
     */
    fun onBatchSearchChanged(query: String) {
        batchSearchJob?.cancel()
        batchSearchJob = viewModelScope.launch {
            delay(350L.milliseconds)
            fetchBatchMeasurements(reset = true, search = query)
        }
    }

    /**
     * Loads the next page of batch measurement tracking records.
     */
    fun loadMoreBatchMeasurements() {
        fetchBatchMeasurements(reset = false)
    }

    // Order roster detail state
    private val _orderRosterState = MutableStateFlow(OrderRosterUiState())
    val orderRosterState: StateFlow<OrderRosterUiState> = _orderRosterState.asStateFlow()

    private var rosterSearchQuery: String = ""
    private var rosterSearchJob: Job? = null
    private val rosterPageLimit = 10

    /**
     * Fetches paginated roster beneficiaries and reconciliation data for an order.
     */
    fun fetchOrderRoster(
        orderId: String,
        reset: Boolean = true,
        search: String = rosterSearchQuery
    ) {
        if (orderId.isBlank()) {
            _orderRosterState.update {
                it.copy(
                    isInitialLoading = false,
                    isLoadingMore = false,
                    errorMessage = "Sales order ID is missing"
                )
            }
            return
        }

        val currentState = _orderRosterState.value
        // Allow reset requests even if pagination from a previous screen was in flight
        if (reset && currentState.isInitialLoading) return
        if (!reset && (currentState.isInitialLoading || currentState.isLoadingMore || !currentState.hasNextPage)) return

        val targetPage = if (reset) 1 else currentState.currentPage + 1
        rosterSearchQuery = search.trim()

        _orderRosterState.update {
            it.copy(
                isInitialLoading = reset,
                isLoadingMore = !reset,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val urlBuilder = StringBuilder(
                "$ORDER_ROSTER_BASE_URL/$orderId/roster/view-all?page=$targetPage&limit=$rosterPageLimit"
            )
            if (rosterSearchQuery.isNotBlank()) {
                val encodedSearch = URLEncoder.encode(rosterSearchQuery, "UTF-8")
                urlBuilder.append("&search=$encodedSearch")
            }

            val result = apiRepository.request<OrderRosterResponse> {
                get(urlBuilder.toString())
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        val mergedBeneficiaries = if (reset) {
                            data.beneficiaries
                        } else {
                            (_orderRosterState.value.beneficiaries + data.beneficiaries)
                                .distinctBy { it.id }
                        }

                        _orderRosterState.update {
                            OrderRosterUiState(
                                reconciliation = data.reconciliation ?: it.reconciliation,
                                beneficiaries = mergedBeneficiaries,
                                isInitialLoading = false,
                                isLoadingMore = false,
                                currentPage = response.pagination?.page ?: targetPage,
                                totalStudents = response.pagination?.total ?: mergedBeneficiaries.size,
                                totalPages = response.pagination?.totalPages ?: 1,
                                hasNextPage = response.pagination?.hasNextPage ?: false,
                                errorMessage = null
                            )
                        }
                    } else {
                        _orderRosterState.update {
                            it.copy(
                                isInitialLoading = false,
                                isLoadingMore = false,
                                errorMessage = response.message.ifBlank {
                                    "Failed to load roster measurements"
                                }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _orderRosterState.update {
                        it.copy(
                            isInitialLoading = false,
                            isLoadingMore = false,
                            errorMessage = error.message ?: "Failed to load roster measurements"
                        )
                    }
                }
            )
        }
    }

    /**
     * Triggers a debounced search on the order roster list.
     */
    fun onRosterSearchChanged(orderId: String, query: String) {
        rosterSearchJob?.cancel()
        rosterSearchJob = viewModelScope.launch {
            delay(350L.milliseconds)
            fetchOrderRoster(orderId = orderId, reset = true, search = query)
        }
    }

    /**
     * Loads the next page of beneficiaries when scrolling near the end.
     */
    fun loadMoreOrderRoster(orderId: String) {
        fetchOrderRoster(orderId = orderId, reset = false)
    }
    /**
     * Resets roster state when leaving the details screen.
     */
    fun clearOrderRoster() {
        rosterSearchJob?.cancel()
        rosterSearchQuery = ""
        _orderRosterState.update { OrderRosterUiState() }
    }

    private val _bulkSaveState =
        MutableStateFlow<BulkMeasurementSaveState>(BulkMeasurementSaveState.Idle)
    val bulkSaveState: StateFlow<BulkMeasurementSaveState> = _bulkSaveState.asStateFlow()

    /**
     * Uploads bulk garment measurements for one or more roster entries and refreshes the roster.
     */
    fun saveBulkMeasurements(
        orderId: String,
        request: BulkMeasurementsRequest
    ) {
        if (orderId.isBlank()) {
            _bulkSaveState.update { BulkMeasurementSaveState.Error("Sales order ID is missing") }
            return
        }
        if (request.entries.isEmpty()) {
            _bulkSaveState.update {
                BulkMeasurementSaveState.Error("Please enter at least one measurement value")
            }
            return
        }

        viewModelScope.launch {
            _bulkSaveState.update { BulkMeasurementSaveState.Loading }

            val result = apiRepository.request<BulkMeasurementsResponse> {
                put("$ORDER_ROSTER_BASE_URL/$orderId/roster/bulk-measurements", request)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        val successMessage = response.data?.message?.takeIf { it.isNotBlank() }
                            ?: response.message.ifBlank { "Measurements saved successfully" }
                        val count = response.data?.updatedCount ?: request.entries.size

                        // Refresh order roster so list progress reflects the newly saved measurements
                        fetchOrderRoster(orderId = orderId, reset = true, search = rosterSearchQuery)
                        _bulkSaveState.update {
                            BulkMeasurementSaveState.Success(
                                message = successMessage,
                                updatedCount = count
                            )
                        }
                    } else {
                        _bulkSaveState.update {
                            BulkMeasurementSaveState.Error(
                                response.message.ifBlank { "Failed to save measurements" }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _bulkSaveState.update {
                        BulkMeasurementSaveState.Error(
                            error.message ?: "Failed to save measurements"
                        )
                    }
                }
            )
        }
    }

    /**
     * Resets the bulk measurement save state back to Idle.
     */
    fun resetBulkSaveState() {
        _bulkSaveState.update { BulkMeasurementSaveState.Idle }
    }

    /**
     * Sends piece barcode and worker barcode to the secure-scan endpoint.
     */
    private val _pieceLookupState = MutableStateFlow<PieceLookupUiState>(PieceLookupUiState.Idle)
    val pieceLookupState: StateFlow<PieceLookupUiState> = _pieceLookupState.asStateFlow()

    private val _workerLookupState = MutableStateFlow<WorkerLookupUiState>(WorkerLookupUiState.Idle)
    val workerLookupState: StateFlow<WorkerLookupUiState> = _workerLookupState.asStateFlow()

    val savedWorker: StateFlow<ScannedWorkerEntity?> = appDatabase.scannedWorkerDao()
        .observeSavedWorker()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    val savedPackedBarcode: StateFlow<PackedBarcodeEntity?> = appDatabase.packedBarcodeDao()
        .observeSavedPackedBarcode()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    private val _secureScanState = MutableStateFlow<SecureScanUiState>(SecureScanUiState.Idle)
    val secureScanState: StateFlow<SecureScanUiState> = _secureScanState.asStateFlow()

    private val _qcInspectionState = MutableStateFlow<QcInspectionUiState>(QcInspectionUiState.Idle)
    val qcInspectionState: StateFlow<QcInspectionUiState> = _qcInspectionState.asStateFlow()

    private val _packBagScanState = MutableStateFlow<PackBagScanUiState>(PackBagScanUiState.Idle)
    val packBagScanState: StateFlow<PackBagScanUiState> = _packBagScanState.asStateFlow()

    private val _resolveScanState = MutableStateFlow<ResolveScanUiState>(ResolveScanUiState.Idle)
    val resolveScanState: StateFlow<ResolveScanUiState> = _resolveScanState.asStateFlow()

    private val _bagLookupState = MutableStateFlow<BagLookupUiState>(BagLookupUiState.Idle)
    val bagLookupState: StateFlow<BagLookupUiState> = _bagLookupState.asStateFlow()

    private val _bagLookupData = MutableStateFlow<BagLookupData?>(null)
    val bagLookupData: StateFlow<BagLookupData?> = _bagLookupData.asStateFlow()

    private val _lastBagLookupToken = MutableStateFlow("")
    val lastBagLookupToken: StateFlow<String> = _lastBagLookupToken.asStateFlow()

    /**
     * Fetches master bag and worker stage history by bag token or barcode.
     */
    fun fetchBagLookup(bagTokenOrCode: String) {
        val cleanToken = bagTokenOrCode.trim()
        if (cleanToken.isBlank()) {
            _bagLookupState.update { BagLookupUiState.Error("Bag barcode or token is missing") }
            return
        }

        _lastBagLookupToken.update { cleanToken }

        viewModelScope.launch {
            _bagLookupState.update { BagLookupUiState.Loading }

            val encodedToken = URLEncoder.encode(cleanToken, "UTF-8")
            val result = apiRepository.request<BagLookupResponse> {
                get("$BAG_LOOKUP_URL/$encodedToken")
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        _bagLookupData.update { data }
                        _bagLookupState.update { BagLookupUiState.Success(data) }
                    } else {
                        _bagLookupState.update {
                            BagLookupUiState.Error(
                                response.message?.ifBlank { "Failed to load bag details" }
                                    ?: "Failed to load bag details"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _bagLookupState.update {
                        BagLookupUiState.Error(error.message ?: "Failed to load bag details")
                    }
                }
            )
        }
    }

    /**
     * Resets the bag lookup navigation event back to Idle without clearing loaded details.
     */
    fun resetBagLookupState() {
        _bagLookupState.update { BagLookupUiState.Idle }
    }

    /**
     * Clears stored bag lookup details when leaving BundleDetailsScreen.
     */
    fun clearBagLookupData() {
        _bagLookupData.update { null }
        _lastBagLookupToken.update { "" }
        _bagLookupState.update { BagLookupUiState.Idle }
    }

    /**
     * Resolves a scanned barcode entity type (WORKER, ORDER_NUMBER, or BAG) before routing.
     */
    fun resolveScan(barcode: String) {
        if (barcode.isBlank()) {
            _resolveScanState.update { ResolveScanUiState.Error("Barcode is missing") }
            return
        }

        viewModelScope.launch {
            _resolveScanState.update { ResolveScanUiState.Loading }

            val cleanBarcode = barcode.trim()
            val request = ResolveScanRequest(
                scannedCode = cleanBarcode
            )

            // Change post(...) to patch(...) if your backend route expects HTTP PATCH
            val result = apiRepository.request<ResolveScanResponse> {
                post(RESOLVE_SCAN_URL, request)
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        val entityType = data.entityType
                            .replace("_", " ")
                            .trim()
                            .uppercase()
                        when {
                            entityType == "WORKER" -> {
                                // Clear resolve state and trigger existing worker lookup flow
                                _resolveScanState.update { ResolveScanUiState.Idle }
                                fetchWorkerLookup(barcode = cleanBarcode)
                            }
                            entityType == "ORDER NUMBER" || entityType == "ORDER" -> {
                                // Fetch full bag and worker stage history for BundleDetailsScreen
                                val bagTokenOrCode = data.qrToken.ifBlank {
                                        data.bagBarcode.ifBlank {
                                            data.barcode.ifBlank { cleanBarcode }
                                        }
                                }.trim()
                                _resolveScanState.update { ResolveScanUiState.Idle }
                                fetchBagLookup(bagTokenOrCode = bagTokenOrCode)
                            }
                            entityType == "BAG" ||
                                    entityType == "PACKING BAG" ||
                                    entityType == "DELIVERY BAG" -> {
                                val effectiveStatus = data.packingStatus
                                    .ifBlank { data.status }
                                    .trim()
                                    .uppercase()
                                val isFullyPacked = effectiveStatus == "FULLY_PACKED" ||
                                        effectiveStatus == "FULLY PACKED"

                                if (isFullyPacked) {
                                    // Fetch bag details using the Room DB packedBarcodeId or fallback to bag token/code
                                    val savedPackedId = appDatabase.packedBarcodeDao()
                                        .getSavedPackedBarcode()
                                        ?.packedBarcodeId
                                        ?.trim()
                                        .orEmpty()
                                    val tokenToFetch = savedPackedId.ifBlank {
                                        data.qrToken.ifBlank {
                                            data.bagQrToken.ifBlank {
                                                data.bagBarcode.ifBlank { cleanBarcode }
                                            }
                                        }.trim()
                                    }
                                    _resolveScanState.update { ResolveScanUiState.Idle }
                                    fetchBagLookup(bagTokenOrCode = tokenToFetch)
                                } else {
                                    // Save bag QR token in Room DB (packed_barcode table) and navigate to QR scan
                                    val tokenToSave = data.qrToken.ifBlank {
                                        data.bagQrToken.ifBlank {
                                            data.bagBarcode.ifBlank { cleanBarcode }
                                        }
                                    }.trim()

                                    appDatabase.packedBarcodeDao().upsertPackedBarcode(
                                        PackedBarcodeEntity(
                                            id = 1,
                                            packedBarcodeId = tokenToSave
                                        )
                                    )

                                    val readyMessage = data.message?.takeIf { it.isNotBlank() }
                                        ?: response.message?.takeIf { it.isNotBlank() }
                                        ?: "Packing bag ready. Scan piece QR."
                                    _resolveScanState.update {
                                        ResolveScanUiState.BagReadyForQr(
                                            savedQrToken = tokenToSave,
                                            message = readyMessage
                                        )
                                    }
                                }
                            }
                            else -> {
                                _resolveScanState.update {
                                    ResolveScanUiState.Error(
                                        "Unsupported scan entity type: ${data.entityType.ifBlank { "Unknown" }}"
                                    )
                                }
                            }
                        }
                    } else {
                        _resolveScanState.update {
                            ResolveScanUiState.Error(
                                response.message?.ifBlank { "Unable to resolve barcode" }
                                    ?: "Unable to resolve barcode"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _resolveScanState.update {
                        ResolveScanUiState.Error(error.message ?: "Failed to resolve barcode")
                    }
                }
            )
        }
    }

    /**
     * Resets resolve scan state back to Idle.
     */
    fun resetResolveScanState() {
        _resolveScanState.update { ResolveScanUiState.Idle }
    }

    /**
     * Step 1: Look up piece details by barcode when scanned.
     * Passes the barcode in both URL path and header.
     */
    fun fetchPieceLookup(pieceBarcode: String) {
        if (pieceBarcode.isBlank()) {
            _pieceLookupState.update { PieceLookupUiState.Error("Piece barcode is missing") }
            return
        }

        viewModelScope.launch {
            _pieceLookupState.update { PieceLookupUiState.Loading }

            val cleanBarcode = pieceBarcode.trim()
            val encodedBarcode = URLEncoder.encode(cleanBarcode, "UTF-8")

            val result = apiRepository.request<PieceLookupResponse> {
                get("$PIECE_LOOKUP_URL/$encodedBarcode")
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        if (data.readyForPacking && !data.isPackedInBag) {
                            val savedPackedBarcodeId = appDatabase.packedBarcodeDao()
                                .getSavedPackedBarcode()
                                ?.packedBarcodeId
                                ?.trim()
                                .orEmpty()
                            if (savedPackedBarcodeId.isNotBlank()) {
                                // Auto-submit pack-bag-scan using the lookup pieceBarcode and stored Room DB packedBarcodeId
                                _pieceLookupState.update { PieceLookupUiState.Idle }
                                performPackBagScan(
                                    pieceBarcode = cleanBarcode,
                                    scannedBagCode = savedPackedBarcodeId
                                )
                            } else {
                                // No packing barcode saved yet; open bottom sheet to let user scan and save it
                                _pieceLookupState.update { PieceLookupUiState.Success(data) }
                            }
                        } else {
                            _pieceLookupState.update { PieceLookupUiState.Success(data) }
                        }
                    } else {
                        _pieceLookupState.update {
                            PieceLookupUiState.Error(
                                response.message?.ifBlank { "Piece not found" } ?: "Piece not found"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _pieceLookupState.update {
                        PieceLookupUiState.Error(error.message ?: "Failed to lookup piece")
                    }
                }
            )
        }
    }

    /**
     * Resets piece lookup state back to Idle.
     */
    fun resetPieceLookupState() {
        _pieceLookupState.update { PieceLookupUiState.Idle }
    }

    /**
     * Looks up worker details by scanned barcode using ApiRepository.
     */
    fun fetchWorkerLookup(barcode: String) {
        if (barcode.isBlank()) {
            _workerLookupState.update { WorkerLookupUiState.Error("Worker barcode is missing") }
            return
        }

        viewModelScope.launch {
            _workerLookupState.update { WorkerLookupUiState.Loading }

            val cleanBarcode = barcode.trim()
            val encodedBarcode = URLEncoder.encode(cleanBarcode, "UTF-8")

            val result = apiRepository.request<WorkerLookupResponse> {
                get("$WORKER_LOOKUP_URL/$encodedBarcode")
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        // Save or replace the active worker and workerQrToken in Room DB
                        appDatabase.scannedWorkerDao().upsertWorker(
                            ScannedWorkerEntity(
                                id = 1,
                                workerId = data.workerId,
                                fullName = data.fullName,
                                role = data.role,
                                mobileNumber = data.mobileNumber,
                                memberId = data.memberId,
                                employeeCode = data.employeeCode,
                                department = data.department,
                                workerQrToken = data.workerQrToken
                            )
                        )
                        _workerLookupState.update {
                            WorkerLookupUiState.Success(
                                data = data,
                                message = response.message
                            )
                        }
                    } else {
                        _workerLookupState.update {
                            WorkerLookupUiState.Error(
                                response.message?.ifBlank { "Worker not found" } ?: "Worker not found"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _workerLookupState.update {
                        WorkerLookupUiState.Error(error.message ?: "Failed to lookup worker")
                    }
                }
            )
        }
    }

    /**
     * Resets worker lookup state back to Idle.
     */
    fun resetWorkerLookupState() {
        _workerLookupState.update { WorkerLookupUiState.Idle }
    }

    /**
     * Returns the saved workerQrToken from Room DB if available; otherwise falls back to organization memberId.
     */
    private suspend fun resolveEffectiveWorkerBarcode(fallbackWorkerBarcode: String): String {
        val savedToken = appDatabase.scannedWorkerDao().getSavedWorker()?.workerQrToken
        return savedToken?.takeIf { it.isNotBlank() } ?: fallbackWorkerBarcode.trim()
    }

    /**
     * Step 2: Commits the secure scan when Continue button is clicked.
     */
    fun performSecureScan(pieceBarcode: String, workerBarcode: String, targetStageId: String? = null) {
        if (pieceBarcode.isBlank()) {
            _secureScanState.update { SecureScanUiState.Error("Piece barcode is missing") }
            return
        }

        viewModelScope.launch {
            val effectiveWorkerBarcode = resolveEffectiveWorkerBarcode(workerBarcode)
            if (effectiveWorkerBarcode.isBlank()) {
                _secureScanState.update { SecureScanUiState.Error("Worker barcode is missing") }
                return@launch
            }

            _secureScanState.update { SecureScanUiState.Loading }

            val request = SecureScanRequest(
                pieceBarcode = pieceBarcode.trim(),
                workerBarcode = effectiveWorkerBarcode,
                targetStageId = targetStageId?.trim()?.takeIf { it.isNotBlank() }
            )

            val result = apiRepository.request<SecureScanResponse> {
                patch(SECURE_SCAN_URL, request)
            }

            result.fold(
                onSuccess = { response ->
                    val responseData = response.data
                    if (response.success && responseData != null) {
                        _secureScanState.update {
                            SecureScanUiState.Success(responseData)
                        }
                    } else {
                        _secureScanState.update {
                            SecureScanUiState.Error(
                                response.message?.ifBlank { "Scan verification failed" }
                                    ?: "Scan verification failed"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _secureScanState.update {
                        SecureScanUiState.Error(error.message ?: "Network error during scan verification")
                    }
                }
            )
        }
    }

    /**
     * Resets the secure scan state back to Idle.
     */
    fun resetSecureScanState() {
        _secureScanState.update { SecureScanUiState.Idle }
    }

    /**
     * Hits /api/services/production/floor/qc-inspection-scan when workType is QC.
     */
    fun submitQcInspectionScan(
        pieceBarcode: String,
        workerBarcode: String,
        qcStatus: String = "Passed",
        qcNotes: String = "All checked OK"
    ) {
        if (pieceBarcode.isBlank()) {
            _qcInspectionState.update { QcInspectionUiState.Error("Piece barcode is missing") }
            return
        }

        viewModelScope.launch {
            val effectiveWorkerBarcode = resolveEffectiveWorkerBarcode(workerBarcode)
            if (effectiveWorkerBarcode.isBlank()) {
                _qcInspectionState.update { QcInspectionUiState.Error("Worker barcode is missing") }
                return@launch
            }

            _qcInspectionState.update { QcInspectionUiState.Loading }

            val request = com.cuso.tailor.model.sales.QcInspectionScanRequest(
                pieceBarcode = pieceBarcode.trim(),
                qcStatus = qcStatus.ifBlank { "Passed" },
                qcNotes = qcNotes.ifBlank { "All checked OK" },
                workerBarcode = effectiveWorkerBarcode
            )

            val result = apiRepository.request<com.cuso.tailor.model.sales.QcInspectionScanResponse> {
                patch(QC_INSPECTION_SCAN_URL, request)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _qcInspectionState.update {
                            QcInspectionUiState.Success(
                                response.message ?: "QC Inspection completed successfully"
                            )
                        }
                    } else {
                        _qcInspectionState.update {
                            QcInspectionUiState.Error(
                                response.message ?: "QC Inspection failed"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _qcInspectionState.update {
                        QcInspectionUiState.Error(
                            error.message ?: "Network error during QC inspection scan"
                        )
                    }
                }
            )
        }
    }

    fun resetQcInspectionState() {
        _qcInspectionState.update { QcInspectionUiState.Idle }
    }

    /**
     * Saves or replaces the packing barcode ID separately in Room DB (packed_barcode table).
     */
    fun savePackedBarcodeId(barcode: String) {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return

        viewModelScope.launch {
            appDatabase.packedBarcodeDao().upsertPackedBarcode(
                PackedBarcodeEntity(
                    id = 1,
                    packedBarcodeId = cleanBarcode
                )
            )
        }
    }

    /**
     * Packs a piece into a delivery bag using /api/services/production/floor/pack-bag-scan.
     * Sends stored bagBarcode and looked-up pieceBarcode in the request payload.
     */
    fun performPackBagScan(pieceBarcode: String, scannedBagCode: String) {
        val cleanBagCode = scannedBagCode.trim()
        if (cleanBagCode.isBlank()) {
            _packBagScanState.update { PackBagScanUiState.Error("Packing barcode is missing") }
            return
        }

        viewModelScope.launch {
            _packBagScanState.update { PackBagScanUiState.Loading }

            val request = PackBagScanRequest(
                pieceBarcode = pieceBarcode.trim().takeIf { it.isNotBlank() },
                bagBarcode = cleanBagCode,
                bagQrToken = null
            )

            // Change patch(...) to post(...) if your backend route expects HTTP POST
            val result = apiRepository.request<PackBagScanResponse> {
                patch(PACK_BAG_SCAN_URL, request)
            }

            result.fold(
                onSuccess = { response ->
                    val data = response.data
                    if (response.success && data != null) {
                        val successMsg = data.message?.takeIf { it.isNotBlank() }
                            ?: response.message?.takeIf { it.isNotBlank() }
                            ?: "Piece packed into bag successfully"
                        _packBagScanState.update {
                            PackBagScanUiState.Success(
                                data = data,
                                message = successMsg
                            )
                        }
                    } else {
                        _packBagScanState.update {
                            PackBagScanUiState.Error(
                                response.message?.ifBlank { "Bag packing failed" } ?: "Bag packing failed"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _packBagScanState.update {
                        PackBagScanUiState.Error(error.message ?: "Network error during bag packing")
                    }
                }
            )
        }
    }

    /**
     * Resets bag packing scan state back to Idle.
     */
    fun resetPackBagScanState() {
        _packBagScanState.update { PackBagScanUiState.Idle }
    }
}