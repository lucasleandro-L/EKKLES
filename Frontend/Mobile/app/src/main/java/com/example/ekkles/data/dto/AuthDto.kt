package com.example.ekkles.data.dto

data class LoginRequest(
    val email: String,
    val senha: String
)

data class LoginResponse(
    val token: String?,
    val usuarioId: Long?,
    val nome: String?,
    val email: String?,
    val telefone: String?,
    val perfil: String?,
    val igrejaId: Long?,
    val igrejaNome: String?,
    val codigoConvite: String?
)

data class RegisterRequest(
    val nome: String,
    val email: String,
    val telefone: String?,
    val senha: String
)