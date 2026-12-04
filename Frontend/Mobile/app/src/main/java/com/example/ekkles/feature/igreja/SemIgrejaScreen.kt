package com.example.ekkles.feature.igreja

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ekkles.core.network.EkklesApiService
import com.example.ekkles.data.dto.CriarIgrejaRequest
import com.example.ekkles.data.dto.EntrarIgrejaRequest
import com.example.ekkles.data.dto.IgrejaResponse
import kotlinx.coroutines.launch

@Composable
fun SemIgrejaScreen(
    usuarioId: Long?,
    nomeUsuario: String,
    telefonePadrao: String,
    apiService: EkklesApiService,
    onIgrejaVinculada: (IgrejaResponse, isAdmin: Boolean) -> Unit,
    onSair: () -> Unit
) {
    var abaSelecionada by remember { mutableIntStateOf(0) } // 0 = Entrar com código, 1 = Criar igreja
    var codigoConvite by remember { mutableStateOf("") }
    var nomeIgreja by remember { mutableStateOf("") }
    var cidadeEstado by remember { mutableStateOf("") }
    var adminTelefone by remember { mutableStateOf(telefonePadrao) }

    var carregando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Olá, $nomeUsuario",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = onSair) {
                    Text("Sair", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Conecte-se à sua igreja",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Você ainda não está vinculado a nenhuma comunidade. Entre com um código de convite ou cadastre sua igreja.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = abaSelecionada == 0,
                    onClick = { abaSelecionada = 0; erro = null },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Tenho um código", fontWeight = FontWeight.SemiBold)
                }
                SegmentedButton(
                    selected = abaSelecionada == 1,
                    onClick = { abaSelecionada = 1; erro = null },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Criar nova igreja", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (abaSelecionada == 0) {
                        Text(
                            text = "Entrar como Membro",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Peça o código de convite ao administrador ou líder da sua igreja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = codigoConvite,
                            onValueChange = { codigoConvite = it.uppercase(); erro = null },
                            label = { Text("Código de Convite") },
                            placeholder = { Text("Ex.: EKK-2026") },
                            leadingIcon = { Icon(Icons.Rounded.VpnKey, null) },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (codigoConvite.isBlank()) {
                                    erro = "Informe o código de convite."
                                    return@Button
                                }
                                scope.launch {
                                    carregando = true
                                    erro = null
                                    try {
                                        val res = apiService.entrarIgreja(
                                            EntrarIgrejaRequest(
                                                codigoConvite = codigoConvite.trim(),
                                                usuarioId = usuarioId
                                            )
                                        )
                                        if (res.isSuccessful && res.body() != null) {
                                            onIgrejaVinculada(res.body()!!, false)
                                        } else {
                                            val detalheErro = res.errorBody()?.string().orEmpty()
                                            erro = if (detalheErro.isNotBlank()) {
                                                "Erro (${res.code()}): $detalheErro"
                                            } else {
                                                "Código inválido ou não encontrado (${res.code()})."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        erro = "Erro de rede: ${e.localizedMessage}"
                                    } finally {
                                        carregando = false
                                    }
                                }
                            },
                            enabled = !carregando,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Entrar na Igreja", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "Cadastrar Nova Igreja",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Você será definido como Administrador titular usando seu telefone como chave única.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = nomeIgreja,
                            onValueChange = { nomeIgreja = it; erro = null },
                            label = { Text("Nome da Igreja") },
                            leadingIcon = { Icon(Icons.Rounded.Church, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = cidadeEstado,
                            onValueChange = { cidadeEstado = it; erro = null },
                            label = { Text("Cidade / Estado") },
                            placeholder = { Text("Ex.: Recife - PE") },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = adminTelefone,
                            onValueChange = { adminTelefone = it; erro = null },
                            label = { Text("Telefone do Admin Titular") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (nomeIgreja.isBlank() || adminTelefone.isBlank()) {
                                    erro = "Preencha o nome da igreja e o telefone do administrador."
                                    return@Button
                                }
                                scope.launch {
                                    carregando = true
                                    erro = null
                                    try {
                                        val res = apiService.criarIgreja(
                                            CriarIgrejaRequest(
                                                nomeIgreja = nomeIgreja.trim(),
                                                cidadeEstado = cidadeEstado.trim(),
                                                nomeAdmin = nomeUsuario.trim(),
                                                telefoneAdmin = adminTelefone.trim()
                                            )
                                        )
                                        if (res.isSuccessful && res.body() != null) {
                                            onIgrejaVinculada(res.body()!!, true)
                                        } else {
                                            val detalheErro = res.errorBody()?.string().orEmpty()
                                            erro = if (detalheErro.isNotBlank()) {
                                                "Erro (${res.code()}): $detalheErro"
                                            } else {
                                                "Não foi possível criar a igreja (${res.code()})."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        erro = "Erro de rede: ${e.localizedMessage}"
                                    } finally {
                                        carregando = false
                                    }
                                }
                            },
                            enabled = !carregando,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Criar Igreja e Gerar Código", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (erro != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = erro!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}