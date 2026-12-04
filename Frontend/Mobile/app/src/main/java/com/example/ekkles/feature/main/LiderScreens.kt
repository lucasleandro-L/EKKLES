package com.example.ekkles.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ekkles.domain.model.Departamento
import com.example.ekkles.domain.model.EscopoEvento
import com.example.ekkles.domain.model.Evento

@Composable
fun LiderHomeTabScreen(
    nomeUsuario: String,
    nomeIgreja: String,
    departamentoPrincipal: String,
    eventos: List<Evento>,
    onVerInscritos: (String) -> Unit,
    onPublicarNovoEvento: () -> Unit,
    onVerTodosEventos: () -> Unit
) {
    val primeiroNome = nomeUsuario.substringBefore(" ")
    val proximoEvento = eventos.firstOrNull()
    val maisProgramacoes = eventos.drop(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        EkklesTopHeader(
            nomeIgreja = nomeIgreja,
            saudacao = "Olá, $primeiroNome",
            badgeTexto = "Líder · $departamentoPrincipal"
        )

        if (proximoEvento != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRÓXIMO EVENTO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CategoriaPill(texto = proximoEvento.labelCategoria, corPonto = proximoEvento.corBadge)
                    }

                    Row(verticalAlignment = Alignment.Top) {
                        DataBadgeBox(dia = proximoEvento.dia, mes = proximoEvento.mes)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Church, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${proximoEvento.hora} · ${proximoEvento.inscritos.size} inscritos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = proximoEvento.titulo,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${proximoEvento.dataExtenso} às ${proximoEvento.hora}", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(proximoEvento.local, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Button(
                        onClick = { onVerInscritos(proximoEvento.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Ver inscritos (${proximoEvento.inscritos.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Botão + Publicar novo evento
        OutlinedButton(
            onClick = onPublicarNovoEvento,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publicar novo evento", fontWeight = FontWeight.SemiBold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mais programações", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onVerTodosEventos) {
                Text("Ver todos", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            }
        }

        maisProgramacoes.forEach { evento ->
            EventoCardPadrao(
                evento = evento,
                onAbrirDetalhes = { onVerInscritos(evento.id) },
                acaoDireita = {
                    PillContagemInscritos(
                        quantidade = evento.inscritos.size,
                        onClick = { onVerInscritos(evento.id) }
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestaoEventoScreen(
    evento: Evento,
    onVoltar: () -> Unit,
    onSalvarEdicao: (titulo: String, data: String, hora: String, local: String) -> Unit,
    onCancelarEvento: () -> Unit
) {
    var mostrarModalEditar by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                BackTopBar(titulo = "Gestão do evento", onVoltar = onVoltar)

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoriaPill(texto = evento.labelCategoria, corPonto = evento.corBadge)
                            Text(evento.hora, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(verticalAlignment = Alignment.Top) {
                            DataBadgeBox(dia = evento.dia, mes = evento.mes)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(evento.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(evento.dataExtenso, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(evento.local, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lista de inscritos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${evento.inscritos.size} inscritos", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        items(evento.inscritos) { inscrito ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        AvatarIniciais(nome = inscrito.membroNome)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(inscrito.membroNome, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text(inscrito.subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "Confirmado",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { mostrarModalEditar = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Editar evento", fontWeight = FontWeight.SemiBold)
                }

                Surface(
                    onClick = onCancelarEvento,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cancelar evento",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    if (mostrarModalEditar) {
        var titulo by remember { mutableStateOf(evento.titulo) }
        var data by remember { mutableStateOf(evento.dataExtenso) }
        var hora by remember { mutableStateOf(evento.hora) }
        var local by remember { mutableStateOf(evento.local) }

        ModalBottomSheet(
            onDismissRequest = { mostrarModalEditar = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Editar evento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { mostrarModalEditar = false }) { Text("Fechar") }
                }

                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = data, onValueChange = { data = it }, label = { Text("Data") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = hora, onValueChange = { hora = it }, label = { Text("Hora") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(0.8f))
                }

                OutlinedTextField(value = local, onValueChange = { local = it }, label = { Text("Local") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        if (titulo.isNotBlank()) {
                            onSalvarEdicao(titulo.trim(), data.trim(), hora.trim(), local.trim())
                            mostrarModalEditar = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Salvar alterações", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun NovoEventoScreen(
    nomeUsuario: String,
    departamentosDisponiveis: List<Departamento>,
    onVoltar: () -> Unit,
    onPublicarEvento: (Evento) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var data by remember { mutableStateOf("Sábado, 12 de Dezembro") }
    var hora by remember { mutableStateOf("19:00") }
    var local by remember { mutableStateOf("Templo Principal · Rua das Acácias, 240") }

    var escopoSelecionado by remember { mutableStateOf(EscopoEvento.DEPARTAMENTO) }
    var deptoEscolhido by remember { mutableStateOf(departamentosDisponiveis.firstOrNull()) }
    var funcaoAlvo by remember { mutableStateOf("Vocal") }

    val nomesDeptos = departamentosDisponiveis.joinToString(" · ") { it.nome }.ifBlank { "Geral" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BackTopBar(
            titulo = "Novo evento",
            subtitulo = "Escopo disponível para $nomeUsuario ($nomesDeptos)",
            onVoltar = onVoltar
        )

        // Bloco 1: Campos principais
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    placeholder = { Text("Ex.: Ensaio da Cantata de Natal") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    placeholder = { Text("Detalhes da programação, orientações e repertório...") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = data, onValueChange = { data = it }, label = { Text("Data") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = hora, onValueChange = { hora = it }, label = { Text("Hora") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(0.8f))
                }
                OutlinedTextField(value = local, onValueChange = { local = it }, label = { Text("Local") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            }
        }

        // Bloco 2: Quem vê este evento
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Quem vê este evento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Você visualiza apenas os departamentos e funções sob sua liderança.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                EscopoOptionCard(
                    titulo = "Igreja toda",
                    subtitulo = "Visível para todos os membros cadastrados",
                    selecionado = escopoSelecionado == EscopoEvento.IGREJA_TODA,
                    onClick = { escopoSelecionado = EscopoEvento.IGREJA_TODA }
                )

                departamentosDisponiveis.forEach { depto ->
                    EscopoOptionCard(
                        titulo = "Departamento: ${depto.nome}",
                        subtitulo = "Restrito aos integrantes do ministério ${depto.nome}",
                        selecionado = escopoSelecionado == EscopoEvento.DEPARTAMENTO && deptoEscolhido?.id == depto.id,
                        onClick = {
                            escopoSelecionado = EscopoEvento.DEPARTAMENTO
                            deptoEscolhido = depto
                        }
                    )
                }

                if (departamentosDisponiveis.isNotEmpty()) {
                    val baseDepto = deptoEscolhido ?: departamentosDisponiveis.first()
                    EscopoOptionCard(
                        titulo = "Função: $funcaoAlvo do ${baseDepto.nome}",
                        subtitulo = "Restrito à equipe de $funcaoAlvo do departamento ${baseDepto.nome}",
                        selecionado = escopoSelecionado == EscopoEvento.FUNCAO,
                        onClick = {
                            escopoSelecionado = EscopoEvento.FUNCAO
                            deptoEscolhido = baseDepto
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                if (titulo.isNotBlank()) {
                    val alvo = deptoEscolhido ?: departamentosDisponiveis.firstOrNull()
                    onPublicarEvento(
                        Evento(
                            id = "e_${System.currentTimeMillis()}",
                            titulo = titulo.trim(),
                            descricao = descricao.ifBlank { "Programação confirmada pela liderança." },
                            dia = "12",
                            mes = "DEZ",
                            dataExtenso = data.trim(),
                            hora = hora.trim(),
                            local = local.trim(),
                            escopo = escopoSelecionado,
                            departamentoId = if (escopoSelecionado == EscopoEvento.IGREJA_TODA) null else alvo?.id,
                            departamentoNome = if (escopoSelecionado == EscopoEvento.IGREJA_TODA) null else alvo?.nome,
                            funcaoAlvo = if (escopoSelecionado == EscopoEvento.FUNCAO) funcaoAlvo else null,
                            corBadge = if (escopoSelecionado == EscopoEvento.IGREJA_TODA) Color(0xFF6B7280) else (alvo?.cor ?: Color(0xFF2563EB))
                        )
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Publicar evento", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EscopoOptionCard(
    titulo: String,
    subtitulo: String,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selecionado) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selecionado) 1.5.dp else 1.dp,
            color = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = selecionado, onClick = onClick)
        }
    }
}