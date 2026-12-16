package com.example.qrcontrol.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.qrcontrol.data.local.ScanHistoryEntity
import com.example.qrcontrol.ui.scanner.ProductoQR
import com.example.qrcontrol.ui.scanner.ScannerUiState

/**
 * Modelo de presentación compartido por el resultado actual y un registro del
 * historial. Evita que las pantallas dependan directamente de Room entre sí.
 */
data class ScanDetailUiData(
    val folio: String,
    val tipoActa: String,
    val tipoEleccion: String,
    val seccion: String,
    val casilla: String,
    val distrito: String,
    val municipio: String?,
    val usuario: String,
    val fecha: String,
    val hora: String,
    val estadoUbicacion: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val estadoDireccion: String? = null,
    val direccion: String? = null,
    val ciudad: String? = null,
    val estado: String? = null,
    val pais: String? = null,
)

/**
 * Convierte un registro persistido al modelo visual compartido.
 */
fun ScanHistoryEntity.toScanDetailUiData(): ScanDetailUiData {
    return ScanDetailUiData(
        folio = folio,
        tipoActa = tipoActa,
        tipoEleccion = tipoEleccion,
        seccion = seccion,
        casilla = casilla,
        distrito = distrito,
        municipio = municipio,
        usuario = scannedBy,
        fecha = scanDate,
        hora = scanTime,
        latitude = latitude,
        longitude = longitude,
        direccion = address,
        ciudad = city,
        estado = state,
        pais = country,
    )
}

/**
 * Renderiza el resultado del lector QR actual o una tarjeta del último registro.
 *
 * Sin un [producto] activo, muestra [ScanHistoryListItem] con el primer elemento
 * de [ScannerUiState.historial], que Room entrega como el más reciente. El
 * estado vacío permanece únicamente cuando la base local no tiene registros.
 */
@Composable
fun ScannerResult(
    usuario: String,
    producto: ProductoQR?,
    uiState: ScannerUiState,
) {
    if (producto == null) {
        val ultimoRegistro = uiState.historial.firstOrNull()

        if (ultimoRegistro == null) {
            ScannerSection(title = "Información del QR") {
                EmptyMessage(
                    message = "Aún no hay un código escaneado.",
                )
            }
        } else {
            ScanHistoryListItem(scan = ultimoRegistro)
        }
        return
    }

    val detalle = ScanDetailUiData(
        folio = producto.folio,
        tipoActa = producto.tipoActa,
        tipoEleccion = producto.tipoEleccion,
        seccion = producto.seccion,
        casilla = producto.casilla,
        distrito = uiState.distritoCatalogo ?: producto.distrito,
        municipio = uiState.municipio ?: uiState.estadoSeccion,
        usuario = usuario,
        fecha = producto.fecha,
        hora = producto.hora,
        estadoUbicacion = uiState.estadoUbicacion,
        latitude = uiState.coordenadas?.latitud,
        longitude = uiState.coordenadas?.longitud,
        estadoDireccion = uiState.estadoDireccion.takeIf {
            uiState.coordenadas != null
        },
        direccion = uiState.direccion?.direccionCompleta,
        ciudad = uiState.direccion?.ciudad,
        estado = uiState.direccion?.estado,
        pais = uiState.direccion?.pais,
    )

    ScanFullRecordDetails(detalle = detalle)
}

/**
 * Agrupa todas las secciones de un registro para las pantallas que requieren
 * el detalle completo. Cada sección también puede utilizarse por separado.
 */
@Composable
fun ScanFullRecordDetails(
    detalle: ScanDetailUiData,
) {
    ScanQrDetails(detalle = detalle)
    Spacer(modifier = Modifier.height(12.dp))

    ScanScanDetails(detalle = detalle)
    Spacer(modifier = Modifier.height(12.dp))

    ScanLocationDetails(detalle = detalle)
    ScanAddressDetails(detalle = detalle)
}

/**
 * Muestra exclusivamente la información obtenida directamente del código QR.
 */
@Composable
fun ScanQrDetails(
    detalle: ScanDetailUiData,
) {
    ScannerSection(title = "Información del QR") {
        ScannerDetail(label = "Folio", value = detalle.folio)
        ScannerDetail(label = "Tipo de acta", value = detalle.tipoActa)
        ScannerDetail(
            label = "Tipo de elección",
            value = explicitTypeElection(detalle.tipoEleccion),
        )
        ScannerDetail(label = "Sección", value = detalle.seccion)
        ScannerDetail(label = "Casilla", value = detalle.casilla)
        ScannerDetail(label = "Distrito", value = detalle.distrito)
        ScannerDetail(label = "Municipio", value = detalle.municipio.orEmpty())
    }
}

/**
 * Muestra exclusivamente quién y cuándo registró el escaneo.
 */
@Composable
fun ScanScanDetails(
    detalle: ScanDetailUiData,
) {
    ScannerSection(title = "Información del escaneo") {
        ScannerDetail(label = "Usuario", value = detalle.usuario)
        ScannerDetail(label = "Fecha", value = detalle.fecha)
        ScannerDetail(label = "Hora", value = detalle.hora)
    }
}

/**
 * Muestra coordenadas y el estado de la obtención de ubicación.
 */
@Composable
fun ScanLocationDetails(
    detalle: ScanDetailUiData,
) {
    val tieneCoordenadas = (detalle.latitude != null) && (detalle.longitude != null)

    ScannerSection(title = "Ubicación del escaneo") {
        detalle.estadoUbicacion?.let { estadoUbicacion ->
            ScannerDetail(label = "Estado", value = estadoUbicacion)
        }

        if (tieneCoordenadas) {
            ScannerDetail(label = "Latitud", value = detalle.latitude.toString())
            ScannerDetail(label = "Longitud", value = detalle.longitude.toString())
        }

        if ((detalle.estadoUbicacion == null) && !tieneCoordenadas) {
            EmptyMessage(
                message = "No se guardó ubicación para este escaneo.",
            )
        }
    }
}

/**
 * Muestra la dirección obtenida a partir de las coordenadas, cuando existe.
 */
@Composable
fun ScanAddressDetails(
    detalle: ScanDetailUiData,
) {
    val direccion = detalle.direccion.orEmpty()
    val tieneDireccion = direccion.isNotBlank()
    val debeMostrarDireccion = (detalle.estadoDireccion != null) || tieneDireccion

    if (!debeMostrarDireccion) return

    Spacer(modifier = Modifier.height(12.dp))

    ScannerSection(title = "Dirección del escaneo") {
        detalle.estadoDireccion?.let { estadoDireccion ->
            ScannerDetail(label = "Estado", value = estadoDireccion)
        }

        if (tieneDireccion) {
            ScannerDetail(label = "Dirección", value = direccion)
            ScannerDetail(label = "Ciudad", value = detalle.ciudad.orEmpty())
            ScannerDetail(label = "Estado", value = detalle.estado.orEmpty())
            ScannerDetail(label = "País", value = detalle.pais.orEmpty())
        }
    }
}

/**
 * Convierte los códigos del QR a etiquetas legibles y conserva códigos futuros.
 */
fun explicitTypeElection(tipoEleccion: String): String {
    return when (tipoEleccion) {
        "A" -> "AYUNTAMIENTO"
        "D" -> "DIPUTACIONES"
        else -> tipoEleccion
    }
}
