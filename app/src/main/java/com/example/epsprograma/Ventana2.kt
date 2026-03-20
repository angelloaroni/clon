package com.example.epsprograma

import android.os.Bundle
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

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { finish() }
        })

        val N_predio = intent.getIntExtra("N_predio", 0)

        setContent {
            val existeConexion = listOf(
                ItemChecklist(1, "No se ubica conexión"),
                ItemChecklist(2, "Se ubica conexión"),
                ItemChecklist(3, "Se ubica conexión, pero NO frente al predio"),
                ItemChecklist(4, "Otro")
            )
            val situacionConexion = listOf(
                ItemChecklist(1, "Tubo cortado en caja"),
                ItemChecklist(2, "Llave cerrada"),
                ItemChecklist(3, "Cortado con cono u otro en válvula con medidor paralizado"),
                ItemChecklist(4, "By-pass con manguera o similar"),
                ItemChecklist(5, "Conexión paralela visible"),
                ItemChecklist(6, "Servicio activo en caja"),
                ItemChecklist(7, "Otro")
            )
            val calificacionEstadoCaja = listOf(
                ItemChecklist(1, "B"),
                ItemChecklist(2, "R"),
                ItemChecklist(3, "M"),
                ItemChecklist(4, "NT")
            )
            val ubicacionConexionDesague = listOf(
                ItemChecklist(1, "Vereda"),
                ItemChecklist(2, "Tierra"),
                ItemChecklist(3, "Otro")
            )
            val materialFrentePedrio = listOf(
                ItemChecklist(1, "Concreto"),
                ItemChecklist(2, "Tierra"),
                ItemChecklist(3, "Empedrado"),
                ItemChecklist(4, "Otro")
            )
            val materialVereda = listOf(
                ItemChecklist(1, "Concreto"),
                ItemChecklist(2, "Tierra"),
                ItemChecklist(3, "Empedrado"),
                ItemChecklist(4, "Otro")
            )
            val impedimentos = listOf(
                ItemChecklist(1, "Conexión sin medidor"),
                ItemChecklist(2, "Medidor manipulado"),
                ItemChecklist(3, "Caja en el interior con reja sin acceso"),
                ItemChecklist(4, "Caja sellada con concreto"),
                ItemChecklist(5, "Caja profunda"),
                ItemChecklist(6, "Caja inundada"),
                ItemChecklist(7, "Conexión en Edificio sin Acceso"),
                ItemChecklist(8, "Una Conexión para varios"),
                ItemChecklist(9, "Dos o más conexiones"),
                ItemChecklist(10, "Una Conexión para varios"),
                ItemChecklist(11, "Conexión en pasaje estrecho (< 2mt)"),
                ItemChecklist(12, "Conexión en pasaje ancho (> 2mt)"),
                ItemChecklist(13, "Objeto pesado sobre conexión"),
                ItemChecklist(14, "Otro impedimento")
            )

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                    // ── Banner ───────────────────────────────────────────────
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
                            Text(
                                text = "← Volver",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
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
                                seleccionadoExterno = FormularioEstado.v2_ubicacion,
                                onSeleccionado = { id -> FormularioEstado.v2_ubicacion = id }
                            )
                        }

                        TarjetaSeccion(numero = "02", titulo = "Situación de la conexión de agua") {
                            Checklist(
                                titulo = "Seleccionar situación",
                                items = situacionConexion,
                                seleccionadoExterno = FormularioEstado.v2_situacion,
                                onSeleccionado = { id -> FormularioEstado.v2_situacion = id }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara(
                                texto = "Evidencia situación conexión $N_predio",
                                fotoTomadaExterna = FormularioEstado.v2_situacionFoto,
                                onFotoTomada = { FormularioEstado.v2_situacionFoto = true }
                            )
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
                                        seleccionadoExterno = FormularioEstado.v2_calificacionCaja,
                                        onSeleccionado = { id -> FormularioEstado.v2_calificacionCaja = id }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Checklist(
                                        titulo = "Estado de marco y tapa",
                                        items = calificacionEstadoCaja,
                                        seleccionadoExterno = FormularioEstado.v2_calificacionMarco,
                                        onSeleccionado = { id -> FormularioEstado.v2_calificacionMarco = id }
                                    )
                                }
                            }
                        }

                        TarjetaSeccion(numero = "04", titulo = "Ubicación de la conexión del desagüe") {
                            Checklist(
                                titulo = "Seleccionar ubicación",
                                items = ubicacionConexionDesague,
                                seleccionadoExterno = FormularioEstado.v2_ubicacionDesague,
                                onSeleccionado = { id -> FormularioEstado.v2_ubicacionDesague = id }
                            )
                        }

                        TarjetaSeccion(numero = "05", titulo = "Material de la pista frente al predio") {
                            Checklist(
                                titulo = "Seleccionar material",
                                items = materialFrentePedrio,
                                seleccionadoExterno = FormularioEstado.v2_materialPista,
                                onSeleccionado = { id -> FormularioEstado.v2_materialPista = id }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara(
                                texto = "Evidencia material pista $N_predio",
                                fotoTomadaExterna = FormularioEstado.v2_materialPistaFoto,
                                onFotoTomada = { FormularioEstado.v2_materialPistaFoto = true }
                            )
                        }

                        TarjetaSeccion(numero = "06", titulo = "Material de vereda del predio") {
                            Checklist(
                                titulo = "Seleccionar material",
                                items = materialVereda,
                                seleccionadoExterno = FormularioEstado.v2_materialVereda,
                                onSeleccionado = { id -> FormularioEstado.v2_materialVereda = id }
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
                                        valorExterno = FormularioEstado.v2_medidorNumero,
                                        onGuardado = { txt -> FormularioEstado.v2_medidorNumero = txt }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Lectura", fontSize = 12.sp, color = GrisTexto)
                                    EscribirParametro(
                                        valorExterno = FormularioEstado.v2_medidorLectura,
                                        onGuardado = { txt -> FormularioEstado.v2_medidorLectura = txt }
                                    )
                                }
                            }
                            UtilizarCamara(
                                texto = "Evidencia medidor libre acceso $N_predio",
                                fotoTomadaExterna = FormularioEstado.v2_medidorFoto,
                                onFotoTomada = { FormularioEstado.v2_medidorFoto = true }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Checklist(
                                titulo = "Seleccionar impedimentos",
                                items = impedimentos,
                                seleccionadoExterno = FormularioEstado.v2_impedimentos,
                                onSeleccionado = { id -> FormularioEstado.v2_impedimentos = id }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel()
                            UtilizarCamara(
                                texto = "Evidencia impedimentos $N_predio",
                                fotoTomadaExterna = FormularioEstado.v2_impedimentosFoto,
                                onFotoTomada = { FormularioEstado.v2_impedimentosFoto = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}