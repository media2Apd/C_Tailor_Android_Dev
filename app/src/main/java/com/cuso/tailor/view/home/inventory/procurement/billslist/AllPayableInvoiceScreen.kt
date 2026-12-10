@file:Suppress("UNUSED_VALUE", "SpellCheckingInspection","unusedVariable", "unused", "AssignedValueIsNeverRead")

package com.cuso.tailor.view.home.inventory.procurement.billslist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.AppDesignTokens
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.inventory.ProcurementBillItem
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.formatIndianNumber
import com.cuso.tailor.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class PayableInvoiceItemModel(
    val id: String,
    val billNo: String = "-",
    val vendorName: String = "-",
    val status: String = "Draft",
    val date: String = "-",
    val dueDate: String = "-",
    val balanceDueDate: String = "${formatCurrency()}0",
    val totalAmount: String = "${formatCurrency()}0",
    val raw: ProcurementBillItem? = null
)

@Composable
fun AllBillListScreen(
    onClose: () -> Unit,
    onCreateOrder: () -> Unit = {},
    onInvoiceClick: (PayableInvoiceItemModel) -> Unit = {},
    onOptionsClick: (PayableInvoiceItemModel) -> Unit = {},
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current

    val billsPagingState by viewModel.billsPagingState.collectAsStateWithLifecycle()
    val error by viewModel.billsError.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedItemIds by remember { mutableStateOf(setOf<String>()) }
    val filterDrawerState = rememberFilterDrawerState()

    // Applied and draft filter states
    var appliedFromDate by remember { mutableStateOf("") }
    var appliedToDate by remember { mutableStateOf("") }
    var draftFromDate by remember { mutableStateOf("") }
    var draftToDate by remember { mutableStateOf("") }
    var selectedStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Initial load
    LaunchedEffect(Unit) {
        viewModel.fetchAllBills()
    }

    LaunchedEffect(filterDrawerState.isOpen) {
        if (filterDrawerState.isOpen) {
            draftFromDate = appliedFromDate
            draftToDate = appliedToDate
        }
    }

    val filterSections = remember(selectedStatuses) {
        listOf(
            FilterSection(
                title = "Status",
                isMultiSelect = true,
                options = listOf("Draft", "Sent", "Partially Paid", "Paid", "Void").map { label ->
                    FilterOption(
                        id = label.lowercase().replace(" ", "_"),
                        label = label,
                        isSelected = label in selectedStatuses
                    )
                }
            )
        )
    }

    val activeFilterCount = (if (appliedFromDate.isNotBlank()) 1 else 0) +
            (if (appliedToDate.isNotBlank()) 1 else 0) +
            selectedStatuses.size

    val displayItems = remember(billsPagingState.items) {
        billsPagingState.items.map { it.toUiModel() }
    }

    val filteredList = remember(
        displayItems,
        searchQuery,
        appliedFromDate,
        appliedToDate,
        selectedStatuses
    ) {
        val fromEpoch = parseBillFilterDateMillis(appliedFromDate)
        val toEpoch = parseBillFilterDateMillis(appliedToDate)

        displayItems.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                    item.billNo.contains(searchQuery, ignoreCase = true) ||
                    item.vendorName.contains(searchQuery, ignoreCase = true)

            val billMillis = parseBillFilterDateMillis(item.raw?.billDate)
            val matchesFromDate = fromEpoch == null || (billMillis != null && billMillis >= fromEpoch)
            val matchesToDate = toEpoch == null || (billMillis != null && billMillis <= toEpoch)

            val matchesStatus = selectedStatuses.isEmpty() || selectedStatuses.any { statusLabel ->
                when (statusLabel) {
                    "Partially Paid" -> item.status.equals("partially_paid", ignoreCase = true) ||
                            item.status.equals("Partially Paid", ignoreCase = true) ||
                            (item.raw != null && item.raw.balanceDue > 0.0 && item.raw.balanceDue < item.raw.grandTotal)
                    else -> item.status.equals(statusLabel, ignoreCase = true)
                }
            }

            matchesSearch && matchesFromDate && matchesToDate && matchesStatus
        }
    }

    val displayPagingState = remember(billsPagingState, filteredList) {
        PagingUiState(
            items = filteredList,
            isInitialLoading = billsPagingState.isInitialLoading,
            isLoadingMore = billsPagingState.isLoadingMore,
            canLoadMore = billsPagingState.canLoadMore
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        FabScaffold(
            modifier = Modifier.fillMaxSize(),
//            fab = FabConfig(
//                label = "Create Order",
//                icon = Icons.Default.Add,
//                requiredAction = PermissionAction.CREATE,
//                alignment = Alignment.BottomEnd,
//                endPadding = tokens.screenPadding,
//                bottomPadding = tokens.screenPadding,
//                draggable = false,
//                onClick = onCreateOrder
//            ),
            fab = null
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(whiteBg)
                ) {
                    TitleBar(title = "All Bill List", onClose = onClose)
                    HorizontalDivider(color = title_border)
                }

                SearchFilterBar(
                    query = searchQuery,
                    onQueryChange = {
                        searchQuery = it
                        viewModel.onBillsSearchQueryChanged(it)
                    },
                    placeholder = "Search Bill No or Vendor...",
                    showFilterIcon = true,
                    filterCount = activeFilterCount,
                    onFilterClick = { filterDrawerState.open() },
                    height = tokens.fieldHeight * 1.1f
                )

                HorizontalDivider(color = grey_border.copy(alpha = 0.5f), thickness = 2.dp)

                when {
                    error != null && displayPagingState.items.isEmpty() && !displayPagingState.isInitialLoading -> {
                        AppErrorState(
                            title = "Failed to load bills",
                            message = error ?: "Unexpected network error",
                            onRetry = { viewModel.fetchAllBills() }
                        )
                    }

                    !displayPagingState.isInitialLoading && displayPagingState.items.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = mutedText,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(tokens.extraPadding * 0.8f))
                                Text(
                                    text = "No bills found",
                                    fontSize = tokens.bodyMedium,
                                    color = mutedText
                                )
                            }
                        }
                    }

                    else -> {
                        PaginatedDataList(
                            state = displayPagingState,
                            onLoadMore = { viewModel.loadMoreBills() },
                            modifier = Modifier.fillMaxSize()
                        ) { item ->
                            val isChecked = selectedItemIds.contains(item.id)
                            PayableInvoiceCardItem(
                                item = item,
                                isChecked = isChecked,
                                tokens = tokens,
                                onCheckedChange = { checked ->
                                    selectedItemIds = if (checked) {
                                        selectedItemIds + item.id
                                    } else {
                                        selectedItemIds - item.id
                                    }
                                },
                                onClick = { onInvoiceClick(item) },
                                onOptionsClick = { onOptionsClick(item) }
                            )
                        }
                    }
                }
            }
        }

        // Reusable FilterDrawer overlay above FabScaffold
        FilterDrawer(
            state = filterDrawerState,
            title = "Filter Bills",
            sections = filterSections,
            onApply = { updatedSections ->
                appliedFromDate = draftFromDate
                appliedToDate = draftToDate
                selectedStatuses = updatedSections
                    .firstOrNull { it.title == "Status" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()
            },
            onClearAll = {
                draftFromDate = ""
                draftToDate = ""
                appliedFromDate = ""
                appliedToDate = ""
                selectedStatuses = emptySet()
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

private fun parseBillFilterDateMillis(raw: String?): Long? {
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

@Composable
private fun PayableInvoiceCardItem(
    item: PayableInvoiceItemModel,
    isChecked: Boolean,
    tokens: AppDesignTokens,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit
) {
    val (statusBg, statusTextColor) = resolveStatusColors(item.status)

    DataCard(
        item = item,
        onClick = { onClick() },
        headerContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
//                AppCheckbox(
//                    checked = isChecked,
//                    onCheckedChange = onCheckedChange
//                )
//                Spacer(Modifier.width(tokens.extraPadding * 0.8f))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                        .background(activity_purple_bg)
                        .padding(horizontal = tokens.extraPadding * 0.8f, vertical = 3.dp)
                ) {
                    Text(
                        text = "BILL NO",
                        fontSize = tokens.label,
                        fontWeight = FontWeight.Bold,
                        color = activity_purple
                    )
                }

                Spacer(Modifier.width(tokens.extraPadding * 0.8f))
                Text(
                    text = item.billNo,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )

                Spacer(Modifier.weight(1f))

                StatusBadge(
                    text = item.status.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                    bgColor = statusBg,
                    textColor = statusTextColor,
                    dotColor = statusTextColor,
                    cornerRadius = tokens.cardCornerRadius * 2f
                )
            }
        },
        title = item.vendorName,
        titleColor = title_color,
        titleFontWeight = FontWeight.SemiBold,
        actions = listOf(
            MenuAction(
                label = "View Details",
                icon = Icons.Default.Visibility,
                onClick = onClick
            )
        ),
        footerFields = listOf(
            DataCardField(
                label = "Date",
                text = item.date,
                asColumn = true,
                labelColor = close_color,
                textColor = title_color,
                valueFontWeight = FontWeight.Medium
            ),
            DataCardField(
                label = "Due Date",
                text = item.dueDate,
                asColumn = true,
                labelColor = close_color,
                textColor = title_color,
                valueFontWeight = FontWeight.Medium
            ),
            DataCardField(
                label = "Balance Due",
                text = item.balanceDueDate,
                asColumn = true,
                labelColor = close_color,
                textColor = title_color,
                valueFontWeight = FontWeight.Medium
            ),
            DataCardField(
                label = "Total Amount",
                text = item.totalAmount,
                asRow = true,
                labelColor = close_color,
                textColor = Primary,
                valueFontWeight = FontWeight.Bold
            )
        ),
        showDivider = false
    )
    Spacer(Modifier.height(10.dp))
}

private fun ProcurementBillItem.toUiModel(): PayableInvoiceItemModel {
    val vendor = supplierSnapshot?.name?.ifBlank { null }
        ?: supplierId?.name?.ifBlank { null }
        ?: "-"

    return PayableInvoiceItemModel(
        id = id,
        billNo = billNumber.ifBlank { "-" },
        vendorName = vendor,
        status = status.ifBlank { "Draft" },
        date = formatIsoDate(billDate),
        dueDate = formatIsoDate(dueDate),
        balanceDueDate = "${formatCurrency()}${formatIndianNumber(balanceDue)}",
        totalAmount = "${formatCurrency()}${formatIndianNumber(grandTotal)}",
        raw = this
    )
}

private fun formatIsoDate(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "-"
    return try {
        val datePart = isoDate.substringBefore("T")
        val parts = datePart.split("-")
        if (parts.size == 3) {
            val month = when (parts[1]) {
                "01" -> "Jan"
                "02" -> "Feb"
                "03" -> "Mar"
                "04" -> "Apr"
                "05" -> "May"
                "06" -> "Jun"
                "07" -> "Jul"
                "08" -> "Aug"
                "09" -> "Sept"
                "10" -> "Oct"
                "11" -> "Nov"
                "12" -> "Dec"
                else -> parts[1]
            }
            "${parts[2]} $month ${parts[0]}"
        } else {
            datePart
        }
    } catch (_: Exception) {
        isoDate.take(10)
    }
}

private fun resolveStatusColors(status: String): Pair<Color, Color> {
    return when (status.lowercase()) {
        "paid", "completed", "approved" -> greenBg to darkGreenBg
        "sent", "pending", "open" -> activity_purple_bg to Primary
        "void", "cancelled", "rejected" -> redBg to redText
        else -> light_grey to TextSecondary
    }
}