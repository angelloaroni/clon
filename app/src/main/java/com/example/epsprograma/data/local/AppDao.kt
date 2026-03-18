package com.example.epsprograma.data.local


import androidx.room.*
@Dao
interface AppDao {

    // INSERTS
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarUsuario(usuario: Usuario)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarFicha(ficha: Ficha)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCondicion(condicion: CondicionPredio)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarConexion(conexion: ConexionAgua)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarVerificado(verificado: Verificado)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTipoPredio(predio: TipoPredio)

    // GET SIMPLE
    @Query("SELECT * FROM ficha")
    suspend fun obtenerFichas(): List<Ficha>

    // GET RELACIONAL 🔥
    @Transaction
    @Query("SELECT * FROM ficha WHERE id_ficha = :id")
    suspend fun obtenerFichaCompleta(id: Int): FichaCompleta
}