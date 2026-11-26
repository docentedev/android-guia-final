package com.viajando.app.features.login.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Respuesta del login, tal como viene del API (DTO = Data Transfer Object).
 *
 * @SerialName traduce los campos snake_case del backend a nombres Kotlin.
 * Este DTO no sale de la capa data: AuthRepositoryImpl lo convierte al modelo
 * de dominio User antes de devolverlo al ViewModel.
 */
@Serializable
data class LoginResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Long,
    val user: UserDto
)

/** Datos del usuario que llegan anidados dentro de la respuesta del login. */
@Serializable
data class UserDto(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    @SerialName("fecha_nacimiento") val fechaNacimiento: String? = null,
    val telefono: String? = null,
    val roles: List<String> = emptyList()
)
