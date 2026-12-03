@file:Suppress(
    "UNUSED_VALUE",
    "SpellCheckingInspection",
    "GrazieInspection",
    "AssignedValueIsNeverRead",
    "unused_variable",
    "unused_parameter",
    "VariableNeverRead",
    "UnusedMaterial3ScaffoldPaddingParameter",
    "SameParameterValue"
)

package com.cuso.tailor.view.home.sales.customer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.CustomerMeasurementRecordDto
import com.cuso.tailor.model.sales.CustomerOrderItemDto
import com.cuso.tailor.model.sales.CustomerProfileDetailDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.formatIndianNumber
import com.cuso.tailor.view.home.toIsoDate
import com.cuso.tailor.viewmodel.CustomerCreateState
import com.cuso.tailor.viewmodel.CustomerDetailUiState
import com.cuso.tailor.viewmodel.CustomerFormState
import com.cuso.tailor.viewmodel.CustomerUpdateState
import com.cuso.tailor.viewmodel.CustomerViewModel
import com.cuso.tailor.viewmodel.SalesViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

private val customerSectionFieldMap = mapOf(
    "identity" to listOf("name", "gender", "dob", "type"),
    "details" to listOf("email", "mobile", "status", "contact"),
    "location" to listOf("address", "areaZone", "city")
)

