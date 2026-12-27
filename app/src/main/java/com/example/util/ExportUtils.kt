package com.example.util

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.KasbonStatus
import com.example.viewmodel.ReportUiState
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

enum class ReportExportType(val title: String, val filePrefix: String) {
    PENGELUARAN_SUPIR(
        title = "Laporan Pengeluaran Harian Supir",
        filePrefix = "XSET_STUDIO_Pengeluaran_Supir"
    ),
    KASBON_CREW(
        title = "Laporan Kasbon Crew",
        filePrefix = "XSET_STUDIO_Kasbon_Crew"
    )
}

object ExportUtils {
    private const val REPORT_BRAND = "XSET STUDIO"
    private const val DOWNLOAD_SUBFOLDER = "XSET STUDIO"

    private fun csvEscape(value: String): String {
        val clean = value.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ")
        return "\"$clean\""
    }

    fun buildReportCsv(report: ReportUiState, type: ReportExportType): String {
        val sb = StringBuilder()
        // UTF-8 BOM + explicit separator hint so Microsoft Excel opens columns cleanly
        sb.append('\uFEFF')
        sb.appendLine("sep=,")
        sb.appendLine("${type.title.uppercase()} - $REPORT_BRAND")
        sb.appendLine("Periode,${csvEscape(report.periodLabel)}")
        sb.appendLine("Diekspor,${csvEscape(FormatUtils.nowTimestampIso())}")
        sb.appendLine()

        when (type) {
            ReportExportType.PENGELUARAN_SUPIR -> {
                sb.appendLine("RINGKASAN PENGELUARAN SUPIR")
                sb.appendLine("Total Pengeluaran Supir,${report.totalExpense}")
                sb.appendLine("Jumlah Transaksi,${report.expenseCount}")
                sb.appendLine()

                sb.appendLine("REKAP PENGELUARAN PER SUPIR")
                sb.appendLine("Nama Supir,Jumlah Transaksi,Total Pengeluaran")
                if (report.driverSummaries.isEmpty()) {
                    sb.appendLine("Tidak ada data,0,0")
                } else {
                    report.driverSummaries.forEach { s ->
                        sb.appendLine("${csvEscape(s.name)},${s.count},${s.amount}")
                    }
                }
                sb.appendLine()

                sb.appendLine("DETAIL PENGELUARAN HARIAN SUPIR")
                sb.appendLine("Tanggal,Supir,Kategori,Nominal,Catatan,Ada Foto Nota")
                report.filteredExpenses.forEach { e ->
                    val hasPhoto = if (!e.receiptBase64.isNullOrBlank()) "Ya" else "Tidak"
                    sb.appendLine(
                        "${csvEscape(e.date)},${csvEscape(e.driverName)},${csvEscape(e.categoryEnum.label)},${e.amount},${csvEscape(e.note)},$hasPhoto"
                    )
                }
            }

            ReportExportType.KASBON_CREW -> {
                sb.appendLine("RINGKASAN KASBON CREW")
                sb.appendLine("Total Kasbon Belum Lunas (Aktif),${report.totalKasbonActive}")
                sb.appendLine("Total Kasbon Lunas,${report.totalKasbonPaid}")
                sb.appendLine("Jumlah Belum Lunas,${report.activeKasbonCount}")
                sb.appendLine("Jumlah Lunas,${report.paidKasbonCount}")
                sb.appendLine()

                sb.appendLine("REKAP SISA KASBON AKTIF PER CREW")
                sb.appendLine("Nama Crew,Jumlah Belum Lunas,Sisa Kasbon Aktif")
                if (report.crewSummaries.isEmpty()) {
                    sb.appendLine("Tidak ada data,0,0")
                } else {
                    report.crewSummaries.forEach { s ->
                        sb.appendLine("${csvEscape(s.name)},${s.count},${s.amount}")
                    }
                }
                sb.appendLine()

                sb.appendLine("DETAIL KASBON CREW")
                sb.appendLine("Tanggal,Crew,Nominal,Status,Catatan")
                report.filteredKasbons.forEach { k ->
                    sb.appendLine(
                        "${csvEscape(k.date)},${csvEscape(k.crewName)},${k.amount},${csvEscape(k.statusEnum.label)},${csvEscape(k.note)}"
                    )
                }
            }
        }
        return sb.toString()
    }

