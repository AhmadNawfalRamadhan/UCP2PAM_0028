package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiKatalog

fun CreationExtras.aplikasiKatalog(): AplikasiKatalog =
    this[APPLICATION_KEY] as AplikasiKatalog

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val c = aplikasiKatalog().container
            LoginViewModel(c.repositoryKatalog, c.tokenStore)
        }
        initializer {
            val c = aplikasiKatalog().container
            HomeViewModel(c.repositoryKatalog, c.tokenStore)
        }
        initializer {
            EntryViewModel(aplikasiKatalog().container.repositoryKatalog)
        }
        initializer {
            DetailViewModel(this.createSavedStateHandle(), aplikasiKatalog().container.repositoryKatalog)
        }
        initializer {
            EditViewModel(this.createSavedStateHandle(), aplikasiKatalog().container.repositoryKatalog)
        }
    }
}