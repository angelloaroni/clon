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
import androidx.lifecycle.lifecycleScope
import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.FichaDao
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

    private lateinit var dao: FichaDao
    private var idFicha: Int = 0
    private var idEps: Int   = 1 // ajusta según tu lógica de sesión

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        dao    = db.fichaDao()

        val N_predio = intent.getIntExtra("N_predio", 0)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { finish() }
        })

        // ── 1. Inicializar / cargar ficha y sus tablas dependientes ──────────
        lifecycleScope.launch {
            // Obtener o crear la ficha para este suministro
            val fichaExistente = dao.getFichaPorSuministro(N_predio)
            idFicha = if (fichaExistente != null) {
                fichaExistente.id_ficha
            } else {
                dao.insertFicha(
                    Ficha(
                        id_suministro    = N_predio,
                        id_eps           = idEps,
                        estaAcabado      = false,
                        nombre_inspector = null,
                        DNI_inspector    = null,
                        firma_inspector  = null,
                        id_inspector     = null
                    )
                ).toInt()
            }

            // Garantizar que exista la fila de condicion_del_predio
            if (dao.getCondicionPredio(idFicha) == null) {
                dao.insertCondicionPredio(
                    CondicionPredio(
                        id_ficha        = idFicha,
                        id_tPredio      = null,
                        predio_habitado = false,
                        id_acPredio     = null,
                        id_geoPredio    = null,
                        id_eps          = idEps
                    )
                )
            }

            // Garantizar que exista la fila de medidor_predio
            if (dao.getMedidorPredio(idFicha) == null) {
                dao.insertMedidorPredio(
                    MedidorPredio(
                        id_ficha        = idFicha,
                        numero_medidor  = null,
                        lectura_medidor = null,
                        id_eps          = idEps
                    )
                )
            }

            // ── 2. Restaurar FormularioEstado desde Room ─────────────────────
            val condicion = dao.getCondicionPredio(idFicha)
            val medidor   = dao.getMedidorPredio(idFicha)

            condicion?.let {
                FormularioEstado.v1_tipoPredio     = it.id_tPredio
                FormularioEstado.v1_predioHabitado = it.predio_habitado
                FormularioEstado.v1_actividad      = it.id_acPredio
            }
            medidor?.let {
                FormularioEstado.v1_medidorNumero  = it.numero_medidor ?: ""
                FormularioEstado.v1_medidorLectura = it.lectura_medidor?.toString() ?: ""
            }

            // Evidencias
            val fotoActividad = dao.countEvidenciaPorTipo(idFicha, "predio_actividad") > 0
            val fotoMedidor   = dao.countEvidenciaPorTipo(idFicha, "predio_medidor")   > 0
            FormularioEstado.v1_actividadFoto = fotoActividad
            FormularioEstado.v1_medidorFoto   = fotoMedidor

            // ── 3. Debug — mostrar todo en Logcat ────────────────────────────
            Log.d("DB_TEST", "=== SELECT ALL ===")
            dao.getAllFichas().forEach            { Log.d("DB_TEST", "FICHA: $it") }
            dao.getAllCondiciones().forEach       { Log.d("DB_TEST", "CONDICION: $it") }
            dao.getAllMedidores().forEach         { Log.d("DB_TEST", "MEDIDOR: $it") }
            dao.getAllConexionesAgua().forEach    { Log.d("DB_TEST", "AGUA: $it") }
            dao.getAllInspeccionesDesague().forEach { Log.d("DB_TEST", "DESAGUE: $it") }
            dao.getAllEvidencias().forEach        { Log.d("DB_TEST", "EVIDENCIA: $it") }
        }

        setContent {
            val tiposPredio = mapOf(
                1 to "Casa",
                2 to "Departamento",
                3 to "Local Comercial",
                4 to "Otros"
            )
            val actividadPredio = mapOf(
                1 to "Todo Vivienda",
                2 to "Restaurant.",
                3 to "Hospedaje",
                4 to "Lavadero de autos",
                5 to "Alquila",
                6 to "Otros"
            )

            Box(modifier = Modifier.fillMaxSize().background(GrisFondo1)) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                    // ── Banner ───────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AzulOscuro1, AzulMedio1)))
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
                                text = "Condición\ndel Predio",
                                color = Blanco1,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp
                            )
                        }
                        Button(
                            onClick = { finish() },
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x33FFFFFF),
                                contentColor = Blanco1
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(text = "← Volver", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // 01 — Tipo de predio
                        TarjetaSeccion1(numero = "01", titulo = "Tipo de predio") {
                            Checklist(
                                titulo = "Seleccionar tipo",
                                items = tiposPredio,
                                seleccionadoExterno = FormularioEstado.v1_tipoPredio,
                                onSeleccionado = { id ->
                                    FormularioEstado.v1_tipoPredio = id
                                    lifecycleScope.launch {
                                        dao.updateTipoPredio(idFicha, id)
                                        Log.d("DB_SAVE", "tipoPredio=$id guardado en ficha=$idFicha")
                                    }
                                }
                            )
                        }

                        // 02 — Predio habitado
                        TarjetaSeccion1(numero = "02", titulo = "Predio habitado") {
                            ValorTrueOFalse(
                                valorExterno = FormularioEstado.v1_predioHabitado,
                                onSeleccionado = { v ->
                                    FormularioEstado.v1_predioHabitado = v
                                    lifecycleScope.launch {
                                        dao.updatePredioHabitado(idFicha, v)
                                        Log.d("DB_SAVE", "predioHabitado=$v guardado en ficha=$idFicha")
                                    }
                                }
                            )
                        }

                        // 03 — Actividad en cualquier piso
                        TarjetaSeccion1(numero = "03", titulo = "Actividad en cualquier piso") {
                            Checklist(
                                titulo = "Seleccionar actividad",
                                items = actividadPredio,
                                seleccionadoExterno = FormularioEstado.v1_actividad,
                                onSeleccionado = { id ->
                                    FormularioEstado.v1_actividad = id
                                    lifecycleScope.launch {
                                        dao.updateActividadPredio(idFicha, id)
                                        Log.d("DB_SAVE", "actividad=$id guardado en ficha=$idFicha")
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel1()
                            UtilizarCamara(
                                texto = "Evidencia_predio$N_predio",
                                fotoTomadaExterna = FormularioEstado.v1_actividadFoto,
                                onFotoTomada = {
                                    FormularioEstado.v1_actividadFoto = true
                                    lifecycleScope.launch {
                                        dao.insertEvidencia(
                                            evidencia(
                                                id_ficha       = idFicha,
                                                tipo_evidencia = "predio_actividad",
                                                ruta_evidencia = "fotos/foto_Evidencia_predio${N_predio}.jpg",
                                                url_archivo    = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo  = null
                                            )
                                        )
                                        Log.d("DB_SAVE", "foto predio_actividad guardada en ficha=$idFicha")
                                    }
                                }
                            )
                        }

                        // 04 — Datos de medidor de energía
                        TarjetaSeccion1(numero = "04", titulo = "Datos de medidor de energía") {
                            CampoMedidor(label = "Número") {
                                EscribirParametro(
                                    valorExterno = FormularioEstado.v1_medidorNumero,
                                    onGuardado = { txt ->
                                        FormularioEstado.v1_medidorNumero = txt
                                        lifecycleScope.launch {
                                            dao.updateNumeroMedidor(idFicha, txt)
                                            Log.d("DB_SAVE", "numeroMedidor=$txt guardado en ficha=$idFicha")
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CampoMedidor(label = "Lectura actual") {
                                EscribirParametro(
                                    valorExterno = FormularioEstado.v1_medidorLectura,
                                    onGuardado = { txt ->
                                        FormularioEstado.v1_medidorLectura = txt
                                        lifecycleScope.launch {
                                            txt.toDoubleOrNull()?.let { num ->
                                                dao.updateLecturaMedidor(idFicha, num)
                                                Log.d("DB_SAVE", "lecturaMedidor=$num guardado en ficha=$idFicha")
                                            }
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            EvidenciaLabel1()
                            UtilizarCamara(
                                texto = "Evidencia_medidor$N_predio",
                                fotoTomadaExterna = FormularioEstado.v1_medidorFoto,
                                onFotoTomada = {
                                    FormularioEstado.v1_medidorFoto = true
                                    lifecycleScope.launch {
                                        dao.insertEvidencia(
                                            evidencia(
                                                id_ficha       = idFicha,
                                                tipo_evidencia = "predio_medidor",
                                                ruta_evidencia = "fotos/foto_Evidencia_medidor${N_predio}.jpg",
                                                url_archivo    = null,
                                                peso_archivo_kb = null,
                                                hash_integridad = null,
                                                fecha_registo  = null
                                            )
                                        )
                                        Log.d("DB_SAVE", "foto predio_medidor guardada en ficha=$idFicha")
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun TarjetaSeccion1(
    numero: String,
    titulo: String,
    contenido: @androidx.compose.runtime.Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco1),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AzulClaro1),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numero,
                        color = AzulMedio1,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AzulOscuro1
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Divisor1, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            contenido()
        }
    }
}

@androidx.compose.runtime.Composable
fun EvidenciaLabel1() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AzulAccent1)
        )
        Text(
            text = "Evidencia fotográfica",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = GrisTexto1
        )
    }
}

@androidx.compose.runtime.Composable
fun CampoMedidor(label: String, campo: @androidx.compose.runtime.Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = GrisTexto1
        )
        campo()
    }
}