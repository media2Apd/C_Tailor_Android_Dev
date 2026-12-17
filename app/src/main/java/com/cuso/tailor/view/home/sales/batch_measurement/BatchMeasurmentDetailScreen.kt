package com.cuso.tailor.view.home.sales.batch_measurement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.view.composable.*

@Composable
fun StudentMeasurementDetailScreen(
    onBack: () -> Unit = {},
    onMarkUnavailable: () -> Unit = {},
    onSaveMeasurement: () -> Unit = {}
) {
    val tokens = LocalAppTokens.current

    var selectedGarmentIndex by remember { mutableIntStateOf(0) }
    var selectedUnit by remember { mutableStateOf("inches") }

    // Measurement input states
    var shirtLength by remember { mutableStateOf("27.5") }
    var chest by remember { mutableStateOf("36.0") }
    var shoulder by remember { mutableStateOf("16.5") }
    var sleeveLength by remember { mutableStateOf("22.5") }
    var neck by remember { mutableStateOf("14.5") }
    var waist by remember { mutableStateOf("31.0") }
    var remarks by remember { mutableStateOf("Slightly loose fit preferred") }

    Scaffold(
        containerColor = Primary_background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(whiteBg)
                    .padding(horizontal = tokens.screenPadding, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = title_color,
                    modifier = Modifier
                        .size(tokens.iconSize)
                        .clickable { onBack() }
                )
                Text(
                    text = "Measurements",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Student Identity Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "001 – Rahul Kumar",
                                fontSize = tokens.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = title_color
                            )
                            Text(
                                text = "Last saved: 10:15 AM",
                                fontSize = tokens.caption,
                                color = mutedText
                            )
                        }

                        Text(
                            text = "SO-2026-007 · Batch 01 – Class 6",
                            fontSize = tokens.bodySmall,
                            color = TextSecondary
                        )

                        // Mark As Unavailable Button
                        OutlinedButton(
                            onClick = onMarkUnavailable,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tokens.buttonHeight),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                            border = BorderStroke(1.dp, redBg),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = redBg.copy(alpha = 0.5f),
                                contentColor = redText
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = redText,
                                    modifier = Modifier.size(tokens.iconSize)
                                )
                                Text(
                                    text = "Mark As Unavailable",
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = redText
                                )
                            }
                        }
                    }
                }
            }

            // Garment Selector Tabs Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    GarmentTab(
                        modifier = Modifier.weight(1f),
                        title = "Formal Shirt",
                        code = "FGST-000005 · Qty 1",
                        isSelected = selectedGarmentIndex == 0,
                        onClick = { selectedGarmentIndex = 0 }
                    )
                    GarmentTab(
                        modifier = Modifier.weight(1f),
                        title = "Formal Pant",
                        code = "FGBS-000005 · Qty 1",
                        isSelected = selectedGarmentIndex == 1,
                        onClick = { selectedGarmentIndex = 1 }
                    )
                }
            }

            // Garment Measurements Form Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = whiteBg),
                    border = BorderStroke(1.dp, sectionBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(tokens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        // Section Title & Unit Switcher
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Shirt Measurement",
                                    fontSize = tokens.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = title_color
                                )
                                Text(
                                    text = "(Formal Shirt)",
                                    fontSize = tokens.caption,
                                    color = mutedText
                                )
                            }

                            // Unit Switcher (inches / cm)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(light_grey)
                                    .padding(2.dp)
                            ) {
                                Row {
                                    UnitChip(
                                        text = "inches",
                                        isSelected = selectedUnit == "inches",
                                        onClick = { selectedUnit = "inches" }
                                    )
                                    UnitChip(
                                        text = "cm",
                                        isSelected = selectedUnit == "cm",
                                        onClick = { selectedUnit = "cm" }
                                    )
                                }
                            }
                        }

                        // Form Inputs Grid (2 Columns)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel(text = "Shirt Length")
                                FormTextField(
                                    value = shirtLength,
                                    onValueChange = { shirtLength = it },
                                    trailingText = if (selectedUnit == "inches") "in" else "cm",
                                    keyboardType = KeyboardType.Decimal
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel(text = "Chest")
                                FormTextField(
                                    value = chest,
                                    onValueChange = { chest = it },
                                    trailingText = if (selectedUnit == "inches") "in" else "cm",
                                    keyboardType = KeyboardType.Decimal
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel(text = "Shoulder")
                                FormTextField(
                                    value = shoulder,
                                    onValueChange = { shoulder = it },
                                    trailingText = if (selectedUnit == "inches") "in" else "cm",
                                    keyboardType = KeyboardType.Decimal
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel(text = "Sleeve Length")
                                FormTextField(
                                    value = sleeveLength,
                                    onValueChange = { sleeveLength = it },
                                    trailingText = if (selectedUnit == "inches") "in" else "cm",
                                    keyboardType = KeyboardType.Decimal
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel(text = "Neck")
                                FormTextField(
                                    value = neck,
                                    onValueChange = { neck = it },
                                    trailingText = if (selectedUnit == "inches") "in" else "cm",
                                    keyboardType = KeyboardType.Decimal
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel(text = "Waist")
                                FormTextField(
                                    value = waist,
                                    onValueChange = { waist = it },
                                    trailingText = if (selectedUnit == "inches") "in" else "cm",
                                    keyboardType = KeyboardType.Decimal
                                )
                            }
                        }
                    }
                }
            }

            // Measurement Remarks
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    FormLabel(text = "Measurement Remarks (Optional)")
                    FormTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        placeholder = "Enter any remarks"
                    )
                }
            }

            // Save Measurement Primary Action Button
            item {
                Button(
                    onClick = onSaveMeasurement,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.buttonHeight)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = whiteBg,
                            modifier = Modifier.size(tokens.iconSize)
                        )
                        Text(
                            text = "Save Measurement",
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

@Composable
private fun GarmentTab(
    modifier: Modifier = Modifier,
    title: String,
    code: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
            .background(whiteBg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) Primary else sectionBorder,
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)
            )
            .clickable { onClick() }
            .padding(tokens.extraPadding)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(complete_button_bg)
                )
            }
            Text(
                text = code,
                fontSize = tokens.caption,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun UnitChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) whiteBg else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = tokens.caption,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) title_color else TextSecondary
        )
    }
}