package com.cuso.tailor.view.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.Country
import com.cuso.tailor.model.sales.countries
import com.cuso.tailor.ui.theme.TextLog
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.disabledbox
import com.cuso.tailor.ui.theme.iconMuted
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.whiteBg
import com.google.i18n.phonenumbers.PhoneNumberUtil

// Library instance, no hardcoded data
private val phoneUtil: PhoneNumberUtil = PhoneNumberUtil.getInstance()

// Returns max national number digit length for a given ISO country code
fun maxDigitsFor(iso: String): Int {
    return try {
        val example = phoneUtil.getExampleNumber(iso.uppercase())
        example?.nationalNumber?.toString()?.length ?: 15
    } catch (_: Exception) {
        15 // Safe fallback for unsupported ISO codes
    }
}

// Inserts "-" after the 5th digit visually, underlying value stays plain digits
class PhoneNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = if (digits.length <= 5) {
            digits
        } else {
            "${digits.substring(0, 5)}-${digits.substring(5)}"
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return if (offset <= 5) offset else offset + 1
            }

            override fun transformedToOriginal(offset: Int): Int {
                return if (offset <= 5) offset else (offset - 1).coerceAtMost(digits.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
fun PhoneInputField(
    phoneValue: String,
    onPhoneChange: (String) -> Unit,
    onCountryChange: (Country) -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onRetry: () -> Unit = {},
    showRetryButton: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    val tokens = LocalAppTokens.current
    var expanded by remember { mutableStateOf(false) }
    var selectedCountry by remember {
        mutableStateOf(
            countries.firstOrNull { it.iso == "IN" } ?: countries.first()
        )
    }

    // Per-country max digit limit, derived from libphonenumber
    val maxDigits = maxDigitsFor(selectedCountry.iso)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(tokens.fieldHeight)
                .border(
                    1.dp,
                    if (isError) redText else sectionBorder,
                    RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                )
                .background(
                    if (enabled) whiteBg else light_grey,
                    RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                )
                .padding(horizontal = tokens.cardPadding * 0.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Country picker
            Box {
                Row(
                    modifier = Modifier
                        .then(
                            if (enabled) Modifier.clickable { expanded = true }
                            else Modifier
                        )
                        .padding(end = tokens.extraPadding * 0.5f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedCountry.flag,
                        fontSize = tokens.bodyLarge
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = if (enabled) iconMuted else disabledbox,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(tokens.fieldHeight * 0.45f)
                            .background(disabledbox)
                    )
                    Spacer(modifier = Modifier.width(tokens.extraPadding * 0.5f))
                    Text(
                        text = selectedCountry.code,
                        color = if (enabled) TextLog else mutedText,
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Normal
                    )
                }

                DropdownMenu(
                    expanded = expanded && enabled,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .heightIn(max = tokens.fieldHeight * 8f)
                        .background(whiteBg)
                ) {
                    countries.forEach { country ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${country.flag} ${country.name} (${country.code})",
                                    color = blackTitle,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            onClick = {
                                selectedCountry = country
                                onCountryChange(country)
                                expanded = false
                                val newMax = maxDigitsFor(country.iso)
                                if (phoneValue.length > newMax) {
                                    onPhoneChange(phoneValue.take(newMax))
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.5f))

            // Phone number input
            BasicTextField(
                value = phoneValue,
                onValueChange = { input ->
                    val digitsOnly = input.filter { it.isDigit() }
                    if (digitsOnly.length <= maxDigits) {
                        onPhoneChange(digitsOnly)
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = if (enabled) TextLog else mutedText,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Normal
                ),
                cursorBrush = SolidColor(TextLog),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = PhoneNumberVisualTransformation(),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (phoneValue.isEmpty()) {
                            Text(
                                text = "Enter phone number",
                                color = mutedText,
                                fontSize = tokens.bodyMedium,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        inner()
                    }
                }
            )

            // Loading indicator & Retry Action
            if (isLoading) {
                Spacer(modifier = Modifier.width(tokens.extraPadding * 0.5f))
                CirculerProgressIndicatorSmall()
            } else if (showRetryButton) {
                Spacer(modifier = Modifier.width(tokens.extraPadding * 0.5f))
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Retry",
                    modifier = Modifier
                        .size(tokens.iconSize)
                        .clickable { onRetry() },
                    tint = iconMuted
                )
            }
        }

        // Inline error message
        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = redText,
                fontSize = tokens.label,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(
                    top = tokens.extraPadding * 0.25f,
                    start = tokens.extraPadding * 0.25f
                )
            )
        }
    }
}