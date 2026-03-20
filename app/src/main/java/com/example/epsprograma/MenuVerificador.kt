package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.epsprograma.data.api.RetrofitClient
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorRojo  = Color(0xFFD32F2F)

/**
 * MenuVerificador — visible SOLO para usuarios con rol "verificador".
 * Permite buscar una ficha por ID de predio y navegar a PaginaFicha
 * pasando el rol para que allí aparezca el botón de Verificar.
 */
class MenuVerificador : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Botón físico de retroceso no hace nada desde el menú principal
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { /* sin acción */ }
        })

        setContent {
            val context = LocalContext.current
            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
            val rol = intent.getStringExtra("rol") ?: "verificador"

            var idPredio by remember { mutableStateOf("") }
            var errorBusqueda by remember { mutableStateOf("") }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GrisFondo)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Bienvenido, $nombreUsuario",
                                    color = Color(0xFF90CAF9),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Panel de\nVerificador",
                                    color = Blanco,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 32.sp
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0x33FFFFFF)
                            ) {
                                Text(
                                    text = "VERIFICADOR",
                                    color = Blanco,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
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
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Buscar ficha por ID de predio",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AzulOscuro
                                )

                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                                OutlinedTextField(
                                    value = idPredio,
                                    onValueChange = {
                                        idPredio = it
                                        errorBusqueda = ""
                                    },
                                    label = { Text("N° de predio") },
                                    placeholder = { Text("Ej: 1024") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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

                                if (errorBusqueda.isNotEmpty()) {
                                    Text(
                                        text = errorBusqueda,
                                        color = ColorRojo,
                                        fontSize = 13.sp
                                    )
                                }

                                Button(
                                    onClick = {
                                        val id = idPredio.toIntOrNull()
                                        if (id == null || id <= 0) {
                                            errorBusqueda = "Ingresa un número de predio válido."
                                        } else {
                                            // ─────────────────────────────────────────
                                            // Aquí podrías validar primero con la API
                                            // si el predio existe antes de navegar.
                                            // Por ahora navegamos directo.
                                            // ─────────────────────────────────────────
                                            val i = Intent(context, PaginaFicha::class.java)
                                            i.putExtra("N_predio", id)
                                            i.putExtra("rol", rol) // ← clave: pasamos el rol
                                            i.putExtra("nombre_usuario", nombreUsuario)
                                            context.startActivity(i)
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AzulMedio,
                                        contentColor = Blanco
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Buscar ficha", fontSize = 15.sp)
                                }
                            }
                        }

                        // Tarjeta informativa
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AzulClaro),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "ℹ️", fontSize = 16.sp)
                                Text(
                                    text = "Como verificador puedes revisar fichas completadas por inspectores y aprobarlas o rechazarlas con una observación.",
                                    fontSize = 13.sp,
                                    color = GrisTexto,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Botón cerrar sesión
                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    RetrofitClient.getDatabase(this@MenuVerificador)
                                        .usuarioDao().eliminarTodos()
                                    val i = Intent(context, MainActivity::class.java)
                                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    context.startActivity(i)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ColorRojo,
                                contentColor = Blanco
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar sesión")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}