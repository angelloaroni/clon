package com.example.epsprograma

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ValorTrueOFalse() {

    var seleccion by remember { mutableStateOf<Boolean?>(null) }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text("Seleccione una opción")

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

            Button(onClick = {
                seleccion = true
            }) {
                Text("Si")
            }

            Button(onClick = {
                seleccion = false
            }) {
                Text("No")
            }
        }

        Button(onClick = {
            resultado = when (seleccion) {
                true -> "Sí"
                false -> "No"
                null -> "No se seleccionó nada"
            }
        }) {
            Text("Mostrar resultado")
        }

        Text(resultado)
    }
}