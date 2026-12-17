@file:Suppress(
    "UNUSED_VALUE",
    "SpellCheckingInspection",
    "GrazieInspection",
    "AssignedValueIsNeverRead",
    "unused_variable",
    "unused_parameter"
)
package com.cuso.tailor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuso.tailor.model.finance.AccountDropdownItem
import com.cuso.tailor.model.finance.*
import com.cuso.tailor.model.finance.CashFlowData
import com.cuso.tailor.model.finance.CashFlowResponse
import com.cuso.tailor.model.finance.CategoryExpenseSlice
import com.cuso.tailor.model.finance.ChartOfAccountItem
import com.cuso.tailor.model.finance.CreateCustomerApiResponse
import com.cuso.tailor.model.finance.CreateCustomerPayload
import com.cuso.tailor.model.finance.CreateInvoiceApiResponse
import com.cuso.tailor.model.finance.CreatedCustomerData
import com.cuso.tailor.model.finance.CustomerFinancialProfileData
import com.cuso.tailor.model.finance.CustomerFinancialProfileResponse
import com.cuso.tailor.model.finance.CustomerPaymentDetailResponse
import com.cuso.tailor.model.finance.DashboardAlertDto
import com.cuso.tailor.model.finance.ExpenseItem
import com.cuso.tailor.model.finance.ExpensePagination
import com.cuso.tailor.model.finance.FinanceDistributionData
import com.cuso.tailor.model.finance.FinanceDistributionResponse
import com.cuso.tailor.model.finance.FinanceKpiData
import com.cuso.tailor.model.finance.FinanceKpiResponse
import com.cuso.tailor.model.finance.GenericDeleteResponse
import com.cuso.tailor.model.finance.InvoiceItem
import com.cuso.tailor.model.finance.InvoiceViewOneData
import com.cuso.tailor.model.finance.JournalEntryDetailData
import com.cuso.tailor.model.finance.JournalEntryItem
import com.cuso.tailor.model.finance.JournalEntryLineRequest
import com.cuso.tailor.model.finance.JournalEntryPagination
import com.cuso.tailor.model.finance.LedgerItem
import com.cuso.tailor.model.finance.OperationsOverviewData
import com.cuso.tailor.model.finance.OperationsOverviewResponse
import com.cuso.tailor.model.finance.PaymentTermItem
import com.cuso.tailor.model.finance.PaymentTermsResponse
import com.cuso.tailor.model.finance.RecentTransactionDto
import com.cuso.tailor.model.finance.RecordPaymentData
import com.cuso.tailor.model.finance.SendInvoiceApiResponse
import com.cuso.tailor.model.finance.SupplierOverviewApiResponse
import com.cuso.tailor.model.finance.SupplierOverviewData
import com.cuso.tailor.model.finance.TrialBalanceItem
import com.cuso.tailor.model.finance.VoidInvoiceRequest
import com.cuso.tailor.model.finance.VoidInvoiceResponse
import com.cuso.tailor.model.inventory.PurchaseReceiveItem
import com.cuso.tailor.model.inventory.PurchaseReceiveListResponse
import com.cuso.tailor.model.sales.CustomerListResponseV2
import com.cuso.tailor.model.sales.CustomerOrderItem
import com.cuso.tailor.model.sales.CustomerOrdersResponse
import com.cuso.tailor.model.sales.FinanceCustomerViewOneData
import com.cuso.tailor.model.sales.PaginationInfo
import com.cuso.tailor.model.settings.BranchItem
import com.cuso.tailor.repository.ApiRepository
import com.cuso.tailor.repository.FinanceRepository
import com.cuso.tailor.repository.SalesRepository
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.utils.launchBusy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

// ── GST Reports Endpoints ──
private const val GSTR1_REPORT_URL = "/api/finance/reports/gst/gstr-1"
private const val GSTR3B_REPORT_URL = "/api/finance/reports/gst/gstr3b"
private const val INPUT_GST_REPORT_URL = "/api/finance/reports/gst/input"
private const val OUTPUT_GST_REPORT_URL = "/api/finance/reports/gst/output"
private const val GST_BREAKUP_REPORT_URL = "/api/finance/reports/gst/breakup"
private const val GST_TAX_SUMMARY_REPORT_URL = "/api/finance/reports/gst/tax-summary"
private const val GST_SALES_PURCHASE_REPORT_URL = "/api/finance/reports/gst/sales-purchases"

// ── Branch & Financial Reports Endpoints ──
private const val BRANCH_PERFORMANCE_REPORT_URL = "/api/finance/reports/branch/performance"
private const val BRANCH_PNL_SUMMARY_REPORT_URL = "/api/finance/reports/branch/pnl-summary"
private const val BRANCH_OUTSTANDING_PAYMENTS_URL = "/api/finance/reports/branch/outstanding-payments"
private const val BRANCH_COLLECTION_SUMMARY_URL = "/api/finance/reports/branch/collection-summary"
private const val PERFORMANCE_COMPARISON_URL = "/api/finance/reports/branch/performance-comparison"

// ── Bank & Cash Reports Endpoints ──
private const val BANK_CASH_BOOK_URL = "/api/finance/reports/bank-cash/bank-cash-book"
private const val BANK_WISE_TRANSACTIONS_URL = "/api/finance/reports/bank-cash/bank-wise-transactions"
private const val CASH_COLLECTION_REPORT_URL = "/api/finance/reports/bank-cash/cash-collection"
private const val BANK_RECONCILIATION_URL = "/api/finance/reports/bank-cash/bank-reconciliation"
private const val DAILY_CASH_BALANCE_URL = "/api/finance/reports/bank-cash/daily-cash-balance"
private const val BANK_BALANCE_SUMMARY_URL = "/api/finance/reports/bank-cash/bank-balance-summary"
private const val DIGITAL_COLLECTIONS_URL = "/api/finance/reports/bank-cash/digital-collections"

// ── Additional Finance Reports Endpoints ──
private const val ADDITIONAL_SALES_COLLECTION_URL = "/api/finance/reports/additional/sales-collection"
private const val ADDITIONAL_PURCHASE_EXPENSES_URL = "/api/finance/reports/additional/purchase-expenses"
private const val ADDITIONAL_ACCOUNTS_RECEIVABLE_URL = "/api/finance/reports/additional/accounts-receivable"
private const val ADDITIONAL_ACCOUNTS_PAYABLE_URL = "/api/finance/reports/additional/accounts-payable"
private const val ADDITIONAL_PAYMENT_MANAGEMENT_URL = "/api/finance/reports/additional/payment-management"
private const val ADDITIONAL_PETTY_CASH_URL = "/api/finance/reports/additional/petty-cash"
private const val BALANCE_SHEET_URL = "/api/finance/reports/additional/balance-sheet"
private const val CASH_FLOW_URL = "/api/finance/reports/additional/cash-flow"
private const val TRIAL_BALANCE_URL = "/api/finance/reports/additional/trial-balance"
private const val AUDIT_TRAIL_URL = "/api/finance/reports/additional/audit-trail"
private const val SALARY_PAYROLL_URL = "/api/finance/reports/additional/salary-payroll"

sealed class CreateAccountState {
    object Idle : CreateAccountState()
    object Loading : CreateAccountState()
    data class Success(val message: String) : CreateAccountState()
    data class Error(val message: String) : CreateAccountState()
}

sealed class UpdateAccountState {
    object Idle : UpdateAccountState()
    object Loading : UpdateAccountState()
    data class Success(val message: String) : UpdateAccountState()
    data class Error(val message: String) : UpdateAccountState()
}

sealed class DeleteAccountState {
    object Idle : DeleteAccountState()
    object Loading : DeleteAccountState()
    data class Success(val message: String) : DeleteAccountState()
    data class Error(val message: String) : DeleteAccountState()
}

// ── Sealed UI State for Purchase Return Creation ──
sealed class CreatePurchaseReturnState {
    object Idle : CreatePurchaseReturnState()
    object Loading : CreatePurchaseReturnState()
    data class Success(val message: String) : CreatePurchaseReturnState()
    data class Error(val message: String) : CreatePurchaseReturnState()
}

sealed class CreateExpenseState {
    object Idle : CreateExpenseState()
    object Loading : CreateExpenseState()
    data class Success(val message: String) : CreateExpenseState()
    data class Error(val message: String) : CreateExpenseState()
}

sealed class CreateJournalState {
    object Idle : CreateJournalState()
    object Loading : CreateJournalState()
    data class Success(val message: String) : CreateJournalState()
    data class Error(val message: String) : CreateJournalState()
}

sealed class UpdateJournalState {
    object Idle : UpdateJournalState()
    object Loading : UpdateJournalState()
    data class Success(val message: String) : UpdateJournalState()
    data class Error(val message: String) : UpdateJournalState()
}

sealed class DeleteJournalState {
    object Idle : DeleteJournalState()
    object Loading : DeleteJournalState()
    data class Success(val message: String) : DeleteJournalState()
    data class Error(val message: String) : DeleteJournalState()
}

// ─────────────────────────────────────────────────────────────
// Create Customer State
// ─────────────────────────────────────────────────────────────
sealed class CreateCustomerState {
    object Idle : CreateCustomerState()
    object Loading : CreateCustomerState()
    data class Success(val message: String, val customer: CreatedCustomerData?) : CreateCustomerState()
    data class Error(val message: String) : CreateCustomerState()
}

sealed class VoidInvoiceState {
    object Idle : VoidInvoiceState()
    object Loading : VoidInvoiceState()
    data class Success(val message: String) : VoidInvoiceState()
    data class Error(val message: String) : VoidInvoiceState()
}

// Sealed state for Create Invoice
sealed class CreateInvoiceState {
    object Idle : CreateInvoiceState()
    object Loading : CreateInvoiceState()
    data class Success(val message: String, val invoice: InvoiceViewOneData?) : CreateInvoiceState()
    data class Error(val message: String) : CreateInvoiceState()
}

// Generic UI State for handling invoice delete loading, success, and error
sealed class DeleteInvoiceState {
    object Idle : DeleteInvoiceState()
    object Loading : DeleteInvoiceState()
    data class Success(val message: String) : DeleteInvoiceState()
    data class Error(val message: String) : DeleteInvoiceState()
}

sealed class UpdateCustomerState {
    object Idle : UpdateCustomerState()
    object Loading : UpdateCustomerState()
    data class Success(val message: String) : UpdateCustomerState()
    data class Error(val message: String) : UpdateCustomerState()
}

// UI State for Recording Payment
sealed class RecordPaymentState {
    object Idle : RecordPaymentState()
    object Loading : RecordPaymentState()
    data class Success(val message: String, val data: RecordPaymentData?) : RecordPaymentState()
    data class Error(val message: String) : RecordPaymentState()
}

// ── Sealed state for applying credits to an invoice ──
sealed class ApplyCreditState {
    object Idle : ApplyCreditState()
    object Loading : ApplyCreditState()
    data class Success(val message: String) : ApplyCreditState()
    data class Error(val message: String) : ApplyCreditState()
}

// ── Sealed state for Opening a Cash Shift ──
sealed class OpenCashShiftState {
    object Idle : OpenCashShiftState()
    object Loading : OpenCashShiftState()
    data class Success(val message: String) : OpenCashShiftState()
    data class Error(val message: String) : OpenCashShiftState()
}

// ── Sealed state for Closing a Cash Shift ──
sealed class CloseCashShiftState {
    object Idle : CloseCashShiftState()
    object Loading : CloseCashShiftState()
    data class Success(val message: String) : CloseCashShiftState()
    data class Error(val message: String) : CloseCashShiftState()
}

// ── Sealed state for Voiding Credit Note ──
sealed class VoidCreditNoteState {
    object Idle : VoidCreditNoteState()
    object Loading : VoidCreditNoteState()
    data class Success(val message: String) : VoidCreditNoteState()
    data class Error(val message: String) : VoidCreditNoteState()
}

// ── Sealed states for Bank Account Actions ──
sealed class BankAccountActionState {
    object Idle : BankAccountActionState()
    object Loading : BankAccountActionState()
    data class Success(val message: String) : BankAccountActionState()
    data class Error(val message: String) : BankAccountActionState()
}

// ─────────────────────────────────────────────────────────────
// ── IMPORT STATEMENT UI STATE (Add above or inside FinanceViewModel) ──
// ─────────────────────────────────────────────────────────────
sealed class ImportBankStatementState {
    object Idle : ImportBankStatementState()
    object Loading : ImportBankStatementState()
    data class Success(val message: String) : ImportBankStatementState()
    data class Error(val message: String) : ImportBankStatementState()
}

// ── Sealed UI State for Delete Purchase Return ──
sealed class DeletePurchaseReturnState {
    object Idle : DeletePurchaseReturnState()
    object Loading : DeletePurchaseReturnState()
    data class Success(val message: String) : DeletePurchaseReturnState()
    data class Error(val message: String) : DeletePurchaseReturnState()
}

// ─────────────────────────────────────────────────────────────
// Payload & Response Data Classes for /api/sales/customers/create
// ─────────────────────────────────────────────────────────────

data class QuickBillingAddress(
    val flatNo: String? = null,
    val street: String? = null,
    val city: String? = null,
    val countryName: String = "India",
    val countryCode: String = "IN",
    val subdivisionName: String? = null,
    val subdivisionCode: String? = null,
    val pincode: String? = null
)

data class QuickCreateCustomerPayload(
    val customerType: String,
    val fullName: String,
    val mobileNumber: String,
    val email: String? = null,
    val gender: String? = null,
    val billingAddress: QuickBillingAddress,
    val sameAsBillingAddress: Boolean = true
)

data class QuickCreatedCustomerDto(
    val _id: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String? = null,
    val customerType: String = "",
    val gender: String? = null,
    val billingAddress: QuickBillingAddress? = null
)

data class QuickCreateCustomerResponse(
    val success: Boolean,
    val message: String? = null,
    val data: QuickCreatedCustomerDto? = null
)

// ─────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────

