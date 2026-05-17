package com.convertidorgrados

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.convertidorgrados.ui.screen.MainScreen
import com.convertidorgrados.ui.theme.ConvertidorGradosTheme

/**
 * Actividad principal de la aplicación Convertidor de Grados.
 * Configura el tema Material Design 3 con soporte para modo oscuro/claro
 * y renderiza la pantalla principal con Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConvertidorGradosTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
}
