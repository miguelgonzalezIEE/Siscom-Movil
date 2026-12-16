package com.example.qrcontrol.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Estado inmutable que la pantalla de acceso necesita para renderizarse.
 *
 * Mantener el estado agrupado permite que la vista se limite a mostrar datos y
 * enviar eventos, mientras que las reglas de negocio permanecen en el ViewModel.
 */
data class LoginUiState(
    val usuario: String = "",
    val contrasena: String = "",
    val mantenerSesion: Boolean = false,
    val contrasenaVisible: Boolean = false,
    val sesionIniciada: Boolean = false,
    val mensajeError: String = "",
)

/**
 * Gestiona el estado y las acciones de autenticación de la pantalla de acceso.
 *
 * Las credenciales estáticas se conservan solo como demostración. Al integrar una
 * API, [iniciarSesion] debe delegar la validación a un repositorio y exponer sus
 * estados de carga o error mediante [uiState].
 */
class LoginViewModel : ViewModel() {

    /**
     * Fuente única de estado observada por la interfaz Compose.
     */
    var uiState by mutableStateOf(LoginUiState())
        private set

    /**
     * Actualiza el usuario o correo y borra un error anterior al volver a escribir.
     */
    fun actualizarUsuario(nuevoUsuario: String) {
        uiState = uiState.copy(
            usuario = nuevoUsuario,
            mensajeError = "",
        )
    }

    /**
     * Actualiza la contraseña y borra un error anterior al volver a escribir.
     */
    fun actualizarContrasena(nuevaContrasena: String) {
        uiState = uiState.copy(
            contrasena = nuevaContrasena,
            mensajeError = "",
        )
    }

    /**
     * Cambia la preferencia visual de mantener la sesión.
     *
     * La persistencia de esta opción debe implementarse después en un repositorio
     * seguro; por ahora solo se conserva durante la vida del ViewModel.
     */
    fun actualizarMantenerSesion(mantenerSesion: Boolean) {
        uiState = uiState.copy(mantenerSesion = mantenerSesion)
    }

    /**
     * Alterna entre ocultar y mostrar la contraseña ingresada.
     */
    fun alternarVisibilidadContrasena() {
        uiState = uiState.copy(
            contrasenaVisible = !uiState.contrasenaVisible,
        )
    }

    /**
     * Valida las credenciales de demostración y actualiza el estado de la sesión.
     *
     * Sustituir [USUARIO_DEMO] y [CONTRASENA_DEMO] por una llamada a un repositorio
     * cuando el servicio de autenticación esté disponible.
     */
    fun iniciarSesion() {
        val credencialesValidas = (uiState.usuario.trim() == USUARIO_DEMO) &&
            (uiState.contrasena == CONTRASENA_DEMO)

        uiState = if (credencialesValidas) {
            uiState.copy(
                sesionIniciada = true,
                mensajeError = "",
            )
        } else {
            uiState.copy(
                sesionIniciada = false,
                mensajeError = "Usuario o contraseña incorrectos",
            )
        }
    }

    private companion object {
        const val USUARIO_DEMO = "admin"
        const val CONTRASENA_DEMO = "1234"
    }
}
