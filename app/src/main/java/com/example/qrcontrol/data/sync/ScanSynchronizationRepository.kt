package com.example.qrcontrol.data.sync

import com.example.qrcontrol.data.local.ScanHistoryDao
import com.example.qrcontrol.data.remote.RemoteUploadResult
import com.example.qrcontrol.data.remote.ScanRemoteDataSource
import com.example.qrcontrol.data.remote.toScanUploadRequest

/**
 * Resume el resultado de sincronizar todos los registros pendientes de Room.
 */
data class ScanSyncSummary(
    val synchronizedCount: Int,
    val requiresRetry: Boolean,
)

/**
 * Coordina Room y la fuente de datos remota sin involucrar pantallas ni ViewModels.
 */
class ScanSynchronizationRepository(
    private val scanHistoryDao: ScanHistoryDao,
    private val remoteDataSource: ScanRemoteDataSource,
) {

    /**
     * Envía cada registro pendiente y actualiza su estado individualmente.
     */
    suspend fun synchronizePendingScans(): ScanSyncSummary {
        var synchronizedCount = 0
        var requiresRetry = false

        scanHistoryDao.getPendingSync().forEach { scan ->
            when (val result = remoteDataSource.uploadScan(scan.toScanUploadRequest())) {
                is RemoteUploadResult.Success -> {
                    scanHistoryDao.markSynced(
                        scanId = scan.scanId,
                        remoteId = result.remoteId,
                        syncedAtMillis = System.currentTimeMillis(),
                    )
                    synchronizedCount += 1
                }

                is RemoteUploadResult.RetryableFailure -> {
                    scanHistoryDao.markRetryableSyncFailure(
                        scanId = scan.scanId,
                        attemptedAtMillis = System.currentTimeMillis(),
                        error = result.message,
                    )
                    requiresRetry = true
                }

                is RemoteUploadResult.PermanentFailure -> {
                    scanHistoryDao.markPermanentSyncFailure(
                        scanId = scan.scanId,
                        attemptedAtMillis = System.currentTimeMillis(),
                        error = result.message,
                    )
                }
            }
        }

        return ScanSyncSummary(
            synchronizedCount = synchronizedCount,
            requiresRetry = requiresRetry,
        )
    }
}
