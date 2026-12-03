@file:Suppress("UNUSED_PARAMETER", "AssignedValueIsNeverRead", "VariableNeverRead", "DEPRECATION", "unusedVariable")
package com.cuso.tailor.view.composable

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.repository.AccountSetupRedirectManager
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.background_light_purple
import com.cuso.tailor.ui.theme.complete_button_bg
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.viewmodel.Authenticate
import com.cuso.tailor.viewmodel.PermissionViewModel
import com.cuso.tailor.viewmodel.TwoFactorSetupStep
import com.cuso.tailor.viewmodel.TwoFactorSetupViewModel
import com.cuso.tailor.viewmodel.UiState
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log2
import com.cuso.tailor.R

// Soft indigo surfaces used by the info banner / requirements card (derived from Primary, no new color needed)
private val SetupSoftSurface = background_light_purple
private val SetupSoftBorder = Primary.copy(alpha = 0.15f)

// =========================================================================
// 1. STANDALONE SET A NEW PASSWORD SCREEN
// =========================================================================

@Composable
fun SetNewPasswordScreen(
    challengeToken: String? = null,
    onNavigateToTwoFactorSetup: () -> Unit,
    onNavigateHome: () -> Unit,
    onBackToLogin: () -> Unit,
    authViewModel: Authenticate = hiltViewModel(),
    permissionViewModel: PermissionViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val focusManager = LocalFocusManager.current
    val accountState by authViewModel.accountState.collectAsState()

    var temporaryPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmNewPassword by rememberSaveable { mutableStateOf("") }

    var tempPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var isFinalizingHome by remember { mutableStateOf(false) }

    val hasValidLength = newPassword.length >= 8
    val hasUppercase = newPassword.any { it.isUpperCase() }
    val hasLowercase = newPassword.any { it.isLowerCase() }
    val hasNumber = newPassword.any { it.isDigit() }
    val hasSymbol = newPassword.any { !it.isLetterOrDigit() }
    val allPasswordRulesMet =
        hasValidLength && hasUppercase && hasLowercase && hasNumber && hasSymbol

    val charsetSize = (if (hasLowercase) 26 else 0) +
            (if (hasUppercase) 26 else 0) +
            (if (hasNumber) 10 else 0) +
            (if (hasSymbol) 32 else 0)
    val entropyBits = if (newPassword.isEmpty() || charsetSize == 0) {
        0
    } else {
        (newPassword.length * log2(charsetSize.toDouble())).toInt()
    }

    val strengthSegments = when {
        newPassword.isEmpty() -> 0
        entropyBits >= 72 && allPasswordRulesMet -> 4
        entropyBits >= 52 -> 3
        entropyBits >= 32 -> 2
        else -> 1
    }
    val strengthLabel = when (strengthSegments) {
        4 -> "Strength: Strong (High Entropy)"
        3 -> "Strength: Good"
        2 -> "Strength: Fair"
        1 -> "Strength: Weak"
        else -> "Strength: Enter a password"
    }
    val strengthColor = when (strengthSegments) {
        4 -> complete_button_bg
        3 -> Primary
        2 -> yellowText
        1 -> redText
        else -> mutedText
    }

    val passwordsMatch =
        confirmNewPassword.isNotEmpty() && confirmNewPassword == newPassword
    val isLoading = accountState is UiState.Loading || isFinalizingHome
    val apiError = (accountState as? UiState.Error)?.message?.takeIf { it.isNotBlank() }

    LaunchedEffect(accountState) {
        when (accountState) {
            is UiState.TwoFactorSetupRequired,
            is UiState.Success -> {
                // Step 1 succeeded -> go to Step 2 (hits 2FA status API & shows Authenticator / Email screen)
                AccountSetupRedirectManager.clear()
                authViewModel.resetState()
                onNavigateToTwoFactorSetup()
            }
            is UiState.LoginSuccess -> {
                isFinalizingHome = true
                AccountSetupRedirectManager.clear()
                permissionViewModel.fetchPermissions(forceRefresh = true) {
                    permissionViewModel.fetchPlanLimitsAndModules(forceRefreshModules = true)
                    isFinalizingHome = false
                    authViewModel.resetState()
                    onNavigateHome()
                }
            }
            else -> Unit
        }
    }

    // Intercept hardware back press so the mandatory setup flow cannot be closed
    BackHandler(enabled = true) { }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = whiteBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { focusManager.clearFocus() }
        ) {
            // Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding)
            ) {
                SetupTopHeader(
                    title = "Set a New Password",
                    subtitle = "Create a strong password to protect your CUSO account. Use a password that you haven't used before.",
                    icon = Icons.Default.Security
                )

                Spacer(Modifier.height(tokens.screenPadding * 1.2f))

                FormLabel(text = "Temporary Password")
                FormPasswordField(
                    value = temporaryPassword,
                    onValueChange = {
                        temporaryPassword = it
                        tempPasswordError = null
                        authViewModel.resetState()
                    },
                    placeholder = "Enter temporary password",
                    isError = !tempPasswordError.isNullOrBlank(),
                    errorMessage = tempPasswordError,
                    enabled = !isLoading,
                    borderColor = sectionBorder,
                    textColor = TextPrimary,
                    placeholderColor = mutedText,
                    containerColor = whiteBg
                )
                Spacer(Modifier.height(tokens.extraPadding * 0.6f))
                Text(
                    text = "Enter the temporary password provided by your systems administrator.",
                    fontSize = tokens.caption,
                    color = headerGrey
                )

                Spacer(Modifier.height(tokens.screenPadding))

                FormLabel(text = "New Password")
                FormPasswordField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        newPasswordError = null
                        confirmPasswordError = null
                        authViewModel.resetState()
                    },
                    placeholder = "Create a strong password",
                    isError = !newPasswordError.isNullOrBlank(),
                    errorMessage = newPasswordError,
                    enabled = !isLoading,
                    borderColor = sectionBorder,
                    textColor = TextPrimary,
                    placeholderColor = mutedText,
                    containerColor = whiteBg
                )

                Spacer(Modifier.height(tokens.extraPadding * 1.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(tokens.extraPadding * 0.7f)
                                .clip(CircleShape)
                                .background(strengthColor)
                        )
                        Text(
                            text = strengthLabel,
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = if (strengthSegments == 4) greentext else strengthColor
                        )
                    }

                    if (entropyBits > 0) {
                        Text(
                            text = "~$entropyBits bits entropy",
                            fontSize = tokens.caption,
                            fontFamily = FontFamily.Monospace,
                            color = headerGrey
                        )
                    }
                }

                Spacer(Modifier.height(tokens.extraPadding * 0.6f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                ) {
                    for (segment in 1..4) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (segment <= strengthSegments) strengthColor else light_grey)
                        )
                    }
                }

                Spacer(Modifier.height(tokens.extraPadding * 1.4f))

                // Soft Indigo Requirements Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f),
                    color = SetupSoftSurface,
                    border = BorderStroke(1.dp, SetupSoftBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.extraPadding * 1.4f),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.9f)
                    ) {
                        PasswordRuleRow(label = "At least 8 characters", isMet = hasValidLength)
                        PasswordRuleRow(label = "One uppercase letter", isMet = hasUppercase)
                        PasswordRuleRow(label = "One lowercase letter", isMet = hasLowercase)
                        PasswordRuleRow(label = "At least one number", isMet = hasNumber)
                        PasswordRuleRow(
                            label = "One special character (!, @, #, $, %, ^, &, *)",
                            isMet = hasSymbol
                        )
                    }
                }

                Spacer(Modifier.height(tokens.screenPadding))

                val liveMismatchError = if (confirmNewPassword.isNotEmpty() && confirmNewPassword != newPassword) {
                    "Passwords do not match."
                } else {
                    null
                }

                FormLabel(text = "Confirm New Password")
                FormPasswordField(
                    value = confirmNewPassword,
                    onValueChange = {
                        confirmNewPassword = it
                        confirmPasswordError = null
                        authViewModel.resetState()
                    },
                    placeholder = "Confirm new password",
                    isError = !confirmPasswordError.isNullOrBlank() || !liveMismatchError.isNullOrBlank() || !apiError.isNullOrBlank(),
                    errorMessage = confirmPasswordError ?: liveMismatchError ?: apiError,
                    enabled = !isLoading,
                    borderColor = sectionBorder,
                    textColor = TextPrimary,
                    placeholderColor = mutedText,
                    containerColor = whiteBg
                )

                if (passwordsMatch) {
                    Spacer(Modifier.height(tokens.extraPadding * 0.6f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = greentext,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                        Text(
                            text = "Passwords match.",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = greentext
                        )
                    }
                }

                Spacer(Modifier.height(tokens.screenPadding))
            }

            // Sticky Bottom Footer
            SetupStickyFooter(
                stepDots = listOf(Primary, light_grey, light_grey, light_grey),
                stepText = "STEP 1 OF 4",
                cancelText = null,
                primaryText = "Update Password",
                showPrimaryArrow = true,
                primaryIcon = null,
                isPrimaryLoading = isLoading,
                primaryEnabled = !isLoading,
                onCancel = null,
                onPrimaryClick = {
                    focusManager.clearFocus()
                    var hasValidationError = false
                    if (temporaryPassword.isBlank()) {
                        tempPasswordError = "Temporary password is required"
                        hasValidationError = true
                    }
                    if (!allPasswordRulesMet) {
                        newPasswordError = "Password does not meet all requirements"
                        hasValidationError = true
                    }
                    if (confirmNewPassword != newPassword || confirmNewPassword.isBlank()) {
                        confirmPasswordError = "Passwords do not match"
                        hasValidationError = true
                    }
                    if (!hasValidationError) {
                        authViewModel.changeTemporaryPassword(
                            temporaryPassword = temporaryPassword,
                            newPassword = newPassword,
                            confirmPassword = confirmNewPassword,
                            challengeToken = challengeToken?.takeIf { it.isNotBlank() }
                        )
                    }
                }
            )
        }
    }
}

