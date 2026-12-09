@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.legal.report

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.model.report.ComplianceLicenseItemDto
import com.cuso.tailor.model.report.ContractExpiryItemDto
import com.cuso.tailor.model.report.LegalCaseDisputeItemDto
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.home.reports.ReportInfinitelyPaginatedScaffold
import com.cuso.tailor.view.home.reports.ReportMetricSpec
import com.cuso.tailor.view.home.reports.ReportTableActionCell
import com.cuso.tailor.view.home.reports.ReportTableCell
import com.cuso.tailor.view.home.reports.ReportTableHeader
import com.cuso.tailor.view.home.reports.ReportTablePillBadge
import com.cuso.tailor.view.home.reports.ReportTableRow
import com.cuso.tailor.viewmodel.ReportViewModel

private fun riskLevelColor(risk: String): Color = when (risk.lowercase()) {
    "high", "critical" -> redText
    "medium" -> yellowText
    "low" -> greentext
    else -> TextPrimary
}

private fun legalStatusBadgeColors(status: String): Pair<Color, Color> {
    val key = status.lowercase()
    return when {
        key.contains("expired") || key.contains("breach") || key.contains("high") -> redText to redBg
        key.contains("pending") || key.contains("expiring") -> yellowText to yellowBg
        key.contains("active") || key.contains("renew") || key.contains("completed") || key.contains("resolved") -> greentext to greenBg
        else -> Primary to primary_light
    }
}

// =============================================================================
// 1. CONTRACTS & EXPIRY AUDIT REPORT
// =============================================================================

