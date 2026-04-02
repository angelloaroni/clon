package com.example.epsprograma.data.local

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.launch

@Dao
interface FichaDao {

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

    // ── Subtablas ──────────────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedidor(medidor: MedidorPredio): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedidores(medidores: List<MedidorPredio>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoPredio(geo: GeoPredio): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoConexion(geo: GeoreferenciaConexion): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoDesague(geo: GeoreferenciaDesague): Long

    // Inserción directa (uso interno / legacy)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidencias(evidencias: evidencia)

    // Actualización de un registro de evidencia existente
    @Update
    suspend fun actualizarEvidencia(evidencia: evidencia)

    @Transaction
    suspend fun upsertEvidencia(nueva: evidencia) {
        val existente = obtenerEvidenciaPorTipo(nueva.id_ficha, nueva.tipo_evidencia ?: return)
        if (existente != null) {
            actualizarEvidencia(nueva.copy(id_evidencia = existente.id_evidencia))
        } else {
            insertEvidencias(nueva)
        }
    }


    @Query("SELECT * FROM condicion_del_predio WHERE id_ficha = :idFicha")
    suspend fun obtenerCondicion(idFicha: Int): CondicionPredio?

    @Query("SELECT * FROM conexion_agua_predio WHERE id_ficha = :idFicha")
    suspend fun obtenerConexionAgua(idFicha: Int): ConexionAguaPredio?

    @Query("SELECT * FROM inspeccion_desague WHERE id_ficha = :idFicha")
    suspend fun obtenerDesague(idFicha: Int): InspeccionDesague?

    @Query("SELECT * FROM medidor_predio WHERE id_ficha = :idFicha LIMIT 1")
    suspend fun obtenerMedidor(idFicha: Int): MedidorPredio?

    @Query("SELECT * FROM medidor_predio WHERE id_ficha = :idFicha")
    suspend fun obtenerMedidoresDeFicha(idFicha: Int): List<MedidorPredio>

    @Query("SELECT * FROM ficha WHERE estaAcabado = 0 ORDER BY id_ficha DESC LIMIT 1")
    suspend fun obtenerUltimaFichaIncompleta(): Ficha?

    @Query("SELECT * FROM ficha WHERE estaAcabado = 1")
    suspend fun obtenerFichasParaEnviar(): List<Ficha>

    @Query("UPDATE ficha SET estaAcabado = 1 WHERE id_ficha = :idFicha")
    suspend fun marcarComoAcabado(idFicha: Int)

    @Query("DELETE FROM ficha WHERE id_ficha = :idFicha")
    suspend fun eliminarFicha(idFicha: Int)

    @Query("DELETE FROM ficha WHERE estaAcabado = 0 AND id_ficha != :idUltima")
    suspend fun borrarFichasIncompletasMenos(idUltima: Int)

    @Query("SELECT MAX(id_ficha) FROM ficha")
    suspend fun getUltimaFicha(): Int?

    @Query("SELECT * FROM evidencia")
    suspend fun getAllEvidencias(): List<evidencia>

    @Query("SELECT * FROM evidencia WHERE id_ficha = :idFicha AND tipo_evidencia = :tipo LIMIT 1")
    suspend fun obtenerEvidenciaPorTipo(idFicha: Int, tipo: String): evidencia?

    @Query("DELETE FROM medidor_predio WHERE id_ficha = :idFicha")
    suspend fun borrarMedidoresDeFicha(idFicha: Int)

    @Transaction
    @Query("SELECT * FROM ficha WHERE id_ficha = :idFicha")
    suspend fun obtenerFichaFull(idFicha: Int): FichaFullCompleta?

    // ── Transacciones ──────────────────────────────────────────────────────────

    @Transaction
    suspend fun guardarFichaCompleta(
        ficha:      Ficha,
        condicion:  CondicionPredio?,
        conexion:   ConexionAguaPredio?,
        desague:    InspeccionDesague?,
        verificado: Verificado?,
        medidores:  List<MedidorPredio>?
    ) {
        val idFicha = insertFicha(ficha).toInt()
        condicion?.let  { insertCondicion(it.copy(id_ficha  = idFicha)) }
        conexion?.let   { insertConexionAgua(it.copy(id_ficha = idFicha)) }
        desague?.let    { insertDesague(it.copy(id_ficha   = idFicha)) }
        verificado?.let { insertVerificado(it.copy(id_fichas = idFicha)) }
        medidores?.let  { insertMedidores(it.map { m -> m.copy(id_ficha = idFicha) }) }
    }
}

// ── Repository ─────────────────────────────────────────────────────────────────

class FichaRepository(private val dao: FichaDao) {
    suspend fun guardarTodo(
        ficha:      Ficha,
        condicion:  CondicionPredio?,
        conexion:   ConexionAguaPredio?,
        desague:    InspeccionDesague?,
        verificado: Verificado?,
        medidores:  List<MedidorPredio>?
    ) {
        dao.guardarFichaCompleta(ficha, condicion, conexion, desague, verificado, medidores)
    }
}

// ── ViewModel ──────────────────────────────────────────────────────────────────

class FichaViewModel(private val repo: FichaRepository) : ViewModel() {
    fun guardar(
        ficha:      Ficha,
        condicion:  CondicionPredio?,
        conexion:   ConexionAguaPredio?,
        desague:    InspeccionDesague?,
        verificado: Verificado?,
        medidores:  List<MedidorPredio>?
    ) {
        viewModelScope.launch {
            repo.guardarTodo(ficha, condicion, conexion, desague, verificado, medidores)
        }
    }
}