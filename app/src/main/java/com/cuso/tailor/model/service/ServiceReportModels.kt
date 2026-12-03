
@file:Suppress("unused")

package com.cuso.tailor.model.service

import com.cuso.tailor.model.report.ReportPaginationDto
import kotlinx.serialization.Serializable

// =============================================================================
// 1. CUSTOMER FEEDBACK & NPS REPORT
// =============================================================================

@Serializable
data class CustomerFeedbackSummaryResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<CustomerFeedbackReportItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: CustomerFeedbackSummaryDto? = null
)

@Serializable
data class CustomerFeedbackReportItemDto(
    val feedbackId: String = "",
    val feedbackCode: String = "",
    val targetType: String = "",
    val customerName: String = "",
    val customerCode: String = "",
    val phone: String = "",
    val overallRating: Double = 0.0,
    val fittingRating: String = "",
    val stitchingQualityRating: String = "",
    val npsScore: String = "",
    val npsCategory: String = "",
    val isNegativeReview: Boolean = false,
    val resolutionStatus: String = "",
    val collectedChannel: String = "",
    val reviewTitle: String = "",
    val comments: String = "",
    val createdAt: String? = null
)

@Serializable
data class CustomerFeedbackSummaryDto(
    val totalReviews: Int = 0,
    val averageOverallRating: Double = 0.0,
    val averageFittingRating: Double = 0.0,
    val averageStitchingRating: Double = 0.0,
    val averageDeliveryRating: Double = 0.0,
    val averageStaffRating: Double = 0.0,
    val npsSummary: NpsSummaryDto = NpsSummaryDto(),
    val grievances: FeedbackGrievanceDto = FeedbackGrievanceDto()
)

@Serializable
data class NpsSummaryDto(
    val netPromoterScore: Double = 0.0,
    val promoters: Int = 0,
    val passives: Int = 0,
    val detractors: Int = 0,
    val totalNpsRated: Int = 0
)

@Serializable
data class FeedbackGrievanceDto(
    val totalNegativeReviews: Int = 0,
    val pendingResolution: Int = 0
)

// =============================================================================
// 2. COMPLAINTS & ESCALATION REPORT
// =============================================================================

@Serializable
data class ComplaintsEscalationResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<ComplaintEscalationItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: ComplaintsEscalationSummaryDto? = null
)

@Serializable
data class ComplaintEscalationItemDto(
    val complaintId: String = "",
    val complaintCode: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val garmentName: String = "",
    val garmentCategory: String = "",
    val complaintCategory: String = "",
    val defectSubCategory: String = "",
    val severity: String = "",
    val complaintTitle: String = "",
    val rootCauseCategory: String = "",
    val resolutionAction: String = "",
    val approvalStatus: String = "",
    val status: String = "",
    val slaBreached: Boolean = false,
    val targetResolutionDate: String? = null,
    val createdAt: String? = null
)

@Serializable
data class ComplaintsEscalationSummaryDto(
    val totalComplaints: Int = 0,
    val openComplaints: Int = 0,
    val resolvedComplaints: Int = 0,
    val resolutionRate: String = "0%",
    val slaBreachedCount: Int = 0,
    val severityBreakdown: ComplaintSeverityBreakdownDto = ComplaintSeverityBreakdownDto()
)

@Serializable
data class ComplaintSeverityBreakdownDto(
    val critical: Int = 0,
    val high: Int = 0
)

// =============================================================================
// 3. SERVICE PERFORMANCE & SLA REPORT
// =============================================================================

@Serializable
data class ServicePerformanceSlaResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<ServicePerformanceSlaItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: ServicePerformanceSlaSummaryDto? = null
)

@Serializable
data class ServicePerformanceSlaItemDto(
    val orderId: String = "",
    val orderCode: String = "",
    val orderType: String = "",
    val priority: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val orderDate: String? = null,
    val dueDate: String? = null,
    val deliveredAt: String? = null,
    val status: String = "",
    val slaStatus: String = ""
)

@Serializable
data class ServicePerformanceSlaSummaryDto(
    val totalOrders: Int = 0,
    val deliveredOrders: Int = 0,
    val onTimeDeliveries: Int = 0,
    val delayedDeliveries: Int = 0,
    val onTimeDeliveryRate: String = "0%",
    val activeSlaBreaches: Int = 0
)