package com.viajando.app.features.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Home: muestra el saludo, el perfil traído de /users/me y el botón de logout.
 * La pantalla no llama a Retrofit: solo observa los StateFlow del ViewModel.
 */
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Se copian a variables locales para que Kotlin pueda hacer smart cast en el when.
    val error = uiState.errorMessage
    val profile = uiState.profile

    // Al entrar al Home se dispara una única carga del perfil.
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // El logout es un evento del ViewModel; aquí se traduce a navegación.
    LaunchedEffect(Unit) {
        viewModel.loggedOut.collect { onLogout() }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sesión iniciada",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(text = "Bienvenido, $username")

            Spacer(Modifier.height(24.dp))

            // Tres estados mutuamente excluyentes: cargando, error o contenido.
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = viewModel::loadProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reintentar")
                    }
                }

                profile != null -> {
                    Text(text = "Nombre: ${profile.nombre} ${profile.apellido}")
                    Text(text = "Usuario: @${profile.username}")
                    Text(text = "Email: ${profile.email}")
                    // El API devuelve telefono: null; en la UI se muestra un guion.
                    Text(text = "Teléfono: ${profile.telefono ?: "—"}")
                    Text(text = "Roles: ${profile.roles.joinToString()}")
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = viewModel::logout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}
