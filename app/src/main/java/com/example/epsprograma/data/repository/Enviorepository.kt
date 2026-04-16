package com.example.epsprograma.data.repository

import android.content.Context
import android.util.Log
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.model.AppDatabase
import com.example.epsprograma.data.remote.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File

class EnvioRepository(private val context: Context) {

    // ── Sube un archivo al servidor y devuelve la ruta remota (url_archivo) ────
    // Usa suspend + RetrofitClient.BASE_URL (en lugar de URL hardcodeada)
    private suspend fun subirFoto(rutaLocal: String): String? {
        return try {
            val archivo = File(rutaLocal)
            if (!archivo.exists()) {
                Log.w("ENVIO_FOTO", "Archivo no existe: $rutaLocal")
                return null
            }

            val baseUrl = RetrofitClient.BASE_URL.removeSuffix("/")

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "foto",
                    archivo.name,
                    archivo.asRequestBody("image/jpeg".toMediaTypeOrNull())
                )
                .build()

            val request = Request.Builder()
                .url("$baseUrl/api/upload")
                .post(requestBody)
                .build()

            val client   = OkHttpClient()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                Log.e("ENVIO_FOTO", "Error HTTP ${response.code} subiendo ${archivo.name}")
                return null
            }

            val bodyStr = response.body?.string() ?: return null
            val json    = JSONObject(bodyStr)

            val urlArchivo = json.optJSONObject("file")?.optString("path")

