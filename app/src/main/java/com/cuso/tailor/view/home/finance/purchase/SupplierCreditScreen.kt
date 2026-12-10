@file:Suppress("UNUSED_PARAMETER", "unused","AssignedValueIsNeverRead","unusedVariable","VariableNeverRead")
package com.cuso.tailor.view.home.finance.purchase

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.VendorCreditItemDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.DataCard
import com.cuso.tailor.view.composable.ListSkeleton
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.composable.SearchFilterBar
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.view.composable.DatePickerField
import com.cuso.tailor.view.composable.FilterDrawer
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.FormLabel
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.composable.rememberFilterDrawerState
import com.cuso.tailor.viewmodel.BranchUiState
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@SuppressLint("DefaultLocale")
@Composable
fun VendorCreditListScreen(
    viewModel: FinanceViewModel = hiltViewModel(),
    branchViewModel: BranchViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onCreditClick: (String) -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val credits by viewModel.vendorCredits.collectAsState()
    val isLoading by viewModel.isLoadingVendorCredits.collectAsState()
    val branchUiState by branchViewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val filterDrawerState = rememberFilterDrawerState()

    // Applied and draft filter states
    var appliedFromDate by remember { mutableStateOf("") }
    var appliedToDate by remember { mutableStateOf("") }
    var draftFromDate by remember { mutableStateOf("") }
    var draftToDate by remember { mutableStateOf("") }
    var selectedCreditStatus by remember { mutableStateOf<String?>(null) }
    var selectedApprovalStatus by remember { mutableStateOf<String?>(null) }
    var selectedBranches by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        viewModel.fetchVendorCredits(page = 1)
        branchViewModel.loadBranches()
    }

    LaunchedEffect(filterDrawerState.isOpen) {
        if (filterDrawerState.isOpen) {
            draftFromDate = appliedFromDate
            draftToDate = appliedToDate
        }
    }

    val branchOptions = remember(branchUiState) {
        (branchUiState as? BranchUiState.Success)
            ?.branches
            ?.mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
            .orEmpty()
    }

    val filterSections = remember(
        branchOptions,
        selectedCreditStatus,
        selectedApprovalStatus,
        selectedBranches
    ) {
        listOf(
            FilterSection(
                title = "Credit Status",
                isMultiSelect = false,
                options = listOf("Draft", "Open", "Partially Applied", "Closed", "Void").map { label ->
                    FilterOption(
                        id = label.lowercase().replace(" ", "_"),
                        label = label,
                        isSelected = label == selectedCreditStatus
                    )
                }
            ),
            FilterSection(
                title = "Approval Status",
                isMultiSelect = false,
                options = listOf("Pending Approval", "Approved", "Rejected", "Not Required").map { label ->
                    FilterOption(
                        id = label.lowercase().replace(" ", "_"),
                        label = label,
                        isSelected = label == selectedApprovalStatus
                    )
                }
            ),
            FilterSection(
                title = "Branch",
                isMultiSelect = true,
                options = branchOptions.map { branchName ->
                    FilterOption(
                        id = branchName,
                        label = branchName,
                        isSelected = branchName in selectedBranches
                    )
                }
            )
        )
    }

    val activeFilterCount = (if (appliedFromDate.isNotBlank()) 1 else 0) +
            (if (appliedToDate.isNotBlank()) 1 else 0) +
            (if (selectedCreditStatus != null) 1 else 0) +
            (if (selectedApprovalStatus != null) 1 else 0) +
            selectedBranches.size

    val filteredCredits = remember(
        credits,
        appliedFromDate,
        appliedToDate,
        selectedCreditStatus,
        selectedApprovalStatus,
        selectedBranches
    ) {
        val fromEpoch = parseVendorCreditDateMillis(appliedFromDate)
        val toEpoch = parseVendorCreditDateMillis(appliedToDate)

        credits.filter { item ->
            val creditMillis = parseVendorCreditDateMillis(item.vendorCreditDate)
            val matchesFromDate = fromEpoch == null || (creditMillis != null && creditMillis >= fromEpoch)
            val matchesToDate = toEpoch == null || (creditMillis != null && creditMillis <= toEpoch)

            val statusUpper = item.status.uppercase(Locale.US).trim()
            val matchesCreditStatus = when (selectedCreditStatus) {
                null -> true
                "Draft" -> statusUpper == "DRAFT"
                "Open" -> statusUpper == "OPEN"
                "Partially Applied" -> statusUpper.contains("PARTIAL")
                "Closed" -> statusUpper == "CLOSED" || statusUpper == "FULLY_APPLIED" || statusUpper == "APPLIED"
                "Void" -> statusUpper.contains("VOID")
                else -> true
            }

            // Wire approvalStatus and branch fields from VendorCreditItemDto or server-side filter params if available
            val matchesApprovalStatus = selectedApprovalStatus == null
            val matchesBranch = selectedBranches.isEmpty()

            matchesFromDate && matchesToDate && matchesCreditStatus && matchesApprovalStatus && matchesBranch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    Modifier.fillMaxWidth()
                ) {
                    TitleBar(title = "All Credits", onClose = onBack)
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Search and filter component
                SearchFilterBar(
                    query = searchQuery,
                    onQueryChange = {
                        searchQuery = it
                        viewModel.fetchVendorCredits(page = 1, search = it)
                    },
                    placeholder = "Search SO number, customer...",
                    showFilterIcon = true,
                    filterCount = activeFilterCount,
                    onFilterClick = { filterDrawerState.open() }
                )

                if (isLoading && credits.isEmpty()) {
                    ListSkeleton()
                } else if (filteredCredits.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(tokens.screenPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No vendor credits found.",
                            fontSize = tokens.bodySmall,
                            color = mutedText
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredCredits, key = { it.id }) { item ->
                            VendorCreditCard(
                                item = item,
                                onClick = { onCreditClick(item.id) }
                            )
                        }
                    }
                }
            }
        }

        // Reusable FilterDrawer overlay
        FilterDrawer(
            state = filterDrawerState,
            title = "Filter Credits",
            sections = filterSections,
            onApply = { updatedSections ->
                appliedFromDate = draftFromDate
                appliedToDate = draftToDate
                selectedCreditStatus = updatedSections
                    .firstOrNull { it.title == "Credit Status" }
                    ?.options?.firstOrNull { it.isSelected }?.label
                selectedApprovalStatus = updatedSections
                    .firstOrNull { it.title == "Approval Status" }
                    ?.options?.firstOrNull { it.isSelected }?.label
                selectedBranches = updatedSections
                    .firstOrNull { it.title == "Branch" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()
            },
            onClearAll = {
                draftFromDate = ""
                draftToDate = ""
                appliedFromDate = ""
                appliedToDate = ""
                selectedCreditStatus = null
                selectedApprovalStatus = null
                selectedBranches = emptySet()
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
            ) {
                FormLabel(text = "From Date")
                DatePickerField(
                    value = draftFromDate,
                    onDateSelected = { draftFromDate = it }
                )
                FormLabel(text = "To Date")
                DatePickerField(
                    value = draftToDate,
                    onDateSelected = { draftToDate = it }
                )
            }
        }
    }
}

