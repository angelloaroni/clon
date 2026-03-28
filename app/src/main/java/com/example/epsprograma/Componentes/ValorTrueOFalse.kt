package com.example.epsprograma.Componentes



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

@Composable
fun ValorTrueOFalse(
    valorExterno: Boolean? = null,
    onSeleccionado: ((Boolean) -> Unit)? = null
) {
    var seleccion by remember(valorExterno) { mutableStateOf(valorExterno) }

    Column(
        modifier = Modifier.padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    seleccion = true
                    onSeleccionado?.invoke(true)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (seleccion == true) AzulOscuro else AzulMedio,
                    contentColor = Color.White
                )
            ) { Text("Sí") }

            Button(
                onClick = {
                    seleccion = false
                    onSeleccionado?.invoke(false)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (seleccion == false) AzulOscuro else AzulMedio,
                    contentColor = Color.White
                )
            ) { Text("No") }
        }

        if (seleccion != null) {
            Text(
                text = "✔ ${if (seleccion == true) "Sí" else "No"}",
                color = AzulOscuro,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}