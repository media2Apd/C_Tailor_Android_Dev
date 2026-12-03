package com.cuso.tailor.model.report

import com.google.gson.annotations.SerializedName

// =========================================================================
// 1. IT ASSET REPORT MODELS
// =========================================================================

data class ItAssetReportResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<ItAssetReportItemDto> = emptyList(),
    @SerializedName("pagination") val pagination: ReportPaginationDto? = null,
    @SerializedName("summary") val summary: ItAssetReportSummaryDto? = null
)

data class ItAssetReportItemDto(
    @SerializedName("_id") val id: String = "",
    @SerializedName("assetId") val assetId: String = "",
    @SerializedName("assetName") val assetName: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("makeModel") val makeModel: String = "",
    @SerializedName("condition") val condition: String = "",
    @SerializedName("statusBadge") val statusBadge: String = "",
    @SerializedName("cost") val cost: Double = 0.0,
    @SerializedName("currency") val currency: String = "INR",
    @SerializedName("vendor") val vendor: String = "",
    @SerializedName("warrantyUntil") val warrantyUntil: String? = null,
    @SerializedName("isWarrantyExpired") val isWarrantyExpired: Boolean = false,
    @SerializedName("location") val location: String = "",
    @SerializedName("assignedTo") val assignedTo: String = "",
    @SerializedName("assignedOn") val assignedOn: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class ItAssetReportSummaryDto(
    @SerializedName("totalAssetsCount") val totalAssetsCount: Int = 0,
    @SerializedName("totalAssetValuation") val totalAssetValuation: Double = 0.0,
    @SerializedName("assignedAssetsCount") val assignedAssetsCount: Int = 0,
    @SerializedName("availableAssetsCount") val availableAssetsCount: Int = 0,
    @SerializedName("warrantyExpiredCount") val warrantyExpiredCount: Int = 0,
    @SerializedName("maintenanceDisposalCount") val maintenanceDisposalCount: Int = 0
)

// =========================================================================
// 2. IT SERVICE DESK REPORT MODELS
// =========================================================================

data class ItServiceDeskReportResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<ItServiceDeskReportItemDto> = emptyList(),
    @SerializedName("pagination") val pagination: ReportPaginationDto? = null,
    @SerializedName("summary") val summary: ItServiceDeskReportSummaryDto? = null
)

data class ItServiceDeskReportItemDto(
    @SerializedName("_id") val id: String = "",
    @SerializedName("ticketId") val ticketId: String = "",
    @SerializedName("subject") val subject: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("priority") val priority: String = "",
    @SerializedName("statusBadge") val statusBadge: String = "",
    @SerializedName("requesterName") val requesterName: String = "",
    @SerializedName("requesterDept") val requesterDept: String = "",
    @SerializedName("technician") val technician: String = "",
    @SerializedName("slaStatus") val slaStatus: String = "",
    @SerializedName("targetResolutionTime") val targetResolutionTime: String? = null,
    @SerializedName("relatedAsset") val relatedAsset: String = "",
    @SerializedName("createdAt") val createdAt: String? = null
)

data class ItServiceDeskReportSummaryDto(
    @SerializedName("totalTickets") val totalTickets: Int = 0,
    @SerializedName("openTicketsCount") val openTicketsCount: Int = 0,
    @SerializedName("criticalHighCount") val criticalHighCount: Int = 0,
    @SerializedName("slaBreachedCount") val slaBreachedCount: Int = 0,
    @SerializedName("resolvedTicketsCount") val resolvedTicketsCount: Int = 0,
    @SerializedName("slaComplianceRate") val slaComplianceRate: String = "0%"
)
// =========================================================================
// IT INTEGRATION & SYNC HEALTH REPORT MODELS
// =========================================================================

data class ItIntegrationSyncReportResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<ItIntegrationSyncItemDto> = emptyList(),
    @SerializedName("pagination") val pagination: ReportPaginationDto? = null,
    @SerializedName("summary") val summary: ItIntegrationSyncSummaryDto? = null
)

data class ItIntegrationSyncItemDto(
    @SerializedName("_id") val id: String = "",
    @SerializedName("platform") val platform: String? = null,
    @SerializedName("adAccountId") val adAccountId: String? = null,
    @SerializedName("statusBadge") val statusBadge: String? = null,
    @SerializedName("tokenExpiresAt") val tokenExpiresAt: String? = null,
    @SerializedName("tokenAlert") val tokenAlert: String? = null,
    @SerializedName("isExpired") val isExpired: Boolean = false,
    @SerializedName("lastSyncedAt") val lastSyncedAt: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class ItIntegrationSyncSummaryDto(
    @SerializedName("totalIntegrations") val totalIntegrations: Int = 0,
    @SerializedName("connectedCount") val connectedCount: Int = 0,
    @SerializedName("expiredTokenCount") val expiredTokenCount: Int = 0,
    @SerializedName("failedSyncCount") val failedSyncCount: Int = 0,
    @SerializedName("syncHealthRate") val syncHealthRate: String = "100%"
)

// =========================================================================
// IT SYSTEM & BACKUP HEALTH REPORT MODELS
// =========================================================================

data class ItSystemBackupReportResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<ItSystemBackupItemDto> = emptyList(),
    @SerializedName("pagination") val pagination: ReportPaginationDto? = null,
    @SerializedName("summary") val summary: ItSystemBackupSummaryDto? = null
)

data class ItSystemBackupItemDto(
    @SerializedName("_id") val id: String = "",
    @SerializedName("backupId") val backupId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("sourceEntity") val sourceEntity: String? = null,
    @SerializedName("backupType") val backupType: String? = null,
    @SerializedName("environment") val environment: String? = null,
    @SerializedName("storageMedium") val storageMedium: String? = null,
    @SerializedName("formattedSize") val formattedSize: String? = null,
    @SerializedName("duration") val duration: String? = null,
    @SerializedName("statusBadge") val statusBadge: String? = null,
    @SerializedName("healthStatus") val healthStatus: String? = null,
    @SerializedName("verificationStatus") val verificationStatus: String? = null,
    @SerializedName("retentionUntil") val retentionUntil: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class ItSystemBackupSummaryDto(
    @SerializedName("totalSnapshots") val totalSnapshots: Int = 0,
    @SerializedName("successfulBackups") val successfulBackups: Int = 0,
    @SerializedName("failedBackupsCount") val failedBackupsCount: Int = 0,
    @SerializedName("healthyCount") val healthyCount: Int = 0,
    @SerializedName("verifiedCount") val verifiedCount: Int = 0,
    @SerializedName("successRate") val successRate: String = "100%",
    @SerializedName("totalStorageSize") val totalStorageSize: String = "0.0 GB"
)