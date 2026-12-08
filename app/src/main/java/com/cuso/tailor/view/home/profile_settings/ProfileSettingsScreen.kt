@file:Suppress("UNUSED_PARAMETER", "AssignedValueIsNeverRead", "VariableNeverRead", "DEPRECATION", "unusedVariable")

package com.cuso.tailor.view.home.profile_settings

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.orangeBg
import com.cuso.tailor.ui.theme.orangeText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.view.composable.DeleteModel
import com.cuso.tailor.view.composable.LogoutConfirmDialog
import com.cuso.tailor.view.composable.FormLabel
import com.cuso.tailor.view.composable.FormPasswordField
import com.cuso.tailor.view.composable.FormTextField
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.Authenticate
import com.cuso.tailor.viewmodel.PermissionViewModel
import com.cuso.tailor.R
import com.cuso.tailor.view.composable.PhoneInputField

private data class ProfileMenuItem(
    val icon: Int,
    val iconBg: Color,
    val iconTint: Color,
    val title: String,
    val subtitle: String,
    val titleColor: Color = title_color,
    val chevronTint: Color = TextSecondary,
    val onClick: () -> Unit
)

@Suppress("UNUSED_PARAMETER")
@SuppressLint("ContextCastToActivity")
@Composable
fun ProfileSettingsScreen(
    onClose: () -> Unit,
    onGoToProfile: () -> Unit = {},
    onOrganizationSetup: () -> Unit = {},
    onBranchManagement: () -> Unit = {},
    onDepartment: () -> Unit = {},
    onTeams: () -> Unit = {},
    onDesignation: () -> Unit = {},
    onGarmentType: () -> Unit = {},
    onGarmentPricing: () -> Unit = {},
    onMarketing: () -> Unit = {},
    onFinance: () -> Unit = {},
    onInventory: () -> Unit = {},
    onLogistics: () -> Unit = {},
    onServices: () -> Unit = {},
    onHR: () -> Unit = {},
    onIT: () -> Unit = {},
    onLegal: () -> Unit = {},
    onSecurity: () -> Unit = {},
    onReports: () -> Unit = {},
    onHelpSupport: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val authViewModel: Authenticate = hiltViewModel(
        LocalContext.current as ComponentActivity
    )
    val userProfileViewModel: PermissionViewModel = hiltViewModel()
    val userEntity by authViewModel.user.collectAsStateWithLifecycle()
    val profileData by userProfileViewModel.profile.collectAsStateWithLifecycle()
    val isUpdatingProfile by userProfileViewModel.isUpdatingProfile.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        userProfileViewModel.fetchUserProfile()
    }

    val firstName = profileData?.firstName?.takeIf { it.isNotBlank() } ?: userEntity?.firstName.orEmpty()
    val lastName = profileData?.lastName?.takeIf { it.isNotBlank() } ?: userEntity?.lastName.orEmpty()
    val fullName = "$firstName $lastName".trim().ifBlank { "User" }
    val email = profileData?.email?.takeIf { it.isNotBlank() } ?: userEntity?.email.orEmpty()
    val role = (profileData?.role?.takeIf { it.isNotBlank() } ?: userEntity?.role.orEmpty())
        .replaceFirstChar { it.uppercase() }
    val designation = profileData?.designation.orEmpty()
    val department = profileData?.department.orEmpty()
    val branch = profileData?.branch.orEmpty()
    val profilePicture = userEntity?.profilePicture
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Clean role string fallback for display
    val displayRole = role.ifBlank { "User" }

    val menuItems = listOf(
        ProfileMenuItem(
            icon = R.drawable.ic_person,
            iconBg = primary_light,
            iconTint = Primary,
            title = "Edit Profile",
            subtitle = "Personal details, email, and mobile number",
            onClick = onGoToProfile
        ),
        ProfileMenuItem(
            icon = R.drawable.security,
            iconBg = primary_light,
            iconTint = Primary,
            title = "Security",
            subtitle = "Password and account protection",
            onClick = onSecurity
        ),
        ProfileMenuItem(
            icon = R.drawable.ic_helpdesk,
            iconBg = primary_light,
            iconTint = Primary,
            title = "Help & Support",
            subtitle = "FAQs, contact support, and documentation",
            onClick = onHelpSupport
        ),
        ProfileMenuItem(
            icon = R.drawable.services,
            iconBg = primary_light,
            iconTint = Primary,
            title = "All Settings",
            subtitle = "Preferences, notifications, and branch defaults",
            onClick = onOrganizationSetup
        ),
        ProfileMenuItem(
            icon = R.drawable.ic_logout,
            iconBg = redBg,
            iconTint = redText,
            title = "Log Out",
            subtitle = "Sign out of your CUSO account",
            titleColor = redText,
            chevronTint = redText,
            onClick = { showLogoutDialog = true }   // <- onLogout ku badhila idhu
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        TitleBar(
            title = "Profile Settings",
            onClose = onClose
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = tokens.screenPadding,
                vertical = tokens.extraPadding
            ),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.2f)
        ) {
            // User profile summary card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.cardPadding * 0.9f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!profilePicture.isNullOrBlank()) {
                            AsyncImage(
                                model = profilePicture,
                                contentDescription = "Profile picture",
                                modifier = Modifier
                                    .size(tokens.imageDp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(tokens.imageDp)
                                    .clip(CircleShape)
                                    .background(Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = buildString {
                                        firstName.firstOrNull()?.let { append(it.uppercaseChar()) }
                                        lastName.firstOrNull()?.let { append(it.uppercaseChar()) }
                                    }.ifBlank { "U" },
                                    color = whiteBg,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = tokens.bodyLarge
                                )
                            }
                        }

                        Spacer(Modifier.width(tokens.screenPadding))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.25f)
                        ) {
                            // Full Name as Title
                            Text(
                                text = fullName,
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color,
                                maxLines = 1,
                                lineHeight = 18.sp,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Role below Name
                            Text(
                                text = displayRole,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                maxLines = 1,
                                lineHeight = 18.sp,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Email below Role
                            if (email.isNotBlank()) {
                                Text(
                                    text = email,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    lineHeight = 18.sp,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Individual menu cards
            items(menuItems.size) { index ->
                val item = menuItems[index]
                ProfileMenuCard(item = item)
            }

            item {
                Spacer(Modifier.height(tokens.screenPadding))
            }
        }

        if (showLogoutDialog) {
            LogoutConfirmDialog(
                onDismiss = { showLogoutDialog = false },
                onConfirm = {
                    showLogoutDialog = false
                    onLogout()
                }
            )
        }
    }
}

@Composable
private fun ProfileMenuCard(item: ProfileMenuItem) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.cardCornerRadius))
            .clickable { item.onClick() },
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 1.4f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(tokens.fieldHeight * 1.1f)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                    .background(item.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource( item.icon),
                    contentDescription = item.title,
                    tint = item.iconTint,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }

            Spacer(Modifier.width(tokens.extraPadding * 1.4f))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = item.titleColor,
                    maxLines = 1,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(tokens.extraPadding * 0.25f))
                Text(
                    text = item.subtitle,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(tokens.extraPadding))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = item.chevronTint,
                modifier = Modifier.size(tokens.iconSize)
            )
        }
    }
}

