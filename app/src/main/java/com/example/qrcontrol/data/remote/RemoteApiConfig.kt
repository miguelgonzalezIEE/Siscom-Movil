package com.example.qrcontrol.data.remote

import com.example.qrcontrol.BuildConfig

/**
 * Expone la configuración de red generada por Gradle.
 *
 * Debug inicia deshabilitado para que ningún escaneo dependa de un servidor
 * inexistente. Cuando se inicie el backend local, solo se habilita esta bandera
 * y se ajusta la URL de debug; producción debe usar siempre HTTPS.
 */
object RemoteApiConfig {
    val isSyncEnabled: Boolean
        get() = BuildConfig.REMOTE_SYNC_ENABLED

    val baseUrl: String
        get() = BuildConfig.REMOTE_API_BASE_URL
}
