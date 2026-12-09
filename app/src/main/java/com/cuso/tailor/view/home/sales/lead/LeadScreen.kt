@file:Suppress(
    "UNUSED_VALUE",
    "unused_variable",
    "SpellCheckingInspection",
    "GrazieInspection",
    "AssignedValueIsNeverRead",
    "VariableNeverRead",
    "unused"
)

package com.cuso.tailor.view.home.sales.lead

import android.annotation.SuppressLint
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.database.entities.LeadEntity
import com.cuso.tailor.model.sales.GarmentCategoryDto
import com.cuso.tailor.model.sales.LeadTableItem
import com.cuso.tailor.model.sales.toLeadEntity
import com.cuso.tailor.model.settings.GarmentItem
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.formatIndianNumber
import com.cuso.tailor.view.home.formatLeadDate
import com.cuso.tailor.model.sales.OrderReviewData
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.home.toIsoDate
import com.cuso.tailor.viewmodel.BranchUiState
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.viewmodel.SaleState
import com.cuso.tailor.viewmodel.SalesViewModel
import com.cuso.tailor.viewmodel.SettingsViewModel
import android.content.Context
import android.provider.OpenableColumns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.collections.filter

enum class LeadFormMode {
    CREATE, VIEW, EDIT
}

data class LeadGarmentItemRow(
    val templateId: String = "",
    val templateName: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val quantity: String = "1",
    val availableCategories: List<GarmentCategoryDto> = emptyList(),
    val isLoadingCategories: Boolean = false
)

@Composable
fun LeadFormTopBar(
    title: String,
//    badgeText: String,
    badgeColor: Color = Primary,
    onClose: () -> Unit,
    isConverted: Boolean = false,
    isViewMode: Boolean = false,
    onConvertToOpportunity: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(whiteBg)
            .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding * 0.8f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(title, fontSize = tokens.h1, fontWeight = FontWeight.Bold, color = title_color)
//            if (badgeText.isNotBlank()) {
//                Surface(
//                    shape = RoundedCornerShape(tokens.cardCornerRadius),
//                    color = badgeColor.copy(alpha = 0.12f)
//                ) {
//                    Text(
//                        text = badgeText,
//                        fontSize = tokens.caption,
//                        fontWeight = FontWeight.SemiBold,
//                        color = badgeColor,
//                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
//                    )
//                }
//            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Conversion pill or button is displayed strictly in VIEW mode only
            if (isViewMode) {
                if (isConverted) {
                    // Display green status pill when lead is already converted
                    Surface(
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 1.5f),
                        color = greenBg,
                        border = BorderStroke(1.dp, darkGreenBg.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = tokens.screenPadding * 0.75f,
                                vertical = 0.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_tick),
                                contentDescription = null,
                                tint = darkGreenBg,
                                modifier = Modifier.size(tokens.iconSize * 0.75f)
                            )
                            Text(
                                text = "Converted to Opportunity",
                                fontSize = tokens.caption,
                                fontWeight = FontWeight.SemiBold,
                                color = darkGreenBg
                            )
                        }
                    }
                } else {
                    // Display clickable convert button when not yet converted
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 1.5f))
                            .background(Color(0xFF3730A3))
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onConvertToOpportunity() }
                            .padding(
                                horizontal = tokens.screenPadding * 0.75f,
                                vertical = tokens.screenPadding * 0.375f
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize * 0.8f)
                        )
                        Text(
                            text = "Convert to Opportunity",
                            fontSize = tokens.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = whiteBg
                        )
                    }
                }
            }

            Icon(
                Icons.Default.Close,
                contentDescription = "Close",
                tint = close_color,
                modifier = Modifier
                    .size(tokens.iconSize * 1.1f)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onClose() }
            )
        }
    }
}

@Composable
fun LeadInfoBanner(text: String) {
    val tokens = LocalAppTokens.current
    var visible by remember { mutableStateOf(true) }
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(primary_light, RoundedCornerShape(tokens.cardCornerRadius * 0.7f))
                .padding(horizontal = tokens.screenPadding * 0.85f, vertical = tokens.screenPadding * 0.75f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(tokens.iconSize)
            )
            Spacer(Modifier.width(tokens.extraPadding))
            Text(
                text = text,
                fontSize = tokens.bodySmall,
                color = TextLog,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Default.Close,
                contentDescription = "Dismiss",
                tint = mutedText,
                modifier = Modifier
                    .size(tokens.iconSize * 0.9f)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { visible = false }
            )
        }
    }
}

enum class LeadViewTab(val label: String) {
    LEAD_INFO("Lead Info"),
    FOLLOW_UPS("Follow-ups"),
    ACTIVITY_TIMELINE("Activity Timeline")
}

@Composable
fun LeadKeyValueColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    val tokens = LocalAppTokens.current
    Column(modifier = modifier) {
        Text(text = label, fontSize = tokens.caption, color = headerGrey)
        Spacer(Modifier.height(2.dp))
        Text(text = value, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = valueColor)
    }
}

@Composable
fun StepNumberPill(step: Int) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(1.dp, Primary.copy(alpha = 0.4f), CircleShape)
            .background(primary_light),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = step.toString(),
            fontSize = tokens.label,
            fontWeight = FontWeight.Bold,
            color = Primary
        )
    }
}

private fun formatTimeTo24Hour(timeStr: String): String {
    if (timeStr.isBlank()) return ""
    return try {
        val trimmed = timeStr.trim()
        if (trimmed.contains("AM", ignoreCase = true) || trimmed.contains("PM", ignoreCase = true)) {
            val inFormat = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.ENGLISH)
            val outFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.ENGLISH)
            val parsed = inFormat.parse(trimmed)
            if (parsed != null) outFormat.format(parsed) else trimmed
        } else {
            trimmed
        }
    } catch (_: Exception) {
        timeStr
    }
}

