@file:Suppress(
    "UNUSED_VALUE",
    "SpellCheckingInspection",
    "GrazieInspection",
    "AssignedValueIsNeverRead",
    "unused_variable",
    "unused_parameter",
    "deprecation"
)
package com.cuso.tailor.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuso.tailor.database.dao.OrganizationDao
import com.cuso.tailor.database.dao.PermissionDao
import com.cuso.tailor.database.dao.SettingsDao
import com.cuso.tailor.database.dao.TokensDao
import com.cuso.tailor.database.entities.OrganizationEntity
import com.cuso.tailor.database.entities.PlanModuleEntity
import com.cuso.tailor.database.entities.SettingsEntity
import com.cuso.tailor.database.entities.TokensEntity
import com.cuso.tailor.database.entities.UserEntity
import com.cuso.tailor.database.entities.UserPermissionEntity
import com.cuso.tailor.model.login_forgotPassword_resetPassword.LoginData
import com.cuso.tailor.model.login_forgotPassword_resetPassword.Organization
import com.cuso.tailor.model.login_forgotPassword_resetPassword.OrganizationDetails
import com.cuso.tailor.model.login_forgotPassword_resetPassword.RegisterVerifyOtpResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.ChangeTemporaryPasswordRequest
import com.cuso.tailor.model.login_forgotPassword_resetPassword.ChangeTemporaryPasswordResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.RefreshTokenRequest
import com.cuso.tailor.model.login_forgotPassword_resetPassword.RefreshTokenResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorStatusData
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorStatusResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.VerifyTwoFARequest
import com.cuso.tailor.model.login_forgotPassword_resetPassword.VerifyTwoFAResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.organizationSetUpRequest
import com.cuso.tailor.model.login_forgotPassword_resetPassword.otpSendResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.otpVerifyResponse
import com.cuso.tailor.model.permission.ModulePermissionsData
import com.cuso.tailor.model.permission.ModulePermissionsResponse
import com.cuso.tailor.model.permission.MyPermissionsData
import com.cuso.tailor.model.permission.MyPermissionsResponse
import com.cuso.tailor.model.sales.toOrganization
import com.cuso.tailor.repository.ApiRepository
import com.cuso.tailor.repository.AuthRepository
import com.cuso.tailor.repository.LoginRepository
import com.cuso.tailor.utils.launchBusy
import com.cuso.tailor.utils.toformatCurrency
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import javax.inject.Inject

// Authentication Endpoints
private const val REFRESH_TOKEN_URL = "/api/auth/refresh-token"
private const val VERIFY_2FA_URL = "/api/auth/login/verify-2fa"
private const val CHANGE_TEMP_PASSWORD_URL = "/api/account-setup/change-password"
private const val PERMISSIONS_ME_URL = "/api/permissions/me"
private const val PLAN_MODULES_URL = "/api/common/plan-setups/customer/my-plan-modules"
private const val TWO_FA_STATUS_URL = "/api/two-factor/status"
private const val FCM_REGISTER_URL = "/api/notifications/fcm/register"
private const val FCM_UNREGISTER_URL = "/api/notifications/fcm/unregister"

private data class FcmActionResponse(
    val success: Boolean = false,
    val message: String? = null
)

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val message: String) : UiState()
    data class Error(val message: String) : UiState()
    data class TwoFactorRequired(
        val challengeToken: String,
        val method: String,
        val message: String
    ) : UiState()
    data class MustChangePassword(
        val challengeToken: String?,
        val message: String
    ) : UiState()
    data class TwoFactorSetupRequired(
        val message: String = "",
        val status: TwoFactorStatusData? = null
    ) : UiState()
    data class WorkspaceLocked(val message: String) : UiState()
    data class LoginSuccess(
        val firstName: String,
        val lastName: String,
        val orgToken: String?,
        val organization: Organization?
    ) : UiState()
    object RegisterSuccess : UiState()
    data class EmailVerified(val message: String) : UiState()
    object EmailNotFound : UiState()
    data class GoogleLoginExisting(
        val firstName: String,
        val lastName: String,
        val message: String
    ) : UiState()
    data class GoogleLoginNew(
        val email: String,
        val firstName: String,
        val lastName: String,
        val googleId: String,
        val message: String
    ) : UiState()

    data class ForgotPasswordVerified(
        val resetToken: String,
        val message: String
    ) : UiState()
}

