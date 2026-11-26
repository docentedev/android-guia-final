package com.viajando.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.viajando.app.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint

/**
 * Única Activity de la app: no usa layout XML, todo se dibuja con Compose.
 *
 * @AndroidEntryPoint permite que Hilt inyecte dependencias aquí y en los
 * composables que cuelgan de esta Activity (por ejemplo, los ViewModels).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent reemplaza el setContentView() clásico: monta el árbol Compose.
        setContent {
            // MaterialTheme aplica el sistema de tema/color/tipografía de Material 3.
            // El tema XML usa NoActionBar para que Compose dibuje la única barra.
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // AppNavigation elige Login u Home según la sesión persistida.
                    AppNavigation()
                }
            }
        }
    }
}
