@file:Suppress("UNUSED_PARAMETER", "UNUSED", "RedundantSuppression", "unused")

package com.cuso.tailor.view.home.finance.account_receivable.customers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.CustomerItemV2
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.formatIndianNumber
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import com.cuso.tailor.R
import com.cuso.tailor.model.finance.CreateCustomerPayload
import com.cuso.tailor.model.finance.CustomerAddressPayload
import com.cuso.tailor.model.finance.CustomerCustomFieldsPayload
import com.cuso.tailor.model.settings.BranchItem

import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.viewmodel.BranchUiState
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.viewmodel.CreateCustomerState
import com.cuso.tailor.viewmodel.UpdateCustomerState

// ─────────────────────────────────────────────────────────────
// FinanceCustomerScreen — List with Draggable FabScaffold
// ─────────────────────────────────────────────────────────────
@Composable
fun FinanceCustomerScreen(
    onClose: () -> Unit,
    onCustomerClick: (String) -> Unit,
    onCustomerEdit: (String) -> Unit = onCustomerClick,
    onAddCustomer: () -> Unit = {},
    onBreadCrumbClick: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val viewModel: FinanceViewModel = hiltViewModel()
    val branchViewModel: BranchViewModel = hiltViewModel()

    val customerListResponse by viewModel.financeCustomerList.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingFinanceCustomers.collectAsStateWithLifecycle()
    val isLoadingMore by viewModel.isLoadingMoreFinanceCustomers.collectAsStateWithLifecycle()
    val canLoadMore by viewModel.canLoadMoreFinanceCustomers.collectAsStateWithLifecycle()
    val error by viewModel.financeCustomerError.collectAsStateWithLifecycle()
    val branchUiState by branchViewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val filterDrawerState = rememberFilterDrawerState()

    // Selected filter values
    var selectedCustomerTypes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedCustomerLevels by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedBranches by remember { mutableStateOf<Set<String>>(emptySet()) }

    val listState = rememberLazyListState()

    // Initial data and branches fetch
    LaunchedEffect(Unit) {
        viewModel.fetchCustomerForFinance()
        branchViewModel.loadBranches()
    }

    val branchOptions = remember(branchUiState) {
        (branchUiState as? BranchUiState.Success)
            ?.branches
            ?.mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
            .orEmpty()
    }

    // Build reusable FilterSection list for FilterDrawer
    val filterSections = remember(
        branchOptions,
        selectedCustomerTypes,
        selectedCustomerLevels,
        selectedStatuses,
        selectedBranches
    ) {
        listOf(
            FilterSection(
                title = "Customer Type",
                options = listOf("Individual", "Corporate").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedCustomerTypes
                    )
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Customer Level",
                options = listOf("Regular", "Premium", "VIP", "Elite").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedCustomerLevels
                    )
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Status",
                options = listOf("Active", "Inactive", "Suspended").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedStatuses
                    )
                },
                isMultiSelect = true
            ),
            FilterSection(
                title = "Branch",
                options = branchOptions.map { branchName ->
                    FilterOption(
                        id = branchName,
                        label = branchName,
                        isSelected = branchName in selectedBranches
                    )
                },
                isMultiSelect = true
            )
        )
    }

    val activeFilterCount = selectedCustomerTypes.size +
            selectedCustomerLevels.size +
            selectedStatuses.size +
            selectedBranches.size

    // Infinite scroll detection: triggers loadMore near end of list
    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleIndex >= totalItems - 2
        }
            .distinctUntilChanged()
            .collect { nearBottom ->
                if (nearBottom && canLoadMore && !isLoadingMore && !isLoading) {
                    viewModel.loadMoreFinanceCustomers()
                }
            }
    }

    val allCustomers = customerListResponse?.data.orEmpty()

    val filteredCustomers = remember(
        allCustomers,
        searchQuery,
        selectedCustomerTypes,
        selectedCustomerLevels,
        selectedStatuses,
        selectedBranches
    ) {
        allCustomers.filter { customer ->
            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                customer.name.contains(searchQuery, ignoreCase = true) ||
                        customer.mobile.contains(searchQuery, ignoreCase = true) ||
                        (customer.customerCode?.contains(searchQuery, ignoreCase = true) == true)
            }

            val matchesType = selectedCustomerTypes.isEmpty() ||
                    selectedCustomerTypes.any { it.equals(customer.type, ignoreCase = true) }

            val customerStatus = customer.status?.ifBlank { "Active" } ?: "Active"
            val matchesStatus = selectedStatuses.isEmpty() ||
                    selectedStatuses.any { it.equals(customerStatus, ignoreCase = true) }

            // Wire customerLevel / branch fields from CustomerItemV2 or server-side filter params if available
            val matchesLevel = selectedCustomerLevels.isEmpty()
            val matchesBranch = selectedBranches.isEmpty() ||
                    selectedBranches.any { branchName ->
                        customer.displayAddress.contains(branchName, ignoreCase = true)
                    }

            matchesSearch && matchesType && matchesStatus && matchesLevel && matchesBranch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Screen wrapped with Draggable FabScaffold
        FabScaffold(
            modifier = Modifier.fillMaxSize(),
            fab = FabConfig(
                label = "Add Customer",
                icon = Icons.Default.Add,
                onClick = { onAddCustomer() }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                // --- HEADER SECTION ---
                Column(modifier = Modifier.fillMaxWidth()) {
                    TitleBar(title = "All Customers", onClose = onClose)

                    SearchFilterBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search by Name, Code or Mobile...",
                        filterCount = activeFilterCount,
                        accentColor = BluePrimary,
                        borderColor = BorderGray,
                        textSecondaryColor = TextSecondary,
                        onFilterClick = { filterDrawerState.open() }
                    )

                }
            // --- CONTENT SECTION ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    isLoading -> {
                        ListSkeleton()
                    }

                    error != null -> {
                        AppErrorState(
                            title = "Failed to load finance customers",
                            message = error ?: "Something went wrong. Please check your connection and try again.",
                            onRetry = { viewModel.fetchCustomerForFinance() }
                        )
                    }

                    filteredCustomers.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = tokens.screenPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.PersonOff,
                                    contentDescription = null,
                                    tint = mutedText,
                                    modifier = Modifier.size(tokens.imageDp)
                                )
                                Spacer(Modifier.height(tokens.extraPadding))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No matching customers found" else "No customers yet",
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Normal,
                                    color = mutedText
                                )
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = tokens.extraPadding,
                                bottom = 80.dp
                            )
                        ) {
                            items(
                                items = filteredCustomers,
                                key = { it._id }
                            ) { customer ->
                                CustomerCardItem(
                                    customer = customer,
                                    onClick = { onCustomerClick(customer._id) },
                                    onEdit = { onCustomerEdit(customer._id) }
                                )
                            }
                            if (isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(tokens.extraPadding),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CirculerProgressIndicatorSmall()
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        // Reusable FilterDrawer overlay above FabScaffold
        FilterDrawer(
            state = filterDrawerState,
            title = "Filter Customers",
            sections = filterSections,
            onApply = { updatedSections ->
                selectedCustomerTypes = updatedSections
                    .firstOrNull { it.title == "Customer Type" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()

                selectedCustomerLevels = updatedSections
                    .firstOrNull { it.title == "Customer Level" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()

                selectedStatuses = updatedSections
                    .firstOrNull { it.title == "Status" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()

                selectedBranches = updatedSections
                    .firstOrNull { it.title == "Branch" }
                    ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                    ?: emptySet()
            },
            onClearAll = {
                selectedCustomerTypes = emptySet()
                selectedCustomerLevels = emptySet()
                selectedStatuses = emptySet()
                selectedBranches = emptySet()
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Standalone Create Customer Screen (Full Page)
// ─────────────────────────────────────────────────────────────
@Composable
fun CreateCustomerScreen(
    customerId: String? = null,
    onClose: () -> Unit,
    onCustomerCreated: () -> Unit = onClose,
    viewModel: FinanceViewModel = hiltViewModel(),
    branchViewModel: BranchViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val isEditMode = !customerId.isNullOrBlank()

    val createCustomerState by viewModel.createCustomerState.collectAsStateWithLifecycle()
    val updateCustomerState by viewModel.updateCustomerState.collectAsStateWithLifecycle()
    val customerProfile by viewModel.customerFinancialProfile.collectAsStateWithLifecycle()
    val isLoadingProfile by viewModel.isLoadingCustomerProfile.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearCustomerFinancialProfile()
        }
    }

    // ── Fetch Branches ──
    LaunchedEffect(Unit) {
        branchViewModel.loadBranches()
    }

    val branchUiState by branchViewModel.uiState.collectAsStateWithLifecycle()
    val branches = remember(branchUiState) {
        (branchUiState as? BranchUiState.Success)?.branches.orEmpty()
    }

    var selectedBranch by remember { mutableStateOf<BranchItem?>(null) }
    var branchExpanded by remember { mutableStateOf(false) }

    // ── Fetch Profile if Edit Mode ──
    LaunchedEffect(customerId) {
        if (!customerId.isNullOrBlank()) {
            viewModel.fetchCustomerFinancialProfile(customerId)
        } else {
            viewModel.clearCustomerFinancialProfile()
        }
    }

    // Form States
    var fullName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var customerType by remember { mutableStateOf("") }
    var customerTypeExpanded by remember { mutableStateOf(false) }
    var gender by remember { mutableStateOf("Male") }
    var genderExpanded by remember { mutableStateOf(false) }
    var dateOfBirth by remember { mutableStateOf("") }
    var preferredContactMethod by remember { mutableStateOf("") }
    var contactMethodExpanded by remember { mutableStateOf(false) }
    var preferredLanguage by remember { mutableStateOf("") }
    var languageExpanded by remember { mutableStateOf(false) }

    var customerClassification by remember { mutableStateOf("") }
    var classificationExpanded by remember { mutableStateOf(false) }
    var creditLimit by remember { mutableStateOf("") }
    var creditPeriodDays by remember { mutableStateOf("") }
    var taxIdType by remember { mutableStateOf("") }
    var taxIdTypeExpanded by remember { mutableStateOf(false) }
    var taxRegistrationNumber by remember { mutableStateOf("") }
    var accountStatus by remember { mutableStateOf("") }
    var accountStatusExpanded by remember { mutableStateOf(false) }

    var flatBuildingNo by remember { mutableStateOf("") }
    var streetAddress by remember { mutableStateOf("") }
    var areaZone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var stateProvince by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var shippingSameAsBilling by remember { mutableStateOf(true) }
    var customerAccountingNotes by remember { mutableStateOf("") }

    // ── PREFILL VALUES FROM API ON EDIT MODE ──
    LaunchedEffect(customerProfile) {
        customerProfile?.let { profile ->
            val header = profile.customerHeader
            val taxBilling = profile.taxAndBilling
            val credit = profile.creditManagement
            val billing = taxBilling?.billingAddress

            fullName = header?.fullName.orEmpty()
            mobileNumber = header?.mobileNumber.orEmpty()
            emailAddress = header?.email.orEmpty()
            customerType = header?.customerType.orEmpty()
            customerClassification = header?.customerLevel.orEmpty()
            accountStatus = header?.status.orEmpty()

            creditLimit = credit?.creditLimit?.let { if (it == 0.0) "0" else it.toString() } ?: "0"
            creditPeriodDays = credit?.creditPeriodDays?.toString() ?: "0"
            taxIdType = taxBilling?.taxIdType.orEmpty()
            taxRegistrationNumber = taxBilling?.taxId.orEmpty()

            flatBuildingNo = billing?.flatNo.orEmpty()
            streetAddress = billing?.street.orEmpty()
            areaZone = billing?.areaZone.orEmpty()
            city = billing?.city.orEmpty()
            stateProvince = billing?.subdivisionName.orEmpty()
            country = billing?.countryName.orEmpty().ifBlank { "India" }
            pincode = billing?.pincode.orEmpty()
        }
    }

    LaunchedEffect(branches, customerProfile, isEditMode) {
        if (isEditMode) {
            val branchRef = customerProfile?.customerHeader?.branch
            if (branchRef != null && branches.isNotEmpty()) {
                selectedBranch = branches.find { it.id == branchRef._id || it.name == branchRef.name }
            }
        } else {
            if (selectedBranch == null && branches.isNotEmpty()) {
                selectedBranch = branches.find { it.isMainBranch } ?: branches.first()
            }
        }
    }

    // Success Listener
    LaunchedEffect(createCustomerState, updateCustomerState) {
        if (createCustomerState is CreateCustomerState.Success) {
            viewModel.resetCreateCustomerState()
            onCustomerCreated()
        }
        if (updateCustomerState is UpdateCustomerState.Success) {
            viewModel.resetUpdateCustomerState()
            onCustomerCreated()
        }
    }

    val tabs = listOf(
        "General & Demographics" to R.drawable.ic_person,
        "Credit & Taxation" to R.drawable.ic_credit,
        "Billing & Shipping" to R.drawable.ic_location,
        "Internal Notes" to R.drawable.ic_document
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        // Top Bar
        TitleBar(
            title = if (isEditMode) "Edit Customer" else "New Customer",
            onClose = onClose
        )
        HorizontalDivider(color = dividerColor)
        Spacer(Modifier.padding(top = 10.dp))

        // Reusable SettingsTabs
        SettingsTabs(
            tabs = tabs.map { tab ->
                TabItem(
                    label = tab.first,
                    iconPainter = tab.second
                )
            },
            selectedIndex = selectedTabIndex,
            onTabSelected = { selectedTabIndex = it },
            modifier = Modifier.padding(horizontal = tokens.screenPadding, vertical = 8.dp)
        )
        HorizontalDivider(color = dividerColor)

        // Body Content with Loading state during prefill fetch
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (isLoadingProfile) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    when (selectedTabIndex) {
                        0 -> {
                            FormSectionCard(title = "BASIC DEMOGRAPHICS") {
                                FormLabel(text = "Full Name", isRequired = true)
                                FormTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    placeholder = "e.g. Rajesh Kumar"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Mobile Number", isRequired = true)
                                PhoneInputField(
                                    phoneValue = mobileNumber,
                                    onPhoneChange = { mobileNumber = it },
                                    onCountryChange = { country ->
                                        // Optional: Handle country code changes if needed
                                    }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Email Address")
                                FormTextField(
                                    value = emailAddress,
                                    onValueChange = { emailAddress = it },
                                    placeholder = "customer@example.com",
                                    keyboardType = KeyboardType.Email
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Customer Type",
                                    value = customerType,
                                    expanded = customerTypeExpanded,
                                    onExpandChange = { customerTypeExpanded = it },
                                    options = listOf("Individual", "Corporate", "Business"),
                                    onOptionSelected = { customerType = it }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Gender",
                                    value = gender,
                                    expanded = genderExpanded,
                                    onExpandChange = { genderExpanded = it },
                                    options = listOf("Male", "Female", "Other"),
                                    onOptionSelected = { gender = it }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Date of Birth")
                                DatePickerField(
                                    value = dateOfBirth,
                                    onDateSelected = { selectedDate ->
                                        dateOfBirth = selectedDate
                                    }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Preferred Contact Method",
                                    value = preferredContactMethod,
                                    expanded = contactMethodExpanded,
                                    onExpandChange = { contactMethodExpanded = it },
                                    options = listOf("Whatsapp", "Call", "SMS", "Email"),
                                    onOptionSelected = { preferredContactMethod = it }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Preferred Language",
                                    value = preferredLanguage,
                                    expanded = languageExpanded,
                                    onExpandChange = { languageExpanded = it },
                                    options = listOf("English", "Tamil", "Hindi"),
                                    onOptionSelected = { preferredLanguage = it }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Assigned Branch",
                                    value = selectedBranch?.name ?: if (branchUiState is BranchUiState.Loading) "Loading branches..." else "Select Branch",
                                    expanded = branchExpanded,
                                    onExpandChange = { branchExpanded = it },
                                    options = branches.mapNotNull { it.name },
                                    onOptionSelected = { branchName ->
                                        selectedBranch = branches.find { it.name == branchName }
                                    }
                                )
                            }
                        }

                        1 -> {
                            FormSectionCard(title = "B2B CREDIT & TAX CONFIGURATION") {
                                FormDropdown(
                                    label = "Customer Classification",
                                    value = customerClassification,
                                    expanded = classificationExpanded,
                                    onExpandChange = { classificationExpanded = it },
                                    options = listOf("Regular", "VIP", "Premium"),
                                    onOptionSelected = { customerClassification = it }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Credit Limit (${formatCurrency()})")
                                FormTextField(
                                    value = creditLimit,
                                    onValueChange = { creditLimit = it },
                                    placeholder = "0",
                                    keyboardType = KeyboardType.Number
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Credit Period (Days)")
                                FormTextField(
                                    value = creditPeriodDays,
                                    onValueChange = { creditPeriodDays = it },
                                    placeholder = "0",
                                    keyboardType = KeyboardType.Number
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Tax ID Type",
                                    value = taxIdType,
                                    expanded = taxIdTypeExpanded,
                                    onExpandChange = { taxIdTypeExpanded = it },
                                    options = listOf("GSTIN", "PAN", "Other"),
                                    onOptionSelected = { taxIdType = it }
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Tax / Registration Number")
                                FormTextField(
                                    value = taxRegistrationNumber,
                                    onValueChange = { taxRegistrationNumber = it },
                                    placeholder = "E.G. 33AAAAA0000A1Z5"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormDropdown(
                                    label = "Account Status",
                                    value = accountStatus,
                                    expanded = accountStatusExpanded,
                                    onExpandChange = { accountStatusExpanded = it },
                                    options = listOf("Active", "Inactive", "Blocked"),
                                    onOptionSelected = { accountStatus = it }
                                )
                            }
                        }

                        2 -> {
                            FormSectionCard(title = "BILLING ADDRESS") {
                                FormLabel(text = "Flat / Building / Door No")
                                FormTextField(
                                    value = flatBuildingNo,
                                    onValueChange = { flatBuildingNo = it },
                                    placeholder = "Floor 4, Block B"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Street Address")
                                FormTextField(
                                    value = streetAddress,
                                    onValueChange = { streetAddress = it },
                                    placeholder = "Gandhi Road"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Area / Zone")
                                FormTextField(
                                    value = areaZone,
                                    onValueChange = { areaZone = it },
                                    placeholder = "Anna Nagar"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "City", isRequired = true)
                                FormTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    placeholder = "Chennai"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "State / Province")
                                FormTextField(
                                    value = stateProvince,
                                    onValueChange = { stateProvince = it },
                                    placeholder = "Tamil Nadu"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Country")
                                FormTextField(
                                    value = country,
                                    onValueChange = { country = it },
                                    placeholder = "India"
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                FormLabel(text = "Pincode")
                                FormTextField(
                                    value = pincode,
                                    onValueChange = { pincode = it },
                                    placeholder = "600040",
                                    keyboardType = KeyboardType.Number
                                )

                                Spacer(Modifier.height(tokens.extraPadding))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppCheckbox(
                                        checked = shippingSameAsBilling,
                                        onCheckedChange = { shippingSameAsBilling = it }
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Shipping Address matches Billing Address",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = title_color
                                    )
                                }
                            }
                        }

                        3 -> {
                            FormSectionCard(title = "INTERNAL LEDGER REMARKS") {
                                FormLabel(text = "Customer Accounting Notes")
                                FormTextArea(
                                    value = customerAccountingNotes,
                                    onValueChange = { customerAccountingNotes = it },
                                    placeholder = "Enter credit history observations, tax audit notes, or special client instructions...",
                                    minLines = 4,
                                    maxLines = 6
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = dividerColor)

        // Bottom Actions (Cancel / Save or Update)
        val isSaving = createCustomerState is CreateCustomerState.Loading || updateCustomerState is UpdateCustomerState.Loading

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(whiteBg)
                .padding(horizontal = tokens.screenPadding, vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onClose,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.height(tokens.buttonHeight)
            ) {
                Text(
                    text = "Cancel",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = title_color
                )
            }

            Spacer(Modifier.width(12.dp))

            Button(
                onClick = {
                    val addressPayload = CustomerAddressPayload(
                        flatNo = flatBuildingNo.trim(),
                        street = streetAddress.trim(),
                        areaZone = areaZone.trim(),
                        city = city.trim(),
                        subdivisionName = stateProvince.trim(),
                        countryName = country.trim().ifBlank { "India" },
                        pincode = pincode.trim()
                    )

                    val payload = CreateCustomerPayload(
                        fullName = fullName.trim(),
                        mobileNumber = mobileNumber.trim(),
                        email = emailAddress.trim().ifBlank { null },
                        customerType = customerType.ifBlank { "Individual" },
                        gender = gender.ifBlank { "Male" },
                        dateOfBirth = dateOfBirth.trim().ifBlank { null },
                        preferredContactMethod = preferredContactMethod.ifBlank { "Whatsapp" },
                        preferredLanguage = preferredLanguage.ifBlank { "English" },
                        customerLevel = customerClassification.ifBlank { "Regular" },
                        creditLimit = creditLimit.toDoubleOrNull() ?: 0.0,
                        creditPeriodDays = creditPeriodDays.toIntOrNull() ?: 0,
                        branchId = selectedBranch?.id ?: branches.firstOrNull()?.id,
                        status = accountStatus.ifBlank { "Active" },
                        taxId = taxRegistrationNumber.trim().ifBlank { null },
                        taxIdType = taxIdType.ifBlank { "GSTIN" },
                        sameAsBillingAddress = shippingSameAsBilling,
                        billingAddress = addressPayload,
                        shippingAddress = addressPayload,
                        customFields = CustomerCustomFieldsPayload(
                            notes = customerAccountingNotes.trim().ifBlank { null }
                        )
                    )

                    if (isEditMode) {
                        viewModel.updateCustomer(customerId, payload)
                    } else {
                        viewModel.createCustomer(payload)
                    }
                },
                enabled = fullName.isNotBlank() && mobileNumber.isNotBlank() && !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = Primary, disabledContainerColor = disabled),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                modifier = Modifier.height(tokens.buttonHeight)
            ) {
                if (isSaving) {
                    CirculerProgressIndicatorSmall()
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = whiteBg,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isEditMode) "Update Customer" else "Save Customer",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = whiteBg
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Form Container Card Helper
// ─────────────────────────────────────────────────────────────
@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAppTokens.current
    Card(
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
        colors = CardDefaults.cardColors(containerColor = whiteBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding)
        ) {
            Text(
                text = title,
                fontSize = tokens.caption,
                fontWeight = FontWeight.Medium,
                color = Primary,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(tokens.extraPadding))
            HorizontalDivider(color = grey_border)
            Spacer(Modifier.height(tokens.extraPadding))
            content()
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Customer Card Item
// ─────────────────────────────────────────────────────────────
@Composable
private fun CustomerCardItem(
    customer: CustomerItemV2,
    onClick: () -> Unit,
    onEdit: () -> Unit
) {
    val statusSafe = customer.status?.ifBlank { "Active" } ?: "Active"
    val (badgeText, badgeColors) = statusColorsOfCustomer(statusSafe)
    val (badgeTextColor, badgeBgColor) = badgeColors

    val safeType = customer.type.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase() else it.toString()
    }
    val codeAndType = listOfNotNull(customer.customerCode, safeType).joinToString(" • ")
    val address = customer.displayAddress

    DataCard(
        item = customer,
        topBadgeText = badgeText,
        topBadgeTextColor = badgeTextColor,
        topBadgeBgColor = badgeBgColor,
        topBadgeInline = true,
        title = customer.name,
        footerFields = listOf(
            DataCardField(
                icon = Icons.Default.Phone,
                text = customer.mobile
            ),
            DataCardField(
                text = "$codeAndType | $address"
            ),
            DataCardField(
                text = "Outstanding: ${formatCurrency()}${formatIndianNumber(customer.outstanding ?: 0.0)}"
            )
        ),
        actions = listOf(
            MenuAction("View", Icons.Default.Visibility) { onClick() },
            MenuAction("Edit", Icons.Default.Edit) { onEdit() }
        ),
        onClick = { onClick() }
    )
}

// ─────────────────────────────────────────────────────────────
// Status Badge Color Mapping using colors.kt
// ─────────────────────────────────────────────────────────────
private fun statusColorsOfCustomer(status: String?): Pair<String, Pair<Color, Color>> = when (status?.lowercase()) {
    "active" -> "Active" to (greentext to greenBg)
    "blocked" -> "Blocked" to (redText to redBg)
    "inactive" -> "Inactive" to (TextSecondary to lightGray)
    else -> (status?.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } ?: "Active") to (TextSecondary to lightGray)
}