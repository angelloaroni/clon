package com.example.epsprograma.data.api

import com.example.epsprograma.data.local.Ficha
import retrofit2.http.*

interface ApiService {

    // 🔐 LOGIN
    @GET("login")
    suspend fun login(
        @Query("nombreUsuario") nombreUsuario: String,
        @Query("DNI") DNI: String
    ): Map<String, Any>

    // 📥 INFORMACION FICHA
    @GET("informacionFicha")
    suspend fun getInformacion(
        @Query("id_eps") idEps: Int
    ): Map<String, Any>

    // 📤 CREAR FICHA (EL MÁS IMPORTANTE 🔥)
    @POST("api/fichas")
    suspend fun crearFicha(
        @Body ficha: Ficha
    ): Map<String, Any>

}