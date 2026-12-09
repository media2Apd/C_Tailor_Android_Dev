@file:Suppress("unused","unusedVariable")

package com.cuso.tailor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuso.tailor.database.dao.SelectedGarmentDao
import com.cuso.tailor.database.entities.LeadEntity
import com.cuso.tailor.database.entities.SalesStatusEntity
import com.cuso.tailor.database.entities.SalesSummaryEntity
import com.cuso.tailor.database.entities.SelectedGarment
import com.cuso.tailor.model.login_forgotPassword_resetPassword.AddOrgGarmentResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.OrgGarmentCategory
import com.cuso.tailor.model.login_forgotPassword_resetPassword.RemoveOrgGarmentResponse
import com.cuso.tailor.model.sales.BillingPaymentDetailData
import com.cuso.tailor.model.sales.BillingPaymentDetailResponse
import com.cuso.tailor.model.sales.BillingPaymentItemDto
import com.cuso.tailor.model.sales.BillingPaymentListResponse
import com.cuso.tailor.model.sales.CancelOrderRequest
import com.cuso.tailor.model.sales.CancelOrderResponse
import com.cuso.tailor.model.sales.CategoryItem
import com.cuso.tailor.model.sales.ConvertToOrderData
import com.cuso.tailor.model.sales.CustomerAnalyticsData
import com.cuso.tailor.model.sales.CustomerAnalyticsResponse
import com.cuso.tailor.model.sales.CustomerMeasurementRecordDto
import com.cuso.tailor.model.sales.CustomerMeasurementsViewAllResponse
import com.cuso.tailor.model.sales.CustomerOrderItemDto
import com.cuso.tailor.model.sales.CustomerOrdersListResponse
import com.cuso.tailor.model.sales.CustomerProfileDetailDto
import com.cuso.tailor.model.sales.CustomerProfileViewOneResponse
import com.cuso.tailor.model.sales.CustomerSearchResponse
import com.cuso.tailor.model.sales.DashboardChartsData
import com.cuso.tailor.model.sales.DashboardChartsResponse
import com.cuso.tailor.model.sales.ExecutiveAnalyticsData
import com.cuso.tailor.model.sales.ExecutiveAnalyticsResponse
import com.cuso.tailor.model.sales.GarmentCategoryDto
import com.cuso.tailor.model.sales.KpiMetricsData
import com.cuso.tailor.model.sales.KpiMetricsResponse
import com.cuso.tailor.model.sales.LeadData
import com.cuso.tailor.model.sales.LeadTableItem
import com.cuso.tailor.model.sales.OpportunityAnalyticsData
import com.cuso.tailor.model.sales.OpportunityAnalyticsResponse
import com.cuso.tailor.model.sales.OrderItem
import com.cuso.tailor.model.sales.PaymentTermDropdownDto
import com.cuso.tailor.model.sales.PaymentTermsDropdownResponse
import com.cuso.tailor.model.sales.QuotationAnalyticsData
import com.cuso.tailor.model.sales.QuotationAnalyticsResponse
import com.cuso.tailor.model.sales.RecentFollowUpItem
import com.cuso.tailor.model.sales.RecentFollowUpsResponse
import com.cuso.tailor.model.sales.RecentLeadItem
import com.cuso.tailor.model.sales.RecentLeadsResponse
import com.cuso.tailor.model.sales.RecentOpportunitiesResponse
import com.cuso.tailor.model.sales.RecentOpportunityItem
import com.cuso.tailor.model.sales.RecentOrderItem
import com.cuso.tailor.model.sales.RecentOrdersResponse
import com.cuso.tailor.model.sales.RecentQuotationItem
import com.cuso.tailor.model.sales.RecentQuotationsResponse
import com.cuso.tailor.model.sales.RecordOrderPaymentRequest
import com.cuso.tailor.model.sales.RecordOrderPaymentResponse
import com.cuso.tailor.model.sales.StaffDto
import com.cuso.tailor.model.sales.ViewOneLeadData
import com.cuso.tailor.repository.ApiRepository
import com.cuso.tailor.repository.SalesRepository
import com.cuso.tailor.repository.SettingsRepository
import com.cuso.tailor.utils.launchBusy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

// Finance payment terms dropdown endpoint
private const val FINANCE_PAYMENT_TERMS_DROPDOWN_URL = "/api/finance/settings/payment-terms/dropdown"



/**
 * ViewModel managing Sales, Leads pipeline, Customer searches,
 * Production/Garment categories, and Session-based garment configurations.
 */
