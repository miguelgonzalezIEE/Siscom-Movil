package com.example.qrcontrol.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qrcontrol.data.local.ScanHistoryEntity
import com.example.qrcontrol.ui.theme.SiscomBorder
import com.example.qrcontrol.ui.theme.SiscomPanel
import com.example.qrcontrol.ui.theme.SiscomPrimaryText
import com.example.qrcontrol.ui.theme.SiscomSecondaryText

/**
 * Tarjeta resumida y reutilizable para identificar un registro del historial.
 *
 * Cuando [onClick] existe, la tarjeta abre el detalle del registro. Si es nulo,
 * funciona como una vista informativa, por ejemplo para mostrar el último
 * escaneo dentro de la pantalla del lector.
 */
@Composable
fun ScanHistoryListItem(
    scan: ScanHistoryEntity,
    onClick: (() -> Unit)? = null,
) {
    val itemModifier = if (onClick == null) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    }

    Card(
        modifier = itemModifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SiscomPanel,
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = SiscomBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = "Folio " + scan.folio,
                color = SiscomPrimaryText,
                fontSize = 16.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ScannerDetail(label = "Sección", value = scan.seccion)
            ScannerDetail(label = "Distrito", value = scan.distrito)
            scan.municipio?.takeIf(String::isNotBlank)?.let { municipio ->
                ScannerDetail(label = "Municipio", value = municipio)
            }
            ScannerDetail(
                label = "Escaneado",
                value = scan.scanDate + " " + scan.scanTime,
            )

            if (onClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Toca para ver el detalle",
                    color = SiscomSecondaryText,
                    fontSize = 12.sp,
                )
            }
        }
    }
}
