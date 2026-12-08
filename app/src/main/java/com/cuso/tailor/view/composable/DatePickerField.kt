@file:Suppress(
    "UNUSED_VALUE", "SpellCheckingInspection", "GrazieInspection",
    "AssignedValueIsNeverRead", "unused_variable", "unused_parameter",
    "UnusedMaterial3ScaffoldPaddingParameter"
)
package com.cuso.tailor.view.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.PrimaryBorder
import com.cuso.tailor.ui.theme.TextLog
import com.cuso.tailor.ui.theme.disabledbox
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.iconMuted
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.AppLoadingManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ─────────────────────────────────────────────────────────────
// PALETTE
// ─────────────────────────────────────────────────────────────

data class DatePickerPalette(
    val surface: Color,
    val text: Color,
    val subtext: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val link: Color,
    val icon: Color,
    val divider: Color,
    val outline: Color,
    val fieldFill: Color
)

typealias TimePickerPalette = DatePickerPalette

private val LightPickerPalette = DatePickerPalette(
    surface = whiteBg,
    text = title_color,
    subtext = headerGrey,
    accent = Primary,
    onAccent = whiteBg,
    accentSoft = primary_light,
    onAccentSoft = Primary,
    link = Primary,
    icon = TextLog,
    divider = sectionBorder,
    outline = sectionBorder,
    fieldFill = light_grey
)

private val DarkPickerPalette = DatePickerPalette(
    surface = Color(0xFF1E2028),
    text = Color(0xFFECEEF3),
    subtext = Color(0xFF9AA0AE),
    accent = Color(0xFF5B54EA),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFF2B2E45),
    onAccentSoft = Color(0xFFC7D2FE),
    link = Color(0xFFA5B4FC),
    icon = Color(0xFFD1D5DB),
    divider = Color(0xFF2E313B),
    outline = Color(0xFF3A3E4C),
    fieldFill = Color(0xFF2A2D3A)
)

@Composable
private fun rememberDatePickerPalette(): DatePickerPalette {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return if (isDark) DarkPickerPalette else LightPickerPalette
}

private val MonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private fun daysInMonth(year: Int, month: Int): Int =
    Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)

// ─────────────────────────────────────────────────────────────
// DATE PICKER
// ─────────────────────────────────────────────────────────────

@Composable
fun DatePickerField(
    value: String,
    onDateSelected: (String) -> Unit,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    val tokens = LocalAppTokens.current
    var showPicker by remember { mutableStateOf(false) }

    val isAppBusy by AppLoadingManager.busyState.collectAsState()
    val effectiveEnabled = enabled && !isAppBusy

    val palette = rememberDatePickerPalette()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (effectiveEnabled) 1f else 0.6f)
            .then(
                if (isError) Modifier.border(1.dp, redText, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
                else Modifier
            )
    ) {
        FormDateField(
            value = value,
            palette = palette,
            onClick = { if (effectiveEnabled) showPicker = true }
        )

        if (!effectiveEnabled) {
            Box(modifier = Modifier.matchParentSize().clickable(enabled = false) {})
        }
    }

    if (showPicker && effectiveEnabled) {
        CustomDatePickerDialog(
            palette = palette,
            initialDate = value,
            onDismiss = { showPicker = false },
            onConfirm = { day, month, year ->
                onDateSelected(String.format(Locale.US, "%02d-%02d-%04d", day, month, year))
                showPicker = false
            }
        )
    }
}

