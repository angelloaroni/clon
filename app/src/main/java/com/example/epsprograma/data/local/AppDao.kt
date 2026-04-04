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


    @Query("SELECT id_geoPredio FROM condicion_del_predio WHERE id_ficha = :idFicha")
    suspend fun obtenerIdGeoPredioDeCondicion(idFicha: Int): Int?

    @Query("SELECT id_geoConexion FROM conexion_agua_predio WHERE id_ficha = :idFicha")
    suspend fun obtenerIdGeoConexionDeAgua(idFicha: Int): Int?

    @Query("SELECT id_geoDesague FROM inspeccion_desague WHERE id_ficha = :idFicha")
    suspend fun obtenerIdGeoDesagueDeDesague(idFicha: Int): Int?

    @Query("DELETE FROM condicion_del_predio WHERE id_ficha = :idFicha")
    suspend fun borrarCondicion(idFicha: Int)

    @Query("DELETE FROM conexion_agua_predio WHERE id_ficha = :idFicha")
    suspend fun borrarConexionAgua(idFicha: Int)

    @Query("DELETE FROM inspeccion_desague WHERE id_ficha = :idFicha")
    suspend fun borrarDesague(idFicha: Int)

    @Query("DELETE FROM evidencia WHERE id_ficha = :idFicha")
    suspend fun borrarEvidencias(idFicha: Int)

    @Query("DELETE FROM otro WHERE id_ficha = :idFicha")
    suspend fun borrarOtros(idFicha: Int)

    @Query("DELETE FROM georeferencia_predio WHERE id_geoPredio = :id")
    suspend fun borrarGeoPredioById(id: Int)

    @Query("DELETE FROM georeferencia_conexion WHERE id_geoConexion = :id")
    suspend fun borrarGeoConexionById(id: Int)

    @Query("DELETE FROM georreferencia_desague WHERE id_geoDesague = :id")
    suspend fun borrarGeoDesagueById(id: Int)

    @Query("SELECT * FROM ficha WHERE estaAcabado = 0")
    suspend fun obtenerFichasIncompletas(): List<Ficha>

    @Query("DELETE FROM evidencia WHERE id_ficha = :idFicha AND tipo_evidencia IN (:tipos)")
    suspend fun borrarEvidenciasPorTipos(idFicha: Int, tipos: List<String>)

    @Query("DELETE FROM otro WHERE id_ficha = :idFicha AND tipo_otro IN (:tipos)")
    suspend fun borrarOtrosPorTipos(idFicha: Int, tipos: List<String>)

    // ── Resetea todos los datos de una ficha dejando la fila en tabla ficha intacta ──
    @Transaction
    suspend fun resetearFichaCompleta(idFicha: Int) {
        // Leer IDs de georeferencias antes de borrar las filas padre
        val idGeoPredio   = obtenerIdGeoPredioDeCondicion(idFicha)
        val idGeoConexion = obtenerIdGeoConexionDeAgua(idFicha)
        val idGeoDesague  = obtenerIdGeoDesagueDeDesague(idFicha)

        // Borrar tablas hijas
        borrarCondicion(idFicha)
        borrarConexionAgua(idFicha)
        borrarDesague(idFicha)
        borrarMedidoresDeFicha(idFicha)
        borrarEvidencias(idFicha)
        borrarOtros(idFicha)

        // Borrar georeferencias huérfanas
        idGeoPredio?.let   { borrarGeoPredioById(it) }
        idGeoConexion?.let { borrarGeoConexionById(it) }
        idGeoDesague?.let  { borrarGeoDesagueById(it) }
    }

    // ── Borra todas las fichas incompletas (estaAcabado=0) y todo lo asociado ──
    @Transaction
    suspend fun borrarTodasFichasIncompletas() {
        val fichas = obtenerFichasIncompletas()
        for (ficha in fichas) {
            resetearFichaCompleta(ficha.id_ficha)
            eliminarFicha(ficha.id_ficha)
        }
    }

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