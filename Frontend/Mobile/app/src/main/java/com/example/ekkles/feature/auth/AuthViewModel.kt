package com.example.ekkles.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ekkles.core.network.EkklesApiService
import com.example.ekkles.core.storage.SessionManager
import com.example.ekkles.data.dto.LoginRequest
import com.example.ekkles.data.dto.LoginResponse
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val senha: String = "",
    val isLoading: Boolean = false,
    val erro: String? = null
)

class AuthViewModel(
    private val api: EkklesApiService,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(novoEmail: String) {
        uiState = uiState.copy(email = novoEmail, erro = null)
    }

    fun onSenhaChange(novaSenha: String) {
        uiState = uiState.copy(senha = novaSenha, erro = null)
    }

    fun fazerLogin(onSucesso: (LoginResponse) -> Unit) {
        if (uiState.email.isBlank() || uiState.senha.isBlank()) {
            uiState = uiState.copy(erro = "Preencha e-mail e senha.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, erro = null)
            try {
                val response = api.login(
                    LoginRequest(
                        email = uiState.email.trim(),
                        senha = uiState.senha
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    val dados = response.body()!!
                    sessionManager.salvarSessao(dados)
                    uiState = uiState.copy(isLoading = false)
                    onSucesso(dados)
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        erro = "E-mail ou senha inválidos (${response.code()})."
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    erro = "Não foi possível conectar ao servidor. Verifique se a API está rodando."
                )
            }
        }
    }
}