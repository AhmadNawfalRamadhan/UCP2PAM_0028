package com.example.ternakku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.modeldata.DetailKatalog
import com.example.ternakku.modeldata.UIStateKatalog
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch
import androidx.compose.material3.SelectableDates
import com.example.ternakku.modeldata.tanggalSah

private val POLA_TANGGAL = Regex("""\d{4}-\d{2}-\d{2}""")

@OptIn(ExperimentalMaterial3Api::class)
private object HanyaHariIniDanSebelumnya : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis <= hariIniMillisUtc()

    override fun isSelectableYear(year: Int): Boolean = year <= tahunIni()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scope = rememberCoroutineScope()
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = DestinasiEntry.judul,
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryBody(
            uiState = viewModel.uiStateKatalog,
            error = viewModel.errorPesan,
            labelTombol = "Simpan",
            onChange = viewModel::updateUiState,
            onSimpan = { scope.launch { if (viewModel.simpan()) navigateBack() } },
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
        )
    }
}

@Composable
fun EntryBody(
    uiState: UIStateKatalog,
    error: String?,
    labelTombol: String,
    onChange: (DetailKatalog) -> Unit,
    onSimpan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FormInputKatalog(uiState.detailKatalog, onChange)

        if (error != null) KotakError(error)

        Button(
            onClick = onSimpan,
            enabled = uiState.isEntryValid,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(labelTombol, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputKatalog(
    detail: DetailKatalog,
    onValueChange: (DetailKatalog) -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilKalender by remember { mutableStateOf(false) }
    val bentuk = RoundedCornerShape(14.dp)
    val warna = MaterialTheme.colorScheme

    val formatSalah =
        detail.tanggalLahir.isNotBlank() && !POLA_TANGGAL.matches(detail.tanggalLahir.trim())
    val tanggalTidakSah =
        !formatSalah && detail.tanggalLahir.isNotBlank() && !tanggalSah(detail.tanggalLahir)
    val hargaSalah =
        detail.harga.isNotEmpty() && (detail.harga.toIntOrNull() ?: 0) <= 0

    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {

        Text(
            "Informasi hewan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = warna.primary
        )

        OutlinedTextField(
            value = detail.nama,
            onValueChange = { onValueChange(detail.copy(nama = it)) },
            label = { Text("Nama hewan") },
            placeholder = { Text("Contoh: Sapi Limousin") },
            singleLine = true,
            shape = bentuk,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.jenis,
            onValueChange = { onValueChange(detail.copy(jenis = it)) },
            label = { Text("Jenis") },
            placeholder = { Text("Sapi, kambing, ayam, ...") },
            leadingIcon = { Text(emojiJenis(detail.jenis)) },
            singleLine = true,
            shape = bentuk,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.tanggalLahir,
            onValueChange = { onValueChange(detail.copy(tanggalLahir = it)) },
            label = { Text("Tanggal lahir") },
            placeholder = { Text("YYYY-MM-DD") },
            trailingIcon = {
                Row {
                    if (detail.tanggalLahir.isNotEmpty()) {
                        IconButton(onClick = { onValueChange(detail.copy(tanggalLahir = "")) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Kosongkan tanggal")
                        }
                    }
                    IconButton(onClick = { tampilKalender = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = "Pilih tanggal")
                    }
                }
            },
            isError = formatSalah || tanggalTidakSah,
            supportingText = {
                Text(
                    when {
                        formatSalah -> "Format harus YYYY-MM-DD"
                        tanggalTidakSah -> "Tanggal tidak valid atau di masa depan"
                        else -> "Opsional, maksimal hari ini"
                    }
                )
            },
            singleLine = true,
            shape = bentuk,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Harga dan status",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = warna.primary
        )

        OutlinedTextField(
            value = detail.harga,
            onValueChange = { input ->
                onValueChange(detail.copy(harga = input.filter { it.isDigit() }.take(9)))
            },
            label = { Text("Harga") },
            prefix = { Text("Rp ") },
            isError = hargaSalah,
            supportingText = { if (hargaSalah) Text("Harga harus lebih dari 0") },
            singleLine = true,
            shape = bentuk,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("tersedia" to "Tersedia", "terjual" to "Terjual").forEach { (nilai, label) ->
                val dipilih = detail.status == nilai
                Row(
                    Modifier
                        .weight(1f)
                        .clip(bentuk)
                        .background(if (dipilih) warna.primaryContainer else Color.Transparent)
                        .border(
                            width = if (dipilih) 2.dp else 1.dp,
                            color = if (dipilih) warna.primary else warna.outline,
                            shape = bentuk
                        )
                        .clickable { onValueChange(detail.copy(status = nilai)) }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dipilih) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = warna.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        label,
                        fontWeight = if (dipilih) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (dipilih) warna.onPrimaryContainer else warna.onSurface
                    )
                }
            }
        }
    }

    if (tampilKalender) {
        val awal = tanggalKeMillis("1900-01-01") ?: 0L
        val state = rememberDatePickerState(
            initialSelectedDateMillis = tanggalKeMillis(detail.tanggalLahir)
                ?.takeIf { it in awal..hariIniMillisUtc() },
            yearRange = 1900..tahunIni(),
            selectableDates = HanyaHariIniDanSebelumnya
        )
        DatePickerDialog(
            onDismissRequest = { tampilKalender = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        onValueChange(detail.copy(tanggalLahir = millisKeTanggal(it)))
                    }
                    tampilKalender = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilKalender = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}