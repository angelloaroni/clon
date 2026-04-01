package com.example.epsprograma.Componentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

data class ItemChecklist(
    val id: Int,
    val nombre: String
)

@Composable
fun Checklist(
    titulo: String,
    items: Map<Int, String>,
    seleccionadoExterno: Int? = null,
    onSeleccionado: ((Int) -> Unit)? = null,
    onOtroGuardado: ((String) -> Unit)? = null
) {
    var expandido    by remember { mutableStateOf(false) }
    var seleccionado by remember(seleccionadoExterno) { mutableStateOf(seleccionadoExterno) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Button(
            onClick = { expandido = !expandido },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (expandido) AzulOscuro else AzulMedio,
                contentColor = Color.White
            )
        ) {
            Text(titulo)
        }

        if (seleccionado != null && !expandido) {
            val nombreSeleccionado = items[seleccionado] ?: ""
            if (nombreSeleccionado.isNotEmpty()) {
                Text(
                    text = "✔ $nombreSeleccionado",
                    color = AzulMedio,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 10.dp, top = 4.dp)
                )
            }
        }

        if (expandido) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(10.dp)
            ) {
                items.forEach { (id, nombre) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = seleccionado == id,
                            onClick = {
                                seleccionado = id
                                onSeleccionado?.invoke(id)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AzulMedio,
                                unselectedColor = Color(0xFF90A4AE)
                            )
                        )

                        if (id == seleccionado && nombre == "Otro") {
                            Column {
                                Text(text = "Ingresar otro:", fontSize = 20.sp)
                                EscribirParametro(
                                    onGuardado = { texto ->
                                        onOtroGuardado?.invoke(texto)
                                    }
                                )
                            }
                        } else {
                            Text(nombre)
                        }
                    }
                }
            }
        }
    }
}