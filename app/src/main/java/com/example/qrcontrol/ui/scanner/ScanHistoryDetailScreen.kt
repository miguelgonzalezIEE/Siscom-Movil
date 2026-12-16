package com.example.qrcontrol.ui.scanner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.qrcontrol.data.local.ScanHistoryEntity
import com.example.qrcontrol.ui.components.MainBoxScreen
import com.example.qrcontrol.ui.components.ScanFullRecordDetails
import com.example.qrcontrol.ui.components.ScannerHeader
import com.example.qrcontrol.ui.components.ScannerPageCard
import com.example.qrcontrol.ui.components.toScanDetailUiData

/**
 * Muestra un escaneo guardado y adapta sus datos para [ScanFullRecordDetails].
 *
 * La estructura de las secciones vive en el componente compartido para no
 * duplicarla con el resultado del escáner activo.
 *
 * @param scan Registro que se desea consultar.
 * @param onRegresar Acción para volver al listado completo.
 */
@Composable
fun ScanHistoryDetailScreen(
    scan: ScanHistoryEntity,
    onRegresar: () -> Unit,
) {
    MainBoxScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 16.dp,
                    vertical = 18.dp,
                ),
        ) {
            ScannerPageCard {
                ScannerHeader(
                    title = "Detalle del escaneo",
                    subtitle = "Folio " + scan.folio,
                    onRegresar = onRegresar,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ScanFullRecordDetails(
                detalle = scan.toScanDetailUiData(),
            )
        }
    }
}
