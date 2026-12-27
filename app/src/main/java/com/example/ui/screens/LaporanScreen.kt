package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PersonRole
import com.example.ui.components.CleanCard
import com.example.ui.components.DatePickerField
import com.example.ui.components.DonutRingChart
import com.example.ui.components.DonutSegment
import com.example.ui.components.PersonAvatar
import com.example.ui.components.categoryVisual
import com.example.ui.theme.ChartCoral
import com.example.ui.theme.ChartMint
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.StatusBelumBg
import com.example.ui.theme.StatusBelumInk
import com.example.ui.theme.StatusLunasBg
import com.example.ui.theme.StatusLunasInk
import com.example.util.ExportUtils
import com.example.util.FormatUtils
import com.example.util.ReportExportType
import com.example.viewmodel.PersonSummary
import com.example.viewmodel.ReportPeriod
import com.example.viewmodel.ReportUiState

@Composable
fun LaporanScreen(
    report: ReportUiState,
    onPeriodChange: (ReportPeriod) -> Unit,
    onDateRangeChange: (startIso: String, endIso: String) -> Unit,
    onExportCsv: (uri: android.net.Uri, csvContent: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeReportTab by rememberSaveable { mutableStateOf(ReportExportType.PENGELUARAN_SUPIR) }

    val csvSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/*")
    ) { uri ->
        if (uri != null) {
            onExportCsv(uri, ExportUtils.buildReportCsv(report, activeReportTab))
        }
    }

    val pdfSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val pdfFile = ExportUtils.generateReportPdfFile(context, report, activeReportTab)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    pdfFile.inputStream().use { it.copyTo(out) }
                } ?: throw IllegalStateException("Tidak bisa menulis file PDF")
                onShowMessage("PDF berhasil disimpan: ${pdfFile.name}")
            }.onFailure { e ->
                onShowMessage("Gagal simpan PDF: ${e.message ?: "Error"}")
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Segmented tabs separating Pengeluaran Supir vs Kasbon Crew reports
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ReportExportType.entries.forEach { tab ->
                    val selected = activeReportTab == tab
                    Surface(
                        onClick = { activeReportTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("laporan_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (tab == ReportExportType.PENGELUARAN_SUPIR) {
                                        Icons.Rounded.DirectionsCar
                                    } else {
                                        Icons.Rounded.AccountBalanceWallet
                                    },
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (tab == ReportExportType.PENGELUARAN_SUPIR) {
                                        "Pengeluaran"
                                    } else {
                                        "Kasbon Crew"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = activeReportTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "laporan_tab_content",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                ReportExportType.PENGELUARAN_SUPIR -> PengeluaranReportContent(
                    report = report,
                    onPeriodChange = onPeriodChange,
                    onDateRangeChange = onDateRangeChange,
                    onDownloadCsv = {
                        val fileName = "${tab.filePrefix}_${FormatUtils.fileTimestamp()}.csv"
                        val csvBytes = ExportUtils.buildReportCsv(report, tab).toByteArray(Charsets.UTF_8)
                        val saved = ExportUtils.saveToDownloads(context, fileName, "text/csv", csvBytes)
                        if (saved != null) {
                            onShowMessage("Excel/CSV disimpan di Download/XSET STUDIO/$fileName")
                        } else {
                            runCatching { csvSafLauncher.launch(fileName) }
                                .onFailure { onShowMessage("Gagal membuka penyimpanan CSV.") }
                        }
                    },
                    onSavePdf = {
                        runCatching {
                            val pdfFile = ExportUtils.generateReportPdfFile(context, report, tab)
                            val saved = ExportUtils.saveToDownloads(context, pdfFile.name, "application/pdf", pdfFile.readBytes())
                            if (saved != null) {
                                onShowMessage("PDF disimpan di Download/XSET STUDIO/${pdfFile.name}")
                            } else {
                                pdfSafLauncher.launch(pdfFile.name)
                            }
                        }.onFailure { e ->
                            onShowMessage("Gagal membuat PDF: ${e.message ?: "Error"}")
                        }
                    },
                    onPrintPdf = {
                        runCatching {
                            val pdfFile = ExportUtils.generateReportPdfFile(context, report, tab)
                            val ok = ExportUtils.printPdfFile(context, pdfFile, pdfFile.nameWithoutExtension)
                            if (!ok) {
                                val shared = ExportUtils.shareReportFile(context, pdfFile, "application/pdf", "Cetak Laporan PDF")
                                onShowMessage(
                                    if (shared) "Dialog cetak tidak tersedia, PDF dibuka untuk dibagikan."
                                    else "Layanan cetak PDF tidak tersedia di perangkat ini."
                                )
                            }
                        }.onFailure { e ->
                            onShowMessage("Gagal mencetak PDF: ${e.message ?: "Error"}")
                        }
                    },
                    onSharePdf = {
                        runCatching {
                            val pdfFile = ExportUtils.generateReportPdfFile(context, report, tab)
                            val ok = ExportUtils.shareReportFile(context, pdfFile, "application/pdf", "Bagikan ${tab.title}")
                            if (!ok) onShowMessage("Tidak ada aplikasi untuk membagikan PDF.")
                        }.onFailure { e ->
                            onShowMessage("Gagal membagikan PDF: ${e.message ?: "Error"}")
                        }
                    },
                    onShareCsv = {
                        runCatching {
                            val csvFile = ExportUtils.generateReportCsvFile(context, report, tab)
                            val ok = ExportUtils.shareReportFile(context, csvFile, "text/csv", "Bagikan Excel/CSV")
                            if (!ok) onShowMessage("Tidak ada aplikasi untuk membagikan CSV.")
                        }.onFailure { e ->
                            onShowMessage("Gagal membagikan CSV: ${e.message ?: "Error"}")
                        }
                    }
                )

                ReportExportType.KASBON_CREW -> KasbonReportContent(
                    report = report,
                    onPeriodChange = onPeriodChange,
                    onDateRangeChange = onDateRangeChange,
                    onDownloadCsv = {
                        val fileName = "${tab.filePrefix}_${FormatUtils.fileTimestamp()}.csv"
                        val csvBytes = ExportUtils.buildReportCsv(report, tab).toByteArray(Charsets.UTF_8)
                        val saved = ExportUtils.saveToDownloads(context, fileName, "text/csv", csvBytes)
                        if (saved != null) {
                            onShowMessage("Excel/CSV disimpan di Download/XSET STUDIO/$fileName")
                        } else {
                            runCatching { csvSafLauncher.launch(fileName) }
                                .onFailure { onShowMessage("Gagal membuka penyimpanan CSV.") }
                        }
                    },
                    onSavePdf = {
                        runCatching {
                            val pdfFile = ExportUtils.generateReportPdfFile(context, report, tab)
                            val saved = ExportUtils.saveToDownloads(context, pdfFile.name, "application/pdf", pdfFile.readBytes())
                            if (saved != null) {
                                onShowMessage("PDF disimpan di Download/XSET STUDIO/${pdfFile.name}")
                            } else {
                                pdfSafLauncher.launch(pdfFile.name)
                            }
                        }.onFailure { e ->
                            onShowMessage("Gagal membuat PDF: ${e.message ?: "Error"}")
                        }
                    },
                    onPrintPdf = {
                        runCatching {
                            val pdfFile = ExportUtils.generateReportPdfFile(context, report, tab)
                            val ok = ExportUtils.printPdfFile(context, pdfFile, pdfFile.nameWithoutExtension)
                            if (!ok) {
                                val shared = ExportUtils.shareReportFile(context, pdfFile, "application/pdf", "Cetak Laporan PDF")
                                onShowMessage(
                                    if (shared) "Dialog cetak tidak tersedia, PDF dibuka untuk dibagikan."
                                    else "Layanan cetak PDF tidak tersedia di perangkat ini."
                                )
                            }
                        }.onFailure { e ->
                            onShowMessage("Gagal mencetak PDF: ${e.message ?: "Error"}")
                        }
                    },
                    onSharePdf = {
                        runCatching {
                            val pdfFile = ExportUtils.generateReportPdfFile(context, report, tab)
                            val ok = ExportUtils.shareReportFile(context, pdfFile, "application/pdf", "Bagikan ${tab.title}")
                            if (!ok) onShowMessage("Tidak ada aplikasi untuk membagikan PDF.")
                        }.onFailure { e ->
                            onShowMessage("Gagal membagikan PDF: ${e.message ?: "Error"}")
                        }
                    },
                    onShareCsv = {
                        runCatching {
                            val csvFile = ExportUtils.generateReportCsvFile(context, report, tab)
                            val ok = ExportUtils.shareReportFile(context, csvFile, "text/csv", "Bagikan Excel/CSV")
                            if (!ok) onShowMessage("Tidak ada aplikasi untuk membagikan CSV.")
                        }.onFailure { e ->
                            onShowMessage("Gagal membagikan CSV: ${e.message ?: "Error"}")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ReportPeriodFilterBar(
    report: ReportUiState,
    onPeriodChange: (ReportPeriod) -> Unit,
    onDateRangeChange: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Periode Laporan • XSET STUDIO",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReportPeriod.entries.forEach { period ->
                val selected = report.period == period
                FilterChip(
                    selected = selected,
                    onClick = { onPeriodChange(period) },
                    label = {
                        Text(
                            period.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    leadingIcon = if (period == ReportPeriod.RENTANG) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("report_period_${period.name.lowercase()}")
                )
            }
        }

        if (report.period == ReportPeriod.RENTANG) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DatePickerField(
                    label = "Dari",
                    isoDate = report.startDate,
                    onDateSelected = { newStart -> onDateRangeChange(newStart, report.endDate) },
                    modifier = Modifier.weight(1f),
                    testTag = "report_start_date"
                )
                DatePickerField(
                    label = "Sampai",
                    isoDate = report.endDate,
                    onDateSelected = { newEnd -> onDateRangeChange(report.startDate, newEnd) },
                    modifier = Modifier.weight(1f),
                    testTag = "report_end_date"
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PengeluaranReportContent(
    report: ReportUiState,
    onPeriodChange: (ReportPeriod) -> Unit,
    onDateRangeChange: (String, String) -> Unit,
    onDownloadCsv: () -> Unit,
    onSavePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareCsv: () -> Unit
) {
    val donutSegments = remember(report.categoryBreakdown) {
        report.categoryBreakdown.map { item ->
            DonutSegment(
                label = item.category.label,
                value = item.amount,
                color = categoryVisual(item.category).accent
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ReportPeriodFilterBar(report, onPeriodChange, onDateRangeChange)
        }

        item {
            ReportStatCard(
                title = "Total Pengeluaran Harian Supir",
                amount = report.totalExpense,
                subtitle = "${report.expenseCount} transaksi • ${report.driverSummaries.size} supir",
                icon = Icons.Rounded.DirectionsCar,
                background = MintSoft,
                accentColor = MintPrimary,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            CleanCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Distribusi Pengeluaran Supir",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = report.periodLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = MintSoft) {
                            Text(
                                text = "${report.expenseCount} nota",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DonutRingChart(
                        segments = donutSegments,
                        centerValue = FormatUtils.formatRupiahCompact(report.totalExpense),
                        centerLabel = "Total Pengeluaran\nSupir",
                        size = 196.dp,
                        strokeWidth = 26.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (report.categoryBreakdown.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            report.categoryBreakdown.forEach { item ->
                                val visual = categoryVisual(item.category)
                                Surface(shape = RoundedCornerShape(50), color = visual.background) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(visual.accent)
                                        )
                                        Text(
                                            text = "${item.category.label}: ${FormatUtils.formatRupiahCompact(item.amount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = visual.ink
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Belum ada pengeluaran supir pada periode ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            SummaryTableCard(
                title = "Rekap Pengeluaran per Supir",
                emptyText = "Tidak ada pengeluaran supir pada periode ini.",
                items = report.driverSummaries,
                role = PersonRole.SUPIR,
                barColor = MintPrimary,
                countSuffix = "transaksi"
            )
        }

        item {
            ExportActionsCard(
                title = "Ekspor Laporan Pengeluaran Supir",
                subtitle = "Hanya memuat data pengeluaran harian supir (XSET STUDIO)",
                onDownloadCsv = onDownloadCsv,
                onSavePdf = onSavePdf,
                onPrintPdf = onPrintPdf,
                onSharePdf = onSharePdf,
                onShareCsv = onShareCsv
            )
        }
    }
}

@Composable
private fun KasbonReportContent(
    report: ReportUiState,
    onPeriodChange: (ReportPeriod) -> Unit,
    onDateRangeChange: (String, String) -> Unit,
    onDownloadCsv: () -> Unit,
    onSavePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareCsv: () -> Unit
) {
    val totalKasbon = report.totalKasbonActive + report.totalKasbonPaid
    val donutSegments = remember(report.totalKasbonActive, report.totalKasbonPaid) {
        listOf(
            DonutSegment("Belum Lunas", report.totalKasbonActive, ChartCoral),
            DonutSegment("Lunas", report.totalKasbonPaid, ChartMint)
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ReportPeriodFilterBar(report, onPeriodChange, onDateRangeChange)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportStatCard(
                    title = "Kasbon Aktif",
                    amount = report.totalKasbonActive,
                    subtitle = "${report.activeKasbonCount} belum lunas",
                    icon = Icons.Rounded.PendingActions,
                    background = StatusBelumBg,
                    accentColor = StatusBelumInk,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                ReportStatCard(
                    title = "Kasbon Lunas",
                    amount = report.totalKasbonPaid,
                    subtitle = "${report.paidKasbonCount} selesai",
                    icon = Icons.Rounded.CheckCircle,
                    background = StatusLunasBg,
                    accentColor = StatusLunasInk,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            CleanCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Status Kasbon Crew",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = report.periodLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = StatusBelumBg) {
                            Text(
                                text = "${report.activeKasbonCount + report.paidKasbonCount} catatan",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusBelumInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DonutRingChart(
                        segments = donutSegments,
                        centerValue = FormatUtils.formatRupiahCompact(totalKasbon),
                        centerLabel = "Total Kasbon\nCrew",
                        size = 196.dp,
                        strokeWidth = 26.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(50), color = StatusBelumBg) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(ChartCoral))
                                Text(
                                    text = "Belum Lunas: ${FormatUtils.formatRupiahCompact(report.totalKasbonActive)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusBelumInk
                                )
                            }
                        }
                        Surface(shape = RoundedCornerShape(50), color = StatusLunasBg) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(ChartMint))
                                Text(
                                    text = "Lunas: ${FormatUtils.formatRupiahCompact(report.totalKasbonPaid)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusLunasInk
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SummaryTableCard(
                title = "Rekap Sisa Kasbon Aktif per Crew",
                emptyText = "Tidak ada kasbon aktif (semua lunas / kosong).",
                items = report.crewSummaries,
                role = PersonRole.CREW,
                barColor = ChartCoral,
                countSuffix = "belum lunas"
            )
        }

        item {
            ExportActionsCard(
                title = "Ekspor Laporan Kasbon Crew",
                subtitle = "Hanya memuat data kasbon crew (XSET STUDIO)",
                onDownloadCsv = onDownloadCsv,
                onSavePdf = onSavePdf,
                onPrintPdf = onPrintPdf,
                onSharePdf = onSharePdf,
                onShareCsv = onShareCsv
            )
        }
    }
}

@Composable
private fun ExportActionsCard(
    title: String,
    subtitle: String,
    onDownloadCsv: () -> Unit,
    onSavePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareCsv: () -> Unit
) {
    CleanCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDownloadCsv,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Unduh Excel", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onSavePdf,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusBelumInk),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan PDF", style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrintPdf,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("print_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onSharePdf,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_pdf_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kirim PDF", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedButton(
                onClick = onShareCsv,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_csv_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Bagikan Excel / CSV (WhatsApp, Drive, Email)", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ReportStatCard(
    title: String,
    amount: Long,
    subtitle: String,
    icon: ImageVector,
    background: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = background,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(if (compact) 14.dp else 16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(if (compact) 18.dp else 22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = FormatUtils.formatRupiah(amount),
                style = if (compact) {
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                },
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun SummaryTableCard(
    title: String,
    emptyText: String,
    items: List<PersonSummary>,
    role: PersonRole,
    barColor: Color,
    countSuffix: String
) {
    val maxAmount = remember(items) { items.maxOfOrNull { it.amount }?.coerceAtLeast(1L) ?: 1L }

    CleanCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)

            if (items.isEmpty()) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                items.forEachIndexed { idx, summary ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PersonAvatar(name = summary.name, role = role, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = summary.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${summary.count} $countSuffix",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = FormatUtils.formatRupiah(summary.amount),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (role == PersonRole.CREW) StatusBelumInk else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (summary.amount.toFloat() / maxAmount.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                    if (idx < items.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}
