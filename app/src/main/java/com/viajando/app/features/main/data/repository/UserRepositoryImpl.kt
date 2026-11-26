package com.viajando.app.features.main.data.repository

import com.viajando.app.features.main.data.remote.UserApi
import com.viajando.app.features.main.domain.UserProfile
import com.viajando.app.features.main.domain.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio del perfil.
 *
 * Separa las dos responsabilidades: hablar con el API (data) y entregar un
 * modelo limpio al dominio. No contiene nada de Compose ni de navegación.
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {

    // runCatching transforma errores de red/HTTP/parseo en un Result que el
    // ViewModel puede manejar con fold().
    override suspend fun getMe(): Result<UserProfile> = runCatching {
        // Desenvolvemos el wrapper "item" del JSON y mapeamos solo lo que la UI usa.
        val dto = userApi.getMe().item
        UserProfile(
            id = dto.id,
            username = dto.username,
            email = dto.email,
            nombre = dto.nombre,
            apellido = dto.apellido,
            telefono = dto.telefono,
            roles = dto.roles
        )
    }
}
