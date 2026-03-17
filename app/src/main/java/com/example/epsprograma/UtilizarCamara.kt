package com.example.epsprograma

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import org.w3c.dom.Text
import java.io.File

@Composable
fun UtilizarCamara(Texto: String) {

    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            println("Foto guardada en: $imageUri")
        }
    }

    Button(onClick = {

        val file = crearArchivoImagen(context, Texto)
        imageUri = FileProvider.getUriForFile(
            context,
            context.packageName + ".provider",
            file
        )

        launcher.launch(imageUri)

    }) {
        Text("Tomar foto")
    }
}

fun crearArchivoImagen(context: Context, Texto: String): File {

    val carpeta = File(context.filesDir, "fotos")

    if (!carpeta.exists()) {
        carpeta.mkdirs()
    }

    return File(
        carpeta,
        "foto_${Texto}.jpg"
    )
}