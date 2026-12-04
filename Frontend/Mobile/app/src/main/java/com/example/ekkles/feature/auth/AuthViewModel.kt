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
import com.example.ekkles.data.dto.RegisterRequest
import kotlinx.coroutines.launch

data class LoginUiState(
    val nome: String = "",
    val email: String = "",
    val telefone: String = "",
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

    fun onNomeChange(novoNome: String) {
        uiState = uiState.copy(nome = novoNome, erro = null)
    }

    fun onEmailChange(novoEmail: String) {
        uiState = uiState.copy(email = novoEmail, erro = null)
    }

    fun onTelefoneChange(novoTelefone: String) {
        uiState = uiState.copy(telefone = novoTelefone, erro = null)
    }

    fun onSenhaChange(novaSenha: String) {
        uiState = uiState.copy(senha = novaSenha, erro = null)
    }

    fun limparErro() {
        uiState = uiState.copy(erro = null)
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
                    erro = "Sem conexão com o servidor. Aguarde alguns segundos e tente novamente."
                )
            }
        }
    }

    fun fazerCadastro(onSucesso: (LoginResponse) -> Unit) {
        if (uiState.nome.isBlank() || uiState.email.isBlank() || uiState.senha.isBlank()) {
            uiState = uiState.copy(erro = "Preencha nome, e-mail e senha.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, erro = null)
            try {
                val response = api.cadastrar(
                    RegisterRequest(
                        nome = uiState.nome.trim(),
                        email = uiState.email.trim(),
                        telefone = uiState.telefone.trim().ifBlank { null },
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
                        erro = "Erro ao cadastrar (${response.code()}). Verifique os dados ou se o e-mail já existe."
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    erro = "Sem conexão com o servidor. Aguarde alguns segundos e tente novamente."
                )
            }
        }
    }
}