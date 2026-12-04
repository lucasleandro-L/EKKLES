package com.example.ekkles.data.dto

data class CadastroRequest(
    val nome: String,
    val email: String,
    val telefone: String,
    val senha: String
)

data class CriarIgrejaRequest(
    val nomeIgreja: String,
    val cidadeEstado: String,
    val nomeAdmin: String,
    val telefoneAdmin: String,
    val emailAdmin: String? = null,
    val senhaAdmin: String? = null
)

data class EntrarIgrejaRequest(
    val codigoConvite: String,
    val usuarioId: Long? = null
)

data class IgrejaResponse(
    val id: Long,
    val nome: String? = null,
    val nomeIgreja: String? = null,
    val cidadeEstado: String? = null,
    val codigoConvite: String,
    val adminTelefone: String? = null,
    val adminUsuarioId: Long? = null
) {
    fun nomeExibicao(): String = nome ?: nomeIgreja ?: "Igreja"
}