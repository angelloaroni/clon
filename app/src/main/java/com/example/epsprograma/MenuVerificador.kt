package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.example.epsprograma.data.api.RetrofitClient
import kotlinx.coroutines.launch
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
import com.example.epsprograma.Componentes.Checklist
import com.example.epsprograma.data.local.FichaPlanoPeMiCausa
import com.example.epsprograma.data.model.AppDatabase
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorRojo  = Color(0xFFD32F2F)

class MenuVerificador : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { }
        })

        setContent {
            val scope = rememberCoroutineScope()
            val context = LocalContext.current
            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
            
            var listaFichas by remember { mutableStateOf<List<FichaPlanoPeMiCausa>>(emptyList()) }
            var idFichaSeleccionada by remember { mutableStateOf<Int?>(null) }
            var cargando by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                cargando = true
                val db = AppDatabase.getInstance(context)

                // 1. Verificamos si hay datos almacenados localmente
                var datosLocales = withContext(Dispatchers.IO) { db.verificadoDao().getFichaPlano() }

                if (datosLocales.isEmpty()) {
                    // 2. Si no hay información, llamamos a la API
                    val usuarioActual = withContext(Dispatchers.IO) { db.usuarioDao().getUsuarios().firstOrNull() }
                    if (usuarioActual != null) {
                        try {
                            val response = RetrofitClient.api.obtenerFichasVerificador(usuarioActual.id_eps, usuarioActual.id_usuario)
                            Log.d("Menu_Verificador", "Response: $response")
                            if (response.status == 200 && response.data != null) {
                                // 3. Subimos la data recibida a la tabla local
                                withContext(Dispatchers.IO) {
                                    response.data.forEach { ficha ->
                                        db.verificadoDao().insertFichaPlano(ficha)
                                    }
                                }
                                datosLocales = response.data
                            }
                        } catch (e: Exception) {
                            Log.e("MENU_VERIF", "Error API: ${e.message}")
                        }
                    }
                }

                listaFichas = datosLocales
                cargando = false
            }

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Column {
                            Text(text = "Bienvenido Verificador", color = Color(0xFF90CAF9), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = nombreUsuario, color = Blanco, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Seleccionar Ficha para Revisar", fontWeight = FontWeight.Bold, color = AzulOscuro)
                                Spacer(modifier = Modifier.height(12.dp))

                                if (cargando) {
                                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                                } else {
                                    val itemsMap = listaFichas.associate { 
                                        it.id_ficha to "Ficha #${it.id_ficha} - ${it.nombre_inspector}"
                                    }

                                    Checklist(
                                        titulo = if (listaFichas.isEmpty()) "No hay fichas pendientes" else "Fichas Pendientes",
                                        items = itemsMap,
                                        seleccionadoExterno = idFichaSeleccionada,
                                        onSeleccionado = { idFichaSeleccionada = it }
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        if (idFichaSeleccionada != null) {
                                            val intent = Intent(context, Ventana5::class.java).apply {
                                                putExtra("id_ficha_seleccionada", idFichaSeleccionada)
                                            }
                                            startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Selecciona una ficha, causa", Toast.LENGTH_SHORT).show()
                                        }
                                        val fichaEncontrada = listaFichas.find { it.id_ficha == idFichaSeleccionada }
                                        if (fichaEncontrada != null) {
                                            // Convertimos a JSON para no llamar a la API otra vez
                                            val fichaJson = Gson().toJson(fichaEncontrada)
                                            val intent = Intent(context, Ventana5::class.java).apply {
                                                putExtra("ficha_seleccionada_json", fichaJson)
                                            }
                                            startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Selecciona una ficha, causa", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = idFichaSeleccionada != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulMedio)
                                ) {
                                    Text("Ver Detalles de Ficha")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                scope.launch {
                                    val db = AppDatabase.getInstance(context)
                                    db.verificadoDao().eliminarFichasPlano()
                                    withContext(Dispatchers.IO) { AppDatabase.getInstance(context).usuarioDao().eliminarTodos() }
                                    val i = Intent(context, MainActivity::class.java)
                                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(i)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorRojo)
                        ) {
                            Text("Cerrar Sesión")
                        }
                    }
                }
            }
        }
    }
}