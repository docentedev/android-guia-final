package com.viajando.app.features.login.domain

/**
 * Modelo de dominio del usuario que hace login.
 *
 * No tiene anotaciones de serialización: es el resultado de mapear UserDto.
 * Así un cambio en el JSON del backend no se propaga a la UI.
 */
data class User(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    val roles: List<String>
)
