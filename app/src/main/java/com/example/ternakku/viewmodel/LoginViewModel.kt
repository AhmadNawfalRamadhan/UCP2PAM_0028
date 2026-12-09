package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryKatalog
import com.example.ternakku.repositori.TokenStore
import kotlinx.coroutines.launch

sealed interface StatusLogin {
    data object Idle : StatusLogin
    data object Loading : StatusLogin
    data object Sukses : StatusLogin
    data class Error(val pesan: String) : StatusLogin
}

class LoginViewModel(
    private val repository: RepositoryKatalog,
    private val tokenStore: TokenStore
) : ViewModel() {

    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var status: StatusLogin by mutableStateOf(StatusLogin.Idle)
        private set

    fun onEmailChange(value: String) { email = value }
    fun onPasswordChange(value: String) { password = value }

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            status = StatusLogin.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            status = StatusLogin.Loading
            status = try {
                tokenStore.token = repository.login(email.trim(), password)
                StatusLogin.Sukses
            } catch (e: Exception) {
                StatusLogin.Error(e.message ?: "Login gagal")
            }
        }
    }
}