package com.example.epsprograma

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Singleton que guarda TANTO los valores seleccionados COMO el estado de
 * completitud. Al navegar entre ventanas los datos NO se pierden.
 */
object FormularioEstado {

    // ── Ventana 1 ─────────────────────────────────────────────────────────────
    var v1_tipoPredio      by mutableStateOf<Int?>(null)
    var v1_predioHabitado  by mutableStateOf<Boolean?>(null)
    var v1_actividad       by mutableStateOf("")
    var v1_actividadFoto   by mutableStateOf(false)
    var v1_medidorNumero   by mutableStateOf("")
    var v1_medidorLectura  by mutableStateOf("")
    var v1_medidorFoto     by mutableStateOf(false)

    val ventana1Completa: Boolean
        get() = v1_tipoPredio != null &&
                v1_predioHabitado != null &&
                v1_actividad.isNotBlank() &&
                v1_actividadFoto &&
                v1_medidorNumero.isNotBlank() &&
                v1_medidorLectura.isNotBlank() &&
                v1_medidorFoto

    // ── Ventana 2 ─────────────────────────────────────────────────────────────
    var v2_ubicacion         by mutableStateOf<Int?>(null)
    var v2_situacion         by mutableStateOf<Int?>(null)
    var v2_situacionFoto     by mutableStateOf(false)
    var v2_calificacionCaja  by mutableStateOf<Int?>(null)
    var v2_calificacionMarco by mutableStateOf<Int?>(null)
    var v2_ubicacionDesague  by mutableStateOf<Int?>(null)
    var v2_materialPista     by mutableStateOf<Int?>(null)
    var v2_materialPistaFoto by mutableStateOf(false)
    var v2_materialVereda    by mutableStateOf<Int?>(null)
    var v2_medidorNumero     by mutableStateOf("")
    var v2_medidorLectura    by mutableStateOf("")
    var v2_medidorFoto       by mutableStateOf(false)
    var v2_impedimentos      by mutableStateOf<Int?>(null)
    var v2_impedimentosFoto  by mutableStateOf(false)

    val ventana2Completa: Boolean
        get() = v2_ubicacion != null && v2_situacion != null && v2_situacionFoto &&
                v2_calificacionCaja != null && v2_calificacionMarco != null &&
                v2_ubicacionDesague != null && v2_materialPista != null &&
                v2_materialPistaFoto && v2_materialVereda != null &&
                v2_medidorNumero.isNotBlank() && v2_medidorLectura.isNotBlank() &&
                v2_medidorFoto && v2_impedimentos != null && v2_impedimentosFoto

    // ── Ventana 3 ─────────────────────────────────────────────────────────────
    var v3_estadoCaja  by mutableStateOf<Int?>(null)
    var v3_estadoMarco by mutableStateOf<Int?>(null)
    var v3_ubicacion   by mutableStateOf<Int?>(null)

    val ventana3Completa: Boolean
        get() = v3_estadoCaja != null && v3_estadoMarco != null && v3_ubicacion != null

    // ── General ───────────────────────────────────────────────────────────────
    val formularioCompleto: Boolean
        get() = ventana1Completa && ventana2Completa && ventana3Completa

    fun camposIncompletos(): List<String> {
        val faltantes = mutableListOf<String>()
        if (!ventana1Completa) faltantes.add("Sección 01 – Condición del predio")
        if (!ventana2Completa) faltantes.add("Sección 02 – Inspección conexión de agua")
        if (!ventana3Completa) faltantes.add("Sección 03 – Inspección conexión desagüe")
        return faltantes
    }

    fun reset() {
        v1_tipoPredio = null; v1_predioHabitado = null; v1_actividad = ""
        v1_actividadFoto = false; v1_medidorNumero = ""; v1_medidorLectura = ""; v1_medidorFoto = false

        v2_ubicacion = null; v2_situacion = null; v2_situacionFoto = false
        v2_calificacionCaja = null; v2_calificacionMarco = null
        v2_ubicacionDesague = null; v2_materialPista = null; v2_materialPistaFoto = false
        v2_materialVereda = null; v2_medidorNumero = ""; v2_medidorLectura = ""
        v2_medidorFoto = false; v2_impedimentos = null; v2_impedimentosFoto = false

        v3_estadoCaja = null; v3_estadoMarco = null; v3_ubicacion = null
    }
}