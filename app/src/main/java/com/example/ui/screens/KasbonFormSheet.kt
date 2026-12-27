package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KasbonEntity
import com.example.data.KasbonStatus
import com.example.data.PersonEntity
import com.example.ui.components.DatePickerField
import com.example.ui.components.RupiahOutlinedField
import com.example.ui.theme.ChartCoralInk
import com.example.ui.theme.StatusBelumBg
import com.example.ui.theme.StatusBelumInk
import com.example.ui.theme.StatusLunasBg
import com.example.ui.theme.StatusLunasInk
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasbonFormSheet(
    editingKasbon: KasbonEntity?,
    crews: List<PersonEntity>,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        dateIso: String,
        crew: PersonEntity,
        amount: Long,
        status: KasbonStatus,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var dateIso by remember(editingKasbon) {
        mutableStateOf(editingKasbon?.date ?: FormatUtils.todayIso())
    }
    var selectedCrew by remember(editingKasbon, crews) {
        mutableStateOf(
            crews.firstOrNull { it.id == editingKasbon?.crewId }
                ?: crews.firstOrNull { it.name.equals(editingKasbon?.crewName, ignoreCase = true) }
                ?: crews.firstOrNull()
        )
    }
    var crewDropdownExpanded by remember { mutableStateOf(false) }
    var amountDigits by remember(editingKasbon) {
        mutableStateOf(editingKasbon?.amount?.toString() ?: "")
    }
    var status by remember(editingKasbon) {
        mutableStateOf(editingKasbon?.statusEnum ?: KasbonStatus.BELUM_LUNAS)
    }
    var note by remember(editingKasbon) {
        mutableStateOf(editingKasbon?.note ?: "")
    }
    var showCrewError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }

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
                        text = if (editingKasbon == null) "Catat Kasbon Crew" else "Edit Kasbon Crew",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Status bisa diubah 1 klik dari daftar",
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

            DatePickerField(
                label = "Tanggal",
                isoDate = dateIso,
                onDateSelected = { dateIso = it },
                testTag = "kasbon_date_field"
            )

            // Nama Crew dropdown
            Column {
                ExposedDropdownMenuBox(
                    expanded = crewDropdownExpanded,
                    onExpandedChange = {
                        if (crews.isNotEmpty()) crewDropdownExpanded = !crewDropdownExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = selectedCrew?.name ?: if (crews.isEmpty()) "Belum ada data crew" else "Pilih Crew",
                        onValueChange = {},
                        readOnly = true,
                        isError = showCrewError,
                        label = { Text("Nama Crew") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = crewDropdownExpanded)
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
                            .testTag("kasbon_crew_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = crewDropdownExpanded,
                        onDismissRequest = { crewDropdownExpanded = false }
                    ) {
                        crews.forEach { crew ->
                            DropdownMenuItem(
                                text = { Text(crew.name, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    selectedCrew = crew
                                    showCrewError = false
                                    crewDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                if (showCrewError || crews.isEmpty()) {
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
                            text = if (crews.isEmpty()) "Tambahkan nama Crew dulu di menu Nama." else "Pilih nama crew terlebih dahulu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChartCoralInk
                        )
                    }
                }
            }

            RupiahOutlinedField(
                rawDigits = amountDigits,
                onDigitsChange = {
                    amountDigits = it
                    if (FormatUtils.parseAmount(it) > 0L) showAmountError = false
                },
                label = "Nominal Kasbon",
                isError = showAmountError,
                errorText = "Masukkan nominal lebih dari Rp 0",
                testTag = "kasbon_amount_input"
            )

            // Status selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Status Kasbon",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KasbonStatus.entries.forEach { option ->
                        val isSelected = status == option
                        val isPaid = option == KasbonStatus.LUNAS
                        FilterChip(
                            selected = isSelected,
                            onClick = { status = option },
                            label = {
                                Text(
                                    option.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.PendingActions,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) {
                                        if (isPaid) StatusLunasInk else StatusBelumInk
                                    } else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isPaid) StatusLunasBg else StatusBelumBg,
                                selectedLabelColor = if (isPaid) StatusLunasInk else StatusBelumInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                selectedBorderColor = if (isPaid) StatusLunasInk else StatusBelumInk,
                                borderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kasbon_status_${option.key.lowercase()}")
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (opsional)") },
                placeholder = { Text("Contoh: Pinjaman mingguan potong honor") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kasbon_note_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val crew = selectedCrew
                    val amount = FormatUtils.parseAmount(amountDigits)
                    showCrewError = crew == null
                    showAmountError = amount <= 0L
                    if (crew != null && amount > 0L) {
                        onSave(
                            editingKasbon?.id,
                            dateIso,
                            crew,
                            amount,
                            status,
                            note
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("kasbon_save_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingKasbon == null) "Simpan Kasbon" else "Simpan Perubahan",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