@Composable
fun CustomerDetailScreen(
    navController: NavController,
    customerId: String = "",
    isCreateMode: Boolean = false,
    viewModel: CustomerViewModel = hiltViewModel(),
    salesViewModel: SalesViewModel = hiltViewModel(),
    startInEditMode: Boolean = false,
    onClose: () -> Unit = { navController.popBackStack() },
    onUpdateSuccess: () -> Unit = onClose,
    onRequestEdit: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current

    val detailState by viewModel.detailState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val createState by viewModel.createState.collectAsState()

    // Dynamic API states from SalesViewModel
    val customerProfile by salesViewModel.customerProfileDetail.collectAsState()
    val isLoadingProfile by salesViewModel.isLoadingCustomerProfile.collectAsState()
    val profileError by salesViewModel.customerProfileError.collectAsState()

    val measurementsList by salesViewModel.customerMeasurements.collectAsState()
    val isLoadingMeasurements by salesViewModel.isLoadingCustomerMeasurements.collectAsState()
    val measurementsError by salesViewModel.customerMeasurementsError.collectAsState()

    val ordersList by salesViewModel.customerOrders.collectAsState()
    val isLoadingOrders by salesViewModel.isLoadingCustomerOrders.collectAsState()
    val ordersError by salesViewModel.customerOrdersError.collectAsState()

    val profileTabs = remember { listOf("Profile & Details", "Measurements", "Orders") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var isEditMode by remember(startInEditMode, isCreateMode) {
        mutableStateOf(startInEditMode || isCreateMode)
    }

    var apiErrorMessage by remember { mutableStateOf<String?>(null) }
    var apiSuccessMessage by remember { mutableStateOf<String?>(null) }
    var errorField by remember { mutableStateOf<String?>(null) }

    val isSubmitting = updateState is CustomerUpdateState.Loading ||
            createState is CustomerCreateState.Loading
    val isInteractionDisabled = isSubmitting || apiSuccessMessage != null
    val isFieldEditable = (isEditMode || isCreateMode) && !isInteractionDisabled

    fun validateForm(): Boolean {
        if (!isFieldEditable) return true
        var valid = true
        when {
            formState.name.isBlank() -> {
                errorField = "name"
                apiErrorMessage = "Full Name is required"
                valid = false
            }
            formState.mobile.isBlank() -> {
                errorField = "mobile"
                apiErrorMessage = "Mobile Number is required"
                valid = false
            }
            formState.email.isNotBlank() &&
                    !formState.email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) -> {
                errorField = "email"
                apiErrorMessage = "Enter a valid email address"
                valid = false
            }
            else -> {
                errorField = null
                apiErrorMessage = null
            }
        }
        return valid
    }

    LaunchedEffect(customerId, isCreateMode) {
        if (!isCreateMode && customerId.isNotBlank()) {
            viewModel.loadCustomerDetail(customerId)
            salesViewModel.fetchCustomerProfileDetail(customerId)
            salesViewModel.fetchCustomerMeasurements(customerId)
            salesViewModel.fetchCustomerOrders(customerId)
        } else if (isCreateMode) {
            viewModel.resetFormForNewCustomer()
            salesViewModel.clearCustomerDetailData()
        }
    }

    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is CustomerUpdateState.Success -> {
                apiSuccessMessage = "Customer updated successfully"
                apiErrorMessage = null
                isEditMode = false
                errorField = null
                if (customerId.isNotBlank()) {
                    salesViewModel.fetchCustomerProfileDetail(customerId)
                }
                delay(1200)
                viewModel.resetUpdateState()
                onUpdateSuccess()
            }
            is CustomerUpdateState.Error -> {
                viewModel.resetUpdateState()
                apiErrorMessage = ErrorMapper.map(state.message)
                errorField = ErrorMapper.fieldFor(state.message)
                selectedTab = 0
            }
            else -> {}
        }
    }

    LaunchedEffect(createState) {
        when (val state = createState) {
            is CustomerCreateState.Success -> {
                apiSuccessMessage = "Customer created successfully"
                apiErrorMessage = null
                delay(1200)
                viewModel.resetCreateState()
                onUpdateSuccess()
            }
            is CustomerCreateState.Error -> {
                viewModel.resetCreateState()
                apiErrorMessage = ErrorMapper.map(state.message)
                selectedTab = 0
            }
            else -> {}
        }
    }

    val screenTitle = when {
        isCreateMode -> "Create Customer"
        isEditMode -> "Edit Customer"
        else -> "Customer Profile"
    }

    Scaffold(
        containerColor = Primary_background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(whiteBg)) {
                TitleBar(
                    title = screenTitle,
                    onClose = onClose
                )

                // Show top segmented tabs only in View / Edit mode (hidden in Create mode)
                if (!isCreateMode) {
                    CustomerProfileSegmentedTabs(
                        tabs = profileTabs,
                        selectedIndex = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }

                HorizontalDivider(color = grey_border, thickness = 1.dp)
            }
        },
        bottomBar = {
            CustomerBottomActionBar(
                isCreateMode = isCreateMode,
                isEditMode = isEditMode,
                isSubmitting = isSubmitting,
                enabled = !isInteractionDisabled,
                onEditClick = {
                    isEditMode = true
                    selectedTab = 0
                    onRequestEdit()
                },
                onCancelClick = {
                    if (isCreateMode) {
                        onClose()
                    } else {
                        isEditMode = false
                        errorField = null
                        apiErrorMessage = null
                    }
                },
                onSaveClick = {
                    if (validateForm()) {
                        if (isCreateMode) {
                            viewModel.createCustomer()
                        } else {
                            viewModel.updateCustomer(customerId)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Primary_background)
        ) {
            val showProfileLoading = !isCreateMode &&
                    (detailState is CustomerDetailUiState.Loading || (isLoadingProfile && customerProfile == null))
            val showProfileError = !isCreateMode &&
                    detailState is CustomerDetailUiState.Error &&
                    customerProfile == null

            if (showProfileLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CirculerProgressIndicatorReuse()
                }
            } else if (showProfileError) {
                AppErrorState(
                    title = "Failed to load customer profile",
                    message = profileError ?: (detailState as CustomerDetailUiState.Error).message,
                    onRetry = {
                        viewModel.loadCustomerDetail(customerId)
                        salesViewModel.fetchCustomerProfileDetail(customerId)
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)
                ) {
                    apiErrorMessage?.let { err ->
                        FeedbackBanner(
                            message = err,
                            bgColor = redBg,
                            textColor = redText
                        )
                    }

                    apiSuccessMessage?.let { success ->
                        FeedbackBanner(
                            message = success,
                            bgColor = greenBg,
                            textColor = greentext
                        )
                    }

                    if (isCreateMode || selectedTab == 0) {
                        ProfileAndDetailsTabContent(
                            customerProfile = if (isCreateMode) null else customerProfile,
                            formState = formState,
                            viewModel = viewModel,
                            isEditable = isFieldEditable,
                            errorField = errorField
                        )
                    } else if (selectedTab == 1) {
                        CustomerMeasurementsTabContent(
                            customerProfile = customerProfile,
                            formState = formState,
                            measurements = measurementsList,
                            isLoading = isLoadingMeasurements,
                            errorMessage = measurementsError,
                            onRetry = { salesViewModel.fetchCustomerMeasurements(customerId) }
                        )
                    } else {
                        CustomerOrdersTabContent(
                            customerProfile = customerProfile,
                            formState = formState,
                            orders = ordersList,
                            isLoading = isLoadingOrders,
                            errorMessage = ordersError,
                            onRetry = { salesViewModel.fetchCustomerOrders(customerId) }
                        )
                    }

                    Spacer(modifier = Modifier.height(tokens.extraPadding))
                }
            }
        }
    }
}

// =========================================================================
// TOP SEGMENTED TAB BAR (VIEW / EDIT MODE ONLY)
// =========================================================================

@Composable
private fun CustomerProfileSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val tokens = LocalAppTokens.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 0.75f),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        color = Primary_background,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.buttonHeight * 0.88f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.55f))
                        .background(if (isSelected) Primary else Color.Transparent)
                        .clickable { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = tokens.caption,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) whiteBg else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// =========================================================================
// TAB 1: PROFILE & DETAILS CONTENT (DYNAMIC FROM VIEW-ONE API)
// =========================================================================

