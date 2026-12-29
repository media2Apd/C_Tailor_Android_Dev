@file:Suppress(
    "UNUSED_VALUE",
    "UNUSED_PARAMETER",
    "unused",
    "UNCHECKED_CAST",
    "DEPRECATION",
    "AssignedValueIsNeverRead",
    "GrazieInspection",
    "SpellCheckingInspection",
    "unusedvariable",
    "AssignedVariableIsNeverRead",
    "UNUSED_VARIABLE",
    "KotlinConstantConditions",
    "VariableNeverRead"
)

package com.cuso.tailor.view.home

import android.annotation.SuppressLint
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.cuso.tailor.R
import com.cuso.tailor.view.home.reports.permissions.ReportPermissions
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.adaptive_screen.getAdaptiveTokens
import com.cuso.tailor.database.entities.SalesStatusEntity
import com.cuso.tailor.model.finance.InvoiceViewOneData
import com.cuso.tailor.model.hr.ExpenseClaimDto
import com.cuso.tailor.model.inventory.LowStockItemDto
import com.cuso.tailor.model.login_forgotPassword_resetPassword.Organization
import com.cuso.tailor.model.login_forgotPassword_resetPassword.Settings
import com.cuso.tailor.model.login_forgotPassword_resetPassword.Subscription
import com.cuso.tailor.model.login_forgotPassword_resetPassword.User
import com.cuso.tailor.model.sales.CategoryItem
import com.cuso.tailor.model.sales.CustomerItem
import com.cuso.tailor.model.sales.StaffDto
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.zIndex
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.light_blue_border
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.view.composable.ExitAppDialog
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.FilterSectionType
import com.cuso.tailor.view.composable.blurScrim
import com.cuso.tailor.view.home.finance.account_payable.purchase_invoices.PurchaseInvoiceItem
import com.cuso.tailor.view.home.finance.account_payable.suppliers.SupplierRow
import com.cuso.tailor.view.home.hr.attendance_management.employees.ScreenMode
import com.cuso.tailor.model.sales.OrderReviewData
import com.cuso.tailor.view.home.sales.sales_order.toOrderReviewData
import com.cuso.tailor.view.home.sidebar.FullSideBar
import com.cuso.tailor.view.home.sidebar.ModulesPanel
import com.cuso.tailor.view.home.sidebar.QuickAccessPanel
import com.cuso.tailor.view.home.sidebar.SalesSideBar
import com.cuso.tailor.view.home.sidebar.SidebarConfig
import com.cuso.tailor.view.home.sidebar.buildNavigationKey
import com.cuso.tailor.viewmodel.Authenticate
import com.cuso.tailor.viewmodel.CustomerDeleteState
import com.cuso.tailor.viewmodel.CustomerViewModel
import com.cuso.tailor.viewmodel.HomeViewModel
import com.cuso.tailor.viewmodel.HrViewModel
import com.cuso.tailor.viewmodel.OrderOverviewState
import com.cuso.tailor.viewmodel.OrderOverviewViewModel
import com.cuso.tailor.viewmodel.ProfileViewModel
import com.cuso.tailor.viewmodel.SettingsViewModel
import com.cuso.tailor.model.inventory.PurchaseOrder
import com.cuso.tailor.model.permission.PaywallModuleConfig
import com.cuso.tailor.model.sales.MeasurementItem
import com.cuso.tailor.model.sales.OrderOverviewData
import com.cuso.tailor.model.settings.ProductionTemplateDto
import com.cuso.tailor.model.settings.ServicesProductionStageDto
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.home.paywall.AccessRestrictedDialog
import com.cuso.tailor.view.home.paywall.PermissionAction
import com.cuso.tailor.view.home.paywall.WorkspaceLockedScreen
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.viewmodel.InventoryViewModel
import com.cuso.tailor.viewmodel.LegalViewModel
import com.cuso.tailor.viewmodel.PermissionViewModel
import com.cuso.tailor.viewmodel.SalesViewModel
import com.cuso.tailor.viewmodel.ServicesViewModel
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.cuso.tailor.database.AppDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.net.toUri
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.purpleBg
import com.cuso.tailor.ui.theme.purpleText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.repository.AccountSetupRedirectManager
import com.cuso.tailor.utils.CusoFirebaseMessagingService
import android.content.Context
import com.cuso.tailor.view.composable.DataCardProgressBar
import com.cuso.tailor.view.home.subscriptions.TrialExpiredBlockScreen
import com.cuso.tailor.view.home.subscriptions.formatTrialEndDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield
import com.cuso.tailor.view.home.search.GlobalSearchScreen
import com.cuso.tailor.view.home.topBarEvents.BusinessAgendaScreen
import com.cuso.tailor.view.home.topBarEvents.NotificationsScreen
import com.cuso.tailor.viewmodel.ReportViewModel
import com.cuso.tailor.viewmodel.TopbarEventViewModel
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.launch
import androidx.core.content.edit
import com.cuso.tailor.model.sales.*
import com.cuso.tailor.view.home.sales.work_order.BundleDetailsScreen
import com.cuso.tailor.view.home.sales.work_order.WorkOrderScanScreen
import com.cuso.tailor.viewmodel.MeasurementsViewModel
import com.cuso.tailor.viewmodel.ProfileUiState
import kotlin.time.Duration.Companion.milliseconds

// EntryPoint to access Room AppDatabase
@EntryPoint
@InstallIn(SingletonComponent::class)
interface DatabaseEntryPoint {
    fun appDatabase(): AppDatabase
}
val LeadPrimary = Primary
val LeadPrimarySoft = light_blue_border
val LeadmutedText = mutedText

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(navController: NavHostController, widthSizeClass: WindowWidthSizeClass) {
    val tokens = getAdaptiveTokens(widthSizeClass)
    var isHomeContentReady by remember { mutableStateOf(false) }

    // Draw Frame 1 immediately so the OS splash screen dismisses under 2 seconds
    LaunchedEffect(Unit) {
        yield()
        isHomeContentReady = true
    }

    if (!isHomeContentReady) {
        CompositionLocalProvider(LocalAppTokens provides tokens) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Primary_background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Primary,
                    modifier = Modifier.size(tokens.iconSize * 1.6f)
                )
            }
        }
        return
    }

    HomeScreenContentRoot(
        navController = navController,
        widthSizeClass = widthSizeClass
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnrememberedGetBackStackEntry", "SuspiciousIndentation")
@Composable
private fun HomeScreenContentRoot(
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass
) {

    val permissionViewModel: PermissionViewModel = hiltViewModel()
    val myPermissions by permissionViewModel.myPermissions.collectAsStateWithLifecycle()
    // Paywall presentation state
    var paywallModuleConfig by remember { mutableStateOf<PaywallModuleConfig?>(null) }
    val isWorkspaceLocked by permissionViewModel.isWorkspaceLocked.collectAsStateWithLifecycle()
    var isRefreshing by remember { mutableStateOf(false) }
    // Triggers recomposition and API reload for whichever screen is currently active
    var refreshKey by remember { mutableIntStateOf(0) }

    // Near the other dialog states in HomeScreen:
    var showAccessRestrictedDialog by remember { mutableStateOf(false) }
    var restrictedFeatureName by remember { mutableStateOf("this feature") }

    val viewModel: HomeViewModel = hiltViewModel()
    val hrReportViewModel: ReportViewModel = hiltViewModel()
    val authViewModel: Authenticate = hiltViewModel()
    val hrViewModel: HrViewModel = hiltViewModel()
    val salesViewModel: SalesViewModel = hiltViewModel()
    val branchViewModel: BranchViewModel = hiltViewModel()
    val servicesViewModel: ServicesViewModel = hiltViewModel()
    val customerViewModel: CustomerViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val orderOverviewViewModel: OrderOverviewViewModel = hiltViewModel()
    val inventoryViewModel: InventoryViewModel = hiltViewModel()
    val topbarEventViewModel: TopbarEventViewModel = hiltViewModel()
    val measurementsViewModel: MeasurementsViewModel = hiltViewModel()
    val unreadNotificationCount by topbarEventViewModel.unreadCount.collectAsStateWithLifecycle()

    val authTokens by authViewModel.tokens.collectAsStateWithLifecycle()
    val token: String = authTokens?.accessToken.orEmpty()
    val profileUiState by profileViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            profileViewModel.loadOrganization(token)
        }
    }

    val showQrScannerInTopBar = remember(profileUiState) {
        val segments = (profileUiState as? ProfileUiState.Success)
            ?.data?.organization?.segments.orEmpty()
        segments.any { segment ->
            val normalized = segment.trim().lowercase()
            normalized.contains("b2b") || normalized == "both"
        }
    }
    val isLoggedOut: Boolean by viewModel.isLoggedOut.collectAsStateWithLifecycle(initialValue = false)
    val screenStack = remember { mutableStateListOf("home") }
    val currentScreen: String = screenStack.last()
    val tokens = getAdaptiveTokens(widthSizeClass)

    fun navigateTo(screen: String) {
        if (screenStack.lastOrNull() != screen) screenStack.add(screen)
    }

    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    fun goBack() {
        val now = System.currentTimeMillis()
        val isClosingPaywall = screenStack.lastOrNull() == "module_upgrade_paywall"
        if (!isClosingPaywall && now - lastBackPressTime < 300) return // ignore duplicate back within 300ms
        lastBackPressTime = now
        if (isClosingPaywall) {
            paywallModuleConfig = null
            if (screenStack.size > 1) {
                screenStack.removeAt(screenStack.lastIndex)
            } else {
                screenStack.clear()
                screenStack.add("home")
            }
            return
        }
        if (screenStack.size > 1) screenStack.removeAt(screenStack.lastIndex)
    }

    // Pops the stack until the given screen is on top, in a single step.
    // Falls back to a normal push if the screen is not in the stack.
    fun popBackTo(screen: String) {
        // Block any stray goBack() fired right after this call (e.g. from an exiting screen)
        lastBackPressTime = System.currentTimeMillis()
        val targetIndex = screenStack.lastIndexOf(screen)
        if (targetIndex >= 0) {
            while (screenStack.lastIndex > targetIndex) {
                screenStack.removeAt(screenStack.lastIndex)
            }
        } else {
            navigateTo(screen)
        }


    }

//    FirebaseMessaging.getInstance().token.addOnSuccessListener { fcmToken ->
//        // topbarEventViewModel.syncFcmTokenToServer(fcmToken) // Keep commented until backend adds the API
//    }

    fun resetToHome() {
        screenStack.clear()
        screenStack.add("home")
    }
    var previousStackSize by remember { mutableIntStateOf(screenStack.size) }
    val isForwardNavigation = screenStack.size >= previousStackSize
    LaunchedEffect(screenStack.size) {
        previousStackSize = screenStack.size
    }

    // Holds the dynamic portalName from Room DB
    var portalName by remember { mutableStateOf("") }

    // Observe plan limits from PermissionViewModel and map trial details dynamically from API
    val planLimits by permissionViewModel.planLimits.collectAsStateWithLifecycle()
    var showTrialDialog by remember { mutableStateOf(false) }
    val trialInfo: TrialUiState? = remember(planLimits) {
        val apiTrial = planLimits?.subscription?.trial
        if (apiTrial != null && apiTrial.isTrial && !apiTrial.isExpired) {
            TrialUiState(
                isTrial = true,
                daysRemaining = apiTrial.daysRemaining,
                headerText = apiTrial.headerText.orEmpty(),
                progressText = apiTrial.progressText.orEmpty(),
                progressPercentage = apiTrial.progressPercentage,
                trialEndsFormatted = apiTrial.trialEndsFormatted.orEmpty(),
                status = apiTrial.status.orEmpty()
            )
        } else {
            null
        }
    }

    var isDrawerOpen by remember { mutableStateOf(false) }
    var sidebarBlur by remember { mutableStateOf(0.dp) }
    var pendingOrderReviewData by remember { mutableStateOf<OrderReviewData?>(null) }
    var orderFlowOrigin by remember { mutableStateOf<String?>(null) }

    val customerUiState by customerViewModel.uiState.collectAsStateWithLifecycle()
    var selectedCustomer by remember { mutableStateOf<CustomerItem?>(null) }
    var selectedOrderId by remember { mutableStateOf<String?>(null) }
    var isOrderFromFinance by remember { mutableStateOf(false) }
    var isPurchaseFromFinance by remember { mutableStateOf(false) }
    var prefillOrderForInvoice by remember { mutableStateOf<OrderOverviewData?>(null) }
    val context = LocalContext.current
    val activity = context as ComponentActivity

    var selectedApprovalRuleIdForEdit by remember { mutableStateOf<String?>(null) }
    var selectedRoleIdForEdit by remember { mutableStateOf<String?>(null) }

    // Finance State
    var selectedLedgerAccountId by remember { mutableStateOf<String?>(null) }
    var selectedLedgerAccountName by remember { mutableStateOf("Ledger") }
    var selectedPaymentModeId by remember { mutableStateOf<String?>(null) }
    var selectedInvoiceId by remember { mutableStateOf<String?>(null) }
    var selectedPurchaseInvoice by remember { mutableStateOf<PurchaseInvoiceItem?>(null) }
    var selectedSupplier by remember { mutableStateOf<SupplierRow?>(null) }
    var selectedSupplierId by remember { mutableStateOf<String?>(null) }
    var selectedCreditNoteId by remember { mutableStateOf<String?>(null) }
    var selectedReceiptId by remember { mutableStateOf<String?>(null) }
    // Inside HomeScreen Composable (around line 140, near selectedInvoiceId)
    var invoiceForPayment by remember { mutableStateOf<InvoiceViewOneData?>(null) }
    var selectedCashShiftId by remember { mutableStateOf<String?>(null) }

    var selectedBankAccountId by remember { mutableStateOf<String?>(null) }
    var selectedStatementId by remember { mutableStateOf<String?>(null) }
    var selectedPurchaseReturnId by remember { mutableStateOf<String?>(null) }

    // Inventory State
    var selectedInventoryItemId by remember { mutableStateOf<String?>(null) }
    var selectedLowStockItem by remember { mutableStateOf<LowStockItemDto?>(null) }
    var selectedItemGroupId by remember { mutableStateOf<String?>(null) }
    var selectedBulkItemId by remember { mutableStateOf<String?>(null) }
    var selectedRequisitionIdForDetail by remember { mutableStateOf<String?>(null) }
    var selectedPurchaseOrderForDetail by remember { mutableStateOf<PurchaseOrder?>(null) }
    var selectedReceivePoId by remember { mutableStateOf<String?>(null) }
    var selectedBarcodeIdForDetail by remember { mutableStateOf<String?>(null) }
    var selectedCategoryIdForEdit by remember { mutableStateOf<String?>(null) }
    var selectedPicklistId by remember { mutableStateOf<String?>(null) }
    var selectedPackageIdForDetail by remember { mutableStateOf<String?>(null) }
    var selectedPackageIdForEdit by remember { mutableStateOf<String?>(null) }
    var selectedLogisticsPackageId by remember { mutableStateOf<String?>(null) }

    // Approvals State
    var selectedApprovalId by remember { mutableStateOf<String?>(null) }
    var selectedPriceListId by remember { mutableStateOf<String?>(null) }
    // Legal State
    var selectedLegalContractId by remember { mutableStateOf<String?>(null) }
    var selectedLegalComplianceId by remember { mutableStateOf<String?>(null) }
    var selectedLegalDocumentId by remember { mutableStateOf<String?>(null) }
    var selectedLegalLicenseId by remember { mutableStateOf<String?>(null) }
    var selectedLegalCustomerId by remember { mutableStateOf<String?>(null) }
    var selectedLegalEmployeeId by remember { mutableStateOf<String?>(null) }
    var selectedLegalVendorId by remember { mutableStateOf<String?>(null) }
    var selectedLegalNoticeId by remember { mutableStateOf<String?>(null) }

    // IT State
    var selectedItDeviceId by remember { mutableStateOf<String?>(null) }
    var selectedPosTerminalId by remember { mutableStateOf<String?>(null) }
    var selectedBackupSnapshotId by remember { mutableStateOf<String?>(null) }
    var selectedAssetId by remember { mutableStateOf<String?>(null) }
    var selectedTicketId by remember { mutableStateOf<String?>(null) }

    //compaign state
    var selectedCampaignCode by remember { mutableStateOf<String?>(null) }

    // Logistics State
    var selectedShipmentId by remember { mutableStateOf<String?>(null) }
    var selectedReturnId by remember { mutableStateOf<String?>(null) }

    // HR State
    var employeeScreenMode by remember { mutableStateOf(ScreenMode.CREATE) }
    var selectedEmployeeId by remember { mutableStateOf<String?>(null) }
    var selectedAttendanceId by remember { mutableStateOf<String?>(null) }
    var selectedShiftId by remember { mutableStateOf<String?>(null) }
    var selectedDocumentId by remember { mutableStateOf<String?>(null) }
    var selectedDocumentCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedSalaryComponentId by remember { mutableStateOf<String?>(null) }
    // HR Salary Template state
    var selectedSalaryTemplateId by remember { mutableStateOf<String?>(null) }
    // HR Training Management state
    var selectedTrainingProgramId by remember { mutableStateOf<String?>(null) }
    var selectedTrainingAssignmentId by remember { mutableStateOf<String?>(null) }
    // HR Expense State
    var selectedExpenseClaimId by remember { mutableStateOf<String?>(null) }
    var selectedExpenseTypeId by remember { mutableStateOf<String?>(null) }
    var selectedClaimForPayment by remember { mutableStateOf<ExpenseClaimDto?>(null) }
    var selectedLeaveTypeIdForEdit by remember { mutableStateOf<String?>(null) }
    var selectedLeaveTypeIdForView by remember { mutableStateOf<String?>(null) }
    // Added policy selection states
    var selectedLeavePolicyIdForEdit by remember { mutableStateOf<String?>(null) }
    var selectedLeavePolicyIdForView by remember { mutableStateOf<String?>(null) }
    // State to track selected Piece Rate for Edit / History
    var selectedPieceRateIdForEdit by remember { mutableStateOf<String?>(null) }
    // State to track selected Exit Request ID for Manager Approval
    var selectedExitRequestId by remember { mutableStateOf<String?>(null) }
    // State to track selected Production Team ID for View / Edit
    var selectedProductionTeamId by remember { mutableStateOf<String?>(null) }
    //Secutiry State
    var selectedBackupId by remember { mutableStateOf<String?>(null) }
    var selectedRecoveryId by remember { mutableStateOf<String?>(null) }
    var selectedIntegrationId by remember { mutableStateOf<String?>(null) }
    var selectedApiLogId by remember { mutableStateOf<String?>(null) }
    var selectedAuditLogId by remember { mutableStateOf<String?>(null) }
    var selectedSupportTicketId by remember { mutableStateOf<String?>(null) }

    // Services State
    var selectedFeedbackId by remember { mutableStateOf<String?>(null) }
    var selectedComplaintId by remember { mutableStateOf<String?>(null) }
