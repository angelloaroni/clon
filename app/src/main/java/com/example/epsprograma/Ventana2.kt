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
import com.example.epsprograma.Componentes.EscribirParametro
import com.example.epsprograma.Componentes.UtilizarCamara
import com.example.epsprograma.data.local.ConexionAguaPredio
import com.example.epsprograma.data.local.InfoPredioData
import com.example.epsprograma.data.local.MedidorPredio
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

class Ventana2 : ComponentActivity() {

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

            var ubicacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var situacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var ubicacionDesague        by remember { mutableStateOf<Int?>(null) }
            var impedimentoSeleccionado by remember { mutableStateOf<Int?>(null) }
            var lugarSeleccionado       by remember { mutableStateOf<Int?>(null) }
            var estadoCajaTexto         by remember { mutableStateOf("") }
            var marcoTapaTexto          by remember { mutableStateOf("") }
            var materialPistaTexto      by remember { mutableStateOf("") }
            var materialVeredaTexto     by remember { mutableStateOf("") }
            var numeroMedidor           by remember { mutableStateOf("") }
            var lecturaMedidor          by remember { mutableStateOf("") }
            var idNoUbicadaAgua         by remember { mutableStateOf<Int?>(null) }

            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)
                val condicion = db.fichaDao().obtenerCondicion(idFicha)
                if (condicion?.id_tPredio == 1) { finish(); return@LaunchedEffect }
                mostrarContenido = true

                json2 = db.InfoFichaDao().getTodoMiCausa()
                idNoUbicadaAgua = json2?.ubicacionConexionAgua?.mapNotNull { it.id_Uconexion }?.minOrNull()

                db.fichaDao().obtenerConexionAgua(idFicha)?.let {
                    ubicacionSeleccionada   = it.id_Uconexion
                    situacionSeleccionada   = it.id_Sconexion
                    estadoCajaTexto         = it.calificacion_estado_caja ?: ""
                    marcoTapaTexto          = it.calificacion_marco_tapa  ?: ""
                    materialPistaTexto      = it.material_pista  ?: ""
                    materialVeredaTexto     = it.material_vereda ?: ""
                    ubicacionDesague        = it.id_UCdesague_agua
                    impedimentoSeleccionado = it.id_Dconexion
                    lugarSeleccionado       = it.id_Lconexion
                }

                db.medidorPredioDao().obtenerPorFichaYTipo(idFicha, "agua")?.let {
                    numeroMedidor  = it.numero_medidor ?: ""
                    lecturaMedidor = it.lectura_medidor?.toString() ?: ""
                }
            }

            fun guardarConexion(
                uConexion: Int?, sConexion: Int?, lConexion: Int?, dConexion: Int?, ucDesague: Int?,
                estCaja: String, marcTapa: String, matPista: String, matVereda: String
            ) {
                scope.launch {
                    AppDatabase.getInstance(context).fichaDao().insertConexionAgua(
                        ConexionAguaPredio(
                            id_ficha = idFicha, id_Uconexion = uConexion, id_geoConexion = null,
                            id_Sconexion = sConexion, id_estado_caja = null, id_Lconexion = lConexion,
                            id_Dconexion = dConexion, id_UCdesague_agua = ucDesague,
                            material_pista = matPista.ifBlank { null }, material_vereda = matVereda.ifBlank { null },
                            calificacion_estado_caja = estCaja.ifBlank { null },
                            calificacion_marco_tapa  = marcTapa.ifBlank { null },
                            id_eps = 1
                        )
                    )
                }
            }

            fun guardarConexionActual() = guardarConexion(
                ubicacionSeleccionada, situacionSeleccionada, lugarSeleccionado,
                impedimentoSeleccionado, ubicacionDesague, estadoCajaTexto,
                marcoTapaTexto, materialPistaTexto, materialVeredaTexto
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

            fun guardarMedidor() {
                scope.launch {
                    val db = AppDatabase.getInstance(context)
                    if (db.condicionPredioDao().obtenerPorFicha(idFicha) == null) {
                        db.condicionPredioDao().upsert(
                            com.example.epsprograma.data.local.CondicionPredio(
                                id_ficha = idFicha, id_tPredio = null, predio_habitado = false,
                                id_acPredio = null, id_geoPredio = null, id_eps = 1
                            )
                        )
                    }
                    db.medidorPredioDao().upsertPorTipo(
                        MedidorPredio(
                            id_ficha        = idFicha,
                            tipo_medidor    = "agua",
                            numero_medidor  = numeroMedidor.ifBlank { null },
                            lectura_medidor = lecturaMedidor.toDoubleOrNull() ?: if (lecturaMedidor.isNotBlank()) 0.0 else null,
                            id_eps          = 1
                        )
                    )
                    Log.d("Medidor", "Agua guardado: numero=$numeroMedidor lectura=$lecturaMedidor")
                }
            }

            // ── NUEVA función: resetea todos los datos de conexión agua de la ficha ──
            fun resetearTodoPorNoUbicadaAgua(idNuevaUbicacion: Int) {
                scope.launch {
                    val db = AppDatabase.getInstance(context)
                    withContext(Dispatchers.IO) {
                        // Borrar georeferencia de conexión agua si existe
                        val idGeoConexion = db.fichaDao().obtenerIdGeoConexionDeAgua(idFicha)
                        db.fichaDao().borrarConexionAgua(idFicha)
                        idGeoConexion?.let { db.infoGeo().deleteGeoConexionById(it) }
                        // Borrar evidencias y otros de agua de esta ficha
                        // (solo las de agua; las de predio y desague se conservan)
                        db.fichaDao().borrarEvidenciasPorTipos(
                            idFicha,
                            listOf(
                                "foto_no_ubicada_agua",
                                "foto_situacion_conexion",
                                "foto_lugar_conexion",
                                "foto_material_pista",
                                "foto_medidor_acceso",
                                "foto_impedimentos",
                                "evidenciaGeneralConexionA"
                            )
                        )
                        db.fichaDao().borrarOtrosPorTipos(
                            idFicha,
                            listOf(
                                "ubicacion_conexion_agua",
                                "situacion_conexion_agua",
                                "lugar_conexion_agua",
                                "ubicacion_desague_agua",
                                "impedimento_conexion"
                            )
                        )
                        // Borrar medidor de agua
                        db.medidorPredioDao().eliminarPorFichaYTipo(idFicha, "agua")
                    }
                    // Reiniciar estados locales
                    situacionSeleccionada   = null
                    estadoCajaTexto         = ""
                    marcoTapaTexto          = ""
                    materialPistaTexto      = ""
                    materialVeredaTexto     = ""
                    ubicacionDesague        = null
                    impedimentoSeleccionado = null
                    lugarSeleccionado       = null
                    numeroMedidor           = ""
                    lecturaMedidor          = ""
                    // Guardar conexión solo con la ubicación seleccionada
                    guardarConexion(
                        idNuevaUbicacion, null, null, null, null,
                        "", "", "", ""
                    )
                    Log.d("Ventana2", "Reset completo por no-ubicada agua. id_ficha=$idFicha")
                }
            }

            if (mostrarContenido) {
                val existeConexion = remember(json2) {
                    json2?.ubicacionConexionAgua?.associate { it.id_Uconexion to (it.nombre_Uconexion ?: "") } ?: emptyMap()
                }
                val situacionConexion = remember(json2) {
                    json2?.situacionConexionAgua?.associate { it.id_Sconexion to (it.nombre_Sconexion ?: "") } ?: emptyMap()
                }
                val impedimentos = remember(json2) {
                    json2?.datosConexionImpedimentos?.associate { it.id_Dconexion to (it.nombre_Dconexion ?: "") } ?: emptyMap()
                }
                val lugarConexion = remember(json2) {
                    json2?.lugarConexion?.associate { it.id_Lconexion to (it.nombre_Lconexion ?: "") } ?: emptyMap()
                }
                val ubicacionConexionDesague = mapOf(1 to "Vereda", 2 to "Tierra", 3 to "Otro")

                val conexionNoUbicada = ubicacionSeleccionada != null && ubicacionSeleccionada == idNoUbicadaAgua

                Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                                .padding(horizontal = 24.dp, vertical = 28.dp)
                        ) {
                            Column {
                                Text("Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("Inspección a la\nConexión de Agua", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(onClick = { finish() }, modifier = Modifier.align(Alignment.TopEnd),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF))
                            ) { Text("← Volver") }
                        }

                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

                            TarjetaSeccion(numero = "01", titulo = "Ubicación de la conexión") {
                                Checklist(
                                    titulo = "Seleccionar ubicación", items = existeConexion,
                                    seleccionadoExterno = ubicacionSeleccionada,
                                    onSeleccionado = { id ->
                                        val anterior = ubicacionSeleccionada
                                        ubicacionSeleccionada = id
                                        val esExcluyente = (id == idNoUbicadaAgua)
                                        if (esExcluyente) {
                                            // Opción 1 = "no se ubica": resetear todo de agua
                                            resetearTodoPorNoUbicadaAgua(id)
                                        } else {
                                            if (anterior == idNoUbicadaAgua) {
                                                // Venía de no-ubicada, limpiar campos locales
                                                situacionSeleccionada   = null
                                                estadoCajaTexto         = ""
                                                marcoTapaTexto          = ""
                                                materialPistaTexto      = ""
                                                materialVeredaTexto     = ""
                                                ubicacionDesague        = null
                                                impedimentoSeleccionado = null
                                                lugarSeleccionado       = null
                                            }
                                            guardarConexion(
                                                id,
                                                situacionSeleccionada,
                                                lugarSeleccionado,
                                                impedimentoSeleccionado,
                                                ubicacionDesague,
                                                estadoCajaTexto,
                                                marcoTapaTexto,
                                                materialPistaTexto,
                                                materialVeredaTexto
                                            )
                                        }
                                    },
                                    onOtroGuardado = { texto -> guardarOtro("ubicacion_conexion_agua", texto) }
                                )
                                if (conexionNoUbicada) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia no ubicada agua $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_no_ubicada_agua",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_no_ubicada_agua",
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

                            if (!conexionNoUbicada) {

                                TarjetaSeccion(numero = "02", titulo = "Situación de la conexión de agua") {
                                    Checklist(titulo = "Seleccionar situación", items = situacionConexion,
                                        seleccionadoExterno = situacionSeleccionada,
                                        onSeleccionado = { id -> situacionSeleccionada = id; guardarConexionActual() },
                                        onOtroGuardado = { texto -> guardarOtro("situacion_conexion_agua", texto) }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia situación conexión $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_situacion_conexion",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_situacion_conexion",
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

                                TarjetaSeccion(numero = "03", titulo = "Calificación del estado") {
                                    val calificacionOpciones = mapOf(1 to "Bueno", 2 to "Malo", 3 to "Pésimo")
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Estado de caja", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GrisTexto)
                                        Checklist(
                                            titulo = "Seleccionar calificación",
                                            items  = calificacionOpciones,
                                            seleccionadoExterno = calificacionOpciones.entries.firstOrNull { it.value == estadoCajaTexto }?.key,
                                            onSeleccionado = { id ->
                                                estadoCajaTexto = calificacionOpciones[id] ?: ""
                                                guardarConexionActual()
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
                                                guardarConexionActual()
                                            }
                                        )
                                    }
                                }

                                TarjetaSeccion(numero = "04", titulo = "Lugar de la conexión") {
                                    Checklist(titulo = "Seleccionar lugar", items = lugarConexion,
                                        seleccionadoExterno = lugarSeleccionado,
                                        onSeleccionado = { id -> lugarSeleccionado = id; guardarConexionActual() },
                                        onOtroGuardado = { texto -> guardarOtro("lugar_conexion_agua", texto) }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia lugar conexión $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_lugar_conexion",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_lugar_conexion",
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

                                TarjetaSeccion(numero = "05", titulo = "Ubicación de la conexión del desagüe") {
                                    Checklist(
                                        titulo = "Seleccionar ubicación",
                                        items = ubicacionConexionDesague,
                                        seleccionadoExterno = ubicacionDesague,
                                        onSeleccionado = { id -> ubicacionDesague = id; guardarConexionActual() },
                                        onOtroGuardado = { texto -> guardarOtro("ubicacion_desague_agua", texto) }
                                    )
                                }

                                TarjetaSeccion(numero = "06", titulo = "Material de la pista frente al predio") {
                                    val materialOpciones = mapOf(1 to "Tierra", 2 to "Concreto")
                                    Checklist(
                                        titulo = "Seleccionar material",
                                        items  = materialOpciones,
                                        seleccionadoExterno = materialOpciones.entries.firstOrNull { it.value == materialPistaTexto }?.key,
                                        onSeleccionado = { id ->
                                            materialPistaTexto = materialOpciones[id] ?: ""
                                            guardarConexionActual()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia material pista $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_material_pista",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_material_pista",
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

                                TarjetaSeccion(numero = "07", titulo = "Material de vereda del predio") {
                                    val materialOpciones = mapOf(1 to "Tierra", 2 to "Concreto")
                                    Checklist(
                                        titulo = "Seleccionar material",
                                        items  = materialOpciones,
                                        seleccionadoExterno = materialOpciones.entries.firstOrNull { it.value == materialVeredaTexto }?.key,
                                        onSeleccionado = { id ->
                                            materialVeredaTexto = materialOpciones[id] ?: ""
                                            guardarConexionActual()
                                        }
                                    )
                                }

                                TarjetaSeccion(numero = "08", titulo = "Datos de conexión, medidor e impedimentos") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Número", fontSize = 12.sp)
                                            // soloNumeros = true → teclado numérico
                                            EscribirParametro(
                                                valorExterno = numeroMedidor,
                                                soloNumeros  = true,
                                                onGuardado   = { numeroMedidor = it; guardarMedidor() }
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Lectura", fontSize = 12.sp)
                                            EscribirParametro(
                                                valorExterno = lecturaMedidor,
                                                soloNumeros  = true,
                                                onGuardado   = { lecturaMedidor = it; guardarMedidor() }
                                            )
                                        }
                                    }
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia medidor libre acceso $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_medidor_acceso",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_medidor_acceso",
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
                                    Checklist(titulo = "Seleccionar impedimentos", items = impedimentos,
                                        seleccionadoExterno = impedimentoSeleccionado,
                                        onSeleccionado = { id -> impedimentoSeleccionado = id; guardarConexionActual() },
                                        onOtroGuardado = { texto -> guardarOtro("impedimento_conexion", texto) }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    UtilizarCamara(
                                        texto         = "Evidencia impedimentos $N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "foto_impedimentos",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "foto_impedimentos",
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

                                TarjetaSeccion1(numero = "09", titulo = "Foto general de la sección") {
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto         = "Evidencia conexión de agua$N_predio",
                                        idFicha       = idFicha,
                                        tipoEvidencia = "evidenciaGeneralConexionA",
                                        onFotoTomada  = { ruta ->
                                            scope.launch {
                                                db.fichaDao().upsertEvidencia(
                                                    evidencia(
                                                        tipo_evidencia  = "evidenciaGeneralConexionA",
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