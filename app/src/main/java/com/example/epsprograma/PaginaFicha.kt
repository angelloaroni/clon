package com.example.epsprograma

import android.content.Intent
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
import com.example.epsprograma.data.local.FichaDao
import com.example.epsprograma.data.local.Usuario
import com.example.epsprograma.data.local.UsuarioDao
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.launch

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val Divisor    = Color(0xFFE2E8F0)
private val ColorRojo  = Color(0xFFD32F2F)
private val ColorVerde = Color(0xFF2E7D32)
private val RojoSuave  = Color(0xFFFFEBEE)

class PaginaFicha : ComponentActivity() {

    private lateinit var usuarioDao: UsuarioDao
    private lateinit var fichaDao: FichaDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db       = AppDatabase.getInstance(this)
        usuarioDao   = db.usuarioDao()
        fichaDao     = db.fichaDao()

        val rol           = intent.getStringExtra("rol") ?: "inspector"
        val esVerificador = rol == "verificador"
        val nombreUsuario = intent.getStringExtra("nombre_usuario") ?: ""
        val N_predio      = intent.getIntExtra("N_predio", 0)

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

        setContent {
            val context = LocalContext.current

            var usuarioGlobal         by remember { mutableStateOf<Usuario?>(null) }
            var mostrarDialogo         by remember { mutableStateOf(false) }
            var seccionesFaltantes     by remember { mutableStateOf<List<String>>(emptyList()) }

            // Completitud leída de Room — se actualiza cada vez que vuelves a esta pantalla
            var v1ok by remember { mutableStateOf(false) }
            var v2ok by remember { mutableStateOf(false) }
            var v3ok by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                usuarioGlobal = usuarioDao.getUsuarios().firstOrNull()
                Log.d("PaginaFicha", "Usuario: ${usuarioGlobal?.nombre_completo}")

                if (!esVerificador) {
                    val ficha = fichaDao.getFichaPorSuministro(N_predio)
                    val id    = ficha?.id_ficha ?: 0

                    if (id > 0) {
                        // Ventana 1
                        val c = fichaDao.getCondicionPredio(id)
                        val m = fichaDao.getMedidorPredio(id)
                        val fotoAct = fichaDao.countEvidenciaPorTipo(id, "predio_actividad") > 0
                        val fotoMed = fichaDao.countEvidenciaPorTipo(id, "predio_medidor")   > 0
                        v1ok = c?.id_tPredio != null && c.id_acPredio != null &&
                                m?.numero_medidor.isNullOrBlank().not() &&
                                m?.lectura_medidor != null && fotoAct && fotoMed

                        // Ventana 2
                        val a = fichaDao.getConexionAgua(id)
                        v2ok = a?.id_Uconexion != null && a.id_Sconexion != null &&
                                a.id_estado_caja != null && a.id_Lconexion != null &&
                                a.id_Dconexion != null && a.material_pista != null &&
                                a.material_vereda != null &&
                                fichaDao.countEvidenciaPorTipo(id, "agua_situacion")    > 0 &&
                                fichaDao.countEvidenciaPorTipo(id, "agua_pista")        > 0 &&
                                fichaDao.countEvidenciaPorTipo(id, "agua_medidor")      > 0 &&
                                fichaDao.countEvidenciaPorTipo(id, "agua_impedimentos") > 0

                        // Ventana 3
                        val d = fichaDao.getInspeccionDesague(id)
                        v3ok = d?.id_Cdesague != null && d.id_UCdesague != null && d.id_Udesague != null
                    }
                }
            }

