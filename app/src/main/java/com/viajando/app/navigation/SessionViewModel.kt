package com.viajando.app.navigation

import androidx.lifecycle.ViewModel
import com.viajando.app.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Puente entre Hilt y AppNavigation.
 *
 * No guarda estado propio: expone SessionManager para que el grafo lea la
 * sesión persistida y elija el destino inicial. Así la lógica de sesión sigue
 * viviendo en una sola clase (SessionManager).
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    // public porque AppNavigation necesita leer sessionManager.session.first().
    val sessionManager: SessionManager
) : ViewModel()
