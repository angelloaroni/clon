package com.example.epsprograma

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.epsprograma.data.model.AppDatabase
import java.io.File
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

@Composable
fun UtilizarCamara(
    texto: String,
    idFicha: Int = 0,
    tipoEvidencia: String = texto,
    onFotoTomada: ((String) -> Unit)? = null
) {
    val context    = LocalContext.current
    var imagePath  by remember { mutableStateOf("") }
    var imageUri   by remember { mutableStateOf<Uri?>(null) }
    var fotoTomada by remember { mutableStateOf(false) }

    LaunchedEffect(idFicha, tipoEvidencia) {
        if (idFicha > 0 && !fotoTomada) {
            val db = AppDatabase.getInstance(context)
            val existente = db.fichaDao().obtenerEvidenciaPorTipo(idFicha, tipoEvidencia)
            if (existente != null) {
                fotoTomada = true
            }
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Button(
            onClick = {
                val file = crearArchivoImagen(context, texto)
                imagePath = file.absolutePath
                imageUri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".provider",
                    file
                )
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
            Text(
                text = "✔ Guardada: $texto",
                fontSize = 12.sp,
                color = AzulMedio
            )
        }
    }
}

fun crearArchivoImagen(context: Context, texto: String): File {
    val baseDir = context.getExternalFilesDir(null)
        ?: throw IllegalStateException("No se pudo acceder al almacenamiento")

    val carpeta = File(baseDir, "Pictures/MiApp")
    if (!carpeta.exists()) carpeta.mkdirs()
    return File(carpeta, "foto_${texto}_${System.currentTimeMillis()}.jpg")
}

