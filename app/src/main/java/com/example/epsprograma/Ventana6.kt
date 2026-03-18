package com.example.epsprograma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import com.example.epsprograma.data.api.RetrofitClient

class Ventana6 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var resultado by remember { mutableStateOf("Cargando...") }

            LaunchedEffect(Unit) {
                try {

                    // 👇 PRIMERO obtienes la respuesta
                    val response = RetrofitClient.api.login(
                        "Sebastian Diaz",
                        "123456789"
                    )

                    // 👇 LUEGO sacas los datos
                    val data = response["data"] as Map<*, *>
                    val nombre = data["nombre_completo"]

                    resultado = "Nombre = $nombre"

                } catch (e: Exception) {
                    resultado = "Error: ${e.message}"
                }
            }

            Text(resultado)
        }
    }
}