@HiltViewModel
@Suppress("unused")
class SalesViewModel @Inject constructor(
    private val repository: SalesRepository,
    private val settingsRepository: SettingsRepository,
    private val selectedGarmentDao: SelectedGarmentDao,
    private val apiRepository: ApiRepository
) : ViewModel() {

    // =============================================================
    // 1. Organization Garment Categories State
    // =============================================================

    private val _orgGarmentCategories = MutableStateFlow<List<OrgGarmentCategory>>(emptyList())
    val orgGarmentCategories: StateFlow<List<OrgGarmentCategory>> = _orgGarmentCategories.asStateFlow()

    private val _isLoadingOrgGarments = MutableStateFlow(false)
    val isLoadingOrgGarments: StateFlow<Boolean> = _isLoadingOrgGarments.asStateFlow()

    private val _orgGarmentError = MutableStateFlow<String?>(null)
    val orgGarmentError: StateFlow<String?> = _orgGarmentError.asStateFlow()

    private val _activeOrgCategoryIds = MutableStateFlow<List<String>>(emptyList())
    val activeOrgCategoryIds: StateFlow<List<String>> = _activeOrgCategoryIds.asStateFlow()

    // Add / Remove Category States
    private val _addGarmentState = MutableStateFlow<SaleState<AddOrgGarmentResponse>>(SaleState.Idle)
    val addGarmentState: StateFlow<SaleState<AddOrgGarmentResponse>> = _addGarmentState.asStateFlow()

    private val _isAddingGarment = MutableStateFlow(false)
    val isAddingGarment: StateFlow<Boolean> = _isAddingGarment.asStateFlow()

    private val _removeGarmentState = MutableStateFlow<SaleState<RemoveOrgGarmentResponse>>(SaleState.Idle)
    val removeGarmentState: StateFlow<SaleState<RemoveOrgGarmentResponse>> = _removeGarmentState.asStateFlow()

    private val _isRemovingGarment = MutableStateFlow(false)
    val isRemovingGarment: StateFlow<Boolean> = _isRemovingGarment.asStateFlow()

    private val _garmentCategories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val garmentCategories: StateFlow<List<CategoryItem>> = _garmentCategories.asStateFlow()

    // =============================================================
    // 2. Sales Summary & Status Pipeline
    // =============================================================

    private val _fetchState = MutableStateFlow<SaleState<Unit>>(SaleState.Idle)
    val fetchState: StateFlow<SaleState<Unit>> = _fetchState.asStateFlow()

    val salesStatuses: StateFlow<List<SalesStatusEntity>> =
        repository.getSalesStatuses()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salesSummary: StateFlow<SalesSummaryEntity?> =
        repository.getSalesSummary()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // =============================================================
    // 3. Staff & Assignments State
    // =============================================================

    private val _staffList = MutableStateFlow<List<StaffDto>>(emptyList())
    val staffList: StateFlow<List<StaffDto>> = _staffList.asStateFlow()

    private val _selectedStaffId = MutableStateFlow("")
    val selectedStaffId: StateFlow<String> = _selectedStaffId.asStateFlow()

    private val _isLoadingStaff = MutableStateFlow(false)
    val isLoadingStaff: StateFlow<Boolean> = _isLoadingStaff.asStateFlow()

    private val _staffError = MutableStateFlow<String?>(null)
    val staffError: StateFlow<String?> = _staffError.asStateFlow()

    // =============================================================
    // 4. Lead Details & Selection State
    // =============================================================

    private val _selectedLead = MutableStateFlow<LeadEntity?>(null)
    val selectedLead: StateFlow<LeadEntity?> = _selectedLead.asStateFlow()

    private val _isLoadingLeadDetails = MutableStateFlow(false)
    val isLoadingLeadDetails: StateFlow<Boolean> = _isLoadingLeadDetails.asStateFlow()

    // ── Lead Follow-ups State ──
    private val _leadFollowUps = MutableStateFlow<List<LeadFollowUpItem>>(emptyList())
    val leadFollowUps: StateFlow<List<LeadFollowUpItem>> = _leadFollowUps.asStateFlow()

    private val _isLoadingFollowUps = MutableStateFlow(false)
    val isLoadingFollowUps: StateFlow<Boolean> = _isLoadingFollowUps.asStateFlow()

    fun fetchLeadFollowUps(leadId: String) {
        if (leadId.isBlank()) return
        viewModelScope.launch {
            _isLoadingFollowUps.value = true
            apiRepository.request<LeadFollowUpsResponse> {
                get("/api/sales/leads/follow-up/lead-by/$leadId")
            }.fold(
                onSuccess = { response ->
                    _leadFollowUps.value = response.data
                },
                onFailure = {
                    _leadFollowUps.value = emptyList()
                }
            )
            _isLoadingFollowUps.value = false
        }
    }
    // ── Create Follow-up State & Function ──
    private val _createFollowUpState = MutableStateFlow<SaleState<String>>(SaleState.Idle)
    val createFollowUpState: StateFlow<SaleState<String>> = _createFollowUpState.asStateFlow()

    fun createLeadFollowUp(
        request: CreateLeadFollowUpRequest,
        onSuccess: () -> Unit = {}
    ) {
        launchBusy {
            _createFollowUpState.value = SaleState.Loading
            apiRepository.request<CreateLeadFollowUpResponse> {
                post("/api/sales/leads/follow-up/create", request)
            }.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _createFollowUpState.value = SaleState.Success(response.message ?: "Lead follow-up created successfully")
                        fetchLeadFollowUps(request.leadId)
                        onSuccess()
                    } else {
                        _createFollowUpState.value = SaleState.Error(response.message ?: "Failed to create follow-up")
                    }
                },
                onFailure = { error ->
                    _createFollowUpState.value = SaleState.Error(error.message ?: "Network error creating follow-up")
                }
            )
        }
    }

    fun resetCreateFollowUpState() {
        _createFollowUpState.value = SaleState.Idle
    }
    private val _leadDetailsError = MutableStateFlow<String?>(null)
    val leadDetailsError: StateFlow<String?> = _leadDetailsError.asStateFlow()

    private var isFetchingLeadDetails = false

    val leads: StateFlow<List<LeadEntity>> =
        repository.getLeads()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Lead CRUD Action States
    private val _leadState = MutableStateFlow<SaleState<LeadData>>(SaleState.Idle)
    val leadState: StateFlow<SaleState<LeadData>> = _leadState.asStateFlow()

    private val _updateState = MutableStateFlow<SaleState<Unit>>(SaleState.Idle)
    val updateState: StateFlow<SaleState<Unit>> = _updateState.asStateFlow()

    private val _deleteState = MutableStateFlow<SaleState<Unit>>(SaleState.Idle)
    val deleteState: StateFlow<SaleState<Unit>> = _deleteState.asStateFlow()

    // =============================================================
    // 5. Table Leads & Pagination State
    // =============================================================

    private val _tableLeads = MutableStateFlow<List<LeadTableItem>>(emptyList())
    val tableLeads: StateFlow<List<LeadTableItem>> = _tableLeads.asStateFlow()

    private val _isLoadingTableLeads = MutableStateFlow(false)
    val isLoadingTableLeads: StateFlow<Boolean> = _isLoadingTableLeads.asStateFlow()

    private val _tableError = MutableStateFlow<String?>(null)
    val tableError: StateFlow<String?> = _tableError.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _pageSize = MutableStateFlow(10)
    val pageSize: StateFlow<Int> = _pageSize.asStateFlow()

    private val _totalLeads = MutableStateFlow(0)
    val totalLeads: StateFlow<Int> = _totalLeads.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private val _canLoadMore = MutableStateFlow(true)
    val canLoadMore: StateFlow<Boolean> = _canLoadMore.asStateFlow()

    // =============================================================
    // 6. Dropdown Options State
    // =============================================================

    private val _leadSources = MutableStateFlow<List<String>>(emptyList())
    val leadSources: StateFlow<List<String>> = _leadSources.asStateFlow()

    private val _isLoadingSources = MutableStateFlow(false)
    val isLoadingSources: StateFlow<Boolean> = _isLoadingSources.asStateFlow()

    private val _genderOptions = MutableStateFlow<List<String>>(emptyList())
    val genderOptions: StateFlow<List<String>> = _genderOptions.asStateFlow()

    private val _preferredContactOptions = MutableStateFlow<List<String>>(emptyList())
    val preferredContactOptions: StateFlow<List<String>> = _preferredContactOptions.asStateFlow()

    private val _enquiryTypeOptions = MutableStateFlow<List<String>>(emptyList())
    val enquiryTypeOptions: StateFlow<List<String>> = _enquiryTypeOptions.asStateFlow()

    private val _priorityOptions = MutableStateFlow<List<String>>(emptyList())
    val priorityOptions: StateFlow<List<String>> = _priorityOptions.asStateFlow()

    // =============================================================
    // 7. Session-based Garment Drafts (Room DB)
    // =============================================================

    private val _selectedGarments = MutableStateFlow<List<SelectedGarment>>(emptyList())
    val selectedGarments: StateFlow<List<SelectedGarment>> = _selectedGarments.asStateFlow()

    private var currentGarmentSessionId = "draft_order"

    fun initGarmentSession(userId: String) {
        currentGarmentSessionId = "draft_order_$userId"
    }

    // =============================================================
    // 8. Customer Search & Order Conversion State
    // =============================================================

    private val _customerSearchResult = MutableStateFlow<CustomerSearchResponse?>(null)
    val customerSearchResult: StateFlow<CustomerSearchResponse?> = _customerSearchResult.asStateFlow()

    private val _isSearchingCustomer = MutableStateFlow(false)
    val isSearchingCustomer: StateFlow<Boolean> = _isSearchingCustomer.asStateFlow()

    private var searchJob: Job? = null

    private val _updateOrderState = MutableStateFlow<SaleState<OrderItem>>(SaleState.Idle)
    val updateOrderState: StateFlow<SaleState<OrderItem>> = _updateOrderState.asStateFlow()

    private val _convertOrderState = MutableStateFlow<ConvertOrderState>(ConvertOrderState.Idle)
    val convertOrderState: StateFlow<ConvertOrderState> = _convertOrderState.asStateFlow()

    // =============================================================
    // Customer Search Implementation
    // =============================================================

    /**
     * Debounces and searches for customer details using their phone number.
     */
    fun searchCustomerByMobile(mobile: String, countryCode: String) {
        searchJob?.cancel()
        if (mobile.length < 4) {
            _customerSearchResult.value = null
            _isSearchingCustomer.value = false
            return
        }

        searchJob = viewModelScope.launch {
            delay(400.milliseconds)
            _isSearchingCustomer.value = true

            val callStart = System.currentTimeMillis()
            val fullNumber = countryCode.replace("+", "").plus(mobile.trim())


            val result = repository.searchCustomerByMobile(fullNumber)
            result
                .onSuccess {
                    _customerSearchResult.value = it
                }
                .onFailure {
                    _customerSearchResult.value = null
                }

            // Ensures spinner is visible for smooth UI transition
            val elapsed = System.currentTimeMillis() - callStart
            if (elapsed < 400) delay(400 - elapsed)

            _isSearchingCustomer.value = false
        }
    }

    fun clearCustomerSearch() {
        searchJob?.cancel()
        _customerSearchResult.value = null
        _isSearchingCustomer.value = false
    }

    // =============================================================
    // Staff Functions
    // =============================================================

    /**
     * Fetches staff list from HR endpoint and auto-selects the first staff if empty.
     */
    fun fetchStaff() {
        viewModelScope.launch {
            _isLoadingStaff.value = true
            _staffError.value = null
            repository.getStaff()
                .onSuccess { staff ->
                    _staffList.value = staff
                    if (staff.isNotEmpty()) _selectedStaffId.value = staff.first().id
                }
                .onFailure { _staffError.value = it.message }
            _isLoadingStaff.value = false
        }
    }

    fun selectStaff(staffId: String) {
        _selectedStaffId.value = staffId
    }

    fun getSelectedStaffId(): String = _selectedStaffId.value

    // =============================================================
    // Sales Data & Dropdown Options
    // =============================================================

    /**
     * Refreshes summary data, sales status counts, and dropdown options.
     */
    fun fetchSalesData() {
        viewModelScope.launch {
            _fetchState.value = SaleState.Loading
            try {
                repository.fetchAndSaveSalesStatuses()
                repository.fetchAndSaveSummary()
                fetchDropdownOptions()
                _fetchState.value = SaleState.Success(Unit)
            } catch (e: Exception) {
                _fetchState.value = SaleState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun fetchDropdownOptions() {
        viewModelScope.launch {
            _isLoadingSources.value = true
            try {
            } catch (e: Exception) {
            } finally {
                _isLoadingSources.value = false
            }
        }
    }

    // =============================================================
    // Pagination Controls
    // =============================================================

    fun setPageSize(size: Int) {
        _pageSize.value = size
        _currentPage.value = 1
        fetchTableLeads()
    }

    fun goToPage(page: Int) {
        _currentPage.value = page
        fetchTableLeads()
    }

    fun onPageChange(newPage: Int) {
        _currentPage.value = newPage
        fetchTableLeads()
    }

    fun onItemsPerPageChange(newSize: Int) {
        _pageSize.value = newSize
        _currentPage.value = 1
        fetchTableLeads()
    }

    /**
     * Fetches lead list with support for first-page reset or infinite scroll appending.
     */
    fun fetchTableLeads(reset: Boolean = true) {
        if (_isLoadingTableLeads.value || _isLoadingMore.value) return

        viewModelScope.launch {
            if (reset) {
                _currentPage.value = 1
                _canLoadMore.value = true
                _isLoadingTableLeads.value = true
            } else {
                if (!_canLoadMore.value) return@launch
                _isLoadingMore.value = true
            }
            _tableError.value = null

            try {
                repository.fetchTableData(page = _currentPage.value, limit = _pageSize.value)
                    .onSuccess {
                        _tableLeads.value = if (reset) it.leads else _tableLeads.value + it.leads
                        _totalLeads.value = it.total

                        val loadedCount = _tableLeads.value.size
                        _canLoadMore.value = loadedCount < it.total && it.leads.isNotEmpty()

                        if (_canLoadMore.value) _currentPage.value += 1
                    }
                    .onFailure { _tableError.value = it.message }
            } catch (e: Exception) {
                _tableError.value = e.message
            } finally {
                _isLoadingTableLeads.value = false
                _isLoadingMore.value = false
            }
        }
    }

    fun loadMoreLeads() {
        fetchTableLeads(reset = false)
    }

    // =============================================================
    // Lead Details & Conversion Operations
    // =============================================================

    fun selectLead(lead: LeadEntity) {
        _selectedLead.value = lead
    }

    fun clearSelectedLead() {
        _selectedLead.value = null
    }

    /**
     * Loads complete details for a single lead.
     */
    fun fetchLeadDetails(leadId: String, onComplete: (Boolean) -> Unit = {}) {
        if (isFetchingLeadDetails) return
        viewModelScope.launch {
            isFetchingLeadDetails = true
            _isLoadingLeadDetails.value = true
            _leadDetailsError.value = null
            try {
                repository.fetchFullLeadDetails(leadId)
                    .onSuccess {
                        _selectedLead.value = convertToLeadEntity(it)
                        onComplete(true)
                    }
                    .onFailure {
                        _leadDetailsError.value = it.message
                        onComplete(false)
                    }
            } catch (e: Exception) {
                _leadDetailsError.value = e.message
                onComplete(false)
            } finally {
                _isLoadingLeadDetails.value = false
                isFetchingLeadDetails = false
            }
        }
    }

    /**
     * Converts a Remote ViewOneLeadData DTO into a local Room LeadEntity.
     */
    private fun convertToLeadEntity(data: ViewOneLeadData): LeadEntity {
        val internalNotes = data.internalNotesText
            ?: data.notesList?.find { it.type == "internal" }?.message
            ?: ""

        val customerNotes = data.customerNotesText
            ?: data.notesList?.find { it.type == "customer" }?.message
            ?: ""

        return LeadEntity(
            id = data._id,
            customerType = data.customerType,
            status = data.effectiveStatus,
            createdAt = data.createdAt,
            fullName = data.effectiveName,
            phone = data.effectivePhone,
            email = data.effectiveEmail,
            gender = data.gender.orEmpty(),
            dob = data.dateOfBirth.orEmpty(),
            address = data.streetAddress,
            area = data.areaName,
            city = data.cityName,
            preferredContactMethod = data.preferredContactMethod.orEmpty(),
            enquiryType = data.enquiryType.orEmpty(),
            estimatedQuantity = data.totalQuantity,
            budgetMin = data.minBudgetVal,
            budgetMax = data.maxBudgetVal,
            occasion = data.occasion.orEmpty(),
            garments = data.effectiveGarmentIds,
            enquiryDate = data.enquiryDate,
            requiredDate = data.requiredDate.orEmpty(),
            source = data.effectiveSource,
            leadOwner = data.leadOwner?._id.orEmpty(),
            appointmentRequired = data.isAppointmentRequired ?: false,
            appointmentDate = data.appointmentDate.orEmpty(),
            appointmentTime = data.appointmentTime.orEmpty(),
            assignedStaff = data.assignedStaffId?._id.orEmpty(),
            priority = data.priorityLevel.orEmpty(),
            followUpDate = data.followUpDate.orEmpty(),
            internalNotes = internalNotes,
            customerNotes = customerNotes
        )
    }

    /**
     * Refreshes lead details silently in the background without modifying UI loading spinners.
     */
    fun silentRefreshLead(leadId: String) {
        viewModelScope.launch {
            try {
                repository.fetchFullLeadDetails(leadId)
                    .onSuccess { _selectedLead.value = convertToLeadEntity(it) }
                    .onFailure {  }
            } catch (e: Exception) {
            }
        }
    }

    /**
     * Converts a qualified lead directly into an active Order.
     */
    fun convertLeadToOrder(leadId: String) {
        launchBusy {
            _convertOrderState.value = ConvertOrderState.Loading
            val result = repository.convertLeadToOrder(leadId)
            result.fold(
                onSuccess = { data ->
                    _convertOrderState.value = ConvertOrderState.Success(data)
                    fetchLeadDetails(leadId) { success ->
                    }
                },
                onFailure = { e ->
                    _convertOrderState.value = ConvertOrderState.Error(e.message ?: "Something went wrong")
                }
            )
        }
    }

    // =============================================================
    // Lead CRUD Operations
    // =============================================================

    fun createLead(
        fields: Map<String, String>,
        attachmentParts: List<MultipartBody.Part> = emptyList()
    ) {
        launchBusy {
            _leadState.value = SaleState.Loading
            repository.createLead(fields, attachmentParts).fold(
                onSuccess = { response ->
                    _leadState.value = if (response.success && response.data != null)
                        SaleState.Success(response.data)
                    else SaleState.Error("Failed to create lead")
                },
                onFailure = { _leadState.value = SaleState.Error(it.message ?: "Unknown error") }
            )
        }
    }

    fun updateLeadById(
        leadId: String,
        fields: Map<String, String>,
        attachmentParts: List<MultipartBody.Part> = emptyList()
    ) {
        launchBusy {
            _updateState.value = SaleState.Loading
            try {
                val response = repository.updateLead(leadId, fields, attachmentParts)
                if (response.isSuccessful && response.body()?.success == true) {
                    _updateState.value = SaleState.Success(Unit)
                    fetchTableLeads()
                } else {
                    val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                        ?: "Update failed [${response.code()}]"
                    _updateState.value = SaleState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _updateState.value = SaleState.Error("Exception: ${e.message}")
            }
        }
    }

    private val _convertLeadState = MutableStateFlow<OpportunityActionState>(OpportunityActionState.Idle)
    val convertLeadState: StateFlow<OpportunityActionState> = _convertLeadState.asStateFlow()

//    fun convertLeadToOpportunity(request: ConvertLeadToOpportunityRequest) {
//        viewModelScope.launch {
//            _convertLeadState.value = OpportunityActionState.Loading
//            repository.convertLeadToOpportunity(request).fold(
//                onSuccess = { response ->
//                    _convertLeadState.value = OpportunityActionState.Success(response.message)
//                },
//                onFailure = { error ->
//                    _convertLeadState.value = OpportunityActionState.Error(
//                        error.localizedMessage ?: "Failed to convert lead"
//                    )
//                }
//            )
//        }
//    }

    fun resetConvertLeadState() {
        _convertLeadState.value = OpportunityActionState.Idle
    }

    fun deleteLead(id: String) {
        launchBusy {
            _deleteState.value = SaleState.Loading
            try {
                repository.deleteLead(id)
                    .onSuccess {
                        _deleteState.value = SaleState.Success(Unit)
                        fetchTableLeads()
                    }
                    .onFailure { _deleteState.value = SaleState.Error(it.message ?: "Delete failed") }
            } catch (e: Exception) {
                _deleteState.value = SaleState.Error(e.message ?: "Delete failed")
            }
        }
    }

    // =============================================================
    // Organization Garment Categories Operations
    // =============================================================

    fun fetchOrgGarmentCategories() {
        viewModelScope.launch {
            _isLoadingOrgGarments.value = true
            _orgGarmentError.value = null
            repository.fetchOrgGarmentCategories()
                .onSuccess { _orgGarmentCategories.value = it }
                .onFailure {
                    _orgGarmentError.value = it.message
                }
            _isLoadingOrgGarments.value = false
        }
    }

    fun fetchActiveOrgGarments() {
        viewModelScope.launch {
            repository.fetchActiveOrgGarmentIds()
                .onSuccess { _activeOrgCategoryIds.value = it }
                .onFailure {  }
        }
    }

    fun addOrgGarmentCategory(categoryId: String) {
        launchBusy {
            try {
                _isAddingGarment.value = true
                _addGarmentState.value = SaleState.Loading
                repository.addOrgGarmentCategory(categoryId)
                    .onSuccess { _addGarmentState.value = SaleState.Success(it) }
                    .onFailure { _addGarmentState.value = SaleState.Error(it.message ?: "Failed") }
            } catch (e: Exception) {
                _addGarmentState.value = SaleState.Error("Network error: ${e.message}")
            } finally {
                _isAddingGarment.value = false
            }
        }
    }

    fun removeOrgGarmentCategory(categoryId: String) {
        launchBusy {
            try {
                _removeGarmentState.value = SaleState.Loading
                _isRemovingGarment.value = true
                repository.removeOrgGarmentCategory(categoryId)
                    .onSuccess { response ->
                        if (response.success) _removeGarmentState.value = SaleState.Success(response)
                        else _removeGarmentState.value = SaleState.Error("Failed to remove")
                    }
                    .onFailure { _removeGarmentState.value = SaleState.Error(it.message ?: "Failed") }
            } catch (e: Exception) {
                _removeGarmentState.value = SaleState.Error("Network error: ${e.message}")
            } finally {
                _isRemovingGarment.value = false
            }
        }
    }

    fun resetAddGarmentState() {
        _addGarmentState.value = SaleState.Idle
        _isAddingGarment.value = false
    }

    fun resetRemoveGarmentState() {
        _removeGarmentState.value = SaleState.Idle
        _isRemovingGarment.value = false
    }

    fun fetchGarmentCategories() {
        viewModelScope.launch {
            repository.fetchGarmentCategories()
                .onSuccess { _garmentCategories.value = it }
                .onFailure { }
        }
    }

    private val _garmentCategoriesByGarment = MutableStateFlow<List<GarmentCategoryDto>>(emptyList())
    val garmentCategoriesByGarment: StateFlow<List<GarmentCategoryDto>> = _garmentCategoriesByGarment.asStateFlow()

    private val _isLoadingGarmentCategoriesByGarment = MutableStateFlow(false)
    val isLoadingGarmentCategoriesByGarment: StateFlow<Boolean> = _isLoadingGarmentCategoriesByGarment.asStateFlow()

    /**
     * Fetches garment categories filtered by a specific garment template ID.
     */
    fun fetchGarmentCategoriesByGarmentId(
        garmentId: String,
        onResult: (List<GarmentCategoryDto>) -> Unit = {}
    ) {
        if (garmentId.isBlank()) {
            _garmentCategoriesByGarment.value = emptyList()
            _isLoadingGarmentCategoriesByGarment.value = false
            onResult(emptyList())
            return
        }
        viewModelScope.launch {
            _isLoadingGarmentCategoriesByGarment.value = true
            settingsRepository.getGarmentCategoriesByGarmentId(garmentId)
                .onSuccess { categories ->
                    _garmentCategoriesByGarment.value = categories
                    _isLoadingGarmentCategoriesByGarment.value = false
                    onResult(categories)
                }
                .onFailure {
                    _garmentCategoriesByGarment.value = emptyList()
                    _isLoadingGarmentCategoriesByGarment.value = false
                    onResult(emptyList())
                }
        }
    }

    // =============================================================
    // Selected Garments Session Operations (Room DB)
    // =============================================================

    fun loadSelectedGarments() {
        viewModelScope.launch {
            selectedGarmentDao.getGarmentsForSession(currentGarmentSessionId)
                .collect { _selectedGarments.value = it }
        }
    }

    fun addOrUpdateGarment(garment: SelectedGarment) {
        launchBusy {
            try {
                selectedGarmentDao.insertGarment(garment.copy(orderSessionId = currentGarmentSessionId))
            } catch (e: Exception) {
            }
        }
    }

    fun deleteSelectedGarment(garmentId: String) {
        launchBusy {
            try {
                selectedGarmentDao.deleteGarmentById(garmentId)
            } catch (e: Exception) {
            }
        }
    }

    fun clearAllSelectedGarments() {
        launchBusy {
            try {
                selectedGarmentDao.clearSession(currentGarmentSessionId)
            } catch (e: Exception) {
            }
        }
    }

    // =============================================================
    // Payment & Billing
    // =============================================================
    // =============================================================
    // BILLING & PAYMENTS STATES (ApiRepository Pattern)
    // =============================================================
    private val _billingPaymentsList = MutableStateFlow<List<BillingPaymentItemDto>>(emptyList())
    val billingPaymentsList: StateFlow<List<BillingPaymentItemDto>> = _billingPaymentsList.asStateFlow()

    private val _isLoadingBillingPayments = MutableStateFlow(false)
    val isLoadingBillingPayments: StateFlow<Boolean> = _isLoadingBillingPayments.asStateFlow()

    private val _isLoadingMoreBillingPayments = MutableStateFlow(false)
    val isLoadingMoreBillingPayments: StateFlow<Boolean> = _isLoadingMoreBillingPayments.asStateFlow()

    private val _canLoadMoreBillingPayments = MutableStateFlow(true)
    val canLoadMoreBillingPayments: StateFlow<Boolean> = _canLoadMoreBillingPayments.asStateFlow()

    private val _currentBillingPage = MutableStateFlow(1)
    val currentBillingPage: StateFlow<Int> = _currentBillingPage.asStateFlow()

    private val _billingPaymentsError = MutableStateFlow<String?>(null)
    val billingPaymentsError: StateFlow<String?> = _billingPaymentsError.asStateFlow()

    private var activeBillingSearch: String? = null
    private var billingSearchJob: Job? = null

    // ── View One State ──
    private val _selectedBillingDetail = MutableStateFlow<BillingPaymentDetailData?>(null)
    val selectedBillingDetail: StateFlow<BillingPaymentDetailData?> = _selectedBillingDetail.asStateFlow()

    private val _isLoadingBillingDetail = MutableStateFlow(false)
    val isLoadingBillingDetail: StateFlow<Boolean> = _isLoadingBillingDetail.asStateFlow()

    private val _billingDetailError = MutableStateFlow<String?>(null)
    val billingDetailError: StateFlow<String?> = _billingDetailError.asStateFlow()

    // ── Record Payment State ──
    private val _isRecordingPayment = MutableStateFlow(false)
    val isRecordingPayment: StateFlow<Boolean> = _isRecordingPayment.asStateFlow()

    private val _recordPaymentSuccess = MutableStateFlow<String?>(null)
    val recordPaymentSuccess: StateFlow<String?> = _recordPaymentSuccess.asStateFlow()

    private val _recordPaymentError = MutableStateFlow<String?>(null)
    val recordPaymentError: StateFlow<String?> = _recordPaymentError.asStateFlow()

    // ─────────────────────────────────────────────────────────────
    // Fetch Billing Payments (View-All with Pagination)
    // ─────────────────────────────────────────────────────────────
    fun fetchBillingPayments(page: Int = 1, limit: Int = 10, search: String? = null) {
        viewModelScope.launch {
            _isLoadingBillingPayments.value = true
            _billingPaymentsError.value = null
            _currentBillingPage.value = page
            _canLoadMoreBillingPayments.value = true
            activeBillingSearch = search

            apiRepository.request<BillingPaymentListResponse> {
                get(
                    "/api/sales/orders/billing/list",
                    apiRepository.query("page" to page, "limit" to limit, "search" to search)
                )
            }.fold(
                onSuccess = { response ->
                    _billingPaymentsList.value = response.data
                    val totalPages = response.pagination?.totalPages ?: 1
                    _canLoadMoreBillingPayments.value = page < totalPages && response.data.isNotEmpty()
                },
                onFailure = { error ->
                    _billingPaymentsError.value = error.message ?: "Failed to fetch payments"
                }
            )

            _isLoadingBillingPayments.value = false
        }
    }

    fun loadMoreBillingPayments(limit: Int = 10) {
        if (_isLoadingMoreBillingPayments.value || _isLoadingBillingPayments.value || !_canLoadMoreBillingPayments.value) return

        viewModelScope.launch {
            _isLoadingMoreBillingPayments.value = true
            val nextPage = _currentBillingPage.value + 1

            apiRepository.request<BillingPaymentListResponse> {
                get(
                    "/api/sales/orders/billing/list",
                    apiRepository.query("page" to nextPage, "limit" to limit, "search" to activeBillingSearch)
                )
            }.fold(
                onSuccess = { response ->
                    val newItems = response.data
                    if (newItems.isNotEmpty()) {
                        _billingPaymentsList.update { (it + newItems).distinctBy { item -> item.id } }
                        _currentBillingPage.value = nextPage
                        val totalPages = response.pagination?.totalPages ?: nextPage
                        _canLoadMoreBillingPayments.value = nextPage < totalPages
                    } else {
                        _canLoadMoreBillingPayments.value = false
                    }
                },
                onFailure = {
                    _canLoadMoreBillingPayments.value = false
                }
            )

            _isLoadingMoreBillingPayments.value = false
        }
    }

    fun onBillingSearchQueryChanged(newQuery: String) {
        billingSearchJob?.cancel()
        billingSearchJob = viewModelScope.launch {
            delay(400)
            fetchBillingPayments(page = 1, search = newQuery.takeIf { it.isNotBlank() })
        }
    }
    // ─────────────────────────────────────────────────────────────
    // Cancel Order
    // ─────────────────────────────────────────────────────────────

    // ───────── Cancel Order ─────────
    private val _isCancellingOrder = MutableStateFlow(false)
    val isCancellingOrder: StateFlow<Boolean> = _isCancellingOrder.asStateFlow()

    private val _cancelOrderSuccess = MutableStateFlow<String?>(null)
    val cancelOrderSuccess: StateFlow<String?> = _cancelOrderSuccess.asStateFlow()

    private val _cancelOrderError = MutableStateFlow<String?>(null)
    val cancelOrderError: StateFlow<String?> = _cancelOrderError.asStateFlow()

    fun cancelOrder(
        orderId: String,
        reason: String,
        onSuccess: () -> Unit = {}
    ) {
        if (orderId.isBlank()) return
        if (reason.isBlank()) {
            _cancelOrderError.value = "Cancellation reason is required"
            return
        }

        viewModelScope.launch {
            _isCancellingOrder.value = true
            _cancelOrderError.value = null
            _cancelOrderSuccess.value = null

            val request = CancelOrderRequest(cancellationReason = reason.trim(), status = "Cancelled")

            apiRepository.request<CancelOrderResponse> {
                patch("/api/sales/orders/change-status/$orderId", request)
            }.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _cancelOrderSuccess.value = response.message ?: "Order cancelled successfully"
                        onSuccess()
                    } else {
                        _cancelOrderError.value = response.message ?: "Failed to cancel order"
                    }
                },
                onFailure = { error ->
                    _cancelOrderError.value = error.message ?: "Failed to cancel order"
                }
            )

            _isCancellingOrder.value = false
        }
    }

    fun clearCancelOrderAlerts() {
        _cancelOrderSuccess.value = null
        _cancelOrderError.value = null
    }

    // ─────────────────────────────────────────────────────────────
    // Fetch Billing Detail (View-One)
    // ─────────────────────────────────────────────────────────────
    fun fetchBillingPaymentDetail(orderId: String) {
        if (orderId.isBlank()) return
        viewModelScope.launch {
            _isLoadingBillingDetail.value = true
            _billingDetailError.value = null

            apiRepository.request<BillingPaymentDetailResponse> {
                get("/api/sales/orders/billing/view/$orderId")
            }.fold(
                onSuccess = { response ->
                    _selectedBillingDetail.value = response.data
                },
                onFailure = { error ->
                    _billingDetailError.value = error.message ?: "Failed to fetch payment details"
                }
            )

            _isLoadingBillingDetail.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Record Payment (POST)
    // ─────────────────────────────────────────────────────────────
    fun recordOrderPayment(
        orderId: String,
        request: RecordOrderPaymentRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (orderId.isBlank()) return

        viewModelScope.launch {
            _isRecordingPayment.value = true
            _recordPaymentError.value = null
            _recordPaymentSuccess.value = null

            apiRepository.request<RecordOrderPaymentResponse> {
                post("/api/sales/orders/billing/record-payment/$orderId", request)
            }.fold(
                onSuccess = { response ->
                    _recordPaymentSuccess.value = response.message ?: "Payment recorded successfully"
                    fetchBillingPaymentDetail(orderId)
                    fetchBillingPayments(page = 1)
                    onSuccess()
                },
                onFailure = { error ->
                    _recordPaymentError.value = error.message ?: "Failed to record payment"
                }
            )

            _isRecordingPayment.value = false
        }
    }


    fun clearBillingAlerts() {
        _billingPaymentsError.value = null
        _recordPaymentSuccess.value = null
        _recordPaymentError.value = null
    }

    // =============================================================
    // SALES DASHBOARD API STATES
    // =============================================================
    private val _kpiMetrics = MutableStateFlow<KpiMetricsData?>(null)
    val kpiMetrics: StateFlow<KpiMetricsData?> = _kpiMetrics.asStateFlow()

    private val _chartsData = MutableStateFlow<DashboardChartsData?>(null)
    val chartsData: StateFlow<DashboardChartsData?> = _chartsData.asStateFlow()

    private val _executiveAnalytics = MutableStateFlow<ExecutiveAnalyticsData?>(null)
    val executiveAnalytics: StateFlow<ExecutiveAnalyticsData?> = _executiveAnalytics.asStateFlow()

    private val _opportunityAnalytics = MutableStateFlow<OpportunityAnalyticsData?>(null)
    val opportunityAnalytics: StateFlow<OpportunityAnalyticsData?> = _opportunityAnalytics.asStateFlow()

    private val _quotationAnalytics = MutableStateFlow<QuotationAnalyticsData?>(null)
    val quotationAnalytics: StateFlow<QuotationAnalyticsData?> = _quotationAnalytics.asStateFlow()

    private val _customerAnalytics = MutableStateFlow<CustomerAnalyticsData?>(null)
    val customerAnalytics: StateFlow<CustomerAnalyticsData?> = _customerAnalytics.asStateFlow()

    private val _recentOrders = MutableStateFlow<List<RecentOrderItem>>(emptyList())
    val recentOrders: StateFlow<List<RecentOrderItem>> = _recentOrders.asStateFlow()

    private val _recentQuotations = MutableStateFlow<List<RecentQuotationItem>>(emptyList())
    val recentQuotations: StateFlow<List<RecentQuotationItem>> = _recentQuotations.asStateFlow()

    private val _recentOpportunities = MutableStateFlow<List<RecentOpportunityItem>>(emptyList())
    val recentOpportunities: StateFlow<List<RecentOpportunityItem>> = _recentOpportunities.asStateFlow()

    private val _recentLeads = MutableStateFlow<List<RecentLeadItem>>(emptyList())
    val recentLeads: StateFlow<List<RecentLeadItem>> = _recentLeads.asStateFlow()

    private val _recentFollowUps = MutableStateFlow<List<RecentFollowUpItem>>(emptyList())
    val recentFollowUps: StateFlow<List<RecentFollowUpItem>> = _recentFollowUps.asStateFlow()

    private val _isLoadingDashboard = MutableStateFlow(false)
    val isLoadingDashboard: StateFlow<Boolean> = _isLoadingDashboard.asStateFlow()

    // Function to fetch all sales dashboard APIs together
    fun fetchSalesDashboardData(month: Int = 10, year: Int = 2026, period: String = "this_month") {
        viewModelScope.launch {
            _isLoadingDashboard.value = true

            // 1. KPI Metrics
            apiRepository.request<KpiMetricsResponse> {
                get("/api/sales/orders/dashboard/kpi-metrics", apiRepository.query("period" to period))
            }.onSuccess { _kpiMetrics.value = it.data }

            // 2. Charts
            apiRepository.request<DashboardChartsResponse> {
                get("/api/sales/orders/dashboard/charts", apiRepository.query("month" to month, "year" to year))
            }.onSuccess { _chartsData.value = it.data }

            // 3. Executive Analytics
            apiRepository.request<ExecutiveAnalyticsResponse> {
                get("/api/sales/orders/dashboard/executive-analytics")
            }.onSuccess { _executiveAnalytics.value = it.data }

            // 4. Opportunity Analytics
            apiRepository.request<OpportunityAnalyticsResponse> {
                get("/api/sales/opportunities/dashboard/analytics")
            }.onSuccess { _opportunityAnalytics.value = it.data }

            // 5. Quotation Analytics
            apiRepository.request<QuotationAnalyticsResponse> {
                get("/api/sales/quotations/dashboard/analytics", apiRepository.query("month" to month, "year" to year))
            }.onSuccess { _quotationAnalytics.value = it.data }

            // 6. Customer Analytics
            apiRepository.request<CustomerAnalyticsResponse> {
                get("/api/sales/customers/dashboard/analytics")
            }.onSuccess { _customerAnalytics.value = it.data }

            // 7. Recent Sales Orders
            apiRepository.request<RecentOrdersResponse> {
                get("/api/sales/orders/dashboard/recent", apiRepository.query("limit" to 5))
            }.onSuccess { _recentOrders.value = it.data }

            // 8. Recent Quotations
            apiRepository.request<RecentQuotationsResponse> {
                get("/api/sales/quotations/dashboard/recent", apiRepository.query("limit" to 5))
            }.onSuccess { _recentQuotations.value = it.data }

            // 9. Recent Opportunities
            apiRepository.request<RecentOpportunitiesResponse> {
                get("/api/sales/opportunities/dashboard/recent", apiRepository.query("limit" to 5))
            }.onSuccess { _recentOpportunities.value = it.data }

            // 10. Recent Leads
            apiRepository.request<RecentLeadsResponse> {
                get("/api/sales/leads/dashboard/recent", apiRepository.query("limit" to 5))
            }.onSuccess { _recentLeads.value = it.data }

            // 11. Recent Follow-Ups
            apiRepository.request<RecentFollowUpsResponse> {
                get("/api/sales/leads/follow-up/dashboard/recent", apiRepository.query("limit" to 5))
            }.onSuccess { _recentFollowUps.value = it.data }

            _isLoadingDashboard.value = false
        }
    }

    // =============================================================
    // Payment Terms Dropdown State & API
    // =============================================================

    private val _paymentTermsList = MutableStateFlow<List<PaymentTermDropdownDto>>(emptyList())
    val paymentTermsList: StateFlow<List<PaymentTermDropdownDto>> = _paymentTermsList.asStateFlow()

    private val _isLoadingPaymentTerms = MutableStateFlow(false)
    val isLoadingPaymentTerms: StateFlow<Boolean> = _isLoadingPaymentTerms.asStateFlow()

    private val _paymentTermsError = MutableStateFlow<String?>(null)
    val paymentTermsError: StateFlow<String?> = _paymentTermsError.asStateFlow()

    /**
     * Fetches payment terms dropdown options from /api/finance/settings/payment-terms/dropdown.
     */
    fun fetchPaymentTermsDropdown() {
        viewModelScope.launch {
            _isLoadingPaymentTerms.value = true
            _paymentTermsError.value = null

            val result = apiRepository.request<PaymentTermsDropdownResponse> {
                get(FINANCE_PAYMENT_TERMS_DROPDOWN_URL)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _paymentTermsList.value = response.data
                    } else {
                        _paymentTermsError.value = response.message ?: "Failed to fetch payment terms"
                    }
                },
                onFailure = { error ->
                    _paymentTermsError.value = error.message ?: "Network error loading payment terms"
                }
            )

            _isLoadingPaymentTerms.value = false
        }
    }

    // =============================================================
    // Customer Detail Tabs (Profile View-One, Measurements, Orders)
    // =============================================================

    private val _customerProfileDetail = MutableStateFlow<CustomerProfileDetailDto?>(null)
    val customerProfileDetail: StateFlow<CustomerProfileDetailDto?> = _customerProfileDetail.asStateFlow()

    private val _isLoadingCustomerProfile = MutableStateFlow(false)
    val isLoadingCustomerProfile: StateFlow<Boolean> = _isLoadingCustomerProfile.asStateFlow()

    private val _customerProfileError = MutableStateFlow<String?>(null)
    val customerProfileError: StateFlow<String?> = _customerProfileError.asStateFlow()

    private val _customerMeasurements = MutableStateFlow<List<CustomerMeasurementRecordDto>>(emptyList())
    val customerMeasurements: StateFlow<List<CustomerMeasurementRecordDto>> = _customerMeasurements.asStateFlow()

    private val _isLoadingCustomerMeasurements = MutableStateFlow(false)
    val isLoadingCustomerMeasurements: StateFlow<Boolean> = _isLoadingCustomerMeasurements.asStateFlow()

    private val _customerMeasurementsError = MutableStateFlow<String?>(null)
    val customerMeasurementsError: StateFlow<String?> = _customerMeasurementsError.asStateFlow()

    private val _customerOrders = MutableStateFlow<List<CustomerOrderItemDto>>(emptyList())
    val customerOrders: StateFlow<List<CustomerOrderItemDto>> = _customerOrders.asStateFlow()

    private val _isLoadingCustomerOrders = MutableStateFlow(false)
    val isLoadingCustomerOrders: StateFlow<Boolean> = _isLoadingCustomerOrders.asStateFlow()

    private val _customerOrdersError = MutableStateFlow<String?>(null)
    val customerOrdersError: StateFlow<String?> = _customerOrdersError.asStateFlow()

    /**
     * Fetches full customer profile details for the Profile & Details tab.
     */
    fun fetchCustomerProfileDetail(customerId: String) {
        if (customerId.isBlank()) return
        viewModelScope.launch {
            _isLoadingCustomerProfile.value = true
            _customerProfileError.value = null

            apiRepository.request<CustomerProfileViewOneResponse> {
                get("/api/sales/customers/view-one/$customerId")
            }.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _customerProfileDetail.value = response.data
                    } else {
                        _customerProfileError.value = response.message ?: "Failed to load customer profile"
                    }
                },
                onFailure = { error ->
                    _customerProfileError.value = error.message ?: "Failed to load customer profile"
                }
            )

            _isLoadingCustomerProfile.value = false
        }
    }

    /**
     * Fetches all measurements configured for the selected customer.
     */
    fun fetchCustomerMeasurements(customerId: String) {
        if (customerId.isBlank()) return
        viewModelScope.launch {
            _isLoadingCustomerMeasurements.value = true
            _customerMeasurementsError.value = null

            apiRepository.request<CustomerMeasurementsViewAllResponse> {
                get("/api/sales/customers/measurements/view-all/$customerId")
            }.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _customerMeasurements.value = response.data
                    } else {
                        _customerMeasurementsError.value = response.message ?: "Failed to load measurements"
                    }
                },
                onFailure = { error ->
                    _customerMeasurementsError.value = error.message ?: "Failed to load measurements"
                }
            )

            _isLoadingCustomerMeasurements.value = false
        }
    }

    /**
     * Fetches sales orders history placed by the selected customer.
     */
    fun fetchCustomerOrders(customerId: String) {
        if (customerId.isBlank()) return
        viewModelScope.launch {
            _isLoadingCustomerOrders.value = true
            _customerOrdersError.value = null

            apiRepository.request<CustomerOrdersListResponse> {
                get("/api/sales/customers/orders/$customerId")
            }.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _customerOrders.value = response.data
                    } else {
                        _customerOrdersError.value = response.message ?: "Failed to load customer orders"
                    }
                },
                onFailure = { error ->
                    _customerOrdersError.value = error.message ?: "Failed to load customer orders"
                }
            )

            _isLoadingCustomerOrders.value = false
        }
    }

    /**
     * Clears customer detail tab states when opening create mode or resetting.
     */
    fun clearCustomerDetailData() {
        _customerProfileDetail.value = null
        _customerProfileError.value = null
        _customerMeasurements.value = emptyList()
        _customerMeasurementsError.value = null
        _customerOrders.value = emptyList()
        _customerOrdersError.value = null
    }

    // =============================================================
    // State Reset Functions
    // =============================================================

    fun resetLeadState() {
        _leadState.value = SaleState.Idle
    }

    fun resetDeleteState() {
        _deleteState.value = SaleState.Idle
    }

    fun resetUpdateState() {
        _updateState.value = SaleState.Idle
    }

    fun resetLeadDetailsState() {
        _isLoadingLeadDetails.value = false
        _leadDetailsError.value = null
        isFetchingLeadDetails = false
    }

    fun resetConvertOrderState() {
        _convertOrderState.value = ConvertOrderState.Idle
    }
}

