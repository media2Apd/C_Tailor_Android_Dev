package com.cuso.tailor.view.home.subscriptions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.cuso.tailor.view.home.DatabaseEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.permission.PlanFeatureModuleGroup
import com.cuso.tailor.model.permission.PlanLimitsData
import com.cuso.tailor.ui.theme.BluePrimary
import com.cuso.tailor.ui.theme.BorderGray
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.darkPurple
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.PanelBg
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.redBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.composable.toTitleCase
import com.cuso.tailor.viewmodel.PermissionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
@Composable
fun CurrentPlanScreen(
    permissionViewModel: PermissionViewModel = hiltViewModel(),
    onClose: () -> Unit,
    onManagePayment: () -> Unit = {},
    onCancelSubscription: () -> Unit = {},
    onUpgradePlan: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var portalName by remember { mutableStateOf("") }
    var isNavigating by remember { mutableStateOf(false) }

    val customTabsIntent = remember {
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isNavigating = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(isNavigating) {
        if (isNavigating) {
            delay(3000)
            isNavigating = false
        }
    }

    val planLimits by permissionViewModel.planLimits.collectAsStateWithLifecycle()
    val includedModules by permissionViewModel.includedPlanModules.collectAsStateWithLifecycle()
    val isLoading by permissionViewModel.isLoadingPlanLimits.collectAsStateWithLifecycle()
    val errorMessage by permissionViewModel.planLimitsError.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        permissionViewModel.fetchPlanLimitsAndModules(forceRefreshModules = true)

        // Load portalName on IO dispatcher and assign Compose state on Main thread
        val loadedPortal = withContext(Dispatchers.IO) {
            try {
                val db = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    DatabaseEntryPoint::class.java
                ).appDatabase()
                val cursor = db.openHelper.readableDatabase.query("SELECT portalName FROM settings LIMIT 1")
                cursor.use {
                    if (it.moveToFirst()) {
                        val colIndex = it.getColumnIndex("portalName")
                        if (colIndex != -1) it.getString(colIndex).orEmpty() else ""
                    } else {
                        ""
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
        portalName = loadedPortal
    }

    val targetPortal = portalName.trim().trim('/')
    val encodedPortal = if (targetPortal.isNotEmpty()) Uri.encode(targetPortal) else ""
    val pricingUrl = if (encodedPortal.isNotEmpty()) {
//        "https://tailor.cuso.in/$encodedPortal/home/settings/pricing"
        "http://192.168.88.14/$encodedPortal/home/settings/pricing"
    } else {
//        "https://tailor.cuso.in/home/settings/pricing"
        "http://192.168.88.14/home/settings/pricing"
    }
    val billingUrl = if (encodedPortal.isNotEmpty()) {
//        "https://tailor.cuso.in/$encodedPortal/home/settings/billing"
        "http://192.168.88.14/$encodedPortal/home/settings/billing"
    } else {
//        "https://tailor.cuso.in/home/settings/billing"
        "http://192.168.88.14/home/settings/billing"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        TitleBar(
            title = "Current Plan",
            onClose = onClose
        )

        HorizontalDivider(color = grey_border, thickness = 1.dp)

        when {
            isLoading && planLimits == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }

            planLimits == null && errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(tokens.screenPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = redText,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                permissionViewModel.fetchPlanLimitsAndModules(forceRefreshModules = true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                            modifier = Modifier.height(tokens.buttonHeight)
                        ) {
                            Text(
                                text = "Retry",
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = whiteBg
                            )
                        }
                    }
                }
            }

            planLimits != null -> {
                CurrentPlanContent(
                    data = planLimits!!,
                    includedModules = includedModules,
                    onManagePayment = {
                        if (!isNavigating) {
                            isNavigating = true
                            openExternalPortalUrl(context, pricingUrl, customTabsIntent) {
                                isNavigating = false
                            }
                            onManagePayment()
                        }
                    },
                    onCancelSubscription = {
                        if (!isNavigating) {
                            isNavigating = true
                            openExternalPortalUrl(context, billingUrl, customTabsIntent) {
                                isNavigating = false
                            }
                            onCancelSubscription()
                        }
                    },
                    onUpgradePlan = {
                        if (!isNavigating) {
                            isNavigating = true
                            openExternalPortalUrl(context, pricingUrl, customTabsIntent) {
                                isNavigating = false
                            }
                            onUpgradePlan()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CurrentPlanContent(
    data: PlanLimitsData,
    includedModules: List<PlanFeatureModuleGroup>,
    onManagePayment: () -> Unit,
    onCancelSubscription: () -> Unit,
    onUpgradePlan: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val subscription = data.subscription
    val limits = data.limits
    val usage = data.usage

    val isTrialing = subscription?.status.equals("trialing", ignoreCase = true)
    val isActiveStatus = subscription?.status.equals("active", ignoreCase = true) || isTrialing
    val planCodeText = subscription?.planCode ?: data.activePlanCode ?: "-"
    val planTitleText = (subscription?.planName ?: planCodeText).uppercase()
    val billingPeriodText = subscription?.billingPeriod?.toTitleCase().orEmpty().ifBlank { "-" }
    val startDateText = formatPlanDate(subscription?.startDate)
    val endDateText = formatPlanDate(subscription?.endDate)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(tokens.screenPadding)
    ) {
        // 1. Hero Subscription Card + 2x2 Subscription Metadata Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
            ) {
                CurrentPlanHeroCard(
                    planTitle = planTitleText,
                    status = subscription?.status.orEmpty(),
                    isTrialing = isTrialing,
                    isActiveStatus = isActiveStatus,
                    billingPeriod = billingPeriodText,
                    currency = subscription?.currency.orEmpty(),
                    gateway = subscription?.gatewayUsed?.toTitleCase().orEmpty(),
                    endDateText = endDateText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    PlanInfoTile(
                        label = "PLAN CODE",
                        value = planCodeText,
                        modifier = Modifier.weight(1f)
                    )
                    PlanInfoTile(
                        label = "BILLING CYCLE",
                        value = billingPeriodText,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    PlanInfoTile(
                        label = "START DATE",
                        value = startDateText,
                        modifier = Modifier.weight(1f)
                    )
                    PlanInfoTile(
                        label = if (isTrialing) "TRIAL ENDS" else "RENEWAL DATE",
                        value = endDateText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Plan Limits Section (from /api/plans/limits)
        if (limits != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = whiteBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding)
                    ) {
                        Text(
                            text = "Plan Limits",
                            fontSize = tokens.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )

                        Spacer(modifier = Modifier.height(tokens.extraPadding))

                        val limitRows = listOf(
                            "Users" to formatUsageLimit(usage?.users, limits.userLimit),
                            "Branches" to formatUsageLimit(usage?.branches, limits.branchLimit),
                            "Employees" to formatUsageLimit(usage?.employees, limits.employeeLimit),
                            "Storage" to formatStorageLimit(usage?.storageBytes, limits.storageLimitBytes),
                            "Orders / month" to formatUsageLimit(usage?.monthlyOrders, limits.orderLimit)
                        )

                        limitRows.forEachIndexed { index, (label, value) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = tokens.extraPadding * 0.9f),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    fontSize = tokens.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = value,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            }
                            if (index != limitRows.lastIndex) {
                                HorizontalDivider(color = grey_border, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }

        // 3. Included Features Section (from /api/common/plan-setups/customer/my-plan-modules)
        if (includedModules.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = whiteBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Text(
                            text = "Included Features",
                            fontSize = tokens.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = title_color
                        )

                        includedModules.forEach { group ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                            ) {
                                Text(
                                    text = group.moduleTitle,
                                    fontSize = tokens.label,
                                    fontWeight = FontWeight.SemiBold,
                                    color = mutedText
                                )

                                group.features.forEach { featureLabel ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.8f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = greentext,
                                            modifier = Modifier.size(tokens.iconSize * 0.85f)
                                        )
                                        Text(
                                            text = featureLabel,
                                            fontSize = tokens.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Subscription Summary & Actions Section (all values from /api/plans/limits)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = whiteBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    Text(
                        text = "Subscription Details",
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color
                    )

                    SummaryRow(
                        label = "Status",
                        value = subscription?.status?.toTitleCase().orEmpty().ifBlank { "-" }
                    )
                    SummaryRow(
                        label = "Currency",
                        value = subscription?.currency?.uppercase().orEmpty().ifBlank { "-" }
                    )
                    SummaryRow(
                        label = "Payment Gateway",
                        value = subscription?.gatewayUsed?.toTitleCase().orEmpty().ifBlank { "-" }
                    )
                    SummaryRow(
                        label = "Tracked Storage Assets",
                        value = formatNumber(usage?.trackedStorageAssets ?: 0)
                    )

//                    HorizontalDivider(color = sectionBorder, thickness = 1.dp)
//
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "Unlocked Modules",
//                            fontSize = tokens.bodyMedium,
//                            fontWeight = FontWeight.SemiBold,
//                            color = TextPrimary
//                        )
//                        Text(
//                            text = "${data.unlockedModules.size}",
//                            fontSize = tokens.bodyLarge,
//                            fontWeight = FontWeight.SemiBold,
//                            color = Primary
//                        )
//                    }

                    Spacer(modifier = Modifier.height(tokens.extraPadding * 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        PlanOutlineButton(
                            text = "Manage Payment",
                            textColor = Primary,
                            borderColor = Primary.copy(alpha = 0.45f),
                            onClick = onManagePayment,
                            modifier = Modifier.weight(1f)
                        )
                        PlanOutlineButton(
                            text = "Cancel Subscription",
                            textColor = redText,
                            borderColor = redText.copy(alpha = 0.55f),
                            onClick = onCancelSubscription,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = onUpgradePlan,
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight * 1.15f)
                    ) {
                        Text(
                            text = "Upgrade Plan",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentPlanHeroCard(
    planTitle: String,
    status: String,
    isTrialing: Boolean,
    isActiveStatus: Boolean,
    billingPeriod: String,
    currency: String,
    gateway: String,
    endDateText: String
) {
    val tokens = LocalAppTokens.current
    val heroGradient = Brush.linearGradient(
        colors = listOf(BluePrimary, Primary, darkPurple)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.cardCornerRadius))
            .background(heroGradient)
            .padding(tokens.cardPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURRENT PLAN",
                    fontSize = tokens.label,
                    fontWeight = FontWeight.SemiBold,
                    color = whiteBg.copy(alpha = 0.85f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isTrialing) {
                        PlanStatusPill(
                            text = "FREE TRIAL",
                            bgColor = whiteBg.copy(alpha = 0.2f),
                            textColor = whiteBg
                        )
                    }

                    val statusBadgeText = if (isActiveStatus) "ACTIVE" else status.uppercase().ifBlank { "-" }
                    PlanStatusPill(
                        text = statusBadgeText,
                        bgColor = if (isActiveStatus) greenBg else yellowBg,
                        textColor = if (isActiveStatus) greentext else yellowText
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.3f)
                ) {
                    Text(
                        text = planTitle,
                        fontSize = tokens.h2,
                        fontWeight = FontWeight.SemiBold,
                        color = whiteBg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (gateway.isNotBlank()) {
                        Text(
                            text = "Managed via $gateway",
                            fontSize = tokens.caption,
                            color = whiteBg.copy(alpha = 0.85f)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (currency.isNotBlank()) {
                        Text(
                            text = currency.uppercase(),
                            fontSize = tokens.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = whiteBg
                        )
                    }
                    Text(
                        text = billingPeriod,
                        fontSize = tokens.caption,
                        color = whiteBg.copy(alpha = 0.85f)
                    )
                }
            }

            HorizontalDivider(
                color = whiteBg.copy(alpha = 0.2f),
                thickness = 1.dp
            )

            val footerText = if (isTrialing) {
                "Billed ${billingPeriod.lowercase()} after trial ends ($endDateText)"
            } else {
                "Billed ${billingPeriod.lowercase()} • Next renewal $endDateText"
            }

            Text(
                text = footerText,
                fontSize = tokens.caption,
                color = whiteBg.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun PlanStatusPill(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(tokens.cardCornerRadius))
            .background(bgColor)
            .padding(
                horizontal = tokens.extraPadding * 0.8f,
                vertical = tokens.extraPadding * 0.25f
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = tokens.label,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun PlanInfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    Surface(
        modifier = modifier,
        color = whiteBg,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.extraPadding * 1.2f, vertical = tokens.extraPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.35f)
        ) {
            Text(
                text = label,
                fontSize = tokens.label,
                fontWeight = FontWeight.Medium,
                color = mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = title_color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = tokens.bodySmall,
            color = TextSecondary
        )
        Text(
            text = value,
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

@Composable
private fun PlanOutlineButton(
    text: String,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = tokens.extraPadding * 0.8f),
        modifier = modifier.height(tokens.buttonHeight)
    ) {
        Text(
            text = text,
            fontSize = tokens.caption,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatPlanDate(isoString: String?): String {
    if (isoString.isNullOrBlank()) return "-"
    return try {
        val cleanDate = isoString.substringBefore(".").substringBefore("Z")
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(cleanDate) ?: return isoString.take(10)
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(date)
    } catch (_: Exception) {
        isoString.take(10)
    }
}

private fun formatNumber(value: Int): String {
    return NumberFormat.getNumberInstance(Locale.US).format(value)
}

private fun formatUsageLimit(used: Int?, limit: Int): String {
    val formattedLimit = formatNumber(limit)
    return if (used != null) {
        "${formatNumber(used)} / $formattedLimit"
    } else {
        formattedLimit
    }
}

private fun formatStorageLimit(usedBytes: Long?, limitBytes: Long): String {
    val limitLabel = formatBytes(limitBytes)
    return if (usedBytes != null) {
        "${formatBytes(usedBytes)} / $limitLabel"
    } else {
        limitLabel
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unitIndex = 0
    while (value >= 1024.0 && unitIndex < units.lastIndex) {
        value /= 1024.0
        unitIndex++
    }
    val rounded = if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
    return "$rounded ${units[unitIndex]}"
}

@Composable
fun TrialExpiredBlockScreen(
    trialEndedDate: String,
    isOwnerOrAdmin: Boolean = true,
    isTrialExpired: Boolean = true,
    isManualPending: Boolean = false,
    isAutoPayFailed: Boolean = false,
    onChoosePlanClick: () -> Unit,
    onLogoutClick: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current

    // Block hardware back press so user cannot bypass the subscription guard screen
    BackHandler(enabled = true) { }

    val formattedEndDate = trialEndedDate.ifBlank { "-" }

    // Resolve guard headline and description based on role and subscription state
    val headlineText = when {
        isManualPending -> "Payment Verification Pending"
        !isOwnerOrAdmin -> "Subscription Inactive"
        isTrialExpired -> "Your Free Trial Has Expired"
        else -> "Workspace Access Locked"
    }

    val descriptionText = when {
        isManualPending ->
            "Your direct account has been provisioned. We are currently verifying your offline/bank payment. Workspace modules will activate automatically once confirmed."
        !isOwnerOrAdmin && isTrialExpired ->
            "Your organization's 14-day free trial has ended. Access to workshop modules is restricted until payment is completed."
        !isOwnerOrAdmin ->
            "Your organization does not have an active subscription plan right now. Access to workshop modules is restricted."
        isTrialExpired && isAutoPayFailed ->
            "Your 14-day free trial ended and auto-pay could not be completed. Select a plan and complete payment to unlock your workspace."
        isTrialExpired ->
            "Your 14-day free trial has ended and auto-pay is inactive. Choose a plan and complete payment to continue — all your data is safely preserved."
        else ->
            "Your workspace requires an active subscription to access and manage core ERP modules (Tailoring Operations, Sales, Measurements, and Inventory)."
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = whiteBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = tokens.screenPadding * 1.5f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Red lock icon badge
                Box(
                    modifier = Modifier
                        .size(tokens.imageDp * 0.9f)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius))
                        .background(redBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = headlineText,
                        tint = redText,
                        modifier = Modifier.size(tokens.iconSize * 1.4f)
                    )
                }

                Spacer(modifier = Modifier.height(tokens.screenPadding))

                // Trial ended pill shown only when free trial has expired and not awaiting manual payment
                if (isTrialExpired && !isManualPending) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 2f))
                            .background(redBg)
                            .padding(
                                horizontal = tokens.extraPadding * 1.2f,
                                vertical = tokens.extraPadding * 0.4f
                            )
                    ) {
                        Text(
                            text = "14-DAY FREE TRIAL ENDED",
                            fontSize = tokens.label,
                            fontWeight = FontWeight.SemiBold,
                            color = redText,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(tokens.extraPadding * 1.2f))
                }

                Text(
                    text = headlineText,
                    fontSize = tokens.h1,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(tokens.extraPadding))

                Text(
                    text = descriptionText,
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(tokens.screenPadding))

                if (isOwnerOrAdmin && isTrialExpired && !isManualPending && formattedEndDate != "-") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 2f))
                            .background(redBg)
                            .padding(
                                horizontal = tokens.extraPadding * 1.4f,
                                vertical = tokens.extraPadding * 0.5f
                            )
                    ) {
                        Text(
                            text = "Trial ended on $formattedEndDate",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.Medium,
                            color = redText,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(tokens.screenPadding * 1.4f))
                }

                // Preserved workflow highlights or admin/verification guidance card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = PanelBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 1.1f)
                    ) {
                        when {
                            isManualPending -> {
                                TrialFeatureHighlightRow(
                                    "Invoice is issued. If you have already transferred funds, please notify your Super Admin to mark it as Paid."
                                )
                            }
                            !isOwnerOrAdmin -> {
                                TrialFeatureHighlightRow(
                                    "Please contact your Workspace Admin or Owner to activate or renew the subscription plan."
                                )
                            }
                            else -> {
                                TrialFeatureHighlightRow("Full Stitching & Tailoring Operations Workflow")
                                TrialFeatureHighlightRow("Customer Measurements & Order Tracking")
                                TrialFeatureHighlightRow("GST Invoices, Billing, and Financial Analytics")
                            }
                        }
                    }
                }
            }

            // Sticky bottom CTA button
            HorizontalDivider(color = sectionBorder, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(whiteBg)
                    .padding(horizontal = tokens.screenPadding, vertical = tokens.extraPadding * 1.2f)
            ) {
                if (isManualPending || !isOwnerOrAdmin) {
                    Button(
                        onClick = onLogoutClick,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = whiteBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight * 1.15f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Spacer(modifier = Modifier.width(tokens.extraPadding * 0.8f))
                        Text(
                            text = "Log Out",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg
                        )
                    }
                } else {
                    Button(
                        onClick = onChoosePlanClick,
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = whiteBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tokens.buttonHeight * 1.15f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreditCard,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Spacer(modifier = Modifier.width(tokens.extraPadding * 0.8f))
                        Text(
                            text = if (isTrialExpired) "Choose a Plan & Pay Now" else "Choose a Plan & Unlock Workspace",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = whiteBg
                        )
                        Spacer(modifier = Modifier.width(tokens.extraPadding * 0.8f))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize * 0.9f)
                        )
                    }
                }
            }
            }

            // Top-right close icon button to log out and redirect to the login screen
            IconButton(
                onClick = onLogoutClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = tokens.extraPadding * 0.5f, end = tokens.screenPadding * 0.75f)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Back to login",
                    tint = mutedText,
                    modifier = Modifier.size(tokens.iconSize * 1.15f)
                )
            }
        }
    }
}

@Composable
private fun TrialFeatureHighlightRow(text: String) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = greentext,
            modifier = Modifier.size(tokens.iconSize)
        )
        Text(
            text = text,
            fontSize = tokens.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Formats an ISO date string into "d MMM yyyy" for the trial expiration banner.
 */
fun formatTrialEndDate(isoString: String?): String = formatPlanDate(isoString)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Opens the web portal pricing or billing URL in an in-app Chrome Custom Tab,
 * falling back to the default browser if Custom Tabs are unavailable.
 */
private fun openExternalPortalUrl(
    context: Context,
    url: String,
    customTabsIntent: CustomTabsIntent,
    onFailure: () -> Unit = {}
) {
    val uri = url.toUri()
    val activity = context.findActivity()
    try {
        if (activity != null) {
            customTabsIntent.launchUrl(activity, uri)
        } else {
            val newTaskIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build().apply {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            newTaskIntent.launchUrl(context, uri)
        }
    } catch (_: Exception) {
        try {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                if (activity == null) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            (activity ?: context).startActivity(fallbackIntent)
        } catch (_: Exception) {
            onFailure()
            Toast.makeText(
                context.applicationContext,
                "No browser app found to open this page",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}