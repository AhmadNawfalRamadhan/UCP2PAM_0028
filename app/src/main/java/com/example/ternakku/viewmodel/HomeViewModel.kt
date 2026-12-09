package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Katalog
import com.example.ternakku.repositori.RepositoryKatalog
import com.example.ternakku.repositori.TokenStore
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.launch

sealed interface StatusUiHome {
    data object Loading : StatusUiHome
    data class Success(val katalog: List<Katalog>) : StatusUiHome
    data class Error(val pesan: String) : StatusUiHome
}

class HomeViewModel(
    private val repository: RepositoryKatalog,
    private val tokenStore: TokenStore
) : ViewModel() {

    var statusUi: StatusUiHome by mutableStateOf(StatusUiHome.Loading)
        private set
    var query by mutableStateOf("")
        private set
    var sessionExpired by mutableStateOf(false)
        private set

    private var semuaData: List<Katalog> = emptyList()

    // SEARCH: backend tidak punya endpoint search, jadi data difilter di sisi app
    private fun terapkanFilter() {
        val q = query.trim()
        val hasil = if (q.isEmpty()) semuaData else semuaData.filter {
            it.nama.contains(q, ignoreCase = true) ||
                    it.jenis.contains(q, ignoreCase = true) ||
                    it.status.contains(q, ignoreCase = true)
        }
        statusUi = StatusUiHome.Success(hasil)
    }

    fun onQueryChange(value: String) {
        query = value
        if (statusUi is StatusUiHome.Success) terapkanFilter()
    }

    fun loadKatalog() {
        viewModelScope.launch {
            if (statusUi !is StatusUiHome.Success) statusUi = StatusUiHome.Loading
            try {
                semuaData = repository.getKatalog()
                terapkanFilter()
            } catch (e: UnauthorizedException) {
                tokenStore.clear()
                sessionExpired = true
                statusUi = StatusUiHome.Error(e.message ?: "Sesi berakhir")
            } catch (e: Exception) {
                statusUi = StatusUiHome.Error(e.message ?: "Gagal memuat data")
            }
        }
    }

    fun logout() = tokenStore.clear()
}