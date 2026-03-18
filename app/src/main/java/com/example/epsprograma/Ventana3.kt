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
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val Divisor    = Color(0xFFE2E8F0)

class Ventana3 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val N_predio = intent.getIntExtra("N_predio", 0)

            val calificacionCaja = listOf(
                ItemChecklist(1, "B"),
                ItemChecklist(2, "R"),
                ItemChecklist(3, "M"),
                ItemChecklist(4, "NT")
            )

            val ubicacionConexion = listOf(
                ItemChecklist(1, "Vereda"),
                ItemChecklist(2, "Tierra"),
                ItemChecklist(3, "Otro")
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
                            .background(
                                Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio))
                            )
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
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // Tarjeta 1: Calificación estado caja y marco/tapa
                        TarjetaSeccion(numero = "01", titulo = "Estado de caja, marco y tapa") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist("Estado de caja", items = calificacionCaja)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist("Estado marco y tapa", items = calificacionCaja)
                                }
                            }
                        }

                        // Tarjeta 2: Ubicación conexión
                        TarjetaSeccion(numero = "02", titulo = "Ubicación de la conexión") {
                            Checklist("Seleccionar ubicación", items = ubicacionConexion)
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}