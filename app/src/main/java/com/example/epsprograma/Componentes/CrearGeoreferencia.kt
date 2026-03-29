package com.example.epsprograma.Componentes

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

@Composable
fun CrearGeoreferencia(
    onUbicacionObtenida: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    var latitud by remember { mutableStateOf<Double?>(null) }
    var longitud by remember { mutableStateOf<Double?>(null) }
    var obteniendo by remember { mutableStateOf(false) }

    // Launcher para pedir permisos
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            // Permiso concedido, intentamos obtener ubicación
            obtenerUbicacionActual(context, fusedLocationClient, { l, ln ->
                latitud = l
                longitud = ln
                onUbicacionObtenida(l, ln)
            }, { obteniendo = it })
        } else {
            Toast.makeText(context, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F8))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Georeferencia del Predio",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = AzulOscuro
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            if (latitud != null && longitud != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    UbicacionInfo(etiqueta = "Latitud", valor = String.format("%.6f", latitud))
                    UbicacionInfo(etiqueta = "Longitud", valor = String.format("%.6f", longitud))
                }
            } else {
                Text(
                    text = if (obteniendo) "Obteniendo coordenadas..." else "Coordenadas no capturadas",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val finePermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    val coarsePermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)

                    if (finePermission == PackageManager.PERMISSION_GRANTED || coarsePermission == PackageManager.PERMISSION_GRANTED) {
                        obteniendo = true
                        obtenerUbicacionActual(context, fusedLocationClient, { l, ln ->
                            latitud = l
                            longitud = ln
                            onUbicacionObtenida(l, ln)
                        }, { obteniendo = it })
                    } else {
                        requestPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AzulMedio),
                shape = RoundedCornerShape(8.dp),
                enabled = !obteniendo
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (latitud == null) "Capturar Ubicación" else "Recapturar Ubicación")
            }
        }
    }
}

@Composable
fun UbicacionInfo(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = etiqueta, fontSize = 12.sp, color = Color.Gray)
        Text(text = valor, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = AzulOscuro)
    }
}

@SuppressLint("MissingPermission")
private fun obtenerUbicacionActual(
    context: Context,
    client: com.google.android.gms.location.FusedLocationProviderClient,
    onSuccess: (Double, Double) -> Unit,
    onLoading: (Boolean) -> Unit
) {
    onLoading(true)
    
    // Usamos getCurrentLocation para obtener la ubicación precisa en ese instante
    client.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        CancellationTokenSource().token
    ).addOnSuccessListener { location: Location? ->
        onLoading(false)
        if (location != null) {
            onSuccess(location.latitude, location.longitude)
        } else {
            Toast.makeText(context, "No se pudo obtener la ubicación. Verifica tu GPS.", Toast.LENGTH_LONG).show()
        }
    }.addOnFailureListener {
        onLoading(false)
        Toast.makeText(context, "Error al obtener ubicación: ${it.message}", Toast.LENGTH_SHORT).show()
    }
}