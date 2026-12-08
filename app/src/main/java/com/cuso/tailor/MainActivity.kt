@file:Suppress(
    "UNUSED_VALUE",
    "SpellCheckingInspection",
    "GrazieInspection",
    "AssignedValueIsNeverRead",
    "unused_variable",
    "unused_parameter",
    "UnusedMaterial3ScaffoldPaddingParameter",
    "deprecation"
)

package com.cuso.tailor

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.adaptive_screen.getAdaptiveTokens
import com.cuso.tailor.repository.SessionManager
import com.cuso.tailor.ui.theme.CusoTailorTheme
import com.cuso.tailor.ui.theme.NoRippleProvider
import com.cuso.tailor.utils.AppLoadingManager
import com.cuso.tailor.utils.AuthEventManager
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.utils.LocalIsAppBusy
import com.cuso.tailor.view.composable.DynamicIslandError
import com.cuso.tailor.view.composable.DynamicIslandSuccess
import com.cuso.tailor.view.composable.SESSION_EXPIRED_DEFAULT_MESSAGE
import com.cuso.tailor.view.composable.SessionExpiredDialog
import com.cuso.tailor.view.forgot_password.ForgotUserPassword
import com.cuso.tailor.view.forgot_password.ResetPassword
import com.cuso.tailor.view.forgot_password.VerifyForgotPassword
import com.cuso.tailor.view.home.HomeScreen
import com.cuso.tailor.view.home.OrderFlowNavigator
import com.cuso.tailor.view.home.branch.BranchSettingsScreen
import com.cuso.tailor.view.home.department.DepartmentSettingsScreen
import com.cuso.tailor.view.home.profile_settings.setup_pages.SettingsScreen
import com.cuso.tailor.view.home.sales.lead.LeadScreenContent
import com.cuso.tailor.view.home.sales.sales_order.SalesOrderScreen
import com.cuso.tailor.view.login.LoginOtpScreen
import com.cuso.tailor.view.login.LoginScreen
import com.cuso.tailor.view.organization.OrganizationNotFoundScreen
import com.cuso.tailor.view.organization.OrganizationProfile
import com.cuso.tailor.view.others.PrivacyPolicy
import com.cuso.tailor.view.others.TermsConditions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import android.provider.Settings
import androidx.lifecycle.lifecycleScope
import com.cuso.tailor.database.AppDatabase
import com.cuso.tailor.utils.CurrencyHelper
import com.cuso.tailor.view.composable.DeveloperModeBlockScreen
import com.cuso.tailor.utils.LocalCurrencySymbol
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import com.cuso.tailor.view.composable.ForceUpdateBlockScreen
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import androidx.core.net.toUri
import com.cuso.tailor.repository.AccountSetupRedirectManager
import com.cuso.tailor.view.composable.SetNewPasswordScreen
import com.cuso.tailor.view.composable.TwoFactorSetupScreen
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    // Inject AppDatabase to access SettingsDao for currency observation
    @Inject
    lateinit var appDatabase: AppDatabase

    // Holds the authentication state
    private var isLoggedInState by mutableStateOf<Boolean?>(null)

    // Developer mode state
    private var isDeveloperModeOn by mutableStateOf(false)

    private lateinit var appUpdateManager: AppUpdateManager

    // True while a new update is available
    private var isForceUpdateBlocked by mutableStateOf(false)

    // Receives the result of the Play update popup
    private val updateResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        // Keep the app blocked if the user cancels or the update fails
        isForceUpdateBlocked = result.resultCode != RESULT_OK
    }

    private fun checkForForceUpdate(
        fallbackToPlayStore: Boolean = false,
        showPopup: Boolean = true
    ) {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { appUpdateInfo ->
                val availability = appUpdateInfo.updateAvailability()
                val isUpdateAvailable = availability == UpdateAvailability.UPDATE_AVAILABLE
                val isImmediateAllowed =
                    appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

                // Block when an update exists, unblock when there is none
                if (isUpdateAvailable) {
                    isForceUpdateBlocked = true
                } else if (availability == UpdateAvailability.UPDATE_NOT_AVAILABLE) {
                    isForceUpdateBlocked = false
                }

                if (isUpdateAvailable && isImmediateAllowed && showPopup) {
                    startImmediateUpdate(appUpdateInfo)
                } else if (fallbackToPlayStore) {
                    openPlayStoreForUpdate()
                }
            }
            .addOnFailureListener {
                if (fallbackToPlayStore) {
                    openPlayStoreForUpdate()
                }
            }
    }

    // Continues an immediate update that was interrupted
    private fun resumeImmediateUpdateIfInProgress() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() ==
                UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                isForceUpdateBlocked = true
                startImmediateUpdate(appUpdateInfo)
            }
        }
    }

    private fun startImmediateUpdate(appUpdateInfo: AppUpdateInfo) {
        appUpdateManager.startUpdateFlowForResult(
            appUpdateInfo,
            updateResultLauncher,
            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
        )
    }

    private fun openPlayStoreForUpdate() {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri())
            )
        } catch (e: Exception) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    "https://play.google.com/store/apps/details?id=$packageName".toUri()
                )
            )
        }
    }

    private fun checkDeveloperMode(): Boolean =
        Settings.Global.getInt(
            contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0
        ) != 0

    override fun onResume() {
        super.onResume()
        isDeveloperModeOn = checkDeveloperMode()
        if (!isDeveloperModeOn && ::appUpdateManager.isInitialized) {
            resumeImmediateUpdateIfInProgress()
            // Refresh the block state without reopening the popup
            checkForForceUpdate(showPopup = false)
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // 1. Android 13+ (API 33+) Notification Runtime Permission Popup
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }

        // 2. Fetch FCM Token and Log it to Logcat
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
            } else {
            }
        }

        // Keep the default OS splash screen visible until login state is resolved to avoid a white flash
        splashScreen.setKeepOnScreenCondition {
            !isDeveloperModeOn && !isForceUpdateBlocked && isLoggedInState == null
        }

        // Resolve authentication state immediately on background thread
        lifecycleScope.launch {
            isLoggedInState = withContext(Dispatchers.IO) {
                sessionManager.isLoggedIn()
            }
        }

        // Block screenshots, screen recording, recent-apps thumbnail
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        enableEdgeToEdge()

        // Check developer mode before rendering UI
        isDeveloperModeOn = checkDeveloperMode()

        setContent {
            // Initialize observers and update check after first composition
            LaunchedEffect(Unit) {
                CurrencyHelper.startObserving(appDatabase.settingsDao(), lifecycleScope)
                appUpdateManager = AppUpdateManagerFactory.create(this@MainActivity)
                if (!isDeveloperModeOn) {
                    checkForForceUpdate()
                }
            }
            if (isDeveloperModeOn) {
                // Developer mode has first priority
                CusoTailorTheme {
                    DeveloperModeBlockScreen()
                }
            } else if (isForceUpdateBlocked) {
                // New update available: show only the update block screen
                CusoTailorTheme {
                    ForceUpdateBlockScreen(
                        onUpdateClick = {
                            checkForForceUpdate(fallbackToPlayStore = true)
                        }
                    )
                }
            } else {
                // Render UI once authentication check is complete (OS splash covers null state)
                isLoggedInState?.let { isLoggedIn ->
                    val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
                    val tokens = getAdaptiveTokens(windowSizeClass.widthSizeClass)
                    val isAppBusy by AppLoadingManager.busyState.collectAsState()

                    var globalSuccessMessage by remember { mutableStateOf<String?>(null) }
                    var globalErrorMessage by remember { mutableStateOf<String?>(null) }

                    LaunchedEffect(Unit) {
                        DynamicIslandManager.successMessage.collect { message ->
                            globalErrorMessage = null
                            globalSuccessMessage = message
                        }
                    }

                    LaunchedEffect(Unit) {
                        DynamicIslandManager.errorMessage.collect { message ->
                            globalSuccessMessage = null
                            globalErrorMessage = message
                        }
                    }
                    val activeCurrencySymbol by CurrencyHelper.symbolFlow.collectAsState()

                    CompositionLocalProvider(
                        LocalAppTokens provides tokens,
                        LocalIsAppBusy provides isAppBusy,
                        LocalCurrencySymbol provides activeCurrencySymbol
                    ) {
                        CusoTailorTheme {
                            NoRippleProvider {
                                val focusManager = LocalFocusManager.current
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) {
                                            detectTapGestures(onTap = {
                                                focusManager.clearFocus()
                                            })
                                        }
                                ) {

                                    Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                                        AppNav(
                                            activity = this@MainActivity,
                                            startLoggedIn = isLoggedIn,
                                            widthSizeClass = windowSizeClass.widthSizeClass
                                        )
                                    }

                                    // Global Overlay Window: floats above any Dialog or Screen without dimming background
                                    if (globalSuccessMessage != null || globalErrorMessage != null) {
                                        Dialog(
                                            onDismissRequest = {
                                                globalSuccessMessage = null
                                                globalErrorMessage = null
                                            },
                                            properties = DialogProperties(
                                                usePlatformDefaultWidth = false,
                                                dismissOnBackPress = false,
                                                dismissOnClickOutside = false,
                                                decorFitsSystemWindows = false
                                            )
                                        ) {
                                            // Allow touches and focus to pass through to underlying screens and dialogs
                                            val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
                                            SideEffect {
                                                dialogWindow?.let { window ->
                                                    window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                                                    window.setDimAmount(0f)
                                                    window.addFlags(
                                                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                                                                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                                                                WindowManager.LayoutParams.FLAG_SECURE
                                                    )
                                                }
                                            }
                                            Box(modifier = Modifier.fillMaxSize()) {
                                                DynamicIslandSuccess(
                                                    message = globalSuccessMessage,
                                                    onDismiss = { globalSuccessMessage = null }
                                                )

                                                DynamicIslandError(
                                                    message = globalErrorMessage,
                                                    onDismiss = { globalErrorMessage = null }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppNav(
    activity: Activity,
    startLoggedIn: Boolean,
    widthSizeClass: WindowWidthSizeClass
) {
    val navController = rememberNavController()
    val startDestination = if (startLoggedIn) "home" else "login?message={message}"
    var sessionExpiredMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        AuthEventManager.sessionExpiredEvent.collect { message ->
            sessionExpiredMessage = message.ifBlank { SESSION_EXPIRED_DEFAULT_MESSAGE }
        }
    }

    // Redirect immediately to 2FA setup or password change without flashing WorkspaceLockedScreen
    LaunchedEffect(Unit) {
        AccountSetupRedirectManager.redirectEvent.collect { code ->
            when (code) {
                "TWO_FA_SETUP_REQUIRED" -> {
                    if (navController.currentDestination?.route?.startsWith("two-factor-setup") != true) {
                        navController.navigate("two-factor-setup?fromSettings=false") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                "PASSWORD_CHANGE_REQUIRED" -> {
                    if (navController.currentDestination?.route?.startsWith("set-new-password") != true) {
                        navController.navigate("set-new-password?challengeToken=") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    if (sessionExpiredMessage != null) {
        SessionExpiredDialog(
            message = sessionExpiredMessage ?: SESSION_EXPIRED_DEFAULT_MESSAGE,
            onLoginAgain = {
                sessionExpiredMessage = null
                navController.navigate("login?message=") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        )
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize()
    ) {
        composable("login?message={message}",
            arguments = listOf(navArgument("message") {
                type = NavType.StringType; defaultValue = ""
            })
        ) { backStackEntry ->
            val message = backStackEntry.arguments?.getString("message") ?: ""
            LoginScreen(
                activity = activity,
                navController = navController,
                onloginSuccess = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                resetSuccessMessage = message
            )
        }

        composable("login-with-email/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            LoginScreen(
                activity = activity,
                navController = navController,
                onloginSuccess = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                prefilledEmail = email
            )
        }

        composable("login-otp/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            LoginOtpScreen(
                navController = navController,
                activity = activity,
                submittedEmail = email
            )
        }

        composable(
            "new-pass/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            ForgotUserPassword(
                activity = activity,
                navController = navController,
                prefilledEmail = email
            )
        }

        composable("verify-forgot-pass/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            VerifyForgotPassword(
                navController = navController,
                activity = activity,
                submittedEmail = email
            )
        }

        composable("reset-pass/{resetToken}",
            arguments = listOf(navArgument("resetToken") { type = NavType.StringType })
        ) { backStackEntry ->
            val resetToken = backStackEntry.arguments?.getString("resetToken") ?: ""
            ResetPassword(resetToken = resetToken, navController = navController)
        }

        composable(
            route = "set-new-password?challengeToken={challengeToken}",
            arguments = listOf(navArgument("challengeToken") {
                type = NavType.StringType
                defaultValue = ""
            })
        ) { backStackEntry ->
            val challengeToken = backStackEntry.arguments?.getString("challengeToken").orEmpty()
            SetNewPasswordScreen(
                challengeToken = challengeToken,
                onNavigateToTwoFactorSetup = {
                    navController.navigate("two-factor-setup") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateHome = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackToLogin = {
                    navController.navigate("login?message=") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = "two-factor-setup?fromSettings={fromSettings}",
            arguments = listOf(navArgument("fromSettings") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { backStackEntry ->
            val fromSettings = backStackEntry.arguments?.getBoolean("fromSettings") ?: false
            TwoFactorSetupScreen(
                onFinishSetup = {
                    if (fromSettings) {
                        navController.popBackStack()
                    } else {
                        navController.navigate("home") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onBackToLogin = {
                    if (fromSettings) {
                        navController.popBackStack()
                    } else {
                        navController.navigate("login?message=") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(navController, widthSizeClass)
        }

        composable("create-order") {
            val permissionViewModel: com.cuso.tailor.viewmodel.PermissionViewModel =
                androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
            com.cuso.tailor.view.home.paywall.FeatureGuard(
                module = "sales",
                feature = "orders",
                action = com.cuso.tailor.view.home.paywall.PermissionAction.CREATE,
                permissionViewModel = permissionViewModel,
                onGoBack = { navController.popBackStack() }
            ) {
                OrderFlowNavigator(
                    onFinish = { savedOrderId ->
                        if (savedOrderId != null) {
                            navController.getBackStackEntry("home")
                                .savedStateHandle["pendingOrderId"] = savedOrderId
                        }
                        navController.popBackStack()
                    }
                )
            }
        }

        composable("sales_sales_orders") {
            val permissionViewModel: com.cuso.tailor.viewmodel.PermissionViewModel =
                androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
            com.cuso.tailor.view.home.paywall.FeatureGuard(
                module = "sales",
                feature = "orders",
                action = com.cuso.tailor.view.home.paywall.PermissionAction.VIEW,
                permissionViewModel = permissionViewModel,
                onGoBack = { navController.popBackStack() }
            ) {
                SalesOrderScreen(
                    navController = navController,
                    onMenuClick = { navController.navigate("home") },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable("sales_lead") {
            val permissionViewModel: com.cuso.tailor.viewmodel.PermissionViewModel =
                androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
            com.cuso.tailor.view.home.paywall.FeatureGuard(
                module = "sales",
                feature = "leadManagement",
                action = com.cuso.tailor.view.home.paywall.PermissionAction.VIEW,
                permissionViewModel = permissionViewModel,
                onGoBack = { navController.popBackStack() }
            ) {
                LeadScreenContent()
            }
        }

        composable("home_organization_profile") {
            OrganizationProfile(
                onSetupComplete = { navController.popBackStack() },
            )
        }

        composable("home_branch_management") {
            BranchSettingsScreen(
                navController = navController,
                onBack = {
                    navController.navigate("profile-settings") {
                        popUpTo("profile-settings") { inclusive = true }
                    }
                }
            )
        }

        composable("home_department_teams") {
            DepartmentSettingsScreen(
                navController = navController,
                onBack = {
                    navController.navigate("profile-settings") {
                        popUpTo("profile-settings") { inclusive = true }
                    }
                }
            )
        }

        composable("home_designation") {
            SettingsScreen(navController = navController)
        }

        composable("org") {
            OrganizationProfile(
                onSetupComplete = {
                    navController.navigate("home") {
                        popUpTo("org") { inclusive = true }
                    }
                }
            )
        }

        composable("org-not-found") {
            OrganizationNotFoundScreen(navController)
        }

        composable("terms") { TermsConditions(navController) }
        composable("privacy") { PrivacyPolicy(navController) }
    }
}