// 1. Declare state for Workflow / Production Stage
    var selectedServiceTemplate by remember { mutableStateOf<ProductionTemplateDto?>(null) }
    var selectedProductionStage by remember { mutableStateOf<ServicesProductionStageDto?>(null) }
    var selectedServiceRequestId by remember { mutableStateOf<String?>(null) }
    var selectedAlterationId by remember { mutableStateOf<String?>(null) }
    // Job card opened by "Go to assignment mode" from Production Details
    var selectedAssignmentJobCardId by remember { mutableStateOf<String?>(null) }

    // Dashboard recent-customer navigation state
    var selectedRecentCustomerId by remember { mutableStateOf<String?>(null) }

    // Sales State
    var isSalesSettingsMode by remember { mutableStateOf(false) }
    var selectedManagementOrderId by remember { mutableStateOf<String?>(null) }
    var editOrderId by remember { mutableStateOf<String?>(null) }
    var editingPricingId by remember { mutableStateOf<String?>(null) }
    var quotationScreenMode by remember { mutableStateOf("create") }
    var selectedMeasurementItem by remember { mutableStateOf<MeasurementItem?>(null) }
    // Holds the selected batch measurement item, section, and student across AnimatedContent transitions
    var selectedBatchMeasurement by remember { mutableStateOf<BatchMeasurementTrackingDto?>(null) }
    var selectedBatchSection by remember { mutableStateOf<String?>(null) }
    var selectedRosterStudent by remember { mutableStateOf<RosterBeneficiaryDto?>(null) }
    var selectedOpportunityId by remember { mutableStateOf<String?>(null) }


    // Panels and Feedback State
    var showModulesPanel by remember { mutableStateOf(false) }
    var modulesPanelInitialExpanded by remember { mutableStateOf<String?>(null) }
    var showQuickAccessPanel by remember { mutableStateOf(false) }
    var quickAccessBlur by remember { mutableStateOf(0.dp) }
    var showExitDialog by remember { mutableStateOf(false) }

    val deleteState by customerViewModel.deleteState.collectAsState()
    val editOverviewState by orderOverviewViewModel.overviewState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val implementedRoutes = remember {
        setOf(
            // ── Home & Settings ──
            "home",
            "settings",
            "profile-settings",
            // Profile Help Center route
            "profile_help_center",
            "global_search",
            "notifications",
            "business_agenda",
            "settings_overview",
            "module_settings",
            "organization_settings",
            "home_approval_rules",
            "home_create_approval_rule",
            "home_organization_profile",
            "home_business_setup",
            "home_branch_management",
            "home_department_teams",
            "home_designation",
            "home_role_management",
            "home_warehouse_management",
            "home_opening_balance",
            "manage_subscription",

            // ── Sales ──

            "sales_dashboard",
            "sales_lead",
            "create_lead",
            "view_lead",
            "edit_lead",
            "sales_customers",
            "create_customer",
            "view_customer",
            "edit_customer",
            "view_customer_recent",
            "sales_measurements",
            "sales_batch_measurements",
            "sales_batch_measurement_details",
            "sales_batch_measurement_overview",
            "sales_batch_measurement_detail",
            "sales_sales_orders",
            "create_order",
            "order_overview",
            "create_order_review",
            "sales_orders",
            "order_management_overview",
            "sales_pricing_overview",
            "create_garment_pricing",
            "garment_pricing_list",
            "sales_pricing_quotation",
            "create_quotation",
            "measurement_entry",
            "order_preview",
            "sales_payment_and_billing",
            "payment_detail",
            "sales_settings",
            "sales_garment_type",
            "sales_add_segment",
            "sales_category_detail",
            "sales_garment_category_detail",
            "sales_garment_profile",
            "sales_configuration_preview",
            "sales_add_existing_field",
            "sales_create_measurement_field",
            "sales_add_garment",
            "sales_add_garment_category",
            "sales_garment_pricing_setup",
            "sales_add_garment_pricing",
            "sales_add_fabric_pricing",
            "sales_add_work_pricing",
            "sales_measurement_list",
            "measurements_available_view",
            "measurement_management_view",
            "measurement_fields_config",
            "sales_opportunity_pipeline",
            "sales_opportunities",
            "create_opportunity",
            "opportunity_detail",
            "convert_lead_to_opportunity",
            "view_quotation",
            "sales_product_scanner",
            "sales_bundle_details",

            // ── Marketing ──
            "marketing_dashboard",
            "marketing_campaigns_overview",
            "marketing_all_campaigns",
            "marketing_campaign_detail",
            "marketing_advertising_overview",
            "marketing_advertising",
            "marketing_social_overview",
            "marketing_social_media",
            "marketing_promotions_overview",
            "marketing_all_promotions",
            "marketing_customers_overview",
            "marketing_all_customers",
            "marketing_website_overview",
            "marketing_traffic_engagement",
            "marketing_pages",
            "marketing_sources",
            "marketing_channels",
            "marketing_calendar",
            "marketing_insights",

            // ── Finance ──
            "finance_dashboard",
            "finance_sales_orders",
            "finance_sales_invoices",
            "finance_invoice_detail",
            "finance_receipts",
            "finance_purchase_invoices",
            "finance_purchase_invoice_detail",
            "finance_customers",
            "finance_customer_detail",
            "finance_expenses",
            "finance_chart_of_accounts",
            "finance_journal_screen",
            "finance_trial_balance",
            "finance_ledger",
            "finance_payments_received",
            "payment_detail_screen",
            "finance_payments_mode",
            "payment_mode_detail",
            "finance_add_gst",
            "finance_gst_settings",
            "finance_tax_rates",
            "finance_add_tax_group",
            "finance_create_customer",
            "finance_create_supplier",
            "finance_create_sales_invoice",
            "finance_bank_accounts",
            "finance_create_bank_account",
            "finance_bank_account_detail",
            "finance_bank_statements",
            "finance_bank_statement_detail",
            "finance_import_bank_statement",

            "finance_purchase_orders",
            "finance_purchase_receive",
            "finance_bills_list",
            "finance_purchase_returns",
            "finance_purchase_return_detail",
            "finance_create_purchase_return",

            "finance_receipt_detail",
            "finance_payments_made",
            "finance_record_payment",
            "finance_create_payment_receipt",
            "finance_credits",
            "finance_vendor_credits",
            "finance_create_credit",
            "finance_credit_detail",
            "finance_cash_book",
            "finance_cash_book_detail",
            // ── Inventory ──
            "inventory_dashboard",
            "inventory_create_supplier",

            // ── Inventory Core & Structure ──
            "inventory_items",
            "inventory_create_package",
            "inventory_all_items",
            "inventory_create_item",
            "inventory_item_detail",
            "inventory_item_groups",
            "inventory_create_item_group",
            "inventory_item_group_detail",
            "inventory_bulk",
            "inventory_all_bulk",
            "inventory_add_bulk",
            "inventory_bulk_detail",
            "inventory_adjustment",
            "inventory_adjustments",
            "inventory_transfer_order",
            "inventory_transfer_stock",
            "inventory_items_transfer_stock",
            "inventory_package_detail",

            // ── Inventory Billing & Bills ──
            "inventory_billing",
            "inventory_all_bills",
            "inventory_bill_preview",
            "inventory_create_bill",

            // ── Inventory Procurement Flow ──
            "inventory_procurement_returns",
            "inventory_returns",
            "inventory_picklist",
            "inventory_picklist_detail",
            "inventory_create_picklist",
            "inventory_packages",
            "inventory_suppliers",
            "inventory_procurement_suppliers",
            "inventory_supplier_detail",
            "inventory_procurement_purchase_request",
            "inventory_requisitions",
            "inventory_procurement_requisitions",
            "inventory_requisition_detail",
            "inventory_create_requisition",
            "inventory_purchase_orders",
            "inventory_procurement_purchase_order",
            "inventory_procurement_purchase_orders",
            "inventory_procurement_orders",
            "inventory_purchase_order_detail_flow",
            "inventory_create_purchase_order_flow",
            "inventory_purchase_receive",
            "inventory_procurement_purchase_receive",
            "inventory_purchase_detail",
            "inventory_purchase_new_bill",
            "inventory_purchase_preview_pdf",
            "inventory_procurement_bill_list",
            "inventory_bills_list",
            "inventory_procurement_bills_list",
            "inventory_payable_invoices",
            "inventory_payable_purchase_detail",
            "inventory_payable_preview_pdf",
            "inventory_payable_invoice_preview",
            "inventory_record_bill_payment",
            "inventory_barcode",
            "inventory_procurement_barcode",
            "inventory_procurement_barcode_list",
            "inventory_all_barcodes",
            "inventory_create_barcode",
            "inventory_barcode_generator",

            // ── Stock Management, Alerts & Settings ──
            "inventory_stock_location",
            "inventory_location_management",
            "inventory_procurement_location_management",
            "inventory_stock_location_details",
            "inventory_stock_location_form",
            "inventory_low_stock_alert",
            "inventory_low_stock_alerts",
            "inventory_create_purchase_order",
            "inventory_auto_reorder",
            "inventory_auto_reorder_detail",
            "inventory_auto_reorder_settings",
            "inventory_allocation_rules",
            "inventory_create_allocation",
            "inventory_pdf_templates",
            "inventory_location_structure",
            "inventory_floor_overview",
            "inventory_add_floor",
            "inventory_section_overview",
            "inventory_add_section",
            "inventory_rack_overview",
            "inventory_add_rack",
            "inventory_bin_overview",
            "inventory_add_bin",

            // ── Payables, Multi-Channel & Approvals ──
            "inventory_payables_invoices",
            "inventory_invoices",
            "inventory_payables_payments",
            "inventory_payables_credits",
            "inventory_credits",
            "inventory_procurement_credits",
            "inventory_multichannel_category_listing",
            "inventory_category_listing",
            "inventory_create_category",
            "inventory_approvals",
            "inventory_approval_detail",

            "inventory_payments_made",
            "inventory_payment_overview_detail",

            "inventory_multichannel_allocation_list",
            "inventory_multichannel_basic_info",
            "inventory_pricing_list",
            "inventory_new_pricing",

            // ── HR ──

            "hr_dashboard",
            "hr_create_feed",
            "hr_all_employees",
            "hr_employee_onboarding",
            "hr_employee_management",
            "hr_daily_attendance",
            "hr_attendance_manual_entry",
            "hr_attendance_shift_management",
            "hr_create_shift",
            "hr_attendance",
            "hr_attendance_detail",
            "hr_attendance_management",
            "hr_attendance_biometric_management",
            "hr_monthly_attendance",
            "hr_leave_dashboard",
            "hr_leave_balance",
            "hr_leave_approval",
            "hr_apply_leave",
            "hr_payroll_salary_structure",
            "hr_payroll_salary_components",
            "hr_payroll_salary_components_create",
            "hr_organization_structure",

            // Salary Template Routes
            "hr_payroll_salary_templates",
            "hr_payroll_salary_templates_form",

            "hr_document_categories",
            "hr_employee_document_upload",
            "hr_new_document_upload",
            "hr_expense_claims",
            "hr_expense_new_claim",
            "hr_expense_type",
            "hr_add_expense_type",
            "hr_submit_expense_claim",
            "hr_expense_claim_detail",
            "hr_expense_claim_detail_readonly",
            "hr_expense_finance_reimbursement",
            "hr_edit_expense_claim",
            "hr_expense_process_payment",
            "hr_leave_types",
            "hr_create_leave_type",
            "hr_view_leave_type",
            "hr_leave_policies",
            "hr_piece_rate_setup",
            "hr_add_document_category",
            // Exit Management, Clearance & Settlement routes
            "hr_exit_management",
            "hr_exit_request_form",
            "hr_exit_manager_approval",
            "hr_exit_clearance",
            "hr_exit_clearance_detail",
            "hr_exit_settlements",
            "hr_exit_settlement_detail",
            "hr_production_team",
            "hr_create_production_team",
            "hr_production_team_detail",

            // ── Logistics ──
            "logistics_dashboard",
            "logistics_delivery",
            "logistics_dispatched",
            "delivery_detail",
            "logistics_order_tracking",
            "tracking_overview",
            "logistics_courier_management",
            "logistics_shipments",
            "shipment_detail",
            "create_shipment",
            "courier_overview",
            "logistics_courier_partner_list",
            "courier_partner_overview",
            "add_courier_partner",
            "logistics_tracking_events",
            "logistics_returns",
            "return_detail",
            "create_return",
            "logistics_cod_screen",

            "security_dashboard",
            "security_users",
            "security_create_user",
            "security_roles",
            "security_data_backup",
            "security_api_integration",
            "security_api_logs",
            "security_api_log_detail",
            "security_mobile_security",
            "security_help_center",
            "security_support_ticket",
            "security_create_support_ticket",
            "security_support_ticket_detail",
            "security_audit_logs",
            "security_audit_log_detail",
            "security_recovery",
            "security_recovery_detail",
            "security_create_backup",
            "security_backup_detail",
            "security_create_api_integration",
            "security_api_integration_detail",

            "it_dashboard",
            "it_device_management",
            "it_pos_billing",
            "it_integrations",
            "it_backup_recovery",
            "it_backup_recovery_detail",
            "it_asset_management",
            "it_asset_detail",
            "it_asset_register",
            "it_service_desk",
            "it_service_desk_create",
            "it_service_desk_detail",
            "legal_dashboard",
            "legal_calendar",
            "legal_contracts",
            "legal_contract_detail",
            "legal_create_contract",
            "legal_compliance",
            "legal_compliance_detail",
            "legal_create_compliance",
            "legal_document_detail",
            "legal_documents",
            "legal_create_document",
            "legal_licenses",
            "legal_license_detail",
            "legal_create_license",
            "legal_customer",
            "legal_customer_detail",
            "legal_create_customer_record",
            "legal_employee",
            "legal_employee_detail",
            "legal_create_employee",
            "legal_vendor",
            "legal_vendor_detail",
            "legal_create_vendor",
            "legal_notice",
            "legal_notice_detail",
            "legal_create_notice",

            // ── Services ──
            "services_service_status",
            "services_delay_rework",
            "services_service_delivery",
            "service_status_detail",
            "services_service_orders",
            "services_service_order",
            "services_production_works",
            "service_order_overview",
            "services_customer_complaints",
            "complaint_detail",
            "services_production_pipeline",
            "services_qc_delivery",
            "services_assignment_mode",
            "services_customer_feedback",
            "feedback_detail",
            "services_alteration_management",
            "create_alteration",
            "services_service_request",
            "create_request",
            "review_services",
            "review_service_request",
            "services_service_templates",
            "services_create_service_template",
            "services_view_service_template",
            "services_production_stages",
            "services_create_production_stage",
            "services_workflow_stages",

            "logistics_orders",
            "logistics_order_detail",

            // ── Reports ──
            "reports_sales",
            "reports_sales_lead_master",
            "reports_sales_lead_source",
            "reports_sales_lead_overdue",
            "reports_sales_lead_activity",
            "reports_sales_opp_master",
            "reports_sales_opp_funnel",
            "reports_sales_opp_closing",
            "reports_sales_cust_master",
            "reports_sales_cust_ltv",
            "reports_sales_cust_credit",
            "reports_sales_cust_dormant",
            "reports_sales_meas_master",
            "reports_sales_meas_stale",
            "reports_sales_order_master",
            "reports_sales_order_stream",
            "reports_sales_order_sla",
            "reports_sales_branch_wise",
            "reports_sales_quote_master",
            "reports_sales_quote_discount",
            "reports_sales_quote_expiring",
            "reports_marketing",
            "reports_finance",
            "reports_inventory",
            "reports_logistics",
            "reports_services",
            "reports_human_resource",
            "reports_hr_attendance_register",
            "reports_hr_payroll_run_audit",
            "reports_hr_piece_rate_wage",
            "reports_hr_reimbursement_claims",
            "reports_sec_incidents_alerts",
            "reports_sec_access_activity",
            "reports_sec_api_integrations",
            "reports_it_assets",
            "reports_it_service_desk",
            "reports_it_integration_sync",
            "reports_it_system_backup",
            "reports_it",
            "reports_security",
            "reports_legal",

            // ── Finance report sub-screens ──
            "reports_fin_gstr1",
            "reports_fin_gstr3b",
            "reports_fin_input_gst",
            "reports_fin_output_gst",
            "reports_fin_gst_breakup",
            "reports_fin_revenue_expense",
            "reports_fin_receivables_aging",
            "reports_fin_payables_aging",
            "reports_fin_gst_summary",
            "reports_fin_payment_collection",
            "reports_fin_advance_payment",
            "reports_fin_payment_mode",
            "reports_fin_balance_pending",
            "reports_fin_overdue_payment",
            "reports_fin_gst_sales",
            "reports_fin_branch_sales",
            "reports_fin_branch_expenses",
            "reports_fin_branch_pnl",
            "reports_fin_branch_outstanding",
            "reports_fin_branch_collection",
            "reports_fin_performance_comparison",
            // Bank & Cash report sub-screens
            "reports_fin_bank_cash_book",
            "reports_fin_bank_wise_transactions",
            "reports_fin_cash_collection",
            "reports_fin_bank_reconciliation",
            "reports_fin_daily_cash_balance",
            "reports_fin_bank_balance_summary",
            "reports_fin_digital_collections",
            // Additional finance report sub-screens
            "reports_fin_additional_sales_collection",
            "reports_fin_additional_purchase_expenses",
            "reports_fin_additional_accounts_receivable",
            "reports_fin_additional_accounts_payable",
            "reports_fin_additional_payment_management",
            "reports_fin_additional_petty_cash",
            "reports_fin_balance_sheet",
            "reports_fin_trial_balance",
            "reports_fin_salary_payroll",
            "reports_fin_audit_trail",

            // ── Inventory report sub-screens ──
            "reports_inv_stock_summary",
            "reports_inv_low_stock",
            "reports_inv_stock_movement",
            "reports_inv_material_consumption",
            "reports_inv_valuation",

            // ── Logistics report sub-screens ──
            "reports_log_delivery_perf",
            "reports_log_shipment_tracking",
            "reports_log_returns_rto",
            "reports_log_cod_recon",

            // ── Services report sub-screens ──
            "reports_svc_feedback_nps",
            "reports_svc_complaints",
            "reports_svc_sla",

            // ── Legal report sub-screens ──
            "reports_legal_contracts_expiry",
            "reports_legal_compliance_license",
            "reports_legal_cases_disputes",

            // ── Marketing report sub-screens ──
            "reports_mkt_campaign_perf",
            "reports_mkt_channel_perf",
        )
    }
    // Module prefixes that automatically allow navigation without manual registration
    val autoAllowedPrefixes = remember {
        listOf("security_", "marketing_", "it_", "legal_", "hr_", "sales_", "finance_", "inventory_", "logistics_", "services_", "reports_", "home_")
    }

    // Checks plan subscription FIRST, then user role permissions before pushing a route
    fun safeNavigate(route: String, overrideAction: PermissionAction? = null) {
        val navKey = normalizeRoute(route)
        val mapping = permissionViewModel.getRouteFeatureMapping(navKey)

        val reportCategoryKeys = ReportPermissions.getCategoryKeysForRoute(navKey)
        if (reportCategoryKeys != null) {
            // 1. Check if at least one report in this category is included in the active plan
            if (!permissionViewModel.isAnyReportFeatureSubscribed(reportCategoryKeys)) {
                paywallModuleConfig = permissionViewModel.getPaywallConfigForModule("reports")
                navigateTo("module_upgrade_paywall")
                return
            }

            // 2. Check if the user has VIEW permission for at least one report in this category
            if (!permissionViewModel.canViewAnyReportFeature(reportCategoryKeys)) {
                restrictedFeatureName = "Reports - ${navKey.removePrefix("reports_").replace("_", " ")}"
                showAccessRestrictedDialog = true
                return
            }
        }else if (mapping != null) {
            val (module, feature) = mapping
            val requiredAction = overrideAction ?: permissionViewModel.getRouteAction(navKey)

            // 1. Highest priority: Plan Subscription check -> show Upgrade Paywall if feature is not in the plan
            val isPlanSubscribed = permissionViewModel.isPlanFeatureSubscribed(module, feature)
            if (!isPlanSubscribed) {
                val targetPaywallKey = when (navKey) {
                    "home_organization_profile" -> "organizationprofile"
                    "inventory_requisitions", "inventory_create_requisition", "inventory_requisition_detail" -> "requisitionPage"
                    "inventory_dashboard" -> "inventoryDashboard"
                    "inventory_suppliers", "inventory_supplier_detail" -> "suppliers"
                    "inventory_purchase_orders", "inventory_purchase_order_detail_flow" -> "purchaseOrders"
                    "inventory_purchase_receive", "inventory_purchase_receive_detail" -> "purchaseReceives"
                    "inventory_all_bills", "inventory_payable_purchase_detail" -> "purchaseInvoices"
                    "inventory_payments_made", "inventory_payment_overview_detail" -> "purchasePayables"
                    "inventory_credits", "finance_vendor_credits" -> "purchaseCredits"
                    "it_integrations" -> "integrations"
                    else -> module
                }
                paywallModuleConfig = permissionViewModel.getPaywallConfigForModule(targetPaywallKey)
                navigateTo("module_upgrade_paywall")
                return
            }

            // 2. Plan is valid: now check user role permission -> show AccessRestrictedDialog only for VIEW denials
            val hasUserPermission = permissionViewModel.canUserAction(module, feature, requiredAction)
            if (!hasUserPermission) {
                if (requiredAction == PermissionAction.VIEW) {
                    restrictedFeatureName = "${module.replaceFirstChar { it.uppercase() }} - $feature"
                    showAccessRestrictedDialog = true
                }
                return
            }
        }

        val isAutoAllowed = autoAllowedPrefixes.any { navKey.startsWith(it) }
        if (navKey in implementedRoutes || isAutoAllowed) {
            isSalesSettingsMode = false
            navigateTo(navKey)
        } else {
            DynamicIslandManager.showSuccess("Coming Soon, Stay tuned!")
        }
    }

    val homeBackStackEntry = remember { navController.getBackStackEntry("home") }
    val pendingOrderIdFlow = homeBackStackEntry.savedStateHandle.getStateFlow<String?>("pendingOrderId", null)
    val pendingOrderId by pendingOrderIdFlow.collectAsStateWithLifecycle()

    // Fetch portalName from Room DB settings table
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val db = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    DatabaseEntryPoint::class.java
                ).appDatabase()
                val cursor = db.openHelper.readableDatabase.query("SELECT portalName FROM settings LIMIT 1")
                cursor.use {
                    if (it.moveToFirst()) {
                        val colIndex = it.getColumnIndex("portalName")
                        if (colIndex != -1) {
                            portalName = it.getString(colIndex).orEmpty()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(pendingOrderId) {
        val id = pendingOrderId
        if (id != null) {
            selectedOrderId = id
            navigateTo("order_overview")
            homeBackStackEntry.savedStateHandle["pendingOrderId"] = null
        }
    }

    LaunchedEffect(editOrderId) {
        editOrderId?.let { id ->
            // 1. Check plan subscription first before checking edit permission
            if (!permissionViewModel.isPlanFeatureSubscribed("sales", "orders")) {
                paywallModuleConfig = permissionViewModel.getPaywallConfigForModule("sales")
                navigateTo("module_upgrade_paywall")
                editOrderId = null
            } else if (!permissionViewModel.canUserAction("sales", "orders", PermissionAction.EDIT)) {
                // 2. Block API call silently when edit permission is denied
                editOrderId = null
            } else {
                orderOverviewViewModel.fetchSalesOverview(id)
            }
        }
    }

    val userEntity by authViewModel.user.collectAsStateWithLifecycle()

    // Request POST_NOTIFICATIONS runtime permission on Android 13+ (API 33+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!isGranted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Open Notifications screen directly if user tapped a system tray notification
        val openScreen = activity.intent?.getStringExtra(CusoFirebaseMessagingService.EXTRA_OPEN_SCREEN)
        if (openScreen == "notifications") {
            navigateTo("notifications")
            activity.intent?.removeExtra(CusoFirebaseMessagingService.EXTRA_OPEN_SCREEN)
        }

        // Automatically fetch device FCM token and register with backend server for push notifications
        topbarEventViewModel.registerDeviceFcmToken()
    }

    val isAccountSetupPending by AccountSetupRedirectManager.isSetupPending.collectAsStateWithLifecycle()

    LaunchedEffect(editOverviewState) {
        if (editOrderId == null) return@LaunchedEffect
        when (val s = editOverviewState) {
            is OrderOverviewState.Success -> {
                pendingOrderReviewData = s.data.toOrderReviewData()
                navigateTo("create_order")
                editOrderId = null
            }
            is OrderOverviewState.Error -> {
                editOrderId = null
            }
            else -> Unit
        }
    }

    LaunchedEffect(isLoggedOut) {
        if (isLoggedOut) {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val legalViewModel: LegalViewModel = hiltViewModel()

    // Re-runs top-level screen API calls when currentScreen changes or user triggers refresh
    LaunchedEffect(currentScreen, refreshKey) {
        if (currentScreen == "legal_employee") {
            legalViewModel.fetchLegalEmployees()
        } else if (refreshKey > 0 && currentScreen == "notifications") {
            topbarEventViewModel.fetchNotifications()
        } else if (refreshKey > 0 && currentScreen == "business_agenda") {
            topbarEventViewModel.fetchBusinessAgenda()
        }
    }

    LaunchedEffect(deleteState) {
        when (val state = deleteState) {
            is CustomerDeleteState.Success -> {
                DynamicIslandManager.showSuccess("Customer deleted successfully")
                customerViewModel.resetDeleteState()
            }
            is CustomerDeleteState.Error -> {
                DynamicIslandManager.showError(state.message)
                customerViewModel.resetDeleteState()
            }
            else -> {}
        }
    }

    val showHomePanel = currentScreen == "settings" ||
            currentScreen == "home_organization_profile" ||
            currentScreen == "home_branch_management" ||
            currentScreen == "home_department_teams" ||
            currentScreen == "home_approval_rules" ||
            currentScreen == "home_designation" ||
            currentScreen == "home_role_management" ||
            currentScreen == "home_warehouse_management" ||
            currentScreen == "home_opening_balance"

    val showSalesPanel = isSalesSettingsMode
    // Hide TopBar & BottomBar on paywall and full-screen global search views
    val hideChromeBars = currentScreen == "module_upgrade_paywall"
    // ── 1. MODULARIZED BACK HANDLER ──
    HomeBackHandler(
        screenStackSize = screenStack.size,
        currentScreen = currentScreen,
        isDrawerOpen = isDrawerOpen,
        showModulesPanel = showModulesPanel,
        showQuickAccessPanel = showQuickAccessPanel,
        onCloseDrawer = { isDrawerOpen = false },
        onCloseModulesPanel = { showModulesPanel = false },
        onCloseQuickAccessPanel = { showQuickAccessPanel = false },
        onSetSalesSettingsMode = { isSalesSettingsMode = it },
        onClearStateForScreen = { scr ->
            when (scr) {
                "module_upgrade_paywall" -> paywallModuleConfig = null
                "hr_create_leave_policy" -> selectedLeavePolicyIdForEdit = null
                "hr_view_leave_policy" -> selectedLeavePolicyIdForView = null
                "hr_add_edit_piece_rate" -> selectedPieceRateIdForEdit = null
                // Clear selected exit request ID when leaving approval, clearance, or settlement detail
                "hr_exit_manager_approval",
                "hr_exit_clearance_detail",
                "hr_exit_settlement_detail" -> selectedExitRequestId = null
                // Clear selected production team ID when leaving create/edit or detail screen
                "hr_create_production_team",
                "hr_production_team_detail" -> selectedProductionTeamId = null
                "security_support_ticket_detail" -> selectedSupportTicketId = null
                "security_create_support_ticket" -> { /* No persisted ID to reset */ }
                "security_help_article_detail" -> { /* Reset article state */ }
                "security_audit_log_detail" -> selectedAuditLogId = null
                "security_api_log_detail" -> selectedApiLogId = null
                "security_api_integration_detail" -> selectedIntegrationId = null
                "security_create_api_integration" -> { /* No persisted ID to clean */ }
                "security_recovery_detail" -> {
                    selectedRecoveryId = null // Clear recovery ID when exiting detail screen
                }
                "security_create_backup" -> { /* No persisted ID to clean */ }
                "security_backup_detail" -> {
                    selectedBackupId = null
                }
                "hr_create_leave_type" -> selectedLeaveTypeIdForEdit = null
                "hr_view_leave_type" -> selectedLeaveTypeIdForView = null
                "security_users", "security_create_user" -> { /* Reset user state if needed */ }
                "home_create_role" -> selectedRoleIdForEdit = null
                "home_create_approval_rule" -> selectedApprovalRuleIdForEdit = null
                "marketing_campaign_detail" -> selectedCampaignCode = null
                "it_service_desk_detail" -> selectedTicketId = null
                "it_asset_detail" -> selectedAssetId = null
                "it_backup_recovery_detail" -> selectedBackupSnapshotId = null
                "it_pos_billing_detail" -> selectedPosTerminalId = null
                "it_device_detail" -> selectedItDeviceId = null
                "logistics_order_detail", "courier_overview", "logistics_cod_detail" -> selectedLogisticsPackageId = null
                "shipment_detail", "tracking_overview" -> selectedShipmentId = null
                "return_detail", "create_return" -> selectedReturnId = null
                "legal_notice_detail", "legal_create_notice" -> selectedLegalNoticeId = null
                "legal_vendor_detail", "legal_create_vendor" -> selectedLegalVendorId = null
                "legal_employee_detail", "legal_create_employee" -> selectedLegalEmployeeId = null
                "legal_customer_detail", "legal_create_customer_record" -> selectedLegalCustomerId = null
                "legal_document_detail", "legal_create_document" -> selectedLegalDocumentId = null
                "legal_license_detail", "legal_create_license" -> selectedLegalLicenseId = null
                "services_production_pipeline",
                "services_qc_delivery",
                "order_overview",
                "service_order_overview" -> selectedOrderId = null
                "logistics_order_detail", "courier_overview" -> selectedLogisticsPackageId = null
                "legal_contract_detail", "legal_create_contract" -> selectedLegalContractId = null
                "legal_compliance_detail" -> selectedLegalComplianceId = null
                "services_customer_complaints", "complaint_detail" -> selectedComplaintId = null
                "services_customer_complaints" -> selectedComplaintId = null
                "feedback_detail" -> selectedFeedbackId = null
                "create_alteration", "view_alteration" -> selectedAlterationId = null
                "hr_expense_process_payment" -> selectedClaimForPayment = null
                "hr_add_expense_type" -> selectedExpenseTypeId = null
                "hr_expense_claim_detail",
                "hr_submit_expense_claim",
                "hr_edit_expense_claim" -> selectedExpenseClaimId = null
                "hr_expense_claim_detail", "hr_submit_expense_claim" -> selectedExpenseClaimId = null
                "inventory_new_pricing" -> selectedPriceListId = null
                "finance_purchase_return_detail" -> selectedPurchaseReturnId = null
                "finance_bank_account_detail" -> selectedBankAccountId = null
                "finance_bank_statement_detail" -> selectedStatementId = null
                "finance_cash_book_detail" -> selectedCashShiftId = null
                "finance_credit_detail" -> selectedCreditNoteId = null
                "inventory_package_detail" -> selectedPackageIdForDetail = null
                "inventory_create_package" -> selectedPackageIdForEdit = null
                "hr_new_document_upload", "hr_view_document_upload" -> selectedDocumentId = null
                "inventory_picklist_detail", "inventory_create_picklist" -> selectedPicklistId = null
                "hr_add_document_category" -> selectedDocumentCategoryId = null
                "hr_assign_training_form" -> selectedTrainingAssignmentId = null
                "hr_add_edit_program" -> selectedTrainingProgramId = null
                "hr_payroll_salary_templates_form" -> selectedSalaryTemplateId = null
                "hr_payroll_salary_components_create" -> selectedSalaryComponentId = null
                "review_services", "review_service_request" -> selectedServiceRequestId = null
                "create_opportunity", "opportunity_detail" -> selectedOpportunityId = null
                "services_view_service_template", "services_create_service_template" -> {
                    selectedServiceTemplate = null
                }
                "services_create_production_stage" -> {
                    selectedProductionStage = null
                }
                // Reset category edit ID when leaving create/edit screen
                "inventory_create_category" -> selectedCategoryIdForEdit = null
                "create_order_review", "create_order" -> pendingOrderReviewData = null
                "finance_invoice_detail", "inventory_payable_purchase_detail" -> selectedInvoiceId = null
                "finance_receipt_detail" -> selectedReceiptId = null
                "finance_create_customer" -> selectedRecentCustomerId = null
                "measurements_available_view", "measurement_management_view" -> selectedMeasurementItem = null
                "sales_batch_measurement_details" -> selectedBatchMeasurement = null
                "sales_batch_measurement_overview" -> selectedBatchSection = null
                "sales_batch_measurement_detail" -> selectedRosterStudent = null
                "finance_ledger" -> selectedLedgerAccountId = null
                "finance_supplier_detail" -> selectedSupplier = null
                "inventory_approval_detail" -> selectedApprovalId = null
                "inventory_item_detail" -> selectedInventoryItemId = null
                "inventory_create_purchase_order" -> selectedLowStockItem = null
                "inventory_create_item_group" -> selectedItemGroupId = null
                "hr_employee_onboarding" -> selectedEmployeeId = null
                "hr_attendance_detail" -> selectedAttendanceId = null
                "hr_create_shift" -> selectedShiftId = null
                "view_customer", "edit_customer" -> selectedCustomer = null
                "view_customer_recent" -> selectedRecentCustomerId = null
                "order_overview", "service_order_overview" -> selectedOrderId = null
                "order_management_overview" -> selectedManagementOrderId = null
                "payment_mode_detail" -> selectedPaymentModeId = null
                "inventory_purchase_order_detail_flow" -> selectedPurchaseOrderForDetail = null
            }
        },
        onGoBack = { goBack() }
    )

    // At the root "home" screen with no drawer or panel open, back gesture
    // shows an exit confirmation instead of doing nothing
    BackHandler(
        enabled = currentScreen == "home" &&
                screenStack.size <= 1 &&
                !isDrawerOpen &&
                !showModulesPanel &&
                !showQuickAccessPanel
    ) {
        showExitDialog = true
    }

    ExitAppDialog(
        show = showExitDialog,
        onDismiss = { showExitDialog = false }
    )

    // Persist subscription lock state locally so reopening the app enforces access immediately
    val trialPrefs = remember(context) {
        context.getSharedPreferences("cuso_trial_cache", Context.MODE_PRIVATE)
    }
    val currentUserId = userEntity?.userId.orEmpty()

    // Determine whether the signed-in user has Owner/Admin privileges to manage billing
    val isOwnerOrAdmin = remember(userEntity?.role) {
        val roleName = userEntity?.role?.trim()?.lowercase().orEmpty()
        roleName == "owner" || roleName == "admin" || roleName == "organization admin"
    }

    // Clear cached fast-launch and subscription state on logout so the next login starts clean
    LaunchedEffect(isLoggedOut) {
        if (isLoggedOut) {
            context.getSharedPreferences("cuso_fast_launch", Context.MODE_PRIVATE).edit { clear() }
            trialPrefs.edit { clear() }
        }
    }

    // Track exact endDate timestamp so active trial sessions lock immediately when expired
    val trialEndEpochMs = remember(planLimits) {
        parseIsoToEpochMillis(planLimits?.subscription?.endDate)
    }
    var hasEndDateElapsed by remember(trialEndEpochMs, planLimits) {
        val subStatus = planLimits?.subscription?.status.orEmpty().lowercase()
        mutableStateOf(
            trialEndEpochMs != null &&
                    System.currentTimeMillis() >= trialEndEpochMs &&
                    subStatus != "active"
        )
    }

    // Schedule exact wakeup at trial endDate while the app remains open
    LaunchedEffect(trialEndEpochMs, planLimits) {
        val sub = planLimits?.subscription ?: return@LaunchedEffect
        if (sub.status.equals("active", ignoreCase = true)) {
            hasEndDateElapsed = false
            return@LaunchedEffect
        }
        if (trialEndEpochMs != null) {
            val remainingMs = trialEndEpochMs - System.currentTimeMillis()
            if (remainingMs > 0L) {
                delay(remainingMs.milliseconds)
            }
            hasEndDateElapsed = true
            permissionViewModel.fetchPlanLimitsAndModules(forceRefreshModules = true)
        }
    }

    // Keep local cache synced with the latest subscription status from API
    LaunchedEffect(planLimits, currentUserId, hasEndDateElapsed) {
        val sub = planLimits?.subscription ?: return@LaunchedEffect
        val subStatus = sub.status.orEmpty().lowercase()
        val trial = sub.trial
        val isTrialTimeExpired = hasEndDateElapsed || (trial?.isExpired == true) || subStatus == "expired"
        val isPlanActive = subStatus == "active" || (subStatus == "trialing" && !isTrialTimeExpired)
        val isLockedNow = !isPlanActive
        val cachedEndLabel = trial?.trialEndsFormatted?.takeIf { it.isNotBlank() }
            ?: formatTrialEndDate(sub.endDate)

        trialPrefs.edit {
            putString("userId", currentUserId)
                .putBoolean("isExpired", isLockedNow)
                .putString("endLabel", cachedEndLabel)
                .putLong("endEpochMs", trialEndEpochMs ?: -1L)
                .putBoolean("isPaidActive", isPlanActive)
        }
    }

    // Instant cached check while network call is in flight
    val cachedExpiredBlock = remember(planLimits, currentUserId) {
        if (planLimits != null) {
            false
        } else {
            val cachedUser = trialPrefs.getString("userId", "").orEmpty()
            val matchesUser = currentUserId.isBlank() || cachedUser == currentUserId
            val isPlanActive = trialPrefs.getBoolean("isPaidActive", false)
            val cachedLocked = trialPrefs.getBoolean("isExpired", false)
            val cachedEndEpoch = trialPrefs.getLong("endEpochMs", -1L)
            val elapsedFromCache = !isPlanActive && cachedEndEpoch > 0L && System.currentTimeMillis() >= cachedEndEpoch
            matchesUser && !isPlanActive && (cachedLocked || elapsedFromCache)
        }
    }

    // Evaluate SubscriptionGuard conditions: show guard only when subscription is inactive or trial expired
    val shouldShowSubscriptionGuard = remember(
        planLimits,
        isAccountSetupPending,
        isLoggedOut,
        token,
        hasEndDateElapsed,
        cachedExpiredBlock
    ) {
        if (isAccountSetupPending || isLoggedOut || token.isEmpty()) return@remember false
        val sub = planLimits?.subscription
        if (sub == null) {
            cachedExpiredBlock
        } else {
            val subStatus = sub.status.orEmpty().lowercase()
            val trial = sub.trial
            val isTrialTimeExpired = hasEndDateElapsed || (trial?.isExpired == true) || subStatus == "expired"
            val isPlanActive = subStatus == "active" || (subStatus == "trialing" && !isTrialTimeExpired)
            !isPlanActive
        }
    }

    if (shouldShowSubscriptionGuard) {
        val sub = planLimits?.subscription
        val subStatus = sub?.status.orEmpty().lowercase()
        val trial = sub?.trial

        // Check manual offline/bank payment pending verification state
        val isManualPending = sub?.gatewayUsed.equals("manual", ignoreCase = true) &&
                (subStatus == "pending" || subStatus == "unpaid")

        // Check whether the lock is specifically due to an ended free trial
        val isTrialExpiredState = !isManualPending && (
                hasEndDateElapsed ||
                        (trial != null && (trial.isExpired || (trial.isTrial && subStatus != "trialing"))) ||
                        subStatus == "expired"
                )

        // Check whether auto-pay failed at the end of the trial
        val isAutoPayFailed = isTrialExpiredState && (subStatus == "halted" || subStatus == "past_due")

        val trialEndLabel = trial?.trialEndsFormatted
            ?.takeIf { it.isNotBlank() }
            ?: sub?.endDate?.let { formatTrialEndDate(it) }
            ?: trialPrefs.getString("endLabel", "").orEmpty()

        CompositionLocalProvider(LocalAppTokens provides tokens) {
            TrialExpiredBlockScreen(
                trialEndedDate = trialEndLabel,
                isOwnerOrAdmin = isOwnerOrAdmin,
                isTrialExpired = isTrialExpiredState,
                isManualPending = isManualPending,
                isAutoPayFailed = isAutoPayFailed,
                onChoosePlanClick = {
                    val targetPortal = portalName.trim()
                    val pricingUrl = if (targetPortal.isNotEmpty()) {
//                        "http://tailor.cuso.in/$targetPortal/home/settings/pricing"
                        "http://localhost:3000/$targetPortal/home/settings/pricing"
                    } else {
//                        "http://tailor.cuso.in/home/settings/pricing"
                        "http://localhost:3000/home/settings/pricing"
                    }
                    val browserIntent = Intent(Intent.ACTION_VIEW, pricingUrl.toUri()).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(browserIntent)
                },
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
        return
    }

    // ═════════════════════════════════════════════════════════════════════════
    // ── TOTAL WORKSPACE LOCK ENFORCEMENT ──
    // ═════════════════════════════════════════════════════════════════════════
    if (isWorkspaceLocked && !isAccountSetupPending) {
        // Blocks hardware back-press navigation
        BackHandler(enabled = true) { /* Locked */ }

        // Render lock screen and open external browser with dynamic portalName
        WorkspaceLockedScreen(
            onUnlockWorkspace = {
                val targetPortal = portalName.ifBlank { "" }
                val pricingUrl = "http://tailor.cuso.in/$targetPortal/home/settings/pricing"
                val browserIntent = Intent(Intent.ACTION_VIEW, pricingUrl.toUri()).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
            },
            onBackToLogin = {
                // Clear session and navigate to root login screen
                authViewModel.logout {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        )
        return // Prevents rendering other UI components until unlocked
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalAppTokens provides tokens) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .blurScrim(if (showTrialDialog) 20.dp else 0.dp),
                containerColor = Primary_background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    // Keep TopBar visible on Notifications and Business Agenda screens
                    if (!hideChromeBars) {
                        TopBar(
                            hasNotification = unreadNotificationCount > 0,
                            trialInfo = trialInfo,
                            showQrScanner = showQrScannerInTopBar,
                            // Navigate back to HomeDashboardScreen when clicking the TopBar logo
                            onLogoClick = {
                                isSalesSettingsMode = false
                                isDrawerOpen = false
                                if (currentScreen != "home") {
                                    resetToHome()
                                }
                            },
                            onTrialClick = { showTrialDialog = true },
                            onSearchClick = { navigateTo("global_search") },
                            onCalendarClick = { navigateTo("business_agenda") },
                            onQrScannerClick = { safeNavigate("sales_product_scanner") },
                            onNotificationClick = { navigateTo("notifications") },
                            onProfileClick = { navigateTo("profile-settings") }
                        )
                    }
                },
                bottomBar = {
                    // Keep BottomBar visible on Notifications and Business Agenda screens
                    if (!hideChromeBars) {
                        BottomBar(
                            navController = navController,
                            isSettingsOpen = showHomePanel || showSalesPanel,
                            currentScreen = currentScreen,
                            isDrawerOpen = isDrawerOpen,
                            onDrawerToggle = { isDrawerOpen = !isDrawerOpen },
                            onDrawerClose = { isDrawerOpen = false },
                            onSettingsClick = {
                                if (
                                    currentScreen == "sales_lead" ||
                                    currentScreen == "create_lead" ||
                                    currentScreen == "view_lead" ||
                                    currentScreen == "edit_lead"
                                ) {
                                    isSalesSettingsMode = true
                                    navigateTo("sales_settings")
                                } else {
                                    if (showHomePanel || showSalesPanel) {
                                        isSalesSettingsMode = false
                                        resetToHome()
                                    } else {
                                        navigateTo("settings")
                                    }
                                }
                            },
                            onMenuItemClick = { route ->
                                when (route) {
                                    "home" -> {
                                        isSalesSettingsMode = false
                                        resetToHome()
                                        isDrawerOpen = false
                                    }

                                    "settings" -> {
                                        navigateTo("settings")
                                        isDrawerOpen = false
                                    }

                                    else -> {
                                        safeNavigate(route)
                                        isDrawerOpen = false
                                    }
                                }
                            },
                            onModulesClick = {
                                modulesPanelInitialExpanded = menuForScreen(currentScreen)
                                showModulesPanel = true
                            },
                            onAddClick = { showQuickAccessPanel = true },
                            onLogout = {
                                context.getSharedPreferences("cuso_fast_launch", Context.MODE_PRIVATE).edit { clear() }
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            showHomePanel = showHomePanel,
                            showSalesPanel = showSalesPanel,
                            isSalesSettingsMode = isSalesSettingsMode,
                            myPermissions = myPermissions,
                            getFeatureMapping = { route ->
                                permissionViewModel.getRouteFeatureMapping(normalizeRoute(route))
                            },
                            onBlurScrimChange = { radius, _ -> sidebarBlur = radius }
                        )
                    }
                }
            ) { innerPadding ->
                // Dispatcher to forward unconsumed vertical drags from non-scrollable areas to PullToRefreshBox
                val pullNestedScrollDispatcher = remember { NestedScrollDispatcher() }
                val noOpNestedScrollConnection = remember { object : NestedScrollConnection {} }
                val pullDraggableState = rememberDraggableState { delta ->
                    val available = Offset(0f, delta)
                    // Allow PullToRefreshBox to consume upward pull first if already pulled down
                    val preConsumed = pullNestedScrollDispatcher.dispatchPreScroll(
                        available = available,
                        source = NestedScrollSource.UserInput
                    )
                    // Forward remaining downward pull delta to trigger the refresh indicator
                    val remaining = available - preConsumed
                    pullNestedScrollDispatcher.dispatchPostScroll(
                        consumed = preConsumed,
                        available = remaining,
                        source = NestedScrollSource.UserInput
                    )
                }

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        isRefreshing = true
                        // Hard reload: clears old cache in Room and fetches fresh data from network
                        if (token.isNotBlank()) {
                            profileViewModel.refreshOrganization(token)
                        }
                        permissionViewModel.fetchPermissions(forceRefresh = true) {
                            // Refresh trial and subscription limits alongside permissions
                            permissionViewModel.fetchPlanLimitsAndModules()
                            isRefreshing = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent)
                            .blurScrim(if (showAccessRestrictedDialog) 16.dp else sidebarBlur)
                            // Connect dispatcher to the parent PullToRefreshBox nested scroll node
                            .nestedScroll(noOpNestedScrollConnection, pullNestedScrollDispatcher)
                            // Capture unconsumed vertical drags anywhere on screen (including empty states)
                            .draggable(
                                state = pullDraggableState,
                                orientation = Orientation.Vertical,
                                onDragStopped = { velocity ->
                                    coroutineScope.launch {
                                        val availableVelocity = Velocity(0f, velocity)
                                        val preConsumed = pullNestedScrollDispatcher.dispatchPreFling(availableVelocity)
                                        // Notify PullToRefreshBox that finger was released to trigger refresh or snap back
                                        pullNestedScrollDispatcher.dispatchPostFling(
                                            consumed = preConsumed,
                                            available = availableVelocity - preConsumed
                                        )
                                    }
                                }
                            )
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            modifier = Modifier.fillMaxSize(),
                            transitionSpec = {
                                val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                                    durationMillis = 320,
                                    easing = FastOutSlowInEasing
                                )
                                val fadeInSpec = tween<Float>(
                                    durationMillis = 220,
                                    easing = LinearOutSlowInEasing
                                )
                                val fadeOutSpec = tween<Float>(
                                    durationMillis = 180,
                                    easing = FastOutLinearInEasing
                                )
                                if (isForwardNavigation) {
                                    (slideInHorizontally(
                                        animationSpec = slideSpec,
                                        initialOffsetX = { fullWidth -> fullWidth }
                                    ) + fadeIn(fadeInSpec)) togetherWith
                                            (slideOutHorizontally(
                                                animationSpec = slideSpec,
                                                targetOffsetX = { fullWidth -> -fullWidth / 5 }
                                            ) + fadeOut(fadeOutSpec))
                                } else {
                                    (slideInHorizontally(
                                        animationSpec = slideSpec,
                                        initialOffsetX = { fullWidth -> -fullWidth / 5 }
                                    ) + fadeIn(fadeInSpec)) togetherWith
                                            (slideOutHorizontally(
                                                animationSpec = slideSpec,
                                                targetOffsetX = { fullWidth -> fullWidth }
                                            ) + fadeOut(fadeOutSpec))
                                }.using(
                                    androidx.compose.animation.SizeTransform(clip = false)
                                )
                            },
                            label = "screen_transition"
                        ) { screen ->
                            // Recreates only the active screen subtree on refresh so its LaunchedEffects re-run
                            key(refreshKey) {
                                when (screen) {
                                    "global_search" -> {
                                    GlobalSearchScreen(
                                        userEntity = userEntity,
                                        permissionViewModel = permissionViewModel,
                                        onClose = { goBack() },
                                        onProfileClick = {
                                            if (screenStack.lastOrNull() == "global_search") {
                                                screenStack.removeAt(screenStack.lastIndex)
                                            }
                                            navigateTo("profile-settings")
                                        },
                                        onPageSelected = { routeKey ->
                                            if (screenStack.lastOrNull() == "global_search") {
                                                screenStack.removeAt(screenStack.lastIndex)
                                            }
                                            safeNavigate(routeKey)
                                        }
                                    )
                                }

                                    "notifications" -> {
                                        NotificationsScreen(
                                            viewModel = topbarEventViewModel,
                                            onNotificationNavigate = { notification ->
                                                val entity = notification.entityType?.lowercase().orEmpty()
                                                val isLowStockNotification =
                                                    entity in setOf("lowstock", "low_stock", "low-stock", "low stock", "stockalert", "stock_alert") ||
                                                            notification.title.contains("low stock", ignoreCase = true) ||
                                                            notification.message.contains("reorder level", ignoreCase = true)

                                                // Route user to the corresponding module screen based on entityType or low-stock alert content
                                                when {
                                                    isLowStockNotification -> safeNavigate("inventory_low_stock_alerts")
                                                    entity == "bin" -> safeNavigate("inventory_bin_overview")
                                                    entity == "order" || entity == "salesorder" -> safeNavigate("sales_sales_orders")
                                                    entity == "invoice" -> safeNavigate("finance_sales_invoices")
                                                    entity == "purchasebill" || entity == "bill" -> safeNavigate("finance_bills_list")
                                                    entity == "leaverequest" -> safeNavigate("hr_leave_approval")
                                                    else -> goBack()
                                                }
                                            },
                                            onBack = { goBack() }
                                        )
                                    }

                                    "business_agenda" -> {
                                        BusinessAgendaScreen(
                                            viewModel = topbarEventViewModel,
                                            onAgendaItemClick = { item ->
                                                // Route user based on backend path from getBusinessAgendaService
                                                when {
                                                    item.path.contains("all-employees") -> safeNavigate("hr_all_employees")
                                                    item.path.contains("leave-approval") -> safeNavigate("hr_leave_approval")
                                                    item.path.contains("purchase-bills") -> safeNavigate("finance_bills_list")
                                                }
                                            },
                                            onBack = { goBack() }
                                        )
                                    }

                                    "sales_product_scanner" -> {
                                        // Retrieve worker barcode (memberId) and operator name from logged-in user
                                        val workerBarcode = userEntity?.memberId.orEmpty()
                                        val operatorName = listOfNotNull(userEntity?.firstName, userEntity?.lastName)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" ")
                                            .ifBlank { "Operator" }

                                        WorkOrderScanScreen(
                                            measurementsViewModel = measurementsViewModel,
                                            workerBarcode = workerBarcode,
                                            operatorName = operatorName,
                                            onClose = { goBack() },
                                            onBundleDetailsClick = { navigateTo("sales_bundle_details") }
                                        )
                                    }

                                    "sales_bundle_details" -> {
                                        // Render Bundle Details screen with shared MeasurementsViewModel
                                        BundleDetailsScreen(
                                            measurementsViewModel = measurementsViewModel,
                                            onBack = { goBack() },
                                            onClose = { goBack() }
                                        )
                                    }

                                    else -> {
                                        // ── 2. MODULARIZED SCREEN ROUTER ──
                                        HomeScreenRouter(
                                        screen = screen,
                                        viewModels = HomeScreenViewModels(
                                            hrViewModel = hrViewModel,
                                            servicesViewModel = servicesViewModel,
                                            customerViewModel = customerViewModel,
                                            settingsViewModel = settingsViewModel,
                                            salesViewModel = salesViewModel,
                                            branchViewModel = branchViewModel,
                                            authViewModel = authViewModel,
                                            inventoryViewModel = inventoryViewModel,
                                            permissionViewModel = permissionViewModel
                                        ),
                                        navigation = HomeScreenNavigation(
                                            navController = navController,
                                            widthSizeClass = widthSizeClass,
                                            token = token,
                                            onNavigate = { navigateTo(it) },
                                            onSafeNavigate = { safeNavigate(it) },
                                            onAccessRestricted = { permissionLabel ->
                                                // Show AccessRestrictedDialog directly without navigating or hitting APIs
                                                restrictedFeatureName = permissionLabel
                                                showAccessRestrictedDialog = true
                                            },
                                            onSafeNavigateWithAction = { route, action -> safeNavigate(route, action) },
                                            onPaywallRequired = { config ->
                                                paywallModuleConfig = config
                                                navigateTo("module_upgrade_paywall")
                                            },
                                            onGoBack = { goBack() },
                                            onPopToScreen = { popBackTo(it) },
                                            onOpenDrawer = { isDrawerOpen = true },
                                            onOpenModulesPanel = {
                                                modulesPanelInitialExpanded = it
                                                showModulesPanel = true
                                            },
                                            onShowComingSoon = { DynamicIslandManager.showSuccess(it) },
                                            onSalesSettingsModeChange = { isSalesSettingsMode = it }
                                        ),
                                        salesState = SalesStateHolder(
                                            selectedCustomer = selectedCustomer,
                                            onCustomerSelected = { selectedCustomer = it },
                                            selectedOrderId = selectedOrderId,
                                            onOrderIdSelected = { selectedOrderId = it },
                                            editOrderId = editOrderId,
                                            onEditOrderIdChange = { editOrderId = it },
                                            selectedManagementOrderId = selectedManagementOrderId,
                                            onManagementOrderIdSelected = {
                                                selectedManagementOrderId = it
                                            },
                                            selectedOpportunityId = selectedOpportunityId,
                                            onOpportunityIdSelected = {
                                                selectedOpportunityId = it
                                            },
                                            selectedMeasurementItem = selectedMeasurementItem,
                                            onMeasurementItemSelected = {
                                                selectedMeasurementItem = it
                                            },
                                            selectedBatchMeasurement = selectedBatchMeasurement,
                                            onBatchMeasurementSelected = {
                                                selectedBatchMeasurement = it
                                            },
                                            selectedBatchSection = selectedBatchSection,
                                            onBatchSectionSelected = {
                                                selectedBatchSection = it
                                            },
                                            selectedRosterStudent = selectedRosterStudent,
                                            onRosterStudentSelected = {
                                                selectedRosterStudent = it
                                            },
                                            editingPricingId = editingPricingId,
                                            onEditingPricingIdChange = { editingPricingId = it },
                                            quotationScreenMode = quotationScreenMode,
                                            onQuotationScreenModeChange = {
                                                quotationScreenMode = it
                                            },
                                            pendingOrderReviewData = pendingOrderReviewData,
                                            onPendingOrderReviewDataChange = {
                                                pendingOrderReviewData = it
                                            },
                                            onOrderFlowOriginChange = { orderFlowOrigin = it },
                                            onOrderSavedSuccessfully = { savedOrderId ->
                                                screenStack.removeAll {
                                                    it in setOf(
                                                        "sales_lead",
                                                        "create_lead",
                                                        "view_lead",
                                                        "edit_lead",
                                                        "create_order",
                                                        "create_order_review",
                                                        "sales_sales_orders"
                                                    )
                                                }
                                                if (savedOrderId != null) {
                                                    selectedOrderId = savedOrderId
                                                    navigateTo("order_overview")
                                                } else {
                                                    navigateTo("sales_sales_orders")
                                                }
                                            }
                                        ),
                                        financeState = FinanceStateHolder(
                                            selectedLedgerAccountId = selectedLedgerAccountId,
                                            selectedLedgerAccountName = selectedLedgerAccountName,
                                            onLedgerAccountSelected = { id, name ->
                                                selectedLedgerAccountId = id
                                                selectedLedgerAccountName = name
                                            },
                                            selectedSupplier = selectedSupplier,
                                            onFinanceSupplierSelected = { selectedSupplier = it },
                                            selectedSupplierId = selectedSupplierId,
                                            onSupplierSelected = { selectedSupplierId = it },
                                            selectedPaymentModeId = selectedPaymentModeId,
                                            onPaymentModeSelected = { selectedPaymentModeId = it },
                                            selectedInvoiceId = selectedInvoiceId,
                                            onInvoiceSelected = { selectedInvoiceId = it },
                                            selectedReceiptId = selectedReceiptId,
                                            onReceiptSelected = { selectedReceiptId = it },
                                            selectedPurchaseInvoice = selectedPurchaseInvoice,
                                            onPurchaseInvoiceSelected = {
                                                selectedPurchaseInvoice = it
                                            },
                                            selectedPurchaseReturnId = selectedPurchaseReturnId,
                                            onPurchaseReturnIdSelected = {
                                                selectedPurchaseReturnId = it
                                            },
                                            selectedBankAccountId = selectedBankAccountId,
                                            onBankAccountIdSelected = {
                                                selectedBankAccountId = it
                                            },
                                            selectedCashShiftId = selectedCashShiftId,
                                            onCashShiftSelected = { selectedCashShiftId = it },
                                            selectedStatementId = selectedStatementId,
                                            onStatementIdSelected = { selectedStatementId = it },
                                            selectedCreditNoteId = selectedCreditNoteId,
                                            onCreditNoteSelected = { selectedCreditNoteId = it },
                                            invoiceForPayment = invoiceForPayment,
                                            onInvoiceForPaymentChange = { invoiceForPayment = it },
                                            isOrderFromFinance = isOrderFromFinance,
                                            onOrderFromFinanceChange = { isOrderFromFinance = it },
                                            isPurchaseFromFinance = isPurchaseFromFinance,
                                            onPurchaseFromFinanceChange = { isPurchaseFromFinance = it },
                                            prefillOrderForInvoice = prefillOrderForInvoice,
                                            onPrefillOrderForInvoiceChange = {
                                                prefillOrderForInvoice = it
                                            }
                                        ),
                                        inventoryState = InventoryStateHolder(
                                            selectedInventoryItemId = selectedInventoryItemId,
                                            onInventoryItemIdSelected = {
                                                selectedInventoryItemId = it
                                            },
                                            selectedLowStockItem = selectedLowStockItem,
                                            onLowStockItemSelected = { selectedLowStockItem = it },
                                            selectedItemGroupId = selectedItemGroupId,
                                            onItemGroupIdSelected = { selectedItemGroupId = it },
                                            selectedBulkItemId = selectedBulkItemId,
                                            onBulkItemIdSelected = { selectedBulkItemId = it },
                                            selectedRequisitionIdForDetail = selectedRequisitionIdForDetail,
                                            onRequisitionIdForDetailSelected = {
                                                selectedRequisitionIdForDetail = it
                                            },
                                            selectedPurchaseOrderForDetail = selectedPurchaseOrderForDetail,
                                            onPurchaseOrderForDetailSelected = {
                                                selectedPurchaseOrderForDetail = it
                                            },
                                            selectedReceivePoId = selectedReceivePoId,
                                            onReceivePoIdSelected = { selectedReceivePoId = it },
                                            selectedBarcodeIdForDetail = selectedBarcodeIdForDetail,
                                            onBarcodeIdForDetailSelected = {
                                                selectedBarcodeIdForDetail = it
                                            },
                                            selectedCategoryIdForEdit = selectedCategoryIdForEdit,
                                            onCategoryIdForEditSelected = {
                                                selectedCategoryIdForEdit = it
                                            },
                                            selectedPicklistId = selectedPicklistId,
                                            onPicklistIdSelected = { selectedPicklistId = it },
                                            selectedPackageIdForDetail = selectedPackageIdForDetail,
                                            onPackageIdForDetailSelected = {
                                                selectedPackageIdForDetail = it
                                            },
                                            selectedPackageIdForEdit = selectedPackageIdForEdit,
                                            onPackageIdForEditSelected = {
                                                selectedPackageIdForEdit = it
                                            },
                                            selectedPriceListId = selectedPriceListId,
                                            onPriceListIdSelected = { selectedPriceListId = it },
                                            selectedApprovalId = selectedApprovalId,
                                            onApprovalIdSelected = { selectedApprovalId = it }
                                        ),
                                        hrState = HrStateHolder(
                                            employeeScreenMode = employeeScreenMode,
                                            onEmployeeScreenModeChange = {
                                                employeeScreenMode = it
                                            },
                                            selectedEmployeeId = selectedEmployeeId,
                                            selectedLeavePolicyIdForEdit = selectedLeavePolicyIdForEdit,
                                            onLeavePolicyIdForEditSelected = {
                                                selectedLeavePolicyIdForEdit = it
                                            },
                                            selectedLeavePolicyIdForView = selectedLeavePolicyIdForView,
                                            onLeavePolicyIdForViewSelected = {
                                                selectedLeavePolicyIdForView = it
                                            },
                                            selectedPieceRateIdForEdit = selectedPieceRateIdForEdit,
                                            onPieceRateIdForEditSelected = {
                                                selectedPieceRateIdForEdit = it
                                            },
                                            selectedExitRequestId = selectedExitRequestId,
                                            onExitRequestIdSelected = {
                                                selectedExitRequestId = it
                                            },
                                            selectedProductionTeamId = selectedProductionTeamId,
                                            onProductionTeamIdSelected = {
                                                selectedProductionTeamId = it
                                            },
                                            onEmployeeIdSelected = { selectedEmployeeId = it },
                                            selectedAttendanceId = selectedAttendanceId,
                                            onAttendanceIdSelected = { selectedAttendanceId = it },
                                            selectedShiftId = selectedShiftId,
                                            onShiftIdSelected = { selectedShiftId = it },
                                            selectedDocumentId = selectedDocumentId,
                                            onDocumentIdSelected = { selectedDocumentId = it },
                                            selectedDocumentCategoryId = selectedDocumentCategoryId,
                                            onDocumentCategoryIdSelected = {
                                                selectedDocumentCategoryId = it
                                            },
                                            selectedSalaryComponentId = selectedSalaryComponentId,
                                            onSalaryComponentIdSelected = {
                                                selectedSalaryComponentId = it
                                            },
                                            selectedSalaryTemplateId = selectedSalaryTemplateId,
                                            onSalaryTemplateIdSelected = {
                                                selectedSalaryTemplateId = it
                                            },
                                            selectedTrainingProgramId = selectedTrainingProgramId,
                                            onTrainingProgramIdSelected = {
                                                selectedTrainingProgramId = it
                                            },
                                            selectedTrainingAssignmentId = selectedTrainingAssignmentId,
                                            onTrainingAssignmentIdSelected = {
                                                selectedTrainingAssignmentId = it
                                            },
                                            selectedExpenseClaimId = selectedExpenseClaimId,
                                            onExpenseClaimIdSelected = {
                                                selectedExpenseClaimId = it
                                            },
                                            selectedExpenseTypeId = selectedExpenseTypeId,
                                            onExpenseTypeIdSelected = {
                                                selectedExpenseTypeId = it
                                            },
                                            selectedClaimForPayment = selectedClaimForPayment,
                                            onClaimForPaymentSelected = {
                                                selectedClaimForPayment = it
                                            },
                                            selectedLeaveTypeIdForEdit = selectedLeaveTypeIdForEdit,
                                            onLeaveTypeIdForEditSelected = {
                                                selectedLeaveTypeIdForEdit = it
                                            },
                                            selectedLeaveTypeIdForView = selectedLeaveTypeIdForView,
                                            onLeaveTypeIdForViewSelected = {
                                                selectedLeaveTypeIdForView = it
                                            }
                                        ),
                                        logisticsState = LogisticsStateHolder(
                                            selectedShipmentId = selectedShipmentId,
                                            onShipmentIdSelected = { selectedShipmentId = it },
                                            selectedReturnId = selectedReturnId,
                                            onReturnIdSelected = { selectedReturnId = it },
                                            selectedLogisticsPackageId = selectedLogisticsPackageId,
                                            onLogisticsPackageIdSelected = {
                                                selectedLogisticsPackageId = it
                                            }
                                        ),
                                        securityState = SecurityStateHolder(
                                            selectedBackupId = selectedBackupId,
                                            onBackupIdSelected = { selectedBackupId = it },
                                            selectedRecoveryId = selectedRecoveryId,
                                            onRecoveryIdSelected = { selectedRecoveryId = it },
                                            selectedIntegrationId = selectedIntegrationId,
                                            onIntegrationIdSelected = {
                                                selectedIntegrationId = it
                                            },
                                            selectedApiLogId = selectedApiLogId,
                                            onApiLogIdSelected = { selectedApiLogId = it },
                                            selectedAuditLogId = selectedAuditLogId,
                                            onAuditLogIdSelected = { selectedAuditLogId = it },
                                            selectedRoleIdForEdit = selectedRoleIdForEdit,
                                            onRoleIdForEditSelected = {
                                                selectedRoleIdForEdit = it
                                            },
                                            selectedApprovalRuleIdForEdit = selectedApprovalRuleIdForEdit,
                                            onApprovalRuleIdForEditSelected = {
                                                selectedApprovalRuleIdForEdit = it
                                            },
                                            selectedSupportTicketId = selectedSupportTicketId,
                                            onSupportTicketIdSelected = {
                                                selectedSupportTicketId = it
                                            }
                                        ),
                                        servicesState = ServicesStateHolder(
                                            selectedFeedbackId = selectedFeedbackId,
                                            onFeedbackIdSelected = { selectedFeedbackId = it },
                                            selectedComplaintId = selectedComplaintId,
                                            onComplaintIdSelected = { selectedComplaintId = it },
                                            selectedServiceTemplate = selectedServiceTemplate,
                                            onServiceTemplateSelected = {
                                                selectedServiceTemplate = it
                                            },
                                            selectedProductionStage = selectedProductionStage,
                                            onProductionStageSelected = {
                                                selectedProductionStage = it
                                            },
                                            selectedServiceRequestId = selectedServiceRequestId,
                                            onServiceRequestIdSelected = {
                                                selectedServiceRequestId = it
                                            },
                                            selectedAlterationId = selectedAlterationId,
                                            onAlterationIdSelected = { selectedAlterationId = it },
                                            selectedAssignmentJobCardId = selectedAssignmentJobCardId,
                                            onAssignmentJobCardIdSelected = {
                                                selectedAssignmentJobCardId = it
                                            }
                                        ),
                                        itState = ItStateHolder(
                                            selectedItDeviceId = selectedItDeviceId,
                                            onItDeviceIdSelected = { selectedItDeviceId = it },
                                            selectedPosTerminalId = selectedPosTerminalId,
                                            onPosTerminalIdSelected = {
                                                selectedPosTerminalId = it
                                            },
                                            selectedBackupSnapshotId = selectedBackupSnapshotId,
                                            onBackupSnapshotIdSelected = {
                                                selectedBackupSnapshotId = it
                                            },
                                            selectedAssetId = selectedAssetId,
                                            onAssetIdSelected = { selectedAssetId = it },
                                            selectedTicketId = selectedTicketId,
                                            onTicketIdSelected = { selectedTicketId = it }
                                        ),
                                        legalState = LegalStateHolder(
                                            selectedLegalContractId = selectedLegalContractId,
                                            onLegalContractIdSelected = {
                                                selectedLegalContractId = it
                                            },
                                            selectedLegalComplianceId = selectedLegalComplianceId,
                                            onLegalComplianceIdSelected = {
                                                selectedLegalComplianceId = it
                                            },
                                            selectedLegalDocumentId = selectedLegalDocumentId,
                                            onLegalDocumentIdSelected = {
                                                selectedLegalDocumentId = it
                                            },
                                            selectedLegalLicenseId = selectedLegalLicenseId,
                                            onLegalLicenseIdSelected = {
                                                selectedLegalLicenseId = it
                                            },
                                            selectedLegalCustomerId = selectedLegalCustomerId,
                                            onLegalCustomerIdSelected = {
                                                selectedLegalCustomerId = it
                                            },
                                            selectedLegalEmployeeId = selectedLegalEmployeeId,
                                            onLegalEmployeeIdSelected = {
                                                selectedLegalEmployeeId = it
                                            },
                                            selectedLegalVendorId = selectedLegalVendorId,
                                            onLegalVendorIdSelected = {
                                                selectedLegalVendorId = it
                                            },
                                            selectedLegalNoticeId = selectedLegalNoticeId,
                                            onLegalNoticeIdSelected = { selectedLegalNoticeId = it }
                                        ),
                                        marketingState = MarketingStateHolder(
                                            selectedCampaignCode = selectedCampaignCode,
                                            onCampaignCodeSelected = { selectedCampaignCode = it }
                                        ),
                                        hrReportViewModel = hrReportViewModel,
                                        commonState = CommonStateHolder(
                                            selectedRecentCustomerId = selectedRecentCustomerId,
                                            onRecentCustomerIdSelected = {
                                                selectedRecentCustomerId = it
                                            },
                                            paywallModuleConfig = paywallModuleConfig
                                        )
                                    )
                                }
                                } // Closes when (screen)
                            } // Closes key(refreshKey)
                        }
                    }
                }
            }
        }

        ModulesPanel(
            isOpen = showModulesPanel,
            onClose = { showModulesPanel = false },
            initialExpandedModule = modulesPanelInitialExpanded,
            myPermissions = myPermissions,
            getFeatureMapping = { route ->
                permissionViewModel.getRouteFeatureMapping(normalizeRoute(route))
            },
            onModuleCategoryClick = { menu, category, subItem ->
                val rawNavKey = when {
                    // Direct match for Audit & Legal Calendar click
                    menu == "Legal" && category.contains("calendar", ignoreCase = true) -> {
                        "legal_calendar"
                    }
                    menu == "Legal" && (category.contains("vendor", ignoreCase = true) || category.contains("supplier", ignoreCase = true)) -> {
                        "legal_vendor"
                    }
                    menu == "Legal" && (category.contains("employee", ignoreCase = true) || category.contains("labour", ignoreCase = true)) -> {
                        "legal_employee"
                    }
                    menu == "Finance" && category.contains("return", ignoreCase = true) -> {
                        "finance_purchase_returns"
                    }
                    menu == "Legal" && (category.contains("notice", ignoreCase = true) || category.contains("dispute", ignoreCase = true)) -> {
                        "legal_notice"
                    }
                    menu == "Finance" && (category == "Purchase" && subItem?.contains("credit", ignoreCase = true) == true || subItem?.contains("Supplier Credit", ignoreCase = true) == true) -> {
                        "finance_vendor_credits"
                    }
                    menu == "Marketing" && (category.equals("Advertising", ignoreCase = true) || subItem?.equals("Advertising", ignoreCase = true) == true) -> {
                        "marketing_advertising_overview"
                    }
                    menu == "Services" && (category.contains("workflow", ignoreCase = true) || category.contains("stage", ignoreCase = true) || subItem?.contains("stage", ignoreCase = true) == true) -> {
                        "services_production_stages"
                    }
                    menu == "Security" && (category.contains("mobile", ignoreCase = true) || subItem?.contains("mobile", ignoreCase = true) == true) -> {
                        "security_mobile_security"
                    }
                    menu == "Security" && (category.contains("help", ignoreCase = true) || subItem?.contains("help", ignoreCase = true) == true) -> {
                        "security_help_center"
                    }
                    subItem != null -> {
                        buildNavigationKey(menu, subItem, category)
                    }
                    else -> {
                        val menuItem = SidebarConfig.getFullMenuItems().find { it.label == menu }
                        val firstSubItem = menuItem?.subItems?.get(category)?.firstOrNull()
                        buildNavigationKey(menu, firstSubItem ?: category, category)
                    }
                }

                showModulesPanel = false
                safeNavigate(rawNavKey)
            }
        )

        QuickAccessPanel(
            isOpen = showQuickAccessPanel,
            onClose = { showQuickAccessPanel = false },
            myPermissions = myPermissions,
            onItemClick = { route ->
                when (route) {
                    "create_picklist", "inventory_create_picklist" -> {
                        selectedPicklistId = null
                        safeNavigate("inventory_create_picklist")
                    }
                    "create_order" -> {
                        pendingOrderReviewData = null
                        safeNavigate("create_order")
                    }
                    "create_customer" -> {
                        safeNavigate("create_customer")
                    }
                    "quick_add" -> { }
                    else -> {
                        safeNavigate(route)
                    }
                }
            },
            onBlurScrimChange = { radius, _ -> quickAccessBlur = radius }
        )
        // Free Trial popover overlay rendered above blurred Scaffold without Dialog's black window dim
        val activeTrial = trialInfo
        if (showTrialDialog && activeTrial != null && activeTrial.isTrial) {
            CompositionLocalProvider(LocalAppTokens provides tokens) {
                TrialStatusDialog(
                    trial = activeTrial,
                    onDismiss = { showTrialDialog = false },
                    onComparePlans = {
                        showTrialDialog = false
                        val targetPortal = portalName.ifBlank { "" }
                        val pricingUrl = "http://tailor.cuso.in/$targetPortal/home/settings/pricing"
                        val browserIntent = Intent(Intent.ACTION_VIEW, pricingUrl.toUri()).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(browserIntent)
                    }
                )
            }
        }

        if (showAccessRestrictedDialog) {
            AccessRestrictedDialog(
                requiredPermission = restrictedFeatureName,
                message = "You don't have permission to view this section. Please contact your organization administrator to request access.",
                onRequestAccess = {
                    showAccessRestrictedDialog = false
                    DynamicIslandManager.showSuccess("Access request sent to administrator")
                },
                onGoBack = {
                    showAccessRestrictedDialog = false
                },
                onDismiss = {
                    showAccessRestrictedDialog = false
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TopBar & BottomBar UI implementations remain below
// ─────────────────────────────────────────────────────────────

@SuppressLint("ContextCastToActivity")
@Composable
fun TopBar(
    isPanelMode: Boolean = false,
    hasNotification: Boolean = false,
    trialInfo: TrialUiState? = null,
    showQrScanner: Boolean = false,
    onLogoClick: () -> Unit = {}, // Callback to navigate back to HomeDashboardScreen
    onTrialClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {}, // Callback for Business Agenda page
    onQrScannerClick: () -> Unit = {}, // Callback for Product Scanner page
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val authViewModel: Authenticate = hiltViewModel(LocalContext.current as ComponentActivity)
    val userEntity by authViewModel.user.collectAsStateWithLifecycle()

    val user: User? = userEntity?.let {
        User(
            firstName = it.firstName,
            lastName = it.lastName,
            email = it.email,
            profilePicture = it.profilePicture.orEmpty(),
            organizationId = Organization(
                _id = it.organizationId,
                businessId = "",
                name = "",
                industry = "",
                orgType = "",
                organizationPicture = null,
                organizationPictureId = null,
                domains = emptyList(),
                email = "",
                mobile = "",
                orgSetupComplete = false,
                totalMembers = 0,
                activeMembers = 0,
                segments = emptyList(),
                branches = emptyList(),
                isTaxId = false,
                status = "",
                createdAt = "",
                updatedAt = "",
                slug = "",
                __v = 0,
                defaultBranch = "",
                ownerId = "",
                ownerMemberId = "",
                businessType = "",
                taxId = "",
                isInternalOrganization = false,
                subscription = Subscription(
                    memberLimit = 0,
                    featuresEnabled = emptyList()
                ),
                settings = Settings(
                    country = "",
                    state = "",
                    portalName = "",
                    termsAccepted = false,
                    marketingEmails = false,
                    workingDays = emptyList(),
                    timezone = "",
                    currency = "",
                    language = "",
                    address = "",
                    city = "",
                    pincode = ""
                )
            ),
            role = it.role
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = whiteBg,
        shadowElevation = 1.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = tokens.screenPadding, vertical = 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(tokens.buttonHeight * 1.25f)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onLogoClick() }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.cuso_tailor_logo),
                    contentDescription = "Logo",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(tokens.buttonHeight * 3f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Show Trial Pill when organization is in active free trial
                if (trialInfo != null && trialInfo.isTrial) {
                    TrialStatusBadge(
                        daysRemaining = trialInfo.daysRemaining,
                        onClick = onTrialClick
                    )
                    Spacer(modifier = Modifier.width(tokens.screenPadding * 0.65f))
                }

                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = mutedText, // Uses Color.kt theme token
                    modifier = Modifier
                        .size(tokens.iconSize * 1.3f)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onSearchClick() }
                )

                Spacer(modifier = Modifier.width(tokens.screenPadding * 0.9f))

                if (showQrScanner) {
                    // QR Scanner icon shown when organization segment includes B2B or Both
                    Icon(
                        painter = painterResource(R.drawable.ic_qr),
                        contentDescription = "Product Scanner",
                        tint = mutedText, // Uses Color.kt theme token
                        modifier = Modifier
                            .size(tokens.iconSize * 1.3f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onQrScannerClick() }
                    )
                } else {
                    // Calendar icon to open Business Agenda page
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Business Agenda",
                        tint = mutedText, // Uses Color.kt theme token
                        modifier = Modifier
                            .size(tokens.iconSize * 1.3f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onCalendarClick() }
                    )
                }

                Spacer(modifier = Modifier.width(tokens.screenPadding * 0.9f))

                Box {
                    Icon(
                        painter = painterResource(R.drawable.ic_notification),
                        contentDescription = "Notifications",
                        tint = mutedText, // Uses Color.kt theme token
                        modifier = Modifier
                            .size(tokens.iconSize * 1.3f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onNotificationClick() }
                    )
                    if (hasNotification) {
                        Box(
                            modifier = Modifier
                                .size(tokens.iconSize * 0.5f)
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-1).dp)
                                .clip(CircleShape)
                                .background(redText)
                                .border(1.5.dp, whiteBg, CircleShape) // Uses Color.kt theme token
                        )
                    }
                }

                Spacer(modifier = Modifier.width(tokens.screenPadding * 0.9f))

                val profilePicture = user?.profilePicture
                val avatarSize = if (isPanelMode) tokens.buttonHeight * 0.86f else tokens.buttonHeight * 0.95f

                if (!profilePicture.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(profilePicture)
                            .crossfade(true)
                            .memoryCachePolicy(CachePolicy.DISABLED)
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .build(),
                        contentDescription = "Profile picture",
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape)
                            .clickable { onProfileClick() },
                        contentScale = ContentScale.Crop
                    )
                } else {
                    val initials = buildString {
                        user?.firstName?.firstOrNull()?.let { append(it.uppercaseChar()) }
                        user?.lastName?.firstOrNull()?.let { append(it.uppercaseChar()) }
                    }
                    Box(
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape)
                            .background(Color(0xFF3B3BF9))
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = whiteBg,
                            fontWeight = FontWeight.Bold,
                            fontSize = tokens.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BottomBar(
    navController: NavController,
    isSettingsOpen: Boolean = false,
    currentScreen: String = "home",
    isDrawerOpen: Boolean = false,
    onDrawerToggle: () -> Unit = {},
    onDrawerClose: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onMenuItemClick: (String) -> Unit = {},
    onModulesClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    showHomePanel: Boolean = false,
    showSalesPanel: Boolean = false,
    isSalesSettingsMode: Boolean = false,
    myPermissions: com.cuso.tailor.model.permission.MyPermissionsData? = null,
    getFeatureMapping: (String) -> Pair<String, String>? = { null },
    onBlurScrimChange: (radius: Dp, scrim: Float) -> Unit = { _, _ -> }
) {
    val tokens = LocalAppTokens.current
    val authViewModel: Authenticate = hiltViewModel()
    val userEntity by authViewModel.user.collectAsStateWithLifecycle()

    val user: User? = userEntity?.let {
        User(
            firstName = it.firstName,
            lastName = it.lastName,
            email = it.email,
            profilePicture = it.profilePicture.orEmpty(),
            organizationId = Organization(
                _id = it.organizationId,
                businessId = "",
                name = "",
                industry = "",
                orgType = "",
                organizationPicture = null,
                organizationPictureId = null,
                domains = emptyList(),
                email = "",
                mobile = "",
                orgSetupComplete = false,
                totalMembers = 0,
                activeMembers = 0,
                segments = emptyList(),
                branches = emptyList(),
                isTaxId = false,
                status = "",
                createdAt = "",
                updatedAt = "",
                slug = "",
                __v = 0,
                defaultBranch = "",
                ownerId = "",
                ownerMemberId = "",
                businessType = "",
                taxId = "",
                isInternalOrganization = false,
                subscription = Subscription(
                    memberLimit = 0,
                    featuresEnabled = emptyList()
                ),
                settings = Settings(
                    country = "",
                    state = "",
                    portalName = "",
                    termsAccepted = false,
                    marketingEmails = false,
                    workingDays = emptyList(),
                    timezone = "",
                    currency = "",
                    language = "",
                    address = "",
                    city = "",
                    pincode = ""
                )
            ),
            role = it.role
        )
    }

    Box {
        if (isSettingsOpen || showSalesPanel) {
            SalesSideBar(
                isOpen = isDrawerOpen,
                onClose = onDrawerClose,
                onMenuItemClick = { route ->
                    onMenuItemClick(route)
                    onDrawerClose()
                },
                onLogout = onLogout,
                onBlurScrimChange = onBlurScrimChange,
                user = user,
                myPermissions = myPermissions,
                getFeatureMapping = getFeatureMapping,
                defaultSelectedMenu = if (currentScreen == "sales_settings" || currentScreen == "sales_garment_type") "Sales" else "Home"
            )
        } else {
            FullSideBar(
                isOpen = isDrawerOpen,
                onClose = onDrawerClose,
                onMenuItemClick = { route ->
                    onMenuItemClick(route)
                    onDrawerClose()
                },
                onLogout = onLogout,
                onBlurScrimChange = onBlurScrimChange,
                user = user,
                myPermissions = myPermissions,
                getFeatureMapping = getFeatureMapping,
                defaultSelectedMenu = "Home"
            )
        }

        val bottomBarShape = RoundedCornerShape(
            topStart = tokens.cardCornerRadius * 1.6f,
            topEnd = tokens.cardCornerRadius * 1.6f,
            bottomStart = 0.dp,
            bottomEnd = 0.dp
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Transparent)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = bottomBarShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.55f)
                    )
                    .clip(bottomBarShape),
                color = whiteBg,
                shape = bottomBarShape,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .height(tokens.buttonHeight * 1.7f)
                        .padding(horizontal = tokens.screenPadding * 1.25f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            icon = R.drawable.home,
                            label = "Home",
                            isSelected = currentScreen == "home",
                            selectedColor = Primary,
                            onClick = { onMenuItemClick("home") }
                        )

                        BottomNavItem(
                            icon = R.drawable.orders,
                            label = "Orders",
                            isSelected = currentScreen == "sales_sales_orders",
                            selectedColor = Primary,
                            onClick = { onMenuItemClick("sales_sales_orders") }
                        )
                    }

                    Spacer(modifier = Modifier.width(tokens.buttonHeight * 1.45f))

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            icon = R.drawable.reports,
                            label = "Reports",
                            isSelected = currentScreen == "reports_sales",
                            selectedColor = Primary,
                            onClick = { onMenuItemClick("reports_sales") }
                        )

                        BottomNavItem(
                            icon = R.drawable.ic_modules,
                            label = "Modules",
                            isSelected = currentScreen == "modules",
                            selectedColor = Primary,
                            onClick = { onModulesClick() }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-22).dp)
                    .size(tokens.buttonHeight * 1.45f)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Primary)
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create New",
                    tint = whiteBg,
                    modifier = Modifier.size(tokens.iconSize * 1.9f)
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: Int,
    label: String,
    isSelected: Boolean,
    selectedColor: Color = Primary,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current

    val animatedColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else Color(0xFF9CA3AF),
        animationSpec = tween(durationMillis = 300),
        label = "BottomNavItemColor"
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        label = "BottomNavItemScale"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
            .padding(
                horizontal = tokens.screenPadding * 0.5f,
                vertical = tokens.screenPadding * 0.25f
            )
            .scale(animatedScale),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = label,
            colorFilter = ColorFilter.tint(animatedColor),
            modifier = Modifier.size(tokens.iconSize * 1.45f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = animatedColor,
            fontSize = tokens.caption,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private data class DashboardStat(
    val label: String,
    val value: String,
    val icon: Int,
    val iconBg: Color,
    val iconTint: Color,
    val trendText: String,
    val trendUp: Boolean?,
    val isHighlighted: Boolean = false
)

private data class QuickModule(
    val label: String,
    val icon: Int
)

data class ActivityCardItem(
    val icon: Painter,
    val iconBg: Color,
    val iconTint: Color,
    val title: String,
    val timeAgo: String,
    val amount: String? = null
)

private data class RecentCustomer(
    val id: String = "",
    val name: String,
    val role: String,
    val initials: String,
    val avatarColor: Color
)

private val CustomerAvatarPalette = listOf(
    Color(0xFFF59E0B), Color(0xFF3B82F6), Color(0xFFEC4899), Color(0xFF10B981),
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreenContent(
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass,
    onNavigate: (String) -> Unit = {},
    onCustomerClick: (String) -> Unit = {}
) {
    val authViewModel: Authenticate = hiltViewModel()
    val userEntity by authViewModel.user.collectAsStateWithLifecycle()
    val adminName = userEntity?.firstName?.takeIf { it.isNotBlank() } ?: "Admin"

    // Directly calls the separated HomeDashboardScreen without any API dependency
    HomeDashboardScreen(
        widthSizeClass = widthSizeClass,
        adminName = adminName,
        onNavigate = onNavigate
    )
}



fun buildFilterSections(
    previous: List<FilterSection>,
    statuses: List<SalesStatusEntity>,
    garments: List<CategoryItem>,
    staff: List<StaffDto>,
    dynamicSources: List<String>
): List<FilterSection> {
    fun preserveSelection(title: String, options: List<FilterOption>): List<FilterOption> {
        val prevSelectedIds = previous.find { it.title == title }
            ?.options?.filter { it.isSelected }?.map { it.id }?.toSet() ?: emptySet()
        return options.map { it.copy(isSelected = it.id in prevSelectedIds) }
    }

    return listOf(
        FilterSection(
            title = "Date Range", icon = Icons.Filled.CalendarMonth,
            type = FilterSectionType.CHIP_GRID, isMultiSelect = false,
            options = preserveSelection("Date Range", listOf(
                FilterOption("today", "Today"),
                FilterOption("week", "This Week"),
                FilterOption("month", "This Month"),
                FilterOption("custom", "Custom")
            ))
        ),
        FilterSection(
            title = "Status", icon = Icons.Filled.Sell,
            type = FilterSectionType.CHECKBOX_LIST, isMultiSelect = true,
            options = preserveSelection(
                "Status",
                statuses.map { FilterOption(id = it.id, label = it.name) }
            )
        ),
        FilterSection(
            title = "Source", icon = Icons.Filled.Campaign,
            type = FilterSectionType.CHIP_ROW, isMultiSelect = true,
            options = preserveSelection(
                "Source",
                dynamicSources.map { FilterOption(id = it, label = it) }
            )
        ),
        FilterSection(
            title = "Garments", icon = Icons.Filled.Checkroom,
            type = FilterSectionType.CHIP_ROW_MORE, isMultiSelect = true,
            options = preserveSelection(
                "Garments",
                garments.map { FilterOption(id = it.id, label = it.categoryId.categoryName) }
            )
        ),
        FilterSection(
            title = "Amount Range", icon = Icons.Filled.CurrencyRupee,
            type = FilterSectionType.AMOUNT_RANGE,
            minAmount = previous.find { it.title == "Amount Range" }?.minAmount ?: "",
            maxAmount = previous.find { it.title == "Amount Range" }?.maxAmount ?: "",
            options = emptyList()
        ),
        FilterSection(
            title = "Sales Person", icon = Icons.Filled.People,
            type = FilterSectionType.CHECKBOX_LIST, isMultiSelect = true,
            options = preserveSelection(
                "Sales Person",
                staff.map { FilterOption(id = it.id, label = "${it.firstName} ${it.lastName}") }
            )
        ),
        FilterSection(
            title = "Location", icon = Icons.Filled.LocationOn,
            type = FilterSectionType.DROPDOWN,
            options = emptyList()
        ),
        FilterSection(
            title = "Priority", icon = Icons.Filled.Flag,
            type = FilterSectionType.PRIORITY_DOTS, isMultiSelect = false,
            options = preserveSelection("Priority", listOf(
                FilterOption("high", "High"),
                FilterOption("medium", "Medium"),
                FilterOption("low", "Low")
            ))
        )
    )
}

fun formatIndianNumber(number: Number): String {
    val value = number.toLong()
    if (value <= 0) return "0"
    val s = value.toString()
    if (s.length <= 3) return s
    val last3 = s.takeLast(3)
    val rest = s.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "$grouped,$last3"
}

// Delegate directly without forcing "INR" fallback
fun currencySymbol(code: String? = null): String = com.cuso.tailor.utils.CurrencyHelper.getSymbol(code)
fun normalizeRoute(rawKey: String): String {
    return when (rawKey) {
        "sales_dashboard", "sales_sales_dashboard" -> "sales_dashboard"
        "sales_lead_management" -> "sales_lead"
        "sales_customer" -> "sales_customers"
        "sales_measurements" -> "sales_measurements"
        "sales_batch_measurements", "sales_batch_measurement" -> "sales_batch_measurements"
        "sales_batch_measurement_details" -> "sales_batch_measurement_details"
        "sales_batch_measurement_overview" -> "sales_batch_measurement_overview"
        "sales_batch_measurement_detail" -> "sales_batch_measurement_detail"
        "sales_sales_&_orders", "sales_sales_and_orders" -> "sales_sales_orders"
        "sales_order_management" -> "sales_orders"
        "sales_pricing_overview" -> "sales_pricing_overview"
        "sales_quotation" -> "sales_pricing_quotation"
        "sales_opportunity_pipeline" -> "sales_opportunity_pipeline"
        "sales_opportunities" -> "sales_opportunities"
        "sales_opportunity" -> "sales_opportunities"
        "sales_product_scanner", "product_scanner" -> "sales_product_scanner"

        "finance_bank_statements", "finance_bank_statement" -> "finance_bank_statements"
        "finance_import_bank_statement" -> "finance_import_bank_statement"
        "finance_sales_invoices" -> "finance_sales_invoices"
        "finance_purchase_returns", "finance_purchase_return" -> "finance_purchase_returns"
        "finance_sales_orders" -> "finance_sales_orders"
        "finance_receipts" -> "finance_receipts"
        "finance_receipt_detail" -> "finance_receipt_detail"
        "finance_create_payment_receipt" -> "finance_create_payment_receipt"
        "finance_credits", "finance_credit" -> "finance_credits"
        "finance_vendor_credits", "finance_vendor_credit", "finance_purchase_credit",
        "supplier_credit", "suppliercredit", "supplier_credits", "vendor_credit", "vendor_credits" -> "finance_vendor_credits"
        "finance_create_credit" -> "finance_create_credit"
        "finance_credit_detail" -> "finance_credit_detail"
        "finance_customers" -> "finance_customers"
        "finance_payments_received" -> "finance_payments_received"
        "finance_suppliers" -> "finance_suppliers"
        "inventory_suppliers" -> "inventory_suppliers"
        "finance_expenses" -> "finance_expenses"
        "finance_chart_of_accounts" -> "finance_chart_of_accounts"
        "finance_journal_entries" -> "finance_journal_screen"
        "finance_trial_balance" -> "finance_trial_balance"

        "marketing_dashboard", "marketing_marketing_dashboard" -> "marketing_dashboard"
        "marketing_campaigns_overview", "marketing_campaigns", "marketing_overview" -> "marketing_campaigns_overview"
        "marketing_advertising_overview", "marketing_advertising", "advertising" -> "marketing_advertising_overview"

        // Inventory item and transfer mappings
        "inventory_dashboard" -> "inventory_dashboard"
        "inventory_all_items" -> "inventory_items"
        "inventory_item_groups" -> "inventory_item_groups"
        "inventory_transfer_order", "inventory_items_transfer_stock" -> "inventory_transfer_stock"

        // Vendor invoice creation flow
        "inventory_billing", "inventory_bills" -> "inventory_billing"

        // Procurement Returns mapping
        "inventory_procurement_returns",
        "inventory_procurement_return",
        "inventory_return",
        "inventory_returns" -> "inventory_returns"

        // Procurement bill list mappings routed to AllBillListScreen
        "inventory_all_bills",
        "inventory_procurement_bill_list",
        "inventory_procurement_bills_list",
        "inventory_bills_list",
        "inventory_bill_list" -> "inventory_all_bills"

        // Procurement mappings
        // Inventory sub-category mappings
        "inventory_picklist" -> "inventory_picklist"
        "inventory_packages" -> "inventory_packages"
        "inventory_create_package" -> "inventory_create_package"
        "inventory_package_detail" -> "inventory_package_detail"
        "inventory_create_picklist" -> "inventory_create_picklist"
        "inventory_procurement_suppliers" -> "inventory_suppliers"
        "inventory_payments_made", "inventory_payables_payments" -> "inventory_payments_made"
        "inventory_procurement_purchase_request" -> "inventory_requisitions"
        "inventory_procurement_purchase_order", "inventory_procurement_orders" -> "inventory_purchase_orders"
        "inventory_procurement_purchase_receive" -> "inventory_purchase_receive"
        "inventory_barcode_list", "inventory_procurement_barcode_list", "inventory_procurement_barcode", "inventory_all_barcodes" -> "inventory_barcode"        "inventory_location_management", "inventory_procurement_location_management" -> "inventory_stock_location"

        // Alerts & safety stock
        "inventory_low_stock_alert",
        "inventory_low_stock_alerts",
        "inventory_alerts_&_reorder" -> "inventory_low_stock_alerts"
        "inventory_safety_stock" -> "inventory_safety_stock"
        "inventory_auto_reorder_settings" -> "inventory_auto_reorder_settings"

        // Payables mappings
        "inventory_payables_invoices", "inventory_invoices" -> "inventory_payable_invoices"
        "inventory_payables_credits", "inventory_procurement_credits" -> "inventory_credits"

        // Pricing mapping
        "inventory_pricing_list", "inventory_pricing", "pricing" -> "inventory_pricing_list"
        "inventory_new_pricing", "inventory_create_price_list" -> "inventory_new_pricing"

        // Multi-Channel mapping
        "inventory_multichannel_category_listing" -> "inventory_category_listing"
        "inventory_multichannel_basic_info", "inventory_basic_info" -> "inventory_multichannel_basic_info"
        "inventory_multichannel_allocation_list", "inventory_allocation_list" -> "inventory_multichannel_allocation_list"
        // Map Multi-Channel Category Listing to inventory_category_listing
        "inventory_multichannel_category_listing", "inventory_category_listing" -> "inventory_category_listing"
        "inventory_create_category" -> "inventory_create_category"


        // Logistics Mapping
        "logistics_dashboard", "logistics_logistics_dashboard" -> "logistics_dashboard"
        "logistics_orders", "logistics_order_list" -> "logistics_orders"
        "logistics_delivery", "logistics_delivery_management" -> "logistics_delivery"
        "logistics_dispatched" -> "logistics_dispatched"
        "logistics_tracking_events" -> "logistics_tracking_events"
        "logistics_order_tracking" -> "logistics_order_tracking"
        "logistics_shipment", "logistics_shipments", "shipment", "shipments" -> "logistics_shipments"
        "create_shipment" -> "create_shipment"
        "logistics_courier_management", "courier_management" -> "logistics_courier_management"
        "courier_overview" -> "courier_overview"
        "logistics_courier_partner_list", "courier_partner_list", "courier_partner", "courier_partners" -> "logistics_courier_partner_list"
        "courier_partner_overview" -> "courier_partner_overview"
        "create_return", "logistics_create_return" -> "create_return"
        "logistics_cod_orders_dashboard", "cod_orders_dashboard", "logistics_cod_dashboard", "logistics_cod_screen" -> "logistics_cod_screen"


        "services_customer_complaints" -> "services_customer_complaints"
        "services_customer_feedback" -> "services_customer_feedback"
        "services_service_status" -> "services_service_status"
        "services_delay_rework" -> "services_delay_rework"
        "services_service_delivery" -> "services_service_delivery"
        "services_alteration_management" -> "services_alteration_management"
        "services_service_request" -> "services_service_request"
        // Map Production Orders to Service Orders screen
        "services_production_orders",
        "services_service_orders",
        "services_service_order" -> "services_service_order"
        "services_production_works",
        "services_production_work" -> "services_production_works"
        "service_order_overview" -> "service_order_overview"

        // Map Workflow / Production Stages variations
        "services_workflow_stages",
        "services_workflowstages",
        "workflow_stages",
        "workflowstages",
        "production_stages",
        "productionstages",
        "services_production_stages",
        "services_production_stage" -> "services_production_stages"
        "hr_dashboard", "hr_team_dashboard" -> "hr_dashboard"
        "hr_employees",
        "hr_employee_management" -> "hr_all_employees"
        "hr_production_team",
        "hr_production_teams" -> "hr_production_team"
        "hr_payroll_salary_structure",
        "hr_salary_templates",
        "hr_payroll_salary_templates" -> "hr_payroll_salary_templates"
        "hr_monthly_attendance" -> "hr_monthly_attendance"
        "hr_daily_attendance" -> "hr_daily_attendance"
        "hr_attendance_manual_entry" -> "hr_attendance_manual_entry"
        "hr_attendance_shift_management" -> "hr_attendance_shift_management"
        "hr_create_shift" -> "hr_create_shift"
        "hr_attendance_management",
        "hr_attendance_biometric_management" -> "hr_attendance"
        "hr_salary_components",
        "hr_training_management" -> "hr_training_management"
        "hr_payroll_salary_components" -> "hr_payroll_salary_components"
        "hr_training_program",
        "hr_training_management" -> "hr_training_management"
        "hr_create_feed" -> "hr_create_feed"
        "hr_assign_management",
        "hr_assigning_management",
        "hr_training_assignment_list" -> "hr_training_assignment_list"
        "hr_expense_claim_detail" -> "hr_expense_claim_detail"

        "legal_dashboard" -> "legal_dashboard"
        "legal_calendar", "audit_and_legal_calendar", "audit_&_legal_calendar", "legal_audit_calendar" -> "legal_calendar"
        "legal_compliance_management", "legal_compliance" -> "legal_compliance"
        "legal_licenses", "legal_license", "legal_license_and_registerations", "legal_license_and_registrations" -> "legal_licenses"
        "legal_customer", "legal_customer_legal", "customer_legal" -> "legal_customer"

        // Handle all possible variations generated from "Employee & Labour Legal"
        "legal_employee", "legal_employees", "employee_&_labour_legal",
        "employee_labour_legal", "employee_and_labour_legal",
        "legal_employee_and_labour", "legal_employee_labour",
        "legal_employee_&_labour_legal", "legal_employee___labour_legal",
        "legal_employee_and_labour_legal", "legal_employee_labour_legal",
        "employee_&_labour", "legal_employee_&_labour" -> "legal_employee"

        "hr_leave_dashboard" -> "hr_leave_dashboard"
        "hr_leave_balance", "hr_leave_balances" -> "hr_leave_balance"
        "hr_document_categories" -> "hr_document_categories"
        "hr_employee_document_upload" -> "hr_employee_document_upload"
        "hr_new_document_upload" -> "hr_new_document_upload"
        "hr_expense_claims", "hr_expense_management", "hr_expense_approvals" -> "hr_expense_claims"
        "hr_expense_new_claim" -> "hr_expense_new_claim"
        "hr_expense_type" -> "hr_expense_type"
        "hr_edit_expense_claim" -> "hr_edit_expense_claim"
        "hr_submit_expense_claim" -> "hr_submit_expense_claim"
        "hr_expense_claim_detail_readonly" -> "hr_expense_claim_detail_readonly"
        "hr_expense_finance_reimbursement" -> "hr_expense_finance_reimbursement"
        "hr_expense_process_payment" -> "hr_expense_process_payment"

        "it_dashboard", "it_it_dashboard" -> "it_dashboard"
        "it_device_management", "device_management" -> "it_device_management"
        "it_pos_billing_technology", "it_pos_billing", "pos_billing_technology" -> "it_pos_billing"
        "it_integrations", "integrations" -> "it_integrations"
        "it_backup_recovery", "backup_recovery", "it_backups", "backups" -> "it_backup_recovery"
        "it_backup_recovery_detail", "backup_detail" -> "it_backup_recovery_detail"
        "it_asset_management", "it_assets", "asset_management" -> "it_asset_management"
        "it_service_desk", "service_desk", "it_support_triage" -> "it_service_desk"

        "security_dashboard", "security_security_dashboard" -> "security_dashboard"
        "security_users", "security_user_management" -> "security_users"
        "security_roles", "security_roles_management" -> "security_roles"
        "security_data_backup" -> "security_data_backup"
        "security_recovery" -> "security_recovery"
        "security_api_integration", "security_api_security" -> "security_api_integration"
        "security_api_logs" -> "security_api_logs"
        "security_mobile_device", "security_mobile_access", "security_mobile_security" -> "security_mobile_security"
        "security_help_center" -> "security_help_center"
        "security_support_ticket" -> "security_support_ticket"
        "security_audit_logs" -> "security_audit_logs"

        "reports_sales" -> "reports_sales"
        "reports_marketing" -> "reports_marketing"
        "reports_inventory", "reports_reports_inventory" -> "reports_inventory"
        "reports_finance", "reports_reports_finance" -> "reports_finance"
        "reports_fin_gstr1", "fin_gstr1", "fin_gstr1_sales" -> "reports_fin_gstr1"
        "reports_fin_gstr3b", "fin_gstr3b", "fin_gstr3b_summary" -> "reports_fin_gstr3b"
        "reports_fin_input_gst", "fin_input_gst" -> "reports_fin_input_gst"
        "reports_fin_output_gst", "fin_output_gst" -> "reports_fin_output_gst"
        "reports_fin_gst_breakup", "fin_gst_breakup" -> "reports_fin_gst_breakup"
        "reports_fin_gst_summary", "fin_gst_tax_summary" -> "reports_fin_gst_summary"
        "reports_logistics" -> "reports_logistics"
        "reports_services" -> "reports_services"
        "reports_human_resource", "reports_hr" -> "reports_human_resource"
        "reports_it" -> "reports_it"
        "reports_security" -> "reports_security"
        "reports_legal" -> "reports_legal"

        else -> rawKey
    }
}

fun menuForScreen(screen: String): String = when {
    // Keep Home module highlighted for top-bar pages
    screen == "home" ||
            screen == "settings" ||
            screen == "profile-settings" ||
            screen == "notifications" ||
            screen == "business_agenda" ||
            screen == "settings_overview" ||
            screen == "module_settings" ||
            screen.startsWith("home_") -> "Home"
    screen.startsWith("sales_") || screen in setOf(
        "create_lead", "view_lead", "edit_lead",
        "create_order", "order_overview", "create_order_review",
        "view_customer", "edit_customer",
        "create_quotation", "view_quotation","create_garment_pricing", "garment_pricing_list",
        "order_management_overview",
        "measurements_available_view",
        "measurement_management_view",
        "measurement_fields_config",
        "create_opportunity",
        "opportunity_detail",
        "convert_lead_to_opportunity",
        "sales_batch_measurements",
        "sales_batch_measurement_details",
        "sales_batch_measurement_overview",
        "sales_batch_measurement_detail"
    ) -> "Sales"
    screen.startsWith("services_") || screen in setOf(
        "service_status_detail",
        "service_order_overview",
        "review_services",
        "feedback_detail",
        "complaint_detail",
        "create_alteration",
        "create_request"
    ) -> "Services"
    screen.startsWith("marketing_") -> "Marketing"
    screen.startsWith("legal_") -> "Legal"
    screen.startsWith("finance_") -> "Finance"
    screen.startsWith("inventory_") -> "Inventory"
    screen.startsWith("hr_") -> "HR"
    screen.startsWith("security_") || screen == "security_dashboard" -> "Security"
    screen.startsWith("it_") || screen == "it_dashboard" -> "IT"
    screen.startsWith("logistics_") || screen in setOf("tracking_overview", "delivery_detail", "return_detail", "create_return", "create_shipment", "courier_overview", "courier_partner_overview") -> "Logistics"
    screen.startsWith("reports_") -> "Reports"

    else -> "Home"
}

fun formatLeadDate(raw: String?): String {
    if (raw.isNullOrBlank()) return "—"
    return try {
        val datePart = raw.take(10)
        val parts = datePart.split("-")
        if (parts.size == 3) {
            val year = parts[0]
            val month = parts[1]
            val day = parts[2]
            "$day-$month-$year"
        } else {
            raw
        }
    } catch (_: Exception) {
        raw
    }
}

fun String.toIsoDate(): String {
    if (this.isBlank()) return ""
    return try {
        val parts = this.trim().split("-")
        if (parts.size == 3) {
            val day = parts[0]
            val month = parts[1]
            val year = parts[2]
            "$year-$month-${day}T00:00:00.000Z"
        } else {
            ""
        }
    } catch (_: Exception) {
        ""
    }
}

// UI state model mapped directly from subscription.trial in GET /api/plans/limits
data class TrialUiState(
    val isTrial: Boolean = false,
    val daysRemaining: Int = 0,
    val headerText: String = "",
    val progressText: String = "",
    val progressPercentage: Float = 0f,
    val trialEndsFormatted: String = "",
    val status: String = ""
)

@Composable
fun TrialStatusBadge(
    daysRemaining: Int,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current

    // Use red warning palette when 1 to 3 days remain, otherwise purple palette
    val isTrialExpiring = daysRemaining in 1..3
    val bgColor = if (isTrialExpiring) redBg else purpleBg
    val contentColor = if (isTrialExpiring) redText else purpleText
    val borderColor = if (isTrialExpiring) redText.copy(alpha = 0.25f) else purpleText.copy(alpha = 0.25f)

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onClick() }
            .padding(
                horizontal = tokens.extraPadding,
                vertical = tokens.extraPadding * 0.45f
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.4f)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = "Trial remaining",
            tint = contentColor,
            modifier = Modifier.size(tokens.iconSize * 0.75f)
        )
        Text(
            text = "${daysRemaining}d",
            color = contentColor,
            fontSize = tokens.caption,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Open trial details",
            tint = contentColor.copy(alpha = 0.75f),
            modifier = Modifier.size(tokens.iconSize * 0.8f)
        )
    }
}

