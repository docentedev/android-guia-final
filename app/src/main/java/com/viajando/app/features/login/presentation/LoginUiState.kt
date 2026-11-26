package com.viajando.app.features.login.presentation

/**
 * Foto inmutable del estado de la pantalla de Login.
 *
 * El ViewModel nunca muta esta instancia: crea una copia con copy() en cada
 * evento. La UI solo lee estos valores y se redibuja cuando cambian.
 * `errorMessage == null` significa que no hay error que mostrar.
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
