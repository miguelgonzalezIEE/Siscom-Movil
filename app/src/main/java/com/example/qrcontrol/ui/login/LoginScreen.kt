package com.example.qrcontrol.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qrcontrol.ui.theme.*
import com.example.qrcontrol.ui.components.*


/**
 * Renderiza la pantalla de acceso y conecta los eventos de la interfaz con [LoginViewModel].
 *
 * La función no contiene reglas de autenticación; solo observa [LoginViewModel.uiState] y
 * delega cada acción al ViewModel para mantener la separación MVVM.
 */
@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    val uiState = viewModel.uiState
    LoginContent(
        uiState = uiState,
        onUsuarioChange = viewModel::actualizarUsuario,
        onContrasenaChange = viewModel::actualizarContrasena,
        onMantenerSesionChange = viewModel::actualizarMantenerSesion,
        onAlternarVisibilidad = viewModel::alternarVisibilidadContrasena,
        onIniciarSesion = viewModel::iniciarSesion,
    )
}

/**
 * Construye el contenido visual del formulario a partir de un estado inmutable.
 *
 * Separarlo de [LoginScreen] permite previsualizarlo y probarlo sin crear un ViewModel.
 */
@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onUsuarioChange: (String) -> Unit,
    onContrasenaChange: (String) -> Unit,
    onMantenerSesionChange: (Boolean) -> Unit,
    onAlternarVisibilidad: () -> Unit,
    onIniciarSesion: () -> Unit,
) {
    MainBoxScreen {
        Card(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = SiscomCard,
            ),
            border = BorderStroke(
                width = 1.dp,
                color = SiscomBorder,
            ),
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 28.dp,
                    vertical = 24.dp,
                ),
            ) {
                // Badge visual que conserva la referencia al acceso de escritorio.
                /*Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                color = SiscomIconBackground,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .border(
                                width = 1.dp,
                                color = SiscomBorder,
                                shape = RoundedCornerShape(10.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DesktopWindows,
                            contentDescription = "Acceso de escritorio",
                            tint = SiscomPrimaryText,
                        )
                    }
                }*/

                Spacer(modifier = Modifier.height(14.dp))

                // Encabezado principal.
                Text(
                    text = "Welcome",
                    color = SiscomPrimaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Sign in",
                    color = SiscomPrimaryText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Enter your institutional credentials to continue.",
                    color = SiscomSecondaryText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Campo de usuario/correo.
                FormLabel(text = "Email address")
                Spacer(modifier = Modifier.height(8.dp))
                LoginTextField(
                    value = uiState.usuario,
                    onValueChange = onUsuarioChange,
                    placeholder = "name@example.com",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                        )
                    },
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Campo de contraseña con un control para revelar temporalmente el texto.
                FormLabel(text = "Password")
                Spacer(modifier = Modifier.height(8.dp))
                LoginTextField(
                    value = uiState.contrasena,
                    onValueChange = onContrasenaChange,
                    placeholder = "Enter your password",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onAlternarVisibilidad,
                        ) {
                            Icon(
                                imageVector = if (uiState.contrasenaVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = if (uiState.contrasenaVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                },
                            )
                        }
                    },
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    visualTransformation = if (uiState.contrasenaVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Esta preferencia permanece en el estado de UI hasta conectar persistencia real.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = uiState.mantenerSesion,
                        onCheckedChange = onMantenerSesionChange,
                        colors = CheckboxDefaults.colors(
                            checkedColor = SiscomAccent,
                            uncheckedColor = SiscomBorder,
                            checkmarkColor = SiscomPrimaryText,
                        ),
                    )
                    Text(
                        text = "Keep me signed in",
                        color = SiscomPrimaryText,
                        fontSize = 14.sp,
                    )
                }

                if (uiState.mensajeError.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = uiState.mensajeError,
                        color = Color(0xFFFFB4AB),
                        fontSize = 13.sp,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botón delineado para reproducir el estilo de la referencia.
                OutLinedButton(
                    text = "Sign in  →",
                    onClick = onIniciarSesion,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(
                    thickness = 1.dp,
                    color = SiscomBorder,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Access is restricted to authorized staff of the Instituto Estatal Electoral de Baja California Sur.",
                    modifier = Modifier.fillMaxWidth(),
                    color = SiscomPrimaryText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }


/**
 * Vista previa sin dependencias de navegación ni autenticación real.
 */
@AppPreview
@Composable
private fun LoginScreenPreview() {
    QRControlTheme(
        darkTheme = true,
        dynamicColor = false,
    ) {
        LoginContent(
            uiState = LoginUiState(),
            onUsuarioChange = {},
            onContrasenaChange = {},
            onMantenerSesionChange = {},
            onAlternarVisibilidad = {},
        ) {}
    }
}
