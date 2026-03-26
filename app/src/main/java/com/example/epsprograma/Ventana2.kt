package com.example.epsprograma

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
import com.example.epsprograma.data.local.InfoPredioData
import com.example.epsprograma.data.local.MedidorPredio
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

            // Selecciones de checklist
            var ubicacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var situacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var ubicacionDesague        by remember { mutableStateOf<Int?>(null) }
            var impedimentoSeleccionado by remember { mutableStateOf<Int?>(null) }

            // ── CAMPOS DE TEXTO (antes eran Checklist) ──
            // Estado de caja y Marco y tapa ahora son texto libre
            var estadoCajaTexto   by remember { mutableStateOf("") }
            var marcoTapaTexto    by remember { mutableStateOf("") }

            // Textos de material
            var materialPistaTexto  by remember { mutableStateOf("") }
            var materialVeredaTexto by remember { mutableStateOf("") }

            // Medidor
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
                    // Estado de caja y marco/tapa se almacenan como texto en material_pista / material_vereda
                    // Los campos originales id_estado_caja / marcoTapa eran Int: los recuperamos como texto
                    estadoCajaTexto         = it.material_pista ?: ""
                    marcoTapaTexto          = it.material_vereda ?: ""
                    ubicacionDesague        = it.id_UCdesague_agua
                    impedimentoSeleccionado = it.id_Dconexion
                }

                val medidorGuardado = db.fichaDao().obtenerMedidor(idFicha)
                medidorGuardado?.let {
                    numeroMedidor  = it.numero_medidor ?: ""
                    lecturaMedidor = it.lectura_medidor?.toString() ?: ""
                }
            }

            // Guarda la fila ConexionAguaPredio completa con los valores actuales
            fun guardarConexion() {
                scope.launch {
                    val dao = AppDatabase.getInstance(context).fichaDao()
                    dao.insertConexionAgua(
                        ConexionAguaPredio(
                            id_ficha          = idFicha,
                            id_Uconexion      = ubicacionSeleccionada,
                            id_geoConexion    = null,
                            id_Sconexion      = situacionSeleccionada,
                            // id_estado_caja se deja null porque ahora es texto libre
                            id_estado_caja    = null,
                            id_Lconexion      = null,
                            id_Dconexion      = impedimentoSeleccionado,
                            id_UCdesague_agua = ubicacionDesague,
                            // Reutilizamos material_pista / material_vereda para estado caja y marco/tapa
                            material_pista    = estadoCajaTexto.ifBlank { null },
                            material_vereda   = marcoTapaTexto.ifBlank { null },
                            id_eps            = 1
                        )
                    )
                }
            }

            fun guardarMedidor() {
                scope.launch {
                    val db = AppDatabase.getInstance(context)

                    // Garantizar fila padre en condicion_del_predio antes de insertar medidor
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

                val ubicacionConexionDesague = mapOf(1 to "Vereda", 2 to "Tierra", 3 to "Otro")

                val idNoUbicadaAgua = remember(existeConexion) {
                    existeConexion.keys.minOrNull()
                }
                val conexionNoUbicada = ubicacionSeleccionada != null &&
                        ubicacionSeleccionada == idNoUbicadaAgua

                Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                        // ── Banner ────────────────────────────────────────────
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

                            // ── 01 Ubicación de la conexión ───────────────────
                            TarjetaSeccion(numero = "01", titulo = "Ubicación de la conexión") {
                                Checklist(
                                    titulo = "Seleccionar ubicación",
                                    items = existeConexion,
                                    seleccionadoExterno = ubicacionSeleccionada,
                                    onSeleccionado = { id ->
                                        ubicacionSeleccionada = id
                                        if (id == idNoUbicadaAgua) {
                                            situacionSeleccionada   = null
                                            estadoCajaTexto         = ""
                                            marcoTapaTexto          = ""
                                            ubicacionDesague        = null
                                            impedimentoSeleccionado = null
                                        }
                                        guardarConexion()
                                    }
                                )
                                if (conexionNoUbicada) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    UtilizarCamara("Evidencia no ubicada agua $N_predio")
                                }
                            }

                            if (!conexionNoUbicada) {

                                TarjetaSeccion(numero = "02", titulo = "Situación de la conexión de agua") {
                                    Checklist(
                                        titulo = "Seleccionar situación",
                                        items = situacionConexion,
                                        seleccionadoExterno = situacionSeleccionada,
                                        onSeleccionado = { id -> situacionSeleccionada = id; guardarConexion() }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    UtilizarCamara("Evidencia situación conexión $N_predio")
                                }

                                // ── 03 Calificación del estado — ahora TextFields ──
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
                                            // onGuardado se llama al perder foco → persiste sin botón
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

                                TarjetaSeccion(numero = "04", titulo = "Ubicación de la conexión del desagüe") {
                                    Checklist("Seleccionar ubicación", ubicacionConexionDesague, ubicacionDesague) { id -> ubicacionDesague = id; guardarConexion() }
                                }

                                TarjetaSeccion(numero = "05", titulo = "Material de la pista frente al predio") {
                                    EscribirParametro(
                                        valorExterno = materialPistaTexto,
                                        onGuardado = { nuevoValor ->
                                            materialPistaTexto = nuevoValor
                                            guardarConexion()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    UtilizarCamara("Evidencia material pista $N_predio")
                                }

                                TarjetaSeccion(numero = "06", titulo = "Material de vereda del predio") {
                                    EscribirParametro(
                                        valorExterno = materialVeredaTexto,
                                        onGuardado = { nuevoValor ->
                                            materialVeredaTexto = nuevoValor
                                            guardarConexion()
                                        }
                                    )
                                }

                                TarjetaSeccion(numero = "07", titulo = "Datos de conexión, medidor e impedimentos") {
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
                                    Button(
                                        onClick = { guardarMedidor() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Guardar Datos Medidor")
                                    }
                                    UtilizarCamara("Evidencia medidor libre acceso $N_predio")
                                    Checklist(
                                        titulo = "Seleccionar impedimentos",
                                        items = impedimentos,
                                        seleccionadoExterno = impedimentoSeleccionado,
                                        onSeleccionado = { id -> impedimentoSeleccionado = id; guardarConexion() }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    EvidenciaLabel()
                                    UtilizarCamara("Evidencia impedimentos $N_predio")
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