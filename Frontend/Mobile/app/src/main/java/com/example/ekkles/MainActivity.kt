package com.example.ekkles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ekkles.core.network.RetrofitClient
import com.example.ekkles.core.storage.SessionManager
import com.example.ekkles.feature.auth.AuthScreen
import com.example.ekkles.feature.auth.AuthViewModel
import com.example.ekkles.feature.main.MainAppScreen
import com.example.ekkles.feature.main.UserRole
import com.example.ekkles.ui.theme.AppAccent
import com.example.ekkles.ui.theme.AppThemeMode
import com.example.ekkles.ui.theme.EKKLESTheme

enum class AppRoute {
    ONBOARDING,
    AUTH,
    SEM_IGREJA,
    MAIN_APP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val sessionManager = remember { SessionManager(context) }
            val api = remember { RetrofitClient.create() }
            val authViewModel = remember { AuthViewModel(api, sessionManager) }

            var themeMode by remember { mutableStateOf(AppThemeMode.ESCURO) }
            var accent by remember { mutableStateOf(AppAccent.INDIGO) }

            var rotaAtual by remember { mutableStateOf(AppRoute.ONBOARDING) }

            // Estado da sessão do usuário autenticado
            var nomeUsuario by remember { mutableStateOf("") }
            var telefoneUsuario by remember { mutableStateOf("") }
            var nomeIgreja by remember { mutableStateOf("") }
            var codigoConvite by remember { mutableStateOf("EKK-2026") }
            var roleUsuario by remember { mutableStateOf(UserRole.MEMBRO) }

            EKKLESTheme(
                themeMode = themeMode,
                accent = accent
            ) {
                when (rotaAtual) {
                    AppRoute.ONBOARDING -> {
                        OnboardingFlowScreen(
                            onContinuar = { rotaAtual = AppRoute.AUTH }
                        )
                    }

                    AppRoute.AUTH -> {
                        AuthScreen(
                            viewModel = authViewModel,
                            onAuthSuccess = { dados ->
                                nomeUsuario = dados.nome ?: "Membro"
                                telefoneUsuario = dados.telefone ?: ""

                                roleUsuario = when (dados.perfil?.uppercase()) {
                                    "ADMIN" -> UserRole.ADMIN
                                    "LIDER" -> UserRole.LIDER
                                    else -> UserRole.MEMBRO
                                }

                                if (dados.igrejaId != null && !dados.igrejaNome.isNullOrBlank()) {
                                    nomeIgreja = dados.igrejaNome
                                    codigoConvite = dados.codigoConvite ?: "EKK-2026"
                                    rotaAtual = AppRoute.MAIN_APP
                                } else {
                                    rotaAtual = AppRoute.SEM_IGREJA
                                }
                            }
                        )
                    }

                    AppRoute.SEM_IGREJA -> {
                        SemIgrejaFlowScreen(
                            nomeUsuario = nomeUsuario,
                            onEntrarComCodigo = { codigo ->
                                nomeIgreja = "Igreja Comunidade Viva"
                                codigoConvite = codigo.uppercase()
                                roleUsuario = UserRole.MEMBRO
                                rotaAtual = AppRoute.MAIN_APP
                            },
                            onCriarIgreja = { igrejaCriada ->
                                nomeIgreja = igrejaCriada
                                codigoConvite = "EKK-${(1000..9999).random()}"
                                roleUsuario = UserRole.ADMIN
                                rotaAtual = AppRoute.MAIN_APP
                            }
                        )
                    }

                    AppRoute.MAIN_APP -> {
                        MainAppScreen(
                            nomeUsuario = nomeUsuario,
                            telefoneUsuario = telefoneUsuario,
                            nomeIgreja = nomeIgreja,
                            codigoConvite = codigoConvite,
                            roleInicial = roleUsuario,
                            themeMode = themeMode,
                            accent = accent,
                            onChangeTheme = { themeMode = it },
                            onChangeAccent = { accent = it },
                            onSair = {
                                nomeUsuario = ""
                                nomeIgreja = ""
                                rotaAtual = AppRoute.AUTH
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingFlowScreen(onContinuar: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "EKKLES",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Organize departamentos, eventos e membros da sua igreja em um só lugar.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onContinuar,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Começar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SemIgrejaFlowScreen(
    nomeUsuario: String,
    onEntrarComCodigo: (String) -> Unit,
    onCriarIgreja: (String) -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var novaIgreja by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Bem-vindo, $nomeUsuario!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Entre em uma igreja existente ou cadastre a sua.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código de convite (ex: EKK-2026)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { if (codigo.isNotBlank()) onEntrarComCodigo(codigo) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Entrar na Igreja")
            }

            Spacer(modifier = Modifier.height(28.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = novaIgreja,
                onValueChange = { novaIgreja = it },
                label = { Text("Nome da nova igreja") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = { if (novaIgreja.isNotBlank()) onCriarIgreja(novaIgreja) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Criar Nova Igreja (Admin)")
            }
        }
    }
}