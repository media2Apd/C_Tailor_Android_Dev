@file:Suppress("unused")

package com.cuso.tailor.view.home.sales.work_order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.badgeGrey
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.ui.theme.yellowBg
import com.cuso.tailor.ui.theme.yellowText
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.viewmodel.BagGarmentDto
import com.cuso.tailor.viewmodel.BagLookupData
import com.cuso.tailor.viewmodel.BagLookupUiState
import com.cuso.tailor.viewmodel.BagStageTimelineDto
import com.cuso.tailor.viewmodel.MeasurementsViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// Maps production stage names to the same stage drawable resources used in WorkOrderScanScreen
private fun getBundleStageDrawableRes(stageName: String): Int {
    val cleanName = stageName.lowercase().trim()
    return when {
        cleanName.contains("cut") -> R.drawable.ic_cutting
        cleanName.contains("trial") -> R.drawable.ic_trial
        cleanName.contains("stitch") -> R.drawable.ic_stitching
        cleanName.contains("qc") || cleanName.contains("quality") -> R.drawable.ic_qc
        cleanName.contains("pack") -> R.drawable.ic_packing
        else -> R.drawable.ic_tick_circle
    }
}

private fun formatBagIsoTimestamp(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "-"
    return try {
        val inputFormats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd"
        )
        var parsedDate: java.util.Date? = null
        for (pattern in inputFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                parsedDate = sdf.parse(isoDate.trim())
                if (parsedDate != null) break
            } catch (_: Exception) {
            }
        }
        parsedDate?.let {
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(it)
        } ?: isoDate
    } catch (_: Exception) {
        isoDate
    }
}

private fun formatWorkerInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "-"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first().uppercaseChar()}${parts.last().first().uppercaseChar()}"
    }
}

private fun formatStageRate(amount: Double): String {
    val formatted = if (amount % 1.0 == 0.0) {
        String.format(Locale.ENGLISH, "%.2f", amount)
    } else {
        String.format(Locale.ENGLISH, "%.2f", amount)
    }
    return "₹$formatted / pc"
}

private fun formatStatusLabel(raw: String?): String {
    return raw.orEmpty()
        .replace("_", " ")
        .trim()
        .ifBlank { "-" }
}

// ---------------------------------------------------------------------------
// Bundle Details Screen
// ---------------------------------------------------------------------------

@Composable
fun BundleDetailsScreen(
    measurementsViewModel: MeasurementsViewModel,
    onBack: () -> Unit = {},
    onClose: () -> Unit = onBack
) {
    val tokens = LocalAppTokens.current
    val bagData by measurementsViewModel.bagLookupData.collectAsStateWithLifecycle()
    val bagState by measurementsViewModel.bagLookupState.collectAsStateWithLifecycle()
    val lastToken by measurementsViewModel.lastBagLookupToken.collectAsStateWithLifecycle()

    var selectedGarmentIndex by remember(bagData?.bagBarcode) { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose {
            measurementsViewModel.clearBagLookupData()
        }
    }

    Scaffold(
        containerColor = Primary_background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TitleBar(
                title = "Bundle Details",
                onClose = {
                    measurementsViewModel.clearBagLookupData()
                    onClose()
                }
            )
        }
    ) { innerPadding ->
        val currentData = bagData
        when {
            bagState is BagLookupUiState.Loading && currentData == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Primary,
                        modifier = Modifier.size(tokens.iconSize * 1.5f)
                    )
                }
            }

            bagState is BagLookupUiState.Error && currentData == null -> {
                val errorMsg = (bagState as BagLookupUiState.Error).message
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(tokens.screenPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = errorMsg,
                        fontSize = tokens.bodySmall,
                        color = redText,
                        textAlign = TextAlign.Center
                    )
                    if (lastToken.isNotBlank()) {
                        Spacer(modifier = Modifier.size(tokens.extraPadding))
                        Button(
                            onClick = { measurementsViewModel.fetchBagLookup(lastToken) },
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            shape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
                        ) {
                            Text(
                                text = "Retry",
                                fontSize = tokens.bodySmall,
                                color = whiteBg
                            )
                        }
                    }
                }
            }

            currentData == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(tokens.screenPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No bundle details available. Scan an order or bag barcode to view details.",
                        fontSize = tokens.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                val garments = currentData.garments
                val safeIndex = selectedGarmentIndex.coerceIn(0, (garments.size - 1).coerceAtLeast(0))
                val activeGarment = garments.getOrNull(safeIndex)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        horizontal = tokens.screenPadding,
                        vertical = tokens.extraPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    // 1. Scan status and bag barcode summary card
                    item {
                        BundleStatusHeaderCard(data = currentData)
                    }

                    // 2. Bundle overview 2x2 grid card
                    item {
                        BundleOverviewCard(data = currentData)
                    }

                    // 3. Horizontal garment piece tabs
                    if (garments.isNotEmpty()) {
                        item {
                            GarmentPieceChipRow(
                                garments = garments,
                                selectedIndex = safeIndex,
                                onSelect = { selectedGarmentIndex = it }
                            )
                        }
                    }

                    // 4. Selected garment piece detail card
                    if (activeGarment != null) {
                        item {
                            SelectedGarmentDetailCard(garment = activeGarment)
                        }

                        // 5. Production history timeline card
                        if (activeGarment.stageTimeline.isNotEmpty()) {
                            item {
                                ProductionHistoryCard(stages = activeGarment.stageTimeline)
                            }
                        }
                    }

                    // 6. Student and packing summary card
                    item {
                        StudentPackingSummaryCard(data = currentData)
                    }
                }
            }
        }
    }
}