@Composable
private fun CustomDatePickerDialog(
    palette: DatePickerPalette,
    initialDate: String,
    onDismiss: () -> Unit,
    onConfirm: (day: Int, month: Int, year: Int) -> Unit
) {
    val tokens = LocalAppTokens.current
    val today = remember { Calendar.getInstance() }

    val initial = remember(initialDate) {
        validateAndParseDate(initialDate.filter { it.isDigit() })
    }

    var displayMonth by remember {
        mutableIntStateOf(initial?.second?.minus(1) ?: today.get(Calendar.MONTH))
    }
    var displayYear by remember {
        mutableIntStateOf(initial?.third ?: today.get(Calendar.YEAR))
    }
    var selectedDay by remember {
        mutableIntStateOf(initial?.first ?: today.get(Calendar.DAY_OF_MONTH))
    }

    var isManualEntry by remember { mutableStateOf(false) }
    var manualDigits by remember { mutableStateOf(initialDate.filter { it.isDigit() }) }
    var manualError by remember { mutableStateOf<String?>(null) }

    fun shiftMonth(delta: Int) {
        var m = displayMonth + delta
        var y = displayYear
        if (m < 0) { m = 11; y-- } else if (m > 11) { m = 0; y++ }
        displayMonth = m
        displayYear = y
        selectedDay = selectedDay.coerceAtMost(daysInMonth(y, m))
    }

    val headerText = remember(displayYear, displayMonth, selectedDay) {
        val c = Calendar.getInstance().apply {
            clear()
            set(displayYear, displayMonth, selectedDay)
        }
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(c.time)
    }

    val todayDay: Int? =
        if (displayYear == today.get(Calendar.YEAR) && displayMonth == today.get(Calendar.MONTH))
            today.get(Calendar.DAY_OF_MONTH)
        else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(tokens.screenPadding)
                .widthIn(max = tokens.imageDp * 5.5f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = palette.surface
        ) {
            Column(modifier = Modifier.padding(tokens.cardPadding)) {
                Text(
                    text = if (isManualEntry) "ENTER DATE" else "SELECT DATE",
                    color = palette.subtext,
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = tokens.label * 0.12f
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = tokens.extraPadding * 0.4f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isManualEntry) "Type a date" else headerText,
                        color = palette.text,
                        fontSize = tokens.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(
                        onClick = {
                            isManualEntry = !isManualEntry
                            manualError = null
                        },
                        modifier = Modifier
                            .size(tokens.fieldHeight)
                            .background(palette.accentSoft, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isManualEntry) Icons.Default.CalendarMonth else Icons.Default.Edit,
                            contentDescription = if (isManualEntry) "Switch to calendar" else "Switch to text input",
                            tint = palette.link,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = tokens.extraPadding * 0.8f),
                    color = palette.divider
                )

                if (isManualEntry) {
                    Column {
                        OutlinedTextField(
                            value = manualDigits,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() }
                                if (filtered.length <= 8) {
                                    manualDigits = filtered
                                    manualError = null
                                }
                            },
                            placeholder = { Text("DD-MM-YYYY", color = palette.subtext, fontSize = tokens.bodyMedium) },
                            singleLine = true,
                            isError = manualError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = DateTransformation(),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.accent,
                                unfocusedBorderColor = palette.outline,
                                errorBorderColor = redText,
                                focusedTextColor = palette.text,
                                unfocusedTextColor = palette.text,
                                cursorColor = palette.accent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (manualError != null) {
                            Text(
                                text = manualError!!,
                                color = redText,
                                fontSize = tokens.label,
                                modifier = Modifier.padding(top = tokens.extraPadding * 0.25f, start = tokens.extraPadding * 0.25f)
                            )
                        } else {
                            Text(
                                text = "Format: DD-MM-YYYY",
                                fontSize = tokens.label,
                                color = palette.subtext,
                                modifier = Modifier.padding(top = tokens.extraPadding * 0.25f, start = tokens.extraPadding * 0.25f)
                            )
                        }
                    }
                } else {
                    DatePickerCalendarGrid(
                        palette = palette,
                        displayMonth = displayMonth,
                        displayYear = displayYear,
                        selectedDay = selectedDay,
                        todayDay = todayDay,
                        onDaySelected = { selectedDay = it },
                        onPrevMonth = { shiftMonth(-1) },
                        onNextMonth = { shiftMonth(1) }
                    )
                }

                Spacer(Modifier.height(tokens.extraPadding))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            color = palette.link,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                    Button(
                        onClick = {
                            if (isManualEntry) {
                                if (manualDigits.length < 8) {
                                    manualError = "Incomplete date"
                                } else {
                                    val result = validateAndParseDate(manualDigits)
                                    if (result != null) {
                                        onConfirm(result.first, result.second, result.third)
                                    } else {
                                        manualError = "Invalid date entered"
                                    }
                                }
                            } else {
                                onConfirm(selectedDay, displayMonth + 1, displayYear)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = tokens.cardPadding),
                        modifier = Modifier.height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = "OK",
                            color = palette.onAccent,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun validateAndParseDate(digits: String): Triple<Int, Int, Int>? {
    if (digits.length != 8) return null
    return try {
        val d = digits.substring(0, 2).toInt()
        val m = digits.substring(2, 4).toInt()
        val y = digits.substring(4, 8).toInt()

        val cal = Calendar.getInstance()
        cal.isLenient = false
        cal.set(Calendar.YEAR, y)
        cal.set(Calendar.MONTH, m - 1)
        cal.set(Calendar.DAY_OF_MONTH, d)
        cal.time

        if (y !in 1900..2100) return null

        Triple(d, m, y)
    } catch (_: Exception) {
        null
    }
}

class DateTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 8) text.text.substring(0, 8) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) out += "-"
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return offset
                if (offset <= 3) return offset + 1
                if (offset <= 8) return offset + 2
                return out.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return offset - 1
                if (offset <= 10) return offset - 2
                return trimmed.length
            }
        }
        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

