package com.viajando.app.core.di

import com.viajando.app.features.login.data.repository.AuthRepositoryImpl
import com.viajando.app.features.login.domain.AuthRepository
import com.viajando.app.features.main.data.repository.UserRepositoryImpl
import com.viajando.app.features.main.domain.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt que conecta los contratos de `domain` con sus implementaciones de `data`.
 *
 * @Binds indica: "cuando se pida la interfaz, entrega esta implementación".
 * @InstallIn(SingletonComponent::class) hace que los bindings vivan toda la app;
 * @Singleton evita crear una nueva instancia del repositorio en cada inyección.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /** Login: la UI y el ViewModel dependen solo de AuthRepository, nunca de Retrofit. */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    /** Home: lo mismo para la obtención del perfil desde /users/me. */
    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
