package com.example.epsprograma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val AzulAccent = Color(0xFF2196F3)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val Divisor    = Color(0xFFE2E8F0)

@Composable
fun TarjetaSeccion(
    numero: String,
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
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
                        .background(AzulClaro),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numero,
                        color = AzulMedio,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AzulOscuro
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Divisor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            contenido()
        }
    }
}

@Composable
fun EvidenciaLabel() {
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
                .background(AzulAccent)
        )
        Text(
            text = "Evidencia fotográfica",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = GrisTexto
        )
    }
}

class Ventana2 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val N_predio = intent.getIntExtra("N_predio", 0)

        setContent {
            val existeConexion = mapOf(
                1 to "No se ubica conexión",
                2 to "Se ubica conexión",
                3 to "Se ubica conexión, pero NO frente al predio",
                4 to "Otro"
            )
            val situacionConexion = mapOf(
                1 to "Tubo cortado en caja",
                2 to "Llave cerrada",
                3 to "Cortado con cono u otro en válvula con medidor paralizado",
                4 to "Bypass con manguera o similar",
                5 to "Conexión paralela visible",
                6 to "Servicio activo en caja",
                7 to "Otro"
            )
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
            val materialVereda = mapOf(
                1 to "Concreto",
                2 to "Tierra",
                3 to "Empedrado",
                4 to "Otro"
            )
            val impedimentos = mapOf(
                1 to "Conexión sin medidor",
                2 to "Medidor manipulado",
                3 to "Caja en el interior con reja sin acceso",
                4 to "Caja sellada con concreto",
                5 to "Caja profunda",
                6 to "Caja inundada",
                7 to "Conexión en Edificio sin Acceso",
                8 to "Una Conexión para varios",
                9 to "Dos o más conexiones",
                10 to "Una Conexión para varios",
                11 to "Conexión en pasaje estrecho (< 2mt)",
                12 to "Conexión en pasaje ancho (> 2mt)",
                13 to "Objeto pesado sobre conexión",
                14 to "Otro impedimento"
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
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TarjetaSeccion(numero = "01", titulo = "Ubicación de la conexión") {
                            Checklist("Seleccionar ubicación", items = existeConexion)
                        }

                        TarjetaSeccion(numero = "02", titulo = "Situación de la conexión de agua") {
                            Checklist("Seleccionar situación", items = situacionConexion)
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
                                    Checklist("Estado de caja", items = calificacionEstadoCaja)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist("Estado de marco y tapa", items = calificacionEstadoCaja)
                                }
                            }
                        }

                        TarjetaSeccion(numero = "04", titulo = "Ubicación de la conexión del desagüe") {
                            Checklist("Seleccionar ubicación", items = ubicacionConexionDesague)
                        }

                        TarjetaSeccion(numero = "05", titulo = "Material de la pista frente al predio") {
                            Checklist("Seleccionar material", items = materialFrentePredio)
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara("Evidencia material pista $N_predio")
                        }

                        TarjetaSeccion(numero = "06", titulo = "Material de vereda del predio") {
                            Checklist("Seleccionar material", items = materialVereda)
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
                                    EscribirParametro()
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Lectura", fontSize = 12.sp, color = GrisTexto)
                                    EscribirParametro()
                                }
                            }
                            UtilizarCamara("Evidencia medidor libre acceso $N_predio")
                            Spacer(modifier = Modifier.height(8.dp))
                            Checklist("Seleccionar impedimentos", items = impedimentos)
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