@Composable
fun FormDateField(
    value: String,
    onClick: () -> Unit,
    palette: DatePickerPalette = rememberDatePickerPalette()
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(tokens.fieldHeight)
            .background(whiteBg, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
            .padding(horizontal = tokens.cardPadding * 0.5f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = value.ifEmpty { "dd-mm-yyyy" },
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Normal,
            color = if (value.isEmpty()) mutedText else TextLog,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_calendar_2),
            contentDescription = null,
            tint = iconMuted,
            modifier = Modifier.size(tokens.iconSize)
        )
    }
}

@Composable
private fun DatePickerCalendarGrid(
    palette: DatePickerPalette,
    displayMonth: Int,
    displayYear: Int,
    selectedDay: Int,
    todayDay: Int?,
    onDaySelected: (Int) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${MonthNames[displayMonth]} $displayYear",
            color = palette.text,
            fontWeight = FontWeight.Medium,
            fontSize = tokens.bodyMedium
        )
        Row {
            IconButton(onClick = onPrevMonth, modifier = Modifier.size(tokens.fieldHeight)) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = palette.icon, modifier = Modifier.size(tokens.iconSize))
            }
            IconButton(onClick = onNextMonth, modifier = Modifier.size(tokens.fieldHeight)) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = palette.icon, modifier = Modifier.size(tokens.iconSize))
            }
        }
    }

    Spacer(Modifier.height(tokens.extraPadding * 0.3f))

    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(tokens.fieldHeight * 0.75f),
                contentAlignment = Alignment.Center
            ) {
                Text(d, color = palette.subtext, fontSize = tokens.caption, fontWeight = FontWeight.Medium)
            }
        }
    }

    val calendar = Calendar.getInstance().apply {
        clear()
        set(displayYear, displayMonth, 1)
    }
    val firstDay = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val days = buildList<Int?> {
        repeat(firstDay) { add(null) }
        for (i in 1..maxDays) add(i)
    }

    days.chunked(7).forEach { week ->
        Row(modifier = Modifier.fillMaxWidth()) {
            week.forEach { day ->
                val isSelected = day == selectedDay
                val isToday = day != null && day == todayDay && !isSelected

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) palette.accent else Color.Transparent)
                        .then(
                            if (isToday) Modifier.border(1.5.dp, palette.link, CircleShape)
                            else Modifier
                        )
                        .clickable(enabled = day != null) { day?.let(onDaySelected) },
                    contentAlignment = Alignment.Center
                ) {
                    if (day != null) {
                        Text(
                            text = day.toString(),
                            fontSize = tokens.bodySmall,
                            fontWeight = if (isSelected || isToday) FontWeight.Medium else FontWeight.Normal,
                            color = when {
                                isSelected -> palette.onAccent
                                isToday -> palette.link
                                else -> palette.text
                            }
                        )
                    }
                }
            }
            if (week.size < 7) repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// DATE RANGE PICKER
