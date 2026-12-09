package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiKatalog
import com.example.ternakku.modeldata.Katalog
import com.example.ternakku.modeldata.LoginRequest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

class UnauthorizedException(message: String) : Exception(message)

@Serializable
private data class ErrorItem(val msg: String? = null)

@Serializable
private data class ErrorBody(
    val message: String? = null,
    val errors: List<ErrorItem>? = null
)

interface RepositoryKatalog {
    suspend fun login(email: String, password: String): String
    suspend fun getKatalog(): List<Katalog>
    suspend fun getKatalogById(id: Int): Katalog
    suspend fun tambahKatalog(katalog: Katalog)
    suspend fun updateKatalog(id: Int, katalog: Katalog)
    suspend fun hapusKatalog(id: Int)
}

class JaringanRepositoryKatalog(
    private val api: ServiceApiKatalog
) : RepositoryKatalog {

    private val json = Json { ignoreUnknownKeys = true }

    private suspend fun <T> aman(block: suspend () -> T): T = try {
        block()
    } catch (e: HttpException) {
        val pesan = try {
            val body = json.decodeFromString<ErrorBody>(
                e.response()?.errorBody()?.string().orEmpty()
            )
            body.message ?: body.errors?.firstNotNullOfOrNull { it.msg }
        } catch (_: Exception) {
            null
        } ?: "Terjadi kesalahan (${e.code()})"
        // backend: 401 = token tidak ada / login gagal, 403 = token tidak valid / kedaluwarsa
        if (e.code() == 401 || e.code() == 403) throw UnauthorizedException(pesan)
        else throw Exception(pesan)
    } catch (e: IOException) {
        throw Exception("Tidak dapat terhubung ke server")
    }

    override suspend fun login(email: String, password: String): String = aman {
        api.login(LoginRequest(email, password)).token
            ?: throw Exception("Token tidak diterima")
    }

    override suspend fun getKatalog(): List<Katalog> = aman {
        api.getKatalog().data.orEmpty()
    }

    override suspend fun getKatalogById(id: Int): Katalog = aman {
        api.getKatalogById(id).data ?: throw Exception("Data tidak ditemukan")
    }

    override suspend fun tambahKatalog(katalog: Katalog) {
        aman { api.tambahKatalog(katalog) }
    }

    override suspend fun updateKatalog(id: Int, katalog: Katalog) {
        aman { api.updateKatalog(id, katalog) }
    }

    override suspend fun hapusKatalog(id: Int) {
        aman { api.hapusKatalog(id) }
    }
}