@Composable
fun ContractsExpiryAuditReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ContractExpiryItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.contractsExpirySummary.collectAsState()
    val pagingState by viewModel.contractsExpiryPaging.collectAsState()
    val filteredList by viewModel.filteredContractsExpiryList.collectAsState()
    val searchQuery by viewModel.contractsExpirySearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Risk Level",
                    options = listOf(
                        FilterOption("Low", "Low"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("High", "High")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Renewal Status",
                    options = listOf(
                        FilterOption("Renewal_Notice", "Renewal Notice"),
                        FilterOption("Renewed", "Renewed"),
                        FilterOption("Expired", "Expired")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { s -> s.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadContractsExpiryReport(isLoadMore = false)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL CONTRACTS",
                value = (summary?.totalContracts ?: 0).toString(),
                subtitle = "In current portfolio",
                icon = Icons.Default.Description,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "PORTFOLIO VALUE",
                value = viewModel.formatCurrency(summary?.totalPortfolioValue ?: 0.0),
                subtitle = "Total active commitment",
                icon = Icons.Default.CurrencyRupee,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "EXPIRING IN 30 DAYS",
                value = (summary?.expiringIn30Days ?: 0).toString(),
                subtitle = "${summary?.pendingRenewals ?: 0} Pending renewals",
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "HIGH RISK CONTRACTS",
                value = (summary?.highRiskContracts ?: 0).toString(),
                subtitle = "${summary?.expiredContracts ?: 0} Already expired",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "Contract No" to 140.dp,
        "Contract Name" to 170.dp,
        "Counterparty" to 150.dp,
        "Type" to 130.dp,
        "Start Date" to 130.dp,
        "End Date" to 130.dp,
        "Value" to 130.dp,
        "Expiry Timeline" to 130.dp,
        "Risk" to 110.dp,
        "Legal Owner" to 140.dp,
        "Status" to 120.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Contracts & Expiry Audit Report",
        sectionTitle = "Contracts Master Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onContractsExpirySearchChange,
        searchPlaceholder = "Search by contract number, name or party...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { it.contractNumber } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val risks = updated.find { it.title == "Risk Level" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val statuses = updated.find { it.title == "Renewal Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyContractsExpiryFilters(risks, statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearContractsExpiryFilters()
        },
        onLoadMore = { viewModel.loadContractsExpiryReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Contracts & expiry report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Contracts & expiry report export started") },
        onClose = onClose,
        emptyMessage = "No contracts found."
    ) { item: ContractExpiryItemDto ->
        val statusLabel = viewModel.formatStatusLabel(item.renewalStatus)
        val (badgeText, badgeBg) = legalStatusBadgeColors(item.renewalStatus)

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.contractNumber.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.contractName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.counterparty.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.contractType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.startDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.endDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.contractValue), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = item.daysRemaining.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (item.isExpired || item.daysRemaining.contains("ago", ignoreCase = true)) redText else TextSecondary
                    )
                }

                ReportTableCell(width = 110.dp) {
                    Text(
                        text = item.riskLevel.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = riskLevelColor(item.riskLevel)
                    )
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.legalOwner.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 120.dp) {
                    ReportTablePillBadge(text = statusLabel, bgColor = badgeBg, textColor = badgeText)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { onViewDetail(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

// =============================================================================
// 2. COMPLIANCE & LICENSE AUDIT REPORT
// =============================================================================

@Composable
fun ComplianceLicenseAuditReportScreen(
    onClose: () -> Unit,
    onViewDetail: (ComplianceLicenseItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.complianceLicenseSummary.collectAsState()
    val pagingState by viewModel.complianceLicensePaging.collectAsState()
    val filteredList by viewModel.filteredComplianceLicenseList.collectAsState()
    val searchQuery by viewModel.complianceLicenseSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Active", "Active"),
                        FilterOption("Expired", "Expired"),
                        FilterOption("Pending", "Pending")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Risk Level",
                    options = listOf(
                        FilterOption("Low", "Low"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("High", "High")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { s -> s.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadComplianceLicenseReport(isLoadMore = false)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL LICENSES",
                value = (summary?.totalLicenses ?: 0).toString(),
                subtitle = "${summary?.activeCompliancesTracked ?: 0} Statutory Compliances",
                icon = Icons.Default.VerifiedUser,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ACTIVE & COMPLIANT",
                value = (summary?.activeLicenses ?: 0).toString(),
                subtitle = "Fully authorized",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                subtitleColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "EXPIRING IN 30 DAYS",
                value = (summary?.expiringIn30Days ?: 0).toString(),
                subtitle = "Action required",
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "HIGH RISK / OVERDUE",
                value = (summary?.highRiskLicenses ?: 0).toString(),
                subtitle = "${summary?.expiredLicenses ?: 0} Expired permits",
                icon = Icons.Default.ErrorOutline,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            )
        )
    }

    val columns = listOf(
        "License Code" to 130.dp,
        "License Name" to 170.dp,
        "Type" to 130.dp,
        "Reg Number" to 140.dp,
        "Issuing Authority" to 150.dp,
        "Jurisdiction" to 130.dp,
        "Custodian" to 140.dp,
        "Issue Date" to 130.dp,
        "Expiry Date" to 130.dp,
        "Validity" to 130.dp,
        "Risk Level" to 110.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Compliance & License Audit Report",
        sectionTitle = "License & Permit Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onComplianceLicenseSearchChange,
        searchPlaceholder = "Search by license name, code, number or owner...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { it.licenseCode } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val risks = updated.find { it.title == "Risk Level" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyComplianceLicenseFilters(statuses, risks)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearComplianceLicenseFilters()
        },
        onLoadMore = { viewModel.loadComplianceLicenseReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Compliance & license report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Compliance & license report export started") },
        onClose = onClose,
        emptyMessage = "No licenses or compliance records found."
    ) { item: ComplianceLicenseItemDto ->
        val statusLabel = viewModel.formatStatusLabel(item.status)
        val (badgeText, badgeBg) = legalStatusBadgeColors(item.status)

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(item.licenseCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.licenseName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.licenseType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.licenseNumber.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.issuingAuthority.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.jurisdiction.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.licenseOwner.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.issueDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.expiryDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = item.daysRemaining.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (item.isExpired || item.daysRemaining.contains("overdue", ignoreCase = true)) redText else TextSecondary
                    )
                }

                ReportTableCell(width = 110.dp) {
                    Text(
                        text = item.riskLevel.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = riskLevelColor(item.riskLevel)
                    )
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = statusLabel, bgColor = badgeBg, textColor = badgeText)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { onViewDetail(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}

// =============================================================================
// 3. LEGAL CASES & DISPUTES REPORT
// =============================================================================

@Composable
fun LegalCasesDisputesReportScreen(
    onClose: () -> Unit,
    onViewDetail: (LegalCaseDisputeItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.legalCasesSummary.collectAsState()
    val pagingState by viewModel.legalCasesPaging.collectAsState()
    val filteredList by viewModel.filteredLegalCasesList.collectAsState()
    val searchQuery by viewModel.legalCasesSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Risk Level",
                    options = listOf(
                        FilterOption("Low", "Low"),
                        FilterOption("Medium", "Medium"),
                        FilterOption("High", "High"),
                        FilterOption("Critical", "Critical")
                    ),
                    isMultiSelect = true
                ),
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Active", "Active"),
                        FilterOption("Completed", "Completed"),
                        FilterOption("Resolved", "Resolved")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) {
        filterSections.sumOf { s -> s.options.count { it.isSelected } }
    }

    LaunchedEffect(Unit) {
        viewModel.loadLegalCasesDisputesReport(isLoadMore = false)
    }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL MATTERS",
                value = (summary?.totalCases ?: 0).toString(),
                subtitle = "All notices & disputes",
                icon = Icons.Default.Balance,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "ACTIVE DISPUTES",
                value = (summary?.activeDisputes ?: 0).toString(),
                subtitle = "Under negotiation/trial",
                icon = Icons.Default.ErrorOutline,
                valueColor = yellowText,
                subtitleColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "CRITICAL / HIGH RISK",
                value = (summary?.criticalHighRisk ?: 0).toString(),
                subtitle = "Exposure warning",
                icon = Icons.Default.WarningAmber,
                valueColor = redText,
                subtitleColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "UPCOMING HEARINGS",
                value = (summary?.upcomingDeadlines ?: 0).toString(),
                subtitle = "${summary?.resolvedCases ?: 0} Resolved matters",
                icon = Icons.Default.Schedule,
                valueColor = purpleText,
                subtitleColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            )
        )
    }

    val columns = listOf(
        "Case Code" to 130.dp,
        "Matter Title" to 170.dp,
        "Case Type" to 130.dp,
        "Party Involved" to 150.dp,
        "Jurisdiction" to 130.dp,
        "Hearing Date" to 130.dp,
        "Stage" to 120.dp,
        "Timeline Alert" to 130.dp,
        "Risk Level" to 110.dp,
        "Legal Counsel" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Legal Cases & Disputes Report",
        sectionTitle = "Litigation & Dispute Register",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onLegalCasesSearchChange,
        searchPlaceholder = "Search by case code, title, party or counsel...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id.ifBlank { it.disputeCode.ifBlank { it.caseCode } } },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val risks = updated.find { it.title == "Risk Level" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            val statuses = updated.find { it.title == "Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyLegalCasesFilters(risks, statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearLegalCasesFilters()
        },
        onLoadMore = { viewModel.loadLegalCasesDisputesReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Legal cases & disputes report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Legal cases & disputes report export started") },
        onClose = onClose,
        emptyMessage = "No legal cases or disputes found."
    ) { item: LegalCaseDisputeItemDto ->
        val displayTitle = item.title.ifBlank { item.subject.ifBlank { "—" } }
        val displayCode = item.disputeCode.ifBlank { item.caseCode.ifBlank { item.noticeCode.ifBlank { "—" } } }
        val statusLabel = viewModel.formatStatusLabel(item.status)
        val (badgeText, badgeBg) = legalStatusBadgeColors(item.status)

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 130.dp) {
                    Text(displayCode, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(displayTitle, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.caseType.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 150.dp) {
                    Text(item.partyInvolved.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.jurisdiction.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.hearingDate ?: item.deadlineDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(item.stage.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(
                        text = item.timelineAlert.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (item.isOverdue || item.timelineAlert.contains("overdue", ignoreCase = true)) redText else TextSecondary
                    )
                }

                ReportTableCell(width = 110.dp) {
                    Text(
                        text = item.riskLevel.ifBlank { "—" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = riskLevelColor(item.riskLevel)
                    )
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.legalCounsel.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = statusLabel, bgColor = badgeBg, textColor = badgeText)
                }

                ReportTableActionCell(
                    actions = listOf(
                        MenuAction(
                            label = "View Details",
                            icon = Icons.Default.Visibility,
                            onClick = { onViewDetail(item) }
                        )
                    ),
                    width = 80.dp
                )
            }
        }
    }
}