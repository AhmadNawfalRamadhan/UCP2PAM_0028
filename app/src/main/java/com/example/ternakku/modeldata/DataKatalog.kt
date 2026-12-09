package com.example.ternakku.modeldata


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class LoginResponse(
    val message: String? = null,
    val token: String? = null
)

@Serializable
data class Katalog(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class DetailKatalog(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

data class UIStateKatalog(
    val detailKatalog: DetailKatalog = DetailKatalog(),
    val isEntryValid: Boolean = false
)

private val FORMAT_TANGGAL = Regex("""\d{4}-\d{2}-\d{2}""")

// true kalau tanggalnya nyata (bukan 2024-13-45) dan bukan di masa depan
fun tanggalSah(tanggal: String): Boolean {
    val t = tanggal.trim()
    if (!FORMAT_TANGGAL.matches(t)) return false
    val format = SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }
    val dibaca = try {
        format.parse(t)
    } catch (_: Exception) {
        null
    } ?: return false
    return !dibaca.after(Date())
}

fun DetailKatalog.isValid(): Boolean =
    nama.isNotBlank() &&
            jenis.isNotBlank() &&
            (harga.toIntOrNull() ?: 0) > 0 &&
            (tanggalLahir.isBlank() || tanggalSah(tanggalLahir))
fun DetailKatalog.toKatalog() = Katalog(
    id = id,
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifEmpty { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun Katalog.toDetailKatalog() = DetailKatalog(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir?.take(10) ?: "",
    harga = harga.toString(),
    status = status
)

fun Katalog.toUiState(isEntryValid: Boolean = false) =
    UIStateKatalog(toDetailKatalog(), isEntryValid)

fun Int.rupiah(): String = String.format(Locale("id", "ID"), "Rp %,d", this)