@Composable
fun AddFollowUpSheetContent(
    lead: LeadEntity?,
    onDismiss: () -> Unit,
    salesViewModel: SalesViewModel
) {
    val tokens = LocalAppTokens.current

    val todayFormatted = remember {
        java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
    }
    val currentTimeFormatted = remember {
        java.text.SimpleDateFormat("hh:mm a", java.util.Locale.ENGLISH).format(java.util.Date())
    }

    var followUpDate by remember { mutableStateOf(todayFormatted) }
    var followUpTime by remember { mutableStateOf(currentTimeFormatted) }
    var followUpType by remember { mutableStateOf("Call") }
    var remarks by remember { mutableStateOf("") }
    var nextFollowUpDate by remember { mutableStateOf("") }
    var nextFollowUpTime by remember { mutableStateOf("") }
    var reminderEnabled by remember { mutableStateOf(true) }
    var selectedReminderTime by remember { mutableStateOf("15 minutes before") }

    val followUpTypes = listOf("Call", "Message", "Email", "Appointment", "Other")
    val reminderOptions = listOf("15 minutes before", "30 minutes before", "1 hour before", "2 hours before")

    val createFollowUpState by salesViewModel.createFollowUpState.collectAsStateWithLifecycle()
    val isSaving = createFollowUpState is SaleState.Loading
    val leadName = lead?.fullName?.ifBlank { "Lead Details" } ?: "Lead Details"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Add Follow-up", fontSize = tokens.h2, fontWeight = FontWeight.Bold, color = title_color)
                Text(text = "Schedule and record a follow-up for $leadName.", fontSize = tokens.caption, color = headerGrey)
            }
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = headerGrey,
                modifier = Modifier
                    .size(tokens.iconSize)
                    .clickable { onDismiss() }
            )
        }

        HorizontalDivider(color = sectionBorder)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = tokens.screenPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Primary.copy(alpha = 0.3f), CircleShape)
                                    .background(primary_light),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = leadName.take(1).uppercase(),
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = leadName, fontSize = tokens.bodyMedium, fontWeight = FontWeight.SemiBold, color = title_color)
                                Text(text = "Saree Blouse Blueprint", fontSize = tokens.caption, color = headerGrey)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                    .background(greenBg)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(text = "Qualified", fontSize = tokens.caption, color = darkGreenBg, fontWeight = FontWeight.Medium)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "LEAD SOURCE", value = "Walk-in")
                            LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "ASSIGNED TO", value = "Test User")
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "LEAD STATUS", value = "Qualified")
                            LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "LEAD VALUE", value = "${formatCurrency()}213")
                        }
                    }
                }
            }

            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepNumberPill(step = 1)
                        Text("FOLLOW-UP DETAILS", fontSize = tokens.caption, fontWeight = FontWeight.Bold, color = headerGrey)
                    }
                    Spacer(Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            FormLabel("Follow-up Date *")
                            DatePickerField(value = followUpDate, onDateSelected = { followUpDate = it })
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FormLabel("Follow-up Time *")
                            TimePickerField(value = followUpTime, onTimeSelected = { followUpTime = it })
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FormLabel("Follow-up Type *")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        followUpTypes.forEach { type ->
                            val isSelected = followUpType == type
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                    .background(if (isSelected) Primary else whiteBg)
                                    .border(1.dp, if (isSelected) Primary else sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                    .clickable { followUpType = type }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) whiteBg else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepNumberPill(step = 2)
                        Text("INTERACTION DETAILS", fontSize = tokens.caption, fontWeight = FontWeight.Bold, color = headerGrey)
                    }
                    Spacer(Modifier.height(12.dp))

                    FormLabel("Remarks / Discussion Summary")
                    FormTextArea(
                        value = remarks,
                        onValueChange = { remarks = it },
                        placeholder = "Enter discussion details, customer preferences, or notes..."
                    )
                }
            }

            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepNumberPill(step = 3)
                        Text("NEXT ACTION", fontSize = tokens.caption, fontWeight = FontWeight.Bold, color = headerGrey)
                    }
                    Spacer(Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            FormLabel("Next Follow-up Date")
                            DatePickerField(value = nextFollowUpDate, onDateSelected = { nextFollowUpDate = it })
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FormLabel("Next Follow-up Time")
                            TimePickerField(value = nextFollowUpTime, onTimeSelected = { nextFollowUpTime = it })
                        }
                    }
                }
            }

            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepNumberPill(step = 4)
                        Text("REMINDER", fontSize = tokens.caption, fontWeight = FontWeight.Bold, color = headerGrey)
                    }
                    Spacer(Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                        color = Primary_background,
                        border = BorderStroke(1.dp, sectionBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(tokens.screenPadding * 0.8f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Reminder", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = title_color)
                                Text("Notify Test before this follow-up", fontSize = tokens.caption, color = headerGrey)
                            }
                            MiniSwitch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                        }
                    }

                    if (reminderEnabled) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            reminderOptions.forEach { opt ->
                                val isSelected = selectedReminderTime == opt
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                        .background(if (isSelected) primary_light else whiteBg)
                                        .border(1.dp, if (isSelected) Primary else sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                        .clickable { selectedReminderTime = opt }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = opt,
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSelected) Primary else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = whiteBg,
            border = BorderStroke(1.dp, sectionBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.screenPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                    border = BorderStroke(1.dp, sectionBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.buttonHeight)
                ) {
                    Text("Cancel", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
                }

                Button(
                    onClick = {
                        val leadId = lead?.id ?: return@Button
                        val minutesBefore = when (selectedReminderTime) {
                            "15 minutes before" -> 15
                            "30 minutes before" -> 30
                            "1 hour before" -> 60
                            "2 hours before" -> 120
                            else -> 15
                        }

                        val request = com.cuso.tailor.viewmodel.CreateLeadFollowUpRequest(
                            leadId = leadId,
                            followUpDate = followUpDate.toIsoDate().ifBlank { followUpDate },
                            followUpTime = formatTimeTo24Hour(followUpTime),
                            followUpType = followUpType,
                            remarks = remarks.trim(),
                            nextFollowUpDate = nextFollowUpDate.toIsoDate().takeIf { it.isNotBlank() },
                            nextFollowUpTime = formatTimeTo24Hour(nextFollowUpTime).takeIf { it.isNotBlank() },
                            reminderEnabled = reminderEnabled,
                            reminderMinutesBefore = if (reminderEnabled) minutesBefore else null,
                            status = lead.status.takeIf { it.isNotBlank() } ?: ""
                        )

                        salesViewModel.createLeadFollowUp(request) {
                            salesViewModel.resetCreateFollowUpState()
                            onDismiss()
                        }
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                    modifier = Modifier
                        .weight(1f)
                        .height(tokens.buttonHeight)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = whiteBg, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Check, null, tint = whiteBg, modifier = Modifier.size(tokens.iconSize * 0.8f))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Follow-up", fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium, color = whiteBg)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadViewDetailsContent(
    lead: LeadEntity?,
    isConverted: Boolean,
    branchName: String,
    staffName: String,
    followUps: List<com.cuso.tailor.viewmodel.LeadFollowUpItem>,
    salesViewModel: SalesViewModel,
    onBack: () -> Unit,
    onEditRequested: () -> Unit,
    onConvertToOpportunity: () -> Unit,
    onConvertToSalesOrder: () -> Unit
) {
    val tokens = LocalAppTokens.current
    var selectedTab by remember { mutableStateOf(LeadViewTab.LEAD_INFO) }
    var showAddFollowUpSheet by remember { mutableStateOf(false) }

    val leadViewTabs = remember {
        listOf(
            TabItem(label = "Lead Info"),
            TabItem(label = "Follow-ups"),
            TabItem(label = "Activity Timeline")
        )
    }

    val isLoadingFollowUps by salesViewModel.isLoadingFollowUps.collectAsStateWithLifecycle()

    // Trigger API call when the user clicks the Follow-ups tab or when lead changes
    LaunchedEffect(selectedTab, lead?.id) {
        if (selectedTab == LeadViewTab.FOLLOW_UPS && lead != null) {
            salesViewModel.fetchLeadFollowUps(lead.id)
        }
    }

    val leadName = lead?.fullName?.ifBlank { "Lead Details" } ?: "Lead Details"
    val leadCode = lead?.id?.takeLast(8)?.let { "LD-2026-$it" } ?: "—"
    val leadStatus = lead?.status?.replace("_", " ")?.ifBlank { "New" } ?: "New"
    val leadPriority = (lead?.priority?.ifBlank { "MEDIUM" } ?: "MEDIUM").uppercase()
    val leadSource = lead?.source?.ifBlank { "Direct" } ?: "Direct"
    val assignedUser = staffName.ifBlank { lead?.assignedStaff?.ifBlank { "Unassigned" } ?: "Unassigned" }
    val budgetValue = lead?.budgetMax?.takeIf { it > 0 }?.toString()
        ?: lead?.budgetMin?.takeIf { it > 0 }?.toString()
        ?: "0"
    val followUpDisplay = lead?.let { formatLeadDate(it.followUpDate) }?.takeIf { it != "—" } ?: "No Follow-up"

    val fullAddress = remember(lead) {
        listOfNotNull(
            lead?.address?.takeIf { it.isNotBlank() },
            lead?.area?.takeIf { it.isNotBlank() },
            lead?.city?.takeIf { it.isNotBlank() }
        ).joinToString(", ").ifBlank { "—" }
    }

    val nextScheduledFollowUp = remember(followUps) {
        followUps.firstOrNull { !it.nextFollowUpDate.isNullOrBlank() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
           TitleBar(title = "Lead Details", onClose = onBack)
        }


        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = tokens.screenPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = whiteBg,
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = leadName,
                                fontSize = tokens.h2,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )

                            Surface(
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                                color = whiteBg,
                                border = BorderStroke(1.dp, sectionBorder),
                                modifier = Modifier.clickable { onEditRequested() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(tokens.iconSize * 0.75f)
                                    )
                                    Text(
                                        text = "Edit",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                                    .background(light_grey)
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = leadCode,
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                                    .background(primary_light)
                                    .border(1.dp, Primary.copy(alpha = 0.4f), RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = leadStatus,
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = Primary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                                    .background(light_grey)
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = leadPriority,
                                    fontSize = tokens.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = grey_border)
                        Spacer(Modifier.height(14.dp))

                        // 2-Column Info Details Grid
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_message),
                                        contentDescription = null,
                                        tint = headerGrey,
                                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                                    )
                                    Text(
                                        text = lead?.phone?.ifBlank { "-" } ?: "-",
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = headerGrey,
                                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                                    )
                                    Text(
                                        text = assignedUser,
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_file),
                                        contentDescription = null,
                                        tint = headerGrey,
                                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                                    )
                                    Text(
                                        text = lead?.enquiryType?.replace("_", " ")?.takeIf { it.isNotBlank() } ?: "—",
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_calendar),
                                        contentDescription = null,
                                        tint = headerGrey,
                                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                                    )
                                    Text(
                                        text = "Follow-up: ${lead?.followUpDate?.let { formatLeadDate(it) }?.takeIf { it != "—" && it.isNotBlank() } ?: "—"}",
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_location),
                                        contentDescription = null,
                                        tint = headerGrey,
                                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                                    )
                                    Text(
                                        text = leadSource,
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachMoney,
                                        contentDescription = null,
                                        tint = headerGrey,
                                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                                    )
                                    Text(
                                        text = "${formatCurrency()}$budgetValue",
                                        fontSize = tokens.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Full-Width Conversion Action Buttons Row
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = grey_border)
                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isConverted) {
                                Button(
                                    onClick = { onConvertToSalesOrder() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary, disabledContainerColor = disabled),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(tokens.buttonHeight * 0.85f)
                                ) {
                                    Text(
                                        text = "Convert to Order",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = whiteBg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Button(
                                    onClick = { onConvertToOpportunity() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary, disabledContainerColor = disabled),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(tokens.buttonHeight * 0.85f)
                                ) {
                                    Text(
                                        text = "Convert to Opp",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.SemiBold,
                                        color = whiteBg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                    color = greenBg,
                                    border = BorderStroke(1.dp, darkGreenBg.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = darkGreenBg,
                                            modifier = Modifier.size(tokens.iconSize * 0.8f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Converted",
                                            fontSize = tokens.caption,
                                            fontWeight = FontWeight.Bold,
                                            color = darkGreenBg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SettingsTabs(
                    tabs = leadViewTabs,
                    selectedIndex = selectedTab.ordinal,
                    onTabSelected = { index ->
                        selectedTab = LeadViewTab.entries[index]
                    }
                )
            }

            when (selectedTab) {
                LeadViewTab.LEAD_INFO -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Text(
                                    text = "Customer & Contact Information",
                                    fontSize = tokens.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = title_color
                                )
                                Spacer(Modifier.height(14.dp))

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Customer Type",
                                        value = lead?.customerType?.replaceFirstChar { it.uppercase() }?.takeIf { it.isNotBlank() } ?: "—"
                                    )
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Phone Number",
                                        value = lead?.phone?.takeIf { it.isNotBlank() } ?: "—"
                                    )
                                }

                                Spacer(Modifier.height(10.dp))
                                LeadKeyValueColumn(
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "Email Address",
                                    value = lead?.email?.takeIf { it.isNotBlank() } ?: "—"
                                )

                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "Gender", value = lead?.gender?.takeIf { it.isNotBlank() } ?: "—")
                                    LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "Date of Birth", value = lead?.dob?.let { formatLeadDate(it) }?.takeIf { it != "—" && it.isNotBlank() } ?: "—")
                                }

                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "Preferred Contact", value = lead?.preferredContactMethod?.takeIf { it.isNotBlank() } ?: "—")
                                    LeadKeyValueColumn(modifier = Modifier.weight(1f), label = "Preferred Language", value = "English")
                                }

                                Spacer(Modifier.height(10.dp))
                                Text(text = "Branch", fontSize = tokens.caption, color = headerGrey)
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Business, null, tint = TextPrimary, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                    Text(
                                        text = branchName.ifBlank { "—" },
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                }

                                if (fullAddress != "—") {
                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(painter = painterResource(R.drawable.ic_location), null, tint = headerGrey, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                        Text(text = "Complete Address", fontSize = tokens.caption, color = headerGrey)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                            .background(Primary_background)
                                            .padding(tokens.screenPadding * 0.75f)
                                    ) {
                                        Text(
                                            text = fullAddress,
                                            fontSize = tokens.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Text(
                                    text = "Enquiry & Requirement Specifications",
                                    fontSize = tokens.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = title_color
                                )
                                Spacer(Modifier.height(14.dp))

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Enquiry Date",
                                        value = lead?.enquiryDate?.let { formatLeadDate(it) }?.takeIf { it != "—" && it.isNotBlank() } ?: "—"
                                    )
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Enquiry Type",
                                        value = lead?.enquiryType?.replace("_", " ")?.takeIf { it.isNotBlank() } ?: "—"
                                    )
                                }

                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Target Delivery Date",
                                        value = lead?.requiredDate?.let { formatLeadDate(it) }?.takeIf { it != "—" && it.isNotBlank() } ?: "—",
                                        valueColor = Primary
                                    )
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Budget Range",
                                        value = "${formatCurrency()}${lead?.budgetMin?.takeIf { it > 0 } ?: "0"} - ${formatCurrency()}${lead?.budgetMax?.takeIf { it > 0 } ?: "0"}"
                                    )
                                }

                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Fabric Provided",
                                        value = if (lead?.appointmentRequired == true) "Yes" else "No"
                                    )
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Fabric Source",
                                        value = "—"
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(painter = painterResource(R.drawable.ic_calendar), null, tint = Primary, modifier = Modifier.size(tokens.iconSize * 0.9f))
                                    Text(
                                        text = "Appointment Schedule",
                                        fontSize = tokens.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = title_color
                                    )
                                }
                                Spacer(Modifier.height(14.dp))

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Date",
                                        value = lead?.appointmentDate?.let { formatLeadDate(it) }?.takeIf { it != "—" && it.isNotBlank() } ?: "—"
                                    )
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Time",
                                        value = lead?.appointmentTime?.takeIf { it.isNotBlank() && it != "—" } ?: "—"
                                    )
                                    LeadKeyValueColumn(
                                        modifier = Modifier.weight(1f),
                                        label = "Status",
                                        value = lead?.status?.takeIf { it.isNotBlank() } ?: "—",
                                        valueColor = Primary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Text(
                                    text = "Notes & Special Requirements",
                                    fontSize = tokens.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = title_color
                                )
                                Spacer(Modifier.height(14.dp))

                                Text(text = "Customer Notes", fontSize = tokens.caption, color = headerGrey)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                        .background(Primary_background)
                                        .padding(tokens.screenPadding * 0.75f)
                                ) {
                                    Text(
                                        text = lead?.customerNotes?.takeIf { it.isNotBlank() }?.let { "\"$it\"" } ?: "—",
                                        fontSize = tokens.bodySmall,
                                        color = TextPrimary
                                    )
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(text = "Internal Notes", fontSize = tokens.caption, color = headerGrey)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                        .background(Primary_background)
                                        .padding(tokens.screenPadding * 0.75f)
                                ) {
                                    Text(
                                        text = lead?.internalNotes?.takeIf { it.isNotBlank() }?.let { "\"$it\"" } ?: "—",
                                        fontSize = tokens.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Communication History",
                                        fontSize = tokens.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = title_color
                                    )
                                    Text(
                                        text = "View All",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Primary,
                                        modifier = Modifier.clickable { selectedTab = LeadViewTab.FOLLOW_UPS }
                                    )
                                }

                                Spacer(Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.6f))
                                        .background(Primary_background)
                                        .padding(vertical = 24.dp, horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No interactions logged yet. Click \"Follow-ups\" to log a call or note.",
                                        fontSize = tokens.caption,
                                        color = TextSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                LeadViewTab.FOLLOW_UPS -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Interactions",
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )
                            Button(
                                onClick = { showAddFollowUpSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, null, tint = whiteBg, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                Spacer(Modifier.width(4.dp))
                                Text(text = "Add Follow-up", fontSize = tokens.bodySmall, color = whiteBg, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    when {
                        isLoadingFollowUps -> {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                                    color = whiteBg,
                                    border = BorderStroke(1.dp, sectionBorder)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = Primary,
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    }
                                }
                            }
                        }
                        followUps.isEmpty() -> {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                                    color = whiteBg,
                                    border = BorderStroke(1.dp, sectionBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(light_grey),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_message),
                                                contentDescription = null,
                                                tint = headerGrey,
                                                modifier = Modifier.size(tokens.iconSize)
                                            )
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "No data found",
                                            fontSize = tokens.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            items(followUps.size) { index ->
                                val item = followUps[index]
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.7f),
                                    color = whiteBg,
                                    border = BorderStroke(1.dp, sectionBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = formatLeadDate(item.followUpDate),
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = title_color
                                                )
                                                if (!item.followUpTime.isNullOrBlank()) {
                                                    Text(
                                                        text = "• ${item.followUpTime}",
                                                        fontSize = tokens.caption,
                                                        color = headerGrey
                                                    )
                                                }
                                            }

                                            val typeBg = when (item.followUpType.lowercase()) {
                                                "call" -> primary_light
                                                "message" -> greenBg
                                                "email" -> yellowBg
                                                else -> light_grey
                                            }
                                            val typeTextColor = when (item.followUpType.lowercase()) {
                                                "call" -> Primary
                                                "message" -> darkGreenBg
                                                "email" -> yellowText
                                                else -> TextSecondary
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.8f))
                                                    .background(typeBg)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = item.followUpType,
                                                    fontSize = tokens.caption,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = typeTextColor
                                                )
                                            }
                                        }

                                        if (!item.remarks.isNullOrBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = item.remarks,
                                                fontSize = tokens.bodySmall,
                                                color = TextSecondary
                                            )
                                        }

                                        if (!item.nextFollowUpDate.isNullOrBlank()) {
                                            Spacer(Modifier.height(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_calendar),
                                                    contentDescription = null,
                                                    tint = Primary,
                                                    modifier = Modifier.size(tokens.iconSize * 0.7f)
                                                )
                                                Text(
                                                    text = "Next: ${formatLeadDate(item.nextFollowUpDate)} ${item.nextFollowUpTime.orEmpty()}",
                                                    fontSize = tokens.caption,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(painter = painterResource(R.drawable.ic_calendar), null, tint = Primary, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                    Text(
                                        text = "Next Scheduled",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = Primary
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = nextScheduledFollowUp?.nextFollowUpDate?.let { formatLeadDate(it) } ?: "No Scheduled Action",
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = nextScheduledFollowUp?.remarks ?: "All caught up with this lead",
                                    fontSize = tokens.caption,
                                    color = headerGrey
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(painter = painterResource(R.drawable.ic_calendar), null, tint = headerGrey, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                    Text(
                                        text = "Total Touches",
                                        fontSize = tokens.caption,
                                        fontWeight = FontWeight.Medium,
                                        color = headerGrey
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${followUps.size} Interactions",
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Total communications recorded",
                                    fontSize = tokens.caption,
                                    color = headerGrey
                                )
                            }
                        }
                    }
                }

                LeadViewTab.ACTIVITY_TIMELINE -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius),
                            color = whiteBg,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(tokens.screenPadding)
                            ) {
                                // 1. Next Follow-up Event if scheduled
                                if (nextScheduledFollowUp != null) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.width(36.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(Primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(painter = painterResource(R.drawable.ic_calendar), null, tint = whiteBg, modifier = Modifier.size(18.dp))
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(55.dp)
                                                    .background(sectionBorder)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Follow-up appointment scheduled",
                                                fontSize = tokens.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = title_color
                                            )
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = nextScheduledFollowUp.remarks ?: "Next scheduled check-in",
                                                fontSize = tokens.caption,
                                                color = TextSecondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${formatLeadDate(nextScheduledFollowUp.nextFollowUpDate)} ${nextScheduledFollowUp.nextFollowUpTime.orEmpty()}",
                                                fontSize = tokens.caption,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Primary
                                            )
                                        }
                                    }
                                }

                                // 2. Follow-Up Interaction Logs from API
                                followUps.forEach { item ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.width(36.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(darkGreenBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(painter = painterResource(R.drawable.ic_message), null, tint = whiteBg, modifier = Modifier.size(18.dp))
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(55.dp)
                                                    .background(sectionBorder)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${item.followUpType} interaction logged",
                                                fontSize = tokens.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = title_color
                                            )
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = item.remarks ?: "Follow-up completed",
                                                fontSize = tokens.caption,
                                                color = TextSecondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${formatLeadDate(item.followUpDate)} ${item.followUpTime.orEmpty()}",
                                                fontSize = tokens.caption,
                                                color = headerGrey
                                            )
                                        }
                                    }
                                }

                                // 3. Salesperson assignment event
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(36.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Person, null, tint = whiteBg, modifier = Modifier.size(18.dp))
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(55.dp)
                                                .background(sectionBorder)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Salesperson assigned to lead",
                                            fontSize = tokens.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = title_color
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "Assigned to $assignedUser for personalized assistance.",
                                            fontSize = tokens.caption,
                                            color = TextSecondary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = formatLeadDate(lead?.createdAt),
                                            fontSize = tokens.caption,
                                            color = headerGrey
                                        )
                                    }
                                }

                                // 4. Lead creation event
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(36.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(redText),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(painter = painterResource(R.drawable.ic_file), null, tint = whiteBg, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lead created from $leadSource inquiry",
                                            fontSize = tokens.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = title_color
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "Initial customer record registered into the sales pipeline.",
                                            fontSize = tokens.caption,
                                            color = TextSecondary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = formatLeadDate(lead?.createdAt),
                                            fontSize = tokens.caption,
                                            color = headerGrey
                                        )
                                    }
                                }

                                Spacer(Modifier.height(20.dp))
                                HorizontalDivider(color = grey_border)
                                Spacer(Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showAddFollowUpSheet = true },
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                                        border = BorderStroke(1.dp, sectionBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Add, null, tint = TextPrimary, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Add Activity", color = TextPrimary, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium)
                                    }

                                    OutlinedButton(
                                        onClick = { showAddFollowUpSheet = true },
                                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.6f),
                                        border = BorderStroke(1.dp, sectionBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(painter = painterResource(R.drawable.ic_file), null, tint = TextPrimary, modifier = Modifier.size(tokens.iconSize * 0.8f))
                                        Spacer(Modifier.width(6.dp))
                                        Text("New Note", color = TextPrimary, fontSize = tokens.bodySmall, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showAddFollowUpSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddFollowUpSheet = false },
            sheetState = sheetState,
            containerColor = whiteBg,
            shape = RoundedCornerShape(topStart = tokens.cardCornerRadius, topEnd = tokens.cardCornerRadius),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(headerGrey.copy(alpha = 0.4f))
                )
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .imePadding()
            ) {
                AddFollowUpSheetContent(
                    lead = lead,
                    onDismiss = { showAddFollowUpSheet = false },
                    salesViewModel = salesViewModel
                )
            }
        }
    }
}