@Composable
private fun BundleStatusHeaderCard(data: BagLookupData) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val packingStatusLabel = formatStatusLabel(data.studentInfo?.packingStatus)
    val isFullyPacked = packingStatusLabel.equals("Fully Packed", ignoreCase = true)
    val badgeBg = if (isFullyPacked) greenBg else yellowBg
    val badgeText = if (isFullyPacked) greentext else yellowText

    val latestPackedAt = remember(data.garments) {
        data.garments
            .mapNotNull { it.packedAt.takeIf { ts -> ts.isNotBlank() } }
            .maxOrNull()
    }
    val subtitleText = if (!latestPackedAt.isNullOrBlank()) {
        "Packed ${formatBagIsoTimestamp(latestPackedAt)}"
    } else {
        listOfNotNull(
            data.studentInfo?.name?.takeIf { it.isNotBlank() },
            data.studentInfo?.rollNumber?.takeIf { it.isNotBlank() }
        ).joinToString(" · ").ifBlank { "-" }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.75f)
        ) {
            // Packing status pill badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeBg)
                    .padding(
                        horizontal = tokens.extraPadding,
                        vertical = tokens.extraPadding * 0.35f
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(badgeText)
                )
                Text(
                    text = "Packing Status: $packingStatusLabel",
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = badgeText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = subtitleText,
                fontSize = tokens.caption,
                color = TextSecondary
            )

            HorizontalDivider(thickness = 1.dp, color = grey_border)

            // Order code and bag barcode footer row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                    )
                    Text(
                        text = data.orderInfo?.orderCode?.ifBlank { "-" } ?: "-",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(tokens.iconSize * 0.85f)
                    )
                    Text(
                        text = data.bagBarcode.ifBlank { "-" },
                        fontSize = tokens.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun BundleOverviewCard(data: BagLookupData) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val orderInfo = data.orderInfo
    val studentInfo = data.studentInfo
    val summary = data.summary

    val overviewSubtitle = listOfNotNull(
        orderInfo?.institutionName?.takeIf { it.isNotBlank() },
        studentInfo?.department?.takeIf { it.isNotBlank() },
        studentInfo?.designationOrSection?.takeIf { it.isNotBlank() }
    ).joinToString(" · ").ifBlank { "-" }

    val studentValue = listOfNotNull(
        studentInfo?.name?.takeIf { it.isNotBlank() },
        studentInfo?.rollNumber?.takeIf { it.isNotBlank() }?.let { "($it)" }
    ).joinToString(" ").ifBlank { "-" }

    val totalQuantityText = if (summary != null) {
        "${summary.packedInBag}/${summary.totalPieces} pcs"
    } else {
        "${data.garments.size} pcs"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.35f)) {
                Text(
                    text = "Bundle Overview",
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary
                )
                Text(
                    text = overviewSubtitle,
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }

            HorizontalDivider(thickness = 1.dp, color = grey_border)

            BundleTwoColumnInfoRow(
                leftLabel = "ORDER NUMBER",
                leftValue = orderInfo?.orderCode?.ifBlank { "-" } ?: "-",
                rightLabel = "BAG BARCODE",
                rightValue = data.bagBarcode.ifBlank { "-" }
            )

            BundleTwoColumnInfoRow(
                leftLabel = "BENEFICIARY",
                leftValue = studentValue,
                rightLabel = "PACKED QUANTITY",
                rightValue = totalQuantityText
            )
        }
    }
}

