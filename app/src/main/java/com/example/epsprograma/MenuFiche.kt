package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.epsprograma.data.api.RetrofitClient
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorRojo  = Color(0xFFD32F2F)

class MenuFiche : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
            }
        })

        setContent {
            val json = intent.getStringExtra("infoChecklist")
            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
            val rol = intent.getStringExtra("rol") ?: "inspector"
            Log.d("MenuFiche", "JSON recibido: $json")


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
                        Column {
                            Text(
                                text = "Bienvenido, $nombreUsuario",
                                color = Color(0xFF90CAF9),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Gestión\nde Fichas",
                                color = Blanco,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                // Resetear estado del formulario al iniciar ficha nueva
                                FormularioEstado.reset()
                                val i = Intent(this@MenuFiche, PaginaFicha::class.java)
                                i.putExtra("rol", rol)
                                i.putExtra("nombre_usuario", nombreUsuario)
                                i.putExtra("N_predio", 0)
                                i.putExtra("infoChecklist", json)
                                startActivity(i)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulMedio,
                                contentColor = Blanco
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Nueva Ficha", fontSize = 16.sp)
                        }

                        Button(
                            onClick = {
                                // Continuar ficha existente — no se resetea el estado
                                val i = Intent(this@MenuFiche, PaginaFicha::class.java)
                                i.putExtra("rol", rol)
                                i.putExtra("nombre_usuario", nombreUsuario)
                                i.putExtra("infoChecklist", json)
                                startActivity(i)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulOscuro,
                                contentColor = Blanco
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continuar Ficha", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    // Borrar sesión de Room antes de ir al login
                                    RetrofitClient.getDatabase(this@MenuFiche)
                                        .usuarioDao().eliminarTodos()
                                    val i = Intent(this@MenuFiche, MainActivity::class.java)
                                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(i)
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