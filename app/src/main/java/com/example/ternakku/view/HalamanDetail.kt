package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.modeldata.Katalog
import com.example.ternakku.modeldata.rupiah
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scope = rememberCoroutineScope()
    var konfirmasiHapus by remember { mutableStateOf(false) }

    // reload saat kembali dari halaman edit
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = DestinasiDetail.judul,
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            (viewModel.statusUi as? StatusUiDetail.Success)?.let { s ->
                FloatingActionButton(onClick = { navigateToEditItem(s.katalog.id) }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit")
                }
            }
        }
    ) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val s = viewModel.statusUi) {
                is StatusUiDetail.Loading -> CircularProgressIndicator()
                is StatusUiDetail.Error -> Text(s.pesan, color = MaterialTheme.colorScheme.error)
                is StatusUiDetail.Success -> {
                    DetailKatalogCard(s.katalog)
                    viewModel.errorHapus?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedButton(
                        onClick = { konfirmasiHapus = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Hapus") }
                }
            }
        }
    }

    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            title = { Text("Hapus data?") },
            text = { Text("Data yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiHapus = false
                    scope.launch { if (viewModel.hapus()) navigateBack() }
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiHapus = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DetailKatalogCard(k: Katalog) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BarisDetail("Nama", k.nama)
            BarisDetail("Jenis", k.jenis)
            BarisDetail("Tanggal lahir", k.tanggalLahir?.take(10) ?: "-")
            BarisDetail("Harga", k.harga.rupiah())
            BarisDetail("Status", k.status.replaceFirstChar { it.uppercase() })
        }
    }
}

@Composable
private fun BarisDetail(label: String, nilai: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(nilai, style = MaterialTheme.typography.bodyLarge)
    }
}