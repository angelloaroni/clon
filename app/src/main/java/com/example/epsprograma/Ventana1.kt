package com.example.epsprograma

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.data.local.InfoPredioData
import kotlin.collections.emptyMap
import androidx.compose.runtime.setValue
import com.example.epsprograma.Componentes.Checklist
import com.example.epsprograma.Componentes.CrearGeoreferencia
import com.example.epsprograma.Componentes.EscribirParametro
import com.example.epsprograma.Componentes.UtilizarCamara
import com.example.epsprograma.Componentes.ValorTrueOFalse
import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.MedidorPredio
import com.example.epsprograma.data.local.evidencia
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.launch

private val AzulOscuro1 = Color(0xFF0D3B66)
private val AzulMedio1  = Color(0xFF1A6BAA)
private val AzulClaro1  = Color(0xFFE8F4FD)
private val AzulAccent1 = Color(0xFF2196F3)
private val GrisTexto1  = Color(0xFF4A5568)
private val GrisFondo1  = Color(0xFFF7FAFC)
private val Blanco1     = Color(0xFFFFFFFF)
private val Divisor1    = Color(0xFFE2E8F0)

class Ventana1 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { finish() }
        })

        val context = this

        setContent {
            val scope    = rememberCoroutineScope()
            val idFicha  = intent.getIntExtra("id_ficha", 0)
            val N_predio = intent.getIntExtra("N_predio", 0)

            var actividadPredioId by remember { mutableStateOf<Int?>(null) }
            var tipoPredioId      by remember { mutableStateOf<Int?>(null) }
            var json2             by remember { mutableStateOf<InfoPredioData?>(null) }
            var predioHabitado    by remember { mutableStateOf<Boolean?>(null) }

            var numeroMedidor  by remember { mutableStateOf("") }
            var lecturaMedidor by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)
                json2  = db.InfoFichaDao().getTodoMiCausa()

                db.condicionPredioDao().obtenerPorFicha(idFicha)?.let {
                    tipoPredioId      = it.id_tPredio
                    predioHabitado    = it.predio_habitado
                    actividadPredioId = it.id_acPredio
                }

                db.medidorPredioDao().obtenerPorFicha(idFicha)?.let {
                    numeroMedidor  = it.numero_medidor ?: ""
                    lecturaMedidor = it.lectura_medidor?.toString() ?: ""
                }
            }

            fun guardarMedidor(numero: String, lectura: String) {
                scope.launch {
                    val db = AppDatabase.getInstance(context)

                    if (db.condicionPredioDao().obtenerPorFicha(idFicha) == null) {
                        db.condicionPredioDao().upsert(
                            CondicionPredio(
                                id_ficha        = idFicha,
                                id_tPredio      = tipoPredioId,
                                predio_habitado = predioHabitado ?: false,
                                id_acPredio     = actividadPredioId,
                                id_geoPredio    = null,
                                id_eps          = 1
                            )
                        )
                    }

                    db.fichaDao().borrarMedidoresDeFicha(idFicha)
                    db.medidorPredioDao().upsert(
                        MedidorPredio(
                            id_ficha        = idFicha,
                            numero_medidor  = numero.ifBlank { null },
                            tipo_medidor    = "",
                            lectura_medidor = lectura.toDoubleOrNull(),
                            id_eps          = 1
                        )
                    )
                    Log.d("Medidor", "Guardado: numero=$numero lectura=$lectura → Double=${lectura.toDoubleOrNull()}")
                }
            }

            val tiposPredio2 = remember(json2) {
                json2?.condicionPredio?.associate { it.id_tPredio to (it.nombre_tPredio ?: "") } ?: emptyMap()
            }
            val actividadPredio2 = remember(json2) {
                json2?.actividadPredio?.associate { it.id_acPredio to (it.nombre_acPredio ?: "") } ?: emptyMap()
            }

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo1)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro1, AzulMedio1)))
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Column {
                            Text("Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("Condición\ndel Predio", color = Blanco1, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                        }
                        Button(
                            onClick = { finish() },
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF), contentColor = Blanco1),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) { Text("← Volver", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

                        TarjetaSeccion1(numero = "01", titulo = "Tipo de predio") {
                            Checklist(
                                titulo = "Seleccionar tipo",
                                items = tiposPredio2,
                                seleccionadoExterno = tipoPredioId,
                                onSeleccionado = { id ->
                                    tipoPredioId = id
                                    if (id == 1) predioHabitado = false
                                    scope.launch {
                                        AppDatabase.getInstance(context).condicionPredioDao()
                                            .upsert(
                                                CondicionPredio(
                                                    id_ficha = idFicha,
                                                    id_tPredio = id,
                                                    predio_habitado = predioHabitado ?: true,
                                                    id_acPredio = if (id != 1) actividadPredioId else null,
                                                    id_geoPredio = null,
                                                    id_eps = 1
                                                )
                                            )
                                    }
                                }
                            )
                            if (tipoPredioId == 1) {
                                Spacer(Modifier.height(12.dp))
                                EvidenciaLabel1()
                                val db = AppDatabase.getInstance(context)

                                UtilizarCamara(

                                    texto = "Evidencia_predio$N_predio",
                                    idFicha = idFicha,
                                    tipoEvidencia = "foto_predio",
                                    onFotoTomada = { ruta ->
                                        scope.launch {
                                            val evidencia = evidencia(
                                                tipo_evidencia = "foto_predio",
                                                ruta_evidencia = ruta,
                                                url_archivo = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo = null,
                                                id_ficha = idFicha
                                            )
                                            db.fichaDao().insertEvidencias(evidencia)
                                            Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                            val lista = db.fichaDao().getAllEvidencias()
                                            Log.d("EVIDENCIA_TEST", lista.toString())
                                            Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                        }
                                    }
                                )
                            }
                        }

                        if (tipoPredioId == null || tipoPredioId != 1) {

                            TarjetaSeccion1(numero = "02", titulo = "Predio habitado") {
                                ValorTrueOFalse(
                                    valorExterno = predioHabitado,
                                    onSeleccionado = { valor ->
                                        predioHabitado = valor
                                        scope.launch {
                                            AppDatabase.getInstance(context).condicionPredioDao()
                                                .upsert(
                                                    CondicionPredio(
                                                        idFicha,
                                                        tipoPredioId,
                                                        valor,
                                                        actividadPredioId,
                                                        null,
                                                        1
                                                    )
                                                )
                                        }
                                    }
                                )
                            }

                            TarjetaSeccion1(numero = "03", titulo = "Actividad en cualquier piso") {
                                Checklist(
                                    titulo = "Tipo Predio",
                                    items = actividadPredio2,
                                    seleccionadoExterno = actividadPredioId,
                                    onSeleccionado = { id ->
                                        actividadPredioId = id
                                        scope.launch {
                                            AppDatabase.getInstance(context).condicionPredioDao()
                                                .upsert(
                                                    CondicionPredio(
                                                        idFicha,
                                                        tipoPredioId,
                                                        predioHabitado ?: true,
                                                        id,
                                                        null,
                                                        1
                                                    )
                                                )
                                        }
                                    }
                                )
                                Spacer(Modifier.height(8.dp))
                                EvidenciaLabel1()
                                val db = AppDatabase.getInstance(context)
                                UtilizarCamara(
                                    texto = "Evidencia_predio$N_predio",
                                    idFicha = idFicha,
                                    tipoEvidencia = "foto_predio",
                                    onFotoTomada = { ruta ->
                                        scope.launch {
                                            val evidencia = evidencia(
                                                tipo_evidencia = "foto_predio",
                                                ruta_evidencia = ruta,
                                                url_archivo = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo = null,
                                                id_ficha = idFicha
                                            )
                                            db.fichaDao().insertEvidencias(evidencia)
                                            Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                            val lista = db.fichaDao().getAllEvidencias()
                                            Log.d("EVIDENCIA_TEST", lista.toString())
                                            Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                        }
                                    }
                                )
                            }

                            TarjetaSeccion1(numero = "04", titulo = "Datos de medidor de energía") {
                                CampoMedidor(label = "Número") {
                                    EscribirParametro(
                                        valorExterno = numeroMedidor,
                                        onGuardado = { nuevoValor ->
                                            numeroMedidor = nuevoValor
                                            guardarMedidor(nuevoValor, lecturaMedidor)
                                        }
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                CampoMedidor(label = "Lectura actual") {
                                    EscribirParametro(
                                        valorExterno = lecturaMedidor,
                                        onGuardado = { nuevoValor ->
                                            lecturaMedidor = nuevoValor
                                            guardarMedidor(numeroMedidor, nuevoValor)
                                        }
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                EvidenciaLabel1()
                                val db = AppDatabase.getInstance(context)
                                UtilizarCamara(
                                    texto = "Evidencia_medidor$N_predio",
                                    idFicha = idFicha,
                                    tipoEvidencia = "foto_medidor",
                                    onFotoTomada = { ruta ->
                                        scope.launch {
                                            val evidencia = evidencia(
                                                tipo_evidencia = "foto_medidor",
                                                ruta_evidencia = ruta,
                                                url_archivo = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo = null,
                                                id_ficha = idFicha
                                            )
                                            db.fichaDao().insertEvidencias(evidencia)
                                            Log.d("EVIDENCIA_TEST", "Ruta guardada: $ruta")
                                            val lista = db.fichaDao().getAllEvidencias()
                                            Log.d("EVIDENCIA_TEST", lista.toString())
                                            Log.d("ROOM_TEST", "Evidencia guardada: $ruta")
                                        }
                                    }
                                )
                            }
                            TarjetaSeccion1(numero = "05", titulo ="Foto general de la sección") {


                                val db = AppDatabase.getInstance(context)
                                UtilizarCamara(
                                    texto = "Evidencia_medidor$N_predio",
                                    idFicha = idFicha,
                                    tipoEvidencia = "evidenciaGeneralCondicion",
                                    onFotoTomada = { ruta ->
                                        scope.launch {
                                            val evidencia = evidencia(
                                                tipo_evidencia = "evidenciaGeneralCondicion",
                                                ruta_evidencia = ruta,
                                                url_archivo = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo = null,
                                                id_ficha = idFicha
                                            )
                                            db.fichaDao().insertEvidencias(evidencia)
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }

        }
    }
}

@Composable
fun TarjetaSeccion1(
    numero: String,
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco1),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(AzulClaro1), contentAlignment = Alignment.Center) {
                    Text(numero, color = AzulMedio1, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }
                Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AzulOscuro1)
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Divisor1, thickness = 1.dp)
            Spacer(Modifier.height(12.dp))
            contenido()
        }
    }
}

@Composable
fun EvidenciaLabel1() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        Box(modifier = Modifier.width(3.dp).height(16.dp).clip(RoundedCornerShape(2.dp)).background(AzulAccent1))
        Text("Evidencia fotográfica", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GrisTexto1)
    }
}

@Composable
fun CampoMedidor(label: String, campo: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GrisTexto1)
        campo()
    }
}