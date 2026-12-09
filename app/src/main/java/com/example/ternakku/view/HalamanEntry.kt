package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.modeldata.DetailKatalog
import com.example.ternakku.modeldata.UIStateKatalog
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .fillMaxWidth()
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FormInputKatalog(uiState.detailKatalog, onChange)
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        Button(
            onClick = onSimpan,
            enabled = uiState.isEntryValid,
            modifier = Modifier.fillMaxWidth()
        ) { Text(labelTombol) }
    }
}

@Composable
fun FormInputKatalog(
    detail: DetailKatalog,
    onValueChange: (DetailKatalog) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = detail.nama,
            onValueChange = { onValueChange(detail.copy(nama = it)) },
            label = { Text("Nama hewan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detail.jenis,
            onValueChange = { onValueChange(detail.copy(jenis = it)) },
            label = { Text("Jenis (sapi, kambing, ayam...)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detail.tanggalLahir,
            onValueChange = { onValueChange(detail.copy(tanggalLahir = it)) },
            label = { Text("Tanggal lahir (YYYY-MM-DD, opsional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detail.harga,
            onValueChange = { onValueChange(detail.copy(harga = it)) },
            label = { Text("Harga (Rp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Status", style = MaterialTheme.typography.labelMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            listOf("tersedia", "terjual").forEach { opsi ->
                RadioButton(
                    selected = detail.status == opsi,
                    onClick = { onValueChange(detail.copy(status = opsi)) }
                )
                Text(
                    opsi.replaceFirstChar { it.uppercase() },
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }
    }
}