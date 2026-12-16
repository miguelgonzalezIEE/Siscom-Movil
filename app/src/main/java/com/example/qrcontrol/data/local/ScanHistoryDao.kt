package com.example.qrcontrol.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Define las operaciones SQL para consultar y actualizar el historial de QR.
 */
@Dao
interface ScanHistoryDao {

    /**
     * Emite todos los escaneos, del más reciente al más antiguo.
     */
    @Query("SELECT * FROM scan_history ORDER BY scanned_at_millis DESC")
    fun observeAll(): Flow<List<ScanHistoryEntity>>

    /**
     * Busca el último registro local del mismo paquete y operador.
     *
     * El folio identifica de forma única al paquete. Mientras los estados de
     * seguimiento no estén definidos, esta consulta evita que una misma persona
     * registre dos veces el mismo folio en este dispositivo.
     */
    @Query(
        """
        SELECT * FROM scan_history
        WHERE folio = :folio AND scanned_by = :usuario
        ORDER BY scanned_at_millis DESC
        LIMIT 1
        """,
    )
    suspend fun findLatestByFolioAndUser(
        folio: String,
        usuario: String,
    ): ScanHistoryEntity?

    /**
     * Inserta el registro inicial justo después de validar el QR.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scan: ScanHistoryEntity)

    /**
     * Obtiene únicamente los registros que todavía pueden enviarse al servidor.
     */
    @Query(
        "SELECT * FROM scan_history WHERE sync_status = 'PENDING' ORDER BY scanned_at_millis ASC",
    )
    suspend fun getPendingSync(): List<ScanHistoryEntity>

    /**
     * Marca un registro confirmado por la API remota.
     */
    @Query(
        """
        UPDATE scan_history
        SET sync_status = 'SYNCED',
            remote_id = :remoteId,
            last_sync_attempt_at = :syncedAtMillis,
            synced_at = :syncedAtMillis,
            sync_error = NULL
        WHERE scan_id = :scanId
        """,
    )
    suspend fun markSynced(
        scanId: String,
        remoteId: String,
        syncedAtMillis: Long,
    )

    /**
     * Conserva el registro pendiente para que WorkManager lo vuelva a intentar.
     */
    @Query(
        """
        UPDATE scan_history
        SET sync_status = 'PENDING',
            last_sync_attempt_at = :attemptedAtMillis,
            sync_error = :error
        WHERE scan_id = :scanId
        """,
    )
    suspend fun markRetryableSyncFailure(
        scanId: String,
        attemptedAtMillis: Long,
        error: String,
    )

    /**
     * Evita reintentos automáticos cuando el servidor rechaza datos inválidos.
     */
    @Query(
        """
        UPDATE scan_history
        SET sync_status = 'ERROR',
            last_sync_attempt_at = :attemptedAtMillis,
            sync_error = :error
        WHERE scan_id = :scanId
        """,
    )
    suspend fun markPermanentSyncFailure(
        scanId: String,
        attemptedAtMillis: Long,
        error: String,
    )

    /**
     * Completa el registro ya creado con distrito y municipio del catálogo Excel.
     */
    @Query(
        """
        UPDATE scan_history
        SET district = :distrito,
            municipality = :municipio,
            sync_status = 'PENDING',
            sync_error = NULL
        WHERE scan_id = :scanId
        """,
    )
    suspend fun updateElectoralLocation(
        scanId: String,
        distrito: String,
        municipio: String,
    )

    /**
     * Completa el registro ya creado con coordenadas obtenidas después del escaneo.
     */
    @Query(
        """
        UPDATE scan_history
        SET latitude = :latitude,
            longitude = :longitude,
            sync_status = 'PENDING',
            sync_error = NULL
        WHERE scan_id = :scanId
        """,
    )
    suspend fun updateLocation(
        scanId: String,
        latitude: Double,
        longitude: Double,
    )

    /**
     * Completa el registro ya creado con la dirección asociada a sus coordenadas.
     */
    @Query(
        """
        UPDATE scan_history
        SET address = :address,
            city = :city,
            state = :state,
            country = :country,
            sync_status = 'PENDING',
            sync_error = NULL
        WHERE scan_id = :scanId
        """,
    )
    suspend fun updateAddress(
        scanId: String,
        address: String,
        city: String,
        state: String,
        country: String,
    )
}
