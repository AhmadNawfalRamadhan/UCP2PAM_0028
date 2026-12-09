package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Katalog
import com.example.ternakku.repositori.RepositoryKatalog
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data object Loading : StatusUiDetail
    data class Success(val katalog: Katalog) : StatusUiDetail
    data class Error(val pesan: String) : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryKatalog
) : ViewModel() {

    private val id: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUi: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set
    var errorHapus by mutableStateOf<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            statusUi = try {
                StatusUiDetail.Success(repository.getKatalogById(id))
            } catch (e: Exception) {
                StatusUiDetail.Error(e.message ?: "Gagal memuat data")
            }
        }
    }

    suspend fun hapus(): Boolean = try {
        repository.hapusKatalog(id)
        true
    } catch (e: Exception) {
        errorHapus = e.message
        false
    }
}