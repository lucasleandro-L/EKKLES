package com.example.ekkles.feature.church

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ekkles.domain.model.UserRole

@Composable
fun ChurchSetupScreen(
    nomeUsuario: String,
    onIgrejaDefinida: (nomeIgreja: String, cidade: String, codigoConvite: String, role: UserRole) -> Unit,
    onSair: () -> Unit
) {
    var modoCriar by remember { mutableStateOf(false) }
    var codigoConvite by remember { mutableStateOf("") }
    var nomeNovaIgreja by remember { mutableStateOf("") }
    var cidadeNovaIgreja by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("E", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Black, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Bem-vindo(a), ${nomeUsuario.substringBefore(" ")}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Vincule sua conta a uma igreja", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !modoCriar,
                    onClick = { modoCriar = false },
                    label = { Text("Entrar com código") },
                    leadingIcon = { Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(12.dp)
                )
                FilterChip(
                    selected = modoCriar,
                    onClick = { modoCriar = true },
                    label = { Text("Criar igreja") },
                    leadingIcon = { Icon(Icons.Outlined.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (!modoCriar) {
                        Text("Código de convite", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Peça o código ao administrador ou líder da sua igreja.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = codigoConvite,
                            onValueChange = { codigoConvite = it.uppercase() },
                            label = { Text("Ex.: EKK-2026") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (codigoConvite.isNotBlank()) {
                                    onIgrejaDefinida("Primeira Igreja Batista da Graça", "Recife, PE", codigoConvite.trim(), UserRole.MEMBRO)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Entrar na igreja", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("Cadastrar nova igreja", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Ao criar uma igreja, você se torna automaticamente o Administrador responsável.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = nomeNovaIgreja,
                            onValueChange = { nomeNovaIgreja = it },
                            label = { Text("Nome da igreja") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cidadeNovaIgreja,
                            onValueChange = { cidadeNovaIgreja = it },
                            label = { Text("Cidade / Estado") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (nomeNovaIgreja.isNotBlank()) {
                                    val codigoGerado = "EKK-${(1000..9999).random()}"
                                    onIgrejaDefinida(nomeNovaIgreja.trim(), cidadeNovaIgreja.ifBlank { "Brasil" }, codigoGerado, UserRole.ADMIN)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Criar igreja como Admin", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        TextButton(onClick = onSair, modifier = Modifier.fillMaxWidth()) {
            Text("Sair da conta", color = MaterialTheme.colorScheme.error)
        }
    }
}