package com.example.ekkles.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ekkles.domain.model.*
import com.example.ekkles.ui.theme.AppAccent
import com.example.ekkles.ui.theme.AppThemeMode

/**
 * Armazena o estado dinâmico real por igrejaId durante a sessão de testes
 * (sem nenhum dado fictício pré-populado).
 */
private object IgrejaWorkspaceStore {
    val membrosPorIgreja = mutableMapOf<Long, MutableList<MembroIgreja>>()
    val deptosPorIgreja = mutableMapOf<Long, MutableList<Departamento>>()
    val vinculosPorIgreja = mutableMapOf<Long, MutableList<VinculoDepartamento>>()
    val eventosPorIgreja = mutableMapOf<Long, MutableList<Evento>>()
}

private enum class MainTab(val titulo: String) {
    INICIO("Início"),
    DEPARTAMENTOS("Departamentos"),
    EVENTOS("Eventos"),
    PERFIL("Perfil")
}

@Composable
fun MainAppScreen(
    igrejaId: Long,
    usuarioId: String,
    nomeUsuario: String,
    emailUsuario: String,
    nomeIgreja: String,
    cidadeIgreja: String,
    codigoConvite: String,
    roleInicial: UserRole,
    themeMode: AppThemeMode,
    accent: AppAccent,
    onChangeTheme: (AppThemeMode) -> Unit,
    onChangeAccent: (AppAccent) -> Unit,
    onTrocarIgreja: () -> Unit,
    onSair: () -> Unit
) {
    // Registra o usuário real atual na lista da igreja real (sem duplicar)
    val membrosState = remember(igrejaId) {
        val lista = IgrejaWorkspaceStore.membrosPorIgreja.getOrPut(igrejaId) { mutableListOf() }
        if (lista.none { it.id == usuarioId }) {
            lista.add(
                MembroIgreja(
                    id = usuarioId,
                    nome = nomeUsuario,
                    email = emailUsuario,
                    isAdmin = roleInicial == UserRole.ADMIN
                )
            )
        }
        mutableStateOf(lista.toList())
    }

    var departamentos by remember(igrejaId) {
        mutableStateOf(IgrejaWorkspaceStore.deptosPorIgreja.getOrPut(igrejaId) { mutableListOf() }.toList())
    }
    var vinculos by remember(igrejaId) {
        mutableStateOf(IgrejaWorkspaceStore.vinculosPorIgreja.getOrPut(igrejaId) { mutableListOf() }.toList())
    }
    var eventos by remember(igrejaId) {
        mutableStateOf(IgrejaWorkspaceStore.eventosPorIgreja.getOrPut(igrejaId) { mutableListOf() }.toList())
    }

    fun atualizarDepartamentos(novaLista: List<Departamento>) {
        departamentos = novaLista
        IgrejaWorkspaceStore.deptosPorIgreja[igrejaId] = novaLista.toMutableList()
    }

    fun atualizarVinculos(novaLista: List<VinculoDepartamento>) {
        vinculos = novaLista
        IgrejaWorkspaceStore.vinculosPorIgreja[igrejaId] = novaLista.toMutableList()
    }

    fun atualizarEventos(novaLista: List<Evento>) {
        eventos = novaLista
        IgrejaWorkspaceStore.eventosPorIgreja[igrejaId] = novaLista.toMutableList()
    }

    // Determina o papel real do usuário:
    // 1. Se criou a igreja -> ADMIN
    // 2. Se foi nomeado líder de algum departamento -> LIDER
    // 3. Caso contrário -> MEMBRO
    val ehLiderDeAlgumDepto = remember(departamentos, vinculos, usuarioId) {
        departamentos.any { it.liderId == usuarioId } ||
                vinculos.any { it.membroId == usuarioId && it.isLider }
    }

    val roleEfetiva = when {
        roleInicial == UserRole.ADMIN -> UserRole.ADMIN
        ehLiderDeAlgumDepto -> UserRole.LIDER
        else -> UserRole.MEMBRO
    }

    var abaSelecionada by remember { mutableStateOf(MainTab.INICIO) }
    var eventoAbertoId by remember { mutableStateOf<String?>(null) }
    var deptoAbertoId by remember { mutableStateOf<String?>(null) }
    var criandoNovoEvento by remember { mutableStateOf(false) }

    val meusVinculos = remember(vinculos, usuarioId) { vinculos.filter { it.membroId == usuarioId } }
    val meusDeptosIds = remember(meusVinculos, departamentos, usuarioId) {
        val idsVinculos = meusVinculos.map { it.departamentoId }
        val idsLider = departamentos.filter { it.liderId == usuarioId }.map { it.id }
        (idsVinculos + idsLider).toSet()
    }
    val minhasFuncoes = remember(meusVinculos) { meusVinculos.map { it.departamentoId to it.funcao }.toSet() }

    val eventosVisiveis = remember(eventos, roleEfetiva, meusDeptosIds, minhasFuncoes) {
        eventos.filter { it.visivelPara(roleEfetiva, meusDeptosIds, minhasFuncoes) }
    }

    val abasVisiveis = remember(roleEfetiva) {
        when (roleEfetiva) {
            UserRole.ADMIN -> listOf(MainTab.INICIO, MainTab.DEPARTAMENTOS, MainTab.EVENTOS, MainTab.PERFIL)
            UserRole.LIDER -> listOf(MainTab.INICIO, MainTab.DEPARTAMENTOS, MainTab.EVENTOS, MainTab.PERFIL)
            UserRole.MEMBRO -> listOf(MainTab.INICIO, MainTab.EVENTOS, MainTab.PERFIL)
        }
    }

    LaunchedEffect(roleEfetiva) {
        if (abaSelecionada !in abasVisiveis) abaSelecionada = MainTab.INICIO
    }

    fun alternarInscricao(eventoId: String) {
        val atualizada = eventos.map { ev ->
            if (ev.id == eventoId) {
                val jaInscrito = ev.inscritos.any { it.membroId == usuarioId }
                val novaLista = if (jaInscrito) {
                    ev.inscritos.filterNot { it.membroId == usuarioId }
                } else {
                    val subtitulo = meusVinculos.firstOrNull()?.let {
                        "${departamentos.find { d -> d.id == it.departamentoId }?.nome ?: ""} · ${it.funcao}"
                    } ?: "Membro"
                    ev.inscritos + InscricaoEvento(usuarioId, nomeUsuario, subtitulo)
                }
                ev.copy(inscritos = novaLista)
            } else ev
        }
        atualizarEventos(atualizada)
    }

    val eventoSelecionado = eventos.find { it.id == eventoAbertoId }
    val deptoSelecionado = departamentos.find { it.id == deptoAbertoId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    abasVisiveis.forEach { tab ->
                        val selecionado = abaSelecionada == tab && eventoSelecionado == null && deptoSelecionado == null && !criandoNovoEvento
                        val icone = when (tab) {
                            MainTab.INICIO -> if (selecionado) Icons.Rounded.Home else Icons.Outlined.Home
                            MainTab.DEPARTAMENTOS -> if (selecionado) Icons.Rounded.Layers else Icons.Outlined.Layers
                            MainTab.EVENTOS -> if (selecionado) Icons.Rounded.CalendarToday else Icons.Outlined.CalendarToday
                            MainTab.PERFIL -> if (selecionado) Icons.Rounded.Person else Icons.Outlined.Person
                        }
                        NavigationBarItem(
                            selected = selecionado,
                            onClick = {
                                eventoAbertoId = null
                                deptoAbertoId = null
                                criandoNovoEvento = false
                                abaSelecionada = tab
                            },
                            icon = { Icon(icone, contentDescription = tab.titulo) },
                            label = { Text(if (tab == MainTab.DEPARTAMENTOS && roleEfetiva == UserRole.LIDER) "Equipe" else tab.titulo) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                criandoNovoEvento -> {
                    val deptosLiderados = if (roleEfetiva == UserRole.ADMIN) {
                        departamentos
                    } else {
                        departamentos.filter { d ->
                            d.liderId == usuarioId || vinculos.any { it.membroId == usuarioId && it.departamentoId == d.id && it.isLider }
                        }
                    }

                    NovoEventoScreen(
                        nomeUsuario = nomeUsuario,
                        departamentosDisponiveis = deptosLiderados,
                        onVoltar = { criandoNovoEvento = false },
                        onPublicarEvento = { novoEvento ->
                            atualizarEventos(listOf(novoEvento) + eventos)
                            criandoNovoEvento = false
                        }
                    )
                }

                eventoSelecionado != null -> {
                    if (roleEfetiva == UserRole.ADMIN || roleEfetiva == UserRole.LIDER) {
                        GestaoEventoScreen(
                            evento = eventoSelecionado,
                            onVoltar = { eventoAbertoId = null },
                            onSalvarEdicao = { titulo, data, hora, local ->
                                atualizarEventos(
                                    eventos.map {
                                        if (it.id == eventoSelecionado.id) {
                                            it.copy(titulo = titulo, dataExtenso = data, hora = hora, local = local)
                                        } else it
                                    }
                                )
                            },
                            onCancelarEvento = {
                                atualizarEventos(eventos.filterNot { it.id == eventoSelecionado.id })
                                eventoAbertoId = null
                            }
                        )
                    } else {
                        DetalheEventoMembroScreen(
                            evento = eventoSelecionado,
                            usuarioId = usuarioId,
                            onVoltar = { eventoAbertoId = null },
                            onToggleInscricao = { alternarInscricao(eventoSelecionado.id) }
                        )
                    }
                }

                deptoSelecionado != null -> {
                    GestaoDepartamentoScreen(
                        departamento = deptoSelecionado,
                        vinculosDepto = vinculos.filter { it.departamentoId == deptoSelecionado.id },
                        membrosIgreja = membrosState.value,
                        podeGerenciar = roleEfetiva == UserRole.ADMIN || deptoSelecionado.liderId == usuarioId,
                        onVoltar = { deptoAbertoId = null },
                        onAdicionarMembro = { membro, funcao ->
                            val novo = VinculoDepartamento(
                                membroId = membro.id,
                                membroNome = membro.nome,
                                departamentoId = deptoSelecionado.id,
                                funcao = funcao,
                                isLider = false
                            )
                            atualizarVinculos(vinculos + novo)
                        },
                        onAtualizarFuncao = { membroId, novaFuncao ->
                            atualizarVinculos(
                                vinculos.map {
                                    if (it.departamentoId == deptoSelecionado.id && it.membroId == membroId) {
                                        it.copy(funcao = novaFuncao)
                                    } else it
                                }
                            )
                        },
                        onRemoverMembro = { membroId ->
                            atualizarVinculos(
                                vinculos.filterNot { it.departamentoId == deptoSelecionado.id && it.membroId == membroId }
                            )
                        }
                    )
                }

                else -> {
                    when (abaSelecionada) {
                        MainTab.INICIO -> when (roleEfetiva) {
                            UserRole.ADMIN -> AdminHomeTabScreen(
                                nomeUsuario = nomeUsuario,
                                nomeIgreja = nomeIgreja,
                                departamentos = departamentos,
                                vinculos = vinculos,
                                eventos = eventosVisiveis,
                                onGerenciarDepartamentos = { abaSelecionada = MainTab.DEPARTAMENTOS },
                                onAbrirDepartamento = { deptoAbertoId = it },
                                onAbrirEvento = { eventoAbertoId = it }
                            )

                            UserRole.LIDER -> LiderHomeTabScreen(
                                nomeUsuario = nomeUsuario,
                                nomeIgreja = nomeIgreja,
                                departamentoPrincipal = departamentos.firstOrNull { d ->
                                    d.liderId == usuarioId || vinculos.any { it.membroId == usuarioId && it.departamentoId == d.id && it.isLider }
                                }?.nome ?: "Ministério",
                                eventos = eventosVisiveis,
                                onVerInscritos = { eventoAbertoId = it },
                                onPublicarNovoEvento = { criandoNovoEvento = true },
                                onVerTodosEventos = { abaSelecionada = MainTab.EVENTOS }
                            )

                            UserRole.MEMBRO -> MembroHomeTabScreen(
                                nomeUsuario = nomeUsuario,
                                nomeIgreja = nomeIgreja,
                                usuarioId = usuarioId,
                                eventos = eventosVisiveis,
                                onAbrirDetalhes = { eventoAbertoId = it },
                                onToggleInscricao = { alternarInscricao(it) },
                                onVerTodosEventos = { abaSelecionada = MainTab.EVENTOS }
                            )
                        }

                        MainTab.DEPARTAMENTOS -> {
                            val deptosParaMostrar = if (roleEfetiva == UserRole.ADMIN) {
                                departamentos
                            } else {
                                departamentos.filter { it.liderId == usuarioId || it.id in meusDeptosIds }
                            }

                            AdminDepartamentosScreen(
                                nomeIgreja = nomeIgreja,
                                departamentos = deptosParaMostrar,
                                vinculos = vinculos,
                                membrosIgreja = membrosState.value,
                                isAdmin = roleEfetiva == UserRole.ADMIN,
                                onAbrirDepartamento = { deptoAbertoId = it },
                                onCriarDepartamento = { nome, lider, funcaoInicial ->
                                    val cores = listOf(
                                        Color(0xFFF59E0B),
                                        Color(0xFF2563EB),
                                        Color(0xFF7C3AED),
                                        Color(0xFF10B981),
                                        Color(0xFFEC4899)
                                    )
                                    val novoId = "d_${System.currentTimeMillis()}"
                                    val novoDepto = Departamento(
                                        id = novoId,
                                        nome = nome,
                                        cor = cores[departamentos.size % cores.size],
                                        liderId = lider.id,
                                        liderNome = lider.nome
                                    )
                                    atualizarDepartamentos(departamentos + novoDepto)
                                    atualizarVinculos(
                                        vinculos + VinculoDepartamento(
                                            membroId = lider.id,
                                            membroNome = lider.nome,
                                            departamentoId = novoId,
                                            funcao = funcaoInicial.ifBlank { "Coordenação" },
                                            isLider = true
                                        )
                                    )
                                }
                            )
                        }

                        MainTab.EVENTOS -> EventosListaScreen(
                            nomeIgreja = nomeIgreja,
                            role = roleEfetiva,
                            usuarioId = usuarioId,
                            eventos = eventosVisiveis,
                            meusDeptosIds = meusDeptosIds,
                            onNovoEvento = { criandoNovoEvento = true },
                            onAbrirDetalhes = { eventoAbertoId = it },
                            onToggleInscricao = { alternarInscricao(it) }
                        )

                        MainTab.PERFIL -> {
                            val badgesPerfil = meusVinculos.map { v ->
                                val depto = departamentos.find { it.id == v.departamentoId }
                                val tituloBadge = if (v.isLider) "${depto?.nome ?: ""} · Líder" else "${depto?.nome ?: ""} · ${v.funcao}"
                                tituloBadge to (depto?.cor ?: Color(0xFF6B7280))
                            }.distinctBy { it.first }

                            PerfilTabScreen(
                                nomeUsuario = nomeUsuario,
                                emailUsuario = emailUsuario,
                                nomeIgreja = nomeIgreja,
                                cidadeIgreja = cidadeIgreja,
                                codigoConvite = codigoConvite,
                                badgesDepartamentos = badgesPerfil,
                                roleAtual = roleEfetiva,
                                themeMode = themeMode,
                                accent = accent,
                                onChangeTheme = onChangeTheme,
                                onChangeAccent = onChangeAccent,
                                onTrocarIgreja = onTrocarIgreja,
                                onSair = onSair
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(titulo: String, subtitulo: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}