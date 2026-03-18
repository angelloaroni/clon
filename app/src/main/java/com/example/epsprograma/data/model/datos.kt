package com.example.epsprograma.data.local

import androidx.room.*

/* =========================
   USUARIO
========================= */
@Entity(tableName = "usuario")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id_usuario: Int = 0,
    val codigo_usuario: String,
    val dni_usuario: String,
    val nombre_completo: String,
    val id_eps: Int,
    val cargo_usuario: String,
    val firma: String
)

/* =========================
   FICHA
========================= */
@Entity(tableName = "ficha")
data class Ficha(
    @PrimaryKey(autoGenerate = true)
    val id_ficha: Int = 0,
    val nombre_inspector: String,
    val id_inspector: Int,
    val DNI_inspector: String,
    val firma_inspector: String,
    val id_eps: Int
)

/* =========================
   TIPO PREDIO
========================= */
@Entity(tableName = "tipo_predio")
data class TipoPredio(
    @PrimaryKey(autoGenerate = true)
    val id_tPredio: Int = 0,
    val nombre_tPredio: String,
    val id_eps: Int
)

/* =========================
   ACTIVIDAD PREDIO
========================= */
@Entity(tableName = "actividad_del_predio")
data class ActividadPredio(
    @PrimaryKey(autoGenerate = true)
    val id_acPredio: Int = 0,
    val nombre_acPredio: String,
    val id_eps: Int
)

/* =========================
   GEOREFERENCIA PREDIO
========================= */
@Entity(tableName = "georeferencia_predio")
data class GeoreferenciaPredio(
    @PrimaryKey(autoGenerate = true)
    val id_geoPredio: Int = 0,
    val latitud_predio: Double,
    val longitud_predio: Double,
    val id_eps: Int
)

/* =========================
   CONDICION PREDIO
========================= */
@Entity(
    tableName = "condicion_del_predio",
    foreignKeys = [
        ForeignKey(entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE)
    ]
)
data class CondicionPredio(
    @PrimaryKey(autoGenerate = true)
    val id_condicion_predio: Int = 0,
    val id_ficha: Int,
    val id_tPredio: Int,
    val predio_habitado: Boolean,
    val id_acPredio: Int,
    val evidencia_predio: String,
    val id_geoPredio: Int,
    val id_eps: Int
)

/* =========================
   MEDIDOR
========================= */
@Entity(
    tableName = "medidor_predio",
    foreignKeys = [
        ForeignKey(entity = CondicionPredio::class,
            parentColumns = ["id_condicion_predio"],
            childColumns = ["id_condicion_predio"],
            onDelete = ForeignKey.CASCADE)
    ]
)
data class MedidorPredio(
    @PrimaryKey(autoGenerate = true)
    val id_medidor_predio: Int = 0,
    val id_condicion_predio: Int,
    val numero_medidor: String,
    val lectura_medidor: Double,
    val evidencia_medidor: String,
    val id_eps: Int
)

/* =========================
   CONEXION AGUA
========================= */
@Entity(
    tableName = "conexion_agua_predio",
    foreignKeys = [
        ForeignKey(entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE)
    ]
)
data class ConexionAgua(
    @PrimaryKey(autoGenerate = true)
    val id_conexion_agua: Int = 0,
    val id_ficha: Int,
    val id_Uconexion: Int,
    val id_geoConexion: Int,
    val evidencia_conexion: String,
    val id_Sconexion: Int,
    val id_estado_caja: Int,
    val id_Lconexion: Int,
    val material_pista: String,
    val evidencia_material_pista: String,
    val material_vereda: String,
    val evidencia_material_vereda: String,
    val id_Dconexion: Int,
    val id_eps: Int
)

@Entity(tableName = "estado_caja_desague")
data class EstadoCajaDesague(
    @PrimaryKey(autoGenerate = true)
    val id_Cdesague: Int = 0,

    val nombre_Cdesague: String,
    val evidencia_Cdesague: String,
    val id_eps: Int
)

@Entity(tableName = "ubicacion_conexion_desague")
data class UbicacionConexionDesague(
    @PrimaryKey(autoGenerate = true)
    val id_UCdesague: Int = 0,

    val nombre_UCdesague: String,
    val evidencia_UCdesague: String,
    val id_eps: Int
)

@Entity(tableName = "georreferencia_desague")
data class GeorreferenciaDesague(
    @PrimaryKey(autoGenerate = true)
    val id_geoDesague: Int = 0,

    val latitud_desague: Double,
    val longitud_desague: Double,
    val id_eps: Int
)

@Entity(
    tableName = "inspeccion_desague",
    foreignKeys = [
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class InspeccionDesague(
    @PrimaryKey(autoGenerate = true)
    val id_inspeccion_desague: Int = 0,

    val id_ficha: Int,
    val id_Cdesague: Int,
    val id_UCdesague: Int,
    val id_geoDesague: Int,
    val id_Udesague: Int,
    val id_eps: Int
)

/* =========================
   VERIFICADO
========================= */
@Entity(
    tableName = "verificado",
    foreignKeys = [
        ForeignKey(entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"]),
        ForeignKey(entity = Usuario::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_usuario"])
    ]
)
data class Verificado(
    @PrimaryKey
    val id_ficha: Int,
    val id_usuario: Int,
    val id_eps: Int,
    val informacion: String
)