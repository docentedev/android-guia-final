package com.viajando.app.features.login.data.remote

import kotlinx.serialization.Serializable

/**
 * Cuerpo que se envía al API en el POST /auth/login.
 *
 * Los nombres de las propiedades coinciden con los que espera el backend;
 * de no ser así habría que usar @SerialName como en LoginResponse.
 */
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)
