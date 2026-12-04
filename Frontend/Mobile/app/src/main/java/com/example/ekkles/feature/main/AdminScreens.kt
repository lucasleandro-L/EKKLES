package com.example.ekkles.feature.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ekkles.domain.model.Departamento
import com.example.ekkles.domain.model.MembroIgreja
import com.example.ekkles.domain.model.VinculoDepartamento
import com.example.ekkles.domain.model.Evento
import kotlinx.coroutines.delay

@Composable
fun AdminHomeTabScreen(
    nomeUsuario: String,
    nomeIgreja: String,
    departamentos: List<Departamento>,
    vinculos: List<VinculoDepartamento>,
    eventos: List<Evento>,
    onGerenciarDepartamentos: () -> Unit,
    onAbrirDepartamento: (String) -> Unit,
    onAbrirEvento: (String) -> Unit
) {
    val primeiroNome = nomeUsuario.substringBefore(" ")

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
            badgeTexto = "Administrador"
        )

        // Cabeçalho Departamentos (N) | Gerenciar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Departamentos (${departamentos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onGerenciarDepartamentos, contentPadding = PaddingValues(0.dp)) {
                Text(
                    text = "Gerenciar",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Grade 2x2 de Departamentos
        val linhasDeptos = departamentos.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            linhasDeptos.forEach { par ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    par.forEach { depto ->
                        val qtdMembros = vinculos.filter { it.departamentoId == depto.id }.map { it.membroId }.distinct().size
                        Surface(
                            onClick = { onAbrirDepartamento(depto.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(depto.cor)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = qtdMembros.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = depto.nome,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = depto.liderNome,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (par.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Próximos eventos (N agendados)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Próximos eventos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${eventos.size} agendados",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        eventos.forEach { evento ->
            EventoCardPadrao(
                evento = evento,
                onAbrirDetalhes = { onAbrirEvento(evento.id) },
                acaoDireita = {
                    PillContagemInscritos(
                        quantidade = evento.inscritos.size,
                        onClick = { onAbrirEvento(evento.id) }
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDepartamentosScreen(
    nomeIgreja: String,
    departamentos: List<Departamento>,
    vinculos: List<VinculoDepartamento>,
    membrosIgreja: List<MembroIgreja>,
    isAdmin: Boolean,
    onAbrirDepartamento: (String) -> Unit,
    onCriarDepartamento: (nome: String, lider: MembroIgreja, funcaoInicial: String) -> Unit
) {
    var mostrarModalNovo by remember { mutableStateOf(false) }
    var mostrarToastCriado by remember { mutableStateOf(false) }

    LaunchedEffect(mostrarToastCriado) {
        if (mostrarToastCriado) {
            delay(2500)
            mostrarToastCriado = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(
                            text = if (isAdmin) "Departamentos" else "Equipes e Departamentos",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nomeIgreja,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isAdmin) {
                        Button(
                            onClick = { mostrarModalNovo = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Novo departamento", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            items(departamentos, key = { it.id }) { depto ->
                val qtdMembros = vinculos.filter { it.departamentoId == depto.id }.map { it.membroId }.distinct().size
                Surface(
                    onClick = { onAbrirDepartamento(depto.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = depto.nome,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Líder: ${depto.liderNome} · $qtdMembros membros",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = mostrarToastCriado,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF18181B),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Departamento criado.", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (mostrarModalNovo) {
        var nomeDepto by remember { mutableStateOf("") }
        var liderSelecionado by remember { mutableStateOf(membrosIgreja.first()) }
        var funcaoInicial by remember { mutableStateOf("Coordenação") }
        var abrirListaLideres by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { mostrarModalNovo = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Novo departamento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { mostrarModalNovo = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nome do departamento", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = nomeDepto,
                        onValueChange = { nomeDepto = it },
                        placeholder = { Text("Ex.: Missões") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Líder responsável", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Surface(
                        onClick = { abrirListaLideres = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(liderSelecionado.nome, style = MaterialTheme.typography.bodyLarge)
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Função inicial", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = funcaoInicial,
                        onValueChange = { funcaoInicial = it },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = {
                        if (nomeDepto.isNotBlank()) {
                            onCriarDepartamento(nomeDepto.trim(), liderSelecionado, funcaoInicial.trim())
                            mostrarModalNovo = false
                            mostrarToastCriado = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Criar departamento", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (abrirListaLideres) {
            AlertDialog(
                onDismissRequest = { abrirListaLideres = false },
                containerColor = MaterialTheme.colorScheme.surface,
                text = {
                    Column {
                        membrosIgreja.forEach { membro ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        liderSelecionado = membro
                                        abrirListaLideres = false
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(membro.nome, style = MaterialTheme.typography.bodyLarge)
                                RadioButton(
                                    selected = liderSelecionado.id == membro.id,
                                    onClick = {
                                        liderSelecionado = membro
                                        abrirListaLideres = false
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestaoDepartamentoScreen(
    departamento: Departamento,
    vinculosDepto: List<VinculoDepartamento>,
    membrosIgreja: List<MembroIgreja>,
    podeGerenciar: Boolean,
    onVoltar: () -> Unit,
    onAdicionarMembro: (MembroIgreja, String) -> Unit,
    onAtualizarFuncao: (String, String) -> Unit,
    onRemoverMembro: (String) -> Unit
) {
    var mostrarModalAdicionar by remember { mutableStateOf(false) }
    var editandoMembro by remember { mutableStateOf<VinculoDepartamento?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BackTopBar(
                    titulo = departamento.nome,
                    subtitulo = "Líder: ${departamento.liderNome}",
                    onVoltar = onVoltar
                )

                if (podeGerenciar) {
                    Button(
                        onClick = { mostrarModalAdicionar = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Adicionar membro da igreja", fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Integrantes e funções", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${vinculosDepto.size} membros", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        items(vinculosDepto) { vinculo ->
            Surface(
                onClick = { if (podeGerenciar) editandoMembro = vinculo },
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
                        AvatarIniciais(nome = vinculo.membroNome)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(vinculo.membroNome, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = if (vinculo.isLider) "Líder · ${vinculo.funcao}" else vinculo.funcao,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = vinculo.funcao,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (mostrarModalAdicionar) {
        val disponiveis = membrosIgreja.filter { m -> vinculosDepto.none { it.membroId == m.id } }
        var membroEscolhido by remember { mutableStateOf(disponiveis.firstOrNull()) }
        var funcaoAtribuida by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { mostrarModalAdicionar = false },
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
                Text("Adicionar ao departamento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (disponiveis.isEmpty()) {
                    Text("Todos os membros cadastrados na igreja já estão neste departamento.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    disponiveis.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { membroEscolhido = m }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m.nome)
                            RadioButton(selected = membroEscolhido?.id == m.id, onClick = { membroEscolhido = m })
                        }
                    }

                    OutlinedTextField(
                        value = funcaoAtribuida,
                        onValueChange = { funcaoAtribuida = it },
                        label = { Text("Função no departamento (Ex.: Vocal, Mídia)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val m = membroEscolhido
                            if (m != null) {
                                onAdicionarMembro(m, funcaoAtribuida.ifBlank { "Membro" })
                                mostrarModalAdicionar = false
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Adicionar membro", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (editandoMembro != null) {
        val alvo = editandoMembro!!
        var novaFuncao by remember { mutableStateOf(alvo.funcao) }
        AlertDialog(
            onDismissRequest = { editandoMembro = null },
            title = { Text("Função de ${alvo.membroNome}") },
            text = {
                OutlinedTextField(
                    value = novaFuncao,
                    onValueChange = { novaFuncao = it },
                    label = { Text("Função") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (novaFuncao.isNotBlank()) onAtualizarFuncao(alvo.membroId, novaFuncao.trim())
                    editandoMembro = null
                }) { Text("Salvar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onRemoverMembro(alvo.membroId)
                    editandoMembro = null
                }) { Text("Remover", color = MaterialTheme.colorScheme.error) }
            }
        )
    }
}