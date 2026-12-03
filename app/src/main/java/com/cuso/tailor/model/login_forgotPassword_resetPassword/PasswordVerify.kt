package com.cuso.tailor.model.login_forgotPassword_resetPassword
// Updated request body to match the new /api/auth/login payload
data class PasswordVerify(
    val email: String,
    val password: String,
    val deviceId: String,
    val deviceInfo: DeviceInfo
)

// Nested object containing the user's mobile device details
data class DeviceInfo(
    val deviceName: String,
    val platform: String,
    val osVersion: String,
    val appVersion: String
)
data class PasswordResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: LoginData? = null,
    val requiresTwoFA: Boolean = false,
    val mustChangePassword: Boolean = false,
    val workspaceLocked: Boolean = false,
    val method: String? = null,
    val challengeToken: String? = null,
    val deviceId: String? = null
)

// Request payload for updating a temporary password
data class ChangeTemporaryPasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

// Response payload returned after updating the temporary password
data class ChangeTemporaryPasswordResponse(
    val success: Boolean = false,
    val message: String = "",
    val requiresTwoFA: Boolean = false,
    val workspaceLocked: Boolean = false,
    val method: String? = null,
    val challengeToken: String? = null,
    val data: LoginData? = null
)

data class VerifyTwoFARequest(
    val challengeToken: String,
    val code: String
)

data class VerifyTwoFAResponse(
    val success: Boolean = false,
    val message: String = "",
    val refreshToken: String? = null,
    val mustChangePassword: Boolean = false,
    val workspaceLocked: Boolean = false,
    val challengeToken: String? = null,
    val data: LoginData? = null
)

// Account setup flags nested inside data.setup
data class SetupStatus(
    val mustChangePassword: Boolean = false,
    val require2FASetup: Boolean = false
)

// GET /api/two-factor/status
data class TwoFactorStatusResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: TwoFactorStatusData? = null
)

data class TwoFactorStatusData(
    val enabled: Boolean = false,
    val method: String? = null,
    val configuredAt: String? = null
)

// POST /api/two-factor/setup/initiate
data class TwoFactorInitiateRequest(
    val method: String
)

data class TwoFactorInitiateResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: TwoFactorInitiateData? = null
)

data class TwoFactorInitiateData(
    val method: String = "",
    val otpauthUrl: String? = null,
    val secret: String? = null
)

// POST /api/two-factor/setup/verify
data class TwoFactorSetupVerifyRequest(
    val method: String,
    val code: String
)

data class TwoFactorSetupVerifyResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: TwoFactorSetupVerifyData? = null
)

data class TwoFactorSetupVerifyData(
    val enabled: Boolean = false,
    val method: String = "",
    val backupCodes: List<String> = emptyList()
)