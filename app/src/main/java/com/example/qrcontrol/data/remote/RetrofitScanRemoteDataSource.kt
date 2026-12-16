package com.example.qrcontrol.data.remote

import com.google.gson.GsonBuilder
import java.io.IOException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Implementación HTTP del contrato de sincronización definido por [ScanRemoteDataSource].
 */
class RetrofitScanRemoteDataSource private constructor(
    private val api: ScanRemoteApi,
) : ScanRemoteDataSource {

    /**
     * Envía un escaneo y clasifica la respuesta para decidir si debe reintentarse.
     */
    override suspend fun uploadScan(scan: ScanUploadRequest): RemoteUploadResult {
        return try {
            val response = api.uploadScan(scan)
            val responseData = response.body()?.data

            when {
                response.isSuccessful && responseData != null -> {
                    RemoteUploadResult.Success(remoteId = responseData.remoteId)
                }

                response.code() in 500..599 -> {
                    RemoteUploadResult.RetryableFailure(
                        message = "El servidor no está disponible (HTTP " + response.code() + ").",
                    )
                }

                else -> {
                    RemoteUploadResult.PermanentFailure(
                        message = "El servidor rechazó el escaneo (HTTP " + response.code() + ").",
                    )
                }
            }
        } catch (exception: IOException) {
            RemoteUploadResult.RetryableFailure(
                message = "No fue posible conectar con el servidor.",
            )
        } catch (exception: Exception) {
            RemoteUploadResult.PermanentFailure(
                message = "La respuesta del servidor no tiene el formato esperado.",
            )
        }
    }

    companion object {
        /**
         * Construye el cliente Retrofit desde la URL declarada para el build actual.
         */
        fun create(): RetrofitScanRemoteDataSource {
            val gson = GsonBuilder().create()
            val retrofit = Retrofit.Builder()
                .baseUrl(RemoteApiConfig.baseUrl)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

            return RetrofitScanRemoteDataSource(
                api = retrofit.create(ScanRemoteApi::class.java),
            )
        }
    }
}
