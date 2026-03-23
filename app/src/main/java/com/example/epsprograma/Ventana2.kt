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

            // Estado local — se persiste en Room en cada cambio
            var ubicacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var situacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var estadoCajaSeleccionado  by remember { mutableStateOf<Int?>(null) }
            var marcoTapaSeleccionado   by remember { mutableStateOf<Int?>(null) }
            var ubicacionDesague        by remember { mutableStateOf<Int?>(null) }
            var materialPista           by remember { mutableStateOf<Int?>(null) }
            var materialVereda          by remember { mutableStateOf<Int?>(null) }
            var impedimentoSeleccionado by remember { mutableStateOf<Int?>(null) }
            // FIX: campos de medidor — ahora se guardan en Room al presionar el botón
            var numeroMedidor           by remember { mutableStateOf("") }
            var lecturaMedidor          by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                val db           = AppDatabase.getInstance(context)
                val infoFichaDao = db.InfoFichaDao()
                json2 = infoFichaDao.getTodoMiCausa()
                Log.d("Ventana2", "json2: $json2")

                // Restaurar datos de conexión de agua
                val guardado = db.fichaDao().obtenerConexionAgua(idFicha)
                guardado?.let {
                    ubicacionSeleccionada   = it.id_Uconexion
                    situacionSeleccionada   = it.id_Sconexion
                    estadoCajaSeleccionado  = it.id_estado_caja
                    marcoTapaSeleccionado   = it.material_vereda?.toIntOrNull()
                    ubicacionDesague        = it.id_UCdesague_agua
                    materialPista           = it.material_pista?.toIntOrNull()
                    impedimentoSeleccionado = it.id_Dconexion
                }

                // FIX: restaurar datos del medidor guardados en esta ventana
                val medidorGuardado = db.fichaDao().obtenerMedidor(idFicha)
                medidorGuardado?.let {
                    numeroMedidor  = it.numero_medidor ?: ""
                    lecturaMedidor = it.lectura_medidor?.toString() ?: ""
                }
            }

            // Guarda el estado completo de conexión de agua en Room — se llama en cada cambio
            fun guardarConexion() {
                scope.launch {
                    val dao = AppDatabase.getInstance(context).fichaDao()
                    dao.insertConexionAgua(
                        ConexionAguaPredio(
                            id_ficha          = idFicha,
                            id_Uconexion      = ubicacionSeleccionada,
                            id_geoConexion    = null,
                            id_Sconexion      = situacionSeleccionada,
                            id_estado_caja    = estadoCajaSeleccionado,
                            id_Lconexion      = null,
                            id_Dconexion      = impedimentoSeleccionado,
                            id_UCdesague_agua = ubicacionDesague,
                            material_pista    = materialPista?.toString(),
                            material_vereda   = marcoTapaSeleccionado?.toString(),
                            id_eps            = 1
                        )
                    )
                }
            }

            // FIX: guarda el medidor en Room — llamado desde el botón "Guardar Datos Medidor"
            fun guardarMedidor() {
                scope.launch {
                    val dao = AppDatabase.getInstance(context).medidorPredioDao()
                    dao.upsert(
                        MedidorPredio(
                            id_ficha        = idFicha,
                            numero_medidor  = numeroMedidor,
                            lectura_medidor = lecturaMedidor.toDoubleOrNull(),
                            id_eps          = 1
                        )
                    )
                    Log.d("Ventana2", "Medidor guardado: $numeroMedidor / $lecturaMedidor")
                }
            }

            val existeConexion = remember(json2) {
                json2?.ubicacionConexionAgua
                    ?.associate { it.id_Uconexion to (it.nombre_Uconexion ?: "") }
                    ?: emptyMap()
            }

            val situacionConexion = remember(json2) {
                json2?.situacionConexionAgua
                    ?.associate { it.id_Sconexion to (it.nombre_Sconexion ?: "") }
                    ?: emptyMap()
            }

            val lugarConexion = remember(json2) {
                json2?.lugarConexion
                    ?.associate { it.id_Lconexion to (it.nombre_Lconexion ?: "") }
                    ?: emptyMap()
            }

            val impedimentos = remember(json2) {
                json2?.datosConexionImpedimentos
                    ?.associate { it.id_Dconexion to (it.nombre_Dconexion ?: "") }
                    ?: emptyMap()
            }

            Log.d("Ventana2", "impedimentos: ${json2?.datosConexionImpedimentos}")

            val calificacionEstadoCaja = mapOf(
                1 to "B",
                2 to "R",
                3 to "M",
                4 to "NT"
            )
            val ubicacionConexionDesague = mapOf(
                1 to "Vereda",
                2 to "Tierra",
                3 to "Otro"
            )
            val materialFrentePredio = mapOf(
                1 to "Concreto",
                2 to "Tierra",
                3 to "Empedrado",
                4 to "Otro"
            )
            val materialVeredaMap = mapOf(
                1 to "Concreto",
                2 to "Tierra",
                3 to "Empedrado",
                4 to "Otro"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GrisFondo)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Column {
                            Text(
                                text = "Predio N° $N_predio",
                                color = Color(0xFF90CAF9),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Inspección a la\nConexión de Agua",
                                color = Blanco,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp
                            )
                        }

                        Button(
                            onClick = { finish() },
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x33FFFFFF),
                                contentColor = Blanco
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(text = "← Volver", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TarjetaSeccion(numero = "01", titulo = "Ubicación de la conexión") {
                            Checklist(
                                titulo = "Seleccionar ubicación",
                                items = existeConexion,
                                seleccionadoExterno = ubicacionSeleccionada,
                                onSeleccionado = { id ->
                                    ubicacionSeleccionada = id
                                    guardarConexion()
                                }
                            )
                        }

                        TarjetaSeccion(numero = "02", titulo = "Situación de la conexión de agua") {
                            Checklist(
                                titulo = "Seleccionar situación",
                                items = situacionConexion,
                                seleccionadoExterno = situacionSeleccionada,
                                onSeleccionado = { id ->
                                    situacionSeleccionada = id
                                    guardarConexion()
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara("Evidencia situación conexión $N_predio")
                        }

                        TarjetaSeccion(numero = "03", titulo = "Calificación del estado") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist(
                                        titulo = "Estado de caja",
                                        items = calificacionEstadoCaja,
                                        seleccionadoExterno = estadoCajaSeleccionado,
                                        onSeleccionado = { id ->
                                            estadoCajaSeleccionado = id
                                            guardarConexion()
                                        }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist(
                                        titulo = "Estado de marco y tapa",
                                        items = calificacionEstadoCaja,
                                        seleccionadoExterno = marcoTapaSeleccionado,
                                        onSeleccionado = { id ->
                                            marcoTapaSeleccionado = id
                                            guardarConexion()
                                        }
                                    )
                                }
                            }
                        }

                        TarjetaSeccion(numero = "04", titulo = "Ubicación de la conexión del desagüe") {
                            Checklist(
                                titulo = "Seleccionar ubicación",
                                items = ubicacionConexionDesague,
                                seleccionadoExterno = ubicacionDesague,
                                onSeleccionado = { id ->
                                    ubicacionDesague = id
                                    guardarConexion()
                                }
                            )
                        }

                        TarjetaSeccion(numero = "05", titulo = "Material de la pista frente al predio") {
                            Checklist(
                                titulo = "Seleccionar material",
                                items = materialFrentePredio,
                                seleccionadoExterno = materialPista,
                                onSeleccionado = { id ->
                                    materialPista = id
                                    guardarConexion()
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara("Evidencia material pista $N_predio")
                        }

                        TarjetaSeccion(numero = "06", titulo = "Material de vereda del predio") {
                            Checklist(
                                titulo = "Seleccionar material",
                                items = materialVeredaMap,
                                seleccionadoExterno = marcoTapaSeleccionado,
                                onSeleccionado = { id ->
                                    marcoTapaSeleccionado = id
                                    guardarConexion()
                                }
                            )
                        }

                        TarjetaSeccion(numero = "07", titulo = "Datos de conexión, medidor e impedimentos") {
                            Text(
                                text = "Medidor con libre acceso",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = GrisTexto
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Número", fontSize = 12.sp, color = GrisTexto)
                                    EscribirParametro(
                                        valorExterno = numeroMedidor,
                                        onGuardado   = { numeroMedidor = it }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Lectura", fontSize = 12.sp, color = GrisTexto)
                                    EscribirParametro(
                                        valorExterno = lecturaMedidor,
                                        onGuardado   = { lecturaMedidor = it }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // FIX: botón que persiste el medidor en Room
                            Button(
                                onClick = { guardarMedidor() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulMedio)
                            ) {
                                Text("Guardar Datos Medidor", color = Blanco)
                            }
                            UtilizarCamara("Evidencia medidor libre acceso $N_predio")
                            Spacer(modifier = Modifier.height(8.dp))
                            Checklist(
                                titulo = "Seleccionar impedimentos",
                                items = impedimentos,
                                seleccionadoExterno = impedimentoSeleccionado,
                                onSeleccionado = { id ->
                                    impedimentoSeleccionado = id
                                    guardarConexion()
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara("Evidencia impedimentos $N_predio")
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}