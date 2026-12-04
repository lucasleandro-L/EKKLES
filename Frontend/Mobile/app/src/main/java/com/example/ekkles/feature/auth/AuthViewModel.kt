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

class AuthViewModel(
    private val apiService: EkklesApiService,
    private val sessionManager: SessionManager
) : ViewModel() {

    var carregando by mutableStateOf(false)
        private set

    var mensagemErro by mutableStateOf<String?>(null)
        private set

    fun limparErro() {
        mensagemErro = null
    }

    fun login(
        email: String,
        senha: String,
        onAuthSuccess: (LoginResponse) -> Unit
    ) {
        if (email.isBlank() || senha.isBlank()) {
            mensagemErro = "Preencha e-mail e senha."
            return
        }

        carregando = true
        mensagemErro = null

        viewModelScope.launch {
            try {
                val response = apiService.login(
                    LoginRequest(email = email.trim(), senha = senha)
                )
                if (response.isSuccessful && response.body() != null) {
                    val dados = response.body()!!
                    sessionManager.salvarSessao(dados)
                    onAuthSuccess(dados)
                } else {
                    mensagemErro = "E-mail ou senha inválidos (${response.code()})."
                }
            } catch (e: Exception) {
                mensagemErro = "Sem conexão com o servidor. Aguarde alguns segundos e tente novamente."
            } finally {
                carregando = false
            }
        }
    }

    fun cadastrar(
        nome: String,
        email: String,
        telefone: String,
        senha: String,
        onAuthSuccess: (LoginResponse) -> Unit
    ) {
        if (nome.isBlank() || email.isBlank() || senha.length < 6) {
            mensagemErro = "Preencha nome, e-mail válido e senha (mín. 6 caracteres)."
            return
        }

        carregando = true
        mensagemErro = null

        viewModelScope.launch {
            try {
                val response = apiService.cadastrar(
                    RegisterRequest(
                        nome = nome.trim(),
                        email = email.trim(),
                        telefone = telefone.trim().ifBlank { null },
                        senha = senha
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    val dados = response.body()!!
                    sessionManager.salvarSessao(dados)
                    onAuthSuccess(dados)
                } else if (response.code() == 409) {
                    mensagemErro = "Este e-mail ou telefone já está cadastrado."
                } else {
                    mensagemErro = "Erro ao cadastrar (${response.code()}). Verifique os dados."
                }
            } catch (e: Exception) {
                mensagemErro = "Sem conexão com o servidor. Aguarde alguns segundos e tente novamente."
            } finally {
                carregando = false
            }
        }
    }
}