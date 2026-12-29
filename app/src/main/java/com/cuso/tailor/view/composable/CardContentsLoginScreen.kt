@file:Suppress("unused", "AssignedValueIsNeverRead", "deprecation", "SameParameterValue")

package com.cuso.tailor.view.composable

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.navigation.NavController
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.PrimaryBorder
import com.cuso.tailor.ui.theme.PrimaryTextColor
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.light_blue_border
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.ui.theme.close_color
import com.cuso.tailor.ui.theme.complete_button_bg
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.viewmodel.Authenticate
import com.cuso.tailor.viewmodel.PermissionViewModel
import com.cuso.tailor.viewmodel.TwoFactorSetupStep
import com.cuso.tailor.viewmodel.TwoFactorSetupUiState
import com.cuso.tailor.viewmodel.TwoFactorSetupViewModel
import com.cuso.tailor.viewmodel.UiState
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log2
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CardContentsLoginScreen(
    navController: NavController,
    activity: Activity,
    authViewModel: Authenticate,
    prefilledEmail: String = "",
    permissionViewModel: PermissionViewModel = hiltViewModel(),
    twoFactorSetupViewModel: TwoFactorSetupViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val focusManager = LocalFocusManager.current

    val accountState by authViewModel.accountState.collectAsState()
    var email by rememberSaveable { mutableStateOf(prefilledEmail) }
    var password by remember { mutableStateOf("") }
    var submittedEmail by rememberSaveable { mutableStateOf(prefilledEmail) }
    var isSubmitted by remember { mutableStateOf(prefilledEmail.isNotBlank()) }
    var showEmailNotFound by remember { mutableStateOf(false) }

    // Two-factor setup wizard state (post-login / post-password-change)
    var isTwoFactorSetupStep by rememberSaveable { mutableStateOf(false) }
    val twoFactorSetupState by twoFactorSetupViewModel.uiState.collectAsState()

    // Two-factor authentication state
    var isTwoFactorStep by rememberSaveable { mutableStateOf(false) }
    var twoFactorChallengeToken by rememberSaveable { mutableStateOf("") }
    var twoFactorPrompt by rememberSaveable {
        mutableStateOf("Enter the 6-digit code from your authenticator app.")
    }
    var twoFactorCode by rememberSaveable { mutableStateOf("") }

    // Temporary password change state
    var isMustChangePasswordStep by rememberSaveable { mutableStateOf(false) }
    var changePasswordChallengeToken by rememberSaveable { mutableStateOf<String?>(null) }
    var changePasswordSubtitle by rememberSaveable {
        mutableStateOf("Your administrator gave you a temporary password. Choose a new one to continue.")
    }
    var temporaryPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var tempPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    // Password rule validation flags
    val hasValidLength = newPassword.length in 8..64
    val hasUppercase = newPassword.any { it.isUpperCase() }
    val hasLowercase = newPassword.any { it.isLowerCase() }
    val hasNumber = newPassword.any { it.isDigit() }
    val hasSymbol = newPassword.any { !it.isLetterOrDigit() }
    val allPasswordRulesMet = hasValidLength && hasUppercase && hasLowercase && hasNumber && hasSymbol

    // Local validation and OTP error message state
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Track API loading state to disable form fields and actions
    val isLoading = accountState is UiState.Loading
    val lockedMessage = (accountState as? UiState.WorkspaceLocked)?.message
    val isError = accountState is UiState.Error ||
            accountState is UiState.EmailNotFound ||
            accountState is UiState.WorkspaceLocked ||
            !errorMessage.isNullOrBlank()
    val errorMsg = (accountState as? UiState.Error)?.message?.takeIf { it.isNotBlank() }
        ?: lockedMessage
        ?: errorMessage

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus()
            }
            .padding(tokens.screenPadding)
    ) {

        if (!lockedMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                color = redBg,
                border = BorderStroke(1.dp, redText.copy(alpha = 0.25f))
            ) {
                Text(
                    text = lockedMessage,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = redText,
                    modifier = Modifier.padding(tokens.extraPadding * 1.2f)
                )
            }
            Spacer(Modifier.height(tokens.screenPadding))
        }

        if (isMustChangePasswordStep) {
            SetNewPasswordSection(
                subtitle = changePasswordSubtitle,
                temporaryPassword = temporaryPassword,
                onTemporaryPasswordChange = {
                    temporaryPassword = it
                    tempPasswordError = null
                    errorMessage = null
                    authViewModel.resetState()
                },
                newPassword = newPassword,
                onNewPasswordChange = {
                    newPassword = it
                    newPasswordError = null
                    confirmPasswordError = null
                    errorMessage = null
                    authViewModel.resetState()
                },
                confirmNewPassword = confirmNewPassword,
                onConfirmNewPasswordChange = {
                    confirmNewPassword = it
                    confirmPasswordError = null
                    errorMessage = null
                    authViewModel.resetState()
                },
                tempPasswordError = tempPasswordError,
                newPasswordError = newPasswordError,
                confirmPasswordError = confirmPasswordError ?: errorMsg,
                hasValidLength = hasValidLength,
                hasUppercase = hasUppercase,
                hasLowercase = hasLowercase,
                hasNumber = hasNumber,
                hasSymbol = hasSymbol,
                enabled = accountState !is UiState.Loading,
                isLoading = accountState is UiState.Loading,
                onCancel = {
                    isMustChangePasswordStep = false
                    changePasswordChallengeToken = null
                    temporaryPassword = ""
                    newPassword = ""
                    confirmNewPassword = ""
                    tempPasswordError = null
                    newPasswordError = null
                    confirmPasswordError = null
                    password = ""
                    errorMessage = null
                    authViewModel.clearPendingAuthSession()
                },
                onSubmit = {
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
                            challengeToken = changePasswordChallengeToken
                        )
                    }
                }
            )
        } else if (isTwoFactorSetupStep) {
            TwoFactorSetupWizardSection(
                state = twoFactorSetupState,
                userEmail = submittedEmail.ifBlank { email },
                isFinishingSetup = accountState is UiState.Loading,
                onSelectMethod = { twoFactorSetupViewModel.selectMethod(it) },
                onStartSetup = { twoFactorSetupViewModel.initiateSetup(it) },
                onBackToChoose = { twoFactorSetupViewModel.backToChooseMethod() },
                onVerifyCode = { twoFactorSetupViewModel.verifyAndEnable(it) },
                onClearError = { twoFactorSetupViewModel.clearError() },
                onFinishSetup = { authViewModel.finishAccountSetup() },
                onCancelSetup = {
                    isTwoFactorSetupStep = false
                    twoFactorSetupViewModel.reset()
                    authViewModel.clearPendingAuthSession()
                }
            )
        } else if (isTwoFactorStep) {
            // Two-Step Verification Info Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                color = primary_light,
                border = BorderStroke(1.dp, light_blue_border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.extraPadding * 1.4f),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Two-step verification",
                        tint = Primary,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Spacer(Modifier.width(tokens.extraPadding))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Two-step verification",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                        Spacer(Modifier.height(tokens.extraPadding * 0.3f))
                        Text(
                            text = twoFactorPrompt,
                            fontSize = tokens.caption,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(tokens.screenPadding))

            // Verification Code Label & Field using reusable FormComponents
            FormLabel(text = "Verification code")

            FormTextField(
                value = twoFactorCode,
                onValueChange = { input ->
                    twoFactorCode = input
                    authViewModel.resetState()
                    errorMessage = null
                },
                // Supports both 6-digit authenticator codes and alphanumeric backup codes
                keyboardType = KeyboardType.Text,
                placeholder = "123456",
                isError = isError,
                errorMessage = errorMsg,
                enabled = accountState !is UiState.Loading,
                borderColor = if (isError) redText else Primary,
                textColor = TextPrimary,
                placeholderColor = mutedText,
                containerColor = whiteBg
            )

            Spacer(Modifier.height(tokens.extraPadding * 0.6f))

            Text(
                text = "Lost your device? Enter one of your backup codes.",
                fontSize = tokens.caption,
                color = mutedText
            )
        } else if (!isSubmitted) {
            CusoTextField(
                value = email,
                onValueChange = {
                    if (!isLoading) {
                        email = it
                        authViewModel.resetState()
                        showEmailNotFound = false
                        errorMessage = null
                    }
                },
                leadingIconPainter = painterResource(R.drawable.ic_mail),
                label = "Email",
                placeholder = "your@email.com",
                isError = isError,
                errorText = errorMsg,
                readOnly = isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            LaunchedEffect(showEmailNotFound) {
                if (showEmailNotFound) {
                    navController.navigate("org-not-found")
                    authViewModel.resetState()
                }
            }
        } else {
            // User identity box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.imageDp)
                    .background(whiteBg)
                    .border(
                        1.dp,
                        PrimaryBorder,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.35f)
                    )
                    .padding(horizontal = tokens.cardPadding * 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(tokens.iconSize * 1.8f)
                            .clip(CircleShape)
                            .background(light_grey),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.PersonOutline,
                            contentDescription = null,
                            tint = PrimaryTextColor,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }
                    Spacer(modifier = Modifier.width(tokens.extraPadding))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sign in as",
                            fontSize = tokens.caption,
                            color = PrimaryTextColor
                        )
                        Text(
                            text = submittedEmail,
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = blackTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Change",
                        modifier = Modifier
                            .clickable(enabled = !isLoading) {
                                navController.navigate("login")
                            }
                            .alpha(if (isLoading) 0.5f else 1f)
                            .padding(tokens.extraPadding * 0.8f),
                        color = if (isLoading) mutedText else Primary,
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(tokens.screenPadding))

            CusoTextField(
                value = password,
                onValueChange = {
                    if (!isLoading) {
                        password = it
                        authViewModel.resetState()
                        errorMessage = null
                    }
                },
                label = "Password",
                placeholder = "Enter password",
                leadingIconPainter = painterResource(R.drawable.ic_lock),
                isPassword = true,
                isError = isError,
                errorText = errorMsg,
                readOnly = isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(Modifier.height(tokens.extraPadding * 0.8f))

            // Row containing Sign In with OTP (Left) and Forgot Password (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sign In with OTP",
                    modifier = Modifier
                        .clickable(enabled = !isLoading) {
                            if (email.isNotBlank()) {
                                val formattedEmail = email.trim()
                                authViewModel.sendOtp(
                                    email = formattedEmail,
                                    onSuccess = {
                                        navController.navigate("login-otp/${Uri.encode(formattedEmail)}")
                                    },
                                    onError = { error ->
                                        errorMessage = error
                                    }
                                )
                            } else {
                                errorMessage = "Please enter your email"
                            }
                        }
                        .alpha(if (isLoading) 0.5f else 1f)
                        .padding(vertical = tokens.extraPadding * 0.8f),
                    color = if (isLoading) mutedText else Primary,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "Forgot Password?",
                    modifier = Modifier
                        .clickable(enabled = !isLoading) {
                            navController.navigate("new-pass/${email.trim()}")
                        }
                        .alpha(if (isLoading) 0.5f else 1f)
                        .padding(vertical = tokens.extraPadding * 0.8f),
                    color = if (isLoading) mutedText else Primary,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        LaunchedEffect(accountState) {
            when (val state = accountState) {
                is UiState.EmailVerified -> {
                    submittedEmail = email
                    isSubmitted = true
                }
                is UiState.EmailNotFound -> {
                    showEmailNotFound = true
                }
                is UiState.MustChangePassword -> {
                    isTwoFactorStep = false
                    isTwoFactorSetupStep = false
                    isMustChangePasswordStep = false
                    errorMessage = null
                    authViewModel.resetState()
                    val encodedToken = Uri.encode(state.challengeToken.orEmpty())
                    // Navigate to dedicated full-page Set New Password screen
                    navController.navigate("set-new-password?challengeToken=$encodedToken") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                is UiState.TwoFactorSetupRequired -> {
                    isMustChangePasswordStep = false
                    isTwoFactorStep = false
                    isTwoFactorSetupStep = false
                    errorMessage = null
                    twoFactorSetupViewModel.reset()
                    // Navigate to dedicated 2FA setup route so switching to Authenticator app preserves screen
                    navController.navigate("two-factor-setup") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                is UiState.Success -> {
                    if (isMustChangePasswordStep || isTwoFactorSetupStep) {
                        // Return to sign in if backend requires re-authentication after setup
                        isMustChangePasswordStep = false
                        isTwoFactorStep = false
                        isTwoFactorSetupStep = false
                        temporaryPassword = ""
                        newPassword = ""
                        confirmNewPassword = ""
                        password = ""
                        errorMessage = null
                        twoFactorSetupViewModel.reset()
                        authViewModel.resetState()
                    }
                }
                is UiState.TwoFactorRequired -> {
                    isMustChangePasswordStep = false
                    isTwoFactorSetupStep = false
                    twoFactorChallengeToken = state.challengeToken
                    twoFactorPrompt = if (state.method.equals("authenticator", ignoreCase = true)) {
                        "Enter the 6-digit code from your authenticator app."
                    } else {
                        state.message
                    }
                    twoFactorCode = ""
                    errorMessage = null
                    isTwoFactorStep = true
                }
                is UiState.LoginSuccess -> {
                    isMustChangePasswordStep = false
                    isTwoFactorStep = false
                    isTwoFactorSetupStep = false
                    twoFactorChallengeToken = ""
                    twoFactorCode = ""
                    twoFactorSetupViewModel.reset()
                    permissionViewModel.fetchPermissions()
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                else -> {}
            }
        }

        Spacer(Modifier.height(tokens.screenPadding))

        // Main Action Button
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            if (!isTwoFactorSetupStep && !isMustChangePasswordStep) {
                AppButton(
                    text = when {
                        isTwoFactorStep -> "Verify and Sign In"
                        isSubmitted -> "Continue"
                        else -> "Verify Email"
                    },
                    onClick = {
                        focusManager.clearFocus()
                        when {
                            isTwoFactorStep -> {
                                val trimmedCode = twoFactorCode.trim()
                                if (trimmedCode.isBlank()) {
                                    errorMessage = "Please enter the verification code"
                                } else {
                                    errorMessage = null
                                    authViewModel.verifyTwoFa(
                                        challengeToken = twoFactorChallengeToken,
                                        code = trimmedCode
                                    )
                                }
                            }
                            !isSubmitted -> authViewModel.verifyEmail(email)
                            else -> authViewModel.login(email, password)
                        }
                    },
                    isLoading = isLoading,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (isTwoFactorStep) {
                Spacer(Modifier.height(tokens.extraPadding))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Back to sign in",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = if (isLoading) mutedText else Primary,
                        modifier = Modifier
                            .clickable(enabled = !isLoading) {
                                isTwoFactorStep = false
                                twoFactorChallengeToken = ""
                                twoFactorCode = ""
                                password = ""
                                errorMessage = null
                                authViewModel.clearPendingAuthSession()
                            }
                            .alpha(if (isLoading) 0.5f else 1f)
                            .padding(vertical = tokens.extraPadding * 0.4f)
                    )
                }
            }

            if (!isMustChangePasswordStep && !isTwoFactorSetupStep) {
                Spacer(Modifier.height(tokens.screenPadding))
                OrText()
                Spacer(Modifier.height(tokens.screenPadding))

                ContinueWithGoogle(
                    activity = activity,
                    navController = navController,
                    permissionViewModel = permissionViewModel
                )

                Spacer(Modifier.height(tokens.screenPadding))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    SignUpText()
                }
            }
        }
    }
}