sealed class QuickAddState {
    object Idle : QuickAddState()
    object Loading : QuickAddState()
    data class Success(val customer: QuickCreatedCustomerDto) : QuickAddState()
    data class Error(val message: String) : QuickAddState()
}
@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val financeRepository: FinanceRepository,
    private val salesRepository: SalesRepository,
    private val repo: ApiRepository
) : ViewModel() {

    private fun extractErrorMessage(throwable: Throwable?, fallback: String): String {
        val raw = throwable?.message?.trim()
        if (raw.isNullOrBlank()) return fallback
        return try {
            JSONObject(raw).optString("message").takeIf { it.isNotBlank() } ?: fallback
        } catch (e: Exception) {
            raw.takeIf { !it.startsWith("{") } ?: fallback
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── 1. EXPENSES: Pagination & State ──
    // ─────────────────────────────────────────────────────────────
    private val _expenseList = MutableStateFlow<List<ExpenseItem>>(emptyList())
    val expenseList: StateFlow<List<ExpenseItem>> = _expenseList.asStateFlow()

    private val _expensePagination = MutableStateFlow<ExpensePagination?>(null)
    val expensePagination: StateFlow<ExpensePagination?> = _expensePagination.asStateFlow()

    private val _isLoadingExpenses = MutableStateFlow(false)
    val isLoadingExpenses: StateFlow<Boolean> = _isLoadingExpenses.asStateFlow()

    private val _isLoadingMoreExpenses = MutableStateFlow(false)
    val isLoadingMoreExpenses: StateFlow<Boolean> = _isLoadingMoreExpenses.asStateFlow()

    private val _canLoadMoreExpenses = MutableStateFlow(true)
    val canLoadMoreExpenses: StateFlow<Boolean> = _canLoadMoreExpenses.asStateFlow()

    private val _currentExpensePage = MutableStateFlow(1)
    val currentExpensePage: StateFlow<Int> = _currentExpensePage.asStateFlow()

    private val _expenseError = MutableStateFlow<String?>(null)
    val expenseError: StateFlow<String?> = _expenseError.asStateFlow()

    private val _expensesPagingState = MutableStateFlow(PagingUiState<ExpenseItem>())
    val expensesPagingState: StateFlow<PagingUiState<ExpenseItem>> = _expensesPagingState.asStateFlow()

    private var activeExpenseSearch: String? = null
    private var activeExpenseStatus: String? = null
    private var fetchExpensesJob: Job? = null

    // --- Dashboard Filters State ---
    private val _branches = MutableStateFlow<List<BranchItem>>(emptyList())
    val branches: StateFlow<List<BranchItem>> = _branches.asStateFlow()

    private val _selectedBranch = MutableStateFlow<BranchItem?>(null)
    val selectedBranch: StateFlow<BranchItem?> = _selectedBranch.asStateFlow()

    private val _selectedPeriod = MutableStateFlow("this_month") // "this_month" or "this_year"
    val selectedPeriod: StateFlow<String> = _selectedPeriod.asStateFlow()

    private val _selectedCashFlowRange = MutableStateFlow("last_6_months") // "last_6_months", "last_12_months", "year_wise"
    val selectedCashFlowRange: StateFlow<String> = _selectedCashFlowRange.asStateFlow()

    // 1. KPI State
    private val _kpiData = MutableStateFlow<FinanceKpiData?>(null)
    val kpiData: StateFlow<FinanceKpiData?> = _kpiData.asStateFlow()

    // 2. Cash Flow State
    private val _cashFlowData = MutableStateFlow<CashFlowData?>(null)
    val cashFlowData: StateFlow<CashFlowData?> = _cashFlowData.asStateFlow()

    // 3. Distribution State
    private val _distributionData = MutableStateFlow<FinanceDistributionData?>(null)
    val distributionData: StateFlow<FinanceDistributionData?> = _distributionData.asStateFlow()

    // 4. Overviews State
    private val _salesOverview = MutableStateFlow<OperationsOverviewData?>(null)
    val salesOverview: StateFlow<OperationsOverviewData?> = _salesOverview.asStateFlow()

    private val _purchaseOverview = MutableStateFlow<OperationsOverviewData?>(null)
    val purchaseOverview: StateFlow<OperationsOverviewData?> = _purchaseOverview.asStateFlow()

    private val _ledgerOverview = MutableStateFlow<OperationsOverviewData?>(null)
    val ledgerOverview: StateFlow<OperationsOverviewData?> = _ledgerOverview.asStateFlow()

    private val _expensesOverview = MutableStateFlow<OperationsOverviewData?>(null)
    val expensesOverview: StateFlow<OperationsOverviewData?> = _expensesOverview.asStateFlow()

    private val _fundsOverview = MutableStateFlow<OperationsOverviewData?>(null)
    val fundsOverview: StateFlow<OperationsOverviewData?> = _fundsOverview.asStateFlow()

    // 5. Recent Transactions State
    private val _recentTransactions = MutableStateFlow<List<RecentTransactionDto>>(emptyList())
    val recentTransactions: StateFlow<List<RecentTransactionDto>> = _recentTransactions.asStateFlow()

    // 6. Alerts & Pending Actions State
    private val _alertsList = MutableStateFlow<List<DashboardAlertDto>>(emptyList())
    val alertsList: StateFlow<List<DashboardAlertDto>> = _alertsList.asStateFlow()

    // 7. Bank Snapshot State
    private val _bankSnapshot = MutableStateFlow<BankSnapshotData?>(null)
    val bankSnapshot: StateFlow<BankSnapshotData?> = _bankSnapshot.asStateFlow()

    // 8. Expense by Category State
    private val _expenseCategories = MutableStateFlow<List<CategoryExpenseSlice>>(emptyList())
    val expenseCategories: StateFlow<List<CategoryExpenseSlice>> = _expenseCategories.asStateFlow()

    // Loading State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ── BANK STATEMENTS (List & Pagination) STATE ──
    private val _bankStatements = MutableStateFlow<List<BankStatementItemDto>>(emptyList())
    val bankStatements: StateFlow<List<BankStatementItemDto>> = _bankStatements.asStateFlow()

    private val _statementPagination = MutableStateFlow<PaginationInfo?>(null)
    val statementPagination: StateFlow<PaginationInfo?> = _statementPagination.asStateFlow()

    private val _isLoadingStatements = MutableStateFlow(false)
    val isLoadingStatements: StateFlow<Boolean> = _isLoadingStatements.asStateFlow()

    private val _isLoadingMoreStatements = MutableStateFlow(false)
    val isLoadingMoreStatements: StateFlow<Boolean> = _isLoadingMoreStatements.asStateFlow()

    private val _canLoadMoreStatements = MutableStateFlow(true)
    val canLoadMoreStatements: StateFlow<Boolean> = _canLoadMoreStatements.asStateFlow()

    private val _currentStatementPage = MutableStateFlow(1)
    val currentStatementPage: StateFlow<Int> = _currentStatementPage.asStateFlow()

    private val _bankStatementError = MutableStateFlow<String?>(null)
    val bankStatementError: StateFlow<String?> = _bankStatementError.asStateFlow()

    private val _bankStatementsPagingState = MutableStateFlow(PagingUiState<BankStatementItemDto>())
    val bankStatementsPagingState: StateFlow<PagingUiState<BankStatementItemDto>> =
        _bankStatementsPagingState.asStateFlow()

    private var activeStatementSearch: String? = null
    private var fetchStatementsJob: Job? = null

    // ── IMPORT STATEMENT STATE ──
    private val _importStatementState = MutableStateFlow<ImportBankStatementState>(ImportBankStatementState.Idle)
    val importStatementState: StateFlow<ImportBankStatementState> = _importStatementState.asStateFlow()

    // ─────────────────────────────────────────────────────────────
    // ── QUICK ADD CUSTOMER (SALES / FINANCE) ──
    // ─────────────────────────────────────────────────────────────
    private val _quickAddCustomerState = MutableStateFlow<QuickAddState>(QuickAddState.Idle)
    val quickAddCustomerState: StateFlow<QuickAddState> = _quickAddCustomerState.asStateFlow()

    fun quickCreateCustomer(payload: QuickCreateCustomerPayload) {
        launchBusy {
            _quickAddCustomerState.value = QuickAddState.Loading

            val result = repo.request<QuickCreateCustomerResponse> {
                post("/api/sales/customers/create", payload)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success && response.data != null) {
                        _quickAddCustomerState.value = QuickAddState.Success(response.data)
                    } else {
                        _quickAddCustomerState.value = QuickAddState.Error(
                            response.message?.ifBlank { "Failed to create customer" } ?: "Failed to create customer"
                        )
                    }
                },
                onFailure = { error ->
                    _quickAddCustomerState.value = QuickAddState.Error(
                        extractErrorMessage(error, "Network error occurred")
                    )
                }
            )
        }
    }

    fun resetQuickAddState() {
        _quickAddCustomerState.value = QuickAddState.Idle
    }
    init {
        loadBranches()
        fetchAllDashboardData()
        fetchBankAccounts()
        fetchBankStatements()
    }

    // ─────────────────────────────────────────────────────────────
    // ── GST REPORTS STATES & APIS ──
    // ─────────────────────────────────────────────────────────────

    // 1. GSTR-1 State
    private val _gstr1List = MutableStateFlow<List<Gstr1ItemDto>>(emptyList())
    val gstr1List: StateFlow<List<Gstr1ItemDto>> = _gstr1List.asStateFlow()

    private val _gstr1Summary = MutableStateFlow<Gstr1SummaryDto?>(null)
    val gstr1Summary: StateFlow<Gstr1SummaryDto?> = _gstr1Summary.asStateFlow()

    private val _isLoadingGstr1 = MutableStateFlow(false)
    val isLoadingGstr1: StateFlow<Boolean> = _isLoadingGstr1.asStateFlow()

    fun fetchGstr1Report(page: Int = 1, limit: Int = 10, search: String? = null) {
        viewModelScope.launch {
            _isLoadingGstr1.value = true
            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            repo.request<Gstr1Response> {
                get(GSTR1_REPORT_URL, queryParams)
            }.fold(
                onSuccess = { res ->
                    _gstr1List.value = res.data
                    _gstr1Summary.value = res.summary
                },
                onFailure = { _gstr1List.value = emptyList() }
            )
            _isLoadingGstr1.value = false
        }
    }

    // 2. GSTR-3B State
    private val _gstr3bData = MutableStateFlow<Gstr3bData?>(null)
    val gstr3bData: StateFlow<Gstr3bData?> = _gstr3bData.asStateFlow()

    private val _isLoadingGstr3b = MutableStateFlow(false)
    val isLoadingGstr3b: StateFlow<Boolean> = _isLoadingGstr3b.asStateFlow()

    fun fetchGstr3bReport() {
        viewModelScope.launch {
            _isLoadingGstr3b.value = true
            repo.request<Gstr3bResponse> {
                get(GSTR3B_REPORT_URL)
            }.fold(
                onSuccess = { res -> _gstr3bData.value = res.data },
                onFailure = { _gstr3bData.value = null }
            )
            _isLoadingGstr3b.value = false
        }
    }

    // 3. Input GST State
    private val _inputGstList = MutableStateFlow<List<InputGstItemDto>>(emptyList())
    val inputGstList: StateFlow<List<InputGstItemDto>> = _inputGstList.asStateFlow()

    private val _inputGstSummary = MutableStateFlow<InputGstSummaryDto?>(null)
    val inputGstSummary: StateFlow<InputGstSummaryDto?> = _inputGstSummary.asStateFlow()

    private val _isLoadingInputGst = MutableStateFlow(false)
    val isLoadingInputGst: StateFlow<Boolean> = _isLoadingInputGst.asStateFlow()

    fun fetchInputGstReport(page: Int = 1, limit: Int = 10, search: String? = null) {
        viewModelScope.launch {
            _isLoadingInputGst.value = true
            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            repo.request<InputGstResponse> {
                get(INPUT_GST_REPORT_URL, queryParams)
            }.fold(
                onSuccess = { res ->
                    _inputGstList.value = res.data
                    _inputGstSummary.value = res.summary
                },
                onFailure = { _inputGstList.value = emptyList() }
            )
            _isLoadingInputGst.value = false
        }
    }

    // 4. Output GST State
    private val _outputGstList = MutableStateFlow<List<OutputGstItemDto>>(emptyList())
    val outputGstList: StateFlow<List<OutputGstItemDto>> = _outputGstList.asStateFlow()

    private val _outputGstSummary = MutableStateFlow<OutputGstSummaryDto?>(null)
    val outputGstSummary: StateFlow<OutputGstSummaryDto?> = _outputGstSummary.asStateFlow()

    private val _isLoadingOutputGst = MutableStateFlow(false)
    val isLoadingOutputGst: StateFlow<Boolean> = _isLoadingOutputGst.asStateFlow()

    fun fetchOutputGstReport(page: Int = 1, limit: Int = 10, search: String? = null) {
        viewModelScope.launch {
            _isLoadingOutputGst.value = true
            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            repo.request<OutputGstResponse> {
                get(OUTPUT_GST_REPORT_URL, queryParams)
            }.fold(
                onSuccess = { res ->
                    _outputGstList.value = res.data
                    _outputGstSummary.value = res.summary
                },
                onFailure = { _outputGstList.value = emptyList() }
            )
            _isLoadingOutputGst.value = false
        }
    }

    // 5. GST Breakup State
    private val _gstBreakupData = MutableStateFlow<GstBreakupData?>(null)
    val gstBreakupData: StateFlow<GstBreakupData?> = _gstBreakupData.asStateFlow()

    private val _isLoadingGstBreakup = MutableStateFlow(false)
    val isLoadingGstBreakup: StateFlow<Boolean> = _isLoadingGstBreakup.asStateFlow()

    fun fetchGstBreakupReport() {
        viewModelScope.launch {
            _isLoadingGstBreakup.value = true
            repo.request<GstBreakupResponse> {
                get(GST_BREAKUP_REPORT_URL)
            }.fold(
                onSuccess = { res -> _gstBreakupData.value = res.data },
                onFailure = { _gstBreakupData.value = null }
            )
            _isLoadingGstBreakup.value = false
        }
    }
    // ─────────────────────────────────────────────────────────────
    // ── FINANCIAL REPORTS METHODS ──
    // ─────────────────────────────────────────────────────────────

    // --- 1. GST Sales/Purchase Report ---
    private val _gstSalesReport = MutableStateFlow<GstSalesPurchaseResponse?>(null)
    val gstSalesReport: StateFlow<GstSalesPurchaseResponse?> = _gstSalesReport.asStateFlow()

    private val _isLoadingGstSalesReport = MutableStateFlow(false)
    val isLoadingGstSalesReport: StateFlow<Boolean> = _isLoadingGstSalesReport.asStateFlow()

    fun fetchGstSalesReport(type: String, page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingGstSalesReport.value = true
            // Ensure query parameter uses "sales" or "purchase"
            val queryType = if (type.equals("purchases", ignoreCase = true)) "purchase" else type
            repo.request<GstSalesPurchaseResponse> {
                get(
                    GST_SALES_PURCHASE_REPORT_URL,
                    mapOf("type" to queryType, "page" to page, "limit" to limit)
                )
            }.fold(
                onSuccess = { _gstSalesReport.value = it },
                onFailure = { _gstSalesReport.value = null }
            )
            _isLoadingGstSalesReport.value = false
        }
    }

    // --- 2. Branch Performance Report ---
    private val _branchPerformance = MutableStateFlow<BranchPerformanceResponse?>(null)
    val branchPerformance: StateFlow<BranchPerformanceResponse?> = _branchPerformance.asStateFlow()

    fun fetchBranchPerformance(page: Int = 1) {
        launchBusy {
            repo.request<BranchPerformanceResponse> {
                get(BRANCH_PERFORMANCE_REPORT_URL, mapOf("page" to page, "limit" to 10))
            }.onSuccess { _branchPerformance.value = it }
        }
    }

    // --- 3. Branch P&L Summary ---
    private val _pnlSummary = MutableStateFlow<PnlSummaryResponse?>(null)
    val pnlSummary: StateFlow<PnlSummaryResponse?> = _pnlSummary.asStateFlow()

    fun fetchPnlSummary(page: Int = 1) {
        launchBusy {
            repo.request<PnlSummaryResponse> {
                get(BRANCH_PNL_SUMMARY_REPORT_URL, mapOf("page" to page, "limit" to 10))
            }.onSuccess { _pnlSummary.value = it }
        }
    }

    // --- 4. Branch Outstanding Payments ---
    private val _outstandingPayments = MutableStateFlow<OutstandingPaymentResponse?>(null)
    val outstandingPayments: StateFlow<OutstandingPaymentResponse?> = _outstandingPayments.asStateFlow()

    fun fetchOutstandingPayments(page: Int = 1) {
        launchBusy {
            repo.request<OutstandingPaymentResponse> {
                get(BRANCH_OUTSTANDING_PAYMENTS_URL, mapOf("page" to page, "limit" to 10))
            }.onSuccess { _outstandingPayments.value = it }
        }
    }

    // --- 5. Branch Collection Summary ---
    private val _collectionSummary = MutableStateFlow<CollectionSummaryResponse?>(null)
    val collectionSummary: StateFlow<CollectionSummaryResponse?> = _collectionSummary.asStateFlow()

    private val _isLoadingCollectionSummary = MutableStateFlow(false)
    val isLoadingCollectionSummary: StateFlow<Boolean> = _isLoadingCollectionSummary.asStateFlow()

    fun fetchCollectionSummary(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingCollectionSummary.value = true
            repo.request<CollectionSummaryResponse> {
                get(BRANCH_COLLECTION_SUMMARY_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _collectionSummary.value = it },
                onFailure = { _collectionSummary.value = null }
            )
            _isLoadingCollectionSummary.value = false
        }
    }

    // --- 6. Performance Comparison (Monthly/Yearly) ---
    private val _performanceComparison = MutableStateFlow<PerformanceComparisonResponse?>(null)
    val performanceComparison: StateFlow<PerformanceComparisonResponse?> = _performanceComparison.asStateFlow()

    private val _isLoadingPerformanceComparison = MutableStateFlow(false)
    val isLoadingPerformanceComparison: StateFlow<Boolean> = _isLoadingPerformanceComparison.asStateFlow()

    fun fetchPerformanceComparison(viewMode: String = "monthly", page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingPerformanceComparison.value = true
            repo.request<PerformanceComparisonResponse> {
                get(PERFORMANCE_COMPARISON_URL, mapOf("viewMode" to viewMode, "page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _performanceComparison.value = it },
                onFailure = { _performanceComparison.value = null }
            )
            _isLoadingPerformanceComparison.value = false
        }
    }

    // 6. GST Tax Summary State
    private val _gstTaxSummaryData = MutableStateFlow<TaxSummaryData?>(null)
    val gstTaxSummaryData: StateFlow<TaxSummaryData?> = _gstTaxSummaryData.asStateFlow()

    private val _isLoadingGstTaxSummary = MutableStateFlow(false)
    val isLoadingGstTaxSummary: StateFlow<Boolean> = _isLoadingGstTaxSummary.asStateFlow()

    fun fetchGstTaxSummaryReport() {
        viewModelScope.launch {
            _isLoadingGstTaxSummary.value = true
            repo.request<TaxSummaryResponse> {
                get(GST_TAX_SUMMARY_REPORT_URL)
            }.fold(
                onSuccess = { res -> _gstTaxSummaryData.value = res.data },
                onFailure = { _gstTaxSummaryData.value = null }
            )
            _isLoadingGstTaxSummary.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── BANK & CASH REPORTS STATES & APIS ──
    // ─────────────────────────────────────────────────────────────

    // 1. Bank Book & Cash Book
    private val _bankCashBookReport = MutableStateFlow<BankCashBookResponse?>(null)
    val bankCashBookReport: StateFlow<BankCashBookResponse?> = _bankCashBookReport.asStateFlow()

    private val _isLoadingBankCashBook = MutableStateFlow(false)
    val isLoadingBankCashBook: StateFlow<Boolean> = _isLoadingBankCashBook.asStateFlow()

    fun fetchBankCashBookReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingBankCashBook.value = true
            repo.request<BankCashBookResponse> {
                get(BANK_CASH_BOOK_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _bankCashBookReport.value = it },
                onFailure = { _bankCashBookReport.value = null }
            )
            _isLoadingBankCashBook.value = false
        }
    }

    // 2. Bank-wise Transaction Report
    private val _bankWiseTransactionReport = MutableStateFlow<BankWiseTransactionResponse?>(null)
    val bankWiseTransactionReport: StateFlow<BankWiseTransactionResponse?> = _bankWiseTransactionReport.asStateFlow()

    private val _isLoadingBankWiseTransactions = MutableStateFlow(false)
    val isLoadingBankWiseTransactions: StateFlow<Boolean> = _isLoadingBankWiseTransactions.asStateFlow()

    fun fetchBankWiseTransactionsReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingBankWiseTransactions.value = true
            repo.request<BankWiseTransactionResponse> {
                get(BANK_WISE_TRANSACTIONS_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _bankWiseTransactionReport.value = it },
                onFailure = { _bankWiseTransactionReport.value = null }
            )
            _isLoadingBankWiseTransactions.value = false
        }
    }

    // 3. Cash Collection Report
    private val _cashCollectionReport = MutableStateFlow<CashCollectionReportResponse?>(null)
    val cashCollectionReport: StateFlow<CashCollectionReportResponse?> = _cashCollectionReport.asStateFlow()

    private val _isLoadingCashCollection = MutableStateFlow(false)
    val isLoadingCashCollection: StateFlow<Boolean> = _isLoadingCashCollection.asStateFlow()

    fun fetchCashCollectionReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingCashCollection.value = true
            repo.request<CashCollectionReportResponse> {
                get(CASH_COLLECTION_REPORT_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _cashCollectionReport.value = it },
                onFailure = { _cashCollectionReport.value = null }
            )
            _isLoadingCashCollection.value = false
        }
    }

    // 4. Bank Reconciliation Statement
    private val _bankReconciliationReport = MutableStateFlow<BankReconciliationReportResponse?>(null)
    val bankReconciliationReport: StateFlow<BankReconciliationReportResponse?> = _bankReconciliationReport.asStateFlow()

    private val _isLoadingBankReconciliation = MutableStateFlow(false)
    val isLoadingBankReconciliation: StateFlow<Boolean> = _isLoadingBankReconciliation.asStateFlow()

    fun fetchBankReconciliationReport(
        bankAccountId: String? = null,
        page: Int = 1,
        limit: Int = 10
    ) {
        viewModelScope.launch {
            _isLoadingBankReconciliation.value = true
            val params = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            if (!bankAccountId.isNullOrBlank()) {
                params["bankAccountId"] = bankAccountId
            }
            repo.request<BankReconciliationReportResponse> {
                get(BANK_RECONCILIATION_URL, params)
            }.fold(
                onSuccess = { _bankReconciliationReport.value = it },
                onFailure = { _bankReconciliationReport.value = null }
            )
            _isLoadingBankReconciliation.value = false
        }
    }

    // 5. Daily Cash Balance Report
    private val _dailyCashBalanceReport = MutableStateFlow<DailyCashBalanceReportResponse?>(null)
    val dailyCashBalanceReport: StateFlow<DailyCashBalanceReportResponse?> = _dailyCashBalanceReport.asStateFlow()

    private val _isLoadingDailyCashBalance = MutableStateFlow(false)
    val isLoadingDailyCashBalance: StateFlow<Boolean> = _isLoadingDailyCashBalance.asStateFlow()

    fun fetchDailyCashBalanceReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingDailyCashBalance.value = true
            repo.request<DailyCashBalanceReportResponse> {
                get(DAILY_CASH_BALANCE_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _dailyCashBalanceReport.value = it },
                onFailure = { _dailyCashBalanceReport.value = null }
            )
            _isLoadingDailyCashBalance.value = false
        }
    }

    // 6. Bank Balance Summary Report
    private val _bankBalanceSummaryReport = MutableStateFlow<BankBalanceSummaryReportResponse?>(null)
    val bankBalanceSummaryReport: StateFlow<BankBalanceSummaryReportResponse?> = _bankBalanceSummaryReport.asStateFlow()

    private val _isLoadingBankBalanceSummary = MutableStateFlow(false)
    val isLoadingBankBalanceSummary: StateFlow<Boolean> = _isLoadingBankBalanceSummary.asStateFlow()

    fun fetchBankBalanceSummaryReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingBankBalanceSummary.value = true
            repo.request<BankBalanceSummaryReportResponse> {
                get(BANK_BALANCE_SUMMARY_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _bankBalanceSummaryReport.value = it },
                onFailure = { _bankBalanceSummaryReport.value = null }
            )
            _isLoadingBankBalanceSummary.value = false
        }
    }

    // 7. Digital Payment Collection Report
    private val _digitalCollectionReport = MutableStateFlow<DigitalCollectionReportResponse?>(null)
    val digitalCollectionReport: StateFlow<DigitalCollectionReportResponse?> = _digitalCollectionReport.asStateFlow()

    private val _isLoadingDigitalCollection = MutableStateFlow(false)
    val isLoadingDigitalCollection: StateFlow<Boolean> = _isLoadingDigitalCollection.asStateFlow()

    fun fetchDigitalCollectionReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingDigitalCollection.value = true
            repo.request<DigitalCollectionReportResponse> {
                get(DIGITAL_COLLECTIONS_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _digitalCollectionReport.value = it },
                onFailure = { _digitalCollectionReport.value = null }
            )
            _isLoadingDigitalCollection.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── ADDITIONAL FINANCE REPORTS STATES & APIS ──
    // ─────────────────────────────────────────────────────────────

    // 1. Sales & Collection Report
    private val _additionalSalesCollection = MutableStateFlow<AdditionalSalesCollectionResponse?>(null)
    val additionalSalesCollection: StateFlow<AdditionalSalesCollectionResponse?> = _additionalSalesCollection.asStateFlow()

    private val _isLoadingAdditionalSalesCollection = MutableStateFlow(false)
    val isLoadingAdditionalSalesCollection: StateFlow<Boolean> = _isLoadingAdditionalSalesCollection.asStateFlow()

    fun fetchAdditionalSalesCollectionReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingAdditionalSalesCollection.value = true
            repo.request<AdditionalSalesCollectionResponse> {
                get(ADDITIONAL_SALES_COLLECTION_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _additionalSalesCollection.value = it },
                onFailure = { _additionalSalesCollection.value = null }
            )
            _isLoadingAdditionalSalesCollection.value = false
        }
    }

    // 2. Purchase & Expenses Report
    private val _additionalPurchaseExpenses = MutableStateFlow<AdditionalPurchaseExpensesResponse?>(null)
    val additionalPurchaseExpenses: StateFlow<AdditionalPurchaseExpensesResponse?> = _additionalPurchaseExpenses.asStateFlow()

    private val _isLoadingAdditionalPurchaseExpenses = MutableStateFlow(false)
    val isLoadingAdditionalPurchaseExpenses: StateFlow<Boolean> = _isLoadingAdditionalPurchaseExpenses.asStateFlow()

    fun fetchAdditionalPurchaseExpensesReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingAdditionalPurchaseExpenses.value = true
            repo.request<AdditionalPurchaseExpensesResponse> {
                get(ADDITIONAL_PURCHASE_EXPENSES_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _additionalPurchaseExpenses.value = it },
                onFailure = { _additionalPurchaseExpenses.value = null }
            )
            _isLoadingAdditionalPurchaseExpenses.value = false
        }
    }

    // 3. Accounts Receivable Report
    private val _additionalAccountsReceivable = MutableStateFlow<AdditionalAccountsReceivableResponse?>(null)
    val additionalAccountsReceivable: StateFlow<AdditionalAccountsReceivableResponse?> = _additionalAccountsReceivable.asStateFlow()

    private val _isLoadingAdditionalAccountsReceivable = MutableStateFlow(false)
    val isLoadingAdditionalAccountsReceivable: StateFlow<Boolean> = _isLoadingAdditionalAccountsReceivable.asStateFlow()

    fun fetchAdditionalAccountsReceivableReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingAdditionalAccountsReceivable.value = true
            repo.request<AdditionalAccountsReceivableResponse> {
                get(ADDITIONAL_ACCOUNTS_RECEIVABLE_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _additionalAccountsReceivable.value = it },
                onFailure = { _additionalAccountsReceivable.value = null }
            )
            _isLoadingAdditionalAccountsReceivable.value = false
        }
    }

    // 4. Accounts Payable Report
    private val _additionalAccountsPayable = MutableStateFlow<AdditionalAccountsPayableResponse?>(null)
    val additionalAccountsPayable: StateFlow<AdditionalAccountsPayableResponse?> = _additionalAccountsPayable.asStateFlow()

    private val _isLoadingAdditionalAccountsPayable = MutableStateFlow(false)
    val isLoadingAdditionalAccountsPayable: StateFlow<Boolean> = _isLoadingAdditionalAccountsPayable.asStateFlow()

    fun fetchAdditionalAccountsPayableReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingAdditionalAccountsPayable.value = true
            repo.request<AdditionalAccountsPayableResponse> {
                get(ADDITIONAL_ACCOUNTS_PAYABLE_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _additionalAccountsPayable.value = it },
                onFailure = { _additionalAccountsPayable.value = null }
            )
            _isLoadingAdditionalAccountsPayable.value = false
        }
    }

    // 5. Payment Management Report
    private val _additionalPaymentManagement = MutableStateFlow<AdditionalPaymentManagementResponse?>(null)
    val additionalPaymentManagement: StateFlow<AdditionalPaymentManagementResponse?> = _additionalPaymentManagement.asStateFlow()

    private val _isLoadingAdditionalPaymentManagement = MutableStateFlow(false)
    val isLoadingAdditionalPaymentManagement: StateFlow<Boolean> = _isLoadingAdditionalPaymentManagement.asStateFlow()

    fun fetchAdditionalPaymentManagementReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingAdditionalPaymentManagement.value = true
            repo.request<AdditionalPaymentManagementResponse> {
                get(ADDITIONAL_PAYMENT_MANAGEMENT_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _additionalPaymentManagement.value = it },
                onFailure = { _additionalPaymentManagement.value = null }
            )
            _isLoadingAdditionalPaymentManagement.value = false
        }
    }
    // ── Additional Finance Reports StateFlows ──
    private val _balanceSheetReport = MutableStateFlow<BalanceSheetResponse?>(null)
    val balanceSheetReport: StateFlow<BalanceSheetResponse?> = _balanceSheetReport.asStateFlow()

    private val _isLoadingBalanceSheet = MutableStateFlow(false)
    val isLoadingBalanceSheet: StateFlow<Boolean> = _isLoadingBalanceSheet.asStateFlow()

    private val _cashFlowReport = MutableStateFlow<CashFlowReportResponse?>(null)
    val cashFlowReport: StateFlow<CashFlowReportResponse?> = _cashFlowReport.asStateFlow()

    private val _isLoadingCashFlowReport = MutableStateFlow(false)
    val isLoadingCashFlowReport: StateFlow<Boolean> = _isLoadingCashFlowReport.asStateFlow()

    private val _trialBalanceReport = MutableStateFlow<TrialBalanceReportResponse?>(null)
    val trialBalanceReport: StateFlow<TrialBalanceReportResponse?> = _trialBalanceReport.asStateFlow()

    private val _isLoadingTrialBalanceReport = MutableStateFlow(false)
    val isLoadingTrialBalanceReport: StateFlow<Boolean> = _isLoadingTrialBalanceReport.asStateFlow()

    private val _salaryPayrollReport = MutableStateFlow<SalaryPayrollReportResponse?>(null)
    val salaryPayrollReport: StateFlow<SalaryPayrollReportResponse?> = _salaryPayrollReport.asStateFlow()

    private val _isLoadingSalaryPayroll = MutableStateFlow(false)
    val isLoadingSalaryPayroll: StateFlow<Boolean> = _isLoadingSalaryPayroll.asStateFlow()

    private val _auditTrailReport = MutableStateFlow<AuditTrailReportResponse?>(null)
    val auditTrailReport: StateFlow<AuditTrailReportResponse?> = _auditTrailReport.asStateFlow()

    private val _isLoadingAuditTrail = MutableStateFlow(false)
    val isLoadingAuditTrail: StateFlow<Boolean> = _isLoadingAuditTrail.asStateFlow()

    /**
     * Fetch Balance Sheet Report
     * Endpoint: GET /api/finance/reports/additional/balance-sheet
     */
    fun fetchBalanceSheetReport(asOfDate: String? = null) {
        viewModelScope.launch {
            _isLoadingBalanceSheet.value = true
            val queryParams = mutableMapOf<String, Any>()
            asOfDate?.takeIf { it.isNotBlank() }?.let { queryParams["asOfDate"] = it }

            repo.request<BalanceSheetResponse> {
                get(BALANCE_SHEET_URL, queryParams)
            }.fold(
                onSuccess = { res -> _balanceSheetReport.value = res },
                onFailure = { _balanceSheetReport.value = null }
            )
            _isLoadingBalanceSheet.value = false
        }
    }

    /**
     * Fetch Cash Flow Statement Report
     * Endpoint: GET /api/finance/reports/additional/cash-flow?page=1&limit=10
     */
    fun fetchCashFlowReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingCashFlowReport.value = true
            repo.request<CashFlowReportResponse> {
                get(CASH_FLOW_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { res -> _cashFlowReport.value = res },
                onFailure = { _cashFlowReport.value = null }
            )
            _isLoadingCashFlowReport.value = false
        }
    }

    /**
     * Fetch Ledger Trial Balance Report
     * Endpoint: GET /api/finance/reports/additional/trial-balance?isPaginated=false&hideZeroBalances=true
     */
    fun fetchTrialBalanceReport(isPaginated: Boolean = false, hideZeroBalances: Boolean = true) {
        viewModelScope.launch {
            _isLoadingTrialBalanceReport.value = true
            val queryParams = mapOf(
                "isPaginated" to isPaginated,
                "hideZeroBalances" to hideZeroBalances
            )
            repo.request<TrialBalanceReportResponse> {
                get(TRIAL_BALANCE_URL, queryParams)
            }.fold(
                onSuccess = { res -> _trialBalanceReport.value = res },
                onFailure = { _trialBalanceReport.value = null }
            )
            _isLoadingTrialBalanceReport.value = false
        }
    }

    /**
     * Fetch Salary & Payroll Report
     * Endpoint: GET /api/finance/reports/additional/salary-payroll?page=1&limit=10
     */
    fun fetchSalaryPayrollReport(page: Int = 1, limit: Int = 10, search: String? = null) {
        viewModelScope.launch {
            _isLoadingSalaryPayroll.value = true
            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            repo.request<SalaryPayrollReportResponse> {
                get(SALARY_PAYROLL_URL, queryParams)
            }.fold(
                onSuccess = { res -> _salaryPayrollReport.value = res },
                onFailure = { _salaryPayrollReport.value = null }
            )
            _isLoadingSalaryPayroll.value = false
        }
    }

    /**
     * Fetch Audit Trail Report
     * Endpoint: GET /api/finance/reports/additional/audit-trail?page=1&limit=10
     */
    fun fetchAuditTrailReport(page: Int = 1, limit: Int = 10, search: String? = null) {
        viewModelScope.launch {
            _isLoadingAuditTrail.value = true
            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            repo.request<AuditTrailReportResponse> {
                get(AUDIT_TRAIL_URL, queryParams)
            }.fold(
                onSuccess = { res -> _auditTrailReport.value = res },
                onFailure = { _auditTrailReport.value = null }
            )
            _isLoadingAuditTrail.value = false
        }
    }
    // 6. Petty Cash Management Report
    private val _additionalPettyCash = MutableStateFlow<AdditionalPettyCashResponse?>(null)
    val additionalPettyCash: StateFlow<AdditionalPettyCashResponse?> = _additionalPettyCash.asStateFlow()

    private val _isLoadingAdditionalPettyCash = MutableStateFlow(false)
    val isLoadingAdditionalPettyCash: StateFlow<Boolean> = _isLoadingAdditionalPettyCash.asStateFlow()

    fun fetchAdditionalPettyCashReport(page: Int = 1, limit: Int = 10) {
        viewModelScope.launch {
            _isLoadingAdditionalPettyCash.value = true
            repo.request<AdditionalPettyCashResponse> {
                get(ADDITIONAL_PETTY_CASH_URL, mapOf("page" to page, "limit" to limit))
            }.fold(
                onSuccess = { _additionalPettyCash.value = it },
                onFailure = { _additionalPettyCash.value = null }
            )
            _isLoadingAdditionalPettyCash.value = false
        }
    }

    fun loadBranches() {
        viewModelScope.launch {
            salesRepository.getBranches().fold(
                onSuccess = { res -> if (res.success) _branches.value = res.data },
                onFailure = { /* Fail silently */ }
            )
        }
    }

    fun setBranch(branch: BranchItem?) {
        _selectedBranch.value = branch
        fetchAllDashboardData(branchId = branch?.id, period = _selectedPeriod.value)
    }

    fun setPeriod(period: String) {
        _selectedPeriod.value = period
        fetchAllDashboardData(branchId = _selectedBranch.value?.id, period = period)
    }

    fun setCashFlowRange(range: String) {
        _selectedCashFlowRange.value = range
        fetchCashFlowData(
            branchId = _selectedBranch.value?.id,
            period = _selectedPeriod.value,
            timeRange = range
        )
    }

    /**
     * Executes parallel requests to fetch all dashboard sections
     */
    fun fetchAllDashboardData(
        branchId: String? = _selectedBranch.value?.id,
        period: String = _selectedPeriod.value
    ) {
        viewModelScope.launch {
            _isLoading.value = true

            val queryParams = mutableMapOf<String, Any>("period" to period)
            if (!branchId.isNullOrBlank() && branchId != "all") {
                queryParams["branchId"] = branchId
            }

            // 1. Fetch KPI
            launch {
                repo.request<FinanceKpiResponse> {
                    get("/api/finance/dashboard/kpi-summary", queryParams)
                }.onSuccess { _kpiData.value = it.data }
            }

            // 2. Fetch Cash Flow Analytics
            launch {
                fetchCashFlowData(
                    branchId = branchId,
                    period = period,
                    timeRange = _selectedCashFlowRange.value
                )
            }

            // 3. Fetch Distribution
            launch {
                repo.request<FinanceDistributionResponse> {
                    get("/api/finance/dashboard/distribution", queryParams)
                }.onSuccess { _distributionData.value = it.data }
            }

            // 4. Fetch Operations Overviews
            launch {
                repo.request<OperationsOverviewResponse> {
                    get("/api/finance/dashboard/sales-overview", queryParams)
                }.onSuccess { _salesOverview.value = it.data }
            }

            launch {
                repo.request<OperationsOverviewResponse> {
                    get("/api/finance/dashboard/purchase-overview", queryParams)
                }.onSuccess { _purchaseOverview.value = it.data }
            }

            launch {
                repo.request<OperationsOverviewResponse> {
                    get("/api/finance/dashboard/ledger-overview", queryParams)
                }.onSuccess { _ledgerOverview.value = it.data }
            }

            launch {
                repo.request<OperationsOverviewResponse> {
                    get("/api/finance/dashboard/expenses-overview", queryParams)
                }.onSuccess { _expensesOverview.value = it.data }
            }

            launch {
                repo.request<OperationsOverviewResponse> {
                    get("/api/finance/dashboard/funds-overview", queryParams)
                }.onSuccess { _fundsOverview.value = it.data }
            }

            // 5. Fetch Recent Transactions
            launch {
                repo.request<RecentTransactionsResponse> {
                    get("/api/finance/dashboard/recent-transactions", queryParams)
                }.onSuccess { _recentTransactions.value = it.data?.transactions.orEmpty() }
            }

            // 6. Fetch Alerts & Pending Actions
            launch {
                repo.request<DashboardAlertsResponse> {
                    get("/api/finance/dashboard/pending-alerts", queryParams)
                }.onSuccess { _alertsList.value = it.data?.alerts.orEmpty() }
            }

            // 7. Fetch Bank Snapshot
            launch {
                repo.request<BankSnapshotResponse> {
                    get("/api/finance/dashboard/bank-snapshot", queryParams)
                }.onSuccess { _bankSnapshot.value = it.data }
            }

            // 8. Fetch Expense by Category
            launch {
                repo.request<ExpenseByCategoryResponse> {
                    get("/api/finance/dashboard/expense-by-category", queryParams)
                }.onSuccess { _expenseCategories.value = it.data?.categories.orEmpty() }
            }

            _isLoading.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
// ── VENDOR CREDITS STATE & API ──
// ─────────────────────────────────────────────────────────────
    private val _vendorCredits = MutableStateFlow<List<VendorCreditItemDto>>(emptyList())
    val vendorCredits: StateFlow<List<VendorCreditItemDto>> = _vendorCredits.asStateFlow()

    private val _isLoadingVendorCredits = MutableStateFlow(false)
    val isLoadingVendorCredits: StateFlow<Boolean> = _isLoadingVendorCredits.asStateFlow()

    private val _vendorCreditsPagination = MutableStateFlow<PaginationInfo?>(null)
    val vendorCreditsPagination: StateFlow<PaginationInfo?> = _vendorCreditsPagination.asStateFlow()

    fun fetchVendorCredits(
        page: Int = 1,
        limit: Int = 20,
        search: String? = null
    ) {
        launchBusy {
            _isLoadingVendorCredits.value = true
            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            // Endpoint: GET /api/inventory/procurement/vendor-credits/view-all (or vendor-credits)
            val result = repo.request<VendorCreditListResponse> {
                get("/api/finance/vendor-credits/view-all", queryParams)
            }

            result.fold(
                onSuccess = { res ->
                    _vendorCredits.value = res.data
                    _vendorCreditsPagination.value = res.pagination
                },
                onFailure = {
                    _vendorCredits.value = emptyList()
                }
            )
            _isLoadingVendorCredits.value = false
        }
    }

    // Purchase returns list state
    private val _purchaseReturns = MutableStateFlow<List<PurchaseReturnDto>>(emptyList())
    val purchaseReturns: StateFlow<List<PurchaseReturnDto>> = _purchaseReturns.asStateFlow()

    // Pagination info
    private val _pagination = MutableStateFlow<ReturnPaginationDto?>(null)
    val pagination: StateFlow<ReturnPaginationDto?> = _pagination.asStateFlow()


    /**
     * Fetch all purchase returns using ApiRepository
     */
    fun fetchPurchaseReturns(page: Int = 1, limit: Int = 20, search: String? = null) {
        launchBusy {
            _isLoading.value = true
            _errorMessage.value = null

            val queryParams = mutableMapOf<String, Any>("page" to page, "limit" to limit)
            search?.takeIf { it.isNotBlank() }?.let { queryParams["search"] = it.trim() }

            val result = repo.request<PurchaseReturnListResponse> {
                get("/api/inventory/purchase-return/view-all", queryParams)
            }

            result.fold(
                onSuccess = { res ->
                    _purchaseReturns.value = res.data
                    _pagination.value = res.pagination
                },
                onFailure = { err ->
                    _purchaseReturns.value = emptyList()
                    _errorMessage.value = extractErrorMessage(err, "Failed to load purchase returns")
                }
            )
            _isLoading.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── PURCHASE RETURN DETAIL STATE & API ──
    // ─────────────────────────────────────────────────────────────
    private val _purchaseReturnDetail = MutableStateFlow<PurchaseReturnDetailData?>(null)
    val purchaseReturnDetail: StateFlow<PurchaseReturnDetailData?> = _purchaseReturnDetail.asStateFlow()

    private val _isLoadingReturnDetail = MutableStateFlow(false)
    val isLoadingReturnDetail: StateFlow<Boolean> = _isLoadingReturnDetail.asStateFlow()

    private val _returnDetailError = MutableStateFlow<String?>(null)
    val returnDetailError: StateFlow<String?> = _returnDetailError.asStateFlow()

    /**
     * Fetch Purchase Return View-One by ID
     * Endpoint: GET /api/inventory/purchase-return/view-one/{id}
     */
    fun fetchPurchaseReturnDetail(returnId: String) {
        if (returnId.isBlank()) return
        launchBusy {
            _isLoadingReturnDetail.value = true
            _returnDetailError.value = null
            _purchaseReturnDetail.value = null

            val result = repo.request<PurchaseReturnDetailResponse> {
                get("/api/inventory/purchase-return/view-one/$returnId")
            }

            result.fold(
                onSuccess = { response ->
                    _purchaseReturnDetail.value = response.data
                },
                onFailure = { error ->
                    _returnDetailError.value = extractErrorMessage(error, "Failed to load return details")
                }
            )
            _isLoadingReturnDetail.value = false
        }
    }

    fun clearPurchaseReturnDetail() {
        _purchaseReturnDetail.value = null
        _returnDetailError.value = null
    }

    /**
     * Isolated Cash Flow trends query with its own range filter
     */
    fun fetchCashFlowData(
        branchId: String? = _selectedBranch.value?.id,
        period: String = _selectedPeriod.value,
        timeRange: String = _selectedCashFlowRange.value
    ) {
        viewModelScope.launch {
            // Must send 'period' and 'timeRange' as seen in the payload screenshot
            val cfParams = mutableMapOf<String, Any>(
                "period" to period,
                "timeRange" to timeRange
            )
            if (!branchId.isNullOrBlank() && branchId != "all") {
                cfParams["branchId"] = branchId
            }
            repo.request<CashFlowResponse> {
                get("/api/finance/dashboard/cash-flow", cfParams)
            }.onSuccess { _cashFlowData.value = it.data }
        }
    }


    fun fetchExpenses(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
        status: String? = null
    ) {
        fetchExpensesJob?.cancel()
        fetchExpensesJob = launchBusy {
            _isLoadingExpenses.value = true
            _expenseError.value = null
            _currentExpensePage.value = page
            activeExpenseSearch = search
            activeExpenseStatus = status

            _expensesPagingState.value = PagingUiState(
                items = emptyList(),
                isInitialLoading = true,
                isLoadingMore = false,
                canLoadMore = false
            )

            val result = financeRepository.getExpenses(page, limit, search, status)
            result.fold(
                onSuccess = { response ->
                    val newExpenses = response.data
                    val pagination = response.pagination

                    _expenseList.value = newExpenses
                    _expensePagination.value = pagination

                    val totalPages = pagination.totalPages
                    val canLoadMore = page < totalPages && newExpenses.isNotEmpty()
                    _canLoadMoreExpenses.value = canLoadMore
                    _expensesPagingState.value = PagingUiState(
                        items = newExpenses,
                        isInitialLoading = false,
                        isLoadingMore = false,
                        canLoadMore = canLoadMore
                    )
                },
                onFailure = { e ->
                    if (e !is CancellationException) {
                        _expenseError.value = extractErrorMessage(e, "Failed to fetch expenses")
                        _expensesPagingState.value = PagingUiState(isInitialLoading = false)
                    }
                }
            )
            _isLoadingExpenses.value = false
        }
    }

    fun loadMoreExpenses(limit: Int = 10) {
        if (_isLoadingMoreExpenses.value || _isLoadingExpenses.value || !_canLoadMoreExpenses.value) {
            return
        }

        launchBusy {
            _isLoadingMoreExpenses.value = true
            _expensesPagingState.value = _expensesPagingState.value.copy(isLoadingMore = true)
            val nextPage = _currentExpensePage.value + 1

            val result = financeRepository.getExpenses(
                page = nextPage,
                limit = limit,
                search = activeExpenseSearch,
                status = activeExpenseStatus
            )

            result.fold(
                onSuccess = { response ->
                    val newExpenses = response.data
                    val pagination = response.pagination

                    if (newExpenses.isNotEmpty()) {
                        val merged = (_expenseList.value + newExpenses).distinctBy { it._id }
                        _expenseList.value = merged
                        _currentExpensePage.value = nextPage
                        _expensePagination.value = pagination

                        val totalPages = pagination.totalPages
                        val canLoadMore = nextPage < totalPages
                        _canLoadMoreExpenses.value = canLoadMore
                        _expensesPagingState.value = PagingUiState(
                            items = merged,
                            isInitialLoading = false,
                            isLoadingMore = false,
                            canLoadMore = canLoadMore
                        )
                    } else {
                        _canLoadMoreExpenses.value = false
                        _expensesPagingState.value = _expensesPagingState.value.copy(
                            isLoadingMore = false,
                            canLoadMore = false
                        )
                    }
                },
                onFailure = {
                    _expensesPagingState.value = _expensesPagingState.value.copy(isLoadingMore = false)
                }
            )
            _isLoadingMoreExpenses.value = false
        }
    }

    fun refreshExpenses() {
        fetchExpenses(page = 1, search = activeExpenseSearch, status = activeExpenseStatus)
    }

    // ─────────────────────────────────────────────────────────────
    // ── 2. INVOICES: Pagination & State ──
    // ─────────────────────────────────────────────────────────────
    private val _invoiceList = MutableStateFlow<List<InvoiceItem>>(emptyList())
    val invoiceList: StateFlow<List<InvoiceItem>> = _invoiceList.asStateFlow()

    private val _invoicePagination = MutableStateFlow<PaginationInfo?>(null)
    val invoicePagination: StateFlow<PaginationInfo?> = _invoicePagination.asStateFlow()

    private val _isLoadingInvoices = MutableStateFlow(false)
    val isLoadingInvoices: StateFlow<Boolean> = _isLoadingInvoices.asStateFlow()

    private val _isLoadingMoreInvoices = MutableStateFlow(false)
    val isLoadingMoreInvoices: StateFlow<Boolean> = _isLoadingMoreInvoices.asStateFlow()

    private val _canLoadMoreInvoices = MutableStateFlow(true)
    val canLoadMoreInvoices: StateFlow<Boolean> = _canLoadMoreInvoices.asStateFlow()

    private val _currentInvoicePage = MutableStateFlow(1)
    val currentInvoicePage: StateFlow<Int> = _currentInvoicePage.asStateFlow()

    private val _invoiceError = MutableStateFlow<String?>(null)
    val invoiceError: StateFlow<String?> = _invoiceError.asStateFlow()

    private var activeInvoiceSearch: String? = null
    private var activeInvoiceStatus: String? = null
    private var fetchInvoicesJob: Job? = null

    fun fetchInvoices(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
        status: String? = null
    ) {
        fetchInvoicesJob?.cancel()
        fetchInvoicesJob = launchBusy {
            _isLoadingInvoices.value = true
            _invoiceError.value = null
            _currentInvoicePage.value = page
            activeInvoiceSearch = search
            activeInvoiceStatus = status

            val result = financeRepository.getInvoices(page, limit, search, status)
            when {
                result.isSuccess -> {
                    val body = result.getOrNull()
                    val newInvoices = body?.data ?: emptyList()
                    val pagination = body?.pagination

                    _invoiceList.value = newInvoices
                    _invoicePagination.value = pagination

                    val totalPages = pagination?.totalPages ?: 1
                    _canLoadMoreInvoices.value = page < totalPages && newInvoices.isNotEmpty()
                }
                result.isFailure -> {
                    val e = result.exceptionOrNull()
                    if (e !is CancellationException) {
                        _invoiceError.value = extractErrorMessage(e, "Failed to fetch invoices")
                    }
                }
            }
            _isLoadingInvoices.value = false
        }
    }

    fun loadMoreInvoices(limit: Int = 10) {
        if (_isLoadingMoreInvoices.value || _isLoadingInvoices.value || !_canLoadMoreInvoices.value) {
            return
        }

        launchBusy {
            _isLoadingMoreInvoices.value = true
            val nextPage = _currentInvoicePage.value + 1

            val result = financeRepository.getInvoices(
                page = nextPage,
                limit = limit,
                search = activeInvoiceSearch,
                status = activeInvoiceStatus
            )

            when {
                result.isSuccess -> {
                    val body = result.getOrNull()
                    val newInvoices = body?.data ?: emptyList()
                    val pagination = body?.pagination

                    if (newInvoices.isNotEmpty()) {
                        _invoiceList.value += newInvoices
                        _currentInvoicePage.value = nextPage
                        _invoicePagination.value = pagination

                        val totalPages = pagination?.totalPages ?: nextPage
                        _canLoadMoreInvoices.value = nextPage < totalPages
                    } else {
                        _canLoadMoreInvoices.value = false
                    }
                }
                result.isFailure -> {
                    // Do not permanently lock pagination
                }
            }
            _isLoadingMoreInvoices.value = false
        }
    }

    fun refreshInvoices() {
        fetchInvoices(page = 1, search = activeInvoiceSearch, status = activeInvoiceStatus)
    }

    // ─────────────────────────────────────────────────────────────
    // ── CUSTOMER ORDERS & METRICS (API STATE) ──
    // ─────────────────────────────────────────────────────────────
    private val _customerOrders = MutableStateFlow<List<CustomerOrderItem>>(emptyList())
    val customerOrders: StateFlow<List<CustomerOrderItem>> = _customerOrders.asStateFlow()

    private val _isLoadingCustomerOrders = MutableStateFlow(false)
    val isLoadingCustomerOrders: StateFlow<Boolean> = _isLoadingCustomerOrders.asStateFlow()

    private val _customerOrdersError = MutableStateFlow<String?>(null)
    val customerOrdersError: StateFlow<String?> = _customerOrdersError.asStateFlow()

    fun fetchCustomerOrders(customerId: String) {
        if (customerId.isBlank()) return

        launchBusy {
            _isLoadingCustomerOrders.value = true
            _customerOrdersError.value = null

            val result = repo.request<CustomerOrdersResponse> {
                get("/api/finance/customers/view-transactions/$customerId")
            }

            result.fold(
                onSuccess = { res ->
                    _customerOrders.value = res.data?.orders.orEmpty()
                },
                onFailure = { error ->
                    _customerOrders.value = emptyList()
                    _customerOrdersError.value = error.message ?: "Failed to load orders"
                }
            )
            _isLoadingCustomerOrders.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── CREATE CUSTOMER VIA API REPOSITORY ──
    // ─────────────────────────────────────────────────────────────
    private val _createCustomerState = MutableStateFlow<CreateCustomerState>(CreateCustomerState.Idle)
    val createCustomerState: StateFlow<CreateCustomerState> = _createCustomerState.asStateFlow()

    fun createCustomer(
        payload: CreateCustomerPayload,
        onSuccessCallback: () -> Unit = {}
    ) {
        launchBusy {
            _createCustomerState.value = CreateCustomerState.Loading

            val result = repo.request<CreateCustomerApiResponse> {
                post("/api/sales/customers/create", payload)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _createCustomerState.value = CreateCustomerState.Success(
                            message = response.message,
                            customer = response.data
                        )
                        // Reload first page of customers list automatically
                        fetchCustomerForFinance(page = 1)
                        onSuccessCallback()
                    } else {
                        _createCustomerState.value = CreateCustomerState.Error(
                            response.message.ifBlank { "Failed to create customer" }
                        )
                    }
                },
                onFailure = { throwable ->
                    _createCustomerState.value = CreateCustomerState.Error(
                        extractErrorMessage(throwable, "Failed to create customer")
                    )
                }
            )
        }
    }

    fun resetCreateCustomerState() {
        _createCustomerState.value = CreateCustomerState.Idle
    }

    fun clearCustomerOrders() {
        _customerOrders.value = emptyList()
        _customerOrdersError.value = null
    }
    // ─────────────────────────────────────────────────────────────
    // ── 3. FINANCE CUSTOMERS: Pagination & State ──
    // ─────────────────────────────────────────────────────────────
    // Latest page response (customers + pagination)
    private val _financeCustomerList = MutableStateFlow<CustomerListResponseV2?>(null)
    val financeCustomerList: StateFlow<CustomerListResponseV2?> = _financeCustomerList

    private val _isLoadingFinanceCustomers = MutableStateFlow(false)
    val isLoadingFinanceCustomers: StateFlow<Boolean> = _isLoadingFinanceCustomers

    private val _isLoadingMoreFinanceCustomers = MutableStateFlow(false)
    val isLoadingMoreFinanceCustomers: StateFlow<Boolean> = _isLoadingMoreFinanceCustomers

    private val _financeCustomerError = MutableStateFlow<String?>(null)
    val financeCustomerError: StateFlow<String?> = _financeCustomerError

    private val _currentFinanceCustomerPage = MutableStateFlow(1)
    val currentFinanceCustomerPage: StateFlow<Int> = _currentFinanceCustomerPage

    private val _canLoadMoreFinanceCustomers = MutableStateFlow(false)
    val canLoadMoreFinanceCustomers: StateFlow<Boolean> = _canLoadMoreFinanceCustomers

    private var fetchFinanceCustomersJob: Job? = null
    private var loadMoreFinanceCustomersJob: Job? = null
    private var activeFinanceCustomerSearch: String? = null
    private var activeFinanceCustomerType: String? = null

    // Fetch the first page (or any page) and replace the current list
    fun fetchCustomerForFinance(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
        type: String? = null
    ) {
        fetchFinanceCustomersJob?.cancel()
        loadMoreFinanceCustomersJob?.cancel()

        fetchFinanceCustomersJob = viewModelScope.launch {
            _isLoadingFinanceCustomers.value = true
            _financeCustomerError.value = null
            _currentFinanceCustomerPage.value = page

            activeFinanceCustomerSearch = search?.trim()?.ifBlank { null }
            activeFinanceCustomerType = type?.trim()?.ifBlank { null }

            val result = financeRepository.getCustomerForFinance(
                page = page,
                limit = limit,
                search = activeFinanceCustomerSearch,
                type = activeFinanceCustomerType
            )

            result
                .onSuccess { response ->
                    _financeCustomerList.value = response
                    val totalPages = response.pagination?.totalPages ?: 1
                    _canLoadMoreFinanceCustomers.value =
                        page < totalPages && response.data.isNotEmpty()
                }
                .onFailure { e ->
                    if (e !is CancellationException) {
                        _financeCustomerError.value =
                            extractErrorMessage(e, "Failed to fetch customers")
                    }
                }

            _isLoadingFinanceCustomers.value = false
        }
    }

    // Fetch the next page and append it to the current list
    fun loadMoreFinanceCustomers(limit: Int = 10) {
        if (_isLoadingFinanceCustomers.value || _isLoadingMoreFinanceCustomers.value) return
        if (!_canLoadMoreFinanceCustomers.value) return

        val nextPage = _currentFinanceCustomerPage.value + 1

        loadMoreFinanceCustomersJob = viewModelScope.launch {
            _isLoadingMoreFinanceCustomers.value = true

            val result = financeRepository.getCustomerForFinance(
                page = nextPage,
                limit = limit,
                search = activeFinanceCustomerSearch,
                type = activeFinanceCustomerType
            )

            result
                .onSuccess { response ->
                    val current = _financeCustomerList.value
                    _financeCustomerList.value = response.copy(
                        data = current?.data.orEmpty() + response.data
                    )
                    _currentFinanceCustomerPage.value = nextPage

                    val totalPages = response.pagination?.totalPages ?: 1
                    _canLoadMoreFinanceCustomers.value =
                        nextPage < totalPages && response.data.isNotEmpty()
                }
                .onFailure { e ->
                    if (e !is CancellationException) {
                        _financeCustomerError.value =
                            extractErrorMessage(e, "Failed to load more customers")
                    }
                }

            _isLoadingMoreFinanceCustomers.value = false
        }
    }

    /**
     * Refresh
     */
    fun refreshCustomerForFinance() {
        fetchCustomerForFinance(page = 1, search = activeFinanceCustomerSearch)
    }
    // ─────────────────────────────────────────────────────────────
    // ── 4. JOURNAL ENTRIES: Pagination & State ──
    // ─────────────────────────────────────────────────────────────
    private val _journalEntries = MutableStateFlow<List<JournalEntryItem>>(emptyList())
    val journalEntries: StateFlow<List<JournalEntryItem>> = _journalEntries.asStateFlow()

    private val _journalEntryPagination = MutableStateFlow<JournalEntryPagination?>(null)
    val journalEntryPagination: StateFlow<JournalEntryPagination?> = _journalEntryPagination.asStateFlow()

    private val _isLoadingJournalEntries = MutableStateFlow(false)
    val isLoadingJournalEntries: StateFlow<Boolean> = _isLoadingJournalEntries.asStateFlow()

    private val _isLoadingMoreJournalEntries = MutableStateFlow(false)
    val isLoadingMoreJournalEntries: StateFlow<Boolean> = _isLoadingMoreJournalEntries.asStateFlow()

    private val _canLoadMoreJournalEntries = MutableStateFlow(true)
    val canLoadMoreJournalEntries: StateFlow<Boolean> = _canLoadMoreJournalEntries.asStateFlow()

    private val _currentJournalEntryPage = MutableStateFlow(1)
    val currentJournalEntryPage: StateFlow<Int> = _currentJournalEntryPage.asStateFlow()

    private val _journalEntriesError = MutableStateFlow<String?>(null)
    val journalEntriesError: StateFlow<String?> = _journalEntriesError.asStateFlow()

    private val _journalEntriesPagingState = MutableStateFlow(PagingUiState<JournalEntryItem>())
    val journalEntriesPagingState: StateFlow<PagingUiState<JournalEntryItem>> =
        _journalEntriesPagingState.asStateFlow()

    private var activeJournalSearch: String? = null
    private var activeJournalStatus: String? = null
    private var fetchJournalJob: Job? = null

    fun fetchJournalEntries(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
        status: String? = null
    ) {
        fetchJournalJob?.cancel()
        fetchJournalJob = launchBusy {
            _isLoadingJournalEntries.value = true
            _journalEntriesError.value = null
            _currentJournalEntryPage.value = page
            activeJournalSearch = search
            activeJournalStatus = status

            _journalEntriesPagingState.value = PagingUiState(
                items = emptyList(),
                isInitialLoading = true,
                isLoadingMore = false,
                canLoadMore = false
            )

            val result = financeRepository.getJournalEntries(page, limit, search, status)
            result.fold(
                onSuccess = { response ->
                    val newEntries = response.data
                    val pagination = response.pagination

                    _journalEntries.value = newEntries
                    _journalEntryPagination.value = pagination

                    val totalPages = pagination?.totalPages ?: 1
                    val canLoadMore = page < totalPages && newEntries.isNotEmpty()
                    _canLoadMoreJournalEntries.value = canLoadMore
                    _journalEntriesPagingState.value = PagingUiState(
                        items = newEntries,
                        isInitialLoading = false,
                        isLoadingMore = false,
                        canLoadMore = canLoadMore
                    )
                },
                onFailure = { e ->
                    if (e !is CancellationException) {
                        _journalEntriesError.value = extractErrorMessage(e, "Failed to fetch journal entries")
                        _journalEntriesPagingState.value = PagingUiState(isInitialLoading = false)
                    }
                }
            )
            _isLoadingJournalEntries.value = false
        }
    }

    fun loadMoreJournalEntries(limit: Int = 10) {
        if (_isLoadingMoreJournalEntries.value || _isLoadingJournalEntries.value || !_canLoadMoreJournalEntries.value) {
            return
        }

        launchBusy {
            _isLoadingMoreJournalEntries.value = true
            _journalEntriesPagingState.value = _journalEntriesPagingState.value.copy(isLoadingMore = true)
            val nextPage = _currentJournalEntryPage.value + 1

            val result = financeRepository.getJournalEntries(
                page = nextPage,
                limit = limit,
                search = activeJournalSearch,
                status = activeJournalStatus
            )

            result.fold(
                onSuccess = { response ->
                    val newEntries = response.data
                    val pagination = response.pagination

                    if (newEntries.isNotEmpty()) {
                        val merged = (_journalEntries.value + newEntries).distinctBy { it.id }
                        _journalEntries.value = merged
                        _currentJournalEntryPage.value = nextPage
                        _journalEntryPagination.value = pagination

                        val totalPages = pagination?.totalPages ?: nextPage
                        val canLoadMore = nextPage < totalPages
                        _canLoadMoreJournalEntries.value = canLoadMore
                        _journalEntriesPagingState.value = PagingUiState(
                            items = merged,
                            isInitialLoading = false,
                            isLoadingMore = false,
                            canLoadMore = canLoadMore
                        )
                    } else {
                        _canLoadMoreJournalEntries.value = false
                        _journalEntriesPagingState.value = _journalEntriesPagingState.value.copy(
                            isLoadingMore = false,
                            canLoadMore = false
                        )
                    }
                },
                onFailure = {
                    _journalEntriesPagingState.value = _journalEntriesPagingState.value.copy(isLoadingMore = false)
                }
            )
            _isLoadingMoreJournalEntries.value = false
        }
    }

    fun refreshJournalEntries() {
        fetchJournalEntries(page = 1, search = activeJournalSearch, status = activeJournalStatus)
    }

    // ─────────────────────────────────────────────────────────────
    // ── 5. CHART OF ACCOUNTS & DROPDOWNS ──
    // ─────────────────────────────────────────────────────────────
    private val _createAccountState = MutableStateFlow<CreateAccountState>(CreateAccountState.Idle)
    val createAccountState: StateFlow<CreateAccountState> = _createAccountState.asStateFlow()

    private val _updateAccountState = MutableStateFlow<UpdateAccountState>(UpdateAccountState.Idle)
    val updateAccountState: StateFlow<UpdateAccountState> = _updateAccountState.asStateFlow()

    private val _deleteAccountState = MutableStateFlow<DeleteAccountState>(DeleteAccountState.Idle)
    val deleteAccountState: StateFlow<DeleteAccountState> = _deleteAccountState.asStateFlow()

    private val _chartOfAccounts = MutableStateFlow<List<ChartOfAccountItem>>(emptyList())
    val chartOfAccounts: StateFlow<List<ChartOfAccountItem>> = _chartOfAccounts.asStateFlow()

    private val _isLoadingChartOfAccounts = MutableStateFlow(false)
    val isLoadingChartOfAccounts: StateFlow<Boolean> = _isLoadingChartOfAccounts.asStateFlow()

    private val _chartOfAccountsError = MutableStateFlow<String?>(null)
    val chartOfAccountsError: StateFlow<String?> = _chartOfAccountsError.asStateFlow()

    private val _accountDropdownList = MutableStateFlow<List<AccountDropdownItem>>(emptyList())
    val accountDropdownList: StateFlow<List<AccountDropdownItem>> = _accountDropdownList.asStateFlow()

    private val _isLoadingAccountDropdown = MutableStateFlow(false)
    val isLoadingAccountDropdown: StateFlow<Boolean> = _isLoadingAccountDropdown.asStateFlow()

    fun fetchChartOfAccounts(
        paginate: Boolean = false,
        includeDeleted: Boolean = false
    ) {
        launchBusy {
            _isLoadingChartOfAccounts.value = true
            _chartOfAccountsError.value = null
            val result = financeRepository.getChartOfAccounts(
                paginate = paginate,
                includeDeleted = includeDeleted
            )
            result.fold(
                onSuccess = { _chartOfAccounts.value = it },
                onFailure = { e ->
                    _chartOfAccountsError.value = extractErrorMessage(e, "Failed to fetch chart of accounts")
                }
            )
            _isLoadingChartOfAccounts.value = false
        }
    }

    fun fetchChartOfAccountsDropdown(context: String = "parent_account") {
        launchBusy {
            _isLoadingAccountDropdown.value = true
            val result = financeRepository.getChartOfAccountsDropdown(context)
            result.fold(
                onSuccess = { _accountDropdownList.value = it },
                onFailure = { /* Fail silently or handle dropdown error */ }
            )
            _isLoadingAccountDropdown.value = false
        }
    }

    fun createChartOfAccount(
        accountName: String,
        accountType: String,
        description: String? = null,
        parentAccount: String? = null
    ) {
        launchBusy {
            _createAccountState.value = CreateAccountState.Loading
            val result = financeRepository.createChartOfAccount(
                accountName = accountName,
                accountType = accountType,
                description = description,
                parentAccount = parentAccount
            )
            result.fold(
                onSuccess = { response ->
                    _createAccountState.value = CreateAccountState.Success(
                        response.message ?: "Account added successfully"
                    )
                    fetchChartOfAccounts()
                },
                onFailure = { e ->
                    _createAccountState.value = CreateAccountState.Error(
                        extractErrorMessage(e, "Failed to create account")
                    )
                }
            )
        }
    }

    fun updateChartOfAccount(
        id: String,
        accountName: String,
        accountType: String,
        description: String? = null,
        parentAccount: String? = null
    ) {
        launchBusy {
            _updateAccountState.value = UpdateAccountState.Loading
            val result = financeRepository.updateChartOfAccount(
                id = id,
                accountName = accountName,
                accountType = accountType,
                description = description,
                parentAccount = parentAccount
            )
            result.fold(
                onSuccess = { response ->
                    _updateAccountState.value = UpdateAccountState.Success(
                        response.message ?: "Account updated successfully"
                    )
                    fetchChartOfAccounts()
                },
                onFailure = { e ->
                    _updateAccountState.value = UpdateAccountState.Error(
                        extractErrorMessage(e, "Failed to update account")
                    )
                }
            )
        }
    }

    fun deleteChartOfAccount(id: String) {
        launchBusy {
            _deleteAccountState.value = DeleteAccountState.Loading
            val result = financeRepository.deleteChartOfAccount(id)
            result.fold(
                onSuccess = { response ->
                    _deleteAccountState.value = DeleteAccountState.Success(
                        response.message ?: "Account deleted successfully"
                    )
                    fetchChartOfAccounts()
                },
                onFailure = { e ->
                    _deleteAccountState.value = DeleteAccountState.Error(
                        extractErrorMessage(e, "Failed to delete account")
                    )
                }
            )
        }
    }

    fun resetDeleteAccountState() {
        _deleteAccountState.value = DeleteAccountState.Idle
    }

    fun resetUpdateAccountState() {
        _updateAccountState.value = UpdateAccountState.Idle
    }

    fun resetCreateAccountState() {
        _createAccountState.value = CreateAccountState.Idle
    }

    // ─────────────────────────────────────────────────────────────
    // ── 6. OTHER FINANCE OPERATIONS ──
    // ─────────────────────────────────────────────────────────────

    // View One Customer
    private val _financeCustomerDetail = MutableStateFlow<FinanceCustomerViewOneData?>(null)
    val financeCustomerDetail: StateFlow<FinanceCustomerViewOneData?> = _financeCustomerDetail.asStateFlow()

    private val _isLoadingFinanceCustomerDetail = MutableStateFlow(false)
    val isLoadingFinanceCustomerDetail: StateFlow<Boolean> = _isLoadingFinanceCustomerDetail.asStateFlow()

    private val _financeCustomerDetailError = MutableStateFlow<String?>(null)
    val financeCustomerDetailError: StateFlow<String?> = _financeCustomerDetailError.asStateFlow()

    fun getFinanceCustomerViewOne(id: String) {
        launchBusy {
            _isLoadingFinanceCustomerDetail.value = true
            _financeCustomerDetailError.value = null
            val result = financeRepository.getFinanceCustomerViewOne(id)
            when {
                result.isSuccess -> _financeCustomerDetail.value = result.getOrNull()?.data
                result.isFailure -> _financeCustomerDetailError.value =
                    extractErrorMessage(result.exceptionOrNull(), "Failed to fetch customer detail")
            }
            _isLoadingFinanceCustomerDetail.value = false
        }
    }

    // Invoices View One
    private val _selectedInvoice = MutableStateFlow<InvoiceItem?>(null)
    val selectedInvoice: StateFlow<InvoiceItem?> = _selectedInvoice.asStateFlow()

    private val _invoiceDetail = MutableStateFlow<InvoiceViewOneData?>(null)
    val invoiceDetail: StateFlow<InvoiceViewOneData?> = _invoiceDetail.asStateFlow()

    private val _isLoadingInvoiceDetail = MutableStateFlow(false)
    val isLoadingInvoiceDetail: StateFlow<Boolean> = _isLoadingInvoiceDetail.asStateFlow()

    private val _invoiceDetailError = MutableStateFlow<String?>(null)
    val invoiceDetailError: StateFlow<String?> = _invoiceDetailError.asStateFlow()

    fun fetchInvoiceDetail(invoiceId: String) {
        launchBusy {
            _isLoadingInvoiceDetail.value = true
            _invoiceDetailError.value = null
            _invoiceDetail.value = null
            val result = financeRepository.getInvoiceViewOne(invoiceId)
            when {
                result.isSuccess -> _invoiceDetail.value = result.getOrNull()
                result.isFailure -> _invoiceDetailError.value =
                    extractErrorMessage(result.exceptionOrNull(), "Failed to fetch invoice details")
            }
            _isLoadingInvoiceDetail.value = false
        }
    }

    fun selectInvoice(invoice: InvoiceItem) {
        _selectedInvoice.value = invoice
    }

    fun clearSelectedInvoice() {
        _selectedInvoice.value = null
    }

    fun clearInvoiceDetail() {
        _invoiceDetail.value = null
        _invoiceDetailError.value = null
        _isLoadingInvoiceDetail.value = false
    }

    // Expenses: detail & create
    private val _expenseDetail = MutableStateFlow<ExpenseItem?>(null)
    val expenseDetail: StateFlow<ExpenseItem?> = _expenseDetail.asStateFlow()

    private val _isLoadingExpenseDetail = MutableStateFlow(false)
    val isLoadingExpenseDetail: StateFlow<Boolean> = _isLoadingExpenseDetail.asStateFlow()

    private val _createExpenseState = MutableStateFlow<CreateExpenseState>(CreateExpenseState.Idle)
    val createExpenseState: StateFlow<CreateExpenseState> = _createExpenseState.asStateFlow()

    fun fetchExpenseDetail(id: String) {
        launchBusy {
            _isLoadingExpenseDetail.value = true
            _expenseDetail.value = null
            val result = financeRepository.getExpenseViewOne(id)
            result.fold(
                onSuccess = { _expenseDetail.value = it },
                onFailure = { e ->
                    _expenseError.value = extractErrorMessage(e, "Failed to fetch expense detail")
                }
            )
            _isLoadingExpenseDetail.value = false
        }
    }

    fun createExpense(
        branch: String,
        expenseDate: String,
        accountId: String,
        paymentAccountId: String,
        amount: String,
        referenceNumber: String?,
        notes: String?,
        status: String?,
        fileParts: List<okhttp3.MultipartBody.Part> = emptyList()
    ) {
        launchBusy {
            _createExpenseState.value = CreateExpenseState.Loading
            val result = financeRepository.createExpense(
                branch, expenseDate, accountId, paymentAccountId,
                amount, referenceNumber, notes, status, fileParts
            )
            result.fold(
                onSuccess = { response ->
                    _createExpenseState.value = CreateExpenseState.Success(
                        response.message ?: "Expense added successfully"
                    )
                    refreshExpenses()
                },
                onFailure = { e ->
                    _createExpenseState.value = CreateExpenseState.Error(
                        extractErrorMessage(e, "Failed to create expense")
                    )
                }
            )
        }
    }

    fun submitExpenseVoucher(
        expenseId: String? = null,
        fields: Map<String, String>,
        existingAttachments: List<ExpenseVoucherAttachmentDto> = emptyList(),
        attachmentParts: List<okhttp3.MultipartBody.Part> = emptyList()
    ) {
        launchBusy {
            _createExpenseState.value = CreateExpenseState.Loading
            val result = financeRepository.submitExpenseVoucher(
                expenseId = expenseId,
                fields = fields,
                existingAttachments = existingAttachments,
                attachmentParts = attachmentParts
            )
            result.fold(
                onSuccess = { response ->
                    val defaultMsg = when {
                        fields["status"] == "Posted" -> "Expense posted to ledger successfully."
                        !expenseId.isNullOrBlank() -> "Expense voucher updated successfully."
                        else -> "Expense saved as Draft."
                    }
                    _createExpenseState.value = CreateExpenseState.Success(
                        response.message ?: defaultMsg
                    )
                    refreshExpenses()
                },
                onFailure = { e ->
                    _createExpenseState.value = CreateExpenseState.Error(
                        extractErrorMessage(e, "An error occurred while saving.")
                    )
                }
            )
        }
    }

    fun resetCreateExpenseState() {
        _createExpenseState.value = CreateExpenseState.Idle
    }

    fun clearExpenseDetail() {
        _expenseDetail.value = null
    }

    // Trial Balance
    private val _trialBalanceList = MutableStateFlow<List<TrialBalanceItem>>(emptyList())
    val trialBalanceList: StateFlow<List<TrialBalanceItem>> = _trialBalanceList.asStateFlow()

    private val _isLoadingTrialBalance = MutableStateFlow(false)
    val isLoadingTrialBalance: StateFlow<Boolean> = _isLoadingTrialBalance.asStateFlow()

    private val _trialBalanceError = MutableStateFlow<String?>(null)
    val trialBalanceError: StateFlow<String?> = _trialBalanceError.asStateFlow()

    fun fetchTrialBalance() {
        launchBusy {
            _isLoadingTrialBalance.value = true
            _trialBalanceError.value = null
            val result = financeRepository.getTrialBalance()
            result.fold(
                onSuccess = { _trialBalanceList.value = it },
                onFailure = { e ->
                    _trialBalanceError.value = extractErrorMessage(e, "Failed to fetch trial balance")
                }
            )
            _isLoadingTrialBalance.value = false
        }
    }

    // Ledger
    private val _ledgerList = MutableStateFlow<List<LedgerItem>>(emptyList())
    val ledgerList: StateFlow<List<LedgerItem>> = _ledgerList.asStateFlow()

    private val _isLoadingLedger = MutableStateFlow(false)
    val isLoadingLedger: StateFlow<Boolean> = _isLoadingLedger.asStateFlow()

    private val _ledgerError = MutableStateFlow<String?>(null)
    val ledgerError: StateFlow<String?> = _ledgerError.asStateFlow()

    fun fetchLedger(accountId: String) {
        launchBusy {
            _isLoadingLedger.value = true
            _ledgerError.value = null
            val result = financeRepository.getLedger(accountId)
            result.fold(
                onSuccess = { _ledgerList.value = it },
                onFailure = { e ->
                    _ledgerError.value = extractErrorMessage(e, "Failed to fetch ledger")
                }
            )
            _isLoadingLedger.value = false
        }
    }

    fun clearLedger() {
        _ledgerList.value = emptyList()
        _ledgerError.value = null
    }

    // Journal Entry Detail & Mutations
    private val _createJournalState = MutableStateFlow<CreateJournalState>(CreateJournalState.Idle)
    val createJournalState: StateFlow<CreateJournalState> = _createJournalState.asStateFlow()

    private val _updateJournalState = MutableStateFlow<UpdateJournalState>(UpdateJournalState.Idle)
    val updateJournalState: StateFlow<UpdateJournalState> = _updateJournalState.asStateFlow()

    private val _deleteJournalState = MutableStateFlow<DeleteJournalState>(DeleteJournalState.Idle)
    val deleteJournalState: StateFlow<DeleteJournalState> = _deleteJournalState.asStateFlow()

    private val _journalEntryDetail = MutableStateFlow<JournalEntryDetailData?>(null)
    val journalEntryDetail: StateFlow<JournalEntryDetailData?> = _journalEntryDetail.asStateFlow()

    private val _isLoadingJournalDetail = MutableStateFlow(false)
    val isLoadingJournalDetail: StateFlow<Boolean> = _isLoadingJournalDetail.asStateFlow()

    private val _journalDetailError = MutableStateFlow<String?>(null)
    val journalDetailError: StateFlow<String?> = _journalDetailError.asStateFlow()

    fun createJournal(
        branchId: String,
        entryDate: String,
        reference: String?,
        notes: String?,
        status: String = "Posted",
        lines: List<JournalEntryLineRequest>
    ) {
        launchBusy {
            _createJournalState.value = CreateJournalState.Loading
            val result = financeRepository.createJournal(
                branchId = branchId,
                entryDate = entryDate,
                reference = reference,
                notes = notes,
                status = status,
                lines = lines
            )
            result.fold(
                onSuccess = { response ->
                    _createJournalState.value = CreateJournalState.Success(
                        response.message ?: "Journal entry posted successfully"
                    )
                    refreshJournalEntries()
                },
                onFailure = { e ->
                    _createJournalState.value = CreateJournalState.Error(
                        extractErrorMessage(e, "Failed to post journal entry")
                    )
                }
            )
        }
    }

    fun updateJournal(
        id: String,
        branchId: String,
        entryDate: String,
        reference: String?,
        notes: String?,
        status: String = "Posted",
        lines: List<JournalEntryLineRequest>
    ) {
        launchBusy {
            _updateJournalState.value = UpdateJournalState.Loading
            val result = financeRepository.updateJournal(
                id = id,
                branchId = branchId,
                entryDate = entryDate,
                reference = reference,
                notes = notes,
                status = status,
                lines = lines
            )
            result.fold(
                onSuccess = { response ->
                    _updateJournalState.value = UpdateJournalState.Success(
                        response.message ?: "Journal entry updated successfully"
                    )
                    refreshJournalEntries()
                },
                onFailure = { e ->
                    _updateJournalState.value = UpdateJournalState.Error(
                        extractErrorMessage(e, "Failed to update journal entry")
                    )
                }
            )
        }
    }

    fun deleteJournalEntry(id: String) {
        launchBusy {
            _deleteJournalState.value = DeleteJournalState.Loading
            val result = financeRepository.deleteJournalEntry(id)
            result.fold(
                onSuccess = { message ->
                    _deleteJournalState.value = DeleteJournalState.Success(message)
                    refreshJournalEntries()
                },
                onFailure = { e ->
                    _deleteJournalState.value = DeleteJournalState.Error(
                        extractErrorMessage(e, "Failed to delete journal entry")
                    )
                }
            )
        }
    }

    fun fetchJournalEntryDetail(id: String) {
        launchBusy {
            _isLoadingJournalDetail.value = true
            _journalDetailError.value = null
            _journalEntryDetail.value = null
            val result = financeRepository.getJournalEntryViewOne(id)
            result.fold(
                onSuccess = { _journalEntryDetail.value = it },
                onFailure = { e ->
                    _journalDetailError.value = extractErrorMessage(e, "Failed to fetch journal entry")
                }
            )
            _isLoadingJournalDetail.value = false
        }
    }
    // ── VOID INVOICE STATE ──
    private val _voidInvoiceState = MutableStateFlow<VoidInvoiceState>(VoidInvoiceState.Idle)
    val voidInvoiceState: StateFlow<VoidInvoiceState> = _voidInvoiceState.asStateFlow()

    fun voidInvoice(invoiceId: String, reason: String) {
        if (invoiceId.isBlank()) return
        launchBusy {
            _voidInvoiceState.value = VoidInvoiceState.Loading

            // Endpoint: POST /api/finance/invoices/{id}/void
            val result = repo.request<VoidInvoiceResponse> {
                post(
                    "/api/finance/sales-invoices/void/$invoiceId",
                    VoidInvoiceRequest(reason = reason.trim())
                )
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        _voidInvoiceState.value = VoidInvoiceState.Success(res.message)
                        fetchInvoiceDetail(invoiceId)
                        refreshInvoices()
                    } else {
                        _voidInvoiceState.value = VoidInvoiceState.Error(res.message.ifBlank { "Failed to void invoice" })
                    }
                },
                onFailure = { error ->
                    _voidInvoiceState.value = VoidInvoiceState.Error(
                        extractErrorMessage(error, "Failed to void invoice")
                    )
                }
            )
        }
    }

    fun resetVoidInvoiceState() {
        _voidInvoiceState.value = VoidInvoiceState.Idle
    }
    // ─────────────────────────────────────────────────────────────
    // ── SUPPLIER OVERVIEW API VIA API REPOSITORY ──
    // ─────────────────────────────────────────────────────────────
    private val _supplierOverview = MutableStateFlow<SupplierOverviewData?>(null)
    val supplierOverview: StateFlow<SupplierOverviewData?> = _supplierOverview.asStateFlow()

    private val _isLoadingSupplierOverview = MutableStateFlow(false)
    val isLoadingSupplierOverview: StateFlow<Boolean> = _isLoadingSupplierOverview.asStateFlow()

    private val _supplierOverviewError = MutableStateFlow<String?>(null)
    val supplierOverviewError: StateFlow<String?> = _supplierOverviewError.asStateFlow()

    fun fetchSupplierOverview(supplierId: String) {
        if (supplierId.isBlank()) return
        launchBusy {
            _isLoadingSupplierOverview.value = true
            _supplierOverviewError.value = null

            // Endpoint calling with GenericApi / ApiRepository
            val result = repo.request<SupplierOverviewApiResponse> {
                get("api/finance/supplier/overview/$supplierId")
            }

            result.fold(
                onSuccess = { response ->
                    _supplierOverview.value = response.data
                },
                onFailure = { error ->
                    _supplierOverviewError.value = extractErrorMessage(error, "Failed to load supplier overview")
                }
            )
            _isLoadingSupplierOverview.value = false
        }
    }

    // ── PAYMENT TERMS STATE ──
    private val _paymentTermsList = MutableStateFlow<List<PaymentTermItem>>(emptyList())
    val paymentTermsList: StateFlow<List<PaymentTermItem>> = _paymentTermsList.asStateFlow()

    private val _isLoadingPaymentTerms = MutableStateFlow(false)
    val isLoadingPaymentTerms: StateFlow<Boolean> = _isLoadingPaymentTerms.asStateFlow()

    fun fetchPaymentTerms() {
        launchBusy {
            _isLoadingPaymentTerms.value = true
            // Endpoint for payment terms list
            val result = repo.request<PaymentTermsResponse> {
                get("/api/finance/settings/payment-terms/view-all")
            }
            result.fold(
                onSuccess = { response ->
                    _paymentTermsList.value = response.data
                },
                onFailure = { /* Handle error if needed */ }
            )
            _isLoadingPaymentTerms.value = false
        }
    }

    // ── CREATE INVOICE STATE ──
    private val _createInvoiceState = MutableStateFlow<CreateInvoiceState>(CreateInvoiceState.Idle)
    val createInvoiceState: StateFlow<CreateInvoiceState> = _createInvoiceState.asStateFlow()

    // ── 1. SAVE AS DRAFT ONLY ──
    fun createSalesInvoice(
        customerId: String,
        invoiceDate: String,
        paymentTermId: String,
        currency: String = "INR",
        exchangeRate: String = "1",
        priceIncludesTax: Boolean = false,
        linesJson: String,
        notes: String,
        termsAndConditions: String,
        attachmentParts: List<okhttp3.MultipartBody.Part> = emptyList()
    ) {
        launchBusy {
            _createInvoiceState.value = CreateInvoiceState.Loading

            val result = repo.request<CreateInvoiceApiResponse> {
                postMultipart(
                    url = "/api/finance/sales-invoices/create",
                    parts = mapOf(
                        "customerId" to repo.text(customerId),
                        "invoiceDate" to repo.text(invoiceDate),
                        "paymentTermId" to repo.text(paymentTermId),
                        "currency" to repo.text(currency),
                        "exchangeRate" to repo.text(exchangeRate),
                        "priceIncludesTax" to repo.text(priceIncludesTax.toString()),
                        "lines" to repo.text(linesJson),
                        "notes" to repo.text(notes),
                        "termsAndConditions" to repo.text(termsAndConditions)
                    ),
                    files = attachmentParts
                )
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _createInvoiceState.value = CreateInvoiceState.Success(
                            message = response.message ?: "Invoice saved as draft",
                            invoice = response.data
                        )
                        refreshInvoices()
                    } else {
                        _createInvoiceState.value = CreateInvoiceState.Error(
                            response.message ?: "Failed to create invoice"
                        )
                    }
                },
                onFailure = { error ->
                    _createInvoiceState.value = CreateInvoiceState.Error(
                        extractErrorMessage(error, "Failed to create invoice")
                    )
                }
            )
        }
    }

    // ── 2. CREATE AND SEND INVOICE (POSTS TO LEDGER) ──
    // ── CREATE AND SEND SALES INVOICE ──
    fun createAndSendSalesInvoice(
        customerId: String,
        invoiceDate: String,
        paymentTermId: String,
        currency: String = "INR",
        exchangeRate: String = "1",
        priceIncludesTax: Boolean = false,
        linesJson: String,
        notes: String,
        termsAndConditions: String,
        attachmentParts: List<okhttp3.MultipartBody.Part> = emptyList()
    ) {
        launchBusy {
            _createInvoiceState.value = CreateInvoiceState.Loading

            // Step 1: Create invoice (POST /api/finance/sales-invoices/create)
            val createResult = repo.request<CreateInvoiceApiResponse> {
                postMultipart(
                    url = "/api/finance/sales-invoices/create",
                    parts = mapOf(
                        "customerId" to repo.text(customerId),
                        "invoiceDate" to repo.text(invoiceDate),
                        "paymentTermId" to repo.text(paymentTermId),
                        "currency" to repo.text(currency),
                        "exchangeRate" to repo.text(exchangeRate),
                        "priceIncludesTax" to repo.text(priceIncludesTax.toString()),
                        "lines" to repo.text(linesJson),
                        "notes" to repo.text(notes),
                        "termsAndConditions" to repo.text(termsAndConditions)
                    ),
                    files = attachmentParts
                )
            }

            createResult.fold(
                onSuccess = { createResponse ->
                    if (!createResponse.success) {
                        _createInvoiceState.value = CreateInvoiceState.Error(
                            createResponse.message ?: "Failed to create invoice"
                        )
                        return@fold
                    }

                    // Extract the created invoice ID from response
                    val createdInvoiceId = createResponse.data?.id.orEmpty()
                        .ifBlank { createResponse.data?.id.orEmpty() }

                    if (createdInvoiceId.isBlank()) {
                        _createInvoiceState.value = CreateInvoiceState.Error(
                            "Invoice created, but failed to retrieve invoice ID for sending."
                        )
                        return@fold
                    }

                    // Step 2: Send invoice with ID in path URL (POST /api/finance/sales-invoices/send/{id})
                    // Uses default empty body: emptyMap<String, String>()
                    val sendResult = repo.request<SendInvoiceApiResponse> {
                        post("/api/finance/sales-invoices/send/$createdInvoiceId")
                    }

                    sendResult.fold(
                        onSuccess = { sendResponse ->
                            if (sendResponse.success) {
                                _createInvoiceState.value = CreateInvoiceState.Success(
                                    message = sendResponse.message ?: "Invoice sent and posted to ledger.",
                                    invoice = sendResponse.data
                                )
                                refreshInvoices()
                            } else {
                                _createInvoiceState.value = CreateInvoiceState.Error(
                                    sendResponse.message ?: "Invoice created, but failed to send"
                                )
                            }
                        },
                        onFailure = { sendError ->
                            _createInvoiceState.value = CreateInvoiceState.Error(
                                "Invoice created as draft, but sending failed: " +
                                        extractErrorMessage(sendError, "Failed to send invoice")
                            )
                        }
                    )
                },
                onFailure = { createError ->
                    _createInvoiceState.value = CreateInvoiceState.Error(
                        extractErrorMessage(createError, "Failed to create invoice")
                    )
                }
            )
        }
    }

    // ── SEND STANDALONE INVOICE (DRAFT TO SENT) ──
    fun sendInvoice(invoiceId: String) {
        if (invoiceId.isBlank()) return
        launchBusy {
            _createInvoiceState.value = CreateInvoiceState.Loading

            // Hits POST /api/finance/sales-invoices/send/{id}
            val result = repo.request<SendInvoiceApiResponse> {
                post("/api/finance/sales-invoices/send/$invoiceId")
            }

            result.fold(
                onSuccess = { sendResponse ->
                    if (sendResponse.success) {
                        _createInvoiceState.value = CreateInvoiceState.Success(
                            message = sendResponse.message ?: "Invoice sent and posted to ledger.",
                            invoice = sendResponse.data
                        )
                        // Refresh details and list
                        fetchInvoiceDetail(invoiceId)
                        refreshInvoices()
                    } else {
                        _createInvoiceState.value = CreateInvoiceState.Error(
                            sendResponse.message ?: "Failed to send invoice"
                        )
                    }
                },
                onFailure = { sendError ->
                    _createInvoiceState.value = CreateInvoiceState.Error(
                        extractErrorMessage(sendError, "Failed to send invoice")
                    )
                }
            )
        }
    }

    // ── DELETE INVOICE STATE ──
    private val _deleteInvoiceState = MutableStateFlow<DeleteInvoiceState>(DeleteInvoiceState.Idle)
    val deleteInvoiceState: StateFlow<DeleteInvoiceState> = _deleteInvoiceState.asStateFlow()

    /**
     * Deletes a sales invoice by ID (DELETE /api/finance/sales-invoices/{id})
     * Automatically triggers refreshInvoices() on success.
     */
    fun deleteInvoice(invoiceId: String) {
        if (invoiceId.isBlank()) return
        launchBusy {
            _deleteInvoiceState.value = DeleteInvoiceState.Loading

            // Endpoint: DELETE /api/finance/sales-invoices/{id}
            val result = repo.request<GenericDeleteResponse> {
                delete("/api/finance/sales-invoices/delete-one/$invoiceId")
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _deleteInvoiceState.value = DeleteInvoiceState.Success(
                            response.message ?: "Invoice deleted successfully"
                        )
                        // Automatically refreshes the invoice list
                        refreshInvoices()
                    } else {
                        _deleteInvoiceState.value = DeleteInvoiceState.Error(
                            response.message ?: "Failed to delete invoice"
                        )
                    }
                },
                onFailure = { error ->
                    _deleteInvoiceState.value = DeleteInvoiceState.Error(
                        extractErrorMessage(error, "Failed to delete invoice")
                    )
                }
            )
        }
    }

    // ── Inside FinanceViewModel Class ──

    // 1. Customer Financial Profile State
    private val _customerFinancialProfile = MutableStateFlow<CustomerFinancialProfileData?>(null)
    val customerFinancialProfile: StateFlow<CustomerFinancialProfileData?> = _customerFinancialProfile.asStateFlow()

    private val _isLoadingCustomerProfile = MutableStateFlow(false)
    val isLoadingCustomerProfile: StateFlow<Boolean> = _isLoadingCustomerProfile.asStateFlow()

    private val _customerProfileError = MutableStateFlow<String?>(null)
    val customerProfileError: StateFlow<String?> = _customerProfileError.asStateFlow()

    // 2. Update Customer State
    private val _updateCustomerState = MutableStateFlow<UpdateCustomerState>(UpdateCustomerState.Idle)
    val updateCustomerState: StateFlow<UpdateCustomerState> = _updateCustomerState.asStateFlow()

    /**
     * Fetch Customer Financial Profile for Prefilling in Edit Mode
     */
    fun fetchCustomerFinancialProfile(customerId: String) {
        if (customerId.isBlank()) return
        launchBusy {
            _isLoadingCustomerProfile.value = true
            _customerProfileError.value = null

            val result = repo.request<CustomerFinancialProfileResponse> {
                get("/api/finance/customers/view-one/$customerId")
            }

            result.fold(
                onSuccess = { res ->
                    _customerFinancialProfile.value = res.data
                },
                onFailure = { error ->
                    _customerProfileError.value = extractErrorMessage(error, "Failed to load customer profile")
                }
            )
            _isLoadingCustomerProfile.value = false
        }
    }

    /**
     * Update Customer API
     */
    fun updateCustomer(
        customerId: String,
        payload: CreateCustomerPayload,
        onSuccessCallback: () -> Unit = {}
    ) {
        launchBusy {
            _updateCustomerState.value = UpdateCustomerState.Loading

            val result = repo.request<GenericDeleteResponse> {
                put("/api/sales/customers/update-one/$customerId", payload)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _updateCustomerState.value = UpdateCustomerState.Success(
                            response.message ?: "Customer updated successfully"
                        )
                        fetchCustomerForFinance(page = 1)
                        onSuccessCallback()
                    } else {
                        _updateCustomerState.value = UpdateCustomerState.Error(
                            response.message ?: "Failed to update customer"
                        )
                    }
                },
                onFailure = { throwable ->
                    _updateCustomerState.value = UpdateCustomerState.Error(
                        extractErrorMessage(throwable, "Failed to update customer")
                    )
                }
            )
        }
    }

    // ── RECORD PAYMENT RECEIPT STATE ──
    private val _recordPaymentState = MutableStateFlow<RecordPaymentState>(RecordPaymentState.Idle)
    val recordPaymentState: StateFlow<RecordPaymentState> = _recordPaymentState.asStateFlow()

    /**
     * Dynamic Multipart API to Record Customer Payment Receipt
     * Endpoint: POST /api/finance/payments-received/create (or /api/finance/sales-invoices/record-payment)
     */
    fun recordCustomerPayment(
        customerId: String,
        branchId: String,
        invoiceId: String,
        amount: Double,
        paymentMode: String,
        depositToAccountId: String,
        paymentDate: String,
        referenceNumber: String,
        notes: String,
        attachmentParts: List<okhttp3.MultipartBody.Part> = emptyList(),
        onSuccess: (String) -> Unit = {}
    ) {
        launchBusy {
            _recordPaymentState.value = RecordPaymentState.Loading

            val partsMap = mutableMapOf(
                "customerId" to repo.text(customerId),
                "branchId" to repo.text(branchId),
                "invoiceId" to repo.text(invoiceId),
                "amount" to repo.text(amount.toInt().toString()),
                "paymentMode" to repo.text(paymentMode),
                "depositToAccountId" to repo.text(depositToAccountId),
                "paymentDate" to repo.text(paymentDate),
                "notes" to repo.text(notes)
            )

            if (referenceNumber.isNotBlank()) {
                partsMap["referenceNumber"] = repo.text(referenceNumber)
            }

            val result = repo.request<RecordPaymentApiResponse> {
                postMultipart(
                    url = "/api/finance/sales-payments/create",
                    parts = partsMap,
                    files = attachmentParts
                )
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        _recordPaymentState.value = RecordPaymentState.Success(
                            message = response.message,
                            data = response.data
                        )
                        // Refresh invoices list and view one details
                        fetchInvoiceDetail(invoiceId)
                        refreshInvoices()
                        onSuccess(response.message)
                    } else {
                        _recordPaymentState.value = RecordPaymentState.Error(
                            response.message.ifBlank { "Failed to record payment" }
                        )
                    }
                },
                onFailure = { error ->
                    _recordPaymentState.value = RecordPaymentState.Error(
                        extractErrorMessage(error, "Failed to record payment")
                    )
                }
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── CUSTOMER RECEIPTS / PAYMENTS RECEIVED STATE ──
    // ─────────────────────────────────────────────────────────────
    private val _receiptsList = MutableStateFlow<List<CustomerPaymentItem>>(emptyList())
    val receiptsList: StateFlow<List<CustomerPaymentItem>> = _receiptsList.asStateFlow()

    private val _receiptsPagination = MutableStateFlow<PaginationInfo?>(null)
    val receiptsPagination: StateFlow<PaginationInfo?> = _receiptsPagination.asStateFlow()

    private val _isLoadingReceipts = MutableStateFlow(false)
    val isLoadingReceipts: StateFlow<Boolean> = _isLoadingReceipts.asStateFlow()

    private val _isLoadingMoreReceipts = MutableStateFlow(false)
    val isLoadingMoreReceipts: StateFlow<Boolean> = _isLoadingMoreReceipts.asStateFlow()

    private val _canLoadMoreReceipts = MutableStateFlow(true)
    val canLoadMoreReceipts: StateFlow<Boolean> = _canLoadMoreReceipts.asStateFlow()

    private val _currentReceiptPage = MutableStateFlow(1)
    val currentReceiptPage: StateFlow<Int> = _currentReceiptPage.asStateFlow()

    private val _receiptsError = MutableStateFlow<String?>(null)
    val receiptsError: StateFlow<String?> = _receiptsError.asStateFlow()

    private var activeReceiptSearch: String? = null
    private var activeReceiptStatus: String? = null
    private var fetchReceiptsJob: Job? = null

    /**
     * Fetch customer payments / receipts with pagination & search
     */
    fun fetchCustomerReceipts(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
        status: String? = null
    ) {
        fetchReceiptsJob?.cancel()
        fetchReceiptsJob = launchBusy {
            _isLoadingReceipts.value = true
            _receiptsError.value = null
            _currentReceiptPage.value = page
            activeReceiptSearch = search?.trim()?.ifBlank { null }
            activeReceiptStatus = status?.trim()?.ifBlank { null }

            val queryParams = mutableMapOf<String, Any>(
                "page" to page,
                "limit" to limit
            )
            activeReceiptSearch?.let { queryParams["search"] = it }
            activeReceiptStatus?.let { queryParams["status"] = it }

            val result = repo.request<CustomerPaymentResponse> {
                get("/api/finance/sales-payments/view-all", queryParams)
            }

            result.fold(
                onSuccess = { response ->
                    _receiptsList.value = response.data
                    _receiptsPagination.value = response.pagination

                    val totalPages = response.pagination?.totalPages ?: 1
                    _canLoadMoreReceipts.value = page < totalPages && response.data.isNotEmpty()
                },
                onFailure = { e ->
                    if (e !is CancellationException) {
                        _receiptsError.value = extractErrorMessage(e, "Failed to load receipts")
                    }
                }
            )
            _isLoadingReceipts.value = false
        }
    }

    /**
     * Load next page for infinite scrolling
     */
    fun loadMoreCustomerReceipts(limit: Int = 10) {
        if (_isLoadingMoreReceipts.value || _isLoadingReceipts.value || !_canLoadMoreReceipts.value) return

        launchBusy {
            _isLoadingMoreReceipts.value = true
            val nextPage = _currentReceiptPage.value + 1

            val queryParams = mutableMapOf<String, Any>(
                "page" to nextPage,
                "limit" to limit
            )
            activeReceiptSearch?.let { queryParams["search"] = it }
            activeReceiptStatus?.let { queryParams["status"] = it }

            val result = repo.request<CustomerPaymentResponse> {
                get("/api/finance/sales-payments/view-all", queryParams)
            }

            result.fold(
                onSuccess = { response ->
                    val newItems = response.data
                    if (newItems.isNotEmpty()) {
                        _receiptsList.value += newItems
                        _currentReceiptPage.value = nextPage
                        _receiptsPagination.value = response.pagination

                        val totalPages = response.pagination?.totalPages ?: nextPage
                        _canLoadMoreReceipts.value = nextPage < totalPages
                    } else {
                        _canLoadMoreReceipts.value = false
                    }
                },
                onFailure = {
                    // Fail silently to allow retry on next scroll
                }
            )
            _isLoadingMoreReceipts.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── OUTSTANDING INVOICES PER CUSTOMER ──
    // ─────────────────────────────────────────────────────────────
    private val _outstandingInvoices = MutableStateFlow<List<CustomerOutstandingInvoiceItem>>(emptyList())
    val outstandingInvoices: StateFlow<List<CustomerOutstandingInvoiceItem>> = _outstandingInvoices.asStateFlow()

    private val _isLoadingOutstandingInvoices = MutableStateFlow(false)
    val isLoadingOutstandingInvoices: StateFlow<Boolean> = _isLoadingOutstandingInvoices.asStateFlow()

    /**
     * Fetch unpaid/outstanding invoices for the selected customer
     * Endpoint: GET /api/finance/customers/:customerId/outstanding-invoices
     */
    fun fetchCustomerOutstandingInvoices(customerId: String) {
        if (customerId.isBlank()) {
            _outstandingInvoices.value = emptyList()
            return
        }
        launchBusy {
            _isLoadingOutstandingInvoices.value = true
            val result = repo.request<CustomerOutstandingInvoicesResponse> {
                get("/api/finance/sales-invoices/outstanding/$customerId")
            }
            result.fold(
                onSuccess = { response ->
                    _outstandingInvoices.value = response.data
                },
                onFailure = {
                    _outstandingInvoices.value = emptyList()
                }
            )
            _isLoadingOutstandingInvoices.value = false
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── RECEIPT / PAYMENT DETAIL & VOID ──
    // ─────────────────────────────────────────────────────────────
    private val _receiptDetail = MutableStateFlow<CustomerPaymentDetailData?>(null)
    val receiptDetail: StateFlow<CustomerPaymentDetailData?> = _receiptDetail.asStateFlow()

    private val _isLoadingReceiptDetail = MutableStateFlow(false)
    val isLoadingReceiptDetail: StateFlow<Boolean> = _isLoadingReceiptDetail.asStateFlow()

    private val _receiptDetailError = MutableStateFlow<String?>(null)
    val receiptDetailError: StateFlow<String?> = _receiptDetailError.asStateFlow()

    /**
     * Fetch single payment receipt details
     */
    fun fetchReceiptDetail(paymentId: String) {
        if (paymentId.isBlank()) return
        launchBusy {
            _isLoadingReceiptDetail.value = true
            _receiptDetailError.value = null
            _receiptDetail.value = null

            val result = repo.request<CustomerPaymentDetailResponse> {
                get("/api/finance/sales-payments/view-one/$paymentId")
            }

            result.fold(
                onSuccess = { response ->
                    _receiptDetail.value = response.data
                },
                onFailure = { error ->
                    _receiptDetailError.value = extractErrorMessage(error, "Failed to load receipt details")
                }
            )
            _isLoadingReceiptDetail.value = false
        }
    }

    /**
     * Void a payment receipt
     */
    fun voidCustomerPayment(paymentId: String, reason: String = "Void requested", onSuccess: () -> Unit = {}) {
        if (paymentId.isBlank()) return
        launchBusy {
            val result = repo.request<GenericDeleteResponse> {
                post(
                    "/api/finance/sales-payments/void/$paymentId",
                    mapOf("reason" to reason)
                )
            }
            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        fetchReceiptDetail(paymentId)
                        refreshCustomerReceipts()
                        onSuccess()
                    }
                },
                onFailure = { /* Handle error */ }
            )
        }
    }

    private val _creditNotes = MutableStateFlow<List<CreditNoteItemDto>>(emptyList())
    val creditNotes: StateFlow<List<CreditNoteItemDto>> = _creditNotes.asStateFlow()
//
//    private val _isLoading = MutableStateFlow(false)
//    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedCreditNote = MutableStateFlow<CreditNoteItemDto?>(null)
    val selectedCreditNote: StateFlow<CreditNoteItemDto?> = _selectedCreditNote.asStateFlow()

    // State for Credit Note Allocations (Applied Invoices)
    private val _creditNoteAllocations = MutableStateFlow<List<CreditNoteAllocationItem>>(emptyList())
    val creditNoteAllocations: StateFlow<List<CreditNoteAllocationItem>> = _creditNoteAllocations.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Fetch credit note allocations by credit note ID
    fun fetchCreditNoteAllocations(creditNoteId: String) {
        if (creditNoteId.isBlank()) return
        viewModelScope.launch {
            repo.request<CreditNoteAllocationsResponse> {
                get("/api/finance/credit-notes/allocations/$creditNoteId")
            }.fold(
                onSuccess = { res -> _creditNoteAllocations.value = res.data },
                onFailure = { _creditNoteAllocations.value = emptyList() }
            )
        }
    }


    init {
        fetchCreditNotes()
    }

    fun fetchCreditNotes(search: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val queryParams = mutableMapOf<String, Any>("page" to 1, "limit" to 20)
            if (!search.isNullOrBlank()) queryParams["search"] = search.trim()

            repo.request<CreditNoteListResponse> {
                get("/api/finance/credit-notes/view-all", queryParams)
            }.fold(
                onSuccess = { res ->
                    _creditNotes.value = res.data
                },
                onFailure = { err ->
                    _errorMessage.value = err.message ?: "Failed to load credit notes"
                }
            )
            _isLoading.value = false
        }
    }

    fun fetchCreditNoteById(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repo.request<CreditNoteSingleResponse> {
                get("/api/finance/credit-notes/view-one/$id")
            }.fold(
                onSuccess = { res -> _selectedCreditNote.value = res.data },
                onFailure = { err -> _errorMessage.value = err.message }
            )
            _isLoading.value = false
        }
    }

    fun createCreditNote(request: CreateCreditNoteRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repo.request<CreditNoteSingleResponse> {
                post("/api/finance/credit-notes/create", request)
            }.fold(
                onSuccess = {
                    fetchCreditNotes()
                    onSuccess()
                },
                onFailure = { err -> _errorMessage.value = err.message }
            )
            _isSubmitting.value = false
        }
    }
    /**
     * Standalone Send Credit Note API:
     * POST /api/finance/credit-notes/send/{id}
     */
    fun sendCreditNote(creditNoteId: String, onSuccess: () -> Unit = {}) {
        if (creditNoteId.isBlank()) {
            _errorMessage.value = "Credit Note ID is missing."
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            _errorMessage.value = null

            // Passing emptyMap<String, Any>() ensures OkHttp creates a valid POST request body
            val result = repo.request<SendCreditNoteResponse> {
                post(
                    "/api/finance/credit-notes/send/$creditNoteId",
                    emptyMap<String, Any>()
                )
            }

            result.fold(
                onSuccess = { res ->
                    // Refresh both the list and the current view-one screen
                    fetchCreditNotes()
                    fetchCreditNoteById(creditNoteId)
                    _isSubmitting.value = false
                    onSuccess()
                },
                onFailure = { err ->
                    val errorMsg = extractErrorMessage(err, "Failed to send credit note")
                    _errorMessage.value = errorMsg
                    _isSubmitting.value = false
                }
            )
        }
    }

    /**
     * Create & Send Chained API:
     * 1. Calls POST /api/finance/credit-notes/create
     * 2. Takes the generated ID (_id) from response
     * 3. Calls POST /api/finance/credit-notes/send/{id} (Posts to General Ledger)
     */
    fun createAndSendCreditNote(
        request: CreateCreditNoteRequest,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _errorMessage.value = null

            // Step 1: Create Credit Note
            val createResult = repo.request<CreditNoteSingleResponse> {
                post("/api/finance/credit-notes/create", request)
            }

            createResult.fold(
                onSuccess = { createResponse ->
                    val creditNoteId = createResponse.data?.id ?: createResponse.data?.id

                    if (creditNoteId.isNullOrBlank()) {
                        _errorMessage.value = "Credit note created, but ID was missing for sending."
                        fetchCreditNotes()
                        _isSubmitting.value = false
                        return@fold
                    }

                    // Step 2: Send & Post to Ledger with the received ID in URL Path
                    val sendResult = repo.request<SendCreditNoteResponse> {
                        post("/api/finance/credit-notes/send/$creditNoteId")
                    }

                    sendResult.fold(
                        onSuccess = {
                            fetchCreditNotes()
                            _isSubmitting.value = false
                            onSuccess()
                        },
                        onFailure = { sendError ->
                            _errorMessage.value = "Created as draft, but failed to send to ledger: ${sendError.message}"
                            fetchCreditNotes()
                            _isSubmitting.value = false
                        }
                    )
                },
                onFailure = { err ->
                    _errorMessage.value = err.message ?: "Failed to create credit note"
                    _isSubmitting.value = false
                }
            )
        }
    }

    fun deleteCreditNote(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            repo.request<CreditNoteSingleResponse> {
                delete("/api/finance/credit-notes/delete-one/$id")
            }.fold(
                onSuccess = {
                    fetchCreditNotes()
                    onSuccess()
                },
                onFailure = { err -> _errorMessage.value = err.message }
            )
            _isLoading.value = false
        }
    }

    // ── Inside FinanceViewModel Class ──
    private val _applyCreditState = MutableStateFlow<ApplyCreditState>(ApplyCreditState.Idle)
    val applyCreditState: StateFlow<ApplyCreditState> = _applyCreditState.asStateFlow()

    fun resetApplyCreditState() {
        _applyCreditState.value = ApplyCreditState.Idle
    }

    /**
     * Apply Credit Note balance to an outstanding sales invoice
     * Endpoint: POST /api/finance/credit-notes/apply-to-invoice
     */
    fun applyCreditNoteToInvoice(
        request: ApplyCreditToInvoiceRequest,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _applyCreditState.value = ApplyCreditState.Loading

            val result = repo.request<ApplyCreditToInvoiceResponse> {
                post("/api/finance/credit-notes/apply-to-invoice", request)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        _applyCreditState.value = ApplyCreditState.Success(res.message)
                        // Refresh current credit note details, allocations, and list
                        fetchCreditNoteById(request.creditNoteId)
                        fetchCreditNoteAllocations(request.creditNoteId)
                        fetchCreditNotes()
                        onSuccess(res.message)
                    } else {
                        _applyCreditState.value = ApplyCreditState.Error(
                            res.message.ifBlank { "Failed to apply credit to invoice." }
                        )
                    }
                },
                onFailure = { err ->
                    _applyCreditState.value = ApplyCreditState.Error(
                        extractErrorMessage(err, "Failed to apply credit to invoice.")
                    )
                }
            )
        }
    }

    // ── Inside FinanceViewModel Class ──
    private val _voidCreditNoteState = MutableStateFlow<VoidCreditNoteState>(VoidCreditNoteState.Idle)
    val voidCreditNoteState: StateFlow<VoidCreditNoteState> = _voidCreditNoteState.asStateFlow()

    fun resetVoidCreditNoteState() {
        _voidCreditNoteState.value = VoidCreditNoteState.Idle
    }

    /**
     * Void Credit Note and Reverse General Ledger API
     * Endpoint: POST /api/finance/credit-notes/void/{id}
     */
    fun voidCreditNote(
        creditNoteId: String,
        reason: String,
        onSuccess: (String) -> Unit = {}
    ) {
        if (creditNoteId.isBlank()) return
        viewModelScope.launch {
            _voidCreditNoteState.value = VoidCreditNoteState.Loading
            _isSubmitting.value = true
            _errorMessage.value = null

            // Use VoidCreditNoteResponse so Gson doesn't fail when customerId is a String
            val result = repo.request<VoidCreditNoteResponse> {
                post(
                    "/api/finance/credit-notes/void/$creditNoteId",
                    mapOf("reason" to reason.trim())
                )
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val msg = res.message?.ifBlank { "Credit Note voided and ledger reversed successfully." }
                            ?: "Credit Note voided and ledger reversed successfully."

                        _voidCreditNoteState.value = VoidCreditNoteState.Success(msg)

                        // Full refresh: current detail item, applied allocations, and credit note list
                        fetchCreditNotes()
                        fetchCreditNoteById(creditNoteId)
                        fetchCreditNoteAllocations(creditNoteId)
                        _isSubmitting.value = false
                        onSuccess(msg)
                    } else {
                        val errorMsg = res.message?.ifBlank { "Failed to void credit note" }
                            ?: "Failed to void credit note"

                        _voidCreditNoteState.value = VoidCreditNoteState.Error(errorMsg)
                        _errorMessage.value = errorMsg
                        _isSubmitting.value = false
                    }
                },
                onFailure = { err ->
                    val errorMsg = extractErrorMessage(err, "Failed to void credit note")
                    _voidCreditNoteState.value = VoidCreditNoteState.Error(errorMsg)
                    _errorMessage.value = errorMsg
                    _isSubmitting.value = false
                }
            )
        }
    }