// =========================================================================
// 2. STANDALONE TWO-FACTOR SETUP SCREEN (CHOOSE -> QR VERIFY -> BACKUP CODES)
// =========================================================================

@Composable
fun TwoFactorSetupScreen(
    onFinishSetup: () -> Unit,
    onBackToLogin: () -> Unit,
    authViewModel: Authenticate = hiltViewModel(),
    permissionViewModel: PermissionViewModel = hiltViewModel(),
    twoFactorSetupViewModel: TwoFactorSetupViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    val setupState by twoFactorSetupViewModel.uiState.collectAsState()
    val userEntity by authViewModel.user.collectAsState()

    var isFinishing by remember { mutableStateOf(false) }
    var otpInput by rememberSaveable(setupState.step, setupState.activeMethod) { mutableStateOf("") }
    var showManualKey by rememberSaveable(setupState.step) { mutableStateOf(true) }
    var savedConfirmed by rememberSaveable(setupState.backupCodes) { mutableStateOf(false) }
    var totpSecondsLeft by remember {
        mutableIntStateOf(30 - ((System.currentTimeMillis() / 1000L) % 30).toInt())
    }

    LaunchedEffect(Unit) {
        twoFactorSetupViewModel.loadStatus()
    }

    LaunchedEffect(setupState.step, setupState.activeMethod) {
        if (setupState.step == TwoFactorSetupStep.VERIFY && setupState.activeMethod == "authenticator") {
            while (true) {
                totpSecondsLeft = 30 - ((System.currentTimeMillis() / 1000L) % 30).toInt()
                delay(1000L)
            }
        }
    }

    val completeAndGoHome = {
        if (!isFinishing) {
            isFinishing = true
            AccountSetupRedirectManager.clear()
            permissionViewModel.fetchPermissions(forceRefresh = true) {
                permissionViewModel.fetchPlanLimitsAndModules(forceRefreshModules = true)
                isFinishing = false
                twoFactorSetupViewModel.reset()
                onFinishSetup()
            }
        }
    }

    LaunchedEffect(setupState.step) {
        if (setupState.step == TwoFactorSetupStep.ALREADY_ENABLED) {
            completeAndGoHome()
        }
    }

    // Block hardware back press so the 2FA setup flow cannot be dismissed or closed
    BackHandler(enabled = true) { }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = whiteBg
    ) {
        when (setupState.step) {
            TwoFactorSetupStep.LOADING, TwoFactorSetupStep.ALREADY_ENABLED -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }

            TwoFactorSetupStep.CHOOSE -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding)
                    ) {
                        SetupTopHeader(
                            title = "Secure Your Account",
                            subtitle = "Choose how you want to verify your identity when you sign in to your CUSO account.",
                            icon = Icons.Default.Security
                        )

                        Spacer(Modifier.height(tokens.screenPadding * 1.2f))

                        TwoFactorMethodOptionCard(
                            title = "Authenticator App",
                            subtitle = "Use Google Authenticator, Microsoft Authenticator, or another compatible app to generate secure one-time verification codes.",
                            badgeText = "Recommended",
                            emailPillText = null,
                            icon = Icons.Outlined.Smartphone,
                            isSelected = setupState.selectedMethod == "authenticator",
                            onClick = { twoFactorSetupViewModel.selectMethod("authenticator") }
                        )

                        Spacer(Modifier.height(tokens.extraPadding * 1.2f))

                        TwoFactorMethodOptionCard(
                            title = "Email Code",
                            subtitle = "Receive a 6-digit confirmation code delivered to your verified institutional inbox whenever access is requested.",
                            badgeText = null,
                            emailPillText = userEntity?.email?.takeIf { it.isNotBlank() },
                            icon = Icons.Outlined.Email,
                            isSelected = setupState.selectedMethod == "otp",
                            onClick = { twoFactorSetupViewModel.selectMethod("otp") }
                        )

                        if (!setupState.errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(tokens.extraPadding))
                            Text(
                                text = setupState.errorMessage.orEmpty(),
                                fontSize = tokens.caption,
                                color = redText
                            )
                        }
                    }

                    SetupStickyFooter(
                        stepDots = listOf(complete_button_bg, Primary, light_grey, light_grey),
                        stepText = "STEP 2 OF 4",
                        cancelText = null,
                        primaryText = if (setupState.selectedMethod == "authenticator") {
                            "Continue to QR Setup"
                        } else {
                            "Continue to Email Code"
                        },
                        showPrimaryArrow = true,
                        primaryIcon = null,
                        isPrimaryLoading = setupState.isBusy,
                        primaryEnabled = !setupState.isBusy,
                        onCancel = null,
                        onPrimaryClick = {
                            twoFactorSetupViewModel.initiateSetup(setupState.selectedMethod)
                        }
                    )
                }
            }

            TwoFactorSetupStep.VERIFY -> {
                val isAuthenticator = setupState.activeMethod == "authenticator"
                val maskedEmail = remember(userEntity?.email) { maskEmail(userEntity?.email) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { focusManager.clearFocus() }
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding)
                        ) {
                            SetupTopHeader(
                                title = if (isAuthenticator) "Scan the QR Code" else "Two-Factor Verification",
                                subtitle = if (isAuthenticator) {
                                    "Connect your authenticator app to securely verify your CUSO account."
                                } else if (maskedEmail.isNotBlank()) {
                                    "Enter the 6-digit code sent to\n$maskedEmail."
                                } else {
                                    "Enter the 6-digit code sent to your email."
                                },
                                icon = if (isAuthenticator) Icons.Default.QrCode2 else Icons.Outlined.Email
                            )
                        }

                        if (!isAuthenticator) {
                            // Full-width divider below header matching email verification design
                            HorizontalDivider(color = sectionBorder)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = tokens.screenPadding,
                                    vertical = if (isAuthenticator) 0.dp else tokens.screenPadding * 1.2f
                                )
                        ) {
                            if (isAuthenticator) {
                                // Info Banner (Authenticator flow)
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                                    color = SetupSoftSurface,
                                    border = BorderStroke(1.dp, SetupSoftBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(tokens.extraPadding * 1.3f),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(tokens.iconSize)
                                        )
                                        Spacer(Modifier.width(tokens.extraPadding))
                                        Text(
                                            text = buildAnnotatedString {
                                                append("Open ")
                                                withStyle(
                                                    SpanStyle(
                                                        fontWeight = FontWeight.Medium,
                                                        color = TextPrimary
                                                    )
                                                ) {
                                                    append("Google Authenticator")
                                                }
                                                append(", ")
                                                withStyle(
                                                    SpanStyle(
                                                        fontWeight = FontWeight.Medium,
                                                        color = TextPrimary
                                                    )
                                                ) {
                                                    append("Microsoft Authenticator")
                                                }
                                                append(", or another compatible app and scan the code below.")
                                            },
                                            fontSize = tokens.caption,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                if (!setupState.initiateData?.otpauthUrl.isNullOrBlank()) {
                                    val otpauthUrl = setupState.initiateData?.otpauthUrl.orEmpty()
                                    val qrBitmap = remember(otpauthUrl) {
                                        generateQrCodeBitmap(otpauthUrl, 512)
                                    }

                                    Spacer(Modifier.height(tokens.extraPadding * 1.4f))

                                    if (qrBitmap != null) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.85f),
                                            color = whiteBg,
                                            border = BorderStroke(1.dp, sectionBorder)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(tokens.screenPadding * 1.2f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.75f),
                                                    color = whiteBg,
                                                    border = BorderStroke(1.dp, sectionBorder)
                                                ) {
                                                    Image(
                                                        bitmap = qrBitmap.asImageBitmap(),
                                                        contentDescription = "Two-factor QR code",
                                                        modifier = Modifier
                                                            .padding(tokens.screenPadding)
                                                            .size(tokens.imageDp * 2.6f)
                                                    )
                                                }
                                                Spacer(Modifier.height(tokens.extraPadding * 1.2f))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.CameraAlt,
                                                        contentDescription = null,
                                                        tint = headerGrey,
                                                        modifier = Modifier.size(tokens.iconSize * 0.9f)
                                                    )
                                                    Text(
                                                        text = "Scan this code using your authenticator app.",
                                                        fontSize = tokens.caption,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    val secret = setupState.initiateData?.secret.orEmpty()
                                    if (secret.isNotBlank()) {
                                        Spacer(Modifier.height(tokens.extraPadding * 1.2f))
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                                            color = whiteBg,
                                            border = BorderStroke(1.dp, sectionBorder)
                                        ) {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { showManualKey = !showManualKey }
                                                        .padding(
                                                            horizontal = tokens.extraPadding * 1.4f,
                                                            vertical = tokens.extraPadding * 1.3f
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Key,
                                                            contentDescription = null,
                                                            tint = headerGrey,
                                                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                                                        )
                                                        Text(
                                                            text = "Can't scan? Enter setup key manually",
                                                            fontSize = tokens.bodySmall,
                                                            fontWeight = FontWeight.Medium,
                                                            color = TextPrimary
                                                        )
                                                    }
                                                    Icon(
                                                        imageVector = if (showManualKey) {
                                                            Icons.Default.KeyboardArrowUp
                                                        } else {
                                                            Icons.Default.KeyboardArrowDown
                                                        },
                                                        contentDescription = null,
                                                        tint = headerGrey,
                                                        modifier = Modifier.size(tokens.iconSize)
                                                    )
                                                }

                                                if (showManualKey) {
                                                    HorizontalDivider(color = sectionBorder)
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(Primary_background)
                                                            .padding(tokens.extraPadding * 1.3f),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = secret,
                                                            fontSize = tokens.bodySmall,
                                                            fontWeight = FontWeight.Medium,
                                                            fontFamily = FontFamily.Monospace,
                                                            color = TextPrimary,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Default.ContentCopy,
                                                            contentDescription = "Copy secret key",
                                                            tint = Primary,
                                                            modifier = Modifier
                                                                .size(tokens.iconSize)
                                                                .clickable {
                                                                    clipboard.setText(AnnotatedString(secret))
                                                                    DynamicIslandManager.showSuccess("Setup key copied")
                                                                }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(tokens.screenPadding * 1.1f))

                                Text(
                                    text = "VERIFICATION CODE",
                                    fontSize = tokens.label,
                                    fontWeight = FontWeight.Medium,
                                    color = title_color
                                )
                                Spacer(Modifier.height(tokens.extraPadding * 0.4f))
                                Text(
                                    text = "Enter the 6-digit code generated by your authenticator app.",
                                    fontSize = tokens.caption,
                                    color = TextSecondary
                                )

                                Spacer(Modifier.height(tokens.extraPadding * 1.2f))
                            }

                            SplitOtpBoxes(
                                code = otpInput,
                                onCodeChange = { next ->
                                    otpInput = next
                                    twoFactorSetupViewModel.clearError()
                                },
                                isError = !setupState.errorMessage.isNullOrBlank(),
                                enabled = !setupState.isBusy
                            )

                            if (!setupState.errorMessage.isNullOrBlank()) {
                                Spacer(Modifier.height(tokens.extraPadding * 0.5f))
                                Text(
                                    text = setupState.errorMessage.orEmpty(),
                                    fontSize = tokens.caption,
                                    color = redText
                                )
                            }

                            Spacer(Modifier.height(tokens.extraPadding))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isAuthenticator) {
                                        "Auto-advancing cursor enabled. Paste supported."
                                    } else {
                                        "Paste supported."
                                    },
                                    fontSize = tokens.caption,
                                    color = mutedText,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                                if (isAuthenticator) {
                                    Text(
                                        text = "Valid: ${totpSecondsLeft}s",
                                        fontSize = tokens.caption,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Medium,
                                        color = Primary
                                    )
                                } else {
                                    Text(
                                        text = "Resend code",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = Primary,
                                        modifier = Modifier.clickable(enabled = !setupState.isBusy) {
                                            twoFactorSetupViewModel.initiateSetup("otp")
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(tokens.screenPadding))
                        }
                    }

                    SetupStickyFooter(
                        stepDots = listOf(complete_button_bg, complete_button_bg, Primary, light_grey),
                        stepText = "STEP 3 OF 4",
                        cancelText = "Back",
                        primaryText = "Verify & Enable",
                        showPrimaryArrow = false,
                        primaryIcon = Icons.Outlined.VerifiedUser,
                        isPrimaryLoading = setupState.isBusy,
                        primaryEnabled = otpInput.length == 6 && !setupState.isBusy,
                        onCancel = {
                            if (!setupState.isBusy) twoFactorSetupViewModel.backToChooseMethod()
                        },
                        onPrimaryClick = {
                            focusManager.clearFocus()
                            twoFactorSetupViewModel.verifyAndEnable(otpInput)
                        }
                    )
                }
            }

            TwoFactorSetupStep.BACKUP_CODES -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding)
                    ) {
                        SetupTopHeader(
                            title = "Save Your Backup Codes",
                            subtitle = "Save these one-time backup codes in a safe place. You can use them if you lose access to your authentication method.",
                            icon = Icons.Default.Security
                        )

                        Spacer(Modifier.height(tokens.screenPadding))

                        // Header above the backup codes container
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Backup Codes",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "Each code can only be used once",
                                fontSize = tokens.caption,
                                color = headerGrey
                            )
                        }

                        Spacer(Modifier.height(tokens.extraPadding))

                        // Soft lavender card containing the 2-column code grid and action buttons
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.85f),
                            color = SetupSoftSurface,
                            border = BorderStroke(1.dp, SetupSoftBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.extraPadding * 1.4f),
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.1f)
                            ) {
                                val codes = setupState.backupCodes
                                val half = (codes.size + 1) / 2

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.7f)
                                ) {
                                    for (rowIdx in 0 until half) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.7f)
                                        ) {
                                            listOf(rowIdx, rowIdx + half).forEach { codeIdx ->
                                                if (codeIdx < codes.size) {
                                                    Surface(
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                                                        color = whiteBg,
                                                        border = BorderStroke(1.dp, sectionBorder)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(
                                                                horizontal = tokens.extraPadding,
                                                                vertical = tokens.extraPadding * 0.85f
                                                            ),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = String.format(Locale.ENGLISH, "%02d", codeIdx + 1),
                                                                fontSize = tokens.label,
                                                                color = mutedText
                                                            )
                                                            Text(
                                                                text = codes[codeIdx],
                                                                fontSize = tokens.bodySmall,
                                                                fontWeight = FontWeight.Medium,
                                                                fontFamily = FontFamily.Monospace,
                                                                color = TextPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.9f)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(
                                                AnnotatedString(setupState.backupCodes.joinToString("\n"))
                                            )
                                            DynamicIslandManager.showSuccess("Backup codes copied")
                                        },
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                                        border = BorderStroke(1.dp, sectionBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(tokens.buttonHeight)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy all codes",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(tokens.iconSize * 0.85f)
                                        )
                                        Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                                        Text(
                                            text = "Copy All Codes",
                                            fontSize = tokens.caption,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                saveBackupCodesToDownloads(context, setupState.backupCodes)
                                            }
                                        },
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                                        border = BorderStroke(1.dp, sectionBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(tokens.buttonHeight)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_download),
                                            contentDescription = "Download",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(tokens.iconSize * 0.85f)
                                        )
                                        Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                                        Text(
                                            text = "Download.txt",
                                            fontSize = tokens.caption,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(tokens.screenPadding))

                        // Security notice card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.85f),
                            color = SetupSoftSurface,
                            border = BorderStroke(1.dp, SetupSoftBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.extraPadding * 1.4f),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(tokens.fieldHeight * 0.85f)
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.55f))
                                        .background(Primary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.security),
                                        contentDescription = "Keep your codes safe",
                                        tint = Primary,
                                        modifier = Modifier.size(tokens.iconSize * 0.95f)
                                    )
                                }

                                Spacer(Modifier.width(tokens.extraPadding * 1.2f))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Keep Your Codes Safe",
                                        fontSize = tokens.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = title_color
                                    )
                                    Spacer(Modifier.height(tokens.extraPadding * 0.35f))
                                    Text(
                                        text = "Store these codes in a secure location. Do not share them with anyone. Each code becomes invalid after it has been used.",
                                        fontSize = tokens.caption,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(tokens.screenPadding))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { savedConfirmed = !savedConfirmed },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppCheckbox(
                                checked = savedConfirmed,
                                onCheckedChange = { savedConfirmed = it }
                            )
                            Spacer(Modifier.width(tokens.extraPadding * 0.8f))
                            Text(
                                text = "I have saved my backup codes in a secure place.",
                                fontSize = tokens.caption,
                                color = TextPrimary
                            )
                        }
                    }

                    SetupStickyFooter(
                        stepDots = listOf(complete_button_bg, complete_button_bg, complete_button_bg, Primary),
                        stepText = "STEP 4 OF 4",
                        cancelText = null,
                        primaryText = "Finish Setup",
                        showPrimaryArrow = false,
                        primaryIcon = Icons.Default.Check,
                        isPrimaryLoading = isFinishing,
                        primaryEnabled = savedConfirmed && !isFinishing,
                        onCancel = null,
                        onPrimaryClick = completeAndGoHome
                    )
                }
            }
        }
    }
}

