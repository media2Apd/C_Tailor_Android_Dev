@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.sales.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.model.report.QuotationDiscountLeakageItemDto
import com.cuso.tailor.model.report.QuotationExpiringAuditItemDto
import com.cuso.tailor.model.report.QuotationMasterRegisterItemDto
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


@Composable
fun QuotationMasterRegisterReportScreen(
    onClose: () -> Unit,
    onViewDetail: (QuotationMasterRegisterItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.quoteMasterSummary.collectAsState()
    val pagingState by viewModel.quoteMasterPaging.collectAsState()
    val filteredList by viewModel.filteredQuoteMasterList.collectAsState()
    val searchQuery by viewModel.quoteMasterSearch.collectAsState()

    var filterSections by remember {
        mutableStateOf(
            listOf(
                FilterSection(
                    title = "Status",
                    options = listOf(
                        FilterOption("Draft", "Draft"),
                        FilterOption("Sent", "Sent"),
                        FilterOption("Accepted", "Accepted"),
                        FilterOption("Rejected", "Rejected"),
                        FilterOption("Expired", "Expired")
                    ),
                    isMultiSelect = true
                )
            )
        )
    }
    val activeFilterCount = remember(filterSections) { filterSections.sumOf { s -> s.options.count { it.isSelected } } }

    LaunchedEffect(Unit) { viewModel.loadQuoteMasterReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "TOTAL QUOTES",
                value = (summary?.totalQuotesCount ?: 0).toString(),
                subtitle = "${summary?.convertedToOrderCount ?: 0} converted",
                icon = Icons.Default.Description,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "TOTAL GROSS VALUE",
                value = viewModel.formatCurrency(summary?.totalGrossValue ?: 0.0),
                subtitle = "Base pipeline total",
                icon = Icons.Default.CurrencyRupee,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "CONVERTED VALUE",
                value = viewModel.formatCurrency(summary?.convertedValue ?: 0.0),
                subtitle = "${summary?.conversionRate ?: "0%"} win rate",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = greentext,
                iconTint = greentext,
                iconBgColor = greenBg
            ),
            ReportMetricSpec(
                label = "ACTIVE NEGOTIATIONS",
                value = (summary?.activeNegotiationCount ?: 0).toString(),
                subtitle = viewModel.formatCurrency(summary?.activeNegotiationValue ?: 0.0),
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Quotation Code" to 140.dp,
        "Client Name" to 160.dp,
        "Client Phone" to 130.dp,
        "Item Preview" to 160.dp,
        "Subtotal" to 130.dp,
        "Discount" to 120.dp,
        "Grand Total" to 130.dp,
        "Quotation Date" to 130.dp,
        "Expiry Date" to 130.dp,
        "Salesperson" to 140.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Quotation Master Register",
        sectionTitle = "Master Quotation Directory",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onQuoteMasterSearchChange,
        searchPlaceholder = "Search by quotation code or client...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = filterSections,
        activeFilterCount = activeFilterCount,
        onApplyFilters = { updated ->
            filterSections = updated
            val statuses = updated.find { it.title == "Status" }?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
            viewModel.applyQuoteMasterFilters(statuses)
        },
        onClearAllFilters = {
            filterSections = filterSections.map { sec -> sec.copy(options = sec.options.map { it.copy(isSelected = false) }) }
            viewModel.clearQuoteMasterFilters()
        },
        onLoadMore = { viewModel.loadQuoteMasterReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Quotation master register ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Quotation master register export started") },
        onClose = onClose,
        emptyMessage = "No quotation records found."
    ) { item: QuotationMasterRegisterItemDto ->
        val statusUpper = item.status.uppercase()
        val (statusBg, statusTxt) = when {
            statusUpper.contains("ACCEPT") || statusUpper.contains("CONVERT") -> greenBg to greentext
            statusUpper.contains("REJECT") || statusUpper.contains("EXPIRE") -> redBg to redText
            statusUpper.contains("SENT") || statusUpper.contains("DRAFT") -> yellowBg to yellowText
            else -> primary_light to Primary
        }

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.quotationCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.clientPhone.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.itemPreview.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.subtotal), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 120.dp) {
                    Text(viewModel.formatCurrency(item.totalDiscount), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.grandTotal), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.quotationDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.expiryDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.status.ifBlank { "Draft" }, bgColor = statusBg, textColor = statusTxt)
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

@Composable
fun QuotationDiscountLeakageReportScreen(
    onClose: () -> Unit,
    onViewDetail: (QuotationDiscountLeakageItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.quoteDiscountSummary.collectAsState()
    val pagingState by viewModel.quoteDiscountPaging.collectAsState()
    val filteredList by viewModel.filteredQuoteDiscountList.collectAsState()
    val searchQuery by viewModel.quoteDiscountSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadQuoteDiscountReport(isLoadMore = false) }

    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "DISCOUNTED QUOTES",
                value = (summary?.discountedQuotesCount ?: 0).toString(),
                subtitle = "Margin concessions",
                icon = Icons.Default.Discount,
                iconTint = Primary,
                iconBgColor = primary_light
            ),
            ReportMetricSpec(
                label = "DISCOUNT AMOUNT",
                value = viewModel.formatCurrency(summary?.totalDiscountAmount ?: 0.0),
                subtitle = "Total margin leakage",
                icon = Icons.Default.CurrencyRupee,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "GROSS BEFORE DISC.",
                value = viewModel.formatCurrency(summary?.totalGrossBeforeDiscount ?: 0.0),
                subtitle = "Base quote value",
                icon = Icons.Default.Description,
                valueColor = purpleText,
                iconTint = purpleText,
                iconBgColor = purpleBg
            ),
            ReportMetricSpec(
                label = "AVG DISCOUNT",
                value = summary?.avgDiscountPercentage ?: "0%",
                subtitle = "${summary?.managerApprovedDiscounts ?: 0} manager approved",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            )
        )
    }

    val columns = listOf(
        "Quotation Code" to 140.dp,
        "Client Name" to 170.dp,
        "Salesperson" to 140.dp,
        "Subtotal" to 130.dp,
        "Discount Amount" to 130.dp,
        "Discount %" to 110.dp,
        "Net Total" to 130.dp,
        "Approval Status" to 130.dp,
        "Quotation Date" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Discount Leakage & Margin Audit",
        sectionTitle = "Discounted Quotation Ledger",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onQuoteDiscountSearchChange,
        searchPlaceholder = "Search by quote code or client...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onQuoteDiscountSearchChange("") },
        onLoadMore = { viewModel.loadQuoteDiscountReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Discount leakage report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Discount leakage report export started") },
        onClose = onClose,
        emptyMessage = "No discounted quotations found."
    ) { item: QuotationDiscountLeakageItemDto ->
        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.quotationCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 170.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.subtotal), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.totalDiscount), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = redText)
                }

                ReportTableCell(width = 110.dp) {
                    ReportTablePillBadge(text = item.discountPercentage, bgColor = redBg, textColor = redText)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.grandTotal), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatStatusLabel(item.approvalStatus), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.quotationDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.status.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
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

