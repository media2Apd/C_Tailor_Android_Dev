package com.cuso.tailor.model.sales
import com.google.gson.annotations.SerializedName

/**
 * Root API response wrapper for the measurement tracking list endpoint.
 */
data class BatchMeasurementTrackingResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: List<BatchMeasurementTrackingDto> = emptyList(),

    @SerializedName("pagination")
    val pagination: BatchMeasurementPaginationDto? = null
)

/**
 * Represents a single measurement tracking record returned by the API.
 */
data class BatchMeasurementTrackingDto(
    @SerializedName("salesOrderId")
    val salesOrderId: String = "",

    @SerializedName("salesOrderCode")
    val salesOrderCode: String = "",

    @SerializedName("institutionName")
    val institutionName: String = "",

    @SerializedName("studentsCount")
    val studentsCount: Int = 0,

    @SerializedName("garmentsCount")
    val garmentsCount: Int = 0,

    @SerializedName("progressText")
    val progressText: String = "",

    @SerializedName("progressPercentage")
    val progressPercentage: Int = 0,

    @SerializedName("measDate")
    val measDate: String = "",

    @SerializedName("status")
    val status: String = "",

    @SerializedName("createdByUser")
    val createdByUser: String = ""
)

/**
 * Pagination metadata returned by the measurement tracking list API.
 */
data class BatchMeasurementPaginationDto(
    @SerializedName("total")
    val total: Int = 0,

    @SerializedName("page")
    val page: Int = 1,

    @SerializedName("limit")
    val limit: Int = 10,

    @SerializedName("totalPages")
    val totalPages: Int = 1,

    @SerializedName("hasNextPage")
    val hasNextPage: Boolean = false,

    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean = false
)


/**
 * Root API response wrapper for sales/orders/:orderId/roster/view-all.
 */
data class OrderRosterResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: OrderRosterDataDto? = null,

    @SerializedName("pagination")
    val pagination: BatchMeasurementPaginationDto? = null
)

/**
 * Container holding reconciliation summary and paginated beneficiaries.
 */
data class OrderRosterDataDto(
    @SerializedName("reconciliation")
    val reconciliation: RosterReconciliationDto? = null,

    @SerializedName("beneficiaries")
    val beneficiaries: List<RosterBeneficiaryDto> = emptyList()
)

/**
 * Order-level garment allocation reconciliation details.
 */
data class RosterReconciliationDto(
    @SerializedName("isAllMatched")
    val isAllMatched: Boolean = false,

    @SerializedName("rosterStatus")
    val rosterStatus: String = "",

    @SerializedName("lines")
    val lines: List<RosterReconciliationLineDto> = emptyList()
)

/**
 * Individual garment line item in the reconciliation breakdown.
 */
data class RosterReconciliationLineDto(
    @SerializedName("salesOrderItemId")
    val salesOrderItemId: String = "",

    @SerializedName(value = "garmentCategoryId", alternate = ["categoryId"])
    val garmentCategoryId: String = "",

    @SerializedName(
        value = "garmentName",
        alternate = ["itemName", "categoryName", "garmentCategoryName", "displayName", "name"]
    )
    val garmentName: String = "",

    @SerializedName("orderQuantity")
    val orderQuantity: Int = 0,

    @SerializedName("allocatedQuantity")
    val allocatedQuantity: Int = 0,

    @SerializedName("isMatched")
    val isMatched: Boolean = false
)

/**
 * Represents a single student or beneficiary in the order roster.
 */
data class RosterBeneficiaryDto(
    @SerializedName("_id")
    val id: String = "",

    @SerializedName("organizationId")
    val organizationId: String = "",

    @SerializedName("branchId")
    val branchId: String = "",

    @SerializedName("salesOrderId")
    val salesOrderId: String = "",

    @SerializedName("beneficiaryCode")
    val beneficiaryCode: String = "",

    @SerializedName("rollOrBadgeNumber")
    val rollOrBadgeNumber: String = "",

    @SerializedName("name")
    val name: String = "",

    @SerializedName("gender")
    val gender: String = "",

    @SerializedName("department")
    val department: String = "",

    @SerializedName("designationOrSection")
    val designationOrSection: String = "",

    @SerializedName("assignedGarments")
    val assignedGarments: List<RosterAssignedGarmentDto> = emptyList(),

    @SerializedName("status")
    val status: String = "",

    @SerializedName("isMeasured")
    val isMeasured: Boolean = false,

    @SerializedName("packingStatus")
    val packingStatus: String = "",

    @SerializedName("measuredAt")
    val measuredAt: String = "",

    @SerializedName("measuredBy")
    val measuredBy: String = "",

    @SerializedName("createdAt")
    val createdAt: String = "",

    @SerializedName("updatedAt")
    val updatedAt: String = ""
)

