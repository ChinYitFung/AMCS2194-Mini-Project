package com.example.svecs.adminManagement.logic

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.svecs.adminManagement.model.SummaryReport
import java.io.File
import java.io.FileOutputStream

fun generateReportBitmap(report: SummaryReport): Bitmap {
    val width = 595
    val height = 842
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawReportTable(canvas, report)
    return bitmap
}

fun exportReportToPdf(context: Context, report: SummaryReport) {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size: 595 x 842
    val page = pdfDocument.startPage(pageInfo)

    drawReportTable(page.canvas, report)

    pdfDocument.finishPage(page)

    val documentsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
    if (documentsDir != null && !documentsDir.exists()) {
        documentsDir.mkdirs()
    }

    val file = File(documentsDir, "${report.reportId}.pdf")
    try {
        val fos = FileOutputStream(file)
        pdfDocument.writeTo(fos)
        pdfDocument.close()
        fos.close()

        // Generate FileProvider Uri for sharing
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        // Create Android ShareSheet Intent
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(shareIntent, "Share Summary Report PDF")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to export & share PDF: ${e.message}", Toast.LENGTH_LONG).show()
        pdfDocument.close()
    }
}

private fun drawReportTable(canvas: Canvas, report: SummaryReport) {
    // Light background
    canvas.drawColor(Color.parseColor("#F8F9FA"))

    val paint = Paint().apply {
        textSize = 14f
        color = Color.BLACK
    }
    val titlePaint = Paint().apply {
        textSize = 22f
        isFakeBoldText = true
        color = Color.parseColor("#1976D2") // Primary Blue
    }
    val subtitlePaint = Paint().apply {
        textSize = 12f
        color = Color.GRAY
    }
    val headerBgPaint = Paint().apply {
        color = Color.parseColor("#1976D2")
    }
    val headerTextPaint = Paint().apply {
        textSize = 14f
        isFakeBoldText = true
        color = Color.WHITE
    }
    val linePaint = Paint().apply {
        color = Color.parseColor("#D0D0D0")
        strokeWidth = 1f
    }
    val zebraPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
    }
    val zebraAltPaint = Paint().apply {
        color = Color.parseColor("#F1F3F5")
    }

    var y = 60f
    val leftMargin = 50f
    val rightMargin = 545f

    // Title
    canvas.drawText("SVECS Summary Report", leftMargin, y, titlePaint)
    y += 20f
    canvas.drawText("Single Vendor E-Commerce System Management", leftMargin, y, subtitlePaint)
    y += 40f

    // Table Header
    val headerHeight = 35f
    canvas.drawRect(leftMargin, y, rightMargin, y + headerHeight, headerBgPaint)
    canvas.drawText("Metric / Field", leftMargin + 15f, y + 23f, headerTextPaint)
    canvas.drawText("Report Data Value", leftMargin + 230f, y + 23f, headerTextPaint)
    y += headerHeight

    // Table rows data
    val rows = listOf(
        Pair("Report ID", report.reportId),
        Pair("Generated Date", report.generatedDate),
        Pair("Date Range", report.dateRange),
        Pair("Total Revenue", "RM ${report.totalRevenue}"),
        Pair("Total Orders", "${report.totalOrders}"),
        Pair("Pending Orders", "${report.pendingOrders}"),
        Pair("Total Customers", "${report.totalCustomers}")
    )

    val rowHeight = 35f
    rows.forEachIndexed { index, row ->
        // Row background (zebra striping)
        val bgPaint = if (index % 2 == 0) zebraPaint else zebraAltPaint
        canvas.drawRect(leftMargin, y, rightMargin, y + rowHeight, bgPaint)

        // Row borders
        canvas.drawLine(leftMargin, y + rowHeight, rightMargin, y + rowHeight, linePaint)
        canvas.drawLine(leftMargin, y, leftMargin, y + rowHeight, linePaint)
        canvas.drawLine(rightMargin, y, rightMargin, y + rowHeight, linePaint)
        canvas.drawLine(leftMargin + 215f, y, leftMargin + 215f, y + rowHeight, linePaint)

        // Row text formatting
        paint.isFakeBoldText = (index == 3) // Bold for revenue
        if (index == 3) {
            paint.color = Color.parseColor("#2E7D32") // Green for revenue
        } else {
            paint.color = Color.parseColor("#212529")
        }

        canvas.drawText(row.first, leftMargin + 15f, y + 23f, paint)
        canvas.drawText(row.second, leftMargin + 230f, y + 23f, paint)

        y += rowHeight
    }
}