@SuppressLint("AutoboxingStateCreation")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadFormScreen(
    mode: LeadFormMode,
    onBack: () -> Unit,
    onEditRequested: () -> Unit = {},
    onConvertToOrder: (OrderReviewData) -> Unit = {},
    onConvertToOpportunity: () -> Unit = {},
    salesViewModel: SalesViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    branchViewModel: BranchViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current

    val isCreate = mode == LeadFormMode.CREATE
    val isView = mode == LeadFormMode.VIEW
    val isEdit = mode == LeadFormMode.EDIT
    val isEditable = !isView

    val selectedLead by salesViewModel.selectedLead.collectAsStateWithLifecycle()
    val l = if (isCreate) null else selectedLead

    val leadState by salesViewModel.leadState.collectAsStateWithLifecycle()
    val updateState by salesViewModel.updateState.collectAsStateWithLifecycle()

    val staffList by salesViewModel.staffList.collectAsStateWithLifecycle()
    val salesStatuses by salesViewModel.salesStatuses.collectAsStateWithLifecycle()
    val allGarments by settingsViewModel.garments.collectAsStateWithLifecycle()
    val garmentCategories by salesViewModel.garmentCategories.collectAsStateWithLifecycle()
    val branchState by branchViewModel.uiState.collectAsStateWithLifecycle()

    val apiLeadSources by salesViewModel.leadSources.collectAsStateWithLifecycle()
    val apiGenderOptions by salesViewModel.genderOptions.collectAsStateWithLifecycle()
    val apiContactOptions by salesViewModel.preferredContactOptions.collectAsStateWithLifecycle()
    val apiEnquiryOptions by salesViewModel.enquiryTypeOptions.collectAsStateWithLifecycle()
    val apiPriorityOptions by salesViewModel.priorityOptions.collectAsStateWithLifecycle()
    val leadsList by salesViewModel.tableLeads.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        branchViewModel.loadBranches()
        salesViewModel.fetchStaff()
        settingsViewModel.fetchGarments()
//        salesViewModel.fetchGarmentCategories()
//        salesViewModel.fetchSalesData()
    }

    val branches = (branchState as? BranchUiState.Success)?.branches ?: emptyList()
    val branchOptions = remember(branches) { branches.mapNotNull { it.name } }
    val branchIdMap = remember(branches) { branches.mapNotNull { b -> b.name?.let { name -> name to b.id } }.toMap() }

    val activeGarments: List<GarmentItem> = remember(allGarments) {
        allGarments.filter { it.status.equals("Active", ignoreCase = true) }
    }
    val garmentTemplateOptions = remember(activeGarments) {
        activeGarments.map { it.displayName?.takeIf { n -> n.isNotBlank() } ?: it.name }
    }

    // Option maps matching SalesData.js (UI Display Label -> Backend Payload ID)
    val leadSourceMap = remember {
        linkedMapOf(
            "Walk-in" to "Walk-in",
            "Instagram" to "Instagram",
            "Facebook" to "Facebook",
            "Google" to "Google",
            "Referral" to "Referral",
            "Website" to "Website",
            "Other" to "Other"
        )
    }
    val leadSourceOptions = remember(leadSourceMap) { leadSourceMap.keys.toList() }

    val genderMap = remember {
        linkedMapOf(
            "Male" to "Male",
            "Female" to "Female",
            "Other" to "Other"
        )
    }
    val genderOptions = remember(genderMap) { genderMap.keys.toList() }

    val contactMethodMap = remember {
        linkedMapOf(
            "WhatsApp" to "Whatsapp",
            "Call" to "Call",
            "Email" to "Email",
            "SMS" to "SMS"
        )
    }
    val preferredContactOptions = remember(contactMethodMap) { contactMethodMap.keys.toList() }

    val enquiryTypeMap = remember {
        linkedMapOf(
            "New Order" to "New_Order",
            "Alteration" to "Alteration",
            "Repair" to "Repair",
            "Other" to "Other"
        )
    }
    val enquiryClassificationOptions = remember(enquiryTypeMap) { enquiryTypeMap.keys.toList() }

    val priorityMap = remember {
        linkedMapOf(
            "Low" to "Low",
            "Medium" to "Medium",
            "High" to "High",
            "Urgent" to "Urgent"
        )
    }
    val priorityOptions = remember(priorityMap) { priorityMap.keys.toList() }

    val fabricSourceMap = remember {
        linkedMapOf(
            "Customer Provided" to "Customer_Provided",
            "Store Provided" to "Store_Provided"
        )
    }
    val fabricSourceOptions = remember(fabricSourceMap) { fabricSourceMap.keys.toList() }

    // Match LeadForm.jsx lifecycle record options
    val lifecycleStatusOptions = listOf("Active", "Draft")

    val appointmentStatusMap = remember {
        linkedMapOf(
            "None" to "None",
            "Scheduled" to "Scheduled",
            "Rescheduled" to "Rescheduled",
            "Completed" to "Completed",
            "Cancelled" to "Cancelled",
            "No Show" to "No_Show"
        )
    }
    val appointmentStatusOptions = remember(appointmentStatusMap) { appointmentStatusMap.keys.toList() }

    val leadStatusMap = remember(salesStatuses) {
        val defaults = linkedMapOf(
            "New" to "New",
            "Scheduled" to "Scheduled",
            "In Progress" to "In_Progress",
            "Contacted" to "Contacted",
            "Qualified" to "Qualified",
            "Not Qualified" to "Not_Qualified",
            "Lost" to "Lost",
            "Junk" to "Junk"
        )
        if (salesStatuses.isNotEmpty()) {
            val dynamicMap = linkedMapOf<String, String>()
            salesStatuses.forEach { st ->
                val label = defaults.entries.firstOrNull { it.value.equals(st.name, ignoreCase = true) }?.key ?: st.name
                dynamicMap[label] = st.name
            }
            dynamicMap
        } else {
            defaults
        }
    }
    val statusOptions = remember(leadStatusMap) { leadStatusMap.keys.toList() }

    val staffDisplayList = remember(staffList) {
        staffList.map { "${it.firstName} ${it.lastName} - ${it.memberId}" }
    }
    val staffIdMap = remember(staffList) {
        staffList.associate { "${it.firstName} ${it.lastName} - ${it.memberId}" to it.id }
    }

    val todayFormatted = remember {
        java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
    }

    // Lead information form states initialized to match INITIAL_FORM_DATA in LeadForm.jsx
    var selectedBranchId by remember { mutableStateOf("") }
    LaunchedEffect(branches) {
        if (selectedBranchId.isBlank() && branches.isNotEmpty()) {
            selectedBranchId = branches.first().id
        }
    }

    var leadSource by remember { mutableStateOf(l?.source?.takeIf { it.isNotBlank() && it != "—" } ?: "Walk-in") }
    var enquiryDate by remember { mutableStateOf(l?.let { formatLeadDate(it.enquiryDate) }?.takeIf { it.isNotBlank() && it != "—" } ?: todayFormatted) }
    var leadOwner by remember { mutableStateOf(l?.leadOwner ?: "") }
    var pipelineStatus by remember { mutableStateOf(l?.status?.takeIf { it.isNotBlank() } ?: "New") }
    var lifecycleStatus by remember { mutableStateOf("Active") }

    var customerType by remember { mutableStateOf(l?.customerType?.replaceFirstChar { c -> c.uppercase() }?.takeIf { it.isNotBlank() } ?: "Individual") }
    var fullName by remember { mutableStateOf(l?.fullName ?: "") }
    var mobileNumber by remember { mutableStateOf(l?.phone ?: "") }
    var emailAddress by remember { mutableStateOf(l?.email ?: "") }
    var gender by remember { mutableStateOf(l?.gender ?: "") }
    var dateOfBirth by remember { mutableStateOf(l?.let { formatLeadDate(it.dob) }?.takeIf { it != "—" } ?: "") }
    var selectedIso by remember { mutableStateOf("") }

    var flatDoorNo by remember { mutableStateOf("") }
    var streetLandmark by remember { mutableStateOf(l?.address ?: "") }
    var areaZone by remember { mutableStateOf(l?.area ?: "") }
    var city by remember { mutableStateOf(l?.city ?: "") }
    var stateProvince by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("India") }
    var preferredContact by remember { mutableStateOf(l?.preferredContactMethod?.takeIf { it.isNotBlank() } ?: "Whatsapp") }

    var enquiryClassification by remember { mutableStateOf(l?.enquiryType?.takeIf { it.isNotBlank() } ?: "New_Order") }
    var requiredCompletionDate by remember { mutableStateOf(l?.let { formatLeadDate(it.requiredDate) }?.takeIf { it != "—" } ?: "") }
    var minBudget by remember { mutableStateOf(l?.budgetMin?.takeIf { it > 0 }?.toString() ?: "") }
    var maxBudget by remember { mutableStateOf(l?.budgetMax?.takeIf { it > 0 }?.toString() ?: "") }

    var garmentSpecs by remember {
        mutableStateOf(listOf(LeadGarmentItemRow(quantity = l?.estimatedQuantity?.takeIf { it > 0 }?.toString() ?: "1")))
    }

    var fabricProvided by remember { mutableStateOf(false) }
    var fabricSource by remember { mutableStateOf("Customer_Provided") }
    var fabricNotes by remember { mutableStateOf("") }

    var appointmentRequired by remember { mutableStateOf(l?.appointmentRequired ?: false) }
    var assignedStaff by remember { mutableStateOf(l?.assignedStaff ?: "") }
    var priorityLevel by remember { mutableStateOf(l?.priority?.takeIf { it.isNotBlank() } ?: "Medium") }
    var nextFollowUpDate by remember { mutableStateOf(l?.let { formatLeadDate(it.followUpDate) }?.takeIf { it != "—" } ?: "") }
    var nextFollowUpTime by remember { mutableStateOf("") }
    var appointmentDate by remember { mutableStateOf(l?.let { formatLeadDate(it.appointmentDate) }?.takeIf { it != "—" } ?: "") }
    var appointmentTime by remember { mutableStateOf(l?.appointmentTime?.takeIf { it != "—" } ?: "") }
    var appointmentStatus by remember { mutableStateOf("None") }

    var internalNotes by remember { mutableStateOf(l?.internalNotes ?: "") }
    var customerNotes by remember { mutableStateOf(l?.customerNotes ?: "") }
    var attachments by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Track user edits for the unsaved-changes confirmation dialog
    var isUserInteracted by remember { mutableStateOf(false) }
    var showDiscardConfirmDialog by remember { mutableStateOf(false) }

    // File picker launcher for reference attachments (max 5 files)
    val attachmentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            isUserInteracted = true
            attachments = (attachments + uris).distinct().take(5)
        }
    }

    var branchExpanded by remember { mutableStateOf(false) }
    var leadSourceExpanded by remember { mutableStateOf(false) }
    var leadOwnerExpanded by remember { mutableStateOf(false) }
    var pipelineStatusExpanded by remember { mutableStateOf(false) }
    var lifecycleStatusExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }
    var preferredContactExpanded by remember { mutableStateOf(false) }
    var enquiryClassificationExpanded by remember { mutableStateOf(false) }
    var fabricSourceExpanded by remember { mutableStateOf(false) }
    var assignedStaffExpanded by remember { mutableStateOf(false) }
    var priorityLevelExpanded by remember { mutableStateOf(false) }
    var appointmentStatusExpanded by remember { mutableStateOf(false) }

    var expandedSection by remember { mutableStateOf("") }

    // Normalized snapshot for detecting unsaved changes (mirrors normalizeFormForComparison in LeadForm.jsx)
    val currentFormSnapshot = remember(
        selectedBranchId, leadSource, enquiryDate, leadOwner, pipelineStatus, lifecycleStatus,
        customerType, fullName, mobileNumber, emailAddress, gender, dateOfBirth,
        flatDoorNo, streetLandmark, areaZone, city, stateProvince, country, pincode,
        preferredContact, enquiryClassification, requiredCompletionDate, garmentSpecs,
        minBudget, maxBudget, fabricProvided, fabricSource, fabricNotes,
        appointmentRequired, appointmentDate, appointmentTime, assignedStaff, appointmentStatus,
        nextFollowUpDate, nextFollowUpTime, priorityLevel, internalNotes, customerNotes, attachments
    ) {
        listOf(
            selectedBranchId, leadSource, enquiryDate, leadOwner, pipelineStatus, lifecycleStatus,
            customerType, fullName.trim(), mobileNumber.replace(Regex("\\D"), "").let { if (it.length <= 3) "" else it },
            emailAddress.trim(), gender, dateOfBirth, flatDoorNo.trim(), streetLandmark.trim(),
            areaZone.trim(), city.trim(), stateProvince.trim(), country.trim(), pincode.trim(),
            preferredContact, enquiryClassification, requiredCompletionDate,
            garmentSpecs.joinToString("|") { "${it.templateId}:${it.categoryId}:${it.quantity.toIntOrNull() ?: 1}" },
            minBudget.trim(), maxBudget.trim(), fabricProvided.toString(), fabricSource, fabricNotes.trim(),
            appointmentRequired.toString(), appointmentDate, appointmentTime, assignedStaff, appointmentStatus,
            nextFollowUpDate, nextFollowUpTime, priorityLevel, internalNotes.trim(), customerNotes.trim(),
            attachments.joinToString(",")
        ).joinToString("::")
    }
    var initialFormSnapshot by remember { mutableStateOf(currentFormSnapshot) }
    val hasUnsavedChanges = isEditable && isUserInteracted && (currentFormSnapshot != initialFormSnapshot)

    val handleAttemptBack: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardConfirmDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(enabled = hasUnsavedChanges) {
        showDiscardConfirmDialog = true
    }

    var validationError by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var errorField by remember { mutableStateOf<String?>(null) }

    val leadOwnerLabel = staffIdMap.entries.firstOrNull { it.value == leadOwner }?.key ?: ""
    val assignedStaffLabel = staffIdMap.entries.firstOrNull { it.value == assignedStaff }?.key ?: ""

    val customerTypeTabs = remember {
        listOf(
            TabItem(label = "Individual", icon = Icons.Default.Person),
            TabItem(label = "Corporate", icon = Icons.Default.Business)
        )
    }

    // Determine conversion state by matching lead ID against leadsList
    val matchingLeadItem = remember(l?.id, leadsList) {
        leadsList.find { it.id == l?.id }
    }
    val isLeadConverted = matchingLeadItem?.isConverted == true ||
            l?.status?.contains("Convert", ignoreCase = true) == true

    val followUps by salesViewModel.leadFollowUps.collectAsStateWithLifecycle()

    // Resolve branch and staff names dynamically for the View screen
    val resolvedBranchName = remember(branches, selectedLead) {
        branches.firstOrNull()?.name ?: "Main Branch"
    }

    val resolvedStaffName = remember(staffList, selectedLead) {
        val staff = staffList.firstOrNull { it.id == selectedLead?.assignedStaff }
        if (staff != null) "${staff.firstName} ${staff.lastName}".trim()
        else selectedLead?.assignedStaff?.ifBlank { "Unassigned" } ?: "Unassigned"
    }

    LaunchedEffect(isView, l?.id) {
        if (isView && l != null) {
            salesViewModel.fetchLeadFollowUps(l.id)
        }
    }

    if (isView) {
        LeadViewDetailsContent(
            lead = selectedLead,
            isConverted = isLeadConverted,
            branchName = resolvedBranchName,
            staffName = resolvedStaffName,
            followUps = followUps,
            salesViewModel = salesViewModel,
            onBack = onBack,
            onEditRequested = onEditRequested,
            onConvertToOpportunity = onConvertToOpportunity,
            onConvertToSalesOrder = {
                val leadItem = selectedLead ?: l
                val todayStr = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
                val targetDelivery = leadItem?.requiredDate?.let { formatLeadDate(it) }?.takeIf { it != "—" && it.isNotBlank() } ?: todayStr

                val fullAddr = listOfNotNull(
                    leadItem?.address?.takeIf { it.isNotBlank() },
                    leadItem?.area?.takeIf { it.isNotBlank() },
                    leadItem?.city?.takeIf { it.isNotBlank() }
                ).joinToString(", ")

                // Prefill order review data using details from the selected lead
                val prefilledOrderData = OrderReviewData(
                    leadId = leadItem?.id,
                    orderId = "",
                    customerId = "",
                    branchId = selectedBranchId.ifBlank { branches.firstOrNull()?.id.orEmpty() },
                    fullName = leadItem?.fullName.orEmpty(),
                    countryCode = "+91",
                    phone = leadItem?.phone.orEmpty(),
                    gender = leadItem?.gender.orEmpty(),
                    dressFor = leadItem?.customerType.orEmpty().ifBlank { "Individual" },
                    address = fullAddr,
                    source = leadItem?.source.orEmpty().ifBlank { "Walk-in" },
                    orderDate = todayStr,
                    deliveryDate = targetDelivery,
                    discount = 0.0,
                    paidSoFar = 0.0,
                    garments = listOf(
                        com.cuso.tailor.database.entities.SelectedGarment(
                            category = "Garment",
                            categoryId = leadItem?.id.orEmpty(),
                            categoryName = "Custom Stitching",
                            quantity = leadItem?.estimatedQuantity?.coerceAtLeast(1) ?: 1,
                            price = (leadItem?.budgetMin ?: 0).toDouble(),
                            fabricSource = "Customer Provided",
                            fabricType = "",
                            colorTone = "",
                            pattern = "",
                            models = emptyList()
                        )
                    )
                )

                onConvertToOrder(prefilledOrderData)
            }
        )
    } else {
        LaunchedEffect(l?.id) {
        if (!isCreate && l != null) {
            leadSource = l.source.takeIf { it.isNotBlank() && it != "—" } ?: "Walk-in"
            enquiryDate = formatLeadDate(l.enquiryDate).takeIf { it.isNotBlank() && it != "—" } ?: todayFormatted
            leadOwner = l.leadOwner
            pipelineStatus = l.status.takeIf { it.isNotBlank() } ?: "New"
            customerType = l.customerType.replaceFirstChar { c -> c.uppercase() }.takeIf { it.isNotBlank() }
                ?: "Individual"
            fullName = l.fullName
            mobileNumber = l.phone
            emailAddress = l.email
            gender = l.gender
            dateOfBirth = formatLeadDate(l.dob).takeIf { it != "—" } ?: ""
            streetLandmark = l.address
            areaZone = l.area
            city = l.city
            preferredContact = l.preferredContactMethod.takeIf { it.isNotBlank() } ?: "Whatsapp"
            enquiryClassification = l.enquiryType?.takeIf { it.isNotBlank() } ?: "New_Order"
            requiredCompletionDate = formatLeadDate(l.requiredDate).takeIf { it != "—" } ?: ""
            minBudget = l.budgetMin.takeIf { it > 0 }?.toString() ?: ""
            maxBudget = l.budgetMax.takeIf { it > 0 }?.toString() ?: ""
            appointmentRequired = l.appointmentRequired
            assignedStaff = l.assignedStaff ?: ""
            priorityLevel = l.priority?.takeIf { it.isNotBlank() } ?: "Medium"
            nextFollowUpDate = formatLeadDate(l.followUpDate).takeIf { it != "—" } ?: ""
            appointmentDate = formatLeadDate(l.appointmentDate).takeIf { it != "—" } ?: ""
            appointmentTime = l.appointmentTime?.takeIf { it != "—" } ?: ""
            internalNotes = l.internalNotes
            customerNotes = l.customerNotes
            isUserInteracted = false
        }
    }

    LaunchedEffect(isCreate, l?.id, branches) {
        if (isCreate && branches.isNotEmpty() && !isUserInteracted) {
            initialFormSnapshot = currentFormSnapshot
        } else if (!isCreate && l != null && !isUserInteracted) {
            initialFormSnapshot = currentFormSnapshot
        }
    }

    val selectedBranchLabel = branchIdMap.entries.firstOrNull { it.value == selectedBranchId }?.key ?: ""

    fun submitLeadForm() {
        if (!isEditable) return

        errorField = null
        validationError = null

        // 1. Branch verification
        val resolvedBranchId = selectedBranchId.ifBlank {
            if (branches.size == 1) branches.first().id else ""
        }
        if (resolvedBranchId.isBlank()) {
            errorField = "branchId"
            validationError = "Please select a branch location"
            expandedSection = "lead_info"
            return
        }

        // 2. Full Name verification
        if (fullName.trim().isBlank()) {
            errorField = "fullName"
            validationError = "Customer full name is required"
            expandedSection = "customer"
            return
        }

        // 3. Mobile Number verification (digits only, 7-15 characters)
        val cleanPhone = mobileNumber.replace(Regex("\\D"), "")
        if (cleanPhone.length !in 7..15) {
            errorField = "mobileNumber"
            validationError = "Please enter a valid mobile number with country code"
            expandedSection = "customer"
            return
        }

        // 4. Enquiry Date verification
        if (enquiryDate.isBlank()) {
            errorField = "enquiryDate"
            validationError = "Enquiry date is required"
            expandedSection = "lead_info"
            return
        }

        // 5. Required Completion Date verification
        if (requiredCompletionDate.isBlank()) {
            errorField = "requiredCompletionDate"
            validationError = "Required completion date is required"
            expandedSection = "enquiry"
            return
        }

        // 6. Garment Specifications verification (template and qty >= 1; category is optional)
        if (garmentSpecs.isEmpty()) {
            errorField = "garmentSpecifications"
            validationError = "Please add at least one garment specification"
            expandedSection = "enquiry"
            return
        }
        if (garmentSpecs.any { it.templateId.isBlank() }) {
            errorField = "garmentSpecifications"
            validationError = "Please select a garment template for every row added"
            expandedSection = "enquiry"
            return
        }
        if (garmentSpecs.any { (it.quantity.toIntOrNull() ?: 0) < 1 }) {
            errorField = "garmentSpecifications"
            validationError = "Quantity must be at least 1 for all garments"
            expandedSection = "enquiry"
            return
        }

        // 7. Budget range verification
        val parsedMinBudget = if (minBudget.isNotBlank()) minBudget.toIntOrNull() ?: 0 else 0
        val parsedMaxBudget = if (maxBudget.isNotBlank()) maxBudget.toIntOrNull() ?: 0 else 0
        if (parsedMinBudget < 0) {
            errorField = "budgetMin"
            validationError = "Minimum budget cannot be negative"
            expandedSection = "enquiry"
            return
        }
        if (minBudget.isNotBlank() && parsedMaxBudget > 0 && parsedMaxBudget < parsedMinBudget) {
            errorField = "budgetMax"
            validationError = "Maximum budget cannot be less than minimum budget"
            expandedSection = "enquiry"
            return
        }

        // 8. Conditional Appointment validation
        if (appointmentRequired) {
            if (appointmentDate.isBlank()) {
                errorField = "appointmentDate"
                validationError = "Appointment date is required when appointment is enabled"
                expandedSection = "appointment"
                return
            }
            if (appointmentTime.isBlank()) {
                errorField = "appointmentTime"
                validationError = "Appointment time is required when appointment is enabled"
                expandedSection = "appointment"
                return
            }
        }

        fun safeIsoDate(dateStr: String): String {
            return if (dateStr.isNotBlank()) dateStr.toIsoDate().ifBlank { dateStr } else ""
        }

        // Include every valid garment row (garmentCategoryId is nullable when unselected, matching LeadForm.jsx)
        val garmentsPayload = garmentSpecs.map { row ->
            com.cuso.tailor.model.sales.LeadGarmentSpecificationPayload(
                garmentId = row.templateId,
                garmentCategoryId = row.categoryId.takeIf { it.isNotBlank() },
                quantity = row.quantity.toIntOrNull() ?: 1
            )
        }

        val addressPayload = com.cuso.tailor.model.sales.LeadAddressDto(
            flatNo = flatDoorNo.trim(),
            street = streetLandmark.trim(),
            areaZone = areaZone.trim(),
            city = city.trim(),
            subdivisionName = stateProvince.trim(),
            countryName = country.trim().ifBlank { "India" },
            pincode = pincode.trim()
        )

        val resolvedAppointmentStatus = if (appointmentRequired) {
            if (appointmentStatus == "None" || appointmentStatus.isBlank()) "Scheduled" else appointmentStatus
        } else {
            "None"
        }

        val resolvedCustomerType = customerType.ifBlank { "Individual" }
        val gson = Gson()

        // Build multipart form fields matching the exact backend / React FormData keys
        val fields = linkedMapOf<String, String>().apply {
            put("branchId", resolvedBranchId)
            put("leadSource", leadSource.ifBlank { "Direct" })
            put("enquiryDate", safeIsoDate(enquiryDate))
            if (leadOwner.isNotBlank()) put("leadOwner", leadOwner)
            put("leadStatus", pipelineStatus.ifBlank { "New" })

            put("customerType", resolvedCustomerType)
            put("fullName", fullName.trim())
            put("mobileNumber", cleanPhone)
            if (emailAddress.trim().isNotBlank()) put("email", emailAddress.trim())
            if (resolvedCustomerType.equals("Individual", ignoreCase = true)) {
                if (gender.isNotBlank()) put("gender", gender)
                safeIsoDate(dateOfBirth).takeIf { it.isNotBlank() }?.let { put("dateOfBirth", it) }
            }

            put("preferredContactMethod", preferredContact.ifBlank { "Whatsapp" })
            put("preferredLanguage", "English")
            put("enquiryType", enquiryClassification.ifBlank { "New_Order" })
            safeIsoDate(requiredCompletionDate).takeIf { it.isNotBlank() }?.let { put("requiredDate", it) }

            // Serialize address and garmentSpecifications as JSON strings inside multipart form-data
            put("address", gson.toJson(addressPayload))
            put("garmentSpecifications", gson.toJson(garmentsPayload))

            put("budgetMin", parsedMinBudget.toString())
            put("budgetMax", parsedMaxBudget.toString())
            put("currency", "INR")

            put("isFabricProvided", fabricProvided.toString())
            if (fabricProvided) {
                put("fabricSource", fabricSource.ifBlank { "Customer_Provided" })
                put("fabricNotes", fabricNotes.trim())
            }

            put("isAppointmentRequired", appointmentRequired.toString())
            if (appointmentRequired) {
                safeIsoDate(appointmentDate).takeIf { it.isNotBlank() }?.let { put("appointmentDate", it) }
                appointmentTime.takeIf { it.isNotBlank() }?.let { put("appointmentTime", it) }
            }
            put("appointmentStatus", resolvedAppointmentStatus)

            if (assignedStaff.isNotBlank()) put("assignedStaffId", assignedStaff)
            safeIsoDate(nextFollowUpDate).takeIf { it.isNotBlank() }?.let { put("followUpDate", it) }
            if (nextFollowUpTime.isNotBlank()) put("followUpTime", nextFollowUpTime)

            put("priorityLevel", priorityLevel.ifBlank { "Medium" })
            put("internalNotes", internalNotes.trim())
            put("customerNotes", customerNotes.trim())
            put("status", lifecycleStatus.ifBlank { "Active" })
        }

        val attachmentParts = buildLeadAttachmentParts(context, attachments)

        if (isCreate) {
            salesViewModel.createLead(fields, attachmentParts)
        } else if (isEdit && l != null) {
            salesViewModel.updateLeadById(l.id, fields, attachmentParts)
        }
    }

    LaunchedEffect(leadState) {
        if (!isCreate) return@LaunchedEffect
        when (val state = leadState) {
            is SaleState.Success<*> -> {
                isUserInteracted = false
                initialFormSnapshot = currentFormSnapshot
                onBack()
            }
            is SaleState.Error -> {
                validationError = state.message
            }
            else -> Unit
        }
    }

    LaunchedEffect(updateState) {
        if (!isEdit) return@LaunchedEffect
        when (val state = updateState) {
            is SaleState.Success<*> -> {
                isUserInteracted = false
                initialFormSnapshot = currentFormSnapshot
                successMessage = "Lead updated successfully"
                salesViewModel.fetchTableLeads()
                delay(1000)
                salesViewModel.resetUpdateState()
                onBack()
            }
            is SaleState.Error -> {
                validationError = "Update failed: ${state.message}"
                salesViewModel.resetUpdateState()
            }
            else -> Unit
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                val displayBadge = if (isLeadConverted) {
                    "Converted"
                } else {
                    leadStatusMap.entries.firstOrNull { it.value == pipelineStatus }?.key ?: pipelineStatus
                }
                LeadFormTopBar(
                    title = if (isCreate) "Create Lead" else if (isEdit) "Edit Lead" else "View Lead",
//                    badgeText = displayBadge,
                    onClose = handleAttemptBack,
                    isConverted = isLeadConverted,
                    isViewMode = isView, // Controls visibility so conversion options appear only in VIEW mode
                    onConvertToOpportunity = onConvertToOpportunity
                )
                HorizontalDivider(color = title_border)

                // Show validation error or success message banner at the top
                AnimatedVisibility(visible = validationError != null || successMessage != null) {
                    val isSuccess = successMessage != null && validationError == null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSuccess) greenBg else redBg)
                            .padding(horizontal = tokens.screenPadding, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = validationError ?: successMessage.orEmpty(),
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (isSuccess) darkGreenBg else redText,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = if (isSuccess) darkGreenBg else redText,
                            modifier = Modifier
                                .size(tokens.iconSize * 0.9f)
                                .clickable {
                                    validationError = null
                                    successMessage = null
                                }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    item {
                        Spacer(Modifier.height(tokens.screenPadding * 0.75f))
                        Box(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
                            LeadInfoBanner("Complete all mandatory fields marked with an asterisk (*).")
                        }
                    }

                    // Duplicate notice can be enabled here once LeadEntity exposes isDuplicate

                    // Section 1: Lead Information
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_person),
                            title = "Lead Information",
                            expanded = expandedSection == "lead_info",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "lead_info") "" else "lead_info"
                            }
                        ) {
                            Text("Core branch, inquiry, and ownership details", fontSize = tokens.caption, color = headerGrey)
                            Spacer(Modifier.height(14.dp))

                            FormDropdown(
                                label = "Branch Location *",
                                value = selectedBranchLabel.ifEmpty { "Select Branch" },
                                expanded = branchExpanded,
                                onExpandChange = { branchExpanded = it },
                                options = branchOptions,
                                onOptionSelected = { label ->
                                    isUserInteracted = true
                                    if (errorField == "branchId") errorField = null
                                    selectedBranchId = branchIdMap[label] ?: ""
                                },
                                isError = errorField == "branchId",
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormDropdown(
                                label = "Lead Source",
                                value = leadSourceMap.entries.firstOrNull { it.value == leadSource }?.key ?: leadSource.ifEmpty { "Select an option" },
                                expanded = leadSourceExpanded,
                                onExpandChange = { leadSourceExpanded = it },
                                options = leadSourceOptions,
                                onOptionSelected = { label -> leadSource = leadSourceMap[label] ?: label },
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Enquiry Date", isRequired = true)
                            DatePickerField(
                                value = enquiryDate,
                                onDateSelected = { enquiryDate = it },
                                isError = errorField == "enquiryDate",
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormDropdown(
                                label = "Lead Owner / Assigned Rep",
                                value = leadOwnerLabel.ifEmpty { "Select an option" },
                                expanded = leadOwnerExpanded,
                                onExpandChange = { leadOwnerExpanded = it },
                                options = staffDisplayList,
                                onOptionSelected = { label -> leadOwner = staffIdMap[label] ?: "" },
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormDropdown(
                                label = "Lead Pipeline Status",
                                value = leadStatusMap.entries.firstOrNull { it.value == pipelineStatus }?.key ?: pipelineStatus.ifEmpty { "Select an option" },
                                expanded = pipelineStatusExpanded,
                                onExpandChange = { pipelineStatusExpanded = it },
                                options = statusOptions,
                                onOptionSelected = { label -> pipelineStatus = leadStatusMap[label] ?: label },
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormDropdown(
                                label = "Lifecycle Status",
                                value = lifecycleStatus.ifEmpty { "Select an option" },
                                expanded = lifecycleStatusExpanded,
                                onExpandChange = { lifecycleStatusExpanded = it },
                                options = lifecycleStatusOptions,
                                onOptionSelected = { lifecycleStatus = it },
                                enabled = true
                            )
                        }
                    }

                    // Section 2: Customer Identity
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_date_of_birth),
                            title = "Customer Identity",
                            expanded = expandedSection == "customer",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "customer") "" else "customer"
                            }
                        ) {
                            Text("Customer personal identification and communication parameters", fontSize = tokens.caption, color = headerGrey)
                            Spacer(Modifier.height(14.dp))

                            SettingsTabs(
                                tabs = customerTypeTabs,
                                selectedIndex = if (customerType.equals("Corporate", ignoreCase = true)) 1 else 0,
                                onTabSelected = { index ->
                                    customerType = if (index == 0) "Individual" else "Corporate"
                                },
                                containerColor = whiteBg,
                                selectedBackgroundColor = primary_light,
                                selectedTextColor = Primary,
                                unselectedTextColor = TextSecondary,
                                selectedIconColor = Primary,
                                unselectedIconColor = TextSecondary,
                                borderColor = grey_border,
                                cornerRadius = tokens.cardCornerRadius * 0.8f,
                                selectedCornerRadius = tokens.cardCornerRadius * 0.65f
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel(
                                if (customerType.equals("Corporate", ignoreCase = true)) "Company / Client Name" else "Full Name",
                                isRequired = true
                            )
                            FormTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                placeholder = "e.g. John Doe",
                                isError = errorField == "fullName",
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Mobile Number", isRequired = true)
                            PhoneInputField(
                                phoneValue = mobileNumber,
                                onPhoneChange = { mobileNumber = it },
                                onCountryChange = { selectedIso = it.iso },
                                isError = errorField == "mobileNumber",
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Email Address")
                            FormTextField(
                                value = emailAddress,
                                onValueChange = { emailAddress = it },
                                placeholder = "client@example.com",
                                enabled = true
                            )

                            if (!customerType.equals("Corporate", ignoreCase = true)) {
                                Spacer(Modifier.height(14.dp))
                                FormDropdown(
                                    label = "Gender",
                                    value = genderMap.entries.firstOrNull { it.value == gender }?.key ?: gender.ifEmpty { "Select an option" },
                                    expanded = genderExpanded,
                                    onExpandChange = { genderExpanded = it },
                                    options = genderOptions,
                                    onOptionSelected = { label -> gender = genderMap[label] ?: label },
                                    enabled = true
                                )

                                Spacer(Modifier.height(14.dp))
                                FormLabel("Date of Birth")
                                DatePickerField(
                                    value = dateOfBirth,
                                    onDateSelected = { dateOfBirth = it },
                                    enabled = true
                                )
                            }
                        }
                    }

                    // Section 3: Location & Communication
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_location),
                            title = "Location & Communication",
                            expanded = expandedSection == "location",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "location") "" else "location"
                            }
                        ) {
                            Text("Delivery address snapshot & contact preferences", fontSize = tokens.caption, color = headerGrey)
                            Spacer(Modifier.height(14.dp))

                            FormLabel("Flat / Door / Building No")
                            FormTextField(value = flatDoorNo, onValueChange = { flatDoorNo = it }, placeholder = "e.g. Flat 4B, Emerald Tower", enabled = isEditable)

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Street Name / Landmark")
                            FormTextField(value = streetLandmark, onValueChange = { streetLandmark = it }, placeholder = "e.g. MG Road, Near Metro Pillar 120", enabled = isEditable)

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Area / Zone")
                            FormTextField(value = areaZone, onValueChange = { areaZone = it }, placeholder = "e.g. Indiranagar Zone 2", enabled = isEditable)

                            Spacer(Modifier.height(14.dp))
                            FormLabel("City")
                            FormTextField(value = city, onValueChange = { city = it }, placeholder = "e.g. Bengaluru", enabled = isEditable)

                            Spacer(Modifier.height(14.dp))
                            CountryAndStatePicker(
                                selectedCountry = country,
                                selectedState = stateProvince,
                                enabled = isEditable,
                                onCountryChange = { selectedCountry ->
                                    isUserInteracted = true
                                    country = selectedCountry
                                },
                                onStateChange = { selectedState ->
                                    isUserInteracted = true
                                    stateProvince = selectedState
                                }
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Pincode / Postal Code")
                            FormTextField(
                                value = pincode,
                                onValueChange = {
                                    isUserInteracted = true
                                    pincode = it
                                },
                                placeholder = "e.g. 560038",
                                keyboardType = KeyboardType.Number,
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormDropdown(
                                label = "Preferred Contact Method",
                                value = contactMethodMap.entries.firstOrNull { it.value == preferredContact }?.key ?: preferredContact.ifEmpty { "Select an option" },
                                expanded = preferredContactExpanded,
                                onExpandChange = { preferredContactExpanded = it },
                                options = preferredContactOptions,
                                onOptionSelected = { label -> preferredContact = contactMethodMap[label] ?: label },
                                enabled = true
                            )
                        }
                    }

                    // Section 4: Enquiry Details
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_message),
                            title = "Enquiry Details",
                            expanded = expandedSection == "enquiry",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "enquiry") "" else "enquiry"
                            }
                        ) {
                            Text("Order classification, requirements, quantities, and budget", fontSize = tokens.caption, color = headerGrey)
                            Spacer(Modifier.height(14.dp))

                            FormDropdown(
                                label = "Enquiry Classification",
                                value = enquiryTypeMap.entries.firstOrNull { it.value == enquiryClassification }?.key ?: enquiryClassification.ifEmpty { "Select an option" },
                                expanded = enquiryClassificationExpanded,
                                onExpandChange = { enquiryClassificationExpanded = it },
                                options = enquiryClassificationOptions,
                                onOptionSelected = { label -> enquiryClassification = enquiryTypeMap[label] ?: label },
                                enabled = true
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Required Completion Date", isRequired = true)
                            DatePickerField(
                                value = requiredCompletionDate,
                                onDateSelected = { requiredCompletionDate = it },
                                isError = errorField == "requiredCompletionDate",
                                enabled = true
                            )

                            Spacer(Modifier.height(tokens.extraPadding))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Garment Specifications *",
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Specify garment templates, categories, and expected quantities",
                                        fontSize = tokens.caption,
                                        color = headerGrey
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                TextButton(
                                    onClick = { garmentSpecs = garmentSpecs + LeadGarmentItemRow() },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add",
                                        tint = Primary,
                                        modifier = Modifier.size(tokens.iconSize * 0.8f)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Add Garment",
                                        fontSize = tokens.caption,
                                        color = Primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(Modifier.height(tokens.extraPadding * 0.6f))
                            if (errorField == "garmentSpecifications" && validationError != null) {
                                Text(
                                    text = validationError.orEmpty(),
                                    fontSize = tokens.caption,
                                    color = redText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(6.dp))
                            }

                            garmentSpecs.forEachIndexed { index, specRow ->
                                var templateExpanded by remember { mutableStateOf(false) }
                                var categoryExpanded by remember { mutableStateOf(false) }

                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                    border = BorderStroke(1.dp, BorderGray)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Garment Item #${index + 1}", fontSize = tokens.caption, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            if (garmentSpecs.size > 1) {
                                                IconButton(
                                                    onClick = { garmentSpecs = garmentSpecs.filterIndexed { i, _ -> i != index } },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = redText, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(8.dp))
                                        FormDropdown(
                                            label = "GARMENT TEMPLATE *",
                                            value = specRow.templateName.ifEmpty { "Select Garment" },
                                            expanded = templateExpanded,
                                            onExpandChange = { templateExpanded = it },
                                            options = garmentTemplateOptions,
                                            enabled = true,
                                            onOptionSelected = { selectedTemplateName ->
                                                val selectedGarmentId = activeGarments.find {
                                                    (it.displayName?.takeIf { n -> n.isNotBlank() } ?: it.name) == selectedTemplateName
                                                }?.id ?: ""

                                                garmentSpecs = garmentSpecs.mapIndexed { i, row ->
                                                    if (i == index) row.copy(
                                                        templateId = selectedGarmentId,
                                                        templateName = selectedTemplateName,
                                                        categoryId = "",
                                                        categoryName = "",
                                                        isLoadingCategories = true
                                                    ) else row
                                                }

                                                salesViewModel.fetchGarmentCategoriesByGarmentId(selectedGarmentId) { categories ->
                                                    garmentSpecs = garmentSpecs.mapIndexed { i, row ->
                                                        if (i == index) row.copy(
                                                            availableCategories = categories,
                                                            isLoadingCategories = false
                                                        ) else row
                                                    }
                                                }
                                            }
                                        )

                                        Spacer(Modifier.height(8.dp))
                                        FormDropdown(
                                            label = "GARMENT CATEGORY / CUT PROFILE",
                                            value = when {
                                                specRow.isLoadingCategories -> "Loading categories..."
                                                specRow.categoryName.isNotBlank() -> specRow.categoryName
                                                specRow.templateId.isBlank() -> "Select Garment First"
                                                else -> "Select Category"
                                            },
                                            expanded = categoryExpanded && !specRow.isLoadingCategories && specRow.templateId.isNotBlank(),
                                            onExpandChange = { categoryExpanded = it },
                                            options = specRow.availableCategories.map { it.displayName }.filter { it.isNotBlank() },
                                            enabled = isEditable,
                                            onOptionSelected = { selectedCategoryName ->
                                                val selectedCatId = specRow.availableCategories.find {
                                                    it.displayName == selectedCategoryName
                                                }?.id ?: ""

                                                garmentSpecs = garmentSpecs.mapIndexed { i, row ->
                                                    if (i == index) row.copy(
                                                        categoryId = selectedCatId,
                                                        categoryName = selectedCategoryName
                                                    ) else row
                                                }
                                            }
                                        )

                                        Spacer(Modifier.height(8.dp))
                                        FormLabel("QUANTITY *")
                                        FormTextField(
                                            value = specRow.quantity,
                                            onValueChange = { qty ->
                                                garmentSpecs = garmentSpecs.mapIndexed { i, row ->
                                                    if (i == index) row.copy(quantity = qty) else row
                                                }
                                            },
                                            keyboardType = KeyboardType.Number,
                                            enabled = true
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))
                            Text("Customer Expected Budget Range (${formatCurrency()})", fontSize = tokens.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))

                            FormLabel("MINIMUM BUDGET (${formatCurrency()})")
                            FormTextField(
                                value = minBudget,
                                onValueChange = {
                                    isUserInteracted = true
                                    if (errorField == "budgetMin") errorField = null
                                    minBudget = it
                                },
                                placeholder = "e.g. 1500",
                                keyboardType = KeyboardType.Number,
                                isError = errorField == "budgetMin",
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("MAXIMUM BUDGET (${formatCurrency()})")
                            FormTextField(
                                value = maxBudget,
                                onValueChange = {
                                    isUserInteracted = true
                                    if (errorField == "budgetMax") errorField = null
                                    maxBudget = it
                                },
                                placeholder = "e.g. 50000",
                                keyboardType = KeyboardType.Number,
                                isError = errorField == "budgetMax",
                                enabled = isEditable
                            )
                        }
                    }

                    // Section 5: Fabric Information
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_file),
                            title = "Fabric Information",
                            expanded = expandedSection == "fabric",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "fabric") "" else "fabric"
                            },
                            showArrow = false,
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Fabric Provided?", fontSize = tokens.caption, color = headerGrey)
                                    Spacer(Modifier.width(8.dp))
                                    MiniSwitch(
                                        checked = fabricProvided,
                                        onCheckedChange = { checked ->
                                            isUserInteracted = true
                                            fabricProvided = checked
                                            if (checked) expandedSection = "fabric"
                                        },
                                        enabled = isEditable
                                    )
                                }
                            }
                        ) {
                            Text("Customer-provided or store-procured fabric details", fontSize = tokens.caption, color = headerGrey)
                            if (fabricProvided) {
                                Spacer(Modifier.height(14.dp))

                                FormDropdown(
                                    label = "Fabric Source",
                                    value = fabricSourceMap.entries.firstOrNull { it.value == fabricSource }?.key ?: fabricSource.ifEmpty { "Select an option" },
                                    expanded = fabricSourceExpanded,
                                    onExpandChange = { fabricSourceExpanded = it },
                                    options = fabricSourceOptions,
                                    onOptionSelected = { label -> fabricSource = fabricSourceMap[label] ?: label },
                                    enabled = isEditable
                                )

                                Spacer(Modifier.height(14.dp))
                                FormLabel("Fabric Notes & Material Details")
                                FormTextArea(
                                    value = fabricNotes,
                                    onValueChange = { fabricNotes = it },
                                    enabled = isEditable
                                )
                            }
                        }
                    }

                    // Section 6: Appointment & Staff Assignment
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_calendar),
                            title = "Appointment & Staff Assignment",
                            expanded = expandedSection == "appointment",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "appointment") "" else "appointment"
                            },
                            showArrow = false,
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
//                                    Text("Appointment Required?", fontSize = tokens.caption, color = headerGrey)
//                                    Spacer(Modifier.width(8.dp))
                                    MiniSwitch(
                                        checked = appointmentRequired,
                                        onCheckedChange = { checked ->
                                            isUserInteracted = true
                                            appointmentRequired = checked
                                            if (checked) expandedSection = "appointment"
                                        },
                                        enabled = isEditable
                                    )
                                }
                            }
                        ) {
                            Text("Assigned Staff, measurement schedule, and follow-up priority", fontSize = tokens.caption, color = headerGrey)
                            Spacer(Modifier.height(14.dp))

                            FormDropdown(
                                label = "Assigned Staff",
                                value = assignedStaffLabel.ifEmpty { "Select an option" },
                                expanded = assignedStaffExpanded,
                                onExpandChange = { assignedStaffExpanded = it },
                                options = staffDisplayList,
                                onOptionSelected = { label -> assignedStaff = staffIdMap[label] ?: "" },
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormDropdown(
                                label = "Priority Level",
                                value = priorityMap.entries.firstOrNull { it.value == priorityLevel }?.key ?: priorityLevel.ifEmpty { "Select an option" },
                                expanded = priorityLevelExpanded,
                                onExpandChange = { priorityLevelExpanded = it },
                                options = priorityOptions,
                                onOptionSelected = { label -> priorityLevel = priorityMap[label] ?: label },
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Next Follow-up Date")
                            DatePickerField(
                                value = nextFollowUpDate,
                                onDateSelected = {
                                    isUserInteracted = true
                                    nextFollowUpDate = it
                                },
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Next Follow-up Time")
                            TimePickerField(
                                value = nextFollowUpTime,
                                onTimeSelected = {
                                    isUserInteracted = true
                                    nextFollowUpTime = it
                                },
                                enabled = isEditable
                            )

                            if (appointmentRequired) {
                                Spacer(Modifier.height(14.dp))
                                FormLabel("Appointment Date", isRequired = true)
                                DatePickerField(
                                    value = appointmentDate,
                                    onDateSelected = {
                                        isUserInteracted = true
                                        if (errorField == "appointmentDate") errorField = null
                                        appointmentDate = it
                                    },
                                    isError = errorField == "appointmentDate",
                                    enabled = isEditable
                                )

                                Spacer(Modifier.height(14.dp))
                                FormLabel("Appointment Time", isRequired = true)
                                TimePickerField(
                                    value = appointmentTime,
                                    onTimeSelected = {
                                        isUserInteracted = true
                                        if (errorField == "appointmentTime") errorField = null
                                        appointmentTime = it
                                    },
                                    enabled = isEditable
                                )
                                if (errorField == "appointmentTime" && validationError != null) {
                                    Text(
                                        text = validationError.orEmpty(),
                                        fontSize = tokens.label,
                                        color = redText,
                                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                                    )
                                }

                                Spacer(Modifier.height(14.dp))
                                FormDropdown(
                                    label = "Appointment Status",
                                    value = appointmentStatusMap.entries.firstOrNull { it.value == appointmentStatus }?.key ?: appointmentStatus.ifEmpty { "Select an option" },
                                    expanded = appointmentStatusExpanded,
                                    onExpandChange = { appointmentStatusExpanded = it },
                                    options = appointmentStatusOptions,
                                    onOptionSelected = { label -> appointmentStatus = appointmentStatusMap[label] ?: label },
                                    enabled = isEditable
                                )
                            }
                        }
                    }

                    // Section 7: Notes & References
                    item {
                        AccordionSection(
                            iconPainter = painterResource(R.drawable.ic_file),
                            title = "Notes & References",
                            expanded = expandedSection == "notes",
                            onHeaderClick = {
                                expandedSection = if (expandedSection == "notes") "" else "notes"
                            }
                        ) {
                            Text("Internal tailor memos, customer notes, and reference files", fontSize = tokens.caption, color = headerGrey)
                            Spacer(Modifier.height(14.dp))

                            FormLabel("Internal Staff Notes (Private)")
                            FormTextArea(
                                value = internalNotes,
                                onValueChange = { internalNotes = it },
                                enabled = isEditable
                            )

                            Spacer(Modifier.height(14.dp))
                            FormLabel("Customer Facing Notes")
                            FormTextArea(
                                value = customerNotes,
                                onValueChange = {
                                    isUserInteracted = true
                                    customerNotes = it
                                },
                                enabled = isEditable
                            )

                            // Reference Files / Sketches (reusing ImageUploadSection, max 5 files)
                            Spacer(Modifier.height(14.dp))
                            FormLabel("Reference Files / Sketches")
                            ImageUploadSection(
                                selectedImages = attachments,
                                onBrowseClick = {
                                    if (attachments.size < 5) {
                                        attachmentPickerLauncher.launch("*/*")
                                    }
                                },
                                onRemoveImage = { uri ->
                                    isUserInteracted = true
                                    attachments = attachments.filterNot { it == uri }
                                },
                                maxFiles = 5,
                                title = "Upload Reference Attachments",
                                subtitle = "Add your reference files or sketches here (up to 5 files max)",
                                supportedFormatsText = "Only support .jpg, .png, .pdf and .svg files"
                            )
                        }
                    }

                    item {
                        Spacer(Modifier.height(tokens.extraPadding))
                    }
                }
            }

            // Fixed bottom action bar using reusable StepNavigationFab
            StepNavigationFab(
                showBack = true,
                backLabel = "Cancel",
                showBackArrow = false,
                onBack = handleAttemptBack,
                trailingAction = TrailingFabAction.Update(
                    label = if (isCreate) "Create Lead" else "Save Changes",
                    isLoading = leadState is SaleState.Loading || updateState is SaleState.Loading,
                    onClick = { submitLeadForm() }
                ),
                showTrailingArrow = false,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showDiscardConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmDialog = false },
            containerColor = whiteBg,
            title = {
                Text(
                    text = "Unsaved Changes",
                    fontSize = tokens.h2,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "You have unsaved changes. Are you sure you want to discard them and leave this page?",
                    fontSize = tokens.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardConfirmDialog = false
                        isUserInteracted = false
                        onBack()
                    }
                ) {
                    Text("Discard", color = redText, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirmDialog = false }) {
                    Text("Stay", color = Primary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
    }
}

