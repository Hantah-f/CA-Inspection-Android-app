package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import com.example.data.model.InspectionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    /**
     * Generates an official Communications Authority PDF report document.
     * Uses native Android PdfDocument API (A4 dimensions: 595 x 842 points).
     */
    fun generatePdfReport(
        context: Context,
        inspections: List<InspectionEntity>,
        filterMode: String
    ): File? {
        if (inspections.isEmpty()) {
            Toast.makeText(context, "No inspection records available for PDF generation.", Toast.LENGTH_SHORT).show()
            return null
        }

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1

        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Paints
        val headerBackgroundPaint = Paint().apply {
            color = Color.parseColor("#0F172A") // Slate Dark Header
            style = Paint.Style.FILL
        }

        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val subHeaderTextPaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val bodyPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val boldBodyPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val compliantBadgePaint = Paint().apply {
            color = Color.parseColor("#10B981") // Green
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val nonCompliantBadgePaint = Paint().apply {
            color = Color.parseColor("#EF4444") // Red
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val cardBgPaint = Paint().apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }

        val cardBorderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        // Helper to draw Header
        fun drawPageHeader(c: Canvas, pageNum: Int) {
            c.drawRect(0f, 0f, pageWidth.toFloat(), 65f, headerBackgroundPaint)
            c.drawText("COMMUNICATIONS AUTHORITY OF KENYA", 20f, 28f, headerTextPaint)
            c.drawText("OFFICIAL TECHNICAL SPECTRUM AUDIT & COMPLIANCE REPORT | PAGE $pageNum", 20f, 48f, subHeaderTextPaint)
        }

        // Helper to draw Footer
        fun drawPageFooter(c: Canvas, pageNum: Int) {
            c.drawLine(20f, pageHeight - 35f, pageWidth - 20f, pageHeight - 35f, linePaint)
            c.drawText("Communications Authority Spectrum Monitoring Division • Confidential Audit Record", 20f, pageHeight - 18f, subHeaderTextPaint)
            c.drawText("Page $pageNum", pageWidth - 60f, pageHeight - 18f, subHeaderTextPaint)
        }

        // Start Page 1
        drawPageHeader(canvas, pageNumber)

        var yOffset = 85f

        // Report Summary Metadata Box
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val generatedDate = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault()).format(Date())

        val compliantCount = inspections.count { it.isCompliant }
        val nonCompliantCount = inspections.count { !it.isCompliant }
        val totalCount = inspections.size

        canvas.drawRoundRect(20f, yOffset, pageWidth - 20f, yOffset + 70f, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(20f, yOffset, pageWidth - 20f, yOffset + 70f, 8f, 8f, cardBorderPaint)

        canvas.drawText("Audit Summary Overview", 32f, yOffset + 22f, titlePaint)
        canvas.drawText("Generated: $generatedDate", 32f, yOffset + 40f, bodyPaint)
        canvas.drawText("Filter Criteria: $filterMode Scope", 32f, yOffset + 55f, bodyPaint)

        canvas.drawText("Total Audited: $totalCount", 320f, yOffset + 22f, boldBodyPaint)
        canvas.drawText("Compliant: $compliantCount", 320f, yOffset + 40f, compliantBadgePaint)
        canvas.drawText("Non-Compliant: $nonCompliantCount", 320f, yOffset + 55f, nonCompliantBadgePaint)

        yOffset += 85f

        // Table / Audit List Header
        canvas.drawText("Detailed Station Inspection Logs", 20f, yOffset, titlePaint)
        yOffset += 15f
        canvas.drawLine(20f, yOffset, pageWidth - 20f, yOffset, linePaint)
        yOffset += 15f

        // Draw each inspection item
        inspections.forEachIndexed { index, entity ->
            val cardHeight = 110f

            // Check page overflow
            if (yOffset + cardHeight > pageHeight - 50f) {
                drawPageFooter(canvas, pageNumber)
                pdfDocument.finishPage(page)

                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas

                drawPageHeader(canvas, pageNumber)
                yOffset = 80f
            }

            // Draw Inspection Card
            canvas.drawRoundRect(20f, yOffset, pageWidth - 20f, yOffset + cardHeight, 6f, 6f, cardBgPaint)
            canvas.drawRoundRect(20f, yOffset, pageWidth - 20f, yOffset + cardHeight, 6f, 6f, cardBorderPaint)

            // Left Side: Station Info
            val stationTitle = "${index + 1}. ${entity.stationName} (${entity.stationType})"
            canvas.drawText(stationTitle, 32f, yOffset + 22f, boldBodyPaint)

            canvas.drawText("Licensee: ${entity.licenseeName}", 32f, yOffset + 40f, bodyPaint)
            canvas.drawText("Location: ${entity.transmitterLocation} (${entity.latitude}, ${entity.longitude})", 32f, yOffset + 55f, bodyPaint)
            canvas.drawText("Frequency/Channel: ${entity.frequencyOrChannel}", 32f, yOffset + 70f, bodyPaint)

            val auditDateStr = dateFormat.format(Date(entity.timestamp))
            canvas.drawText("Inspector: ${entity.inspectorName}  •  Date: $auditDateStr", 32f, yOffset + 85f, bodyPaint)
            if (entity.remarks.isNotBlank()) {
                canvas.drawText("Remarks: ${entity.remarks.take(60)}", 32f, yOffset + 100f, bodyPaint)
            }

            // Right Side: Technical Power & Status
            val powerInfo = "Power: ${entity.assignedPowerKw}kW (Assigned) / ${entity.measuredPowerKw}kW (Measured)"
            canvas.drawText(powerInfo, 290f, yOffset + 40f, bodyPaint)

            val statusText = if (entity.isCompliant) "[ COMPLIANT ]" else "[ NON-COMPLIANT ]"
            val statusPaint = if (entity.isCompliant) compliantBadgePaint else nonCompliantBadgePaint
            canvas.drawText(statusText, 450f, yOffset + 22f, statusPaint)

            val techStatus = "Freq Dev: ${entity.frequencyDeviationKhz}kHz  Harmonic: ${entity.harmonicAttenuationDb}dB"
            canvas.drawText(techStatus, 290f, yOffset + 55f, bodyPaint)

            val spuriousText = if (entity.hasSpuriousEmissions) "Spurious Emissions: DETECTED" else "Spurious Emissions: NONE"
            canvas.drawText(spuriousText, 290f, yOffset + 70f, if (entity.hasSpuriousEmissions) nonCompliantBadgePaint else compliantBadgePaint)

            yOffset += cardHeight + 12f
        }

        // Finish last page
        drawPageFooter(canvas, pageNumber)
        pdfDocument.finishPage(page)

        // Write PDF file to downloads or external directory
        val fileName = "CA_Spectrum_Audit_Report_${System.currentTimeMillis()}.pdf"
        val outputDir = context.getExternalFilesDir(null) ?: context.filesDir
        val pdfFile = File(outputDir, fileName)

        return try {
            val fileOutputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(fileOutputStream)
            fileOutputStream.close()
            pdfDocument.close()
            Toast.makeText(context, "PDF Report generated: ${pdfFile.name}", Toast.LENGTH_LONG).show()
            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            Toast.makeText(context, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
            null
        }
    }
}