@Composable
private fun ProfileAndDetailsTabContent(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState,
    viewModel: CustomerViewModel,
    isEditable: Boolean,
    errorField: String?
) {
    val tokens = LocalAppTokens.current

    if (tokens.isTablet) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                BasicCustomerInfoCard(
                    customerProfile = customerProfile,
                    formState = formState,
                    viewModel = viewModel,
                    isEditable = isEditable,
                    errorField = errorField,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                B2bCreditAndTaxCard(
                    customerProfile = customerProfile,
                    formState = formState,
                    viewModel = viewModel,
                    isEditable = isEditable,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                BillingAddressCard(
                    customerProfile = customerProfile,
                    formState = formState,
                    viewModel = viewModel,
                    isEditable = isEditable,
                    errorField = errorField,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                InternalNotesCard(
                    customerProfile = customerProfile,
                    isEditable = isEditable,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)) {
            BasicCustomerInfoCard(
                customerProfile = customerProfile,
                formState = formState,
                viewModel = viewModel,
                isEditable = isEditable,
                errorField = errorField
            )
            B2bCreditAndTaxCard(
                customerProfile = customerProfile,
                formState = formState,
                viewModel = viewModel,
                isEditable = isEditable
            )
            BillingAddressCard(
                customerProfile = customerProfile,
                formState = formState,
                viewModel = viewModel,
                isEditable = isEditable,
                errorField = errorField
            )
            InternalNotesCard(
                customerProfile = customerProfile,
                isEditable = isEditable
            )
        }
    }
}

@Composable
private fun BasicCustomerInfoCard(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState,
    viewModel: CustomerViewModel,
    isEditable: Boolean,
    errorField: String?,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current

    var typeExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }
    var contactExpanded by remember { mutableStateOf(false) }
    var branchExpanded by remember { mutableStateOf(false) }

    var language by remember(customerProfile) {
        mutableStateOf(customerProfile?.preferredLanguage.orEmpty())
    }
    var assignedBranch by remember(customerProfile) {
        mutableStateOf(customerProfile?.branchId?.name.orEmpty())
    }

    val effectiveName = if (!isEditable && !customerProfile?.fullName.isNullOrBlank()) {
        customerProfile.fullName
    } else {
        formState.name
    }
    val effectiveMobile = if (!isEditable && !customerProfile?.mobileNumber.isNullOrBlank()) {
        customerProfile.mobileNumber
    } else {
        formState.mobile
    }
    val effectiveEmail = if (!isEditable && customerProfile != null) {
        customerProfile.email.orEmpty()
    } else {
        formState.email
    }
    val effectiveType = if (!isEditable && !customerProfile?.customerType.isNullOrBlank()) {
        customerProfile.customerType
    } else {
        formState.type
    }
    val effectiveGender = if (!isEditable && customerProfile != null) {
        customerProfile.gender.orEmpty()
    } else {
        formState.gender
    }
    val effectiveDob = if (!isEditable && customerProfile != null) {
        customerProfile.dateOfBirth.orEmpty()
    } else {
        formState.dob
    }
    val effectiveContactRaw = if (!isEditable && !customerProfile?.preferredContactMethod.isNullOrBlank()) {
        customerProfile.preferredContactMethod
    } else {
        formState.contactMethod
    }

    val contactMethodOptions = remember {
        listOf(
            "Whatsapp" to "WhatsApp",
            "Call" to "Phone Call",
            "Email" to "Email",
            "SMS" to "SMS"
        )
    }
    val selectedContactLabel = contactMethodOptions
        .firstOrNull { it.first.equals(effectiveContactRaw, ignoreCase = true) }
        ?.second ?: effectiveContactRaw

    CustomerSectionCard(modifier = modifier) {
        FormLabel("Full Name", isRequired = true)
        FormTextField(
            value = effectiveName,
            onValueChange = viewModel::onNameChange,
            placeholder = "Enter full name",
            enabled = isEditable,
            isError = errorField == "name",
            errorMessage = if (errorField == "name") "Full Name is required" else null
        )

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Mobile Number", isRequired = true)
        PhoneInputField(
            phoneValue = effectiveMobile,
            onPhoneChange = viewModel::onMobileChange,
            onCountryChange = {},
            enabled = isEditable,
            isError = errorField == "mobile"
        )

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Email Address")
        FormTextField(
            value = effectiveEmail,
            onValueChange = viewModel::onEmailChange,
            keyboardType = KeyboardType.Email,
            placeholder = "Enter email address",
            enabled = isEditable,
            isError = errorField == "email",
            errorMessage = if (errorField == "email") "Enter a valid email address" else null
        )

        Spacer(Modifier.height(tokens.extraPadding))

        // Customer Type and Gender Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Customer Type", isRequired = true)
                FormDropdown(
                    value = effectiveType.replaceFirstChar { it.uppercase() }.ifEmpty { "Select an option" },
                    expanded = typeExpanded && isEditable,
                    onExpandChange = { if (isEditable) typeExpanded = it },
                    options = listOf("Individual", "Corporate"),
                    onOptionSelected = viewModel::onTypeChange,
                    enabled = isEditable
                )
            }

            if (effectiveType.equals("Individual", ignoreCase = true)) {
                Column(modifier = Modifier.weight(1f)) {
                    FormLabel("Gender")
                    FormDropdown(
                        value = effectiveGender.ifEmpty { "Select an option" },
                        expanded = genderExpanded && isEditable,
                        onExpandChange = { if (isEditable) genderExpanded = it },
                        options = listOf("Male", "Female", "Other"),
                        onOptionSelected = viewModel::onGenderChange,
                        enabled = isEditable
                    )
                }
            }
        }

        if (effectiveType.equals("Individual", ignoreCase = true)) {
            Spacer(Modifier.height(tokens.extraPadding))

            FormLabel("Date of Birth")
            val dobDisplay = effectiveDob.toDisplayDate()
            DatePickerField(
                value = if (dobDisplay != "—") dobDisplay else "Select Date",
                onDateSelected = { selected ->
                    if (isEditable) viewModel.onDobChange(selected.toIsoDate())
                },
                enabled = isEditable
            )
        }

        Spacer(Modifier.height(tokens.extraPadding))

        // Contact Method and Language Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Contact Method")
                FormDropdown(
                    value = selectedContactLabel.ifEmpty { "Select an option" },
                    expanded = contactExpanded && isEditable,
                    onExpandChange = { if (isEditable) contactExpanded = it },
                    options = contactMethodOptions.map { it.second },
                    onOptionSelected = { chosenLabel ->
                        val chosenId = contactMethodOptions
                            .firstOrNull { it.second == chosenLabel }
                            ?.first ?: chosenLabel
                        viewModel.onContactMethodChange(chosenId)
                    },
                    enabled = isEditable
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Language")
                FormTextField(
                    value = language,
                    onValueChange = { language = it },
                    placeholder = "Enter language",
                    enabled = isEditable
                )
            }
        }

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Assigned Branch")
        FormDropdown(
            value = assignedBranch.ifEmpty { "Select branch" },
            expanded = branchExpanded && isEditable,
            onExpandChange = { if (isEditable) branchExpanded = it },
            options = listOfNotNull(customerProfile?.branchId?.name?.takeIf { it.isNotBlank() }).distinct(),
            onOptionSelected = { assignedBranch = it },
            enabled = isEditable
        )
    }
}

