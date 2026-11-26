package com.viajando.app.features.login.data.repository

import com.viajando.app.core.session.SessionManager
import com.viajando.app.features.login.data.remote.AuthApi
import com.viajando.app.features.login.data.remote.LoginRequest
import com.viajando.app.features.login.domain.AuthRepository
import com.viajando.app.features.login.domain.User
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio de login.
 *
 * Es el único lugar que conoce a la vez el API remoto y la sesión local:
 * llama a Retrofit, persiste el token y devuelve un modelo de dominio.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    // runCatching convierte cualquier excepción (red, 401, parseo) en Result,
    // para que el ViewModel no tenga que perseguir try/catch.
    override suspend fun login(username: String, password: String): Result<User> = runCatching {
        val response = authApi.login(LoginRequest(username, password))

        // Guardamos la sesión ANTES de devolver el resultado: así la navegación
        // a Main nunca ocurre sin token persistido.
        sessionManager.save(response.accessToken, response.user.username)

        // El DTO se queda aquí; hacia arriba solo viaja el modelo limpio User.
        User(
            id = response.user.id,
            username = response.user.username,
            email = response.user.email,
            nombre = response.user.nombre,
            apellido = response.user.apellido,
            roles = response.user.roles
        )
    }
}
