package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExpenseCategory
import com.example.data.ExpenseEntity
import com.example.data.PersonEntity
import com.example.ui.components.DatePickerField
import com.example.ui.components.RupiahOutlinedField
import com.example.ui.components.categoryVisual
import com.example.ui.theme.ChartCoralInk
import com.example.util.FormatUtils
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormSheet(
    editingExpense: ExpenseEntity?,
    drivers: List<PersonEntity>,
    isCompressing: Boolean,
    onCompressUri: suspend (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        dateIso: String,
        driver: PersonEntity,
        category: ExpenseCategory,
        amount: Long,
        note: String,
        receiptBase64: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var dateIso by remember(editingExpense) {
        mutableStateOf(editingExpense?.date ?: FormatUtils.todayIso())
    }
    var selectedDriver by remember(editingExpense, drivers) {
        mutableStateOf(
            drivers.firstOrNull { it.id == editingExpense?.driverId }
                ?: drivers.firstOrNull { it.name.equals(editingExpense?.driverName, ignoreCase = true) }
                ?: drivers.firstOrNull()
        )
    }
    var driverDropdownExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember(editingExpense) {
        mutableStateOf(editingExpense?.categoryEnum ?: ExpenseCategory.BBM)
    }
    var amountDigits by remember(editingExpense) {
        mutableStateOf(editingExpense?.amount?.toString() ?: "")
    }
    var note by remember(editingExpense) {
        mutableStateOf(editingExpense?.note ?: "")
    }
    var receiptBase64 by remember(editingExpense) {
        mutableStateOf(editingExpense?.receiptBase64)
    }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    var showDriverError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }

    val receiptPreview = remember(receiptBase64) {
        ImageUtils.decodeBase64ToImageBitmap(receiptBase64)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val compressed = onCompressUri(uri)
                if (compressed != null) receiptBase64 = compressed
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val compressed = onCompressUri(uri)
                if (compressed != null) receiptBase64 = compressed
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (editingExpense == null) "Catat Pengeluaran Supir" else "Edit Pengeluaran",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Otomatis tersimpan & masuk ke laporan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog)
                    )
                }
            }

            // Tanggal
            DatePickerField(
                label = "Tanggal",
                isoDate = dateIso,
                onDateSelected = { dateIso = it },
                testTag = "expense_date_field"
            )

            // Nama Supir dropdown
            Column {
                ExposedDropdownMenuBox(
                    expanded = driverDropdownExpanded,
                    onExpandedChange = {
                        if (drivers.isNotEmpty()) driverDropdownExpanded = !driverDropdownExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = selectedDriver?.name ?: if (drivers.isEmpty()) "Belum ada data supir" else "Pilih Supir",
                        onValueChange = {},
                        readOnly = true,
                        isError = showDriverError,
                        label = { Text("Nama Supir") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = driverDropdownExpanded)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            errorBorderColor = ChartCoralInk
                        ),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("expense_driver_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = driverDropdownExpanded,
                        onDismissRequest = { driverDropdownExpanded = false }
                    ) {
                        drivers.forEach { driver ->
                            DropdownMenuItem(
                                text = { Text(driver.name, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    selectedDriver = driver
                                    showDriverError = false
                                    driverDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                if (showDriverError || drivers.isEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ChartCoralInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (drivers.isEmpty()) "Tambahkan nama Supir dulu di menu Nama." else "Pilih nama supir terlebih dahulu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChartCoralInk
                        )
                    }
                }
            }

            // Kategori Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        val visual = categoryVisual(cat)
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    cat.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) visual.ink else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = visual.background,
                                selectedLabelColor = visual.ink
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                selectedBorderColor = visual.accent,
                                selectedBorderWidth = 1.5.dp,
                                borderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("expense_cat_${cat.key.lowercase()}")
                        )
                    }
                }
            }

            // Nominal Rupiah
            RupiahOutlinedField(
                rawDigits = amountDigits,
                onDigitsChange = {
                    amountDigits = it
                    if (FormatUtils.parseAmount(it) > 0L) showAmountError = false
                },
                label = "Nominal",
                isError = showAmountError,
                errorText = "Masukkan nominal lebih dari Rp 0",
                testTag = "expense_amount_input"
            )

            // Catatan opsional
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (opsional)") },
                placeholder = { Text("Contoh: Isi BBM box ke lokasi syuting") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_note_input")
            )

            // Foto Nota opsional
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Foto Nota (opsional, otomatis dikompres)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val uri = ImageUtils.createTempCameraUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            }
                        },
                        enabled = !isCompressing,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("expense_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kamera")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isCompressing,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("expense_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Galeri")
                    }
                }

                if (isCompressing) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Mengompres foto nota...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (receiptPreview != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Image(
                            bitmap = receiptPreview,
                            contentDescription = "Preview foto nota",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            onClick = { receiptBase64 = null },
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .testTag("remove_receipt_photo")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_hapus_foto),
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Primary Save button
            Button(
                onClick = {
                    val driver = selectedDriver
                    val amount = FormatUtils.parseAmount(amountDigits)
                    showDriverError = driver == null
                    showAmountError = amount <= 0L
                    if (driver != null && amount > 0L) {
                        onSave(
                            editingExpense?.id,
                            dateIso,
                            driver,
                            selectedCategory,
                            amount,
                            note,
                            receiptBase64
                        )
                    }
                },
                enabled = !isCompressing,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("expense_save_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingExpense == null) "Simpan Pengeluaran" else "Simpan Perubahan",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
