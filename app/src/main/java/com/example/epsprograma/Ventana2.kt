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
import com.example.epsprograma.data.local.evidencia
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.launch

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val AzulAccent = Color(0xFF2196F3)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val Divisor    = Color(0xFFE2E8F0)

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

            var json2 by remember { mutableStateOf<InfoPredioData?>(null) }
            var mostrarContenido by remember { mutableStateOf(false) }

            var ubicacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var situacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var ubicacionDesague        by remember { mutableStateOf<Int?>(null) }
            var impedimentoSeleccionado by remember { mutableStateOf<Int?>(null) }
            var lugarSeleccionado       by remember { mutableStateOf<Int?>(null) }

            var estadoCajaTexto   by remember { mutableStateOf("") }
            var marcoTapaTexto    by remember { mutableStateOf("") }

            var materialPistaTexto  by remember { mutableStateOf("") }
            var materialVeredaTexto by remember { mutableStateOf("") }

            var numeroMedidor  by remember { mutableStateOf("") }
            var lecturaMedidor by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)

                val condicion = db.fichaDao().obtenerCondicion(idFicha)
                if (condicion?.id_tPredio == 1) {
                    finish()
                } else {
                    mostrarContenido = true
                }

                val infoFichaDao = db.InfoFichaDao()
                json2 = infoFichaDao.getTodoMiCausa()

                val guardado = db.fichaDao().obtenerConexionAgua(idFicha)
                guardado?.let {
                    ubicacionSeleccionada   = it.id_Uconexion
                    situacionSeleccionada   = it.id_Sconexion
                    estadoCajaTexto         = it.calificacion_estado_caja ?: ""
                    marcoTapaTexto          = it.calificacion_marco_tapa ?: ""
                    materialPistaTexto      = it.material_pista ?: ""
                    materialVeredaTexto     = it.material_vereda ?: ""
                    ubicacionDesague        = it.id_UCdesague_agua
                    impedimentoSeleccionado = it.id_Dconexion
                    lugarSeleccionado       = it.id_Lconexion
                }

                val medidorGuardado = db.fichaDao().obtenerMedidor(idFicha)
                medidorGuardado?.let {
                    numeroMedidor  = it.numero_medidor ?: ""
                    lecturaMedidor = it.lectura_medidor?.toString() ?: ""
                }
            }

            fun guardarConexion() {
                scope.launch {
                    val dao = AppDatabase.getInstance(context).fichaDao()
                    dao.insertConexionAgua(
                        ConexionAguaPredio(
                            id_ficha                 = idFicha,
                            id_Uconexion             = ubicacionSeleccionada,
                            id_geoConexion           = null,
                            id_Sconexion             = situacionSeleccionada,
                            id_estado_caja           = null, // CORRECCIÓN: era 1, violaba FK en servidor (tabla estado_caja)
                            id_Lconexion             = lugarSeleccionado,
                            id_Dconexion             = impedimentoSeleccionado,
                            id_UCdesague_agua        = ubicacionDesague,
                            material_pista           = materialPistaTexto.ifBlank { null },
                            material_vereda          = materialVeredaTexto.ifBlank { null },
                            calificacion_estado_caja = estadoCajaTexto.ifBlank { null },
                            calificacion_marco_tapa  = marcoTapaTexto.ifBlank { null },
                            id_eps                   = 1
                        )
                    )
                }
            }

            fun guardarMedidor() {
                scope.launch {
                    val db = AppDatabase.getInstance(context)

                    val condicionExistente = db.condicionPredioDao().obtenerPorFicha(idFicha)
                    if (condicionExistente == null) {
                        db.condicionPredioDao().upsert(
                            com.example.epsprograma.data.local.CondicionPredio(
                                id_ficha        = idFicha,
                                id_tPredio      = null,
                                predio_habitado = false,
                                id_acPredio     = null,
                                id_geoPredio    = null,
                                id_eps          = 1
                            )
                        )
                        Log.d("Medidor", "CondicionPredio placeholder creado V2 id_ficha=$idFicha")
                    }

                    db.medidorPredioDao().upsert(
                        MedidorPredio(
                            id_ficha        = idFicha,
                            numero_medidor  = numeroMedidor.ifBlank { null },
                            tipo_medidor    = "",
                            lectura_medidor = lecturaMedidor.toDoubleOrNull(),
                            id_eps          = 1
                        )
                    )
                    Log.d("Medidor", "Guardado V2: numero=$numeroMedidor lectura=$lecturaMedidor")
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

                val idNoUbicadaAgua = remember(existeConexion) {
                    existeConexion.keys.minOrNull()
                }
                val conexionNoUbicada = ubicacionSeleccionada != null &&
                        ubicacionSeleccionada == idNoUbicadaAgua

                Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                                .padding(horizontal = 24.dp, vertical = 28.dp)
                        ) {
                            Column {
                                Text(text = "Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(text = "Inspección a la\nConexión de Agua", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { finish() },
                                modifier = Modifier.align(Alignment.TopEnd),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF))
                            ) {
                                Text(text = "← Volver")
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

                            TarjetaSeccion(numero = "01", titulo = "Ubicación de la conexión") {
                                Checklist(
                                    titulo = "Seleccionar ubicación",
                                    items = existeConexion,
                                    seleccionadoExterno = ubicacionSeleccionada,
                                    onSeleccionado = { id ->
                                        ubicacionSeleccionada = id
                                        if (id == idNoUbicadaAgua) {
                                            situacionSeleccionada = null
                                            estadoCajaTexto = ""
                                            marcoTapaTexto = ""
                                            ubicacionDesague = null
                                            impedimentoSeleccionado = null
                                            lugarSeleccionado = null
                                        }
                                        guardarConexion()
                                    }
                                )
                                if (conexionNoUbicada) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia no ubicada agua $N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "foto_no_ubicada_agua",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "foto_no_ubicada_agua",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                db.fichaDao().insertEvidencias(evidencia)
                                                Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                                val lista = db.fichaDao().getAllEvidencias()
                                                Log.d("EVIDENCIA_TEST", lista.toString())
                                                Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                            }
                                        }
                                    )
                                }
                            }

                            if (!conexionNoUbicada) {

                                TarjetaSeccion(numero = "02", titulo = "Situación de la conexión de agua") {
                                    Checklist(
                                        titulo = "Seleccionar situación",
                                        items = situacionConexion,
                                        seleccionadoExterno = situacionSeleccionada,
                                        onSeleccionado = { id ->
                                            situacionSeleccionada = id; guardarConexion()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia situación conexión $N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "foto_situacion_conexion",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "foto_situacion_conexion",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                db.fichaDao().insertEvidencias(evidencia)
                                                Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                                val lista = db.fichaDao().getAllEvidencias()
                                                Log.d("EVIDENCIA_TEST", lista.toString())
                                                Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                            }
                                        }
                                    )
                                }

                                TarjetaSeccion(numero = "03", titulo = "Calificación del estado") {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Estado de caja",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = GrisTexto
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            EscribirParametro(
                                                valorExterno = estadoCajaTexto,
                                                onGuardado = { nuevoValor ->
                                                    estadoCajaTexto = nuevoValor
                                                    guardarConexion()
                                                }
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Marco y tapa",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = GrisTexto
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            EscribirParametro(
                                                valorExterno = marcoTapaTexto,
                                                onGuardado = { nuevoValor ->
                                                    marcoTapaTexto = nuevoValor
                                                    guardarConexion()
                                                }
                                            )
                                        }
                                    }
                                }

                                TarjetaSeccion(numero = "04", titulo = "Lugar de la conexión") {
                                    Checklist(
                                        titulo = "Seleccionar lugar",
                                        items = lugarConexion,
                                        seleccionadoExterno = lugarSeleccionado,
                                        onSeleccionado = { id ->
                                            lugarSeleccionado = id
                                            guardarConexion()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia lugar conexión $N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "foto_lugar_conexion",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "foto_lugar_conexion",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                db.fichaDao().insertEvidencias(evidencia)
                                                Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                                val lista = db.fichaDao().getAllEvidencias()
                                                Log.d("EVIDENCIA_TEST", lista.toString())
                                                Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                            }
                                        }
                                    )
                                }

                                TarjetaSeccion(numero = "05", titulo = "Ubicación de la conexión del desagüe") {
                                    Checklist(
                                        "Seleccionar ubicación",
                                        ubicacionConexionDesague,
                                        ubicacionDesague
                                    ) { id -> ubicacionDesague = id; guardarConexion() }
                                }

                                TarjetaSeccion(numero = "06", titulo = "Material de la pista frente al predio") {
                                    EscribirParametro(
                                        valorExterno = materialPistaTexto,
                                        onGuardado = { nuevoValor ->
                                            materialPistaTexto = nuevoValor
                                            guardarConexion()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia material pista $N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "foto_material_pista",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "foto_material_pista",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                db.fichaDao().insertEvidencias(evidencia)
                                                Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                                val lista = db.fichaDao().getAllEvidencias()
                                                Log.d("EVIDENCIA_TEST", lista.toString())
                                                Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                            }
                                        }
                                    )
                                }

                                TarjetaSeccion(numero = "07", titulo = "Material de vereda del predio") {
                                    EscribirParametro(
                                        valorExterno = materialVeredaTexto,
                                        onGuardado = { nuevoValor ->
                                            materialVeredaTexto = nuevoValor
                                            guardarConexion()
                                        }
                                    )
                                }

                                TarjetaSeccion(numero = "08", titulo = "Datos de conexión, medidor e impedimentos") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Número", fontSize = 12.sp)
                                            EscribirParametro(
                                                valorExterno = numeroMedidor,
                                                onGuardado = { nuevoValor ->
                                                    numeroMedidor = nuevoValor
                                                    guardarMedidor()
                                                }
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Lectura", fontSize = 12.sp)
                                            EscribirParametro(
                                                valorExterno = lecturaMedidor,
                                                onGuardado = { nuevoValor ->
                                                    lecturaMedidor = nuevoValor
                                                    guardarMedidor()
                                                }
                                            )
                                        }
                                    }

                                    val dbMedidor = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia medidor libre acceso $N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "foto_medidor_acceso",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "foto_medidor_acceso",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                dbMedidor.fichaDao().insertEvidencias(evidencia)
                                                Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                                val lista = dbMedidor.fichaDao().getAllEvidencias()
                                                Log.d("EVIDENCIA_TEST", lista.toString())
                                                Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                            }
                                        }
                                    )
                                    Checklist(
                                        titulo = "Seleccionar impedimentos",
                                        items = impedimentos,
                                        seleccionadoExterno = impedimentoSeleccionado,
                                        onSeleccionado = { id ->
                                            impedimentoSeleccionado = id; guardarConexion()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    val dbImpedimentos = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia impedimentos $N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "foto_impedimentos",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "foto_impedimentos",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                dbImpedimentos.fichaDao()
                                                    .insertEvidencias(evidencia)
                                                Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                                val lista =
                                                    dbImpedimentos.fichaDao().getAllEvidencias()
                                                Log.d("EVIDENCIA_TEST", lista.toString())
                                                Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                            }
                                        }
                                    )
                                }
                                TarjetaSeccion1(numero = "05", titulo ="Foto general de la sección") {


                                    val db = AppDatabase.getInstance(context)
                                    UtilizarCamara(
                                        texto = "Evidencia conexión de agua$N_predio",
                                        idFicha = idFicha,
                                        tipoEvidencia = "evidenciaGeneralConexionA",
                                        onFotoTomada = { ruta ->
                                            scope.launch {
                                                val evidencia = evidencia(
                                                    tipo_evidencia = "evidenciaGeneralConexionA",
                                                    ruta_evidencia = ruta,
                                                    url_archivo = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo = null,
                                                    id_ficha = idFicha
                                                )
                                                db.fichaDao().insertEvidencias(evidencia)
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