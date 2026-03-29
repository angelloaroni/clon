package com.example.epsprograma.data.repository

import android.content.Context
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.model.AppDatabase
import com.example.epsprograma.data.remote.ConexionAguaRequest
import com.example.epsprograma.data.remote.CondicionPredioRequest
import com.example.epsprograma.data.remote.FichaEnvioRequest
import com.example.epsprograma.data.remote.FichaRequest
import com.example.epsprograma.data.remote.GeoReferenciaRequest
import com.example.epsprograma.data.remote.InspeccionDesagueRequest
import com.example.epsprograma.data.remote.MedidorRequest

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

            // ── Ficha: solo campos que el servidor necesita, sin id_ficha local ──
            val fichaRequest = FichaRequest(
                nombre_inspector = ficha.nombre_inspector,
                id_inspector     = ficha.id_inspector,
                DNI_inspector    = ficha.DNI_inspector,
                firma_inspector  = ficha.firma_inspector,
                id_suministro    = ficha.id_suministro,
                id_eps           = ficha.id_eps
            )

            // ── Condición: sin id_ficha ni id_geoPredio (el servidor los genera) ──
            val condicionRequest = CondicionPredioRequest(
                id_tPredio      = condicion.id_tPredio,
                predio_habitado = condicion.predio_habitado,
                id_acPredio     = condicion.id_acPredio,
                id_eps          = condicion.id_eps
            )

            val geoRequest = GeoReferenciaRequest(
                latitud_predio  = null,
                longitud_predio = null
            )

            // ── Conexión agua: sin id_ficha, id_estado_caja null (no se captura aún) ──
            val conexionRequest: List<ConexionAguaRequest>? = conexion?.let {
                listOf(
                    ConexionAguaRequest(
                        id_Uconexion      = it.id_Uconexion,
                        id_Sconexion      = it.id_Sconexion,
                        id_estado_caja    = null,
                        id_Lconexion      = it.id_Lconexion,
                        id_Dconexion      = it.id_Dconexion,
                        id_UCdesague_agua = it.id_UCdesague_agua,
                        material_pista    = it.material_pista,
                        material_vereda   = it.material_vereda
                    )
                )
            }

            // ── Desagüe: sin id_ficha ──
            val desagueRequest: InspeccionDesagueRequest? = desague?.let {
                InspeccionDesagueRequest(
                    id_UCdesague = it.id_UCdesague,
                    id_Udesague  = it.id_Udesague
                )
            }

            // ── Medidor: sin id_ficha ni id_medidor_predio ──
            val medidoresRequest: List<MedidorRequest>? = medidor?.let {
                listOf(
                    MedidorRequest(
                        numero_medidor  = it.numero_medidor,
                        lectura_medidor = it.lectura_medidor,
                        id_eps          = it.id_eps
                    )
                )
            }

            val evidenciasRequest: List<String>? = evidencias
                .mapNotNull { it.ruta_evidencia }
                .ifEmpty { null }

            val body = FichaEnvioRequest(
                ficha                = fichaRequest,
                condicion_del_predio = condicionRequest,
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