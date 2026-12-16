package com.example.qrcontrol.ui.scanner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.qrcontrol.data.local.ScanHistoryEntity
import com.example.qrcontrol.ui.components.EmptyMessage
import com.example.qrcontrol.ui.components.MainBoxScreen
import com.example.qrcontrol.ui.components.ScanHistoryListItem
import com.example.qrcontrol.ui.components.ScannerHeader
import com.example.qrcontrol.ui.components.ScannerPageCard
import com.example.qrcontrol.ui.theme.SiscomBorder
import com.example.qrcontrol.ui.theme.SiscomPanel

/**
 * Presenta todos los escaneos guardados, del más reciente al más antiguo.
 *
 * Cada elemento muestra solo los datos necesarios para identificarlo. Al tocarlo,
 * [onSeleccionarRegistro] abre la pantalla con su información completa.
 */
@Composable
fun ScanHistoryScreen(
    historial: List<ScanHistoryEntity>,
    onRegresar: () -> Unit,
    onSeleccionarRegistro: (String) -> Unit,
) {
    MainBoxScreen {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            ScannerPageCard {
                ScannerHeader(
                    title = "Historial de escaneos",
                    subtitle = historial.size.toString() + " registros guardados",
                    onRegresar = onRegresar,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (historial.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SiscomPanel),
                    border = BorderStroke(width = 1.dp, color = SiscomBorder),
                ) {
                    EmptyMessage(message = "Aún no hay escaneos guardados.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(items = historial, key = { scan -> scan.scanId }) { scan ->
                        ScanHistoryListItem(
                            scan = scan,
                            onClick = { onSeleccionarRegistro(scan.scanId) },
                        )
                    }
                }
            }
        }
    }
}
