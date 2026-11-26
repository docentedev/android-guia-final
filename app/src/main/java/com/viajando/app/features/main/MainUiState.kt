package com.viajando.app.features.main

import com.viajando.app.features.main.domain.UserProfile

/**
 * Estado de la pantalla Home.
 *
 * `profile` es null hasta que llega /users/me, `isLoading` controla el spinner
 * y `errorMessage` muestra el fallo con botón de reintento. Son inmutables:
 * el ViewModel crea copias con copy() en cada cambio.
 */
data class MainUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
