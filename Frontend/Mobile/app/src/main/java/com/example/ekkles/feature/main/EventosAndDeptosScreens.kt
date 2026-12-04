package com.example.ekkles.feature.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun EventosTabScreen(
    role: UserRole,
    eventos: List<EventoUiModel>,
    onTogglePresenca: (Long) -> Unit,
    onCriarEvento: (titulo: String, dataHora: String, local: String, depto: String, publico: String) -> Unit
) {
    var filtroIndex by remember { mutableIntStateOf(0) }
    var mostrarModalNovo by remember { mutableStateOf(false) }

    var novoTitulo by remember { mutableStateOf("") }
    var novaData by remember { mutableStateOf("Dom, 13 Dez • 19:00") }
    var novoLocal by remember { mutableStateOf("Templo Principal") }
    var novoPublico by remember { mutableStateOf("Departamento") }

    val listaFiltrada = if (filtroIndex == 0) eventos else eventos.filter { it.departamento != "Geral" }

    Scaffold(
        floatingActionButton = {
            if (role == UserRole.LIDER) {
                ExtendedFloatingActionButton(
                    onClick = { mostrarModalNovo = true },
                    icon = { Icon(Icons.Rounded.Add, null) },
                    text = { Text("Novo Evento", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = if (role == UserRole.LIDER) "Gestão de Eventos" else "Eventos da Igreja",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = filtroIndex == 0,
                    onClick = { filtroIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text("Todos") }
                SegmentedButton(
                    selected = filtroIndex == 1,
                    onClick = { filtroIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text("Meus departamentos") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listaFiltrada) { ev ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${ev.departamento} • ${ev.publicoAlvo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${ev.inscritos} inscritos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(ev.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${ev.dataHora} • ${ev.local}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onTogglePresenca(ev.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (ev.confirmado) "Presença Confirmada (Cancelar)" else "Confirmar Presença",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarModalNovo) {
        AlertDialog(
            onDismissRequest = { mostrarModalNovo = false },
            title = { Text("Publicar Novo Evento", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = novoTitulo, onValueChange = { novoTitulo = it }, label = { Text("Título do Evento") })
                    OutlinedTextField(value = novaData, onValueChange = { novaData = it }, label = { Text("Data e Hora") })
                    OutlinedTextField(value = novoLocal, onValueChange = { novoLocal = it }, label = { Text("Local") })
                    OutlinedTextField(value = novoPublico, onValueChange = { novoPublico = it }, label = { Text("Público (Igreja / Depto / Função)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (novoTitulo.isNotBlank()) {
                        onCriarEvento(novoTitulo, novaData, novoLocal, "Louvor & Adoração", novoPublico)
                        novoTitulo = ""
                        mostrarModalNovo = false
                    }
                }) { Text("Publicar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalNovo = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun AdminDepartamentosScreen(
    departamentos: List<DepartamentoUiModel>,
    onCriarDepartamento: (nome: String, lider: String) -> Unit,
    onTrocarLider: (id: Long, novoLider: String) -> Unit
) {
    var mostrarNovo by remember { mutableStateOf(false) }
    var nomeDepto by remember { mutableStateOf("") }
    var liderDepto by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { mostrarNovo = true },
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Novo Departamento", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("Departamentos da Igreja", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Gerencie líderes responsáveis e funções internas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(departamentos) { depto ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(depto.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${depto.totalMembros} membros", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Líder atual: ${depto.lider}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Funções: ${depto.funcoes.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarNovo) {
        AlertDialog(
            onDismissRequest = { mostrarNovo = false },
            title = { Text("Criar Departamento", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nomeDepto, onValueChange = { nomeDepto = it }, label = { Text("Nome do Ministério") })
                    OutlinedTextField(value = liderDepto, onValueChange = { liderDepto = it }, label = { Text("Líder Responsável") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nomeDepto.isNotBlank() && liderDepto.isNotBlank()) {
                        onCriarDepartamento(nomeDepto, liderDepto)
                        nomeDepto = ""
                        liderDepto = ""
                        mostrarNovo = false
                    }
                }) { Text("Salvar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarNovo = false }) { Text("Cancelar") }
            }
        )
    }
}