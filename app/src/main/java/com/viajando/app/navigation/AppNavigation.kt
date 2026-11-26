package com.viajando.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.viajando.app.features.login.presentation.LoginScreen
import com.viajando.app.features.main.MainScreen
import kotlinx.coroutines.flow.first

/**
 * Grafo de navegación de la app.
 *
 * Decide la pantalla inicial según la sesión guardada y conecta las pantallas
 * con las acciones de login/logout. Es el único lugar que conoce ambas features.
 */
@Composable
fun AppNavigation(
    viewModel: SessionViewModel = hiltViewModel()
) {
    val navController = rememberNavController()

    // null = todavía no sabemos si hay sesión; mientras tanto se muestra un spinner.
    var startDestination by remember { mutableStateOf<String?>(null) }

    // Decidimos la pantalla inicial leyendo el token guardado.
    // first() toma el valor actual del DataStore; además sincroniza el cachedToken
    // del SessionManager antes de que se muestre el Home.
    LaunchedEffect(Unit) {
        val session = viewModel.sessionManager.session.first()
        startDestination = if (session.token.isNotBlank()) "home" else "login"
    }

    val destination = startDestination
    if (destination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        // No montamos el NavHost hasta conocer el destino: evita parpadear Login.
        return
    }

    NavHost(navController = navController, startDestination = destination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        // El usuario no puede volver al login con "atrás"
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            MainScreen(
                onLogout = {
                    // Igual al salir: se limpia la pila para que "atrás" no vuelva al Home.
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
