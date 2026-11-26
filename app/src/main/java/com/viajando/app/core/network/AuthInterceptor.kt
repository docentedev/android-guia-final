package com.viajando.app.core.network

import com.viajando.app.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * Agrega el token a TODAS las peticiones de forma centralizada.
 *
 * Se registra en el OkHttpClient de NetworkModule, así ni AuthApi ni UserApi
 * tienen que escribir la cabecera Authorization. Lee el token de la copia en
 * memoria de SessionManager: hacer runBlocking sobre DataStore aquí bloquearía
 * el hilo de red. Si no hay token (login, app recién instalada), la petición
 * se envía sin cambios.
 */
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.currentToken()
        val request = if (token.isNullOrBlank()) {
            // Sin sesión: se deja pasar la petición tal cual (ej. POST auth/login).
            chain.request()
        } else {
            // Con sesión: se clona la petición y se añade el esquema Bearer.
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        // proceed() es obligatorio: continúa con el siguiente interceptor/red.
        return chain.proceed(request)
    }
}
