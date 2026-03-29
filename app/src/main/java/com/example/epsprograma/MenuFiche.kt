package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.Componentes.Checklist
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.InfoPE
import com.example.epsprograma.data.local.Suministro
import com.example.epsprograma.data.model.AppDatabase
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorRojo  = Color(0xFFD32F2F)
private val ColorGris  = Color(0xFF90A4AE)

class MenuFiche : ComponentActivity() {

    private var fichaPendienteState = mutableStateOf<Ficha?>(null)
    private var cargandoFichaState  = mutableStateOf(true)

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val db = AppDatabase.getInstance(this@MenuFiche)
            fichaPendienteState.value = withContext(Dispatchers.IO) {
                db.fichaDao().obtenerUltimaFichaIncompleta()
            }
            cargandoFichaState.value = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { }
        })

        setContent {
            val scope   = rememberCoroutineScope()
            val context = LocalContext.current
            val db      = remember { AppDatabase.getInstance(context) }

            val json = intent.getStringExtra("infoChecklist")
            
            val fichaPendiente by fichaPendienteState
            val cargandoFicha  by cargandoFichaState

            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
            val rol           = intent.getStringExtra("rol") ?: "inspector"
            
            // Estados para suministros
            var suministroMap by remember { mutableStateOf<Map<Int, String>?>(null) }
            var suministroSeleccionadoId by remember { mutableStateOf<Int?>(null) }
            var cargandoSuministros by remember { mutableStateOf(false) }

            // Cargar suministros locales al iniciar la pantalla
            LaunchedEffect(Unit) {
                val locales = withContext(Dispatchers.IO) { db.suministroDao().obtenerTodos() }
                if (locales.isNotEmpty()) {
                    suministroMap = locales.associate { it.id_suministro to (it.direccion ?: "ID: ${it.id_suministro}") }
                }
            }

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
                            Text(text = "Bienvenido, $nombreUsuario", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Gestión\nde Fichas", color = Blanco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        
                        // SECCIÓN DE SUMINISTROS
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Suministro / Predio", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AzulOscuro)
                                Spacer(Modifier.height(8.dp))
                                
                                Checklist(
                                    titulo = if (suministroMap == null) "Cargar suministros primero" else "Seleccionar Suministro",
                                    items = suministroMap?:emptyMap(),
                                    seleccionadoExterno = suministroSeleccionadoId,
                                    onSeleccionado = { id -> suministroSeleccionadoId = id }
                                )

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        scope.launch {
                                            cargandoSuministros = true
                                            try {
                                                val usuarios = withContext(Dispatchers.IO) { db.usuarioDao().getUsuarios() }
                                                val usuarioActual = usuarios.firstOrNull()
                                                
                                                if (usuarioActual != null) {
                                                    val response = RetrofitClient.api.obtenerSuministros(usuarioActual.id_eps)
                                                    if (response.status == 200 && response.data != null) {
                                                        // Guardar en Room para uso offline
                                                        withContext(Dispatchers.IO) {
                                                            db.suministroDao().borrarTodo()
                                                            db.suministroDao().insertarLista(response.data)
                                                        }
                                                        // Actualizar UI
                                                        suministroMap = response.data.associate { it.id_suministro to (it.direccion ?: "ID: ${it.id_suministro}") }
                                                        Toast.makeText(context, "Suministros sincronizados", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        Toast.makeText(context, "Servidor: ${response.message}", Toast.LENGTH_LONG).show()
                                                    }
                                                } else {
                                                    Toast.makeText(context, "Error: Usuario no encontrado localmente", Toast.LENGTH_SHORT).show()
                                                }
                                            } catch (e: Exception) {
                                                Log.e("API_ERROR", "Error: ${e.message}")
                                                Toast.makeText(context, "Error de conexión", Toast.LENGTH_SHORT).show()
                                            } finally {
                                                cargandoSuministros = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro),
                                    enabled = !cargandoSuministros
                                ) {
                                    if (cargandoSuministros) {
                                        CircularProgressIndicator(color = Blanco, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    } else {
                                        Text("Actualizar Suministros")
                                    }
                                }
                            }
                        }

                        // BOTÓN NUEVA FICHA
                        Button(
                            onClick = {
                                if (suministroSeleccionadoId == null) {
                                    Toast.makeText(context, "Selecciona un suministro causa", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                scope.launch {
                                    val idGenerado = withContext(Dispatchers.IO) {
                                        val usuario = db.usuarioDao().getUsuarios().firstOrNull()
                                        
                                        val nuevaFicha = Ficha(
                                            id_ficha = 0,
                                            nombre_inspector = usuario?.nombre_completo ?: "",
                                            id_inspector = usuario?.id_usuario ?: 0,
                                            DNI_inspector = usuario?.dni_usuario ?: "",
                                            firma_inspector = usuario?.firma ?: "",
                                            id_eps = usuario?.id_eps ?: 1,
                                            id_suministro = suministroSeleccionadoId!!,
                                            estaAcabado = false
                                        )
                                        db.fichaDao().insertFicha(nuevaFicha).toInt()
                                    }

                                    val i = Intent(this@MenuFiche, PaginaFicha::class.java).apply {
                                        putExtra("id_ficha", idGenerado)
                                        putExtra("rol", rol)
                                        putExtra("nombre_usuario", nombreUsuario)
                                        putExtra("infoChecklist", json)
                                    }
                                    startActivity(i)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulMedio, contentColor = Blanco),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = suministroSeleccionadoId != null
                        ) {
                            Text("Nueva Ficha", fontSize = 16.sp)
                        }

                        // BOTÓN CONTINUAR FICHA
                        Button(
                            onClick = {
                                val ficha = fichaPendiente ?: return@Button
                                scope.launch {
                                    val i = Intent(this@MenuFiche, PaginaFicha::class.java).apply {
                                        putExtra("id_ficha", ficha.id_ficha)
                                        putExtra("rol", rol)
                                        putExtra("nombre_usuario", nombreUsuario)
                                        putExtra("infoChecklist", json)
                                    }
                                    startActivity(i)
                                }
                            },
                            enabled = !cargandoFicha && fichaPendiente != null,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (fichaPendiente != null) AzulOscuro else ColorGris,
                                contentColor = Blanco
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (cargandoFicha) {
                                CircularProgressIndicator(color = Blanco, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = if (fichaPendiente != null) "Continuar Ficha (ID: ${fichaPendiente!!.id_ficha})" else "Sin fichas pendientes",
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    withContext(Dispatchers.IO) {
                                        db.usuarioDao().eliminarTodos()
                                        // No borramos suministros al cerrar sesión para que el siguiente pueda verlos
                                    }
                                    val i = Intent(this@MenuFiche, MainActivity::class.java)
                                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(i)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorRojo, contentColor = Blanco),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }
    }
}