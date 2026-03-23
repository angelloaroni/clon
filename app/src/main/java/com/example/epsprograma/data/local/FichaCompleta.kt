package com.example.epsprograma.data.local

import androidx.room.*

data class FichaCompleta(

    @Embedded val ficha: Ficha,

    // 🏠 Condición del predio (1:1)
    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val condicion: CondicionPredio?,

    // 💧 Conexión agua (1:1)
    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val conexionAgua: ConexionAguaPredio?,

    // 🚽 Desagüe (1:1)
    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val desague: InspeccionDesague?,

    // 👤 Verificación (1:1)
    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val verificado: Verificado?,

    @Relation(
        parentColumn = "id_suministro",
        entityColumn = "id_suministro"
    ) val suministro: Suministro?
)

data class CondicionPredioCompleta(

    @Embedded val condicion: CondicionPredio,

    @Relation(
        parentColumn = "id_tPredio",
        entityColumn = "id_tPredio"
    )
    val tipoPredio: TipoPredio?,

    @Relation(
        parentColumn = "id_acPredio",
        entityColumn = "id_acPredio"
    )
    val actividad: ActividadPredio?,

    @Relation(
        parentColumn = "id_geoPredio",
        entityColumn = "id_geoPredio"
    )
    val georeferencia: GeoPredio?,

    // 🔥 1:N medidores corregido para que Room encuentre la columna en la entidad MedidorPredio
    @Relation(
        entity = MedidorPredio::class,
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val medidores: List<MedidorPredio>
)

data class ConexionAguaCompleta(

    @Embedded val conexion: ConexionAguaPredio,

    @Relation(
        parentColumn = "id_Uconexion",
        entityColumn = "id_Uconexion"
    )
    val ubicacion: UbicacionConexion?,

    @Relation(
        parentColumn = "id_geoConexion",
        entityColumn = "id_geoConexion"
    )
    val georeferencia: GeoreferenciaConexion?,

    @Relation(
        parentColumn = "id_Sconexion",
        entityColumn = "id_Sconexion"
    )
    val situacion: SituacionConexion?,

    @Relation(
        parentColumn = "id_estado_caja",
        entityColumn = "id_estado_caja"
    )
    val estadoCaja: EstadoCaja?,

    @Relation(
        parentColumn = "id_Lconexion",
        entityColumn = "id_Lconexion"
    )
    val lugar: LugarConexion?,

    @Relation(
        parentColumn = "id_Dconexion",
        entityColumn = "id_Dconexion"
    )
    val impedimentos: DatosConexionImpedimentos?
)

data class InspeccionDesagueCompleta(

    @Embedded val inspeccion: InspeccionDesague,

    @Relation(
        parentColumn = "id_Cdesague",
        entityColumn = "id_Cdesague"
    )
    val estadoCaja: EstadoCajaDesague?,

    @Relation(
        parentColumn = "id_UCdesague",
        entityColumn = "id_UCdesague"
    )
    val ubicacion: UbicacionConexionDesague?,

    @Relation(
        parentColumn = "id_geoDesague",
        entityColumn = "id_geoDesague"
    )
    val georeferencia: GeoreferenciaDesague?,

    @Relation(
        parentColumn = "id_Udesague",
        entityColumn = "id_Udesague"
    )
    val uso: UsoDesague?
)

data class VerificadoCompleto(

    @Embedded val verificado: Verificado,

    @Relation(
        parentColumn = "id_usuario",
        entityColumn = "id_usuario"
    )
    val usuario: Usuario,

    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val ficha: Ficha
)

data class FichaFullCompleta(

    @Embedded val ficha: Ficha,

    @Relation(
        entity = CondicionPredio::class,
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val condicion: CondicionPredioCompleta?,

    @Relation(
        entity = ConexionAguaPredio::class,
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val conexionAgua: ConexionAguaCompleta?,

    @Relation(
        entity = InspeccionDesague::class,
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val desague: InspeccionDesagueCompleta?,

    @Relation(
        entity = Verificado::class,
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val verificado: VerificadoCompleto?
)