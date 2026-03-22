package com.example.epsprograma.data.local

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.launch

@Dao
interface FichaDao {

    // ─────────────────────────────────────────────────────────────────
    // FICHA
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO ficha (nombre_inspector, id_inspector, DNI_inspector, firma_inspector, id_eps, id_suministro, estaAcabado) VALUES (:nombreInspector, :idInspector, :dniInspector, :firmaInspector, :idEps, :idSuministro, 0)")
    suspend fun insertFichaBase(nombreInspector: String?, idInspector: Int?, dniInspector: String?, firmaInspector: String?, idEps: Int, idSuministro: Int): Long



    @Query("UPDATE ficha SET estaAcabado = 1 WHERE id_ficha = :idFicha")
    suspend fun marcarFichaTerminada(idFicha: Int)

    @Query("DELETE FROM ficha WHERE estaAcabado = 0")
    suspend fun borrarFichasIncompletas()

    // ─────────────────────────────────────────────────────────────────
    // SUMINISTRO
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO suministro (id_ruta, codigo_usuario, nombre_completo, direccion, referencia_direccion, latitud_predio, longitud_predio) VALUES (:idRuta, :codigoUsuario, :nombreCompleto, :direccion, :referenciaDireccion, :latitud, :longitud)")
    suspend fun insertSuministroBase(idRuta: Int?, codigoUsuario: String?, nombreCompleto: String?, direccion: String?, referenciaDireccion: String?, latitud: Double?, longitud: Double?): Long


    // ─────────────────────────────────────────────────────────────────
    // SECCION 1 — condicion_del_predio
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO condicion_del_predio (id_ficha, id_eps) VALUES (:idFicha, :idEps)")
    suspend fun insertCondicionBase(idFicha: Int, idEps: Int)



    @Query("UPDATE condicion_del_predio SET id_tPredio = :tipoPredio WHERE id_ficha = :idFicha")
    suspend fun updateTipoPredio(idFicha: Int, tipoPredio: Int?)

    @Query("UPDATE condicion_del_predio SET predio_habitado = :habitado WHERE id_ficha = :idFicha")
    suspend fun updatePredioHabitado(idFicha: Int, habitado: Boolean)

    @Query("UPDATE condicion_del_predio SET id_acPredio = :actividad WHERE id_ficha = :idFicha")
    suspend fun updateActividadPredio(idFicha: Int, actividad: Int?)

    @Query("UPDATE condicion_del_predio SET id_geoPredio = :geoId WHERE id_ficha = :idFicha")
    suspend fun updateGeoPredio(idFicha: Int, geoId: Int?)

    // ─────────────────────────────────────────────────────────────────
    // MEDIDOR (parte de sección 1)
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO medidor_predio (id_ficha, id_eps) VALUES (:idFicha, :idEps)")
    suspend fun insertMedidorBase(idFicha: Int, idEps: Int)



    @Query("UPDATE medidor_predio SET numero_medidor = :numero WHERE id_ficha = :idFicha")
    suspend fun updateNumeroMedidor(idFicha: Int, numero: String?)

    @Query("UPDATE medidor_predio SET lectura_medidor = :lectura WHERE id_ficha = :idFicha")
    suspend fun updateLecturaMedidor(idFicha: Int, lectura: Double?)

    // ─────────────────────────────────────────────────────────────────
    // SECCION 2 — conexion_agua_predio
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO conexion_agua_predio (id_ficha, id_eps) VALUES (:idFicha, :idEps)")
    suspend fun insertConexionBase(idFicha: Int, idEps: Int)

    @Query("UPDATE conexion_agua_predio SET id_Uconexion = :ubicacion WHERE id_ficha = :idFicha")
    suspend fun updateUbicacionConexion(idFicha: Int, ubicacion: Int?)

    @Query("UPDATE conexion_agua_predio SET id_Sconexion = :situacion WHERE id_ficha = :idFicha")
    suspend fun updateSituacionConexion(idFicha: Int, situacion: Int?)

    @Query("UPDATE conexion_agua_predio SET id_estado_caja = :estadoCaja WHERE id_ficha = :idFicha")
    suspend fun updateEstadoCaja(idFicha: Int, estadoCaja: Int?)

    @Query("UPDATE conexion_agua_predio SET id_Lconexion = :lugarConexion WHERE id_ficha = :idFicha")
    suspend fun updateLugarConexion(idFicha: Int, lugarConexion: Int?)

