package com.viajando.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de la aplicación.
 *
 * @HiltAndroidApp le dice a Hilt que genere el contenedor de dependencias raíz y lo
 * mantenga vivo mientras la app está activa. Gracias a esto se pueden inyectar
 * dependencias en MainActivity (@AndroidEntryPoint) y en los ViewModels (@HiltViewModel).
 */
@HiltAndroidApp
class AppApplication : Application()
