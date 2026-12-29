@file:Suppress("SameParameterValue")
package com.cuso.tailor.view.home.pdfgenerator

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.cuso.tailor.model.sales.BatchMeasurementTrackingDto
import com.cuso.tailor.model.sales.RosterAssignedGarmentDto
import com.cuso.tailor.model.sales.RosterBeneficiaryDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates and saves the landscape "Measurement Sheet Cum Inspection Report" PDF
 * in either "With Fields" or "Without Fields" format.
 */
object MeasurementReportPdfExporter {

    private const val PAGE_WIDTH = 842
    private const val PAGE_HEIGHT = 595
    private const val MARGIN = 22f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2f)
    private const val FOOTER_HEIGHT = 24f

    // Main table column widths (sum = 798f)
    private const val COL_SNO = 30f
    private const val COL_EMP_ID = 58f
    private const val COL_EMP_NO = 46f
    private const val COL_EMP_NAME = 104f
    private const val COL_QTY = 28f
    private const val COL_MEASUREMENTS = 432f
    private const val COL_REMARKS = 100f

    // Measurements sub-table layout: "Size"/"Used" label column + up to 9 fields per row
    private const val SUB_LABEL_WIDTH = 42f
    private const val MAX_FIELDS_PER_ROW = 9
    private const val SUB_VALUE_WIDTH = (COL_MEASUREMENTS - SUB_LABEL_WIDTH) / MAX_FIELDS_PER_ROW

    private const val HEADER_HEIGHT = 82f
    private const val HEADER_TABLE_GAP = 6f
    private const val TABLE_HEADER_HEIGHT = 22f
    private const val GARMENT_TITLE_HEIGHT = 17f
    private const val SUB_DATA_ROW_HEIGHT = 16f

    suspend fun exportToDownloads(
        context: Context,
        includeFields: Boolean,
        batchSummary: BatchMeasurementTrackingDto,
        beneficiaries: List<RosterBeneficiaryDto>,
        formattedSoDate: String,
        organizationName: String,
        organizationAddress: String,
        organizationPhone: String,
        organizationLogoUrl: String?,
        woNumber: String = "",
        woDate: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val logoBitmap = loadLogoBitmap(context, organizationLogoUrl)
            val pdfBytes = buildPdfBytes(
                includeFields = includeFields,
                batchSummary = batchSummary,
                beneficiaries = beneficiaries,
                formattedSoDate = formattedSoDate,
                organizationName = organizationName,
                organizationAddress = organizationAddress,
                organizationPhone = organizationPhone,
                logoBitmap = logoBitmap,
                woNumber = woNumber,
                woDate = woDate
            )

            val suffix = if (includeFields) "with_fields" else "without_fields"
            val orderPart = batchSummary.salesOrderCode
                .ifBlank { "measurement_sheet" }
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "${orderPart}_${suffix}_$timestamp.pdf"

            savePdfToDownloads(context, fileName, pdfBytes)
            fileName
        }
    }

    private fun buildPdfBytes(
        includeFields: Boolean,
        batchSummary: BatchMeasurementTrackingDto,
        beneficiaries: List<RosterBeneficiaryDto>,
        formattedSoDate: String,
        organizationName: String,
        organizationAddress: String,
        organizationPhone: String,
        logoBitmap: Bitmap?,
        woNumber: String,
        woDate: String
    ): ByteArray {
        val document = PdfDocument()
        val paints = ReportPaints()

        val tableTopFirstY = MARGIN + HEADER_HEIGHT + HEADER_TABLE_GAP + TABLE_HEADER_HEIGHT
        val maxContentBottomY = PAGE_HEIGHT - MARGIN - FOOTER_HEIGHT
        val availableTableBodyHeight = maxContentBottomY - tableTopFirstY

        // Pre-measure every student row so pages and "Page X of Y" are exact
        val measuredRows = beneficiaries.mapIndexed { index, student ->
            val height = measureStudentRowHeight(student, includeFields, paints)
            IndexedStudentRow(serialNo = index + 1, student = student, height = height)
        }

        val pages = paginateRows(measuredRows, availableTableBodyHeight)
        val totalPages = pages.size.coerceAtLeast(1)

        pages.forEachIndexed { pageIndex, pageRows ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            // Fill crisp white page background
            canvas.drawColor(Color.WHITE)

            // Draw top organization & report info header block
            drawReportHeader(
                canvas = canvas,
                paints = paints,
                batchSummary = batchSummary,
                formattedSoDate = formattedSoDate,
                organizationName = organizationName,
                organizationAddress = organizationAddress,
                organizationPhone = organizationPhone,
                logoBitmap = logoBitmap,
                woNumber = woNumber,
                woDate = woDate
            )

            val tableStartY = MARGIN + HEADER_HEIGHT + HEADER_TABLE_GAP
            drawTableHeader(canvas, paints, tableStartY)

            var currentY = tableStartY + TABLE_HEADER_HEIGHT
            pageRows.forEach { row ->
                drawStudentRow(
                    canvas = canvas,
                    paints = paints,
                    row = row,
                    topY = currentY,
                    includeFields = includeFields
                )
                currentY += row.height
            }

            // Footer page indicator
            val footerText = "Page ${pageIndex + 1} of $totalPages"
            canvas.drawText(
                footerText,
                PAGE_WIDTH - MARGIN - paints.footerText.measureText(footerText),
                PAGE_HEIGHT - MARGIN,
                paints.footerText
            )

            document.finishPage(page)
        }

        return ByteArrayOutputStream().use { stream ->
            document.writeTo(stream)
            document.close()
            stream.toByteArray()
        }
    }

    private fun drawReportHeader(
        canvas: Canvas,
        paints: ReportPaints,
        batchSummary: BatchMeasurementTrackingDto,
        formattedSoDate: String,
        organizationName: String,
        organizationAddress: String,
        organizationPhone: String,
        logoBitmap: Bitmap?,
        woNumber: String,
        woDate: String
    ) {
        val leftX = MARGIN
        val topY = MARGIN
        val halfWidth = CONTENT_WIDTH / 2f
        val rightBoxX = leftX + halfWidth

        // Left half: Organization logo, name, address, and phone
        canvas.drawRect(leftX, topY, rightBoxX, topY + HEADER_HEIGHT, paints.border)

        var textStartX = leftX + 8f
        if (logoBitmap != null) {
            val logoSize = 48f
            val logoTop = topY + 12f
            val logoRect = RectF(leftX + 8f, logoTop, leftX + 8f + logoSize, logoTop + logoSize)
            canvas.drawBitmap(logoBitmap, null, logoRect, null)
            textStartX = leftX + 8f + logoSize + 10f
        }

        val orgTextWidth = (rightBoxX - textStartX - 8f).toInt().coerceAtLeast(60)
        var textY = topY + 12f

        if (organizationName.isNotBlank()) {
            val nameLayout = buildStaticLayout(organizationName, paints.orgTitle, orgTextWidth)
            drawStaticLayout(canvas, nameLayout, textStartX, textY)
            textY += nameLayout.height + 2f
        }

        if (organizationAddress.isNotBlank()) {
            val addrLayout = buildStaticLayout(organizationAddress, paints.orgSubText, orgTextWidth)
            drawStaticLayout(canvas, addrLayout, textStartX, textY)
            textY += addrLayout.height + 2f
        }

        if (organizationPhone.isNotBlank()) {
            canvas.drawText("Phone: $organizationPhone", textStartX, textY + 8f, paints.orgSubText)
        }

        // Right half: 4-row report title and order metadata grid
        val row1H = 22f
        val row2H = 20f
        val row3H = 20f
        val row4H = HEADER_HEIGHT - row1H - row2H - row3H

        // Row 1: Report Title
        canvas.drawRect(rightBoxX, topY, leftX + CONTENT_WIDTH, topY + row1H, paints.border)
        val reportTitle = "MEASUREMENT SHEET CUM INSPECTION REPORT"
        drawCenteredText(
            canvas = canvas,
            text = reportTitle,
            paint = paints.reportTitle,
            left = rightBoxX,
            top = topY,
            width = halfWidth,
            height = row1H
        )

        // Row 2: PartyName
        val r2Top = topY + row1H
        canvas.drawRect(rightBoxX, r2Top, leftX + CONTENT_WIDTH, r2Top + row2H, paints.border)
        drawLabelAndValue(
            canvas = canvas,
            label = "PartyName : ",
            value = batchSummary.institutionName.ifBlank { "-" },
            labelPaint = paints.metaBold,
            valuePaint = paints.metaRegular,
            x = rightBoxX + 6f,
            centerY = r2Top + (row2H / 2f) + 3f,
            maxWidth = halfWidth - 12f
        )

        // Row 3: WO. No. | WO. Date
        val r3Top = r2Top + row2H
        val subHalf = halfWidth / 2f
        canvas.drawRect(rightBoxX, r3Top, rightBoxX + subHalf, r3Top + row3H, paints.border)
        canvas.drawRect(rightBoxX + subHalf, r3Top, leftX + CONTENT_WIDTH, r3Top + row3H, paints.border)

        drawLabelAndValue(
            canvas = canvas,
            label = "WO. No. : ",
            value = woNumber,
            labelPaint = paints.metaBold,
            valuePaint = paints.metaRegular,
            x = rightBoxX + 6f,
            centerY = r3Top + (row3H / 2f) + 3f,
            maxWidth = subHalf - 12f
        )
        drawLabelAndValue(
            canvas = canvas,
            label = "WO. Date : ",
            value = woDate,
            labelPaint = paints.metaBold,
            valuePaint = paints.metaRegular,
            x = rightBoxX + subHalf + 6f,
            centerY = r3Top + (row3H / 2f) + 3f,
            maxWidth = subHalf - 12f
        )

        // Row 4: SO. No. | SO. Date
        val r4Top = r3Top + row3H
        canvas.drawRect(rightBoxX, r4Top, rightBoxX + subHalf, r4Top + row4H, paints.border)
        canvas.drawRect(rightBoxX + subHalf, r4Top, leftX + CONTENT_WIDTH, r4Top + row4H, paints.border)

        drawLabelAndValue(
            canvas = canvas,
            label = "SO. No. : ",
            value = batchSummary.salesOrderCode.ifBlank { "-" },
            labelPaint = paints.metaBold,
            valuePaint = paints.metaRegular,
            x = rightBoxX + 6f,
            centerY = r4Top + (row4H / 2f) + 3f,
            maxWidth = subHalf - 12f
        )
        drawLabelAndValue(
            canvas = canvas,
            label = "SO. Date : ",
            value = formattedSoDate.ifBlank { "-" },
            labelPaint = paints.metaBold,
            valuePaint = paints.metaRegular,
            x = rightBoxX + subHalf + 6f,
            centerY = r4Top + (row4H / 2f) + 3f,
            maxWidth = subHalf - 12f
        )
    }

    private fun drawTableHeader(canvas: Canvas, paints: ReportPaints, topY: Float) {
        val columns = listOf(
            "SNo." to COL_SNO,
            "Emp.ID" to COL_EMP_ID,
            "Emp.No" to COL_EMP_NO,
            "Employee Name" to COL_EMP_NAME,
            "Qty" to COL_QTY,
            "Measurements" to COL_MEASUREMENTS,
            "Remarks" to COL_REMARKS
        )
        var x = MARGIN
        columns.forEach { (title, width) ->
            canvas.drawRect(x, topY, x + width, topY + TABLE_HEADER_HEIGHT, paints.border)
            drawCenteredText(
                canvas = canvas,
                text = title,
                paint = paints.tableHeader,
                left = x,
                top = topY,
                width = width,
                height = TABLE_HEADER_HEIGHT
            )
            x += width
        }
    }

    private fun drawStudentRow(
        canvas: Canvas,
        paints: ReportPaints,
        row: IndexedStudentRow,
        topY: Float,
        includeFields: Boolean
    ) {
        val student = row.student
        val rowHeight = row.height
        var x = MARGIN

        // 1. SNo.
        canvas.drawRect(x, topY, x + COL_SNO, topY + rowHeight, paints.border)
        drawCenteredText(
            canvas = canvas,
            text = row.serialNo.toString(),
            paint = paints.cellRegular,
            left = x,
            top = topY + 4f,
            width = COL_SNO,
            height = 14f
        )
        x += COL_SNO

        // 2. Emp.ID
        canvas.drawRect(x, topY, x + COL_EMP_ID, topY + rowHeight, paints.border)
        canvas.drawText(
            student.beneficiaryCode.ifBlank { "-" },
            x + 5f,
            topY + 14f,
            paints.cellBold
        )
        x += COL_EMP_ID

        // 3. Emp.No
        canvas.drawRect(x, topY, x + COL_EMP_NO, topY + rowHeight, paints.border)
        canvas.drawText(
            student.rollOrBadgeNumber.ifBlank { "-" },
            x + 5f,
            topY + 14f,
            paints.cellRegular
        )
        x += COL_EMP_NO

        // 4. Employee Name & Department
        canvas.drawRect(x, topY, x + COL_EMP_NAME, topY + rowHeight, paints.border)
        val nameWidth = (COL_EMP_NAME - 10f).toInt().coerceAtLeast(20)
        val nameLayout = buildStaticLayout(student.name.ifBlank { "-" }, paints.cellBold, nameWidth)
        drawStaticLayout(canvas, nameLayout, x + 5f, topY + 5f)
        if (student.department.isNotBlank()) {
            val deptLayout = buildStaticLayout(student.department, paints.deptSubText, nameWidth)
            drawStaticLayout(canvas, deptLayout, x + 5f, topY + 5f + nameLayout.height + 2f)
        }
        x += COL_EMP_NAME

        // 5. Qty
        canvas.drawRect(x, topY, x + COL_QTY, topY + rowHeight, paints.border)
        val totalQty = if (student.assignedGarments.isNotEmpty()) {
            student.assignedGarments.sumOf { it.allocatedQuantity.coerceAtLeast(1) }
        } else {
            0
        }
        val qtyText = if (totalQty > 0) totalQty.toString() else "-"
        canvas.drawText(
            qtyText,
            x + COL_QTY - 6f - paints.cellBold.measureText(qtyText),
            topY + 13f,
            paints.cellBold
        )
        x += COL_QTY

        // 6. Measurements sub-table
        val measLeftX = x
        canvas.drawRect(measLeftX, topY, measLeftX + COL_MEASUREMENTS, topY + rowHeight, paints.border)
        drawMeasurementsSubTable(
            canvas = canvas,
            paints = paints,
            garments = student.assignedGarments,
            leftX = measLeftX,
            topY = topY,
            includeFields = includeFields
        )
        x += COL_MEASUREMENTS

        // 7. Remarks (Department - Gender code)
        canvas.drawRect(x, topY, x + COL_REMARKS, topY + rowHeight, paints.border)
        val remarksText = formatRemarks(student)
        if (remarksText.isNotBlank()) {
            val remarksLayout = buildStaticLayout(
                remarksText,
                paints.cellRegular,
                (COL_REMARKS - 10f).toInt().coerceAtLeast(20)
            )
            drawStaticLayout(canvas, remarksLayout, x + 5f, topY + 5f)
        }
    }

    private fun drawMeasurementsSubTable(
        canvas: Canvas,
        paints: ReportPaints,
        garments: List<RosterAssignedGarmentDto>,
        leftX: Float,
        topY: Float,
        includeFields: Boolean
    ) {
        var curY = topY

        garments.forEach { garment ->
            // Garment name row
            canvas.drawRect(leftX, curY, leftX + COL_MEASUREMENTS, curY + GARMENT_TITLE_HEIGHT, paints.border)
            canvas.drawText(
                garment.garmentName.ifBlank { "Garment" },
                leftX + 5f,
                curY + 12f,
                paints.cellBold
            )
            curY += GARMENT_TITLE_HEIGHT

            val chunks = garment.measurements.chunked(MAX_FIELDS_PER_ROW)
            if (chunks.isEmpty()) {
                val sizeLabel = garment.standardSize?.takeIf { it.isNotBlank() } ?: "-"
                // Size row
                canvas.drawRect(leftX, curY, leftX + SUB_LABEL_WIDTH, curY + SUB_DATA_ROW_HEIGHT, paints.border)
                canvas.drawText("Size", leftX + 5f, curY + 11f, paints.subLabelBold)
                canvas.drawRect(
                    leftX + SUB_LABEL_WIDTH,
                    curY,
                    leftX + SUB_LABEL_WIDTH + (SUB_VALUE_WIDTH * 2f),
                    curY + SUB_DATA_ROW_HEIGHT,
                    paints.border
                )
                drawCenteredText(
                    canvas = canvas,
                    text = sizeLabel,
                    paint = paints.subValueText,
                    left = leftX + SUB_LABEL_WIDTH,
                    top = curY,
                    width = SUB_VALUE_WIDTH * 2f,
                    height = SUB_DATA_ROW_HEIGHT
                )
                curY += SUB_DATA_ROW_HEIGHT

                // Used row
                canvas.drawRect(leftX, curY, leftX + SUB_LABEL_WIDTH, curY + SUB_DATA_ROW_HEIGHT, paints.border)
                canvas.drawText("Used", leftX + 5f, curY + 11f, paints.subLabelBold)
                canvas.drawRect(
                    leftX + SUB_LABEL_WIDTH,
                    curY,
                    leftX + SUB_LABEL_WIDTH + (SUB_VALUE_WIDTH * 2f),
                    curY + SUB_DATA_ROW_HEIGHT,
                    paints.border
                )
                curY += SUB_DATA_ROW_HEIGHT
            } else {
                chunks.forEach { chunk ->
                    // Optional field names header row ("With Fields" format)
                    if (includeFields) {
                        val fieldLayouts = chunk.map { field ->
                            buildCenteredStaticLayout(
                                text = field.fieldName,
                                paint = paints.fieldHeaderText,
                                widthPx = (SUB_VALUE_WIDTH - 4f).toInt().coerceAtLeast(16)
                            )
                        }
                        val maxHeaderHeight = (fieldLayouts.maxOfOrNull { it.height } ?: 10) + 6f
                        val fieldRowHeight = maxHeaderHeight.coerceAtLeast(16f)

                        canvas.drawRect(leftX, curY, leftX + SUB_LABEL_WIDTH, curY + fieldRowHeight, paints.border)
                        chunk.forEachIndexed { colIndex, _ ->
                            val cellX = leftX + SUB_LABEL_WIDTH + (colIndex * SUB_VALUE_WIDTH)
                            canvas.drawRect(cellX, curY, cellX + SUB_VALUE_WIDTH, curY + fieldRowHeight, paints.border)
                            val layout = fieldLayouts[colIndex]
                            val verticalOffset = (fieldRowHeight - layout.height) / 2f
                            drawStaticLayout(canvas, layout, cellX + 2f, curY + verticalOffset)
                        }
                        curY += fieldRowHeight
                    }

                    // Size row
                    canvas.drawRect(leftX, curY, leftX + SUB_LABEL_WIDTH, curY + SUB_DATA_ROW_HEIGHT, paints.border)
                    canvas.drawText("Size", leftX + 5f, curY + 11f, paints.subLabelBold)
                    chunk.forEachIndexed { colIndex, field ->
                        val cellX = leftX + SUB_LABEL_WIDTH + (colIndex * SUB_VALUE_WIDTH)
                        canvas.drawRect(cellX, curY, cellX + SUB_VALUE_WIDTH, curY + SUB_DATA_ROW_HEIGHT, paints.border)
                        drawCenteredText(
                            canvas = canvas,
                            text = formatMeasurementValue(field.targetValue),
                            paint = paints.subValueText,
                            left = cellX,
                            top = curY,
                            width = SUB_VALUE_WIDTH,
                            height = SUB_DATA_ROW_HEIGHT
                        )
                    }
                    curY += SUB_DATA_ROW_HEIGHT

                    // Blank Used row for inspection entries
                    canvas.drawRect(leftX, curY, leftX + SUB_LABEL_WIDTH, curY + SUB_DATA_ROW_HEIGHT, paints.border)
                    canvas.drawText("Used", leftX + 5f, curY + 11f, paints.subLabelBold)
                    chunk.forEachIndexed { colIndex, _ ->
                        val cellX = leftX + SUB_LABEL_WIDTH + (colIndex * SUB_VALUE_WIDTH)
                        canvas.drawRect(cellX, curY, cellX + SUB_VALUE_WIDTH, curY + SUB_DATA_ROW_HEIGHT, paints.border)
                    }
                    curY += SUB_DATA_ROW_HEIGHT
                }
            }
        }
    }

    private fun measureStudentRowHeight(
        student: RosterBeneficiaryDto,
        includeFields: Boolean,
        paints: ReportPaints
    ): Float {
        var measurementsHeight = 0f
        student.assignedGarments.forEach { garment ->
            measurementsHeight += GARMENT_TITLE_HEIGHT
            val chunks = garment.measurements.chunked(MAX_FIELDS_PER_ROW)
            if (chunks.isEmpty()) {
                measurementsHeight += SUB_DATA_ROW_HEIGHT * 2f
            } else {
                chunks.forEach { chunk ->
                    if (includeFields) {
                        val maxHeaderHeight = chunk.maxOfOrNull { field ->
                            buildCenteredStaticLayout(
                                text = field.fieldName,
                                paint = paints.fieldHeaderText,
                                widthPx = (SUB_VALUE_WIDTH - 4f).toInt().coerceAtLeast(16)
                            ).height
                        } ?: 10
                        measurementsHeight += (maxHeaderHeight + 6f).coerceAtLeast(16f)
                    }
                    measurementsHeight += SUB_DATA_ROW_HEIGHT * 2f
                }
            }
        }

        val nameWidth = (COL_EMP_NAME - 10f).toInt().coerceAtLeast(20)
        val nameHeight = buildStaticLayout(student.name.ifBlank { "-" }, paints.cellBold, nameWidth).height
        val deptHeight = if (student.department.isNotBlank()) {
            buildStaticLayout(student.department, paints.deptSubText, nameWidth).height + 2f
        } else {
            0f
        }

        return maxOf(measurementsHeight, nameHeight + deptHeight + 12f, 36f)
    }

    private fun paginateRows(
        rows: List<IndexedStudentRow>,
        maxHeightPerPage: Float
    ): List<List<IndexedStudentRow>> {
        if (rows.isEmpty()) return listOf(emptyList())
        val pages = mutableListOf<List<IndexedStudentRow>>()
        var currentPage = mutableListOf<IndexedStudentRow>()
        var currentHeight = 0f

        rows.forEach { row ->
            if (currentPage.isNotEmpty() && currentHeight + row.height > maxHeightPerPage) {
                pages.add(currentPage)
                currentPage = mutableListOf()
                currentHeight = 0f
            }
            currentPage.add(row)
            currentHeight += row.height
        }
        if (currentPage.isNotEmpty()) {
            pages.add(currentPage)
        }
        return pages
    }

    private fun formatRemarks(student: RosterBeneficiaryDto): String {
        val genderCode = when {
            student.gender.equals("Male", ignoreCase = true) ||
                    student.gender.equals("M", ignoreCase = true) -> "M"
            student.gender.equals("Female", ignoreCase = true) ||
                    student.gender.equals("F", ignoreCase = true) -> "F"
            student.gender.isNotBlank() -> student.gender.trim()
            else -> ""
        }
        return listOf(student.department.trim(), genderCode)
            .filter { it.isNotBlank() }
            .joinToString(" - ")
    }

    private fun formatMeasurementValue(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            value.toString()
        }
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        paint: Paint,
        left: Float,
        top: Float,
        width: Float,
        height: Float
    ) {
        val textWidth = paint.measureText(text)
        val x = left + ((width - textWidth) / 2f)
        val metrics = paint.fontMetrics
        val y = top + (height / 2f) - ((metrics.ascent + metrics.descent) / 2f)
        canvas.drawText(text, x, y, paint)
    }

    private fun drawLabelAndValue(
        canvas: Canvas,
        label: String,
        value: String,
        labelPaint: Paint,
        valuePaint: Paint,
        x: Float,
        centerY: Float,
        maxWidth: Float
    ) {
        val labelWidth = labelPaint.measureText(label)
        canvas.drawText(label, x, centerY, labelPaint)
        val remaining = (maxWidth - labelWidth).coerceAtLeast(10f)
        val clippedValue = clipTextToWidth(value, valuePaint, remaining)
        canvas.drawText(clippedValue, x + labelWidth, centerY, valuePaint)
    }

    private fun clipTextToWidth(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        val ellipsis = "..."
        var end = text.length
        while (end > 0 && paint.measureText(text.substring(0, end) + ellipsis) > maxWidth) {
            end--
        }
        return if (end > 0) text.substring(0, end) + ellipsis else ""
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, widthPx: Int): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()
    }

    private fun buildCenteredStaticLayout(text: String, paint: TextPaint, widthPx: Int): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()
    }

    private fun drawStaticLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private suspend fun loadLogoBitmap(context: Context, logoUrl: String?): Bitmap? {
        if (logoUrl.isNullOrBlank()) return null
        return try {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(logoUrl)
                .allowHardware(false)
                .build()
            val result = loader.execute(request)
            if (result is SuccessResult) {
                (result.drawable as? BitmapDrawable)?.bitmap
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun savePdfToDownloads(context: Context, fileName: String, bytes: ByteArray) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Failed to create PDF in Downloads")
            try {
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: throw IllegalStateException("Unable to open Downloads output stream")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { it.write(bytes) }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(outFile.absolutePath),
                arrayOf("application/pdf"),
                null
            )
        }
    }

    private data class IndexedStudentRow(
        val serialNo: Int,
        val student: RosterBeneficiaryDto,
        val height: Float
    )

    private class ReportPaints {
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 40, 40)
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        val orgTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 25, 25)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val orgSubText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(55, 55, 55)
            textSize = 7.8f
        }
        val reportTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 20, 20)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 25, 25)
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaRegular = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 35, 35)
            textSize = 8f
        }
        val tableHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 20, 20)
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellBold = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 25, 25)
            textSize = 7.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellRegular = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 35, 35)
            textSize = 7.4f
        }
        val deptSubText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(80, 80, 80)
            textSize = 6.8f
        }
        val fieldHeaderText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 25, 25)
            textSize = 6f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subLabelBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 25, 25)
            textSize = 7.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subValueText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 35, 35)
            textSize = 7.2f
        }
        val footerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 90, 90)
            textSize = 7.5f
        }
    }
}