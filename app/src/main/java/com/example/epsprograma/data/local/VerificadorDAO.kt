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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFichaPlano(FichaPlano: FichaPlanoPeMiCausa): Long

    @Query("SELECT * FROM ficha_plano")
    suspend fun getFichaPlano(): List<FichaPlanoPeMiCausa>

    @Query("DELETE FROM ficha_plano WHERE id_ficha = :idFicha")
    suspend fun eliminarFichaPlano(idFicha: Int)

    @Query("DELETE FROM ficha_plano")
    suspend fun eliminarFichasPlano()

    // ── Nuevos para sincronización offline de verificaciones ──────────────────
    @Query("SELECT * FROM verificado")
    suspend fun getVerificadosPendientes(): List<Verificado>

    @Query("DELETE FROM verificado WHERE id_fichas = :idFicha")
    suspend fun eliminarVerificado(idFicha: Int)
}