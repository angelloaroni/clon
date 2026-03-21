package com.example.epsprograma.data.local


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.launch

@Dao
// =========================
// DAO PRINCIPAL
// =========================
interface FichaDao {

    // -------- INSERTS BASE --------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFicha(ficha: Ficha): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCondicion(condicion: CondicionPredio)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConexionAgua(conexion: ConexionAguaPredio)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesague(desague: InspeccionDesague)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerificado(verificado: Verificado)


    // -------- SUBTABLAS --------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedidores(medidores: List<MedidorPredio>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoPredio(geo: GeoPredio): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoConexion(geo: GeoreferenciaConexion): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoDesague(geo: GeoreferenciaDesague): Long

    @Query("SELECT * FROM condicion_del_predio WHERE ")
    // =========================
    // GUARDADO COMPLETO
    // =========================

    @Transaction
    suspend fun guardarFichaCompleta(
        ficha: Ficha,
        condicion: CondicionPredio?,
        conexion: ConexionAguaPredio?,
        desague: InspeccionDesague?,
        verificado: Verificado?,
        medidores: List<MedidorPredio>?
    ) {

        // 1. Guardar ficha
        val idFicha = insertFicha(ficha).toInt()

        // 2. Condicion del predio
        condicion?.let {
            insertCondicion(it.copy(id_ficha = idFicha))
        }

        // 3. Conexion agua
        conexion?.let {
            insertConexionAgua(it.copy(id_ficha = idFicha))
        }

        // 4. Desague
        desague?.let {
            insertDesague(it.copy(id_ficha = idFicha))
        }

        // 5. Verificado
        verificado?.let {
            insertVerificado(it.copy(id_ficha = idFicha))
        }

        // 6. Medidores (1:N)
        medidores?.let {
            insertMedidores(it.map { m -> m.copy(id_ficha = idFicha) })
        }
    }
}


// =========================
// USO DESDE VIEWMODEL
// =========================

class FichaRepository(private val dao: FichaDao) {

    suspend fun guardarTodo(
        ficha: Ficha,
        condicion: CondicionPredio?,
        conexion: ConexionAguaPredio?,
        desague: InspeccionDesague?,
        verificado: Verificado?,
        medidores: List<MedidorPredio>?
    ) {
        dao.guardarFichaCompleta(
            ficha,
            condicion,
            conexion,
            desague,
            verificado,
            medidores
        )
    }
}


// =========================
// VIEWMODEL EJEMPLO
// =========================

class FichaViewModel(private val repo: FichaRepository) : ViewModel() {

    fun guardar(
        ficha: Ficha,
        condicion: CondicionPredio?,
        conexion: ConexionAguaPredio?,
        desague: InspeccionDesague?,
        verificado: Verificado?,
        medidores: List<MedidorPredio>?
    ) {
        viewModelScope.launch {
            repo.guardarTodo(
                ficha,
                condicion,
                conexion,
                desague,
                verificado,
                medidores
            )
        }
    }
}