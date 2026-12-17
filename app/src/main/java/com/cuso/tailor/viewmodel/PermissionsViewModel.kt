@file:Suppress("unused", "AssignedValueIsNeverRead", "UnusedVariable")

package com.cuso.tailor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuso.tailor.database.dao.PermissionDao
import com.cuso.tailor.database.entities.PlanModuleEntity
import com.cuso.tailor.database.entities.UserPermissionEntity
import com.cuso.tailor.model.permission.ModulePermissionSet
import com.cuso.tailor.model.permission.ModulePermissionsData
import com.cuso.tailor.model.permission.ModulePermissionsResponse
import com.cuso.tailor.model.permission.MyPermissionsData
import com.cuso.tailor.model.permission.PaywallModuleConfig
import com.cuso.tailor.model.permission.PlanFeatureModuleGroup
import com.cuso.tailor.model.permission.PlanLimitsData
import com.cuso.tailor.model.permission.PlanLimitsResponse
import com.cuso.tailor.repository.AccountSetupRedirectManager
import com.cuso.tailor.repository.AccountSetupRequiredException
import com.cuso.tailor.repository.ApiRepository
import com.cuso.tailor.view.home.paywall.ModuleUpgradeConfig
import com.cuso.tailor.view.home.paywall.PermissionAction
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.cuso.tailor.model.permission.MyPermissionsResponse
import com.cuso.tailor.model.permission.DisableTwoFactorResponse
import com.cuso.tailor.model.permission.UserTwoFactorDto
import com.cuso.tailor.model.permission.ChangeUserPasswordRequest
import com.cuso.tailor.model.permission.ChangeUserPasswordResponse
import com.cuso.tailor.model.permission.UpdateUserProfileRequest
import com.cuso.tailor.model.permission.UpdateUserProfileResponse
import com.cuso.tailor.model.permission.UserProfileData
import com.cuso.tailor.model.permission.UserProfileResponse

