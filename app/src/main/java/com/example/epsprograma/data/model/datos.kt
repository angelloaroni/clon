package com.example.epsprograma.data.local

import androidx.room.*
import com.google.gson.annotations.SerializedName

/* =========================
   USUARIO
========================= */
@Entity(
    tableName = "usuario",
    primaryKeys = ["id_usuario"]
)
data class Usuario(
    val id_usuario: Int,
    val codigo_usuario: String?,
    val dni_usuario: String?,
    val nombre_completo: String?,
    val id_eps: Int,
    val cargo_usuario: String?,
    val firma: String?
)

data class usuarioPE(
    val status: Int,
    val message: String,
    val data: Usuario?
)

data class InfoPE(
    val status: Int,
    val message: String?,
    val data: InfoPredioData?,
)

data class InfoPredioData(
    val condicionPredio: List<TipoPredio>,
    val actividadPredio: List<ActividadPredio>,
    val ubicacionConexionAgua: List<UbicacionConexion>,
    val situacionConexionAgua: List<SituacionConexion>,
    val lugarConexion: List<LugarConexion>,
    val datosConexionImpedimentos: List<DatosConexionImpedimentos>,
    val ubicacionConexionDesague: List<UbicacionConexionDesague>,
    val usoDesague: List<UsoDesague>
)

