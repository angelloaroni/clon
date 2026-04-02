package com.example.epsprograma.data.remote


data class FichaRequest(
    val nombre_inspector: String?,
    val id_inspector:     Int?,
    val DNI_inspector:    String?,
    val firma_inspector:  String?,
    val id_suministro:    Int?,
    val id_eps:           Int
)

data class CondicionPredioRequest(
    val id_tPredio:      Int?,
    val predio_habitado: Boolean?,
    val id_acPredio:     Int?,
    val id_eps:          Int
)

data class GeoReferenciaRequest(
    val latitud_predio:  Double?,
    val longitud_predio: Double?
)

data class ConexionAguaRequest(
    val id_Uconexion:      Int?,
    val id_Sconexion:      Int?,
    val id_estado_caja:    Int?,
    val id_Lconexion:      Int?,
    val id_Dconexion:      Int?,
    val id_UCdesague_agua: Int?,
    val material_pista:    String?,
    val material_vereda:   String?,
    val latitud_conexion:  Double? = null,
    val longitud_conexion: Double? = null
)

data class InspeccionDesagueRequest(
    val id_UCdesague:     Int?,
    val id_Udesague:      Int?,
    val latitud_desague:  Double? = null,
    val longitud_desague: Double? = null
)


data class MedidorRequest(
    val numero_medidor:  String?,
    val lectura_medidor: Double?,
    val tipo_medidor:    String?,
    val id_eps:          Int
)


data class EvidenciaRequest(
    val tipo_evidencia: String?,
    val url_archivo:    String?
)

// Tabla `otro` — completamente implementada
data class OtroRequest(
    val tipo_otro:  String,
    val texto_otro: String
)

data class FichaEnvioRequest(
    val ficha:                FichaRequest,
    val condicion_del_predio: CondicionPredioRequest,
    val georeferencia_predio: GeoReferenciaRequest,
    val conexion_agua:        List<ConexionAguaRequest>?,
    val inspeccion_desague:   InspeccionDesagueRequest?,
    val medidores:            List<MedidorRequest>?,
    val evidencias:           List<EvidenciaRequest>?,
    val otros:                List<OtroRequest>? = null
)

data class FichaEnvioResponse(
    val message: String,
    val data:    Any?
)