// =========================================================================
// SHARED SETUP UI COMPONENTS
// =========================================================================

@Composable
private fun SetupTopHeader(
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tokens.fieldHeight * 1.1f)
                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.7f))
                .background(SetupSoftSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Primary,
                modifier = Modifier.size(tokens.iconSize * 1.1f)
            )
        }
    }

    Spacer(Modifier.height(tokens.extraPadding * 1.5f))

    Text(
        text = title,
        fontSize = tokens.h1,
        fontWeight = FontWeight.SemiBold,
        color = title_color
    )
    Spacer(Modifier.height(tokens.extraPadding * 0.5f))
    Text(
        text = subtitle,
        fontSize = tokens.bodyMedium,
        color = TextSecondary
    )
}

@Composable
private fun SetupStickyFooter(
    stepDots: List<Color>?,
    stepText: String?,
    cancelText: String?,
    primaryText: String,
    showPrimaryArrow: Boolean,
    primaryIcon: ImageVector?,
    isPrimaryLoading: Boolean,
    primaryEnabled: Boolean,
    onCancel: (() -> Unit)?,
    onPrimaryClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val showSecondaryButton = !cancelText.isNullOrBlank() && onCancel != null

    // Lavender footer bar with a hairline on top
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SetupSoftSurface.copy(alpha = 0.6f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = SetupSoftBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 1.3f)
            ) {
                if (!stepDots.isNullOrEmpty() && !stepText.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
                    ) {
                        stepDots.forEach { dotColor ->
                            Box(
                                modifier = Modifier
                                    .size(tokens.extraPadding * 0.7f)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                        Spacer(Modifier.width(tokens.extraPadding * 0.4f))
                        Text(
                            text = stepText,
                            fontSize = tokens.label,
                            fontFamily = FontFamily.Monospace,
                            color = headerGrey
                        )
                    }
                    Spacer(Modifier.height(tokens.extraPadding * 1.2f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)
                ) {
                    if (showSecondaryButton) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isPrimaryLoading,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                            border = BorderStroke(1.dp, sectionBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg),
                            modifier = Modifier
                                .weight(0.38f)
                                .height(tokens.buttonHeight)
                        ) {
                            Text(
                                text = cancelText,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }

                    Button(
                        onClick = onPrimaryClick,
                        enabled = primaryEnabled,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            disabledContainerColor = Primary.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .weight(if (showSecondaryButton) 0.62f else 1f)
                            .height(tokens.buttonHeight)
                    ) {
                        if (isPrimaryLoading) {
                            CircularProgressIndicator(
                                color = whiteBg,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                        } else {
                            if (primaryIcon != null) {
                                Icon(
                                    imageVector = primaryIcon,
                                    contentDescription = null,
                                    tint = whiteBg,
                                    modifier = Modifier.size(tokens.iconSize * 0.9f)
                                )
                                Spacer(Modifier.width(tokens.extraPadding * 0.6f))
                            }
                            Text(
                                text = primaryText,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = whiteBg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (showPrimaryArrow) {
                                Spacer(Modifier.width(tokens.extraPadding * 0.6f))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = whiteBg,
                                    modifier = Modifier.size(tokens.iconSize * 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordRuleRow(
    label: String,
    isMet: Boolean
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tokens.iconSize * 1.05f)
                .clip(CircleShape)
                .background(if (isMet) greenBg else light_grey),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMet) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (isMet) greentext else mutedText,
                modifier = Modifier.size(tokens.iconSize * 0.6f)
            )
        }
        Spacer(Modifier.width(tokens.extraPadding * 1.1f))
        Text(
            text = label,
            fontSize = tokens.caption,
            color = if (isMet) TextPrimary else TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TwoFactorMethodOptionCard(
    title: String,
    subtitle: String,
    badgeText: String?,
    emailPillText: String?,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.85f),
        color = whiteBg,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Primary else sectionBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.extraPadding * 1.5f),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(tokens.fieldHeight * 1.1f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                    .background(if (isSelected) SetupSoftSurface else light_grey),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) Primary else TextSecondary,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }

            Spacer(Modifier.width(tokens.extraPadding * 1.2f))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = title_color
                    )
                    AppRadioButton(
                        selected = isSelected,
                        onClick = onClick
                    )
                }

                if (!badgeText.isNullOrBlank()) {
                    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(greenBg)
                            .border(1.dp, complete_button_bg.copy(alpha = 0.4f), RoundedCornerShape(50))
                            .padding(
                                horizontal = tokens.extraPadding,
                                vertical = tokens.extraPadding * 0.25f
                            )
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = tokens.label,
                            fontWeight = FontWeight.Medium,
                            color = greentext
                        )
                    }
                }

                if (!emailPillText.isNullOrBlank()) {
                    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                            .background(light_grey)
                            .padding(
                                horizontal = tokens.extraPadding * 0.8f,
                                vertical = tokens.extraPadding * 0.3f
                            )
                    ) {
                        Text(
                            text = emailPillText,
                            fontSize = tokens.label,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(tokens.extraPadding * 0.8f))
                Text(
                    text = subtitle,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SplitOtpBoxes(
    code: String,
    onCodeChange: (String) -> Unit,
    isError: Boolean,
    enabled: Boolean
) {
    val tokens = LocalAppTokens.current
    var isFocused by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
        ) {
            for (index in 0 until 6) {
                if (index == 3) {
                    Text(
                        text = "-",
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = mutedText,
                        textAlign = TextAlign.Center
                    )
                }

                val charStr = code.getOrNull(index)?.toString().orEmpty()
                val isActiveBox = isFocused && (index == code.length.coerceAtMost(5))
                val borderColor = when {
                    isError -> redText
                    isActiveBox || charStr.isNotEmpty() -> Primary
                    else -> sectionBorder
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.otpBoxSize)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                        .background(whiteBg)
                        .border(
                            width = if (isActiveBox) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = charStr,
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = title_color
                    )
                }
            }
        }

        BasicTextField(
            value = code,
            onValueChange = { raw ->
                onCodeChange(raw.filter { it.isDigit() }.take(6))
            },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(Color.Transparent),
            textStyle = TextStyle(color = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .height(tokens.otpBoxSize)
                .alpha(0.01f)
                .onFocusChanged { isFocused = it.isFocused }
        )
    }
}

private fun maskEmail(email: String?): String {
    val clean = email?.trim().orEmpty()
    val atIndex = clean.indexOf('@')
    if (atIndex <= 0) return clean
    val local = clean.substring(0, atIndex)
    val domain = clean.substring(atIndex)
    val visible = local.take(2)
    val stars = "*".repeat((local.length - visible.length).coerceAtLeast(3))
    return "$visible$stars$domain"
}

private fun generateQrCodeBitmap(content: String, sizePx: Int): Bitmap? {
    return try {
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val white = android.graphics.Color.WHITE
        val dark = android.graphics.Color.BLACK
        val pixels = IntArray(sizePx * sizePx)
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[offset + x] = if (bitMatrix[x, y]) dark else white
            }
        }
        Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.RGB_565)
    } catch (_: Exception) {
        null
    }
}