@Composable
private fun B2bCreditAndTaxCard(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState,
    viewModel: CustomerViewModel,
    isEditable: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current

    var levelExpanded by remember { mutableStateOf(false) }
    var taxTypeExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    var customerLevel by remember(customerProfile) {
        mutableStateOf(customerProfile?.customerLevel.orEmpty())
    }
    var creditLimit by remember(customerProfile) {
        mutableStateOf(
            customerProfile?.let { formatWholeOrDecimal(it.creditLimit) }.orEmpty()
        )
    }
    var creditPeriod by remember(customerProfile) {
        mutableStateOf(
            customerProfile?.creditPeriodDays?.toString().orEmpty()
        )
    }
    var taxIdType by remember(customerProfile) {
        mutableStateOf(customerProfile?.taxIdType.orEmpty())
    }
    var taxNumber by remember(customerProfile) {
        mutableStateOf(customerProfile?.taxId.orEmpty())
    }

    val effectiveStatus = if (!isEditable && !customerProfile?.status.isNullOrBlank()) {
        customerProfile.status
    } else {
        formState.status
    }

    CustomerSectionCard(modifier = modifier) {
        SectionCardHeader(
            icon = Icons.Default.Tune,
            title = "B2B CREDIT & TAX CONFIGURATION"
        )

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Customer Level")
        FormDropdown(
            value = customerLevel.ifEmpty { "Select level" },
            expanded = levelExpanded && isEditable,
            onExpandChange = { if (isEditable) levelExpanded = it },
            options = listOf("Regular", "VIP", "Wholesale", "Corporate"),
            onOptionSelected = { customerLevel = it },
            enabled = isEditable
        )

        Spacer(Modifier.height(tokens.extraPadding))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Credit Limit (${formatCurrency()})")
                FormTextField(
                    value = creditLimit,
                    onValueChange = { creditLimit = it },
                    keyboardType = KeyboardType.Number,
                    placeholder = "0",
                    enabled = isEditable
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Credit Period (Days)")
                FormTextField(
                    value = creditPeriod,
                    onValueChange = { creditPeriod = it },
                    keyboardType = KeyboardType.Number,
                    placeholder = "0",
                    enabled = isEditable
                )
            }
        }

        Spacer(Modifier.height(tokens.extraPadding))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Tax ID Type")
                FormDropdown(
                    value = taxIdType.ifEmpty { "Select type" },
                    expanded = taxTypeExpanded && isEditable,
                    onExpandChange = { if (isEditable) taxTypeExpanded = it },
                    options = listOf("GSTIN", "PAN", "VAT", "None"),
                    onOptionSelected = { taxIdType = it },
                    enabled = isEditable
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Tax / Reg. Number")
                FormTextField(
                    value = taxNumber,
                    onValueChange = { taxNumber = it },
                    placeholder = "Enter tax number",
                    enabled = isEditable
                )
            }
        }

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Account Status")
        FormDropdown(
            value = effectiveStatus.replaceFirstChar { it.uppercase() }.ifEmpty { "Select status" },
            expanded = statusExpanded && isEditable,
            onExpandChange = { if (isEditable) statusExpanded = it },
            options = listOf("Active", "Inactive"),
            onOptionSelected = viewModel::onStatusChange,
            enabled = isEditable
        )
    }
}

