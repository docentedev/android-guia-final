package com.viajando.app.features.main.domain

/**
 * Modelo de dominio del perfil que se muestra en el Home.
 *
 * `telefono` se mantiene nullable porque así viene del API; convertirlo en
 * "—" es una decisión de presentación, por eso se hace en MainScreen.
 * No lleva @SerialName ni depende de Retrofit.
 */
data class UserProfile(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    val telefono: String?,
    val roles: List<String>
)