// =========================================================================
// EDIT PROFILE SCREEN
// =========================================================================

@SuppressLint("ContextCastToActivity")
@Composable
fun EditProfileScreen(
    onClose: () -> Unit,
    onSaveChanges: (firstName: String, lastName: String, phone: String) -> Unit = { _, _, _ -> },
    userProfileViewModel: PermissionViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val authViewModel: Authenticate = hiltViewModel(
        LocalContext.current as ComponentActivity
    )
    val userEntity by authViewModel.user.collectAsStateWithLifecycle()
    val profileData by userProfileViewModel.profile.collectAsStateWithLifecycle()
    val isUpdatingProfile by userProfileViewModel.isUpdatingProfile.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        userProfileViewModel.fetchUserProfile()
    }

    val resolvedFirstName = profileData?.firstName?.takeIf { it.isNotBlank() } ?: userEntity?.firstName.orEmpty()
    val resolvedLastName = profileData?.lastName?.takeIf { it.isNotBlank() } ?: userEntity?.lastName.orEmpty()
    val email = profileData?.email?.takeIf { it.isNotBlank() } ?: userEntity?.email.orEmpty()
    val resolvedMobile = profileData?.mobile.orEmpty()

    var firstName by rememberSaveable(resolvedFirstName) {
        mutableStateOf(resolvedFirstName)
    }
    var lastName by rememberSaveable(resolvedLastName) {
        mutableStateOf(resolvedLastName)
    }
    var phoneNumber by rememberSaveable(resolvedMobile) {
        mutableStateOf(resolvedMobile)
    }

    var firstNameError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        TitleBar(
            title = "Edit Profile",
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)
        ) {
            Column {
                FormLabel(text = "First Name")
                FormTextField(
                    value = firstName,
                    onValueChange = {
                        firstName = it
                        firstNameError = null
                    },
                    placeholder = "Enter first name",
                    isError = !firstNameError.isNullOrBlank(),
                    errorMessage = firstNameError,
                    enabled = !isUpdatingProfile,
                    borderColor = sectionBorder,
                    textColor = TextPrimary,
                    placeholderColor = TextSecondary
                )
            }

            Column {
                FormLabel(text = "Last Name")
                FormTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    placeholder = "Enter last name",
                    enabled = !isUpdatingProfile,
                    borderColor = sectionBorder,
                    textColor = TextPrimary,
                    placeholderColor = TextSecondary
                )
            }

            Column {
                FormLabel(text = "Email")
                Text(
                    text = email.ifBlank { "-" },
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(tokens.extraPadding * 0.35f))
                Text(
                    text = "Default login email cannot be changed.",
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }

            Column {
                FormLabel(text = "Phone Number")
//                FormTextField(
//                    value = phoneNumber,
//                    onValueChange = { input ->
//                        phoneNumber = input.filter { it.isDigit() }.take(15)
//                    },
//                    keyboardType = KeyboardType.Phone,
//                    placeholder = "Enter phone number",
//                    enabled = !isUpdatingProfile,
//                    borderColor = sectionBorder,
//                    textColor = TextPrimary,
//                    placeholderColor = TextSecondary
//                )
                PhoneInputField(
                    phoneValue = phoneNumber,
                    onPhoneChange = {input ->
                        phoneNumber = input.filter { it.isDigit() }.take(15)
                    },
                    enabled = !isUpdatingProfile,
                    onCountryChange = { country ->
                        // Optional: Handle country code changes if needed
                    }
                )
            }
        }

        // Sticky bottom action bar
        HorizontalDivider(color = sectionBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(whiteBg)
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 1.2f),
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            OutlinedButton(
                onClick = onClose,
                enabled = !isUpdatingProfile,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                border = BorderStroke(1.dp, sectionBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg),
                modifier = Modifier
                    .weight(1f)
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
                onClick = {
                    if (firstName.isBlank()) {
                        firstNameError = "First name is required"
                        return@Button
                    }
                    val trimmedFirst = firstName.trim()
                    val trimmedLast = lastName.trim()
                    val trimmedPhone = phoneNumber.trim()
                    userProfileViewModel.updateUserProfile(
                        firstName = trimmedFirst,
                        lastName = trimmedLast,
                        mobile = trimmedPhone,
                        onSuccess = { message ->
                            onSaveChanges(trimmedFirst, trimmedLast, trimmedPhone)
                            DynamicIslandManager.showSuccess(message)
                            onClose()
                        },
                        onError = { error ->
                            DynamicIslandManager.showError(error)
                        }
                    )
                },
                enabled = !isUpdatingProfile,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                modifier = Modifier
                    .weight(1f)
                    .height(tokens.buttonHeight)
            ) {
                if (isUpdatingProfile) {
                    CircularProgressIndicator(
                        color = whiteBg,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                } else {
                    Text(
                        text = "Save Changes",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = whiteBg
                    )
                }
            }
        }
    }
}

