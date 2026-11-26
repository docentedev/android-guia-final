package com.viajando.app.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viajando.app.core.session.SessionManager
import com.viajando.app.features.main.domain.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel del Home: expone el nombre de la sesión, carga el perfil desde
 * /users/me y gestiona el cierre de sesión.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    // El username viene de DataStore; stateIn lo convierte en StateFlow y
    // deja de escuchar a los 5 s de no tener suscriptores (ahorro de recursos).
    val username: StateFlow<String> = sessionManager.session
        .map { it.username }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Evento de navegación: la pantalla lo recibe y vuelve al Login.
    private val _loggedOut = MutableSharedFlow<Unit>()
    val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

    /** Pide el perfil al repositorio; el interceptor añade el token automáticamente. */
    fun loadProfile() {
        // Evita peticiones duplicadas si el usuario pulsa Reintentar muy rápido.
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            userRepository.getMe().fold(
                onSuccess = { profile ->
                    _uiState.update { it.copy(isLoading = false, profile = profile) }
                },
                onFailure = { error ->
                    // Se muestra un mensaje legible; nunca el stacktrace de Retrofit.
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar el perfil"
                        )
                    }
                }
            )
        }
    }

    /** Borra la sesión persistida y avisa a la UI para que navegue al Login. */
    fun logout() {
        viewModelScope.launch {
            sessionManager.clear()
            _loggedOut.emit(Unit)
        }
    }
}
