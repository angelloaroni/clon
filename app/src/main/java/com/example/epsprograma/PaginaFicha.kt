package com.example.epsprograma

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.data.local.ConexionAguaPredio
import com.example.epsprograma.data.local.FichaFullCompleta
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.local.MedidorPredio
import com.example.epsprograma.data.model.AppDatabase
import com.example.epsprograma.data.repository.EnvioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class PaginaFicha : ComponentActivity() {

    private suspend fun subirImagenAlServidor(
        context: Context,
        rutaLocal: String
    ): String? {
        return withContext(Dispatchers.IO) {
            try {
                val archivo = File(rutaLocal)

                Log.d("UPLOAD", "Intentando subir: $rutaLocal | existe=${archivo.exists()} | tamaño=${archivo.length()}")

                if (!archivo.exists() || archivo.length() == 0L) {
                    Log.w("UPLOAD", "Archivo no existe o vacío: $rutaLocal")
                    return@withContext null
                }

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "foto",
                        archivo.name,
                        archivo.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    )
                    .build()

                // 🔥 TOKEN (CLAVE)
                val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                val token = prefs.getString("jwt_token", "") ?: ""

                // 🔥 URL BIEN FORMADA
                val url = "${com.example.epsprograma.data.api.RetrofitClient.BASE_URL.trimEnd('/')}/api/upload"

                Log.d("UPLOAD", "POST → $url | TOKEN: $token")
                Log.d("UPLOAD_DEBUG", "TOKEN: $token")
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $token") // 🔥 OBLIGATORIO
                    .post(requestBody)
                    .build()

                val response = OkHttpClient().newCall(request).execute()
                val bodyStr = response.body?.string() ?: ""

                Log.d("UPLOAD", "HTTP ${response.code} ← $bodyStr")

                if (!response.isSuccessful) {
                    Log.e("UPLOAD", "Error HTTP ${response.code}")
                    return@withContext null
                }

                val json = JSONObject(bodyStr)

                // 🔥 TU BACKEND DEVUELVE "url"
                val urlResult = json.optString("url", null)

                Log.d("UPLOAD", "✅ URL obtenida: $urlResult")

                return@withContext urlResult

            } catch (e: Exception) {
                Log.e("UPLOAD", "❌ Error: ${e.message}", e)
                null
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val idFicha       = intent.getIntExtra("id_ficha", 0)
        val rol           = intent.getStringExtra("rol") ?: "inspector"
        val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                startActivity(Intent(this@PaginaFicha, MenuFiche::class.java).apply {
                    putExtra("rol", rol)
                    putExtra("nombre_usuario", nombreUsuario)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
                finish()
            }
        })

        setContent {
            val context  = LocalContext.current
            val db       = remember { AppDatabase.getInstance(context) }
            val N_predio = intent.getIntExtra("N_predio", 0)
            val json     = intent.getStringExtra("infoChecklist")

            val scope             = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            var s1Completado     by remember { mutableStateOf(false) }
            var s2Completado     by remember { mutableStateOf(false) }
            var s3Completado     by remember { mutableStateOf(false) }
            var ocultarSecciones by remember { mutableStateOf(false) }
            var enviando         by remember { mutableStateOf(false) }

            suspend fun evaluarCompletitud() {
                withContext(Dispatchers.IO) {
                    val condicion = db.fichaDao().obtenerCondicion(idFicha)
                    val esTipo1   = condicion?.id_tPredio == 1
                    ocultarSecciones = esTipo1

                    // Sección 1: datos + foto_predio obligatoria
                    s1Completado = when {
                        condicion == null             -> false
                        esTipo1                       -> fotoExiste(context, "foto_predio", idFicha, db)
                        condicion.id_tPredio  == null -> false
                        condicion.id_acPredio == null -> false
                        else -> fotoExiste(context, "foto_predio", idFicha, db)
                    }

                    val agua      = db.fichaDao().obtenerConexionAgua(idFicha)
                    val json2     = db.InfoFichaDao().getTodoMiCausa()
                    val minIdAgua = json2.ubicacionConexionAgua.mapNotNull { it.id_Uconexion }.minOrNull()

                    // Sección 2: datos + foto_situacion_conexion obligatoria (salvo "no ubicada")
                    s2Completado = if (agua == null) false else {
                        val datosOk = when {
                            agua.id_Uconexion != null && agua.id_Uconexion == minIdAgua ->
                                fotoExiste(context, "foto_no_ubicada_agua", idFicha, db)
                            else ->
                                agua.id_Uconexion != null && agua.id_Sconexion != null &&
                                        fotoExiste(context, "foto_situacion_conexion", idFicha, db)
                        }
                        datosOk
                    }

                    val desague      = db.fichaDao().obtenerDesague(idFicha)
                    val minIdDesague = json2.ubicacionConexionDesague.mapNotNull { it.id_UCdesague }.minOrNull()

                    // Sección 3: datos + evidenciaGeneralConexionD obligatoria (salvo "no ubicada")
                    s3Completado = if (desague == null) false else {
                        when {
                            desague.id_UCdesague != null && desague.id_UCdesague == minIdDesague ->
                                fotoExiste(context, "foto_no_ubicada_desague", idFicha, db)
                            else ->
                                desague.id_UCdesague != null && desague.id_Udesague != null &&
                                        fotoExiste(context, "evidenciaGeneralConexionD", idFicha, db)
                        }
                    }
                }
            }

            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME)
                        scope.launch { evaluarCompletitud() }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            LaunchedEffect(Unit) { evaluarCompletitud() }

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                modifier     = Modifier.fillMaxSize()
            ) { padding ->
                Box(modifier = Modifier.fillMaxSize().padding(padding).background(GrisFondo)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                                .padding(horizontal = 24.dp, vertical = 28.dp)
                        ) {
                            Column {
                                Text("Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("Ficha de\nInspección", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Selecciona una sección para completar", fontSize = 13.sp, color = GrisTexto)

                            BotonSeccion("01", "Condición del predio", "Tipo, habitabilidad y medidor", s1Completado) {
                                context.startActivity(Intent(context, Ventana1::class.java).apply {
                                    putExtra("id_ficha", idFicha); putExtra("N_predio", N_predio); putExtra("infoChecklist", json)
                                })
                            }
                            if (!ocultarSecciones) {
                                BotonSeccion("02", "Inspección conexión de agua", "Ubicación, situación y estado", s2Completado) {
                                    context.startActivity(Intent(context, Ventana2::class.java).apply {
                                        putExtra("id_ficha", idFicha); putExtra("N_predio", N_predio)
                                    })
                                }
                                BotonSeccion("03", "Inspección conexión desagüe", "Ubicación y material", s3Completado) {
                                    context.startActivity(Intent(context, Ventana3::class.java).apply {
                                        putExtra("id_ficha", idFicha); putExtra("N_predio", N_predio)
                                    })
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (enviando) return@Button
                                    enviando = true

                                    scope.launch {
                                        try {
                                            val repo = EnvioRepository(context)

                                            val fichasPendientes = withContext(Dispatchers.IO) {
                                                db.fichaDao().obtenerFichasParaEnviar()
                                                    .filter { it.id_ficha != idFicha }
                                            }
                                            for (fichaP in fichasPendientes) {
                                                val r = withContext(Dispatchers.IO) { repo.enviar(fichaP.id_ficha) }
                                                r.onFailure { e ->
                                                    Log.w("ENVIO", "Ficha pendiente ${fichaP.id_ficha} falló: ${e.message}")
                                                }
                                            }

                                            val fichaFull: FichaFullCompleta? = withContext(Dispatchers.IO) {
                                                db.fichaDao().obtenerFichaFull(idFicha)
                                            }
                                            val faltantes = validarSecciones(context, fichaFull, N_predio, ocultarSecciones, db, idFicha)
                                            if (faltantes.isNotEmpty()) {
                                                val msg = "Faltan completar: ${faltantes.joinToString(", ")}"
                                                snackbarHostState.showSnackbar(msg)
                                                enviando = false
                                                return@launch
                                            }

                                            withContext(Dispatchers.IO) {
                                                asegurarIntegridadLocal(db, idFicha)
                                            }

                                            withContext(Dispatchers.IO) { db.fichaDao().marcarComoAcabado(idFicha) }

                                            withContext(Dispatchers.IO) {
                                                val evidencias = db.fichaDao().getAllEvidencias()
                                                    .filter { it.id_ficha == idFicha && it.ruta_evidencia != null }
                                                for (ev in evidencias) {
                                                    val ruta   = ev.ruta_evidencia ?: continue
                                                    val archivo = File(ruta)
                                                    if (!archivo.exists() || archivo.length() == 0L) {
                                                        Log.w("UPLOAD", "No existe en disco, omitiendo: $ruta")
                                                        continue
                                                    }
                                                    val url = subirImagenAlServidor(context, ruta)

                                                    if (url != null) {
                                                        db.fichaDao().upsertEvidencia(
                                                            ev.copy(url_archivo = url)
                                                        )
                                                    }
                                                }
                                            }

                                            val resultado = withContext(Dispatchers.IO) {
                                                repo.enviar(idFicha)
                                            }

                                            resultado.fold(
                                                onSuccess = {
                                                    context.startActivity(Intent(context, MenuFiche::class.java).apply {
                                                        putExtra("rol", rol)
                                                        putExtra("nombre_usuario", nombreUsuario)
                                                        putExtra("enviado_servidor", true)
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                    })
                                                },
                                                onFailure = { error ->
                                                    Log.e("ENVIO", "Fallo: ${error.message}", error)

                                                    val esSinConexion = error is UnknownHostException
                                                            || error is SocketTimeoutException
                                                            || error.message?.contains("Unable to resolve host", ignoreCase = true) == true
                                                            || error.message?.contains("timeout", ignoreCase = true) == true
                                                            || error.message?.contains("Connection refused", ignoreCase = true) == true

                                                    if (esSinConexion) {
                                                        snackbarHostState.showSnackbar(
                                                            "Sin conexión. La ficha se guardó localmente.",
                                                            duration = SnackbarDuration.Long
                                                        )
                                                        context.startActivity(Intent(context, MenuFiche::class.java).apply {
                                                            putExtra("rol", rol)
                                                            putExtra("nombre_usuario", nombreUsuario)
                                                            putExtra("enviado_servidor", false)
                                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                        })
                                                    } else {
                                                        snackbarHostState.showSnackbar(
                                                            "Error al enviar: ${error.message ?: "Error desconocido"}",
                                                            duration = SnackbarDuration.Long
                                                        )
                                                        enviando = false
                                                    }
                                                }
                                            )
                                        } catch (e: Exception) {
                                            Log.e("ENVIO", "Excepción inesperada: ${e.message}", e)
                                            snackbarHostState.showSnackbar(
                                                "Error inesperado: ${e.message ?: "Error desconocido"}",
                                                duration = SnackbarDuration.Long
                                            )
                                            enviando = false
                                        }
                                    }
                                },
                                enabled  = !enviando,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape    = RoundedCornerShape(12.dp),
                                colors   = ButtonDefaults.buttonColors(containerColor = AzulMedio)
                            ) {
                                if (enviando) {
                                    CircularProgressIndicator(color = Blanco, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Enviando…", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                } else {
                                    Text("Enviar Formulario", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun asegurarIntegridadLocal(db: AppDatabase, idFicha: Int) {
        val dao = db.fichaDao()

        if (dao.obtenerConexionAgua(idFicha) == null) {
            dao.insertConexionAgua(
                ConexionAguaPredio(
                    id_ficha = idFicha, id_Uconexion = null, id_geoConexion = null,
                    id_Sconexion = null, id_estado_caja = null, id_Lconexion = null,
                    id_Dconexion = null, id_UCdesague_agua = null, material_pista = null,
                    material_vereda = null, calificacion_estado_caja = null,
                    calificacion_marco_tapa = null, id_eps = 1
                )
            )
        }

        if (dao.obtenerDesague(idFicha) == null) {
            dao.insertDesague(
                InspeccionDesague(
                    id_ficha = idFicha, id_Cdesague = null, marco_tapa_desague = null,
                    id_UCdesague = null, id_geoDesague = null, id_Udesague = null,
                    id_eps = 1, calificacion_estado_caja = null, calificacion_marco_tapa = null
                )
            )
        }

        if (dao.obtenerMedidoresDeFicha(idFicha).isEmpty()) {
            if (db.condicionPredioDao().obtenerPorFicha(idFicha) == null) {
                db.condicionPredioDao().upsert(
                    com.example.epsprograma.data.local.CondicionPredio(
                        id_ficha = idFicha, id_tPredio = null, predio_habitado = false,
                        id_acPredio = null, id_geoPredio = null, id_eps = 1
                    )
                )
            }
            db.medidorPredioDao().upsertPorTipo(
                MedidorPredio(id_ficha = idFicha, tipo_medidor = "", numero_medidor = null, lectura_medidor = null, id_eps = 1)
            )
        }
    }

    private suspend fun fotoExiste(context: Context, tipoEvidencia: String, idFicha: Int, db: AppDatabase): Boolean {
        val ev = db.fichaDao().obtenerEvidenciaPorTipo(idFicha, tipoEvidencia)
        if (ev?.ruta_evidencia == null) return false
        val archivo = File(ev.ruta_evidencia)
        return archivo.exists() && archivo.length() > 0
    }

    private suspend fun validarSecciones(
        context: Context,
        full: FichaFullCompleta?,
        nPredio: Int,
        ocultarSecciones: Boolean,
        db: AppDatabase,
        idFicha: Int
    ): List<String> {
        val faltantes = mutableListOf<String>()
        if (full == null) { faltantes.add("Sección 1"); return faltantes }

        val cond    = full.condicion?.condicion
        val esTipo1 = cond?.id_tPredio == 1

        // Sección 1: tipo + actividad + foto_predio
        val s1Ok = when {
            cond == null             -> false
            esTipo1                  -> fotoExiste(context, "foto_predio", idFicha, db)
            cond.id_tPredio  == null -> false
            cond.id_acPredio == null -> false
            else                     -> fotoExiste(context, "foto_predio", idFicha, db)
        }
        if (!s1Ok) faltantes.add("Sección 1")

        if (!ocultarSecciones) {
            val json2 = withContext(Dispatchers.IO) { db.InfoFichaDao().getTodoMiCausa() }

            val agua      = full.conexionAgua?.conexion
            val minIdAgua = json2.ubicacionConexionAgua.mapNotNull { it.id_Uconexion }.minOrNull()

            // Sección 2: ubicación + situación + foto obligatoria
            val s2Ok = when {
                agua == null -> false
                agua.id_Uconexion != null && agua.id_Uconexion == minIdAgua ->
                    fotoExiste(context, "foto_no_ubicada_agua", idFicha, db)
                else ->
                    agua.id_Uconexion != null && agua.id_Sconexion != null &&
                            fotoExiste(context, "foto_situacion_conexion", idFicha, db)
            }
            if (!s2Ok) faltantes.add("Sección 2")

            val desague      = full.desague?.inspeccion
            val minIdDesague = json2.ubicacionConexionDesague.mapNotNull { it.id_UCdesague }.minOrNull()

            // Sección 3: ubicación + uso + foto obligatoria
            val s3Ok = when {
                desague == null -> false
                desague.id_UCdesague != null && desague.id_UCdesague == minIdDesague ->
                    fotoExiste(context, "foto_no_ubicada_desague", idFicha, db)
                else ->
                    desague.id_UCdesague != null && desague.id_Udesague != null &&
                            fotoExiste(context, "evidenciaGeneralConexionD", idFicha, db)
            }
            if (!s3Ok) faltantes.add("Sección 3")
        }
        return faltantes
    }

    @Composable
    fun BotonSeccion(numero: String, titulo: String, subtitulo: String, completado: Boolean, onClick: () -> Unit) {
        Card(
            onClick   = onClick,
            modifier  = Modifier.fillMaxWidth(),
            shape     = RoundedCornerShape(12.dp),
            colors    = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(AzulClaro), contentAlignment = Alignment.Center) {
                    Text(numero, color = AzulMedio, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(titulo,    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AzulOscuro)
                    Text(subtitulo, fontSize = 12.sp, color = GrisTexto)
                }
                if (completado) Text("✅", fontSize = 16.sp)
                Text("›", fontSize = 22.sp, color = AzulMedio)
            }
        }
    }
}