// =========================================================================
// PROFILE SECURITY SCREEN (PASSWORD & TWO-FACTOR AUTHENTICATION)
// =========================================================================

@Composable
fun ProfileSecurityScreen(
    onClose: () -> Unit,
    onSetup2fa: () -> Unit,
    onPasswordChangedLogout: () -> Unit = {},
    userProfileViewModel: PermissionViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val profileData by userProfileViewModel.profile.collectAsStateWithLifecycle()
    val isDisablingTwoFactor by userProfileViewModel.isDisablingTwoFactor.collectAsStateWithLifecycle()
    val isChangingPassword by userProfileViewModel.isChangingPassword.collectAsStateWithLifecycle()

    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var currentPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var showDisable2faDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        userProfileViewModel.fetchUserProfile()
    }

    val isOwner = profileData?.role?.equals("owner", ignoreCase = true) == true
    val is2faEnabled = profileData?.twoFA?.enabled == true
    val twoFaMethod = profileData?.twoFA?.method

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        TitleBar(
            title = "Security",
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)
        ) {
            // Password & Authentication Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.cardCornerRadius),
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(tokens.cardPadding * 0.85f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Text(
                            text = "Password & Authentication",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )
                    }

                    Spacer(Modifier.height(tokens.extraPadding * 0.5f))

                    Text(
                        text = "Update your password securely or manage your credentials.",
                        fontSize = tokens.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(tokens.extraPadding * 1.4f))

                    FormLabel(text = "Current Password")
                    FormPasswordField(
                        value = currentPassword,
                        onValueChange = {
                            currentPassword = it
                            currentPasswordError = null
                        },
                        placeholder = "Enter current password",
                        isError = !currentPasswordError.isNullOrBlank(),
                        errorMessage = currentPasswordError,
                        enabled = !isChangingPassword,
                        borderColor = sectionBorder,
                        textColor = TextPrimary,
                        placeholderColor = TextSecondary
                    )

                    Spacer(Modifier.height(tokens.extraPadding * 1.2f))

                    FormLabel(text = "New Password")
                    FormPasswordField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            newPasswordError = null
                        },
                        placeholder = "Enter new password",
                        isError = !newPasswordError.isNullOrBlank(),
                        errorMessage = newPasswordError,
                        enabled = !isChangingPassword,
                        borderColor = sectionBorder,
                        textColor = TextPrimary,
                        placeholderColor = TextSecondary
                    )

                    Spacer(Modifier.height(tokens.extraPadding * 1.4f))

                    OutlinedButton(
                        onClick = {
                            var hasError = false
                            if (currentPassword.isBlank()) {
                                currentPasswordError = "Current password is required"
                                hasError = true
                            }
                            if (newPassword.length < 8) {
                                newPasswordError = "New password must be at least 8 characters"
                                hasError = true
                            } else if (newPassword == currentPassword) {
                                newPasswordError = "New password must be different from current password"
                                hasError = true
                            }
                            if (!hasError) {
                                userProfileViewModel.changeUserPassword(
                                    currentPassword = currentPassword,
                                    newPassword = newPassword,
                                    onSuccess = { message ->
                                        currentPassword = ""
                                        newPassword = ""
                                        DynamicIslandManager.showSuccess(message)
                                        onPasswordChangedLogout()
                                    },
                                    onError = { error ->
                                        DynamicIslandManager.showError(error)
                                    }
                                )
                            }
                        },
                        enabled = !isChangingPassword,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                        border = BorderStroke(1.dp, sectionBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight)
                    ) {
                        if (isChangingPassword) {
                            CircularProgressIndicator(
                                color = Primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                        } else {
                            Text(
                                text = "Update Password",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Two-Factor Authentication (2FA) Card
            if (isOwner) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.cardPadding * 0.85f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                            Text(
                                text = "Two-Factor Authentication (2FA)",
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                        }

                        Spacer(Modifier.height(tokens.extraPadding * 0.5f))

                        Text(
                            text = "Protect your owner account with an authenticator app or email verification code.",
                            fontSize = tokens.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(Modifier.height(tokens.extraPadding * 1.4f))

                        // Soft status container
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f),
                            color = primary_light
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.extraPadding * 1.4f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(tokens.fieldHeight * 0.9f)
                                                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                                .background(if (is2faEnabled) greenBg else redBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_mobile),
                                                contentDescription = null,
                                                tint = if (is2faEnabled) greentext else redText,
                                                modifier = Modifier.size(tokens.iconSize)
                                            )
                                        }

                                        Text(
                                            text = if (is2faEnabled) "2FA is Enabled" else "2FA is Not Configured",
                                            fontSize = tokens.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = title_color,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(Modifier.width(tokens.extraPadding * 0.5f))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (is2faEnabled) greenBg else light_grey)
                                            .padding(
                                                horizontal = tokens.extraPadding,
                                                vertical = tokens.extraPadding * 0.3f
                                            )
                                    ) {
                                        Text(
                                            text = if (is2faEnabled) "ENABLED" else "DISABLED",
                                            fontSize = tokens.label,
                                            fontWeight = FontWeight.Medium,
                                            color = if (is2faEnabled) greentext else TextSecondary
                                        )
                                    }
                                }

                                Spacer(Modifier.height(tokens.extraPadding))

                                Text(
                                    text = if (is2faEnabled) {
                                        "Your account is protected with two-factor authentication."
                                    } else {
                                        "We strongly recommend enabling 2FA for your organization owner account."
                                    },
                                    fontSize = tokens.bodySmall,
                                    color = TextSecondary
                                )

                                Spacer(Modifier.height(tokens.extraPadding * 1.4f))

                                if (is2faEnabled) {
                                    OutlinedButton(
                                        onClick = { showDisable2faDialog = true },
                                        enabled = !isDisablingTwoFactor,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                                        border = BorderStroke(1.dp, redText),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = whiteBg,
                                            contentColor = redText
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(tokens.buttonHeight)
                                    ) {
                                        if (isDisablingTwoFactor) {
                                            CircularProgressIndicator(
                                                color = redText,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(tokens.iconSize)
                                            )
                                        } else {
                                            Text(
                                                text = "Disable 2FA",
                                                fontSize = tokens.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = redText
                                            )
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = onSetup2fa,
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(tokens.buttonHeight)
                                    ) {
                                        Text(
                                            text = "Setup 2FA",
                                            fontSize = tokens.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = whiteBg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Confirmation dialog before disabling two-factor authentication
        if (showDisable2faDialog) {
            DeleteModel(
                title = "Disable Two-Factor Authentication",
                message = "Disabling 2FA reduces the security of your owner account. Are you sure you want to continue?",
                checkboxText = "I confirm disabling 2FA",
                cancelText = "Cancel",
                confirmText = "Confirm",
                onDismiss = { showDisable2faDialog = false },
                onDelete = {
                    showDisable2faDialog = false
                    userProfileViewModel.disableTwoFactor(
                        onSuccess = { message ->
                            DynamicIslandManager.showSuccess(message)
                        },
                        onError = { error ->
                            DynamicIslandManager.showError(error)
                        }
                    )
                }
            )
        }
    }
}