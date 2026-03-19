package com.example.epsprograma.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UsuarioDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsuario(Usuario: Usuario): Long

    @Query("SELECT * FROM usuario")
    suspend fun getUsuarios(): List<Usuario>

    @Query("DELETE FROM usuario") // elimina todos los registros
    suspend fun eliminarTodos()
}