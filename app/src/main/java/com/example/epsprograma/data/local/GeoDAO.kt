package com.example.epsprograma.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// GeoDAO completamente reescrito con @Insert en lugar de raw SQL INSERT.
// El bug original usaba idFicha como id_geoPredio en un INSERT directo,
// lo que causaba colisiones de PK y coordenadas nunca vinculadas a la entidad padre.
// Ahora @Insert devuelve el rowId autogenerado para que UtilizarCamara
// pueda guardarlo en condicion_del_predio / conexion_agua / inspeccion_desague.
@Dao
interface infoGeo {

    // ── Predio ────────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGeoPredioEntidad(geo: GeoPredio): Long

    @Query("SELECT * FROM georeferencia_predio")
    suspend fun SacarGeoPredio(): List<GeoPredio>

    @Query("DELETE FROM georeferencia_predio")
    suspend fun deleteGeoPredio()

    // ── Conexión ──────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGeoConexionEntidad(geo: GeoreferenciaConexion): Long

    @Query("SELECT * FROM georeferencia_conexion")
    suspend fun SacarGeoConexion(): List<GeoreferenciaConexion>

    @Query("DELETE FROM georeferencia_conexion")
    suspend fun deleteGeoConexion()

    // ── Desagüe ───────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGeoDesagueEntidad(geo: GeoreferenciaDesague): Long

    @Query("SELECT * FROM georreferencia_desague")
    suspend fun SacarGeoDesague(): List<GeoreferenciaDesague>

    @Query("DELETE FROM georreferencia_desague")
    suspend fun deleteGeoDesague()
}