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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.data.local.InfoPredioData
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.launch

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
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

            var json2 by remember { mutableStateOf<InfoPredioData?>(null) }

            // Estado local — se persiste en Room en cada cambio
            var estadoCajaSeleccionado  by remember { mutableStateOf<Int?>(null) }
            // FIX: marcoTapaSeleccionado ahora se guarda en inspeccion_desague.marco_tapa_desague
            var marcoTapaSeleccionado   by remember { mutableStateOf<Int?>(null) }
            var ubicacionSeleccionada   by remember { mutableStateOf<Int?>(null) }
            var usoDesagueSeleccionado  by remember { mutableStateOf<Int?>(null) }

            LaunchedEffect(Unit) {
                val db           = AppDatabase.getInstance(context)
                val infoFichaDao = db.InfoFichaDao()
                json2 = infoFichaDao.getTodoMiCausa()
                Log.d("Ventana3", "json2: $json2")

                val guardado = db.fichaDao().obtenerDesague(idFicha)
                guardado?.let {
                    estadoCajaSeleccionado = it.id_Cdesague
                    marcoTapaSeleccionado  = it.marco_tapa_desague
                    ubicacionSeleccionada  = it.id_UCdesague
                    usoDesagueSeleccionado = it.id_Udesague
                }
            }
            fun guardarDesague(){
                scope.launch {
                    val dao = AppDatabase.getInstance(context).fichaDao()
                    dao.insertDesague(
                        InspeccionDesague(
                        id_ficha = idFicha,
                        id_Cdesague = estadoCajaSeleccionado,
                        marco_tapa_desague = null,
                        id_UCdesague = ubicacionSeleccionada,
                        id_geoDesague = null,
                        id_Udesague = usoDesagueSeleccionado,
                        id_eps = 1
                    )
                    )
                }
            }





            val calificacionCaja = mapOf(
                1 to "B",
                2 to "R",
                3 to "M",

            )


            val ubicacionConexionDesague = remember(json2) {
                json2?.ubicacionConexionDesague
                    ?.associate { it.id_UCdesague to (it.nombre_UCdesague ?: "") }
                    ?: emptyMap()
            }
            val usoDesague = remember(json2) {
                json2?.usoDesague
                    ?.associate { it.id_Udesague to (it.nombre_Udesague ?: "") }
                    ?: emptyMap()
            }

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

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
                                text = "Inspección a la\nConexión Desagüe",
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

                        TarjetaSeccion(numero = "01", titulo = "Estado de caja, marco y tapa") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                /* esto tampoco funciona
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist(
                                        titulo = "Estado de caja",
                                        items = calificacionCaja,

                                        seleccionadoExterno = estadoCajaSeleccionado,
                                        onSeleccionado = { id ->
                                            estadoCajaSeleccionado = id
                                            guardarDesague()
                                        }
                                    )
                                }
                                */

                                //puede estar dando problemas que son dos checklist, que estan
                                //intentando entrar en 1 campo, de momento trabajar con
                                //solo "Estado de Caja"
                                /*
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist(
                                        titulo = "Estado de marco y tapa",
                                        items = calificacionCaja,
                                        seleccionadoExterno = marcoTapaSeleccionado,
                                        onSeleccionado = { id ->
                                            marcoTapaSeleccionado = id
                                            guardarDesague()
                                        }
                                    )
                                }
                                */

                                }
                            }
                        }

                        TarjetaSeccion(numero = "02", titulo = "Ubicación de la conexión") {
                            Checklist(
                                titulo = "Seleccionar ubicación",
                                items = ubicacionConexionDesague,
                                seleccionadoExterno = ubicacionSeleccionada,
                                onSeleccionado = { id ->
                                    ubicacionSeleccionada = id
                                    guardarDesague()
                                }
                            )
                        }

                        TarjetaSeccion(numero = "03", titulo = "Uso del desagüe") {
                            Checklist(
                                titulo = "Seleccionar uso",
                                items = usoDesague,
                                seleccionadoExterno = usoDesagueSeleccionado,
                                onSeleccionado = { id ->

                                    usoDesagueSeleccionado = id
                                    guardarDesague()
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
