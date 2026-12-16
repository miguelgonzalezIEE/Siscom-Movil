package com.example.qrcontrol.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Declaración Retrofit del único endpoint necesario para sincronizar escaneos.
 */
interface ScanRemoteApi {

    /**
     * Crea o actualiza un escaneo usando scanId como clave idempotente.
     */
    @POST("api/v1/scans")
    suspend fun uploadScan(
        @Body scan: ScanUploadRequest,
    ): Response<ScanUploadResponse>
}
