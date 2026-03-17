package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext

class PaginaFicha : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val context = LocalContext.current
            var N_predio = intent.getIntExtra("N_predio", 0)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Button(onClick = {
                    val intent = Intent(context, PaginaFicha::class.java)
                    intent.putExtra("N_predio", N_predio)
                    context.startActivity(Intent(context, Ventana1::class.java))
                }) { Text("Condicion del predio${N_predio}") }

                Button(onClick = {
                    val intent = Intent(context, PaginaFicha::class.java)
                    intent.putExtra("N_predio", N_predio)
                    context.startActivity(Intent(context, Ventana2::class.java))
                }) { Text("Inspeccion a la conexion de agua") }

                Button(onClick = {
                    val intent = Intent(context, PaginaFicha::class.java)
                    intent.putExtra("N_predio", N_predio)
                    context.startActivity(Intent(context, Ventana3::class.java))
                }) { Text("Inspeccion a la conexion desague") }

                Button(onClick = {
                    val intent = Intent(context, PaginaFicha::class.java)
                    intent.putExtra("N_predio", N_predio)
                    context.startActivity(Intent(context, Ventana4::class.java))
                }) { Text("Pagina de envio") }

                Button(onClick = {
                    val intent = Intent(context, PaginaFicha::class.java)
                    intent.putExtra("N_predio", N_predio)
                    context.startActivity(Intent(context, Ventana5::class.java))
                }) { Text("Botón 5") }

                Button(onClick = {
                    val intent = Intent(context, PaginaFicha::class.java)
                    intent.putExtra("N_predio", N_predio)
                    context.startActivity(Intent(context, Ventana6::class.java))
                }) { Text("Botón 6") }
            }
        }
    }
}