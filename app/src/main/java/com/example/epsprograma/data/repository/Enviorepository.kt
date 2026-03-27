package com.example.epsprograma.data.repository

import android.content.Context
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.model.AppDatabase
import com.example.epsprograma.data.remote.ConexionAguaRequest
import com.example.epsprograma.data.remote.FichaEnvioRequest
import com.example.epsprograma.data.remote.GeoReferenciaRequest
import com.example.epsprograma.data.remote.InspeccionDesagueRequest

class EnvioRepository(private val context: Context) {

    suspend fun enviar(idFicha: Int): Result<Unit> {
        return try {
            val db  = AppDatabase.getInstance(context)
            val dao = db.fichaDao()

            val ficha = dao.obtenerFichaFull(idFicha)?.ficha
                ?: return Result.failure(Exception("Ficha $idFicha no encontrada"))

            val condicion = dao.obtenerCondicion(idFicha)
                ?: return Result.failure(Exception("Condición del predio no encontrada"))

            val conexion   = dao.obtenerConexionAgua(idFicha)
            val desague    = dao.obtenerDesague(idFicha)
            val medidor    = dao.obtenerMedidor(idFicha)
            val evidencias = dao.getAllEvidencias().filter { it.id_ficha == idFicha }

            val geoRequest = GeoReferenciaRequest(
                latitud_predio  = null,
                longitud_predio = null
            )

            // CORRECCIÓN: se incluye id_UCdesague_agua y se fuerza id_estado_caja a null
            // para no violar la FK en la tabla estado_caja del servidor
            val conexionRequest: List<ConexionAguaRequest>? = conexion?.let {
                listOf(
                    ConexionAguaRequest(
                        id_Uconexion      = it.id_Uconexion,
                        id_Sconexion      = it.id_Sconexion,
                        id_estado_caja    = null,              // ← null: no se captura en la app aún
                        id_Lconexion      = it.id_Lconexion,
                        id_Dconexion      = it.id_Dconexion,
                        id_UCdesague_agua = it.id_UCdesague_agua, // ← estaba faltando
                        material_pista    = it.material_pista,
                        material_vereda   = it.material_vereda
                    )
                )
            }

            val desagueRequest: InspeccionDesagueRequest? = desague?.let {
                InspeccionDesagueRequest(
                    id_UCdesague = it.id_UCdesague,
                    id_Udesague  = it.id_Udesague
                )
            }

            val medidoresRequest = if (medidor != null) listOf(medidor) else null

            val evidenciasRequest: List<String>? = if (evidencias.isNotEmpty()) {
                evidencias.mapNotNull { it.ruta_evidencia }
            } else null

            val body = FichaEnvioRequest(
                ficha                = ficha,
                condicion_del_predio = condicion,
                georeferencia_predio = geoRequest,
                conexion_agua        = conexionRequest,
                inspeccion_desague   = desagueRequest,
                medidores            = medidoresRequest,
                evidencias           = evidenciasRequest
            )

            RetrofitClient.api.enviarFicha(body)

            dao.eliminarFicha(idFicha)

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}