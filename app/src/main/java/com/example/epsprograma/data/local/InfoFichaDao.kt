package com.example.epsprograma.data.local

import android.util.Log
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.example.epsprograma.data.model.AppDatabase



@Dao
interface InfoFichaDao {

    @Query("INSERT INTO datos_conexion_impedimentos (id_Dconexion, nombre_Dconexion) VALUES (:id, :nombre)")
    suspend fun InsertarDatosConexion(id: Int, nombre: String): Unit

    @Query("SELECT * FROM datos_conexion_impedimentos")
    suspend fun SacarDatosConexion(): List<DatosConexionImpedimentos>


    @Query("INSERT INTO tipo_predio (id_tPredio, nombre_tPredio) VALUES (:id, :nombre)")
    suspend fun InstertarTiposPredio(id: Int, nombre: String): Unit

    @Query("SELECT * FROM tipo_predio")
    suspend fun SacarTiposPredio(): List<TipoPredio>


    @Query("INSERT INTO actividad_del_predio (id_acPredio, nombre_acPredio) VALUES (:id, :nombre)")
    suspend fun InsertarActividadPredio(id: Int, nombre: String): Unit

    @Query("SELECT * FROM actividad_del_predio")
    suspend fun SacarActividadPredio(): List<ActividadPredio>
    @Query("INSERT INTO ubicacion_conexion (id_Uconexion, nombre_Uconexion) VALUES (:id, :nombre)")
    suspend fun InsertarUbicacionConexionAgua(id: Int, nombre: String): Unit

    @Query("SELECT * FROM ubicacion_conexion")
    suspend fun SacarConexionAgua(): List<UbicacionConexion>
    @Query("INSERT INTO situacion_conexion (id_Sconexion, nombre_Sconexion) VALUES (:id, :nombre)")
    suspend fun InsertarSituacionConexion(id: Int, nombre: String): Unit

    @Query("SELECT * FROM situacion_conexion")
    suspend fun SacarSituacionConexion(): List<SituacionConexion>

    @Query("INSERT INTO lugar_conexion(id_Lconexion, nombre_Lconexion) VALUES (:id, :nombre)")
    suspend fun InsertarLugarConexion(id: Int, nombre: String): Unit

    @Query("SELECT * FROM lugar_conexion")
    suspend fun SacarLugarConexion(): List<LugarConexion>
    //falta la dataclass calificacion del estado

    @Query("INSERT INTO ubicacion_conexion_desague (id_UCdesague, nombre_UCdesague) VALUES (:id, :nombre)")
    suspend fun InsertarUbicacionDesague(id: Int, nombre: String): Unit

    @Query("SELECT * FROM ubicacion_conexion_desague")
    suspend fun SacarUbicacionDesague(): List<UbicacionConexionDesague>

    @Query("INSERT INTO estado_caja_desague (id_Cdesague, nombre_Cdesague) VALUES (:id, :nombre)")
    suspend fun InsertarEstadoCaja(id: Int, nombre: String): Unit

    @Query("SELECT * FROM estado_caja_desague")
    suspend fun SacarEstadoCaja(): List<EstadoCajaDesague>

    @Query("INSERT INTO uso_desague (id_Udesague, nombre_Udesague) VALUES (:id, :nombre)")
    suspend fun InsertarUsoDesague(id: Int, nombre: String): Unit

    @Query("SELECT * FROM uso_desague")
    suspend fun SacarUsoDesague(): List<UsoDesague>

    @Query("SELECT * FROM tipo_predio")
    suspend fun getTipoPredio(): List<TipoPredio>

    @Query("SELECT * FROM ACTIVIDAD_DEL_PREDIO")
    suspend fun getActividad(): List<ActividadPredio>

    @Query("SELECT * FROM ubicacion_conexion")
    suspend fun getUbicacion(): List<UbicacionConexion>

    @Query("SELECT * FROM situacion_conexion")
    suspend fun getSituacion(): List<SituacionConexion>

    @Query("SELECT * FROM lugar_conexion")
    suspend fun getLugar(): List<LugarConexion>

    @Query("SELECT * FROM ubicacion_conexion_desague")
    suspend fun getUbicacionDesague(): List<UbicacionConexionDesague>

    @Query("SELECT * FROM estado_caja_desague")
    suspend fun getEstadoCaja(): List<EstadoCajaDesague>

    @Query("SELECT * FROM uso_desague")
    suspend fun getUsoDesague(): List<UsoDesague>

    @Query("DELETE FROM tipo_predio")
    suspend fun deleteTipoPredio()

    @Query("DELETE FROM ACTIVIDAD_DEL_PREDIO")
    suspend fun deleteActividadPredio()

    @Query("DELETE FROM ubicacion_conexion")
    suspend fun deleteUbicacionConexion()

    @Query("DELETE FROM situacion_conexion")
    suspend fun deleteSituacionConexion()

    @Query("DELETE FROM lugar_conexion")
    suspend fun deleteLugarConexion()

    @Query("DELETE FROM ubicacion_conexion_desague")
    suspend fun deleteUbicacionConexionDesague()

    @Query("DELETE FROM estado_caja_desague")
    suspend fun deleteEstadoCajaDesague()

    @Query("DELETE FROM uso_desague")
    suspend fun deleteUsoDesague()

    @Query("DELETE FROM datos_conexion_impedimentos")
    suspend fun deleteDatosConexion()

    @Query("DELETE FROM ficha WHERE estaAcabado = 0")

    suspend fun borrarTodoMiCausa() {
        deleteTipoPredio()
        deleteActividadPredio()
        deleteUbicacionConexion()
        deleteSituacionConexion()
        deleteLugarConexion()
        deleteUbicacionConexionDesague()
        deleteEstadoCajaDesague()
        deleteUsoDesague()
        deleteDatosConexion()
    }
    @Transaction
    suspend fun insertarTodaLaInformacion(data: InfoPredioData){
        borrarTodoMiCausa()

        data.condicionPredio.forEach { InstertarTiposPredio(it.id_tPredio, it.nombre_tPredio ?: "") }
        data.actividadPredio.forEach { InsertarActividadPredio(it.id_acPredio, it.nombre_acPredio ?: "") }
        data.ubicacionConexionAgua.forEach { InsertarUbicacionConexionAgua(it.id_Uconexion, it.nombre_Uconexion ?: "") }
        data.situacionConexionAgua.forEach { InsertarSituacionConexion(it.id_Sconexion, it.nombre_Sconexion ?: "") }
        data.lugarConexion.forEach { InsertarLugarConexion(it.id_Lconexion, it.nombre_Lconexion ?: "") }
        data.datosConexionImpedimentos.forEach { InsertarDatosConexion(it.id_Dconexion, it.nombre_Dconexion ?: "") }
        data.ubicacionConexionDesague.forEach { InsertarUbicacionDesague(it.id_UCdesague, it.nombre_UCdesague ?: "") }
        data.usoDesague.forEach { InsertarUsoDesague(it.id_Udesague, it.nombre_Udesague ?: "")  }
    }

    @Transaction
    suspend fun getTodoMiCausa(): InfoPredioData {
        return InfoPredioData(
            condicionPredio = getTipoPredio(),
            actividadPredio = getActividad(),
            ubicacionConexionAgua = getUbicacion(),
            situacionConexionAgua = getSituacion(),
            datosConexionImpedimentos = SacarDatosConexion(),
            lugarConexion = getLugar(),
            ubicacionConexionDesague = getUbicacionDesague(),
            usoDesague = getUsoDesague()
        )
    }
}