@file:Suppress("unused", "UNUSED_VARIABLE")

package com.cuso.tailor.view.home.reports.finance.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.GstSalesPurchaseItemDto
import com.cuso.tailor.model.finance.GstSalesPurchaseRateComparisonDto
import com.cuso.tailor.ui.theme.*
import com.cuso.tailor.utils.exportAnyDataToCsvDownloads
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.utils.shareAnyDataAsCsv
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.view.home.DonutChartCard
import com.cuso.tailor.view.home.DonutSegment
import com.cuso.tailor.view.home.LegendItemData
import com.cuso.tailor.view.home.reports.*
import com.cuso.tailor.viewmodel.FinanceViewModel

@Composable
fun GstWiseRegisterScreen(
    onClose: () -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var registerType by remember { mutableStateOf("sales") }
    val response by viewModel.gstSalesReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val tableHorizontalScrollState = rememberScrollState()

    LaunchedEffect(registerType) {
        viewModel.fetchGstSalesReport(type = registerType, page = 1)
    }

    val kpis = response?.kpis

    val metrics = remember(kpis, registerType) {
        listOf(
            ReportMetricSpec(
                label = if (registerType == "sales") "TOTAL SALES VALUE" else "TOTAL PURCHASE VALUE",
                value = "${formatCurrency()}${kpis?.totalValue ?: 0.0}",
                subtitle = "Gross transaction volume",
                icon = Icons.Default.AttachMoney,
                iconBgColor = greenBg,
                iconTint = darkGreenBg
            ),
            ReportMetricSpec(
                label = "TOTAL TAXABLE VALUE",
                value = "${formatCurrency()}${kpis?.totalTaxable ?: 0.0}",
                subtitle = "Base amount without tax",
                icon = Icons.Default.Receipt,
                iconBgColor = primary_light,
                iconTint = Primary
            ),
            ReportMetricSpec(
                label = "TOTAL GST AMOUNT",
                value = "${formatCurrency()}${kpis?.totalGst ?: 0.0}",
                subtitle = "Total tax pool",
                icon = Icons.Default.AccountBalance,
                iconBgColor = yellowBg,
                iconTint = yellowText
            ),
            ReportMetricSpec(
                label = "TOTAL RECORDS",
                value = "${kpis?.totalCount ?: 0}",
                subtitle = "Line items count",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBgColor = purpleBg,
                iconTint = purpleText
            )
        )
    }

    val tableColumns = remember(registerType) {
        listOf(
            "Date" to 130.dp,
            "Invoice Number" to 160.dp,
            "Branch" to 160.dp,
            if (registerType == "sales") "Customer Name" to 160.dp else "Supplier Name" to 160.dp,
            "Product / Item Name" to 180.dp,
            "Qty" to 100.dp,
            "Taxable Value (${formatCurrency()})" to 150.dp,
            "GST Amount (${formatCurrency()})" to 140.dp,
            "Total Amount (${formatCurrency()})" to 150.dp
        )
    }

    val rows: List<GstSalesPurchaseItemDto> = response?.data.orEmpty()
    val filteredRows = remember(rows, searchQuery) {
        if (searchQuery.isBlank()) rows
        else rows.filter {
            it.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.productName.contains(searchQuery, ignoreCase = true) ||
                    it.branch.contains(searchQuery, ignoreCase = true)
        }
    }

    FabScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background),
        fab = null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = "GST-wise Register",
                subtitle = "Item-level chronological audit grouped by tax slabs",
                onClose = onClose,
                trailingContent = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                            .background(light_grey)
                            .padding(2.dp)
                    ) {
                        listOf("sales" to "Sales", "purchases" to "Purchases").forEach { (key, label) ->
                            val isSelected = registerType == key
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                                    .background(if (isSelected) whiteBg else light_grey)
                                    .clickable { registerType = key }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Primary else TextSecondary
                                )
                            }
                        }
                    }
                }
            )

            ReportActionButtonsRow(
                onShareClick = {
                    shareAnyDataAsCsv(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "GST_Wise_Register_${registerType.replaceFirstChar { it.uppercase() }}",
                        items = filteredRows
                    )
                },
                onExportClick = {
                    exportAnyDataToCsvDownloads(
                        context = context,
                        coroutineScope = coroutineScope,
                        fileNamePrefix = "GST_Wise_Register_${registerType.replaceFirstChar { it.uppercase() }}",
                        items = filteredRows
                    )
                }
            )

            HorizontalDivider(color = dividerColor)

            if (isLoading && response == null) {
                ListSkeleton(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = tokens.extraPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                ) {
                    // 1. Metric Cards
                    item {
                        ReportMetricGrid(metrics = metrics)
                    }

                    // 2. Dual Charts Section (Donut Chart + Comparison Bar Chart)
                    item {
                        val distributionList = response?.distribution.orEmpty()
                        val rateComparisonList = response?.rateComparison.orEmpty()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = tokens.screenPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Donut Chart
                            if (distributionList.isNotEmpty()) {
                                val segments = distributionList.map {
                                    DonutSegment(
                                        value = it.amount.toFloat(),
                                        color = try {
                                            Color(it.color.toColorInt())
                                        } catch (_: Exception) {
                                            Primary
                                        }
                                    )
                                }
                                val legends = distributionList.map {
                                    LegendItemData(
                                        label = it.label,
                                        count = "${formatCurrency()}${"%.2f".format(it.amount)} (${it.percentage.toInt()}%)",
                                        color = try {
                                            Color(it.color.toColorInt())
                                        } catch (_: Exception) {
                                            Primary
                                        }
                                    )
                                }

                                DonutChartCard(
                                    title = "GST Rate Distribution",
                                    subtitle = "Visual tax breakdown grouped by rate slabs",
                                    centerValue = "${formatCurrency()}${kpis?.totalGst?.toInt() ?: 0}",
                                    centerLabel = "TOTAL",
                                    segments = segments,
                                    legends = legends
                                )
                            }

                            // Rate Comparison Bar Chart
                            if (rateComparisonList.isNotEmpty()) {
                                GstRateComparisonBarChartCard(
                                    comparisonList = rateComparisonList,
                                    registerType = registerType
                                )
                            }
                        }
                    }

                    // 3. Search Filter Bar
                    item {
                        SearchFilterBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search by invoice, item, or customer...",
                            isSearchBarAlone = true,
                            accentColor = Primary,
                            height = tokens.fieldHeight
                        )
                    }

                    // 4. Section Title
                    item {
                        Text(
                            text = if (registerType == "sales") "GST-wise Sales Register" else "GST-wise Purchase Register",
                            fontSize = tokens.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = title_color,
                            modifier = Modifier.padding(horizontal = tokens.screenPadding)
                        )
                    }

                    // 5. Horizontally Scrollable Table
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(tableHorizontalScrollState)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ReportTableHeader(columns = tableColumns)

                                if (filteredRows.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = tokens.screenPadding * 2f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No records found in this register.",
                                            fontSize = tokens.bodySmall,
                                            color = mutedText
                                        )
                                    }
                                } else {
                                    filteredRows.forEach { row ->
                                        ReportTableRow {
                                            ReportTableCell(width = 130.dp) {
                                                Text(row.date, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.invoiceNumber, fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.branch, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 160.dp) {
                                                Text(row.customerName, fontSize = tokens.bodySmall, color = TextPrimary)
                                            }
                                            ReportTableCell(width = 180.dp) {
                                                Text(row.productName, fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 100.dp) {
                                                Text("${row.quantity}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.taxableValue}", fontSize = tokens.bodySmall, color = TextSecondary)
                                            }
                                            ReportTableCell(width = 140.dp) {
                                                Text("${formatCurrency()}${row.totalTax}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = greentext)
                                            }
                                            ReportTableCell(width = 150.dp) {
                                                Text("${formatCurrency()}${row.grandTotal}", fontSize = tokens.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Bar Chart Card for GST Rate Comparison matching the screenshot
 */
@Composable
fun GstRateComparisonBarChartCard(
    comparisonList: List<GstSalesPurchaseRateComparisonDto>,
    registerType: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppTokens.current
    val barColor = Color(0xFF5C60F5)

    // Explicit Double type in selector avoids overload resolution ambiguity
    val maxTax: Double = remember(comparisonList, registerType) {
        val maxVal = comparisonList.maxOfOrNull { item: GstSalesPurchaseRateComparisonDto ->
            if (registerType == "sales") item.salesGst else item.purchaseGst
        } ?: 0.0
        if (maxVal > 0.0) maxVal else 600.0
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cardCornerRadius),
        color = whiteBg,
        border = BorderStroke(1.dp, sectionBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.extraPadding * 1.2f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GST Rate-wise Tax Comparison",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = title_color
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(barColor, RoundedCornerShape(2.dp))
                    )
                    Text(
                        text = if (registerType == "sales") "Sales GST" else "Purchase GST",
                        fontSize = tokens.caption,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Background Y-Axis labels
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("600", "450", "300", "150", "0").forEach { label ->
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            color = mutedText
                        )
                    }
                }

                // Drawing area
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 32.dp, end = 16.dp, bottom = 20.dp, top = 8.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val barWidthPx = 24.dp.toPx()
                    val totalSlots = comparisonList.size
                    val slotWidth = w / totalSlots.coerceAtLeast(1)

                    comparisonList.forEachIndexed { index, item ->
                        val value = if (registerType == "sales") item.salesGst else item.purchaseGst
                        val barHeight = ((value / maxTax) * h).toFloat().coerceIn(0f, h)

                        val barCenterX = (index * slotWidth) + (slotWidth / 2f)
                        val barTopLeftX = barCenterX - (barWidthPx / 2f)
                        val barTopLeftY = h - barHeight

                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(barTopLeftX, barTopLeftY),
                            size = Size(barWidthPx, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                // X-Axis Slabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 32.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    comparisonList.forEach { item ->
                        Text(
                            text = item.slab,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}