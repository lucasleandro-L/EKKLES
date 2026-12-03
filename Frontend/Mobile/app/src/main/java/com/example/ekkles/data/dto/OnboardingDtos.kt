package com.example.ekkles.data.dto

data class CadastroRequest(
    val nome: String,
    val email: String,
    val telefone: String,
    val senha: String
)

data class CriarIgrejaRequest(
    val nome: String,
    val cidadeEstado: String,
    val adminTelefone: String
)

data class EntrarIgrejaRequest(
    val codigoConvite: String
)

data class IgrejaResponse(
    val id: Long,
    val nome: String,
    val cidadeEstado: String? = null,
    val codigoConvite: String,
    val adminTelefone: String? = null
)