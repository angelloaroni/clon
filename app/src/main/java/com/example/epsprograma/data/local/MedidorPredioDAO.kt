package com.example.epsprograma.data.local

import androidx.room.*

@Dao
interface MedidorPredioDAO {

    // Busca un medidor existente por ficha Y tipo para reutilizar su id_medidorP
    @Query("SELECT * FROM medidor_predio WHERE id_ficha = :idFicha AND tipo_medidor = :tipo LIMIT 1")
    suspend fun obtenerPorFichaYTipo(idFicha: Int, tipo: String): MedidorPredio?

    @Query("SELECT * FROM medidor_predio WHERE id_ficha = :idFicha LIMIT 1")
    suspend fun obtenerPorFicha(idFicha: Int): MedidorPredio?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(medidor: MedidorPredio): Long

    @Update
    suspend fun actualizar(medidor: MedidorPredio)

    @Query("DELETE FROM medidor_predio WHERE id_ficha = :idFicha AND tipo_medidor = :tipo")
    suspend fun eliminarPorFichaYTipo(idFicha: Int, tipo: String)

    @Query("DELETE FROM medidor_predio WHERE id_ficha = :idFicha")
    suspend fun eliminarPorFicha(idFicha: Int)


    @Transaction
    suspend fun upsertPorTipo(medidor: MedidorPredio) {
        val existente = obtenerPorFichaYTipo(medidor.id_ficha, medidor.tipo_medidor)
        if (existente != null) {
            actualizar(medidor.copy(id_medidorP = existente.id_medidorP))
        } else {
            insertar(medidor)
        }
    }
}