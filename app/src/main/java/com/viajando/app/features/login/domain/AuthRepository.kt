package com.viajando.app.features.login.domain

/**
 * Contrato de negocio para iniciar sesión.
 *
 * Está en `domain` a propósito: no importa Retrofit, Hilt ni Compose.
 * El ViewModel depende de esta interfaz, no de su implementación, lo que
 * permite sustituirla por un fake en los tests.
 */
interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
}
