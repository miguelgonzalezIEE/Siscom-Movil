package com.example.qrcontrol.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

data class Coordenadas(
    val latitud: Double,
    val longitud: Double
)

class LocationProvider(
    private val context: Context
) {

    private val locationClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun obtenerUbicacion(
        onResultado: (Coordenadas?) -> Unit
    ) {

        val permisoPreciso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val permisoAproximado = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!permisoPreciso && !permisoAproximado) {
            onResultado(null)
            return
        }

        val prioridad = if (permisoPreciso) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val solicitud = CurrentLocationRequest.Builder()
            .setPriority(prioridad)
            .setMaxUpdateAgeMillis(0L)
            .setDurationMillis(15000L)
            .build()

        val cancelacion = CancellationTokenSource()

        try {
            locationClient.getCurrentLocation(
                solicitud,
                cancelacion.token
            )
                .addOnSuccessListener { ubicacion ->

                    if (ubicacion != null) {
                        onResultado(
                            Coordenadas(
                                latitud = ubicacion.latitude,
                                longitud = ubicacion.longitude
                            )
                        )
                    } else {
                        onResultado(null)
                    }
                }
                .addOnFailureListener {
                    onResultado(null)
                }

        } catch (e: SecurityException) {
            onResultado(null)
        }
    }
}
