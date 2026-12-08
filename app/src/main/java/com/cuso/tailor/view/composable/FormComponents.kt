package com.cuso.tailor.view.composable

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.PanelBg
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextLog
import com.cuso.tailor.ui.theme.TitleColor
import com.cuso.tailor.ui.theme.activity_purple_bg
import com.cuso.tailor.ui.theme.disabledbox
import com.cuso.tailor.ui.theme.iconMuted
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.AppLoadingManager

@Suppress("UNUSED_PARAMETER")
@Composable
fun FormDropdown(
    modifier: Modifier = Modifier,
    label: String? = null,
    value: String = "",
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    options: List<String>,
    onOptionSelected: (String) -> Unit = {},
    isMultiSelect: Boolean = false,
    selectedOptions: List<String> = emptyList(),
    onMultiOptionSelected: (List<String>) -> Unit = {},
    isRequired: Boolean = false,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    maxLines: Int = 1,
    actionContent: (@Composable () -> Unit)? = null
) {
    val tokens = LocalAppTokens.current
    val isAppBusy by AppLoadingManager.busyState.collectAsState()
    val effectiveEnabled = enabled && !isAppBusy

    val density = LocalDensity.current
    var triggerWidthPx by remember { mutableIntStateOf(0) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "DropdownArrowRotation"
    )

    val displayText = remember(value, isMultiSelect, selectedOptions) {
        when {
            isMultiSelect -> {
                if (selectedOptions.isNotEmpty()) {
                    selectedOptions.joinToString(", ")
                } else if (value.isNotBlank() && value != "Select an option") {
                    value
                } else {
                    "Select options"
                }
            }
            value.isNotBlank() -> value
            else -> "Select an option"
        }
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Header row with label and dynamic action content (Buttons, Icons, etc.)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!label.isNullOrEmpty()) {
                FormLabel(text = label, isRequired = isRequired)
            }

            actionContent?.invoke()
        }

        Spacer(Modifier.height(tokens.extraPadding * 0.4f))

        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates -> triggerWidthPx = coordinates.size.width }
                    .height(tokens.fieldHeight)
                    .background(
                        if (effectiveEnabled) whiteBg else light_grey,
                        RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                    )
                    .border(
                        1.dp,
                        if (isError) redText else sectionBorder,
                        RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                    )
                    .clickable(enabled = effectiveEnabled) { onExpandChange(!expanded) }
                    .padding(horizontal = tokens.cardPadding * 0.5f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = displayText,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Normal,
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis,
                    color = when {
                        !effectiveEnabled -> mutedText
                        displayText == "Select an option" || displayText == "Select options" -> mutedText
                        else -> TextLog
                    },
                    modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(Modifier.width(tokens.extraPadding * 0.5f))

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (effectiveEnabled) iconMuted else disabledbox,
                    modifier = Modifier
                        .size(tokens.iconSize)
                        .graphicsLayer { rotationZ = arrowRotation }
                )
            }

            if (effectiveEnabled) {
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { onExpandChange(false) },
                    containerColor = whiteBg,
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                    modifier = Modifier
                        .width(with(density) { triggerWidthPx.toDp() })
                        .heightIn(max = tokens.fieldHeight * 5.5f)
                ) {
                    options.forEach { option ->
                        if (isMultiSelect) {
                            val isSelected = selectedOptions.contains(option)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) activity_purple_bg else Color.Transparent)
                                    .clickable {
                                        val updatedList = if (isSelected) {
                                            selectedOptions - option
                                        } else {
                                            selectedOptions + option
                                        }
                                        onMultiOptionSelected(updatedList)
                                    }
                                    .padding(
                                        horizontal = tokens.cardPadding * 0.5f,
                                        vertical = tokens.extraPadding * 0.6f
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option,
                                    fontSize = tokens.bodySmall,
                                    color = if (isSelected) Primary else TextLog,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                )
                                if (isSelected) {
                                    Spacer(Modifier.weight(1f))
                                    Icon(
                                        painter = painterResource(R.drawable.ic_tick_2),
                                        tint = Primary,
                                        contentDescription = "tick",
                                        modifier = Modifier.size(tokens.iconSize * 0.9f)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = option,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Normal,
                                color = TextLog,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOptionSelected(option)
                                        onExpandChange(false)
                                    }
                                    .padding(
                                        horizontal = tokens.cardPadding * 0.5f,
                                        vertical = tokens.extraPadding * 0.6f
                                    )
                            )
                        }
                    }
                }
            }
        }

        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                fontSize = tokens.label,
                fontWeight = FontWeight.Normal,
                color = redText,
                modifier = Modifier.padding(top = tokens.extraPadding * 0.25f, start = tokens.extraPadding * 0.25f)
            )
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
    trailingText: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    borderColor: Color = sectionBorder,
    textColor: Color = TextLog,
    placeholderColor: Color = mutedText,
    containerColor: Color = whiteBg,
    keyboardCapitalization: androidx.compose.ui.text.input.KeyboardCapitalization =
        androidx.compose.ui.text.input.KeyboardCapitalization.None,
    visualTransformation: VisualTransformation =
        VisualTransformation.None
) {
    val tokens = LocalAppTokens.current

    val isAppBusy by AppLoadingManager.busyState.collectAsState()
    val effectiveEnabled = enabled && !isAppBusy

    val activeBorderColor = if (isError) redText else borderColor
    val activeContainerColor = if (effectiveEnabled) containerColor else light_grey

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.fieldHeight)
            .background(
                activeContainerColor,
                RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
            )
            .border(
                1.dp,
                activeBorderColor,
                RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
            )
            .padding(horizontal = tokens.cardPadding * 0.5f),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.Normal,
                        color = placeholderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = effectiveEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        capitalization = keyboardCapitalization
                    ),
                    visualTransformation = visualTransformation,
                    textStyle = TextStyle(
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Normal,
                        color = if (effectiveEnabled) textColor else textColor.copy(alpha = 0.5f)
                    )
                )
            }

            if (!trailingText.isNullOrBlank()) {
                Spacer(Modifier.width(tokens.extraPadding * 0.6f))
                Text(
                    text = trailingText,
                    fontSize = tokens.bodySmall,
                    color = iconMuted,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
    if (isError && !errorMessage.isNullOrBlank()) {
        Text(
            text = errorMessage,
            fontSize = tokens.label,
            fontWeight = FontWeight.Normal,
            color = redText,
            modifier = Modifier.padding(top = tokens.extraPadding * 0.25f, start = tokens.extraPadding * 0.25f)
        )
    }
}

@Composable
fun FormPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Enter password",
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    borderColor: Color = sectionBorder,
    textColor: Color = TextLog,
    placeholderColor: Color = mutedText,
    containerColor: Color = whiteBg
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val tokens = LocalAppTokens.current

    val isAppBusy by AppLoadingManager.busyState.collectAsState()
    val effectiveEnabled = enabled && !isAppBusy

    val activeBorderColor = if (isError) redText else borderColor
    val activeContainerColor = if (effectiveEnabled) containerColor else light_grey

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.fieldHeight)
            .background(
                activeContainerColor,
                RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
            )
            .border(
                1.dp,
                activeBorderColor,
                RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
            )
            .padding(horizontal = tokens.cardPadding * 0.5f),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.Normal,
                        color = placeholderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = effectiveEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    textStyle = TextStyle(
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Normal,
                        color = if (effectiveEnabled) textColor else textColor.copy(alpha = 0.5f)
                    )
                )
            }

            Spacer(Modifier.width(tokens.extraPadding * 0.6f))

            // Password visibility toggle icon
            Icon(
                painter = if (passwordVisible) painterResource(R.drawable.ic_eye_open) else painterResource(R.drawable.ic_eye_close),
                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                tint = mutedText,
                modifier = Modifier
                    .size(tokens.iconSize)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (effectiveEnabled) {
                            passwordVisible = !passwordVisible
                        }
                    }
            )
        }
    }

    if (isError && !errorMessage.isNullOrBlank()) {
        Text(
            text = errorMessage,
            fontSize = tokens.label,
            fontWeight = FontWeight.Normal,
            color = redText,
            modifier = Modifier.padding(top = tokens.extraPadding * 0.25f, start = tokens.extraPadding * 0.25f)
        )
    }
}

