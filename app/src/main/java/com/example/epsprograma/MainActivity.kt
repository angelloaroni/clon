package com.example.epsprograma

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.local.UsuarioDao
import kotlinx.coroutines.launch
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { /* sin acción */ }
        })

        val db         = RetrofitClient.getDatabase(this)
        val usuarioDao = db.usuarioDao()

        setContent {
            var permissionsGranted by remember { mutableStateOf(false) }


            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                permissionsGranted = permissions.values.all { it }
                if (!permissionsGranted) {
                    Toast.makeText(this, "Se requieren permisos de ubicación para el funcionamiento de la app", Toast.LENGTH_LONG).show()
                }
            }

            LaunchedEffect(Unit) {
                launcher.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ))
            }

            if (permissionsGranted) {
                LaunchedEffect(Unit) {
                    val sesionActiva = usuarioDao.getUsuarios().firstOrNull()
                    if (sesionActiva != null) {

                        val destino = when (sesionActiva.cargo_usuario) {
                            "VERIFICADOR" -> Intent(this@MainActivity, MenuVerificador::class.java).apply {
                                putExtra("rol", "verificador")
                                putExtra("nombre_usuario", sesionActiva.nombre_completo ?: "")
                            }
                            else -> Intent(this@MainActivity, MenuFiche::class.java).apply {
                                putExtra("rol", "inspector")
                                putExtra("nombre_usuario", sesionActiva.nombre_completo ?: "")
                            }
                        }
                        destino.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(destino)
                        finish()
                    }
                }
                mostrarLoginScreen(usuarioDao)
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    @Composable
    private fun mostrarLoginScreen(usuarioDao: UsuarioDao) {
        val coroutineScope = rememberCoroutineScope()
        val context        = LocalContext.current
        val db = RetrofitClient.getDatabase(context)
        var usuario    by remember { mutableStateOf("") }
        var contrasena by remember { mutableStateOf("") }
        var cargando   by remember { mutableStateOf(false) }
        var error      by remember { mutableStateOf("") }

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
                        .padding(horizontal = 24.dp, vertical = 36.dp)
                ) {
                    Column {
                        Text(
                            text = "EPS Programa",
                            color = Color(0xFF90CAF9),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Iniciar\nSesión",
                            color = Blanco,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 34.sp
                        )
                    }
                }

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

                            if (error.isNotEmpty()) {
                                Text(
                                    text = error,
                                    color = Color(0xFFD32F2F),
                                    fontSize = 13.sp
                                )
                            }

                            Button(
                                onClick = {
                                    error    = ""
                                    cargando = true
                                    coroutineScope.launch {
                                        try {
                                            val respuesta = RetrofitClient.api.login(usuario, contrasena)
                                            Log.d("LOGIN", "status=${respuesta.status}")

                                            if (respuesta.status == 200 && respuesta.data != null) {
                                                val datosUsuario = respuesta.data

                                                val rol            = respuesta.data.cargo_usuario
                                                Log.d("LOGIN_ROL", "cargo_usuario recibido: '$rol'")

                                                val nombreCompleto = respuesta.data.nombre_completo ?: ""
                                                val infoResponse = try {
                                                    RetrofitClient.api.getInformacion(datosUsuario.id_eps)
                                                } catch (e: Exception) {
                                                    Log.e("API_ERROR", "No se pudo obtener la info de la EPS: ${e.message}")
                                                    null
                                                }
                                                withContext(Dispatchers.IO) {
                                                    // 2. GUARDAMOS EL USUARIO
                                                    usuarioDao.eliminarTodos()
                                                    usuarioDao.insertUsuario(datosUsuario)

                                                    if (infoResponse?.data != null) {
                                                        val infoFichaDao = RetrofitClient.getDatabase(context).InfoFichaDao()
                                                        infoFichaDao.insertarTodaLaInformacion(infoResponse.data)
                                                        Log.d("LOGIN", "Base de datos local sincronizada con catálogos")
                                                    }
                                                }
                                                val json2 = Gson().toJson(infoResponse?.data)
                                                withContext(Dispatchers.IO) {
                                                    usuarioDao.eliminarTodos()
                                                    usuarioDao.insertUsuario(datosUsuario)
                                                }
                                                val destino = when (rol) {
                                                    "VERIFICADOR" -> Intent(context, MenuVerificador::class.java).apply {
                                                        putExtra("rol", rol)
                                                        putExtra("nombre_usuario", nombreCompleto)
                                                        putExtra("infoChecklist", json2)
                                                        Log.d("MainActivity", "infoChecklist: $json2")
                                                    }
                                                    else -> Intent(context, MenuFiche::class.java).apply {
                                                        putExtra("rol", "inspector")
                                                        putExtra("nombre_usuario", nombreCompleto)
                                                        putExtra("infoChecklist", json2)
                                                        Log.d("MainActivity", "infoChecklist: $json2")
                                                    }
                                                }
                                                destino.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                                                context.startActivity(destino)
                                                finish()

                                            } else {
                                                error = "Usuario o contraseña incorrectos"
                                            }

                                        } catch (e: Exception) {
                                            Log.e("LOGIN", "Error: ${e.message}")
                                            Log.e("LOGIN", "=== ERROR COMPLETO ===")
                                            Log.e("LOGIN", "Tipo: ${e::class.java.simpleName}")
                                            Log.e("LOGIN", "Mensaje: ${e.message}")
                                            Log.e("LOGIN", "Causa: ${e.cause?.message}")
                                            Log.e("LOGIN", "StackTrace: ${e.stackTraceToString()}")
                                            error = "Sin conexión o error del servidor"

                                        } finally {
                                            cargando = false
                                        }
                                    }
                                },
                                enabled  = !cargando,
                                shape    = RoundedCornerShape(8.dp),
                                colors   = ButtonDefaults.buttonColors(
                                    containerColor = AzulMedio,
                                    contentColor   = Blanco
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (cargando) {
                                    CircularProgressIndicator(
                                        color       = Blanco,
                                        strokeWidth = 2.dp,
                                        modifier    = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text("Ingresar", fontSize = 16.sp)
                                }
                            }
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            db.clearAllTables()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD32F2F),
                                    contentColor = Blanco
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reset DB", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}