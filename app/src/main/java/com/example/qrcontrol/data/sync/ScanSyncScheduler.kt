package com.example.qrcontrol.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.qrcontrol.data.remote.RemoteApiConfig
import java.util.concurrent.TimeUnit

/**
 * Centraliza la programación de sincronizaciones para no repetir restricciones.
 */
object ScanSyncScheduler {
    private const val PERIODIC_WORK_NAME = "scan-history-periodic-sync"
    private const val IMMEDIATE_WORK_NAME = "scan-history-immediate-sync"

    private val networkConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /**
     * Programa una revisión periódica solo cuando ya existe una API configurada.
     */
    fun schedulePeriodicSync(context: Context) {
        if (!RemoteApiConfig.isSyncEnabled) return

        val request = PeriodicWorkRequestBuilder<ScanSyncWorker>(
            15,
            TimeUnit.MINUTES,
        ).setConstraints(networkConstraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    /**
     * Solicita un intento inmediato después de guardar o actualizar un escaneo.
     */
    fun enqueueImmediateSync(context: Context) {
        if (!RemoteApiConfig.isSyncEnabled) return

        val request = OneTimeWorkRequestBuilder<ScanSyncWorker>()
            .setConstraints(networkConstraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request,
        )
    }
}