@Composable
private fun GarmentPieceChipRow(
    garments: List<BagGarmentDto>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val tokens = LocalAppTokens.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.85f)
    ) {
        garments.forEachIndexed { index, garment ->
            val isSelected = index == selectedIndex
            val chipShape = RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
            val pieceRatio = if (garment.totalPieces > 0) {
                " (${garment.pieceIndex}/${garment.totalPieces})"
            } else {
                ""
            }
            val label = "${garment.garmentName.ifBlank { "Piece ${index + 1}" }}$pieceRatio"

            Surface(
                modifier = Modifier
                    .clip(chipShape)
                    .clickable { onSelect(index) },
                shape = chipShape,
                color = whiteBg,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) Primary else sectionBorder
                )
            ) {
                Text(
                    text = label,
                    fontSize = tokens.bodySmall,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = title_color,
                    modifier = Modifier.padding(
                        horizontal = tokens.screenPadding,
                        vertical = tokens.extraPadding * 0.7f
                    )
                )
            }
        }
    }
}

@Composable
private fun SelectedGarmentDetailCard(garment: BagGarmentDto) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val thumbSize = tokens.fieldHeight * 1.45f
    val pieceBadgeText = if (garment.totalPieces > 0) {
        "Piece ${garment.pieceIndex}/${garment.totalPieces}"
    } else {
        "Piece ${garment.pieceIndex}"
    }
    val qcSummary = listOfNotNull(
        garment.qcStatus.takeIf { it.isNotBlank() },
        garment.qcNotes.takeIf { it.isNotBlank() }?.let { "($it)" }
    ).joinToString(" ").ifBlank { "-" }

    val packedByText = garment.packedBy?.let { worker ->
        listOfNotNull(
            worker.name.takeIf { it.isNotBlank() },
            worker.workerBarcode.takeIf { it.isNotBlank() }?.let { "($it)" }
        ).joinToString(" ")
    }?.ifBlank { "-" } ?: "-"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            // Garment header with stage/garment icon, title, work order, and piece count badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                        .background(badgeGrey)
                        .border(
                            1.dp,
                            sectionBorder,
                            RoundedCornerShape(tokens.cardCornerRadius * 0.65f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Checkroom,
                        contentDescription = garment.garmentName,
                        tint = TextSecondary,
                        modifier = Modifier.size(tokens.iconSize * 1.3f)
                    )
                }

                Spacer(modifier = Modifier.width(tokens.extraPadding))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.45f)
                ) {
                    Text(
                        text = garment.garmentName.ifBlank { "-" },
                        fontSize = tokens.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = title_color,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.7f)
                    ) {
                        Text(
                            text = "${garment.workOrderNumber.ifBlank { "-" }} · ${garment.jobCardCode.ifBlank { "-" }}",
                            fontSize = tokens.caption,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeGrey,
                            border = BorderStroke(1.dp, sectionBorder)
                        ) {
                            Text(
                                text = pieceBadgeText,
                                fontSize = tokens.label,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                modifier = Modifier.padding(
                                    horizontal = tokens.extraPadding * 0.75f,
                                    vertical = tokens.extraPadding * 0.2f
                                )
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = grey_border)

            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.25f)) {
                Text(
                    text = "PIECE BARCODE",
                    fontSize = tokens.label,
                    color = mutedText
                )
                Text(
                    text = garment.pieceBarcode.ifBlank { "-" },
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }

            BundleTwoColumnInfoRow(
                leftLabel = "SIZE",
                leftValue = garment.size.ifBlank { "-" },
                rightLabel = "CURRENT STAGE",
                rightValue = formatStatusLabel(garment.currentStage)
            )

            BundleTwoColumnInfoRow(
                leftLabel = "STAGE STATUS",
                leftValue = formatStatusLabel(garment.stageStatus),
                rightLabel = "QC STATUS",
                rightValue = qcSummary
            )

            BundleTwoColumnInfoRow(
                leftLabel = "PACKED BY",
                leftValue = packedByText,
                rightLabel = "PACKED AT",
                rightValue = formatBagIsoTimestamp(garment.packedAt)
            )
        }
    }
}