@Composable
private fun BillingAddressCard(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState,
    viewModel: CustomerViewModel,
    isEditable: Boolean,
    errorField: String?,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val billing = customerProfile?.billingAddress

    var flatNo by remember(customerProfile) { mutableStateOf(billing?.flatNo.orEmpty()) }
    var countryExpanded by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }
    var selectedCountry by remember(customerProfile) {
        mutableStateOf(billing?.countryName.orEmpty())
    }
    var selectedState by remember(customerProfile) {
        val stateName = billing?.subdivisionName.orEmpty()
        val stateCode = billing?.subdivisionCode.orEmpty()
        val formatted = when {
            stateName.isNotBlank() && stateCode.isNotBlank() -> "$stateName ($stateCode)"
            stateName.isNotBlank() -> stateName
            else -> ""
        }
        mutableStateOf(formatted)
    }
    var shippingMatchesBilling by remember(customerProfile) {
        mutableStateOf(customerProfile?.sameAsBillingAddress ?: true)
    }

    val effectiveStreet = if (!isEditable && billing != null) billing.street.orEmpty() else formState.addressLine
    val effectiveArea = if (!isEditable && billing != null) billing.areaZone.orEmpty() else formState.area
    val effectiveCity = if (!isEditable && billing != null) billing.city.orEmpty() else formState.city
    val effectivePincode = if (!isEditable && billing != null) billing.pincode.orEmpty() else formState.pincode

    CustomerSectionCard(modifier = modifier) {
        SectionCardHeader(
            icon = Icons.Default.LocationOn,
            title = "BILLING ADDRESS"
        )

        Spacer(Modifier.height(tokens.extraPadding))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Flat / Door No")
                FormTextField(
                    value = flatNo,
                    onValueChange = { flatNo = it },
                    placeholder = "Enter flat / door no",
                    enabled = isEditable
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Area / Zone")
                FormTextField(
                    value = effectiveArea,
                    onValueChange = viewModel::onAreaChange,
                    placeholder = "Enter area / zone",
                    enabled = isEditable,
                    isError = errorField == "areaZone"
                )
            }
        }

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Street Address")
        FormTextField(
            value = effectiveStreet,
            onValueChange = viewModel::onAddressLineChange,
            placeholder = "Enter street address",
            enabled = isEditable,
            isError = errorField == "address"
        )

        Spacer(Modifier.height(tokens.extraPadding))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("City", isRequired = true)
                FormTextField(
                    value = effectiveCity,
                    onValueChange = viewModel::onCityChange,
                    placeholder = "Enter city",
                    enabled = isEditable,
                    isError = errorField == "city"
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Pincode")
                FormTextField(
                    value = effectivePincode,
                    onValueChange = viewModel::onPincodeChange,
                    keyboardType = KeyboardType.Number,
                    placeholder = "Enter pincode",
                    enabled = isEditable
                )
            }
        }

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Country / Region")
        FormDropdown(
            value = selectedCountry.ifEmpty { "Select country" },
            expanded = countryExpanded && isEditable,
            onExpandChange = { if (isEditable) countryExpanded = it },
            options = listOf("India", "United Arab Emirates", "United States", "United Kingdom"),
            onOptionSelected = { selectedCountry = it },
            enabled = isEditable
        )

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("State / Province")
        FormDropdown(
            value = selectedState.ifEmpty { "Select state" },
            expanded = stateExpanded && isEditable,
            onExpandChange = { if (isEditable) stateExpanded = it },
            options = listOfNotNull(selectedState.takeIf { it.isNotBlank() }).ifEmpty {
                listOf("Tamil Nadu (TN)", "Karnataka (KA)", "Kerala (KL)", "Maharashtra (MH)", "Delhi (DL)")
            },
            onOptionSelected = { selectedState = it },
            enabled = isEditable
        )

        Spacer(Modifier.height(tokens.extraPadding))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = isEditable) {
                    shippingMatchesBilling = !shippingMatchesBilling
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = shippingMatchesBilling,
                onCheckedChange = { if (isEditable) shippingMatchesBilling = it },
                enabled = isEditable,
                colors = CheckboxDefaults.colors(
                    checkedColor = Primary,
                    uncheckedColor = mutedText,
                    checkmarkColor = whiteBg
                )
            )
            Text(
                text = "Shipping Address matches Billing Address",
                fontSize = tokens.bodySmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun InternalNotesCard(
    customerProfile: CustomerProfileDetailDto?,
    isEditable: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    var publicNotes by remember(customerProfile) {
        mutableStateOf(customerProfile?.customFields?.notes.orEmpty())
    }
    var internalNotes by remember(customerProfile) {
        mutableStateOf(customerProfile?.customFields?.internalNotes.orEmpty())
    }

    CustomerSectionCard(modifier = modifier) {
        SectionCardHeader(
            icon = Icons.Default.Description,
            title = "INTERNAL NOTES & LEDGER REMARKS"
        )

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Customer Public Notes / Terms")
        FormTextArea(
            value = publicNotes,
            onValueChange = { publicNotes = it },
            placeholder = "Enter customer terms or public notes...",
            enabled = isEditable,
            minLines = 3,
            maxLines = 5
        )

        Spacer(Modifier.height(tokens.extraPadding))

        FormLabel("Internal Private Notes (Office Staff Only)")
        FormTextArea(
            value = internalNotes,
            onValueChange = { internalNotes = it },
            placeholder = "Private internal communication, credit ratings, remarks...",
            enabled = isEditable,
            minLines = 3,
            maxLines = 5
        )
    }
}

// =========================================================================
// TAB 2: MEASUREMENTS CONTENT (DYNAMIC FROM API)
// =========================================================================

@Composable
private fun CustomerMeasurementsTabContent(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState,
    measurements: List<CustomerMeasurementRecordDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit
) {
    val tokens = LocalAppTokens.current

    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)) {
        CustomerOverviewHeaderCard(
            customerProfile = customerProfile,
            formState = formState
        )

        Text(
            text = "Customer Measurement Cards",
            fontSize = tokens.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = title_color
        )

        when {
            isLoading && measurements.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = tokens.cardPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CirculerProgressIndicatorReuse()
                }
            }

            errorMessage != null && measurements.isEmpty() -> {
                AppErrorState(
                    title = "Failed to load measurements",
                    message = errorMessage,
                    onRetry = onRetry
                )
            }

            measurements.isEmpty() -> {
                CustomerSectionCard {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = tokens.extraPadding * 1.5f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No measurement records found for this customer.",
                            fontSize = tokens.bodySmall,
                            color = mutedText
                        )
                    }
                }
            }

            else -> {
                measurements.forEach { record ->
                    CustomerMeasurementRecordCard(record = record)
                }
            }
        }
    }
}

