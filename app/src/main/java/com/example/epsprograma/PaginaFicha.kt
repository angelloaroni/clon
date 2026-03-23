package com.example.epsprograma

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.epsprograma.data.api.RetrofitClient
import com.example.epsprograma.data.local.Usuario
import com.example.epsprograma.data.local.UsuarioDao
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val ColorRojo  = Color(0xFFD32F2F)
private val ColorVerde = Color(0xFF2E7D32)

class PaginaFicha : ComponentActivity() {

    private lateinit var usuarioDao: UsuarioDao

    // Comprueba si hay internet en este momento
    private fun hayInternet(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val red = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(red) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Intenta enviar todas las fichas con estaAcabado = true al servidor.
    // Las que se envíen bien se borran de Room (CASCADE borra sus datos relacionados).
    // Las que fallen quedan guardadas y se reintentarán la próxima vez.
    private suspend fun enviarFichasPendientes() {
        if (!hayInternet()) {
            Log.d("PaginaFicha", "Sin internet — fichas pendientes quedan guardadas localmente")
            return
        }

        val dao = AppDatabase.getInstance(this).fichaDao()
        val pendientes = dao.obtenerFichasParaEnviar()

        if (pendientes.isEmpty()) {
            Log.d("PaginaFicha", "No hay fichas pendientes")
            return
        }

        Log.d("PaginaFicha", "Intentando enviar ${pendientes.size} ficha(s)")

        for (ficha in pendientes) {
            try {
                val respuesta = RetrofitClient.api.crearFicha(ficha)
                Log.d("PaginaFicha", "Ficha ${ficha.id_ficha} enviada: $respuesta")
                // Envío exitoso → borrar de Room (CASCADE limpia todo lo relacionado)
                dao.eliminarFicha(ficha.id_ficha)
            } catch (e: Exception) {
                // Falló esta ficha — sigue con la siguiente, se reintentará luego
                Log.e("PaginaFicha", "Error enviando ficha ${ficha.id_ficha}: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        usuarioDao = db.usuarioDao()

        val rol           = intent.getStringExtra("rol") ?: "inspector"
        val esVerificador = rol == "verificador"
        val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
        val idFicha       = intent.getIntExtra("id_ficha", 0)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val destino = if (esVerificador)
                    Intent(this@PaginaFicha, MenuVerificador::class.java)
                else
                    Intent(this@PaginaFicha, MenuFiche::class.java)
                destino.putExtra("rol", rol)
                destino.putExtra("nombre_usuario", nombreUsuario)
                destino.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(destino)
                finish()
            }
        })

        var usuarioGlobal: Usuario? = null
        lifecycleScope.launch {
            usuarioGlobal = usuarioDao.getUsuarios().firstOrNull()
            Log.d("PaginaFicha", "Usuario cargado: ${usuarioGlobal?.nombre_completo}")
        }

        setContent {
            val json     = intent.getStringExtra("infoChecklist")
            val context  = LocalContext.current
            val N_predio = intent.getIntExtra("N_predio", 0)
            val scope    = rememberCoroutineScope()

            var mostrarDialogoValidacion by remember { mutableStateOf(false) }
            var seccionesFaltantes       by remember { mutableStateOf<List<String>>(emptyList()) }
            var enviando                 by remember { mutableStateOf(false) }

            if (mostrarDialogoValidacion) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoValidacion = false },
                    title = {
                        Text(
                            text = "Formulario incompleto",
                            fontWeight = FontWeight.Bold,
                            color = AzulOscuro
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Debes completar todos los campos antes de enviar. Revisa las siguientes secciones:",
                                fontSize = 13.sp,
                                color = GrisTexto
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            seccionesFaltantes.forEach { seccion ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("•", color = ColorRojo, fontWeight = FontWeight.Bold)
                                    Text(seccion, fontSize = 13.sp, color = ColorRojo)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { mostrarDialogoValidacion = false }) {
                            Text("Entendido", color = AzulMedio, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Blanco
                )
            }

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
                                    text = "Predio N° $N_predio",
                                    color = Color(0xFF90CAF9),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Ficha de\nInspección",
                                    color = Blanco,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 32.sp
                                )
                            }

                            if (esVerificador) {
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
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (esVerificador)
                            "Revisa cada sección de la ficha"
                        else
                            "Selecciona una sección para comenzar",
                        fontSize = 13.sp,
                        color = GrisTexto,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        BotonSeccion(
                            numero = "01",
                            titulo = "Condición del predio",
                            subtitulo = "Tipo, habitabilidad y medidor",
                        ) {
                            val i = Intent(context, Ventana1::class.java).apply {
                                putExtra("N_predio", N_predio)
                                putExtra("rol", rol)
                                putExtra("infoChecklist", json)
                                putExtra("id_ficha", idFicha)
                            }
                            context.startActivity(i)
                        }

                        BotonSeccion(
                            numero = "02",
                            titulo = "Inspección conexión de agua",
                            subtitulo = "Ubicación, situación y estado",
                        ) {
                            val i = Intent(context, Ventana2::class.java).apply {
                                putExtra("N_predio", N_predio)
                                putExtra("rol", rol)
                                putExtra("id_ficha", idFicha)
                            }
                            context.startActivity(i)
                        }

                        BotonSeccion(
                            numero = "03",
                            titulo = "Inspección conexión desagüe",
                            subtitulo = "Ubicación y material",
                        ) {
                            val i = Intent(context, Ventana3::class.java).apply {
                                putExtra("N_predio", N_predio)
                                putExtra("rol", rol)
                                putExtra("id_ficha", idFicha)
                            }
                            context.startActivity(i)
                        }

                        if (esVerificador) {
                            BotonSeccion(
                                numero = "04",
                                titulo = "Verificación",
                                subtitulo = "Revisión y envío del formulario",
                                colorAcento = ColorVerde
                            ) {
                                val i = Intent(context, Ventana4::class.java).apply {
                                    putExtra("N_predio", N_predio)
                                    putExtra("rol", rol)
                                    putExtra("nombre_usuario", nombreUsuario)
                                    putExtra("id_ficha", idFicha)
                                }
                                context.startActivity(i)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (!esVerificador) {
                            Button(
                                onClick = {
                                    if (enviando) return@Button
                                    enviando = true
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            // 1. Marcar esta ficha como terminada
                                            AppDatabase.getInstance(context)
                                                .fichaDao()
                                                .marcarComoAcabado(idFicha)
                                            // 2. Intentar enviar todas las fichas pendientes
                                            //    (esta + cualquier otra que haya quedado antes)
                                            enviarFichasPendientes()
                                        }
                                        enviando = false
                                        // 3. Navegar a la pantalla de confirmación
                                        val i = Intent(context, FormularioEnviado::class.java)
                                        i.putExtra("N_predio", N_predio)
                                        i.putExtra("id_ficha", idFicha)
                                        context.startActivity(i)
                                    }
                                },
                                enabled = !enviando,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AzulMedio,
                                    contentColor = Blanco
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (enviando) {
                                    CircularProgressIndicator(
                                        color = Blanco,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text("Enviar formulario")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    usuarioDao.eliminarTodos()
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

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    fun BotonSeccion(
        numero: String,
        titulo: String,
        subtitulo: String,
        colorAcento: Color = AzulMedio,
        completado: Boolean? = null,
        onClick: () -> Unit
    ) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AzulClaro),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numero,
                        color = colorAcento,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titulo,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AzulOscuro
                    )
                    Text(
                        text = subtitulo,
                        fontSize = 12.sp,
                        color = GrisTexto
                    )
                }
                if (completado != null) {
                    Text(
                        text = if (completado) "✅" else "⬜",
                        fontSize = 16.sp
                    )
                }
                Text(text = "›", fontSize = 22.sp, color = colorAcento, fontWeight = FontWeight.Light)
            }
        }
    }
}