// =============================================================
// UI State Sealed Classes
// =============================================================

sealed class SaleState<out T> {
    data object Idle : SaleState<Nothing>()
    data object Loading : SaleState<Nothing>()
    data class Success<T>(val data: T) : SaleState<T>()
    data class Error(val message: String) : SaleState<Nothing>()
}

sealed class ConvertOrderState {
    data object Idle : ConvertOrderState()
    data object Loading : ConvertOrderState()
    data class Success(val data: ConvertToOrderData) : ConvertOrderState()
    data class Error(val message: String) : ConvertOrderState()
}

data class LeadFollowUpItem(
    val _id: String = "",
    val organizationId: String? = null,
    val leadId: Any? = null,
    val followUpDate: String = "",
    val followUpTime: String? = null,
    val nextFollowUpDate: String? = null,
    val nextFollowUpTime: String? = null,
    val reminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int? = null,
    val reminderTime: String? = null,
    val remarks: String? = null,
    val followUpType: String = "Call",
    val status: String? = null,
    val createdBy: Any? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
) {
    val targetLeadId: String
        get() = when (val l = leadId) {
            is String -> l
            is Map<*, *> -> (l["_id"] as? String).orEmpty()
            else -> ""
        }
}

data class LeadFollowUpsResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<LeadFollowUpItem> = emptyList()
)

data class CreateLeadFollowUpRequest(
    val leadId: String,
    val followUpDate: String,
    val followUpTime: String,
    val followUpType: String,
    val remarks: String,
    val nextFollowUpDate: String? = null,
    val nextFollowUpTime: String? = null,
    val reminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int? = null,
    val status: String? = "New"
)

data class CreateLeadFollowUpResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: LeadFollowUpItem? = null
)