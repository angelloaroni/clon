package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.epsprograma.data.api.RetrofitClient
import kotlinx.coroutines.launch
import com.example.epsprograma.data.model.AppDatabase
import kotlin.math.log

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = RetrofitClient.getDatabase(this)
        setContent {
            val coroutineScope = rememberCoroutineScope()
            val N_predio = intent.getIntExtra("N_predio", 0)
            val context = LocalContext.current
            var usuario by remember { mutableStateOf("") }
            var contrasena by remember { mutableStateOf("") }
            val usuarioDao = db.usuarioDao()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GrisFondo)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Banner superior
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio))
                            )
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Text(
                            text = "Iniciar Sesión",
                            color = Blanco,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Campos
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                OutlinedTextField(
                                    value = usuario,
                                    onValueChange = { usuario = it },
                                    label = { Text("Usuario") },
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

                                OutlinedTextField(
                                    value = contrasena,
                                    onValueChange = { contrasena = it },
                                    label = { Text("Contraseña") },
                                    visualTransformation = PasswordVisualTransformation(),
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

                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            try {
                                                // Llamada al backend
                                                val usuarioDesdeApi = RetrofitClient.api.login(usuario, contrasena)

                                                usuarioDao.eliminarTodos()

                                                usuarioDao.insertUsuario(usuarioDesdeApi.data)

                                                // Aquí podrías navegar a otra pantalla si todo salió bien
                                                val i = Intent(context, PaginaFicha::class.java)
                                                i.putExtra("N_predio", N_predio)
                                                context.startActivity(i)

                                            } catch (e: Exception) {
                                                Log.e("Error", "No se pudo traer el usuario: ${e.message}")
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AzulMedio,
                                        contentColor = Blanco
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Ingresar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}