@Composable
fun FormLabel(text: String?, isRequired: Boolean = false) {
    val tokens = LocalAppTokens.current
    Row {
        Text(
            text = text ?: "",
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            color = TextLog
        )
        if (isRequired) {
            Text(
                text = " *",
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = redText
            )
        }
    }
    Spacer(Modifier.height(tokens.extraPadding * 0.4f))
}

@Composable
fun FormTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "",
    minLines: Int = 4,
    maxLines: Int = 6,
    borderColor: Color = sectionBorder,
    focusedBorderColor: Color = Primary,
    textColor: Color = TitleColor,
    placeholderColor: Color = mutedText
) {
    val tokens = LocalAppTokens.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        placeholder = {
            Text(
                text = placeholder,
                color = placeholderColor,
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Normal
            )
        },
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f),
        textStyle = TextStyle(
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Normal,
            color = if (enabled) textColor else textColor.copy(alpha = 0.7f)
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            disabledTextColor = textColor.copy(alpha = 0.7f),
            unfocusedBorderColor = borderColor,
            focusedBorderColor = focusedBorderColor,
            disabledBorderColor = borderColor.copy(alpha = 0.5f),
            focusedContainerColor = whiteBg,
            unfocusedContainerColor = whiteBg,
            disabledContainerColor = PanelBg
        ),
        modifier = modifier.fillMaxWidth()
    )
}