package com.example.ekkles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.ekkles.core.network.RetrofitClient
import com.example.ekkles.core.session.SessionManager
import com.example.ekkles.feature.igreja.SemIgrejaScreen
import com.example.ekkles.feature.main.MainAppScreen
import com.example.ekkles.ui.theme.EkklesTheme

private enum class AppRoute {
    LOGIN,
    CADASTRO,
    SEM_IGREJA,
    MAIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.create(sessionManager)

        setContent {
            EkklesTheme {
                var token by remember { mutableStateOf(sessionManager.getToken().orEmpty()) }
                var usuarioId by remember { mutableStateOf(sessionManager.getUserId().orEmpty()) }
                var nomeUsuario by remember { mutableStateOf(sessionManager.getUserName().orEmpty()) }
                var telefoneUsuario by remember { mutableStateOf(sessionManager.getUserPhone().orEmpty()) }
                var perfilUsuario by remember { mutableStateOf(sessionManager.getUserRole().orEmpty()) }
                var igrejaId by remember { mutableStateOf(sessionManager.getChurchId()) }
                var igrejaNome by remember { mutableStateOf(sessionManager.getChurchName().orEmpty()) }
                var codigoConvite by remember { mutableStateOf(sessionManager.getInviteCode().orEmpty()) }

                var currentRoute by remember {
                    mutableStateOf(
                        when {
                            token.isBlank() -> AppRoute.LOGIN
                            igrejaId == null || igrejaId == 0L -> AppRoute.SEM_IGREJA
                            else -> AppRoute.MAIN
                        }
                    )
                }

                fun limparSessao() {
                    sessionManager.clear()
                    token = ""
                    usuarioId = ""
                    nomeUsuario = ""
                    telefoneUsuario = ""
                    perfilUsuario = ""
                    igrejaId = null
                    igrejaNome = ""
                    codigoConvite = ""
                    currentRoute = AppRoute.LOGIN
                }

                when (currentRoute) {
                    AppRoute.LOGIN -> {
                        LoginScreen(
                            apiService = apiService,
                            onLoginSuccess = { response ->
                                sessionManager.saveSession(
                                    token = response.token,
                                    userId = response.usuarioId.toString(),
                                    name = response.nome,
                                    phone = response.telefone.orEmpty(),
                                    role = response.perfil,
                                    churchId = response.igrejaId,
                                    churchName = response.igrejaNome.orEmpty(),
                                    inviteCode = response.codigoConvite.orEmpty()
                                )
                                token = response.token
                                usuarioId = response.usuarioId.toString()
                                nomeUsuario = response.nome
                                telefoneUsuario = response.telefone.orEmpty()
                                perfilUsuario = response.perfil
                                igrejaId = response.igrejaId
                                igrejaNome = response.igrejaNome.orEmpty()
                                codigoConvite = response.codigoConvite.orEmpty()

                                currentRoute = if (response.igrejaId != null && response.igrejaId > 0L) {
                                    AppRoute.MAIN
                                } else {
                                    AppRoute.SEM_IGREJA
                                }
                            },
                            onGoToCadastro = {
                                currentRoute = AppRoute.CADASTRO
                            }
                        )
                    }

                    AppRoute.CADASTRO -> {
                        CadastroScreen(
                            apiService = apiService,
                            onCadastroSuccess = { response ->
                                sessionManager.saveSession(
                                    token = response.token,
                                    userId = response.usuarioId.toString(),
                                    name = response.nome,
                                    phone = response.telefone.orEmpty(),
                                    role = response.perfil,
                                    churchId = response.igrejaId,
                                    churchName = response.igrejaNome.orEmpty(),
                                    inviteCode = response.codigoConvite.orEmpty()
                                )
                                token = response.token
                                usuarioId = response.usuarioId.toString()
                                nomeUsuario = response.nome
                                telefoneUsuario = response.telefone.orEmpty()
                                perfilUsuario = response.perfil
                                igrejaId = response.igrejaId
                                igrejaNome = response.igrejaNome.orEmpty()
                                codigoConvite = response.codigoConvite.orEmpty()

                                currentRoute = AppRoute.SEM_IGREJA
                            },
                            onBackToLogin = {
                                currentRoute = AppRoute.LOGIN
                            }
                        )
                    }

                    AppRoute.SEM_IGREJA -> {
                        SemIgrejaScreen(
                            usuarioId = usuarioId.toLongOrNull(),
                            nomeUsuario = nomeUsuario,
                            telefonePadrao = telefoneUsuario,
                            apiService = apiService,
                            onIgrejaVinculada = { igreja, isAdmin ->
                                val novoPerfil = if (isAdmin) "ADMIN" else perfilUsuario.ifBlank { "MEMBRO" }
                                val novoUsuarioId = igreja.adminUsuarioId?.toString() ?: usuarioId

                                sessionManager.saveChurch(
                                    churchId = igreja.id,
                                    churchName = igreja.nomeExibicao(),
                                    inviteCode = igreja.codigoConvite,
                                    role = novoPerfil
                                )

                                usuarioId = novoUsuarioId
                                igrejaId = igreja.id
                                igrejaNome = igreja.nomeExibicao()
                                codigoConvite = igreja.codigoConvite
                                perfilUsuario = novoPerfil
                                currentRoute = AppRoute.MAIN
                            },
                            onSair = { limparSessao() }
                        )
                    }

                    AppRoute.MAIN -> {
                        MainAppScreen(
                            nomeUsuario = nomeUsuario,
                            perfil = perfilUsuario,
                            igrejaNome = igrejaNome,
                            codigoConvite = codigoConvite,
                            onSair = { limparSessao() }
                        )
                    }
                }
            }
        }
    }
}