    /**
     * Generates a dedicated, styled, multi-page A4 PDF for either
     * Laporan Pengeluaran Harian Supir OR Laporan Kasbon Crew.
     */
    fun generateReportPdfFile(
        context: Context,
        report: ReportUiState,
        type: ReportExportType
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "${type.filePrefix}_${FormatUtils.fileTimestamp()}.pdf")

        val pageWidth = 595 // A4 width in PostScript points (72 dpi)
        val pageHeight = 842 // A4 height
        val margin = 36f
        val contentWidth = pageWidth - (margin * 2f)
        val bottomLimit = pageHeight - 44f

        val pdf = PdfDocument()
        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin

        // Colors matching brand
        val emerald = Color.parseColor("#0E8F76")
        val emeraldSoft = Color.parseColor("#E6F7F3")
        val ink = Color.parseColor("#102622")
        val muted = Color.parseColor("#47625D")
        val border = Color.parseColor("#DAE9E4")
        val coralInk = Color.parseColor("#B3322A")
        val coralBg = Color.parseColor("#FFEDE9")
        val greenInk = Color.parseColor("#076D4D")
        val greenBg = Color.parseColor("#DFF6EE")
        val rowAlt = Color.parseColor("#F5FAF8")

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        fun drawFooter(c: Canvas, num: Int) {
            paint.color = border
            paint.strokeWidth = 0.8f
            c.drawLine(margin, pageHeight - 30f, pageWidth - margin, pageHeight - 30f, paint)
            paint.color = muted
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textAlign = Paint.Align.LEFT
            c.drawText(
                "$REPORT_BRAND • ${type.title} • Dicetak ${FormatUtils.nowTimestampIso().replace("T", " ")}",
                margin,
                pageHeight - 16f,
                paint
            )
            paint.textAlign = Paint.Align.RIGHT
            c.drawText("Halaman $num", pageWidth - margin, pageHeight - 16f, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > bottomLimit) {
                drawFooter(canvas, pageNumber)
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin
            }
        }

        fun ellipsize(text: String, maxChars: Int): String =
            if (text.length <= maxChars) text else text.take((maxChars - 1).coerceAtLeast(1)) + "…"

        fun drawSectionTitle(title: String) {
            ensureSpace(38f)
            y += 10f
            paint.color = emerald
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(title, margin, y + 12f, paint)
            y += 18f
        }

        fun drawTableHeader(cols: List<Pair<String, Float>>, rightAlignCols: Set<Int> = emptySet()) {
            ensureSpace(24f)
            paint.color = emeraldSoft
            canvas.drawRect(margin, y, margin + contentWidth, y + 20f, paint)
            paint.color = border
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 0.8f
            canvas.drawRect(margin, y, margin + contentWidth, y + 20f, paint)
            paint.style = Paint.Style.FILL

            paint.color = Color.parseColor("#064438")
            paint.textSize = 8.8f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            var x = margin
            cols.forEachIndexed { idx, (label, width) ->
                if (idx in rightAlignCols) {
                    paint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(label, x + width - 6f, y + 13.5f, paint)
                } else {
                    paint.textAlign = Paint.Align.LEFT
                    canvas.drawText(label, x + 6f, y + 13.5f, paint)
                }
                x += width
            }
            paint.textAlign = Paint.Align.LEFT
            y += 20f
        }

        fun drawTableRow(
            values: List<String>,
            widths: List<Float>,
            isAlt: Boolean,
            rightAlignCols: Set<Int> = emptySet(),
            colorOverrides: Map<Int, Int> = emptyMap()
        ) {
            ensureSpace(20f)
            if (isAlt) {
                paint.color = rowAlt
                canvas.drawRect(margin, y, margin + contentWidth, y + 19f, paint)
            }
            paint.color = border
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 0.6f
            canvas.drawRect(margin, y, margin + contentWidth, y + 19f, paint)
            paint.style = Paint.Style.FILL

            paint.textSize = 8.6f
            var x = margin
            values.forEachIndexed { idx, value ->
                paint.color = colorOverrides[idx] ?: ink
                paint.typeface = Typeface.create(
                    Typeface.DEFAULT,
                    if (colorOverrides.containsKey(idx)) Typeface.BOLD else Typeface.NORMAL
                )
                if (idx in rightAlignCols) {
                    paint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(value, x + widths[idx] - 6f, y + 12.8f, paint)
                } else {
                    paint.textAlign = Paint.Align.LEFT
                    canvas.drawText(value, x + 6f, y + 12.8f, paint)
                }
                x += widths[idx]
            }
            paint.textAlign = Paint.Align.LEFT
            y += 19f
        }

