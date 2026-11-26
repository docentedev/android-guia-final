package com.viajando.app.features.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viajando.app.features.login.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Orquesta la pantalla de Login: recibe eventos de la UI, llama al repositorio
 * y publica estado + eventos de navegación.
 *
 * @HiltViewModel permite que Hilt inyecte AuthRepository automáticamente.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // _uiState es privado: solo el ViewModel puede escribir. La UI recibe un StateFlow
    // de solo lectura, por lo que no puede alterar el estado directamente.
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // La navegación es un EVENTO, no un estado: con replay = 1 la pantalla que se
    // suscribe justo después del éxito no pierde la señal (rotación incluida).
    private val _loginSuccess = MutableSharedFlow<Unit>(replay = 1)
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    /** Cada escritura limpia el error anterior para que no quede un mensaje viejo. */
    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    /** Ejecuta el login una sola vez mientras no haya otra petición en curso. */
    fun login() {
        if (_uiState.value.isLoading) return
        // viewModelScope se cancela solo al destruir el ViewModel: no fugas de corrutinas.
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.login(
                username = _uiState.value.username.trim(),
                password = _uiState.value.password
            )

            // fold separa el camino correcto del fallo sin lanzar excepciones.
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                    _loginSuccess.emit(Unit)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo iniciar sesión"
                        )
                    }
                }
            )
        }
    }
}