private suspend fun saveBackupCodesToDownloads(
    context: Context,
    codes: List<String>
) {
    if (codes.isEmpty()) {
        DynamicIslandManager.showError("No backup codes available to download")
        return
    }
    withContext(Dispatchers.IO) {
        try {
            val content = buildString {
                appendLine("CUSO Tailor - Two-Factor Authentication Backup Codes")
                appendLine("Each code can only be used once.")
                appendLine()
                codes.forEachIndexed { idx, code ->
                    appendLine(String.format(Locale.ENGLISH, "%02d. %s", idx + 1, code))
                }
            }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "cuso_backup_codes_$timestamp.txt"
            val bytes = content.toByteArray(Charsets.UTF_8)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Failed to create file in Downloads")
                try {
                    resolver.openOutputStream(uri)?.use { it.write(bytes) }
                        ?: throw IllegalStateException("Unable to open Downloads stream")
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } catch (e: Exception) {
                    resolver.delete(uri, null, null)
                    throw e
                }
            } else {
                @Suppress("DEPRECATION")
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                val outFile = File(dir, fileName)
                FileOutputStream(outFile).use { it.write(bytes) }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(outFile.absolutePath),
                    arrayOf("text/plain"),
                    null
                )
            }

            withContext(Dispatchers.Main) {
                DynamicIslandManager.showSuccess("Saved to Downloads/$fileName")
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                DynamicIslandManager.showError(e.message ?: "Failed to save backup codes")
            }
        }
    }
}