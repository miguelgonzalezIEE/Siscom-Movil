
package com.example.qrcontrol.location

import android.content.Context
import android.location.Geocoder
import android.os.Build
import java.util.Locale
import java.util.concurrent.Executors

data class DireccionQR(
    val direccionCompleta: String,
    val ciudad: String,
    val estado: String,
    val pais: String
)

class AddressProvider(
    private val context: Context
) {

    fun obtenerDireccion(
        latitud: Double,
        longitud: Double,
        onResultado: (DireccionQR?) -> Unit
    ) {

        val geocoder = Geocoder(
            context,
            Locale("es", "MX")
        )

        if (!Geocoder.isPresent()) {
            onResultado(null)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            geocoder.getFromLocation(
                latitud,
                longitud,
                1,
                object : Geocoder.GeocodeListener {

                    override fun onGeocode(
                        addresses: MutableList<android.location.Address>
                    ) {
                        onResultado(
                            convertirDireccion(addresses.firstOrNull())
                        )
                    }

                    override fun onError(errorMessage: String?) {
                        onResultado(null)
                    }
                }
            )

        } else {

            val executor = Executors.newSingleThreadExecutor()

            executor.execute {
                try {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(
                        latitud,
                        longitud,
                        1
                    )

                    val resultado = convertirDireccion(
                        addresses?.firstOrNull()
                    )

                    android.os.Handler(
                        android.os.Looper.getMainLooper()
                    ).post {
                        onResultado(resultado)
                    }

                } catch (e: Exception) {

                    android.os.Handler(
                        android.os.Looper.getMainLooper()
                    ).post {
                        onResultado(null)
                    }

                } finally {
                    executor.shutdown()
                }
            }
        }
    }

    private fun convertirDireccion(
        address: android.location.Address?
    ): DireccionQR? {

        if (address == null) return null

        return DireccionQR(
            direccionCompleta =
                address.getAddressLine(0) ?: "",
            ciudad = address.locality
                ?: address.subAdminArea
                ?: "",
            estado = address.adminArea ?: "",
            pais = address.countryName ?: ""
        )
    }
}
