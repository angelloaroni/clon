package com.example.epsprograma.Componentes

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

@Composable
fun UtilizarCamara(
    texto: String,
    idFicha: Int = 0,
    tipoEvidencia: String = texto,
    id_eps: Int = 1,
    onFotoTomada: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imagePath by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var fotoTomada by remember { mutableStateOf(false) }

    // Función suspendida para insertar en la DB (hilo IO)
    suspend fun guardarInfoGeo(latitud: Double, longitud: Double) {
        val db = AppDatabase.getInstance(context)
        val geoDao = db.infoGeo()

        try {
            withContext(Dispatchers.IO) {
                when (tipoEvidencia) {
                    "evidenciaGeneralCondicion" -> {
                        geoDao.InsertarGeoPredio(idFicha, latitud, longitud, id_eps)
                    }
                    "evidenciaGeneralConexionA" -> {
                        geoDao.insertarGeoConexion(idFicha, latitud, longitud, id_eps)
                    }
                    "evidenciaGeneralConexionD" -> {
                        geoDao.insertarGeoDesague(idFicha, latitud, longitud, id_eps)
                    }
                }
                Log.e("UtilizarCamara", "Error al insertar en DB:, la longitud $longitud y la latitud $latitud")

            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "📍 Coordenadas guardadas correctamente", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("UtilizarCamara", "Error al insertar en DB: ${e.message}, la longitud $longitud y la latitud $latitud")
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error DB: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    LaunchedEffect(idFicha, tipoEvidencia) {
        if (idFicha > 0 && !fotoTomada) {
            val db = AppDatabase.getInstance(context)
            val existente = db.fichaDao().obtenerEvidenciaPorTipo(idFicha, tipoEvidencia)
            if (existente != null) fotoTomada = true
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            fotoTomada = true
            onFotoTomada?.invoke(imagePath)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Button(
            onClick = {
                val file = crearArchivoImagen(context, texto)
                imagePath = file.absolutePath
                imageUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                launcher.launch(imageUri)
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (fotoTomada) AzulOscuro else AzulMedio,
                contentColor = Color.White
            )
        ) {
            Text(if (fotoTomada) "📷 Foto tomada" else "📷 Tomar foto")
        }

        if (fotoTomada) {
            Text(text = "✔ Guardada: $texto", fontSize = 12.sp, color = AzulMedio)
            Log.e("UtilizarCamara", " la camara fue llamada, tipo evidencia es $tipoEvidencia")

            // DISPARADOR DE GEOREFERENCIA
            val tiposConGeo = listOf("evidenciaGeneralCondicion", "evidenciaGeneralConexionA", "evidenciaGeneralConexionD")
            if (tipoEvidencia in tiposConGeo) {
                CrearGeoreferencia { lat, lon ->
                    scope.launch {
                        guardarInfoGeo(lat, lon)
                    }
                    Log.e("UtilizarCamara", " el tipo de evidencia fue $tipoEvidencia")

                }
            }
        }
    }
}

fun crearArchivoImagen(context: Context, texto: String): File {
    val baseDir = context.getExternalFilesDir(null) ?: throw IllegalStateException("Error storage")
    val carpeta = File(baseDir, "Pictures/MiApp")
    if (!carpeta.exists()) carpeta.mkdirs()
    return File(carpeta, "foto_${texto}_${System.currentTimeMillis()}.jpg")
}