@Composable
fun TrialStatusDialog(
    trial: TrialUiState,
    onDismiss: () -> Unit,
    onComparePlans: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val progressFraction = (trial.progressPercentage / 100f).coerceIn(0f, 1f)
    val statusText = trial.status.ifBlank { "Active" }
        .lowercase()
        .replaceFirstChar { it.uppercase() }

    // Intercept hardware back press while popover is visible
    BackHandler(onBack = onDismiss)

    // Light frosted scrim over the blurred Scaffold (no heavy black Dialog dim)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(60f)
            .background(headerGrey.copy(alpha = 0.22f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onDismiss() }
            .statusBarsPadding()
            .padding(
                top = tokens.buttonHeight * 1.15f,
                start = tokens.screenPadding,
                end = tokens.screenPadding
            ),
        contentAlignment = Alignment.TopCenter
    ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { /* Prevent clicks inside card from dismissing */ },
                horizontalAlignment = Alignment.End
            ) {
                // Upward triangle pointer aligned under the trial badge
                Canvas(
                    modifier = Modifier
                        .padding(end = tokens.imageDp * 1.15f)
                        .size(width = tokens.extraPadding * 1.4f, height = tokens.extraPadding * 0.8f)
                ) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path = path, color = whiteBg)
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    shadowElevation = tokens.extraPadding
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.cardPadding)
                    ) {
                        // Top Row: FREE TRIAL label, Active pill badge with dot, and Close button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                            ) {
                                Text(
                                    text = "FREE TRIAL",
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    letterSpacing = tokens.caption * 0.06f
                                )

                                // Status pill with leading dot
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(primary_light)
                                        .padding(
                                            horizontal = tokens.extraPadding * 0.8f,
                                            vertical = tokens.extraPadding * 0.25f
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.4f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(tokens.extraPadding * 0.5f)
                                            .clip(CircleShape)
                                            .background(Primary)
                                    )
                                    Text(
                                        text = statusText,
                                        fontSize = tokens.label,
                                        fontWeight = FontWeight.Medium,
                                        color = Primary,
                                        maxLines = 1
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(tokens.iconSize * 1.3f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = mutedText,
                                    modifier = Modifier.size(tokens.iconSize)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(tokens.extraPadding * 0.8f))

                        // Main Row: Days remaining headline on left, Trial ends date on right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (trial.daysRemaining == 1) {
                                    "1 day remaining"
                                } else {
                                    "${trial.daysRemaining} days remaining"
                                },
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )

                            if (trial.trialEndsFormatted.isNotBlank()) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = TextSecondary, fontWeight = FontWeight.Normal)) {
                                            append("Trial ends ")
                                        }
                                        withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
                                            append(trial.trialEndsFormatted)
                                        }
                                    },
                                    fontSize = tokens.caption,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(tokens.extraPadding))

                        // Trial progress bar
                        DataCardProgressBar(
                            progress = progressFraction,
                            progressColor = Primary,
                            trackColor = primary_light,
                            height = tokens.extraPadding * 0.45f
                        )

                        Spacer(modifier = Modifier.height(tokens.screenPadding))

                        // Primary CTA Button: View Plans ->
                        Button(
                            onClick = onComparePlans,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tokens.buttonHeight),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = whiteBg
                            )
                        ) {
                            Text(
                                text = "View Plans",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.6f))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(tokens.iconSize * 0.9f)
                            )
                        }
                    }
                }
            }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun parseIsoToEpochMillis(isoString: String?): Long? {
    if (isoString.isNullOrBlank()) return null
    return try {
        java.time.Instant.parse(isoString.trim()).toEpochMilli()
    } catch (_: Exception) {
        try {
            java.time.OffsetDateTime.parse(isoString.trim()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }
}
