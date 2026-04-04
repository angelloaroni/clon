package com.example.epsprograma.Componentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)
private val GrisTexto  = Color(0xFF4A5568)

@Composable
fun EscribirParametro(
    valorExterno: String = "",
    soloNumeros: Boolean = false,
    onGuardado: ((String) -> Unit)? = null
) {

    var parametro by remember { mutableStateOf(valorExterno) }
    var guardado  by remember { mutableStateOf(valorExterno.isNotBlank()) }

    LaunchedEffect(valorExterno) {
        if (parametro.isBlank() && valorExterno.isNotBlank()) {
            parametro = valorExterno
            guardado  = true
        }
    }

    Column(
        modifier = Modifier.padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = parametro,
            onValueChange = { nuevoValor ->
                // Si soloNumeros, filtramos cualquier carácter que no sea dígito ni punto
                val valorFiltrado = if (soloNumeros) {
                    nuevoValor.filter { it.isDigit() || it == '.' }
                        // Evitar más de un punto decimal
                        .let { v ->
                            val puntos = v.count { it == '.' }
                            if (puntos > 1) {
                                val primerPunto = v.indexOf('.')
                                v.filterIndexed { idx, c -> c != '.' || idx == primerPunto }
                            } else v
                        }
                } else nuevoValor

                parametro = valorFiltrado
                if (valorFiltrado.isBlank()) guardado = false
            },
            label = { Text("Escribe un parámetro") },
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = if (soloNumeros) {
                KeyboardOptions(keyboardType = KeyboardType.Decimal)
            } else {
                KeyboardOptions.Default
            },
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