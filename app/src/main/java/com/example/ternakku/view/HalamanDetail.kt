package com.example.ternakku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                ExtendedFloatingActionButton(
                    onClick = { navigateToEditItem(s.katalog.id) },
                    icon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                    text = { Text("Edit") }
                )
            }
        }
    ) { innerPadding ->
        when (val s = viewModel.statusUi) {
            is StatusUiDetail.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is StatusUiDetail.Error -> Box(Modifier.padding(innerPadding)) {
                PesanTengah(
                    emoji = "⚠️",
                    judul = "Gagal memuat data",
                    deskripsi = s.pesan
                ) {
                    FilledTonalButton(onClick = viewModel::load) { Text("Coba lagi") }
                }
            }

            is StatusUiDetail.Success -> IsiDetail(
                katalog = s.katalog,
                errorHapus = viewModel.errorHapus,
                onHapus = { konfirmasiHapus = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            iconContentColor = MaterialTheme.colorScheme.error,
            title = { Text("Hapus data hewan?") },
            text = { Text("Data yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        konfirmasiHapus = false
                        scope.launch { if (viewModel.hapus()) navigateBack() }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiHapus = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun IsiDetail(
    katalog: Katalog,
    errorHapus: String?,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = MaterialTheme.colorScheme

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- header ----------
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(warna.primary)
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AvatarHewan(
                jenis = katalog.jenis,
                ukuran = 96.dp,
                ukuranEmoji = 52.sp,
                latar = Color.White
            )
            Spacer(Modifier.height(14.dp))
            Text(
                katalog.nama,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = warna.onPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                katalog.jenis,
                style = MaterialTheme.typography.bodyLarge,
                color = warna.onPrimary.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(12.dp))
            StatusBadge(katalog.status)
        }

        // ---------- isi ----------
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = warna.surface),
                border = BorderStroke(1.dp, warna.outlineVariant)
            ) {
                BarisInfo(Icons.Filled.Info, "Jenis hewan", katalog.jenis)
                Pemisah()
                BarisInfo(Icons.Filled.ShoppingCart, "Harga", katalog.harga.rupiah())
                Pemisah()
                BarisInfo(Icons.Filled.DateRange, "Tanggal lahir", formatTanggal(katalog.tanggalLahir))
                Pemisah()
                BarisInfo(
                    Icons.Filled.CheckCircle,
                    "Status",
                    katalog.status.replaceFirstChar { it.uppercase() }
                )
            }

            if (errorHapus != null) KotakError(errorHapus)

            OutlinedButton(
                onClick = onHapus,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = warna.error),
                border = BorderStroke(1.dp, warna.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Hapus hewan", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(72.dp)) // ruang untuk tombol Edit
        }
    }
}

@Composable
private fun BarisInfo(ikon: ImageVector, label: String, nilai: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                nilai,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun Pemisah() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}