// ─────────────────────────────────────────────────────────────

private fun dateKey(day: Int, month: Int, year: Int): Int = year * 10000 + month * 100 + day

private fun keyToString(key: Int): String =
    String.format(Locale.US, "%02d-%02d-%04d", key % 100, (key / 100) % 100, key / 10000)

private fun stringToKey(value: String): Int? {
    val parsed = validateAndParseDate(value.filter { it.isDigit() }) ?: return null
    return dateKey(parsed.first, parsed.second, parsed.third)
}

private fun keyToShortLabel(key: Int): String {
    val c = Calendar.getInstance().apply {
        clear()
        set(key / 10000, (key / 100) % 100 - 1, key % 100)
    }
    return SimpleDateFormat("MMM d", Locale.getDefault()).format(c.time)
}

@Composable
fun DateRangePickerField(
    startDate: String,
    endDate: String,
    onRangeSelected: (start: String, end: String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    val tokens = LocalAppTokens.current
    var showPicker by remember { mutableStateOf(false) }

    val isAppBusy by AppLoadingManager.busyState.collectAsState()
    val effectiveEnabled = enabled && !isAppBusy

    val palette = rememberDatePickerPalette()
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.fieldHeight)
            .alpha(if (effectiveEnabled) 1f else 0.6f)
            .background(whiteBg, shape)
            .border(1.dp, if (isError) redText else sectionBorder, shape)
            .clickable(enabled = effectiveEnabled) { showPicker = true }
            .padding(horizontal = tokens.cardPadding * 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = startDate.ifEmpty { "dd-mm-yyyy" },
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Normal,
            color = if (startDate.isEmpty()) mutedText else TextLog,
            maxLines = 1
        )
        Text(
            text = "  to  ",
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Normal,
            color = mutedText,
            maxLines = 1
        )
        Text(
            text = endDate.ifEmpty { "dd-mm-yyyy" },
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Normal,
            color = if (endDate.isEmpty()) mutedText else TextLog,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_calendar_2),
            contentDescription = "Select date range",
            tint = iconMuted,
            modifier = Modifier.size(tokens.iconSize)
        )
    }

    if (showPicker && effectiveEnabled) {
        CustomDateRangePickerDialog(
            palette = palette,
            initialStart = startDate,
            initialEnd = endDate,
            onDismiss = { showPicker = false },
            onConfirm = { start, end ->
                onRangeSelected(start, end)
                showPicker = false
            }
        )
    }
}

