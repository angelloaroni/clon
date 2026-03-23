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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            val infoData = remember {
                json?.let { Gson().fromJson(it, InfoPE::class.java) }
            }

            var fichaPendiente by remember { mutableStateOf<Ficha?>(null) }
            var cargandoFicha  by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                val infoDao = db.InfoFichaDao()

                if (infoData?.data != null) {
                    infoDao.borrarTodoMiCausa()
                    infoData.data.condicionPredio?.forEach {
                        infoDao.InstertarTiposPredio(it.id_tPredio, it.nombre_tPredio ?: "")
                    }
                    infoData.data.actividadPredio?.forEach {
                        infoDao.InsertarActividadPredio(it.id_acPredio, it.nombre_acPredio ?: "")
                    }
                    infoData.data.ubicacionConexionAgua?.forEach {
                        infoDao.InsertarUbicacionConexionAgua(it.id_Uconexion, it.nombre_Uconexion ?: "")
                    }
                    infoData.data.situacionConexionAgua?.forEach {
                        infoDao.InsertarSituacionConexion(it.id_Sconexion, it.nombre_Sconexion ?: "")
                    }
                    infoData.data.lugarConexion?.forEach {
                        infoDao.InsertarLugarConexion(it.id_Lconexion, it.nombre_Lconexion ?: "")
                    }
                    infoData.data.datosConexionImpedimentos.forEach {
                        infoDao.InsertarDatosConexion(it.id_Dconexion, it.nombre_Dconexion ?: "")
                    }
                    infoData.data.ubicacionConexionDesague?.forEach {
                        infoDao.InsertarUbicacionDesague(it.id_UCdesague, it.nombre_UCdesague ?: "")
                    }
                    infoData.data.usoDesague?.forEach {
                        infoDao.InsertarUsoDesague(it.id_Udesague, it.nombre_Udesague ?: "")
                    }
                }

                fichaPendiente = withContext(Dispatchers.IO) {
                    db.fichaDao().obtenerUltimaFichaIncompleta()
                }
                cargandoFicha = false
            }

            val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
            val rol           = intent.getStringExtra("rol") ?: "inspector"

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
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
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Gestión\nde Fichas",
                                color = Blanco,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                scope.launch {
                                    val idGenerado = withContext(Dispatchers.IO) {
                                        val suministroDao = db.suministroDao()
                                        if (suministroDao.obtenrPorId(1) == null) {
                                            suministroDao.insertarSiNoExiste(
                                                Suministro(
                                                    id_suministro       = 1,
                                                    id_ruta             = null,
                                                    codigo_usuario      = null,
                                                    nombre_completo     = null,
                                                    direccion           = null,
                                                    referencia_direccion = null,
                                                    latitud_predio      = null,
                                                    longitud_predio     = null
                                                )
                                            )
                                        }
                                        val nuevaFicha = Ficha(
                                            id_ficha         = 0,
                                            nombre_inspector = nombreUsuario,
                                            id_inspector     = 1,
                                            DNI_inspector    = "",
                                            firma_inspector  = "",
                                            id_eps           = 1,
                                            id_suministro    = 1,
                                            estaAcabado      = false
                                        )
                                        db.fichaDao().insertFicha(nuevaFicha).toInt()
                                    }
                                    val i = Intent(this@MenuFiche, PaginaFicha::class.java).apply {
                                        putExtra("id_ficha", idGenerado)
                                        putExtra("rol", rol)
                                        putExtra("nombre_usuario", nombreUsuario)
                                        putExtra("N_predio", 0)
                                        putExtra("infoChecklist", json)
                                    }
                                    startActivity(i)
                                }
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
                                val ficha = fichaPendiente ?: return@Button
                                val i = Intent(this@MenuFiche, PaginaFicha::class.java).apply {
                                    putExtra("id_ficha", ficha.id_ficha)
                                    putExtra("rol", rol)
                                    putExtra("nombre_usuario", nombreUsuario)
                                    putExtra("N_predio", 0)
                                    putExtra("infoChecklist", json)
                                }
                                startActivity(i)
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
                                CircularProgressIndicator(
                                    color = Blanco,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = if (fichaPendiente != null)
                                        "Continuar Ficha (ID: ${fichaPendiente!!.id_ficha})"
                                    else
                                        "Sin fichas pendientes",
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    db.usuarioDao().eliminarTodos()
                                    db.InfoFichaDao().borrarTodoMiCausa()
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
                    }
                }
            }
        }
    }
}