package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.ExpenseEntity
import com.example.data.KasbonEntity
import com.example.viewmodel.PersonSummary

object ExportUtils {

    private fun csvEscape(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }

    fun buildReportCsv(
        periodLabel: String,
        totalExpense: Long,
        totalKasbonActive: Long,
        totalKasbonPaid: Long,
        driverSummaries: List<PersonSummary>,
        crewSummaries: List<PersonSummary>,
        expenses: List<ExpenseEntity>,
        kasbons: List<KasbonEntity>
    ): String {
        val sb = StringBuilder()
        // UTF-8 BOM for Microsoft Excel compatibility
        sb.append('\uFEFF')
        sb.appendLine("LAPORAN KEUANGAN OPERASIONAL - SET STUDIO")
        sb.appendLine("Periode,${csvEscape(periodLabel)}")
        sb.appendLine("Diekspor,${csvEscape(FormatUtils.nowTimestampIso())}")
        sb.appendLine()
        sb.appendLine("RINGKASAN")
        sb.appendLine("Total Pengeluaran Supir,$totalExpense")
        sb.appendLine("Total Kasbon Belum Lunas (Aktif),$totalKasbonActive")
        sb.appendLine("Total Kasbon Lunas,$totalKasbonPaid")
        sb.appendLine()

        sb.appendLine("REKAP PENGELUARAN PER SUPIR")
        sb.appendLine("Nama Supir,Jumlah Transaksi,Total Pengeluaran")
        driverSummaries.forEach { s ->
            sb.appendLine("${csvEscape(s.name)},${s.count},${s.amount}")
        }
        sb.appendLine()

        sb.appendLine("REKAP SISA KASBON AKTIF PER CREW")
        sb.appendLine("Nama Crew,Jumlah Belum Lunas,Sisa Kasbon Aktif")
        crewSummaries.forEach { s ->
            sb.appendLine("${csvEscape(s.name)},${s.count},${s.amount}")
        }
        sb.appendLine()

        sb.appendLine("DETAIL PENGELUARAN SUPIR")
        sb.appendLine("Tanggal,Supir,Kategori,Nominal,Catatan,Ada Foto Nota")
        expenses.forEach { e ->
            val hasPhoto = if (!e.receiptBase64.isNullOrBlank()) "Ya" else "Tidak"
            sb.appendLine(
                "${csvEscape(e.date)},${csvEscape(e.driverName)},${csvEscape(e.categoryEnum.label)},${e.amount},${csvEscape(e.note)},$hasPhoto"
            )
        }
        sb.appendLine()

        sb.appendLine("DETAIL KASBON CREW")
        sb.appendLine("Tanggal,Crew,Nominal,Status,Catatan")
        kasbons.forEach { k ->
            sb.appendLine(
                "${csvEscape(k.date)},${csvEscape(k.crewName)},${k.amount},${csvEscape(k.statusEnum.label)},${csvEscape(k.note)}"
            )
        }
        return sb.toString()
    }