@Composable
private fun CustomerMeasurementRecordCard(record: CustomerMeasurementRecordDto) {
    val tokens = LocalAppTokens.current

    val title = record.garmentCategoryId?.displayName
        ?: record.garmentCategoryId?.name
        ?: record.garmentId?.displayName
        ?: record.garmentId?.name
        ?: "Measurement"

    val segmentLabel = record.segmentId?.name.orEmpty()
    val garmentLabel = record.garmentId?.displayName ?: record.garmentId?.name.orEmpty()
    val subtitle = listOf(segmentLabel, garmentLabel)
        .filter { it.isNotBlank() }
        .joinToString(" - ")

    val isActive = record.status.equals("Active", ignoreCase = true)

    CustomerSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontSize = tokens.caption,
                        color = TextSecondary
                    )
                }
            }

            if (record.status.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                StatusBadge(
                    text = record.status,
                    bgColor = if (isActive) greenBg else light_grey,
                    textColor = if (isActive) greentext else TextSecondary
                )
            }
        }

        if (record.measurements.isNotEmpty()) {
            Spacer(Modifier.height(tokens.extraPadding))

            // Adaptive grid for measurement fields (2 columns on phone, 3-4 on tablet)
            record.measurements.chunked(tokens.gridColumns).forEachIndexed { idx, rowMetrics ->
                if (idx > 0) Spacer(Modifier.height(tokens.extraPadding * 0.85f))
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.85f)
                ) {
                    rowMetrics.forEach { metric ->
                        val entry = metric.entries.firstOrNull()
                        val fieldLabel = metric.fieldName.ifBlank {
                            metric.fieldId?.displayName ?: metric.fieldId?.name.orEmpty()
                        }
                        val valueText = entry?.value?.let { formatWholeOrDecimal(it) } ?: "-"
                        val unitText = entry?.subLabel ?: metric.fieldId?.unit.orEmpty()

                        Surface(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                            color = Primary_background,
                            border = BorderStroke(1.dp, grey_border)
                        ) {
                            Column(
                                modifier = Modifier.padding(tokens.extraPadding),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = fieldLabel,
                                    fontSize = tokens.caption,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = valueText,
                                        fontSize = tokens.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Primary
                                    )
                                    if (unitText.isNotBlank()) {
                                        Text(
                                            text = unitText,
                                            fontSize = tokens.caption,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(tokens.gridColumns - rowMetrics.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: ORDERS CONTENT (DYNAMIC FROM API)
// =========================================================================

@Composable
private fun CustomerOrdersTabContent(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState,
    orders: List<CustomerOrderItemDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit
) {
    val tokens = LocalAppTokens.current

    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)) {
        CustomerOverviewHeaderCard(
            customerProfile = customerProfile,
            formState = formState
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Sales Orders History",
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = title_color
            )
            Text(
                text = "Orders placed by this customer",
                fontSize = tokens.caption,
                color = TextSecondary
            )
        }

        when {
            isLoading && orders.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = tokens.cardPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CirculerProgressIndicatorReuse()
                }
            }

            errorMessage != null && orders.isEmpty() -> {
                AppErrorState(
                    title = "Failed to load orders",
                    message = errorMessage,
                    onRetry = onRetry
                )
            }

            orders.isEmpty() -> {
                CustomerSectionCard {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = tokens.extraPadding * 1.5f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No sales orders found for this customer.",
                            fontSize = tokens.bodySmall,
                            color = mutedText
                        )
                    }
                }
            }

            else -> {
                orders.forEach { order ->
                    CustomerOrderHistoryCard(order = order)
                }
            }
        }
    }
}

