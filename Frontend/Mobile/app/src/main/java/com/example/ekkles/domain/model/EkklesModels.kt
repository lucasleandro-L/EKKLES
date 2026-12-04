package com.example.ekkles.domain.model

import androidx.compose.ui.graphics.Color

enum class UserRole(val label: String) {
    ADMIN("Administrador"),
    LIDER("Líder de Ministério"),
    MEMBRO("Membro")
}

enum class EscopoEvento {
    IGREJA_TODA,
    DEPARTAMENTO,
    FUNCAO
}

data class MembroIgreja(
    val id: String,
    val nome: String,
    val email: String,
    val isAdmin: Boolean = false
)

data class VinculoDepartamento(
    val membroId: String,
    val membroNome: String,
    val departamentoId: String,
    val funcao: String,
    val isLider: Boolean = false
)

data class Departamento(
    val id: String,
    val nome: String,
    val cor: Color,
    val liderId: String,
    val liderNome: String
)

data class InscricaoEvento(
    val membroId: String,
    val membroNome: String,
    val subtitulo: String
)

data class Evento(
    val id: String,
    val titulo: String,
    val descricao: String,
    val dia: String,
    val mes: String,
    val dataExtenso: String,
    val hora: String,
    val local: String,
    val escopo: EscopoEvento,
    val departamentoId: String? = null,
    val departamentoNome: String? = null,
    val funcaoAlvo: String? = null,
    val corBadge: Color = Color(0xFF6B7280),
    val inscritos: List<InscricaoEvento> = emptyList()
) {
    val labelCategoria: String
        get() = when (escopo) {
            EscopoEvento.IGREJA_TODA -> "Igreja toda"
            EscopoEvento.DEPARTAMENTO -> departamentoNome ?: "Departamento"
            EscopoEvento.FUNCAO -> "${departamentoNome ?: ""} · ${funcaoAlvo ?: ""}"
        }

    fun visivelPara(
        role: UserRole,
        meusDeptosIds: Set<String>,
        minhasFuncoes: Set<Pair<String, String>>
    ): Boolean {
        if (role == UserRole.ADMIN) return true
        return when (escopo) {
            EscopoEvento.IGREJA_TODA -> true
            EscopoEvento.DEPARTAMENTO -> departamentoId != null && departamentoId in meusDeptosIds
            EscopoEvento.FUNCAO -> departamentoId != null &&
                    (departamentoId in meusDeptosIds || (departamentoId to (funcaoAlvo ?: "")) in minhasFuncoes)
        }
    }
}