            // Diálogo de validación
            if (mostrarDialogo) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogo = false },
                    title = { Text("Formulario incompleto", fontWeight = FontWeight.Bold, color = AzulOscuro) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Debes completar todos los campos antes de enviar. Revisa las siguientes secciones:",
                                fontSize = 13.sp, color = GrisTexto)
                            Spacer(Modifier.height(4.dp))
                            seccionesFaltantes.forEach { s ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                    Text("•", color = ColorRojo, fontWeight = FontWeight.Bold)
                                    Text(s, fontSize = 13.sp, color = ColorRojo)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { mostrarDialogo = false }) {
                            Text("Entendido", color = AzulMedio, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Blanco
                )
            }

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                    // Banner
                    Box(modifier = Modifier.fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio)))
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text("Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("Ficha de\nInspección", color = Blanco, fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                            }
                            if (esVerificador) {
                                Surface(shape = RoundedCornerShape(20.dp), color = Color(0x33FFFFFF)) {
                                    Text("VERIFICADOR", color = Blanco, fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                        Text("SECCIONES", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = GrisTexto, letterSpacing = 2.sp)
                        Spacer(Modifier.height(2.dp))
                        val nombreMostrado = usuarioGlobal?.nombre_completo?.takeIf { it.isNotBlank() } ?: nombreUsuario
                        if (nombreMostrado.isNotBlank()) {
                            Text(nombreMostrado, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GrisTexto)
                            Spacer(Modifier.height(2.dp))
                        }
                        Text(
                            if (esVerificador) "Revisa la información completada por el inspector"
                            else "Selecciona una sección para comenzar",
                            fontSize = 13.sp, color = GrisTexto
                        )
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

                        BotonSeccion("01", "Condición del predio", "Tipo, habitabilidad y medidor",
                            completado = if (!esVerificador) v1ok else null) {
                            context.startActivity(Intent(context, Ventana1::class.java).apply {
                                putExtra("N_predio", N_predio); putExtra("rol", rol)
                            })
                        }

                        BotonSeccion("02", "Inspección conexión de agua", "Ubicación, situación y estado",
                            completado = if (!esVerificador) v2ok else null) {
                            context.startActivity(Intent(context, Ventana2::class.java).apply {
                                putExtra("N_predio", N_predio); putExtra("rol", rol)
                            })
                        }

                        BotonSeccion("03", "Inspección conexión desagüe", "Ubicación y material",
                            completado = if (!esVerificador) v3ok else null) {
                            context.startActivity(Intent(context, Ventana3::class.java).apply {
                                putExtra("N_predio", N_predio); putExtra("rol", rol)
                            })
                        }

                        if (esVerificador) {
                            BotonSeccion("04", "Verificación", "Revisión y envío del formulario",
                                colorAcento = ColorVerde) {
                                context.startActivity(Intent(context, Ventana4::class.java).apply {
                                    putExtra("N_predio", N_predio); putExtra("rol", rol)
                                    putExtra("nombre_usuario", nombreUsuario)
                                })
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Botón enviar — solo inspector
                        if (!esVerificador) {
                            Button(
                                onClick = {
                                    lifecycleScope.launch {
                                        val faltantes = mutableListOf<String>()
                                        if (!v1ok) faltantes.add("Sección 01 – Condición del predio")
                                        if (!v2ok) faltantes.add("Sección 02 – Inspección conexión de agua")
                                        if (!v3ok) faltantes.add("Sección 03 – Inspección conexión desagüe")
                                        if (faltantes.isEmpty()) {
                                            context.startActivity(Intent(context, FormularioEnviado::class.java)
                                                .apply { putExtra("N_predio", N_predio) })
                                        } else {
                                            seccionesFaltantes = faltantes
                                            mostrarDialogo = true
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulMedio, contentColor = Blanco),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Enviar formulario") }
                        }

                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    usuarioDao.eliminarTodos()
                                    context.startActivity(Intent(context, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    })
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorRojo, contentColor = Blanco),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Cerrar sesión") }

                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
        }
    }

    @Composable
    fun BotonSeccion(
        numero: String, titulo: String, subtitulo: String,
        colorAcento: Color = AzulMedio, completado: Boolean? = null, onClick: () -> Unit
    ) {
        Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(AzulClaro),
                    contentAlignment = Alignment.Center) {
                    Text(numero, color = colorAcento, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AzulOscuro)
                    Text(subtitulo, fontSize = 12.sp, color = GrisTexto)
                }
                if (completado != null) Text(if (completado) "✅" else "⬜", fontSize = 16.sp)
                Text("›", fontSize = 22.sp, color = colorAcento, fontWeight = FontWeight.Light)
            }
        }
    }
}