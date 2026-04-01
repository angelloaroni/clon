package com.example.epsprograma.Componentes

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

@Composable
fun CrearGeoreferencia(
    onUbicacionObtenida: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(Unit) {
        obtenerUbicacionActual(context, fusedLocationClient, { lat, lon ->
            Log.d("pruebaGPS", "Ubicación obtenida: $lat, $lon")
            onUbicacionObtenida(lat, lon)
        })
    }
}

@SuppressLint("MissingPermission")
private fun obtenerUbicacionActual(
    context: Context,
    client: com.google.android.gms.location.FusedLocationProviderClient,
    onSuccess: (Double, Double) -> Unit
) {
    client.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        CancellationTokenSource().token
    ).addOnSuccessListener { location: Location? ->
        if (location != null) {

            onSuccess(location.latitude, location.longitude)
        } else // 2. Si falla la actual, intentar la última conocida (Fallback)
            client.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                if (lastLoc != null) {
                    onSuccess(lastLoc.latitude, lastLoc.longitude)
                } else {
                    Toast.makeText(context, "GPS desactivado o sin señal. Por favor active la ubicación.", Toast.LENGTH_LONG).show()
                }
            }
    }.addOnFailureListener {
        Log.e("GPS", "Error al obtener ubicación", it)
        Toast.makeText(context, "Error de GPS: ${it.message}", Toast.LENGTH_SHORT).show()
    }
}