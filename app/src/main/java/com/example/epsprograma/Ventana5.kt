package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.data.local.FichaPlanoPeMiCausa
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class Ventana5 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val idFichaRecibido = intent.getIntExtra("id_ficha_seleccionada", -1)

        setContent {
            val context = LocalContext.current
            var fichaState by remember { mutableStateOf<FichaPlanoPeMiCausa?>(null) }
            var cargando by remember { mutableStateOf(true) }

            // Buscamos la info en la base de datos local usando el ID
            LaunchedEffect(idFichaRecibido) {
                if (idFichaRecibido != -1) {
                    val db = AppDatabase.getInstance(context)
                    val lista = withContext(Dispatchers.IO) { db.verificadoDao().getFichaPlano() }
                    // Como el DAO no tiene búsqueda por ID, filtramos la lista obtenida
                    fichaState = lista.find { it.id_ficha == idFichaRecibido }
                }
                cargando = false
            }

            val ficha = fichaState

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Column {
                            Text("Detalles de Revisión Local", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text("Ficha #${ficha?.id_ficha ?: "---"}", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (cargando) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    } else if (ficha != null) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ItemFichaDetallada(ficha)
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            Text("No se encontró la ficha en la base de datos local", color = Color.Red)
                        }
                    }
                    Button(onClick = {
                        context.startActivity(Intent(context, Ventana4::class.java).apply {
                            putExtra("id_ficha", idFichaRecibido)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                    }) {
                        Text("Diagnosticar")
                    }
                }
            }
        }
    }
}

@Composable
fun ItemFichaDetallada(ficha: FichaPlanoPeMiCausa) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Información General", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
            HorizontalDivider(color = Color(0xFFF1F5F9))

            InfoRow(label = "Inspector", value = ficha.nombre_inspector)
            InfoRow(label = "DNI Inspector", value = ficha.DNI_inspector)
            InfoRow(label = "Tipo Predio", value = ficha.tipo_predio ?: "N/A")
            InfoRow(label = "Habitado", value = ficha.predio_habitado ?: "N/A")

            Spacer(modifier = Modifier.height(8.dp))
            Text("Detalles Técnicos", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
            HorizontalDivider(color = Color(0xFFF1F5F9))

            InfoRow(label = "Medidor", value = ficha.numero_medidor ?: "Sin medidor")
            InfoRow(label = "Lectura", value = ficha.lectura_medidor ?: "0.0")
            InfoRow(label = "Material Pista", value = ficha.material_pista ?: "N/A")
            InfoRow(label = "Ubicación Agua", value = ficha.ubicacion_conexion ?: "N/A")
            InfoRow(label = "Dirección (Lat/Lon)", value = "${ficha.latitud_predio ?: "0"}, ${ficha.longitud_predio ?: "0"}")
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 13.sp)
        Text(
            text = value,
            color = AzulOscuro,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}