@HiltViewModel
class PermissionViewModel @Inject constructor(
    private val apiRepository: ApiRepository,
    private val permissionDao: PermissionDao,
    private val gson: Gson
) : ViewModel() {

    private val _modulePermissions = MutableStateFlow<ModulePermissionsData?>(null)
    val modulePermissions: StateFlow<ModulePermissionsData?> = _modulePermissions.asStateFlow()

    private val _myPermissions = MutableStateFlow<MyPermissionsData?>(null)
    val myPermissions: StateFlow<MyPermissionsData?> = _myPermissions.asStateFlow()

    private val _isLoadingPermissions = MutableStateFlow(false)
    val isLoadingPermissions: StateFlow<Boolean> = _isLoadingPermissions.asStateFlow()

    private val _isWorkspaceLocked = MutableStateFlow(false)
    val isWorkspaceLocked: StateFlow<Boolean> = _isWorkspaceLocked.asStateFlow()

    private val _planLimits = MutableStateFlow<PlanLimitsData?>(null)
    val planLimits: StateFlow<PlanLimitsData?> = _planLimits.asStateFlow()

    private val _includedPlanModules = MutableStateFlow<List<PlanFeatureModuleGroup>>(emptyList())
    val includedPlanModules: StateFlow<List<PlanFeatureModuleGroup>> = _includedPlanModules.asStateFlow()

    private val _isLoadingPlanLimits = MutableStateFlow(false)
    val isLoadingPlanLimits: StateFlow<Boolean> = _isLoadingPlanLimits.asStateFlow()

    private val _planLimitsError = MutableStateFlow<String?>(null)
    val planLimitsError: StateFlow<String?> = _planLimitsError.asStateFlow()

    private val _isDisablingTwoFactor = MutableStateFlow(false)
    val isDisablingTwoFactor: StateFlow<Boolean> = _isDisablingTwoFactor.asStateFlow()

    private val _isChangingPassword = MutableStateFlow(false)
    val isChangingPassword: StateFlow<Boolean> = _isChangingPassword.asStateFlow()

    private val _isUpdatingProfile = MutableStateFlow(false)
    val isUpdatingProfile: StateFlow<Boolean> = _isUpdatingProfile.asStateFlow()

    init {
        loadFromCache()
        fetchPermissions(forceRefresh = false)
    }

    private fun loadFromCache() {
        viewModelScope.launch {
            val cachedUserPerms = permissionDao.getUserPermissions()
            val cachedPlanModules = permissionDao.getPlanModules()

            if (cachedUserPerms != null) {
                val listType = object : TypeToken<List<String>>() {}.type
                val mapType = object : TypeToken<Map<String, ModulePermissionSet>>() {}.type

                val visibleList: List<String> = try {
                    gson.fromJson(cachedUserPerms.visiblePermissionsJson, listType) ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }

                val permissionsMap: Map<String, ModulePermissionSet> = try {
                    gson.fromJson(cachedUserPerms.rawPermissionsJson, mapType) ?: emptyMap()
                } catch (e: Exception) {
                    emptyMap()
                }

                _myPermissions.value = MyPermissionsData(
                    isOwner = cachedUserPerms.isOwner,
                    permissions = permissionsMap,
                    visible = visibleList
                )
            }

            if (cachedPlanModules != null) {
                try {
                    val parsedModules = gson.fromJson(
                        cachedPlanModules.modulesJson,
                        ModulePermissionsData::class.java
                    )
                    _modulePermissions.value = parsedModules
                    _includedPlanModules.value = parsedModules?.let { parseModuleGroups(it) }.orEmpty()
                } catch (e: Exception) {
                    _modulePermissions.value = null
                    _includedPlanModules.value = emptyList()
                }
            }

            evaluateWorkspaceLock()
        }
    }

    fun fetchPermissions(forceRefresh: Boolean = false, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isLoadingPermissions.value = true
            try {
                if (forceRefresh) {
                    permissionDao.clearAllPermissions()
                }

                coroutineScope {
                    val moduleDeferred = async {
                        apiRepository.request<ModulePermissionsResponse> {
                            get("/api/common/plan-setups/customer/my-plan-modules")
                        }
                    }

                    val meDeferred = async {
                        apiRepository.request<MyPermissionsResponse> {
                            get("/api/permissions/me")
                        }
                    }

                    val moduleResult = moduleDeferred.await()
                    val meResult = meDeferred.await()

                    moduleResult.fold(
                        onSuccess = { res ->
                            _modulePermissions.value = res.data
                            _includedPlanModules.value = res.data?.let { parseModuleGroups(it) }.orEmpty()
                            res.data?.let { data ->
                                permissionDao.insertPlanModules(
                                    PlanModuleEntity(
                                        id = 1,
                                        modulesJson = gson.toJson(data)
                                    )
                                )
                            }
                        },
                        onFailure = {
                            if (forceRefresh) {
                                _modulePermissions.value = null
                                _includedPlanModules.value = emptyList()
                            }
                        }
                    )

                    meResult.fold(
                        onSuccess = { res ->
                            _myPermissions.value = res.data
                            res.data?.let { data ->
                                permissionDao.insertUserPermissions(
                                    UserPermissionEntity(
                                        id = 1,
                                        isOwner = data.isOwner,
                                        visiblePermissionsJson = gson.toJson(data.visible),
                                        rawPermissionsJson = gson.toJson(data.permissions)
                                    )
                                )
                            }
                        },
                        onFailure = {
                            if (forceRefresh) _myPermissions.value = null
                        }
                    )

                    evaluateWorkspaceLock()
                }
            } catch (e: Exception) {
                evaluateWorkspaceLock()
            } finally {
                _isLoadingPermissions.value = false
                onComplete?.invoke()
            }
        }
    }

    private fun evaluateWorkspaceLock() {
        // Never show Workspace Access Locked while mandatory 2FA or password setup is pending
        if (AccountSetupRedirectManager.isSetupPending.value) {
            _isWorkspaceLocked.value = false
            return
        }

        val moduleData = _modulePermissions.value
        val myPermData = _myPermissions.value

        val isPlanEmpty = moduleData == null || (
                moduleData.home.isEmpty() &&
                        moduleData.sales.isEmpty() &&
                        moduleData.marketing.isEmpty() &&
                        moduleData.finance.isEmpty() &&
                        moduleData.inventory.isEmpty() &&
                        moduleData.logistics.isEmpty() &&
                        moduleData.services.isEmpty() &&
                        moduleData.hr.isEmpty() &&
                        moduleData.itModule.isEmpty() &&
                        moduleData.legal.isEmpty() &&
                        moduleData.security.isEmpty() &&
                        moduleData.reports.isEmpty()
                )

        val isUserRestricted = myPermData != null && !myPermData.isOwner && myPermData.visible.isEmpty()
        _isWorkspaceLocked.value = isPlanEmpty || isUserRestricted
    }

    /**
     * Checks if plan includes the feature
     */
    fun isPlanFeatureSubscribed(module: String, feature: String): Boolean {
        val moduleData = _modulePermissions.value ?: return true
        return moduleData.isFeatureAllowed(module, feature)
    }

    /**
     * Returns true if the module has "hidden": true in /api/permissions/me
     */
    fun isModuleHidden(module: String): Boolean {
        val myData = _myPermissions.value ?: return false
        if (myData.isOwner) return false
        return myData.isModuleHidden(module)
    }

    /**
     * Returns true if the feature (or its module) has "hidden": true in /api/permissions/me
     */
    fun isFeatureHidden(module: String, feature: String): Boolean {
        val myData = _myPermissions.value ?: return false
        if (myData.isOwner) return false
        return myData.isFeatureHidden(module, feature)
    }

    /**
     * Checks ONLY user view permission (used to show AccessRestrictedDialog when view == false)
     */
    fun canViewFeature(module: String, feature: String): Boolean {
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true
        return myData.canView(module, feature)
    }

    /**
     * Route-level user view check (returns false when view == false)
     */
    fun canViewPermissionForRoute(route: String): Boolean {
        val mapping = getRouteFeatureMapping(route) ?: return true
        return canViewFeature(mapping.first, mapping.second)
    }

    /**
     * Checks if user has access to a specific module feature (combining plan subscription and view permissions).
     */
    fun hasFeatureAccess(module: String, feature: String): Boolean {
        if (!isPlanFeatureSubscribed(module, feature)) return false
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true
        return myData.canView(module, feature)
    }

    /**
     * View Permission check: Returns true if user can view the route.
     */
    fun canViewRoute(route: String): Boolean {
        val mapping = getRouteFeatureMapping(route) ?: return true
        val (module, feature) = mapping

        // 1. Plan check
        if (!isPlanFeatureSubscribed(module, feature)) return false

        // 2. User action view check
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true
        return myData.canView(module, feature)
    }

    /**
     * Create Action check for current route or module.feature
     */
    fun canCreate(routeOrFeature: String): Boolean {
        val mapping = getRouteFeatureMapping(routeOrFeature)
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true

        return if (mapping != null) {
            myData.canCreate(mapping.first, mapping.second)
        } else {
            true
        }
    }

    /**
     * Edit Action check for current route or module.feature
     */
    fun canEdit(routeOrFeature: String): Boolean {
        val mapping = getRouteFeatureMapping(routeOrFeature)
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true

        return if (mapping != null) {
            myData.canEdit(mapping.first, mapping.second)
        } else {
            true
        }
    }

    /**
     * Delete Action check for current route or module.feature
     */
    fun canDelete(routeOrFeature: String): Boolean {
        val mapping = getRouteFeatureMapping(routeOrFeature)
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true

        return if (mapping != null) {
            myData.canDelete(mapping.first, mapping.second)
        } else {
            true
        }
    }

    // Inside PermissionViewModel.kt

    /**
     * Checks ONLY user role permissions (without plan check),
     * so view/action == false triggers AccessRestrictedDialog instead of Paywall.
     */
    fun canUserAction(module: String, feature: String, action: PermissionAction): Boolean {
        val myData = _myPermissions.value ?: return true
        if (myData.isOwner) return true

        return when (action) {
            PermissionAction.VIEW -> myData.canView(module, feature)
            PermissionAction.CREATE -> myData.canCreate(module, feature)
            PermissionAction.EDIT -> myData.canEdit(module, feature)
            PermissionAction.DELETE -> myData.canDelete(module, feature)
            PermissionAction.EXPORT -> myData.canExport(module, feature)
            PermissionAction.PRINT -> myData.canPrint(module, feature)
            PermissionAction.SHARE -> myData.canShare(module, feature)
            PermissionAction.APPROVE -> myData.canApprove(module, feature)
        }
    }

    fun canAction(module: String, feature: String, action: PermissionAction): Boolean {
        if (!isPlanFeatureSubscribed(module, feature)) return false
        return canUserAction(module, feature, action)
    }

    fun canActionForRoute(route: String, action: PermissionAction): Boolean {
        val mapping = getRouteFeatureMapping(route) ?: return true
        return canAction(mapping.first, mapping.second, action)
    }

    fun canExport(routeOrFeature: String): Boolean =
        canActionForRoute(routeOrFeature, PermissionAction.EXPORT)

    fun canPrint(routeOrFeature: String): Boolean =
        canActionForRoute(routeOrFeature, PermissionAction.PRINT)

    fun canShare(routeOrFeature: String): Boolean =
        canActionForRoute(routeOrFeature, PermissionAction.SHARE)

    fun canApprove(routeOrFeature: String): Boolean =
        canActionForRoute(routeOrFeature, PermissionAction.APPROVE)

    /**
     * Checks if at least one report feature key in a category is subscribed in the plan.
     */
    fun isAnyReportFeatureSubscribed(features: List<String>): Boolean {
        return features.any { feature -> isPlanFeatureSubscribed("reports", feature) }
    }

    /**
     * Checks if the user can view at least one report inside a report category.
     */
    fun canViewAnyReportFeature(features: List<String>): Boolean {
        return features.any { feature ->
            isPlanFeatureSubscribed("reports", feature) &&
                    canUserAction("reports", feature, PermissionAction.VIEW)
        }
    }

    fun hasRouteAccess(route: String): Boolean = canViewRoute(route)

    fun getPaywallConfigForModule(moduleOrFeatureKey: String): PaywallModuleConfig {
        val currentPlan = _myPermissions.value?.let { "Professional Plan" } ?: "Standard Plan"
        return ModuleUpgradeConfig.getConfig(
            key = moduleOrFeatureKey,
            planName = currentPlan
        )
    }

    fun getRouteFeatureMapping(route: String): Pair<String, String>? {
        return when (route) {
            // ── 1. HOME & SETTINGS ──
            "home_organization_profile"-> "home" to "organizationProfile"
            "home_branch_management" -> "home" to "branches"
            "home_department_teams" -> "home" to "departments"
            "home_designation" -> "home" to "designations"
            "home_warehouse_management" -> "home" to "warehouse"
            "home_approval_rules", "home_create_approval_rule" -> "home" to "approvalRules"

            // ── 2. SALES MODULE ──
            "sales_dashboard" -> "sales" to "dashboard"
            "sales_lead", "create_lead", "view_lead", "edit_lead", "convert_lead_to_opportunity" -> "sales" to "leadManagement"
            "sales_opportunity_pipeline", "sales_opportunities", "create_opportunity", "opportunity_detail" -> "sales" to "opportunities"
            "sales_sales_orders", "create_order", "measurement_entry", "order_preview", "create_order_review", "order_overview", "sales_orders", "service_order_overview", "order_management_overview" -> "sales" to "orders"
            "sales_customers", "create_customer", "view_customer", "edit_customer", "view_customer_recent" -> "sales" to "customers"
            "sales_measurements", "sales_batch_measurements", "sales_batch_measurement_overview", "sales_batch_measurement_detail", "measurements_available_view", "measurement_management_view",            "sales_pricing_overview", "garment_pricing_list", "create_garment_pricing", "sales_pricing_quotation", "create_quotation", "view_quotation" -> "sales" to "pricingQuotes"
            "sales_payment_and_billing", "payment_detail" -> "sales" to "billingAndPayments"
            "sales_settings", "sales_garment_type", "sales_add_segment", "sales_category_detail", "sales_garment_category_detail", "sales_garment_profile", "sales_configuration_preview", "sales_add_existing_field", "sales_create_measurement_field", "sales_add_garment", "sales_add_garment_category" -> "sales" to "garmentMeasurement"
            "sales_design_setup" -> "sales" to "designSetup"
            "sales_garment_pricing_setup", "sales_add_garment_pricing" -> "sales" to "pricingGarment"
            "sales_add_fabric_pricing" -> "sales" to "pricingFabric"
            "sales_add_work_pricing" -> "sales" to "pricingWork"
            "sales_measurement_list" -> "sales" to "measurementList"

            // ── 3. FINANCE MODULE ──
            "finance_dashboard" -> "finance" to "dashboard"
            "finance_customers", "finance_customer_detail", "finance_create_customer" -> "finance" to "finCustomers"
            "finance_sales_orders" -> "finance" to "finOrders"
            "finance_sales_invoices", "finance_invoice_detail", "finance_create_sales_invoice" -> "finance" to "finInvoices"
            "finance_receipts", "finance_receipt_detail", "finance_create_payment_receipt", "finance_payments_received", "payment_detail_screen" -> "finance" to "finReceipts"
            "finance_credits", "finance_create_credit", "finance_credit_detail" -> "finance" to "finCustomerCredits"
            "finance_suppliers", "finance_supplier_detail", "finance_create_supplier" -> "finance" to "finSuppliers"
            "finance_purchase_orders" -> "finance" to "finPurchaseOrders"
            "finance_purchase_receive" -> "finance" to "finPurchaseReceives"
            "finance_bills_list", "finance_purchase_invoices", "finance_purchase_invoice_detail" -> "finance" to "finPurchaseBills"
            "finance_payments_made" -> "finance" to "finPaymentsMade"
            "finance_record_payment" -> "finance" to "finReceipts"
            "finance_purchase_returns", "finance_purchase_return_detail", "finance_create_purchase_return" -> "finance" to "finPurchaseReturns"
            "finance_vendor_credits" -> "finance" to "finSupplierCredits"
            "finance_chart_of_accounts", "finance_trial_balance", "finance_ledger", "home_opening_balance" -> "finance" to "finChartOfAccounts"
            "finance_journal_screen" -> "finance" to "finJournalEntries"
            "finance_expenses" -> "finance" to "expenses"
            "finance_bank_accounts", "finance_create_bank_account", "finance_bank_account_detail" -> "finance" to "finBankAccounts"
            "finance_cash_book", "finance_cash_book_detail", "finance_payments_mode", "payment_mode_detail" -> "finance" to "finCashBooks"
            "finance_bank_statements", "finance_bank_statement_detail", "finance_import_bank_statement" -> "finance" to "finBankStatements"
            "finance_add_gst", "finance_gst_settings" -> "finance" to "finTaxRegistration"
            "finance_tax_rates", "finance_add_tax_rate", "finance_add_tax_group" -> "finance" to "finTaxRatesRules"

            // ── 4. INVENTORY MODULE ──
            "inventory_dashboard" -> "inventory" to "dashboard"
            "inventory_items", "inventory_all_items", "inventory_create_item", "inventory_item_detail" -> "inventory" to "items"
            "inventory_item_groups", "inventory_create_item_group", "inventory_item_group_detail" -> "inventory" to "itemGroups"
            "inventory_bulk", "inventory_all_bulk", "inventory_add_bulk", "inventory_bulk_detail" -> "inventory" to "bulk"
            "inventory_pricing_list", "inventory_new_pricing" -> "inventory" to "pricing"
            "inventory_adjustment", "inventory_adjustments" -> "inventory" to "adjustment"
            "inventory_transfer_order", "inventory_transfer_stock", "inventory_items_transfer_stock" -> "inventory" to "transferOrders"
            "inventory_suppliers", "inventory_supplier_detail", "inventory_procurement_suppliers" -> "inventory" to "procSuppliers"
            "inventory_requisitions", "inventory_create_requisition", "inventory_requisition_detail", "inventory_procurement_purchase_request", "inventory_procurement_requisitions" -> "inventory" to "procRequisitions"
            "inventory_purchase_orders", "inventory_create_purchase_order", "inventory_create_purchase_order_flow", "inventory_purchase_order_detail_flow", "inventory_procurement_purchase_order", "inventory_procurement_purchase_orders", "inventory_procurement_orders" -> "inventory" to "procPurchaseOrders"
            "inventory_purchase_receive", "inventory_purchase_receive_detail", "inventory_purchase_new_bill", "inventory_purchase_receive_preview_pdf", "inventory_procurement_purchase_receive" -> "inventory" to "procPurchaseReceives"
            "inventory_all_bills", "inventory_billing", "inventory_bill_preview", "inventory_create_bill", "inventory_payable_purchase_detail", "inventory_record_bill_payment", "inventory_procurement_bill_list", "inventory_procurement_bills_list", "inventory_bills_list", "inventory_bill_list" -> "inventory" to "procBills"
            "inventory_payments_made", "inventory_payment_overview_detail", "inventory_payables_payments" -> "inventory" to "procPaymentsMade"
            "inventory_returns", "inventory_procurement_returns", "inventory_procurement_return", "inventory_return" -> "inventory" to "procPurchaseReturn"
            "inventory_credits", "inventory_procurement_credits", "inventory_payables_credits" -> "inventory" to "procVendorCredits"
            "inventory_barcode", "inventory_create_barcode", "inventory_barcode_list", "inventory_procurement_barcode", "inventory_procurement_barcode_list", "inventory_all_barcodes" -> "inventory" to "procBarcodes"
            "inventory_stock_location", "inventory_location_management", "inventory_procurement_location_management", "inventory_stock_location_details", "inventory_stock_location_form" -> "inventory" to "locations"
            "inventory_low_stock_alerts", "inventory_low_stock_alert" -> "inventory" to "lowStockAlert"
            "inventory_auto_reorder", "inventory_auto_reorder_detail" -> "inventory" to "autoReorder"
            "inventory_safety_stock" -> "inventory" to "safetyStock"
            "inventory_picklist", "inventory_picklist_detail", "inventory_create_picklist" -> "inventory" to "picklist"
            "inventory_packages", "inventory_create_package", "inventory_package_detail" -> "inventory" to "packages"
            "inventory_category_listing", "inventory_create_category", "inventory_multichannel_category_listing", "inventory_multichannel_basic_info", "inventory_multichannel_allocation_list" -> "inventory" to "category"
            "inventory_approvals", "inventory_approval_detail" -> "inventory" to "approvals"
            "inventory_location_structure", "inventory_floor_overview", "inventory_add_floor", "inventory_section_overview", "inventory_add_section", "inventory_rack_overview", "inventory_add_rack", "inventory_bin_overview", "inventory_add_bin", "inventory_allocation_rules", "inventory_create_allocation" -> "inventory" to "warehouseStructure"
            "inventory_auto_reorder_settings" -> "inventory" to "autoReorderSettings"
            "inventory_pdf_templates" -> "inventory" to "pdftemp"

            // ── 5. HR MODULE ──
            "hr_dashboard", "hr_create_feed" -> "hr" to "hrDashboard"
            "hr_all_employees", "hr_employee_onboarding", "hr_employee_management" -> "hr" to "employeeManagement"
            "hr_organization_structure" -> "hr" to "allEmployees"
            "hr_daily_attendance", "hr_attendance", "hr_attendance_detail" -> "hr" to "dailyAttendance"
            "hr_monthly_attendance" -> "hr" to "monthlyAttendance"
            "hr_attendance_manual_entry" -> "hr" to "manualEntry"
            "hr_attendance_shift_management", "hr_shift_list", "hr_create_shift" -> "hr" to "shiftManagement"
            "hr_leave_approval" -> "hr" to "leaveApproval"
            "hr_apply_leave", "hr_leave_dashboard" -> "hr" to "leaveDashboard"
            "hr_leave_balance" -> "hr" to "leaveBalance"
            "hr_leave_types", "hr_create_leave_type", "hr_view_leave_type" -> "hr" to "leaveTypes"
            "hr_leave_policies", "hr_create_leave_policy", "hr_view_leave_policy" -> "hr" to "leavePolicies"
            "hr_piece_rate_setup", "hr_add_edit_piece_rate" -> "hr" to "pieceRate"
            "hr_payroll_salary_structure", "hr_payroll_salary_templates", "hr_payroll_salary_templates_form", "hr_payroll_salary_components", "hr_payroll_salary_components_create" -> "hr" to "salaryStructureMaster"
            "hr_payroll_salary_assignment" -> "hr" to "employeeSalaryAssignment"
            "hr_payroll_processing" -> "hr" to "payrollProcessing"
            "hr_payroll_payslip" -> "hr" to "payslipManagement"
            "hr_payroll_statutory_compliance" -> "hr" to "statutoryCompliance"
            "hr_payroll_reimbursements_bonus" -> "hr" to "reimbursementAndBonus"
            "hr_payroll_loans_advances" -> "hr" to "loansAdvances"
            "hr_expense_claims", "hr_expense_claim_detail", "hr_expense_approvals" -> "hr" to "approvals"
            "hr_expense_new_claim", "hr_submit_expense_claim", "hr_edit_expense_claim", "hr_expense_claim_detail_readonly" -> "hr" to "newClaims"
            "hr_expense_type", "hr_add_expense_type" -> "hr" to "expenseType"
            "hr_expense_finance_reimbursement", "hr_expense_process_payment" -> "hr" to "financeReimbursement"
            "hr_training_management", "hr_add_edit_program" -> "hr" to "trainingProgram"
            "hr_training_assignment_list", "hr_assign_training_form" -> "hr" to "assignmentManagement"
            "hr_employee_document_upload", "hr_new_document_upload", "hr_view_document_upload" -> "hr" to "employeeDocuments"
            "hr_document_categories", "hr_add_document_category" -> "hr" to "documentCategories"
            "hr_exit_management", "hr_exit_request_form", "hr_exit_manager_approval" -> "hr" to "allRequests"
            "hr_exit_clearance", "hr_exit_clearance_detail" -> "hr" to "clearance"
            "hr_exit_settlements", "hr_exit_settlement_detail" -> "hr" to "settlements"

            // ── 6. MARKETING MODULE ──
            "marketing_dashboard" -> "marketing" to "dashboard"
            "marketing_campaigns_overview", "marketing_all_campaigns", "marketing_campaign_detail" -> "marketing" to "campaigns"
            "marketing_advertising_overview", "marketing_advertising" -> "marketing" to "advertising"
            "marketing_social_overview", "marketing_social_media" -> "marketing" to "socialMedia"
            "marketing_promotions_overview", "marketing_all_promotions" -> "marketing" to "promotions"
            "marketing_customers_overview", "marketing_all_customers" -> "marketing" to "leadsAudience"
            "marketing_website_overview", "marketing_traffic_engagement", "marketing_pages", "marketing_sources" -> "marketing" to "website"
            "marketing_channels" -> "marketing" to "marketingChannels"
            "marketing_calendar" -> "marketing" to "marketingCalendar"
            "marketing_insights" -> "marketing" to "marketingInsights"

            // ── 7. LOGISTICS MODULE ──
            "logistics_dashboard" -> "logistics" to "dashboard"
            "logistics_orders", "logistics_order_detail" -> "logistics" to "orderList"
            "logistics_delivery", "delivery_detail" -> "logistics" to "delivery"
            "logistics_dispatched" -> "logistics" to "dispatched"
            "logistics_shipments", "shipment_detail", "create_shipment" -> "logistics" to "shipments"
            "logistics_courier_management", "courier_overview" -> "logistics" to "courierManagement"
            "logistics_courier_partner_list", "courier_partner_overview", "add_courier_partner" -> "logistics" to "courierPartners"
            "logistics_tracking_events", "logistics_order_tracking", "tracking_overview" -> "logistics" to "trackingEvents"
            "logistics_returns", "return_detail", "create_return" -> "logistics" to "returns"
            "logistics_cod_screen", "logistics_cod_detail" -> "logistics" to "codOrders"

            // ── 8. SERVICES MODULE ──
            "services_dashboard" -> "services" to "dashboard"
            "services_production_orders", "services_service_orders", "services_service_order" -> "services" to "productionOrders"
            "services_production_works", "services_production_pipeline", "services_qc_delivery", "services_assignment_mode" -> "services" to "productionWorks"
            "services_service_request", "create_request", "review_services", "review_service_request" -> "services" to "serviceRequests"
            "services_alteration_management", "create_alteration", "view_alteration" -> "services" to "alterations"
            "services_customer_complaints", "complaint_detail" -> "services" to "customerComplaints"
            "services_customer_feedback", "feedback_detail" -> "services" to "customerFeedback"
            "services_service_templates", "services_create_service_template", "services_view_service_template" -> "services" to "serviceTemplates"
            "services_service_status", "service_status_detail", "services_service_delivery", "services_delay_rework", "services_production_stages", "services_create_production_stage", "services_workflow_stages" -> "services" to "workflowStages"

            // ── 9. IT MODULE ──
            "it_dashboard" -> "it" to "dashboard"
            "it_device_management", "it_device_detail" -> "it" to "deviceManagement"
            "it_pos_billing", "it_pos_billing_detail" -> "it" to "posAndBillingTechnology"
            "it_integrations" -> "it" to "integrations"
            "it_backup_recovery", "it_backup_recovery_detail", "it_backup_restore" -> "it" to "backupAndRecovery"
            "it_asset_management", "it_asset_detail", "it_asset_register" -> "it" to "itAssetManagement"
            "it_service_desk", "it_service_desk_create", "it_service_desk_detail" -> "it" to "itServiceDesk"

            // ── 10. LEGAL MODULE ──
            "legal_dashboard" -> "legal" to "dashboard"
            "legal_contracts", "legal_contract_detail", "legal_create_contract" -> "legal" to "contracts"
            "legal_compliance", "legal_compliance_detail", "legal_create_compliance" -> "legal" to "compliance"
            "legal_documents", "legal_document_detail", "legal_create_document" -> "legal" to "documents"
            "legal_licenses", "legal_license_detail", "legal_create_license" -> "legal" to "licenses"
            "legal_customer", "legal_customer_detail", "legal_create_customer_record" -> "legal" to "customerLegal"
            "legal_employee", "legal_employee_detail", "legal_create_employee" -> "legal" to "employeeLegal"
            "legal_vendor", "legal_vendor_detail", "legal_create_vendor" -> "legal" to "vendorLegal"
            "legal_notice", "legal_notice_detail", "legal_create_notice" -> "legal" to "notices"
            "legal_calendar" -> "legal" to "auditCalendar"

            // ── 11. SECURITY MODULE ──
            "security_dashboard" -> "security" to "dashboard"
            "security_roles", "home_role_management", "home_create_role" -> "security" to "roles"
            "security_data_backup", "security_create_backup", "security_backup_detail" -> "security" to "dataBackup"
            "security_recovery", "security_recovery_detail" -> "security" to "recovery"
            "security_api_integration", "security_create_api_integration", "security_api_integration_detail" -> "security" to "apiSecurity"
            "security_api_logs", "security_api_log_detail" -> "security" to "apiLogs"
            "security_mobile_security" -> "security" to "mobileSecurity"
            "security_help_center" -> "security" to "helpCenter"
            "security_support_ticket", "security_create_support_ticket", "security_support_ticket_detail" -> "security" to "supportTicket"
            "security_audit_logs", "security_audit_log_detail" -> "security" to "auditLogs"
            "security_users", "security_create_user" -> "security" to "users"

            // ── 12. REPORTS MODULE ──
            // Sales Reports
            "reports_sales", "reports_sales_order_master" -> "reports" to "orderMasterRegister"
            "reports_sales_lead_master" -> "reports" to "leadMasterRegister"
            "reports_sales_lead_source" -> "reports" to "leadSourcePerformance"
            "reports_sales_lead_overdue" -> "reports" to "leadOverdueFollowups"
            "reports_sales_lead_activity" -> "reports" to "leadFollowupActivity"
            "reports_sales_opp_master" -> "reports" to "oppMasterRegister"
            "reports_sales_opp_funnel" -> "reports" to "oppStageFunnel"
            "reports_sales_opp_closing" -> "reports" to "oppClosingAlerts"
            "reports_sales_cust_master" -> "reports" to "custMasterRegister"
            "reports_sales_cust_ltv" -> "reports" to "custLtvRevenue"
            "reports_sales_cust_credit" -> "reports" to "custCreditReceivables"
            "reports_sales_cust_dormant" -> "reports" to "custDormantWinback"
            "reports_sales_meas_master" -> "reports" to "measMasterRegister"
            "reports_sales_meas_stale" -> "reports" to "measStaleAudit"
            "reports_sales_order_stream" -> "reports" to "orderProductStream"
            "reports_sales_order_sla" -> "reports" to "orderDeliverySla"
            "reports_sales_branch_wise" -> "reports" to "branchWiseSales"
            "reports_sales_quote_master" -> "reports" to "quoteMasterRegister"
            "reports_sales_quote_discount" -> "reports" to "quoteDiscountLeakage"
            "reports_sales_quote_expiring" -> "reports" to "quoteExpiringAudit"

            // Marketing Reports
            "reports_marketing", "reports_mkt_campaign_perf" -> "reports" to "mktCampaignPerformance"
            "reports_mkt_channel_perf" -> "reports" to "mktChannelPerformance"

            // Finance Reports
            "reports_finance", "reports_fin_revenue_expense" -> "reports" to "revenueExpenseSummary"
            "reports_fin_receivables_aging" -> "reports" to "receivablesAging"
            "reports_fin_payables_aging" -> "reports" to "payablesAging"
            "reports_fin_gst_summary" -> "reports" to "gstSummary"
            "reports_fin_payment_collection" -> "reports" to "paymentCollections"
            "reports_fin_advance_payment" -> "reports" to "advancePayments"
            "reports_fin_payment_mode" -> "reports" to "paymentModes"
            "reports_fin_balance_pending" -> "reports" to "balancePending"
            "reports_fin_overdue_payment" -> "reports" to "overduePayments"

            // Inventory Reports
            "reports_inventory", "reports_inv_stock_summary" -> "reports" to "invStockSummary"
            "reports_inv_low_stock" -> "reports" to "invLowStockReorder"
            "reports_inv_stock_movement" -> "reports" to "invStockMovement"
            "reports_inv_material_consumption" -> "reports" to "invMaterialConsumption"
            "reports_inv_valuation" -> "reports" to "invValuation"

            // Logistics Reports
            "reports_logistics", "reports_log_delivery_perf" -> "reports" to "logDeliveryPerformance"
            "reports_log_shipment_tracking" -> "reports" to "logShipmentTracking"
            "reports_log_returns_rto" -> "reports" to "logReturnsRto"
            "reports_log_cod_recon" -> "reports" to "logCodReconciliation"

            // Service Reports
            "reports_svc_feedback_nps" -> "reports" to "customerFeedbackSummary"
            "reports_svc_complaints" -> "reports" to "complaintsEscalation"
            "reports_services", "reports_svc_sla" -> "reports" to "servicePerformanceSla"

            // HR Reports
            "reports_human_resource", "reports_hr_attendance_register" -> "reports" to "hrAttendanceRegister"
            "reports_hr_payroll_run_audit" -> "reports" to "hrPayrollRuns"
            "reports_hr_piece_rate_wage" -> "reports" to "hrPieceRates"
            "reports_hr_reimbursement_claims" -> "reports" to "hrReimbursements"

            // IT Reports
            "reports_it", "reports_it_assets" -> "reports" to "itAssetRegister"
            "reports_it_service_desk" -> "reports" to "itServiceDesk"

            // Security Reports
            "reports_security", "reports_sec_incidents_alerts" -> "reports" to "secIncidentsAlerts"
            "reports_sec_access_activity" -> "reports" to "secAccessActivity"
            "reports_sec_api_integrations" -> "reports" to "secApiIntegrations"

            // Legal Reports
            "reports_legal", "reports_legal_contracts_expiry" -> "reports" to "legalContractsExpiry"
            "reports_legal_compliance_license" -> "reports" to "legalComplianceLicense"
            "reports_legal_cases_disputes" -> "reports" to "legalCasesDisputes"

            else -> null
        }
    }

    fun getRouteAction(route: String): PermissionAction {
        return when {
            route.contains("create") ||
                    route.contains("add") ||
                    route == "finance_record_payment" ||
                    route == "inventory_record_bill_payment" ||
                    route == "inventory_purchase_new_bill" ||
                    route == "inventory_auto_reorder_detail" ||
                    route == "hr_attendance_manual_entry" ||
                    route == "hr_submit_expense_claim" ||
                    route == "hr_expense_process_payment" ||
                    route == "hr_exit_request_form" ||
                    route == "it_asset_register" -> PermissionAction.CREATE
            route.contains("edit") ||
                    route.contains("update") ||
                    route == "inventory_stock_location_form" ||
                    route == "it_backup_restore" -> PermissionAction.EDIT
            route == "home_approval_rules" ||
                    route == "inventory_approvals" ||
                    route == "hr_leave_approval" ||
                    route == "hr_exit_manager_approval" -> PermissionAction.VIEW
            route.contains("approval") || route.contains("approve") -> PermissionAction.APPROVE
            else -> PermissionAction.VIEW
        }
    }

    /**
     * Fetches /api/plans/limits and /api/common/plan-setups/customer/my-plan-modules
     * so the Current Plan screen displays live subscription limits, usage, and included modules.
     */
    fun fetchPlanLimitsAndModules(forceRefreshModules: Boolean = false) {
        viewModelScope.launch {
            _isLoadingPlanLimits.value = true
            _planLimitsError.value = null
            try {
                coroutineScope {
                    val limitsDeferred = async {
                        apiRepository.request<PlanLimitsResponse> {
                            get("/api/plans/limits")
                        }
                    }

                    val modulesDeferred = if (forceRefreshModules || _modulePermissions.value == null) {
                        async {
                            apiRepository.request<ModulePermissionsResponse> {
                                get("/api/common/plan-setups/customer/my-plan-modules")
                            }
                        }
                    } else {
                        null
                    }

                    val limitsResult = limitsDeferred.await()
                    val modulesResult = modulesDeferred?.await()

                    modulesResult?.fold(
                        onSuccess = { res ->
                            _modulePermissions.value = res.data
                            _includedPlanModules.value = res.data?.let { parseModuleGroups(it) }.orEmpty()
                            res.data?.let { data ->
                                permissionDao.insertPlanModules(
                                    PlanModuleEntity(
                                        id = 1,
                                        modulesJson = gson.toJson(data)
                                    )
                                )
                            }
                        },
                        onFailure = { /* Keep cached module permissions if refresh fails */ }
                    )

                    if (_includedPlanModules.value.isEmpty()) {
                        _includedPlanModules.value = _modulePermissions.value
                            ?.let { parseModuleGroups(it) }
                            .orEmpty()
                    }

                    limitsResult.fold(
                        onSuccess = { res ->
                            if (res.data != null) {
                                _planLimits.value = res.data
                            } else {
                                _planLimitsError.value = res.message ?: "Plan details unavailable"
                            }
                        },
                        onFailure = { throwable ->
                            if (throwable !is AccountSetupRequiredException) {
                                _planLimitsError.value = throwable.message ?: "Failed to load plan limits"
                            }
                        }
                    )
                }
            } catch (e: Exception) {
                _planLimitsError.value = e.message ?: "Unable to load plan details"
            } finally {
                _isLoadingPlanLimits.value = false
            }
        }
    }

    /**
     * Dynamically extracts module sections and enabled sub-module feature names
     * from /api/common/plan-setups/customer/my-plan-modules.
     */
    private fun parseModuleGroups(data: ModulePermissionsData): List<PlanFeatureModuleGroup> {
        val jsonObject = gson.toJsonTree(data).asJsonObject
        val result = mutableListOf<PlanFeatureModuleGroup>()

        jsonObject.entrySet().forEach { (rawModuleKey, element) ->
            val rawFeatures = extractFeatureKeys(element)
            if (rawFeatures.isNotEmpty()) {
                val formattedFeatures = rawFeatures.map { formatFeatureLabel(it) }.distinct()
                result.add(
                    PlanFeatureModuleGroup(
                        moduleKey = rawModuleKey,
                        moduleTitle = formatModuleHeader(rawModuleKey),
                        features = formattedFeatures
                    )
                )
            }
        }

        return result
    }

    private fun extractFeatureKeys(element: JsonElement): List<String> {
        if (element.isJsonNull) return emptyList()

        return when {
            element.isJsonArray -> {
                element.asJsonArray
                    .filter { it.isJsonPrimitive }
                    .mapNotNull { it.asString.takeIf(String::isNotBlank) }
            }
            element.isJsonObject -> {
                element.asJsonObject.entrySet()
                    .filter { (_, value) ->
                        value.isJsonPrimitive && value.asJsonPrimitive.isBoolean && value.asBoolean
                    }
                    .map { it.key }
            }
            else -> emptyList()
        }
    }

    private fun formatModuleHeader(rawKey: String): String {
        return when (rawKey.lowercase()) {
            "hr" -> "HR"
            "it", "itmodule" -> "IT"
            else -> splitCamelCase(rawKey).uppercase()
        }
    }

    private fun formatFeatureLabel(rawFeature: String): String {
        val cleaned = rawFeature
            .removePrefix("fin")
            .removePrefix("proc")
            .removePrefix("mkt")
            .removePrefix("inv")
            .removePrefix("log")
            .removePrefix("sec")
            .ifBlank { rawFeature }

        return when (cleaned.lowercase()) {
            "pdftemp" -> "PDF Templates"
            "pricingquotes" -> "Pricing & Quotes"
            "billingandpayments" -> "Billing & Payments"
            else -> splitCamelCase(cleaned)
                .replace("Hr ", "HR ")
                .replace("It ", "IT ")
                .replace("Cod ", "COD ")
                .replace("Pos ", "POS ")
                .replace("Api ", "API ")
                .replace("Sla", "SLA")
        }
    }

    private fun splitCamelCase(input: String): String {
        return input
            .replace("_", " ")
            .replace(Regex("([a-z])([A-Z])"), "$1 $2")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { ch -> ch.uppercaseChar() }
            }
    }

    /**
     * Checks limit vs usage from /api/plans/limits for "branch", "employee", or "order".
     * Replace the PlanLimitsData field mappings below to match your PlanLimitsData DTO properties.
     */
    fun getPlanLimitStatus(
        resourceType: String,
        fallbackUsedCount: Int = 0
    ): PlanLimitCheckResult {
        val limitsData = _planLimits.value ?: return PlanLimitCheckResult(
            used = fallbackUsedCount,
            limit = 0,
            isExceeded = false
        )

        // Map PlanLimitsData using Gson so it safely adapts to your exact DTO keys
        val json = gson.toJsonTree(limitsData).asJsonObject
        val limitsObj = json.getAsJsonObject("limits") ?: json
        val usageObj = json.getAsJsonObject("usage")

        val (limitKeyAliases, usageKeyAliases) = when (resourceType.lowercase()) {
            "branch" -> listOf("branchLimit", "branches", "maxBranches") to listOf("branches", "branchCount", "usedBranches")
            "employee" -> listOf("employeeLimit", "employees", "maxEmployees") to listOf("employees", "employeeCount", "usedEmployees")
            "order" -> listOf("orderLimit", "orders", "maxOrders") to listOf("orders", "orderCount", "usedOrders")
            else -> emptyList<String>() to emptyList()
        }

        fun extractInt(obj: com.google.gson.JsonObject?, keys: List<String>): Int? {
            if (obj == null) return null
            for (k in keys) {
                val el = obj.get(k) ?: continue
                if (el.isJsonPrimitive && el.asJsonPrimitive.isNumber) return el.asInt
                if (el.isJsonObject) {
                    val nested = el.asJsonObject
                    nested.get("limit")?.takeIf { it.isJsonPrimitive }?.let { return it.asInt }
                    nested.get("max")?.takeIf { it.isJsonPrimitive }?.let { return it.asInt }
                    nested.get("used")?.takeIf { it.isJsonPrimitive }?.let { return it.asInt }
                    nested.get("current")?.takeIf { it.isJsonPrimitive }?.let { return it.asInt }
                }
            }
            return null
        }

        val maxLimit = extractInt(limitsObj, limitKeyAliases) ?: 0
        val apiUsed = extractInt(usageObj, usageKeyAliases)
            ?: json.getAsJsonObject(resourceType.lowercase())?.get("used")?.takeIf { it.isJsonPrimitive }?.asInt
        val used = apiUsed ?: fallbackUsedCount

        // Limit <= 0 or -1 typically means unlimited in plan setups
        val isExceeded = maxLimit > 0 && used >= maxLimit
        return PlanLimitCheckResult(used = used, limit = maxLimit, isExceeded = isExceeded)
    }

    private val _profile = MutableStateFlow<UserProfileData?>(null)
    val profile: StateFlow<UserProfileData?> = _profile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Fetch current user profile, organization details, and 2FA status
    fun fetchUserProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                apiRepository.request<UserProfileResponse> {
                    get("/api/user/settings/profile")
                }.fold(
                    onSuccess = { response ->
                        if (response.success && response.data != null) {
                            _profile.value = response.data
                        } else {
                            _errorMessage.value = response.message ?: "Failed to load profile"
                        }
                    },
                    onFailure = { throwable ->
                        _errorMessage.value = throwable.message ?: "Failed to load profile"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unable to load profile"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Update editable profile fields via PUT /api/user/settings/profile
    fun updateUserProfile(
        firstName: String,
        lastName: String,
        mobile: String,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isUpdatingProfile.value = true
            try {
                val request = UpdateUserProfileRequest(
                    firstName = firstName,
                    lastName = lastName,
                    mobile = mobile
                )
                apiRepository.request<UpdateUserProfileResponse> {
                    put("/api/user/settings/profile", request)
                }.fold(
                    onSuccess = { response ->
                        if (response.success) {
                            val updatedData = response.data
                            val currentProfile = _profile.value
                            if (updatedData != null) {
                                _profile.value = currentProfile?.copy(
                                    firstName = updatedData.firstName,
                                    lastName = updatedData.lastName,
                                    email = updatedData.email.ifBlank { currentProfile.email },
                                    mobile = updatedData.mobile
                                ) ?: updatedData
                            } else if (currentProfile != null) {
                                _profile.value = currentProfile.copy(
                                    firstName = firstName,
                                    lastName = lastName,
                                    mobile = mobile
                                )
                            }
                            onSuccess(
                                response.message?.takeIf { it.isNotBlank() }
                                    ?: "Profile updated successfully"
                            )
                        } else {
                            onError(
                                response.message?.takeIf { it.isNotBlank() }
                                    ?: "Failed to update profile"
                            )
                        }
                    },
                    onFailure = { throwable ->
                        onError(
                            throwable.message?.takeIf { it.isNotBlank() }
                                ?: "Failed to update profile"
                        )
                    }
                )
            } catch (e: Exception) {
                onError(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "Unable to update profile"
                )
            } finally {
                _isUpdatingProfile.value = false
            }
        }
    }

    // Disable two-factor authentication for the current owner account
    fun disableTwoFactor(
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isDisablingTwoFactor.value = true
            try {
                apiRepository.request<DisableTwoFactorResponse> {
                    post("/api/two-factor/disable")
                }.fold(
                    onSuccess = { response ->
                        if (response.success) {
                            val updatedEnabled = response.data?.enabled ?: false
                            _profile.value = _profile.value?.copy(
                                twoFA = UserTwoFactorDto(
                                    enabled = updatedEnabled,
                                    method = if (updatedEnabled) _profile.value?.twoFA?.method else null
                                )
                            )
                            fetchUserProfile()
                            onSuccess(response.message?.takeIf { it.isNotBlank() } ?: "Two-factor authentication disabled")
                        } else {
                            onError(response.message?.takeIf { it.isNotBlank() } ?: "Failed to disable two-factor authentication")
                        }
                    },
                    onFailure = { throwable ->
                        onError(throwable.message?.takeIf { it.isNotBlank() } ?: "Failed to disable two-factor authentication")
                    }
                )
            } catch (e: Exception) {
                onError(e.message?.takeIf { it.isNotBlank() } ?: "Unable to disable two-factor authentication")
            } finally {
                _isDisablingTwoFactor.value = false
            }
        }
    }

    // Update user password from Security settings and notify caller to log out
    fun changeUserPassword(
        currentPassword: String,
        newPassword: String,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isChangingPassword.value = true
            try {
                val request = ChangeUserPasswordRequest(
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
                apiRepository.request<ChangeUserPasswordResponse> {
                    post("/api/user/settings/change-password", request)
                }.fold(
                    onSuccess = { response ->
                        if (response.success) {
                            onSuccess(
                                response.message?.takeIf { it.isNotBlank() }
                                    ?: "Password changed successfully"
                            )
                        } else {
                            onError(
                                response.message?.takeIf { it.isNotBlank() }
                                    ?: "Failed to change password"
                            )
                        }
                    },
                    onFailure = { throwable ->
                        onError(
                            throwable.message?.takeIf { it.isNotBlank() }
                                ?: "Failed to change password"
                        )
                    }
                )
            } catch (e: Exception) {
                onError(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "Unable to change password"
                )
            } finally {
                _isChangingPassword.value = false
            }
        }
    }
}


data class PlanLimitCheckResult(
    val used: Int,
    val limit: Int,
    val isExceeded: Boolean
)