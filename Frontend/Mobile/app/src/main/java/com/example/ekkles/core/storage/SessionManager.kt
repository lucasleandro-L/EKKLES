package com.example.ekkles.core.storage

import android.content.Context
import com.example.ekkles.data.dto.LoginResponse

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("ekkles_session", Context.MODE_PRIVATE)

    fun salvarSessao(dados: LoginResponse) {
        prefs.edit().apply {
            putString("token", dados.token)
            putLong("usuarioId", dados.usuarioId ?: -1L)
            putString("nome", dados.nome)
            putString("email", dados.email)
            putString("telefone", dados.telefone)
            putString("perfil", dados.perfil)
            putLong("igrejaId", dados.igrejaId ?: -1L)
            putString("igrejaNome", dados.igrejaNome)
            putString("codigoConvite", dados.codigoConvite)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString("token", null)

    fun getUsuarioId(): Long? = prefs.getLong("usuarioId", -1L).takeIf { it != -1L }

    fun getIgrejaId(): Long? = prefs.getLong("igrejaId", -1L).takeIf { it != -1L }

    fun getNomeUsuario(): String = prefs.getString("nome", "") ?: ""

    fun getIgrejaNome(): String? = prefs.getString("igrejaNome", null)

    fun limparSessao() {
        prefs.edit().clear().apply()
    }
}