package com.example.epsprograma

// ✅ ACTUALIZADO — restaurados los parámetros valorExterno y onGuardado
// para que el texto escrito se guarde en FormularioEstado y no se pierda
// al navegar entre ventanas.

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisTexto  = Color(0xFF4A5568)

@Composable
fun EscribirParametro(
    valorExterno: String = "",
    onGuardado: ((String) -> Unit)? = null
) {
    var parametro by remember(valorExterno) { mutableStateOf(valorExterno) }
    var guardado  by remember(valorExterno) { mutableStateOf(valorExterno.isNotBlank()) }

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
            onClick = {
                if (parametro.isNotBlank()) {
                    guardado = true
                    onGuardado?.invoke(parametro)
                }
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulMedio,
                contentColor = Color.White
            )
        ) {
            Text("Guardar")
        }

        if (guardado && parametro.isNotBlank()) {
            Text(text = "✔ $parametro", color = AzulOscuro)
        }
    }
}