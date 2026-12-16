package com.example.qrcontrol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qrcontrol.ui.theme.SiscomBorder
import com.example.qrcontrol.ui.theme.SiscomCard
import com.example.qrcontrol.ui.theme.SiscomIconBackground
import com.example.qrcontrol.ui.theme.SiscomPrimaryText
import com.example.qrcontrol.ui.theme.SiscomSecondaryText
import com.example.qrcontrol.ui.theme.SiscomPanel


/**
 * Encabezado reutilizable con una acción para regresar a la pantalla anterior.
 *
 * @param title Título principal de la pantalla actual.
 * @param subtitle Información secundaria mostrada debajo del título.
 * @param onRegresar Acción de navegación hacia la pantalla anterior.
 */
@Composable
fun ScannerHeader(
    title: String,
    subtitle: String,
    onRegresar: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onRegresar,
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = SiscomIconBackground,
                    shape = RoundedCornerShape(10.dp),
                )
                .border(
                    width = 1.dp,
                    color = SiscomBorder,
                    shape = RoundedCornerShape(10.dp),
                ),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Regresar",
                tint = SiscomPrimaryText,
            )
        }

        Spacer(modifier = Modifier.size(14.dp))

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                color = SiscomPrimaryText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                color = SiscomSecondaryText,
                fontSize = 13.sp,
            )
        }
    }
}

/**
 * Aplica la tarjeta superior compartida por las pantallas del flujo del escáner.
 *
 * Centraliza el borde, color, forma y espaciado que antes se repetían en las
 * pantallas de lectura, historial y detalle.
 *
 * @param modifier Modificador para ajustar el ancho o la posición de la tarjeta.
 * @param content Contenido mostrado dentro de la tarjeta.
 */
@Composable
fun ScannerPageCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SiscomPanel,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SiscomBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            content = content,
        )
    }
}

/**
 * Contenedor visual para agrupar información relacionada del escaneo.
 */
@Composable
fun ScannerSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SiscomCard,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SiscomBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = title,
                color = SiscomPrimaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SiscomBorder)
            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

/**
 * Muestra un mensaje centrado dentro de una sección de información sin duplicar
 * la estructura visual de [ScannerSection].
 *
 * @param message Texto que describe el estado vacío de la sección.
 * @param modifier Modificador opcional para ajustar su disposición.
 */
@Composable
fun EmptyMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            color = SiscomSecondaryText,
            fontSize = 14.sp,
        )
    }
}

/**
 * Presenta un par etiqueta-valor sin duplicar tipografías ni espaciados.
 */
@Composable
fun ScannerDetail(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label:",
            modifier = Modifier.weight(0.42f),
            color = SiscomSecondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value.ifBlank { "No disponible" },
            modifier = Modifier.weight(0.58f),
            color = SiscomPrimaryText,
            fontSize = 13.sp,
        )
    }
}