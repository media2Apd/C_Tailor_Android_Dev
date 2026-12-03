@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.it.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.report.ItIntegrationSyncItemDto
import com.cuso.tailor.model.report.ItSystemBackupItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.DataCard
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.ReportCardFooterCaption
import com.cuso.tailor.view.home.reports.ReportDetailGridBox
import com.cuso.tailor.view.home.reports.ReportGridCell
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import com.cuso.tailor.view.home.reports.ReportInlineMetricRow
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.viewmodel.ReportViewModel

// =============================================================================
// 1. INTEGRATION & SYNC HEALTH REPORT
// =============================================================================

@Composable
fun ItIntegrationSyncHealthReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ItIntegrationSyncItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val summary by viewModel.itIntegrationSyncSummary.collectAsState()
    val pagingState by viewModel.itIntegrationSyncPagingState.collectAsState()
    val filteredList by viewModel.filteredItIntegrationSyncList.collectAsState()
    val searchQuery by viewModel.itIntegrationSyncSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Sync Status",
                    options = listOf(
                        FilterOption("CONNECTED", "Connected"),
                        FilterOption("DISCONNECTED", "Disconnected"),
                        FilterOption("FAILED", "Failed")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Flags",
                    options = listOf(
                        FilterOption("expired_only", "Expired Tokens Only")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    // Trigger initial report fetch on screen launch
    LaunchedEffect(Unit) {
        viewModel.loadItIntegrationSyncReport()
    }

    // Top 4 KPI summary cards
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CHANNELS",
                value = (summary?.totalIntegrations ?: 0).toString(),
                subtitle = "Configured services",
                icon = Icons.Default.CloudQueue,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "SYNC HEALTH SLA",
                value = summary?.syncHealthRate?.ifBlank { "100%" } ?: "100%",
                subtitle = "${summary?.connectedCount ?: 0} connected & live",
                subtitleColor = greentext,
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "EXPIRED TOKENS",
                value = (summary?.expiredTokenCount ?: 0).toString(),
                subtitle = "Requires re-authentication",
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "FAILED SYNCS",
                value = (summary?.failedSyncCount ?: 0).toString(),
                subtitle = "API gateway disruptions",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "Integration & Sync Health Report",
        subtitle = null,
        sectionTitle = "External Channel Sync Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onItIntegrationSyncSearchQueryChange,
        searchPlaceholder = "Search by platform, account ID or status...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { "${it.platform.orEmpty()}_${it.adAccountId.orEmpty()}" } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Sync Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val expiredOnly = updated.find { it.title == "Flags" }
                ?.options?.any { it.id == "expired_only" && it.isSelected } ?: false
            viewModel.applyItIntegrationSyncFilters(statuses, expiredOnly)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearItIntegrationSyncFilters()
        },
        onLoadMore = viewModel::loadMoreItIntegrationSync,
        onShareClick = { DynamicIslandManager.showSuccess("Integration & sync health report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Integration & sync health report export started") },
        onClose = onClose,
        emptyMessage = "No integration channel records found."
    ) { item ->
        val platformTitle = item.platform.orEmpty().uppercase().ifBlank { "--" }
        val statusLabel = item.statusBadge.orEmpty().uppercase().ifBlank { "--" }
        val isConnected = statusLabel == "CONNECTED" || statusLabel == "ACTIVE"
        val isFailed = statusLabel == "FAILED" || statusLabel == "DISCONNECTED" || statusLabel == "ERROR"

        val (badgeTextColor, badgeBgColor) = when {
            isConnected -> greentext to greenBg
            isFailed -> redText to redBg
            else -> yellowText to yellowBg
        }

        DataCard(
            item = item,
            title = platformTitle,
            subtitle = null,
            topBadgeText = statusLabel,
            topBadgeTextColor = badgeTextColor,
            topBadgeBgColor = badgeBgColor,
            topBadgeInline = true,
            actions = listOf(
                MenuAction(
                    label = "View Details",
                    icon = Icons.Default.Visibility,
                    onClick = { onViewDetail(item) }
                )
            ),
            onClick = onViewDetail,
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                    ReportInlineMetricRow(label = "External Account / Ad ID") {
                        Text(
                            text = item.adAccountId.orEmpty().ifBlank { "--" },
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }

                    ReportDetailGridBox(
                        rows = listOf(
                            listOf(
                                ReportGridCell(
                                    label = "Auth Token Validity",
                                    value = item.tokenAlert.orEmpty().ifBlank { "--" },
                                    valueColor = if (item.isExpired) redText else TextPrimary
                                ),
                                ReportGridCell(
                                    label = "Sync Health",
                                    value = statusLabel
                                )
                            ),
                            listOf(
                                ReportGridCell(
                                    label = "Last Successful Sync",
                                    value = viewModel.formatDate(item.lastSyncedAt)
                                ),
                                ReportGridCell(
                                    label = "Token Expiry",
                                    value = viewModel.formatDate(item.tokenExpiresAt)
                                )
                            )
                        )
                    )

                    Spacer(Modifier.height(tokens.extraPadding * 0.2f))
                    ReportCardFooterCaption(
                        text = "Expiry Date: ${viewModel.formatDate(item.tokenExpiresAt)}"
                    )
                }
            }
        )
    }
}

// =============================================================================
// 2. SYSTEM & BACKUP HEALTH REPORT
// =============================================================================

