package com.example.epsprograma.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface VerificadorDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerificado(Verificado: Verificado): Long

    @Query("DELETE FROM verificado")
    suspend fun eliminarTodos()
}