package com.example.qrcontrol.data.repository

import com.example.qrcontrol.data.local.ScanHistoryDao
import com.example.qrcontrol.data.local.ScanHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Encapsula el acceso de [ScanHistoryDao] para que el ViewModel no dependa de SQL.
 */
class ScanHistoryRepository(
    private val scanHistoryDao: ScanHistoryDao,
) {

    /**
     * Observa los registros guardados en la base de datos local.
     */
    fun observeHistory(): Flow<List<ScanHistoryEntity>> = scanHistoryDao.observeAll()

    /**
     * Recupera el último movimiento local del paquete realizado por el operador.
     */
    suspend fun findLatestByFolioAndUser(
        folio: String,
        usuario: String,
    ): ScanHistoryEntity? {
        return scanHistoryDao.findLatestByFolioAndUser(
            folio = folio,
            usuario = usuario,
        )
    }

    /**
     * Persiste el resultado inicial de un QR válido.
     */
    suspend fun saveScan(scan: ScanHistoryEntity) {
        scanHistoryDao.insert(scan)
    }

    /**
     * Actualiza distrito y municipio desde el catálogo electoral incluido en assets.
     */
    suspend fun saveElectoralLocation(
        scanId: String,
        distrito: String,
        municipio: String,
    ) {
        scanHistoryDao.updateElectoralLocation(
            scanId = scanId,
            distrito = distrito,
            municipio = municipio,
        )
    }

    /**
     * Actualiza las coordenadas una vez que el dispositivo las obtiene.
     */
    suspend fun saveLocation(
        scanId: String,
        latitude: Double,
        longitude: Double,
    ) {
        scanHistoryDao.updateLocation(
            scanId = scanId,
            latitude = latitude,
            longitude = longitude,
        )
    }

    /**
     * Actualiza la dirección resuelta a partir de las coordenadas guardadas.
     */
    suspend fun saveAddress(
        scanId: String,
        address: String,
        city: String,
        state: String,
        country: String,
    ) {
        scanHistoryDao.updateAddress(
            scanId = scanId,
            address = address,
            city = city,
            state = state,
            country = country,
        )
    }
}
