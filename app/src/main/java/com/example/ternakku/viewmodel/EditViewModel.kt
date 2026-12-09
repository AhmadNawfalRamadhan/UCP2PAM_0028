package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailKatalog
import com.example.ternakku.modeldata.UIStateKatalog
import com.example.ternakku.modeldata.isValid
import com.example.ternakku.modeldata.toKatalog
import com.example.ternakku.modeldata.toUiState
import com.example.ternakku.repositori.RepositoryKatalog
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryKatalog
) : ViewModel() {

    private val id: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateKatalog by mutableStateOf(UIStateKatalog())
        private set
    var errorPesan by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            try {
                uiStateKatalog = repository.getKatalogById(id).toUiState(isEntryValid = true)
            } catch (e: Exception) {
                errorPesan = e.message
            }
        }
    }

    private fun validasi(d: DetailKatalog) = d.isValid()

    fun updateUiState(detail: DetailKatalog) {
        uiStateKatalog = UIStateKatalog(detail, validasi(detail))
    }

    suspend fun update(): Boolean = try {
        repository.updateKatalog(id, uiStateKatalog.detailKatalog.toKatalog())
        true
    } catch (e: Exception) {
        errorPesan = e.message
        false
    }
}