package com.example.qrcontrol


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.qrcontrol.ui.home.HomeScreen
import com.example.qrcontrol.ui.login.LoginScreen
import com.example.qrcontrol.ui.login.LoginViewModel
import com.example.qrcontrol.ui.scanner.ScannerRoute
import com.example.qrcontrol.ui.scanner.ScannerViewModel
import com.example.qrcontrol.ui.theme.QRControlTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT,
            ),
        )

        setContent {
            val loginViewModel: LoginViewModel = viewModel()
            val scannerViewModel: ScannerViewModel = viewModel()
            var mostrarLogin by rememberSaveable { mutableStateOf(value = false) }

            QRControlTheme(
                darkTheme = true,
                dynamicColor = false,
            ) {
                when {
                    // La pantalla principal solo muestra el acceso cuando el usuario pulsa el icono.
                    !mostrarLogin -> {
                        HomeScreen {
                            mostrarLogin = true
                        }
                    }

                    // LoginScreen valida las credenciales y actualiza sesionIniciada en LoginViewModel.
                    !loginViewModel.uiState.sesionIniciada -> {
                        LoginScreen(viewModel = loginViewModel)
                    }

                    // Una sesión válida permite acceder al escáner ya implementado.
                    else -> {
                        ScannerRoute(
                            usuario = loginViewModel.uiState.usuario,
                            viewModel = scannerViewModel,
                        ) {
                            scannerViewModel.limpiarResultado()
                            mostrarLogin = false
                        }
                    }
                }
            }
        }
    }
}