private fun parseVendorCreditDateMillis(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    val dateOnly = raw.substringBefore("T").trim()
    val patterns = listOf("yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy")
    for (pattern in patterns) {
        try {
            val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(dateOnly)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
        }
    }
    return null
}

// ─────────────────────────────────────────────────────────────
// ── VENDOR CREDIT CARD (REUSING DATACARD) ──
// ─────────────────────────────────────────────────────────────
@SuppressLint("DefaultLocale")
@Composable
private fun VendorCreditCard(
    item: VendorCreditItemDto,
    onClick: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val platformLocale = LocalLocale.current.platformLocale

    val vendorName = item.supplierSnapshot?.name?.ifBlank { "—" } ?: "—"
    val creditNumber = item.vendorCreditNumber.ifBlank { "—" }
    val refBill = item.supplierCreditReference.ifBlank { "—" }
    val reason = item.lines.firstOrNull()?.itemDescription?.ifBlank { "—" } ?: "—"
    val isOpen = item.status.equals("Open", ignoreCase = true)

    val menuActions = listOf(
        MenuAction(label = "View Details", onClick = onClick)
    )

    DataCard(
        item = item,
        title = vendorName,
        titleFontWeight = FontWeight.Bold,
        titleColor = TextPrimary,
        topBadgeText = item.status,
        topBadgeInline = true,
        topBadgeBgColor = if (isOpen) greenBg else grey_border,
        topBadgeTextColor = if (isOpen) greentext else TextSecondary,
        topBadgeDotColor = if (isOpen) greentext else TextSecondary,
        topBadgeShowDot = true,
//        actions = menuActions,
        onClick = { onClick() },
        content = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Credit Number Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Credit No",
                        fontSize = tokens.bodySmall,
                        color = mutedText
                    )
                    Text(
                        text = creditNumber,
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                Spacer(Modifier.height(4.dp))

                // Reference Number Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ref Number",
                        fontSize = tokens.bodySmall,
                        color = mutedText
                    )
                    Text(
                        text = refBill,
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Highlighted Metric Box: Reason, Amount, Balance
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Primary_background,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reason column
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reason",
                                fontSize = 11.sp,
                                color = mutedText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = reason,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Amount column
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Amount",
                                fontSize = 11.sp,
                                color = mutedText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${formatCurrency()}${String.format(platformLocale, "%,.2f", item.grandTotal)}",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }

                        // Balance column
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Balance",
                                fontSize = 11.sp,
                                color = mutedText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${formatCurrency()}${String.format(platformLocale, "%,.2f", item.remainingBalance)}",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = grey_border, thickness = 1.dp)
                Spacer(Modifier.height(8.dp))

                // Footer Date Row
                Text(
                    text = "Date : ${formatCreditDate(item.vendorCreditDate)}",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }
        }
    )
}

// ─────────────────────────────────────────────────────────────
// ── DATE FORMAT HELPER ──
// ─────────────────────────────────────────────────────────────
private fun formatCreditDate(isoDate: String): String {
    if (isoDate.isBlank()) return "—"
    return try {
        val datePart = isoDate.take(10)
        val parts = datePart.split("-")
        if (parts.size == 3) {
            val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val monthIdx = (parts[1].toIntOrNull() ?: 1) - 1
            val monthName = months.getOrElse(monthIdx) { parts[1] }
            "${parts[2]} $monthName ${parts[0]}"
        } else isoDate
    } catch (_: Exception) {
        isoDate
    }
}