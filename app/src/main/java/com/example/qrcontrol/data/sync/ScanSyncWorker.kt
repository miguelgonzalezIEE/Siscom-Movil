package com.example.qrcontrol.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.qrcontrol.data.local.QrControlDatabase
import com.example.qrcontrol.data.remote.RemoteApiConfig
import com.example.qrcontrol.data.remote.RetrofitScanRemoteDataSource

/**
 * Sincroniza Room en segundo plano cuando WorkManager detecta conectividad.
 */
class ScanSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    /**
     * Conserva los registros pendientes si la sincronización aún no se configura.
     */
    override suspend fun doWork(): Result {
        if (!RemoteApiConfig.isSyncEnabled) return Result.success()

        val database = QrControlDatabase.getInstance(applicationContext)
        val repository = ScanSynchronizationRepository(
            scanHistoryDao = database.scanHistoryDao(),
            remoteDataSource = RetrofitScanRemoteDataSource.create(),
        )
        val summary = repository.synchronizePendingScans()

        return if (summary.requiresRetry) {
            Result.retry()
        } else {
            Result.success()
        }
    }
}