@Composable
fun QuotationExpiringAuditReportScreen(
    onClose: () -> Unit,
    onViewDetail: (QuotationExpiringAuditItemDto) -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val summary by viewModel.quoteExpiringSummary.collectAsState()
    val pagingState by viewModel.quoteExpiringPaging.collectAsState()
    val filteredList by viewModel.filteredQuoteExpiringList.collectAsState()
    val searchQuery by viewModel.quoteExpiringSearch.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadQuoteExpiringReport(isLoadMore = false) }

    val expiringCount = summary?.expiringCount ?: 0
    val metrics = remember(summary) {
        listOf(
            ReportMetricSpec(
                label = "EXPIRING QUOTES",
                value = expiringCount.toString(),
                subtitle = "Approaching expiry",
                icon = Icons.Default.Schedule,
                valueColor = yellowText,
                iconTint = yellowText,
                iconBgColor = yellowBg
            ),
            ReportMetricSpec(
                label = "AT-RISK VALUE",
                value = viewModel.formatCurrency(summary?.atRiskValue ?: 0.0),
                subtitle = "Unconverted pipeline",
                icon = Icons.Default.CurrencyRupee,
                valueColor = redText,
                iconTint = redText,
                iconBgColor = redBg
            ),
            ReportMetricSpec(
                label = "FOLLOW-UP ACTION",
                value = if (expiringCount > 0) "Required" else "None",
                subtitle = "Client outreach",
                icon = Icons.Default.WarningAmber,
                valueColor = if (expiringCount > 0) yellowText else greentext,
                iconTint = if (expiringCount > 0) yellowText else greentext,
                iconBgColor = if (expiringCount > 0) yellowBg else greenBg
            ),
            ReportMetricSpec(
                label = "PIPELINE HEALTH",
                value = if (expiringCount == 0) "Healthy" else "At Risk",
                subtitle = "Quotation SLA",
                icon = Icons.Default.CheckCircleOutline,
                valueColor = if (expiringCount == 0) greentext else redText,
                iconTint = if (expiringCount == 0) greentext else redText,
                iconBgColor = if (expiringCount == 0) greenBg else redBg
            )
        )
    }

    val columns = listOf(
        "Quotation Code" to 140.dp,
        "Client Name" to 160.dp,
        "Client Phone" to 130.dp,
        "Grand Total" to 130.dp,
        "Salesperson" to 140.dp,
        "Quotation Date" to 130.dp,
        "Expiry Date" to 130.dp,
        "Days Remaining" to 130.dp,
        "Status" to 110.dp,
        "Action" to 80.dp
    )

    ReportInfinitelyPaginatedScaffold(
        title = "Expiring Quotation Action Report",
        sectionTitle = "Expiring Quotations Watchlist",
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onQuoteExpiringSearchChange,
        searchPlaceholder = "Search by quote code or client...",
        metrics = metrics,
        pagingState = pagingState,
        filteredItems = filteredList,
        itemKey = { it.id },
        filterSections = emptyList(),
        activeFilterCount = 0,
        onApplyFilters = {},
        onClearAllFilters = { viewModel.onQuoteExpiringSearchChange("") },
        onLoadMore = { viewModel.loadQuoteExpiringReport(isLoadMore = true) },
        onShareClick = { DynamicIslandManager.showSuccess("Expiring quotes report ready to share") },
        onExportClick = { DynamicIslandManager.showSuccess("Expiring quotes report export started") },
        onClose = onClose,
        emptyMessage = "No expiring quotations found."
    ) { item: QuotationExpiringAuditItemDto ->
        val daysCount = item.daysRemaining.trim().substringBefore(" ").toIntOrNull() ?: Int.MAX_VALUE
        val isUrgent = daysCount <= 2
        val (badgeText, badgeBg) = if (isUrgent) redText to redBg else yellowText to yellowBg

        Column {
            if (filteredList.firstOrNull() == item) {
                ReportTableHeader(columns = columns)
            }

            ReportTableRow {
                ReportTableCell(width = 140.dp) {
                    Text(item.quotationCode.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 160.dp) {
                    Text(item.clientName.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(item.clientPhone.ifBlank { "—" }, fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatCurrency(item.grandTotal), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                ReportTableCell(width = 140.dp) {
                    Text(item.salesperson.ifBlank { "—" }, fontSize = 13.sp, color = headerGrey)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.quotationDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    Text(viewModel.formatDate(item.expiryDate), fontSize = 13.sp, color = TextSecondary)
                }

                ReportTableCell(width = 130.dp) {
                    ReportTablePillBadge(text = item.daysRemaining.ifBlank { "—" }, bgColor = badgeBg, textColor = badgeText)
                }

                ReportTableCell(width = 110.dp) {
                    Text(item.status.ifBlank { "Sent" }, fontSize = 13.sp, color = TextSecondary)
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