    @Query("UPDATE conexion_agua_predio SET id_Dconexion = :impedimento WHERE id_ficha = :idFicha")
    suspend fun updateImpedimentos(idFicha: Int, impedimento: Int?)

    @Query("UPDATE conexion_agua_predio SET material_pista = :material WHERE id_ficha = :idFicha")
    suspend fun updateMaterialPista(idFicha: Int, material: String?)

    @Query("UPDATE conexion_agua_predio SET material_vereda = :material WHERE id_ficha = :idFicha")
    suspend fun updateMaterialVereda(idFicha: Int, material: String?)

    @Query("UPDATE conexion_agua_predio SET id_geoConexion = :geoId WHERE id_ficha = :idFicha")
    suspend fun updateGeoConexion(idFicha: Int, geoId: Int?)

    // ─────────────────────────────────────────────────────────────────
    // SECCION 3 — inspeccion_desague
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO inspeccion_desague (id_ficha, id_eps) VALUES (:idFicha, :idEps)")
    suspend fun insertDesagueBase(idFicha: Int, idEps: Int)


    @Query("UPDATE inspeccion_desague SET id_Cdesague = :estadoCaja WHERE id_ficha = :idFicha")
    suspend fun updateEstadoCajaDesague(idFicha: Int, estadoCaja: Int?)

    @Query("UPDATE inspeccion_desague SET id_UCdesague = :ubicacion WHERE id_ficha = :idFicha")
    suspend fun updateUbicacionDesague(idFicha: Int, ubicacion: Int?)

    @Query("UPDATE inspeccion_desague SET id_geoDesague = :geoId WHERE id_ficha = :idFicha")
    suspend fun updateGeoDesague(idFicha: Int, geoId: Int?)

    @Query("UPDATE inspeccion_desague SET id_Udesague = :uso WHERE id_ficha = :idFicha")
    suspend fun updateUsoDesague(idFicha: Int, uso: Int?)

    // ─────────────────────────────────────────────────────────────────
    // VERIFICADO
    // ─────────────────────────────────────────────────────────────────

    @Query("INSERT INTO verificado (id_ficha, id_usuario, id_eps, informacion) VALUES (:idFicha, :idUsuario, :idEps, :informacion)")
    suspend fun insertVerificado(idFicha: Int, idUsuario: Int, idEps: Int, informacion: String?)

    @Query("SELECT *")

    @Transaction
    suspend fun iniciarFichaNueva(
        nombreInspector: String?,
        idInspector: Int?,
        dniInspector: String?,
        firmaInspector: String?,
        idEps: Int,
        idSuministro: Int
    ): Int {
        // 1. Borrar ficha incompleta anterior si existe
        borrarFichasIncompletas()

        // 2. Crear ficha nueva con estaAcabado = false
        val idFicha = insertFichaBase(
            nombreInspector = nombreInspector,
            idInspector     = idInspector,
            dniInspector    = dniInspector,
            firmaInspector  = firmaInspector,
            idEps           = idEps,
            idSuministro    = idSuministro
        ).toInt()

        // 3. Crear fila vacía en cada sección
        insertCondicionBase(idFicha, idEps)
        insertMedidorBase(idFicha, idEps)
        insertConexionBase(idFicha, idEps)
        insertDesagueBase(idFicha, idEps)

        return idFicha
    }
}

// =========================
// REPOSITORY
// =========================

class FichaRepository(private val dao: FichaDao) {

    suspend fun iniciar(
        nombreInspector: String?,
        idInspector: Int?,
        dniInspector: String?,
        firmaInspector: String?,
        idEps: Int,
        idSuministro: Int
    ): Int {
        return dao.iniciarFichaNueva(
            nombreInspector, idInspector, dniInspector,
            firmaInspector, idEps, idSuministro
        )
    }
}

// =========================
// VIEWMODEL
// =========================

class FichaViewModel(private val repo: FichaRepository) : ViewModel() {

    fun iniciar(
        nombreInspector: String?,
        idInspector: Int?,
        dniInspector: String?,
        firmaInspector: String?,
        idEps: Int,
        idSuministro: Int,
        onResult: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val idFicha = repo.iniciar(
                nombreInspector, idInspector, dniInspector,
                firmaInspector, idEps, idSuministro
            )
            onResult(idFicha)
        }
    }
}