/**
 * Represents an assigned garment item for a beneficiary.
 */
data class RosterAssignedGarmentDto(
    @SerializedName("_id")
    val id: String = "",

    @SerializedName("salesOrderItemId")
    val salesOrderItemId: String = "",

    @SerializedName(value = "garmentCategoryId", alternate = ["categoryId"])
    val garmentCategoryId: String = "",

    @SerializedName(
        value = "garmentName",
        alternate = ["itemName", "categoryName", "garmentCategoryName", "displayName", "name"]
    )
    val garmentName: String = "",

    @SerializedName("allocatedQuantity")
    val allocatedQuantity: Int = 0,

    @SerializedName("sizingType")
    val sizingType: String = "",

    @SerializedName("standardSize")
    val standardSize: String? = null,

    @SerializedName("measurements")
    val measurements: List<RosterMeasurementFieldDto> = emptyList(),

    @SerializedName("hasAlteration")
    val hasAlteration: Boolean = false,

    @SerializedName("status")
    val status: String = ""
)

/**
 * Represents a single measurement field entry inside an assigned garment.
 */
data class RosterMeasurementFieldDto(
    @SerializedName("fieldId")
    val fieldId: String = "",

    @SerializedName("fieldName")
    val fieldName: String = "",

    @SerializedName("targetValue")
    val targetValue: Double = 0.0,

    @SerializedName("inspectionStatus")
    val inspectionStatus: String = ""
)

/**
 * Request body for POST /api/sales/orders/:orderId/roster/bulk-measurements.
 */
data class BulkMeasurementsRequest(
    @SerializedName("entries")
    val entries: List<BulkMeasurementEntryRequest> = emptyList()
)

/**
 * Single beneficiary-garment entry in the bulk measurement payload.
 */
data class BulkMeasurementEntryRequest(
    @SerializedName("beneficiaryCode")
    val beneficiaryCode: String,

    @SerializedName("salesOrderItemId")
    val salesOrderItemId: String,

    @SerializedName("measurements")
    val measurements: List<BulkMeasurementFieldInput>
)

/**
 * Individual field measurement value in the bulk measurement payload.
 */
data class BulkMeasurementFieldInput(
    @SerializedName("fieldId")
    val fieldId: String,

    @SerializedName("fieldName")
    val fieldName: String,

    @SerializedName("targetValue")
    val targetValue: Double
)

/**
 * Root API response wrapper for the bulk measurements upload endpoint.
 */
data class BulkMeasurementsResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: BulkMeasurementsDataDto? = null
)

/**
 * Nested result payload returned after saving bulk measurements.
 */
data class BulkMeasurementsDataDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("updatedCount")
    val updatedCount: Int = 0,

    @SerializedName("message")
    val message: String = ""
)


/**
 * Request payload for the piece secure-scan endpoint.
 */
/**
 * Response for piece lookup before committing the scan.
 */
data class PieceLookupResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: PieceLookupData? = null
)

/**
 * Data payload returned by piece lookup API.
 */
data class PieceLookupData(
    @SerializedName("pieceTagId")
    val pieceTagId: String = "",
    @SerializedName("pieceBarcode")
    val pieceBarcode: String = "",
    @SerializedName("garmentName")
    val garmentName: String = "",
    @SerializedName("garmentCategoryId")
    val garmentCategoryId: String = "",
    @SerializedName("garmentId")
    val garmentId: String = "",
    @SerializedName("segmentId")
    val segmentId: String = "",
    @SerializedName("size")
    val size: String = "",
    @SerializedName("sizingType")
    val sizingType: String = "",
    @SerializedName("pieceNumber")
    val pieceNumber: String = "",
    @SerializedName("qcStatus")
    val qcStatus: String = "",
    @SerializedName("qcNotes")
    val qcNotes: String = "",
    @SerializedName("reworkCount")
    val reworkCount: Int = 0,
    @SerializedName("isPackedInBag")
    val isPackedInBag: Boolean = false,
    @SerializedName("bagBarcode")
    val bagBarcode: String? = null,
    @SerializedName("allStagesCompleted")
    val allStagesCompleted: Boolean = false,
    @SerializedName("readyForPacking")
    val readyForPacking: Boolean = false,
    @SerializedName("scanAction")
    val scanAction: String? = null,
    @SerializedName("statusMessage")
    val statusMessage: String = "",
    @SerializedName("jobCardCode")
    val jobCardCode: String = "",
    @SerializedName("workOrderNumber")
    val workOrderNumber: String = "",
    @SerializedName("orderCode")
    val orderCode: String = "",
    @SerializedName("student")
    val student: PieceLookupStudent? = null,
    @SerializedName("expectedMeasurements")
    val expectedMeasurements: List<PieceLookupExpectedMeasurement> = emptyList(),
    @SerializedName("nextPendingStage")
    val nextPendingStage: PieceLookupStage? = null,
    @SerializedName("stages")
    val stages: List<PieceLookupStage> = emptyList()
)

