package com.example.epsprograma

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.Componentes.UtilizarCamara
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.local.Usuario
import com.example.epsprograma.data.local.Verificado
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorVerde = Color(0xFF2E7D32)
private val ColorRojo  = Color(0xFFD32F2F)
private val VerdeSuave = Color(0xFFE8F5E9)
private val RojoSuave  = Color(0xFFFFEBEE)

class Ventana4 : ComponentActivity() {

    // Mismo patrón que EnvioRepository.subirFoto — OkHttp multipart directo
    private suspend fun subirImagenAlServidor(
        context: Context,
        rutaLocal: String
    ): String? {
        return withContext(Dispatchers.IO) {
            try {
                val archivo = File(rutaLocal)

                Log.d("UPLOAD_V4", "Intentando subir: $rutaLocal | existe=${archivo.exists()} | tamaño=${archivo.length()}")

                if (!archivo.exists() || archivo.length() == 0L) {
                    Log.w("UPLOAD_V4", "Archivo no existe o vacío: $rutaLocal")
                    return@withContext null
                }

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "foto",
                        archivo.name,
                        archivo.asRequestBody("image/jpeg".toMediaType())
                    )
                    .build()

                val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                val token = prefs.getString("jwt_token", "") ?: ""

                val url = "${RetrofitClient.BASE_URL.trimEnd('/')}/api/upload"
                Log.d("UPLOAD_V4", "POST → $url | TOKEN: $token")

                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $token") // 🔥
                    .post(requestBody)
                    .build()

                val response = OkHttpClient().newCall(request).execute()
                val bodyStr = response.body?.string() ?: ""

                Log.d("UPLOAD_V4", "HTTP ${response.code} ← $bodyStr")

                if (!response.isSuccessful) {
                    Log.e("UPLOAD_V4", "Error HTTP ${response.code}")
                    return@withContext null
                }

                val json = JSONObject(bodyStr)
                val urlResult = json.optString("url", null) // 🔥 CORRECTO

                Log.d("UPLOAD_V4", "✅ URL obtenida: $urlResult")

                return@withContext urlResult

            } catch (e: Exception) {
                Log.e("UPLOAD_V4", "❌ Error: ${e.message}", e)
                null
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context       = LocalContext.current
            val scope         = rememberCoroutineScope()
            val N_predio      = intent.getIntExtra("N_predio", 0)
            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""

            var observacion         by remember { mutableStateOf("") }
            var estadoEnvio         by remember { mutableStateOf<String?>(null) }
            var errorObservacion    by remember { mutableStateOf("") }
            var fotoEvidenciaTomada by remember { mutableStateOf(false) }
            // Guardamos la ruta local al tomar la foto; se sube al confirmar/rechazar
            var rutaFotoLocal       by remember { mutableStateOf<String?>(null) }

            val db      = RetrofitClient.getDatabase(this)
            sincronizarPendientes(db)
            val idFicha = intent.getIntExtra("id_ficha", 0)
            var usuario by remember { mutableStateOf<Usuario?>(null) }

            LaunchedEffect(Unit) {
                val lista = withContext(Dispatchers.IO) { db.usuarioDao().getUsuarios() }
                usuario = lista.firstOrNull()
            }
            val idUsuario = usuario?.id_usuario ?: 0
            val idEps     = usuario?.id_eps     ?: 0

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                    // ── Banner ────────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Column {
                            Text(
                                text = "Predio N° $N_predio · Verificador: $nombreUsuario",
                                color = Color(0xFF90CAF9),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Verificación\nde Ficha",
                                color = Blanco,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // ── Tarjeta observación ───────────────────────────────
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Observación del verificador",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AzulOscuro
                                )
                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                                Text(
                                    text = "Escribe los comentarios o hallazgos sobre esta ficha. Si rechazas, la observación es obligatoria.",
                                    fontSize = 13.sp,
                                    color = GrisTexto,
                                    lineHeight = 18.sp
                                )
                                OutlinedTextField(
                                    value = observacion,
                                    onValueChange = { observacion = it; errorObservacion = "" },
                                    label = { Text("Observación") },
                                    placeholder = { Text("Ej: Se encontró medidor manipulado en sección 2...") },
                                    minLines = 4,
                                    maxLines = 8,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor   = AzulMedio,
                                        unfocusedBorderColor = Color(0xFFB0BEC5),
                                        focusedLabelColor    = AzulMedio,
                                        unfocusedLabelColor  = GrisTexto,
                                        cursorColor          = AzulMedio
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (errorObservacion.isNotEmpty()) {
                                    Text(text = errorObservacion, color = ColorRojo, fontSize = 13.sp)
                                }
                            }
                        }

                        // ── Tarjeta evidencia fotográfica ─────────────────────
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Evidencia fotográfica",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AzulOscuro
                                )
                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                                Text(
                                    text = "Adjunta fotos que respalden tu verificación o los hallazgos encontrados.",
                                    fontSize = 13.sp,
                                    color = GrisTexto,
                                    lineHeight = 18.sp
                                )
                                // Solo guarda la ruta local; la subida ocurre al confirmar/rechazar
                                UtilizarCamara(
                                    texto = "Evidencia verificacion predio $N_predio",
                                    onFotoTomada = { ruta ->
                                        rutaFotoLocal       = ruta
                                        fotoEvidenciaTomada = true
                                    }
                                )
                            }
                        }

                        // ── Tarjeta de resultado (tras confirmar / rechazar) ───
                        if (estadoEnvio != null) {
                            val esConfirmado = estadoEnvio == "confirmado"
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (esConfirmado) VerdeSuave else RojoSuave
                                ),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = if (esConfirmado) "✅" else "❌", fontSize = 20.sp)
                                    Column {
                                        Text(
                                            text = if (esConfirmado) "Ficha confirmada" else "Ficha rechazada",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (esConfirmado) ColorVerde else ColorRojo
                                        )
                                        if (observacion.isNotEmpty()) {
                                            Text(text = "Obs: $observacion", fontSize = 12.sp, color = GrisTexto, lineHeight = 16.sp)
                                        }
                                        if (fotoEvidenciaTomada) {
                                            Text(text = "📷 Evidencia fotográfica adjunta", fontSize = 12.sp, color = GrisTexto, lineHeight = 16.sp)
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val i = Intent(context, MenuVerificador::class.java)
                                    i.putExtra("rol", "verificador")
                                    i.putExtra("nombre_usuario", nombreUsuario)
                                    i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    context.startActivity(i)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulMedio, contentColor = Blanco),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Volver al menú")
                            }

                        } else {

                            // ── Botones Rechazar / Confirmar ──────────────────
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (observacion.isBlank()) {
                                            errorObservacion = "Para rechazar debes escribir una observación."
                                        } else {
                                            scope.launch {
                                                var urlFoto: String? = null
                                                urlFoto = rutaFotoLocal?.let { subirImagenAlServidor(context, it) }

                                                if (rutaFotoLocal != null && urlFoto == null) {
                                                    Toast.makeText(context, "Error subiendo imagen", Toast.LENGTH_LONG).show()
                                                    return@launch
                                                }
                                                estadoEnvio = "rechazado"
                                                enviarVerificacion(context, idFicha, idUsuario, idEps, observacion, false, db, urlFoto)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorRojo, contentColor = Blanco),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Rechazar", fontSize = 15.sp)
                                }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            var urlFoto: String? = null

                                            // 🔥 GUARDAS LA URL
                                            urlFoto = rutaFotoLocal?.let { subirImagenAlServidor(context, it) }

                                            // 🔥 VALIDACIÓN (recomendado)
                                            if (rutaFotoLocal != null && urlFoto == null) {
                                                Toast.makeText(context, "Error subiendo imagen", Toast.LENGTH_LONG).show()
                                                return@launch
                                            }
                                            estadoEnvio = "confirmado"
                                            enviarVerificacion(context,idFicha, idUsuario, idEps, observacion, true, db,urlFoto)
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorVerde, contentColor = Blanco),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Confirmar", fontSize = 15.sp)
                                }
                            }

                            // ── Nota de ayuda ─────────────────────────────────
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = AzulClaro),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("ℹ️", fontSize = 14.sp)
                                    Text(
                                        text = "La observación es opcional al confirmar, pero obligatoria al rechazar. La evidencia fotográfica es siempre opcional.",
                                        fontSize = 12.sp,
                                        color = GrisTexto,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ── Envía la verificación al backend; si no hay internet, guarda en Room ──────
fun enviarVerificacion(
    context: Context,
    idFicha:    Int,
    idUsuario:  Int,
    idEps:      Int,
    observacion: String,
    aprobado:   Boolean,
    db:         AppDatabase,
    urlFoto: String?
) {
    Thread {
        try {
            val evidenciaJson = if (urlFoto != null) {
                """
                "evidencias": [
                    {
                        "tipo_evidencia": "verificacion_predio",
                        "url_archivo": "$urlFoto"
                    }
                ],
                """
            } else ""

            val json = """
            {
                "id_ficha": $idFicha,
                "id_usuario": $idUsuario,
                "id_eps": $idEps,
                "informacion": "$observacion",
                "aprobado": $aprobado,
                $evidenciaJson
                "dummy": 0
            }
            """.trimIndent()

            val body    = json.toRequestBody("application/json".toMediaType())
            val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
            val token = prefs.getString("jwt_token", "") ?: ""

            val request = Request.Builder()
                .url("${RetrofitClient.BASE_URL}api/verificado")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()
            Log.d("TOKEN_TEST", "TOKEN: $token")
            val response = OkHttpClient().newCall(request).execute()
            println("RESPUESTA verificado: ${response.body?.string()}")

        } catch (e: Exception) {
            println("❌ SIN INTERNET → guardando verificado local")
            CoroutineScope(Dispatchers.IO).launch {
                db.verificadoDao().insertVerificado(
                    Verificado(
                        id_fichas   = idFicha,
                        id_usuario  = idUsuario,
                        id_eps      = idEps,
                        informacion = observacion,
                        aprobado    = aprobado
                    )
                )
            }
        }
    }.start()
}

// ── Al iniciar, intenta reenviar verificaciones pendientes guardadas offline ──
fun sincronizarPendientes(db: AppDatabase) {
    CoroutineScope(Dispatchers.IO).launch {
        val lista = db.verificadoDao().getVerificadosPendientes()
        for (item in lista) {
            try {
                val json = """
                    {
                        "id_ficha": ${item.id_fichas},
                        "id_usuario": ${item.id_usuario},
                        "id_eps": ${item.id_eps},
                        "informacion": "${item.informacion}",
                        "aprobado": ${item.aprobado}
                    }
                """.trimIndent()

                val body    = json.toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    // BASE_URL ya termina en "/", se concatena directamente
                    .url("${RetrofitClient.BASE_URL}api/verificado")
                    .post(body)
                    .build()

                val response = OkHttpClient().newCall(request).execute()
                if (response.isSuccessful) {
                    db.verificadoDao().eliminarVerificado(item.id_fichas)
                    println("✔ Verificado sincronizado y eliminado local: ${item.id_fichas}")
                }
            } catch (e: Exception) {
                println("❌ Sigue sin internet, verificado pendiente: ${item.id_fichas}")
            }
        }
    }
}