@Composable
private fun SetNewPasswordSection(
    subtitle: String,
    temporaryPassword: String,
    onTemporaryPasswordChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    confirmNewPassword: String,
    onConfirmNewPasswordChange: (String) -> Unit,
    tempPasswordError: String?,
    newPasswordError: String?,
    confirmPasswordError: String?,
    hasValidLength: Boolean,
    hasUppercase: Boolean,
    hasLowercase: Boolean,
    hasNumber: Boolean,
    hasSymbol: Boolean,
    enabled: Boolean,
    isLoading: Boolean,
    onCancel: () -> Unit,
    onSubmit: () -> Unit
) {
    val tokens = LocalAppTokens.current

    // Compute approximate password entropy and strength level
    val charsetSize = (if (hasLowercase) 26 else 0) +
            (if (hasUppercase) 26 else 0) +
            (if (hasNumber) 10 else 0) +
            (if (hasSymbol) 32 else 0)
    val entropyBits = if (newPassword.isEmpty() || charsetSize == 0) {
        0
    } else {
        (newPassword.length * log2(charsetSize.toDouble())).toInt()
    }
    val allRulesMet = hasValidLength && hasUppercase && hasLowercase && hasNumber && hasSymbol
    val strengthSegments = when {
        newPassword.isEmpty() -> 0
        entropyBits >= 72 && allRulesMet -> 4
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
    val passwordsMatch = confirmNewPassword.isNotEmpty() && confirmNewPassword == newPassword

    // Top Icon + Close Icon Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tokens.fieldHeight)
                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                .background(primary_light),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = "Set a New Password",
                tint = Primary,
                modifier = Modifier.size(tokens.iconSize)
            )
        }

        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = close_color,
            modifier = Modifier
                .size(tokens.iconSize * 1.15f)
                .clickable(enabled = !isLoading) { onCancel() }
        )
    }

    Spacer(Modifier.height(tokens.extraPadding * 1.2f))

    Text(
        text = "Set a New Password",
        fontSize = tokens.h2,
        fontWeight = FontWeight.SemiBold,
        color = title_color
    )
    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
    Text(
        text = subtitle.ifBlank {
            "Create a strong password to protect your CUSO account. Use a password that you haven't used before."
        },
        fontSize = tokens.bodySmall,
        color = TextSecondary
    )

    Spacer(Modifier.height(tokens.screenPadding * 1.1f))

    // Temporary password input
    FormLabel(text = "Temporary Password")
    FormPasswordField(
        value = temporaryPassword,
        onValueChange = onTemporaryPasswordChange,
        placeholder = "Enter temporary password",
        isError = !tempPasswordError.isNullOrBlank(),
        errorMessage = tempPasswordError,
        enabled = enabled,
        borderColor = sectionBorder,
        textColor = TextPrimary,
        placeholderColor = mutedText,
        containerColor = whiteBg
    )
    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
    Text(
        text = "Enter the temporary password provided by your systems administrator.",
        fontSize = tokens.caption,
        color = mutedText
    )

    Spacer(Modifier.height(tokens.screenPadding))

    // New password input + strength bar
    FormLabel(text = "New Password")
    FormPasswordField(
        value = newPassword,
        onValueChange = onNewPasswordChange,
        placeholder = "Create a strong password",
        isError = !newPasswordError.isNullOrBlank(),
        errorMessage = newPasswordError,
        enabled = enabled,
        borderColor = sectionBorder,
        textColor = TextPrimary,
        placeholderColor = mutedText,
        containerColor = whiteBg
    )

    Spacer(Modifier.height(tokens.extraPadding * 0.8f))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
        ) {
            Box(
                modifier = Modifier
                    .size(tokens.extraPadding * 0.65f)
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
                color = mutedText
            )
        }
    }

    Spacer(Modifier.height(tokens.extraPadding * 0.5f))

    // 4-segment strength bar
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.4f)
    ) {
        for (segment in 1..4) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(tokens.extraPadding * 0.35f)
                    .clip(RoundedCornerShape(50))
                    .background(if (segment <= strengthSegments) strengthColor else light_grey)
            )
        }
    }

    Spacer(Modifier.height(tokens.extraPadding))

    // Password requirements card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
        color = primary_light.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, light_blue_border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.extraPadding * 1.2f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.7f)
        ) {
            PasswordRequirementItem(
                label = "At least 8 characters",
                isMet = hasValidLength
            )
            PasswordRequirementItem(
                label = "One uppercase letter",
                isMet = hasUppercase
            )
            PasswordRequirementItem(
                label = "One lowercase letter",
                isMet = hasLowercase
            )
            PasswordRequirementItem(
                label = "At least one number",
                isMet = hasNumber
            )
            PasswordRequirementItem(
                label = "One special character (!, @, #, $, %, ^, &, *)",
                isMet = hasSymbol
            )
        }
    }

    Spacer(Modifier.height(tokens.screenPadding))

    // Confirm new password input
    FormLabel(text = "Confirm New Password")
    FormPasswordField(
        value = confirmNewPassword,
        onValueChange = onConfirmNewPasswordChange,
        placeholder = "Confirm new password",
        isError = !confirmPasswordError.isNullOrBlank(),
        errorMessage = confirmPasswordError,
        enabled = enabled,
        borderColor = sectionBorder,
        textColor = TextPrimary,
        placeholderColor = mutedText,
        containerColor = whiteBg
    )

    if (passwordsMatch) {
        Spacer(Modifier.height(tokens.extraPadding * 0.5f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.4f)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = complete_button_bg,
                modifier = Modifier.size(tokens.iconSize * 0.85f)
            )
            Text(
                text = "Passwords match.",
                fontSize = tokens.caption,
                fontWeight = FontWeight.Medium,
                color = greentext
            )
        }
    }

    Spacer(Modifier.height(tokens.screenPadding * 1.2f))
    HorizontalDivider(color = grey_border)
    Spacer(Modifier.height(tokens.extraPadding))

    // Step Indicator Row
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
    ) {
        Box(
            modifier = Modifier
                .size(tokens.extraPadding * 0.6f)
                .clip(CircleShape)
                .background(complete_button_bg)
        )
        Box(
            modifier = Modifier
                .size(tokens.extraPadding * 0.6f)
                .clip(CircleShape)
                .background(complete_button_bg)
        )
        Box(
            modifier = Modifier
                .size(tokens.extraPadding * 0.6f)
                .clip(CircleShape)
                .background(Primary)
        )
        Box(
            modifier = Modifier
                .size(tokens.extraPadding * 0.6f)
                .clip(CircleShape)
                .background(light_grey)
        )
        Spacer(Modifier.width(tokens.extraPadding * 0.4f))
        Text(
            text = "STEP 3 OF 4",
            fontSize = tokens.label,
            fontFamily = FontFamily.Monospace,
            color = mutedText
        )
    }

    Spacer(Modifier.height(tokens.extraPadding))

    // Cancel + Update Password Footer Buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
    ) {
        OutlinedButton(
            onClick = onCancel,
            enabled = !isLoading,
            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
            border = BorderStroke(1.dp, sectionBorder),
            modifier = Modifier
                .weight(0.42f)
                .height(tokens.buttonHeight)
        ) {
            Text(
                text = "Cancel",
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }

        Button(
            onClick = onSubmit,
            enabled = !isLoading,
            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier
                .weight(0.58f)
                .height(tokens.buttonHeight)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = whiteBg,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(tokens.iconSize)
                )
            } else {
                Text(
                    text = "Update Password",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = whiteBg,
                    maxLines = 1
                )
                Spacer(Modifier.width(tokens.extraPadding * 0.4f))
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

@Composable
private fun PasswordRequirementItem(
    label: String,
    isMet: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tokens.iconSize)
                .clip(CircleShape)
                .background(if (isMet) greenBg else light_grey),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMet) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (isMet) greentext else mutedText,
                modifier = Modifier.size(tokens.iconSize * 0.65f)
            )
        }
        Spacer(Modifier.width(tokens.extraPadding * 0.8f))
        Text(
            text = label,
            fontSize = tokens.caption,
            fontWeight = FontWeight.Normal,
            color = if (isMet) TextPrimary else TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TwoFactorSetupWizardSection(
    state: TwoFactorSetupUiState,
    userEmail: String,
    isFinishingSetup: Boolean,
    onSelectMethod: (String) -> Unit,
    onStartSetup: (String) -> Unit,
    onBackToChoose: () -> Unit,
    onVerifyCode: (String) -> Unit,
    onClearError: () -> Unit,
    onFinishSetup: () -> Unit,
    onCancelSetup: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var otpInput by rememberSaveable(state.step, state.activeMethod) { mutableStateOf("") }
    var savedConfirmed by rememberSaveable(state.backupCodes) { mutableStateOf(false) }
    var showManualKey by rememberSaveable(state.step) { mutableStateOf(false) }
    var totpSecondsLeft by remember {
        mutableIntStateOf(30 - ((System.currentTimeMillis() / 1000L) % 30).toInt())
    }

    // Live 30s TOTP countdown timer while verifying authenticator code
    LaunchedEffect(state.step, state.activeMethod) {
        if (state.step == TwoFactorSetupStep.VERIFY && state.activeMethod == "authenticator") {
            while (true) {
                totpSecondsLeft = 30 - ((System.currentTimeMillis() / 1000L) % 30).toInt()
                delay(1000L.milliseconds)
            }
        }
    }

    // Complete login setup automatically if 2FA status check shows it is already enabled
    LaunchedEffect(state.step) {
        if (state.step == TwoFactorSetupStep.ALREADY_ENABLED) {
            onFinishSetup()
        }
    }

    when (state.step) {
        TwoFactorSetupStep.LOADING, TwoFactorSetupStep.ALREADY_ENABLED -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = tokens.screenPadding * 2f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        }

        TwoFactorSetupStep.CHOOSE -> {
            TwoFactorHeaderBlock(
                title = "Secure Your Account",
                subtitle = "Choose how you want to verify your identity when you sign in to your CUSO account.",
                icon = Icons.Outlined.Shield,
                onClose = onCancelSetup
            )

            Spacer(Modifier.height(tokens.screenPadding))

            TwoFactorMethodCard(
                title = "Authenticator App",
                subtitle = "Use Google Authenticator, Microsoft Authenticator, or another compatible app to generate secure one-time verification codes.",
                badgeText = "Recommended",
                emailPillText = null,
                icon = Icons.Default.Smartphone,
                isSelected = state.selectedMethod == "authenticator",
                onClick = { onSelectMethod("authenticator") }
            )

            Spacer(Modifier.height(tokens.extraPadding))

            TwoFactorMethodCard(
                title = "Email Code",
                subtitle = "Receive a 6-digit confirmation code delivered to your verified inbox whenever access is requested.",
                badgeText = null,
                emailPillText = userEmail.takeIf { it.isNotBlank() },
                icon = Icons.Default.MailOutline,
                isSelected = state.selectedMethod == "otp",
                onClick = { onSelectMethod("otp") }
            )

            if (!state.errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(tokens.extraPadding))
                Text(
                    text = state.errorMessage,
                    fontSize = tokens.caption,
                    color = redText
                )
            }

            Spacer(Modifier.height(tokens.screenPadding * 1.2f))
            HorizontalDivider(color = grey_border)
            Spacer(Modifier.height(tokens.extraPadding))

            // Step indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.extraPadding * 0.6f)
                        .clip(CircleShape)
                        .background(complete_button_bg)
                )
                Spacer(Modifier.width(tokens.extraPadding * 0.4f))
                Text(
                    text = "STEP 1 OF 3",
                    fontSize = tokens.label,
                    fontFamily = FontFamily.Monospace,
                    color = mutedText
                )
            }

            Spacer(Modifier.height(tokens.extraPadding))

            // Cancel + Continue Footer Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                OutlinedButton(
                    onClick = onCancelSetup,
                    enabled = !state.isBusy,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                    border = BorderStroke(1.dp, sectionBorder),
                    modifier = Modifier
                        .weight(0.38f)
                        .height(tokens.buttonHeight)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                Button(
                    onClick = { onStartSetup(state.selectedMethod) },
                    enabled = !state.isBusy,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    modifier = Modifier
                        .weight(0.62f)
                        .height(tokens.buttonHeight)
                ) {
                    if (state.isBusy) {
                        CircularProgressIndicator(
                            color = whiteBg,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    } else {
                        Text(
                            text = if (state.selectedMethod == "authenticator") {
                                "Continue to QR Setup"
                            } else {
                                "Continue to Email Code"
                            },
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(tokens.extraPadding * 0.4f))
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

        TwoFactorSetupStep.VERIFY -> {
            val isAuthenticator = state.activeMethod == "authenticator"

            TwoFactorHeaderBlock(
                title = if (isAuthenticator) "Scan the QR Code" else "Enter Verification Code",
                subtitle = if (isAuthenticator) {
                    "Connect your authenticator app to securely verify your CUSO account."
                } else {
                    "Enter the 6-digit confirmation code we sent to your registered email."
                },
                icon = if (isAuthenticator) Icons.Default.QrCode2 else Icons.Default.MailOutline,
                onClose = {
                    if (!state.isBusy) onBackToChoose()
                }
            )

            Spacer(Modifier.height(tokens.screenPadding))

            // Info Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                color = primary_light.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, light_blue_border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.extraPadding * 1.1f),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Spacer(Modifier.width(tokens.extraPadding * 0.8f))
                    Text(
                        text = if (isAuthenticator) {
                            buildAnnotatedString {
                                append("Open ")
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TextPrimary)) {
                                    append("Google Authenticator")
                                }
                                append(", ")
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TextPrimary)) {
                                    append("Microsoft Authenticator")
                                }
                                append(", or another compatible app and scan the code below.")
                            }
                        } else {
                            buildAnnotatedString {
                                append(
                                    state.infoMessage ?: "Check your inbox. The verification code is valid for 10 minutes."
                                )
                            }
                        },
                        fontSize = tokens.caption,
                        color = TextSecondary
                    )
                }
            }

            if (isAuthenticator && !state.initiateData?.otpauthUrl.isNullOrBlank()) {
                val otpauthUrl = state.initiateData.otpauthUrl
                val qrBitmap = remember(otpauthUrl) {
                    generateQrCodeBitmap(otpauthUrl, 512)
                }

                Spacer(Modifier.height(tokens.screenPadding))

                if (qrBitmap != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                        color = whiteBg,
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(tokens.screenPadding),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Two-factor QR code",
                                modifier = Modifier.size(tokens.imageDp * 2.8f)
                            )
                            Spacer(Modifier.height(tokens.extraPadding * 0.8f))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = mutedText,
                                    modifier = Modifier.size(tokens.iconSize * 0.85f)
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

                val secret = state.initiateData.secret.orEmpty()
                if (secret.isNotBlank()) {
                    Spacer(Modifier.height(tokens.extraPadding))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        color = whiteBg,
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showManualKey = !showManualKey }
                                    .padding(tokens.extraPadding * 1.1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.7f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = null,
                                        tint = mutedText,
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
                                    tint = mutedText,
                                    modifier = Modifier.size(tokens.iconSize)
                                )
                            }

                            if (showManualKey) {
                                HorizontalDivider(color = grey_border)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Primary_background)
                                        .padding(tokens.extraPadding * 1.1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = secret,
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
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

            Spacer(Modifier.height(tokens.screenPadding))

            Text(
                text = "VERIFICATION CODE",
                fontSize = tokens.label,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
            Spacer(Modifier.height(tokens.extraPadding * 0.3f))
            Text(
                text = if (isAuthenticator) {
                    "Enter the 6-digit code generated by your authenticator app."
                } else {
                    "Enter the 6-digit code from your email."
                },
                fontSize = tokens.caption,
                color = TextSecondary
            )

            Spacer(Modifier.height(tokens.extraPadding))

            SplitOtpCodeInput(
                code = otpInput,
                onCodeChange = { next ->
                    otpInput = next
                    onClearError()
                },
                isError = !state.errorMessage.isNullOrBlank(),
                enabled = !state.isBusy
            )

            if (!state.errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(tokens.extraPadding * 0.5f))
                Text(
                    text = state.errorMessage,
                    fontSize = tokens.caption,
                    color = redText
                )
            }

            Spacer(Modifier.height(tokens.extraPadding * 0.8f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto-advancing cursor enabled. Paste supported.",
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
                        modifier = Modifier.clickable(enabled = !state.isBusy) {
                            onStartSetup("otp")
                        }
                    )
                }
            }

            Spacer(Modifier.height(tokens.screenPadding * 1.2f))
            HorizontalDivider(color = grey_border)
            Spacer(Modifier.height(tokens.extraPadding))

            // Cancel + Verify & Enable Footer Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                OutlinedButton(
                    onClick = onBackToChoose,
                    enabled = !state.isBusy,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                    border = BorderStroke(1.dp, sectionBorder),
                    modifier = Modifier
                        .weight(0.38f)
                        .height(tokens.buttonHeight)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                Button(
                    onClick = { onVerifyCode(otpInput) },
                    enabled = otpInput.length == 6 && !state.isBusy,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        disabledContainerColor = Primary.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .weight(0.62f)
                        .height(tokens.buttonHeight)
                ) {
                    if (state.isBusy) {
                        CircularProgressIndicator(
                            color = whiteBg,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                        Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                        Text(
                            text = "Verify & Enable",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        TwoFactorSetupStep.BACKUP_CODES -> {
            TwoFactorHeaderBlock(
                title = "Save Your Backup Codes",
                subtitle = "Save these one-time backup codes in a safe place. They will not be shown again.",
                icon = Icons.Outlined.Shield,
                onClose = onCancelSetup
            )

            Spacer(Modifier.height(tokens.screenPadding))

            val rows = remember(state.backupCodes) { state.backupCodes.chunked(2) }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
            ) {
                rows.forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                    ) {
                        pair.forEachIndexed { colIdx, codeItem ->
                            val itemNumber = rowIdx * 2 + colIdx + 1
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                color = Primary_background,
                                border = BorderStroke(1.dp, sectionBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = tokens.extraPadding,
                                        vertical = tokens.extraPadding * 0.7f
                                    ),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = String.format(Locale.ENGLISH, "%02d", itemNumber),
                                        fontSize = tokens.label,
                                        color = mutedText
                                    )
                                    Text(
                                        text = codeItem,
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = FontFamily.Monospace,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(tokens.screenPadding))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.buttonHeight)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                        .clickable {
                            clipboard.setText(AnnotatedString(state.backupCodes.joinToString("\n")))
                            DynamicIslandManager.showSuccess("Backup codes copied")
                        },
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy backup codes",
                            tint = TextSecondary,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                        Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                        Text(
                            text = "Copy Codes",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.buttonHeight)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                        .clickable {
                            coroutineScope.launch {
                                downloadBackupCodesToDownloads(context, state.backupCodes)
                            }
                        },
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download backup codes",
                            tint = TextSecondary,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                        Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                        Text(
                            text = "Download (.txt)",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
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
                Spacer(Modifier.width(tokens.extraPadding * 0.6f))
                Text(
                    text = "I have saved my backup codes in a safe place.",
                    fontSize = tokens.caption,
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(tokens.screenPadding))

            AppButton(
                text = "Finish Setup",
                onClick = onFinishSetup,
                isLoading = isFinishingSetup,
                enabled = savedConfirmed && !isFinishingSetup,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SplitOtpCodeInput(
    code: String,
    onCodeChange: (String) -> Unit,
    isError: Boolean,
    enabled: Boolean
) {
    val tokens = LocalAppTokens.current
    var isFocused by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Visual 6-box layout with hyphen separator between box 3 and 4
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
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
                val boxBorderColor = when {
                    isError -> redText
                    isActiveBox || charStr.isNotEmpty() -> Primary
                    else -> sectionBorder
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.otpBoxSize)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                        .background(whiteBg)
                        .border(
                            width = if (isActiveBox) 2.dp else 1.dp,
                            color = boxBorderColor,
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = charStr,
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )
                }
            }
        }

        // Transparent BasicTextField overlay for native cursor advance, backspace, and paste
        BasicTextField(
            value = code,
            onValueChange = { raw ->
                val digitsOnly = raw.filter { it.isDigit() }.take(6)
                onCodeChange(digitsOnly)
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

@Composable
private fun TwoFactorHeaderBlock(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Outlined.Shield,
    onClose: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tokens.fieldHeight)
                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                .background(primary_light),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Primary,
                modifier = Modifier.size(tokens.iconSize)
            )
        }

        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = close_color,
            modifier = Modifier
                .size(tokens.iconSize * 1.15f)
                .clickable { onClose() }
        )
    }

    Spacer(Modifier.height(tokens.extraPadding * 1.2f))

    Text(
        text = title,
        fontSize = tokens.h2,
        fontWeight = FontWeight.SemiBold,
        color = title_color
    )
    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
    Text(
        text = subtitle,
        fontSize = tokens.bodySmall,
        color = TextSecondary
    )
}

@Composable
private fun TwoFactorMethodCard(
    title: String,
    subtitle: String,
    badgeText: String?,
    emailPillText: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
        color = whiteBg,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) Primary else sectionBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.extraPadding * 1.2f),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(tokens.fieldHeight * 0.9f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.55f))
                    .background(if (isSelected) primary_light else Primary_background),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) Primary else TextSecondary,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }

            Spacer(Modifier.width(tokens.extraPadding))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )

                    AppRadioButton(
                        selected = isSelected,
                        onClick = onClick
                    )
                }

                if (!badgeText.isNullOrBlank()) {
                    Spacer(Modifier.height(tokens.extraPadding * 0.35f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(greenBg)
                            .border(1.dp, greentext.copy(alpha = 0.25f), RoundedCornerShape(50))
                            .padding(
                                horizontal = tokens.extraPadding * 0.7f,
                                vertical = tokens.extraPadding * 0.2f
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
                    Spacer(Modifier.height(tokens.extraPadding * 0.35f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                            .background(Primary_background)
                            .padding(
                                horizontal = tokens.extraPadding * 0.6f,
                                vertical = tokens.extraPadding * 0.2f
                            )
                    ) {
                        Text(
                            text = emailPillText,
                            fontSize = tokens.caption,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(tokens.extraPadding * 0.5f))
                Text(
                    text = subtitle,
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }
        }
    }
}

private fun generateQrCodeBitmap(content: String, sizePx: Int): Bitmap? {
    return try {
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bitmap = createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        val white = android.graphics.Color.WHITE
        val dark = android.graphics.Color.BLACK
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap[x, y] = if (bitMatrix[x, y]) dark else white
            }
        }
        bitmap
    } catch (_: Exception) {
        null
    }
}

private suspend fun downloadBackupCodesToDownloads(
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