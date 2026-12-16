package com.example.qrcontrol.ui.scanner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qrcontrol.ui.components.MainBoxScreen
import com.example.qrcontrol.ui.components.OutLinedButton
import com.example.qrcontrol.ui.components.ScannerHeader
import com.example.qrcontrol.ui.components.ScannerPageCard
import com.example.qrcontrol.ui.components.ScannerResult
import com.example.qrcontrol.ui.theme.SiscomSecondaryText

/**
 * Muestra la interfaz del escáner a partir del estado ya preparado.
 *
 * Esta función no depende de ML Kit, permisos ni proveedores de ubicación.
 * Recibe las acciones desde [ScannerRoute], lo que la hace sencilla de
 * previsualizar y probar.
 *
 * @param usuario Nombre de la persona que realiza el escaneo.
 * @param uiState Estado que se muestra en pantalla.
 * @param onAbrirLector Acción que abre el lector QR.
 * @param onCerrarAlertaDuplicado Acción que oculta la alerta de un folio repetido.
 * @param onVerHistorial Acción que abre el historial completo de escaneos.
 * @param onRegresar Acción para volver a la pantalla anterior.
 */
@Composable
fun ScannerScreen(
    usuario: String,
    uiState: ScannerUiState,
    onAbrirLector: () -> Unit,
    onCerrarAlertaDuplicado: () -> Unit,
    onVerHistorial: () -> Unit,
    onRegresar: () -> Unit,
) {
    MainBoxScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 16.dp,
                    vertical = 18.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScannerPageCard(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(),
            ) {
                ScannerHeader(
                    title = "Escáner QR",
                    subtitle = "Usuario: $usuario",
                    onRegresar = onRegresar,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Escanea un código QR para registrar la información del activo y su ubicación.",
                    color = SiscomSecondaryText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutLinedButton(
                    text = when {
                        uiState.lectorAbierto -> "Abriendo lector QR…"
                        uiState.procesandoEscaneo -> "Validando folio…"
                        else -> "Abrir lector QR"
                    },
                    onClick = onAbrirLector,
                    enabled = !uiState.lectorAbierto && !uiState.procesandoEscaneo,
                )

                if (uiState.mensajeError.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = uiState.mensajeError,
                        color = Color(0xFFFFB4AB),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                ScannerResult(
                    usuario = usuario,
                    producto = uiState.producto,
                    uiState = uiState,
                )

                if (uiState.historial.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    OutLinedButton(
                        text = "Ver historial de escaneos (" +
                            uiState.historial.size + ")",
                        onClick = onVerHistorial,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                OutLinedButton(
                    text = "Regresar al inicio",
                    onClick = onRegresar,
                )
            }
        }
    }

    uiState.avisoEscaneoDuplicado?.let { aviso ->
        /**
         * Informa el movimiento previo y no ofrece guardar un segundo registro.
         */
        AlertDialog(
            onDismissRequest = onCerrarAlertaDuplicado,
            title = {
                Text(text = "Paquete ya registrado")
            },
            text = {
                Text(
                    text = buildString {
                        append("Ya registraste el folio ")
                        append(aviso.folio)
                        append(" el ")
                        append(aviso.fecha)
                        append(" a las ")
                        append(aviso.hora)
                        append(".")
                        aviso.ubicacion?.let { ubicacion ->
                            append("\nUbicación: ")
                            append(ubicacion)
                        }
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = onCerrarAlertaDuplicado) {
                    Text(text = "Entendido")
                }
            },
        )
    }
}
