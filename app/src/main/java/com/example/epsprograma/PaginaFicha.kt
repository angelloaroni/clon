package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import kotlinx.coroutines.launch

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)
private val GrisFondo  = Color(0xFFF7FAFC)
private val Blanco     = Color(0xFFFFFFFF)
private val Divisor    = Color(0xFFE2E8F0)
private val colorRojo = Color(0xFFFF0000)
class PaginaFicha : ComponentActivity() {

    private lateinit var usuarioDao: UsuarioDao
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        usuarioDao = db.usuarioDao()

        var usuarioGlobal: Usuario? = null

        lifecycleScope.launch {
            usuarioGlobal = usuarioDao.getUsuarios().firstOrNull()
            Log.d("unaPolla", "${usuarioGlobal?.nombre_completo}")
        }


        setContent {
            val context = LocalContext.current
            val N_predio = intent.getIntExtra("N_predio", 0)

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

                    // sería bueno añadir por arriba a la derecha un boton de cerrar sesion
                    //o abajo a la derecha
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(AzulOscuro, AzulMedio))
                            )
                            .padding(horizontal = 24.dp, vertical = 28.dp)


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
                    }

                    // Subtítulo de sección
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                        Text(
                            text = "SECCIONES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrisTexto,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${usuarioGlobal?.nombre_completo}",
                            fontSize = 13.sp,
                            color = GrisTexto
                        )
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BotonSeccion(
                            numero = "01",
                            titulo = "Condición del predio",
                            subtitulo = "Tipo, habitabilidad y medidor"
                        ) {
                            val i = Intent(context, Ventana1::class.java)
                            i.putExtra("N_predio", N_predio)
                            context.startActivity(i)
                        }

                        BotonSeccion(
                            numero = "02",
                            titulo = "Inspección conexión de agua",
                            subtitulo = "Ubicación, situación y estado"
                        ) {
                            val i = Intent(context, Ventana2::class.java)
                            i.putExtra("N_predio", N_predio)
                            context.startActivity(i)
                        }

                        BotonSeccion(
                            numero = "03",
                            titulo = "Inspección conexión desagüe",
                            subtitulo = "Ubicación y material"
                        ) {
                            val i = Intent(context, Ventana3::class.java)
                            i.putExtra("N_predio", N_predio)
                            context.startActivity(i)
                        }

                        //falta añadir que esto solo sea visible
                        //para un verificador
                        BotonSeccion(
                            numero = "04",
                            titulo = "Verificación",
                            subtitulo = "Revisión y envío del formulario"
                        ) {
                            val i = Intent(context, Ventana4::class.java)
                            i.putExtra("N_predio", N_predio)
                            context.startActivity(i)
                        }


                        Column(
                            verticalArrangement = Arrangement.spacedBy(50.dp),
                        ) {
                            Button(
                                onClick = {
                                    val i = Intent(context, FormularioEnviado::class.java)
                                    i.putExtra("N_predio", N_predio)
                                    context.startActivity(i)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AzulMedio,  // ← azul en vez de rojo
                                    contentColor = Blanco
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Enviar formulario")
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }



                        Column(
                            verticalArrangement = Arrangement.spacedBy(50.dp),
                        ) {
                            Button(
                                onClick = {
                                    val i = Intent(context, MainActivity::class.java)
                                    i.putExtra("N_predio", N_predio)
                                    context.startActivity(i)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorRojo,
                                    contentColor = Blanco
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cerrar sesión")

                            }
                            Spacer(modifier = Modifier.height(24.dp))
                         }

                    }
                }
            }
        }
    }

    @Composable
    fun BotonSeccion(
        numero: String,
        titulo: String,
        subtitulo: String,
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
                // Número
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AzulClaro),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numero,
                        color = AzulMedio,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Texto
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

                // Flecha
                Text(
                    text = "›",
                    fontSize = 22.sp,
                    color = AzulMedio,
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}