data class PieceLookupExpectedMeasurement(
    @SerializedName("fieldId")
    val fieldId: String = "",
    @SerializedName("fieldName")
    val fieldName: String = "",
    @SerializedName("targetValue")
    val targetValue: Double = 0.0,
    @SerializedName("inspectionStatus")
    val inspectionStatus: String = ""
)

data class PieceLookupStudent(
    @SerializedName("rosterId")
    val rosterId: String = "",
    @SerializedName("code")
    val code: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("rollNumber")
    val rollNumber: String = "",
    @SerializedName("department")
    val department: String = ""
)

data class PieceLookupStage(
    @SerializedName("stageId")
    val stageId: String = "",
    @SerializedName("stageName")
    val stageName: String = "",
    @SerializedName("workType")
    val workType: String = "",
    @SerializedName("displayOrder")
    val displayOrder: Int = 0,
    @SerializedName("isCompletedForPiece")
    val isCompletedForPiece: Boolean = false,
    @SerializedName("requiresQcScreen")
    val requiresQcScreen: Boolean = false
)

/**
 * Request payload for QC Inspection Scan API.
 */
data class QcInspectionScanRequest(
    @SerializedName("pieceBarcode")
    val pieceBarcode: String,
    @SerializedName("qcStatus")
    val qcStatus: String = "Passed",
    @SerializedName("qcNotes")
    val qcNotes: String = "All checked OK",
    @SerializedName("workerBarcode")
    val workerBarcode: String
)

/**
 * Response root for QC Inspection Scan API.
 */
data class QcInspectionScanResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null
)

data class SecureScanRequest(
    @SerializedName("pieceBarcode")
    val pieceBarcode: String,
    @SerializedName("workerBarcode")
    val workerBarcode: String,
    @SerializedName("targetStageId")
    val targetStageId: String? = null,
    @SerializedName("isOvertime")
    val isOvertime: Boolean? = null
)

/**
 * Response root for piece secure-scan.
 */
data class SecureScanResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: SecureScanData? = null
)

/**
 * Main response payload details.
 */
data class SecureScanData(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("pieceBarcode")
    val pieceBarcode: String = "",
    @SerializedName("isReworkCompleted")
    val isReworkCompleted: Boolean = false,
    @SerializedName("currentStage")
    val currentStage: String = "",
    @SerializedName("qcStatus")
    val qcStatus: String? = null,
    @SerializedName("jobCardStatus")
    val jobCardStatus: String? = null,
    @SerializedName("stageProgress")
    val stageProgress: String? = null,
    @SerializedName("worker")
    val worker: SecureScanWorker? = null,
    @SerializedName("pieceRate")
    val pieceRate: SecureScanPieceRate? = null,
    @SerializedName("message")
    val message: String? = null
)

data class SecureScanWorker(
    @SerializedName("_id")
    val id: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("workerBarcode")
    val workerBarcode: String = ""
)

data class SecureScanPieceRate(
    @SerializedName("amount")
    val amount: Double = 0.0,
    @SerializedName("rateType")
    val rateType: String = ""
)

/**
 * Request payload for /api/services/production/floor/pack-bag-scan.
 */
data class PackBagScanRequest(
    @SerializedName("pieceBarcode")
    val pieceBarcode: String? = null,
    @SerializedName("bagBarcode")
    val bagBarcode: String? = null,
    @SerializedName("bagQrToken")
    val bagQrToken: String? = null
)

/**
 * Response root for bag packing scan API.
 */
data class PackBagScanResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: PackBagScanData? = null
)

/**
 * Data payload returned after packing a piece into a delivery bag.
 */
data class PackBagScanData(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("bagBarcode")
    val bagBarcode: String = "",
    @SerializedName("pieceBarcode")
    val pieceBarcode: String = "",
    @SerializedName("studentPackingStatus")
    val studentPackingStatus: String = "",
    @SerializedName("message")
    val message: String? = null
)