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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.epsprograma.Componentes.Checklist
import com.example.epsprograma.Componentes.EscribirParametro
import com.example.epsprograma.Componentes.UtilizarCamara
import com.example.epsprograma.Componentes.ValorTrueOFalse
import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.ConexionAguaPredio
import com.example.epsprograma.data.local.InfoPredioData
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.local.MedidorPredio
import com.example.epsprograma.data.local.Otro
import com.example.epsprograma.data.local.evidencia
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
            var numeroMedidor     by remember { mutableStateOf("") }
            var lecturaMedidor    by remember { mutableStateOf("") }
            var idNoPredio        by remember { mutableStateOf<Int?>(null) }

            LaunchedEffect(Unit) {
                val db = AppDatabase.getInstance(context)
                json2      = db.InfoFichaDao().getTodoMiCausa()
                idNoPredio = json2?.condicionPredio?.mapNotNull { it.id_tPredio }?.minOrNull()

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

            fun guardarCondicion(tPredio: Int?, habitado: Boolean?, acPredio: Int?) {
                scope.launch {
                    AppDatabase.getInstance(context).condicionPredioDao().upsert(
                        CondicionPredio(
                            id_ficha        = idFicha,
                            id_tPredio      = tPredio,
                            predio_habitado = habitado ?: false,
                            id_acPredio     = acPredio,
                            id_geoPredio    = null,
                            id_eps          = 1
                        )
                    )
                }
            }

            fun guardarOtro(tipo: String, texto: String) {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        AppDatabase.getInstance(context).otroDao().insertarOtro(
                            Otro(id_ficha = idFicha, tipo_otro = tipo, texto_otro = texto)
                        )
                    }
                    Log.d("Otro", "Guardado: tipo=$tipo texto=$texto ficha=$idFicha")
                }
            }

            fun guardarMedidor(numero: String, lectura: String) {
                scope.launch {
                    val db = AppDatabase.getInstance(context)
                    if (db.condicionPredioDao().obtenerPorFicha(idFicha) == null) {
                        db.condicionPredioDao().upsert(
                            CondicionPredio(idFicha, tipoPredioId, predioHabitado ?: false, actividadPredioId, null, 1)
                        )
                    }
                    db.fichaDao().borrarMedidoresDeFicha(idFicha)
                    db.medidorPredioDao().upsertPorTipo(
                        MedidorPredio(
                            id_ficha        = idFicha,
                            tipo_medidor    = "predio",
                            numero_medidor  = numero.ifBlank { null },
                            lectura_medidor = lectura.toDoubleOrNull(),
                            id_eps          = 1
                        )
                    )
                    Log.d("Medidor", "Predio guardado: numero=$numero lectura=$lectura")
                }
            }

            fun limpiarSeccionesOcultadas() {
                scope.launch {
                    val db = AppDatabase.getInstance(context)
                    withContext(Dispatchers.IO) {
                        db.fichaDao().insertConexionAgua(
                            ConexionAguaPredio(
                                id_ficha = idFicha, id_Uconexion = null, id_geoConexion = null,
                                id_Sconexion = null, id_estado_caja = null, id_Lconexion = null,
                                id_Dconexion = null, id_UCdesague_agua = null, material_pista = null,
                                material_vereda = null, calificacion_estado_caja = null,
                                calificacion_marco_tapa = null, id_eps = 1
                            )
                        )
                        db.fichaDao().insertDesague(
                            InspeccionDesague(
                                id_ficha = idFicha, id_Cdesague = null, marco_tapa_desague = null,
                                id_UCdesague = null, id_geoDesague = null, id_Udesague = null,
                                id_eps = 1, calificacion_estado_caja = null, calificacion_marco_tapa = null
                            )
                        )
                    }
                }
            }

            // ── NUEVA función: resetea TODOS los datos de la ficha al elegir "no predio" ──
            fun resetearTodoPorNoPredio(idNuevoTipo: Int) {
                scope.launch {
                    val db = AppDatabase.getInstance(context)
                    withContext(Dispatchers.IO) {
                        db.fichaDao().resetearFichaCompleta(idFicha)
                    }
                    // Reiniciar estados locales
                    actividadPredioId = null
                    predioHabitado    = null
                    numeroMedidor     = ""
                    lecturaMedidor    = ""
                    // Guardar solo la condición con el tipo seleccionado (sin nada más)
                    db.condicionPredioDao().upsert(
                        CondicionPredio(
                            id_ficha        = idFicha,
                            id_tPredio      = idNuevoTipo,
                            predio_habitado = false,
                            id_acPredio     = null,
                            id_geoPredio    = null,
                            id_eps          = 1
                        )
                    )
                    Log.d("Ventana1", "Reset completo por selección no-predio. id_ficha=$idFicha")
                }
            }

            val tipoPredio2 = remember(json2) {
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
                            Text("Predio N° $N_predio", color = Color(0xFF90CAF9), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("Condición\ndel Predio", color = Blanco1, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { finish() },
                            modifier = Modifier.align(Alignment.TopEnd),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF))
                        ) { Text("← Volver") }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

                        TarjetaSeccion1(numero = "01", titulo = "Tipo de predio") {
                            Checklist(
                                titulo = "Tipo Predio",
                                items  = tipoPredio2,
                                seleccionadoExterno = tipoPredioId,
                                onSeleccionado = { id ->
                                    val anterior = tipoPredioId
                                    tipoPredioId = id
                                    if (id == idNoPredio) {
                                        // Opción 1 = "no se ubica predio": resetear TODO
                                        resetearTodoPorNoPredio(id)
                                    } else {
                                        if (anterior == idNoPredio) {
                                            limpiarSeccionesOcultadas()
                                        }
                                        guardarCondicion(id, predioHabitado, actividadPredioId)
                                    }
                                },
                                onOtroGuardado = { texto -> guardarOtro("tipo_predio", texto) }
                            )
                            Spacer(Modifier.height(8.dp))
                            EvidenciaLabel1()
                            val db = AppDatabase.getInstance(context)
                            UtilizarCamara(
                                texto         = "Evidencia_predio$N_predio",
                                idFicha       = idFicha,
                                tipoEvidencia = "foto_predio",
                                onFotoTomada  = { ruta ->
                                    scope.launch {
                                        db.fichaDao().upsertEvidencia(
                                            evidencia(
                                                tipo_evidencia  = "foto_predio",
                                                ruta_evidencia  = ruta,
                                                url_archivo     = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo   = null,
                                                id_ficha        = idFicha
                                            )
                                        )
                                    }
                                }
                            )
                        }

                        if (tipoPredioId == null || tipoPredioId != idNoPredio) {

                            TarjetaSeccion1(numero = "02", titulo = "Predio habitado") {
                                ValorTrueOFalse(
                                    valorExterno   = predioHabitado,
                                    onSeleccionado = { valor ->
                                        predioHabitado = valor
                                        guardarCondicion(tipoPredioId, valor, actividadPredioId)
                                    }
                                )
                            }

                            TarjetaSeccion1(numero = "03", titulo = "Actividad en cualquier piso") {
                                Checklist(
                                    titulo = "Tipo Predio",
                                    items  = actividadPredio2,
                                    seleccionadoExterno = actividadPredioId,
                                    onSeleccionado = { id ->
                                        actividadPredioId = id
                                        guardarCondicion(tipoPredioId, predioHabitado, id)
                                    },
                                    onOtroGuardado = { texto -> guardarOtro("actividad_predio", texto) }
                                )
                                Spacer(Modifier.height(8.dp))
                                EvidenciaLabel1()
                                val db = AppDatabase.getInstance(context)
                                UtilizarCamara(
                                    texto         = "Evidencia_acPredio$N_predio",
                                    idFicha       = idFicha,
                                    tipoEvidencia = "evidencia_acPredio",
                                    onFotoTomada  = { ruta ->
                                        scope.launch {
                                            db.fichaDao().upsertEvidencia(
                                                evidencia(
                                                    tipo_evidencia  = "foto_predio",
                                                    ruta_evidencia  = ruta,
                                                    url_archivo     = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo   = null,
                                                    id_ficha        = idFicha
                                                )
                                            )
                                        }
                                    }
                                )
                            }

                            TarjetaSeccion1(numero = "04", titulo = "Datos de medidor de energía") {
                                CampoMedidor(label = "Número") {
                                    // soloNumeros = true → teclado numérico, sin letras
                                    EscribirParametro(
                                        valorExterno = numeroMedidor,
                                        soloNumeros  = true,
                                        onGuardado   = { nuevoValor -> numeroMedidor = nuevoValor; guardarMedidor(nuevoValor, lecturaMedidor) }
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                CampoMedidor(label = "Lectura actual") {
                                    // soloNumeros = true → solo decimales
                                    EscribirParametro(
                                        valorExterno = lecturaMedidor,
                                        soloNumeros  = true,
                                        onGuardado   = { nuevoValor -> lecturaMedidor = nuevoValor; guardarMedidor(numeroMedidor, nuevoValor) }
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                EvidenciaLabel1()
                                val db = AppDatabase.getInstance(context)
                                UtilizarCamara(
                                    texto         = "Evidencia_medidor$N_predio",
                                    idFicha       = idFicha,
                                    tipoEvidencia = "foto_medidor",
                                    onFotoTomada  = { ruta ->
                                        scope.launch {
                                            db.fichaDao().upsertEvidencia(
                                                evidencia(
                                                    tipo_evidencia  = "foto_medidor",
                                                    ruta_evidencia  = ruta,
                                                    url_archivo     = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo   = null,
                                                    id_ficha        = idFicha
                                                )
                                            )
                                        }
                                    }
                                )
                            }

                            TarjetaSeccion1(numero = "05", titulo = "Foto general de la sección") {
                                val db = AppDatabase.getInstance(context)
                                UtilizarCamara(
                                    texto         = "Evidencia_condicion$N_predio",
                                    idFicha       = idFicha,
                                    tipoEvidencia = "evidenciaGeneralCondicion",
                                    onFotoTomada  = { ruta ->
                                        scope.launch {
                                            db.fichaDao().upsertEvidencia(
                                                evidencia(
                                                    tipo_evidencia  = "evidenciaGeneralCondicion",
                                                    ruta_evidencia  = ruta,
                                                    url_archivo     = null,
                                                    peso_archivo_kb = null,
                                                    hash_integridad = null,
                                                    fecha_registo   = null,
                                                    id_ficha        = idFicha
                                                )
                                            )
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
fun TarjetaSeccion1(numero: String, titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE8F4FD)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(numero, color = Color(0xFF1A6BAA), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }
                Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0D3B66))
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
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
        Box(modifier = Modifier.width(3.dp).height(16.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF2196F3)))
        Text("Evidencia fotográfica", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
    }
}

@Composable
fun CampoMedidor(label: String, campo: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
        campo()
    }
}