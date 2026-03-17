package com.example.epsprograma

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PantallaPrincipal(this, 0)
        }
    }
}

@Composable
fun PantallaPrincipal(activity: MainActivity, N_predio: Int) {

    var numeroPredio by remember { mutableStateOf(N_predio) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(onClick = {
            numeroPredio += 1
            val intent = Intent(activity, PaginaFicha::class.java)
            intent.putExtra("N_predio", numeroPredio)
            activity.startActivity(intent)
        }) {
            Text("Iniciar Ficha${N_predio}")
        }

    }
}