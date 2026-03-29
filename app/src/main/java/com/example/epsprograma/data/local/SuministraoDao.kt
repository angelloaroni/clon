package com.example.epsprograma.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SuministraoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarSiNoExiste(suministro: Suministro)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLista(suministros: List<Suministro>)

    @Query("SELECT * FROM suministro WHERE id_suministro = :id")
    suspend fun obtenrPorId(id: Int): Suministro?

    @Query("SELECT * FROM suministro")
    suspend fun obtenerTodos(): List<Suministro>

    @Query("DELETE FROM suministro")
    suspend fun borrarTodo()
}