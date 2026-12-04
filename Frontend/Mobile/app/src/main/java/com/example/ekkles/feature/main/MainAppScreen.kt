package com.example.ekkles.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ekkles.ui.theme.AppAccent
import com.example.ekkles.ui.theme.AppThemeMode
import com.example.ekkles.ui.theme.EKKLESTheme

enum class UserRole(val label: String) {
    MEMBRO("Membro"),
    LIDER("Líder de Departamento"),
    ADMIN("Administrador da Igreja")
}

data class EventoUiModel(
    val id: Long,
    val titulo: String,
    val dataHora: String,
    val local: String,
    val departamento: String,
    val publicoAlvo: String,
    val inscritos: Int,
    val confirmado: Boolean
)

data class DepartamentoUiModel(
    val id: Long,
    val nome: String,
    val lider: String,
    val totalMembros: Int,
    val funcoes: List<String>
)

@Composable
fun MainAppScreen(
    nomeUsuario: String,
    telefoneUsuario: String,
    nomeIgreja: String,
    codigoConvite: String,
    roleInicial: UserRole,
    themeMode: AppThemeMode,
    accent: AppAccent,
    onChangeTheme: (AppThemeMode) -> Unit,
    onChangeAccent: (AppAccent) -> Unit,
    onSair: () -> Unit
) {
    var roleAtual by remember { mutableStateOf(roleInicial) }
    var abaAtual by remember { mutableIntStateOf(0) }

    val eventos = remember {
        mutableStateListOf(
            EventoUiModel(1, "Culto de Celebração", "Dom, 06 Dez • 19:00", "Templo Principal", "Geral", "Toda a igreja", 142, true),
            EventoUiModel(2, "Ensaio Geral de Louvor", "Sáb, 05 Dez • 16:30", "Sala de Música", "Louvor & Adoração", "Departamento", 18, false),
            EventoUiModel(3, "Treinamento de Mídia", "Qua, 09 Dez • 20:00", "Auditório Anexo", "Comunicação", "Operadores de Câmera", 9, false)
        )
    }

    val departamentos = remember {
        mutableStateListOf(
            DepartamentoUiModel(1, "Louvor & Adoração", "Lucas Leandro", 24, listOf("Vocal", "Violão", "Teclado", "Bateria")),
            DepartamentoUiModel(2, "Comunicação & Mídia", "Mariana Silva", 12, listOf("Projeção", "Câmera", "Fotografia")),
            DepartamentoUiModel(3, "Recepção & Boas-Vindas", "Carlos Eduardo", 19, listOf("Porta Principal", "Visitantes"))
        )
    }

    val isAdmin = roleAtual == UserRole.ADMIN

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                NavigationBarItem(
                    selected = abaAtual == 0,
                    onClick = { abaAtual = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Início") },
                    label = { Text("Início") }
                )
                if (isAdmin) {
                    NavigationBarItem(
                        selected = abaAtual == 1,
                        onClick = { abaAtual = 1 },
                        icon = { Icon(Icons.Rounded.Groups, contentDescription = "Departamentos") },
                        label = { Text("Departamentos") }
                    )
                } else {
                    NavigationBarItem(
                        selected = abaAtual == 1,
                        onClick = { abaAtual = 1 },
                        icon = { Icon(Icons.Rounded.Event, contentDescription = "Eventos") },
                        label = { Text("Eventos") }
                    )
                }
                NavigationBarItem(
                    selected = abaAtual == 2,
                    onClick = { abaAtual = 2 },
                    icon = { Icon(Icons.Rounded.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (abaAtual) {
                0 -> HomeTabScreen(
                    nomeUsuario = nomeUsuario,
                    nomeIgreja = nomeIgreja,
                    role = roleAtual,
                    eventos = eventos,
                    departamentos = departamentos,
                    onTogglePresenca = { id ->
                        val idx = eventos.indexOfFirst { it.id == id }
                        if (idx != -1) {
                            val atual = eventos[idx]
                            val novoStatus = !atual.confirmado
                            eventos[idx] = atual.copy(
                                confirmado = novoStatus,
                                inscritos = if (novoStatus) atual.inscritos + 1 else atual.inscritos - 1
                            )
                        }
                    },
                    onAbrirEventos = { abaAtual = 1 }
                )
                1 -> if (isAdmin) {
                    AdminDepartamentosScreen(
                        departamentos = departamentos,
                        onCriarDepartamento = { nomeDepto, liderDepto ->
                            departamentos.add(
                                DepartamentoUiModel(
                                    id = (departamentos.size + 1).toLong(),
                                    nome = nomeDepto,
                                    lider = liderDepto,
                                    totalMembros = 1,
                                    funcoes = listOf("Membro")
                                )
                            )
                        },
                        onTrocarLider = { id, novoLider ->
                            val idx = departamentos.indexOfFirst { it.id == id }
                            if (idx != -1) departamentos[idx] = departamentos[idx].copy(lider = novoLider)
                        }
                    )
                } else {
                    EventosTabScreen(
                        role = roleAtual,
                        eventos = eventos,
                        onTogglePresenca = { id ->
                            val idx = eventos.indexOfFirst { it.id == id }
                            if (idx != -1) {
                                val atual = eventos[idx]
                                val novoStatus = !atual.confirmado
                                eventos[idx] = atual.copy(
                                    confirmado = novoStatus,
                                    inscritos = if (novoStatus) atual.inscritos + 1 else atual.inscritos - 1
                                )
                            }
                        },
                        onCriarEvento = { titulo, dataHora, local, depto, publico ->
                            eventos.add(
                                0,
                                EventoUiModel(
                                    id = (eventos.size + 1).toLong(),
                                    titulo = titulo,
                                    dataHora = dataHora,
                                    local = local,
                                    departamento = depto,
                                    publicoAlvo = publico,
                                    inscritos = 1,
                                    confirmado = true
                                )
                            )
                        }
                    )
                }
                2 -> PerfilTabScreen(
                    nomeUsuario = nomeUsuario,
                    telefoneUsuario = telefoneUsuario,
                    nomeIgreja = nomeIgreja,
                    codigoConvite = codigoConvite,
                    role = roleAtual,
                    onChangeRole = { roleAtual = it; abaAtual = 0 },
                    themeMode = themeMode,
                    accent = accent,
                    onChangeTheme = onChangeTheme,
                    onChangeAccent = onChangeAccent,
                    onSair = onSair
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainAppPreview() {
    EKKLESTheme {
        MainAppScreen(
            nomeUsuario = "Lucas Leandro",
            telefoneUsuario = "(81) 99999-9999",
            nomeIgreja = "Igreja Comunidade Viva",
            codigoConvite = "EKK-2026",
            roleInicial = UserRole.ADMIN,
            themeMode = AppThemeMode.ESCURO,
            accent = AppAccent.INDIGO,
            onChangeTheme = {},
            onChangeAccent = {},
            onSair = {}
        )
    }
}