            Log.d("ENVIO_FOTO", "✅ Subida OK: ${archivo.name} → $urlArchivo")
            urlArchivo?.ifBlank { null }

        } catch (e: Exception) {
            Log.e("ENVIO_FOTO", "Excepción subiendo foto: ${e.message}")
            null
        }
    }

    suspend fun enviar(idFicha: Int): Result<Unit> {
        return try {
            val db  = AppDatabase.getInstance(context)
            val dao = db.fichaDao()

            Log.d("ENVIO", "=== Enviando ficha id=$idFicha ===")

            val ficha = dao.obtenerFichaFull(idFicha)?.ficha
                ?: return Result.failure(Exception("Ficha $idFicha no encontrada"))

            val condicion = dao.obtenerCondicion(idFicha)
                ?: return Result.failure(Exception("Condicion no encontrada para ficha $idFicha"))

            val conexion   = dao.obtenerConexionAgua(idFicha)
            val desague    = dao.obtenerDesague(idFicha)
            val medidores  = dao.obtenerMedidoresDeFicha(idFicha)
            val evidencias = dao.getAllEvidencias().filter {
                it.id_ficha == idFicha && it.ruta_evidencia != null
            }
            val otros = db.otroDao().obtenerPorFicha(idFicha)

            Log.d("ENVIO", "condicion=$condicion")
            Log.d("ENVIO", "conexion=$conexion")
            Log.d("ENVIO", "desague=$desague")
            Log.d("ENVIO", "medidores=${medidores.size}")
            Log.d("ENVIO", "evidencias=${evidencias.size}")
            Log.d("ENVIO", "otros=${otros.size}")

            // ── Subir fotos al servidor y obtener url_archivo ─────────────────
            val evidenciasConUrl = evidencias.map { ev ->
                val urlArchivo = if (ev.url_archivo != null) {
                    Log.d("ENVIO_FOTO", "Ya tiene url_archivo, saltando: ${ev.tipo_evidencia}")
                    ev.url_archivo
                } else {
                    val url = subirFoto(ev.ruta_evidencia!!)
                    if (url != null) {
                        dao.upsertEvidencia(ev.copy(url_archivo = url))
                        Log.d("ENVIO_FOTO", "url guardada en Room: ${ev.tipo_evidencia} → $url")
                    } else {
                        Log.w("ENVIO_FOTO", "No se pudo subir: ${ev.tipo_evidencia}, se enviará null")
                    }
                    url
                }
                ev to urlArchivo
            }

            // ── Georeferencias leídas por su ID exacto ────────────────────────
            // Antes se usaba SacarGeoPredio().firstOrNull { it.id == id } que
            // recorría toda la tabla y podía no encontrar el registro si había
            // múltiples entradas. Ahora se busca directamente por PK.
            val geoPredio   = condicion.id_geoPredio?.let  { db.infoGeo().obtenerGeoPredio(it)   }
            val geoConexion = conexion?.id_geoConexion?.let { db.infoGeo().obtenerGeoConexion(it) }
            val geoDesague  = desague?.id_geoDesague?.let  { db.infoGeo().obtenerGeoDesague(it)  }

            Log.d("ENVIO", "geoPredio=$geoPredio | geoConexion=$geoConexion | geoDesague=$geoDesague")

            // ── Ficha ─────────────────────────────────────────────────────────
            val fichaRequest = FichaRequest(
                nombre_inspector = ficha.nombre_inspector,
                id_inspector     = ficha.id_inspector,
                DNI_inspector    = ficha.DNI_inspector,
                firma_inspector  = ficha.firma_inspector,
                id_suministro    = ficha.id_suministro,
                id_eps           = ficha.id_eps
            )

            val condicionRequest = CondicionPredioRequest(
                id_tPredio      = condicion.id_tPredio,
                predio_habitado = condicion.predio_habitado,
                id_acPredio     = condicion.id_acPredio,
                id_eps          = condicion.id_eps
            )

            val geoRequest = GeoReferenciaRequest(
                latitud_predio  = geoPredio?.latitud_predio,
                longitud_predio = geoPredio?.longitud_predio
            )

            // ── Conexión agua ─────────────────────────────────────────────────
            val conexionRequest: List<ConexionAguaRequest> = if (conexion != null) {
                listOf(
                    ConexionAguaRequest(
                        id_Uconexion      = conexion.id_Uconexion,
                        id_Sconexion      = conexion.id_Sconexion,
                        id_estado_caja    = null,
                        id_Lconexion      = conexion.id_Lconexion,
                        id_Dconexion      = conexion.id_Dconexion,
                        id_UCdesague_agua = conexion.id_UCdesague_agua,
                        material_pista    = conexion.material_pista,
                        material_vereda   = conexion.material_vereda,
                        latitud_conexion  = geoConexion?.latitud_conexion,
                        longitud_conexion = geoConexion?.longitud_conexion
                    )
                )
            } else {
                listOf(
                    ConexionAguaRequest(
                        id_Uconexion = null, id_Sconexion = null, id_estado_caja = null,
                        id_Lconexion = null, id_Dconexion = null, id_UCdesague_agua = null,
                        material_pista = null, material_vereda = null,
                        latitud_conexion = null, longitud_conexion = null
                    )
                )
            }

            // ── Inspección desagüe ────────────────────────────────────────────
            val desagueRequest = if (desague != null) {
                InspeccionDesagueRequest(
                    id_UCdesague     = desague.id_UCdesague,
                    id_Udesague      = desague.id_Udesague,
                    latitud_desague  = geoDesague?.latitud_desague,
                    longitud_desague = geoDesague?.longitud_desague
                )
            } else {
                InspeccionDesagueRequest(
                    id_UCdesague = null, id_Udesague = null,
                    latitud_desague = null, longitud_desague = null
                )
            }

            // ── Medidores ─────────────────────────────────────────────────────
            val medidoresRequest: List<MedidorRequest> = if (medidores.isNotEmpty()) {
                medidores.map {
                    MedidorRequest(
                        numero_medidor  = it.numero_medidor,
                        lectura_medidor = it.lectura_medidor,
                        tipo_medidor    = it.tipo_medidor.ifBlank { null },
                        id_eps          = it.id_eps
                    )
                }
            } else {
                listOf(MedidorRequest(numero_medidor = null, lectura_medidor = null, tipo_medidor = null, id_eps = ficha.id_eps))
            }

            // ── Evidencias ────────────────────────────────────────────────────
            val evidenciasRequest: List<EvidenciaRequest>? = evidenciasConUrl
                .map { (ev, url) ->
                    EvidenciaRequest(
                        tipo_evidencia = ev.tipo_evidencia,
                        url_archivo    = url
                    )
                }
                .ifEmpty { null }

            // ── Otros ─────────────────────────────────────────────────────────
            val otrosRequest: List<OtroRequest>? = otros
                .map { OtroRequest(tipo_otro = it.tipo_otro, texto_otro = it.texto_otro) }
                .ifEmpty { null }

            val body = FichaEnvioRequest(
                ficha                = fichaRequest,
                condicion_del_predio = condicionRequest,
                georeferencia_predio = geoRequest,
                conexion_agua        = conexionRequest,
                inspeccion_desague   = desagueRequest,
                medidores            = medidoresRequest,
                evidencias           = evidenciasRequest,
                otros                = otrosRequest
            )

            Log.d("ENVIO", "Body: $body")

            RetrofitClient.api.enviarFicha(body)


            condicion.id_geoPredio?.let  { db.infoGeo().deleteGeoPredioById(it)   }
            conexion?.id_geoConexion?.let { db.infoGeo().deleteGeoConexionById(it) }
            desague?.id_geoDesague?.let  { db.infoGeo().deleteGeoDesagueById(it)  }

            dao.eliminarFicha(idFicha)

            Log.d("ENVIO", "✅ Ficha $idFicha enviada y eliminada localmente (incluyendo geo)")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("ENVIO", "Error: ${e.message}", e)
            Result.failure(e)
        }
    }
}