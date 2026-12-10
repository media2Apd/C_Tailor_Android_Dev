@file:Suppress("unused")

package com.cuso.tailor.view.home.finance.account_payable.suppliers


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.redText

import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.composable.DataCard
import com.cuso.tailor.view.composable.DataCardField
import com.cuso.tailor.view.composable.FilterDrawer
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.composable.SearchFilterBar
import com.cuso.tailor.view.composable.rememberFilterDrawerState

// ── Static dummy model, matches the screenshot's row data ──
data class SupplierRow(
    val id: String = "",
    val name: String = "",
    val code: String = "",
    val phone: String = "",
    val city: String = "",
    val outstanding: String = "",
    val lastBill: String = "",
    val isActive: Boolean = true
)

private val dummySuppliers = List(6) {
    SupplierRow(
        name = "Raji",
        code = "001",
        phone = "8778239060",
        city = "Chennai",
        outstanding = "${formatCurrency()}10,000",
        lastBill = "${formatCurrency()}450",
        isActive = true
    )
}

@Composable
fun FinanceSuppliersScreen(
    onClose: () -> Unit = {},
    onBreadCrumbClick: () -> Unit = {},
    onSupplierClick: (SupplierRow) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    val filterDrawerState = rememberFilterDrawerState()

    // Selected filter values
    var selectedStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedComplianceStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedSupplierTypes by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filterSections = remember(
        selectedStatuses,
        selectedComplianceStatuses,
        selectedSupplierTypes
    ) {
        listOf(
            FilterSection(
                title = "Status",
                options = listOf("Active", "Inactive").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedStatuses
                    )
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Compliance Status",
                options = listOf("Pending", "Verified", "Blocked").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedComplianceStatuses
                    )
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Supplier Type",
                options = listOf(
                    "Corporate",
                    "Individual",
                    "Manufacturer",
                    "Wholesaler",
                    "Distributor"
                ).map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedSupplierTypes
                    )
                },
                isMultiSelect = true
            )
        )
    }

    val activeFilterCount = selectedStatuses.size +
            selectedComplianceStatuses.size +
            selectedSupplierTypes.size

    val filteredSuppliers = remember(
        searchQuery,
        selectedStatuses,
        selectedComplianceStatuses,
        selectedSupplierTypes
    ) {
        dummySuppliers.filter { supplier ->
            val matchesSearch = searchQuery.isBlank() ||
                    supplier.name.contains(searchQuery, ignoreCase = true) ||
                    supplier.code.contains(searchQuery, ignoreCase = true) ||
                    supplier.phone.contains(searchQuery, ignoreCase = true) ||
                    supplier.city.contains(searchQuery, ignoreCase = true)

            val statusLabel = if (supplier.isActive) "Active" else "Inactive"
            val matchesStatus = selectedStatuses.isEmpty() || statusLabel in selectedStatuses

            // Wire complianceStatus and supplierType fields when SupplierRow / API DTO exposes them
            val matchesCompliance = selectedComplianceStatuses.isEmpty()
            val matchesType = selectedSupplierTypes.isEmpty()

            matchesSearch && matchesStatus && matchesCompliance && matchesType
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            // ── Top bar ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TitleBar(title = "All Suppliers", onClose = onClose)
            }

            // ── Search + filter row ──
            SearchFilterBar(
                onQueryChange = { searchQuery = it },
                query = searchQuery,
                filterCount = activeFilterCount,
                onFilterClick = { filterDrawerState.open() }
            )

            // ── List, using shared DataCard ──
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredSuppliers) { supplier ->
                    DataCard(
                        item = supplier,
                        title = supplier.name,
                        subtitle = "Code: ${supplier.code}  •  ${supplier.phone}",
                        topBadgeText = if (supplier.isActive) "Active" else "Inactive",
                        topBadgeTextColor = if (supplier.isActive) Color(0xFF16A34A) else Color(0xFF6B7280),
                        topBadgeBgColor = if (supplier.isActive) Color(0xFFDCFCE7) else light_grey,
                        topBadgeInline = true,
                        footerFields = listOf(
                            DataCardField(
                                text = "${supplier.city}  •  ${supplier.outstanding}",
                                textColor = Color(0xFF6B7280)
                            ),
                            DataCardField(
                                text = "Last Bill: ${supplier.lastBill}",
                                textColor = Color(0xFF9CA3AF)
                            )
                        ),
                        actions = listOf(
                            MenuAction(label = "View", onClick = { onSupplierClick(supplier) }),
                            MenuAction(label = "Edit", onClick = { }),
                            MenuAction(label = "Delete", textColor = redText, onClick = { })
                        ),
                        onClick = { onSupplierClick(it) }
                    )
                }
            }
        }

        // Reusable FilterDrawer overlay
        FilterDrawer(
            state = filterDrawerState,
            title = "Filter Suppliers",
            sections = filterSections,
            onApply = { updatedSections ->
                selectedStatuses = updatedSections
                    .firstOrNull { it.title == "Status" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()

                selectedComplianceStatuses = updatedSections
                    .firstOrNull { it.title == "Compliance Status" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()

                selectedSupplierTypes = updatedSections
                    .firstOrNull { it.title == "Supplier Type" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()
            },
            onClearAll = {
                selectedStatuses = emptySet()
                selectedComplianceStatuses = emptySet()
                selectedSupplierTypes = emptySet()
            }
        )
    }
}