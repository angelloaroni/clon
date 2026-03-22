package com.example.epsprograma.data.local

import androidx.room.*

@Dao
interface CondicionPredioDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(condicion: CondicionPredio)

    @Query("SELECT * FROM condicion_del_predio WHERE id_ficha = :idFicha")
    suspend fun obtenerPorFicha(idFicha: Int): CondicionPredio?

    @Query("DELETE FROM condicion_del_predio WHERE id_ficha = :idFicha")
    suspend fun eliminarPorFicha(idFicha: Int)
}
