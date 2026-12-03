@file:Suppress("unused")

package com.cuso.tailor.model.report

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// 1. CAMPAIGN PERFORMANCE & ROI REPORT
// =============================================================================

@Serializable
data class CampaignPerformanceItemDto(
    @SerializedName("_id")
    @SerialName("_id")
    val id: String = "",
    @SerializedName("campaignCode") val campaignCode: String = "",
    @SerializedName("campaignName") val campaignName: String = "",
    @SerializedName("platform") val platform: String = "",
    @SerializedName("channelType") val channelType: String = "",
    @SerializedName("statusBadge") val statusBadge: String = "",
    @SerializedName("budget") val budget: Double = 0.0,
    @SerializedName("spend") val spend: Double = 0.0,
    @SerializedName("revenue") val revenue: Double = 0.0,
    @SerializedName("netProfit") val netProfit: Double = 0.0,
    @SerializedName("roas") val roas: String = "0x",
    @SerializedName("roiPercent") val roiPercent: String = "0%",
    @SerializedName("clicks") val clicks: Int = 0,
    @SerializedName("conversions") val conversions: Int = 0,
    @SerializedName("startDate") val startDate: String? = null,
    @SerializedName("endDate") val endDate: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

@Serializable
data class CampaignPerformanceSummaryDto(
    @SerializedName("totalCampaigns") val totalCampaigns: Int = 0,
    @SerializedName("totalBudgetAllocated") val totalBudgetAllocated: Double = 0.0,
    @SerializedName("totalActualSpend") val totalActualSpend: Double = 0.0,
    @SerializedName("totalAttributedRevenue") val totalAttributedRevenue: Double = 0.0,
    @SerializedName("totalConversionsCount") val totalConversionsCount: Int = 0,
    @SerializedName("totalClicksCount") val totalClicksCount: Int = 0,
    @SerializedName("overallRoi") val overallRoi: String = "0%"
)

// =============================================================================
// 2. MARKETING CHANNEL PERFORMANCE REPORT
// =============================================================================

@Serializable
data class ChannelPerformanceItemDto(
    @SerializedName("_id")
    @SerialName("_id")
    val id: String = "",
    @SerializedName("channelName") val channelName: String = "",
    @SerializedName("platform") val platform: String = "",
    @SerializedName("acquiredCustomers") val acquiredCustomers: Int = 0,
    @SerializedName("totalOrders") val totalOrders: Int = 0,
    @SerializedName("revenue") val revenue: Double = 0.0,
    @SerializedName("avgOrderValue") val avgOrderValue: Double = 0.0,
    @SerializedName("avgClv") val avgClv: Double = 0.0
)

@Serializable
data class ChannelPerformanceSummaryDto(
    @SerializedName("totalChannels") val totalChannels: Int = 0,
    @SerializedName("totalAcquiredCustomers") val totalAcquiredCustomers: Int = 0,
    @SerializedName("totalOrders") val totalOrders: Int = 0,
    @SerializedName("totalChannelRevenue") val totalChannelRevenue: Double = 0.0
)
