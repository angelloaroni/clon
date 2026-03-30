package com.example.epsprograma.data.local
import androidx.room.Query
import androidx.room.Dao

@Dao
interface infoGeo{

    @Query("INSERT INTO georeferencia_predio (id_geoPredio, latitud_predio, longitud_predio, id_eps) VALUES (:id, :latitud, :longitud, :id_eps)")
    suspend fun InsertarGeoPredio(id: Int, latitud: Double, longitud: Double, id_eps: Int): Unit

    @Query("INSERT INTO georeferencia_conexion(id_geoConexion, latitud_conexion, longitud_conexion, id_eps) VALUES (:id, :latitud, :longitud, :id_eps)")
    suspend fun insertarGeoConexion(id: Int, latitud: Double, longitud: Double, id_eps: Int): Unit

    @Query("INSERT INTO georreferencia_desague(id_geoDesague, latitud_desague, longitud_desague, id_eps) VALUES (:id, :latitud, :longitud, :id_eps)")
    suspend fun insertarGeoDesague(id: Int, latitud: Double, longitud: Double, id_eps: Int): Unit

    @Query("SELECT * FROM georeferencia_predio")
    suspend fun SacarGeoPredio(): List<GeoPredio>

    @Query("DELETE FROM georeferencia_predio")
    suspend fun deleteGeoPredio()

    @Query("SELECT * FROM georeferencia_conexion")
    suspend fun SacarGeoConexion(): List<GeoreferenciaConexion>

    @Query("DELETE FROM georeferencia_conexion")
    suspend fun deleteGeoConexion()

    @Query("SELECT * FROM georreferencia_desague")
    suspend fun SacarGeoDesague(): List<GeoreferenciaDesague>

    @Query("DELETE FROM georreferencia_desague")
    suspend fun deleteGeoDesague()

}