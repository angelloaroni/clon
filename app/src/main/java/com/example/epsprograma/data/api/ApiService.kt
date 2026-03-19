package com.example.epsprograma.data.api

import android.R
import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.Usuario
import retrofit2.http.*
import com.example.epsprograma.data.model.AppDatabase

data class usuarioPE (
    val status : String,
    val message : String,
    val data : Usuario
)


interface ApiService {
    // 🔐 LOGIN
    @GET("api/login")
    suspend fun login(
        @Query("nombreUsuario") nombreUsuario: String,
        @Query("DNI") DNI: String
    ): usuarioPE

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