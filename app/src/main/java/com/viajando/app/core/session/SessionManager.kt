package com.viajando.app.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

// Delegado top-level: una única instancia de DataStore para toda la app,
// compartida aunque se rote la pantalla o se reinicie el proceso.
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/** Sesión mínima persistida: token de acceso y nombre de usuario. */
data class Session(
    val token: String,
    val username: String
)

/**
 * Dueño de la sesión persistente.
 *
 * DataStore guarda los datos en disco; `cachedToken` es una copia en memoria
 * para que AuthInterceptor pueda leer el token SIN runBlocking en el hilo de red.
 */
@Singleton
class SessionManager @Inject constructor(
    // @param:ApplicationContext evita el aviso de destino de anotación en Kotlin 2.3.
    @param:ApplicationContext private val context: Context
) {
    private val dataStore = context.sessionDataStore
    private val tokenKey = stringPreferencesKey("access_token")
    private val usernameKey = stringPreferencesKey("username")

    // Copia en memoria para que el interceptor de OkHttp no tenga que hacer runBlocking.
    @Volatile
    private var cachedToken: String? = null

    /** @Volatile + lectura directa: cualquier hilo ve el valor más reciente. */
    fun currentToken(): String? = cachedToken

    // El Flow emite cada cambio del DataStore; onEach mantiene la copia en memoria
    // sincronizada también al arrancar, cuando AppNavigation lee session.first().
    val session: Flow<Session> = dataStore.data
        .map { prefs ->
            Session(
                token = prefs[tokenKey].orEmpty(),
                username = prefs[usernameKey].orEmpty()
            )
        }
        .onEach { cachedToken = it.token.takeIf { token -> token.isNotBlank() } }

    /** Persiste el token y el username tras un login correcto. */
    suspend fun save(token: String, username: String) {
        cachedToken = token // disponible de inmediato para la primera petición autenticada
        dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[usernameKey] = username
        }
    }

    /** Borra la sesión al cerrar sesión; el interceptor deja de enviar el Bearer. */
    suspend fun clear() {
        cachedToken = null
        dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(usernameKey)
        }
    }
}
