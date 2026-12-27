package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AuthUser
import com.example.data.PersonEntity
import com.example.data.PersonRole
import com.example.ui.components.CleanCard
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.PersonAvatar
import com.example.ui.theme.ChartCoralBg
import com.example.ui.theme.ChartCoralInk
import com.example.ui.theme.ChartCyanBg
import com.example.ui.theme.ChartCyanInk
import com.example.ui.theme.ChartYellowBg
import com.example.ui.theme.ChartYellowInk
import com.example.ui.theme.MintSoft
import com.example.util.FormatUtils

@Composable
fun NamaScreen(
    persons: List<PersonEntity>,
    currentUser: AuthUser?,
    onLogout: () -> Unit,
    onSavePerson: (existingId: String?, name: String, role: PersonRole) -> Unit,
    onDeletePerson: (PersonEntity) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onResetData: (reloadSample: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var roleFilter by remember { mutableStateOf<PersonRole?>(null) }
    var showPersonDialog by remember { mutableStateOf(false) }
    var editingPerson by remember { mutableStateOf<PersonEntity?>(null) }
    var deletingPerson by remember { mutableStateOf<PersonEntity?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val driverCount = remember(persons) { persons.count { it.roleEnum == PersonRole.SUPIR } }
    val crewCount = remember(persons) { persons.count { it.roleEnum == PersonRole.CREW } }
    val visiblePersons = remember(persons, roleFilter) {
        if (roleFilter == null) persons else persons.filter { it.roleEnum == roleFilter }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Overview Counters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = ChartCyanBg,
                    border = BorderStroke(1.dp, ChartCyanInk.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = ChartCyanInk,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "$driverCount",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChartCyanInk
                            )
                            Text(
                                text = "Supir Aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChartCyanInk
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = ChartYellowBg,
                    border = BorderStroke(1.dp, ChartYellowInk.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = ChartYellowInk,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "$crewCount",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChartYellowInk
                            )
                            Text(
                                text = "Crew Aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChartYellowInk
                            )
                        }
                    }
                }
            }
        }

        // Section Header + Add button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Master Supir & Crew",
                    style = MaterialTheme.typography.titleMedium
                )
                Button(
                    onClick = {
                        editingPerson = null
                        showPersonDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_person_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tambah Nama", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Role Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = roleFilter == null,
                    onClick = { roleFilter = null },
                    label = { Text("Semua (${persons.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = roleFilter == PersonRole.SUPIR,
                    onClick = { roleFilter = PersonRole.SUPIR },
                    label = { Text("Supir ($driverCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChartCyanBg,
                        selectedLabelColor = ChartCyanInk
                    )
                )
                FilterChip(
                    selected = roleFilter == PersonRole.CREW,
                    onClick = { roleFilter = PersonRole.CREW },
                    label = { Text("Crew ($crewCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChartYellowBg,
                        selectedLabelColor = ChartYellowInk
                    )
                )
            }
        }

        if (visiblePersons.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.Groups,
                    title = "Belum ada data nama",
                    subtitle = "Tambahkan nama Supir atau Crew agar bisa dipilih di menu Catatan."
                )
            }
        } else {
            items(visiblePersons, key = { it.id }) { person ->
                CleanCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PersonAvatar(name = person.name, role = person.roleEnum, size = 44.dp)

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = person.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            val isSupir = person.roleEnum == PersonRole.SUPIR
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSupir) ChartCyanBg else ChartYellowBg
                            ) {
                                Text(
                                    text = person.roleEnum.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSupir) ChartCyanInk else ChartYellowInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = {
                                    editingPerson = person
                                    showPersonDialog = true
                                },
                                modifier = Modifier.testTag("edit_person_${person.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_item),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { deletingPerson = person },
                                modifier = Modifier.testTag("delete_person_${person.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_hapus_item),
                                    tint = ChartCoralInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Kelola Data & Backup Section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            CleanCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MintSoft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Kelola Data & Backup",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tersimpan otomatis di perangkat (tanpa login)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Button(
                        onClick = {
                            val name = "SET_STUDIO_Backup_${FormatUtils.fileTimestamp()}.json"
                            exportJsonLauncher.launch(name)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("export_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backup,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Backup (.json)", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = {
                            importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("import_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import Backup (.json)", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ChartCoralInk.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ChartCoralInk,
                            containerColor = ChartCoralBg.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("reset_data_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Data", style = MaterialTheme.typography.labelLarge)
                    }

                    Text(
                        text = "Tip: Gunakan Export Backup (.json) untuk memindahkan seluruh catatan dan foto nota ke HP lain dengan aman.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Akun & Sesi Aktif Card
        if (currentUser != null) {
            item {
                CleanCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PersonAvatar(
                            name = currentUser.fullName,
                            role = PersonRole.SUPIR,
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@${currentUser.username} • Sesi Aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ChartCoralInk.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ChartCoralInk,
                                containerColor = ChartCoralBg.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("logout_button_nama")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Keluar akun",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Keluar", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Person Dialog
    if (showPersonDialog) {
        PersonFormDialog(
            editingPerson = editingPerson,
            onDismiss = { showPersonDialog = false },
            onSave = { name, role ->
                onSavePerson(editingPerson?.id, name, role)
                showPersonDialog = false
            }
        )
    }

    // Delete Person Dialog
    deletingPerson?.let { p ->
        AlertDialog(
            onDismissRequest = { deletingPerson = null },
            title = { Text("Hapus ${p.roleEnum.label}?") },
            text = {
                Text("\"${p.name}\" akan dihapus dari daftar pilihan. Riwayat catatan lama tetap aman di laporan.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePerson(p)
                        deletingPerson = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ChartCoralInk)
                ) {
                    Text(stringResource(R.string.action_hapus), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPerson = null }) {
                    Text(stringResource(R.string.action_batal))
                }
            }
        )
    }

    // Reset Data Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Data SET STUDIO") },
            text = {
                Text("Pilih tindakan reset yang diinginkan. Pastikan Anda sudah Export Backup (.json) jika masih membutuhkan data saat ini.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetData(false)
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ChartCoralInk)
                ) {
                    Text("Kosongkan Semua", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text(stringResource(R.string.action_batal))
                    }
                    TextButton(
                        onClick = {
                            onResetData(true)
                            showResetDialog = false
                        }
                    ) {
                        Text("Data Contoh", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }
}

@Composable
private fun PersonFormDialog(
    editingPerson: PersonEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, role: PersonRole) -> Unit
) {
    var name by remember(editingPerson) { mutableStateOf(editingPerson?.name ?: "") }
    var role by remember(editingPerson) { mutableStateOf(editingPerson?.roleEnum ?: PersonRole.SUPIR) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (editingPerson == null) "Tambah Nama Baru" else "Edit Data Nama")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) isError = false
                    },
                    label = { Text("Nama Lengkap / Panggilan") },
                    placeholder = { Text("Contoh: Pak Dedi") },
                    singleLine = true,
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Nama tidak boleh kosong") }
                    } else null,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_name_input")
                )

                Text(
                    text = "Pilih Peran",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PersonRole.entries.forEach { option ->
                        val selected = role == option
                        val isSupir = option == PersonRole.SUPIR
                        FilterChip(
                            selected = selected,
                            onClick = { role = option },
                            label = {
                                Text(
                                    option.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isSupir) ChartCyanBg else ChartYellowBg,
                                selectedLabelColor = if (isSupir) ChartCyanInk else ChartYellowInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                selectedBorderColor = if (isSupir) ChartCyanInk else ChartYellowInk,
                                borderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("person_role_${option.key.lowercase()}")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        isError = true
                    } else {
                        onSave(name.trim(), role)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("person_save_button")
            ) {
                Text(stringResource(R.string.action_simpan))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_batal))
            }
        }
    )
}
