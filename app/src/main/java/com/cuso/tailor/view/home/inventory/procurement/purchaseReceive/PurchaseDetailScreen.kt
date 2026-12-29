@file:Suppress("UNUSED_PARAMETER", "unused","AssignedValueIsNeverRead","unusedVariable","VariableNeverRead")

package com.cuso.tailor.view.home.inventory.procurement.purchaseReceive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.model.inventory.PoHistoryHeaderDto
import com.cuso.tailor.model.inventory.PoItemOverviewDto
import com.cuso.tailor.model.inventory.PoReceiveSummaryDto
import com.cuso.tailor.model.inventory.PurchaseReceiveItem
import com.cuso.tailor.model.inventory.ReceiveHistoryByPoResponse
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.iconMuted
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.ActionRowButtons
import com.cuso.tailor.view.composable.TitleBar

import com.cuso.tailor.viewmodel.InventoryViewModel
import java.util.Locale

@Composable
fun PurchaseDetailScreen(
    poId: String,
    viewModel: InventoryViewModel = hiltViewModel(),
    onClose: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onPreviewPdfClick: () -> Unit = {},
    onConvertToBillSuccess: () -> Unit = {}
) {
    val historyData: ReceiveHistoryByPoResponse? by viewModel.poHistory.collectAsStateWithLifecycle()
    val allReceives: List<PurchaseReceiveItem> by viewModel.allReceives.collectAsStateWithLifecycle()
    val isLoadingHistory: Boolean by viewModel.isLoading.collectAsStateWithLifecycle()
    val isLoadingReceives: Boolean by viewModel.isLoadingReceives.collectAsStateWithLifecycle()
    val isLoadingMultiple: Boolean by viewModel.isLoadingMultipleReceives.collectAsStateWithLifecycle()
    val errorMessage: String? by viewModel.errorMessage.collectAsStateWithLifecycle()

    var selectedReceiveId by remember { mutableStateOf("") }
    var successMsg by remember { mutableStateOf<String?>(null) }

    val effectivePoId = poId.ifBlank { historyData?.po?.poId.orEmpty() }

    LaunchedEffect(effectivePoId) {
        if (effectivePoId.isNotBlank()) {
            viewModel.fetchReceiveHistoryByPo(effectivePoId)
            viewModel.fetchAllReceives()
        }
    }

    val poHeader: PoHistoryHeaderDto? = historyData?.po

    val itemsOverview: List<PoItemOverviewDto> = remember(historyData?.itemsOverview) {
        historyData?.itemsOverview ?: emptyList()
    }

    val receives: List<PoReceiveSummaryDto> = remember(historyData?.receives, allReceives, effectivePoId) {
        if (!historyData?.receives.isNullOrEmpty()) {
            historyData!!.receives
        } else {
            allReceives.filter { it.poId?.id == effectivePoId || it.poId?.poNumber == poHeader?.poNumber }
                .map { rec ->
                    PoReceiveSummaryDto(
                        id = rec.id,
                        receiveNumber = rec.receiveNumber.ifBlank { "REC-${rec.id.takeLast(5)}" },
                        receiveDate = rec.receiveDate,
                        totalQty = rec.items.sumOf { it.qtyReceived.toDouble() },
                        grandTotal = rec.grandTotal,
                        billingStatus = rec.billingStatus,
                        receivedBy = null
                    )
                }
        }
    }

    LaunchedEffect(receives) {
        if (selectedReceiveId.isBlank() && receives.isNotEmpty()) {
            selectedReceiveId = receives.first().id
        }
    }

    val isInitialLoading = (isLoadingHistory || isLoadingReceives) && historyData == null && itemsOverview.isEmpty()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TitleBar(title = "Purchase Detail", onClose = onClose)
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        if (isInitialLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(10.dp).background(Color.Transparent))

                // PO header summary section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(whiteBg)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = poHeader?.poNumber?.takeIf { it.isNotBlank() } ?: "PO-88995",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = greenBg,
                                border = BorderStroke(1.dp, greentext.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "PAID",
                                    color = greentext,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        IconButton(onClick = { }, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = iconMuted
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Purchase Orders / ${poHeader?.poNumber?.takeIf { it.isNotBlank() }?.let { "Bill-$it" } ?: "Bill-88995"}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = mutedText
                    )

                    Spacer(Modifier.height(16.dp))

                    // Action buttons triggering Convert to Bill API
                    ActionRowButtons(
                        editText = "Edit",
                        previewPdfText = "Preview PDF",
                        downloadDescription = "Download",
                        convertToBillText = if (isLoadingMultiple) "Converting..." else "Convert to Bill",
                        isConvertToBillEnabled = selectedReceiveId.isNotBlank() && !isLoadingMultiple,
                        onEditClick = onEditClick,
                        onPreviewPdfClick = onPreviewPdfClick,
                        onDownloadClick = { },
                        onConvertToBillClick = {
                            if (selectedReceiveId.isNotBlank()) {
                                viewModel.fetchMultipleReceives(listOf(selectedReceiveId)) {
                                    onConvertToBillSuccess()
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp).background(Color.Transparent))

                // Purchase details section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(whiteBg)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "PURCHASE DETAILS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = title_color
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(text = "Vendor", fontSize = 13.sp, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = poHeader?.supplierName?.takeIf { it.isNotBlank() } ?: "—",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = title_color
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Receive Date", fontSize = 13.sp, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatDisplayDate(poHeader?.poDate).ifBlank { "—" },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = title_color
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Warehouse", fontSize = 13.sp, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = poHeader?.warehouse?.takeIf { it.isNotBlank() } ?: "—",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = title_color
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp).background(Color.Transparent))

                // Items overview section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(whiteBg)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Items Overview",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = title_color
                        )
                        Text(
                            text = "${itemsOverview.size} Products",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    itemsOverview.forEachIndexed { index, item ->
                        ItemProgressCard(item = item, isFirst = index == 0)
                        if (index != itemsOverview.lastIndex) {
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp).background(Color.Transparent))

                // Receive history section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(whiteBg)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Receive History",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )
                        }
                        Text(
                            text = "${receives.size} Shipments recorded",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    receives.forEachIndexed { index, receive ->
                        ShipmentHistoryRow(
                            item = receive,
                            isSelected = selectedReceiveId == receive.id,
                            onSelect = { selectedReceiveId = receive.id }
                        )
                        if (index != receives.lastIndex) {
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp).background(Color.Transparent))
            }
        }
    }
}

