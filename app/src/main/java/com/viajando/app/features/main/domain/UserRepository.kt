package com.viajando.app.features.main.domain

/**
 * Contrato para obtener el perfil del usuario autenticado.
 *
 * Al estar en `domain`, el ViewModel no sabe si los datos vienen de Retrofit,
 * de una caché o de un fake en los tests.
 */
interface UserRepository {
    suspend fun getMe(): Result<UserProfile>
}
