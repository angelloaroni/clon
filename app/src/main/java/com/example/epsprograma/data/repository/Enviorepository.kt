package com.example.epsprograma.data.repository

import android.content.Context
import android.util.Log
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.model.AppDatabase
import com.example.epsprograma.data.remote.*


class EnvioRepository(private val context: Context) {

    private val db  = AppDatabase.getInstance(context)
    private val api = RetrofitClient.api

    suspend fun enviar(idFicha: Int): Result<String> {
        return try {

            val fichaFull = db.fichaDao().obtenerFichaFull(idFicha)
                ?: return Result.failure(Exception("No se encontró la ficha $idFicha en la base de datos local"))

            val ficha     = fichaFull.ficha
            val condicion = fichaFull.condicion?.condicion
                ?: return Result.failure(Exception("La ficha no tiene condición de predio"))

            val conexionAgua   = fichaFull.conexionAgua?.conexion
            val desague        = fichaFull.desague?.inspeccion
            val medidor        = db.fichaDao().obtenerMedidor(idFicha)
            val todasEvidencias = db.fichaDao().getAllEvidencias()
                .filter { it.id_ficha == idFicha }


            val fichaPayload = FichaPayload(
                id_ficha        = ficha.id_ficha,
                nombre_inspector = ficha.nombre_inspector,
                id_inspector    = ficha.id_inspector,
                DNI_inspector   = ficha.DNI_inspector,
                firma_inspector = ficha.firma_inspector,
                id_eps          = ficha.id_eps,
                id_suministro   = ficha.id_suministro
            )

            val condicionPayload = CondicionPayload(
                id_ficha        = condicion.id_ficha,
                id_tPredio      = condicion.id_tPredio,
                predio_habitado = condicion.predio_habitado,
                id_acPredio     = condicion.id_acPredio,
                id_geoPredio    = null,   // GPS pendiente
                id_eps          = condicion.id_eps
            )

            val geoPayload: GeoPayload? = null

            val conexionAguaList: List<ConexionAguaPayload> = if (conexionAgua != null) {
                listOf(
                    ConexionAguaPayload(
                        id_ficha        = conexionAgua.id_ficha,
                        id_Uconexion    = conexionAgua.id_Uconexion,
                        id_Sconexion    = conexionAgua.id_Sconexion,
                        id_estado_caja  = conexionAgua.id_estado_caja,
                        id_Lconexion    = conexionAgua.id_Lconexion,
                        id_Dconexion    = conexionAgua.id_Dconexion,
                        material_pista  = conexionAgua.material_pista,
                        material_vereda = conexionAgua.material_vereda,
                        latitud_conexion  = null,   // GPS pendiente
                        longitud_conexion = null,
                        id_eps          = conexionAgua.id_eps
                    )
                )
            } else emptyList()

            val desaguePayload = InspeccionDesaguePayload(
                id_ficha           = desague?.id_ficha ?: idFicha,
                id_Cdesague        = desague?.id_Cdesague,
                marco_tapa_desague = desague?.marco_tapa_desague,
                id_UCdesague       = desague?.id_UCdesague,
                id_Udesague        = desague?.id_Udesague,
                latitud_desague    = null,   // GPS pendiente
                longitud_desague   = null,
                id_eps             = desague?.id_eps ?: ficha.id_eps
            )

            val medidoresPayload: List<MedidorPayload> = if (medidor != null) {
                listOf(
                    MedidorPayload(
                        id_ficha        = medidor.id_ficha,
                        numero_medidor  = medidor.numero_medidor,
                        lectura_medidor = medidor.lectura_medidor,
                        id_eps          = medidor.id_eps
                    )
                )
            } else emptyList()

            val evidenciasPayload: List<String> = todasEvidencias.mapNotNull {
                it.ruta_evidencia ?: it.url_archivo
            }

            val request = FichaEnvioRequest(
                ficha                = fichaPayload,
                condicion_del_predio = condicionPayload,
                georeferencia_predio = geoPayload,
                conexion_agua        = conexionAguaList,
                inspeccion_desague   = desaguePayload,
                medidores            = medidoresPayload,
                evidencias           = evidenciasPayload
            )

            Log.d("EnvioRepository", "Enviando ficha $idFicha: $request")

            val response = api.enviarFicha(request)

            Log.d("EnvioRepository", "Respuesta: ${response.message}")

            db.fichaDao().eliminarFicha(idFicha)
            Log.d("EnvioRepository", "Ficha $idFicha eliminada de Room tras envío exitoso")

            Result.success(response.message)

        } catch (e: Exception) {
            Log.e("EnvioRepository", "Error al enviar ficha $idFicha", e)
            Result.failure(e)
        }
    }
}