@Composable
fun ItemProgressCard(item: PoItemOverviewDto, isFirst: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(whiteBg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(light_grey),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFirst) Icons.Outlined.DesktopWindows else Icons.Outlined.Checkroom,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = title_color
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "SKU: ${item.sku}",
                    fontSize = 12.sp,
                    color = iconMuted
                )
            }

            Text(
                text = String.format(Locale.US, "${formatCurrency()}%,.2f", item.rate),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = title_color
            )
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Primary_background)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.totalReceivedQty.toInt()} / ${item.orderedQty.toInt()} Received",
                        fontSize = 13.sp,
                        color = Primary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${item.percent.toInt()}%",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { (item.percent / 100f).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Primary,
                    trackColor = sectionBorder
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "In Stock",
                        fontSize = 13.sp,
                        color = headerGrey
                    )
                    Text(
                        text = item.receiveStatus.takeIf { it.isNotBlank() } ?: item.totalReceivedQty.toInt().toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ShipmentHistoryRow(
    item: PoReceiveSummaryDto,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val isBilled = item.billingStatus.equals("Billed", ignoreCase = true)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) primary_light else Color.Transparent)
            .clickable { onSelect() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = whiteBg,
                    modifier = Modifier.size(13.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, sectionBorder, CircleShape)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.receiveNumber,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Primary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.receiveDate.take(10),
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (isBilled) greenBg else primary_light
            ) {
                Text(
                    text = item.billingStatus,
                    color = if (isBilled) greentext else Primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = String.format(Locale.US, "${formatCurrency()}%,.2f", item.grandTotal),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = title_color
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${item.totalQty.toInt().toString().padStart(2, '0')} Units",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
    }
}

private fun formatDisplayDate(rawDate: String?): String {
    if (rawDate.isNullOrBlank()) return ""
    return try {
        val clean = rawDate.take(10)
        val parts = clean.split("-")
        if (parts.size == 3) {
            val months = listOf(
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
            )
            val monthIdx = (parts[1].toIntOrNull() ?: 1) - 1
            val monthName = months.getOrElse(monthIdx) { "Aug" }
            val day = parts[2].toIntOrNull() ?: parts[2]
            "$day $monthName ${parts[0]}"
        } else rawDate
    } catch (_: Exception) {
        rawDate
    }
}