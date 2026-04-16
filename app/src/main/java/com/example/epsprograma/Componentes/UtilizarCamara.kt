package com.example.epsprograma.Componentes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import android.widget.Toast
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
import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.ConexionAguaPredio
import com.example.epsprograma.data.local.GeoPredio
import com.example.epsprograma.data.local.GeoreferenciaConexion
import com.example.epsprograma.data.local.GeoreferenciaDesague
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.model.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

@Composable
fun UtilizarCamara(
    texto:         String,
    idFicha:       Int    = 0,
    tipoEvidencia: String = texto,
    id_eps:        Int    = 1,
    onFotoTomada:  ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()
    var imagePath  by remember { mutableStateOf("") }
    var imageUri   by remember { mutableStateOf<Uri?>(null) }
    var fotoTomada by remember { mutableStateOf(false) }
    // Incrementa cada vez que se toma una foto nueva → fuerza recomposición de CrearGeoreferencia
    var geoKey     by remember { mutableStateOf(0) }


    suspend fun guardarInfoGeo(latitud: Double, longitud: Double) {
        val db  = AppDatabase.getInstance(context)
        val dao = db.fichaDao()

        try {
            withContext(Dispatchers.IO) {
                when (tipoEvidencia) {

                    // ── foto de "no se ubica predio" (Ventana1) ───────────────
                    "foto_predio" -> {
                        val condicion = dao.obtenerCondicion(idFicha)
                        val geoIdExistente = condicion?.id_geoPredio

                        if (geoIdExistente != null) {
                            val geoExistente = db.infoGeo().obtenerGeoPredio(geoIdExistente)
                            if (geoExistente != null) {
                                db.infoGeo().actualizarGeoPredio(
                                    geoExistente.copy(latitud_predio = latitud, longitud_predio = longitud)
                                )
                                Log.d("GEO", "GeoPredio(foto_predio) ACTUALIZADO id=$geoIdExistente lat=$latitud lon=$longitud")
                            }
                        } else {
                            val geoId = db.infoGeo().insertarGeoPredioEntidad(
                                GeoPredio(latitud_predio = latitud, longitud_predio = longitud, id_eps = id_eps)
                            ).toInt()
                            if (condicion != null) {
                                db.condicionPredioDao().upsert(condicion.copy(id_geoPredio = geoId))
                            } else {
                                db.condicionPredioDao().upsert(
                                    CondicionPredio(
                                        id_ficha = idFicha, id_tPredio = null, predio_habitado = false,
                                        id_acPredio = null, id_geoPredio = geoId, id_eps = id_eps
                                    )
                                )
                            }
                            Log.d("GEO", "GeoPredio(foto_predio) INSERTADO id=$geoId lat=$latitud lon=$longitud → ficha=$idFicha")
                        }
                    }

                    "evidenciaGeneralCondicion" -> {
                        val condicion = dao.obtenerCondicion(idFicha)
                        val geoIdExistente = condicion?.id_geoPredio

                        if (geoIdExistente != null) {
                            // Ya existe → solo actualiza coordenadas, no toca el FK
                            val geoExistente = db.infoGeo().obtenerGeoPredio(geoIdExistente)
                            if (geoExistente != null) {
                                db.infoGeo().actualizarGeoPredio(
                                    geoExistente.copy(latitud_predio = latitud, longitud_predio = longitud)
                                )
                                Log.d("GEO", "GeoPredio ACTUALIZADO id=$geoIdExistente lat=$latitud lon=$longitud")
                            }
                        } else {
                            // No existe → inserta y vincula FK
                            val geoId = db.infoGeo().insertarGeoPredioEntidad(
                                GeoPredio(latitud_predio = latitud, longitud_predio = longitud, id_eps = id_eps)
                            ).toInt()
                            if (condicion != null) {
                                db.condicionPredioDao().upsert(condicion.copy(id_geoPredio = geoId))
                            } else {
                                db.condicionPredioDao().upsert(
                                    CondicionPredio(
                                        id_ficha = idFicha, id_tPredio = null, predio_habitado = false,
                                        id_acPredio = null, id_geoPredio = geoId, id_eps = id_eps
                                    )
                                )
                            }
                            Log.d("GEO", "GeoPredio INSERTADO id=$geoId lat=$latitud lon=$longitud → ficha=$idFicha")
                        }
                    }

                    // ── foto de "no se ubica agua" (Ventana2) ────────────────
                    "foto_no_ubicada_agua",
                    "evidenciaGeneralConexionA" -> {
                        val conexion = dao.obtenerConexionAgua(idFicha)
                        val geoIdExistente = conexion?.id_geoConexion

                        if (geoIdExistente != null) {
                            val geoExistente = db.infoGeo().obtenerGeoConexion(geoIdExistente)
                            if (geoExistente != null) {
                                db.infoGeo().actualizarGeoConexion(
                                    geoExistente.copy(latitud_conexion = latitud, longitud_conexion = longitud)
                                )
                                Log.d("GEO", "GeoConexion ACTUALIZADO id=$geoIdExistente lat=$latitud lon=$longitud")
                            }
                        } else {
                            val geoId = db.infoGeo().insertarGeoConexionEntidad(
                                GeoreferenciaConexion(latitud_conexion = latitud, longitud_conexion = longitud, id_eps = id_eps)
                            ).toInt()
                            if (conexion != null) {
                                dao.insertConexionAgua(conexion.copy(id_geoConexion = geoId))
                            } else {
                                dao.insertConexionAgua(
                                    ConexionAguaPredio(
                                        id_ficha = idFicha, id_Uconexion = null, id_geoConexion = geoId,
                                        id_Sconexion = null, id_estado_caja = null, id_Lconexion = null,
                                        id_Dconexion = null, id_UCdesague_agua = null, material_pista = null,
                                        material_vereda = null, calificacion_estado_caja = null,
                                        calificacion_marco_tapa = null, id_eps = id_eps
                                    )
                                )
                            }
                            Log.d("GEO", "GeoConexion INSERTADO id=$geoId lat=$latitud lon=$longitud → ficha=$idFicha")
                        }
                    }

                    // ── foto de "no se ubica desague" (Ventana3) ─────────────
                    "foto_no_ubicada_desague",
                    "evidenciaGeneralConexionD" -> {
                        val desague = dao.obtenerDesague(idFicha)
                        val geoIdExistente = desague?.id_geoDesague

                        if (geoIdExistente != null) {
                            val geoExistente = db.infoGeo().obtenerGeoDesague(geoIdExistente)
                            if (geoExistente != null) {
                                db.infoGeo().actualizarGeoDesague(
                                    geoExistente.copy(latitud_desague = latitud, longitud_desague = longitud)
                                )
                                Log.d("GEO", "GeoDesague ACTUALIZADO id=$geoIdExistente lat=$latitud lon=$longitud")
                            }
                        } else {
                            val geoId = db.infoGeo().insertarGeoDesagueEntidad(
                                GeoreferenciaDesague(latitud_desague = latitud, longitud_desague = longitud, id_eps = id_eps)
                            ).toInt()
                            if (desague != null) {
                                dao.insertDesague(desague.copy(id_geoDesague = geoId))
                            } else {
                                dao.insertDesague(
                                    InspeccionDesague(
                                        id_ficha = idFicha, id_Cdesague = null, marco_tapa_desague = null,
                                        id_UCdesague = null, id_geoDesague = geoId, id_Udesague = null,
                                        id_eps = id_eps, calificacion_estado_caja = null, calificacion_marco_tapa = null
                                    )
                                )
                            }
                            Log.d("GEO", "GeoDesague INSERTADO id=$geoId lat=$latitud lon=$longitud → ficha=$idFicha")
                        }
                    }
                }
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "📍 Coordenadas guardadas", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("UtilizarCamara", "Error al guardar geo: ${e.message}")
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error GPS: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    LaunchedEffect(idFicha, tipoEvidencia) {
        if (idFicha > 0 && !fotoTomada) {
            val existente = AppDatabase.getInstance(context)
                .fichaDao().obtenerEvidenciaPorTipo(idFicha, tipoEvidencia)
            if (existente != null) fotoTomada = true
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            scope.launch(Dispatchers.IO) {
                reducirPesoImagen(imagePath)
                withContext(Dispatchers.Main) {
                    fotoTomada = true
                    geoKey++          // fuerza recomposición del bloque GPS
                    onFotoTomada?.invoke(imagePath)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Button(
            onClick = {
                val file  = crearArchivoImagen(context, texto)
                imagePath = file.absolutePath
                imageUri  = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                launcher.launch(imageUri)
            },
            shape  = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (fotoTomada) AzulOscuro else AzulMedio,
                contentColor   = Color.White
            )
        ) {
            Text(if (fotoTomada) "📷 Foto tomada" else "📷 Tomar foto")
        }

        if (fotoTomada) {
            Text("✔ Guardada: $texto", fontSize = 12.sp, color = AzulMedio)

            val tiposConGeo = listOf(
                "foto_predio",
                "foto_no_ubicada_agua",
                "foto_no_ubicada_desague",
                "evidenciaGeneralCondicion",
                "evidenciaGeneralConexionA",
                "evidenciaGeneralConexionD"
            )
            if (tipoEvidencia in tiposConGeo) {
                key(geoKey) {
                    CrearGeoreferencia { lat, lon ->
                        scope.launch { guardarInfoGeo(lat, lon) }
                    }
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

private fun reducirPesoImagen(path: String) {
    try {
        val file = File(path)
        if (!file.exists()) return

        val options = BitmapFactory.Options()
        val bitmap = BitmapFactory.decodeFile(path, options) ?: return

        val exif = ExifInterface(path)
        val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }

        val maxDim = 1024
        val scale = Math.min(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
        if (scale < 1f) matrix.postScale(scale, scale)

        val finalBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

        FileOutputStream(file).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
        }

        // Liberar memoria
        bitmap.recycle()
        if (finalBitmap != bitmap) finalBitmap.recycle()

        Log.d("UtilizarCamara", "Imagen optimizada: $path")
    } catch (e: Exception) {
        Log.e("UtilizarCamara", "Error al optimizar imagen: ${e.message}")
    }
}