@HiltViewModel
class Authenticate @Inject constructor(
    private val repository: AuthRepository,
    private val apiRepo: ApiRepository,
    private val loginRepository: LoginRepository,
    private val organizationDao: OrganizationDao,
    private val settingsDao: SettingsDao,
    private val tokensDao: TokensDao,
    private val permissionDao: PermissionDao,
    private val gson: com.google.gson.Gson
) : ViewModel() {

    // Login Data State
    private val _loginData = MutableStateFlow<LoginData?>(null)

    // In-memory holder for pending setup session data until password change and 2FA setup finish
    private var pendingSetupLoginData: LoginData? = null

    // Background scope that survives LoginScreen disposal after immediate navigation to Home
    private val postLoginSyncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // User State
    val user: StateFlow<UserEntity?> = loginRepository.getUserFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Organization State
    private val _organization = MutableStateFlow<OrganizationEntity?>(null)
    val organization: StateFlow<OrganizationEntity?> = _organization.asStateFlow()

    // Settings State
    private val _settings = MutableStateFlow<SettingsEntity?>(null)
    val settings: StateFlow<SettingsEntity?> = _settings.asStateFlow()

    // Currency Symbol State (Observed directly from Room DB)
    val currencySymbol: StateFlow<String> = settingsDao.getSettingsFlow()
        .map { entity ->
            entity?.currency.toformatCurrency()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    // Tokens State
    private val _tokens = MutableStateFlow<TokensEntity?>(null)
    val tokens: StateFlow<TokensEntity?> = _tokens.asStateFlow()

    // Account State
    private val _accountState = MutableStateFlow<UiState>(UiState.Idle)
    val accountState: StateFlow<UiState> = _accountState

    // Loading State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // OTP States
    private val _otpSendResult = MutableLiveData<Result<otpSendResponse>>()

    private val _otpVerifyResult = MutableLiveData<Result<otpVerifyResponse>>()
    val otpVerifyResult: LiveData<Result<otpVerifyResponse>> = _otpVerifyResult

    // Register OTP State
    private val _registerOtpVerifyResult = MutableLiveData<Result<RegisterVerifyOtpResponse>?>()
    val registerOtpVerifyResult: LiveData<Result<RegisterVerifyOtpResponse>?> = _registerOtpVerifyResult

    // Forgot Password State
    private val _forgotPasswordState = MutableStateFlow<UiState>(UiState.Idle)
    val forgotPasswordState: StateFlow<UiState> = _forgotPasswordState

    private val _resetPasswordState = MutableStateFlow<UiState>(UiState.Idle)
    val resetPasswordState: StateFlow<UiState> = _resetPasswordState

    // Permissions State
    private val _myPermissions = MutableStateFlow<MyPermissionsData?>(null)
    val myPermissions: StateFlow<MyPermissionsData?> = _myPermissions.asStateFlow()

    private val _modulePermissions = MutableStateFlow<ModulePermissionsData?>(null)
    val modulePermissions: StateFlow<ModulePermissionsData?> = _modulePermissions.asStateFlow()

    init {
        viewModelScope.launch {
            loadOrganization()
            loadSettings()
            loadTokens()

            // Sync FCM Token immediately if user is already logged in
            if (tokensDao.getTokens() != null) {
                registerFcmTokenOnServer()
            }

            // Observe user flow to update Crashlytics metadata when available
            user.collect { currentUser ->
                currentUser?.let {
                    FirebaseCrashlytics.getInstance().apply {
                        setUserId(it.userId)
                        setCustomKey("user_email", it.email)
                    }
                }
            }
        }
    }

    fun loadAllData() {
        viewModelScope.launch {
            loadOrganization()
            loadSettings()
            loadTokens()
        }
    }

    private suspend fun loadOrganization() {
        _organization.value = organizationDao.getOrganization()
    }

    private suspend fun loadSettings() {
        _settings.value = settingsDao.getSettings()
    }

    private suspend fun loadTokens() {
        _tokens.value = loginRepository.getTokens()
    }

    // -------------------------------------------------------------------------
    // Login & Two-Factor Authentication Functions
    // -------------------------------------------------------------------------

    fun login(email: String, password: String) {
        when {
            !email.contains("@") -> {
                _accountState.value = UiState.Error("")
                return
            }
            password.isBlank() -> {
                _accountState.value = UiState.Error("")
                return
            }
        }

        _accountState.value = UiState.Loading

        launchBusy {
            val result = repository.login(email, password)
            if (result.isSuccess) {
                val response = result.getOrNull()
                if (response != null) {
                    when {
                        response.workspaceLocked -> {
                            _accountState.value = UiState.WorkspaceLocked(
                                response.message.ifBlank {
                                    "Your workspace is currently locked. Please contact your administrator."
                                }
                            )
                        }
                        response.requiresTwoFA && !response.challengeToken.isNullOrBlank() -> {
                            // Always complete 2FA verification before any password-change or home navigation
                            _accountState.value = UiState.TwoFactorRequired(
                                challengeToken = response.challengeToken,
                                method = response.method ?: "authenticator",
                                message = response.message.ifBlank {
                                    "Please enter the code from your authenticator app to complete login."
                                }
                            )
                        }
                        response.mustChangePassword || (response.data?.setup?.mustChangePassword == true) -> {
                            // Save pending tokens for authenticated setup endpoints without calling loadTokens() or post-login APIs
                            pendingSetupLoginData = response.data
                            response.data?.let { loginRepository.saveLoginData(it) }
                            _accountState.value = UiState.MustChangePassword(
                                challengeToken = response.challengeToken ?: response.data?.tokens?.sessionLoginToken,
                                message = response.message.ifBlank {
                                    "Your administrator gave you a temporary password. Choose a new one to continue."
                                }
                            )
                        }
                        response.data != null -> {
                            handlePostAuthSetupOrComplete(response.data)
                        }
                        else -> {
                            _accountState.value = UiState.Error(
                                response.message.ifBlank { "Invalid email or password" }
                            )
                        }
                    }
                }
            } else {
                _accountState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Invalid password"
                )
            }
        }
    }

    /**
     * Updates the temporary password and completes the login session when login data is returned.
     */
    fun changeTemporaryPassword(
        temporaryPassword: String,
        newPassword: String,
        confirmPassword: String,
        challengeToken: String? = null
    ) {
        _accountState.value = UiState.Loading

        launchBusy {
            // Ensure pending session tokens are available for /api/account-setup/change-password
            pendingSetupLoginData?.let { loginRepository.saveLoginData(it) }

            val request = ChangeTemporaryPasswordRequest(
                currentPassword = temporaryPassword,
                newPassword = newPassword
            )

            val result = apiRepo.request<ChangeTemporaryPasswordResponse> {
                post(CHANGE_TEMP_PASSWORD_URL, request)
            }

            result.fold(
                onSuccess = { res ->
                    when {
                        res.workspaceLocked -> {
                            loginRepository.clearAll()
                            pendingSetupLoginData = null
                            _accountState.value = UiState.WorkspaceLocked(
                                res.message.ifBlank {
                                    "Your workspace is currently locked. Please contact your administrator."
                                }
                            )
                        }
                        res.requiresTwoFA && !res.challengeToken.isNullOrBlank() -> {
                            _accountState.value = UiState.TwoFactorRequired(
                                challengeToken = res.challengeToken,
                                method = res.method ?: "authenticator",
                                message = res.message.ifBlank {
                                    "Please enter the code from your authenticator app to complete login."
                                }
                            )
                        }
                        res.success -> {
                            val responseData = res.data

                            // Preserve existing pending user/org data when change-password omits them
                            val mergedData = responseData ?: pendingSetupLoginData

                            if (mergedData != null) {
                                pendingSetupLoginData = mergedData
                                loginRepository.saveLoginData(mergedData)
                            }

                            val require2FAFlag =
                                responseData?.setup?.require2FASetup
                                    ?: pendingSetupLoginData?.setup?.require2FASetup
                                    ?: true

                            // Always call GET /api/two-factor/status right after password update succeeds
                            checkTwoFactorStatusAndProceed(
                                loginData = mergedData,
                                require2FASetup = require2FAFlag,
                                fallbackSuccessMessage = res.message.ifBlank {
                                    "Password updated successfully. Please sign in."
                                }
                            )
                        }
                        else -> {
                            _accountState.value = UiState.Error(
                                res.message.ifBlank { "Failed to update password" }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _accountState.value = UiState.Error(
                        error.message ?: "Failed to update password"
                    )
                }
            )
        }
    }

    /**
     * Verifies the 6-digit authenticator or backup code via ApiRepository.
     */
    fun verifyTwoFa(challengeToken: String, code: String) {
        val trimmedCode = code.trim()
        if (challengeToken.isBlank()) {
            _accountState.value = UiState.Error("Two-factor session expired. Please sign in again.")
            return
        }
        if (trimmedCode.isBlank()) {
            _accountState.value = UiState.Error("Please enter the verification code")
            return
        }

        _accountState.value = UiState.Loading

        launchBusy {
            val request = VerifyTwoFARequest(
                challengeToken = challengeToken,
                code = trimmedCode
            )

            val result = apiRepo.request<VerifyTwoFAResponse> {
                post(VERIFY_2FA_URL, request)
            }

            result.fold(
                onSuccess = { res ->
                    val loginData = res.data
                    when {
                        res.workspaceLocked -> {
                            _accountState.value = UiState.WorkspaceLocked(
                                res.message.ifBlank {
                                    "Your workspace is currently locked. Please contact your administrator."
                                }
                            )
                        }
                        res.mustChangePassword || (res.data?.setup?.mustChangePassword == true) -> {
                            // Save pending tokens for change-password API without triggering post-login APIs
                            pendingSetupLoginData = res.data
                            res.data?.let { loginRepository.saveLoginData(it) }
                            _accountState.value = UiState.MustChangePassword(
                                challengeToken = res.challengeToken ?: res.data?.tokens?.sessionLoginToken,
                                message = res.message.ifBlank {
                                    "Your administrator gave you a temporary password. Choose a new one to continue."
                                }
                            )
                        }
                        res.success && loginData != null -> {
                            handlePostAuthSetupOrComplete(loginData)
                        }
                        else -> {
                            _accountState.value = UiState.Error(
                                res.message.ifBlank { "Invalid verification code" }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _accountState.value = UiState.Error(
                        error.message ?: "Invalid verification code"
                    )
                }
            )
        }
    }

    // Completes login immediately unless 2FA setup is explicitly required by the backend
    private suspend fun handlePostAuthSetupOrComplete(loginData: LoginData) {
        val require2FASetup = loginData.setup?.require2FASetup == true
        if (!require2FASetup) {
            pendingSetupLoginData = null
            completeLoginSession(loginData, alreadySaved = false)
            return
        }

        pendingSetupLoginData = loginData
        loginRepository.saveLoginData(loginData)

        checkTwoFactorStatusAndProceed(
            loginData = loginData,
            require2FASetup = true,
            fallbackSuccessMessage = "Please sign in to continue."
        )
    }

    // Calls GET /api/two-factor/status only when 2FA setup may be required, otherwise completes immediately
    private suspend fun checkTwoFactorStatusAndProceed(
        loginData: LoginData?,
        require2FASetup: Boolean,
        fallbackSuccessMessage: String
    ) {
        if (require2FASetup) {
            val statusResult = apiRepo.request<TwoFactorStatusResponse> {
                get(TWO_FA_STATUS_URL)
            }
            val statusData = statusResult.getOrNull()?.data
            val isTwoFactorEnabled = statusData?.enabled == true

            if (!isTwoFactorEnabled) {
                // Show Authenticator / Email 2FA setup page and defer post-login sync until Finish Setup
                _accountState.value = UiState.TwoFactorSetupRequired(status = statusData)
                return
            }
        }

        if (loginData != null) {
            pendingSetupLoginData = null
            completeLoginSession(loginData, alreadySaved = true)
        } else if (tokensDao.getTokens() != null) {
            // Tokens already exist in Room from login; proceed directly without clearing session
            loadTokens()
            _accountState.value = UiState.Success(fallbackSuccessMessage)
        } else {
            loginRepository.clearAll()
            loadTokens()
            _accountState.value = UiState.Success(fallbackSuccessMessage)
        }
    }

    // Called when 2FA setup finishes (or is already enabled) to enter Home immediately and sync in background
    fun finishAccountSetup() {
        val data = pendingSetupLoginData
        if (data == null) {
            launchBusy {
                loginRepository.clearAll()
                loadTokens()
                _accountState.value = UiState.Success(
                    "Setup completed successfully. Please sign in."
                )
            }
            return
        }

        _accountState.value = UiState.Loading
        launchBusy {
            pendingSetupLoginData = null
            completeLoginSession(data, alreadySaved = true)
        }
    }

    /**
     * Persists core session data locally, enters Home immediately, and syncs secondary data in the background.
     */
    private suspend fun completeLoginSession(
        loginData: LoginData,
        alreadySaved: Boolean = false
    ) {
        if (!alreadySaved) {
            // Save login state once to Room before navigating
            loginRepository.saveLoginData(loginData)
        }
        _loginData.value = loginData

        // Safety check: ensure TokensDao directly receives the refreshToken from LoginData
        val currentTokens = tokensDao.getTokens()
        if (currentTokens == null || currentTokens.refreshToken.isBlank()) {
            val fallbackRefreshToken = loginData.tokens.refreshToken
            if (fallbackRefreshToken.isNotBlank()) {
                tokensDao.insertTokens(
                    TokensEntity(
                        id = currentTokens?.id ?: 1,
                        accessToken = loginData.tokens.accessToken,
                        refreshToken = fallbackRefreshToken,
                        csrfToken = loginData.tokens.csrfToken,
                        orgToken = loginData.tokens.orgToken,
                        sessionLoginToken = loginData.tokens.sessionLoginToken,
                        userId = loginData.user.userId
                    )
                )
            }
        }

        loadTokens()

        FirebaseCrashlytics.getInstance().apply {
            setUserId(loginData.user.userId)
            setCustomKey("user_email", loginData.user.email)
            setCustomKey("user_name", "${loginData.user.firstName} ${loginData.user.lastName}")
        }

        // Emit LoginSuccess immediately once local session data is persisted
        _accountState.value = UiState.LoginSuccess(
            firstName = loginData.user.firstName,
            lastName = loginData.user.lastName,
            orgToken = loginData.tokens.orgToken,
            organization = loginData.user.organizationId
        )

        // Sync organization details, permissions, and FCM token in background without blocking navigation
        syncPostLoginDataInBackground(loginData)
    }

    // Runs non-blocking post-login sync after Home navigation starts
    private fun syncPostLoginDataInBackground(loginData: LoginData) {
        val token = "Bearer ${loginData.tokens.accessToken}"
        postLoginSyncScope.launch {
            try {
                coroutineScope {
                    val orgDeferred = async { repository.getMyOrganization(token) }
                    val mePermissionDeferred = async {
                        apiRepo.request<MyPermissionsResponse> {
                            get(PERMISSIONS_ME_URL)
                        }
                    }
                    val modulePermissionDeferred = async {
                        apiRepo.request<ModulePermissionsResponse> {
                            get(PLAN_MODULES_URL)
                        }
                    }

                    orgDeferred.await().getOrNull()?.let { orgResponse ->
                        try {
                            val org = orgResponse.data?.organization?.toOrganization()
                            if (org != null) {
                                loginRepository.saveOrganizationData(org)
                            }
                        } catch (_: Exception) {
                        }
                    }

                    mePermissionDeferred.await().fold(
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
                        onFailure = { }
                    )

                    modulePermissionDeferred.await().fold(
                        onSuccess = { res ->
                            _modulePermissions.value = res.data
                            res.data?.let { data ->
                                permissionDao.insertPlanModules(
                                    PlanModuleEntity(
                                        id = 1,
                                        modulesJson = gson.toJson(data)
                                    )
                                )
                            }
                        },
                        onFailure = { }
                    )
                }

                registerFcmTokenOnServer()
            } catch (_: Exception) {
            }
        }
    }

    // -------------------------------------------------------------------------
    // Google Login
    // -------------------------------------------------------------------------

//    fun googleLogin(idToken: String) {
//        launchBusy {
//            _accountState.value = UiState.Loading
//            when (val result = repository.googleLogin(idToken)) {
//                is GoogleLoginResult.ExistingUser -> {
//                    val googleData = result.response.data
//                    if (googleData == null) {
//                        _accountState.value = UiState.Error(
//                            result.response.message.ifBlank { "Google login data is missing" }
//                        )
//                        return@launchBusy
//                    }
//
//                    loginRepository.saveGoogleLoginData(googleData)
//                    loadOrganization()
//                    loadSettings()
//                    loadTokens()
//
//                    _accountState.value = UiState.GoogleLoginExisting(
//                        firstName = googleData.user.firstName,
//                        lastName = googleData.user.lastName,
//                        message = result.response.message
//                    )
//
//                    FirebaseCrashlytics.getInstance().apply {
//                        setUserId(googleData.user.userId)
//                        setCustomKey("user_email", googleData.user.email)
//                        setCustomKey("user_name", "${googleData.user.firstName} ${googleData.user.lastName}")
//                    }
//                }
//                is GoogleLoginResult.NewUser -> {
//                    val profile = result.response.googleProfile
//                    _accountState.value = UiState.GoogleLoginNew(
//                        email = profile?.email.orEmpty(),
//                        firstName = profile?.firstName.orEmpty(),
//                        lastName = profile?.lastName.orEmpty(),
//                        googleId = profile?.googleId.orEmpty(),
//                        message = result.response.message
//                    )
//                }
//                is GoogleLoginResult.Failure -> {
//                    _accountState.value = UiState.Error(result.message)
//                }
//            }
//        }
//    }

    // -------------------------------------------------------------------------
    // OTP Functions
    // -------------------------------------------------------------------------

    fun sendOtp(
        email: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.sendOtp(email.trim())
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { error -> onError(error.message ?: "Failed to send OTP") }
            )
        }
    }

    fun verifyOtp(email: String, otp: String) {
        launchBusy {
            val result = repository.verifyOtp(email, otp)
            _otpVerifyResult.value = result

            if (result.isSuccess) {
                val loginData = result.getOrNull()?.data
                if (loginData != null) {
                    loginRepository.saveLoginData(loginData)
                    _loginData.value = loginData
                    loadTokens()
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Forgot Password Functions
    // -------------------------------------------------------------------------

    fun forgotPasswordOtp(email: String) {
        launchBusy {
            _forgotPasswordState.value = UiState.Loading
            val result = repository.forgotPassword(email)
            _forgotPasswordState.value = if (result.isSuccess) {
                UiState.Success("Password reset mail sent")
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Something went wrong")
            }
        }
    }

    fun verifyForgotPasswordOtp(email: String, otp: String) {
        launchBusy {
            _accountState.value = UiState.Loading
            val result = repository.verifyForgotPasswordOtp(email, otp)
            _accountState.value = if (result.isSuccess) {
                val response = result.getOrNull()!!
                UiState.ForgotPasswordVerified(
                    resetToken = response.resetToken,
                    message = response.message
                )
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Something went wrong")
            }
        }
    }

    fun resetNewPassword(token: String, newPassword: String, confirmPassword: String) {
        if (newPassword.isBlank()) {
            _resetPasswordState.value = UiState.Error("Password cannot be empty")
            return
        }
        if (newPassword != confirmPassword) {
            _resetPasswordState.value = UiState.Error("Passwords do not match")
            return
        }

        launchBusy {
            _resetPasswordState.value = UiState.Loading
            val result = repository.resetNewPassword(token, newPassword, confirmPassword)
            _resetPasswordState.value = if (result.isSuccess) {
                UiState.Success(result.getOrNull()?.message ?: "Password reset successful")
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Something went wrong")
            }
        }
    }

    // -------------------------------------------------------------------------
    // Organization Setup
    // -------------------------------------------------------------------------

    fun organizationSetup(request: organizationSetUpRequest) {
        launchBusy {
            _accountState.value = UiState.Loading

            val tokens = tokensDao.getTokens()
            val accessToken = tokens?.accessToken
            val csrfToken = tokens?.csrfToken

            if (accessToken.isNullOrBlank() || csrfToken.isNullOrBlank()) {
                _accountState.value = UiState.Error("Session expired. Please log in again.")
                return@launchBusy
            }

            val result = repository.organizationSetup("Bearer $accessToken", csrfToken, request)

            _accountState.value = if (result.isSuccess) {
                UiState.Success(result.getOrNull()?.message ?: "Organization setup completed")
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Something went wrong")
            }
        }
    }

    // -------------------------------------------------------------------------
    // Email Verification
    // -------------------------------------------------------------------------

    fun verifyEmail(email: String) {
        if (!email.contains("@")) {
            _accountState.value = UiState.Error("Enter a valid email")
            return
        }

        _accountState.value = UiState.Loading

        launchBusy {
            val result = repository.verifyEmail(email)
            _accountState.value = if (result.isSuccess) {
                UiState.EmailVerified(result.getOrNull()?.message ?: "Email verified")
            } else {
                val status = result.exceptionOrNull()?.message ?: ""
                if (status == "not_found") {
                    UiState.EmailNotFound
                } else {
                    UiState.Error(status)
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Refresh Token
    // -------------------------------------------------------------------------

    fun refreshToken(
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val currentTokens = tokensDao.getTokens()
            val existingRefreshToken = currentTokens?.refreshToken

            if (existingRefreshToken.isNullOrBlank()) {
                onError("No refresh token found in database")
                return@launch
            }

            val request = RefreshTokenRequest(refreshToken = existingRefreshToken)

            val result = apiRepo.request<RefreshTokenResponse> {
                post(REFRESH_TOKEN_URL, request)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.refreshToken.isNotBlank()) {
                        tokensDao.insertTokens(
                            currentTokens.copy(refreshToken = res.refreshToken)
                        )
                        loadTokens()
                        onSuccess(res.refreshToken)
                    } else {
                        onError("Failed to obtain new refresh token")
                    }
                },
                onFailure = { error ->
                    onError(error.message ?: "Failed to refresh token")
                }
            )
        }
    }

    // -------------------------------------------------------------------------
    // Update Profile Picture
    // -------------------------------------------------------------------------

    fun updateUserProfilePictureIfCurrentUser(targetUserId: String?, newUrl: String?) {
        val currentUser = user.value
        val currentMemberId = currentUser?.id


        if (targetUserId.isNullOrBlank() || currentMemberId.isNullOrBlank() || targetUserId != currentMemberId) {
            return
        }

        launchBusy {
            loginRepository.updateProfilePicture(currentUser.id, newUrl)
        }
    }

    // -------------------------------------------------------------------------
    // FCM Device Token Registration
    // -------------------------------------------------------------------------

    private fun registerFcmTokenOnServer() {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            if (!token.isNullOrBlank()) {
                viewModelScope.launch {
                    val result = apiRepo.request<FcmActionResponse> {
                        post(
                            FCM_REGISTER_URL,
                            mapOf(
                                "token" to token,
                                "platform" to "android"
                            )
                        )
                    }
                    result.fold(
                        onSuccess = {  },
                        onFailure = { err ->  }
                    )
                }
            }
        }.addOnFailureListener {
        }
    }

    // -------------------------------------------------------------------------
    // Logout & Reset State
    // -------------------------------------------------------------------------

    fun logout(onLoggedOut: () -> Unit) {
        launchBusy {
            // Unregister FCM device token before session tokens are cleared
            try {
                val fcmToken = suspendCancellableCoroutine<String?> { cont ->
                    FirebaseMessaging.getInstance().token
                        .addOnCompleteListener { task ->
                            cont.resume(if (task.isSuccessful) task.result else null)
                        }
                }
                if (!fcmToken.isNullOrBlank()) {
                    apiRepo.request<FcmActionResponse> {
                        post(
                            FCM_UNREGISTER_URL,
                            mapOf("token" to fcmToken)
                        )
                    }
                }
            } catch (_: Exception) {
                // Ensure logout continues even if unregister network call fails
            }

            pendingSetupLoginData = null
            loginRepository.clearAll()
            permissionDao.clearAllPermissions()
            _organization.value = null
            _settings.value = null
            _tokens.value = null
            _loginData.value = null
            _myPermissions.value = null
            _modulePermissions.value = null
            _accountState.value = UiState.Idle
            onLoggedOut()
        }
    }

    // Clear any incomplete 2FA or temporary password session when returning to sign in
    fun clearPendingAuthSession() {
        launchBusy {
            pendingSetupLoginData = null
            loginRepository.clearAll()
            _tokens.value = null
            _accountState.value = UiState.Idle
        }
    }

    fun resetState() {
        _accountState.value = UiState.Idle
    }

    fun OrganizationDetails.toOrganization(): Organization = Organization(
        subscription = this.subscription,
        settings = this.settings,
        isInternalOrganization = this.isInternalOrganization,
        _id = this._id,
        businessId = this.businessId,
        name = this.name,
        industry = this.industry,
        orgType = this.orgType,
        organizationPicture = this.organizationPicture,
        organizationPictureId = this.organizationPictureId,
        domains = this.domains,
        email = this.email,
        mobile = this.mobile,
        orgSetupComplete = this.orgSetupComplete,
        totalMembers = this.totalMembers,
        activeMembers = this.activeMembers,
        segments = this.segments,
        branches = this.branches.map { it._id },
        isTaxId = this.isTaxId,
        status = this.status,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        slug = this.slug,
        __v = this.__v,
        defaultBranch = this.defaultBranch?._id ?: "",
        ownerId = this.ownerId,
        ownerMemberId = this.ownerMemberId,
        businessType = this.businessType,
        taxId = this.taxId,
        plan = this.plan?._id
    )
}