package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DetailKatalog
import com.example.ternakku.modeldata.UIStateKatalog
import com.example.ternakku.modeldata.isValid
import com.example.ternakku.modeldata.toKatalog
import com.example.ternakku.repositori.RepositoryKatalog

class EntryViewModel(private val repository: RepositoryKatalog) : ViewModel() {

    var uiStateKatalog by mutableStateOf(UIStateKatalog())
        private set
    var errorPesan by mutableStateOf<String?>(null)
        private set

    private fun validasi(d: DetailKatalog) = d.isValid()

    fun updateUiState(detail: DetailKatalog) {
        uiStateKatalog = UIStateKatalog(detail, validasi(detail))
    }

    suspend fun simpan(): Boolean = try {
        repository.tambahKatalog(uiStateKatalog.detailKatalog.toKatalog())
        true
    } catch (e: Exception) {
        errorPesan = e.message
        false
    }
}