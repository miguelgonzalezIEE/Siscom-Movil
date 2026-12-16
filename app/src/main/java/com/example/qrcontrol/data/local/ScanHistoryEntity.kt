package com.example.qrcontrol.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.qrcontrol.data.sync.ScanSyncStatus

/**
 * Representa un escaneo persistido en la tabla local `scan_history`.
 *
 * Los campos del acta respetan el orden original del QR:
 * tipo de acta, sección, casilla, tipo de elección, folio y distrito.
 * La ubicación y dirección son opcionales porque se obtienen después de que el
 * lector valida el QR. El registro se crea primero y después se actualiza.
 */
@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "scan_id")
    val scanId: String,
    @ColumnInfo(name = "act_type")
    val tipoActa: String,
    @ColumnInfo(name = "section_code")
    val seccion: String,
    @ColumnInfo(name = "polling_station")
    val casilla: String,
    @ColumnInfo(name = "election_type")
    val tipoEleccion: String,
    val folio: String,
    @ColumnInfo(name = "district")
    val distrito: String,
    @ColumnInfo(name = "municipality")
    val municipio: String? = null,
    @ColumnInfo(name = "scanned_by")
    val scannedBy: String,
    @ColumnInfo(name = "scan_date")
    val scanDate: String,
    @ColumnInfo(name = "scan_time")
    val scanTime: String,
    @ColumnInfo(name = "scanned_at_millis")
    val scannedAtMillis: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    @ColumnInfo(name = "sync_status", defaultValue = "'PENDING'")
    val syncStatus: String = ScanSyncStatus.PENDING,
    @ColumnInfo(name = "remote_id")
    val remoteId: String? = null,
    @ColumnInfo(name = "last_sync_attempt_at")
    val lastSyncAttemptAt: Long? = null,
    @ColumnInfo(name = "synced_at")
    val syncedAt: Long? = null,
    @ColumnInfo(name = "sync_error")
    val syncError: String? = null,
)