@Composable
private fun CustomerOrderHistoryCard(order: CustomerOrderItemDto) {
    val tokens = LocalAppTokens.current
    val formattedStatus = order.status.replace("_", " ").ifBlank { "-" }
    val (statusBg, statusFg) = orderStatusStyle(formattedStatus)

    CustomerSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = order.orderCode.ifBlank { "-" },
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Primary
            )

            StatusBadge(
                text = formattedStatus,
                bgColor = statusBg,
                textColor = statusFg
            )

            Icon(
                imageVector = Icons.Default.Visibility,
                contentDescription = "View Order",
                tint = TextSecondary,
                modifier = Modifier.size(tokens.iconSize)
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = tokens.extraPadding),
            color = grey_border
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.85f)
        ) {
            OrderFieldTile(
                label = "ORDER DATE",
                value = formatIsoToDisplaySlash(order.orderDate),
                valueColor = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            OrderFieldTile(
                label = "DUE DATE",
                value = formatIsoToDisplaySlash(order.dueDate),
                valueColor = TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(tokens.extraPadding * 0.85f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.85f)
        ) {
            OrderFieldTile(
                label = "TOTAL",
                value = "${formatCurrency()}${formatIndianNumber(order.grandTotal.toLong())}",
                valueColor = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            OrderFieldTile(
                label = "PAID",
                value = "${formatCurrency()}${formatIndianNumber(order.advanceAmountPaid.toLong())}",
                valueColor = greentext,
                modifier = Modifier.weight(1f)
            )
            OrderFieldTile(
                label = "BALANCE",
                value = "${formatCurrency()}${formatIndianNumber(order.balanceAmount.toLong())}",
                valueColor = if (order.balanceAmount > 0.0) redText else greentext,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OrderFieldTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
        color = Primary_background,
        border = BorderStroke(1.dp, grey_border)
    ) {
        Column(
            modifier = Modifier.padding(tokens.extraPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = tokens.label,
                color = headerGrey,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = tokens.bodySmall,
                color = valueColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================================================================
// SHARED HEADER, SECTION CARD, AND BOTTOM BAR
// =========================================================================

@Composable
private fun CustomerOverviewHeaderCard(
    customerProfile: CustomerProfileDetailDto?,
    formState: CustomerFormState
) {
    val tokens = LocalAppTokens.current
    val displayName = customerProfile?.fullName?.takeIf { it.isNotBlank() }
        ?: formState.name.ifBlank { "-" }
    val initial = displayName.trim().take(1).uppercase().ifBlank { "-" }
    val statusText = customerProfile?.status?.takeIf { it.isNotBlank() } ?: formState.status
    val isActive = statusText.equals("Active", ignoreCase = true)
    val customerLevel = customerProfile?.customerLevel.orEmpty()
    val mobileText = customerProfile?.mobileNumber?.takeIf { it.isNotBlank() } ?: formState.mobile
    val emailText = customerProfile?.email?.takeIf { it.isNotBlank() } ?: formState.email
    val typeText = customerProfile?.customerType?.takeIf { it.isNotBlank() } ?: formState.type

    CustomerSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Box(
                modifier = Modifier
                    .size(tokens.imageDp * 0.9f)
                    .clip(CircleShape)
                    .background(Primary_background)
                    .border(1.dp, sectionBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayName,
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (customerLevel.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Primary_background,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Text(
                                text = customerLevel,
                                fontSize = tokens.label,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (statusText.isNotBlank()) {
                    StatusBadge(
                        text = statusText,
                        bgColor = if (isActive) greenBg else redBg,
                        textColor = if (isActive) greentext else redText
                    )
                }

                if (mobileText.isNotBlank()) {
                    OverviewMetaRow(icon = Icons.Default.Phone, text = mobileText)
                }
                if (emailText.isNotBlank()) {
                    OverviewMetaRow(icon = Icons.Default.Email, text = emailText)
                }
                if (typeText.isNotBlank()) {
                    OverviewMetaRow(
                        icon = Icons.Default.PersonOutline,
                        text = typeText.replaceFirstChar { it.uppercase() }
                    )
                }
            }
        }
    }
}

private fun formatWholeOrDecimal(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

private fun formatIsoToDisplaySlash(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "-"
    return try {
        val datePart = isoDate.take(10)
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(datePart) ?: return datePart
        SimpleDateFormat("dd/MM/yyyy", Locale.US).format(parsed)
    } catch (_: Exception) {
        isoDate.take(10)
    }
}

private fun orderStatusStyle(status: String): Pair<Color, Color> {
    val clean = status.lowercase()
    return when {
        clean.contains("delivered") || clean.contains("completed") -> greenBg to greentext
        clean.contains("cancelled") || clean.contains("rejected") -> redBg to redText
        clean.contains("progress") || clean.contains("production") -> primary_light to Primary
        clean.contains("pending") -> light_grey to TextSecondary
        else -> yellowBg to yellowText
    }
}

@Composable
private fun OverviewMetaRow(icon: ImageVector, text: String) {
    val tokens = LocalAppTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = headerGrey,
            modifier = Modifier.size(tokens.iconSize * 0.8f)
        )
        Text(
            text = text,
            fontSize = tokens.caption,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CustomerSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            content = content
        )
    }
}

@Composable
private fun SectionCardHeader(
    icon: ImageVector,
    title: String
) {
    val tokens = LocalAppTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(tokens.iconSize * 0.9f)
            )
            Text(
                text = title,
                fontSize = tokens.caption,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
        }
        HorizontalDivider(color = grey_border, thickness = 1.dp)
    }
}

@Composable
private fun FeedbackBanner(
    message: String,
    bgColor: Color,
    textColor: Color
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
        color = bgColor
    ) {
        Text(
            text = message,
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding)
        )
    }
}

@Composable
private fun CustomerBottomActionBar(
    isCreateMode: Boolean,
    isEditMode: Boolean,
    isSubmitting: Boolean,
    enabled: Boolean,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val tokens = LocalAppTokens.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = whiteBg,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = grey_border, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding)
            ) {
                if (!isCreateMode && !isEditMode) {
                    Button(
                        onClick = onEditClick,
                        enabled = enabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Edit Customer",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        OutlinedButton(
                            onClick = onCancelClick,
                            enabled = enabled,
                            modifier = Modifier
                                .weight(1f)
                                .height(tokens.buttonHeight),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Text(
                                text = "Cancel",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = onSaveClick,
                            enabled = enabled,
                            modifier = Modifier
                                .weight(1f)
                                .height(tokens.buttonHeight),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = whiteBg,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(tokens.iconSize)
                                )
                            } else {
                                Text(
                                    text = if (isCreateMode) "Create Customer" else "Update Customer",
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = whiteBg
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// RETAINED PUBLIC STEPPER FOR COMPATIBILITY WITH OTHER SCREENS
// =========================================================================

@Composable
fun OrderStatusStepper(
    stepLabels: List<String>,
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stepLabels.forEachIndexed { index, _ ->
                val done = index < currentStep
                val active = index == currentStep

                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (active) {
                        val haloScale by animateFloatAsState(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                            label = "haloScale"
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .graphicsLayer {
                                    scaleX = haloScale
                                    scaleY = haloScale
                                    alpha = haloScale
                                }
                                .background(primary_light, CircleShape)
                        )
                    }

                    val circleColor by animateColorAsState(
                        targetValue = when {
                            done -> darkGreenBg
                            active -> Primary
                            else -> whiteBg
                        },
                        animationSpec = tween(durationMillis = 300),
                        label = "circleColor"
                    )

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            done -> darkGreenBg
                            active -> Primary
                            else -> BorderGray
                        },
                        animationSpec = tween(durationMillis = 300),
                        label = "borderColor"
                    )

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(circleColor, CircleShape)
                            .border(
                                width = if (active || done) 0.dp else 1.5.dp,
                                color = borderColor,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            done -> Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = whiteBg,
                                modifier = Modifier.size(14.dp)
                            )
                            active -> Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(whiteBg, CircleShape)
                            )
                            else -> Text(
                                text = "${index + 1}",
                                color = mutedText,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (index < stepLabels.lastIndex) {
                    val lineColor by animateColorAsState(
                        targetValue = if (index < currentStep) darkGreenBg else BorderGray,
                        animationSpec = tween(durationMillis = 300),
                        label = "lineColor"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(lineColor, RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding),
            verticalAlignment = Alignment.Top
        ) {
            stepLabels.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier.size(width = 36.dp, height = 34.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (index == currentStep) {
                        Text(
                            text = label,
                            fontSize = tokens.caption,
                            lineHeight = tokens.caption * 1.25f,
                            fontWeight = FontWeight.SemiBold,
                            color = Primary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            modifier = Modifier.wrapContentWidth(unbounded = true)
                        )
                    }
                }

                if (index < stepLabels.lastIndex) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}