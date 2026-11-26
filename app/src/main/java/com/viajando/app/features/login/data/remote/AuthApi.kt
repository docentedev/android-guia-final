package com.viajando.app.features.login.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Contrato HTTP del login. Retrofit genera la implementación.
 *
 * @POST("auth/login") se combina con el baseUrl de NetworkModule:
 * https://app.claudioviajando.com/api/auth/login
 * suspend permite llamarlo sin bloquear el hilo principal.
 */
interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}