@Composable
fun LeadScreenContent(
    onCreateLead: () -> Unit = {},
    onViewLead: () -> Unit = {},
    onEditLead: () -> Unit = {},
    onClose: () -> Unit = {},
    onBreadCrumbClick: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current
    val salesViewModel: SalesViewModel = hiltViewModel()

    val leads by salesViewModel.tableLeads.collectAsStateWithLifecycle()
    val isLoading by salesViewModel.isLoadingTableLeads.collectAsStateWithLifecycle()
    val tableError by salesViewModel.tableError.collectAsStateWithLifecycle()
    val deleteState by salesViewModel.deleteState.collectAsStateWithLifecycle()
    val updateState by salesViewModel.updateState.collectAsStateWithLifecycle()
    val leadState by salesViewModel.leadState.collectAsStateWithLifecycle()

    val salesStatuses by salesViewModel.salesStatuses.collectAsStateWithLifecycle()
    val staffList by salesViewModel.staffList.collectAsStateWithLifecycle()

    var actionMenuLeadId by remember { mutableStateOf<String?>(null) }
    var leadToDelete by remember { mutableStateOf<LeadTableItem?>(null) }
    var isLoadingEdit by remember { mutableStateOf(false) }
    var isLoadingView by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    val filterDrawerState = rememberFilterDrawerState()
    var searchQuery by remember { mutableStateOf("") }

    var filterSections by remember {
        mutableStateOf(getDefaultLeadFilterSections())
    }

    var successMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(salesStatuses, leads) {
        val dynamicSources = leads.map { it.effectiveSource }.filter { it.isNotBlank() && it != "—" }.distinct()
        val apiStatusNames = salesStatuses.map { it.name }.filter { it.isNotBlank() }

        filterSections = filterSections.map { section ->
            when (section.title) {
                "Lead Status", "Status" -> {
                    val existingSelected = section.options.filter { it.isSelected }.map { it.label }.toSet()
                    val allLabels = (section.options.map { it.label } + apiStatusNames).distinct()
                    section.copy(
                        options = allLabels.map { label ->
                            FilterOption(
                                id = label.lowercase().replace(" ", "_"),
                                label = label,
                                isSelected = label in existingSelected
                            )
                        }
                    )
                }
                "Source" -> {
                    val existingSelected = section.options.filter { it.isSelected }.map { it.label }.toSet()
                    val allLabels = (section.options.map { it.label } + dynamicSources).distinct()
                    section.copy(
                        options = allLabels.map { label ->
                            FilterOption(id = label.lowercase().replace(" ", "_"), label = label, isSelected = label in existingSelected)
                        }
                    )
                }
                else -> section
            }
        }
    }

    LaunchedEffect(Unit) {
        salesViewModel.fetchTableLeads()
        salesViewModel.fetchStaff()
//        salesViewModel.fetchGarmentCategories()
//        salesViewModel.fetchSalesData()
    }

    LaunchedEffect(leadState) {
        when (val state = leadState) {
            is SaleState.Success<*> -> {
                successMessage = "Lead Created Successfully"
                salesViewModel.resetLeadState()
//                salesViewModel.fetchSalesData()
                salesViewModel.fetchTableLeads()
            }
            is SaleState.Error -> {
                errorMessage = state.message
                salesViewModel.resetLeadState()
            }
            else -> Unit
        }
    }

    LaunchedEffect(deleteState) {
        when (val currentState = deleteState) {
            is SaleState.Loading -> { isDeleting = true }
            is SaleState.Success<*> -> {
                isDeleting = false
                successMessage = "Lead Deleted Successfully"
                salesViewModel.resetDeleteState()
                salesViewModel.fetchTableLeads()
            }
            is SaleState.Error -> {
                isDeleting = false
                errorMessage = "Failed to delete lead: ${currentState.message}"
                salesViewModel.resetDeleteState()
            }
            else -> { isDeleting = false }
        }
    }

    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is SaleState.Success<*> -> {
                successMessage = "Lead Updated Successfully"
                salesViewModel.fetchTableLeads()
                salesViewModel.resetUpdateState()
            }
            is SaleState.Error -> {
                errorMessage = "Failed to update lead: ${state.message}"
                salesViewModel.resetUpdateState()
            }
            else -> Unit
        }
    }

    val activeFilterCount by remember(filterSections) {
        derivedStateOf {
            filterSections.sumOf { section ->
                section.options.count { it.isSelected }
            }
        }
    }

    // Display all leads in the table matching filters and enforce unique IDs for LazyColumn
    val filteredLeads by remember(leads, searchQuery, filterSections) {
        derivedStateOf {
            leads.distinctBy { it.id }.filter { lead ->
                val personName = lead.name
                val enquiryType = lead.enquiryType ?: ""
                val matchesSearch = searchQuery.isBlank() ||
                        personName.contains(searchQuery, ignoreCase = true) ||
                        enquiryType.contains(searchQuery, ignoreCase = true)

                val statusName = lead.effectiveStatus
                val selectedStatusLabels = filterSections.find { it.title == "Lead Status" || it.title == "Status" }
                    ?.options?.filter { it.isSelected }?.map { it.label } ?: emptyList()
                val matchesStatus = selectedStatusLabels.isEmpty() ||
                        selectedStatusLabels.any { it.equals(statusName, ignoreCase = true) }

                val selectedSourceLabels = filterSections.find { it.title == "Source" }
                    ?.options?.filter { it.isSelected }?.map { it.label } ?: emptyList()
                val matchesSource = selectedSourceLabels.isEmpty() ||
                        selectedSourceLabels.any { it.equals(lead.effectiveSource, ignoreCase = true) }

                val selectedPriorityLabels = filterSections.find { it.title == "Priority" }
                    ?.options?.filter { it.isSelected }?.map { it.label } ?: emptyList()
                val matchesPriority = selectedPriorityLabels.isEmpty() ||
                        selectedPriorityLabels.any { it.equals(lead.priorityLevel, ignoreCase = true) }

                val selectedEnquiryLabels = filterSections.find { it.title == "Enquiry Type" }
                    ?.options?.filter { it.isSelected }?.map { it.label } ?: emptyList()
                val matchesEnquiry = selectedEnquiryLabels.isEmpty() ||
                        selectedEnquiryLabels.any { it.equals(enquiryType, ignoreCase = true) }

                matchesSearch && matchesStatus && matchesSource && matchesPriority && matchesEnquiry
            }
        }
    }

    val listState = rememberLazyListState()
    val isLoadingMore by salesViewModel.isLoadingMore.collectAsStateWithLifecycle()
    val canLoadMore by salesViewModel.canLoadMore.collectAsStateWithLifecycle()

    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 2
        }
            .distinctUntilChanged()
            .collect { nearEnd ->
                if (nearEnd && canLoadMore && !isLoadingMore && !isLoading) {
                    salesViewModel.loadMoreLeads()
                }
            }
    }

    fun resolveStatusBadge(lead: LeadTableItem): Pair<String, Pair<Color, Color>> {
        val statusName = lead.effectiveStatus
        return when {
            statusName.contains("Convert", ignoreCase = true) ->
                "Converted to Opportunity" to (greenBg to darkGreenBg)
            statusName.contains("New", ignoreCase = true) || statusName.equals("NEW", ignoreCase = true) ->
                "New Enquiry" to (primary_light to Primary)
            statusName.contains("Quot", ignoreCase = true) || statusName.equals("QUOTED", ignoreCase = true) ->
                "Quoted" to (yellowBg to yellowText)
            statusName.contains("Follow", ignoreCase = true) || statusName.contains("Pending", ignoreCase = true) ->
                "Follow-up" to (redBg to redText)
            statusName.contains("Lost", ignoreCase = true) ->
                "Lost" to (grey_border to headerGrey)
            statusName.contains("Qualified", ignoreCase = true) ->
                "Qualified" to (greenBg to darkGreenBg)
            else -> (statusName.ifBlank { "—" }) to (grey_border to mutedText)
        }
    }

    fun onViewClicked(lead: LeadTableItem) {
        actionMenuLeadId = null
        isLoadingView = true
        salesViewModel.fetchLeadDetails(lead.id) { success ->
            isLoadingView = false
            if (success) onViewLead()
            else {
                errorMessage = "Failed to load lead details"
                salesViewModel.selectLead(lead.toLeadEntity())
                onViewLead()
            }
        }
    }

    fun onEditClicked(lead: LeadTableItem) {
        actionMenuLeadId = null
        isLoadingEdit = true
        salesViewModel.fetchLeadDetails(lead.id) { success ->
            isLoadingEdit = false
            if (success) onEditLead()
            else {
                errorMessage = "Failed to load lead details for editing"
                salesViewModel.selectLead(lead.toLeadEntity())
                onEditLead()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FabScaffold(
            fab = FabConfig(
                label = "Create Lead",
                icon = Icons.Default.Add,
                onClick = onCreateLead,
                bottomPadding = 50.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TitleBar(title = "Lead Management", onClose = onClose)
                }
                HorizontalDivider(color = title_border)

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search Leads...",
                            filterCount = activeFilterCount,
                            accentColor = BluePrimary,
                            borderColor = BorderGray,
                            textSecondaryColor = TextSecondary,
                            onFilterClick = { filterDrawerState.open() }
                        )

                        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            when {
                                isLoading && leads.isEmpty() -> {
                                    ListSkeleton()
                                }
                                tableError != null && leads.isEmpty() -> {
                                    AppErrorState(
                                        title = "Failed to load Leads",
                                        message = "Something went wrong. Please check your connection and try again.",
                                        onRetry = { salesViewModel.fetchTableLeads() }
                                    )
                                }
                                filteredLeads.isEmpty() -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(whiteBg, RoundedCornerShape(tokens.cardCornerRadius)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(tokens.screenPadding * 2.5f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            val hasFilters = filterSections.any { section -> section.options.any { it.isSelected } }
                                            Text(
                                                text = if (searchQuery.isNotBlank() || hasFilters) "No matching leads found" else "No Leads Yet",
                                                fontSize = tokens.h2,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = if (searchQuery.isNotBlank() || hasFilters) "Try adjusting your search or filter" else "Start by creating your first lead",
                                                fontSize = tokens.bodyMedium,
                                                color = mutedText
                                            )
                                            Spacer(Modifier.height(20.dp))
                                            Button(
                                                onClick = onCreateLead,
                                                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                                                contentPadding = PaddingValues(
                                                    horizontal = tokens.screenPadding,
                                                    vertical = tokens.screenPadding * 0.6f
                                                )
                                            ) {
                                                Text(
                                                    text = "Create Lead",
                                                    fontSize = tokens.bodyMedium,
                                                    color = whiteBg,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        LazyColumn(
                                            state = listState,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        ) {
                                            items(filteredLeads, key = { it.id }) { lead ->
                                                val (badgeText, badgeColors) = resolveStatusBadge(lead)
                                                val (bgColor, textColor) = badgeColors

                                                // Determine whether the lead is in a Qualified or Converted state
                                                val isQualifiedOrConverted = lead.effectiveStatus.equals("Qualified", ignoreCase = true) ||
                                                        lead.leadStatus.equals("Qualified", ignoreCase = true)

                                                // Build actions dynamically; suppress "Edit" if the lead is already qualified
                                                val cardActions = buildList {
                                                    add(
                                                        MenuAction(
                                                            label = "View",
                                                            icon = Icons.Default.Visibility,
                                                            enabled = !isLoadingView
                                                        ) {
                                                            onViewClicked(lead)
                                                        }
                                                    )

                                                    if (!isQualifiedOrConverted) {
                                                        add(
                                                            MenuAction(
                                                                label = "Edit",
                                                                icon = Icons.Default.Edit,
                                                                enabled = !isLoadingEdit
                                                            ) {
                                                                onEditClicked(lead)
                                                            }
                                                        )
                                                    }

                                                    add(
                                                        MenuAction(
                                                            label = "Delete",
                                                            icon = Icons.Default.Delete,
                                                            tint = redText,
                                                            textColor = redText,
                                                            enabled = !isDeleting
                                                        ) {
                                                            leadToDelete = lead
                                                        }
                                                    )
                                                }
                                                DataCard(
                                                    item = lead,
                                                    dateText = "Order ID: ${lead.id.takeLast(6).uppercase()}",
                                                    showDateIcon = false,
                                                    topBadgeText = badgeText,
                                                    topBadgeTextColor = textColor,
                                                    topBadgeBgColor = bgColor,
                                                    title = lead.name,
                                                    subtitle = "${formatLeadDate(lead.requiredDate?.ifBlank { "—" })} • ${lead.garmentName} • Qty ${lead.effectiveQuantity}",
                                                    footerFields = listOf(
                                                        DataCardField(
                                                            icon = Icons.Default.AttachMoney,
                                                            iconTint = Primary,
                                                            iconBackgroundColor = primary_light,
                                                            iconCircleSize = 24.dp,
                                                            text = "${formatCurrency()}${formatIndianNumber(lead.minBudget)} - ${formatCurrency()}${formatIndianNumber(lead.maxBudget)}",
                                                            textColor = TextLog
                                                        )
                                                    ),
                                                    actions = cardActions
                                                )
                                            }

                                            if (isLoadingMore) {
                                                item {
                                                    ThreeDotLoading()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    FilterDrawer(
                        state = filterDrawerState,
                        title = "Filters",
                        sections = filterSections,
                        onApply = { updatedSections -> filterSections = updatedSections },
                        onClearAll = {
                            filterSections = filterSections.map { section ->
                                section.copy(options = section.options.map { option -> option.copy(isSelected = false) })
                            }
                        }
                    )
                }
            }
        }
    }

    if (leadToDelete != null) {
        DeleteModel(
            title = "Delete Lead",
            message = "Are you sure you want to delete this lead? This action cannot be undone.",
            onDismiss = { leadToDelete = null },
            onDelete = {
                salesViewModel.deleteLead(leadToDelete!!.id)
                leadToDelete = null
            }
        )
    }
}
@Composable
fun ViewFieldValue(label: String, value: String?) {
    val tokens = LocalAppTokens.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, fontSize = tokens.caption, color = mutedText, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        if (value != null) {
            Text(value, fontSize = tokens.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Normal)
        }
    }
    HorizontalDivider(color = grey_border, modifier = Modifier.padding(top = 4.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetRangeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 1000f..250000f,
    enabled: Boolean = true
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        colors = SliderDefaults.colors(
            thumbColor = Primary,
            activeTrackColor = Primary,
            inactiveTrackColor = grey_border
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(whiteBg, CircleShape)
                    .border(3.dp, Primary, CircleShape)
            )
        },
        track = { sliderState ->
            val fraction = (sliderState.value - sliderState.valueRange.start) /
                    (sliderState.valueRange.endInclusive - sliderState.valueRange.start)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(grey_border)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Primary)
                )
            }
        }
    )
}

@Composable
fun BudgetRangeLabels(
    currentValue: Int,
    min: Int = 1000,
    max: Int = 250000
) {
    val tokens = LocalAppTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${formatCurrency()}${formatIndianNumber(min)}", fontSize = tokens.caption, color = headerGrey)
        Text("${formatCurrency()}${formatIndianNumber(currentValue)}", fontSize = tokens.caption, fontWeight = FontWeight.Bold, color = Primary)
        Text("${formatCurrency()}${formatIndianNumber(max)}", fontSize = tokens.caption, color = headerGrey)
    }
}

private fun buildLeadAttachmentParts(
    context: Context,
    uris: List<Uri>
): List<MultipartBody.Part> {
    return uris.mapIndexedNotNull { index, uri ->
        try {
            val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
            var fileName = "attachment_$index"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex) ?: fileName
                }
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@mapIndexedNotNull null
            val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData("attachments", fileName, requestBody)
        } catch (_: Exception) {
            null
        }
    }
}