package com.viajando.app.features.main.data.remote

import retrofit2.http.GET

/**
 * Contrato HTTP del perfil autenticado.
 *
 * Con baseUrl = https://app.claudioviajando.com/api/, "users/me" resuelve a
 * https://app.claudioviajando.com/api/users/me
 *
 * OJO: aquí NO se pone la cabecera Authorization. La añade AuthInterceptor
 * para todas las peticiones cuando hay sesión guardada.
 */
interface UserApi {
    @GET("users/me")
    suspend fun getMe(): UserMeResponse
}