        fun drawEmptyRow(message: String) {
            ensureSpace(22f)
            paint.color = border
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 0.6f
            canvas.drawRect(margin, y, margin + contentWidth, y + 20f, paint)
            paint.style = Paint.Style.FILL
            paint.color = muted
            paint.textSize = 8.6f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(message, margin + contentWidth / 2f, y + 13.5f, paint)
            paint.textAlign = Paint.Align.LEFT
            y += 20f
        }

        // Header banner
        paint.color = emerald
        canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + 60f), 10f, 10f, paint)
        paint.color = Color.WHITE
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(REPORT_BRAND, margin + 16f, y + 27f, paint)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.parseColor("#E6F7F3")
        canvas.drawText("${type.title}  •  Periode: ${report.periodLabel}", margin + 16f, y + 46f, paint)
        y += 74f

        val sumCols = listOf("Nama" to contentWidth * 0.52f, "Jumlah" to contentWidth * 0.20f, "Total" to contentWidth * 0.28f)
        val sumWidths = sumCols.map { it.second }

        when (type) {
            ReportExportType.PENGELUARAN_SUPIR -> {
                // 2 Summary cards for Pengeluaran Supir
                val gap = 10f
                val cardW = (contentWidth - gap) / 2f
                val cards = listOf(
                    Triple("Total Pengeluaran Supir", FormatUtils.formatRupiah(report.totalExpense), Triple(emeraldSoft, emerald, "Akumulasi periode terpilih")),
                    Triple("Jumlah Transaksi", "${report.expenseCount} nota", Triple(rowAlt, ink, "${report.driverSummaries.size} supir tercatat"))
                )
                cards.forEachIndexed { idx, (label, amount, style) ->
                    val (bg, fg, sub) = style
                    val cx = margin + idx * (cardW + gap)
                    paint.color = bg
                    canvas.drawRoundRect(RectF(cx, y, cx + cardW, y + 58f), 8f, 8f, paint)
                    paint.color = fg
                    paint.textSize = 8.6f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(label, cx + 12f, y + 17f, paint)
                    paint.textSize = 14f
                    canvas.drawText(amount, cx + 12f, y + 37f, paint)
                    paint.textSize = 8f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    canvas.drawText(sub, cx + 12f, y + 50f, paint)
                }
                y += 66f

                drawSectionTitle("Rekap Pengeluaran per Supir")
                drawTableHeader(
                    listOf("Nama Supir" to contentWidth * 0.52f, "Transaksi" to contentWidth * 0.20f, "Total" to contentWidth * 0.28f),
                    rightAlignCols = setOf(1, 2)
                )
                if (report.driverSummaries.isEmpty()) {
                    drawEmptyRow("Tidak ada pengeluaran supir pada periode ini.")
                } else {
                    report.driverSummaries.forEachIndexed { i, s ->
                        drawTableRow(
                            values = listOf(ellipsize(s.name, 34), "${s.count}x", FormatUtils.formatRupiah(s.amount)),
                            widths = sumWidths,
                            isAlt = i % 2 == 1,
                            rightAlignCols = setOf(1, 2)
                        )
                    }
                }

                drawSectionTitle("Detail Pengeluaran Harian Supir")
                val expCols = listOf(
                    "Tanggal" to 68f,
                    "Supir" to 105f,
                    "Kategori" to 62f,
                    "Catatan" to (contentWidth - 68f - 105f - 62f - 90f),
                    "Nominal" to 90f
                )
                val expWidths = expCols.map { it.second }
                drawTableHeader(expCols, rightAlignCols = setOf(4))
                if (report.filteredExpenses.isEmpty()) {
                    drawEmptyRow("Belum ada catatan pengeluaran pada periode ini.")
                } else {
                    report.filteredExpenses.forEachIndexed { i, e ->
                        drawTableRow(
                            values = listOf(
                                e.date,
                                ellipsize(e.driverName, 18),
                                e.categoryEnum.label,
                                ellipsize(e.note.ifBlank { "-" }, 34),
                                FormatUtils.formatRupiah(e.amount)
                            ),
                            widths = expWidths,
                            isAlt = i % 2 == 1,
                            rightAlignCols = setOf(4)
                        )
                    }
                }
            }

            ReportExportType.KASBON_CREW -> {
                // 2 Summary cards for Kasbon Crew
                val gap = 10f
                val cardW = (contentWidth - gap) / 2f
                val cards = listOf(
                    Triple("Kasbon Belum Lunas (Aktif)", FormatUtils.formatRupiah(report.totalKasbonActive), Triple(coralBg, coralInk, "${report.activeKasbonCount} catatan aktif")),
                    Triple("Total Kasbon Lunas", FormatUtils.formatRupiah(report.totalKasbonPaid), Triple(greenBg, greenInk, "${report.paidKasbonCount} selesai"))
                )
                cards.forEachIndexed { idx, (label, amount, style) ->
                    val (bg, fg, sub) = style
                    val cx = margin + idx * (cardW + gap)
                    paint.color = bg
                    canvas.drawRoundRect(RectF(cx, y, cx + cardW, y + 58f), 8f, 8f, paint)
                    paint.color = fg
                    paint.textSize = 8.6f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(label, cx + 12f, y + 17f, paint)
                    paint.textSize = 14f
                    canvas.drawText(amount, cx + 12f, y + 37f, paint)
                    paint.textSize = 8f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    canvas.drawText(sub, cx + 12f, y + 50f, paint)
                }
                y += 66f

                drawSectionTitle("Rekap Sisa Kasbon Aktif per Crew")
                drawTableHeader(
                    listOf("Nama Crew" to contentWidth * 0.52f, "Belum Lunas" to contentWidth * 0.20f, "Sisa Kasbon" to contentWidth * 0.28f),
                    rightAlignCols = setOf(1, 2)
                )
                if (report.crewSummaries.isEmpty()) {
                    drawEmptyRow("Tidak ada sisa kasbon aktif pada periode ini.")
                } else {
                    report.crewSummaries.forEachIndexed { i, s ->
                        drawTableRow(
                            values = listOf(ellipsize(s.name, 34), "${s.count}x", FormatUtils.formatRupiah(s.amount)),
                            widths = sumWidths,
                            isAlt = i % 2 == 1,
                            rightAlignCols = setOf(1, 2),
                            colorOverrides = mapOf(2 to coralInk)
                        )
                    }
                }

                drawSectionTitle("Detail Kasbon Crew")
                val ksbCols = listOf(
                    "Tanggal" to 68f,
                    "Crew" to 105f,
                    "Status" to 74f,
                    "Catatan" to (contentWidth - 68f - 105f - 74f - 90f),
                    "Nominal" to 90f
                )
                val ksbWidths = ksbCols.map { it.second }
                drawTableHeader(ksbCols, rightAlignCols = setOf(4))
                if (report.filteredKasbons.isEmpty()) {
                    drawEmptyRow("Belum ada catatan kasbon pada periode ini.")
                } else {
                    report.filteredKasbons.forEachIndexed { i, k ->
                        val isPaid = k.statusEnum == KasbonStatus.LUNAS
                        drawTableRow(
                            values = listOf(
                                k.date,
                                ellipsize(k.crewName, 18),
                                k.statusEnum.label,
                                ellipsize(k.note.ifBlank { "-" }, 32),
                                FormatUtils.formatRupiah(k.amount)
                            ),
                            widths = ksbWidths,
                            isAlt = i % 2 == 1,
                            rightAlignCols = setOf(4),
                            colorOverrides = mapOf(2 to if (isPaid) greenInk else coralInk)
                        )
                    }
                }
            }
        }

        drawFooter(canvas, pageNumber)
        pdf.finishPage(page)

        FileOutputStream(file).use { out ->
            pdf.writeTo(out)
        }
        pdf.close()
        return file
    }

    fun generateReportCsvFile(
        context: Context,
        report: ReportUiState,
        type: ReportExportType
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "${type.filePrefix}_${FormatUtils.fileTimestamp()}.csv")
        file.writeText(buildReportCsv(report, type), Charsets.UTF_8)
        return file
    }

    fun saveToDownloads(
        context: Context,
        displayName: String,
        mimeType: String,
        bytes: ByteArray
    ): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$DOWNLOAD_SUBFOLDER")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: run {
                    resolver.delete(uri, null, null)
                    return null
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun printPdfFile(context: Context, pdfFile: File, jobName: String): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        return try {
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(pdfFile.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    if (destination == null) {
                        callback.onWriteFailed("Tujuan cetak tidak tersedia.")
                        return
                    }
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        if (cancellationSignal?.isCanceled == true) {
                            callback.onWriteCancelled()
                        } else {
                            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                        }
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message ?: "Gagal menulis dokumen PDF.")
                    }
                }
            }
            printManager.print(
                jobName,
                adapter,
                PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareReportFile(context: Context, file: File, mimeType: String, chooserTitle: String): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