@Entity(
    tableName = "ficha",
    foreignKeys = [ForeignKey(
        entity = Suministro::class,
        parentColumns = ["id_suministro"],
        childColumns = ["id_suministro"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Ficha(
    @PrimaryKey(autoGenerate = true)
    val id_ficha: Int = 0,
    val nombre_inspector: String?,
    val id_inspector: Int?,
    val DNI_inspector: String?,
    val firma_inspector: String?,
    val id_eps: Int,
    val id_suministro: Int,
    // true cuando el inspector termina de llenar todas las secciones y presiona "Enviar"
    val estaAcabado: Boolean
)

@Entity(tableName = "Suministro")
data class Suministro(
    @PrimaryKey(autoGenerate = true)
    val id_suministro: Int = 0,
    val id_ruta: Int?,
    val codigo_usuario: String?,
    val nombre_completo: String?,
    val direccion: String?,
    val referencia_direccion: String?,
    val latitud_predio: Double?,
    val longitud_predio: Double?,
)

@Entity(
    tableName = "tipo_predio",
    primaryKeys = ["id_tPredio"]
)
data class TipoPredio(
    val id_tPredio: Int,
    val nombre_tPredio: String?,
)

@Entity(
    tableName = "actividad_del_predio",
    primaryKeys = ["id_acPredio"]
)
data class ActividadPredio(
    val id_acPredio: Int,
    val nombre_acPredio: String?
)

@Entity(tableName = "georeferencia_predio")
data class GeoPredio(
    @PrimaryKey(autoGenerate = true)
    val id_geoPredio: Int = 0,
    val latitud_predio: Double?,
    val longitud_predio: Double?,
    val id_eps: Int
)

@Entity(
    tableName = "condicion_del_predio",
    primaryKeys = ["id_ficha"],
    foreignKeys = [
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TipoPredio::class,
            parentColumns = ["id_tPredio"],
            childColumns = ["id_tPredio"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ActividadPredio::class,
            parentColumns = ["id_acPredio"],
            childColumns = ["id_acPredio"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = GeoPredio::class,
            parentColumns = ["id_geoPredio"],
            childColumns = ["id_geoPredio"],
            onDelete = ForeignKey.SET_NULL
        ),
    ],
    indices = [
        Index("id_tPredio"),
        Index("id_acPredio"),
        Index("id_geoPredio"),
        Index("id_eps")
    ]
)
data class CondicionPredio(
    val id_ficha: Int,
    @SerializedName("id_tPredio") val id_tPredio: Int?,
    val predio_habitado: Boolean,
    @SerializedName("id_acPredio") val id_acPredio: Int?,
    val id_geoPredio: Int?,
    val id_eps: Int
)

@Entity(
    tableName = "medidor_predio",
    foreignKeys = [
        ForeignKey(
            entity = CondicionPredio::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedidorPredio(
    @PrimaryKey(autoGenerate = true)
    val id_medidor_predio: Int = 0,
    val id_ficha: Int,
    val numero_medidor: String?,
    val lectura_medidor: Double?,
    val id_eps: Int
)

@Entity(
    tableName = "ubicacion_conexion",
    primaryKeys = ["id_Uconexion"]
)
data class UbicacionConexion(
    val id_Uconexion: Int,
    val nombre_Uconexion: String?,
)

@Entity(tableName = "georeferencia_conexion")
data class GeoreferenciaConexion(
    @PrimaryKey(autoGenerate = true)
    val id_geoConexion: Int = 0,
    val latitud_conexion: Double?,
    val longitud_conexion: Double?,
    val id_eps: Int
)

@Entity(
    tableName = "situacion_conexion",
    primaryKeys = ["id_Sconexion"]
)
data class SituacionConexion(
    val id_Sconexion: Int,
    val nombre_Sconexion: String?
)

@Entity(
    tableName = "estado_caja",
    primaryKeys = ["id_estado_caja"]
)
data class EstadoCaja(
    val id_estado_caja: Int = 0,
    val caja: String?,
    val marco_tapa: String?
)

@Entity(
    tableName = "lugar_conexion",
    primaryKeys = ["id_Lconexion"]
)
data class LugarConexion(
    val id_Lconexion: Int,
    val nombre_Lconexion: String?
)

@Entity(
    tableName = "datos_conexion_impedimentos",
    primaryKeys = ["id_Dconexion"]
)
data class DatosConexionImpedimentos(
    val id_Dconexion: Int,
    val nombre_Dconexion: String?
)

@Entity(
    tableName = "conexion_agua_predio",
    primaryKeys = ["id_ficha"],
    foreignKeys = [
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UbicacionConexion::class,
            parentColumns = ["id_Uconexion"],
            childColumns = ["id_Uconexion"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = GeoreferenciaConexion::class,
            parentColumns = ["id_geoConexion"],
            childColumns = ["id_geoConexion"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = SituacionConexion::class,
            parentColumns = ["id_Sconexion"],
            childColumns = ["id_Sconexion"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = EstadoCaja::class,
            parentColumns = ["id_estado_caja"],
            childColumns = ["id_estado_caja"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = LugarConexion::class,
            parentColumns = ["id_Lconexion"],
            childColumns = ["id_Lconexion"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DatosConexionImpedimentos::class,
            parentColumns = ["id_Dconexion"],
            childColumns = ["id_Dconexion"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class ConexionAguaPredio(
    val id_ficha: Int,
    val id_Uconexion: Int?,
    val id_geoConexion: Int?,
    val id_Sconexion: Int?,
    val id_estado_caja: Int?,
    val id_Lconexion: Int?,
    val id_Dconexion: Int?,
    val id_UCdesague_agua: Int?,
    val material_pista: String?,
    val material_vereda: String?,
    // Calificación del estado (texto libre)
    val calificacion_estado_caja: String?,
    val calificacion_marco_tapa: String?,
    val id_eps: Int
)

@Entity(
    tableName = "estado_caja_desague",
    primaryKeys = ["id_Cdesague"]
)
data class EstadoCajaDesague(
    val id_Cdesague: Int,
    val nombre_Cdesague: String?
)

@Entity(
    tableName = "ubicacion_conexion_desague",
    primaryKeys = ["id_UCdesague"]
)
data class UbicacionConexionDesague(
    val id_UCdesague: Int,
    val nombre_UCdesague: String?
)

@Entity(tableName = "georreferencia_desague")
data class GeoreferenciaDesague(
    @PrimaryKey(autoGenerate = true)
    val id_geoDesague: Int = 0,
    val latitud_desague: Double?,
    val longitud_desague: Double?,
    val id_eps: Int
)

@Entity(
    tableName = "uso_desague",
    primaryKeys = ["id_Udesague"]
)
data class UsoDesague(
    val id_Udesague: Int,
    val nombre_Udesague: String?
)

@Entity(
    tableName = "inspeccion_desague",
    primaryKeys = ["id_ficha"],
    foreignKeys = [
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EstadoCajaDesague::class,
            parentColumns = ["id_Cdesague"],
            childColumns = ["id_Cdesague"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UbicacionConexionDesague::class,
            parentColumns = ["id_UCdesague"],
            childColumns = ["id_UCdesague"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = GeoreferenciaDesague::class,
            parentColumns = ["id_geoDesague"],
            childColumns = ["id_geoDesague"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UsoDesague::class,
            parentColumns = ["id_Udesague"],
            childColumns = ["id_Udesague"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("id_Cdesague"),
        Index("id_UCdesague"),
        Index("id_geoDesague"),
        Index("id_Udesague"),
        Index("id_eps")
    ]
)
data class InspeccionDesague(
    val id_ficha: Int,
    val id_Cdesague: Int?,
    val marco_tapa_desague: Int?,
    val id_UCdesague: Int?,
    val id_geoDesague: Int?,
    val id_Udesague: Int?,
    val id_eps: Int,
    // Calificación del estado (texto libre, no FK)
    val calificacion_estado_caja: String?,
    val calificacion_marco_tapa: String?
)

@Entity(
    tableName = "verificado",
    primaryKeys = ["id_ficha"],
    foreignKeys = [
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_usuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("id_usuario"),
        Index("id_eps")
    ]
)
data class Verificado(
    val id_ficha: Int,
    val id_usuario: Int,
    val id_eps: Int,
    val informacion: String?
)

@Entity(
    tableName = "evidencia",
    foreignKeys = [ForeignKey(
        entity = Ficha::class,
        parentColumns = ["id_ficha"],
        childColumns = ["id_ficha"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class evidencia(
    @PrimaryKey(autoGenerate = true)
    val id_evidencia: Int = 0,
    val tipo_evidencia: String?,
    val ruta_evidencia: String?,
    val url_archivo: String?,
    val peso_archivo_kb: Int?,
    val hash_integridad: String?,
    val fecha_registo: String?,
    val id_ficha: Int
)

data class FichaEnvio(
    val ficha: Ficha,
    val condicion_del_predio: CondicionPredio,
    val conexion_agua : ConexionAguaPredio?,
    val inspeccion_desague : InspeccionDesague?,
    val medidores: List<MedidorPredio>?,
    val evidencias: List<evidencia>?
)