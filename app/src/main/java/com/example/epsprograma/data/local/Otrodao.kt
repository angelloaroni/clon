package com.example.epsprograma.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// FIX #5: DAO completo para la tabla `otro`
@Dao
interface OtroDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOtro(otro: Otro): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLista(otros: List<Otro>)

    @Query("SELECT * FROM otro WHERE id_ficha = :idFicha")
    suspend fun obtenerPorFicha(idFicha: Int): List<Otro>

    @Query("DELETE FROM otro WHERE id_ficha = :idFicha")
    suspend fun eliminarPorFicha(idFicha: Int)
}