    private fun htmlEscape(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    fun printReportPdf(
        context: Context,
        periodLabel: String,
        totalExpense: Long,
        totalKasbonActive: Long,
        totalKasbonPaid: Long,
        driverSummaries: List<PersonSummary>,
        crewSummaries: List<PersonSummary>,
        expenses: List<ExpenseEntity>,
        kasbons: List<KasbonEntity>
    ) {
        val html = buildString {
            append(
                """
                <!DOCTYPE html>
                <html lang="id">
                <head>
                  <meta charset="UTF-8" />
                  <style>
                    body { font-family: Arial, sans-serif; color: #102622; padding: 18px; font-size: 12px; }
                    .header { border-bottom: 3px solid #0E8F76; padding-bottom: 10px; margin-bottom: 16px; }
                    .brand { font-size: 22px; font-weight: bold; color: #0E8F76; margin: 0; }
                    .sub { color: #47625D; margin: 4px 0 0 0; }
                    .cards { display: table; width: 100%; border-spacing: 8px 0; margin: 12px -8px 18px -8px; }
                    .card { display: table-cell; background: #F5FAF8; border: 1px solid #DAE9E4; border-radius: 10px; padding: 12px; width: 33.3%; }
                    .card-label { font-size: 11px; color: #47625D; margin-bottom: 4px; }
                    .card-val { font-size: 16px; font-weight: bold; color: #102622; }
                    h3 { font-size: 14px; color: #0A6D5A; margin: 18px 0 6px 0; }
                    table { width: 100%; border-collapse: collapse; margin-bottom: 12px; }
                    th { background: #E6F7F3; color: #064438; text-align: left; padding: 7px 8px; border: 1px solid #DAE9E4; font-size: 11px; }
                    td { padding: 6px 8px; border: 1px solid #DAE9E4; font-size: 11px; }
                    .num { text-align: right; font-variant-numeric: tabular-nums; }
                    .badge-aktif { color: #B3322A; font-weight: bold; }
                    .badge-lunas { color: #076D4D; font-weight: bold; }
                    .empty { color: #6B857F; font-style: italic; text-align: center; }
                  </style>
                </head>
                <body>
                  <div class="header">
                    <p class="brand">SET STUDIO</p>
                    <p class="sub">Laporan Operasional &amp; Keuangan &bull; Periode: ${htmlEscape(periodLabel)}</p>
                  </div>
                  <div class="cards">
                    <div class="card">
                      <div class="card-label">Total Pengeluaran Supir</div>
                      <div class="card-val">${FormatUtils.formatRupiah(totalExpense)}</div>
                    </div>
                    <div class="card">
                      <div class="card-label">Kasbon Belum Lunas (Aktif)</div>
                      <div class="card-val" style="color:#B3322A;">${FormatUtils.formatRupiah(totalKasbonActive)}</div>
                    </div>
                    <div class="card">
                      <div class="card-label">Total Kasbon Lunas</div>
                      <div class="card-val" style="color:#076D4D;">${FormatUtils.formatRupiah(totalKasbonPaid)}</div>
                    </div>
                  </div>
                """.trimIndent()
            )

            append("<h3>Rekap Pengeluaran per Supir</h3><table><tr><th>Nama Supir</th><th class='num'>Transaksi</th><th class='num'>Total</th></tr>")
            if (driverSummaries.isEmpty()) {
                append("<tr><td colspan='3' class='empty'>Tidak ada data pengeluaran pada periode ini.</td></tr>")
            } else {
                driverSummaries.forEach {
                    append("<tr><td>${htmlEscape(it.name)}</td><td class='num'>${it.count}x</td><td class='num'>${FormatUtils.formatRupiah(it.amount)}</td></tr>")
                }
            }
            append("</table>")

            append("<h3>Rekap Sisa Kasbon Aktif per Crew</h3><table><tr><th>Nama Crew</th><th class='num'>Belum Lunas</th><th class='num'>Sisa Kasbon</th></tr>")
            if (crewSummaries.isEmpty()) {
                append("<tr><td colspan='3' class='empty'>Tidak ada kasbon aktif pada periode ini.</td></tr>")
            } else {
                crewSummaries.forEach {
                    append("<tr><td>${htmlEscape(it.name)}</td><td class='num'>${it.count}x</td><td class='num'>${FormatUtils.formatRupiah(it.amount)}</td></tr>")
                }
            }
            append("</table>")

            append("<h3>Detail Pengeluaran Supir</h3><table><tr><th>Tanggal</th><th>Supir</th><th>Kategori</th><th>Catatan</th><th class='num'>Nominal</th></tr>")
            if (expenses.isEmpty()) {
                append("<tr><td colspan='5' class='empty'>Belum ada catatan pengeluaran.</td></tr>")
            } else {
                expenses.forEach { e ->
                    append("<tr><td>${htmlEscape(e.date)}</td><td>${htmlEscape(e.driverName)}</td><td>${htmlEscape(e.categoryEnum.label)}</td><td>${htmlEscape(e.note.ifBlank { "-" })}</td><td class='num'>${FormatUtils.formatRupiah(e.amount)}</td></tr>")
                }
            }
            append("</table>")

            append("<h3>Detail Kasbon Crew</h3><table><tr><th>Tanggal</th><th>Crew</th><th>Status</th><th>Catatan</th><th class='num'>Nominal</th></tr>")
            if (kasbons.isEmpty()) {
                append("<tr><td colspan='5' class='empty'>Belum ada catatan kasbon.</td></tr>")
            } else {
                kasbons.forEach { k ->
                    val cls = if (k.statusEnum.name == "LUNAS") "badge-lunas" else "badge-aktif"
                    append("<tr><td>${htmlEscape(k.date)}</td><td>${htmlEscape(k.crewName)}</td><td class='$cls'>${htmlEscape(k.statusEnum.label)}</td><td>${htmlEscape(k.note.ifBlank { "-" })}</td><td class='num'>${FormatUtils.formatRupiah(k.amount)}</td></tr>")
                }
            }
            append("</table></body></html>")
        }

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "SET_STUDIO_Laporan_${FormatUtils.fileTimestamp()}"
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    printAdapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }
}
