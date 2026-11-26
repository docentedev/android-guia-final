package com.viajando.app.core.network

import com.viajando.app.features.login.data.remote.AuthApi
import com.viajando.app.features.main.data.remote.UserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

/**
 * Configuración de red compartida por todas las features.
 *
 * Aquí se construyen (una sola vez, como @Singleton) el OkHttpClient, Retrofit
 * y las interfaces API. Las features solo inyectan AuthApi/UserApi.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Cliente HTTP con el interceptor de autenticación ya registrado. */
    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        // Para debug: .addInterceptor(HttpLoggingInterceptor().apply {
        //     level = HttpLoggingInterceptor.Level.BODY
        // })
        .build()

    /** Retrofit apunta a la API y usa kotlinx.serialization para convertir JSON. */
    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        val json = Json {
            // El backend puede añadir campos: no queremos que reviente el parseo.
            ignoreUnknownKeys = true
            // Un null en un campo no nullable se convierte al valor por defecto del DTO.
            coerceInputValues = true
        }
        return Retrofit.Builder()
            // La barra final es obligatoria: "auth/login" → /api/auth/login.
            .baseUrl("https://app.claudioviajando.com/api/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    /** Retrofit crea la implementación de la interfaz en tiempo de ejecución. */
    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    /** La misma instancia de Retrofit sirve para el endpoint autenticado del Home. */
    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)
}