//    /**
//     * Standalone Send Credit Note API:
//     * POST /api/finance/credit-notes/send/{id}
//     */
//    fun sendCreditNote(creditNoteId: String, onSuccess: () -> Unit = {}) {
//        if (creditNoteId.isBlank()) return
//        viewModelScope.launch {
//            _isSubmitting.value = true
//            _errorMessage.value = null
//
//            val result = repo.request<SendCreditNoteResponse> {
//                post(
//                    "/api/finance/credit-notes/send/$creditNoteId",
//                    emptyMap<String, Any>()
//                )
//            }
//
//            result.fold(
//                onSuccess = { res ->
//                    // Full refresh: current detail item, applied allocations, and credit note list
//                    fetchCreditNotes()
//                    fetchCreditNoteById(creditNoteId)
//                    fetchCreditNoteAllocations(creditNoteId)
//                    _isSubmitting.value = false
//                    onSuccess()
//                },
//                onFailure = { err ->
//                    _errorMessage.value = extractErrorMessage(err, "Failed to send credit note")
//                    _isSubmitting.value = false
//                }
//            )
//        }
//    }

    // ─────────────────────────────────────────────────────────────
    // ── CASH DRAWER SHIFTS / CASH BOOKS STATE ──
    // ─────────────────────────────────────────────────────────────
    private val _cashShifts = MutableStateFlow<List<CashDrawerShiftItemDto>>(emptyList())
    val cashShifts: StateFlow<List<CashDrawerShiftItemDto>> = _cashShifts.asStateFlow()

    private val _selectedCashShift = MutableStateFlow<CashDrawerShiftItemDto?>(null)
    val selectedCashShift: StateFlow<CashDrawerShiftItemDto?> = _selectedCashShift.asStateFlow()

    private val _isLoadingCashShifts = MutableStateFlow(false)
    val isLoadingCashShifts: StateFlow<Boolean> = _isLoadingCashShifts.asStateFlow()

    private val _cashShiftsPagingState = MutableStateFlow(PagingUiState<CashDrawerShiftItemDto>())
    val cashShiftsPagingState: StateFlow<PagingUiState<CashDrawerShiftItemDto>> =
        _cashShiftsPagingState.asStateFlow()

    private var cashShiftCurrentPage = 1
    private val cashShiftPageSize = 10

    fun loadMoreCashShifts() {
        val current = _cashShiftsPagingState.value
        if (current.isInitialLoading || current.isLoadingMore || !current.canLoadMore) return
        cashShiftCurrentPage += 1
        val all = _cashShifts.value
        val paged = all.take(cashShiftCurrentPage * cashShiftPageSize)
        _cashShiftsPagingState.value = PagingUiState(
            items = paged,
            isInitialLoading = false,
            isLoadingMore = false,
            canLoadMore = paged.size < all.size
        )
    }

    /**
     * Fetch all Cash Drawer Shifts / Cash Books
     * Endpoint: GET /api/finance/pos/shifts/view-all
     */
    fun fetchCashShifts(search: String? = null) {
        viewModelScope.launch {
            _isLoadingCashShifts.value = true
            cashShiftCurrentPage = 1
            _cashShiftsPagingState.value = PagingUiState(isInitialLoading = true)

            val queryParams = mutableMapOf<String, Any>()
            if (!search.isNullOrBlank()) queryParams["search"] = search.trim()

            repo.request<CashDrawerShiftListResponse> {
                get("/api/finance/cash-drawer/shifts", queryParams)
            }.fold(
                onSuccess = { res ->
                    _cashShifts.value = res.data
                    val paged = res.data.take(cashShiftPageSize)
                    _cashShiftsPagingState.value = PagingUiState(
                        items = paged,
                        isInitialLoading = false,
                        isLoadingMore = false,
                        canLoadMore = paged.size < res.data.size
                    )
                },
                onFailure = {
                    _cashShifts.value = emptyList()
                    _cashShiftsPagingState.value = PagingUiState(isInitialLoading = false)
                }
            )
            _isLoadingCashShifts.value = false
        }
    }

    /**
     * Fetch Single Cash Drawer Shift Detail by ID
     * Endpoint: GET /api/finance/pos/shifts/view-one/{id}
     */
    fun fetchCashShiftById(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            _isLoadingCashShifts.value = true
            _selectedCashShift.value = null
            repo.request<CashDrawerShiftDetailResponse> {
                get("/api/finance/cash-drawer/shifts/$id")
            }.fold(
                onSuccess = { res -> _selectedCashShift.value = res.data },
                onFailure = { _selectedCashShift.value = null }
            )
            _isLoadingCashShifts.value = false
        }
    }


    // ── Inside FinanceViewModel Class ──
    private val _openCashShiftState = MutableStateFlow<OpenCashShiftState>(OpenCashShiftState.Idle)
    val openCashShiftState: StateFlow<OpenCashShiftState> = _openCashShiftState.asStateFlow()

    fun resetOpenCashShiftState() {
        _openCashShiftState.value = OpenCashShiftState.Idle
    }

    /**
     * Open a New Cash Drawer Shift Session
     * Endpoint: POST /api/finance/cash-drawer/shifts/open
     */
    fun openCashDrawerShift(
        request: OpenCashShiftRequest,
        onSuccess: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _openCashShiftState.value = OpenCashShiftState.Loading
            _isSubmitting.value = true
            _errorMessage.value = null

            val result = repo.request<OpenCashShiftResponse> {
                post("/api/finance/cash-drawer/open", request)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val msg = res.message ?: "Cash shift session opened successfully."
                        _openCashShiftState.value = OpenCashShiftState.Success(msg)
                        fetchCashShifts() // Refresh cash drawer list immediately
                        _isSubmitting.value = false
                        onSuccess(msg)
                    } else {
                        val errorMsg = res.message ?: "Failed to open cash drawer shift."
                        _openCashShiftState.value = OpenCashShiftState.Error(errorMsg)
                        _isSubmitting.value = false
                    }
                },
                onFailure = { err ->
                    val errorMsg = extractErrorMessage(err, "Failed to open cash drawer shift.")
                    _openCashShiftState.value = OpenCashShiftState.Error(errorMsg)
                    _isSubmitting.value = false
                }
            )
        }
    }

    // ── Inside FinanceViewModel Class ──
    private val _closeCashShiftState = MutableStateFlow<CloseCashShiftState>(CloseCashShiftState.Idle)
    val closeCashShiftState: StateFlow<CloseCashShiftState> = _closeCashShiftState.asStateFlow()

    fun resetCloseCashShiftState() {
        _closeCashShiftState.value = CloseCashShiftState.Idle
    }

    /**
     * Close and Tally a Cash Drawer Shift Session
     * Endpoint: POST /api/finance/cash-drawer/shifts/close/{id}
     */
    fun closeCashDrawerShift(
        shiftId: String,
        request: CloseCashShiftRequest,
        onSuccess: (String) -> Unit = {}
    ) {
        if (shiftId.isBlank()) return
        viewModelScope.launch {
            _closeCashShiftState.value = CloseCashShiftState.Loading
            _isSubmitting.value = true
            _errorMessage.value = null

            val result = repo.request<CloseCashShiftResponse> {
                post("/api/finance/cash-drawer/close/$shiftId", request)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val msg = res.message ?: "Cash drawer shift closed and tallied successfully."
                        _closeCashShiftState.value = CloseCashShiftState.Success(msg)
                        // Refresh current shift view and list
                        fetchCashShiftById(shiftId)
                        fetchCashShifts()
                        _isSubmitting.value = false
                        onSuccess(msg)
                    } else {
                        val errorMsg = res.message ?: "Failed to close cash drawer shift."
                        _closeCashShiftState.value = CloseCashShiftState.Error(errorMsg)
                        _isSubmitting.value = false
                    }
                },
                onFailure = { err ->
                    val errorMsg = extractErrorMessage(err, "Failed to close cash drawer shift.")
                    _closeCashShiftState.value = CloseCashShiftState.Error(errorMsg)
                    _isSubmitting.value = false
                }
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── BANK ACCOUNTS STATE ──
    // ─────────────────────────────────────────────────────────────
    private val _bankAccounts = MutableStateFlow<List<BankAccountItemDto>>(emptyList())
    val bankAccounts: StateFlow<List<BankAccountItemDto>> = _bankAccounts.asStateFlow()

    private val _selectedBankAccount = MutableStateFlow<BankAccountItemDto?>(null)
    val selectedBankAccount: StateFlow<BankAccountItemDto?> = _selectedBankAccount.asStateFlow()

    private val _isLoadingBankAccounts = MutableStateFlow(false)
    val isLoadingBankAccounts: StateFlow<Boolean> = _isLoadingBankAccounts.asStateFlow()

    private val _bankAccountsPagingState = MutableStateFlow(PagingUiState<BankAccountItemDto>())
    val bankAccountsPagingState: StateFlow<PagingUiState<BankAccountItemDto>> =
        _bankAccountsPagingState.asStateFlow()

    private var bankAccountCurrentPage = 1
    private val bankAccountPageSize = 10

    fun loadMoreBankAccounts() {
        val current = _bankAccountsPagingState.value
        if (current.isInitialLoading || current.isLoadingMore || !current.canLoadMore) return
        bankAccountCurrentPage += 1
        val all = _bankAccounts.value
        val paged = all.take(bankAccountCurrentPage * bankAccountPageSize)
        _bankAccountsPagingState.value = PagingUiState(
            items = paged,
            isInitialLoading = false,
            isLoadingMore = false,
            canLoadMore = paged.size < all.size
        )
    }

    /**
     * Fetch all Bank Accounts
     * Endpoint: GET /api/finance/banking/accounts
     */
    fun fetchBankAccounts(search: String? = null) {
        viewModelScope.launch {
            _isLoadingBankAccounts.value = true
            bankAccountCurrentPage = 1
            _bankAccountsPagingState.value = PagingUiState(isInitialLoading = true)

            val queryParams = mutableMapOf<String, Any>()
            if (!search.isNullOrBlank()) queryParams["search"] = search.trim()

            repo.request<BankAccountListResponse> {
                get("/api/finance/bank-accounts/view-all", queryParams)
            }.fold(
                onSuccess = { res ->
                    _bankAccounts.value = res.data
                    val paged = res.data.take(bankAccountPageSize)
                    _bankAccountsPagingState.value = PagingUiState(
                        items = paged,
                        isInitialLoading = false,
                        isLoadingMore = false,
                        canLoadMore = paged.size < res.data.size
                    )
                },
                onFailure = {
                    _bankAccounts.value = emptyList()
                    _bankAccountsPagingState.value = PagingUiState(isInitialLoading = false)
                }
            )
            _isLoadingBankAccounts.value = false
        }
    }

    /**
     * Fetch Single Bank Account Detail by ID
     * Endpoint: GET /api/finance/banking/accounts/{id}
     */
    fun fetchBankAccountById(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            _isLoadingBankAccounts.value = true
            _selectedBankAccount.value = null
            repo.request<BankAccountDetailResponse> {
                get("/api/finance/bank-accounts/view-one/$id")
            }.fold(
                onSuccess = { res -> _selectedBankAccount.value = res.data },
                onFailure = { _selectedBankAccount.value = null }
            )
            _isLoadingBankAccounts.value = false
        }
    }

    /**
     * Create New Bank Account
     * Endpoint: POST /api/finance/banking/accounts
     */
    fun createBankAccount(
        request: CreateBankAccountRequest,
        onSuccess: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _errorMessage.value = null

            val result = repo.request<BankAccountDetailResponse> {
                post("/api/finance/bank-accounts/create", request)
            }

            result.fold(
                onSuccess = { res ->
                    _isSubmitting.value = false
                    fetchBankAccounts()
                    onSuccess(res.message ?: "Bank account created successfully.")
                },
                onFailure = { err ->
                    _errorMessage.value = extractErrorMessage(err, "Failed to create bank account")
                    _isSubmitting.value = false
                }
            )
        }
    }

    private val _bankAccountActionState = MutableStateFlow<BankAccountActionState>(BankAccountActionState.Idle)
    val bankAccountActionState: StateFlow<BankAccountActionState> = _bankAccountActionState.asStateFlow()

    fun resetBankAccountActionState() {
        _bankAccountActionState.value = BankAccountActionState.Idle
    }

    /**
     * Set Bank Account as Organization Default
     * Endpoint: POST /api/finance/banking/accounts/{id}/set-default
     */
    fun setBankAccountAsDefault(
        accountId: String,
        onSuccess: (String) -> Unit = {}
    ) {
        if (accountId.isBlank()) return
        viewModelScope.launch {
            _bankAccountActionState.value = BankAccountActionState.Loading
            _isSubmitting.value = true
            _errorMessage.value = null

            val result = repo.request<SetDefaultBankAccountResponse> {
                patch(
                    "/api/finance/bank-accounts/set-default/$accountId",
                    emptyMap<String, Any>()
                )
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val msg = res.message ?: "Bank account set as organization default."
                        _bankAccountActionState.value = BankAccountActionState.Success(msg)
                        fetchBankAccounts()
                        _isSubmitting.value = false
                        onSuccess(msg)
                    } else {
                        val errorMsg = res.message ?: "Failed to set bank account as default."
                        _bankAccountActionState.value = BankAccountActionState.Error(errorMsg)
                        _isSubmitting.value = false
                    }
                },
                onFailure = { err ->
                    val errorMsg = extractErrorMessage(err, "Failed to set bank account as default.")
                    _bankAccountActionState.value = BankAccountActionState.Error(errorMsg)
                    _isSubmitting.value = false
                }
            )
        }
    }

    /**
     * Archive Bank Account
     * Endpoint: POST /api/finance/banking/accounts/{id}/archive
     * (or DELETE /api/finance/banking/accounts/{id})
     */
    fun archiveBankAccount(
        accountId: String,
        onSuccess: (String) -> Unit = {}
    ) {
        if (accountId.isBlank()) return
        viewModelScope.launch {
            _bankAccountActionState.value = BankAccountActionState.Loading
            _isSubmitting.value = true
            _errorMessage.value = null

            val result = repo.request<ArchiveBankAccountResponse> {
                post(
                    "/api/finance/bank-accounts/delete-one/$accountId",
                    emptyMap<String, Any>()
                )
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val msg = res.message ?: "Bank account successfully archived."
                        _bankAccountActionState.value = BankAccountActionState.Success(msg)
                        fetchBankAccounts()
                        _isSubmitting.value = false
                        onSuccess(msg)
                    } else {
                        val errorMsg = res.message ?: "Failed to archive bank account."
                        _bankAccountActionState.value = BankAccountActionState.Error(errorMsg)
                        _isSubmitting.value = false
                    }
                },
                onFailure = { err ->
                    val errorMsg = extractErrorMessage(err, "Failed to archive bank account.")
                    _bankAccountActionState.value = BankAccountActionState.Error(errorMsg)
                    _isSubmitting.value = false
                }
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── BANK STATEMENTS (List, Pagination & Import) STATE ──
    // ─────────────────────────────────────────────────────────────

    /**
     * Fetch Bank Statements with Pagination & Search
     * Endpoint: GET /api/finance/bank-statements/view-all
     */
    fun fetchBankStatements(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null
    ) {
        fetchStatementsJob?.cancel()
        fetchStatementsJob = launchBusy {
            _isLoadingStatements.value = true
            _bankStatementError.value = null
            _currentStatementPage.value = page
            activeStatementSearch = search?.trim()?.ifBlank { null }

            _bankStatementsPagingState.value = PagingUiState(
                items = emptyList(),
                isInitialLoading = true,
                isLoadingMore = false,
                canLoadMore = false
            )

            val queryParams = mutableMapOf<String, Any>(
                "page" to page,
                "limit" to limit
            )
            activeStatementSearch?.let { queryParams["search"] = it }

            val result = repo.request<BankStatementListResponse> {
                get("/api/finance/bank-statements/view-all", queryParams)
            }

            result.fold(
                onSuccess = { response ->
                    _bankStatements.value = response.data
                    _statementPagination.value = response.pagination
                    val totalPages = response.pagination?.totalPages ?: 1
                    val canLoadMore = page < totalPages && response.data.isNotEmpty()
                    _canLoadMoreStatements.value = canLoadMore
                    _bankStatementsPagingState.value = PagingUiState(
                        items = response.data,
                        isInitialLoading = false,
                        isLoadingMore = false,
                        canLoadMore = canLoadMore
                    )
                },
                onFailure = { e ->
                    if (e !is CancellationException) {
                        _bankStatementError.value = extractErrorMessage(e, "Failed to load bank statements")
                        _bankStatementsPagingState.value = PagingUiState(isInitialLoading = false)
                    }
                }
            )
            _isLoadingStatements.value = false
        }
    }

    /**
     * Infinite Scroll Pagination for Bank Statements
     */
    fun loadMoreBankStatements(limit: Int = 10) {
        if (_isLoadingMoreStatements.value || _isLoadingStatements.value || !_canLoadMoreStatements.value) return

        launchBusy {
            _isLoadingMoreStatements.value = true
            _bankStatementsPagingState.value = _bankStatementsPagingState.value.copy(isLoadingMore = true)
            val nextPage = _currentStatementPage.value + 1

            val queryParams = mutableMapOf<String, Any>(
                "page" to nextPage,
                "limit" to limit
            )
            activeStatementSearch?.let { queryParams["search"] = it }

            val result = repo.request<BankStatementListResponse> {
                get("/api/finance/bank-statements/view-all", queryParams)
            }

            result.fold(
                onSuccess = { response ->
                    val newItems = response.data
                    if (newItems.isNotEmpty()) {
                        val merged = (_bankStatements.value + newItems).distinctBy { it.id }
                        _bankStatements.value = merged
                        _currentStatementPage.value = nextPage
                        _statementPagination.value = response.pagination
                        val totalPages = response.pagination?.totalPages ?: nextPage
                        val canLoadMore = nextPage < totalPages
                        _canLoadMoreStatements.value = canLoadMore
                        _bankStatementsPagingState.value = PagingUiState(
                            items = merged,
                            isInitialLoading = false,
                            isLoadingMore = false,
                            canLoadMore = canLoadMore
                        )
                    } else {
                        _canLoadMoreStatements.value = false
                        _bankStatementsPagingState.value = _bankStatementsPagingState.value.copy(
                            isLoadingMore = false,
                            canLoadMore = false
                        )
                    }
                },
                onFailure = {
                    _bankStatementsPagingState.value = _bankStatementsPagingState.value.copy(isLoadingMore = false)
                }
            )
            _isLoadingMoreStatements.value = false
        }
    }

    fun refreshBankStatements() {
        fetchBankStatements(page = 1, search = activeStatementSearch)
    }

    /**
     * Submit Import Bank Statement Request
     * Endpoint: POST /api/finance/bank-statements/import
     */
    fun importBankStatement(
        request: ImportBankStatementRequest,
        onSuccess: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _importStatementState.value = ImportBankStatementState.Loading

            val result = repo.request<ImportBankStatementResponse> {
                post("/api/finance/bank-statements/import", request)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val msg = res.message.ifBlank { "Bank statement imported successfully." }
                        _importStatementState.value = ImportBankStatementState.Success(msg)
                        refreshBankStatements()
                        onSuccess(msg)
                    } else {
                        _importStatementState.value = ImportBankStatementState.Error(
                            res.message.ifBlank { "Failed to import bank statement." }
                        )
                    }
                },
                onFailure = { err ->
                    _importStatementState.value = ImportBankStatementState.Error(
                        extractErrorMessage(err, "Failed to import bank statement.")
                    )
                }
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── BANK STATEMENT DETAIL & ACTIONS STATE ──
    // ─────────────────────────────────────────────────────────────
    private val _statementDetail = MutableStateFlow<BankStatementDetailData?>(null)
    val statementDetail: StateFlow<BankStatementDetailData?> = _statementDetail.asStateFlow()

    private val _isLoadingStatementDetail = MutableStateFlow(false)
    val isLoadingStatementDetail: StateFlow<Boolean> = _isLoadingStatementDetail.asStateFlow()

    private val _statementDetailError = MutableStateFlow<String?>(null)
    val statementDetailError: StateFlow<String?> = _statementDetailError.asStateFlow()

    private val _isReconciling = MutableStateFlow(false)
    val isReconciling: StateFlow<Boolean> = _isReconciling.asStateFlow()

    /**
     * Fetch Single Bank Statement Detail
     * Endpoint: GET /api/finance/bank-statements/view-one/{id}
     */
    fun fetchBankStatementDetail(statementId: String) {
        if (statementId.isBlank()) return
        launchBusy {
            _isLoadingStatementDetail.value = true
            _statementDetailError.value = null
            val result = repo.request<BankStatementDetailResponse> {
                get("/api/finance/bank-statements/view-one/$statementId")
            }
            result.fold(
                onSuccess = { response ->
                    _statementDetail.value = response.data
                },
                onFailure = { error ->
                    _statementDetailError.value = extractErrorMessage(error, "Failed to load statement details")
                }
            )
            _isLoadingStatementDetail.value = false
        }
    }

    /**
     * Manual Match Statement Line
     * Endpoint: POST /api/finance/bank-statements/match-line/{statementId}
     */
    fun manualMatchStatementLine(
        statementId: String,
        request: ManualMatchRequest,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isReconciling.value = true
            val result = repo.request<BankStatementDetailResponse> {
                post("/api/finance/bank-statements/manual-match/$statementId", request)
            }
            result.fold(
                onSuccess = { response ->
                    _isReconciling.value = false
                    if (response.success) {
                        _statementDetail.value = response.data
                        refreshBankStatements()
                        onSuccess(response.message.ifBlank { "Line matched successfully." })
                    } else {
                        onError(response.message.ifBlank { "Failed to match line." })
                    }
                },
                onFailure = { error ->
                    _isReconciling.value = false
                    onError(extractErrorMessage(error, "Failed to match line."))
                }
            )
        }
    }

    /**
     * Unmatch Statement Line
     * Endpoint: POST /api/finance/bank-statements/unmatch-line/{statementId}
     */
    fun unmatchStatementLine(
        statementId: String,
        statementLineId: String,
        notes: String = "Manual unmatch requested by accountant",
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isReconciling.value = true
            val payload = UnmatchStatementLineRequest(statementLineId = statementLineId, notes = notes)
            val result = repo.request<BankStatementDetailResponse> {
                post("/api/finance/bank-statements/unmatch/$statementId", payload)
            }
            result.fold(
                onSuccess = { response ->
                    _isReconciling.value = false
                    if (response.success) {
                        _statementDetail.value = response.data
                        refreshBankStatements()
                        onSuccess(response.message.ifBlank { "Line unmatched successfully." })
                    } else {
                        onError(response.message.ifBlank { "Failed to unmatch line." })
                    }
                },
                onFailure = { error ->
                    _isReconciling.value = false
                    onError(extractErrorMessage(error, "Failed to unmatch line."))
                }
            )
        }
    }

    /**
     * Run RBS Auto-Reconciliation Algorithm
     * Endpoint: POST /api/finance/bank-statements/auto-reconcile/{statementId}
     */
    fun runRbsAutoReconciliation(
        statementId: String,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isReconciling.value = true
            val result = repo.request<AutoReconcileResponse> {
                post("/api/finance/bank-statements/auto-reconcile/$statementId", emptyMap<String, Any>())
            }
            result.fold(
                onSuccess = { response ->
                    _isReconciling.value = false
                    if (response.success) {
                        fetchBankStatementDetail(statementId)
                        refreshBankStatements()
                        onSuccess(response.message.ifBlank { "Auto-reconciliation executed successfully." })
                    } else {
                        onError(response.message.ifBlank { "Failed to run auto-reconciliation." })
                    }
                },
                onFailure = { error ->
                    _isReconciling.value = false
                    onError(extractErrorMessage(error, "Auto-reconciliation failed."))
                }
            )
        }
    }

    /**
     * Archive Bank Statement
     * Endpoint: POST /api/finance/bank-statements/archive/{id} (or DELETE /api/finance/bank-statements/delete-one/{id})
     */
    fun archiveBankStatement(
        statementId: String,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isReconciling.value = true
            val result = repo.request<GenericDeleteResponse> {
                delete("/api/finance/bank-statements/delete-one/$statementId")
            }
            result.fold(
                onSuccess = { response ->
                    _isReconciling.value = false
                    if (response.success) {
                        refreshBankStatements()
                        onSuccess(response.message ?: "Bank statement successfully archived.")
                    } else {
                        onError(response.message ?: "Failed to archive bank statement.")
                    }
                },
                onFailure = { error ->
                    _isReconciling.value = false
                    onError(extractErrorMessage(error, "Failed to archive bank statement."))
                }
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── PURCHASE RETURN ACTION STATE & APIs ──
    // ─────────────────────────────────────────────────────────────
    private val _returnActionState = MutableStateFlow<PurchaseReturnActionState>(PurchaseReturnActionState.Idle)
    val returnActionState: StateFlow<PurchaseReturnActionState> = _returnActionState.asStateFlow()

    fun resetReturnActionState() {
        _returnActionState.value = PurchaseReturnActionState.Idle
    }

    /**
     * Approve Purchase Return
     * Endpoint: POST /api/inventory/purchase-return/approve/{id}
     */
    fun approvePurchaseReturn(returnId: String, onSuccess: (String) -> Unit = {}) {
        if (returnId.isBlank()) return
        viewModelScope.launch {
            _returnActionState.value = PurchaseReturnActionState.Loading
            val result = repo.request<GenericReturnActionResponse> {
                post("/api/inventory/purchase-return/$returnId/approve", emptyMap<String, Any>())
            }
            result.fold(
                onSuccess = { response ->
                    val msg = response.message ?: "Purchase return approved successfully."
                    _returnActionState.value = PurchaseReturnActionState.Success(msg)
                    fetchPurchaseReturnDetail(returnId) // Reloads the populated details
                    fetchPurchaseReturns()
                    onSuccess(msg)
                },
                onFailure = { error ->
                    val err = extractErrorMessage(error, "Failed to approve purchase return.")
                    _returnActionState.value = PurchaseReturnActionState.Error(err)
                }
            )
        }
    }

    /**
     * Reject Purchase Return
     * Endpoint: POST /api/inventory/purchase-return/reject/{id}
     */
    fun rejectPurchaseReturn(
        returnId: String,
        rejectionReason: String,
        onSuccess: (String) -> Unit = {}
    ) {
        if (returnId.isBlank()) return
        viewModelScope.launch {
            _returnActionState.value = PurchaseReturnActionState.Loading
            val result = repo.request<GenericReturnActionResponse> {
                post(
                    "/api/inventory/purchase-return/$returnId/reject",
                    RejectPurchaseReturnRequest(rejectionReason = rejectionReason.trim())
                )
            }
            result.fold(
                onSuccess = { response ->
                    val msg = response.message ?: "Purchase return rejected successfully."
                    _returnActionState.value = PurchaseReturnActionState.Success(msg)
                    fetchPurchaseReturnDetail(returnId)
                    fetchPurchaseReturns()
                    onSuccess(msg)
                },
                onFailure = { error ->
                    val err = extractErrorMessage(error, "Failed to reject purchase return.")
                    _returnActionState.value = PurchaseReturnActionState.Error(err)
                }
            )
        }
    }

    /**
     * Ship Goods for Purchase Return
     * Endpoint: POST /api/inventory/purchase-return/ship/{id}
     */
    fun shipPurchaseReturnGoods(returnId: String, onSuccess: (String) -> Unit = {}) {
        if (returnId.isBlank()) return
        viewModelScope.launch {
            _returnActionState.value = PurchaseReturnActionState.Loading
            val result = repo.request<GenericReturnActionResponse> {
                post("/api/inventory/purchase-return/$returnId/ship", emptyMap<String, Any>())
            }
            result.fold(
                onSuccess = { response ->
                    val msg = response.message ?: "Goods marked as shipped successfully."
                    _returnActionState.value = PurchaseReturnActionState.Success(msg)
                    fetchPurchaseReturnDetail(returnId)
                    fetchPurchaseReturns()
                    onSuccess(msg)
                },
                onFailure = { error ->
                    val err = extractErrorMessage(error, "Failed to ship goods.")
                    _returnActionState.value = PurchaseReturnActionState.Error(err)
                }
            )
        }
    }

    /**
     * Mark Purchase Return Received by Supplier
     * Endpoint: POST /api/inventory/purchase-return/mark-received/{id}
     */
    fun markPurchaseReturnReceived(returnId: String, onSuccess: (String) -> Unit = {}) {
        if (returnId.isBlank()) return
        viewModelScope.launch {
            _returnActionState.value = PurchaseReturnActionState.Loading
            val result = repo.request<GenericReturnActionResponse> {
                post("/api/inventory/purchase-return/$returnId/mark-received", emptyMap<String, Any>())
            }
            result.fold(
                onSuccess = { response ->
                    val msg = response.message ?: "Goods marked as received by supplier."
                    _returnActionState.value = PurchaseReturnActionState.Success(msg)
                    fetchPurchaseReturnDetail(returnId)
                    fetchPurchaseReturns()
                    onSuccess(msg)
                },
                onFailure = { error ->
                    val err = extractErrorMessage(error, "Failed to mark as received.")
                    _returnActionState.value = PurchaseReturnActionState.Error(err)
                }
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ── PURCHASE RETURN: RECEIVES BY PO & GRN RETURNABLE ITEMS ──
    // ─────────────────────────────────────────────────────────────
    private val _grnReceivesList = MutableStateFlow<List<PurchaseReceiveItem>>(emptyList())
    val grnReceivesList: StateFlow<List<PurchaseReceiveItem>> = _grnReceivesList.asStateFlow()

    private val _isLoadingGrnReceives = MutableStateFlow(false)
    val isLoadingGrnReceives: StateFlow<Boolean> = _isLoadingGrnReceives.asStateFlow()

    private val _returnableGrnData = MutableStateFlow<PurchaseReturnReceiveData?>(null)
    val returnableGrnData: StateFlow<PurchaseReturnReceiveData?> = _returnableGrnData.asStateFlow()

    private val _isLoadingReturnableItems = MutableStateFlow(false)
    val isLoadingReturnableItems: StateFlow<Boolean> = _isLoadingReturnableItems.asStateFlow()

    /**
     * Fetch all GRNs for the chosen Purchase Order
     * Endpoint: GET /api/inventory/purchase-receive/view-all?poId={poId}&limit=500
     */
    fun fetchReceivesByPo(poId: String) {
        if (poId.isBlank()) {
            _grnReceivesList.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isLoadingGrnReceives.value = true
            val queryParams = mutableMapOf<String, Any>("poId" to poId, "limit" to 500)
            val result = repo.request<PurchaseReceiveListResponse> {
                get("/api/inventory/purchase-receive/view-all", queryParams)
            }
            result.fold(
                onSuccess = { res -> _grnReceivesList.value = res.data },
                onFailure = { _grnReceivesList.value = emptyList() }
            )
            _isLoadingGrnReceives.value = false
        }
    }

    /**
     * Fetch items for return from the selected GRN/Receive
     * Endpoint: GET /api/inventory/purchase-return/receive-items/{receiveId}
     */
    fun fetchReturnableItemsByReceiveId(receiveId: String) {
        if (receiveId.isBlank()) {
            _returnableGrnData.value = null
            return
        }
        viewModelScope.launch {
            _isLoadingReturnableItems.value = true
            val result = repo.request<PurchaseReturnReceiveItemsResponse> {
                get("/api/inventory/purchase-return/returnable/$receiveId")
            }
            result.fold(
                onSuccess = { res -> _returnableGrnData.value = res.data },
                onFailure = { _returnableGrnData.value = null }
            )
            _isLoadingReturnableItems.value = false
        }
    }

    // Inside FinanceViewModel:
    private val _createPurchaseReturnState = MutableStateFlow<CreatePurchaseReturnState>(CreatePurchaseReturnState.Idle)
    val createPurchaseReturnState: StateFlow<CreatePurchaseReturnState> = _createPurchaseReturnState.asStateFlow()

    fun resetCreatePurchaseReturnState() {
        _createPurchaseReturnState.value = CreatePurchaseReturnState.Idle
    }

    /**
     * Create Purchase Return Multipart Request
     * Endpoint: POST /api/inventory/purchase-return/create
     */
    fun createPurchaseReturn(
        poId: String,
        receiveId: String,
        returnDate: String,
        reason: String,
        itemsJson: String,
        attachmentParts: List<okhttp3.MultipartBody.Part> = emptyList(),
        onSuccess: (String) -> Unit = {}
    ) {
        launchBusy {
            _createPurchaseReturnState.value = CreatePurchaseReturnState.Loading

            val partsMap = mapOf(
                "poId" to repo.text(poId),
                "receiveId" to repo.text(receiveId),
                "returnDate" to repo.text(returnDate),
                "reason" to repo.text(reason),
                "items" to repo.text(itemsJson)
            )

            val result = repo.request<CreatePurchaseReturnApiResponse> {
                postMultipart(
                    url = "/api/inventory/purchase-return/create",
                    parts = partsMap,
                    files = attachmentParts
                )
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        val msg = response.message ?: "Purchase return request created successfully."
                        _createPurchaseReturnState.value = CreatePurchaseReturnState.Success(msg)
                        fetchPurchaseReturns() // Refresh the returns list
                        onSuccess(msg)
                    } else {
                        val err = response.message ?: "Failed to create purchase return"
                        _createPurchaseReturnState.value = CreatePurchaseReturnState.Error(err)
                    }
                },
                onFailure = { error ->
                    _createPurchaseReturnState.value = CreatePurchaseReturnState.Error(
                        extractErrorMessage(error, "Failed to create purchase return")
                    )
                }
            )
        }
    }

    // Inside FinanceViewModel:
    private val _deletePurchaseReturnState = MutableStateFlow<DeletePurchaseReturnState>(DeletePurchaseReturnState.Idle)
    val deletePurchaseReturnState: StateFlow<DeletePurchaseReturnState> = _deletePurchaseReturnState.asStateFlow()

    fun resetDeletePurchaseReturnState() {
        _deletePurchaseReturnState.value = DeletePurchaseReturnState.Idle
    }

    /**
     * Delete Purchase Return by ID
     * Endpoint: DELETE /api/inventory/purchase-return/delete-one/{id}
     */
    fun deletePurchaseReturn(
        returnId: String,
        onSuccess: (String) -> Unit = {}
    ) {
        if (returnId.isBlank()) return
        launchBusy {
            _deletePurchaseReturnState.value = DeletePurchaseReturnState.Loading

            val result = repo.request<GenericDeleteResponse> {
                delete("/api/inventory/purchase-return/delete-one/$returnId")
            }

            result.fold(
                onSuccess = { response ->
                    if (response.success) {
                        val msg = response.message ?: "Purchase return deleted successfully."
                        _deletePurchaseReturnState.value = DeletePurchaseReturnState.Success(msg)
                        fetchPurchaseReturns() // Automatically fetches the updated list
                        onSuccess(msg)
                    } else {
                        val err = response.message ?: "Failed to delete purchase return."
                        _deletePurchaseReturnState.value = DeletePurchaseReturnState.Error(err)
                    }
                },
                onFailure = { error ->
                    _deletePurchaseReturnState.value = DeletePurchaseReturnState.Error(
                        extractErrorMessage(error, "Failed to delete purchase return.")
                    )
                }
            )
        }
    }

    fun clearReturnCreationStates() {
        _grnReceivesList.value = emptyList()
        _returnableGrnData.value = null
    }

    fun resetImportBankStatementState() {
        _importStatementState.value = ImportBankStatementState.Idle
    }

    fun clearSelectedCashShift() {
        _selectedCashShift.value = null
    }

    fun clearSelected() {
        _selectedCreditNote.value = null
    }

    fun clearReceiptDetail() {
        _receiptDetail.value = null
        _receiptDetailError.value = null
    }

    fun clearOutstandingInvoices() {
        _outstandingInvoices.value = emptyList()
    }

    fun refreshCustomerReceipts() {
        fetchCustomerReceipts(page = 1, search = activeReceiptSearch, status = activeReceiptStatus)
    }

    fun resetRecordPaymentState() {
        _recordPaymentState.value = RecordPaymentState.Idle
    }

    fun clearCustomerFinancialProfile() {
        _customerFinancialProfile.value = null
        _customerProfileError.value = null
    }

    fun resetUpdateCustomerState() {
        _updateCustomerState.value = UpdateCustomerState.Idle
    }

    fun resetDeleteInvoiceState() {
        _deleteInvoiceState.value = DeleteInvoiceState.Idle
    }

    fun resetCreateInvoiceState() {
        _createInvoiceState.value = CreateInvoiceState.Idle
    }

    fun clearSupplierOverview() {
        _supplierOverview.value = null
        _supplierOverviewError.value = null
    }
    fun clearJournalEntryDetail() {
        _journalEntryDetail.value = null
        _journalDetailError.value = null
    }

    fun resetDeleteJournalState() {
        _deleteJournalState.value = DeleteJournalState.Idle
    }

    fun resetCreateJournalState() {
        _createJournalState.value = CreateJournalState.Idle
    }

    fun resetUpdateJournalState() {
        _updateJournalState.value = UpdateJournalState.Idle
    }
}