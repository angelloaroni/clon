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
import com.example.epsprograma.data.local.FichaFullCompleta
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class PaginaFicha : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val idFicha       = intent.getIntExtra("id_ficha", 0)
        val rol           = intent.getStringExtra("rol") ?: "inspector"
        val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""


        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val destino = Intent(this@PaginaFicha, MenuFiche::class.java).apply {
                    putExtra("rol", rol)
                    putExtra("nombre_usuario", nombreUsuario)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(destino)
                finish()
            }
        })

        setContent {

            val context  = LocalContext.current
            val db       = remember { AppDatabase.getInstance(context) }
            val N_predio = intent.getIntExtra("N_predio", 0)
            val json     = intent.getStringExtra("infoChecklist")

            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            var s1Completado by remember { mutableStateOf(false) }
            var s2Completado by remember { mutableStateOf(false) }
            var s3Completado by remember { mutableStateOf(false) }

            var ocultarSecciones by remember { mutableStateOf(false) }
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        // Cargar datos cada vez que la pantalla sea visible
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val condicion = db.fichaDao().obtenerCondicion(idFicha)
                                s1Completado = condicion != null
                                s2Completado = db.fichaDao().obtenerConexionAgua(idFicha) != null
                                s3Completado = db.fichaDao().obtenerDesague(idFicha) != null

                                // Actualizamos el estado de ocultamiento
                                ocultarSecciones = condicion?.id_tPredio == 1
                            }
                        }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    val condicion = db.fichaDao().obtenerCondicion(idFicha)
                    s1Completado = condicion != null
                    s2Completado = db.fichaDao().obtenerConexionAgua(idFicha) != null
                    s3Completado = db.fichaDao().obtenerDesague(idFicha) != null

                    ocultarSecciones = condicion?.id_tPredio == 1
                }
            }

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                modifier = Modifier.fillMaxSize()
            ) { padding ->
                Box(modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(GrisFondo)
                ) {
                    Column(modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                    ) {
                        Box(modifier = Modifier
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

                            BotonSeccion(
                                numero = "01",
                                titulo = "Condición del predio",
                                subtitulo = "Tipo, habitabilidad y medidor",
                                completado = s1Completado
                            ) {
                                val i = Intent(context, Ventana1::class.java).apply {
                                    putExtra("id_ficha", idFicha)
                                    putExtra("N_predio", N_predio)
                                    putExtra("infoChecklist", json)
                                }
                                context.startActivity(i)
                            }

                            if (!ocultarSecciones) {
                                BotonSeccion(
                                    numero = "02",
                                    titulo = "Inspección conexión de agua",
                                    subtitulo = "Ubicación, situación y estado",
                                    completado = s2Completado
                                ) {
                                    val i = Intent(context, Ventana2::class.java).apply {
                                        putExtra("id_ficha", idFicha)
                                        putExtra("N_predio", N_predio)
                                    }
                                    context.startActivity(i)
                                }

                                BotonSeccion(
                                    numero = "03",
                                    titulo = "Inspección conexión desagüe",
                                    subtitulo = "Ubicación y material",
                                    completado = s3Completado
                                ) {
                                    val i = Intent(context, Ventana3::class.java).apply {
                                        putExtra("id_ficha", idFicha)
                                        putExtra("N_predio", N_predio)
                                    }
                                    context.startActivity(i)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    scope.launch {
                                        val fichaFull: FichaFullCompleta? = withContext(Dispatchers.IO) {
                                            db.fichaDao().obtenerFichaFull(idFicha)
                                        }

                                        val error = validarFicha(context, fichaFull)

                                        if (error == null) {
                                            withContext(Dispatchers.IO) {
                                                db.fichaDao().marcarComoAcabado(idFicha)
                                            }
                                            val i = Intent(context, FormularioEnviado::class.java)
                                            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            context.startActivity(i)
                                        } else {
                                            snackbarHostState.showSnackbar(
                                                message = "No se puede enviar, falta: $error"
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulMedio)
                            ) {
                                Text("Enviar Formulario", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun validarFicha(context: Context, full: FichaFullCompleta?): String? {
        if (full == null) return "la información base de la ficha"
        val nPredio = full.ficha.id_suministro
        val cond = full.condicion?.condicion

        if (cond == null || cond.id_tPredio == 0 || cond.id_tPredio == null)
            return "seleccionar el Tipo de Predio en la Sección 1"

        // NUEVO: Si es ID 1, solo pedimos foto de S1 y permitimos enviar
        if (cond.id_tPredio == 1) {
            if (!verificarFoto(context, "Evidencia_predio$nPredio"))
                return "la foto de evidencia en la Sección 1"
            return null
        }

        if (cond.id_acPredio == 0 || cond.id_acPredio == null)
            return "seleccionar la Actividad en la Sección 1"

        if (!verificarFoto(context, "Evidencia_predio$nPredio"))
            return "la foto de evidencia en la Sección 1"

        val agua = full.conexionAgua?.conexion
        if (agua == null || agua.id_Uconexion == null)
            return "la Ubicación de Conexión en la Sección 2"

        if (!verificarFoto(context, "Evidencia situación conexión $nPredio"))
            return "la foto de situación en la Sección 2"

        val desague = full.desague?.inspeccion
        if (desague == null || desague.id_UCdesague == null)
            return "la Ubicación del Desagüe en la Sección 3"

        return null
    }

    private fun verificarFoto(context: Context, nombre: String): Boolean {
        val file = File(context.filesDir, "fotos/foto_$nombre.jpg")
        return file.exists() && file.length() > 0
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
                if (completado) {
                    Text(text = "✅", fontSize = 16.sp)
                }
                Text(text = "›", fontSize = 22.sp, color = AzulMedio)
            }
        }
    }
}