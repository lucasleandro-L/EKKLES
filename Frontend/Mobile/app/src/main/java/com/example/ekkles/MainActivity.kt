package com.example.ekkles

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.ekkles.core.network.RetrofitClient
import com.example.ekkles.core.storage.SessionManager
import com.example.ekkles.feature.auth.AuthViewModel
import com.example.ekkles.feature.auth.LoginScreen
import com.example.ekkles.ui.theme.EKKLESTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EKKLESTheme {
                val sessionManager = remember { SessionManager(applicationContext) }
                val apiService = remember { RetrofitClient.create { sessionManager.getToken() } }
                val authViewModel = remember { AuthViewModel(apiService, sessionManager) }

                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSucesso = { dados ->
                        val destino = if (dados.igrejaId != null) {
                            "Bem-vindo à ${dados.igrejaNome}!"
                        } else {
                            "Login OK! Próximo passo: Criar ou Entrar em uma Igreja."
                        }
                        Toast.makeText(this, destino, Toast.LENGTH_LONG).show()
                    },
                    onIrParaCadastro = {
                        Toast.makeText(this, "Abrindo tela de cadastro...", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}