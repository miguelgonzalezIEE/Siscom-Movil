package com.example.qrcontrol.ui.scanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.qrcontrol.location.AddressProvider
import com.example.qrcontrol.location.LocationProvider
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Conecta [ScannerScreen] con las APIs de Android requeridas para escanear.
 *
 * Aquí viven los efectos con ciclo de vida de Compose: lector de ML Kit,
 * permisos de ubicación y proveedores de ubicación y dirección. La interfaz
 * visual se mantiene libre de estas dependencias en [ScannerScreen].
 *
 * @param usuario Nombre de la persona que realiza el escaneo.
 * @param viewModel Fuente de estado y eventos de negocio del escáner.
 * @param onRegresar Acción de navegación hacia la pantalla anterior.
 */
@Composable
fun ScannerRoute(
    usuario: String,
    viewModel: ScannerViewModel,
    onRegresar: () -> Unit,
) {
    val context = LocalContext.current
    val locationProvider = remember(context) { LocationProvider(context) }
    val addressProvider = remember(context) { AddressProvider(context) }

    /**
     * Obtiene coordenadas y, cuando existen, busca su dirección postal.
     */
    fun obtenerUbicacionYDireccion() {
        viewModel.iniciarObtencionUbicacion()

        locationProvider.obtenerUbicacion { coordenadas ->
            viewModel.actualizarUbicacion(coordenadas)

            if (coordenadas != null) {
                viewModel.iniciarBusquedaDireccion()
                addressProvider.obtenerDireccion(
                    latitud = coordenadas.latitud,
                    longitud = coordenadas.longitud,
                ) { direccion ->
                    viewModel.actualizarDireccion(direccion)
                }
            }
        }
    }

    val permisoUbicacion = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permisos ->
        val tienePermiso = (permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true)

        if (tienePermiso) {
            obtenerUbicacionYDireccion()
        } else {
            viewModel.permisoUbicacionDenegado()
        }
    }

    /**
     * Reutiliza un permiso existente o muestra el diálogo del sistema cuando hace falta.
     */
    fun solicitarUbicacion() {
        val permisoPreciso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val permisoAproximado = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (permisoPreciso || permisoAproximado) {
            obtenerUbicacionYDireccion()
        } else {
            permisoUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    /**
     * Ejecuta efectos de Android únicamente después de que el ViewModel acepta
     * el escaneo. Un folio duplicado no solicitará ubicación ni se guardará.
     */
    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { event ->
            when (event) {
                ScannerEvent.SolicitarUbicacion -> solicitarUbicacion()
            }
        }
    }

    /*
     * Google Code Scanner muestra la interfaz de lectura de Play Services.
     * No requiere crear una cámara propia ni declarar CAMERA en el manifiesto.
     */
    val scanner = remember(context) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        GmsBarcodeScanning.getClient(context, options)
    }

    /**
     * Inicia el lector y delega cada resultado al ViewModel.
     */
    fun abrirLector() {
        viewModel.iniciarLector()

        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val contenido = barcode.rawValue

                if (contenido.isNullOrBlank()) {
                    viewModel.mostrarError("El código QR no contiene información legible.")
                } else {
                    viewModel.procesarCodigoQr(
                        contenido = contenido,
                        usuario = usuario,
                    )
                }
            }
            .addOnCanceledListener {
                viewModel.cancelarLector()
            }
            .addOnFailureListener {
                viewModel.mostrarError(
                    "No fue posible abrir el lector QR. Intenta nuevamente.",
                )
            }
    }

    val uiState = viewModel.uiState

    when (uiState.destination) {
        ScannerDestination.SCANNER -> {
            ScannerScreen(
                usuario = usuario,
                uiState = uiState,
                onAbrirLector = ::abrirLector,
                onCerrarAlertaDuplicado = viewModel::cerrarAlertaEscaneoDuplicado,
                onVerHistorial = viewModel::abrirHistorial,
                onRegresar = onRegresar,
            )
        }

        ScannerDestination.HISTORY -> {
            ScanHistoryScreen(
                historial = uiState.historial,
                onRegresar = viewModel::regresarDelHistorial,
                onSeleccionarRegistro = viewModel::abrirDetalleHistorial,
            )
        }

        ScannerDestination.DETAIL -> {
            val registroSeleccionado = uiState.historial.firstOrNull { scan ->
                scan.scanId == uiState.selectedHistoryScanId
            }

            if (registroSeleccionado == null) {
                ScanHistoryScreen(
                    historial = uiState.historial,
                    onRegresar = viewModel::regresarDelHistorial,
                    onSeleccionarRegistro = viewModel::abrirDetalleHistorial,
                )
            } else {
                ScanHistoryDetailScreen(
                    scan = registroSeleccionado,
                    onRegresar = viewModel::regresarDelDetalle,
                )
            }
        }
    }
}
