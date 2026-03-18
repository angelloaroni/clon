package com.example.epsprograma.data.local

import androidx.room.*

data class FichaCompleta(
    @Embedded val ficha: Ficha,

    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val condiciones: List<CondicionPredio>,

    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val conexiones: List<ConexionAgua>,

    @Relation(
        parentColumn = "id_ficha",
        entityColumn = "id_ficha"
    )
    val desagues: List<InspeccionDesague>

)
data class Tipo_predio_completo(
    @Embedded val condicionPredio: CondicionPredio,

    @Relation(
        parentColumn = "id_tPredio",
        entityColumn = "id_tPredio"
    )
    val condicion: List<TipoPredio>,

    @Relation(
        parentColumn = "id_acPredio",
        entityColumn = "id_acPredio"
    )
    val activadaPredio: List<ActividadPredio>,

    @Relation(
        parentColumn = "id_geoPredio",
        entityColumn = "id_geoPredio"
    )
    val geoPredio: List<GeoreferenciaPredio>

)

data class Medidor_predio(
    @Embedded val medidorPredio: MedidorPredio,

    @Relation(
        parentColumn = "id_condicion_predio",
        entityColumn = "id_condicion_predio"
    )
    val condicion: List<CondicionPredio>,


    )

data class Conexion_Agua(
    @Embedded val medidorPredio: MedidorPredio,

    @Relation(
        parentColumn = "id_condicion_predio",
        entityColumn = "id_condicion_predio"
    )
    val condicion: List<CondicionPredio>,


    )