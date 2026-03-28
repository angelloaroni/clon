package com.example.epsprograma

import android.content.Context
import android.content.Intent
import android.os.Bundle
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
import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.ConexionAguaPredio
import com.example.epsprograma.data.local.FichaFullCompleta
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.local.MedidorPredio
import com.example.epsprograma.data.local.evidencia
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
import java.io.File

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class PaginaFicha : ComponentActivity() {


    //todo rellenarDatosDePrueba se puede comentar es solo tmbn para no tener q llenar toda la ficha
    private suspend fun rellenarDatosDePrueba(db: AppDatabase, idFicha: Int) {
        withContext(Dispatchers.IO) {

            db.condicionPredioDao().upsert(
                CondicionPredio(
                    id_ficha        = idFicha,
                    id_tPredio      = 2,
                    predio_habitado = true,
                    id_acPredio     = 2,
                    id_geoPredio    = null,
                    id_eps          = 1
                )
            )

            db.fichaDao().borrarMedidoresDeFicha(idFicha)
            db.medidorPredioDao().upsert(
                MedidorPredio(
                    id_ficha        = idFicha,
                    numero_medidor  = "TEST-001",
                    lectura_medidor = 123.45,
                    id_eps          = 1
                )
            )

            db.fichaDao().insertConexionAgua(
                ConexionAguaPredio(
                    id_ficha                 = idFicha,
                    id_Uconexion             = 2,
                    id_geoConexion           = null,
                    id_Sconexion             = 2,
                    id_estado_caja           = null,
                    id_Lconexion             = 2,
                    id_Dconexion             = 1,
                    id_UCdesague_agua        = 2,
                    material_pista           = "Asfalto",
                    material_vereda          = "Concreto",
                    calificacion_estado_caja = "Bueno",
                    calificacion_marco_tapa  = "Regular",
                    id_eps                   = 1
                )
            )

            db.fichaDao().insertDesague(
                InspeccionDesague(
                    id_ficha                 = idFicha,
                    id_Cdesague              = null,
                    marco_tapa_desague       = null,
                    id_UCdesague             = 2,
                    id_geoDesague            = null,
                    id_Udesague              = 3,
                    id_eps                   = 1,
                    calificacion_estado_caja = "Bueno",
                    calificacion_marco_tapa  = "Regular"
                )
            )

            val tiposEvidencia = listOf(
                "foto_predio",
                "foto_medidor",
                "foto_situacion_conexion",
                "foto_lugar_conexion",
                "foto_material_pista",
                "foto_medidor_acceso",
                "foto_impedimentos"
            )
            tiposEvidencia.forEach { tipo ->
                val yaExiste = db.fichaDao().obtenerEvidenciaPorTipo(idFicha, tipo)
                if (yaExiste == null) {
                    db.fichaDao().insertEvidencias(
                        evidencia(
                            tipo_evidencia  = tipo,
                            ruta_evidencia  = "/prueba/$tipo.jpg",
                            url_archivo     = null,
                            peso_archivo_kb = null,
                            hash_integridad = null,
                            fecha_registo   = null,
                            id_ficha        = idFicha
                        )
                    )
                }
            }
        }
    }
//-------------------------------------------------------------------------------------------------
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

                    s1Completado = when {
                        condicion == null            -> false
                        esTipo1                      ->
                            fotoExiste(context, "Evidencia_predio$N_predio")
                        condicion.id_tPredio == null -> false
                        condicion.id_acPredio == null -> false
                        else ->
                            fotoExiste(context, "Evidencia_predio$N_predio")
                    }

                    val agua = db.fichaDao().obtenerConexionAgua(idFicha)
                    s2Completado = if (agua == null) {
                        false
                    } else {
                        val infoFichaDao = db.InfoFichaDao()
                        val json2 = infoFichaDao.getTodoMiCausa()
                        val minIdAgua = json2?.ubicacionConexionAgua
                            ?.mapNotNull { it.id_Uconexion }
                            ?.minOrNull()

                        val esNoUbicadaAgua = agua.id_Uconexion != null &&
                                agua.id_Uconexion == minIdAgua

                        if (esNoUbicadaAgua) {
                            true
                        } else {
                            agua.id_Uconexion != null && agua.id_Sconexion != null
                        }
                    }

                    val desague = db.fichaDao().obtenerDesague(idFicha)
                    s3Completado = if (desague == null) {
                        false
                    } else {
                        val infoFichaDao = db.InfoFichaDao()
                        val json2 = infoFichaDao.getTodoMiCausa()
                        val minIdDesague = json2?.ubicacionConexionDesague
                            ?.mapNotNull { it.id_UCdesague }
                            ?.minOrNull()

                        val esNoUbicadoDesague = desague.id_UCdesague != null &&
                                desague.id_UCdesague == minIdDesague

                        if (esNoUbicadoDesague) {
                            true
                        } else {
                            desague.id_UCdesague != null && desague.id_Udesague != null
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
                modifier = Modifier.fillMaxSize()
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
                                Text(text = "Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(text = "Ficha de\nInspección", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "Selecciona una sección para completar", fontSize = 13.sp, color = GrisTexto)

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
                                    scope.launch {


                                        rellenarDatosDePrueba(db, idFicha)

                                        val fichaFull: FichaFullCompleta? = withContext(Dispatchers.IO) {
                                            db.fichaDao().obtenerFichaFull(idFicha)
                                        }
                                        //luego hay q descomentar esto de abajo, es que era pesado tener quqe rellenar toda la ficha para una sola prueba
                                        /*
                                        val faltantes = validarSecciones(context, fichaFull, N_predio, ocultarSecciones, db)
                                        if (faltantes.isNotEmpty()) {
                                            val msg = if (faltantes.size == 1)
                                                "Falta completar la ${faltantes.first()}"
                                            else
                                                "Faltan completar: ${faltantes.dropLast(1).joinToString(", ")} y ${faltantes.last()}"
                                            snackbarHostState.showSnackbar(msg)
                                            return@launch
                                        }
                                        */

                                        withContext(Dispatchers.IO) { db.fichaDao().marcarComoAcabado(idFicha) }

                                        withContext(Dispatchers.IO) {
                                            val evidencias = db.fichaDao().getAllEvidencias()
                                                .filter { it.id_ficha == idFicha }
                                            for (evidencia in evidencias) {
                                                val ruta = evidencia.ruta_evidencia ?: continue
                                                subirImagenAlServidor(ruta)
                                            }
                                        }

                                        enviando = true
                                        val resultado = withContext(Dispatchers.IO) {
                                            EnvioRepository(context).enviar(idFicha)
                                        }
                                        enviando = false

                                        resultado.fold(
                                            onSuccess = {
                                                context.startActivity(Intent(context, FormularioEnviado::class.java).apply {
                                                    putExtra("enviado_servidor", true)
                                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                })
                                            },
                                            onFailure = {
                                                snackbarHostState.showSnackbar(
                                                    "Sin conexión. La ficha se guardó localmente.",
                                                    duration = SnackbarDuration.Long
                                                )
                                                context.startActivity(Intent(context, FormularioEnviado::class.java).apply {
                                                    putExtra("enviado_servidor", false)
                                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                })
                                            }
                                        )
                                    }
                                },
                                enabled = !enviando,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulMedio)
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

    private fun fotoExiste(context: Context, nombre: String): Boolean {
        val carpeta = File(context.getExternalFilesDir(null), "Pictures/MiApp")
        return carpeta.exists() &&
                carpeta.listFiles()?.any {
                    it.name.startsWith("foto_$nombre") && it.length() > 0
                } == true
    }

    private suspend fun validarSecciones(
        context: Context,
        full: FichaFullCompleta?,
        nPredio: Int,
        ocultarSecciones: Boolean,
        db: AppDatabase
    ): List<String> {
        val faltantes = mutableListOf<String>()
        if (full == null) { faltantes.add("Sección 1"); return faltantes }

        val cond = full.condicion?.condicion
        val esTipo1 = cond?.id_tPredio == 1
        val s1Ok = when {
            cond == null             -> false
            esTipo1                  -> fotoExiste(context, "Evidencia_predio$nPredio")
            cond.id_tPredio == null  -> false
            cond.id_acPredio == null -> false
            else                     -> fotoExiste(context, "Evidencia_predio$nPredio")
        }
        if (!s1Ok) faltantes.add("Sección 1")

        if (!ocultarSecciones) {
            val json2 = withContext(Dispatchers.IO) { db.InfoFichaDao().getTodoMiCausa() }

            val agua = full.conexionAgua?.conexion
            val minIdAgua = json2?.ubicacionConexionAgua
                ?.mapNotNull { it.id_Uconexion }?.minOrNull()
            val s2Ok = when {
                agua == null -> false
                agua.id_Uconexion != null && agua.id_Uconexion == minIdAgua -> true
                else -> agua.id_Uconexion != null && agua.id_Sconexion != null
            }
            if (!s2Ok) faltantes.add("Sección 2")

            val desague = full.desague?.inspeccion
            val minIdDesague = json2?.ubicacionConexionDesague
                ?.mapNotNull { it.id_UCdesague }?.minOrNull()
            val s3Ok = when {
                desague == null -> false
                desague.id_UCdesague != null && desague.id_UCdesague == minIdDesague -> true
                else -> desague.id_UCdesague != null && desague.id_Udesague != null
            }
            if (!s3Ok) faltantes.add("Sección 3")
        }

        return faltantes
    }

    fun subirImagenAlServidor(imagePath: String) {
        Thread {
            try {
                val file = File(imagePath)

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "foto",
                        file.name,
                        file.asRequestBody("image/*".toMediaTypeOrNull())
                    )
                    .build()

                val request = Request.Builder()
                    .url("http://10.0.2.2:5000/api/upload")
                    .post(requestBody)
                    .build()

                val client = OkHttpClient()
                val response = client.newCall(request).execute()

                println("RESPUESTA: ${response.body?.string()}")

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    @Composable
    fun BotonSeccion(numero: String, titulo: String, subtitulo: String, completado: Boolean, onClick: () -> Unit) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(AzulClaro), contentAlignment = Alignment.Center) {
                    Text(text = numero, color = AzulMedio, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = titulo, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AzulOscuro)
                    Text(text = subtitulo, fontSize = 12.sp, color = GrisTexto)
                }
                if (completado) Text(text = "✅", fontSize = 16.sp)
                Text(text = "›", fontSize = 22.sp, color = AzulMedio)
            }
        }
    }
}