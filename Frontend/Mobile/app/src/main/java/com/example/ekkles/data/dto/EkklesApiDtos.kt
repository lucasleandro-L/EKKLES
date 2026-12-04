package com.example.ekkles.data.dto

data class DepartamentoResumoDto(
    val id: Long,
    val nome: String
)

data class MembroResumoDto(
    val id: Long,
    val nome: String,
    val telefone: String? = null,
    val email: String? = null
)

data class MembroResponseDto(
    val id: Long,
    val nome: String,
    val dataNascimento: String? = null,
    val telefone: String? = null,
    val email: String? = null,
    val status: String,
    val receberNotificacoes: Boolean,
    val departamento: DepartamentoResumoDto? = null
)

data class DepartamentoRequestDto(
    val nome: String,
    val descricao: String? = null,
    val liderId: Long? = null
)

data class DepartamentoResponseDto(
    val id: Long,
    val nome: String,
    val descricao: String? = null,
    val lider: MembroResumoDto? = null
)

data class AdicionarMembroDepartamentoRequestDto(
    val liderMembroId: Long,
    val membroId: Long,
    val funcaoId: Long? = null
)

data class EventoRequestDto(
    val titulo: String,
    val descricao: String? = null,
    val dataHora: String, // formato ISO: "2026-12-20T19:00:00"
    val local: String? = null,
    val departamentoId: Long? = null,
    val funcaoId: Long? = null
)

data class EventoResponseDto(
    val id: Long,
    val titulo: String,
    val descricao: String? = null,
    val dataHora: String? = null,
    val local: String? = null,
    val publicoAlvo: String? = null,
    val departamentoId: Long? = null,
    val funcaoId: Long? = null,
    val totalInscritos: Int = 0,
    val inscritoPeloUsuarioAtual: Boolean = false
)

data class InscritoResumoResponseDto(
    val membroId: Long,
    val nome: String,
    val departamento: String? = null,
    val funcao: String? = null,
    val dataConfirmacao: String? = null
)