package com.example.epsprograma.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface infoGeo {

    // ── Predio ────────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGeoPredioEntidad(geo: GeoPredio): Long

    @Update
    suspend fun actualizarGeoPredio(geo: GeoPredio)

    @Query("SELECT * FROM georeferencia_predio WHERE id_geoPredio = :id")
    suspend fun obtenerGeoPredio(id: Int): GeoPredio?

    @Query("SELECT * FROM georeferencia_predio")
    suspend fun SacarGeoPredio(): List<GeoPredio>

    @Query("DELETE FROM georeferencia_predio WHERE id_geoPredio = :id")
    suspend fun deleteGeoPredioById(id: Int)

    @Query("DELETE FROM georeferencia_predio")
    suspend fun deleteGeoPredio()

    // ── Conexión ──────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGeoConexionEntidad(geo: GeoreferenciaConexion): Long

    @Update
    suspend fun actualizarGeoConexion(geo: GeoreferenciaConexion)

    @Query("SELECT * FROM georeferencia_conexion WHERE id_geoConexion = :id")
    suspend fun obtenerGeoConexion(id: Int): GeoreferenciaConexion?

    @Query("SELECT * FROM georeferencia_conexion")
    suspend fun SacarGeoConexion(): List<GeoreferenciaConexion>

    @Query("DELETE FROM georeferencia_conexion WHERE id_geoConexion = :id")
    suspend fun deleteGeoConexionById(id: Int)

    @Query("DELETE FROM georeferencia_conexion")
    suspend fun deleteGeoConexion()

    // ── Desagüe ───────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGeoDesagueEntidad(geo: GeoreferenciaDesague): Long

    @Update
    suspend fun actualizarGeoDesague(geo: GeoreferenciaDesague)

    @Query("SELECT * FROM georreferencia_desague WHERE id_geoDesague = :id")
    suspend fun obtenerGeoDesague(id: Int): GeoreferenciaDesague?

    @Query("SELECT * FROM georreferencia_desague")
    suspend fun SacarGeoDesague(): List<GeoreferenciaDesague>

    @Query("DELETE FROM georreferencia_desague WHERE id_geoDesague = :id")
    suspend fun deleteGeoDesagueById(id: Int)

    @Query("DELETE FROM georreferencia_desague")
    suspend fun deleteGeoDesague()
}