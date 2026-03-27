package com.example.epsprograma.data.remote

import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.MedidorPredio

// ── Lo que el servidor espera en POST /api/fichas ──────────────────────────

data class GeoReferenciaRequest(
    val latitud_predio: Double?,
    val longitud_predio: Double?
)

data class ConexionAguaRequest(
    val id_Uconexion: Int?,
    val id_Sconexion: Int?,
    val id_estado_caja: Int?,
    val id_Lconexion: Int?,
    val id_Dconexion: Int?,
    val id_UCdesague_agua: Int?,
    val material_pista: String?,
    val material_vereda: String?,
    val latitud_conexion: Double? = null,
    val longitud_conexion: Double? = null
)

data class InspeccionDesagueRequest(
    val id_UCdesague: Int?,
    val id_Udesague: Int?,
    // coordenadas opcionales
    val latitud_desague: Double? = null,
    val longitud_desague: Double? = null
)


data class FichaEnvioRequest(
    val ficha: Ficha,
    val condicion_del_predio: CondicionPredio,
    val georeferencia_predio: GeoReferenciaRequest,
    val conexion_agua: List<ConexionAguaRequest>?,
    val inspeccion_desague: InspeccionDesagueRequest?,
    val medidores: List<MedidorPredio>?,
    val evidencias: List<String>?
)

data class FichaEnvioResponse(
    val message: String,
    val data: Any?
)