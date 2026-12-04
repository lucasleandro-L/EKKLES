package com.example.ekkles.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ekkles.domain.model.Evento
import com.example.ekkles.domain.model.UserRole

@Composable
fun MembroHomeTabScreen(
    nomeUsuario: String,
    nomeIgreja: String,
    usuarioId: String,
    eventos: List<Evento>,
    onAbrirDetalhes: (String) -> Unit,
    onToggleInscricao: (String) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        EkklesTopHeader(
            nomeIgreja = nomeIgreja,
            saudacao = "Olá, $primeiroNome",
            badgeTexto = "Membro"
        )

        if (proximoEvento != null) {
            val inscrito = proximoEvento.inscritos.any { it.membroId == usuarioId }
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAbrirDetalhes(proximoEvento.id) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Detalhes", fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onToggleInscricao(proximoEvento.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            if (inscrito) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Inscrito", fontWeight = FontWeight.SemiBold)
                            } else {
                                Text("Participar", fontWeight = FontWeight.SemiBold)
                            }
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
            Text("Mais programações", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onVerTodosEventos) {
                Text("Ver todos", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            }
        }

        maisProgramacoes.forEach { evento ->
            val inscrito = evento.inscritos.any { it.membroId == usuarioId }
            EventoCardPadrao(
                evento = evento,
                onAbrirDetalhes = { onAbrirDetalhes(evento.id) },
                acaoDireita = {
                    BotaoParticiparMembro(
                        inscrito = inscrito,
                        estiloVerde = false,
                        onClick = { onToggleInscricao(evento.id) }
                    )
                }
            )
        }
    }
}

@Composable
fun EventosListaScreen(
    nomeIgreja: String,
    role: UserRole,
    usuarioId: String,
    eventos: List<Evento>,
    meusDeptosIds: Set<String>,
    onNovoEvento: () -> Unit,
    onAbrirDetalhes: (String) -> Unit,
    onToggleInscricao: (String) -> Unit
) {
    var filtroMeusDeptos by remember { mutableStateOf(false) }

    val listaFiltrada = if (filtroMeusDeptos) {
        eventos.filter { it.departamentoId != null && it.departamentoId in meusDeptosIds }
    } else {
        eventos
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Eventos", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(nomeIgreja, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    if (role == UserRole.ADMIN || role == UserRole.LIDER) {
                        Button(
                            onClick = onNovoEvento,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Novo", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = !filtroMeusDeptos,
                        onClick = { filtroMeusDeptos = false },
                        label = { Text("Todos", fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    if (meusDeptosIds.isNotEmpty() || role != UserRole.MEMBRO) {
                        FilterChip(
                            selected = filtroMeusDeptos,
                            onClick = { filtroMeusDeptos = true },
                            label = { Text("Meus departamentos", fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        items(listaFiltrada, key = { it.id }) { evento ->
            val inscrito = evento.inscritos.any { it.membroId == usuarioId }
            EventoCardPadrao(
                evento = evento,
                onAbrirDetalhes = { onAbrirDetalhes(evento.id) },
                acaoDireita = {
                    if (role == UserRole.ADMIN || role == UserRole.LIDER) {
                        PillContagemInscritos(
                            quantidade = evento.inscritos.size,
                            onClick = { onAbrirDetalhes(evento.id) }
                        )
                    } else {
                        BotaoParticiparMembro(
                            inscrito = inscrito,
                            estiloVerde = true,
                            onClick = { onToggleInscricao(evento.id) }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun BotaoParticiparMembro(
    inscrito: Boolean,
    estiloVerde: Boolean,
    onClick: () -> Unit
) {
    if (inscrito) {
        val bgColor = if (estiloVerde) Color(0xFFECFDF5) else MaterialTheme.colorScheme.primary
        val contentColor = if (estiloVerde) Color(0xFF15803D) else MaterialTheme.colorScheme.onPrimary
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = bgColor,
            border = if (estiloVerde) BorderStroke(1.dp, Color(0xFFBBF7D0)) else null
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Inscrito", color = contentColor, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
            }
        }
    } else {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 9.dp)
        ) {
            Text("Participar", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DetalheEventoMembroScreen(
    evento: Evento,
    usuarioId: String,
    onVoltar: () -> Unit,
    onToggleInscricao: () -> Unit
) {
    val inscrito = evento.inscritos.any { it.membroId == usuarioId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            BackTopBar(titulo = "Detalhe do evento", onVoltar = onVoltar)

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoriaPill(texto = evento.labelCategoria, corPonto = evento.corBadge)
                        Text(
                            text = "${evento.inscritos.size} inscritos",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.Top) {
                        DataBadgeBox(dia = evento.dia, mes = evento.mes)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(evento.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(evento.dataExtenso, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(evento.hora, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(evento.local, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Sobre o evento", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(evento.descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (inscrito) {
            Surface(
                onClick = onToggleInscricao,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Cancelar inscrição",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Button(
                onClick = onToggleInscricao,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Participar", fontWeight = FontWeight.Bold)
            }
        }
    }
}