package com.example.epsprograma

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EscribirParametro() {

    var parametro by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        OutlinedTextField(
            value = parametro,
            onValueChange = { parametro = it },
            label = { Text("Escribe un parámetro") }
        )

        Button(onClick = {
            resultado = parametro
        }) {
            Text("Mostrar parámetro")
        }

        Text(resultado)
    }
}