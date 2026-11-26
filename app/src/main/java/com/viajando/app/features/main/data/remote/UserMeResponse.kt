package com.viajando.app.features.main.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Envoltorio de la respuesta real del API: { "item": { ... } }.
 * Por eso el DTO raíz tiene una única propiedad llamada item.
 */
@Serializable
data class UserMeResponse(
    val item: UserMeDto
)

/**
 * DTO del usuario devuelto por /users/me.
 *
 * @SerialName mapea los campos snake_case del backend. `telefono` y las fechas
 * son nullables porque el API puede devolver null. Los valores por defecto y
 * ignoreUnknownKeys (NetworkModule) absorben cambios futuros del contrato.
 * Este DTO se convierte a UserProfile dentro de UserRepositoryImpl.
 */
@Serializable
data class UserMeDto(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    @SerialName("fecha_nacimiento") val fechaNacimiento: String? = null,
    val telefono: String? = null,
    val active: Boolean = true,
    @SerialName("deleted_at") val deletedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val roles: List<String> = emptyList()
)
