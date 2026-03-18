package com.example.epsprograma

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val AzulClaro  = Color(0xFFE8F4FD)
private val GrisTexto  = Color(0xFF4A5568)

@Composable
fun EscribirParametro() {

    var parametro by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        OutlinedTextField(
            value = parametro,
            onValueChange = { parametro = it },
            label = { Text("Escribe un parámetro") },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzulMedio,
                unfocusedBorderColor = Color(0xFFB0BEC5),
                focusedLabelColor = AzulMedio,
                unfocusedLabelColor = GrisTexto,
                cursorColor = AzulMedio
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { resultado = parametro },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulMedio,
                contentColor = Color.White
            )
        ) {
            Text("Guardar")
        }

        if (resultado.isNotEmpty()) {
            Text(
                text = "✔ $resultado",
                color = AzulOscuro
            )
        }
    }
}