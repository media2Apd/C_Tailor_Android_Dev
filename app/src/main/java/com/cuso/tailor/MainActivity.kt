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

import android.app.Activity
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.core.view.doOnPreDraw
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cuso.tailor.ui.theme.AppThemeManager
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
import com.cuso.tailor.utils.LocalCurrencySymbol
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import androidx.core.net.toUri
import com.cuso.tailor.repository.AccountSetupRedirectManager
//import com.cuso.tailor.view.composable.DeveloperModeBlockScreen
//import com.cuso.tailor.view.composable.ForceUpdateBlockScreen
import com.cuso.tailor.view.composable.SetNewPasswordScreen
import com.cuso.tailor.view.composable.TwoFactorSetupScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import androidx.core.content.edit
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: dagger.Lazy<SessionManager>

    // Inject AppDatabase lazily so Room is not opened synchronously on the Main Thread
    @Inject
    lateinit var appDatabase: dagger.Lazy<AppDatabase>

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
        val tOnCreateStart = SystemClock.elapsedRealtime()
        Log.d("SPLASH_TIMER", "1. onCreate start (process->Activity ms: ${tOnCreateStart - android.os.Process.getStartElapsedRealtime()})")
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Load saved Light/Dark theme before the first frame renders
        AppThemeManager.init(this)
        Log.d("SPLASH_TIMER", "2. after super.onCreate: +${SystemClock.elapsedRealtime() - tOnCreateStart}ms")
        window.decorView.doOnPreDraw {
            Log.d("SPLASH_TIMER", "4. first frame preDraw: +${SystemClock.elapsedRealtime() - tOnCreateStart}ms")
        }

        // Read cached login flag synchronously (< 2ms) so subsequent launches exit splash immediately
        val fastPrefs = getSharedPreferences("cuso_fast_launch", MODE_PRIVATE)
        if (fastPrefs.getBoolean("has_cached", false)) {
            isLoggedInState = fastPrefs.getBoolean("is_logged_in", false)
        }

        // Keep the OS splash screen visible only until local login state is resolved
        var loggedKeepDone = false
        splashScreen.setKeepOnScreenCondition {
            val keep = !isDeveloperModeOn && !isForceUpdateBlocked && isLoggedInState == null
            if (!keep && !loggedKeepDone) {
                loggedKeepDone = true
                Log.d("SPLASH_TIMER", "3. splash keepCondition=false: +${SystemClock.elapsedRealtime() - tOnCreateStart}ms")
            }
            keep
        }

        // Cap splash wait at 1400ms max, then reconcile actual session state in the background
        lifecycleScope.launch {
            val timedResult = withContext(Dispatchers.IO) {
                withTimeoutOrNull(100L.milliseconds) {
                    try {
                        sessionManager.get().isLoggedIn()
                    } catch (_: Exception) {
                        false
                    }
                }
            }
            if (timedResult != null) {
                fastPrefs.edit {
                    putBoolean("has_cached", true)
                        .putBoolean("is_logged_in", timedResult)
                }
                isLoggedInState = timedResult
            } else {
                // Release splash immediately using cached value, then finish real check in background
                isLoggedInState = fastPrefs.getBoolean("is_logged_in", false)
                val actualLoggedIn = withContext(Dispatchers.IO) {
                    try {
                        sessionManager.get().isLoggedIn()
                    } catch (_: Exception) {
                        false
                    }
                }
                fastPrefs.edit {
                    putBoolean("has_cached", true)
                        .putBoolean("is_logged_in", actualLoggedIn)
                }
                isLoggedInState = actualLoggedIn
            }
        }

//        // Block screenshots, screen recording, recent-apps thumbnail
//        window.setFlags(
//            WindowManager.LayoutParams.FLAG_SECURE,
//            WindowManager.LayoutParams.FLAG_SECURE
//        )

        enableEdgeToEdge()

        // Check developer mode before rendering UI
        isDeveloperModeOn = checkDeveloperMode()

        setContent {
            val isDarkTheme = AppThemeManager.isDarkTheme
            LaunchedEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            // Initialize Room observers and defer Play Core update check off startup frames
            LaunchedEffect(Unit) {
                val settingsDao = withContext(Dispatchers.IO) {
                    appDatabase.get().settingsDao()
                }
                CurrencyHelper.startObserving(settingsDao, lifecycleScope)
                kotlinx.coroutines.delay(1000L.milliseconds)
                appUpdateManager = AppUpdateManagerFactory.create(this@MainActivity)
                if (!isDeveloperModeOn) {
                    checkForForceUpdate()
                }
            }
//            if (isDeveloperModeOn) {
//                // Developer mode has first priority
//                CusoTailorTheme {
//                    DeveloperModeBlockScreen()
//                }
//            } else if (isForceUpdateBlocked) {
//                // New update available: show only the update block screen
//                CusoTailorTheme {
//                    ForceUpdateBlockScreen(
//                        onUpdateClick = {
//                            checkForForceUpdate(fallbackToPlayStore = true)
//                        }
//                    )
//                }
//            } else {
//
//            }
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

@Composable
fun AppNav(
    activity: Activity,
    startLoggedIn: Boolean,
    widthSizeClass: WindowWidthSizeClass
) {
    val navController = rememberNavController()
    val startDestination = if (startLoggedIn) "home" else "login?message={message}"
    var sessionExpiredMessage by remember { mutableStateOf<String?>(null) }

    // Sync route if background session check resolves differently from cached state
    LaunchedEffect(startLoggedIn) {
        val currentRoute = navController.currentDestination?.route.orEmpty()
        if (startLoggedIn && currentRoute.startsWith("login")) {
            navController.navigate("home") {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!startLoggedIn && currentRoute == "home") {
            navController.navigate("login?message=") {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(Unit) {
        AuthEventManager.sessionExpiredEvent.collect { message ->
            activity.getSharedPreferences("cuso_fast_launch", Context.MODE_PRIVATE)
                .edit {
                    clear()
                }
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