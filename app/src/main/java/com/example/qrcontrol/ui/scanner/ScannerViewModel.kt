package com.example.qrcontrol.ui.scanner

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.qrcontrol.data.local.QrControlDatabase
import com.example.qrcontrol.data.local.ScanHistoryEntity
import com.example.qrcontrol.data.repository.CatalogoSeccionesRepository
import com.example.qrcontrol.data.repository.ScanHistoryRepository
import com.example.qrcontrol.data.sync.ScanSyncScheduler
import com.example.qrcontrol.data.repository.UbicacionSeccion
import com.example.qrcontrol.location.Coordenadas
import com.example.qrcontrol.location.DireccionQR
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * Información normalizada de un QR de acta.
 *
 * Los seis valores se guardan como texto para conservar códigos con ceros a la
 * izquierda o letras, por ejemplo `00401`, `B1` y `MR`.
 *
 * El orden que debe tener el QR es:
 * `tipoActa | seccion | casilla | tipoEleccion | folio | distrito`.
 */
data class ProductoQR(
    val tipoActa: String,
    val seccion: String,
    val casilla: String,
    val tipoEleccion: String,
    val folio: String,
    val distrito: String,
    val fecha: String,
    val hora: String,
)

/**
 * Datos del registro previo que se muestran para evitar un escaneo duplicado.
 */
data class AvisoEscaneoDuplicado(
    val folio: String,
    val fecha: String,
    val hora: String,
    val ubicacion: String?,
)

/**
 * Eventos únicos que requieren una acción de la ruta de Compose.
 */
sealed interface ScannerEvent {
    data object SolicitarUbicacion : ScannerEvent
}

/**
 * Define las pantallas disponibles dentro del flujo del escáner.
 */
enum class ScannerDestination {
    SCANNER,
    HISTORY,
    DETAIL,
}

/**
 * Fuente única de estado para la interfaz del escáner.
 *
 * [historial] se actualiza automáticamente desde Room mediante un Flow. El resto
 * del estado describe el escaneo que está activo en este momento.
 */
data class ScannerUiState(
    val producto: ProductoQR? = null,
    val mensajeError: String = "",
    val destination: ScannerDestination = ScannerDestination.SCANNER,
    val selectedHistoryScanId: String? = null,
    val distritoCatalogo: String? = null,
    val municipio: String? = null,
    val estadoSeccion: String = "Sección pendiente",
    val lectorAbierto: Boolean = false,
    val procesandoEscaneo: Boolean = false,
    val coordenadas: Coordenadas? = null,
    val estadoUbicacion: String = "Ubicación pendiente",
    val direccion: DireccionQR? = null,
    val estadoDireccion: String = "Dirección pendiente",
    val historial: List<ScanHistoryEntity> = emptyList(),
    val avisoEscaneoDuplicado: AvisoEscaneoDuplicado? = null,
)

/**
 * Valida QRs, expone el estado de la pantalla y persiste el historial con Room.
 *
 * Extiende [AndroidViewModel] para inicializar la base de datos con el contexto
 * seguro de la aplicación, sin conservar una Activity ni una referencia visual.
 */
class ScannerViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val repository = ScanHistoryRepository(
        QrControlDatabase.getInstance(application).scanHistoryDao(),
    )
    private val catalogoSeccionesRepository = CatalogoSeccionesRepository(application)

    /*
     * Identifica el registro que recibe actualizaciones asíncronas de ubicación
     * y dirección después de crear el escaneo inicial.
     */
    private var activeScanId: String? = null
    private var scanPersisted = false
    private var pendingCoordinates: Coordenadas? = null
    private var pendingAddress: DireccionQR? = null
    private var locationSaved = false
    private var addressSaved = false
    private var pendingSectionLocation: UbicacionSeccion? = null
    private var sectionLocationSaved = false

    /*
     * Emite solicitudes de una sola vez que ScannerRoute convierte en acciones
     * de Android, como pedir el permiso de ubicación.
     */
    private val _eventos = MutableSharedFlow<ScannerEvent>(
        extraBufferCapacity = 1,
    )
    val eventos = _eventos.asSharedFlow()

    /**
     * Estado inmutable que observa ScannerScreen para actualizar la interfaz.
     */
    var uiState by mutableStateOf(ScannerUiState())
        private set

    init {
        observeHistory()
        // No agenda trabajo mientras REMOTE_SYNC_ENABLED siga desactivado.
        ScanSyncScheduler.schedulePeriodicSync(application)
    }

    /**
     * Mantiene la lista visible sincronizada con los cambios de Room.
     */
    private fun observeHistory() {
        viewModelScope.launch {
            repository.observeHistory().collect { history ->
                uiState = uiState.copy(historial = history)
            }
        }
    }

    /**
     * Abre el listado completo de registros conservando el estado del escaneo actual.
     */
    fun abrirHistorial() {
        uiState = uiState.copy(
            destination = ScannerDestination.HISTORY,
            selectedHistoryScanId = null,
        )
    }

    /**
     * Abre el detalle del registro que el usuario eligió dentro del historial.
     */
    fun abrirDetalleHistorial(scanId: String) {
        if (uiState.historial.none { scan -> scan.scanId == scanId }) return

        uiState = uiState.copy(
            destination = ScannerDestination.DETAIL,
            selectedHistoryScanId = scanId,
        )
    }

    /**
     * Regresa desde el historial a la pantalla principal del escáner.
     */
    fun regresarDelHistorial() {
        uiState = uiState.copy(
            destination = ScannerDestination.SCANNER,
            selectedHistoryScanId = null,
        )
    }

    /**
     * Regresa desde el detalle al listado completo de escaneos.
     */
    fun regresarDelDetalle() {
        uiState = uiState.copy(
            destination = ScannerDestination.HISTORY,
            selectedHistoryScanId = null,
        )
    }

    /**
     * Prepara una sesión nueva, conserva el historial y evita lectores simultáneos.
     */
    fun iniciarLector() {
        resetActiveScan()
        uiState = ScannerUiState(
            lectorAbierto = true,
            historial = uiState.historial,
        )
    }

    /**
     * Libera el estado de carga cuando el usuario cancela el lector de ML Kit.
     */
    fun cancelarLector() {
        uiState = uiState.copy(lectorAbierto = false)
    }

    /**
     * Valida el QR y consulta Room antes de crear un movimiento nuevo.
     *
     * La ubicación solo se solicita cuando el folio no existe para el operador
     * actual. Así se evita guardar registros duplicados aun sin conexión.
     */
    fun procesarCodigoQr(
        contenido: String,
        usuario: String,
    ) {
        val campos = contenido
            .trim()
            .split("|")
            .map(String::trim)

        if ((campos.size != QR_FIELD_COUNT) || campos.any(String::isBlank)) {
            mostrarError("El QR debe contener 6 campos no vacíos separados por |.")
            return
        }

        val momentoEscaneo = LocalDateTime.now()
        val producto = ProductoQR(
            tipoActa = campos[0],
            seccion = campos[1],
            casilla = campos[2],
            tipoEleccion = campos[3],
            folio = campos[4],
            distrito = campos[5],
            fecha = momentoEscaneo.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            ),
            hora = momentoEscaneo.format(
                DateTimeFormatter.ofPattern("HH:mm:ss"),
            ),
        )

        uiState = uiState.copy(
            lectorAbierto = false,
            procesandoEscaneo = true,
            mensajeError = "",
            avisoEscaneoDuplicado = null,
        )

        viewModelScope.launch {
            val registroPrevio = runCatching {
                repository.findLatestByFolioAndUser(
                    folio = producto.folio,
                    usuario = usuario,
                )
            }.getOrElse {
                mostrarError("No fue posible validar el folio escaneado.")
                return@launch
            }

            if (registroPrevio != null) {
                mostrarAlertaEscaneoDuplicado(registroPrevio)
                return@launch
            }

            completarEscaneoValidado(
                producto = producto,
                usuario = usuario,
            )
        }
    }

    /**
     * Prepara y guarda un escaneo que ya pasó la validación contra Room.
     */
    private fun completarEscaneoValidado(
        producto: ProductoQR,
        usuario: String,
    ) {
        val scanId = UUID.randomUUID().toString()
        iniciarNuevoEscaneo(scanId)

        uiState = uiState.copy(
            producto = producto,
            lectorAbierto = false,
            procesandoEscaneo = true,
            mensajeError = "",
            distritoCatalogo = null,
            municipio = null,
            estadoSeccion = "Buscando distrito y municipio…",
        )

        persistNewScan(
            producto = producto,
            usuario = usuario,
            scannedAtMillis = System.currentTimeMillis(),
        )
        resolverDatosSeccion(
            seccion = producto.seccion,
            scanId = scanId,
        )
        _eventos.tryEmit(ScannerEvent.SolicitarUbicacion)
    }

    /**
     * Expone el movimiento previo y evita abrir la ubicación para un duplicado.
     */
    private fun mostrarAlertaEscaneoDuplicado(
        registroPrevio: ScanHistoryEntity,
    ) {
        uiState = uiState.copy(
            lectorAbierto = false,
            procesandoEscaneo = false,
            producto = null,
            mensajeError = "",
            avisoEscaneoDuplicado = AvisoEscaneoDuplicado(
                folio = registroPrevio.folio,
                fecha = registroPrevio.scanDate,
                hora = registroPrevio.scanTime,
                ubicacion = registroPrevio.address ?: registroPrevio.municipio,
            ),
        )
    }

    /**
     * Oculta la alerta una vez que el usuario reconoce el registro previo.
     */
    fun cerrarAlertaEscaneoDuplicado() {
        uiState = uiState.copy(avisoEscaneoDuplicado = null)
    }

    /**
     * Inserta el QR validado antes de persistir sus datos de ubicación.
     */
    private fun persistNewScan(
        producto: ProductoQR,
        usuario: String,
        scannedAtMillis: Long,
    ) {
        val scanId = activeScanId ?: return
        val entity = ScanHistoryEntity(
            scanId = scanId,
            tipoActa = producto.tipoActa,
            seccion = producto.seccion,
            casilla = producto.casilla,
            tipoEleccion = producto.tipoEleccion,
            folio = producto.folio,
            distrito = producto.distrito,
            scannedBy = usuario,
            scanDate = producto.fecha,
            scanTime = producto.hora,
            scannedAtMillis = scannedAtMillis,
        )

        viewModelScope.launch {
            runCatching {
                repository.saveScan(entity)
            }.onSuccess {
                scanPersisted = true
                uiState = uiState.copy(procesandoEscaneo = false)
                persistPendingMetadata()
                programarSincronizacion()
            }.onFailure {
                uiState = uiState.copy(
                    procesandoEscaneo = false,
                    mensajeError = "No se pudo guardar el escaneo localmente.",
                )
            }
        }
    }

    /**
     * Busca los datos electorales de la sección en el archivo Excel local.
     */
    private fun resolverDatosSeccion(
        seccion: String,
        scanId: String,
    ) {
        viewModelScope.launch {
            val resultado = runCatching {
                catalogoSeccionesRepository.buscarPorSeccion(seccion)
            }

            if (activeScanId != scanId) return@launch

            val ubicacion = resultado.getOrElse {
                uiState = uiState.copy(
                    estadoSeccion = "No fue posible leer el catálogo de secciones",
                )
                return@launch
            }

            if (ubicacion == null) {
                uiState = uiState.copy(
                    estadoSeccion = "No se encontró la sección en el catálogo",
                )
                return@launch
            }

            pendingSectionLocation = ubicacion
            sectionLocationSaved = false
            uiState = uiState.copy(
                distritoCatalogo = ubicacion.distrito,
                municipio = ubicacion.municipio,
                estadoSeccion = "Distrito y municipio obtenidos",
            )
            persistPendingMetadata()
        }
    }

    /**
     * Registra que se inició la consulta de la ubicación del dispositivo.
     */
    fun iniciarObtencionUbicacion() {
        uiState = uiState.copy(
            coordenadas = null,
            estadoUbicacion = "Obteniendo ubicación…",
            direccion = null,
            estadoDireccion = "Dirección pendiente",
        )
    }

    /**
     * Guarda coordenadas en pantalla y las programa para persistencia en Room.
     */
    fun actualizarUbicacion(nuevasCoordenadas: Coordenadas?) {
        uiState = uiState.copy(
            coordenadas = nuevasCoordenadas,
            estadoUbicacion = if (nuevasCoordenadas != null) {
                "Ubicación obtenida"
            } else {
                "No se pudo obtener la ubicación"
            },
        )

        pendingCoordinates = nuevasCoordenadas
        locationSaved = false
        persistPendingMetadata()
    }

    /**
     * Registra que se inició la geocodificación de las coordenadas actuales.
     */
    fun iniciarBusquedaDireccion() {
        uiState = uiState.copy(
            direccion = null,
            estadoDireccion = "Buscando dirección…",
        )
    }

    /**
     * Guarda la dirección en pantalla y la programa para persistencia en Room.
     */
    fun actualizarDireccion(nuevaDireccion: DireccionQR?) {
        uiState = uiState.copy(
            direccion = nuevaDireccion,
            estadoDireccion = if (nuevaDireccion != null) {
                "Dirección obtenida"
            } else {
                "No se pudo obtener la dirección"
            },
        )

        pendingAddress = nuevaDireccion
        addressSaved = false
        persistPendingMetadata()
    }

    /**
     * Persiste datos electorales, ubicación y dirección después de insertar el QR.
     */
    private fun persistPendingMetadata() {
        val scanId = activeScanId ?: return
        if (!scanPersisted) return

        val sectionLocation = pendingSectionLocation
        if ((sectionLocation != null) && !sectionLocationSaved) {
            sectionLocationSaved = true
            viewModelScope.launch {
                runCatching {
                    repository.saveElectoralLocation(
                        scanId = scanId,
                        distrito = sectionLocation.distrito,
                        municipio = sectionLocation.municipio,
                    )
                }.onSuccess {
                    programarSincronizacion()
                }.onFailure {
                    sectionLocationSaved = false
                }
            }
        }

        val coordinates = pendingCoordinates
        if ((coordinates != null) && !locationSaved) {
            locationSaved = true
            viewModelScope.launch {
                runCatching {
                    repository.saveLocation(
                        scanId = scanId,
                        latitude = coordinates.latitud,
                        longitude = coordinates.longitud,
                    )
                }.onSuccess {
                    programarSincronizacion()
                }.onFailure {
                    locationSaved = false
                }
            }
        }

        val address = pendingAddress
        if ((address != null) && !addressSaved) {
            addressSaved = true
            viewModelScope.launch {
                runCatching {
                    repository.saveAddress(
                        scanId = scanId,
                        address = address.direccionCompleta,
                        city = address.ciudad,
                        state = address.estado,
                        country = address.pais,
                    )
                }.onSuccess {
                    programarSincronizacion()
                }.onFailure {
                    addressSaved = false
                }
            }
        }
    }

    /**
     * Pide una sincronización inmediata cuando la API remota está habilitada.
     */
    private fun programarSincronizacion() {
        ScanSyncScheduler.enqueueImmediateSync(
            context = getApplication<Application>(),
        )
    }

    /**
     * Informa que el usuario rechazó el permiso de ubicación requerido para el registro.
     */
    fun permisoUbicacionDenegado() {
        uiState = uiState.copy(
            coordenadas = null,
            estadoUbicacion = "Permiso de ubicación denegado",
            direccion = null,
            estadoDireccion = "Dirección no disponible",
        )
    }

    /**
     * Muestra un error recuperable y permite iniciar otro intento de lectura.
     */
    fun mostrarError(mensaje: String) {
        uiState = uiState.copy(
            lectorAbierto = false,
            procesandoEscaneo = false,
            mensajeError = mensaje,
        )
    }

    /**
     * Restablece únicamente el escaneo visible; Room conserva el historial.
     */
    fun limpiarResultado() {
        resetActiveScan()
        uiState = ScannerUiState(historial = uiState.historial)
    }

    /**
     * Inicia el seguimiento temporal de un nuevo QR validado.
     */
    private fun iniciarNuevoEscaneo(scanId: String) {
        activeScanId = scanId
        limpiarDatosTemporales()
    }

    /**
     * Elimina referencias temporales al escaneo que ya no está activo.
     */
    private fun resetActiveScan() {
        activeScanId = null
        limpiarDatosTemporales()
    }

    /**
     * Restablece los datos asíncronos asociados al escaneo activo.
     */
    private fun limpiarDatosTemporales() {
        scanPersisted = false
        pendingCoordinates = null
        pendingAddress = null
        locationSaved = false
        addressSaved = false
        pendingSectionLocation = null
        sectionLocationSaved = false
    }

    private companion object {
        const val QR_FIELD_COUNT = 6
    }
}
