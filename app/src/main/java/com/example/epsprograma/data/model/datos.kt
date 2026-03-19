package com.example.epsprograma.data.local

import androidx.room.*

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

@Entity(
    tableName = "ficha",
)
data class Ficha(
    @PrimaryKey(autoGenerate = true)
    val id_ficha: Int = 0,
    val nombre_inspector: String?,
    val id_inspector: Int?,
    val DNI_inspector: String?,
    val firma_inspector: String?,
    val id_eps: Int
)

@Entity(tableName = "tipo_predio")
data class TipoPredio(
    @PrimaryKey(autoGenerate = true)
    val id_tPredio: Int = 0,
    val nombre_tPredio: String?,
    val id_eps: Int
)

@Entity(tableName = "actividad_del_predio")
data class ActividadPredio(
    @PrimaryKey(autoGenerate = true)
    val id_acPredio: Int = 0,
    val nombre_acPredio: String?,
    val id_eps: Int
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

        // 🔑 relación 1:1 con ficha
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),

        // 📦 catálogos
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

    // 🔑 PK + FK
    val id_ficha: Int,

    // 🔗 relaciones (catálogos)
    val id_tPredio: Int?,
    val predio_habitado: Boolean,
    val id_acPredio: Int?,
    val evidencia_predio: String?,
    val id_geoPredio: Int?,

    // 🔐 multi EPS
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
    val evidencia_medidor: String?,
    val id_eps: Int
)

@Entity(
    tableName = "ubicacion_conexion",
)
data class UbicacionConexion(
    @PrimaryKey(autoGenerate = true)
    val id_Uconexion: Int = 0,
    val nombre_Uconexion: String?,
    val id_eps: Int
)

@Entity(
    tableName = "georeferencia_conexion",
)
data class GeoreferenciaConexion(
    @PrimaryKey(autoGenerate = true)
    val id_geoConexion: Int = 0,
    val latitud_conexion: Double?,
    val longitud_conexion: Double?,
    val id_eps: Int
)

@Entity(
    tableName = "situacion_conexion",
)
data class SituacionConexion(
    @PrimaryKey(autoGenerate = true)
    val id_Sconexion: Int = 0,
    val nombre_Sconexion: String?,
    val evidencia_Sconexion: String?,
    val id_eps: Int
)

@Entity(
    tableName = "estado_caja",
)
data class EstadoCaja(
    @PrimaryKey(autoGenerate = true)
    val id_estado_caja: Int = 0,
    val caja: String?,
    val marco_tapa: String?,
    val id_eps: Int
)


@Entity(
    tableName = "lugar_conexion",
)
data class LugarConexion(
    @PrimaryKey(autoGenerate = true)
    val id_Lconexion: Int = 0,
    val nombre_Lconexion: String?,
    val evidencia_Lconexion: String?,
    val id_eps: Int
)

@Entity(
    tableName = "datos_conexion_impedimentos",
)
data class DatosConexionImpedimentos(
    @PrimaryKey(autoGenerate = true)
    val id_Dconexion: Int = 0,
    val nombre_Dconexion: String?,
    val evidencia_Dconexion: String?,
    val id_eps: Int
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

    // 🔑 1:1 con ficha
    val id_ficha: Int,

    // 🔗 relaciones
    val id_Uconexion: Int?,
    val id_geoConexion: Int?,
    val id_Sconexion: Int?,
    val id_estado_caja: Int?,
    val id_Lconexion: Int?,
    val id_Dconexion: Int?,

    // 📸 datos propios
    val evidencia_conexion: String?,

    val material_pista: String?,
    val evidencia_material_pista: String?,

    val material_vereda: String?,
    val evidencia_material_vereda: String?,

    // 🔐 multi EPS
    val id_eps: Int
)

@Entity(
    tableName = "estado_caja_desague",
)
data class EstadoCajaDesague(
    @PrimaryKey(autoGenerate = true)
    val id_Cdesague: Int = 0,
    val nombre_Cdesague: String?,
    val evidencia_Cdesague: String?,
    val id_eps: Int
)

@Entity(
    tableName = "ubicacion_conexion_desague",
)
data class UbicacionConexionDesague(
    @PrimaryKey(autoGenerate = true)
    val id_UCdesague: Int = 0,
    val nombre_UCdesague: String?,
    val evidencia_UCdesague: String?,
    val id_eps: Int
)

@Entity(
    tableName = "georreferencia_desague",
)
data class GeoreferenciaDesague(
    @PrimaryKey(autoGenerate = true)
    val id_geoDesague: Int = 0,
    val latitud_desague: Double?,
    val longitud_desague: Double?,
    val id_eps: Int
)

@Entity(
    tableName = "uso_desague",
)
data class UsoDesague(
    @PrimaryKey(autoGenerate = true)
    val id_Udesague: Int = 0,
    val nombre_Udesague: String?,
    val evidencia_Udesague: String?,
    val id_eps: Int
)

@Entity(
    tableName = "inspeccion_desague",
    primaryKeys = ["id_ficha"],
    foreignKeys = [

        // 🔑 relación 1:1 con ficha
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),

        // 📦 catálogos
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

    // 🔑 PK
    val id_ficha: Int,

    // 🔗 relaciones
    val id_Cdesague: Int?,
    val id_UCdesague: Int?,
    val id_geoDesague: Int?,
    val id_Udesague: Int?,

    // 🔐 multi EPS
    val id_eps: Int
)

@Entity(
    tableName = "verificado",
    primaryKeys = ["id_ficha"],
    foreignKeys = [

        // 🔑 relación 1:1 con ficha
        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id_ficha"],
            childColumns = ["id_ficha"],
            onDelete = ForeignKey.CASCADE
        ),

        // 👤 usuario que verifica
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

    // 🔑 PK (1:1 con ficha)
    val id_ficha: Int,

    // 🔗 relaciones
    val id_usuario: Int,

    // 🔐 EPS
    val id_eps: Int,

    // 📝 info adicional
    val informacion: String?
)