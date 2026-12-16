package com.example.qrcontrol.data.repository

import android.content.Context
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Distrito y municipio asociados a una sección del catálogo electoral.
 */
data class UbicacionSeccion(
    val distrito: String,
    val municipio: String,
)

/**
 * Consulta el catálogo electoral empaquetado en `assets/catalogo_secciones.xlsx`.
 *
 * El archivo se lee una sola vez y se conserva en memoria durante la ejecución.
 * De cada hoja se usan solamente las columnas D (municipio), E (distrito) y
 * G (sección); las demás columnas se ignoran.
 */
class CatalogoSeccionesRepository(
    private val context: Context,
) {
    @Volatile
    private var catalogoEnMemoria: Map<String, UbicacionSeccion>? = null

    /**
     * Busca el distrito y municipio de [seccion] sin bloquear el hilo principal.
     */
    suspend fun buscarPorSeccion(seccion: String): UbicacionSeccion? {
        val claveSeccion = normalizarSeccion(seccion)
        if (claveSeccion.isBlank()) return null

        return withContext(Dispatchers.IO) {
            cargarCatalogo()[claveSeccion]
        }
    }

    /**
     * Carga el catálogo una única vez para que los escaneos posteriores sean rápidos.
     */
    private fun cargarCatalogo(): Map<String, UbicacionSeccion> {
        catalogoEnMemoria?.let { return it }

        return synchronized(this) {
            catalogoEnMemoria ?: leerCatalogo().also { catalogo ->
                catalogoEnMemoria = catalogo
            }
        }
    }

    /**
     * Obtiene primero las cadenas compartidas de Excel y después todas sus hojas.
     */
    private fun leerCatalogo(): Map<String, UbicacionSeccion> {
        val cadenasCompartidas = context.assets.open(CATALOG_FILE_NAME).use {
            leerCadenasCompartidas(it)
        }

        return context.assets.open(CATALOG_FILE_NAME).use { archivoExcel ->
            leerHojas(archivoExcel, cadenasCompartidas)
        }
    }

    /**
     * Lee la tabla interna de cadenas compartidas usada por los archivos XLSX.
     */
    private fun leerCadenasCompartidas(archivoExcel: InputStream): List<String> {
        ZipInputStream(archivoExcel).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break

                if (entry.name == SHARED_STRINGS_ENTRY) {
                    return leerCadenasXml(zip)
                }

                zip.closeEntry()
            }
        }

        return emptyList()
    }

    /**
     * Decodifica la tabla de texto compartida por las celdas de un archivo XLSX.
     */
    private fun leerCadenasXml(entrada: InputStream): List<String> {
        val parser = Xml.newPullParser().apply {
            setInput(entrada, null)
        }
        val cadenas = mutableListOf<String>()
        var cadenaActual: StringBuilder? = null

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        SHARED_STRING_ITEM_TAG -> cadenaActual = StringBuilder()
                        TEXT_TAG -> cadenaActual?.append(parser.nextText())
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (parser.name == SHARED_STRING_ITEM_TAG) {
                        cadenaActual?.let { cadenas += it.toString() }
                        cadenaActual = null
                    }
                }
            }

            parser.next()
        }

        return cadenas
    }

    /**
     * Recorre todas las hojas del libro para no depender de que la información
     * electoral se encuentre en una hoja específica.
     */
    private fun leerHojas(
        archivoExcel: InputStream,
        cadenasCompartidas: List<String>,
    ): Map<String, UbicacionSeccion> {
        val catalogo = mutableMapOf<String, UbicacionSeccion>()

        ZipInputStream(archivoExcel).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break

                if (entry.name.startsWith(WORKSHEET_DIRECTORY) &&
                    entry.name.endsWith(WORKSHEET_FILE_SUFFIX)
                ) {
                    catalogo.putAll(
                        leerHoja(
                            hoja = zip,
                            cadenasCompartidas = cadenasCompartidas,
                        ),
                    )
                }

                zip.closeEntry()
            }
        }

        return catalogo
    }

    /**
     * Extrae D, E y G de una hoja: municipio, distrito y sección respectivamente.
     */
    private fun leerHoja(
        hoja: InputStream,
        cadenasCompartidas: List<String>,
    ): Map<String, UbicacionSeccion> {
        val parser = Xml.newPullParser().apply {
            setInput(hoja, null)
        }
        val catalogo = mutableMapOf<String, UbicacionSeccion>()
        var seccion = ""
        var distrito = ""
        var municipio = ""
        var columnaActual = ""
        var tipoCelda = ""
        var valorCelda = StringBuilder()

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        ROW_TAG -> {
                            seccion = ""
                            distrito = ""
                            municipio = ""
                        }

                        CELL_TAG -> {
                            columnaActual = parser
                                .getAttributeValue(null, CELL_REFERENCE_ATTRIBUTE)
                                .orEmpty()
                                .takeWhile(Char::isLetter)
                            tipoCelda = parser
                                .getAttributeValue(null, CELL_TYPE_ATTRIBUTE)
                                .orEmpty()
                            valorCelda = StringBuilder()
                        }

                        VALUE_TAG,
                        TEXT_TAG,
                        -> {
                            if (columnaActual.isNotBlank()) {
                                valorCelda.append(parser.nextText())
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        CELL_TAG -> {
                            val valor = resolverValorCelda(
                                valor = valorCelda.toString(),
                                tipo = tipoCelda,
                                cadenasCompartidas = cadenasCompartidas,
                            )

                            when (columnaActual) {
                                MUNICIPALITY_COLUMN -> municipio = valor
                                DISTRICT_COLUMN -> distrito = valor
                                SECTION_COLUMN -> seccion = valor
                            }

                            columnaActual = ""
                            tipoCelda = ""
                        }

                        ROW_TAG -> {
                            val claveSeccion = normalizarSeccion(seccion)

                            if (claveSeccion.isNotBlank() &&
                                distrito.isNotBlank() &&
                                municipio.isNotBlank()
                            ) {
                                catalogo.putIfAbsent(
                                    claveSeccion,
                                    UbicacionSeccion(
                                        distrito = distrito.trim(),
                                        municipio = municipio.trim(),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            parser.next()
        }

        return catalogo
    }

    /**
     * Resuelve una celda normal o una referencia a la tabla de cadenas de Excel.
     */
    private fun resolverValorCelda(
        valor: String,
        tipo: String,
        cadenasCompartidas: List<String>,
    ): String {
        return if (tipo == SHARED_STRING_TYPE) {
            cadenasCompartidas.getOrNull(valor.toIntOrNull() ?: -1).orEmpty()
        } else {
            valor
        }.trim()
    }

    /**
     * Permite comparar códigos con o sin ceros iniciales, por ejemplo 00401 y 401.
     */
    private fun normalizarSeccion(seccion: String): String {
        val valor = seccion.trim()

        return if (valor.isNotEmpty() && valor.all(Char::isDigit)) {
            valor.trimStart('0').ifEmpty { "0" }
        } else {
            valor.uppercase()
        }
    }

    private companion object {
        const val CATALOG_FILE_NAME = "catalogo_secciones.xlsx"
        const val SHARED_STRINGS_ENTRY = "xl/sharedStrings.xml"
        const val WORKSHEET_DIRECTORY = "xl/worksheets/"
        const val WORKSHEET_FILE_SUFFIX = ".xml"
        const val SHARED_STRING_ITEM_TAG = "si"
        const val ROW_TAG = "row"
        const val CELL_TAG = "c"
        const val VALUE_TAG = "v"
        const val TEXT_TAG = "t"
        const val CELL_REFERENCE_ATTRIBUTE = "r"
        const val CELL_TYPE_ATTRIBUTE = "t"
        const val SHARED_STRING_TYPE = "s"
        const val MUNICIPALITY_COLUMN = "D"
        const val DISTRICT_COLUMN = "E"
        const val SECTION_COLUMN = "G"
    }
}