@Composable
private fun CustomDateRangePickerDialog(
    palette: DatePickerPalette,
    initialStart: String,
    initialEnd: String,
    onDismiss: () -> Unit,
    onConfirm: (start: String, end: String) -> Unit
) {
    val tokens = LocalAppTokens.current
    val today = remember { Calendar.getInstance() }
    val todayKey = remember {
        dateKey(
            today.get(Calendar.DAY_OF_MONTH),
            today.get(Calendar.MONTH) + 1,
            today.get(Calendar.YEAR)
        )
    }

    val firstStart = remember(initialStart) { stringToKey(initialStart) }
    val firstEnd = remember(initialEnd) { stringToKey(initialEnd) }

    var startKey by remember { mutableStateOf(firstStart) }
    var endKey by remember { mutableStateOf(firstEnd) }
    var editingEnd by remember { mutableStateOf(firstStart != null && firstEnd == null) }

    var displayMonth by remember {
        mutableIntStateOf(firstStart?.let { (it / 100) % 100 - 1 } ?: today.get(Calendar.MONTH))
    }
    var displayYear by remember {
        mutableIntStateOf(firstStart?.let { it / 10000 } ?: today.get(Calendar.YEAR))
    }

    fun shiftMonth(delta: Int) {
        var m = displayMonth + delta
        var y = displayYear
        if (m < 0) { m = 11; y-- } else if (m > 11) { m = 0; y++ }
        displayMonth = m
        displayYear = y
    }

    fun onDayTapped(key: Int) {
        val currentStart = startKey
        val currentEnd = endKey
        if (!editingEnd || currentStart == null) {
            startKey = key
            if (currentEnd != null && currentEnd < key) endKey = null
            editingEnd = true
        } else if (key < currentStart) {
            startKey = key
            endKey = null
        } else {
            endKey = key
            editingEnd = false
        }
    }

    val summaryText = remember(startKey, endKey) {
        val s = startKey
        val e = endKey
        when {
            s == null -> "Select range"
            e == null -> "${keyToShortLabel(s)} - End date"
            else -> "${keyToShortLabel(s)} - ${keyToShortLabel(e)}"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(tokens.screenPadding)
                .widthIn(max = tokens.imageDp * 5.5f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = palette.surface
        ) {
            Column(modifier = Modifier.padding(tokens.cardPadding)) {
                Text(
                    text = "SELECT DATE RANGE",
                    color = palette.subtext,
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = tokens.label * 0.12f
                )
                Spacer(Modifier.height(tokens.extraPadding * 0.4f))
                Text(
                    text = summaryText,
                    color = palette.text,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )

                Spacer(Modifier.height(tokens.extraPadding))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f)
                ) {
                    RangeEndChip(
                        palette = palette,
                        label = "Start date",
                        value = startKey?.let { keyToString(it) } ?: "dd-mm-yyyy",
                        hasValue = startKey != null,
                        active = !editingEnd,
                        enabled = true,
                        onClick = { editingEnd = false },
                        modifier = Modifier.weight(1f)
                    )
                    RangeEndChip(
                        palette = palette,
                        label = "End date",
                        value = endKey?.let { keyToString(it) } ?: "dd-mm-yyyy",
                        hasValue = endKey != null,
                        active = editingEnd,
                        enabled = startKey != null,
                        onClick = { editingEnd = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = tokens.extraPadding * 0.8f),
                    color = palette.divider
                )

                DateRangeCalendarGrid(
                    palette = palette,
                    displayMonth = displayMonth,
                    displayYear = displayYear,
                    startKey = startKey,
                    endKey = endKey,
                    todayKey = todayKey,
                    onDaySelected = { onDayTapped(it) },
                    onPrevMonth = { shiftMonth(-1) },
                    onNextMonth = { shiftMonth(1) }
                )

                Spacer(Modifier.height(tokens.extraPadding))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onConfirm("", "") }) {
                        Text(
                            text = "Clear",
                            color = palette.subtext,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            color = palette.link,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                    Button(
                        onClick = {
                            val s = startKey
                            if (s != null) {
                                val e = endKey ?: s
                                onConfirm(keyToString(s), keyToString(e))
                            }
                        },
                        enabled = startKey != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent,
                            disabledContainerColor = palette.accentSoft,
                            disabledContentColor = palette.subtext
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = tokens.cardPadding),
                        modifier = Modifier.height(tokens.buttonHeight)
                    ) {
                        Text(
                            text = "OK",
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeEndChip(
    palette: DatePickerPalette,
    label: String,
    value: String,
    hasValue: Boolean,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)

    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(if (active) palette.accentSoft else palette.fieldFill)
            .border(
                width = 1.dp,
                color = if (active) palette.accent else palette.outline,
                shape = shape
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(
                horizontal = tokens.extraPadding * 0.75f,
                vertical = tokens.extraPadding * 0.5f
            )
    ) {
        Text(
            text = label,
            fontSize = tokens.caption,
            color = if (active) palette.onAccentSoft else palette.subtext,
            maxLines = 1
        )
        Spacer(Modifier.height(tokens.extraPadding * 0.2f))
        Text(
            text = value,
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            color = when {
                active -> palette.onAccentSoft
                hasValue -> palette.text
                else -> palette.subtext
            },
            maxLines = 1
        )
    }
}

@Composable
private fun DateRangeCalendarGrid(
    palette: DatePickerPalette,
    displayMonth: Int,
    displayYear: Int,
    startKey: Int?,
    endKey: Int?,
    todayKey: Int,
    onDaySelected: (Int) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val endpointShape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${MonthNames[displayMonth]} $displayYear",
            color = palette.text,
            fontWeight = FontWeight.Medium,
            fontSize = tokens.bodyMedium
        )
        Row {
            IconButton(onClick = onPrevMonth, modifier = Modifier.size(tokens.fieldHeight)) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "Previous month",
                    tint = palette.icon,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }
            IconButton(onClick = onNextMonth, modifier = Modifier.size(tokens.fieldHeight)) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Next month",
                    tint = palette.icon,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }
        }
    }

    Spacer(Modifier.height(tokens.extraPadding * 0.3f))

    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(tokens.fieldHeight * 0.75f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = d,
                    color = palette.subtext,
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    val calendar = Calendar.getInstance().apply {
        clear()
        set(displayYear, displayMonth, 1)
    }
    val firstDay = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val days = buildList<Int?> {
        repeat(firstDay) { add(null) }
        for (i in 1..maxDays) add(i)
    }

    Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)) {
        days.chunked(7).forEach { week ->
            val cells: List<Int?> = week + List(7 - week.size) { null }

            Row(modifier = Modifier.fillMaxWidth()) {
                cells.forEach { day ->
                    val key = if (day != null) dateKey(day, displayMonth + 1, displayYear) else null
                    val isStart = key != null && key == startKey
                    val isEnd = key != null && key == endKey
                    val isEndpoint = isStart || isEnd
                    val inRange = key != null && startKey != null && endKey != null &&
                            key > startKey && key < endKey
                    val isToday = key != null && key == todayKey && !isEndpoint && !inRange

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(tokens.fieldHeight)
                            .background(if (inRange) palette.accentSoft else Color.Transparent)
                            .clickable(enabled = key != null) { key?.let(onDaySelected) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (key != null && day != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(if (isEndpoint) endpointShape else RoundedCornerShape(0.dp))
                                    .background(if (isEndpoint) palette.accent else Color.Transparent)
                                    .then(
                                        if (isToday) {
                                            Modifier.border(
                                                1.dp,
                                                palette.link,
                                                endpointShape
                                            )
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    fontSize = tokens.bodySmall,
                                    fontWeight = if (isEndpoint || isToday) FontWeight.Medium else FontWeight.Normal,
                                    color = when {
                                        isEndpoint -> palette.onAccent
                                        inRange -> palette.onAccentSoft
                                        isToday -> palette.link
                                        else -> palette.text
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TIME PICKER
// ─────────────────────────────────────────────────────────────

private fun parseTimeOrDefault(value: String): Pair<Int, Int> {
    if (value.isEmpty()) return Pair(10, 53)

    val hour24 = try {
        val hour = value.substringBefore(":").trim().toInt()
        when {
            value.contains("PM", ignoreCase = true) && hour != 12 -> hour + 12
            value.contains("AM", ignoreCase = true) && hour == 12 -> 0
            else -> hour
        }
    } catch (_: Exception) { 10 }

    val minute = try {
        val parts = value.split(":")
        if (parts.size >= 2) parts[1].take(2).toInt() else 0
    } catch (_: Exception) { 53 }

    return Pair(hour24.coerceIn(0, 23), minute.coerceIn(0, 59))
}

@Composable
fun TimePickerField(
    value: String,
    onTimeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val tokens = LocalAppTokens.current
    var showPicker by remember { mutableStateOf(false) }

    val isAppBusy by AppLoadingManager.busyState.collectAsState()
    val effectiveEnabled = enabled && !isAppBusy

    val palette = rememberDatePickerPalette()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.fieldHeight)
            .alpha(if (effectiveEnabled) 1f else 0.6f)
            .background(whiteBg, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
            .border(1.dp, PrimaryBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
            .clickable(enabled = effectiveEnabled) { showPicker = true }
            .padding(horizontal = tokens.cardPadding * 0.5f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = value.ifEmpty { "Select Time" },
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Normal,
            color = if (value.isEmpty()) mutedText else TextLog
        )
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = iconMuted,
            modifier = Modifier.size(tokens.iconSize)
        )
    }

    if (showPicker && effectiveEnabled) {
        val initial = remember(value) { parseTimeOrDefault(value) }

        CustomTimePickerDialog(
            palette = palette,
            initialHour = initial.first,
            initialMinute = initial.second,
            onDismiss = { showPicker = false },
            onConfirm = { hour24, minute ->
                val displayHour = when {
                    hour24 == 0 -> 12
                    hour24 > 12 -> hour24 - 12
                    else -> hour24
                }
                val amPm = if (hour24 < 12) "AM" else "PM"
                onTimeSelected(String.format(Locale.US, "%02d:%02d %s", displayHour, minute, amPm))
                showPicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomTimePickerDialog(
    palette: TimePickerPalette,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour24: Int, minute: Int) -> Unit
) {
    val tokens = LocalAppTokens.current
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    var showDial by remember { mutableStateOf(true) }

    val colors = TimePickerDefaults.colors(
        clockDialColor = palette.fieldFill,
        clockDialSelectedContentColor = palette.onAccent,
        clockDialUnselectedContentColor = palette.text,
        selectorColor = palette.accent,
        containerColor = palette.surface,
        periodSelectorBorderColor = palette.outline,
        periodSelectorSelectedContainerColor = palette.accentSoft,
        periodSelectorUnselectedContainerColor = Color.Transparent,
        periodSelectorSelectedContentColor = palette.onAccentSoft,
        periodSelectorUnselectedContentColor = palette.subtext,
        timeSelectorSelectedContainerColor = palette.accentSoft,
        timeSelectorUnselectedContainerColor = palette.fieldFill,
        timeSelectorSelectedContentColor = palette.onAccentSoft,
        timeSelectorUnselectedContentColor = palette.text
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(tokens.screenPadding)
                .widthIn(max = tokens.imageDp * 5.5f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            color = palette.surface
        ) {
            Column(modifier = Modifier.padding(tokens.cardPadding)) {
                Text(
                    text = "SELECT TIME",
                    color = palette.subtext,
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = tokens.label * 0.12f
                )

                Spacer(Modifier.height(tokens.extraPadding))

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (showDial) {
                        TimePicker(state = state, colors = colors)
                    } else {
                        TimeInput(state = state, colors = colors)
                    }
                }

                Spacer(Modifier.height(tokens.extraPadding))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showDial = !showDial }) {
                        Icon(
                            imageVector = if (showDial) Icons.Default.Keyboard else Icons.Default.Schedule,
                            contentDescription = if (showDial) "Switch to keyboard input" else "Switch to clock",
                            tint = palette.icon,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = "Cancel",
                                color = palette.link,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.width(tokens.extraPadding * 0.5f))
                        Button(
                            onClick = { onConfirm(state.hour, state.minute) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = tokens.cardPadding),
                            modifier = Modifier.height(tokens.buttonHeight)
                        ) {
                            Text(
                                text = "OK",
                                color = palette.onAccent,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}