package com.example.epsprograma.data.api

import com.example.epsprograma.data.local.FichasPEMiCausa
import com.example.epsprograma.data.local.Foto
import com.example.epsprograma.data.local.InfoPE
import com.example.epsprograma.data.local.SuministroPE
import com.example.epsprograma.data.local.usuarioPE
import com.example.epsprograma.data.remote.FichaEnvioRequest
import com.example.epsprograma.data.remote.FichaEnvioResponse
import retrofit2.http.*

interface ApiService {

    @GET("api/login")
    suspend fun login(
        @Query("nombreUsuario") nombreUsuario: String,
        @Query("DNI") DNI: String
    ): usuarioPE

    @GET("api/informacionFicha")
    suspend fun getInformacion(
        @Query("id_eps") idEps: Int
    ): InfoPE

    @POST("api/fichas")
    suspend fun enviarFicha(
        @Body body: FichaEnvioRequest
    ): FichaEnvioResponse

    @GET("api/suministros_para_ficha")
    suspend fun obtenerSuministros(
        @Query("id_eps") idEps: Int
    ): SuministroPE

    @GET("/api/fichas/verificador")
    suspend fun obtenerFichasVerificador(
        @Query("id_eps") idEps: Int,
        @Query("id_usuario") idUsuario: Int
    ): FichasPEMiCausa

    @POST("/api/upload")
    suspend fun subirfotos(
        @Body foto: Foto
    ): Foto

}