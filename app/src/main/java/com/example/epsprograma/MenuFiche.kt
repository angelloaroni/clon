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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.data.local.InfoFichaDao
import com.example.epsprograma.data.local.InfoPE
import com.example.epsprograma.data.local.Usuario
import com.example.epsprograma.data.model.AppDatabase
import com.google.gson.Gson
import kotlinx.coroutines.coroutineScope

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
            val infoData = remember {
                json?.let {
                    Gson().fromJson(it, InfoPE::class.java)
                }
            }
            val context = LocalContext.current
            var usuarioGlobal by remember { mutableStateOf<Usuario?>(null) }
            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)
                val InfoFichaDao = db.InfoFichaDao()
                Log.d("Oeeeeeeeee", infoData?.data?.datosConexionImpedimentos.toString())

                if (infoData?.data != null) {

                    infoData.data.condicionPredio?.forEach {
                        InfoFichaDao.InstertarTiposPredio(it.id_tPredio, it.nombre_tPredio ?: "")
                    }

                    infoData.data.actividadPredio?.forEach {
                        InfoFichaDao.InsertarActividadPredio(
                            it.id_acPredio,
                            it.nombre_acPredio ?: ""
                        )
                    }

                    infoData.data.ubicacionConexionAgua?.forEach {
                        InfoFichaDao.InsertarUbicacionConexionAgua(
                            it.id_Uconexion,
                            it.nombre_Uconexion ?: ""
                        )
                    }

                    infoData.data.situacionConexionAgua?.forEach {
                        InfoFichaDao.InsertarSituacionConexion(
                            it.id_Sconexion,
                            it.nombre_Sconexion ?: ""
                        )
                    }

                    infoData.data.lugarConexion?.forEach {
                        InfoFichaDao.InsertarLugarConexion(
                            it.id_Lconexion,
                            it.nombre_Lconexion ?: ""
                        )
                    }

                    infoData.data.datosConexionImpedimentos.forEach {
                        InfoFichaDao.InsertarDatosConexion(
                            it.id_Dconexion,
                            it.nombre_Dconexion ?: ""
                        )
                    }

                    infoData.data.ubicacionConexionDesague?.forEach {
                        InfoFichaDao.InsertarUbicacionDesague(
                            it.id_UCdesague,
                            it.nombre_UCdesague ?: ""
                        )
                    }

                    infoData.data.usoDesague?.forEach {
                        InfoFichaDao.InsertarUsoDesague(it.id_Udesague, it.nombre_Udesague ?: "")
                    }
                }

                Log.d("People", InfoFichaDao.getTodoMiCausa().toString())
                Log.d("OEEEEEEEEE",InfoFichaDao.SacarTiposPredio().toString())
                Log.d("OEEEEEEEEE",InfoFichaDao.SacarDatosConexion().toString())
                Log.d("OEEEEEEEEE",InfoFichaDao.getTodoMiCausa().toString())
            }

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
                                    val p = RetrofitClient.getDatabase(this@MenuFiche)
                                    p.usuarioDao().eliminarTodos()
                                    p.InfoFichaDao().borrarTodoMiCausa()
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