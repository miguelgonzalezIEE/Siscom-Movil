package com.example.qrcontrol.data.remote

import com.example.qrcontrol.data.local.ScanHistoryEntity

/**
 * Contrato que la aplicación envía a POST /api/v1/scans.
 *
 * Se mantiene independiente de Room para que la tabla local y el backend puedan
 * evolucionar sin exponer detalles internos de una capa a la otra.
 */
data class ScanUploadRequest(
    val scanId: String,
    val tipoActa: String,
    val seccion: String,
    val casilla: String,
    val tipoEleccion: String,
    val folio: String,
    val distrito: String,
    val municipio: String?,
    val scannedBy: String,
    val scanDate: String,
    val scanTime: String,
    val scannedAtMillis: Long,
    val latitude: Double?,
    val longitude: Double?,
    val address: String?,
    val city: String?,
    val state: String?,
    val country: String?,
)

/**
 * Contenedor de la respuesta exitosa definida por el backend de QRControl.
 */
data class ScanUploadResponse(
    val data: ScanUploadResponseData,
)

/**
 * Datos que el servidor devuelve para identificar el registro remoto.
 */
data class ScanUploadResponseData(
    val remoteId: String,
    val scanId: String,
    val alreadyExists: Boolean,
)

/**
 * Resultado normalizado de una llamada remota.
 *
 * La diferencia entre fallo reintentable y permanente permite que WorkManager
 * reintente problemas de red sin repetir datos que el servidor ya rechazó.
 */
sealed interface RemoteUploadResult {
    data class Success(
        val remoteId: String,
    ) : RemoteUploadResult

    data class RetryableFailure(
        val message: String,
    ) : RemoteUploadResult

    data class PermanentFailure(
        val message: String,
    ) : RemoteUploadResult
}

/**
 * Abstrae la tecnología HTTP para poder reemplazar la API institucional después.
 */
interface ScanRemoteDataSource {
    suspend fun uploadScan(scan: ScanUploadRequest): RemoteUploadResult
}

/**
 * Convierte el registro local al contrato JSON estable del backend.
 */
fun ScanHistoryEntity.toScanUploadRequest(): ScanUploadRequest {
    return ScanUploadRequest(
        scanId = scanId,
        tipoActa = tipoActa,
        seccion = seccion,
        casilla = casilla,
        tipoEleccion = tipoEleccion,
        folio = folio,
        distrito = distrito,
        municipio = municipio,
        scannedBy = scannedBy,
        scanDate = scanDate,
        scanTime = scanTime,
        scannedAtMillis = scannedAtMillis,
        latitude = latitude,
        longitude = longitude,
        address = address,
        city = city,
        state = state,
        country = country,
    )
}
