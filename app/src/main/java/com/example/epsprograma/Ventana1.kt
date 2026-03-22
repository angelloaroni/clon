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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.local.InfoPredioData
import kotlin.collections.emptyMap
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.epsprograma.data.local.InfoPE
import com.example.epsprograma.data.model.AppDatabase
import com.google.gson.Gson

private val AzulOscuro1 = Color(0xFF0D3B66)
private val AzulMedio1  = Color(0xFF1A6BAA)
private val AzulClaro1  = Color(0xFFE8F4FD)
private val AzulAccent1 = Color(0xFF2196F3)
private val GrisTexto1  = Color(0xFF4A5568)
private val GrisFondo1  = Color(0xFFF7FAFC)
private val Blanco1     = Color(0xFFFFFFFF)
private val Divisor1    = Color(0xFFE2E8F0)

class Ventana1 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
        val context = this
        val json = intent.getStringExtra("infoChecklist")
        Log.d("Ventana1", "JSON recibido: $json")


        setContent {
            var json2 by remember { mutableStateOf<InfoPredioData?>(null) }

            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)
                val InfoFichaDao = db.InfoFichaDao()
                json2 = InfoFichaDao.getTodoMiCausa()

                Log.d("PeoplePCausa",json2.toString())
            }

            val infoData = remember {
                json?.let {
                    Gson().fromJson(it, InfoPE::class.java)
                }
            }

            val N_predio = intent.getIntExtra("N_predio", 0)

            val tiposPredio2 = remember(json2) {
                json2?.condicionPredio
                    ?.associate { it.id_tPredio to (it.nombre_tPredio ?: "") }
                    ?: emptyMap()
            }

            val actividadPredio2 = remember(json2) {
                json2?.actividadPredio
                    ?.associate { it.id_acPredio to (it.nombre_acPredio ?: "") }
                    ?: emptyMap()
            }

            Log.d("Jodete", "json2: $json2")

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo1)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro1, AzulMedio1)))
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
                                text = "Condición\ndel Predio",
                                color = Blanco1,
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
                                contentColor = Blanco1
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

                        TarjetaSeccion1(numero = "01", titulo = "Tipo de predio") {
                            Checklist(
                                titulo = "Seleccionar tipo",
                                items = tiposPredio2,
                                seleccionadoExterno = FormularioEstado.v1_tipoPredio,
                                onSeleccionado = { id -> FormularioEstado.v1_tipoPredio = id }
                            )
                        }

                        TarjetaSeccion1(numero = "02", titulo = "Predio habitado") {
                            ValorTrueOFalse(
                                valorExterno = FormularioEstado.v1_predioHabitado,
                                onSeleccionado = { v -> FormularioEstado.v1_predioHabitado = v }
                            )
                        }

                        TarjetaSeccion1(numero = "03", titulo = "Actividad en cualquier piso") {
                            var tipoSeleccionado by remember { mutableStateOf<Int?>(null) }

                            Checklist(
                                titulo = "Tipo Predio",
                                items = actividadPredio2,
                                seleccionadoExterno = tipoSeleccionado,
                                onSeleccionado = { tipoSeleccionado = it }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel1()
                            UtilizarCamara(
                                texto = "Evidencia_predio$N_predio",
                                fotoTomadaExterna = FormularioEstado.v1_actividadFoto,
                                onFotoTomada = { FormularioEstado.v1_actividadFoto = true }
                            )
                        }

                        TarjetaSeccion1(numero = "04", titulo = "Datos de medidor de energía") {
                            CampoMedidor(label = "Número") {
                                EscribirParametro(
                                    valorExterno = FormularioEstado.v1_medidorNumero,
                                    onGuardado = { txt -> FormularioEstado.v1_medidorNumero = txt }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CampoMedidor(label = "Lectura actual") {
                                EscribirParametro(
                                    valorExterno = FormularioEstado.v1_medidorLectura,
                                    onGuardado = { txt -> FormularioEstado.v1_medidorLectura = txt }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel1()
                            UtilizarCamara(
                                texto = "Evidencia_medidor$N_predio",
                                fotoTomadaExterna = FormularioEstado.v1_medidorFoto,
                                onFotoTomada = { FormularioEstado.v1_medidorFoto = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaSeccion1(
    numero: String,
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco1),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AzulClaro1),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numero,
                        color = AzulMedio1,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AzulOscuro1
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Divisor1, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            contenido()
        }
    }
}

@Composable
fun EvidenciaLabel1() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AzulAccent1)
        )
        Text(
            text = "Evidencia fotográfica",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = GrisTexto1
        )
    }
}

@Composable
fun CampoMedidor(label: String, campo: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = GrisTexto1
        )
        campo()
    }
}