package com.example.epsprograma

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.epsprograma.Componentes.Checklist
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.InfoPE
import com.example.epsprograma.data.local.Suministro
import com.example.epsprograma.data.model.AppDatabase
import com.example.epsprograma.data.repository.EnvioRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorRojo  = Color(0xFFD32F2F)
private val ColorGris  = Color(0xFF90A4AE)
private val ColorVerde = Color(0xFF388E3C)

class MenuFiche : ComponentActivity() {

    private var fichaPendienteState = mutableStateOf<Ficha?>(null)
    private var cargandoFichaState  = mutableStateOf(true)

    // Verifica si hay conexión a internet en el momento actual
    private fun hayInternet(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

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

            // Estados para el botón de reenvío
            var hayFichasParaEnviar by remember { mutableStateOf(false) }
            var hayInternet         by remember { mutableStateOf(false) }
            var enviandoPendientes  by remember { mutableStateOf(false) }
            var mostrarTooltip      by remember { mutableStateOf(false) }

            // Cargar suministros y verificar fichas pendientes al entrar
            LaunchedEffect(Unit) {
                // Suministros locales
                val locales = withContext(Dispatchers.IO) { db.suministroDao().obtenerTodos() }
                if (locales.isNotEmpty()) {
                    suministroMap = locales.associate { it.id_suministro to (it.direccion ?: "ID: ${it.id_suministro}") }
                }

                // Verificar fichas acabadas pendientes de envío (estaAcabado = true)
                val fichasAcabadas = withContext(Dispatchers.IO) { db.fichaDao().obtenerFichasParaEnviar() }
                hayFichasParaEnviar = fichasAcabadas.isNotEmpty()

                // Verificar internet
                hayInternet = hayInternet()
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
                                    items = suministroMap ?: emptyMap(),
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
                                                    val api = RetrofitClient.getApi(context)
                                                    val response = api.obtenerSuministros(usuarioActual.id_eps)
                                                    if (response.status == 200 && response.data != null) {
                                                        withContext(Dispatchers.IO) {
                                                            db.suministroDao().borrarTodo()
                                                            db.suministroDao().insertarLista(response.data)
                                                        }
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
                                    // Borrar TODAS las fichas incompletas (estaAcabado=0) y todo lo asociado
                                    withContext(Dispatchers.IO) {
                                        db.fichaDao().borrarTodasFichasIncompletas()
                                    }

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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (!hayFichasParaEnviar || !hayInternet || enviandoPendientes) return@Button
                                    enviandoPendientes = true
                                    scope.launch {
                                        try {
                                            val repo = EnvioRepository(context)
                                            val fichasAcabadas = withContext(Dispatchers.IO) {
                                                db.fichaDao().obtenerFichasParaEnviar()
                                            }
                                            var enviadas = 0
                                            var fallidas = 0
                                            for (ficha in fichasAcabadas) {
                                                val resultado = withContext(Dispatchers.IO) { repo.enviar(ficha.id_ficha) }
                                                resultado.fold(
                                                    onSuccess = { enviadas++ },
                                                    onFailure = { e ->
                                                        fallidas++
                                                        Log.w("REENVIO", "Ficha ${ficha.id_ficha} falló: ${e.message}")
                                                    }
                                                )
                                            }
                                            val restantes = withContext(Dispatchers.IO) { db.fichaDao().obtenerFichasParaEnviar() }
                                            hayFichasParaEnviar = restantes.isNotEmpty()

                                            val msg = when {
                                                fallidas == 0 -> " $enviadas ficha(s) enviada(s) correctamente"
                                                enviadas == 0 -> " No se pudo enviar ninguna ficha"
                                                else          -> " $enviadas enviada(s), $fallidas con error"
                                            }
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        } catch (e: Exception) {
                                            Log.e("REENVIO", "Error inesperado: ${e.message}")
                                            Toast.makeText(context, "Error inesperado: ${e.message}", Toast.LENGTH_LONG).show()
                                        } finally {
                                            enviandoPendientes = false
                                        }
                                    }
                                },
                                enabled = hayFichasParaEnviar && hayInternet && !enviandoPendientes,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ColorVerde,
                                    contentColor   = Blanco,
                                    disabledContainerColor = ColorGris,
                                    disabledContentColor   = Blanco
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (enviandoPendientes) {
                                    CircularProgressIndicator(color = Blanco, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Enviando…", fontSize = 14.sp)
                                } else {
                                    Text("Enviar fichas guardadas localmente", fontSize = 14.sp)
                                }
                            }

                            Box {
                                IconButton(onClick = { mostrarTooltip = true }) {
                                    Text(
                                        text = "?",
                                        color = AzulMedio,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (mostrarTooltip) {
                                    Dialog(onDismissRequest = { mostrarTooltip = false }) {
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = Blanco),
                                            elevation = CardDefaults.cardElevation(4.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Text(
                                                    "¿Para qué sirve este botón?",
                                                    fontWeight = FontWeight.Bold,
                                                    color = AzulOscuro,
                                                    fontSize = 15.sp
                                                )
                                                Text(
                                                    "Algunas fichas no pudieron ser enviadas por problemas de conexión. " +
                                                            "Toca este botón para enviar esas fichas cuando tengas internet disponible.",
                                                    color = Color(0xFF4A5568),
                                                    fontSize = 13.sp
                                                )
                                                if (!hayInternet) {
                                                    Text(
                                                        "⚠ Sin conexión a internet. Conéctate para poder reenviar.",
                                                        color = ColorRojo,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                if (!hayFichasParaEnviar) {
                                                    Text(
                                                        "✅ No hay fichas pendientes de envío.",
                                                        color = ColorVerde,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                TextButton(
                                                    onClick = { mostrarTooltip = false },
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    Text("Entendido", color = AzulMedio)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        // ── FIN BOTÓN REENVÍO ────────────────────────────────────────────────

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    withContext(Dispatchers.IO) {
                                        db.usuarioDao().eliminarTodos()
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