@Composable
private fun ProductionHistoryCard(stages: List<BagStageTimelineDto>) {
    val tokens = LocalAppTokens.current
    val outerShape = RoundedCornerShape(tokens.cardCornerRadius)
    val innerShape = RoundedCornerShape(tokens.cardCornerRadius * 0.8f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = outerShape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Text(
                text = "Production History",
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Primary
            )

            // Nested bordered timeline container
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = innerShape,
                color = whiteBg,
                border = BorderStroke(1.dp, sectionBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    stages.forEachIndexed { index, stage ->
                        ProductionStageRow(stage = stage)
                        if (index < stages.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = tokens.screenPadding),
                                thickness = 1.dp,
                                color = grey_border
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductionStageRow(stage: BagStageTimelineDto) {
    val tokens = LocalAppTokens.current
    val stageIconSize = tokens.fieldHeight * 0.85f
    val avatarSize = tokens.fieldHeight * 0.65f
    val workerName = stage.completedBy?.name?.ifBlank { "-" } ?: "-"
    val workerBarcode = stage.completedBy?.workerBarcode?.ifBlank { "-" } ?: "-"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.85f)
    ) {
        // Stage icon, stage title, notes, and piece rate
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(stageIconSize)
                    .clip(CircleShape)
                    .background(greenBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = getBundleStageDrawableRes(stage.stageName)),
                    contentDescription = stage.stageName,
                    tint = greentext,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }

            Spacer(modifier = Modifier.width(tokens.extraPadding))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.25f)
            ) {
                Text(
                    text = stage.stageName.ifBlank { "-" },
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )
                Text(
                    text = stage.notes.ifBlank { formatStatusLabel(stage.outcome) },
                    fontSize = tokens.caption,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.75f))

            Text(
                text = formatStageRate(stage.pieceRateAmount),
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
        }

        HorizontalDivider(thickness = 1.dp, color = grey_border.copy(alpha = 0.6f))

        // Worker details and completion timestamp row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(avatarSize)
                        .clip(CircleShape)
                        .background(badgeGrey)
                        .border(1.dp, sectionBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formatWorkerInitials(workerName),
                        fontSize = tokens.label,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(tokens.extraPadding * 0.75f))

                Column(
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.1f)
                ) {
                    Text(
                        text = workerName,
                        fontSize = tokens.caption,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = workerBarcode,
                        fontSize = tokens.label,
                        color = mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(tokens.extraPadding * 0.75f))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.1f)
            ) {
                Text(
                    text = formatStatusLabel(stage.outcome),
                    fontSize = tokens.caption,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                Text(
                    text = formatBagIsoTimestamp(stage.completedAt),
                    fontSize = tokens.label,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun StudentPackingSummaryCard(data: BagLookupData) {
    val tokens = LocalAppTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val orderInfo = data.orderInfo
    val studentInfo = data.studentInfo
    val summary = data.summary

    val packingStatusText = formatStatusLabel(studentInfo?.packingStatus)
    val isFullyPacked = packingStatusText.equals("Fully Packed", ignoreCase = true)
    val dotColor = if (isFullyPacked) greentext else yellowText

    val studentLine = listOfNotNull(
        studentInfo?.name?.takeIf { it.isNotBlank() },
        studentInfo?.rollNumber?.takeIf { it.isNotBlank() }?.let { "($it)" }
    ).joinToString(" ").ifBlank { "-" }

    val departmentLine = listOfNotNull(
        studentInfo?.department?.takeIf { it.isNotBlank() },
        studentInfo?.designationOrSection?.takeIf { it.isNotBlank() }
    ).joinToString(" · ").ifBlank { "-" }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
        ) {
            Text(
                text = "Student & Packing Summary",
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Primary
            )

            HorizontalDivider(thickness = 1.dp, color = grey_border)

            // Packing status with dot indicator
            Column(verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.3f)) {
                Text(
                    text = "PACKING STATUS",
                    fontSize = tokens.label,
                    color = mutedText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.55f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = packingStatusText,
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }

            BundleTwoColumnInfoRow(
                leftLabel = "STUDENT / ROLL NUMBER",
                leftValue = studentLine,
                rightLabel = "BENEFICIARY CODE",
                rightValue = studentInfo?.beneficiaryCode?.ifBlank { "-" } ?: "-"
            )

            BundleTwoColumnInfoRow(
                leftLabel = "DEPARTMENT & SECTION",
                leftValue = departmentLine,
                rightLabel = "INSTITUTION",
                rightValue = orderInfo?.institutionName?.ifBlank { "-" } ?: "-"
            )

            if (summary != null) {
                BundleTwoColumnInfoRow(
                    leftLabel = "TOTAL / PACKED",
                    leftValue = "${summary.totalPieces} total · ${summary.packedInBag} packed",
                    rightLabel = "QC & REWORK",
                    rightValue = "${summary.qcPassed} QC passed · ${summary.reworkPending} rework"
                )
            }
        }
    }
}

@Composable
private fun BundleTwoColumnInfoRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    val tokens = LocalAppTokens.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)
        ) {
            Text(
                text = leftLabel,
                fontSize = tokens.label,
                color = mutedText
            )
            Text(
                text = leftValue,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.2f)
        ) {
            Text(
                text = rightLabel,
                fontSize = tokens.label,
                color = mutedText
            )
            Text(
                text = rightValue,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }
    }
}