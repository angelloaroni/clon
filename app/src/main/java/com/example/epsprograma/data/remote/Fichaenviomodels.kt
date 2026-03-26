package com.example.epsprograma.data.remote

/**
 * Cuerpo completo que espera POST /api/fichas
 *
 * georeferencia_predio se envía como null por ahora (pendiente de implementar).
 * El backend lo acepta como opcional gracias al ?.
 */
data class FichaEnvioRequest(
    val ficha: FichaPayload,
    val condicion_del_predio: CondicionPayload,
    val georeferencia_predio: GeoPayload? = null,   // simbólico / null por ahora
    val conexion_agua: List<ConexionAguaPayload>,
    val inspeccion_desague: InspeccionDesaguePayload,
    val medidores: List<MedidorPayload>,
    val evidencias: List<String>                    // URLs o rutas de foto
)

data class FichaPayload(
    val id_ficha: Int,
    val nombre_inspector: String?,
    val id_inspector: Int?,
    val DNI_inspector: String?,
    val firma_inspector: String?,
    val id_eps: Int,
    val id_suministro: Int
)

data class CondicionPayload(
    val id_ficha: Int,
    val id_tPredio: Int?,
    val predio_habitado: Boolean,
    val id_acPredio: Int?,
    val id_geoPredio: Int?,
    val id_eps: Int
)

/** Georeferencia simbólica — se enviará null hasta implementar GPS */
data class GeoPayload(
    val latitud_predio: Double?,
    val longitud_predio: Double?
)

data class ConexionAguaPayload(
    val id_ficha: Int,
    val id_Uconexion: Int?,
    val id_Sconexion: Int?,
    val id_estado_caja: Int?,
    val id_Lconexion: Int?,
    val id_Dconexion: Int?,
    val material_pista: String?,
    val material_vereda: String?,
    // coordenadas opcionales — null hasta implementar GPS
    val latitud_conexion: Double? = null,
    val longitud_conexion: Double? = null,
    val id_eps: Int
)

data class InspeccionDesaguePayload(
    val id_ficha: Int,
    val id_Cdesague: Int?,
    val marco_tapa_desague: Int?,
    val id_UCdesague: Int?,
    val id_Udesague: Int?,
    // coordenadas opcionales — null hasta implementar GPS
    val latitud_desague: Double? = null,
    val longitud_desague: Double? = null,
    val id_eps: Int
)

data class MedidorPayload(
    val id_ficha: Int,
    val numero_medidor: String?,
    val lectura_medidor: Double?,
    val id_eps: Int
)

/** Respuesta que devuelve el backend tras el POST exitoso */
data class FichaEnvioResponse(
    val message: String,
    val data: Any?          // el backend devuelve la ficha creada; no necesitamos parsearla
)