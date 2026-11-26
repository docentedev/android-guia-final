package com.viajando.app.features.login.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Pantalla de Login: solo dibuja y reenvía eventos al ViewModel.
 *
 * hiltViewModel() entrega el LoginViewModel ya inyectado; la pantalla no crea
 * dependencias ni contiene lógica de red.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    // collectAsStateWithLifecycle pausa la recolección cuando la UI no está activa.
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // TextFieldState es el estado moderno de Compose para campos de texto.
    // OutlinedSecureTextField lo exige (en lugar de PasswordVisualTransformation).
    val passwordFieldState = rememberTextFieldState()

    // snapshotFlow traduce los cambios del campo de password a eventos del ViewModel.
    LaunchedEffect(Unit) {
        snapshotFlow { passwordFieldState.text.toString() }
            .collect { viewModel.onPasswordChanged(it) }
    }

    // La navegación se escucha aquí: el ViewModel emite una señal y la UI la ejecuta.
    LaunchedEffect(Unit) {
        viewModel.loginSuccess.collect { onLoginSuccess() }
    }

    Scaffold { padding -> // Scaffold respeta barras del sistema y el padding del tema.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(16.dp))

            // Usuario: campo normal enlazado directamente al UiState.
            OutlinedTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChanged,
                label = { Text("Usuario o correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Contraseña: campo seguro, su texto se sincroniza arriba con snapshotFlow.
            OutlinedSecureTextField(
                state = passwordFieldState,
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = viewModel::login,
                // Se deshabilita mientras se está ingresando o falta algún dato.
                enabled = !state.isLoading &&
                    state.username.isNotBlank() &&
                    state.password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Ingresando..." else "Iniciar sesión")
            }

            // El error se muestra solo cuando el ViewModel lo pone en el estado.
            state.errorMessage?.let { message ->
                Spacer(Modifier.height(8.dp))
                Text(text = message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
