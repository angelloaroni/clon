package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import com.example.epsprograma.Componentes.UtilizarCamara

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorVerde = Color(0xFF2E7D32)
private val ColorRojo  = Color(0xFFD32F2F)
private val VerdeSuave = Color(0xFFE8F5E9)
private val RojoSuave  = Color(0xFFFFEBEE)


class Ventana4 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val N_predio = intent.getIntExtra("N_predio", 0)
            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""

            var observacion by remember { mutableStateOf("") }
            var estadoEnvio by remember { mutableStateOf<String?>(null) }
            var errorObservacion by remember { mutableStateOf("") }

            // fotoEvidenciaTomada sigue usándose solo para mostrarlo en la tarjeta
            // de resultado. El tick del botón de cámara lo maneja UtilizarCamara internamente.
            var fotoEvidenciaTomada by remember { mutableStateOf(false) }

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

                    // ── Banner ────────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Column {
                            Text(
                                text = "Predio N° $N_predio · Verificador: $nombreUsuario",
                                color = Color(0xFF90CAF9),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Verificación\nde Ficha",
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
                        Spacer(modifier = Modifier.height(4.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Observación del verificador",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AzulOscuro
                                )
                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                                Text(
                                    text = "Escribe los comentarios o hallazgos sobre esta ficha. Si rechazas, la observación es obligatoria.",
                                    fontSize = 13.sp,
                                    color = GrisTexto,
                                    lineHeight = 18.sp
                                )

                                OutlinedTextField(
                                    value = observacion,
                                    onValueChange = {
                                        observacion = it
                                        errorObservacion = ""
                                    },
                                    label = { Text("Observación") },
                                    placeholder = { Text("Ej: Se encontró medidor manipulado en sección 2...") },
                                    minLines = 4,
                                    maxLines = 8,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AzulMedio,
                                        unfocusedBorderColor = Color(0xFFB0BEC5),
                                        focusedLabelColor = AzulMedio,
                                        unfocusedLabelColor = GrisTexto,
                                        cursorColor = AzulMedio
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (errorObservacion.isNotEmpty()) {
                                    Text(
                                        text = errorObservacion,
                                        color = ColorRojo,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Evidencia fotográfica",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AzulOscuro
                                )
                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                                Text(
                                    text = "Adjunta fotos que respalden tu verificación o los hallazgos encontrados.",
                                    fontSize = 13.sp,
                                    color = GrisTexto,
                                    lineHeight = 18.sp
                                )

                                // CORREGIDO: ya no usa fotoTomadaExterna (parámetro eliminado).
                                // onFotoTomada sigue actualizando fotoEvidenciaTomada para
                                // mostrarlo en la tarjeta de resultado al confirmar/rechazar.
                                UtilizarCamara(
                                    texto = "Evidencia verificacion predio $N_predio",
                                    onFotoTomada = { fotoEvidenciaTomada = true }
                                )

                                // Foto de hallazgo — sin callback, solo para registro
                                UtilizarCamara(
                                    texto = "Hallazgo verificacion predio $N_predio"
                                )
                            }
                        }

                        // ── Tarjeta de resultado (si ya se tomó una acción) ────
                        if (estadoEnvio != null) {
                            val esConfirmado = estadoEnvio == "confirmado"
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (esConfirmado) VerdeSuave else RojoSuave
                                ),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (esConfirmado) "✅" else "❌",
                                        fontSize = 20.sp
                                    )
                                    Column {
                                        Text(
                                            text = if (esConfirmado) "Ficha confirmada" else "Ficha rechazada",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (esConfirmado) ColorVerde else ColorRojo
                                        )
                                        if (observacion.isNotEmpty()) {
                                            Text(
                                                text = "Obs: $observacion",
                                                fontSize = 12.sp,
                                                color = GrisTexto,
                                                lineHeight = 16.sp
                                            )
                                        }
                                        if (fotoEvidenciaTomada) {
                                            Text(
                                                text = "📷 Evidencia fotográfica adjunta",
                                                fontSize = 12.sp,
                                                color = GrisTexto,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val i = Intent(context, MenuVerificador::class.java)
                                    i.putExtra("rol", "verificador")
                                    i.putExtra("nombre_usuario", nombreUsuario)
                                    i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    context.startActivity(i)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AzulMedio,
                                    contentColor = Blanco
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Volver al menú")
                            }

                        } else {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (observacion.isBlank()) {
                                            errorObservacion = "Para rechazar debes escribir una observación."
                                        } else {
                                            estadoEnvio = "rechazado"
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorRojo,
                                        contentColor = Blanco
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Rechazar", fontSize = 15.sp)
                                }

                                // Botón CONFIRMAR
                                Button(
                                    onClick = {
                                        estadoEnvio = "confirmado"
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorVerde,
                                        contentColor = Blanco
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Confirmar", fontSize = 15.sp)
                                }
                            }

                            // Nota de ayuda
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = AzulClaro),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("ℹ️", fontSize = 14.sp)
                                    Text(
                                        text = "La observación es opcional al confirmar, pero obligatoria al rechazar. La evidencia fotográfica es siempre opcional.",
                                        fontSize = 12.sp,
                                        color = GrisTexto,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}