package com.example.ternakku.view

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.Calendar

// ---------- helper data ----------

fun emojiJenis(jenis: String): String {
    val j = jenis.lowercase()
    return when {
        "sapi" in j -> "🐄"
        "kerbau" in j -> "🐃"
        "kambing" in j -> "🐐"
        "domba" in j || "biri" in j -> "🐑"
        "ayam" in j -> "🐔"
        "bebek" in j || "itik" in j -> "🦆"
        "kuda" in j -> "🐎"
        "babi" in j -> "🐖"
        "kelinci" in j -> "🐇"
        "ikan" in j || "lele" in j || "nila" in j -> "🐟"
        else -> "🐾"
    }
}

private val NAMA_BULAN =
    listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

// "2024-03-10" -> "10 Mar 2024"
fun formatTanggal(tanggal: String?): String {
    val bagian = tanggal?.take(10)?.split("-") ?: return "-"
    if (bagian.size != 3) return "-"
    val bulan = bagian[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return "-"
    val hari = bagian[2].toIntOrNull() ?: return "-"
    return "$hari ${NAMA_BULAN[bulan - 1]} ${bagian[0]}"
}

private fun formatterTanggal() =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }

fun tanggalKeMillis(tanggal: String): Long? = try {
    formatterTanggal().parse(tanggal.trim())?.time
} catch (_: Exception) {
    null
}

// "hari ini" menurut zona waktu HP, dinyatakan sebagai tengah malam UTC
// (format yang dipakai DatePicker Material3)
fun hariIniMillisUtc(): Long {
    val lokal = Calendar.getInstance()
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(lokal.get(Calendar.YEAR), lokal.get(Calendar.MONTH), lokal.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

fun tahunIni(): Int = Calendar.getInstance().get(Calendar.YEAR)

fun millisKeTanggal(millis: Long): String = formatterTanggal().format(Date(millis))

// ---------- komponen UI ----------

@Composable
fun AvatarHewan(
    jenis: String,
    modifier: Modifier = Modifier,
    ukuran: Dp = 52.dp,
    ukuranEmoji: TextUnit = 26.sp,
    latar: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(latar),
        contentAlignment = Alignment.Center
    ) {
        Text(emojiJenis(jenis), fontSize = ukuranEmoji)
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val tersedia = status.equals("tersedia", ignoreCase = true)
    val container =
        if (tersedia) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.secondaryContainer
    val isi =
        if (tersedia) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSecondaryContainer

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = isi
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(isi)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                status.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun KotakError(pesan: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(pesan, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun PesanTengah(
    emoji: String,
    judul: String,
    deskripsi: String,
    modifier: Modifier = Modifier,
    aksi: (@Composable () -> Unit)? = null
) {
    Column(
        modifier
            .fillMaxSize()
            .padding(32.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            deskripsi,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (aksi != null) {
            Spacer(Modifier.height(16.dp))
            aksi()
        }
    }
}