@Composable
fun ItSystemBackupHealthReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ItSystemBackupItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val summary by viewModel.itSystemBackupSummary.collectAsState()
    val pagingState by viewModel.itSystemBackupPagingState.collectAsState()
    val filteredList by viewModel.filteredItSystemBackupList.collectAsState()
    val searchQuery by viewModel.itSystemBackupSearchQuery.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Backup Status",
                    options = listOf(
                        FilterOption("Completed", "Completed"),
                        FilterOption("Success", "Success"),
                        FilterOption("Failed", "Failed")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Health Status",
                    options = listOf(
                        FilterOption("Healthy", "Healthy"),
                        FilterOption("Warning", "Warning"),
                        FilterOption("Critical", "Critical")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }

    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { section -> section.options.count { it.isSelected } }
    }

    // Trigger initial report fetch on screen launch
    LaunchedEffect(Unit) {
        viewModel.loadItSystemBackupReport()
    }

    // Top 4 KPI summary cards
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL SNAPSHOTS",
                value = (summary?.totalSnapshots ?: 0).toString(),
                subtitle = "Recovery points recorded",
                icon = Icons.Default.Storage,
                valueColor = TextPrimary,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "BACKUP SLA RATE",
                value = summary?.successRate?.ifBlank { "100%" } ?: "100%",
                subtitle = "${summary?.successfulBackups ?: 0} successful snapshots",
                subtitleColor = greentext,
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "STORAGE FOOTPRINT",
                value = summary?.totalStorageSize?.ifBlank { "0.0 GB" } ?: "0.0 GB",
                subtitle = "Cloud storage utilized",
                subtitleColor = purpleText,
                icon = Icons.Default.CloudQueue,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "FAILED / CRITICAL",
                value = (summary?.failedBackupsCount ?: 0).toString(),
                subtitle = "Integrity exceptions",
                subtitleColor = redText,
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    ReportInfinitelyPaginatedScaffold(
        title = "System & Backup Health Report",
        subtitle = null,
        sectionTitle = "System & Backup Snapshot Registry",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onItSystemBackupSearchQueryChange,
        searchPlaceholder = "Search by snapshot code, title or source...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { it.backupId.orEmpty() } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Backup Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val healthStatuses = updated.find { it.title == "Health Status" }
                ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyItSystemBackupFilters(statuses, healthStatuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec ->
                sec.copy(options = sec.options.map { it.copy(isSelected = false) })
            }
            viewModel.clearItSystemBackupFilters()
        },
        onLoadMore = viewModel::loadMoreItSystemBackup,
        onShareClick = { DynamicIslandManager.showSuccess("System & backup health report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("System & backup health report export started") },
        onClose = onClose,
        emptyMessage = "No backup snapshot records found."
    ) { item ->
        val backupCode = item.backupId.orEmpty().ifBlank { "--" }
        val statusLabel = item.statusBadge.orEmpty().ifBlank { "--" }
        val healthLabel = item.healthStatus.orEmpty().ifBlank { "--" }

        val (badgeTextColor, badgeBgColor) = when {
            statusLabel.equals("Completed", ignoreCase = true) ||
                    statusLabel.equals("Success", ignoreCase = true) ||
                    healthLabel.equals("Healthy", ignoreCase = true) -> greentext to greenBg
            statusLabel.equals("Failed", ignoreCase = true) ||
                    healthLabel.equals("Critical", ignoreCase = true) -> redText to redBg
            else -> yellowText to yellowBg
        }

        DataCard(
            item = item,
            title = "Snapshot Code: $backupCode",
            subtitle = item.backupId.orEmpty().ifBlank { "--" },
            topBadgeText = statusLabel,
            topBadgeTextColor = badgeTextColor,
            topBadgeBgColor = badgeBgColor,
            topBadgeInline = true,
            actions = listOf(
                MenuAction(
                    label = "View Details",
                    icon = Icons.Default.Visibility,
                    onClick = { onViewDetail(item) }
                )
            ),
            onClick = onViewDetail,
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
                    ReportInlineMetricRow(label = "Backup Job Title") {
                        Text(
                            text = item.title.orEmpty().ifBlank { "--" },
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }

                    ReportDetailGridBox(
                        rows = listOf(
                            listOf(
                                ReportGridCell("Target Source", item.sourceEntity.orEmpty().ifBlank { "--" }),
                                ReportGridCell("Type", item.backupType.orEmpty().ifBlank { "--" }),
                                ReportGridCell("Environment", item.environment.orEmpty().ifBlank { "--" })
                            ),
                            listOf(
                                ReportGridCell("Storage", item.storageMedium.orEmpty().ifBlank { "--" }),
                                ReportGridCell("Compressed Size", item.formattedSize.orEmpty().ifBlank { "--" }),
                                ReportGridCell("Duration", item.duration.orEmpty().ifBlank { "--" })
                            ),
                            listOf(
                                ReportGridCell("Status", statusLabel, valueColor = badgeTextColor),
                                ReportGridCell("Health", healthLabel),
                                ReportGridCell("Timestamp", viewModel.formatDate(item.createdAt))
                            )
                        )
                    )

                    Spacer(Modifier.height(tokens.extraPadding * 0.2f))
                    ReportCardFooterCaption(
                        text = "Snapshot Timestamp: ${viewModel.formatDate(item.createdAt)}  •  Verification: ${item.verificationStatus.orEmpty().ifBlank { "--" }}"
                    )
                }
            }
        )
    }
}