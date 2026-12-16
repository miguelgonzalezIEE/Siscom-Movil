package com.example.qrcontrol.data.sync

/**
 * Estados persistidos para controlar el envío de cada escaneo al servidor.
 *
 * Se usan como texto en Room para evitar convertidores y facilitar futuras
 * consultas SQL, por ejemplo para localizar registros pendientes.
 */
object ScanSyncStatus {
    const val PENDING = "PENDING"
}
