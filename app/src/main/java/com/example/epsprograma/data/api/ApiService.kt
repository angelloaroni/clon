package com.example.epsprograma.data.api



import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.InfoPE
import com.example.epsprograma.data.local.usuarioPE
import retrofit2.http.*

interface ApiService {

    // 🔐 LOGIN
    @GET("api/login")
    suspend fun login(
        @Query("nombreUsuario") nombreUsuario: String,
        @Query("DNI") DNI: String
    ): usuarioPE

    // 📥 INFORMACION FICHA
    @GET("api/informacionFicha")
    suspend fun getInformacion(
        @Query("id_eps") idEps: Int
    ): InfoPE

    // 📤 CREAR FICHA
    @POST("api/fichas")
    suspend fun crearFicha(
        @Body ficha: Ficha
    ): Map<String, Any>

}