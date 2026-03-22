package com.example.epsprograma.data.local

import androidx.room.*

@Dao
interface MedidorPredioDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(medidor: MedidorPredio)

    @Query("SELECT * FROM medidor_predio WHERE id_ficha = :idFicha LIMIT 1")
    suspend fun obtenerPorFicha(idFicha: Int): MedidorPredio?

    @Query("DELETE FROM medidor_predio WHERE id_ficha = :idFicha")
    suspend fun eliminarPorFicha(idFicha: Int)
}
