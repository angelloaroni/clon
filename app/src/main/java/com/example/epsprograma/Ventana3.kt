package com.example.epsprograma

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.Componentes.Checklist
import com.example.epsprograma.Componentes.UtilizarCamara
import com.example.epsprograma.data.local.InfoPredioData
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.local.Otro
import com.example.epsprograma.data.local.evidencia
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class Ventana3 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { finish() }
        })

        val context = this

        setContent {
            val scope    = rememberCoroutineScope()
            val N_predio = intent.getIntExtra("N_predio", 0)
            val idFicha  = intent.getIntExtra("id_ficha", 0)

            var json2            by remember { mutableStateOf<InfoPredioData?>(null) }
            var mostrarContenido by remember { mutableStateOf(false) }

            var ubicacionSeleccionada  by remember { mutableStateOf<Int?>(null) }
            var usoDesagueSeleccionado by remember { mutableStateOf<Int?>(null) }
            var estadoCajaTexto        by remember { mutableStateOf("") }
            var marcoTapaTexto         by remember { mutableStateOf("") }

            var idNoUbicadaDesague by remember { mutableStateOf<Int?>(null) }

            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)

                val condicion = db.fichaDao().obtenerCondicion(idFicha)
                if (condicion?.id_tPredio == 1) { finish(); return@LaunchedEffect }
                mostrarContenido = true

                json2 = db.InfoFichaDao().getTodoMiCausa()
                idNoUbicadaDesague = json2?.ubicacionConexionDesague?.mapNotNull { it.id_UCdesague }?.minOrNull()

                db.fichaDao().obtenerDesague(idFicha)?.let {
                    ubicacionSeleccionada  = it.id_UCdesague
                    usoDesagueSeleccionado = it.id_Udesague
                    estadoCajaTexto        = it.calificacion_estado_caja ?: ""
                    marcoTapaTexto         = it.calificacion_marco_tapa  ?: ""
                }
            }

            fun guardarDesague(
                ucDesague: Int?,
                uDesague:  Int?,
                estCaja:   String,
                marcTapa:  String
            ) {
                scope.launch {
                    AppDatabase.getInstance(context).fichaDao().insertDesague(
                        InspeccionDesague(
                            id_ficha                 = idFicha,
                            id_Cdesague              = null,
                            marco_tapa_desague       = null,
                            id_UCdesague             = ucDesague,
                            id_geoDesague            = null,
                            id_Udesague              = uDesague,
                            id_eps                   = 1,
                            calificacion_estado_caja = estCaja.ifBlank { null },
                            calificacion_marco_tapa  = marcTapa.ifBlank { null }
                        )
                    )
                }
            }

            fun guardarDesagueActual() = guardarDesague(
                ubicacionSeleccionada, usoDesagueSeleccionado, estadoCajaTexto, marcoTapaTexto
            )

            fun guardarOtro(tipo: String, texto: String) {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        AppDatabase.getInstance(context).otroDao().insertarOtro(
                            Otro(id_ficha = idFicha, tipo_otro = tipo, texto_otro = texto)
                        )
                    }
                    Log.d("Otro", "Guardado: tipo=$tipo texto=$texto ficha=$idFicha")
                }
            }

            // ── NUEVA función: resetea todos los datos de desagüe de la ficha ──
            fun resetearTodoPorNoUbicadaDesague(idNuevaUbicacion: Int) {
                scope.launch {
                    val db = AppDatabase.getInstance(context)
                    withContext(Dispatchers.IO) {
                        // Borrar georeferencia de desague si existe
                        val idGeoDesague = db.fichaDao().obtenerIdGeoDesagueDeDesague(idFicha)
                        db.fichaDao().borrarDesague(idFicha)
                        idGeoDesague?.let { db.infoGeo().deleteGeoDesagueById(it) }
                        // Borrar evidencias de desague de esta ficha
                        db.fichaDao().borrarEvidenciasPorTipos(
                            idFicha,
                            listOf(
                                "foto_no_ubicada_desague",
                                "evidenciaGeneralConexionD"
                            )
                        )
                        db.fichaDao().borrarOtrosPorTipos(
                            idFicha,
                            listOf(
                                "ubicacion_conexion_desague",
                                "uso_desague"
                            )
                        )
                    }
                    usoDesagueSeleccionado = null
                    estadoCajaTexto        = ""
                    marcoTapaTexto         = ""
                    guardarDesague(idNuevaUbicacion, null, "", "")
                    Log.d("Ventana3", "Reset completo por no-ubicada desague. id_ficha=$idFicha")
                }
            }

            if (mostrarContenido) {
                val ubicacionConexionDesague = remember(json2) {
                    json2?.ubicacionConexionDesague?.associate { it.id_UCdesague to (it.nombre_UCdesague ?: "") } ?: emptyMap()
                }
                val usoDesague = remember(json2) {
                    json2?.usoDesague?.associate { it.id_Udesague to (it.nombre_Udesague ?: "") } ?: emptyMap()
                }

                val desagueNoUbicado = ubicacionSeleccionada != null &&
                        ubicacionSeleccionada == idNoUbicadaDesague

                Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                                .padding(horizontal = 24.dp, vertical = 28.dp)
                        ) {
                            Column {
                                Text("Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("Inspección a la\nConexión Desagüe", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(onClick = { finish() }, modifier = Modifier.align(Alignment.TopEnd),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF))
                            ) { Text("← Volver") }
                        }

                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

                            TarjetaSeccion(numero = "01", titulo = "Ubicación de la conexión") {
                                Checklist(
                                    titulo = "Seleccionar ubicación",
                                    items  = ubicacionConexionDesague,
                                    seleccionadoExterno = ubicacionSeleccionada,
                                    onSeleccionado = { id ->
                                        val anterior = ubicacionSeleccionada
                                        ubicacionSeleccionada = id
                                        val esExcluyente = (id == idNoUbicadaDesague)
                                        if (esExcluyente) {
                                            resetearTodoPorNoUbicadaDesague(id)
                                        } else {
                                            if (anterior == idNoUbicadaDesague) {
                                                usoDesagueSeleccionado = null
                                                estadoCajaTexto        = ""
                                                marcoTapaTexto         = ""
                                            }
                                            guardarDesague(
                                                id,
                                                usoDesagueSeleccionado,
                                                estadoCajaTexto,
                                                marcoTapaTexto
                                            )
                                        }
                                    },
                                    onOtroGuardado = { texto -> guardarOtro("ubicacion_conexion_desague", texto) }
                                )
                                if (desagueNoUbicado) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia no ubicada desague $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_no_ubicada_desague",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_no_ubicada_desague",
                                                        ruta_evidencia  = ruta,
                                                        url_archivo     = null,
                                                        peso_archivo_kb = null,
                                                        hash_integridad = null,
                                                        fecha_registo   = null,
                                                        id_ficha        = idFicha
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                            }

                            if (!desagueNoUbicado) {

                                TarjetaSeccion(numero = "02", titulo = "Estado de caja, marco y tapa") {
                                    val calificacionOpciones = mapOf(1 to "Bueno", 2 to "Malo", 3 to "Pésimo")
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Estado de caja", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GrisTexto)
                                        Checklist(
                                            titulo = "Seleccionar calificación",
                                            items  = calificacionOpciones,
                                            seleccionadoExterno = calificacionOpciones.entries.firstOrNull { it.value == estadoCajaTexto }?.key,
                                            onSeleccionado = { id ->
                                                estadoCajaTexto = calificacionOpciones[id] ?: ""
                                                guardarDesagueActual()
                                            }
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Marco y tapa", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GrisTexto)
                                        Checklist(
                                            titulo = "Seleccionar calificación",
                                            items  = calificacionOpciones,
                                            seleccionadoExterno = calificacionOpciones.entries.firstOrNull { it.value == marcoTapaTexto }?.key,
                                            onSeleccionado = { id ->
                                                marcoTapaTexto = calificacionOpciones[id] ?: ""
                                                guardarDesagueActual()
                                            }
                                        )
                                    }
                                }

                                TarjetaSeccion(numero = "03", titulo = "Uso del desagüe") {
                                    Checklist(
                                        titulo = "Seleccionar uso", items = usoDesague,
                                        seleccionadoExterno = usoDesagueSeleccionado,
                                        onSeleccionado = { id -> usoDesagueSeleccionado = id; guardarDesagueActual() },
                                        onOtroGuardado = { texto -> guardarOtro("uso_desague", texto) }
                                    )
                                }

                                TarjetaSeccion1(numero = "04", titulo = "Foto general de la sección") {
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia de desague$N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "evidenciaGeneralConexionD",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "evidenciaGeneralConexionD",
                                                        ruta_evidencia  = ruta,
                                                        url_archivo     = null,
                                                        peso_archivo_kb = null,
                                                        hash_integridad = null,
                                                        fecha_registo   = null,
                                                        id_ficha        = idFicha
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}